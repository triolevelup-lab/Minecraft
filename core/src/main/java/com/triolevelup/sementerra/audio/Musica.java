package com.triolevelup.sementerra.audio;

import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.Collections;

/** Compositor: monta músicas inteiras a partir de uma semente e de um clima. Nenhuma música vem gravada. */
final class Musica {
    private Musica() {}
    static final int PIANO = 0, PAD = 1, BAIXO = 2, VIOLAO = 3, FLAUTA = 4, KALIMBA = 5, CELESTA = 6, SANFONA = 7, TRI_A = 8, TRI_F = 9, ZAB = 10, BACALHAU = 11, GANZA = 12, PANDEIRO = 13, SURDO = 14, CAIXA = 15, TIQUE = 16, CORAL = 17, CORDA = 18, TAMBOR = 19, CHIP = 20, INST = 21;
    /** Nota (midi) em que cada instrumento foi gravado; 0 = percussão. */
    private static final int[] BASE = {60, 60, 40, 55, 72, 72, 72, 64, 0, 0, 0, 0, 0, 0, 0, 0, 0, 60, 48, 0, 64};
    static final int TITULO = 0, DIA = 1, NOITE = 2, CAVERNA = 3, CHUVA = 4, ABISMO = 5, VAZIO = 6, CRISALIA = 7, ENGRENARIA = 8, MICELIA = 9, ONIRIA = 10, SEMENTE = 11, CHEFE = 12, CRIATIVO = 13, DISCO = 20;

    static final class Nota implements Comparable<Nota> { int t, dur; byte inst; float passo, vol, pan; @Override public int compareTo(Nota o) { return t < o.t ? -1 : t > o.t ? 1 : 0; } }
    static final class Peca { Nota[] n; int fim; boolean[] usa = new boolean[INST]; int estilo; }

    private static final int[] MAIOR = {0, 2, 4, 5, 7, 9, 11}, MENOR = {0, 2, 3, 5, 7, 8, 10}, DORICO = {0, 2, 3, 5, 7, 9, 10}, LIDIO = {0, 2, 4, 6, 7, 9, 11}, FRIGIO = {0, 1, 3, 5, 7, 8, 10}, MIXO = {0, 2, 4, 5, 7, 9, 10}, NORDESTE = {0, 2, 4, 6, 7, 9, 10}, HARMONICA = {0, 2, 3, 5, 7, 8, 11}, INTEIRA = {0, 2, 4, 6, 7, 9, 10};
    private static final int[][] CAL = {{0, 3, 5, 4}, {0, 4, 5, 3}, {3, 0, 4, 5}, {5, 3, 0, 4}, {0, 2, 3, 4}, {3, 4, 2, 5}, {0, 5, 1, 4}}, TRI = {{0, 5, 2, 6}, {0, 3, 5, 4}, {0, 6, 5, 6}, {0, 2, 6, 3}, {0, 5, 3, 4}}, ALT = {{0, 1, 0, 1}, {0, 1, 4, 0}, {0, 1, 5, 1}}, NOR = {{0, 0, 6, 0}, {0, 3, 6, 0}, {0, 6, 3, 0}, {0, 0, 3, 6}}, BOS = {{0, 5, 1, 4}, {0, 3, 2, 5}, {1, 4, 0, 5}, {3, 2, 1, 0}};
    private static final int[][] CALMO = {{0, 6, 8}, {0, 4, 8, 12}, {0, 8}, {2, 4, 8, 14}, {0, 3, 6, 12}, {4, 6, 8}, {0, 10, 12}, {0, 4, 6, 8}, {8, 10, 12}}, VIVO = {{0, 2, 3, 6, 8, 10, 11, 14}, {0, 3, 4, 6, 8, 11, 12, 14}, {0, 2, 4, 6, 7, 8, 10, 12}, {0, 3, 6, 8, 11, 14}, {0, 3, 6, 10, 12}, {0, 2, 3, 4, 8, 11, 14}, {0, 1, 2, 4, 6, 8, 12}};

    private static final class E {
        int bpm = 66, passos = 16, compassos = 24, tom = 60, mel = PIANO, mel2 = -1, arp = -1, harm = PAD, baixo = BAIXO; int[] esc = MAIOR; int[][] prog = CAL; double dens = 0.72, vMel = 0.62, vArp = 0.24, vHarm = 0.32, vBaixo = 0.42, suingue = 0; String pBaixo = "x...............", pHarm = "x...............", pArp = "x.x.x.x.x.x.x.x."; Object[] perc = {}; boolean vivo, setimas = true; double curta = 0;
        E b(int bpm, int passos, int comp) { this.bpm = bpm; this.passos = passos; compassos = comp; return this; } E t(int tom, int[] esc, int[][] p) { this.tom = tom; this.esc = esc; prog = p; return this; } E i(int mel, int mel2, int arp, int harm, int baixo) { this.mel = mel; this.mel2 = mel2; this.arp = arp; this.harm = harm; this.baixo = baixo; return this; }
        E v(double m, double a, double h, double b) { vMel = m; vArp = a; vHarm = h; vBaixo = b; return this; } E p(String b, String h, String a) { pBaixo = b; pHarm = h; pArp = a; return this; } E r(Object... p) { perc = p; return this; } E d(double d, boolean v) { dens = d; vivo = v; return this; } E s(double s) { suingue = s; return this; } E c(double c) { curta = c; return this; }
    }

    private static E estilo(int q, Rng r) {
        int t = 55 + r.nextInt(10); switch (q) {
            case TITULO: return new E().b(72, 16, 32).t(r.pick(new int[]{57, 59, 62}), r.nextBoolean() ? MAIOR : MIXO, CAL).i(VIOLAO, FLAUTA, KALIMBA, PAD, BAIXO).v(0.55, 0.16, 0.28, 0.4).p("x.......x.......", "x...............", "x..x..x...x..x..").d(0.85, false).r(GANZA, "-.-.o.-.-.-.o.-.", 0.10, SURDO, "o.......o..-....", 0.26);
            case NOITE: return new E().b(54, 16, 20).t(t - 3, r.nextBoolean() ? MENOR : DORICO, TRI).i(r.nextBoolean() ? PIANO : CELESTA, FLAUTA, -1, PAD, BAIXO).v(0.46, 0.14, 0.3, 0.3).d(0.55, false);
            case CAVERNA: return new E().b(46, 16, 16).t(t - 7, r.nextBoolean() ? FRIGIO : MENOR, TRI).i(PIANO, KALIMBA, -1, CORAL, BAIXO).v(0.34, 0.1, 0.24, 0.4).d(0.34, false);
            case CHUVA: return new E().b(62, 16, 24).t(t, MAIOR, BOS).i(PIANO, FLAUTA, VIOLAO, PAD, BAIXO).v(0.5, 0.2, 0.26, 0.34).p("x.......o.......", "x...............", "x...x...x.x.....").d(0.6, false);
            case ABISMO: return new E().b(58, 16, 20).t(t - 9, FRIGIO, ALT).i(CORDA, CORAL, -1, CORAL, BAIXO).v(0.42, 0.1, 0.36, 0.55).p("x.....x.x.......", "x...............", "").d(0.5, false).r(TAMBOR, "x.........o.....", 0.5);
            case VAZIO: return new E().b(50, 16, 18).t(t, INTEIRA, ALT).i(CELESTA, -1, CELESTA, PAD, -1).v(0.4, 0.12, 0.42, 0).p("", "x...............", "x...x..x....x...").d(0.5, false);
            case CRISALIA: return new E().b(76, 12, 32).t(t + 2, LIDIO, ALT).i(CELESTA, FLAUTA, CELESTA, PAD, BAIXO).v(0.44, 0.13, 0.32, 0.26).p("x...........", "x...........", "x.x.x.x.x.x.").d(0.62, false);
            case ENGRENARIA: return new E().b(92, 12, 36).t(t - 4, HARMONICA, TRI).i(VIOLAO, SANFONA, KALIMBA, PAD, BAIXO).v(0.46, 0.18, 0.2, 0.42).p("x.....x.....", "x...........", "x.xx.xx.xx.x").d(0.7, true).r(TIQUE, "x.o.o.x.o.o.", 0.22, TIQUE, "......x.....", 0.2);
            case MICELIA: return new E().b(68, 16, 24).t(t - 2, DORICO, NOR).i(KALIMBA, FLAUTA, KALIMBA, PAD, BAIXO).v(0.52, 0.16, 0.3, 0.42).p("x.....x...x.....", "x...............", "x..x..x.x..x..x.").d(0.66, false).r(SURDO, "x.........o.....", 0.28, GANZA, "..-...-...-...-.", 0.1);
            case ONIRIA: return new E().b(84, 12, 36).t(t + 3, LIDIO, BOS).i(CELESTA, -1, PIANO, PAD, BAIXO).v(0.46, 0.17, 0.34, 0.26).p("x...........", "x...........", "....x...x...").d(0.72, false);
            case SEMENTE: { int[][] es = {MAIOR, MENOR, DORICO, LIDIO, FRIGIO, MIXO, NORDESTE, HARMONICA}; int[] me = {PIANO, VIOLAO, FLAUTA, KALIMBA, CELESTA, SANFONA, CORAL}; return new E().b(50 + r.nextInt(50), r.nextInt(3) == 0 ? 12 : 16, 24).t(t, es[r.nextInt(es.length)], r.nextBoolean() ? CAL : TRI).i(me[r.nextInt(me.length)], me[r.nextInt(me.length)], r.nextBoolean() ? KALIMBA : r.nextBoolean() ? VIOLAO : -1, r.nextBoolean() ? PAD : CORAL, BAIXO).v(0.46, 0.16, 0.3, 0.36).d(0.45 + r.nextFloat() * 0.35, r.nextInt(3) == 0); }
            case CHEFE: return new E().b(144, 16, 48).t(t - 7, r.nextBoolean() ? FRIGIO : HARMONICA, TRI).i(CORDA, CORAL, CORDA, CORAL, BAIXO).v(0.6, 0.34, 0.34, 0.6).p("x.x.x.x.x.x.x.x.", "x...............", "x.x.x.xxx.x.x.xx").d(0.8, true).r(TAMBOR, "x..x..x.x..x..x.", 0.62, CAIXA, "....x.......x.x.", 0.34, GANZA, "x-x-x-x-x-x-x-x-", 0.12).c(0.2);
            case CRIATIVO: return new E().b(80, 16, 28).t(t, MAIOR, CAL).i(r.nextBoolean() ? PIANO : KALIMBA, FLAUTA, VIOLAO, PAD, BAIXO).v(0.52, 0.2, 0.26, 0.38).p("x.....x.x.......", "x...............", "x.x.x.x.x.x.x.x.").d(0.72, false).r(GANZA, "..-...-...-...-.", 0.1);
            case DISCO: return new E().b(70, 16, 32).t(62, MAIOR, CAL).i(FLAUTA, PIANO, VIOLAO, PAD, BAIXO).v(0.5, 0.3, 0.24, 0.4).p("x.......o...o...", "x...............", "x.x.xx.xx.x.xx.x").d(0.85, false);
            case DISCO + 1: return new E().b(76, 16, 36).t(58, DORICO, BOS).i(KALIMBA, FLAUTA, -1, PIANO, BAIXO).v(0.55, 0.2, 0.34, 0.5).p("x.....x...x.....", "x.....x.........", "").d(0.75, false).s(0.17).r(SURDO, "x.......x.x.....", 0.5, CAIXA, "....x.......x...", 0.2, GANZA, "x-x-x-x-x-x-x-x-", 0.13);
            case DISCO + 2: return new E().b(48, 16, 20).t(50, FRIGIO, TRI).i(PIANO, CORAL, KALIMBA, CORAL, BAIXO).v(0.42, 0.1, 0.34, 0.5).p("x...............", "x...............", "x......x........").d(0.5, false).r(TAMBOR, "x...............", 0.3);
            case DISCO + 3: return new E().b(112, 16, 48).t(60, MIXO, NOR).i(SANFONA, CHIP, -1, SANFONA, BAIXO).v(0.56, 0.2, 0.2, 0.6).p("x..x..x.x..x..x.", "..x...x...x...x.", "").d(1, true).c(0.1).r(ZAB, "x..x..o.x..x..o.", 0.66, BACALHAU, "..o..o....o..o..", 0.3, TRI_F, "xx.xxx.xxx.xxx.x", 0.13, TRI_A, "..x...x...x...x.", 0.2);
            case DISCO + 4: return new E().b(66, 16, 28).t(45, FRIGIO, ALT).i(CORAL, CORDA, CORDA, CORAL, BAIXO).v(0.4, 0.26, 0.4, 0.6).p("x..x..x.x.......", "x...............", "x.x.x.x.x.x.x.x.").d(0.65, false).r(TAMBOR, "x.....x...x.....", 0.66, TIQUE, "....x.......x...", 0.16);
            case DISCO + 5: return new E().b(58, 12, 32).t(65, LIDIO, ALT).i(CELESTA, PIANO, CELESTA, PAD, BAIXO).v(0.5, 0.17, 0.42, 0.3).p("x...........", "x...........", "x.x.x.x.x.x.").d(0.75, false);
            case DISCO + 6: return new E().b(66, 16, 36).t(60, MAIOR, BOS).i(FLAUTA, PIANO, -1, VIOLAO, BAIXO).v(0.5, 0.2, 0.34, 0.5).p("x.....xxx.....xx", "x..x..x...x..x..", "").d(0.8, false).c(0.35).r(TIQUE, "x..x..x...x..x..", 0.17, GANZA, "x-x-x-x-x-x-x-x-", 0.12, SURDO, "x......xx......x", 0.3);
            case DISCO + 7: return new E().b(104, 12, 48).t(57, HARMONICA, TRI).i(VIOLAO, SANFONA, KALIMBA, PAD, BAIXO).v(0.5, 0.24, 0.18, 0.5).p("x..x..x..x..", "x...........", "x.xx.xx.xx.x").d(0.85, true).r(TIQUE, "x.o.o.x.o.o.", 0.26, BACALHAU, "...x.....x..", 0.26, ZAB, "x.....x.....", 0.44);
            case DISCO + 8: return new E().b(88, 16, 40).t(55, DORICO, NOR).i(KALIMBA, FLAUTA, KALIMBA, PAD, BAIXO).v(0.55, 0.2, 0.24, 0.55).p("x..x..x...x.x...", "x...............", "x..x..x.x..x..x.").d(0.85, true).r(SURDO, "x.....x...x.....", 0.5, PANDEIRO, "x-oxx-oxx-oxx-ox", 0.18);
            case DISCO + 9: return new E().b(126, 12, 56).t(67, MAIOR, CAL).i(CELESTA, FLAUTA, -1, PIANO, BAIXO).v(0.5, 0.2, 0.22, 0.4).p("x...........", "....x...x...", "").d(0.9, false).c(0.2);
            case DISCO + 10: return new E().b(122, 16, 56).t(57, NORDESTE, NOR).i(FLAUTA, SANFONA, VIOLAO, SANFONA, BAIXO).v(0.55, 0.22, 0.18, 0.62).p("x..x..x.x..x..x.", "..x...x...x...x.", "x.xxx.xxx.xxx.xx").d(1, true).c(0.1).r(ZAB, "x..x..o.x..x..o.", 0.74, BACALHAU, "..o..o..x.o..o..", 0.34, TRI_F, "xx.xxx.xxx.xxx.x", 0.13, TRI_A, "..x...x...x...x.", 0.2, TAMBOR, "x...............", 0.3);
            case DISCO + 11: { E e = estilo(SEMENTE, r); e.compassos = 48; return e; }
            default: return new E().b(66 + r.nextInt(14), 16, 24).t(t, r.nextInt(3) == 0 ? MIXO : MAIOR, CAL).i(r.nextInt(3) == 0 ? VIOLAO : PIANO, r.nextBoolean() ? FLAUTA : -1, r.nextInt(3) == 0 ? VIOLAO : -1, PAD, BAIXO).v(0.5, 0.17, 0.27, 0.32).p("x...............", "x...............", "x...x...x...x...").d(0.6, false);
        }
    }

    // ------------------------------------------------------------------ composição
    private static final class Oficina { final ArrayList<Nota> l = new ArrayList<Nota>(); final Rng r; final E e; final double passo; Oficina(E e, Rng r) { this.e = e; this.r = r; passo = 60.0 / e.bpm / 4; }
        double tempo(int comp, double p) { double s = (int) p % 2 == 1 ? e.suingue : 0; return (comp * e.passos + p + s) * passo; }
        int midi(int g) { return e.tom + 12 * Math.floorDiv(g, 7) + e.esc[Math.floorMod(g, 7)]; }
        void nota(double t, int inst, double midi, double dur, double vol, double pan) { if (inst < 0 || vol <= 0) return; Nota n = new Nota(); n.t = (int) Math.max(0, (t + (r.nextFloat() - 0.5) * 0.012) * Synth.SR); n.inst = (byte) inst; n.dur = (int) (dur * Synth.SR); n.passo = BASE[inst] == 0 ? (float) midi : (float) Math.pow(2, (midi - BASE[inst]) / 12); n.vol = (float) (vol * (0.88 + r.nextFloat() * 0.24)); n.pan = (float) pan; l.add(n); }
    }
    static Peca compor(int estilo, long seed) {
        Rng r = new Rng(seed, estilo * 31L + 7); E e = estilo(estilo, r); Oficina o = new Oficina(e, r); int C = e.passos; double compasso = C * o.passo; int[][] seq = {e.prog[r.nextInt(e.prog.length)], e.prog[r.nextInt(e.prog.length)], e.prog[r.nextInt(e.prog.length)]}; int[][][] mot = new int[3][][]; int[][] ritmos = e.vivo ? VIVO : CALMO; String forma = e.compassos >= 40 ? "AABBACABBAAB" : e.compassos >= 28 ? "AABACBAA" : "ABACA";
        for (int s = 0; s < 3; s++) { mot[s] = new int[2][]; for (int k = 0; k < 2; k++) { int[] rt = ritmos[r.nextInt(ritmos.length)]; int n = 0; for (int x : rt) if (x < C) n++; int[] m = new int[n * 2]; int g = 0; for (int i = 0, q = 0; i < rt.length; i++) if (rt[i] < C) { m[q++] = rt[i]; m[q++] = g; int d = r.nextInt(10); g += d < 3 ? 1 : d < 6 ? -1 : d < 7 ? 2 : d < 8 ? -2 : d < 9 ? 0 : 4; if (g > 6) g -= 4; if (g < -4) g += 3; } mot[s][k] = m; } }
        int[] ant = null; int alto = 7; for (int c = 0; c < e.compassos; c++) {
            int bl = c / 4, s = forma.charAt(bl % forma.length()) - 'A', k = c % 4; boolean fim = c == e.compassos - 1, quieto = s == 2; int g = fim ? 0 : seq[s][k]; double t0 = c * compasso, cres = Math.min(1, 0.55 + c * 0.12) * (fim ? 0.8 : 1);
            // harmonia com vozes que se movem pouco
            int nv = e.setimas ? 4 : 3; int[] ac = new int[nv]; for (int i = 0; i < nv; i++) { int m = o.midi(g + i * 2 + (i == 3 && r.nextInt(3) == 0 ? 1 : 0)); while (m > 71) m -= 12; while (m < 52) m += 12; ac[i] = m; if (ant != null) { int a = ant[i]; while (m - a > 6 && m - 12 >= 50) m -= 12; while (a - m > 6 && m + 12 <= 74) m += 12; ac[i] = m; } } ant = ac; double dh = e.curta > 0 ? e.curta : compasso * 1.04;
            for (int p = 0; p < Math.min(C, e.pHarm.length()); p++) if (e.pHarm.charAt(p) != '.') for (int i = 0; i < nv; i++) o.nota(o.tempo(c, p) + (e.curta > 0 && (e.harm == VIOLAO) ? i * 0.012 : 0), e.harm, ac[i], fim ? compasso * 2 : dh, e.vHarm * cres * (i == 0 ? 1 : 0.8), (i - 1.5) * 0.24);
            // baixo
            int b = o.midi(g); while (b > 50) b -= 12; while (b < 34) b += 12; int nb = 0; for (int p = 0; p < Math.min(C, e.pBaixo.length()); p++) if (e.pBaixo.charAt(p) != '.' && !(quieto && p > 0)) { int q = nb % 3 == 2 ? o.midi(g + 4) - o.midi(g) : 0; o.nota(o.tempo(c, p), e.baixo, b + q, fim ? compasso : o.passo * 5, e.vBaixo * cres * (nb == 0 ? 1 : 0.8), 0); nb++; }
            // arpejo
            if (e.arp >= 0 && !fim) { int q = r.nextInt(3); for (int p = 0; p < Math.min(C, e.pArp.length()); p++) if (e.pArp.charAt(p) != '.') { int z = q % 6 < 4 ? q % 6 : 6 - q % 6; o.nota(o.tempo(c, p), e.arp, ac[z % nv] + 12, 0.9, e.vArp * cres * (p % 4 == 0 ? 1 : 0.75), 0.35 * (q % 2 == 0 ? -1 : 1)); q++; } }
            // melodia: motivo repetido sobre cada acorde, resposta no terceiro compasso e repouso no quarto
            if (c >= (e.vivo ? 0 : 2) && !fim && r.nextFloat() < e.dens + (k == 0 ? 0.15 : 0)) { int inst = s == 1 && e.mel2 >= 0 ? e.mel2 : e.mel; int[] m = mot[s][k == 2 ? 1 : 0]; int base = g + 7; while (base > alto + 4) base -= 7; int regMax = inst == FLAUTA || inst == CELESTA || inst == KALIMBA ? 17 : 13; double v = e.vMel * cres * (inst == e.mel ? 1 : 0.85) * (quieto ? 0.8 : 1); int n = m.length / 2, ate = k == 3 ? Math.max(1, (n + 1) / 2) : n; for (int i = 0; i < ate; i++) { int p = m[i * 2], prox = i + 1 < ate ? m[i * 2 + 2] : C, gr = base + m[i * 2 + 1]; if (p % 4 == 0 && i % 2 == 0) { int dif = Math.floorMod(gr - g, 7); if (dif == 1 || dif == 3 || dif == 5) gr--; } if (k == 3 && i == ate - 1) gr = base + (r.nextBoolean() ? 0 : 2); int mi = o.midi(gr) + (regMax > 13 ? 12 : 0); while (mi > (regMax > 13 ? 90 : 81)) mi -= 12; double du = Math.max(0.16, (prox - p) * o.passo * (e.vivo ? 0.82 : 1.15)); o.nota(o.tempo(c, p), inst, mi, du, v * (p % 8 == 0 ? 1 : 0.86), s == 1 ? 0.2 : -0.12); if (i == 0 && !e.vivo && r.nextInt(5) == 0) o.nota(o.tempo(c, p), inst, mi - (e.esc[2] == 4 ? 4 : 3) - 5, du, v * 0.5, 0.1); } }
            // percussão
            if (!quieto && !fim && (c >= 4 || e.vivo)) for (int i = 0; i + 2 < e.perc.length; i += 3) { String p = (String) e.perc[i + 1]; double v = ((Number) e.perc[i + 2]).doubleValue(); int inst = (Integer) e.perc[i]; for (int q = 0; q < Math.min(C, p.length()); q++) { char h = p.charAt(q); if (h == '.') continue; if (k == 3 && q > C - 5 && inst == TAMBOR && r.nextBoolean()) o.nota(o.tempo(c, q + 0.5), inst, 1.1, 1, v * 0.7, 0.1); o.nota(o.tempo(c, q), inst, 0.97 + r.nextFloat() * 0.06, 2, v * (h == 'x' ? 1 : h == 'o' ? 0.66 : 0.36), inst == GANZA ? 0.3 : inst == TRI_A || inst == TRI_F ? -0.35 : 0); } }
        }
        Collections.sort(o.l); Peca p = new Peca(); p.n = o.l.toArray(new Nota[0]); p.fim = (int) ((e.compassos * compasso + 3.5) * Synth.SR); p.estilo = estilo; for (Nota n : p.n) p.usa[n.inst] = true; return p;
    }

    // ------------------------------------------------------------------ instrumentos
    static boolean segura(int i) { return i == PAD || i == FLAUTA || i == SANFONA || i == CORAL || i == CHIP || i == BAIXO; }
    static short[] instrumento(int i) {
        long sem = 9000 + i; double f = BASE[i] == 0 ? 0 : 440 * Math.pow(2, (BASE[i] - 69) / 12.0); Synth s; switch (i) {
            case PIANO: { s = new Synth(3.8, sem); double[] m = new double[27]; for (int k = 1; k <= 9; k++) { m[k * 3 - 3] = k * Math.sqrt(1 + 0.0004 * k * k); m[k * 3 - 2] = Math.exp(-(k - 1) * 0.42) / Math.pow(k, 0.35); m[k * 3 - 1] = 1 / (1 + 0.42 * (k - 1)); } s.corpo(0, f, 0.72, 0.5, m).corpo(0, f * 1.0011, 0.6, 0.4, m); return s.ruido(0, 0.05, 0.002, 2, 0, 420, 180, 0.8, 0.5).filtro(0, 3600, 1500, 0.7).fim(0.8); }
            case PAD: { s = new Synth(7.6, sem); double[] d = {0.9955, 0.9984, 1.0014, 1.0047, 0.5}; for (double k : d) s.tom(0, 7.5, 1.1, 0.5, f * k, f * k, 2, k < 0.6 ? 0.35 : 0.4, 0.23 + k * 0.1, 0.0016); return s.filtro(0, 1250, 900, 0.8).fim(0.62); }
            case BAIXO: s = new Synth(2.4, sem); s.tom(0, 2.3, 0.006, 1.3, f, f, 0, 1).tom(0, 2.2, 0.006, 1.8, f * 2, f * 2, 0, 0.3).tom(0, 1.4, 0.004, 2.4, f, f, 2, 0.3); return s.filtro(0, 900, 420, 0.8).fim(0.85);
            case VIOLAO: s = new Synth(2.8, sem); s.corda(0, f, 0.42, 2.4, 1).corpo(0, 108, 0.05, 0.25, 1, 1, 1, 1.9, 0.6, 0.7); return s.ruido(0, 0.012, 0.0005, 2, 1, 2400, 1700, 1, 0.12).fim(0.78);
            case FLAUTA: s = new Synth(3.2, sem); s.tom(0, 3.1, 0.07, 0.35, f, f, 0, 1, 5.1, 0.006).tom(0, 3.1, 0.09, 0.4, f * 2, f * 2, 0, 0.24, 5.1, 0.006).tom(0, 3, 0.1, 0.5, f * 3, f * 3, 0, 0.09, 5.1, 0.006); return s.ruido(0, 3, 0.03, 0.5, 1, f * 1.02, f, 7, 0.55).ruido(0, 0.09, 0.012, 2, 1, 2600, 2100, 1.4, 0.18).fim(0.62);
            case KALIMBA: return new Synth(1.9, sem).corpo(0, f, 0.34, 1, 1, 1, 1, 2.0, 0.12, 0.6, 5.4, 0.22, 0.22, 8.9, 0.08, 0.12).corpo(0, 190, 0.03, 0.4, 1, 1, 1).fim(0.72);
            case CELESTA: return new Synth(3, sem).corpo(0, f, 0.55, 0.9, 1, 1, 1, 2, 0.3, 0.55, 4.02, 0.24, 0.36, 6.9, 0.06, 0.18).ruido(0, 0.008, 0.0005, 2, 2, 4000, 5000, 0.8, 0.1).fim(0.62);
            case SANFONA: s = new Synth(3, sem); s.tom(0, 2.9, 0.035, 0.25, f * 0.998, f * 0.998, 3, 0.6).tom(0, 2.9, 0.035, 0.25, f * 1.004, f * 1.004, 2, 0.6).tom(0, 2.9, 0.05, 0.25, f * 2.003, f * 2.003, 2, 0.24).tom(0, 2.9, 0.05, 0.25, f * 0.5, f * 0.5, 3, 0.16); return s.filtro(0, 3300, 2900, 0.8).fim(0.55);
            case TRI_A: return new Synth(1.1, sem).corpo(0, 4300, 0.24, 0.6, 1, 1, 1, 1.41, 0.8, 0.9, 1.93, 0.6, 0.8, 2.6, 0.4, 0.6).fim(0.6); case TRI_F: return new Synth(0.12, sem).corpo(0, 4400, 0.014, 0.6, 1, 1, 1, 1.41, 0.8, 0.9, 1.93, 0.6, 0.8).fim(0.5);
            case ZAB: return new Synth(0.7, sem).tom(0, 0.5, 0.002, 2.2, 118, 58, 0, 1.3).ruido(0, 0.03, 0.001, 2, 0, 900, 300, 0.8, 0.6).fim(0.95); case BACALHAU: return new Synth(0.16, sem).corpo(0, 620, 0.02, 0.9, 1, 1, 1, 1.7, 0.6, 0.7).ruido(0, 0.05, 0.001, 2, 1, 2600, 1900, 1, 0.9).fim(0.62);
            case GANZA: return new Synth(0.16, sem).ruido(0, 0.1, 0.018, 1.8, 2, 5200, 6500, 0.8, 1).fim(0.6); case PANDEIRO: return new Synth(0.3, sem).tom(0, 0.08, 0.001, 2, 240, 150, 0, 0.6).graos(0, 0.13, 12, 5200, 9000, 0.012, 0.9).fim(0.62);
            case SURDO: return new Synth(0.9, sem).tom(0, 0.7, 0.003, 2.2, 82, 55, 0, 1.3).ruido(0, 0.02, 0.001, 2, 0, 700, 240, 0.8, 0.4).fim(0.95); case CAIXA: return new Synth(0.34, sem).ruido(0, 0.2, 0.001, 2.2, 1, 2600, 1800, 0.5, 1.2).tom(0, 0.09, 0.001, 2, 230, 160, 1, 0.7).fim(0.75);
            case TIQUE: return new Synth(0.1, sem).corpo(0, 1850, 0.01, 0.9, 1, 1, 1, 2.3, 0.6, 0.7).fim(0.6); case CORAL: { s = new Synth(6.4, sem); for (double k : new double[]{0.994, 1.0, 1.007}) s.voz(0, 6.2, 0.8, 0.5, new double[]{0, f * k * 0.996, 0.5, f * k, 1, f * k * 0.997}, new double[][]{Synth.O, Synth.A, Synth.O}, 0.1, 0.02, 4.6, 0.5); return s.sala(1.2, 0.5).filtro(0, 2600, 2200, 0.7).fim(0.55); }
            case CORDA: { s = new Synth(0.62, sem); for (double k : new double[]{0.994, 0.999, 1.004, 1.009}) s.tom(0, 0.55, 0.018, 1.5, f * k, f * k, 2, 0.4); return s.ruido(0, 0.05, 0.004, 2, 1, 1700, 1200, 1, 0.2).filtro(0, 3000, 1300, 0.8).fim(0.72); }
            case TAMBOR: return new Synth(1.5, sem).tom(0, 1.1, 0.002, 2.6, 104, 41, 0, 1.4).ruido(0, 0.08, 0.001, 2, 0, 1400, 260, 0.8, 0.8).satura(1.3).sala(1, 0.3).fim(1); case CHIP: return new Synth(2, sem).tom(0, 1.9, 0.004, 0.5, f, f, 3, 0.7, 6, 0.004).fim(0.42);
            default: return new short[1];
        }
    }
}
