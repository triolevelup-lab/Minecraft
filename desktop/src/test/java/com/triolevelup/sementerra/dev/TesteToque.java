package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.ui.Dedos;
import com.triolevelup.sementerra.ui.Ui;
import java.util.ArrayList;
import java.util.Random;

/**
 * Dedos de gente contra os botões. O aparelho avisa quando quer, os quadros demoram o que demoram, e cada toque num botão
 * tem de virar um clique nele, uma vez só. "TesteToque antigo" mostra quanto se perdia perguntando ao aparelho se o dedo ainda está na tela.
 */
public final class TesteToque {
    private static int certos, falhas;
    private static void ok(boolean v, String t) { if (v) certos++; else { falhas++; System.out.println("FALHA: " + t); } }
    /** Um aviso do aparelho: hora em ms, tipo (0 desce, 1 anda, 2 sobe, 3 cancela), dedo e lugar. */
    private static final class Aviso { final double h; final int t, q; final float x, y; Aviso(double h, int t, int q, float x, float y) { this.h = h; this.t = t; this.q = q; this.x = x; this.y = y; } }
    private static final float E = 3; private static final int COL = 8, LIN = 6; // botões de 34 x 20 pontos, com 6 de vão
    private static float bx(int i) { return 10 + i % COL * 40; } private static float by(int i) { return 10 + i / COL * 26; }

    private final Random r; private final Ui ui = new Ui(null); private final Dedos dedos = new Dedos(); private final ArrayList<Aviso> avisos = new ArrayList<Aviso>(); final ArrayList<Integer> cliques = new ArrayList<Integer>(); private double hora; private int prox; boolean antigo;
    private TesteToque(long s) { r = new Random(s); ui.toque = true; }

    /** Um toque de gente: aperta perto do meio do botão, escorrega um pouco e solta. Devolve a hora em que soltou. */
    private double toque(int botao, int q, double h, double dura, float erro, float escorrega) {
        float x = (bx(botao) + 17 + (r.nextFloat() - 0.5f) * 2 * erro) * E, y = (by(botao) + 10 + (r.nextFloat() - 0.5f) * 1.2f * erro) * E, fx = x + (r.nextFloat() - 0.5f) * 2 * escorrega * E, fy = y + (r.nextFloat() - 0.5f) * 2 * escorrega * E; avisos.add(new Aviso(h, 0, q, x, y)); for (double t = 8; t < dura; t += 8) { float f = (float) (t / dura); avisos.add(new Aviso(h + t, 1, q, x + (fx - x) * f, y + (fy - y) * f)); } avisos.add(new Aviso(h + dura, 2, q, fx, fy)); return h + dura;
    }
    private void ordenar() { java.util.Collections.sort(avisos, new java.util.Comparator<Aviso>() { @Override public int compare(Aviso a, Aviso b) { return Double.compare(a.h, b.h); } }); }
    /** Roda os quadros até acabarem os avisos: primeiro chegam os avisos, depois o mundo é desenhado (demora) e só então a tela. */
    private void rodar(double min, double max) {
        ordenar(); hora = 0; prox = 0; boolean naTela = false, desce = false, solta = false, depois = false; float ax = 0, ay = 0;
        for (int sobra = 0; sobra < 40; ) {
            double dt = min + r.nextDouble() * (max - min); while (prox < avisos.size() && avisos.get(prox).h <= hora) { Aviso a = avisos.get(prox++); if (antigo) { if (a.q > 0) continue; if (a.t == 0) desce = true; else if (a.t == 2) { if (desce) depois = true; else solta = true; } } else if (a.t == 0) dedos.desce(a.q, a.x, a.y, a.h / 1000); else if (a.t == 1) dedos.anda(a.q, a.x, a.y); else if (a.t == 2) dedos.sobe(a.q, a.x, a.y); else dedos.desiste(); }
            if (antigo) { double meio = hora + dt * 0.8; naTela = false; for (Aviso a : avisos) if (a.h <= meio && a.q == 0) { ax = a.x; ay = a.y; naTela = a.t < 2; } ui.desce = desce; ui.solta = solta; ui.segura = desce || naTela; ui.aponta(ax / E, ay / E); } else { dedos.quadro(ui); ui.aponta(dedos.x / E, dedos.y / E); ui.segura = dedos.aperta; }
            ui.dt = (float) dt / 1000; ui.agora = hora / 1000; ui.comecar(); for (int i = 0; i < COL * LIN; i++) if (ui.clicou("b" + i, bx(i), by(i), 34, 20)) cliques.add(i); ui.terminar(); desce = solta = false; if (depois) { depois = false; solta = true; } hora += dt; if (prox >= avisos.size()) sobra++;
        }
    }

    /** Quantos de n toques separados viraram o clique certo. */
    private static int separados(long s, int n, boolean antigo, double min, double max, double d0, double d1) { TesteToque t = new TesteToque(s); t.antigo = antigo; ArrayList<Integer> quer = new ArrayList<Integer>(); double h = 500; for (int i = 0; i < n; i++) { int b = t.r.nextInt(COL * LIN); quer.add(b); h = t.toque(b, 0, h, d0 + t.r.nextDouble() * (d1 - d0), 12, 3) + 2.2 * max + 60; } t.rodar(min, max); int c = 0; for (int i = 0; i < quer.size() && c < t.cliques.size(); i++) if (t.cliques.get(c).equals(quer.get(i))) c++; return t.cliques.size() > n ? -1 : c; }

    public static void main(String[] a) {
        double[][] q = {{8, 17}, {16, 34}, {30, 60}, {80, 160}, {250, 600}}; String[] nome = {"aparelho rápido", "aparelho comum", "aparelho lento", "travando", "quase parado"};
        if (a.length > 0 && a[0].equals("antigo")) { for (int i = 0; i < q.length; i++) System.out.println(nome[i] + ": " + separados(7 + i, 2000, true, q[i][0], q[i][1], 50, 160) + " de 2000 toques funcionaram"); return; }
        for (int i = 0; i < q.length; i++) { int c = separados(7 + i, 3000, false, q[i][0], q[i][1], 50, 160); ok(c == 3000, nome[i] + ": " + c + " de 3000 toques funcionaram"); }
        for (int i = 0; i < 4; i++) { int c = separados(70 + i, 1000, false, q[i][0], q[i][1], 1, 12); ok(c == 1000, "toque relâmpago, " + nome[i] + ": " + c + " de 1000"); }
        // dois polegares: o segundo encosta antes de o primeiro sair, e os dois botões funcionam
        { TesteToque t = new TesteToque(5); ArrayList<Integer> quer = new ArrayList<Integer>(); double h = 300; for (int i = 0; i < 800; i++) { int b = t.r.nextInt(COL * LIN), c = t.r.nextInt(COL * LIN); quer.add(b); quer.add(c); t.toque(b, 0, h, 110, 8, 2); h = t.toque(c, 1, h + 60, 110, 8, 2) + 180; } t.rodar(16, 34); ok(t.cliques.equals(quer), "dois polegares: " + t.cliques.size() + " cliques de " + quer.size()); }
        // um polegar descansando em cima de um botão o tempo todo: só valem os toques do outro
        { TesteToque t = new TesteToque(6); ArrayList<Integer> quer = new ArrayList<Integer>(); float px = (bx(40) + 17) * E, py = (by(40) + 10) * E; t.avisos.add(new Aviso(10, 0, 0, px, py)); double h = 800; for (int i = 0; i < 500; i++) { int b = t.r.nextInt(COL * LIN); quer.add(b); h = t.toque(b, 1, h, 90, 10, 3) + 150; } t.avisos.add(new Aviso(h, 2, 0, px, py)); t.rodar(16, 34); ok(t.cliques.equals(quer), "polegar descansando: " + t.cliques.size() + " de " + quer.size()); }
        // encostar ao lado do botão (até 8 pontos) vale; longe dele, não
        { int perto = 0, longe = 0; for (int i = 0; i < 200; i++) { TesteToque t = new TesteToque(100 + i); float x = (bx(0) - 1 - t.r.nextInt(4)) * E, y = (by(0) + 10) * E; t.avisos.add(new Aviso(200, 0, 0, x, y)); t.avisos.add(new Aviso(290, 2, 0, x, y)); t.rodar(16, 34); if (t.cliques.size() == 1 && t.cliques.get(0) == 0) perto++; t = new TesteToque(900 + i); y = (by(COL * LIN - 1) + 20 + 12) * E; t.avisos.add(new Aviso(200, 0, 0, bx(3) * E, y)); t.avisos.add(new Aviso(290, 2, 0, bx(3) * E, y)); t.rodar(16, 34); if (!t.cliques.isEmpty()) longe++; } ok(perto == 200, "ao lado do botão: " + perto + " de 200"); ok(longe == 0, "longe do botão: " + longe + " cliques à toa"); }
        // arrastar para fora desiste; gesto do aparelho também
        { int n = 0; for (int i = 0; i < 200; i++) { TesteToque t = new TesteToque(300 + i); t.avisos.add(new Aviso(200, 0, 0, (bx(9) + 17) * E, (by(9) + 10) * E)); for (int k = 1; k <= 10; k++) t.avisos.add(new Aviso(200 + k * 12, 1, 0, (bx(9) + 17 + k * 6) * E, (by(9) + 10 + k * 4) * E)); t.avisos.add(new Aviso(330, 2, 0, (bx(9) + 77) * E, (by(9) + 50) * E)); t.rodar(16, 34); n += t.cliques.size(); } ok(n == 0, "arrastar para fora não clica: " + n); }
        { int n = 0; for (int i = 0; i < 200; i++) { TesteToque t = new TesteToque(400 + i); t.avisos.add(new Aviso(200, 0, 0, (bx(9) + 17) * E, (by(9) + 10) * E)); t.avisos.add(new Aviso(260, 3, 0, 0, 0)); t.toque(12, 0, 500, 90, 5, 2); t.rodar(16, 34); n += t.cliques.size() == 1 && t.cliques.get(0) == 12 ? 0 : 1; } ok(n == 0, "toque cancelado pelo aparelho: " + n + " errados"); }
        System.out.println(certos + " certos, " + falhas + " falhas"); if (falhas > 0) System.exit(1);
    }
}
