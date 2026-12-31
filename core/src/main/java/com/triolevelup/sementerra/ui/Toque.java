package com.triolevelup.sementerra.ui;

import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.client.Controles;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Mth;

/** Controles para os dedos: alavanca à esquerda, câmera à direita, botões e toque direto nos blocos. */
public final class Toque {
    private final Jogo j; public boolean usado;
    private int alavanca = -1, olhar = -1, pulo = -1, desceP = -1, bate = -1, usa = -1, barra = -1; private float ax, ay, bx, by, ox, oy, ix, iy; private double iniOlhar, iniBarra, ultPulo; private boolean moveu, longo, agachado, correndo; private int slotBarra; private final float[] raio = new float[3], raioIni = new float[3];
    /** Segundo dedo do lado de olhar: enquanto um gira a câmera ou cava, o outro ainda pode dar um toque rápido. */
    private int outro = -1; private float outX, outY; private double iniOutro; private final float[] raioOutro = new float[3];
    private float cavaX, cavaY; private int raioPor;
    /** Toques à espera de um passo do jogo: um de cada vez, cada qual com o lugar e a criatura em que o dedo encostou. */
    private final java.util.ArrayDeque<Object[]> fila = new java.util.ArrayDeque<Object[]>(); private final float[] raioVale = new float[3]; private boolean pende; private Living alvoIni, alvoOutro;
    public Toque(Jogo j) { this.j = j; usado = j.plat.celular(); }
    public void soltar() { alavanca = olhar = outro = pulo = desceP = bate = usa = barra = -1; longo = pende = false; correndo = false; raioPor = 0; fila.clear(); }

    // ------------------------------------------------------------------ lugares
    private float W() { return j.p.W; } private float H() { return j.p.H; } private float t() { return 27 * j.op.botoes; }
    private float px() { return j.op.canhoto ? 10 : W() - t() * 1.25f - 10; } private float py() { return H() - t() * 1.25f - 34; }
    private float ex(float x, float w) { return j.op.canhoto ? W() - x - w : x; }
    private boolean em(float x, float y, float bx, float by, float t) { return x >= bx - 3 && y >= by - 3 && x < bx + t + 3 && y < by + t + 3; }
    private boolean voando() { return j.cli.eu.voando || j.cli.eu.espectador() || aereo(); }
    /** Pilotando algo que sobe e desce? */
    private boolean aereo() { com.triolevelup.sementerra.entity.Entity m = j.cli.eu.montaria; return m instanceof com.triolevelup.sementerra.entity.Veiculo && ((com.triolevelup.sementerra.entity.Veiculo) m).voa() && ((com.triolevelup.sementerra.entity.Veiculo) m).piloto() == j.cli.eu; }

    /** Este dedo encostou de novo sem que o aparelho avisasse que tinha saído: o papel antigo dele acabou. */
    private void esquecer(int q) { if (q == alavanca) { alavanca = -1; correndo = false; } if (q == olhar) { olhar = -1; longo = false; } if (q == outro) outro = -1; if (q == pulo) pulo = -1; if (q == desceP) desceP = -1; if (q == bate) bate = -1; if (q == usa) usa = -1; if (q == barra) barra = -1; }
    public void desce(int q, float x, float y) {
        esquecer(q); Eu eu = j.cli.eu; float W = W(), H = H(), t = t(); float hx = (int) (W / 2) - 91; if (eu.dormindo > 0 && y > H * 0.35f) { if (x > W / 2 - 58 && x < W / 2 + 58 && y > H - 68 && y < H - 30) eu.ct.cliquePulo++; return; }
        if (y > H - 27 && x > hx - 4 && x < hx + 184 && !eu.espectador()) { barra = q; slotBarra = Mth.clamp((int) ((x - hx) / 20), 0, 8); iniBarra = j.relogio; eu.trocarMao(slotBarra); return; }
        if (x >= hx + 184 && x < hx + 215 && y > H - 31 && !eu.espectador()) { j.inventario(); return; } if (y < 31 && x < 27) { j.pausar(); return; } if (y < 31 && x < 51) { j.abrir(new Telas.Fala("")); return; } if (y < 31 && x < 79) { j.cena.visao = (j.cena.visao + 1) % 3; return; } float mt = Hud.ladoMapa(H); if (j.op.minimapa && em(x, y, W - mt - 7, 3, mt + 4)) { j.abrir(new Telas.Mapa()); return; }
        if (em(x, y, px(), py(), t * 1.25f)) { pulo = q; eu.ct.cliquePulo++; return; } float dx = ex(W - t * 2.55f - 12, t), dy = H - t - 32; if (voando() || eu.montaria != null) { if (em(x, y, px() + t * 0.12f, py() - t * 1.15f, t) && voando()) { desceP = q; return; } if (eu.montaria != null && em(x, y, dx, dy, t)) { j.som2D(com.triolevelup.sementerra.audio.Som.CLIQUE, 0.4f, 1); j.cli.desmontar(); return; } } if (!voando() && eu.montaria == null && em(x, y, dx, dy, t)) { agachado = !agachado; correndo = false; return; }
        if (j.op.toqueMira) { if (em(x, y, ex(W - t * 1.1f - 10, t), py() - t * 1.25f, t)) { bate = q; eu.ct.cliqueAtaque++; double[] d = eu.direcao(); eu.ct.alvo = eu.sob((float) d[0], (float) d[1], (float) d[2]); return; } if (em(x, y, ex(W - t * 2.35f - 10, t), py() - t * 1.25f, t)) { usa = q; eu.ct.cliqueUso++; return; } }
        boolean lado = j.op.canhoto ? x > W * 0.58f : x < W * 0.42f; if (lado && y > H * 0.28f && alavanca < 0) { alavanca = q; ax = x; ay = y; bx = x; by = y; correndo = false; return; }
        if (olhar >= 0 && !moveu && !longo && faz() < 0.25) { olhar = -1; toque(raioIni, alvoIni); } // dois polegares alternando: o primeiro já valeu
        if (olhar >= 0) { outro = q; outX = x; outY = y; iniOutro = j.relogio; mirar(x, y); System.arraycopy(raio, 0, raioOutro, 0, 3); alvoOutro = eu.sob(raio[0], raio[1], raio[2]); return; }
        olhar = q; ox = ix = x; oy = iy = y; iniOlhar = -1; moveu = false; longo = false; mirar(x, y); System.arraycopy(raio, 0, raioIni, 0, 3); alvoIni = eu.sob(raio[0], raio[1], raio[2]);
    }
    /** Há quanto tempo o dedo de olhar está na tela, contado do primeiro quadro que o viu: num aparelho lento, um toque comum não pode virar "segurar". */
    private double faz() { return iniOlhar < 0 ? 0 : j.relogio - iniOlhar; }
    public void move(int q, float x, float y) {
        if (q == alavanca) { bx = x; by = y; return; } if (q == olhar) { float dx = x - ox, dy = y - oy; ox = x; oy = y; if (!moveu && Math.hypot(x - ix, y - iy) > 7) moveu = true; if (longo && !j.op.toqueMira) { cavaX = x; cavaY = y; } if (moveu || longo) { float s = 150f / H() * j.op.sens * (longo && !j.op.toqueMira ? 0.45f : 1); j.virar(dx * s, dy * s); } }
    }
    public void sobe(int q, float x, float y) {
        if (q == alavanca) { alavanca = -1; correndo = false; } if (q == pulo) pulo = -1; if (q == desceP) desceP = -1; if (q == bate) bate = -1; if (q == usa) usa = -1; if (q == barra) barra = -1;
        if (q == outro) { outro = -1; if (j.cli != null && j.relogio - iniOutro < 0.32 && Math.hypot(x - outX, y - outY) < 11) toque(raioOutro, alvoOutro); }
        if (q == olhar) { olhar = -1; if (!longo && j.cli != null && (!moveu || faz() < 0.25 && Math.hypot(x - ix, y - iy) < 13)) toque(raioIni, alvoIni); longo = false; }
    }
    /** Quantos toques rápidos valeram (para os testes automáticos). */
    public int toques;
    /** Toque rápido: bate na criatura ou usa/coloca no bloco que estava debaixo do dedo quando ele encostou. */
    private void toque(float[] r, Living a) { toques++; if (j.op.toqueMira) j.cli.eu.ct.cliqueUso++; else if (fila.size() < 4) fila.add(new Object[]{r.clone(), a}); }
    private static void raio(Controles c, float[] r) { c.raioLivre = true; c.rx = r[0]; c.ry = r[1]; c.rz = r[2]; }
    /** Faz valer o próximo toque da fila. */
    private void vale(Eu eu, Controles c) {
        Object[] q = fila.poll(); System.arraycopy((float[]) q[0], 0, raioVale, 0, 3); pende = true; raioPor = 2; raio(c, raioVale); c.alvo = (Living) q[1]; eu.mirar(); if (eu.mira != null && eu.mira.ent instanceof Living && !(amigo((Living) eu.mira.ent))) c.cliqueAtaque++; else c.cliqueUso++;
    }
    private boolean amigo(Living l) { return l instanceof com.triolevelup.sementerra.entity.Mob && (((com.triolevelup.sementerra.entity.Mob) l).indole == com.triolevelup.sementerra.entity.Species.NPC || ((com.triolevelup.sementerra.entity.Mob) l).manso || come((com.triolevelup.sementerra.entity.Mob) l)); }
    private boolean come(com.triolevelup.sementerra.entity.Mob m) { ItemStack s = j.cli.eu.naMao(); return s != null && m.indole != com.triolevelup.sementerra.entity.Species.HOSTIL && s.item.dano <= 1 && s.item.ferramenta == 0; }
    private void mirar(float x, float y) { j.cena.raio(x / W(), y / H(), W() / H(), raio); }

    /** Passa o estado dos dedos para o jogador. */
    public void aplicar(Controles c, float dt) {
        Eu eu = j.cli.eu; c.frente = c.lado = 0; if (alavanca >= 0) { float r = 26, dx = (bx - ax) / r, dy = (by - ay) / r, n = Mth.sqrt(dx * dx + dy * dy); if (n > 0.18f) { float m = Math.min(1, n); c.lado = dx / n * m; c.frente = -dy / n * m; if (c.frente > 0.75f && n > 1.45f) correndo = true; if (c.frente < 0.4f) correndo = false; } if (n > 1.9f) { ax = bx - dx / n * r * 1.9f; ay = by - dy / n * r * 1.9f; } }
        if (c.cliqueUso == 0 && c.cliqueAtaque == 0) { pende = false; c.alvo = null; if (raioPor > 0) raioPor--; if (!fila.isEmpty()) vale(eu, c); }
        c.pulo = pulo >= 0; if (voando() || eu.dormindo > 0) agachado = false; c.agachar = agachado || desceP >= 0; c.correr = correndo; c.atacar = bate >= 0; c.usar = usa >= 0; if (olhar >= 0 && iniOlhar < 0) iniOlhar = j.relogio; if (olhar >= 0 && !moveu && !longo && faz() > 0.32) { longo = true; cavaX = ox; cavaY = oy; ItemStack s = eu.naMao(); usaLongo = s != null && usoLongo(s.item) && !(cheio(eu, s) && noBloco(eu)); if (j.op.vibrar) j.plat.vibrar(12); if (!usaLongo) { c.cliqueAtaque++; if (!pende) c.alvo = alvoIni; } else c.cliqueUso++; }
        if (longo) if (usaLongo) c.usar = true; else c.atacar = true;
        if (!j.op.toqueMira) if (pende || raioPor > 0 && !longo) raio(c, raioVale); else if (longo && !usaLongo) { mirar(cavaX, cavaY); raio(c, raio); }
        if (barra >= 0 && j.relogio - iniBarra > 0.7) { barra = -1; j.cli.largarItem(true); if (j.op.vibrar) j.plat.vibrar(25); }
    }
    /** De barriga cheia, segurar o dedo num bloco cava mesmo com comida na mão. */
    private boolean cheio(Eu eu, ItemStack s) { return s.item.fome > 0 && !s.item.sempreCome && s.item.vestir < 0 && (eu.fome >= 20 || eu.criativo()); }
    private boolean noBloco(Eu eu) { if (!j.op.toqueMira) { mirar(cavaX, cavaY); raio(eu.ct, raio); eu.mirar(); } return eu.mira != null && eu.mira.ent == null; }
    private boolean usaLongo; private static boolean usoLongo(Item i) { return i.duracao > 0 || i.aoSoltar || i.escudo || i.fome > 0; }

    // ------------------------------------------------------------------ desenho
    private void botao(Pincel p, int ic, float x, float y, float t, boolean aceso, int a) { float r = t / 2; p.disco(x + r, y + r, r, aceso ? 0x5DB03C : 0x10141E, aceso ? 170 : a); p.anel(x + r, y + r, r - 0.5f, 1.2f, 0xFFFFFF, aceso ? 210 : 110); float s = Math.round(t * 0.62f); p.tile(ic, x + (t - s) / 2, y + (t - s) / 2, s, s, 0xFFFFFF, 235); }
    public void desenhar(Pincel p) {
        if (!usado || j.cli == null) return; Eu eu = j.cli.eu; float W = W(), H = H(), t = t(), hx = (int) (W / 2) - 91; if (eu.dormindo > 0) { peq(p, Icones.PAUSA, 5, 5); peq(p, Icones.FALA, 29, 5); j.ui.caixaBotao(W / 2 - 50, H - 60, 100, 22, 0x3A4660, false); p.centro("Levantar", W / 2, H - 53, 0xFFFFFF); return; } if (!eu.espectador()) { j.ui.caixaBotao(hx + 186, H - 23, 21, 21, 0x3A4660, false); p.tile(Icones.MOCHILA, hx + 188.5f, H - 20.5f, 16, 16, 0xFFFFFF, 255); }
        peq(p, Icones.PAUSA, 5, 5); peq(p, Icones.FALA, 29, 5); peq(p, Icones.CAMERA, 53, 5); float r = 26, cx = alavanca >= 0 ? ax : ex(46, 0), cy = alavanca >= 0 ? ay : H - 72; int a = alavanca >= 0 ? 110 : 60; p.disco(cx, cy, r, 0x10141E, a); p.anel(cx, cy, r, 1.4f, correndo ? 0x8AE060 : 0xFFFFFF, a + 50); float dx = 0, dy = 0; if (alavanca >= 0) { dx = bx - ax; dy = by - ay; float n = Mth.sqrt(dx * dx + dy * dy); if (n > r) { dx *= r / n; dy *= r / n; } } p.disco(cx + dx, cy + dy, 11, 0xFFFFFF, alavanca >= 0 ? 170 : 90);
        botao(p, voando() ? Icones.VOA : Icones.PULO, px(), py(), t * 1.25f, pulo >= 0, 130); float ax2 = ex(W - t * 2.55f - 12, t), ay2 = H - t - 32; if (voando()) botao(p, Icones.DESCE, px() + t * 0.12f, py() - t * 1.15f, t, desceP >= 0, 120); if (!voando() || eu.montaria != null) botao(p, eu.montaria != null ? Icones.SETA_E : Icones.DESCE, ax2, ay2, t, agachado || desceP >= 0, 120);
        if (j.op.toqueMira) { botao(p, Icones.BATE, ex(W - t * 1.1f - 10, t), py() - t * 1.25f, t, bate >= 0, 130); botao(p, Icones.USA, ex(W - t * 2.35f - 10, t), py() - t * 1.25f, t, usa >= 0, 130); }
        if (longo && !usaLongo && !j.op.toqueMira) { float f = Mth.clamp(eu.dProg, 0, 1); p.anel(cavaX, cavaY, 13, 2.4f, 0x000000, 120); int n = (int) (24 * f); for (int i = 0; i < n; i++) { float q = i * Mth.TAU / 24 - Mth.PI / 2, q2 = (i + 1) * Mth.TAU / 24 - Mth.PI / 2; p.linha(cavaX + Mth.cos(q) * 13, cavaY + Mth.sin(q) * 13, cavaX + Mth.cos(q2) * 13, cavaY + Mth.sin(q2) * 13, 2, 0xFFFFFF, 240); } }
    }
    private void peq(Pincel p, int ic, float x, float y) { p.ret(x, y, 20, 20, 0x10141E, 120); p.moldura(x, y, 20, 20, 0xFFFFFF, 60); p.tile(ic, x + 2, y + 2, 16, 16, 0xFFFFFF, 215); }
}
