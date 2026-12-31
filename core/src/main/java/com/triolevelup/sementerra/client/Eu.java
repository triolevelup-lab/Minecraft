package com.triolevelup.sementerra.client;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Colocar;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.Msg;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;

/** O jogador deste aparelho: física local (sem atraso), mineração, colocação e envio das ações ao servidor. */
public final class Eu extends Player {
    private final Cliente cli; public final Controles ct = new Controles();
    /** Número da última posição imposta pelo servidor. */
    int tp;
    /** Quanto o veículo (em que se está ou se pisa) girou neste tick: a câmera suaviza. */
    public float giroMont; private int duploSai; private boolean agachava;
    public boolean jato; private int esperaPulo, esperaUso, esperaCava, duploPulo, duploFrente, impulso; /** Ticks de empurrão de um foguete durante o voo. */ public int foguete; private boolean pulava, andava;
    /** Mineração em andamento: bloco e fração 0..1. */
    public int dX, dY = -1, dZ; public float dProg; private int dFace;
    /** O que está na mira agora (bloco ou entidade). */
    public World.Raio mira;
    /** Suavização da altura ao subir degraus e do balanço da câmera. */
    public float degrau, pDegrau, balanco, pBalanco, balancoF, pBalancoF;

    Eu(Cliente c) { cli = c; }

    // ------------------------------------------------------------------ um passo
    @Override public void tick() {
        super.tick(); giroMont = 0; pDegrau = degrau; pBalanco = balanco; pBalancoF = balancoF; degrau *= 0.6f; if (recarga < 200) recarga++; if (!w.carregado(bx(), bz()) || vida <= 0) { vx = vy = vz = 0; passar(); return; }
        controle(); double ox = x, oy = y, oz = z;
        if (montaria != null) { voando = planando = jato = false; naAgua = false; if (duploSai > 0) duploSai--; if (!(montaria instanceof com.triolevelup.sementerra.entity.Veiculo)) { if (agachado && idade % 4 == 0) cli.manda(Conn.msg(Msg.DESMONTA)); } else if (agachado && !agachava) { if (duploSai > 0 || ((com.triolevelup.sementerra.entity.Veiculo) montaria).podeSair(this)) cli.manda(Conn.msg(Msg.DESMONTA)); duploSai = 8; } }
        else if (espectador() || voando) voar(); else if (planando) planar(); else { andarNormal(); }
        double dx = x - ox, dz = z - oz; float v = noChao ? (float) Math.min(0.14, Math.sqrt(dx * dx + dz * dz) * 0.62) : 0; balanco += (v - balanco) * 0.4f; balancoF += (float) Math.sqrt(dx * dx + dz * dz) * 0.6f; if (noChao && y - oy > 0.01 && y - oy <= 0.7 && montaria == null) { degrau += (float) (y - oy); pDegrau += (float) (y - oy); }
        agachava = agachado; mirar(); acoes(); passar();
    }

    private void controle() {
        boolean preso = dormindo > 0; if (preso) { dormindo++; if (ct.cliquePulo > 0 || ct.agachar && dormindo > 9) cli.levantar(); ct.cliquePulo = 0; } andaF = preso ? 0 : ct.frente; andaL = preso ? 0 : ct.lado; pulo = ct.pulo && !preso; agachado = ct.agachar && !espectador() && !preso && !voando; if (agachado != quisAgachar && !agachado && montaria == null && !voando && !w.livre(x - 0.3, y + 1.4, z - 0.3, x + 0.3, y + 1.8, z + 0.3)) agachado = true; quisAgachar = agachado; alt = agachado || planando ? planando ? 0.7f : 1.5f : 1.8f;
        boolean frente = andaF > 0.7f; if (duploFrente > 0) duploFrente--; if (frente && !andava) { if (duploFrente > 0) correndo = true; else duploFrente = 7; } andava = frente; if (ct.correr && frente) correndo = true; if (!frente || agachado || colH && !naAgua && !voando || usando > 0 || fome <= 6 && modo == SOBREVIVENCIA || tem(Fx.CEGUEIRA)) correndo = false;
        boolean novo = pulo && !pulava; pulava = pulo; if (ct.cliquePulo > 0) { novo = true; ct.cliquePulo = 0; guardaPulo = 5; } if (duploPulo > 0) duploPulo--; if (impulso > 0) impulso--;
        if (novo) { if ((modo == CRIATIVO || tem(Fx.VOO)) && montaria == null) { if (duploPulo > 0) { voando = !voando; duploPulo = 0; if (voando) vy = 0; } else duploPulo = 7; } Item p = armadura[2] == null ? null : armadura[2].item; if (!voando && !noChao && montaria == null && p != null && !naAgua) { boolean a = p.key.equals("asas_estelares"); if (a || p.key.equals("planador")) { if (!planando) { planando = true; } else if (a && impulso == 0) { impulso = 40; float c = Mth.cos(pitch * Mth.RAD); vx += Mth.sin(yaw * Mth.RAD) * c * 0.9; vy += -Mth.sin(pitch * Mth.RAD) * 0.9 + 0.1; vz -= Mth.cos(yaw * Mth.RAD) * c * 0.9; cli.palco.som(Som.ASA, x, y + 1, z, 0.8f, 1); } } } }
        if (voando || planando || preso) guardaPulo = 0; else if (guardaPulo > 0 && (--guardaPulo == 4 || noChao)) { pulo = true; if (noChao) guardaPulo = 0; }
        if (espectador()) { voando = true; semColisao = true; } else semColisao = false; if (planando && (noChao || naAgua || montaria != null || armadura[2] == null)) planando = false; if (voando && !espectador() && (noChao || modo == SOBREVIVENCIA && !tem(Fx.VOO))) voando = false;
    }
    private boolean quisAgachar; /** Um toque no botão de pular vale mesmo que dure menos que um passo do jogo, ou que venha um instante antes de tocar o chão. */ private int guardaPulo;

    private void andarNormal() {
        velocidade = 0.1f * (correndo ? 1.3f : 1) * (agachado && noChao ? 0.35f : 1) * (usando > 0 && !naAgua ? 0.4f : 1); if (esperaPulo > 0) esperaPulo--; if (!pulo) esperaPulo = 0; boolean ch = noChao, teia = naTeia;
        if (noChao && !naAgua && !naLava) { if (pulo && esperaPulo == 0) { pular(); esperaPulo = 10; } else if (ct.autoPulo && colH && (Math.abs(andaF) + Math.abs(andaL) > 0.2f) && !agachado && degrauAFrente()) { pular(); esperaPulo = 6; } }
        jato = false; if (pulo && !noChao && armadura[2] != null && armadura[2].item.key.equals("mochila_jato") && vy < 0.3 && (criativo() || Item.energia(armadura[2]) >= 40)) { jato = true; vy = Math.min(0.42, vy + 0.13); float s = Mth.sin(yaw * Mth.RAD), c = Mth.cos(yaw * Mth.RAD); vx += (andaF * s + andaL * c) * 0.03; vz += (-andaF * c + andaL * s) * 0.03; queda = 0; if (idade % 2 == 0) cli.palco.fx(Fxs.CHAMA, x - s * 0.3, y + 0.5, z + c * 0.3, 2, 0.1f, -0.1f, 0); }
        andar(); if (ch && !noChao && teia) vy = Math.min(vy, 0);
    }
    @Override protected float forcaPulo() { return armadura[0] != null && armadura[0].item.key.equals("botas_mola") ? 0.62f : 0.42f; }
    /** O que barra o caminho tem até um bloco de altura e espaço em cima? */
    private boolean degrauAFrente() { float s = Mth.sin(yaw * Mth.RAD), c = Mth.cos(yaw * Mth.RAD); double dx = andaF * s + andaL * c, dz = -andaF * c + andaL * s, n = Math.max(0.01, Math.sqrt(dx * dx + dz * dz)); dx = dx / n * 0.35; dz = dz / n * 0.35; return !w.livre(x + dx - 0.29, y + 0.61, z + dz - 0.29, x + dx + 0.29, y + 0.99, z + dz + 0.29) && w.livre(x + dx - 0.29, y + 1.01, z + dz - 0.29, x + dx + 0.29, y + 1.01 + alt, z + dz + 0.29) && w.livre(x - 0.29, y + alt, z - 0.29, x + 0.29, y + alt + 1, z + 0.29); }

    private void voar() {
        float f = andaF, l = andaL, n = Mth.sqrt(f * f + l * l); if (n > 1) { f /= n; l /= n; } float s = Mth.sin(yaw * Mth.RAD), c = Mth.cos(yaw * Mth.RAD), k = (espectador() ? 0.09f : 0.05f) * (correndo ? 2.2f : 1); vx += (f * s + l * c) * k; vz += (-f * c + l * s) * k; if (pulo) vy += 0.15 * (espectador() ? 1.4 : 1); if (ct.agachar) vy -= 0.15 * (espectador() ? 1.4 : 1);
        mover(vx, vy, vz); vx *= 0.91; vz *= 0.91; vy *= 0.6; queda = 0; if (semColisao) noChao = false;
    }
    private void planar() {
        double ps = pitch * Mth.RAD, cp = Math.cos(ps), lx = Mth.sin(yaw * Mth.RAD) * cp, lz = -Mth.cos(yaw * Mth.RAD) * cp, h = Math.sqrt(vx * vx + vz * vz), g = 0.08 * w.dim.gravidade; boolean estelar = armadura[2] != null && armadura[2].item.key.equals("asas_estelares"); vy += -g + cp * cp * g * (estelar ? 0.8 : 0.72);
        if (vy < 0 && cp > 0.01) { double q = vy * -0.1 * cp * cp; vy += q; vx += lx * q / cp; vz += lz * q / cp; } if (ps < 0 && cp > 0.01) { double q = h * -Math.sin(ps) * 0.04; vy += q * 3.2; vx -= lx * q / cp; vz -= lz * q / cp; } if (cp > 0.01) { vx += (lx / cp * h - vx) * 0.1; vz += (lz / cp * h - vz) * 0.1; }
        if (foguete > 0) { foguete--; double ly = -Math.sin(ps); vx += lx * 0.1 + (lx * 1.6 - vx) * 0.3; vy += ly * 0.1 + (ly * 1.6 - vy) * 0.3; vz += lz * 0.1 + (lz * 1.6 - vz) * 0.3; }
        double k = estelar ? 0.994 : 0.985; vx *= k; vz *= k; vy *= 0.98; mover(vx, vy, vz); queda = 0; if (noChao) planando = false;
    }
    @Override public void desmontar() { if (montaria == null) return; montaria.passageiros.remove(this); montaria = null; queda = 0; }

    // ------------------------------------------------------------------ mira e ações
    /** Direção da mira: a do olhar ou a do dedo. */
    public double[] direcao() { if (ct.raioLivre) return new double[]{ct.rx, ct.ry, ct.rz}; float c = Mth.cos(pitch * Mth.RAD); return new double[]{Mth.sin(yaw * Mth.RAD) * c, -Mth.sin(pitch * Mth.RAD), -Mth.cos(yaw * Mth.RAD) * c}; }
    public void mirar() {
        World.Raio m = busca(direcao(), false); Living a = ct.alvo; if (a != null && (m == null || m.ent != a)) { World.Raio q = new World.Raio(); double r = a.larg / 2, ey = y + olhos(); q.ent = a; q.px = Mth.clamp(x, a.x - r, a.x + r); q.py = Mth.clamp(ey, a.y, a.y + a.alt); q.pz = Mth.clamp(z, a.z - r, a.z + r); q.dist = Math.sqrt(Mth.sq(q.px - x) + Mth.sq(q.py - ey) + Mth.sq(q.pz - z)); if (!a.morta && a.w == w && q.dist <= Math.max(alcanceGolpe(), 4.4) + 0.3) m = q; }
        mira = m;
    }
    /** A criatura debaixo do dedo. Dedo é gordo: um monstro vale até quando o toque cai um pouco ao lado dele. */
    public Living sob(float rx, float ry, float rz) { double[] d = {rx, ry, rz}; World.Raio m = busca(d, false); if (m == null || m.ent == null) m = busca(d, true); return m != null && m.ent instanceof Living ? (Living) m.ent : null; }
    /** O que está na direção d. "folga" procura só monstros, com uma margem que cresce com a distância. */
    private World.Raio busca(double[] d, boolean folga) {
        double ex = x, ey = y + olhos(), ez = z; World.Raio m = w.raio(ex, ey, ez, d[0], d[1], d[2], alcance(), false); double max = m == null ? alcance() : m.dist, lim = alcanceGolpe(); Entity a = null; double md = 1e9; World.Raio mr = null; double[] v = new double[6];
        for (int i = 0; i < w.entidades.size(); i++) { Entity e = w.entidades.get(i); if (e.porPartes() && !e.morta) { World.Raio q = e.acerta(ex, ey, ez, d[0], d[1], d[2]); if (q != null && q.dist <= max && q.dist <= Math.max(lim, 4.4) && q.dist < md) { md = q.dist; a = e; mr = q; } continue; } if (e == this || e == montaria || e.montaria == this || !e.clicavel() || e.morta || e.dist2(this) > 900 || e instanceof Player && ((Player) e).espectador() || folga && !(e instanceof Mob && ((Mob) e).indole == Species.HOSTIL)) continue; double g = folga ? Math.sqrt(e.dist2(this)) * 0.055 : 0, r = e.larg / 2 + 0.08 + g; v[0] = -r; v[1] = -0.05 - g; v[2] = -r; v[3] = r; v[4] = e.alt + 0.08 + g; v[5] = r; World.Raio q = World.caixa(ex, ey, ez, d[0], d[1], d[2], v, 0, e.x, e.y, e.z); if (q == null || q.dist > max || q.dist > Math.max(lim, 4.4) || q.dist >= md) continue; md = q.dist; a = e; mr = q; }
        if (a != null) { mr.ent = a; m = mr; } return m;
    }

    private void acoes() {
        if (esperaUso > 0) esperaUso--; if (esperaCava > 0) esperaCava--; if (dormindo > 0) { ct.cliqueAtaque = ct.cliqueUso = 0; return; }
        if (ct.cliqueAtaque > 0) { ct.cliqueAtaque = 0; if (usando == 0) clicou(); } else if (ct.atacar && usando == 0) { if (mira != null && mira.ent == null) cavar(); else desistir(); } else desistir();
        if (ct.cliqueUso > 0) { ct.cliqueUso = 0; usar(); } else if (ct.usar && esperaUso == 0 && usando == 0) usar(); ct.alvo = null;
        if (usando > 0) { usando++; ItemStack st = comeSeg ? segunda.get(0) : naMao(); if (st == null && !bloqueando) usando = 0; else if (!ct.usar) { cli.manda(Conn.msg(Msg.PARA)); usando = 0; bloqueando = false; } else if (!bloqueando && !st.item.aoSoltar && usando >= st.item.duracao + 1) { usando = 0; esperaUso = 4; } }
    }
    private boolean comeSeg;

    private void clicou() {
        golpear(); if (mira != null && mira.ent != null) { cli.manda(Conn.msg(Msg.GOLPE).vi(mira.ent.eid)); recarga = 0; if (correndo && carga() > 0.9f) correndo = false; return; }
        if (mira == null) { cli.manda(Conn.msg(Msg.GOLPE).vi(0)); recarga = 0; return; } esperaCava = 0; cavar();
    }

    private void desistir() { if (dY < 0) return; cli.manda(Conn.msg(Msg.CAVA).b(2).i(dX).b(dY).i(dZ).b(dFace)); dY = -1; dProg = 0; }
    private void cavar() {
        if (espectador() || mira == null || mira.ent != null) { desistir(); return; } int X = mira.x, Y = mira.y, Z = mira.z; Block b = w.bloco(X, Y, Z); if (b.ar()) return;
        if (X != dX || Y != dY || Z != dZ) {
            if (esperaCava > 0) return; desistir(); if (criativo() && naMao() != null && naMao().item.ferramenta == com.triolevelup.sementerra.item.Tool.ESPADA && !b.key.equals("teia")) { esperaCava = 8; return; } dX = X; dY = Y; dZ = Z; dFace = mira.face; dProg = 0; cli.manda(Conn.msg(Msg.CAVA).b(0).i(X).b(Y).i(Z).b(dFace)); golpear(); if (quebra(b) >= 1) { quebrei(b); esperaCava = criativo() ? 5 : 1; } return;
        }
        dProg += quebra(b); if (!golpeando) golpear(); if (idade % 4 == 0) { cli.palco.som(Som.PASSO + b.som, X + 0.5, Y + 0.5, Z + 0.5, 0.35f, 0.6f); } if (idade % 2 == 0) cli.palco.fx(Fxs.BLOCO, mira.px + com.triolevelup.sementerra.util.Dir.X[mira.face] * 0.06, mira.py + com.triolevelup.sementerra.util.Dir.Y[mira.face] * 0.06, mira.pz + com.triolevelup.sementerra.util.Dir.Z[mira.face] * 0.06, 1, 0.12f, 0.03f, b.id | w.meta(X, Y, Z) << 16);
        if (dProg >= 1) { cli.manda(Conn.msg(Msg.CAVA).b(1).i(X).b(Y).i(Z).b(dFace)); quebrei(b); esperaCava = 5; }
    }
    /** Quebra na hora deste lado; o servidor confirma ou devolve o bloco. */
    private void quebrei(Block b) { int X = dX, Y = dY, Z = dZ, m = w.meta(X, Y, Z); dY = -1; dProg = 0; if (b.dureza < 0 && !criativo()) return; cli.palco.fx(Fxs.BLOCO, X + 0.5, Y + 0.5, Z + 0.5, 24, 0.5f, 0.08f, b.id | m << 16); cli.palco.som(Som.QUEBRA + b.som, X + 0.5, Y + 0.5, Z + 0.5, 0.9f, 0.8f + w.rng.nextFloat() * 0.2f); w.por(X, Y, Z, b.submerso ? Blocks.AGUA.id : 0, 0, false); }

    private void usar() {
        ItemStack st = naMao(), o = segunda.get(0); World.Raio m = mira; esperaUso = 4; desistir();
        if (m != null && m.ent != null) { cli.manda(Conn.msg(Msg.INTERAGE).vi(m.ent.eid).vi(m.ent.porPartes() ? m.x : 0)); golpear(); preverUso(st, o); return; }
        if (m == null) { usarNoAr(st, o); return; }
        float hx = Mth.clamp((float) (m.px - m.x), 0, 1), hy = Mth.clamp((float) (m.py - m.y), 0, 1), hz = Mth.clamp((float) (m.pz - m.z), 0, 1); Block b = w.bloco(m.x, m.y, m.z);
        // itens que miram água (balde, barco, garrafa) usam o próprio raio
        cli.manda(Conn.msg(Msg.USA).i(m.x).b(m.y).i(m.z).b(m.face).b((int) (hx * 255)).b((int) (hy * 255)).b((int) (hz * 255)).b(0)); if (espectador()) return; if (b.interativo() && !(agachado && st != null)) { golpear(); return; }
        if (st != null && st.item.bloco != null) { if (Colocar.por(w, this, st, m.x, m.y, m.z, m.face, hx, hy, hz)) { gastarMao(st); golpear(); } return; }
        if (o != null && o.item.bloco != null && (st == null || st.item.duracao == 0)) { if (Colocar.por(w, this, o, m.x, m.y, m.z, m.face, hx, hy, hz)) { if (!criativo() && --o.n <= 0) segunda.set(0, null); golpear(); } return; } preverUso(st, o);
    }
    private void usarNoAr(ItemStack st, ItemStack o) { double[] d = direcao(); float yw = (float) Math.atan2(d[0], -d[2]) * Mth.DEG, pt = (float) -Math.asin(Mth.clamp((float) d[1], -1, 1)) * Mth.DEG; cli.manda(Conn.msg(Msg.USA_AR).f(yw).f(pt)); preverUso(st, o); }
    private void preverUso(ItemStack st, ItemStack o) {
        comeSeg = false; if (espectador()) return; if (st != null) { Item i = st.item; if (i.comivel(st) && i.duracao > 0) { if (fome < 20 || i.sempreCome || criativo()) { usando = 1; return; } } else if (i.duracao > 0) { if (i.escudo || !(i instanceof com.triolevelup.sementerra.item.Tools.Arco) || i.usar(w, this, st)) { usando = 1; bloqueando = i.escudo; return; } } else if (i.vestir >= 0) return; }
        if (o != null && o.item.escudo) { usando = 1; bloqueando = true; } else if (o != null && o.item.comivel(o) && o.item.duracao > 0 && (fome < 20 || o.item.sempreCome)) { usando = 1; comeSeg = true; }
    }

    public void trocarMao(int m) { m = Math.floorMod(m, 9); if (m == mao) return; mao = m; recarga = 0; usando = 0; bloqueando = false; cli.manda(Conn.msg(Msg.MAO).b(m)); }
    @Override public void golpear() { golpeando = true; golpe = 0; pGolpe = 0; }

    // ------------------------------------------------------------------ contar ao servidor
    private double eX = 1e9, eY, eZ; private float eYaw, ePitch, eF, eL; private int eFl, eTempo;
    private void passar() {
        eTempo++;
        if (montaria != null) { int f = (pulo ? 1 : 0) | (ct.agachar ? 2 : 0) | (correndo || ct.correr ? 4 : 0); if (andaF != eF || andaL != eL || f != eFl || Math.abs(yaw - eYaw) > 0.5f || Math.abs(pitch - ePitch) > 0.5f || eTempo >= 10) { cli.manda(Conn.msg(Msg.ENTRADA).f(andaF).f(andaL).b(f).f(yaw).f(pitch)); eF = andaF; eL = andaL; eFl = f; eYaw = yaw; ePitch = pitch; eTempo = 0; } return; }
        int f = (noChao ? 1 : 0) | (agachado ? 2 : 0) | (correndo ? 4 : 0) | (voando ? 8 : 0) | (planando ? 16 : 0) | (jato ? 32 : 0); if (x == eX && y == eY && z == eZ && f == eFl && Math.abs(yaw - eYaw) < 0.3f && Math.abs(pitch - ePitch) < 0.3f && eTempo < 20) return;
        Buf b = Conn.msg(Msg.POS).vi(tp).d(x).d(y).d(z).f(yaw).f(pitch).b(f); cli.manda(b); eX = x; eY = y; eZ = z; eFl = f; eYaw = yaw; ePitch = pitch; eTempo = 0;
    }
    void impor(int id, double X, double Y, double Z, float yw, float pt) { tp = id; pos(X, Y, Z); vx = vy = vz = 0; yaw = pyaw = yw; pitch = ppitch = pt; queda = 0; eX = 1e9; planando = false; dY = -1; dProg = 0; degrau = pDegrau = 0; }
}
