package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Pintores de plantas, plantações, corais e cogumelos (fundo transparente). */
public final class Plants {
    private Plants() {}
    static int a(int rgb) { return 0xFF000000 | rgb; }
    static final int[] VERDE = {0x2C5A1E, 0x3A7327, 0x4C8C32, 0x64A543, 0x82BE58};

    static void caule(Canvas c, int x, int topo, int[] g) {
        for (int y = topo; y < 16; y++) c.set(x, y, a(g[(y & 1) + 1]));
        c.set(x - 1, 13, a(g[2])); c.set(x - 2, 12, a(g[3])); c.set(x + 1, 11, a(g[2])); c.set(x + 2, 10, a(g[3]));
    }

    /** forma: 0 margarida 1 tulipa 2 rosa 3 espiga 4 orquídea 5 lírio 6 bola 7 girassol 8 estrela 9 sino. */
    public static void flor(Canvas c, int cor, int miolo, int forma) {
        int[] g = VERDE; int cl = Mth.mix(cor, 0xFFFFFF, 0.35f), es = Mth.shade(cor, 0.72f);
        switch (forma) {
            case 0:
                caule(c, 8, 7, g);
                for (int i = 0; i < 8; i++) { float an = i * Mth.TAU / 8; int x = Math.round(8 + Mth.cos(an) * 2.4f), y = Math.round(5 + Mth.sin(an) * 2.4f); c.set(x, y, a((i & 1) == 0 ? cor : cl)); c.set(Math.round(8 + Mth.cos(an) * 1.4f), Math.round(5 + Mth.sin(an) * 1.4f), a(cor)); }
                c.rect(7, 4, 8, 5, a(miolo)); break;
            case 1:
                caule(c, 8, 7, g);
                c.rect(6, 3, 10, 6, a(cor)); c.set(6, 2, a(cl)); c.set(8, 2, a(cl)); c.set(10, 2, a(cl)); c.line(10, 3, 10, 6, a(es)); c.line(7, 7, 9, 7, a(es)); c.set(7, 4, a(cl)); break;
            case 2:
                caule(c, 8, 7, g);
                c.disc(8, 5, 2.7f, a(cor)); c.set(7, 4, a(cl)); c.set(8, 3, a(cl)); c.set(9, 5, a(es)); c.set(8, 6, a(es)); c.set(8, 5, a(miolo)); c.set(10, 6, a(es)); break;
            case 3:
                for (int k = 0; k < 3; k++) { int x = 4 + k * 4, t = 3 + (k == 1 ? 0 : 2); for (int y = t; y < 16; y++) c.set(x, y, a(g[1 + (y & 1)])); for (int y = t; y < t + 7; y++) { c.set(x, y, a((y & 1) == 0 ? cor : es)); if ((y & 1) == 0) { c.set(x - 1, y, a(cl)); c.set(x + 1, y, a(cor)); } } } break;
            case 4:
                caule(c, 7, 8, g); c.set(8, 7, a(g[2])); c.set(9, 6, a(g[2]));
                c.rect(9, 3, 11, 5, a(cor)); c.set(8, 4, a(cl)); c.set(12, 4, a(cl)); c.set(10, 2, a(cl)); c.set(10, 6, a(es)); c.set(10, 4, a(miolo)); c.rect(4, 6, 6, 7, a(cor)); c.set(5, 5, a(cl)); c.set(5, 7, a(miolo)); break;
            case 5:
                caule(c, 8, 8, g);
                c.line(4, 3, 7, 7, a(cor)); c.line(12, 3, 9, 7, a(cor)); c.line(8, 2, 8, 7, a(cl)); c.line(5, 3, 7, 6, a(cl)); c.line(11, 3, 9, 6, a(es)); c.set(8, 5, a(miolo)); c.set(7, 4, a(miolo)); c.set(9, 4, a(miolo)); break;
            case 6:
                caule(c, 8, 8, g); c.disc(8, 5, 3.5f, a(cor));
                for (int y = 1; y < 10; y++) for (int x = 4; x < 13; x++) if (!c.vazio(x, y) && y < 9 && ((x + y) & 1) == 0) c.set(x, y, a(y < 5 ? cl : es)); break;
            case 7:
                caule(c, 8, 8, g);
                for (int i = 0; i < 16; i++) { float an = i * Mth.TAU / 16; for (float q = 2; q < 5.2f; q += 0.5f) c.set(Math.round(8 + Mth.cos(an) * q), Math.round(5 + Mth.sin(an) * q), a((i & 1) == 0 ? cor : es)); }
                c.disc(8, 5, 2.2f, a(miolo)); c.set(7, 4, a(Mth.shade(miolo, 1.4f))); break;
            case 8:
                caule(c, 8, 7, g);
                for (int i = 0; i < 5; i++) { float an = i * Mth.TAU / 5 - Mth.PI / 2; for (float q = 0; q < 4.3f; q += 0.5f) c.set(Math.round(8 + Mth.cos(an) * q), Math.round(5 + Mth.sin(an) * q), a(q > 2.5f ? cl : cor)); }
                c.set(8, 5, a(miolo)); break;
            default:
                for (int y = 4; y < 16; y++) c.set(6, y, a(g[1 + (y & 1)])); c.line(6, 4, 10, 3, a(g[2]));
                for (int k = 0; k < 3; k++) { int x = 6 + k * 2 + (k > 1 ? 1 : 0), y = 5 + (k == 1 ? 1 : 0); c.rect(x, y, x + 1, y + 2, a(cor)); c.set(x, y + 3, a(cl)); c.set(x + 1, y + 3, a(es)); }
                c.set(5, 12, a(g[3])); c.set(7, 13, a(g[3]));
        }
    }

    /** Tufo de capim em cinza (tingido pelo bioma) ou na paleta dada. */
    public static void capim(Canvas c, int[] p, int alt, int laminas) {
        for (int i = 0; i < laminas; i++) {
            float x = 1.5f + i * 13f / (laminas - 1) + c.r.range(-0.6f, 0.6f), curva = c.r.range(-0.32f, 0.32f);
            int h = Math.max(3, alt - c.r.nextInt(Math.max(1, alt / 2)));
            for (int j = 0; j < h; j++) c.set(Math.round(x + curva * j * (0.4f + j * 0.06f)), 15 - j, a(Pal.at(p, Mth.clamp(j / (float) h * 0.9f + 0.08f, 0, 0.999f))));
        }
    }

    public static void samambaia(Canvas c, int[] p) {
        for (int k = 0; k < 5; k++) {
            float an = -Mth.PI / 2 + (k - 2) * 0.55f;
            for (int j = 0; j < 12 - Math.abs(k - 2) * 2; j++) {
                float x = 8 + Mth.cos(an) * j, y = 15 + Mth.sin(an) * j + (j * j) * 0.012f * Math.abs(k - 2);
                c.set(Math.round(x), Math.round(y), a(p[1]));
                if ((j & 1) == 1) { c.set(Math.round(x) - 1, Math.round(y), a(p[3])); c.set(Math.round(x) + 1, Math.round(y), a(p[2])); if (j < 7) { c.set(Math.round(x) - 2, Math.round(y) + 1, a(p[2])); c.set(Math.round(x) + 2, Math.round(y) + 1, a(p[3])); } }
            }
        }
    }

    public static void arbusto(Canvas c, int[] galho) {
        for (int k = 0; k < 7; k++) {
            float x = 8, y = 15, dx = c.r.range(-0.9f, 0.9f), dy = -1;
            int n = c.r.range(6, 12);
            for (int j = 0; j < n; j++) { c.set(Math.round(x), Math.round(y), a(galho[c.r.nextInt(galho.length)])); x += dx; y += dy; if (c.r.chance(0.3f)) dx = c.r.range(-1.1f, 1.1f); }
        }
    }

    public static void cogumelo(Canvas c, int[] chapeu, int[] pe, int pinta) {
        c.rect(7, 9, 8, 15, a(pe[2])); for (int y = 9; y < 16; y++) c.set(8, y, a(pe[1]));
        for (int y = 4; y <= 9; y++) { int w = y == 4 ? 2 : y == 5 ? 4 : 5; for (int x = 8 - w; x < 8 + w; x++) c.set(x, y, a(Pal.at(chapeu, Mth.clamp(1.0f - (y - 4) * 0.15f - (x - 3) * 0.05f, 0, 0.999f)))); }
        for (int x = 4; x < 12; x++) c.set(x, 9, a(pe[0]));
        if (pinta >= 0) { c.set(5, 6, a(pinta)); c.set(6, 6, a(pinta)); c.set(9, 5, a(pinta)); c.set(10, 7, a(pinta)); c.set(7, 8, a(pinta)); }
    }

    /** estilo: 0 grão 1 raiz 2 alto 3 arbusto 4 rasteiro. t = 0..1 crescimento. */
    public static void cultivo(Canvas c, int estilo, float t, int[] fol, int fruto) {
        int f2 = Mth.shade(fruto, 0.72f), f1 = Mth.mix(fruto, 0xFFFFFF, 0.35f);
        switch (estilo) {
            case 0: {
                int h = 3 + (int) (t * 11);
                for (int x = 1; x < 15; x += 2) {
                    int hh = Math.max(2, h - c.r.nextInt(3)), base = t > 0.95f ? Mth.mix(fol[2], fruto, 0.7f) : fol[1 + c.r.nextInt(3)];
                    for (int j = 0; j < hh; j++) c.set(x + (j > hh * 0.7f && c.r.chance(0.3f) ? 1 : 0), 15 - j, a(Mth.shade(base, 0.75f + 0.4f * j / hh)));
                    if (t > 0.6f) for (int j = 0; j < 4; j++) { int k = t > 0.95f ? fruto : Mth.mix(fol[3], fruto, 0.35f); c.set(x, 15 - hh + j, a((j & 1) == 0 ? k : Mth.shade(k, 0.8f))); if ((j & 1) == 0) c.set(x + 1, 15 - hh + j, a(Mth.shade(k, 1.12f))); }
                }
                break;
            }
            case 1: {
                int h = 2 + (int) (t * 7);
                for (int k = 0; k < 4; k++) {
                    int x = 2 + k * 4;
                    for (int j = 0; j < h; j++) { c.set(x, 15 - j, a(fol[1])); if (j > 1) { c.set(x - 1 - (j > 4 ? 1 : 0), 15 - j, a(fol[3])); c.set(x + 1 + (j > 4 && (k & 1) == 0 ? 1 : 0), 15 - j, a(fol[2])); } }
                    if (t > 0.95f) { c.set(x, 15, a(fruto)); c.set(x + 1, 15, a(f2)); c.set(x, 14, a(f1)); }
                }
                break;
            }
            case 2: {
                int h = 3 + (int) (t * 12);
                for (int k = 0; k < 3; k++) {
                    int x = 3 + k * 5;
                    for (int j = 0; j < h; j++) { c.set(x, 15 - j, a(fol[1 + (j & 1)])); if (j % 3 == 2) { c.set(x - 1, 14 - j, a(fol[3])); c.set(x - 2, 14 - j, a(fol[2])); c.set(x + 1, 13 - j, a(fol[3])); c.set(x + 2, 14 - j, a(fol[2])); } }
                    if (t > 0.95f) { c.rect(x + 1, 6 + k % 2, x + 1, 9 + k % 2, a(fruto)); c.set(x + 1, 6 + k % 2, a(f1)); c.set(x + 2, 8 + k % 2, a(f2)); }
                }
                break;
            }
            case 3: {
                float rr = 1.6f + t * 5f; float cy = 15 - rr * 0.95f;
                for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                    float d = (float) Math.sqrt(Mth.sq(x - 7.5f) + Mth.sq((y - cy) * 1.05f)) + c.vn(x, y, 2, 1) * 2.2f - 1f;
                    if (d < rr) c.set(x, y, a(Pal.at(fol, Mth.clamp(c.vn(x, y, 2, 3) * 0.7f + (cy - y) * 0.05f + 0.2f, 0, 0.999f))));
                }
                if (t > 0.6f) for (int i = 0; i < 7; i++) { int x = c.r.range(3, 12), y = c.r.range(5, 13); if (c.vazio(x, y)) continue; int k = t > 0.95f ? fruto : Mth.mix(fruto, 0xF4F0D0, 0.75f); c.set(x, y, a(k)); if (t > 0.95f) { c.set(x + 1, y, a(f2)); c.set(x, y + 1, a(f2)); c.set(x, y - 1, a(f1)); } }
                break;
            }
            default: {
                int n = 2 + (int) (t * 10);
                for (int i = 0; i < n; i++) { int x = c.r.range(1, 13), y = c.r.range(11, 14); c.set(x, y, a(fol[3])); c.set(x + 1, y, a(fol[2])); c.set(x, y + 1, a(fol[1])); c.set(x + 1, y + 1, a(fol[1])); }
                if (t > 0.95f) for (int i = 0; i < 4; i++) { int x = 2 + i * 4, y = 13 + (i & 1); c.set(x, y, a(fruto)); c.set(x + 1, y, a(fruto)); c.set(x, y + 1, a(f2)); c.set(x, y - 1, a(fol[4])); }
            }
        }
    }

    /** forma: 0 tubo 1 cérebro 2 leque 3 galhada 4 chifre. */
    public static void coral(Canvas c, int[] p, int forma) {
        switch (forma % 5) {
            case 0: for (int k = 0; k < 4; k++) { int x = 1 + k * 4, h = 6 + c.r.nextInt(7); c.rect(x, 16 - h, x + 1, 15, a(p[2])); for (int y = 16 - h; y < 16; y++) c.set(x + 1, y, a(p[1])); c.set(x, 15 - h, a(p[4])); c.set(x + 1, 15 - h, a(p[0])); } break;
            case 1: c.disc(8, 11, 5.4f, a(p[2])); for (int y = 5; y < 16; y++) for (int x = 2; x < 15; x++) if (!c.vazio(x, y) && c.vn(x, y, 2, 1) > 0.55f) c.set(x, y, a(p[4])); break;
            case 2: for (int k = -4; k <= 4; k++) for (int j = 0; j < 12 - Math.abs(k); j++) c.set(Math.round(8 + k * j * 0.14f), 15 - j, a(p[(j + k + 8) % 3 + 1])); break;
            case 3: ramo(c, 8, 15, -Mth.PI / 2, 6, p); break;
            default: for (int k = -1; k <= 1; k++) for (int j = 0; j < 11 - Math.abs(k) * 3; j++) { int x = Math.round(8 + k * (2 + j * 0.5f)); c.set(x, 15 - j, a(p[Math.min(4, 1 + j / 3)])); c.set(x + 1, 15 - j, a(p[1])); }
        }
    }

    private static void ramo(Canvas c, float x, float y, float an, int n, int[] p) {
        for (int i = 0; i < n; i++) { c.set(Math.round(x), Math.round(y), a(p[1 + (i & 1) + (n < 4 ? 2 : 0)])); x += Mth.cos(an); y += Mth.sin(an); }
        if (n > 2) { ramo(c, x, y, an - 0.65f, n - 2, p); ramo(c, x, y, an + 0.65f, n - 2, p); }
    }

    public static void cipo(Canvas c, int[] p) {
        for (int k = 0; k < 6; k++) {
            float x = 1 + k * 2.7f;
            for (int y = 0; y < 16; y++) {
                c.wrap(Math.round(x), y, a(p[1]));
                if (c.vn(x, y, 2, k) > 0.45f) { c.wrap(Math.round(x) - 1, y, a(p[3])); c.wrap(Math.round(x) + 1, y, a(p[2])); }
                x += (c.vn(k, y, 1, 4, 9) - 0.5f) * 0.9f;
            }
        }
    }

    public static void alga(Canvas c, int[] p, boolean topo) {
        for (int k = 0; k < 3; k++) for (int y = topo ? 3 + k * 2 : 0; y < 16; y++) {
            int x = 3 + k * 5 + Math.round(Mth.sin(y * Mth.TAU / 16f + k * 2) * 1.6f);
            c.set(x, y, a(p[2])); c.set(x + 1, y, a(p[1])); if (y % 4 == k) { c.set(x - 1, y, a(p[3])); c.set(x + 2, y, a(p[3])); }
        }
    }

    public static void bambu(Canvas c, int[] p, boolean folhas) {
        for (int k = 0; k < 2; k++) { int x = 4 + k * 6; for (int y = 0; y < 16; y++) { boolean no = (y + k * 3) % 6 == 0; c.set(x, y, a(p[no ? 1 : 4])); c.set(x + 1, y, a(p[no ? 0 : 3])); c.set(x + 2, y, a(p[no ? 0 : 2])); } }
        if (folhas) for (int i = 0; i < 9; i++) { int x = c.r.nextInt(14), y = c.r.nextInt(14); c.set(x, y, a(0x5FA03A)); c.set(x + 1, y + 1, a(0x4C8A2E)); c.set(x + 2, y + 1, a(0x3D7424)); }
    }

    public static void vitoria(Canvas c, int[] p) {
        c.disc(7.5f, 7.5f, 7.2f, a(p[2]));
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) if (!c.vazio(x, y)) {
            float d = (float) Math.sqrt(Mth.sq(x - 7.5f) + Mth.sq(y - 7.5f)), an = (float) Math.atan2(y - 7.5f, x - 7.5f);
            if (d > 6.2f) c.set(x, y, a(p[4])); else if (Math.abs(Mth.sin(an * 4)) < 0.22f) c.set(x, y, a(p[1])); else if (c.vn(x, y, 2, 1) > 0.6f) c.set(x, y, a(p[3]));
        }
        c.line(8, 8, 15, 5, 0); c.line(9, 8, 15, 6, 0);
    }

    public static void cacto(Canvas c, int[] p, int espinho, boolean topo) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float t = topo ? 0.7f - Math.max(Math.abs(x - 7.5f), Math.abs(y - 7.5f)) * 0.06f : (x % 4 == 0 ? 0.1f : x % 4 == 1 ? 0.85f : 0.5f);
            c.set(x, y, a(Pal.at(p, Mth.clamp(t + (c.vn(x, y, 2, 1) - 0.5f) * 0.25f, 0, 0.999f))));
        }
        if (!topo) for (int x = 2; x < 16; x += 4) for (int y = 1 + (x >> 2 & 1) * 2; y < 16; y += 5) { c.set(x, y, a(espinho)); c.set(x + 1, y + 1, a(Mth.shade(espinho, 0.75f))); }
        else for (int i = 0; i < 6; i++) c.set(c.r.range(3, 12), c.r.range(3, 12), a(espinho));
    }
}
