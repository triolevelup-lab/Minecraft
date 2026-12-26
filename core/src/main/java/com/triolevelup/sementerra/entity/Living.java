package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;

/** Entidade com vida, efeitos, armadura e pernas. */
public abstract class Living extends Entity {
    public float vida = 20, vidaMax = 20, absorcao;
    public int invuln, tempoMorte, ar = 300;
    public final int[] efT = new int[Fx.N];
    public final byte[] efN = new byte[Fx.N];
    /** Botas, calça, peito, capacete. */
    public final ItemStack[] armadura = new ItemStack[4];
    // controle de movimento
    public float andaF, andaL, velocidade = 0.1f; public boolean pulo, agachado, correndo;
    // animação (cliente)
    public float passoFase, passoAmp, pPassoAmp, golpe, pGolpe, ferido, corpoYaw, pCorpoYaw; public boolean golpeando;
    public Living ultimoAgressor; public int tempoAgressor;
    public Player ultimoJogador; public int tempoJogador;

    // ------------------------------------------------------------------ efeitos
    public boolean tem(int f) { return efT[f] > 0; }
    public int nivel(int f) { return efT[f] > 0 ? efN[f] + 1 : 0; }
    public void efeito(int f, int ticks, int nivel) {
        if (imune(f)) return;
        if (efT[f] > 0 && efN[f] > nivel) return;
        efT[f] = Math.max(efT[f], ticks); efN[f] = (byte) nivel;
        if (f == Fx.ABSORCAO) absorcao = Math.max(absorcao, (nivel + 1) * 4);
        efeitosMudaram();
    }
    public void curarEfeitos() { java.util.Arrays.fill(efT, 0); absorcao = 0; efeitosMudaram(); }
    protected boolean imune(int f) { return false; }
    protected void efeitosMudaram() {}

    protected void tickEfeitos() {
        for (int f = 0; f < Fx.N; f++) if (efT[f] > 0) {
            int t = efT[f]--, n = efN[f];
            if (f == Fx.REGENERACAO && t % Math.max(1, 50 >> n) == 0) curar(1);
            else if (f == Fx.VENENO && t % Math.max(1, 25 >> n) == 0 && vida > 1) ferir(1, null, "magia");
            else if (f == Fx.DEFINHAR && t % Math.max(1, 40 >> n) == 0) ferir(1, null, "definhar");
            else if (f == Fx.CHOQUE && t % 20 == 0) { ferir(1 + n, null, "raio"); vx *= 0.2; vz *= 0.2; }
            else if (f == Fx.GELO && t % 40 == 0) ferir(1, null, "gelo");
            if (efT[f] == 0) { if (f == Fx.ABSORCAO) absorcao = 0; efeitosMudaram(); }
        }
    }

    public void curar(float q) { if (vida > 0 && q > 0) vida = Math.min(vidaMax, vida + q); }

    // ------------------------------------------------------------------ dano
    public int protecao() { int p = 0; for (ItemStack s : armadura) if (s != null) p += s.item.protecao; return p; }
    public float tenacidade() { float p = 0; for (ItemStack s : armadura) if (s != null) p += s.item.tenacidade; return p; }
    protected int encArmadura(String k) { int p = 0; for (ItemStack s : armadura) if (s != null) p += s.enc(k); return p; }

    /** Quanto do dano passa depois de armadura e efeitos. */
    protected float reduzir(float dano, String causa) {
        boolean ignora = causa.equals("queda") || causa.equals("fome") || causa.equals("afogamento") || causa.equals("vazio") || causa.equals("magia") || causa.equals("definhar") || causa.equals("gelo");
        if (!ignora) { float p = Math.min(24, Math.max(protecao() / 5f, protecao() - dano * 4 / (tenacidade() + 8))); dano *= 1 - Math.min(0.88f, p / 25f); }
        if (tem(Fx.RESISTENCIA) && !causa.equals("vazio")) dano *= Math.max(0, 1 - 0.2f * nivel(Fx.RESISTENCIA));
        int e = encArmadura("protecao"); if (causa.equals("queda")) e += encArmadura("pluma") * 3; if (causa.equals("fogo") || causa.equals("lava")) e += encArmadura("antifogo") * 2; if (causa.equals("explosao")) e += encArmadura("antiexplosao") * 2; if (causa.equals("flecha")) e += encArmadura("antiflecha") * 2;
        if (!causa.equals("vazio") && !causa.equals("fome")) dano *= 1 - Math.min(20, e) * 0.04f;
        return dano;
    }

    @Override public boolean ferir(float dano, Entity autor, String causa) {
        if (morta || vida <= 0 || w == null || w.cliente || dano <= 0) return false;
        if ((causa.equals("fogo") || causa.equals("lava")) && (tem(Fx.ANTIFOGO) || imuneFogo())) return false;
        if (invuln > 10 && !causa.equals("vazio")) return false;
        dano = reduzir(dano, causa);
        if (autor instanceof Living) { ultimoAgressor = (Living) autor; tempoAgressor = 100; if (autor instanceof Player) { ultimoJogador = (Player) autor; tempoJogador = 200; } }
        if (absorcao > 0) { float q = Math.min(absorcao, dano); absorcao -= q; dano -= q; }
        vida -= dano; invuln = 20; ferido = 10;
        gastarArmadura(dano, causa);
        if (tem(Fx.ESPINHOS) && autor instanceof Living && autor != this && !causa.equals("espinhos")) autor.ferir(nivel(Fx.ESPINHOS) * 2, this, "espinhos");
        if (autor != null && !causa.equals("magia")) empurrar(x - autor.x, z - autor.z, 0.4f);
        evServidor(1, (int) Math.ceil(dano));
        if (vida <= 0) { vida = 0; morreu(autor, causa); } else w.som(somDor(), x, y + alt * 0.7, z, 1f, tomVoz());
        return true;
    }

    protected void gastarArmadura(float dano, String causa) {}
    protected boolean imuneFogo() { return false; }
    protected int somDor() { return Som.DOR; }
    protected int somMorte() { return Som.MORTE; }
    protected float tomVoz() { return 0.9f + w.rng.nextFloat() * 0.2f; }

    /** Envia um evento visual para os clientes. 1 = ferido, 2 = golpe, 3 = morreu. */
    protected void evServidor(int cod, int dado) { w.evento(this, cod, dado); }

    public void empurrar(double dx, double dz, float forca) {
        double d = Math.sqrt(dx * dx + dz * dz); if (d < 1e-4) { dx = 0.01; dz = 0.01; d = 0.0142; }
        forca *= 1 - resistEmpurrao(); if (forca <= 0) return;
        vx = vx / 2 + dx / d * forca; vz = vz / 2 + dz / d * forca; if (noChao || naAgua) vy = Math.min(0.4, vy / 2 + forca); noChao = false;
    }
    protected float resistEmpurrao() { return 0; }

    protected void morreu(Entity autor, String causa) { evServidor(3, 0); w.som(somMorte(), x, y + alt * 0.7, z, 1f, tomVoz()); }

    @Override protected void caiu(double dist, Block chao) {
        if (w.cliente) return;
        double q = dist * Math.min(1, 0.4 + 0.6 * w.dim.gravidade) - 3 - nivel(Fx.SALTO);
        if (chao == Blocks.achar("feno") || chao.som == com.triolevelup.sementerra.block.Mat.LA) q *= 0.3;
        if (chao.salto > 1.2f || tem(Fx.PLUMA)) q = 0;
        if (q > 0.5) ferir((float) Math.ceil(q), null, "queda");
        if (dist > 1.5 && !chao.ar()) w.fx(com.triolevelup.sementerra.client.Fxs.BLOCO, x, y, z, (int) Math.min(30, dist * 3), 0.4f, 0.1f, chao.id);
    }

    // ------------------------------------------------------------------ andar, nadar, subir
    public boolean emEscada() { Block b = w.bloco(bx(), by(), bz()); return b.escalavel; }

    protected float multVelocidade() {
        float v = 1 + 0.2f * nivel(Fx.VELOCIDADE) - 0.15f * nivel(Fx.LENTIDAO) - (tem(Fx.GELO) ? 0.4f : 0);
        return tem(Fx.ATORDOADO) ? 0 : Math.max(0, v);
    }

    /** Aplica o controle (andaF/andaL/pulo) com a física do jogo. yaw 0 = norte. */
    protected void andar() {
        float f = andaF, l = andaL, v2 = f * f + l * l; if (v2 > 1) { float q = 1 / Mth.sqrt(v2); f *= q; l *= q; }
        float s = Mth.sin(yaw * Mth.RAD), c = Mth.cos(yaw * Mth.RAD), dx = f * s + l * c, dz = -f * c + l * s;
        double g = 0.08 * w.dim.gravidade; if (vy < 0 && tem(Fx.PLUMA)) { g = 0.01; queda = 0; }
        if (naAgua || naLava) {
            float ac = 0.02f * (naAgua ? 1 + encArmadura("nado") * 0.6f : 1) * (correndo ? 1.6f : 1) * (nadador() ? 3f : 1);
            vx += dx * ac; vz += dz * ac;
            if (pulo) vy += 0.04; else if (agachado && this instanceof Player) vy -= 0.03;
            mover(vx, vy, vz);
            double k = naAgua ? (correndo ? 0.88 : 0.82) : 0.5; vx *= k; vz *= k; vy = vy * (naAgua ? 0.8 : 0.5) - (nadador() ? 0 : g / (naAgua ? 4 : 5));
            if (colH && w.livre(x + vx - larg / 2, y + 0.6 + vy, z + vz - larg / 2, x + vx + larg / 2, y + 0.6 + vy + alt, z + vz + larg / 2) && pulo) vy = 0.3;
            return;
        }
        Block chao = Blocks.ALL[w.id(bx(), Mth.floor(y - 0.3), bz())];
        float at = noChao ? chao.atrito : 1f; if (noChao && chao.id == 0) at = 0.6f;
        float vel = velocidade * multVelocidade() * (noChao ? chao.id == 0 ? 1 : chao.velocidade : 1);
        double ac = noChao ? vel * 0.21600002 / (at * at * at) : controleAr() * (correndo ? 1.3 : 1);
        vx += dx * ac; vz += dz * ac;
        boolean esc = emEscada();
        if (esc) { vx = Mth.clamp(vx, -0.15, 0.15); vz = Mth.clamp(vz, -0.15, 0.15); queda = 0; if (vy < -0.15) vy = -0.15; if (agachado && vy < 0) vy = 0; }
        mover(vx, vy, vz);
        if (esc && (colH || pulo)) vy = 0.2;
        if (tem(Fx.LEVITAR)) { vy += (0.05 * nivel(Fx.LEVITAR) - vy) * 0.2; queda = 0; } else if (!semGravidade) vy -= g;
        vy *= 0.98; double k = at * 0.91; vx *= k; vz *= k;
    }

    protected double controleAr() { return 0.02; }
    protected boolean nadador() { return false; }
    protected float forcaPulo() { return 0.42f; }

    protected void pular() {
        Block b = Blocks.ALL[w.id(bx(), Mth.floor(y - 0.3), bz())];
        double g = w.dim.gravidade; vy = (forcaPulo() + 0.1 * nivel(Fx.SALTO)) * (b.salto < 1 ? b.salto : 1) * (g < 1 ? 1.0 : 1 / Math.sqrt(g));
        if (correndo) { vx += Mth.sin(yaw * Mth.RAD) * 0.2; vz -= Mth.cos(yaw * Mth.RAD) * 0.2; }
        noChao = false;
    }

    // ------------------------------------------------------------------ ticks
    protected void tickVida() {
        if (invuln > 0) invuln--;
        if (tempoAgressor > 0 && --tempoAgressor == 0) ultimoAgressor = null;
        if (tempoJogador > 0 && --tempoJogador == 0) ultimoJogador = null;
        tickEfeitos();
        if (naLava) { ferir(4, null, "lava"); fogo = Math.max(fogo, 200); }
        if (fogo > 0) { fogo--; if (naAgua || w.chove(bx(), by() + 1, bz())) fogo = 0; else if (fogo % 20 == 0) ferir(1, null, "fogo"); if (imuneFogo() || tem(Fx.ANTIFOGO)) fogo = 0; }
        if (y < -32) ferir(6, null, "vazio");
        Block cab = w.bloco(bx(), Mth.floor(y + olhos()), bz());
        if (cab.liquido && !respiraAgua() && !tem(Fx.RESPIRAR)) { if (--ar <= -20) { ar = 0; ferir(2, null, "afogamento"); } } else if (ar < 300) ar = Math.min(300, ar + 8);
        if (cab.cheio && cab.solido && cab.opaco && !semColisao && idade % 10 == 0 && montaria == null) ferir(1, null, "sufocar");
    }
    protected boolean respiraAgua() { return false; }

    public void animar() {
        pPassoAmp = passoAmp; pGolpe = golpe; pCorpoYaw = corpoYaw;
        double dx = x - px, dz = z - pz; float v = (float) Math.min(1, Math.sqrt(dx * dx + dz * dz) * 4);
        passoAmp += (v - passoAmp) * 0.4f; passoFase += passoAmp;
        if (golpeando) { golpe += 1 / 6f; if (golpe >= 1) { golpe = 0; pGolpe = 0; golpeando = false; } }
        if (ferido > 0) ferido--;
        float alvo = yaw; if (dx * dx + dz * dz > 0.0025) { alvo = (float) Math.atan2(dx, -dz) * Mth.DEG; if (Math.abs(Mth.wrap(alvo - yaw)) > 100) alvo += 180; }
        corpoYaw += Mth.wrap(alvo - corpoYaw) * 0.3f; float d = Mth.wrap(yaw - corpoYaw); if (d > 60) corpoYaw = yaw - 60; else if (d < -60) corpoYaw = yaw + 60;
        while (corpoYaw - pCorpoYaw > 180) pCorpoYaw += 360; while (corpoYaw - pCorpoYaw < -180) pCorpoYaw -= 360;
        if (vida <= 0) tempoMorte++; 
    }

    /** Parece estar com os pés no chão? (o cliente não recebe noChao das outras criaturas) */
    public boolean noChaoVisual() { return noChao || w != null && !w.bloco(bx(), Mth.floor(y - 0.1), bz()).ar() && !naAgua; }

    public void golpear() { golpeando = true; golpe = 0; pGolpe = 0; if (w != null && !w.cliente) evServidor(2, 0); }

    @Override public void evento(int cod, int dado) {
        if (cod == 1) { ferido = 10; } else if (cod == 2) { golpeando = true; golpe = 0; } else if (cod == 3) { vida = 0; tempoMorte = 0; }
    }

    // ------------------------------------------------------------------ dados
    @Override public void salvar(Data d) {
        super.salvar(d); d.put("vida", vida).put("ar", ar).put("abs", absorcao);
        for (int f = 0; f < Fx.N; f++) if (efT[f] > 0) d.put("ef" + f, efT[f]).put("en" + f, efN[f]);
        for (int i = 0; i < 4; i++) if (armadura[i] != null) d.put("arm" + i, armadura[i].salvar());
    }
    @Override public void carregar(Data d) {
        super.carregar(d); vida = d.f("vida", vidaMax); ar = d.i("ar", 300); absorcao = d.f("abs");
        for (int f = 0; f < Fx.N; f++) { efT[f] = d.i("ef" + f); efN[f] = (byte) d.i("en" + f); }
        for (int i = 0; i < 4; i++) armadura[i] = ItemStack.ler(d.data("arm" + i));
    }
    @Override public void escreverEstado(Buf b) {
        int fl = (fogo > 0 ? 1 : 0) | (agachado ? 2 : 0) | (correndo ? 4 : 0) | (tem(Fx.INVISIVEL) ? 8 : 0) | (tem(Fx.BRILHO) ? 16 : 0) | (tem(Fx.GELO) ? 32 : 0) | (vida <= 0 ? 64 : 0) | (tem(Fx.VENENO) ? 128 : 0);
        b.b(fl).s((int) Math.ceil(vida * 2)).s((int) (vidaMax * 2));
        for (int i = 0; i < 4; i++) b.vi(armadura[i] == null ? 0 : armadura[i].item.id + 1);
    }
    @Override public void lerEstado(Buf b) {
        int fl = b.ub(); fogo = (fl & 1) != 0 ? 40 : 0; agachado = (fl & 2) != 0; correndo = (fl & 4) != 0; efT[Fx.INVISIVEL] = (fl & 8) != 0 ? 100 : 0; efT[Fx.BRILHO] = (fl & 16) != 0 ? 100 : 0; efT[Fx.GELO] = (fl & 32) != 0 ? 100 : 0; efT[Fx.VENENO] = (fl & 128) != 0 ? 100 : 0;
        vida = b.us() / 2f; vidaMax = b.us() / 2f;
        for (int i = 0; i < 4; i++) { int id = b.vi(); if (id == 0) armadura[i] = null; else if (armadura[i] == null || armadura[i].item.id != id - 1) armadura[i] = new ItemStack(com.triolevelup.sementerra.item.Items.ALL.get(id - 1), 1); }
    }
}
