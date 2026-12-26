package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Qualquer coisa que se move no mundo. A mesma classe roda no servidor (lógica) e no cliente (interpolação). */
public abstract class Entity {
    // tipos na rede e nos arquivos
    public static final int JOGADOR = 0, ITEM = 1, MOB = 2, PROJETIL = 3, BLOCO = 4, TNT = 5, XP = 6, VEICULO = 7, BARCO = 8, CARRINHO = 9, ROBO = 10, RAIO = 11, BOIA = 12, FEITICO = 13, ASSENTO = 14;

    public int eid;
    public World w;
    public double x, y, z, px, py, pz, vx, vy, vz;
    public float yaw, pitch, pyaw, ppitch;
    public float larg = 0.6f, alt = 1.8f, passo = 0.6f;
    public boolean noChao, morta, naAgua, naLava, colH, colV, semColisao, semGravidade, naTeia;
    public int idade, fogo;
    public double queda;
    public Entity montaria;
    public final List<Entity> passageiros = new ArrayList<Entity>(1);
    /** Líquido em que está mergulhada (ou null) e quanto do corpo está dentro. */
    public Block liquido;
    // interpolação do cliente
    public double ax, ay, az; public float ayaw, apitch; public int passosInterp;
    /** Memória do desenhista no cliente (modelo, luz suavizada). */
    public Object desenho;

    public abstract int tipo();
    public String nome() { return "?"; }

    public double dist2(double X, double Y, double Z) { double a = x - X, b = y - Y, c = z - Z; return a * a + b * b + c * c; }
    public double dist2(Entity e) { return dist2(e.x, e.y, e.z); }
    public double distH2(Entity e) { double a = x - e.x, c = z - e.z; return a * a + c * c; }
    public int bx() { return Mth.floor(x); }
    public int by() { return Mth.floor(y); }
    public int bz() { return Mth.floor(z); }
    public float olhos() { return alt * 0.85f; }

    public void pos(double X, double Y, double Z) { x = px = ax = X; y = py = ay = Y; z = pz = az = Z; }

    /** Um tick de simulação no servidor (ou do próprio jogador no cliente). */
    public void tick() {
        px = x; py = y; pz = z; pyaw = yaw; ppitch = pitch; idade++;
        if (montaria != null && montaria.morta) desmontar();
    }

    /** Um tick no cliente para entidades controladas pelo servidor: desliza até a última posição recebida. */
    public void tickCliente() {
        px = x; py = y; pz = z; pyaw = yaw; ppitch = pitch; idade++;
        if (passosInterp > 0) {
            double k = 1.0 / passosInterp;
            x += (ax - x) * k; y += (ay - y) * k; z += (az - z) * k;
            yaw += Mth.wrap(ayaw - yaw) * (float) k; pitch += (apitch - pitch) * (float) k;
            passosInterp--;
        }
    }

    public void alvoRede(double X, double Y, double Z, float yw, float pt) {
        ax = X; ay = Y; az = Z; ayaw = yw; apitch = pt;
        if (dist2(X, Y, Z) > 64) { pos(X, Y, Z); yaw = pyaw = yw; pitch = ppitch = pt; passosInterp = 0; } else passosInterp = 3;
    }

    // ------------------------------------------------------------------ movimento com colisão
    static double eixo(BoxList l, int a, double d, double x0, double y0, double z0, double x1, double y1, double z1) {
        for (int i = 0; i < l.n && d != 0; i++) {
            double[] v = l.v; int k = i * 6;
            double bx0 = v[k], by0 = v[k + 1], bz0 = v[k + 2], bx1 = v[k + 3], by1 = v[k + 4], bz1 = v[k + 5];
            if (a == 1) { if (x1 <= bx0 || x0 >= bx1 || z1 <= bz0 || z0 >= bz1) continue; if (d > 0) { if (y1 <= by0 + 1e-7) d = Math.min(d, by0 - y1); } else if (y0 >= by1 - 1e-7) d = Math.max(d, by1 - y0); }
            else if (a == 0) { if (y1 <= by0 || y0 >= by1 || z1 <= bz0 || z0 >= bz1) continue; if (d > 0) { if (x1 <= bx0 + 1e-7) d = Math.min(d, bx0 - x1); } else if (x0 >= bx1 - 1e-7) d = Math.max(d, bx1 - x0); }
            else { if (y1 <= by0 || y0 >= by1 || x1 <= bx0 || x0 >= bx1) continue; if (d > 0) { if (z1 <= bz0 + 1e-7) d = Math.min(d, bz0 - z1); } else if (z0 >= bz1 - 1e-7) d = Math.max(d, bz1 - z0); }
        }
        return Math.abs(d) < 1e-9 ? 0 : d;
    }

    private final BoxList cl = new BoxList();

    /** Impede que quem está agachado caia da beirada. */
    protected boolean seguraBorda() { return false; }

    public void mover(double dx, double dy, double dz) {
        if (semColisao) { x += dx; y += dy; z += dz; noChao = false; return; }
        if (naTeia) { dx *= 0.25; dy *= 0.08; dz *= 0.25; vx = vy = vz = 0; naTeia = false; }
        double r = larg / 2.0;
        if (noChao && dy <= 0 && seguraBorda()) {
            while (dx != 0 && w.livre(x - r + dx, y - 0.6, z - r, x + r + dx, y, z + r)) dx = Math.abs(dx) < 0.05 ? 0 : dx - Math.signum(dx) * 0.05;
            while (dz != 0 && w.livre(x - r, y - 0.6, z - r + dz, x + r, y, z + r + dz)) dz = Math.abs(dz) < 0.05 ? 0 : dz - Math.signum(dz) * 0.05;
            while (dx != 0 && dz != 0 && w.livre(x - r + dx, y - 0.6, z - r + dz, x + r + dx, y, z + r + dz)) { dx = Math.abs(dx) < 0.05 ? 0 : dx - Math.signum(dx) * 0.05; dz = Math.abs(dz) < 0.05 ? 0 : dz - Math.signum(dz) * 0.05; }
        }
        double ox = dx, oy = dy, oz = dz;
        cl.clear();
        w.colisoes(x - r + Math.min(0, dx), y + Math.min(0, dy), z - r + Math.min(0, dz), x + r + Math.max(0, dx), y + alt + Math.max(0, dy) + passo, z + r + Math.max(0, dz), cl);
        double Y = dy; if (dy != 0) Y = eixo(cl, 1, dy, x - r, y, z - r, x + r, y + alt, z + r);
        boolean chao = noChao || (oy != Y && oy < 0);
        double X = dx, Z = dz;
        if (Math.abs(dx) >= Math.abs(dz)) { X = eixo(cl, 0, dx, x - r, y + Y, z - r, x + r, y + Y + alt, z + r); Z = eixo(cl, 2, dz, x - r + X, y + Y, z - r, x + r + X, y + Y + alt, z + r); }
        else { Z = eixo(cl, 2, dz, x - r, y + Y, z - r, x + r, y + Y + alt, z + r); X = eixo(cl, 0, dx, x - r, y + Y, z - r + Z, x + r, y + Y + alt, z + r + Z); }
        if (passo > 0 && chao && (X != ox || Z != oz)) { // tenta subir um degrau
            double up = eixo(cl, 1, passo, x - r, y, z - r, x + r, y + alt, z + r);
            double X2 = eixo(cl, 0, ox, x - r, y + up, z - r, x + r, y + up + alt, z + r), Z2 = eixo(cl, 2, oz, x - r + X2, y + up, z - r, x + r + X2, y + up + alt, z + r);
            double down = eixo(cl, 1, -up, x - r + X2, y + up, z - r + Z2, x + r + X2, y + up + alt, z + r + Z2);
            if (X2 * X2 + Z2 * Z2 > X * X + Z * Z + 1e-9) { X = X2; Z = Z2; Y = up + down; }
        }
        x += X; y += Y; z += Z;
        colH = Math.abs(X - ox) > 1e-7 || Math.abs(Z - oz) > 1e-7; colV = Math.abs(Y - oy) > 1e-7 && Y <= Math.max(0, oy) + 1e-6 || Math.abs(Y - oy) > 1e-7 && oy > 0;
        noChao = oy < 0 && Y > oy + 1e-9;
        if (Math.abs(X - ox) > 1e-7) vx = 0;
        if (Math.abs(Z - oz) > 1e-7) vz = 0;
        if (noChao) {
            int by = Mth.floor(y - 0.2), id = w.id(Mth.floor(x), by, Mth.floor(z)); Block b = Blocks.ALL[id];
            if (queda > 0) { caiu(queda, b); queda = 0; }
            if (oy < -0.12 && b.salto > 1.2f && !seguraBorda()) { vy = Math.min(1.6, -oy * Math.min(0.9, 0.35 * b.salto)); noChao = false; } else vy = 0;
            if (id != 0) b.pisar(w, Mth.floor(x), by, Mth.floor(z), w.meta(Mth.floor(x), by, Mth.floor(z)), this);
        } else { if (oy > 0 && Y < oy - 1e-9) vy = 0; if (Y < 0) queda -= Y; else if (Y > 0.0001) queda = 0; }
        tocarBlocos();
    }

    /** Verifica líquidos e blocos que reagem ao toque. */
    protected void tocarBlocos() {
        double r = larg / 2.0 - 0.001; int x0 = Mth.floor(x - r), x1 = Mth.floor(x + r), y0 = Mth.floor(y + 0.001), y1 = Mth.floor(y + alt - 0.001), z0 = Mth.floor(z - r), z1 = Mth.floor(z + r);
        boolean ag = false, la = false; Block lq = null; double fx = 0, fz = 0; int nf = 0;
        for (int Y = y0; Y <= y1; Y++) for (int Z = z0; Z <= z1; Z++) for (int X = x0; X <= x1; X++) {
            int id = w.id(X, Y, Z);
            if (id == 0) continue;
            Block b = Blocks.ALL[id];
            if (b.submerso) { ag = true; if (lq == null) lq = Blocks.AGUA; continue; }
            if (b.liquido) {
                int m = w.meta(X, Y, Z); double h = Y + (m >= 8 || m == 0 ? 0.9 : (8 - m) / 9.0);
                if (h < y + 0.05) continue;
                if (b == Blocks.LAVA) la = true; else ag = true;
                if (lq == null || b == Blocks.LAVA) lq = b;
                double[] c = correnteza(X, Y, Z, b, m); if (c != null) { fx += c[0]; fz += c[1]; nf++; }
            } else if (!w.cliente || this instanceof Player) b.tocar(w, X, Y, Z, w.meta(X, Y, Z), this);
        }
        if (ag && !naAgua && idade > 5) entrouAgua();
        naAgua = ag; naLava = la; liquido = lq;
        if (nf > 0 && !(this instanceof Player && ((Player) this).voando)) { double d = Math.sqrt(fx * fx + fz * fz); if (d > 0.001) { double k = la ? 0.007 : 0.014; vx += fx / d * k; vz += fz / d * k; } }
        if (ag || la) queda = la ? queda * 0.5 : 0;
    }

    private double[] correnteza(int X, int Y, int Z, Block b, int m) {
        double fx = 0, fz = 0; int h = m >= 8 ? 0 : m;
        for (int d = 2; d < 6; d++) {
            int nx = X + com.triolevelup.sementerra.util.Dir.X[d], nz = Z + com.triolevelup.sementerra.util.Dir.Z[d], id = w.id(nx, Y, nz), q;
            if (id == b.id) { q = w.meta(nx, Y, nz); q = (q >= 8 ? 0 : q) - h; } else if (id == 0 && w.id(nx, Y - 1, nz) == b.id) q = 8 - h; else continue;
            fx += com.triolevelup.sementerra.util.Dir.X[d] * q; fz += com.triolevelup.sementerra.util.Dir.Z[d] * q;
        }
        return fx == 0 && fz == 0 ? null : new double[]{fx, fz};
    }

    protected void entrouAgua() {}
    protected void caiu(double dist, Block chao) {}

    /** Gravidade e arrasto simples para objetos sem pernas. */
    protected void fisicaSimples(double grav, double arrasto) {
        if (!semGravidade) vy -= grav * w.dim.gravidade;
        if (naAgua) { vx *= 0.85; vz *= 0.85; vy = vy * 0.85 + grav * 0.9; }
        mover(vx, vy, vz);
        double k = noChao ? arrasto * Blocks.ALL[w.id(bx(), Mth.floor(y - 0.3), bz())].atrito : arrasto;
        vx *= k; vz *= k; vy *= 0.98;
    }

    public boolean ferir(float dano, Entity autor, String causa) { return false; }
    /** Clique direito de um jogador nesta entidade (servidor). */
    public boolean interagir(Player p) { return false; }
    public boolean clicavel() { return true; }
    public void morrer() { morta = true; for (Entity e : new ArrayList<Entity>(passageiros)) e.desmontar(); if (montaria != null) desmontar(); }

    // ------------------------------------------------------------------ montaria
    public void montar(Entity m) {
        if (montaria != null) desmontar();
        montaria = m; m.passageiros.add(this); vx = vy = vz = 0; queda = 0;
    }
    public void desmontar() {
        if (montaria == null) return;
        Entity m = montaria; m.passageiros.remove(this); montaria = null; double[] s = w == null || m.w.cliente ? null : m.saida(this); if (s != null) { pos(s[0], s[1], s[2]); queda = 0; return; }
        if (!m.w.cliente || this instanceof Player) { double yy = m.y + m.alt; if (w != null && w.livre(m.x - larg / 2, yy, m.z - larg / 2, m.x + larg / 2, yy + alt, m.z + larg / 2)) pos(m.x, yy, m.z); }
        queda = 0;
    }
    /** Onde quem desmonta vai parar (null = em cima). */
    public double[] saida(Entity e) { return null; }
    /** Mira precisa, peça por peça (null na classe comum: usa a caixa inteira). */
    public World.Raio acerta(double ox, double oy, double oz, double dx, double dy, double dz) { return null; }
    /** Usa acerta() em vez da caixa? */
    public boolean porPartes() { return false; }
    /** Altura do assento em relação à base. */
    public double assento(int i) { return alt * 0.75; }
    public void posicionarPassageiros() { for (int i = 0; i < passageiros.size(); i++) { Entity e = passageiros.get(i); e.x = x; e.y = y + assento(i); e.z = z; e.vx = e.vy = e.vz = 0; e.queda = 0; } }

    // ------------------------------------------------------------------ dados
    public void salvar(Data d) { d.put("x", x).put("y", y).put("z", z).put("vx", (float) vx).put("vy", (float) vy).put("vz", (float) vz).put("yaw", yaw).put("pt", pitch).put("fogo", fogo); }
    public void carregar(Data d) { pos(d.d("x", x), d.d("y", y), d.d("z", z)); vx = d.f("vx"); vy = d.f("vy"); vz = d.f("vz"); yaw = pyaw = ayaw = d.f("yaw"); pitch = ppitch = apitch = d.f("pt"); fogo = d.i("fogo"); }
    /** Deve ser gravada com o chunk? */
    public boolean persiste() { return true; }
    /** Dados fixos enviados uma vez quando aparece para um jogador. */
    public void escreverNasce(Buf b) {}
    public void lerNasce(Buf b) {}
    /** Estado que muda (vida, animação...): enviado quando os bytes mudam. */
    public void escreverEstado(Buf b) { b.b((fogo > 0 ? 1 : 0)); }
    public void lerEstado(Buf b) { fogo = (b.b() & 1) != 0 ? 40 : 0; }
    /** Evento instantâneo (golpe, dano, efeitos) recebido no cliente. */
    public void evento(int cod, int dado) {}
}
