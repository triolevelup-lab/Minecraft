package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Desenho dos ícones de itens: formas parametrizadas que combinam com qualquer paleta. */
public final class Art {
    private Art() {}
    private static final int K = 0xFF1C1720;
    static int a(int rgb) { return 0xFF000000 | rgb; }
    static int[] p(int cor) { return Pal.ramp(cor, 5, 0.36f); }

    // ------------------------------------------------------------------ utilidades
    /** Polígono preenchido (pares x,y em pixels). */
    public static void poly(Canvas c, int argb, float... v) {
        int n = v.length / 2;
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float px = x + 0.5f, py = y + 0.5f; boolean d = false;
            for (int i = 0, j = n - 1; i < n; j = i++) { float xi = v[i * 2], yi = v[i * 2 + 1], xj = v[j * 2], yj = v[j * 2 + 1]; if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / (yj - yi) + xi) d = !d; }
            if (d) c.set(x, y, argb);
        }
    }

    /** Elipse sombreada (luz no alto à esquerda). */
    static void bola(Canvas c, float cx, float cy, float rx, float ry, int[] p) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float dx = (x - cx) / rx, dy = (y - cy) / ry, d = dx * dx + dy * dy;
            if (d <= 1.02f) c.set(x, y, a(Pal.at(p, Mth.clamp(0.62f - (dx + dy) * 0.42f + (c.vn(x, y, 1, 7) - 0.5f) * 0.12f, 0, 0.999f))));
        }
    }

    static void fim(Canvas c) { c.outline(K); }
    static void fim(Canvas c, int cor) { c.outline(a(Mth.mix(Mth.shade(cor, 0.28f), 0x1C1720, 0.35f))); }

    // ------------------------------------------------------------------ materiais
    public static void lingote(Canvas c, int cor) {
        int[] p = p(cor);
        poly(c, a(p[4]), 5, 4, 13, 4, 15, 7, 4, 7); poly(c, a(p[2]), 4, 7, 15, 7, 14, 12, 2, 12); poly(c, a(p[1]), 2, 11, 14, 11, 14, 13, 2, 13);
        for (int i = 0; i < 6; i++) c.set(6 + i, 5, a(Mth.mix(p[4], 0xFFFFFF, 0.6f))); for (int i = 0; i < 5; i++) c.set(5 + i, 8, a(p[3])); c.set(3, 9, a(p[3])); c.set(3, 10, a(p[3]));
        fim(c, cor);
    }
    public static void bruto(Canvas c, int cor) {
        int[] p = p(cor); bola(c, 6, 9, 4.4f, 3.8f, p); bola(c, 10.5f, 7, 3.4f, 3.2f, p); bola(c, 10, 11, 3, 2.4f, p);
        for (int i = 0; i < 9; i++) c.mix(3 + c.r.nextInt(10), 5 + c.r.nextInt(8), 0x6A6460, 0.6f); fim(c, cor);
    }
    public static void po(Canvas c, int cor) {
        int[] p = p(cor); for (int y = 6; y < 14; y++) { float w = (y - 5) * 0.82f; for (int x = 0; x < 16; x++) if (Math.abs(x - 7.5f) < w) c.set(x, y, a(Pal.at(p, Mth.clamp(0.8f - (y - 6) * 0.05f - (x - 7.5f) * 0.04f + (c.r.nextFloat() - 0.5f) * 0.7f, 0, 0.999f)))); }
        for (int i = 0; i < 4; i++) c.set(2 + c.r.nextInt(12), 13, a(p[3])); fim(c, cor);
    }
    public static void placa(Canvas c, int cor) {
        int[] p = p(cor); poly(c, a(p[3]), 3, 3, 13, 3, 13, 13, 3, 13); for (int y = 3; y < 13; y++) for (int x = 3; x < 13; x++) if ((x + y) % 7 < 2) c.set(x, y, a(p[4])); for (int i = 3; i < 13; i++) { c.set(i, 12, a(p[1])); c.set(12, i, a(p[1])); }
        c.set(4, 4, a(p[0])); c.set(11, 4, a(p[0])); c.set(4, 11, a(p[0])); c.set(11, 11, a(p[0])); fim(c, cor);
    }
    public static void engrenagem(Canvas c, int cor) { int[] p = p(cor); Mach.engrenagem(c, 7.5f, 7.5f, 6.8f, 8, a(p[2]), a(p[1]), a(p[4])); fim(c, cor); }
    public static void bobina(Canvas c, int cor) {
        int[] p = p(cor); c.rect(4, 2, 11, 3, a(0x8A6438)); c.rect(4, 12, 11, 13, a(0x6A4A28)); for (int y = 4; y < 12; y++) for (int x = 5; x < 11; x++) c.set(x, y, a(p[(y & 1) == 0 ? 4 - (x - 5) / 2 : 1])); c.line(11, 11, 14, 14, a(p[3])); fim(c, cor);
    }
    /** formas: 0 losango, 1 esmeralda, 2 gota, 3 lasca, 4 hexágono, 5 aglomerado. */
    public static void gema(Canvas c, int cor, int f) {
        int[] p = Pal.ramp(cor, 5, 0.42f); int br = a(Mth.mix(p[4], 0xFFFFFF, 0.65f));
        switch (f) {
            case 0: poly(c, a(p[2]), 4, 3, 12, 3, 15, 6.5f, 8, 14, 1, 6.5f); poly(c, a(p[4]), 4, 3, 8, 3, 6, 7, 1, 7); poly(c, a(p[3]), 6, 7, 10, 7, 8, 14); poly(c, a(p[1]), 10, 7, 15, 7, 8, 14); c.line(5, 4, 7, 4, br); c.set(4, 5, br); break;
            case 1: poly(c, a(p[2]), 5, 2, 11, 2, 13, 5, 13, 11, 11, 14, 5, 14, 3, 11, 3, 5); poly(c, a(p[4]), 5, 2, 11, 2, 9, 5, 6, 5); poly(c, a(p[3]), 3, 5, 6, 5, 6, 11, 3, 11); poly(c, a(p[1]), 10, 5, 13, 5, 13, 11, 10, 11); poly(c, a(p[0]), 5, 14, 6, 11, 10, 11, 11, 14); c.line(6, 6, 6, 9, br); break;
            case 2: poly(c, a(p[2]), 8, 1, 12, 8, 11, 13, 8, 15, 5, 13, 4, 8); poly(c, a(p[4]), 8, 1, 6, 8, 6, 12, 4, 8); poly(c, a(p[1]), 9, 5, 12, 8, 11, 13, 9, 14); c.line(6, 7, 6, 10, br); break;
            case 3: poly(c, a(p[2]), 10, 1, 13, 4, 7, 14, 3, 12); poly(c, a(p[4]), 10, 1, 9, 5, 5, 12, 3, 12); poly(c, a(p[1]), 12, 4, 13, 4, 7, 14, 6, 13); c.set(9, 3, br); c.set(8, 5, br); break;
            case 4: poly(c, a(p[2]), 8, 1.5f, 13.5f, 4.5f, 13.5f, 11, 8, 14.5f, 2.5f, 11, 2.5f, 4.5f); poly(c, a(p[4]), 8, 1.5f, 8, 8, 2.5f, 4.5f); poly(c, a(p[3]), 2.5f, 4.5f, 8, 8, 2.5f, 11); poly(c, a(p[1]), 8, 8, 13.5f, 11, 8, 14.5f); poly(c, a(p[0]), 8, 8, 13.5f, 4.5f, 13.5f, 11); c.line(5, 4, 7, 3, br); break;
            default: for (int i = 0; i < 3; i++) { float x = 3 + i * 3.6f, h = i == 1 ? 11 : 7.5f; poly(c, a(p[2]), x, 14, x, 15 - h, x + 1.7f, 13 - h, x + 3.4f, 15 - h, x + 3.4f, 14); poly(c, a(p[4]), x, 14, x, 15 - h, x + 1.5f, 13.4f - h, x + 1.5f, 14); } c.line(2, 14, 13, 14, a(p[0]));
        }
        fim(c, cor);
    }
    public static void lasca(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[2]), 7, 2, 12, 6, 10, 13, 5, 13, 3, 8); poly(c, a(p[4]), 7, 2, 8, 7, 3, 8); poly(c, a(p[1]), 8, 7, 12, 6, 10, 13); fim(c, cor); }
    public static void graveto(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 11; i++) { c.set(3 + i, 13 - i, a(p[3])); c.set(4 + i, 13 - i, a(p[1])); c.set(3 + i, 12 - i, a(p[2])); } fim(c, cor); }
    public static void tijolinho(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[4]), 4, 5, 13, 5, 15, 8, 5, 8); poly(c, a(p[2]), 1.5f, 8, 14, 8, 14, 12, 1.5f, 12); poly(c, a(p[3]), 4, 5, 5, 8, 1.5f, 8); for (int i = 0; i < 6; i++) c.mix(3 + c.r.nextInt(10), 9 + c.r.nextInt(3), 0, 0.2f); fim(c, cor); }
    public static void bolinha(Canvas c, int cor, float r) { bola(c, 7.5f, 7.5f, r, r, p(cor)); c.set(5, 5, a(Mth.mix(cor, 0xFFFFFF, 0.75f))); c.set(6, 5, a(Mth.mix(cor, 0xFFFFFF, 0.6f))); fim(c, cor); }
    public static void perola(Canvas c, int cor, int nuc) { bola(c, 7.5f, 7.5f, 5.6f, 5.6f, p(cor)); for (int i = 0; i < 40; i++) { float t = i * 0.16f, r = 5 - i * 0.12f; c.mix(Math.round(7.5f + Mth.cos(t) * r), Math.round(7.5f + Mth.sin(t) * r), nuc, 0.7f); } c.set(5, 5, 0xFFFFFFFF); fim(c, cor); }
    public static void olho(Canvas c, int cor, int iris) { bola(c, 7.5f, 7.5f, 6, 6, p(cor)); c.disc(8, 8, 3, a(iris)); c.disc(8, 8, 1.5f, K); c.set(7, 6, 0xFFFFFFFF); fim(c, cor); }
    public static void papel(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[3]), 4, 2, 13, 4, 12, 14, 3, 12); for (int i = 0; i < 4; i++) c.line(5, 5 + i * 2, 10, 6 + i * 2, a(p[1])); fim(c, cor); }
    public static void livro(Canvas c, int cor, int det) {
        int[] p = p(cor); poly(c, a(p[2]), 3, 4, 10, 1, 14, 9, 7, 13); poly(c, a(0xE8E0C8), 7, 13, 14, 9, 14, 11, 7, 15); poly(c, a(p[1]), 3, 4, 7, 13, 7, 15, 2, 6); poly(c, a(p[4]), 5, 4.5f, 9.5f, 2.5f, 10, 3.5f, 5.5f, 5.5f);
        c.disc(8.5f, 7, 1.7f, a(det)); fim(c, cor);
    }
    public static void frasco(Canvas c, int cor, boolean cheio) {
        int v = a(0xBFD8E4), v2 = a(0x7F9CB0); c.rect(6, 1, 9, 2, a(0x9A7444)); c.rect(6, 3, 9, 5, v); c.disc(7.5f, 9.5f, 4.9f, v);
        if (cheio) { int[] p = p(cor); for (int y = 6; y < 15; y++) for (int x = 2; x < 14; x++) if (Mth.sq(x - 7.5f) + Mth.sq(y - 9.5f) < 16) c.set(x, y, a(y < 8 ? p[4] : p[x < 7 ? 3 : 2])); } else for (int y = 6; y < 14; y++) for (int x = 3; x < 13; x++) if (Mth.sq(x - 7.5f) + Mth.sq(y - 9.5f) < 15) c.set(x, y, 0x90A8C4D0);
        c.line(4, 8, 5, 6, 0xFFFFFFFF); c.set(4, 9, 0xFFFFFFFF); c.set(9, 4, v2); fim(c, cheio ? cor : 0x7F9CB0);
    }
    public static void balde(Canvas c, int cor) {
        int[] p = p(0xC4CAD2); poly(c, a(p[2]), 2, 5, 14, 5, 12, 15, 4, 15); poly(c, a(p[4]), 2, 5, 6, 5, 6, 15, 4, 15); poly(c, a(p[1]), 11, 5, 14, 5, 12, 15, 10, 15);
        for (int x = 2; x < 14; x++) for (int y = 3; y < 7; y++) if (Mth.sq((x - 7.5f) / 6f) + Mth.sq((y - 4.6f) / 2f) < 1) c.set(x, y, cor < 0 ? a(0x4A5058) : a(Mth.shade(cor, y < 5 ? 1.15f : 0.95f)));
        for (int i = 0; i < 24; i++) { float an = Mth.PI + i * Mth.PI / 23; c.set(Math.round(7.5f + Mth.cos(an) * 6), Math.round(5 + Mth.sin(an) * 4), a(p[1])); } fim(c);
    }
    public static void pena(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 12; i++) { int x = 3 + i, y = 13 - i; for (int j = 0; j < 3 - Math.abs(i - 7) / 3; j++) { if (i > 2) { c.set(x - j, y - 1, a(p[4 - j])); c.set(x + 1, y + j, a(p[2 - Math.min(2, j)])); } } c.set(x, y, a(p[1])); } fim(c, cor); }
    public static void osso(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 9; i++) { c.set(4 + i, 12 - i, a(p[4])); c.set(4 + i, 11 - i, a(p[3])); c.set(5 + i, 12 - i, a(p[2])); } c.disc(3.5f, 11, 1.6f, a(p[4])); c.disc(5, 13, 1.5f, a(p[3])); c.disc(11, 3, 1.6f, a(p[4])); c.disc(13, 5, 1.5f, a(p[3])); fim(c, cor); }
    public static void couro(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[2]), 2, 3, 5, 4, 11, 4, 14, 3, 13, 8, 14, 13, 10, 12, 6, 12, 2, 13, 3, 8); for (int i = 0; i < 26; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); if (!c.vazio(x, y)) c.set(x, y, a(p[c.r.nextInt(2) + (y < 8 ? 3 : 0)])); } fim(c, cor); }
    public static void corda(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 60; i++) { float t = i * 0.21f, r = 2 + i * 0.062f; c.set(Math.round(7.5f + Mth.cos(t) * r), Math.round(7.5f + Mth.sin(t) * r * 0.8f), a(p[(i / 2) % 2 == 0 ? 4 : 2])); } c.line(12, 10, 14, 14, a(p[3])); fim(c, cor); }
    public static void garra(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 40; i++) { float t = i / 39f, an = 2.6f + t * 2.3f, r = 6.5f, w = 2.6f * (1 - t) + 0.4f; float x = 9 + Mth.cos(an) * r, y = 9 + Mth.sin(an) * r; for (int q = 0; q < 16; q++) for (int s = 0; s < 16; s++) if (Mth.sq(q - x) + Mth.sq(s - y) < w * w) c.set(q, s, a(Pal.at(p, Mth.clamp(0.4f + t * 0.5f - (s - y) * 0.12f, 0, 0.99f)))); } fim(c, cor); }
    public static void escama(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[2]), 8, 1, 14, 5, 13, 11, 8, 15, 3, 11, 2, 5); poly(c, a(p[4]), 8, 1, 8, 9, 2, 5); poly(c, a(p[1]), 8, 9, 14, 5, 13, 11, 8, 15); c.line(8, 3, 8, 13, a(p[0])); c.line(4, 8, 8, 11, a(p[1])); fim(c, cor); }
    public static void coracao(Canvas c, int cor) { int[] p = p(cor); bola(c, 5, 6, 3.6f, 3.6f, p); bola(c, 10.5f, 6, 3.6f, 3.6f, p); poly(c, a(p[2]), 1.8f, 7.5f, 14, 7.5f, 8, 15); for (int y = 8; y < 15; y++) for (int x = 8; x < 14; x++) if (!c.vazio(x, y)) c.shade(x, y, 0.82f); c.set(4, 4, 0xFFFFFFFF); c.set(5, 4, 0xFFFFFFFF); fim(c, cor); }
    public static void estrela(Canvas c, int cor, int pontas) { int[] p = p(cor); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float dx = x - 7.5f, dy = y - 7.5f, d = Mth.sqrt(dx * dx + dy * dy), an = (float) Math.atan2(dy, dx) + Mth.PI / 2, f = Math.abs(Mth.frac(an / Mth.TAU * pontas + 0.5f) - 0.5f) * 2; if (d < 7.4f - f * 4.6f) c.set(x, y, a(Pal.at(p, Mth.clamp(1 - d / 7.5f + (dx + dy < 0 ? 0.25f : 0), 0, 0.99f)))); } fim(c, cor); }
    public static void chama(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[1]), 8, 0, 13, 7, 12, 13, 8, 15, 4, 13, 3, 8, 6, 6); poly(c, a(p[3]), 8, 4, 11, 9, 10, 13, 8, 14, 5, 13, 5, 9); poly(c, a(Mth.mix(p[4], 0xFFFFFF, 0.6f)), 8, 8, 9.5f, 11, 8, 13.5f, 6.5f, 11); fim(c, cor); }
    public static void pocao(Canvas c, int cor, boolean arremesso) { frasco(c, cor, true); if (arremesso) { c.rect(5, 0, 10, 1, a(0x8A8F98)); c.rect(6, 2, 9, 2, a(0x5A5E66)); } }

    // ------------------------------------------------------------------ tecnologia
    public static void chip(Canvas c, int cor, int niv) {
        int[] p = p(cor); c.rect(3, 3, 12, 12, a(p[1])); for (int i = 0; i < 4; i++) { int q = 4 + i * 2; c.set(q, 1, a(0xD8DCE2)); c.set(q, 2, a(0xD8DCE2)); c.set(q, 13, a(0xA8ACB4)); c.set(q, 14, a(0xA8ACB4)); c.set(1, q, a(0xD8DCE2)); c.set(2, q, a(0xD8DCE2)); c.set(13, q, a(0xA8ACB4)); c.set(14, q, a(0xA8ACB4)); }
        c.rect(5, 5, 10, 10, a(p[0])); c.frame(5, 5, 10, 10, a(p[3])); for (int i = 0; i <= niv; i++) c.rect(6 + i % 2 * 2, 6 + i / 2 * 2, 7 + i % 2 * 2, 7 + i / 2 * 2, a(Mth.mix(p[4], 0xFFFFFF, 0.4f))); c.line(3, 4, 4, 4, a(p[4])); c.line(11, 11, 12, 11, a(p[4])); fim(c, cor);
    }
    public static void motor(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[3]), 2, 5, 11, 5, 11, 12, 2, 12); poly(c, a(p[4]), 2, 5, 11, 5, 11, 6.5f, 2, 6.5f); for (int x = 3; x < 11; x += 2) c.line(x, 7, x, 11, a(p[1])); c.rect(11, 7, 14, 9, a(0xC8CDD4)); c.rect(3, 13, 5, 13, a(p[0])); c.rect(8, 13, 10, 13, a(p[0])); fim(c, cor); }
    public static void bateria(Canvas c, int cor) { int[] p = p(cor); c.rect(6, 1, 9, 2, a(0xC8CDD4)); c.rect(4, 3, 11, 14, a(0x3A3D45)); c.rect(5, 6, 10, 13, a(p[2])); c.rect(5, 6, 6, 13, a(p[4])); c.rect(4, 3, 11, 4, a(0xD9A94A)); int b = a(0xFFF6C0); c.line(8, 7, 7, 9, b); c.line(7, 9, 9, 9, b); c.line(9, 9, 7, 12, b); fim(c, cor); }
    public static void helice(Canvas c, int cor) { int[] p = p(cor); for (int q = 0; q < 3; q++) for (float r = 1; r < 7.2f; r += 0.25f) for (float s = -0.32f; s < 0.33f; s += 0.08f) { float an = q * Mth.TAU / 3 + 0.4f + s * (1.4f - r * 0.12f); c.set(Math.round(7.5f + Mth.cos(an) * r), Math.round(7.5f + Mth.sin(an) * r), a(p[s < 0 ? 4 : 2])); } c.disc(7.5f, 7.5f, 1.7f, a(p[0])); fim(c, cor); }
    public static void lente(Canvas c, int cor) { c.disc(7.5f, 7.5f, 6.6f, a(0xB8924C)); c.disc(7.5f, 7.5f, 5.3f, a(Mth.shade(cor, 0.8f))); c.disc(7, 7, 4, a(cor)); c.disc(6, 6, 1.8f, a(Mth.mix(cor, 0xFFFFFF, 0.7f))); fim(c, cor); }
    public static void tubo(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 11; i++) { for (int j = -2; j <= 2; j++) { c.set(2 + i + (j > 0 ? j : 0), 13 - i + (j < 0 ? j : 0), a(p[2 - j < 0 ? 0 : Math.min(4, 2 - j)])); } } fim(c, cor); }
    public static void cartao(Canvas c, int cor) { int[] p = p(cor); c.rect(2, 4, 13, 12, a(p[2])); c.rect(2, 4, 13, 5, a(p[4])); c.rect(2, 7, 13, 8, a(p[0])); c.rect(4, 10, 6, 11, a(0xF0D060)); c.rect(9, 10, 12, 10, a(p[4])); fim(c, cor); }
    public static void seringa(Canvas c, int cor) { for (int i = 0; i < 12; i++) { int x = 2 + i, y = 13 - i; if (i < 3) c.set(x, y, a(0xD8DCE2)); else if (i < 9) { c.set(x, y, a(cor < 0 ? 0xD8ECF2 : cor)); c.set(x - 1, y, a(0xE8F4F8)); c.set(x + 1, y, a(0xA8C4D0)); c.set(x, y - 1, a(0xE8F4F8)); } else c.set(x, y, a(0x8A8F98)); } c.line(11, 0, 15, 4, a(0x8A8F98)); c.line(9, 3, 12, 6, a(0xC8CDD4)); fim(c); }
    public static void chave(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 9; i++) { c.set(3 + i, 12 - i, a(p[3])); c.set(4 + i, 12 - i, a(p[1])); c.set(3 + i, 11 - i, a(p[4])); } c.disc(11.5f, 3.5f, 3.2f, a(p[3])); c.disc(13, 2, 1.6f, 0); c.set(13, 3, 0); c.set(12, 2, 0); c.disc(3.5f, 12, 1.8f, a(p[2])); fim(c, cor); }
    public static void mochila(Canvas c, int cor, int det) { int[] p = p(cor); poly(c, a(p[2]), 3, 4, 13, 4, 14, 14, 2, 14); poly(c, a(p[4]), 3, 4, 13, 4, 12.5f, 7, 3.5f, 7); c.rect(5, 9, 10, 12, a(p[1])); c.frame(5, 9, 10, 12, a(p[3])); c.rect(7, 8, 8, 10, a(det)); c.frame(6, 1, 9, 3, a(p[0])); fim(c, cor); }
    public static void jato(Canvas c, int cor) { int[] p = p(cor); for (int k = 0; k < 2; k++) { int x = 3 + k * 6; c.rect(x, 3, x + 3, 11, a(p[2])); c.line(x, 3, x, 11, a(p[4])); c.line(x + 3, 3, x + 3, 11, a(p[1])); c.rect(x + 1, 1, x + 2, 2, a(p[3])); c.rect(x + 1, 12, x + 2, 12, a(0x3A3D45)); c.set(x + 1, 13, a(0xFFE27A)); c.set(x + 2, 13, a(0xFF9A2E)); c.set(x + 1, 14, a(0xFF7A1A)); } c.rect(7, 5, 8, 9, a(p[0])); fim(c, cor); }

    // ------------------------------------------------------------------ utilitários
    public static void bussola(Canvas c, int cor, boolean rel) { c.disc(7.5f, 7.5f, 6.6f, a(p(cor)[2])); c.disc(7, 7, 6, a(p(cor)[4])); c.disc(7.5f, 7.5f, 4.8f, a(rel ? 0x3A78C8 : 0xF0EAD8)); if (rel) { c.disc(7.5f, 10, 3, a(0x5AA048)); c.disc(7.5f, 5, 1.6f, a(0xFFE070)); } else { c.line(8, 8, 10, 4, a(0xE03028)); c.line(7, 8, 5, 11, a(0x5A6470)); } c.set(7, 7, K); fim(c, cor); }
    public static void mapa(Canvas c) { poly(c, a(0xE0CC9A), 2, 3, 14, 2, 14, 13, 2, 14); for (int y = 3; y < 13; y++) for (int x = 3; x < 13; x++) { float v = c.vn(x, y, 4, 3); c.set(x, y, a(v > 0.58f ? 0x7AA85A : v > 0.48f ? 0xD8C080 : 0x6AA0C8)); } c.set(10, 5, a(0xD02020)); c.set(9, 6, a(0xD02020)); c.set(11, 6, a(0xD02020)); c.set(9, 4, a(0xD02020)); c.set(11, 4, a(0xD02020)); fim(c, 0xB89A60); }
    public static void isqueiro(Canvas c) { int[] p = p(0xB0B6C0); for (int i = 0; i < 26; i++) { float an = 1.2f + i * 0.17f; c.set(Math.round(5.5f + Mth.cos(an) * 3.6f), Math.round(6 + Mth.sin(an) * 3.6f), a(p[3])); c.set(Math.round(5.5f + Mth.cos(an) * 2.8f), Math.round(6 + Mth.sin(an) * 2.8f), a(p[1])); } poly(c, a(0x4A4A50), 8, 8, 13, 9, 13, 14, 8, 13); c.line(8, 8, 11, 9, a(0x8A8A92)); c.set(10, 6, a(0xFFC040)); c.set(12, 5, a(0xFFE080)); fim(c); }
    public static void tesoura(Canvas c, int cor) { int[] p = p(cor); c.line(6, 9, 13, 2, a(p[4])); c.line(7, 9, 14, 3, a(p[2])); c.line(6, 9, 3, 3, a(p[3])); c.line(7, 8, 4, 2, a(p[1])); for (int i = 0; i < 20; i++) { float an = i * Mth.TAU / 20; c.set(Math.round(4.5f + Mth.cos(an) * 2), Math.round(12 + Mth.sin(an) * 2), a(0xB03A2A)); c.set(Math.round(10 + Mth.cos(an) * 2), Math.round(11.5f + Mth.sin(an) * 2), a(0xB03A2A)); } fim(c, cor); }
    public static void vara(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 12; i++) { c.set(2 + i, 14 - i, a(p[2])); c.set(3 + i, 14 - i, a(p[1])); } for (int y = 3; y < 13; y++) c.set(14, y, 0xFFD8D8E0); c.set(14, 13, a(0xD03028)); c.set(13, 14, a(0xE8E8E8)); fim(c, cor); }
    public static void laco(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 40; i++) { float an = i * Mth.TAU / 40; c.set(Math.round(9 + Mth.cos(an) * 5), Math.round(5.5f + Mth.sin(an) * 3.6f), a(p[i % 3 == 0 ? 1 : 3])); } for (int i = 0; i < 8; i++) c.set(7 - i / 2, 9 + i * 3 / 4, a(p[i % 2 == 0 ? 4 : 2])); fim(c, cor); }
    public static void sela(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[2]), 2, 5, 5, 4, 8, 6, 11, 4, 14, 5, 13, 9, 3, 9); poly(c, a(p[4]), 5, 5, 11, 5, 10, 7, 6, 7); c.rect(5, 9, 6, 12, a(p[0])); c.rect(4, 12, 7, 13, a(0xB8BEC8)); c.rect(10, 9, 11, 11, a(p[0])); fim(c, cor); }
    public static void coleira(Canvas c, int cor) { for (int i = 0; i < 48; i++) { float an = i * Mth.TAU / 48; c.set(Math.round(7.5f + Mth.cos(an) * 5.6f), Math.round(6.5f + Mth.sin(an) * 4), a(cor)); c.set(Math.round(7.5f + Mth.cos(an) * 5.6f), Math.round(7.5f + Mth.sin(an) * 4), a(Mth.shade(cor, 0.7f))); } c.disc(7.5f, 12.5f, 1.8f, a(0xF0C040)); fim(c, cor); }
    public static void disco(Canvas c, int cor) { c.disc(7.5f, 7.5f, 7, a(0x26242C)); for (int i = 0; i < 40; i++) { float an = i * Mth.TAU / 40; c.set(Math.round(7.5f + Mth.cos(an) * 5), Math.round(7.5f + Mth.sin(an) * 5), a(0x3C3A44)); } c.disc(7.5f, 7.5f, 2.8f, a(cor)); c.disc(7, 7, 1.2f, a(Mth.mix(cor, 0xFFFFFF, 0.5f))); c.set(7, 7, K); c.set(8, 8, K); c.line(3, 4, 5, 3, a(0x7A7884)); fim(c); }
    public static void ovo(Canvas c, int c1, int c2) { int[] p = p(c1); for (int y = 1; y < 15; y++) for (int x = 2; x < 14; x++) { float dy = (y - 8.5f) / (y < 8.5f ? 7 : 5.6f), dx = (x - 7.5f) / 5.2f; if (dx * dx + dy * dy < 1) c.set(x, y, a(Pal.at(p, Mth.clamp(0.62f - (dx + dy) * 0.35f, 0, 0.99f)))); } int[] q = p(c2); for (int i = 0; i < 7; i++) { int x = 4 + c.r.nextInt(8), y = 4 + c.r.nextInt(9); if (!c.vazio(x, y)) { c.set(x, y, a(q[3])); if (!c.vazio(x + 1, y)) c.set(x + 1, y, a(q[2])); if (!c.vazio(x, y + 1)) c.set(x, y + 1, a(q[2])); } } fim(c, c1); }
    public static void planador(Canvas c, int cor, int c2) { int[] p = p(cor); poly(c, a(p[3]), 7.5f, 2, 15, 6, 13, 14, 10, 9, 7.5f, 11); poly(c, a(p[2]), 7.5f, 2, 0, 6, 2, 14, 5, 9, 7.5f, 11); c.line(7, 3, 2, 12, a(c2)); c.line(8, 3, 13, 12, a(c2)); c.line(7, 4, 1, 7, a(c2)); c.line(8, 4, 14, 7, a(c2)); fim(c, cor); }
    public static void cajado(Canvas c, int cabo, int cor) { int[] p = p(cabo); for (int i = 0; i < 10; i++) { c.set(2 + i, 14 - i, a(p[3])); c.set(3 + i, 14 - i, a(p[1])); } bola(c, 12, 3.5f, 2.6f, 2.6f, p(cor)); c.set(9, 4, a(p[2])); c.set(10, 6, a(p[2])); c.set(12, 7, a(p[2])); c.set(11, 2, 0xFFFFFFFF); fim(c, cabo); }
    public static void tinta(Canvas c, int cor) { po(c, cor); }
    public static void vela(Canvas c, int cor) { int[] p = p(cor); c.rect(6, 6, 9, 14, a(p[3])); c.line(9, 6, 9, 14, a(p[1])); c.set(7, 5, K); c.disc(7.5f, 3, 1.4f, a(0xFFD860)); fim(c, cor); }
    public static void barco(Canvas c, int cor) { int[] p = p(cor); poly(c, a(p[2]), 0.5f, 7, 15.5f, 7, 12, 13, 4, 13); poly(c, a(p[4]), 0.5f, 7, 15.5f, 7, 14.8f, 8.4f, 1.2f, 8.4f); poly(c, a(p[0]), 3, 5.5f, 13, 5.5f, 14, 7, 2, 7); fim(c, cor); }
    public static void carrinho(Canvas c, int cor) { int[] p = p(0x9AA0AA); poly(c, a(p[2]), 1, 4, 15, 4, 13, 12, 3, 12); poly(c, a(p[4]), 1, 4, 15, 4, 14.6f, 5.5f, 1.4f, 5.5f); c.disc(5, 13, 1.6f, a(0x4A4E58)); c.disc(10.5f, 13, 1.6f, a(0x4A4E58)); if (cor >= 0) c.rect(4, 1, 11, 4, a(cor)); fim(c); }
    public static void robo(Canvas c, int cor) { int[] p = p(cor); c.rect(3, 4, 12, 12, a(p[2])); c.frame(3, 4, 12, 12, a(p[1])); c.line(3, 4, 12, 4, a(p[4])); c.rect(5, 6, 6, 8, a(0x60F0FF)); c.rect(9, 6, 10, 8, a(0x60F0FF)); c.rect(5, 10, 10, 10, a(p[0])); c.line(7, 1, 7, 3, a(0x8A8F98)); c.set(7, 1, a(0xFF5040)); c.rect(4, 13, 5, 14, a(0x3A3D45)); c.rect(10, 13, 11, 14, a(0x3A3D45)); fim(c, cor); }

    // ------------------------------------------------------------------ comidas
    public static void fruta(Canvas c, int cor, int folha) { bola(c, 7.5f, 9, 5, 5, p(cor)); c.line(8, 4, 9, 1, a(0x6A4426)); if (folha >= 0) { c.line(10, 2, 12, 1, a(folha)); c.line(10, 3, 12, 2, a(Mth.shade(folha, 0.75f))); } c.set(5, 7, a(Mth.mix(cor, 0xFFFFFF, 0.7f))); fim(c, cor); }
    public static void bagas(Canvas c, int cor, int n) { int[] p = p(cor); float[][] q = {{5, 6}, {10, 5}, {7.5f, 9}, {4, 11}, {11, 10}, {8, 13}}; for (int i = 0; i < n; i++) { bola(c, q[i][0], q[i][1], 2.3f, 2.3f, p); c.set((int) q[i][0] - 1, (int) q[i][1] - 1, a(Mth.mix(cor, 0xFFFFFF, 0.7f))); } c.line(8, 1, 8, 4, a(0x4A7A2A)); c.line(8, 3, 5, 4, a(0x4A7A2A)); fim(c, cor); }
    public static void raiz(Canvas c, int cor, int folha) { int[] p = p(cor); for (int i = 0; i < 10; i++) { float w = 0.8f + i * 0.24f; for (int j = -3; j <= 3; j++) if (Math.abs(j) < w) { c.set(3 + i + (j > 0 ? j : 0), 13 - i + (j < 0 ? j : 0), a(p[Mth.clamp(3 - j - (i % 3 == 0 ? 1 : 0), 0, 4)])); } } c.line(12, 4, 14, 1, a(folha)); c.line(13, 4, 15, 3, a(folha)); c.line(12, 3, 11, 0, a(Mth.shade(folha, 0.8f))); fim(c, cor); }
    public static void espiga(Canvas c, int cor, int folha) { int[] p = p(cor); for (int i = 0; i < 10; i++) for (int j = -2; j <= 2; j++) if (i < 9 || Math.abs(j) < 2) c.set(4 + i + (j > 0 ? j : 0) - 1, 12 - i + (j < 0 ? j : 0), a(p[((i + j) & 1) == 0 ? 4 : 2])); c.line(2, 13, 6, 5, a(folha)); c.line(3, 14, 11, 11, a(folha)); c.line(2, 14, 7, 11, a(Mth.shade(folha, 0.8f))); fim(c, cor); }
    public static void graos(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 9; i++) { int x = 3 + (i * 5) % 11, y = 3 + (i * 7) % 11; c.set(x, y, a(p[4])); c.set(x + 1, y, a(p[2])); c.set(x, y + 1, a(p[2])); } fim(c, cor); }
    public static void carne(Canvas c, int cor, int gord) { int[] p = p(cor); poly(c, a(p[2]), 3, 5, 8, 2, 13, 4, 14, 9, 11, 13, 5, 14, 2, 10); for (int y = 3; y < 13; y++) for (int x = 3; x < 13; x++) if (!c.vazio(x, y)) c.set(x, y, a(Pal.at(p, Mth.clamp(c.vn(x, y, 3 > 2 ? 4 : 2, 1) * 0.9f + 0.1f, 0, 0.99f)))); c.line(3, 6, 8, 3, a(gord)); c.line(8, 3, 12, 4, a(gord)); c.line(4, 9, 8, 7, a(Mth.mix(gord, cor, 0.4f))); c.line(8, 10, 11, 8, a(Mth.mix(gord, cor, 0.4f))); fim(c, cor); }
    public static void coxa(Canvas c, int cor) { int[] p = p(cor); bola(c, 9, 6.5f, 5, 4.6f, p); poly(c, a(p[1]), 5, 8, 8, 11, 5, 13, 3, 11); c.line(4, 12, 2, 14, a(0xF0E8D8)); c.line(3, 12, 1, 13, a(0xF0E8D8)); c.set(2, 12, a(0xF0E8D8)); c.set(4, 14, a(0xF0E8D8)); fim(c, cor); }
    public static void peixe(Canvas c, int cor, int barriga) { int[] p = p(cor); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float dx = (x - 7) / 6.2f, dy = (y - 8) / 3.4f; if (dx * dx + dy * dy < 1) c.set(x, y, a(y > 9 ? barriga : Pal.at(p, Mth.clamp(0.8f - (y - 4) * 0.12f + ((x + y) % 3 == 0 ? 0.15f : 0), 0, 0.99f)))); } poly(c, a(p[1]), 12, 8, 16, 4, 16, 12); poly(c, a(p[1]), 6, 5, 10, 5, 9, 2); c.set(3, 7, 0xFFFFFFFF); c.set(3, 8, K); c.line(5, 7, 5, 9, a(p[0])); fim(c, cor); }
    public static void pao(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 40; i++) { float t = i / 39f; bola(c, 4 + t * 8, 11 - t * 6, 3.1f, 3.1f, p); } for (int i = 0; i < 3; i++) c.line(4 + i * 3, 7 - i * 2 + 1, 7 + i * 3, 10 - i * 2 + 1, a(p[4])); fim(c, cor); }
    public static void tigela(Canvas c, int caldo, int det, int det2) { int[] p = p(0x8A5A30); poly(c, a(p[2]), 1.5f, 7, 14.5f, 7, 12, 13, 10, 14.5f, 6, 14.5f, 4, 13); poly(c, a(p[4]), 1.5f, 7, 5, 7, 6, 14, 4, 13); for (int x = 1; x < 15; x++) for (int y = 3; y < 10; y++) if (Mth.sq((x - 7.5f) / 6.6f) + Mth.sq((y - 6.5f) / 2.7f) < 1) c.set(x, y, a(Mth.shade(caldo, 0.9f + c.vn(x, y, 2, 1) * 0.25f))); for (int i = 0; i < 7; i++) { int x = 3 + c.r.nextInt(9), y = 5 + c.r.nextInt(3); c.set(x, y, a(i % 2 == 0 ? det : det2)); c.set(x + 1, y, a(i % 2 == 0 ? det : det2)); } fim(c); }
    public static void bolo(Canvas c, int massa, int cob, int topo) { int[] p = p(massa); poly(c, a(p[3]), 1, 7, 13, 5, 14, 12, 2, 14); poly(c, a(cob), 1, 7, 7, 3, 13, 5, 13, 7, 1, 9); c.line(2, 11, 13, 9, a(cob)); c.disc(8, 4, 1.3f, a(topo)); fim(c, massa); }
    public static void copo(Canvas c, int cor, int canudo) { poly(c, 0xD0E0EEF4, 3, 4, 13, 4, 12, 15, 4, 15); int[] p = p(cor); poly(c, a(p[2]), 4, 6, 12, 6, 11, 14, 5, 14); poly(c, a(p[4]), 4, 6, 6, 6, 6.5f, 14, 5, 14); if (canudo >= 0) c.line(8, 6, 11, 0, a(canudo)); fim(c, cor); }
    public static void quadrado(Canvas c, int cor, int det) { int[] p = p(cor); poly(c, a(p[3]), 3, 5, 10, 3, 14, 7, 7, 9); poly(c, a(p[2]), 3, 5, 7, 9, 7, 13, 3, 9); poly(c, a(p[1]), 7, 9, 14, 7, 14, 11, 7, 13); for (int i = 0; i < 5; i++) { int x = 4 + c.r.nextInt(9), y = 5 + c.r.nextInt(6); if (!c.vazio(x, y)) c.set(x, y, a(det)); } fim(c, cor); }
    public static void bolinhas(Canvas c, int cor, int n, int det) { int[] p = p(cor); float[][] q = {{5, 9}, {11, 9}, {8, 5}}; for (int i = 0; i < n; i++) bola(c, q[i][0], q[i][1], 3.4f, 3.4f, p); for (int i = 0; i < 9; i++) { int x = 2 + c.r.nextInt(12), y = 2 + c.r.nextInt(11); if (!c.vazio(x, y)) c.set(x, y, a(det)); } fim(c, cor); }
    public static void folha(Canvas c, int cor) { int[] p = p(cor); for (int i = 0; i < 12; i++) { float w = Mth.sin(i / 11f * Mth.PI) * 3.4f + 0.4f; for (int j = -4; j <= 4; j++) if (Math.abs(j) < w) c.set(3 + i + (j > 0 ? j : 0) - 1, 13 - i + (j < 0 ? j : 0), a(p[j < 0 ? 3 : 2])); c.set(2 + i, 13 - i, a(p[4])); } fim(c, cor); }
    public static void garrafa(Canvas c, int cor, int rot) { c.rect(6, 0, 9, 1, a(0xC83028)); c.rect(6, 2, 9, 4, a(cor)); c.rect(4, 5, 11, 15, a(cor)); c.line(4, 5, 4, 14, a(Mth.mix(cor, 0xFFFFFF, 0.5f))); c.line(11, 5, 11, 14, a(Mth.shade(cor, 0.6f))); c.rect(4, 8, 11, 12, a(rot)); c.rect(6, 9, 9, 11, a(Mth.mix(rot, 0xFFFFFF, 0.6f))); fim(c, cor); }
    public static void espeto(Canvas c, int c1, int c2) { for (int i = 0; i < 14; i++) c.set(1 + i, 14 - i, a(0xC8A868)); int[] p = p(c1), q = p(c2); for (int k = 0; k < 4; k++) bola(c, 5 + k * 2.4f, 10.4f - k * 2.4f, 1.9f, 1.9f, k % 2 == 0 ? p : q); fim(c, c1); }
}
