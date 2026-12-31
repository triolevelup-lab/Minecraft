package com.triolevelup.sementerra.ui;

import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.Opcoes;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Controles;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Veiculo;
import com.triolevelup.sementerra.util.Mth;
import java.util.Arrays;
import java.util.List;

/** Controle de videogame: joga como nos consoles e, nas telas, vira um ponteiro que pula de botão em botão. */
public final class Controle {
    public static final int A = 0, B = 1, X = 2, Y = 3, LB = 4, RB = 5, VOLTA = 6, INICIO = 7, L3 = 8, R3 = 9, CIMA = 10, DIR = 11, BAIXO = 12, ESQ = 13, LT = 14, RT = 15, N = 16;
    /** Alavanca esquerda (x, y), direita (x, y) e gatilhos (0 a 1), já sem a folga do centro. */
    public final float[] eixo = new float[6]; public final boolean[] b = new boolean[N]; private final boolean[] antes = new boolean[N];
    /** O último comando veio do controle? E o nome do aparelho ligado (null = nenhum). */
    public boolean usado; public String nome;
    private final Jogo j; private float px = -1, py, cheio, espera, esperaBarra; private int repete = -1, repBarra; private boolean solto, solta, gruda, primeiro, agachado, correndo; private double seguraSolta; private Tela ultima;
    public Controle(Jogo j) { this.j = j; }

    // ------------------------------------------------------------------ leitura
    /** Lê o aparelho uma vez por quadro. */
    public void ler(float dt) {
        System.arraycopy(b, 0, antes, 0, N); String n = j.plat.controle(eixo, b);
        if (n == null) { Arrays.fill(b, false); Arrays.fill(eixo, 0); if (nome != null) { nome = null; if (usado) { largar(); if (j.jogando() && j.tela() == null) j.pausar(); } } return; }
        if (nome == null) { nome = n; if (j.jogando()) j.hud.aviso("Controle conectado: " + n); }
        b[LT] = eixo[4] > (antes[LT] ? 0.2f : 0.4f); b[RT] = eixo[5] > (antes[RT] ? 0.2f : 0.4f); zona(0); zona(2); boolean m = eixo[0] != 0 || eixo[1] != 0 || eixo[2] != 0 || eixo[3] != 0; for (boolean q : b) m |= q;
        if (m && !usado && j.relogio - j.ultDedo > 0.6) { usado = true; px = -1; System.arraycopy(b, 0, antes, 0, N); j.ui.toque = false; j.ponteiro(false); }
    }
    /** Zona morta redonda: tira a folga da alavanca sem perder a precisão perto do centro. */
    private void zona(int i) { float x = eixo[i], y = eixo[i + 1], n = Mth.sqrt(x * x + y * y); if (n < 0.17f) { eixo[i] = eixo[i + 1] = 0; return; } float k = Math.min(1, (n - 0.17f) / 0.78f) / n; eixo[i] = x * k; eixo[i + 1] = y * k; }
    /** Mouse, teclado ou dedo assumiram. */
    public void largar() { if (!usado) return; usado = false; agachado = correndo = false; j.ui.controle = false; j.ui.toque = j.plat.celular(); j.ponteiro(true); }
    private boolean apertou(int i) { return b[i] && !antes[i]; } private boolean soltou(int i) { return !b[i] && antes[i]; }
    /** Ações que valem enquanto o botão está apertado. */
    public boolean segurando(int acao) { return usado && j.tela() == null && (acao == Opcoes.ZOOM ? b[DIR] : acao == Opcoes.JOGADORES && b[VOLTA]); }

    // ------------------------------------------------------------------ jogando
    private static boolean piloto(Eu eu) { return eu.montaria instanceof Veiculo && ((Veiculo) eu.montaria).piloto() == eu; }
    public void jogar(Controles c, float dt) {
        ultima = null; Eu eu = j.cli.eu; boolean dirige = piloto(eu), voa = eu.voando || eu.espectador() || dirige && ((Veiculo) eu.montaria).voa(); if (eixo[0] != 0 || eixo[1] != 0) { c.lado = eixo[0]; c.frente = -eixo[1]; } if (dirige && Math.abs(eixo[5] - eixo[4]) > 0.06f) c.frente = eixo[5] - eixo[4];
        if (apertou(L3)) correndo = !correndo; if (c.frente < 0.35f) correndo = false; c.correr |= correndo; c.pulo |= b[A]; if (apertou(A)) c.cliquePulo++; if (eu.dormindo > 0) { if (apertou(B)) c.cliquePulo++; agachado = false; return; }
        if (voa || eu.montaria != null) agachado = false; if (voa) c.agachar |= b[B]; else if (eu.montaria != null) { if (apertou(B)) { j.cli.desmontar(); return; } } else { if (apertou(B)) agachado = !agachado; c.agachar |= agachado; } if (apertou(R3)) { if (eu.montaria != null) { j.cli.desmontar(); return; } j.fazer(Opcoes.PEGA); }
        if (!dirige) { if (apertou(RT)) c.cliqueAtaque++; if (apertou(LT)) c.cliqueUso++; c.atacar |= b[RT]; c.usar |= b[LT]; }
        int d = (b[RB] ? 1 : 0) - (b[LB] ? 1 : 0); if (d != repBarra) { repBarra = d; esperaBarra = 0.34f; if (d != 0) barra(eu, d); } else if (d != 0 && (esperaBarra -= dt) <= 0) { esperaBarra = 0.1f; barra(eu, d); }
        float x = eixo[2], y = eixo[3], n = Mth.sqrt(x * x + y * y); if (n > 0) { cheio = n > 0.96f ? Math.min(1, cheio + dt * 2.2f) : 0; float s = n * j.op.sensCtl * (1 + cheio * 0.7f) * (j.cena.zoomAlvo < 1 ? 0.35f : 1) * (eu.mira != null && eu.mira.ent instanceof Living ? 0.62f : 1) * dt; j.virar(x * s * 215, y * s * 145); } else cheio = 0;
        if (apertou(BAIXO)) { seguraSolta = j.relogio; } else if (soltou(BAIXO) && seguraSolta > 0) { seguraSolta = 0; j.cli.largarItem(false); } else if (b[BAIXO] && seguraSolta > 0 && j.relogio - seguraSolta > 0.55) { seguraSolta = 0; j.cli.largarItem(true); }
        if (apertou(X)) j.fazer(Opcoes.TROCA); if (apertou(CIMA)) j.fazer(Opcoes.VISAO); if (apertou(Y)) j.fazer(Opcoes.INVENTARIO); else if (apertou(ESQ)) j.fazer(Opcoes.MAPA); else if (apertou(INICIO)) j.pausar(); else if (soltou(VOLTA) && volta < 0.35f) j.fazer(Opcoes.FALA); volta = b[VOLTA] ? volta + dt : 0;
    }
    private float volta;
    private void barra(Eu eu, int d) { eu.trocarMao(Math.floorMod(eu.mao + d, 9)); }

    // ------------------------------------------------------------------ telas
    /** Move o ponteiro e transforma os botões em cliques. L, A = tamanho da tela em pixels; E = pixels por ponto da interface. */
    public void telas(Ui u, Tela t, float E, int L, int A, float dt) {
        u.controle = true; boolean nova = t != ultima; if (px < 0 || nova) { if (px < 0) { px = L / 2f; py = A / 2f; } u.semAlvos(); System.arraycopy(b, 0, antes, 0, N); ultima = t; gruda = primeiro = true; repete = -2; if (t instanceof TelaMenu || t instanceof Telas.Fala || t instanceof Telas.Mapa) primeiro = false; } float n = Mth.sqrt(eixo[0] * eixo[0] + eixo[1] * eixo[1]); boolean sob = u.alvoEm(px / E, py / E) != null;
        if (n > 0) { float v = (55 + 330 * n * n) * E * (sob ? 0.6f : 1) * dt / n; px += eixo[0] * v; py += eixo[1] * v; solto = true; } else if (solto) { solto = false; solta = true; gruda = !b[Controle.A]; }
        if (gruda && u.temAlvos() && n == 0) { gruda = false; float[] q = primeiro ? u.alvoInicial() : null; primeiro = false; if (q == null) q = u.alvoPerto(px / E, py / E, sob ? 0 : solta ? 9 : 400); solta = false; if (q != null) { px = centro(q, px / E, false) * E; py = (q[1] + q[3] / 2) * E; } }
        int d = b[CIMA] ? 0 : b[DIR] ? 1 : b[BAIXO] ? 2 : b[ESQ] ? 3 : -1; if (d != repete) { boolean v = repete != -2; repete = d; espera = 0.32f; if (d >= 0 && v) pular(u, d, E); } else if (d >= 0 && (espera -= dt) <= 0) { espera = 0.085f; pular(u, d, E); }
        px = Mth.clamp(px, 0, L - 1); py = Mth.clamp(py, 0, A - 1); if (eixo[3] != 0) u.roda += eixo[3] * dt * 15; u.x = px / E; u.y = py / E; u.segura = b[Controle.A] || b[Y]; u.seguraD = b[X]; u.rapido = b[Y] || antes[Y]; if (apertou(Controle.A) || apertou(Y)) u.desce = true; if (soltou(Controle.A) || soltou(Y)) u.solta = true;
        if (u.tecladoAberto()) { u.rapido = false; if (soltou(Y)) u.solta = false; if (apertou(Y)) { u.desce = false; u.escrito.append(' '); } if (apertou(X)) u.escrito.append('\b'); if (apertou(LB) || apertou(LT)) u.maiuscula(); if (apertou(INICIO)) u.teclas.add(com.badlogic.gdx.Input.Keys.ENTER); if (apertou(B)) u.foco(""); return; }
        if (apertou(X)) u.desceD = true; if (apertou(LB)) t.lado(-1); if (apertou(RB)) t.lado(1); if (apertou(B) || apertou(INICIO) || apertou(VOLTA)) { j.som2D(Som.CLIQUE, 0.4f, 0.8f); if (!u.foco().isEmpty()) u.foco(""); else t.voltar(); }
    }
    /** Em botões largos, continua na mesma coluna; nos estreitos, vai para o meio. */
    private static float centro(float[] q, float x, boolean mantem) { return mantem && x > q[0] + 6 && x < q[0] + q[2] - 6 && q[2] > 40 ? x : q[0] + q[2] / 2; }
    private void pular(Ui u, int d, float E) {
        float x = px / E, y = py / E; int dx = d == 1 ? 1 : d == 3 ? -1 : 0, dy = d == 2 ? 1 : d == 0 ? -1 : 0; float[] eu = u.alvoEm(x, y); if (eu != null && eu[7] == 1 && dx != 0) { u.ajuste = dx; return; } int area = eu != null ? (int) eu[6] : u.areaEm(x, y); float[] m = melhor(u.alvos(), eu, x, y, dx, dy, area);
        if (area >= 0 && dy != 0 && m == null && u.rola(area, dy)) { u.roda += dy; gruda = true; return; } if (m == null) m = melhor(u.alvos(), eu, x, y, dx, dy, -2); if (m == null) return;
        px = centro(m, x, dy != 0) * E; float sobra = m[6] < 0 ? 0 : u.sobra(m); if (sobra != 0) u.roda += sobra / 24; py = ((m[4] + m[5]) / 2 - sobra) * E; solto = false; j.som2D(Som.CLIQUE, 0.12f, 1.5f);
    }
    private static float[] melhor(List<float[]> l, float[] eu, float x, float y, int dx, int dy, int area) {
        float[] m = null; float mc = 1e9f; for (float[] q : l) { if (q == eu || area > -2 && q[6] != area) continue; float cx = q[0] + q[2] / 2, cy = q[1] + q[3] / 2, ao = dx != 0 ? (cx - x) * dx : (cy - y) * dy; if (ao < 3) continue; if (dx != 0 && (dx > 0 ? q[0] : -(q[0] + q[2])) < x * dx - 1 && q[2] > 60 || dy != 0 && (dy > 0 ? q[1] : -(q[1] + q[3])) < y * dy - 1) continue;
            float v = dx != 0 ? Math.max(0, Math.max(q[1] - y, y - q[1] - q[3])) : Math.max(0, Math.max(q[0] - x, x - q[0] - q[2])), c = dx != 0 ? Math.abs(cy - y) : q[2] > 40 && x > q[0] + 6 && x < q[0] + q[2] - 6 ? 0 : Math.abs(cx - x), custo = ao + v * 3 + c * 0.3f; if (dx != 0 && v > ao * 1.6f + 12) continue; if (custo < mc) { mc = custo; m = q; } } return m;
    }

    // ------------------------------------------------------------------ desenho
    private static final String[] LETRA = {"A", "B", "X", "Y", "LB", "RB", "", "", "L", "R", "", "", "", "", "LT", "RT"}; private static final int[] COR = {0x4CB840, 0xD8443C, 0x3C78D8, 0xE0A828};
    /** Desenha a tecla do controle; devolve a largura ocupada. */
    public static float glifo(Pincel p, int i, float x, float y, int a, boolean aceso) {
        if (i < 4) { p.disco(x + 5, y + 5, 5.5f, 0x10141E, a); p.disco(x + 5, y + 5, 4.6f, aceso ? 0xFFFFFF : COR[i], a); p.centro(LETRA[i], x + 5.5f, y + 1.5f, aceso ? COR[i] : 0xFFFFFF, a, 1); return 11; }
        if (i == L3 || i == R3) { p.disco(x + 5, y + 5, 5.5f, 0x10141E, a); p.anel(x + 5, y + 5, 4.4f, 1.2f, aceso ? 0x9AF070 : 0xC8D0E0, a); p.centro(LETRA[i], x + 5.5f, y + 1.5f, 0xFFFFFF, a, 1); return 11; }
        if (i >= CIMA && i <= ESQ) { p.ret(x + 3, y, 5, 11, 0x10141E, a); p.ret(x, y + 3, 11, 5, 0x10141E, a); p.ret(x + 4, y + 1, 3, 9, 0x8A94A8, a); p.ret(x + 1, y + 4, 9, 3, 0x8A94A8, a); int c = aceso ? 0x9AF070 : 0xFFE65A; if (i == CIMA) p.ret(x + 4, y + 1, 3, 3, c, a); if (i == BAIXO) p.ret(x + 4, y + 7, 3, 3, c, a); if (i == ESQ) p.ret(x + 1, y + 4, 3, 3, c, a); if (i == DIR) p.ret(x + 7, y + 4, 3, 3, c, a); return 11; }
        float w = i == VOLTA || i == INICIO ? 11 : 15; p.ret(x, y + 1, w, 9, 0x10141E, a); p.ret(x + 1, y, w - 2, 11, 0x10141E, a); p.ret(x + 1, y + 1, w - 2, 9, aceso ? 0x9AF070 : 0x8A94A8, a); p.ret(x + 1, y + 8, w - 2, 2, 0x5A6272, a); if (i == VOLTA || i == INICIO) for (int k = 0; k < 3; k++) p.ret(x + 3, y + 2.5f + k * 2, i == VOLTA ? 5 - k * 1.5f : 5, 1, 0xFFFFFF, a); else p.centro(LETRA[i], x + w / 2 + 0.5f, y + 1.5f, 0xFFFFFF, a, 1); return w;
    }
    /** Ponteiro redondo das telas. */
    public void ponteiro(Pincel p, Ui u) { boolean s = u.alvoEm(u.x, u.y) != null; float r = b[A] || b[Y] || b[X] ? 4 : 5.5f; p.disco(u.x, u.y, r + 1.2f, 0x000000, 90); p.anel(u.x, u.y, r + 0.6f, 2.4f, 0x10141E, 230); p.anel(u.x, u.y, r, 1.2f, s ? 0xFFE65A : 0xFFFFFF, 255); p.disco(u.x, u.y, 1.2f, s ? 0xFFE65A : 0xFFFFFF, 255); }
    /** Linha de ajuda: pares de botão e texto. */
    public static void dicas(Pincel p, float x, float y, boolean direita, Object... o) { float w = 0; for (int i = 0; i < o.length; i += 2) w += larg((Integer) o[i]) + 3 + Fonte.larg((String) o[i + 1]) + 8; w -= 8; if (direita) x -= w; else if (x + w > (int) (p.W / 2) - 124 && o.length > 2) { int m = (o.length / 2 + 1) / 2 * 2; dicas(p, x, y - 16, false, Arrays.copyOf(o, m)); dicas(p, x, y, false, Arrays.copyOfRange(o, m, o.length)); return; } p.ret(x - 3, y - 2, w + 6, 15, 0x000000, 90); for (int i = 0; i < o.length; i += 2) { x += glifo(p, (Integer) o[i], x, y, 235, false) + 3; p.texto((String) o[i + 1], x, y + 2, 0xFFFFFF, 235, 1, true); x += Fonte.larg((String) o[i + 1]) + 8; } }
    private static float larg(int i) { return i < 4 || i >= VOLTA && i <= ESQ ? 11 : 15; }
}
