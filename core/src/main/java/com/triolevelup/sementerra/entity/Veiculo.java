package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maquinas;
import com.triolevelup.sementerra.auto.Montagem;
import com.triolevelup.sementerra.auto.Rubrita;
import com.triolevelup.sementerra.auto.Veiculos;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.gen.Giro;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/**
 * Construção que saiu da grade e anda: carro, barco, dirigível, avião ou helicóptero, conforme as peças.
 * Os blocos ficam numa Montagem com a frente para o norte e o chassi na origem; y é o ponto mais baixo.
 */
public final class Veiculo extends Entity implements Maquinas.Bordo {
    public static final int CARRO = 0, BARCO_ = 1, BALAO = 2, AVIAO = 3, HELI = 4, NADA = 5;
    public Montagem q = new Montagem();
    /** Altura do centro do chassi acima de y; massa; metade do comprimento. */
    public float base = 0.5f, massa = 1, compr = 1; public float eixoF, eixoT, meioZ, bitola = 1;
    public final ArrayList<Montagem.Peca> assentos = new ArrayList<Montagem.Peca>(), rodas = new ArrayList<Montagem.Peca>(), baus = new ArrayList<Montagem.Peca>(), ferr = new ArrayList<Montagem.Peca>(), queim = new ArrayList<Montagem.Peca>(), escapes = new ArrayList<Montagem.Peca>(), helices = new ArrayList<Montagem.Peca>(), farois = new ArrayList<Montagem.Peca>(), tanques = new ArrayList<Montagem.Peca>();
    public int nComb, nElet, nPed, nQueim, helH, helV, baloes, asas; public boolean buzina, trator; public float flut; private int solidos;
    /** Reservas somadas de todos os motores e queimadores. */
    public int comb, combMax, en, enMax;
    public boolean ligado, voando, naguando; public float vel, volante, potencia; private float giro; private int buz, parado, atrito;
    /** Assento de cada passageiro: {eid, índice}. */
    private final ArrayList<int[]> lugares = new ArrayList<int[]>();
    // caixas de colisão: coluna {x, z, y0, y1} em relação ao chassi (x, z) e a y
    private float[] col = new float[0]; private double[] cx = new double[0], cz = new double[0]; private double meia = 0.48; private final BoxList mundo = new BoxList();

    public Veiculo() { passo = 0; larg = 1; alt = 1; }
    @Override public int tipo() { return VEICULO; }
    @Override public String nome() { return new String[]{"Carro", "Barco", "Dirigível", "Avião", "Helicóptero", "Construção"}[classe()]; }

    // ------------------------------------------------------------------ montagem
    /** Recebe os blocos na orientação do mundo e vira a frente (direção f) para o norte. */
    public void definir(Montagem m, int f) {
        int k = f == 5 ? 3 : f == 3 ? 2 : f == 4 ? 1 : 0; if (k == 0) q = m; else { q = new Montagem(); for (Montagem.Peca p : m.l) { int[] r = Montagem.girar(p.x, p.z, k); q.add(r[0], p.y, r[1], p.b, Giro.meta(p.b, p.meta, k), p.be); } } preparar();
    }
    private void preparar() {
        for (ArrayList<Montagem.Peca> l : java.util.Arrays.asList(assentos, rodas, baus, ferr, queim, escapes, helices, farois, tanques)) l.clear(); nComb = nElet = nPed = nQueim = helH = helV = baloes = asas = 0; comb = combMax = en = enMax = 0; flut = 0; solidos = 0; buzina = trator = false; massa = 0; float bx = 0.5f; Montagem.Peca dir = null;
        for (Montagem.Peca p : q.l) {
            String k = p.b.key; massa += Montagem.peso(p.b); int e = p.be == null ? 0 : p.be.i("en"); bx = Math.max(bx, 0.5f - p.y); boolean balao = k.startsWith("balao_");
            if (p.b instanceof Veiculos.Roda) { if ((p.meta & 3) == 2) { rodas.add(p); trator |= k.equals("roda_trator"); } bx = Math.max(bx, ((Veiculos.Roda) p.b).raio - p.y); } else if (k.startsWith("assento_")) assentos.add(p); else if (k.equals("motor_combustao")) { nComb++; comb += e; combMax += 48000; tanques.add(p); } else if (k.equals("motor_tracao")) { nElet++; en += e; enMax += 400000; tanques.add(p); } else if (k.equals("pedais")) nPed++;
            else if (k.equals("queimador")) { nQueim++; comb += e; combMax += 48000; tanques.add(p); queim.add(p); } else if (k.equals("helice_propulsora")) { helices.add(p); if ((p.meta & 7) < 2) helV++; else helH++; } else if (balao) baloes++; else if (k.equals("asa")) asas++; else if (k.equals("flutuador")) flut += 6; else if (k.equals("buzina")) buzina = true; else if (k.equals("escapamento")) escapes.add(p); else if (k.equals("farol_veicular")) farois.add(p); else if (k.equals("direcao")) dir = p;
            if (p.b instanceof Maquinas.Ferramenta) ferr.add(p); if (p.b instanceof com.triolevelup.sementerra.block.Stations.ComMenu && !(p.b instanceof com.triolevelup.sementerra.auto.Maq.Bloco)) { BlockEntity b = p.b.novaEntidade(); if (b != null && b.inv() != null && b.inv().size() >= 9) baus.add(p); } if (p.b.solido && !balao) solidos++;
        }
        massa = Math.max(1, massa); base = bx; ordenar(dir); colunas(); eixoF = eixoT = 0; float bl = 0.8f; boolean pr = true; for (Montagem.Peca p : rodas) { if (pr || p.z < eixoF) eixoF = p.z; if (pr || p.z > eixoT) eixoT = p.z; bl = Math.max(bl, Math.abs(p.x)); pr = false; } bitola = bl; meioZ = (eixoF + eixoT) / 2; if (rodas.isEmpty()) { eixoF = q.z0; eixoT = q.z1; }
    }
    /** O motorista é o assento logo atrás do volante, ou o mais à frente. */
    private void ordenar(final Montagem.Peca dir) { java.util.Collections.sort(assentos, new java.util.Comparator<Montagem.Peca>() { private int v(Montagem.Peca p) { return dir != null ? Math.abs(p.x - dir.x) * 40 + Math.abs(p.z - dir.z - 1) * 10 + Math.abs(p.y - dir.y) * 3 : p.z * 10 + p.x + 500; } @Override public int compare(Montagem.Peca a, Montagem.Peca b) { return v(a) - v(b); } }); }
    private void colunas() {
        ArrayList<float[]> l = new ArrayList<float[]>(); ArrayList<Montagem.Peca> o = new ArrayList<Montagem.Peca>(q.l); java.util.Collections.sort(o, new java.util.Comparator<Montagem.Peca>() { @Override public int compare(Montagem.Peca a, Montagem.Peca b) { return a.x != b.x ? a.x - b.x : a.z != b.z ? a.z - b.z : a.y - b.y; } }); float[] u = null; BoxList bl = new BoxList();
        for (Montagem.Peca p : o) {
            if (!p.b.solido) continue; float a, b; if (p.b instanceof Veiculos.Roda) { a = p.y - ((Veiculos.Roda) p.b).raio; b = p.y + 0.5f; } else { bl.clear(); p.b.caixas(q, p.x, p.y, p.z, p.meta, bl); if (bl.n == 0) continue; double m0 = 9e9, m1 = -9e9; for (int i = 0; i < bl.n; i++) { m0 = Math.min(m0, bl.v[i * 6 + 1]); m1 = Math.max(m1, bl.v[i * 6 + 4]); } a = p.y + (float) m0 - 0.5f; b = p.y + (float) Math.min(1, m1) - 0.5f; }
            a += base; b += base; if (u != null && u[0] == p.x && u[1] == p.z && a <= u[3] + 0.3f) u[3] = Math.max(u[3], b); else l.add(u = new float[]{p.x, p.z, Math.max(0, a), b});
        }
        col = new float[l.size() * 4]; float mr = 0.5f, mh = 0.5f; for (int i = 0; i < l.size(); i++) { float[] c = l.get(i); System.arraycopy(c, 0, col, i * 4, 4); mr = Math.max(mr, Math.max(Math.abs(c[0]), Math.abs(c[1])) + 0.5f); mh = Math.max(mh, c[3]); } cx = new double[l.size()]; cz = new double[l.size()]; larg = mr * 2; alt = mh; compr = (q.z1 - q.z0 + 1) / 2f; girarCaixas(yaw);
    }
    private void girarCaixas(float yw) { double a = yw * Math.PI / 180, c = Math.cos(a), s = Math.sin(a); for (int i = 0; i < cx.length; i++) { cx[i] = col[i * 4] * c - col[i * 4 + 1] * s; cz[i] = col[i * 4] * s + col[i * 4 + 1] * c; } meia = Math.abs(Math.sin(2 * a)) < 0.03 ? 0.485 : 0.44; }

    /** Empuxo do ar com tudo aceso e no máximo da velocidade. */
    public float sustentacaoMaxima() { return Math.min(baloes, nQueim * 90) + helV * Math.min(26, pot(true) * 2.4f / Math.max(1, helV)) + asas * 3.6f; }
    private float pot(boolean cheio) { return nComb * 14 + nElet * 22 + nPed * 3; }
    public boolean flutua() { return solidos * 1.08f + flut >= massa; }
    public int classe() { float p = pot(true); if (nQueim > 0 && Math.min(baloes, nQueim * 90) >= massa) return BALAO; if (helV > 0 && p > 0 && Math.min(helV * 26, p * 2.4f) >= massa) return HELI; if (asas > 2 && helH > 0 && p > 0 && asas * 3.6f >= massa) return AVIAO; if (rodas.size() >= 2 && p > 0) return CARRO; if (flutua() && (helH > 0 || p > 0 || assentos.size() > 0) && rodas.size() < 2) return BARCO_; return NADA; }

    /** Procura lugar subindo até n blocos. */
    public boolean cabeAqui(int n) { girarCaixas(yaw); double Y = y; for (int k = 0; k <= n * 8; k++) { if (!colide(x, Y + k * 0.125, z)) { pos(x, Y + k * 0.125, z); return true; } } return false; }
    /** Logo depois de aparecer: sobe até caber. */
    public void acomodar() { girarCaixas(yaw); for (int k = 0; k <= 24 && colide(x, y, z); k++) y += 0.125; pos(x, y, z); }

    // ------------------------------------------------------------------ passageiros
    public Player piloto() { for (int[] l : lugares) if (l[1] == 0) for (Entity e : passageiros) if (e.eid == l[0] && e instanceof Player) return (Player) e; return null; }
    private int lugarDe(Entity e) { for (int[] l : lugares) if (l[0] == e.eid) return l[1]; return -1; }
    private boolean ocupado(int i) { for (int[] l : lugares) if (l[1] == i) for (Entity e : passageiros) if (e.eid == l[0]) return true; return false; }
    private boolean sentar(Entity p, int querido) {
        for (int i = lugares.size() - 1; i >= 0; i--) { boolean tem = false; for (Entity e : passageiros) tem |= e.eid == lugares.get(i)[0]; if (!tem || lugares.get(i)[0] == p.eid) lugares.remove(i); } int i = querido; if (i < 0 || i >= assentos.size() || ocupado(i)) { i = -1; for (int k = 0; k < assentos.size() && i < 0; k++) if (!ocupado(k)) i = k; } if (i < 0) return false; p.montar(this); if (p instanceof Player) w.montou((Player) p); lugares.add(new int[]{p.eid, i}); posicionarPassageiros(); return true;
    }
    /** Inclinações vistas no cliente (graus) e desnível da suspensão. */
    public float incl, pIncl, rol, pRol, desn, pDesn, rodado, pRodado, vira, pVira, helice, pHelice, vHelice;
    /** Leva um ponto do veículo (em relação ao chassi) para o mundo. */
    public void local(double lx, double ly, double lz, double[] o) {
        if (rol != 0) { double a = rol * Math.PI / 180, c = Math.cos(a), s = Math.sin(a), X = lx * c - ly * s; ly = lx * s + ly * c; lx = X; } if (incl != 0) { double a = incl * Math.PI / 180, c = Math.cos(a), s = Math.sin(a), Y = ly * c - lz * s; lz = ly * s + lz * c; ly = Y; } double a = yaw * Math.PI / 180, c = Math.cos(a), s = Math.sin(a); o[0] = x + lx * c - lz * s; o[1] = y + base + desn + ly; o[2] = z + lx * s + lz * c;
    }
    private final double[] pt = new double[3];
    @Override public void posicionarPassageiros() { for (int i = 0; i < passageiros.size(); i++) { Entity e = passageiros.get(i); int k = lugarDe(e); if (k < 0 || k >= assentos.size()) { e.x = x; e.y = y + alt; e.z = z; continue; } Montagem.Peca p = assentos.get(k); local(p.x, p.y - 0.06 - (e instanceof Player ? 0.62 : 0), p.z + 0.02, pt); e.x = pt[0]; e.y = pt[1]; e.z = pt[2]; e.vx = e.vy = e.vz = 0; e.queda = 0; } }
    /** Um lugar seguro ao lado do assento, de preferência com chão. */
    @Override public double[] saida(Entity e) {
        int k = lugarDe(e); double lx = 0, ly = 0, lz = 0; if (k >= 0 && k < assentos.size()) { Montagem.Peca p = assentos.get(k); lx = p.x; ly = p.y; lz = p.z; } double[] m = null; double md = 1e9; double r = e.larg / 2; for (int passe = 0; passe < 2 && m == null; passe++) for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) for (int h = -3; h <= 2; h++) { if (a == 0 && b == 0) continue; double X = lx + a, Z = lz + b, an = yaw * Math.PI / 180, c = Math.cos(an), s = Math.sin(an), wx = x + X * c - Z * s, wz = z + X * s + Z * c, wy = Math.floor((y + base + ly + h) * 2 + 0.5) / 2 + 0.01, d = Math.abs(a) * 1.0 + Math.abs(b) * 1.3 + Math.abs(h) * 0.8; if (d >= md || !w.livre(wx - r, wy, wz - r, wx + r, wy + 1.8, wz + r) || passe == 0 && w.livre(wx - r, wy - 0.6, wz - r, wx + r, wy, wz + r)) continue; md = d; m = new double[]{wx, wy, wz}; } return m != null ? m : new double[]{x, y + alt + 0.05, z};
    }

    // ------------------------------------------------------------------ colisão
    /** Acrescenta as caixas deste veículo que tocam a região. */
    public void caixas(double x0, double y0, double z0, double x1, double y1, double z1, BoxList o) {
        double r = larg * 0.75 + 1; if (x + r < x0 || x - r > x1 || z + r < z0 || z - r > z1 || y > y1 || y + alt < y0) return; for (int i = 0; i < cx.length; i++) { double a = x + cx[i], b = z + cz[i], c = y + col[i * 4 + 2], d = y + col[i * 4 + 3]; if (a + meia > x0 && a - meia < x1 && b + meia > z0 && b - meia < z1 && d > y0 && c < y1) o.add(a - meia, c, b - meia, a + meia, d, b + meia); }
    }
    private boolean colide(double X, double Y, double Z) { mundo.clear(); double r = larg * 0.75; w.ignora = this; w.colisoes(X - r, Y, Z - r, X + r, Y + alt, Z + r, mundo); w.ignora = null; for (int i = 0; i < cx.length; i++) { double a = X + cx[i], b = Z + cz[i], c = Y + col[i * 4 + 2] + 0.02, d = Y + col[i * 4 + 3] - 0.12; for (int k = 0; k < mundo.n; k++) { double[] v = mundo.v; int j = k * 6; if (a + meia > v[j] && a - meia < v[j + 3] && d > v[j + 1] && c < v[j + 4] && b + meia > v[j + 2] && b - meia < v[j + 5]) return true; } } return false; }
    private double varre(int e, double d, double ox, double oy, double oz) { for (int i = 0; i < cx.length && d != 0; i++) { double a = x + cx[i] + ox, b = z + cz[i] + oz, c = y + col[i * 4 + 2] + oy, t = y + col[i * 4 + 3] + oy - (e == 1 ? 0 : 0.12); d = eixo(mundo, e, d, a - meia, c, b - meia, a + meia, t, b + meia); } return d; }
    private void moverV(double dx, double dy, double dz, double degrau) {
        double r = larg * 0.75 + 0.1; mundo.clear(); w.ignora = this; w.colisoes(x - r + Math.min(0, dx), y + Math.min(0, dy) - 0.1, z - r + Math.min(0, dz), x + r + Math.max(0, dx), y + alt + Math.max(0, dy) + degrau, z + r + Math.max(0, dz), mundo); w.ignora = null;
        double Y = dy != 0 ? varre(1, dy, 0, 0, 0) : 0; boolean chao = noChao || Y != dy && dy < 0; double X, Z; if (Math.abs(dx) >= Math.abs(dz)) { X = varre(0, dx, 0, Y, 0); Z = varre(2, dz, X, Y, 0); } else { Z = varre(2, dz, 0, Y, 0); X = varre(0, dx, 0, Y, Z); }
        if (degrau > 0 && (chao || naguando) && (X != dx || Z != dz)) { double up = varre(1, degrau, 0, 0, 0), X2 = varre(0, dx, 0, up, 0), Z2 = varre(2, dz, X2, up, 0), down = varre(1, -up, X2, up, Z2); if (X2 * X2 + Z2 * Z2 > X * X + Z * Z + 1e-6) { X = X2; Z = Z2; Y = up + down; if (Y > 0.3) vel *= 0.86f; } }
        x += X; y += Y; z += Z; colH = Math.abs(X - dx) > 1e-6 || Math.abs(Z - dz) > 1e-6; boolean antes = noChao; noChao = dy < 0 && Y > dy + 1e-9; if (noChao) { if (!antes && vy < -0.35) { w.som(Som.QUEBRA + Mat.METAL, x, y, z, 0.9f, 0.7f); w.fx(Fxs.POEIRA, x, y + 0.1, z, 16, larg * 0.5f, 0.06f, 0); } vy = 0; } else if (dy > 0 && Y < dy - 1e-9) vy = 0;
    }
    /** Gira se couber; perto de paredes tenta deslizar um pouco. */
    private void virar(float g) {
        if (Math.abs(g) < 0.01f) return; boolean ja = colide(x, y, z); float n = yaw + g; girarCaixas(n); if (ja || !colide(x, y, z)) { yaw = n; return; } for (int d = 2; d < 6; d++) for (int k = 1; k <= 2; k++) { double X = x + Dir.X[d] * 0.12 * k, Z = z + Dir.Z[d] * 0.12 * k; if (!colide(X, y, Z)) { x = X; z = Z; yaw = n; return; } } girarCaixas(yaw); giro *= 0.3f;
    }

    // ------------------------------------------------------------------ um passo (servidor)
    private double superficie() { double m = -1; double a = yaw * Math.PI / 180; for (int i = -1; i <= 1; i++) { double k = i * (compr - 0.5) * 0.8, X = x + Math.sin(a) * k, Z = z - Math.cos(a) * k; int bx = Mth.floor(X), bz = Mth.floor(Z); for (int Y = Mth.floor(y + Math.min(alt, 3)); Y >= Mth.floor(y - 0.3); Y--) { Block b = w.bloco(bx, Y, bz); if (!(b.liquido || b.submerso)) continue; int mt = b.submerso ? 0 : w.meta(bx, Y, bz); m = Math.max(m, Y + (mt == 0 || mt >= 8 ? 0.9 : (8 - mt) / 9.0)); break; } } return m; }
    private boolean gratis(Player p) { return p != null && p.criativo(); }
    @Override public void tick() {
        super.tick(); Player p = piloto(); if (p != null && p.montaria != this) p = null; float f = p == null ? 0 : p.andaF, l = p == null ? 0 : p.andaL; boolean sobe = p != null && p.pulo, desce = p != null && p.agachado, turbo = p != null && p.correndo; if (passageiros.isEmpty() && !lugares.isEmpty()) lugares.clear();
        // estacionado: quase nada para calcular
        if (p == null && Math.abs(vel) < 0.002f && Math.abs(vy) < 0.002 && (noChao || voando || naguando)) { if (++parado > 20 && idade % 10 != 0) { posicionarPassageiros(); return; } } else parado = 0;
        ArrayList<Entity> levados = aBordo(); double ox = x, oy = y, oz = z; float oyaw = yaw;
        double agua = superficie(); boolean boia = flutua(); naguando = agua >= 0; boolean quer = p != null && (Math.abs(f) > 0.05f || sobe && (helV > 0 || baloes > 0)); float P = 0; boolean cr = gratis(p);
        if (nComb > 0 && p != null && (comb > 0 || cr)) { P += nComb * 14; if (!cr) comb = Math.max(0, comb - (quer ? nComb : idade % 10 == 0 ? 1 : 0)); } if (nElet > 0 && p != null && (en > 0 || cr)) { P += nElet * 22; if (quer && !cr) en = Math.max(0, en - 24 * nElet); } if (nPed > 0 && p != null && (p.fome > 0 || cr)) { P += nPed * 3; if (quer && idade % 30 == 0) p.cansar(0.12f); }
        ligado = P > 0; potencia = P; float razao = (float) Math.sqrt(P / massa), sust = 0; boolean quente = nQueim > 0 && (comb > 0 || cr || p == null); if (quente) { sust += Math.min(baloes, nQueim * 90); if (p != null && !cr && !noChao && idade % 6 == 0) comb = Math.max(0, comb - nQueim); } if (helV > 0 && P > 0) sust += Math.min(helV * 26, P * 2.4f); if (asas > 0) sust += asas * Math.min(4.5f, 8 * vel * vel); float k = sust / massa; boolean balao = quente && Math.min(baloes, nQueim * 90) >= massa;
        // helicóptero sem piloto e avião parado não ficam no ar; balão sem piloto ancora
        boolean pode = k >= 1; voando = pode && (!noChao || sobe) && !(naguando && !sobe); volante += (l - volante) * 0.22f; if (Math.abs(volante) < 0.01f) volante = 0; float alvo = 0, acel = 0.035f, gm; float cl = Mth.clamp(5 / (compr * 2), 0.45f, 1);
        if (voando) {
            float vm = helH > 0 ? Math.min(1.25f, 0.8f * razao * Math.min(1, 0.55f + 0.25f * helH)) * (asas > 2 ? 1.25f : 1) : helV > 0 ? 0.42f : 0.06f; if (turbo) vm *= 1.2f; alvo = f > 0 ? vm * f : f < 0 ? vm * 0.45f * f : asas > 2 && !balao && helV == 0 ? vel * 0.997f : 0; if (P <= 0 && !balao) alvo = vel * 0.995f; acel = f != 0 ? 0.03f : 0.022f; vel += (alvo - vel) * acel; float av = sobe ? balao ? 0.13f + 0.07f * Math.min(1, k - 1) : 0.17f : desce ? -0.17f : 0; vy += (av - vy) * 0.11; gm = (asas > 2 && !balao && helV == 0 ? 2.6f : 2.2f) * cl; giro += (volante * gm - giro) * 0.14f;
        } else if (naguando && boia) {
            double calado = Math.min(1.1, 0.2 + 0.55 * massa / (solidos * 1.08f + flut)), ay = agua - calado; vy += (ay - y) * 0.09; vy *= 0.72; if (sobe && pode) vy += 0.05; float vm = helH > 0 ? Math.min(1, 1.05f * razao * Math.min(1, 0.65f + 0.2f * helH)) : rodas.size() > 1 ? 0.22f * Math.min(1, razao) : P > 0 ? 0.2f : 0.07f; if (turbo) vm *= 1.2f; alvo = f > 0 ? vm * f : vm * 0.5f * f; vel += (alvo - vel) * 0.03f; giro += (volante * 2.6f * cl * Math.min(1, 0.35f + Math.abs(vel) * 6) * (vel < -0.01f ? -1 : 1) - giro) * 0.16f;
        } else {
            float g = 0.055f * w.dim.gravidade * (1 - Math.min(1, k) * 0.92f); if (naguando) { vy -= g * 0.35; vy *= 0.8; vel *= 0.93f; } else vy = (vy - g) * 0.985; if (noChao) {
                if (rodas.size() >= 2) { float t = terreno(), vm = Math.min(1.25f, 0.95f * razao) * t * (turbo ? 1.22f : 1); alvo = f > 0 ? vm * f : vm * 0.42f * f; if (asas > 2 && helH > 0 && f > 0) alvo = Math.max(alvo, Math.min(1.1f, 0.85f * razao)); if (f == 0) { vel *= 0.972f; if (Math.abs(vel) < 0.02f) vel = 0; } else if (alvo * vel < -0.001f) vel += Math.signum(alvo) * Math.min(0.04f, Math.abs(vel)); else vel += (alvo - vel) * (Math.abs(alvo) < Math.abs(vel) ? 0.05f : 0.045f); float e = Math.min(1, Math.abs(vel) / 0.16f); giro = volante * 3.1f * cl * e * Math.signum(vel); atrito = 0; }
                else { vel *= 0.6f; giro *= 0.5f; if (nPed + nComb + nElet > 0 && f != 0 && ++atrito == 40 && p != null) w.aviso(p, pode ? "Pule para subir" : k > 0.3f ? "Pesado demais: sustenta " + Math.round(sust) + " de " + Math.round(massa) : "Sem rodas não anda no chão"); }
            } else giro *= 0.97f;
        }
        if (p != null && !ligado && f != 0 && nComb + nElet > 0 && idade % 60 == 0) w.aviso(p, nComb > 0 ? "Sem combustível: use carvão ou combustível no veículo" : "Sem energia: carregue o motor com cabos ou baterias");
        if (!ferr.isEmpty() && l == 0 && Math.abs(vel) < 0.3f) { float r = Mth.wrap(yaw - Math.round(yaw / 90) * 90); if (Math.abs(r) < 22 && Math.abs(r) > 0.05f) giro = Mth.clamp(-r * 0.2f, -1.5f, 1.5f); else if (Math.abs(r) <= 0.05f) { yaw -= r; giro = 0; girarCaixas(yaw); } }
        virar(giro); double a = yaw * Math.PI / 180; vx = Math.sin(a) * vel; vz = -Math.cos(a) * vel; double ax = x, az = z; float v0 = vel; moverV(vx, vy, vz, rodas.size() < 2 ? naguando ? 0.6 : 0 : trator ? 1.55 : 1.05);
        if (colH) { double real = (x - ax) * Math.sin(a) - (z - az) * Math.cos(a); if (Math.abs(real) < Math.abs(vel) * 0.6) { if (Math.abs(v0) > 0.45f && ferr.isEmpty()) { w.som(Som.QUEBRA + Mat.METAL, x, y, z, 0.8f, 0.8f); w.fx(Fxs.FAGULHA, x + vx * 3, y + 0.6, z + vz * 3, 14, 0.6f, 0.14f, 0); } vel = (float) real * 0.6f; } }
        if (!ferr.isEmpty()) trabalhar(P, f); if (Math.abs(vel) > 0.1f) atropelar(); levar(levados, ox, oy, oz, oyaw); efeitos(p, f, sobe); if (y < -30) { morrer(); return; }
        if (p != null && idade % 20 == 0) { if (voando && y > w.topo(bx(), bz()) + 12) p.feito("voou"); else if (rodas.size() > 1 && noChao && Math.abs(vel) > 0.25f) p.feito("carro"); } posicionarPassageiros();
    }
    private float terreno() { float s = 0; int n = 0; double[] o = new double[3]; for (Montagem.Peca r : rodas) { local(r.x, -base - 0.3, r.z, o); Block b = w.bloco(Mth.floor(o[0]), Mth.floor(o[1]), Mth.floor(o[2])); if (b.ar()) continue; n++; s += b.key.contains("asfalto") ? 1.35f : b.som == Mat.AREIA || b.som == Mat.NEVE || b.som == Mat.GOSMA ? trator ? 1 : 0.62f : b.som == Mat.PEDRA || b.som == Mat.METAL || b.som == Mat.MADEIRA ? 1.1f : 0.95f; } return n == 0 ? 1 : s / n; }

    /** Quem está de pé em cima (menos jogadores, que se movem no próprio aparelho). */
    private ArrayList<Entity> aBordo() { ArrayList<Entity> l = new ArrayList<Entity>(); double r = larg * 0.75; for (Entity e : w.naCaixa(x - r, y, z - r, x + r, y + alt + 0.4, z + r, this)) if (e.montaria == null && !(e instanceof Player) && !(e instanceof Veiculo) && sobre(e)) l.add(e); return l; }
    /** A entidade está pisando em alguma parte deste veículo? */
    public boolean sobre(Entity e) { double r = e.larg / 2 + meia; for (int i = 0; i < cx.length; i++) { double t = y + col[i * 4 + 3]; if (Math.abs(e.y - t) < 0.14 && Math.abs(e.x - x - cx[i]) < r && Math.abs(e.z - z - cz[i]) < r) return true; } return false; }
    public boolean dentro(Entity e) { double r = larg * 0.75 + 0.5; return Math.abs(e.x - x) < r && Math.abs(e.z - z) < r && e.y > y - 0.5 && e.y < y + alt + 3; }
    private void levar(List<Entity> l, double ox, double oy, double oz, float oyaw) { for (Entity e : l) levar(e, ox, oy, oz, oyaw, true); }
    public void levar(Entity e, double ox, double oy, double oz, float oyaw, boolean vertical) { double g = (yaw - oyaw) * Math.PI / 180, c = Math.cos(g), s = Math.sin(g), dx = e.x - ox, dz = e.z - oz; double X = x + dx * c - dz * s, Z = z + dx * s + dz * c, Y = vertical ? e.y + y - oy : e.y; e.x = X; e.y = Y; e.z = Z; e.queda = 0; e.yaw += yaw - oyaw; }
    private void atropelar() {
        double r = larg * 0.75; for (Entity e : w.naCaixa(x - r, y, z - r, x + r, y + alt, z + r, this)) { if (!(e instanceof Living) || e.montaria != null || passageiros.contains(e) || sobre(e) || e instanceof Player && ((Player) e).espectador()) continue; boolean bate = false; double q2 = e.larg / 2 + meia + 0.1; for (int i = 0; i < cx.length && !bate; i++) bate = Math.abs(e.x - x - cx[i]) < q2 && Math.abs(e.z - z - cz[i]) < q2 && e.y + e.alt > y + col[i * 4 + 2] && e.y < y + col[i * 4 + 3]; if (!bate) continue; float v = Math.abs(vel); if (v > 0.24f) ((Living) e).ferir(v * 16, piloto(), "atropelado"); double n = Math.max(0.01, Math.sqrt(vx * vx + vz * vz)); e.vx = vx / n * (v + 0.25); e.vz = vz / n * (v + 0.25); e.vy = Math.max(e.vy, 0.18 + v * 0.3); w.velocidadeMudou(e); if (v > 0.24f) vel *= 0.94f; }
    }

    private void efeitos(Player p, float f, boolean sobe) {
        double[] o = new double[3]; float v = Math.abs(vel); if (buz > 0) buz--; if (buzina && p != null && sobe && !voando && k0() < 1 && buz == 0) { buz = 14; w.som(Som.BUZINA, x, y + 1, z, 1.4f, 1); }
        if (ligado && (nComb > 0 || nElet > 0)) { boolean mc = nComb > 0; if (idade % (mc ? 5 : 8) == 0) w.som(mc ? Som.MOTOR : Som.MAQUINA, x, y + 1, z, mc ? 0.45f + v * 0.4f : 0.25f + v * 0.3f, 0.65f + v * 1.1f + (f != 0 ? 0.15f : 0)); if (mc && idade % (f != 0 ? 3 : 9) == 0) { List<Montagem.Peca> l = escapes.isEmpty() ? tanques : escapes; Montagem.Peca e = l.get(idade / 3 % l.size()); int d = escapes.isEmpty() ? 1 : e.meta & 7; local(e.x - Dir.X[d] * (escapes.isEmpty() ? 0 : -0.6), e.y + (d == 1 ? 0.6 : 0.1), e.z - Dir.Z[d] * (escapes.isEmpty() ? 0 : -0.6), o); w.fx(Fxs.FUMACA, o[0], o[1], o[2], 1, 0.06f, 0.03f, 0); } }
        if (noChao && rodas.size() > 1 && v > 0.22f && idade % 3 == 0) { Montagem.Peca r = rodas.get(idade / 3 % rodas.size()); local(r.x, -base - 0.2, r.z, o); int id = w.id(Mth.floor(o[0]), Mth.floor(o[1]), Mth.floor(o[2])); if (id != 0) w.fx(Fxs.BLOCO, o[0], o[1] + 0.35, o[2], v > 0.5f ? 3 : 1, 0.2f, 0.06f, id); }
        if (naguando && v > 0.08f && idade % 2 == 0) { double s = superficie(); for (int i = -1; i <= 1; i += 2) { local(i * (q.x1 - q.x0 + 1) * 0.4, 0, q.z1 + 0.6, o); w.fx(Fxs.RESPINGO, o[0], s + 0.05, o[2], 2, 0.25f, 0.06f, 0); } if (idade % 12 == 0) w.som(Som.NADAR, x, y, z, 0.5f, 1); }
        if (!queim.isEmpty() && (comb > 0 || gratis(p)) && (sobe ? idade % 2 == 0 : idade % 7 == 0) && !noChao) for (Montagem.Peca e : queim) { local(e.x, e.y + 0.7, e.z, o); w.fx(Fxs.CHAMA, o[0], o[1], o[2], sobe ? 3 : 1, 0.15f, 0.08f, 0); if (sobe && idade % 10 == 0) w.som(Som.FOGO, x, y + 1, z, 0.6f, 0.8f); }
    }
    private float k0() { return baloes > 0 || helV > 0 ? 1 : 0; }

    // ------------------------------------------------------------------ brocas e colheitadeiras
    private void trabalhar(float P, float f) {
        if (P <= 0 && Math.abs(vel) < 0.02f) return; double[] o = new double[3]; float forca = Mth.clamp((P + 4) / Math.max(4, ferr.size() * 2.2f), 0.4f, 4);
        for (Montagem.Peca p : ferr) {
            int d = p.meta & 7; double a = yaw * Math.PI / 180, dx = Dir.X[d] * Math.cos(a) - Dir.Z[d] * Math.sin(a), dz = Dir.X[d] * Math.sin(a) + Dir.Z[d] * Math.cos(a), dy = Dir.Y[d]; int wd = dy != 0 ? d : Math.abs(dx) > Math.abs(dz) ? dx > 0 ? 5 : 4 : dz > 0 ? 3 : 2; local(p.x, p.y, p.z, o); double X = o[0], Y = o[1], Z = o[2]; boolean broca = p.b.key.equals("furadeira_mecanica"), serra = p.b.key.equals("serra_mecanica");
            if (broca || serra) {
                if (f <= 0 && dy == 0 || P <= 0) { p.g = 0; continue; } double lx = -dz, lz = dx; int bx = 0, by = 0, bz = 0; Block b = null; for (int i = 0; i < 4 && b == null; i++) { double s = (i & 1) == 0 ? -0.46 : 0.46, t = (i & 2) == 0 ? -0.4 : 0.4, ax, ay, az; if (dy != 0) { ax = X + s; ay = Y + dy * 0.95; az = Z + t; } else { ax = X + dx * 0.98 + lx * s; ay = Y + t; az = Z + dz * 0.98 + lz * s; } bx = Mth.floor(ax); by = Mth.floor(ay); bz = Mth.floor(az); if (by < 1 || by > 254) continue; Block c = w.bloco(bx, by, bz); if (c.ar() || c.liquido || c.dureza < 0 || c.dureza > 60 || serra && !c.key.endsWith("_tronco") || w.be(bx, by, bz) != null) continue; b = c; }
                if (b == null) { p.g = 0; continue; } p.g += forca * 0.09f / Math.max(0.2f, b.dureza); if (idade % 5 == (p.x & 3)) { w.som(serra ? Som.SERRA : Som.PASSO + b.som, bx + 0.5, by + 0.5, bz + 0.5, 0.5f, 0.75f); w.fx(Fxs.BLOCO, X + dx * 0.6, Y + dy * 0.6, Z + dz * 0.6, 3, 0.3f, 0.08f, b.id); } if (p.g >= 1) { p.g = 0; ((Maquinas.Ferramenta) p.b).agir(w, bx, by, bz, wd, forca, this); }
            } else if (Math.abs(vel) > 0.01f || f != 0) for (int i = 0; i < 2; i++) { int bx = Mth.floor(X + dx * i * 0.7), by = Mth.floor(Y - 0.3), bz = Mth.floor(Z + dz * i * 0.7); for (int h = 0; h < 2; h++) ((Maquinas.Ferramenta) p.b).agir(w, bx, by - h + 1 - 1, bz, wd, forca, this); }
        }
    }
    @Override public ItemStack guarda(ItemStack s) { for (Montagem.Peca p : baus) { if (s == null) return null; BlockEntity b = q.viva(w, p); if (b != null && b.inv() != null) s = Rubrita.inserir(b, s, 1); } if (s != null && s.n > 0) { double[] o = new double[3]; local(0, 0.6, q.z1 + 1.2, o); w.soltar(s, o[0], o[1], o[2]); } return null; }
    @Override public ItemStack semente() { for (Montagem.Peca p : baus) { BlockEntity b = q.viva(w, p); ItemStack s = b == null ? null : Maquinas.tirarSemente(b.inv()); if (s != null) return s; } return null; }

    // ------------------------------------------------------------------ interação
    /** Qual peça o raio atinge; o índice vem em Raio.x. */
    @Override public World.Raio acerta(double ox, double oy, double oz, double dx, double dy, double dz) {
        double[] v = {-larg * 0.75, 0, -larg * 0.75, larg * 0.75, alt + 0.2, larg * 0.75}; if (World.caixa(ox, oy, oz, dx, dy, dz, v, 0, x, y, z) == null) return null; double a = yaw * Math.PI / 180, c = Math.cos(a), s = Math.sin(a), rx = ox - x, rz = oz - z, X = rx * c + rz * s, Z = rz * c - rx * s, Y = oy - y - base - desn, ex = dx * c + dz * s, ez = dz * c - dx * s; World.Raio m = null; BoxList bl = new BoxList();
        for (int i = 0; i < q.l.size(); i++) { Montagem.Peca p = q.l.get(i); bl.clear(); if (p.b.solido) p.b.caixas(q, p.x, p.y, p.z, p.meta, bl); if (bl.n == 0) bl.add(0, 0, 0, 1, 1, 1); for (int k = 0; k < bl.n; k++) { World.Raio r = World.caixa(X + 0.5, Y + 0.5, Z + 0.5, ex, dy, ez, bl.v, k * 6, p.x, p.y, p.z); if (r != null && (m == null || r.dist < m.dist)) { m = r; r.x = i; } } } if (m != null) { m.px = ox + dx * m.dist; m.py = oy + dy * m.dist; m.pz = oz + dz * m.dist; } return m;
    }
    @Override public boolean porPartes() { return true; }
    /** Há alguma peça neste lugar do mundo? */
    public boolean ocupa(int X, int Y, int Z) { double r = larg * 0.75 + 1; if (Math.abs(X + 0.5 - x) > r || Math.abs(Z + 0.5 - z) > r || Y + 1 < y || Y > y + alt) return false; BoxList l = new BoxList(); caixas(X + 0.03, Y + 0.03, Z + 0.03, X + 0.97, Y + 0.97, Z + 0.97, l); return l.n > 0; }
    /** Agachar já basta para sair? (no ar, quem pilota desce) */
    public boolean podeSair(Player p) { return !voando || piloto() != p; }
    /** Tem como subir e descer? */
    public boolean voa() { int c = classe(); return c == BALAO || c == HELI || c == AVIAO; }
    public Montagem.Peca peca(int i) { return i >= 0 && i < q.l.size() ? q.l.get(i) : null; }
    @Override public boolean interagir(final Player p) {
        ItemStack s = p.naMao(); Montagem.Peca a = peca(p.pecaAlvo); if (s != null && s.item.key.equals("chave")) { String e = desfazer(p); if (e != null) w.aviso(p, e); return true; }
        if (s != null && s.item.combustivel > 0 && combMax > 0) { if (comb >= combMax) w.aviso(p, "O tanque está cheio"); else { comb = Math.min(combMax, comb + s.item.combustivel * 2); Veiculos.abastecer(p, s); w.som(Som.FORNALHA, x, y, z, 0.8f, 1); w.aviso(p, "Combustível: " + Veiculos.tempo(comb / Math.max(1, nComb))); } return true; }
        if (s != null && s.item.energiaMax > 0 && enMax > 0 && Item.energia(s) > 0 && en < enMax) { int k = Math.min(Item.energia(s), enMax - en); Item.gastaEnergia(s, k); en += k; p.inv.mudar(); w.som(Som.CHOQUE, x, y, z, 0.6f, 1.4f); w.aviso(p, "Energia: " + en / 1000 + "k de " + enMax / 1000 + "k E"); return true; }
        if (a != null && baus.contains(a) && !p.agachado) { BlockEntity b = q.viva(w, a); Inv i = b.inv(); com.triolevelup.sementerra.menu.Menus.bau(p, i, a.b.nome + " a bordo", 9, Math.min(6, i.size() / 9), this); w.som(Som.BAU_ABRE, x, y, z, 0.6f, 1); return true; }
        if (p.agachado || p.montaria == this || assentos.isEmpty()) return false; if (!sentar(p, a == null ? -1 : assentos.indexOf(a))) { w.aviso(p, "Todos os lugares estão ocupados"); return true; } int l = lugarDe(p); w.som(Som.CLIQUE, x, y, z, 0.5f, 0.9f); int cl = classe(); w.aviso(p, l != 0 ? "Você é passageiro" : cl == BALAO || cl == HELI ? "Pular sobe · agachar desce · agachar no chão sai" : cl == AVIAO ? "Acelere e segure pular para decolar" : "Frente e trás aceleram · agachar sai"); return true;
    }
    /** Volta a ser construção. Devolve o motivo se não couber. */
    public String desfazer(Player p) {
        if (Math.abs(vel) > 0.08f) return "Pare o veículo primeiro"; int k = Math.round(Mth.wrap(yaw) / 90) & 3; int ox = Mth.floor(x), oz = Mth.floor(z), oy = Mth.floor(y + base + 0.05); int[] m = null; int mc = Integer.MAX_VALUE; for (int h = 0; h <= 2; h++) for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { int c = conflitos(ox + a, oy + h, oz + b, k) * 100 + Math.abs(a) + Math.abs(b) + h * 2; if (c < mc) { mc = c; m = new int[]{ox + a, oy + h, oz + b}; } } if (mc >= 100) return "Não há espaço para desmontar aqui";
        for (Entity e : new ArrayList<Entity>(passageiros)) e.desmontar(); guardarReservas(); for (Montagem.Peca e : q.l) if (e.viva != null) { e.be = new Data(); e.viva.salvar(e.be); } morta = true; q.devolver(w, m[0], m[1], m[2], k); Veiculos.lembrar(w, m[0], m[1], m[2], q, k); w.som(Som.BIGORNA, x, y, z, 0.7f, 1.2f); w.fx(Fxs.FUMACA, x, y + 0.5, z, 14, larg * 0.4f, 0.03f, 0); return null;
    }
    private int conflitos(int X, int Y, int Z, int k) { int n = 0; for (Montagem.Peca p : q.l) { int[] r = Montagem.girar(p.x, p.z, k); int h = Y + p.y; if (h < 1 || h > 254) { n++; continue; } Block b = w.bloco(X + r[0], h, Z + r[1]); if (!b.ar() && !b.substituivel && !b.liquido) n++; } return n; }
    private void guardarReservas() { int c = comb, e = en; for (Montagem.Peca p : tanques) { if (p.be == null) p.be = new Data(); if (p.b.key.equals("motor_tracao")) { int k = Math.min(400000, e); p.be.put("en", k); e -= k; } else { int k = Math.min(48000, c); p.be.put("en", k); c -= k; } } }
    @Override public boolean ferir(float d, Entity a, String c) { if (a instanceof Player && ((Player) a).criativo() && ((Player) a).agachado) { morrer(); return true; } return false; }

    // ------------------------------------------------------------------ dados
    @Override public void salvar(Data d) { super.salvar(d); guardarReservas(); d.put("q", q.salvar(false)).put("voa", voando); }
    @Override public void carregar(Data d) { super.carregar(d); q = Montagem.ler(d.data("q")); voando = d.b("voa"); if (q.l.isEmpty()) { morta = true; return; } preparar(); vel = 0; vx = vz = 0; girarCaixas(yaw); }
    @Override public void escreverNasce(Buf b) { q.salvar(true).write(b); }
    @Override public void lerNasce(Buf b) { q = Montagem.ler(Data.read(b)); preparar(); }
    @Override public void escreverEstado(Buf b) { super.escreverEstado(b); b.b((ligado ? 1 : 0) | (voando ? 2 : 0) | (naguando ? 4 : 0) | (noChao ? 8 : 0) | (piloto() != null ? 16 : 0)).b(Math.round(volante * 100)).s((int) (Mth.wrap(yaw) * 182.04f)).b(combMax == 0 ? 0 : (int) Math.ceil(comb * 100.0 / combMax)).b(enMax == 0 ? 0 : (int) Math.ceil(en * 100.0 / enMax)).b(lugares.size()); for (int[] l : lugares) b.vi(l[0]).b(l[1]); }
    private float yawFino; private boolean temFino; public int pComb, pEn; public boolean comPiloto;
    @Override public void lerEstado(Buf b) { super.lerEstado(b); int f = b.b(); ligado = (f & 1) != 0; voando = (f & 2) != 0; naguando = (f & 4) != 0; noChao = (f & 8) != 0; comPiloto = (f & 16) != 0; volante = b.b() / 100f; yawFino = b.s() / 182.04f; if (!temFino) { yaw = pyaw = yawFino; girarCaixas(yaw); } temFino = true; ayaw = yawFino; passosInterp = Math.max(passosInterp, 2); pComb = b.b(); pEn = b.b(); int n = b.b(); lugares.clear(); for (int i = 0; i < n; i++) lugares.add(new int[]{b.vi(), b.b()}); }
    @Override public void alvoRede(double X, double Y, double Z, float yw, float pt) { super.alvoRede(X, Y, Z, temFino ? yawFino : yw, pt); }

    // ------------------------------------------------------------------ cliente
    @Override public void tickCliente() {
        Player eu = null; for (Player p : w.jogadores()) if (p instanceof com.triolevelup.sementerra.client.Eu) eu = p; boolean leva = eu != null && eu.montaria == null && !eu.voando && !eu.espectador() && sobre(eu); if (leva) bordo = 14; else if (bordo > 0) { bordo--; leva = eu != null && eu.montaria == null && !eu.voando && dentro(eu) && !eu.noChao; if (!leva) bordo = 0; } boolean pisa = bordo == 14;
        double ox = x, oy = y, oz = z; float oyaw = yaw; super.tickCliente(); girarCaixas(yaw); if (leva && (x != ox || y != oy || z != oz || yaw != oyaw)) levar(eu, ox, oy, oz, oyaw, pisa); else if (eu != null && eu.montaria == null && (x != ox || z != oz) && !eu.espectador() && bate(eu)) { eu.x += (x - ox) * 1.2; eu.z += (z - oz) * 1.2; }
        double a = yaw * Math.PI / 180, dx = x - ox, dz = z - oz, v = dx * Math.sin(a) - dz * Math.cos(a); vel = (float) v; velMedia += (vel - velMedia) * 0.25f; pRodado = rodado; rodado += v; pIncl = incl; pRol = rol; pDesn = desn; pVira = vira; vira += (volante - vira) * 0.5f; vHelice += ((ligado && comPiloto || voando ? voando ? 57 : naguando || Math.abs(v) > 0.03 ? 44 : 26 : 0) - vHelice) * 0.08f; pHelice = helice; helice += vHelice; if (helice > 36000) { helice -= 36000; pHelice -= 36000; } float ai = 0, ar = 0, ad = 0;
        if (rodas.size() > 1 && noChao && !voando) { float hf = chao(0, eixoF), ht = chao(0, eixoT), e = chao(-bitola, meioZ), d = chao(bitola, meioZ); if (eixoT - eixoF > 0.5f) ai = (float) Math.toDegrees(Math.atan2(hf - ht, eixoT - eixoF)); ar = (float) Math.toDegrees(Math.atan2(e - d, bitola * 2)) * -1; ai = Mth.clamp(ai, -24, 24); ar = Mth.clamp(ar, -16, 16) + volante * (float) v * 7; ad = Math.min(0, (hf + ht) / 2) * 0.8f; ai += Mth.clamp((float) (v - pv) * 60, -4, 4); if (Math.abs(y - oy) > 0.1) desn -= (float) (y - oy) * 0.8f; }
        else if (voando) { int c = classe(); double dy = y - oy; if (c == HELI) { ai = Mth.clamp((float) -v * 38, -16, 14); ar = -volante * 12; } else if (c == AVIAO) { ai = Mth.clamp((float) Math.toDegrees(Math.atan2(dy, Math.max(0.2, v))) * 0.8f, -26, 26); ar = -volante * 26; } else { ai = Mth.clamp((float) dy * 40, -5, 5); ar = -volante * 3 + Mth.sin(idade * 0.05f) * 0.8f; } } else if (naguando) { ai = Mth.clamp((float) v * 14, -6, 7) + Mth.sin(idade * 0.09f) * 1.1f; ar = Mth.sin(idade * 0.07f + 1) * 1.6f + volante * (float) v * 9; ad = Mth.sin(idade * 0.08f) * 0.04f; } pv = v;
        incl += (ai - incl) * 0.24f; rol += (ar - rol) * 0.2f; desn += (ad - desn) * 0.3f; if (!passageiros.isEmpty()) posicionarPassageiros();
    }
    private int bordo; private double pv; public float velMedia;
    private boolean bate(Entity e) { double r = e.larg / 2 + meia; for (int i = 0; i < cx.length; i++) if (Math.abs(e.x - x - cx[i]) < r && Math.abs(e.z - z - cz[i]) < r && e.y + e.alt > y + col[i * 4 + 2] && e.y < y + col[i * 4 + 3] - 0.15) return true; return false; }
    /** Altura do chão sob um ponto, em relação a y. */
    private float chao(float lx, float lz) { double a = yaw * Math.PI / 180, X = x + lx * Math.cos(a) - lz * Math.sin(a), Z = z + lx * Math.sin(a) + lz * Math.cos(a); int bx = Mth.floor(X), bz = Mth.floor(Z), y0 = Mth.floor(y + 1.05); for (int Y = y0; Y >= y0 - 3; Y--) { Block b = w.bloco(bx, Y, bz); if (b.solido) return Mth.clamp((float) (Y + 1 - y), -1.2f, 1.1f); } return -1.2f; }
    @Override public boolean persiste() { return !q.l.isEmpty(); }
}
