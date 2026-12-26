package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Desenho de lâminas, ferramentas, arcos, escudos e armaduras na diagonal do ícone. */
public final class Blade {
    private Blade() {}
    static int a(int rgb) { return 0xFF000000 | rgb; }

    /** Estilos de espada: comprimento, largura, curvatura, guarda, forma da ponta, dentes. */
    public static final class Forma {
        public final float ini, fim, larg, curva, guarda; public final int ponta, serra, extra;
        public Forma(float ini, float fim, float larg, float curva, float guarda, int ponta, int serra, int extra) { this.ini = ini; this.fim = fim; this.larg = larg; this.curva = curva; this.guarda = guarda; this.ponta = ponta; this.serra = serra; this.extra = extra; }
    }

    /** Pinta uma espada na diagonal. gema < 0 = sem; brilho = cor do fio luminoso ou -1. */
    public static void espada(Canvas c, Forma f, int cor, int guarda, int cabo, int gema, int brilho) {
        int[] l = Pal.ramp(cor, 5, 0.34f), g = Pal.ramp(guarda, 5, 0.34f), h = Pal.ramp(cabo, 5, 0.3f);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float u = (x + 15 - y) / 2f, v = (x - 15 + y) / 2f, q = (u - f.ini) / (f.fim - f.ini);
            if (u < f.ini + 0.1f && Math.abs(v) < 0.6f && u > 0.4f) c.set(x, y, a(h[((int) (u * 2) & 1) == 0 ? 3 : 1]));
            if (u <= 1.1f && Math.abs(v) <= 0.6f) c.set(x, y, a(g[3]));
            if (q >= 0 && q <= 1.001f) {
                float cv = f.curva * 4 * (q * q), w = f.larg;
                if (f.ponta == 0) w *= q > 0.82f ? (1 - q) / 0.18f + 0.25f : 1; // reta com ponta
                else if (f.ponta == 1) w *= 1.05f - q * 0.75f; // triangular
                else if (f.ponta == 2) w *= q > 0.6f && q < 0.92f ? 1.45f : q >= 0.92f ? 0.7f : 0.85f; // alargada
                else if (f.ponta == 3) w *= q > 0.9f ? 0.9f : 1; // quadrada
                else if (f.ponta == 4) w *= Mth.sin(Math.min(1, q * 1.02f + 0.12f) * Mth.PI) * 0.8f + 0.5f; // folha
                else if (f.ponta == 5) w = q > 0.66f ? Math.max(0.3f, 1.9f * (1 - q) / 0.34f + 0.3f) : 0.55f; // lança
                if (f.serra == 1) w += ((int) (u * 1.6f) & 1) * 0.55f; else if (f.serra == 2) cv += Mth.sin(u * 2.1f) * 0.7f;
                float s = v - cv;
                if (Math.abs(s) <= w + 0.05f) { boolean borda = Math.abs(s) > w - 0.55f; int k = s < -0.2f ? 4 : s > 0.2f ? borda ? 1 : 2 : 3; if (brilho >= 0 && Math.abs(s) < 0.3f) c.set(x, y, a(brilho)); else c.set(x, y, a(l[k])); }
            }
            float gu = u - f.ini; if (Math.abs(gu) < 0.62f && Math.abs(v) <= f.guarda) c.set(x, y, a(g[v < 0 ? 4 : 2]));
        }
        if (f.extra == 1) { for (int i = 0; i < 4; i++) c.set(12 + i / 2, 4 + i, a(l[2])); } // gancho
        else if (f.extra == 2) { for (int s = -1; s <= 1; s += 2) for (float t = 0; t < 1; t += 0.12f) { float u = f.fim - 4 + t * 3.6f, v = s * (1.6f + (t < 0.3f ? t * 3 : 1)); put(c, u, v, a(l[s < 0 ? 4 : 2])); } } // tridente
        else if (f.extra == 3) { for (float t = 0; t < 1; t += 0.06f) { float u = f.fim - 1 - Mth.sin(t * 2.2f) * 1.2f, v = 0.5f + t * 6.2f; for (float w = 0; w < 1.6f * (1 - t) + 0.5f; w += 0.4f) put(c, u - w - t * t * 3, v, a(l[w < 0.5f ? 4 : 2])); } } // foice
        else if (f.extra == 4) { for (int s = -1; s <= 1; s += 2) for (float t = 0; t < 4; t += 0.4f) for (float k = 0; k < 3.6f - t * 0.2f; k += 0.4f) put(c, f.fim - 4.4f + k + Math.abs(t - 2) * 0.25f, s * (0.8f + t), a(l[t > 3 ? 4 : s < 0 ? 3 : 2])); } // machado duplo
        else if (f.extra == 5) { for (float t = 0; t < Mth.TAU; t += 0.3f) put(c, f.ini - 0.1f + Mth.cos(t) * 1.5f, 1.8f + Mth.sin(t) * 1.6f, a(g[3])); } // guarda em laço
        else if (f.extra == 6) { for (float t = 0; t < 1; t += 0.1f) put(c, f.ini + 1 + t * 4, 2.2f, a(l[2])); }
        if (gema >= 0) { put(c, f.ini, 0, a(Mth.mix(gema, 0xFFFFFF, 0.35f))); put(c, f.ini, 0.5f, a(gema)); put(c, 1, 0, a(gema)); }
        c.outline(a(Mth.mix(Mth.shade(cor, 0.25f), 0x18141E, 0.45f)));
    }
    private static void put(Canvas c, float u, float v, int cor) { c.set(Math.round(u + v), Math.round(15 - u + v), cor); }

    /** tipo segue Tool.*: picareta, machado, pá, enxada, (tesoura), (espada), martelo, foice. */
    public static void ferramenta(Canvas c, int tipo, int cor, int cabo) {
        int[] l = Pal.ramp(cor, 5, 0.34f), h = Pal.ramp(cabo, 5, 0.3f); int fim = tipo == 3 ? 10 : 12;
        for (int i = 0; i < fim; i++) { c.set(2 + i, 14 - i, a(h[3])); c.set(3 + i, 14 - i, a(h[1])); }
        if (tipo == 1) for (float t = -1; t <= 1; t += 0.04f) { float an = -Mth.PI / 4 + t * 1.02f, r = 9.6f; for (float w = 0; w < 2.1f * (1.15f - Math.abs(t)); w += 0.4f) c.set(Math.round(4.6f + Mth.cos(an) * (r - w)), Math.round(11.4f + Mth.sin(an) * (r - w)), a(l[t < 0 ? w < 0.8f ? 4 : 3 : w < 0.8f ? 3 : 1])); }
        else if (tipo == 2) { Art.poly(c, a(l[2]), 7, 1, 11, 1, 14, 5, 11, 8, 7, 9, 5, 6); Art.poly(c, a(l[4]), 7, 1, 9, 3, 7, 7, 5, 6); c.line(6, 3, 5, 6, a(l[4])); for (int i = 9; i < 12; i++) { c.set(2 + i, 14 - i, a(h[3])); c.set(3 + i, 14 - i, a(h[1])); } }
        else if (tipo == 3) { Art.poly(c, a(l[2]), 9, 5, 11, 2, 14.5f, 1, 14.5f, 4.5f, 12, 7.5f, 10, 7); Art.poly(c, a(l[4]), 9, 5, 11, 2, 14, 1, 11, 5); }
        else if (tipo == 4) { for (float t = 0; t < 1; t += 0.05f) { float x = 13 - t * 7, y = 2 - t * 0.4f + t * t * 2.6f; c.set(Math.round(x), Math.round(y), a(l[4])); c.set(Math.round(x), Math.round(y + 1), a(l[2])); if (t > 0.5f) c.set(Math.round(x), Math.round(y + 2), a(l[1])); } }
        else if (tipo == 7) { Art.poly(c, a(l[2]), 5, 4, 9, 0.5f, 15, 7, 11, 10.5f); Art.poly(c, a(l[4]), 5, 4, 9, 0.5f, 10.5f, 2, 6.5f, 5.5f); Art.poly(c, a(l[1]), 13, 5, 15, 7, 11, 10.5f, 9.5f, 9); c.set(9, 5, a(h[4])); }
        else if (tipo == 8) for (float t = 0; t < 1; t += 0.03f) { float an = -0.5f - t * 2.3f, r = 6.6f; for (float w = 0; w < 1.8f * (1 - t) + 0.5f; w += 0.4f) c.set(Math.round(8.4f + Mth.cos(an) * (r - w)), Math.round(8.2f + Mth.sin(an) * (r - w)), a(l[w < 0.5f ? 4 : 2])); }
        c.outline(a(Mth.mix(Mth.shade(cor, 0.25f), 0x18141E, 0.45f)));
    }

    public static void arco(Canvas c, int cor, int corda, float puxa) {
        int[] p = Pal.ramp(cor, 5, 0.34f);
        for (float t = -1; t <= 1; t += 0.03f) { float an = -Mth.PI / 4 + t * 1.35f, r = 8.6f; int x = Math.round(4.6f + Mth.cos(an) * r), y = Math.round(11.4f + Mth.sin(an) * r); c.set(x, y, a(p[3])); c.set(x - 1, y, a(p[4])); c.set(x, y + 1, a(p[1])); }
        c.line(2, 3, Math.round(6 - puxa * 3), Math.round(9 + puxa * 3), a(corda)); c.line(Math.round(6 - puxa * 3), Math.round(9 + puxa * 3), 12, 13, a(corda)); c.disc(10.5f, 5, 1.2f, a(p[0])); c.outline(a(0x1C1720));
    }
    public static void besta(Canvas c, int cor, int metal) { int[] p = Pal.ramp(cor, 5, 0.3f), m = Pal.ramp(metal, 5, 0.3f); for (int i = 0; i < 11; i++) { c.set(2 + i, 14 - i, a(p[3])); c.set(3 + i, 14 - i, a(p[1])); c.set(2 + i, 13 - i, a(p[2])); } for (float t = -1; t <= 1; t += 0.04f) { float an = -Mth.PI / 4 + t * 1.2f; c.set(Math.round(7 + Mth.cos(an) * 6.4f), Math.round(9 + Mth.sin(an) * 6.4f), a(m[t < 0 ? 4 : 2])); } c.line(4, 4, 8, 8, a(0xE8E8E8)); c.line(8, 8, 12, 12, a(0xE8E8E8)); c.outline(a(0x1C1720)); }
    public static void flecha(Canvas c, int ponta, int pena) { for (int i = 0; i < 11; i++) c.set(3 + i, 12 - i, a(0x8A6438)); int[] p = Pal.ramp(ponta, 5, 0.3f); Art.poly(c, a(p[3]), 14.5f, 0.5f, 14, 5, 10.5f, 1.5f); c.set(13, 3, a(p[1])); int q = a(pena); c.line(2, 11, 4, 9, q); c.line(3, 13, 6, 11, q); c.line(1, 12, 3, 10, q); c.line(3, 14, 5, 12, q); c.outline(a(0x1C1720)); }
    public static void escudo(Canvas c, int cor, int borda, int emblema) { int[] p = Pal.ramp(cor, 5, 0.28f), b = Pal.ramp(borda, 5, 0.3f); Art.poly(c, a(b[3]), 2, 2, 14, 2, 14, 9, 8, 15.5f, 2, 9); Art.poly(c, a(p[2]), 3, 3, 13, 3, 13, 9, 8, 14, 3, 9); Art.poly(c, a(p[4]), 3, 3, 8, 3, 8, 14, 3, 9); c.disc(7.5f, 7, 2.2f, a(emblema)); c.disc(7, 6.5f, 1, a(Mth.mix(emblema, 0xFFFFFF, 0.5f))); c.outline(a(0x1C1720)); }

    /** Peças de armadura: 0 botas, 1 calça, 2 peito, 3 capacete. est escolhe detalhes. */
    public static void armadura(Canvas c, int peca, int est, int cor, int cor2, int brilho) {
        int[] p = Pal.ramp(cor, 5, 0.32f), q = Pal.ramp(cor2, 5, 0.32f); int g = brilho >= 0 ? a(brilho) : a(q[3]);
        if (peca == 3) {
            Art.poly(c, a(p[2]), 3, 6, 5, 3, 11, 3, 13, 6, 13, 13, 10.5f, 13, 10.5f, 9, 5.5f, 9, 5.5f, 13, 3, 13); Art.poly(c, a(p[4]), 3, 6, 5, 3, 8, 3, 7, 7, 4.5f, 8, 4.5f, 13, 3, 13); c.line(4, 8, 11, 8, a(q[2]));
            if (est % 5 == 1) { c.line(8, 0, 8, 3, a(q[3])); c.line(7, 1, 7, 2, a(q[4])); c.line(9, 1, 10, 3, a(q[2])); } else if (est % 5 == 2) { c.line(2, 6, 0, 2, a(q[4])); c.line(13, 6, 15, 2, a(q[2])); c.line(1, 5, 1, 3, a(q[3])); c.line(14, 5, 14, 3, a(q[2])); } else if (est % 5 == 3) { for (int i = 0; i < 4; i++) c.line(4 + i * 2, 2, 4 + i * 2, 1 - (i % 2), a(q[4])); } else if (est % 5 == 4) { c.rect(5, 9, 10, 10, a(0x1C1720)); c.set(6, 10, g); c.set(9, 10, g); c.rect(5, 11, 10, 13, a(p[1])); }
            c.set(8, 5, g);
        } else if (peca == 2) {
            Art.poly(c, a(p[2]), 1, 3, 5, 2, 6.5f, 4, 9.5f, 4, 11, 2, 15, 3, 15, 8, 12, 8, 12, 14, 4, 14, 4, 8, 1, 8); Art.poly(c, a(p[4]), 1, 3, 5, 2, 6, 4.5f, 5.5f, 9, 5.5f, 14, 4, 14, 4, 8, 1, 8); c.line(4, 10, 11, 10, a(q[2])); c.line(8, 5, 8, 13, a(p[1]));
            if (est % 5 == 1) { c.rect(1, 3, 3, 4, a(q[3])); c.rect(12, 3, 14, 4, a(q[3])); } else if (est % 5 == 2) { c.line(1, 2, 0, 0, a(q[4])); c.line(3, 2, 3, 0, a(q[4])); c.line(12, 2, 12, 0, a(q[3])); c.line(14, 2, 15, 0, a(q[3])); } else if (est % 5 == 3) { c.line(5, 5, 10, 12, a(q[3])); } else if (est % 5 == 4) { c.rect(5, 11, 10, 12, a(q[1])); }
            c.disc(7.5f, 7.5f, 1.6f, g);
        } else if (peca == 1) {
            Art.poly(c, a(p[2]), 3, 2, 13, 2, 13.5f, 14.5f, 9.5f, 14.5f, 8.5f, 7, 7.5f, 7, 6.5f, 14.5f, 2.5f, 14.5f); Art.poly(c, a(p[4]), 3, 2, 6, 2, 4.8f, 14.5f, 2.5f, 14.5f); c.rect(3, 2, 12, 3, a(q[2])); c.rect(7, 2, 8, 3, g); if (est % 3 == 1) { c.rect(3, 9, 5, 10, a(q[3])); c.rect(10, 9, 12, 10, a(q[3])); } else if (est % 3 == 2) c.line(3, 13, 6, 13, a(q[3]));
        } else {
            Art.poly(c, a(p[2]), 2.5f, 4, 6.5f, 4, 6.5f, 13, 0.5f, 13, 0.5f, 10, 2.5f, 9); Art.poly(c, a(p[2]), 9.5f, 4, 13.5f, 4, 13.5f, 9, 15.5f, 10, 15.5f, 13, 9.5f, 13); c.line(3, 4, 3, 9, a(p[4])); c.line(10, 4, 10, 12, a(p[4])); c.line(1, 13, 6, 13, a(q[1])); c.line(9, 13, 14, 13, a(q[1])); c.line(2, 5, 6, 5, a(q[3])); c.line(9, 5, 13, 5, a(q[3])); if (est % 3 == 1) { c.set(5, 8, g); c.set(10, 8, g); }
        }
        c.outline(a(Mth.mix(Mth.shade(cor, 0.25f), 0x18141E, 0.45f)));
    }
}
