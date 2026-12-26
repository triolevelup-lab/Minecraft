package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Pintores de blocos: pedras, madeiras, cores, minérios, solos. Tudo é ruído + regras de pixel art. */
public final class Paint {
    private Paint() {}
    static int a(int rgb) { return 0xFF000000 | rgb; }

    // ------------------------------------------------------------------ pedras cruas
    public static void pedra(Canvas c, int[] pal) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 8, 4, 1) * 0.3f + c.vn(x, y, 4, 2, 2) * 0.5f + c.vn(x, y, 1, 1, 3) * 0.2f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp((n - 0.5f) * 1.9f + 0.5f, 0, 0.999f))));
        }
        for (int i = 0; i < 5; i++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16), n = c.r.range(2, 4);
            for (int j = 0; j < n; j++) { c.wrap(x + j, y, a(pal[0])); if (c.r.chance(0.7f)) c.wrap(x + j, y + 1, a(pal[pal.length - 1])); }
        }
    }

    public static void salpicado(Canvas c, int[] pal, int[] cores, float dens) {
        pedra(c, pal);
        int n = (int) (256 * dens / 2.4f);
        for (int i = 0; i < n; i++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16), k = a(cores[c.r.nextInt(cores.length)]);
            c.wrap(x, y, k);
            if (c.r.chance(0.7f)) c.wrap(x + 1, y, k);
            if (c.r.chance(0.45f)) c.wrap(x, y + 1, k);
        }
    }

    public static void camadas(Canvas c, int[] pal, float forca) {
        for (int y = 0; y < 16; y++) {
            float lin = c.vn(0, y, 16, 2, 5) * forca + c.vn(0, y, 16, 1, 6) * forca * 0.6f;
            for (int x = 0; x < 16; x++) {
                float n = lin + c.vn(x, y, 4, 1, 1) * (1.15f - forca) * 0.7f + c.vn(x, y, 1, 1, 2) * 0.12f;
                c.set(x, y, a(Pal.at(pal, Mth.clamp((n - 0.45f) * 1.6f + 0.45f, 0, 0.999f))));
            }
        }
    }

    public static void colunas(Canvas c, int[] pal) {
        for (int x = 0; x < 16; x++) {
            float col = c.vn(x, 0, 2, 16, 5);
            for (int y = 0; y < 16; y++) {
                float n = col * 0.6f + c.vn(x, y, 1, 4, 1) * 0.3f + c.vn(x, y, 1, 1, 2) * 0.12f;
                c.set(x, y, a(Pal.at(pal, Mth.clamp((n - 0.48f) * 1.9f + 0.45f, 0, 0.999f))));
            }
        }
    }

    public static void marmore(Canvas c, int[] pal, int veia) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.blot(x, y, 1);
            c.set(x, y, a(Pal.at(pal, 0.45f + n * 0.5f)));
        }
        for (int v = 0; v < 3; v++) {
            float x = c.r.nextInt(16), y = c.r.nextInt(16);
            for (int i = 0; i < 15; i++) {
                c.wrap((int) x, (int) y, a(Mth.mix(veia, pal[pal.length - 1], c.r.nextFloat() * 0.5f)));
                x += c.r.chance(0.65f) ? 1 : 0; y += c.r.chance(0.6f) ? 1 : 0;
            }
        }
    }

    public static void faixas(Canvas c, int[] pal) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float w = y + Mth.sin(x * Mth.TAU / 16f) * 1.6f + c.vn(x, y, 4, 4, 3) * 2.5f;
            float n = 0.5f + 0.42f * Mth.sin(w * Mth.TAU / 5.33f) + (c.vn(x, y, 1, 2) - 0.5f) * 0.3f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp(n, 0, 0.999f))));
        }
    }

    public static void poroso(Canvas c, int[] pal, int buraco, float dens) {
        pedra(c, pal);
        for (int i = 0; i < 24 * dens; i++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16);
            c.wrap(x, y, a(buraco)); if (c.r.chance(0.6f)) c.wrap(x + 1, y, a(buraco));
            c.wrap(x, y + 1, a(pal[pal.length - 1]));
        }
    }

    /** Facetas de cristal (Voronoi) com brilho nas arestas. */
    public static void cristal(Canvas c, int[] pal, int alfa) {
        int n = 7; float[] px = new float[n], py = new float[n], t = new float[n];
        for (int i = 0; i < n; i++) { px[i] = c.r.nextFloat() * 16; py[i] = c.r.nextFloat() * 16; t[i] = c.r.nextFloat(); }
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float b1 = 1e9f, b2 = 1e9f; int k = 0;
            for (int i = 0; i < n; i++) {
                float dx = Math.abs(x - px[i]), dy = Math.abs(y - py[i]);
                if (dx > 8) dx = 16 - dx; if (dy > 8) dy = 16 - dy;
                float d = dx * 1.3f + dy;
                if (d < b1) { b2 = b1; b1 = d; k = i; } else if (d < b2) b2 = d;
            }
            float v = t[k] * 0.7f + 0.15f + (px[k] - x + py[k] - y) * 0.012f;
            if (b2 - b1 < 1.1f) v = 0.98f;
            c.set(x, y, (alfa << 24) | Pal.at(pal, Mth.clamp(v, 0, 0.999f)));
        }
    }

    public static void obsidiana(Canvas c, int[] pal, int brilho) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x + y * 0.5f, y, 4, 4, 1) * 0.7f + c.vn(x, y, 2, 2) * 0.3f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp((n - 0.5f) * 1.8f + 0.4f, 0, 0.999f))));
        }
        for (int i = 0; i < 9; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); c.wrap(x, y, a(brilho)); if (c.r.chance(0.5f)) c.wrap(x + 1, y - 1, a(Mth.mix(brilho, pal[1], 0.5f))); }
    }

    /** Chapas rebitadas e enferrujadas. */
    public static void chapas(Canvas c, int[] pal, int ferrugem) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.blot(x, y, 1) * 0.6f + 0.2f;
            int k = Pal.at(pal, n);
            if (c.vn(x, y, 4, 7) > 0.62f) k = Mth.mix(k, ferrugem, 0.55f);
            c.set(x, y, a(k));
        }
        for (int i = 0; i < 16; i++) { c.shade(i, 7, 0.62f); c.shade(i, 8, 1.2f); c.shade(i, 15, 0.62f); c.shade(i, 0, 1.2f); }
        for (int y = 0; y < 8; y++) { c.shade(5, y, 0.62f); c.shade(6, y, 1.15f); c.shade(12, y + 8, 0.62f); c.shade(13, y + 8, 1.15f); }
        int[][] reb = {{2, 2}, {9, 2}, {14, 5}, {2, 10}, {9, 13}, {15, 11}};
        for (int[] q : reb) { c.set(q[0], q[1], a(pal[pal.length - 1])); c.set(q[0], q[1] + 1, a(pal[0])); }
    }

    public static void redemoinho(Canvas c, int[] pal, int[] pal2) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float w = c.vn(x, y, 8, 1) * 7f + c.vn(x, y, 4, 2) * 3f;
            float n = 0.5f + 0.5f * Mth.sin(w * 2.1f);
            c.set(x, y, a(n > 0.62f ? Pal.at(pal2, c.vn(x, y, 2, 4)) : Pal.at(pal, Mth.clamp(n * 1.3f, 0, 0.999f))));
        }
    }

    // ------------------------------------------------------------------ variantes (recebem a tela já com a pedra crua)
    private static int media(Canvas c) {
        long r = 0, g = 0, b = 0;
        for (int k : c.p) { r += k >> 16 & 255; g += k >> 8 & 255; b += k & 255; }
        return (int) (r / 256) << 16 | (int) (g / 256) << 8 | (int) (b / 256);
    }

    private static void suavizar(Canvas c, float t) {
        int m = media(c);
        for (int i = 0; i < 256; i++) c.p[i] = (c.p[i] & 0xFF000000) | Mth.mix(c.p[i] & 0xFFFFFF, m, t);
    }

    private static void moldura(Canvas c, int x0, int y0, int x1, int y1, float claro, float escuro) {
        for (int x = x0; x <= x1; x++) { c.shade(x, y0, claro); c.shade(x, y1, escuro); }
        for (int y = y0 + 1; y < y1; y++) { c.shade(x0, y, claro * 0.97f); c.shade(x1, y, escuro * 1.05f); }
    }

    /** Pedra lisa clara com borda, usada em componentes. */
    public static void polido2(Canvas c, int[] pal) { pedra(c, pal); suavizar(c, 0.6f); moldura(c, 0, 0, 15, 15, 1.12f, 0.8f); }
    public static void polido(Canvas c) { suavizar(c, 0.5f); moldura(c, 0, 0, 15, 15, 1.16f, 0.74f); }

    public static void tijolos(Canvas c) {
        suavizar(c, 0.35f);
        int m = Mth.shade(media(c), 0.55f);
        for (int l = 0; l < 4; l++) {
            int y0 = l * 4, off = (l & 1) * 4;
            for (int b = 0; b < 2; b++) {
                float f = 0.9f + c.r.nextFloat() * 0.2f;
                for (int y = 0; y < 3; y++) for (int x = 0; x < 7; x++) {
                    float g = f * (y == 0 ? 1.1f : y == 2 ? 0.9f : 1f) * (x == 0 ? 1.05f : x == 6 ? 0.93f : 1f);
                    int X = (off + b * 8 + x) & 15;
                    c.shade(X, y0 + y, g);
                }
                for (int y = 0; y < 4; y++) c.mix((off + b * 8 + 7) & 15, y0 + y, m, 0.85f);
            }
            for (int x = 0; x < 16; x++) c.mix(x, y0 + 3, m, 0.85f);
        }
    }

    public static void rachar(Canvas c) {
        for (int k = 0; k < 3; k++) {
            int x = c.r.range(2, 13), y = c.r.range(1, 6), n = c.r.range(6, 11);
            for (int i = 0; i < n; i++) {
                c.shade(x, y, 0.45f); c.shade(x + 1, y, 1.12f);
                y += c.r.chance(0.7f) ? 1 : 0; x += c.r.range(-1, 1);
            }
        }
    }

    public static void musgo(Canvas c, float dens) {
        int[] m = {0x3F5A24, 0x4F7030, 0x62883A, 0x7A9F48};
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 4, 21) * 0.6f + c.vn(x, y, 2, 22) * 0.4f + ((y & 3) == 3 ? 0.12f : 0);
            if (n > 1 - dens) c.set(x, y, a(m[Mth.clamp((int) ((n - 1 + dens) * 9), 0, 3)]));
        }
    }

    public static void ladrilhos(Canvas c) {
        suavizar(c, 0.4f);
        for (int j = 0; j < 2; j++) for (int i = 0; i < 2; i++) {
            float f = ((i + j) & 1) == 0 ? 1.08f : 0.9f;
            for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) c.shade(i * 8 + x, j * 8 + y, f);
            moldura(c, i * 8, j * 8, i * 8 + 7, j * 8 + 7, 1.14f, 0.66f);
        }
    }

    /** Entalhe central; o motivo muda conforme o número. */
    public static void cinzelado(Canvas c, int motivo) {
        suavizar(c, 0.5f);
        moldura(c, 0, 0, 15, 15, 1.18f, 0.7f); moldura(c, 1, 1, 14, 14, 0.72f, 1.14f);
        String[] M = {
            "............/..KKKKKKKK../..K......K../..K.KKKK.K../..K.K..K.K../..K.K.KK.K../..K.K....K../..K.KKKKKK../..K......../..KKKKKKKK../............",
            "............/.....KK...../....K..K..../...K.KK.K.../..K.K..K.K../.K.K.KK.K.K./.K.K.KK.K.K./..K.K..K.K../...K.KK.K.../....K..K..../.....KK...../............",
            "............/..KKK..KKK../.K...KK...K./.K.K.KK.K.K./.K...KK...K./..KKK..KKK../......KK..../..K......K../..KK....KK../...KKKKKK.../............",
            "............/.....KK...../....KKKK..../...KK..KK.../..KK.KK.KK../......KK..../......KK..../..KKKKKKKK../..K.K..K.K../..K.K..K.K../..KKKKKKKK../............",
            "............/.K..K..K..K./..KK.KK.KK../...K....K.../.KK..KK..KK./.....KK...../.KK..KK..KK./...K....K.../..KK.KK.KK../.K..K..K..K./............",
            "............/....KKKK..../..KK....KK../..K..KK..K../.K..K..K..K./.K.K.KK.K.K./.K..K..K..K./..K..KK..K../..KK....KK../....KKKK..../............"};
        String[] l = M[Math.abs(motivo) % M.length].split("/");
        for (int y = 0; y < l.length; y++) for (int x = 0; x < l[y].length(); x++) if (l[y].charAt(x) == 'K') { c.shade(x + 2, y + 2, 0.58f); }
        for (int y = 0; y < l.length; y++) for (int x = 0; x < l[y].length(); x++)
            if (l[y].charAt(x) == 'K' && (y + 1 >= l.length || x >= l[y + 1].length() || l[y + 1].charAt(x) != 'K')) c.shade(x + 2, y + 3, 1.2f);
    }

    public static void pilarLado(Canvas c) {
        suavizar(c, 0.45f);
        float[] f = {0.8f, 1.12f, 1.05f, 0.7f, 1.14f, 1.05f, 0.95f, 0.7f, 1.14f, 1.05f, 0.95f, 0.7f, 1.12f, 1.02f, 0.92f, 0.68f};
        for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) c.shade(x, y, f[x]);
        for (int x = 0; x < 16; x++) { c.shade(x, 0, 1.12f); c.shade(x, 15, 0.8f); }
    }

    public static void pilarTopo(Canvas c) {
        suavizar(c, 0.5f);
        moldura(c, 0, 0, 15, 15, 1.12f, 0.7f); moldura(c, 2, 2, 13, 13, 0.72f, 1.16f); moldura(c, 5, 5, 10, 10, 1.16f, 0.72f);
    }

    public static void pedregulho(Canvas c, int[] pal) {
        int n = 9; float[] px = new float[n], py = new float[n], t = new float[n];
        for (int i = 0; i < n; i++) { px[i] = (i % 3) * 5.33f + c.r.nextFloat() * 4; py[i] = (i / 3) * 5.33f + c.r.nextFloat() * 4; t[i] = c.r.nextFloat(); }
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float b1 = 1e9f, b2 = 1e9f; int k = 0;
            for (int i = 0; i < n; i++) {
                float dx = Math.abs(x - px[i]), dy = Math.abs(y - py[i]);
                if (dx > 8) dx = 16 - dx; if (dy > 8) dy = 16 - dy;
                float d = (float) Math.sqrt(dx * dx + dy * dy * 1.2f);
                if (d < b1) { b2 = b1; b1 = d; k = i; } else if (d < b2) b2 = d;
            }
            float v = 0.35f + t[k] * 0.35f + c.vn(x, y, 1, 3) * 0.18f + (py[k] - y) * 0.035f;
            if (b2 - b1 < 1.0f) v = 0.02f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp(v, 0, 0.999f))));
        }
    }

    // ------------------------------------------------------------------ madeiras
    /** estilo: 0 sulcada, 1 bétula, 2 palmeira, 3 lisa, 4 escamas, 5 metálica, 6 cristal, 7 fungo, 8 espiral. */
    public static void casca(Canvas c, int[] pal, int estilo) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n;
            switch (estilo) {
                case 1: n = 0.75f + c.vn(x, y, 2, 4, 1) * 0.24f; break;
                case 2: n = ((y & 3) == 3 ? 0.05f : (y & 3) == 0 ? 0.9f : 0.55f) + (c.vn(x, y, 2, 1, 1) - 0.5f) * 0.35f; break;
                case 3: n = c.vn(x, y, 4, 8, 1) * 0.5f + c.vn(x, y, 1, 4, 2) * 0.3f + 0.12f; break;
                case 4: { int k = (y >> 2) & 1, u = (x + k * 2) & 3, v = y & 3; n = (v == 3 || u == 3 ? 0.05f : 0.5f + (u == 0 ? 0.25f : 0) + (v == 0 ? 0.15f : 0)) + (c.vn(x, y, 4, 4, 3) - 0.5f) * 0.35f; break; }
                case 5: n = (x % 5 == 4 ? 0.02f : x % 5 == 0 ? 0.92f : 0.55f) + (c.vn(x, y, 2, 4, 1) - 0.5f) * 0.25f - (y % 8 == 7 ? 0.35f : 0); break;
                case 8: n = 0.5f + 0.45f * Mth.sin((x + y) * Mth.TAU / 8f) + (c.vn(x, y, 2, 1) - 0.5f) * 0.2f; break;
                default: n = c.vn(x, y, 2, 8, 1) * 0.55f + c.vn(x, y, 1, 4, 2) * 0.45f; n = (n - 0.5f) * 2f + 0.48f;
            }
            c.set(x, y, a(Pal.at(pal, Mth.clamp(n, 0, 0.999f))));
        }
        if (estilo == 6) cristal(c, pal, 255);
        if (estilo == 1) for (int i = 0; i < 9; i++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16), n = c.r.range(2, 5);
            for (int j = 0; j < n; j++) c.wrap(x + j, y, a(0x2C2A28));
            if (c.r.chance(0.4f)) c.wrap(x + 1, y + 1, a(0x5A5650));
        }
        if (estilo == 0 && c.r.chance(0.7f)) { int x = c.r.range(4, 10), y = c.r.range(4, 10); c.disc(x, y, 1.6f, a(pal[0])); c.set(x, y, a(pal[pal.length - 1])); }
        if (estilo == 7) for (int i = 0; i < 7; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); c.wrap(x, y, a(pal[0])); c.wrap(x + 1, y, a(pal[0])); c.wrap(x, y - 1, a(pal[pal.length - 1])); }
    }

    public static void aneis(Canvas c, int[] casca, int[] mad) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float dx = Math.abs(x - 7.5f), dy = Math.abs(y - 7.5f), d = Math.max(dx, dy) * 0.6f + (float) Math.sqrt(dx * dx + dy * dy) * 0.4f;
            d += (c.vn(x, y, 4, 3) - 0.5f) * 1.2f;
            if (x == 0 || y == 0 || x == 15 || y == 15) c.set(x, y, a(casca[c.r.nextInt(casca.length - 1)]));
            else c.set(x, y, a(Pal.at(mad, ((int) d % 2 == 0 ? 0.72f : 0.32f) + (c.vn(x, y, 1, 4) - 0.5f) * 0.2f)));
        }
    }

    public static void descascado(Canvas c, int[] mad) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 1, 8, 1) * 0.6f + c.vn(x, y, 2, 16, 2) * 0.4f;
            c.set(x, y, a(Pal.at(mad, Mth.clamp((n - 0.5f) * 1.3f + 0.55f, 0, 0.999f))));
        }
    }

    public static void tabuas(Canvas c, int[] mad) {
        for (int l = 0; l < 4; l++) {
            float base = 0.42f + c.r.nextFloat() * 0.22f; int junta = (l * 7 + 3) & 15;
            for (int y = 0; y < 4; y++) for (int x = 0; x < 16; x++) {
                float n = base + (c.vn(x, l * 4 + y, 8, 1, 2) - 0.5f) * 0.55f + (y == 0 ? 0.12f : 0);
                if (y == 3) n = 0.02f;
                if (x == junta && y < 3) n = 0.08f;
                c.set(x, l * 4 + y, a(Pal.at(mad, Mth.clamp(n, 0, 0.999f))));
            }
            c.shade((junta + 1) & 15, l * 4 + 1, 0.72f); c.shade((junta + 15) & 15, l * 4 + 1, 0.72f);
        }
    }

    public static void folhas(Canvas c, int[] pal, float buracos, int[] enfeite, int qtd) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 2, 1) * 0.6f + c.vn(x, y, 1, 2) * 0.4f, m = c.vn(x, y, 4, 5);
            if (n * 0.7f + m * 0.3f < buracos) continue;
            float t = (n - buracos) / (1 - buracos) * 0.8f + m * 0.35f - 0.1f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp(t, 0, 0.999f))));
        }
        for (int y = 15; y > 0; y--) for (int x = 15; x > 0; x--) if (!c.vazio(x, y) && c.vazio(x - 1, y - 1)) c.shade(x, y, 1.13f);
        if (enfeite != null) for (int i = 0; i < qtd; i++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16), k = enfeite[c.r.nextInt(enfeite.length)];
            c.wrap(x, y, a(k)); c.wrap(x + 1, y, a(Mth.shade(k, 0.88f))); c.wrap(x, y + 1, a(Mth.shade(k, 0.8f)));
            if (c.r.chance(0.5f)) c.wrap(x + 1, y + 1, a(Mth.shade(k, 0.7f)));
        }
    }

    public static void muda(Canvas c, int[] folha, int[] tronco, int forma) {
        for (int y = 9; y < 16; y++) c.set(8, y, a(tronco[Math.min(2, y & 1)]));
        c.set(7, 11, a(tronco[1])); c.set(9, 13, a(tronco[1]));
        for (int y = 0; y < 12; y++) for (int x = 1; x < 15; x++) {
            float dx = x - 8, dy = y - 6, d;
            if (forma == 1) d = Math.abs(dx) - (y - 1) * 0.55f;
            else if (forma == 2) d = Math.abs(dy + Math.abs(dx) * 0.4f - 1) * 2.2f + Math.abs(dx) * 0.35f - 2.6f;
            else d = (float) Math.sqrt(dx * dx + dy * dy) - 5f;
            if (d + c.vn(x, y, 2, 1) * 2.4f < 0.8f && c.r.chance(0.88f)) c.set(x, y, a(Pal.at(folha, Mth.clamp(c.vn(x, y, 2, 2) * 0.8f + (6 - y) * 0.05f, 0, 0.999f))));
        }
    }

    /** topo=true desenha a metade de cima. estilo muda janela e painéis. */
    public static void porta(Canvas c, int[] mad, boolean topo, int estilo, int metal) {
        tabuasV(c, mad);
        for (int y = 0; y < 16; y++) { c.shade(0, y, 0.6f); c.shade(15, y, 0.6f); c.shade(1, y, 1.12f); }
        for (int x = 0; x < 16; x++) { if (topo) { c.shade(x, 0, 0.65f); c.shade(x, 1, 1.1f); } else c.shade(x, 15, 0.6f); }
        if (topo) {
            switch (estilo % 5) {
                case 0: for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) { c.rect(3 + i * 6, 3 + j * 6, 6 + i * 6, 6 + j * 6, 0); c.frame(2 + i * 6, 2 + j * 6, 7 + i * 6, 7 + j * 6, a(mad[0])); } break;
                case 1: c.disc(7.5f, 7.5f, 4.6f, a(mad[0])); c.disc(7.5f, 7.5f, 3.6f, 0); c.line(8, 4, 8, 11, a(mad[0])); break;
                case 2: for (int i = 0; i < 3; i++) { c.rect(3 + i * 4, 3, 4 + i * 4, 12, 0); c.frame(2 + i * 4, 2, 5 + i * 4, 13, a(mad[1])); } break;
                case 3: c.rect(4, 5, 11, 9, 0); c.frame(3, 4, 12, 10, a(mad[0])); c.line(8, 5, 8, 9, a(mad[0])); break;
                default: moldura(c, 3, 3, 12, 13, 0.7f, 1.15f);
            }
        } else {
            moldura(c, 3, 2, 12, 12, 0.68f, 1.16f);
            if (estilo % 2 == 0) moldura(c, 5, 4, 10, 10, 1.15f, 0.7f); else c.line(3, 12, 12, 2, a(mad[1]));
            c.set(13, 1, a(metal)); c.set(13, 2, a(Mth.shade(metal, 0.7f)));
        }
        c.set(1, topo ? 4 : 11, a(metal)); c.set(2, topo ? 4 : 11, a(Mth.shade(metal, 0.75f)));
    }

    public static void tabuasV(Canvas c, int[] mad) {
        Canvas t = new Canvas(c.r.nextLong()); tabuas(t, mad);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, t.get(y, x));
    }

    public static void alcapao(Canvas c, int[] mad, int estilo, int metal) {
        tabuas(c, mad); moldura(c, 0, 0, 15, 15, 0.8f, 0.6f); moldura(c, 1, 1, 14, 14, 1.18f, 0.8f);
        int n = estilo % 3;
        if (n == 0) for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) { c.rect(4 + i * 5, 4 + j * 5, 6 + i * 5, 6 + j * 5, 0); c.frame(3 + i * 5, 3 + j * 5, 7 + i * 5, 7 + j * 5, a(mad[0])); }
        else if (n == 1) for (int i = 0; i < 4; i++) { c.rect(3, 3 + i * 3, 12, 3 + i * 3, 0); c.rect(3, 4 + i * 3, 12, 4 + i * 3, a(mad[0])); }
        c.rect(1, 7, 2, 8, a(metal)); c.rect(13, 7, 14, 8, a(metal));
    }

    public static void estante(Canvas c, int[] mad) {
        tabuas(c, mad);
        int[] cor = {0xA33B32, 0x3A5FA8, 0x3E8A4A, 0xC79A3A, 0x7B4AA0, 0x8A5A3A, 0x2F8D92, 0xD8CDB8};
        for (int l = 0; l < 2; l++) {
            int y0 = 1 + l * 8; c.rect(1, y0, 14, y0 + 5, a(Mth.shade(mad[0], 0.5f)));
            for (int x = 1; x < 15; ) {
                int w = c.r.range(1, 2), h = c.r.range(4, 6), k = cor[c.r.nextInt(cor.length)];
                if (c.r.chance(0.1f)) { x++; continue; }
                for (int i = 0; i < w && x + i < 15; i++) for (int y = y0 + 6 - h; y <= y0 + 5; y++) c.set(x + i, y, a(Mth.shade(k, i == 0 ? 1.1f : 0.82f)));
                c.set(x, y0 + 4, a(0xE8D58A)); x += w;
            }
        }
    }

    // ------------------------------------------------------------------ cores
    public static void la(Canvas c, int[] pal) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = 0.5f + ((x + (y >> 1)) % 4 < 2 ? 0.12f : -0.1f) + ((y & 1) == 0 ? 0.08f : -0.1f) + (c.vn(x, y, 2, 1) - 0.5f) * 0.5f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp(n, 0, 0.999f))));
        }
    }

    public static void concreto(Canvas c, int cor) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, a(Mth.shade(cor, 0.965f + c.vn(x, y, 1, 1) * 0.07f)));
    }

    public static void terracota(Canvas c, int cor) {
        int[] p = Pal.ramp(cor, 5, 0.12f);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, a(Pal.at(p, c.blot(x, y, 1))));
    }

    /** Cerâmica esmaltada: desenho simétrico único para cada cor. */
    public static void ceramica(Canvas c, int cor, int k) {
        int c2 = Mth.shade(cor, 0.6f), c3 = Mth.mix(cor, 0xFFFFFF, 0.65f), c4 = Mth.hsv(Mth.toHsv(cor)[0] + 0.45f, 0.55f, 0.85f);
        int[] pp = {cor, c2, c3, c4};
        boolean diag = (k & 1) == 0;
        for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
            int u = Math.min(x, y), v = Math.max(x, y);
            if (!diag) { u = x; v = y; }
            int q = (int) (c.vn(u, v, 2, 3) * 4.99f);
            if (u + v == 7) q = 2; if (u == v) q = 1; if (x == 0 || y == 0) q = 1;
            int k1 = a(Mth.shade(pp[Math.min(3, q)], 0.95f + c.vn(u, v, 1, 5) * 0.1f));
            c.set(x, y, k1); c.set(15 - x, y, k1); c.set(x, 15 - y, k1); c.set(15 - x, 15 - y, k1);
        }
    }

    public static void vidro(Canvas c, int cor, int alfaMeio) {
        int k = (alfaMeio << 24) | cor;
        c.fill(k);
        c.frame(0, 0, 15, 15, a(Mth.mix(cor, 0xFFFFFF, 0.35f)));
        for (int i = 0; i < 16; i += 15) for (int j = 0; j < 16; j += 15) c.set(i, j, a(Mth.shade(cor, 0.8f)));
        int b = Math.min(255, alfaMeio + 110) << 24 | Mth.mix(cor, 0xFFFFFF, 0.7f);
        for (int i = 0; i < 4; i++) { c.set(3 + i, 6 - i, b); if (i < 3) c.set(4 + i, 7 - i, b); }
        for (int i = 0; i < 3; i++) c.set(10 + i, 13 - i, b);
    }

    public static void lampada(Canvas c, int cor, boolean acesa) {
        int nuc = acesa ? Mth.mix(cor, 0xFFFFFF, 0.75f) : Mth.shade(cor, 0.45f), bor = Mth.shade(cor, acesa ? 0.75f : 0.32f);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float d = Math.max(Math.abs(x - 7.5f), Math.abs(y - 7.5f)) / 7.5f;
            c.set(x, y, a(Mth.mix(nuc, Mth.mix(cor, bor, d * d), Mth.clamp(d + (c.vn(x, y, 2, 1) - 0.5f) * 0.25f, 0, 1))));
        }
        c.frame(0, 0, 15, 15, a(bor));
        for (int i = 0; i < 16; i += 5) for (int j = 0; j < 16; j++) { c.mix(i, j, bor, 0.45f); c.mix(j, i, bor, 0.45f); }
    }

    // ------------------------------------------------------------------ minérios e blocos de metal
    /** estilo: 0 gema, 1 pepita, 2 veio, 3 pó. */
    public static void minerio(Canvas c, int[] g, int estilo) {
        int[][] pos = {{3, 3}, {10, 2}, {6, 8}, {12, 9}, {2, 12}, {9, 13}};
        int ini = c.r.nextInt(6), n = estilo == 3 ? 6 : 5;
        for (int i = 0; i < n; i++) {
            int[] q = pos[(ini + i) % 6]; int x = q[0] + c.r.range(-1, 1), y = q[1] + c.r.range(-1, 1);
            if (estilo == 0) {
                c.wrap(x, y - 1, a(g[4])); c.wrap(x - 1, y, a(g[3])); c.wrap(x, y, a(g[4])); c.wrap(x + 1, y, a(g[2]));
                c.wrap(x, y + 1, a(g[1])); if (c.r.chance(0.5f)) { c.wrap(x + 1, y + 1, a(g[0])); c.wrap(x + 1, y - 1, a(g[2])); }
                sombra(c, x - 1, y + 1); sombra(c, x + 2, y); sombra(c, x, y + 2);
            } else if (estilo == 1) {
                c.wrap(x, y, a(g[3])); c.wrap(x + 1, y, a(g[2])); c.wrap(x, y + 1, a(g[1])); c.wrap(x + 1, y + 1, a(g[1])); c.wrap(x, y - 1, a(g[4]));
                if (c.r.chance(0.6f)) { c.wrap(x + 2, y, a(g[1])); c.wrap(x - 1, y + 1, a(g[2])); }
                sombra(c, x + 1, y + 2); sombra(c, x + 2, y + 1); sombra(c, x, y + 2);
            } else if (estilo == 2) {
                int w = c.r.range(3, 4);
                for (int j = 0; j < w; j++) { c.wrap(x + j, y - j / 2, a(g[Math.max(0, 4 - j)])); c.wrap(x + j, y + 1 - j / 2, a(g[1])); sombra(c, x + j, y + 2 - j / 2); }
            } else { c.wrap(x, y, a(g[3])); c.wrap(x + 1, y + 1, a(g[2])); c.wrap(x + 2, y, a(g[4])); c.wrap(x - 1, y + 2, a(g[1])); }
        }
    }

    private static void sombra(Canvas c, int x, int y) { int k = c.get(x, y); c.wrap(x, y, a(Mth.shade(k & 0xFFFFFF, 0.68f))); }

    public static void blocoMetal(Canvas c, int[] p) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = 0.62f + (c.vn(x, y, 8, 1, 1) - 0.5f) * 0.35f + (7.5f - y) * 0.018f;
            c.set(x, y, a(Pal.at(p, Mth.clamp(n, 0, 0.999f))));
        }
        c.frame(0, 0, 15, 15, a(p[1])); for (int i = 0; i < 15; i++) { c.set(i, 0, a(p[4])); c.set(0, i, a(p[3])); }
        for (int k = 0; k < 2; k++) for (int x = 2; x < 14; x++) { c.set(x, 5 + k * 5, a(p[1])); c.set(x, 6 + k * 5, a(p[4])); }
        c.set(15, 0, a(p[2])); c.set(0, 15, a(p[2]));
    }

    public static void blocoGema(Canvas c, int[] p) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float dx = x - 7.5f, dy = y - 7.5f, v;
            if (Math.abs(dx) < 4 && Math.abs(dy) < 4) v = 0.72f + (dx + dy < -2 ? 0.25f : 0);
            else if (Math.abs(dx) > Math.abs(dy)) v = dx < 0 ? 0.62f : 0.22f; else v = dy < 0 ? 0.85f : 0.1f;
            c.set(x, y, a(Pal.at(p, Mth.clamp(v + (c.vn(x, y, 1, 1) - 0.5f) * 0.12f, 0, 0.999f))));
        }
        c.frame(0, 0, 15, 15, a(p[0])); for (int i = 1; i < 6; i++) c.set(i + 3, 10 - i, a(p[4]));
        c.set(4, 4, 0xFFFFFFFF); c.set(5, 4, 0xFFFFFFFF); c.set(4, 5, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ solos
    public static void terra(Canvas c, int[] pal) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 2, 1) * 0.5f + c.vn(x, y, 1, 2) * 0.3f + c.vn(x, y, 4, 3) * 0.2f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp((n - 0.5f) * 1.7f + 0.5f, 0, 0.999f))));
        }
        for (int i = 0; i < 5; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); c.wrap(x, y, a(0x8F8F92)); c.wrap(x, y + 1, a(0x5C5A5E)); }
    }

    public static void areia(Canvas c, int[] pal) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 1, 1) * 0.55f + c.vn(x, y, 4, 2, 2) * 0.45f;
            c.set(x, y, a(Pal.at(pal, Mth.clamp((n - 0.5f) * 1.2f + 0.55f, 0, 0.999f))));
        }
    }

    public static void cascalho(Canvas c, int[] pal, int[] extra) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, a(Pal.at(pal, c.vn(x, y, 1, 1) * 0.6f)));
        for (int i = 0; i < 22; i++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16); int[] q = c.r.chance(0.25f) ? extra : pal;
            c.wrap(x, y, a(q[q.length - 1])); c.wrap(x + 1, y, a(q[q.length - 2])); c.wrap(x, y + 1, a(q[q.length - 2])); c.wrap(x + 1, y + 1, a(q[1]));
            c.wrap(x, y + 2, a(pal[0]));
        }
    }

    /** Topo de grama em tons de cinza claro (o jogo tinge com a cor do bioma). */
    public static void gramaTopo(Canvas c) {
        int[] p = {0x8E8E8E, 0xA6A6A6, 0xB8B8B8, 0xCACACA, 0xDEDEDE};
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, 1, 2, 1) * 0.45f + c.vn(x, y, 2, 2) * 0.35f + c.vn(x, y, 4, 3) * 0.2f;
            c.set(x, y, a(Pal.at(p, Mth.clamp((n - 0.5f) * 1.8f + 0.5f, 0, 0.999f))));
        }
    }

    /** Franja de grama pendurada na lateral (fundo transparente). */
    public static void gramaFranja(Canvas c, int[] p) {
        for (int x = 0; x < 16; x++) {
            int h = 2 + (int) (c.vn(x, 0, 2, 16, 1) * 2.2f + c.vn(x, 0, 1, 16, 2) * 2.4f);
            for (int y = 0; y < h; y++) c.set(x, y, a(Pal.at(p, Mth.clamp(0.95f - y * 0.17f + (c.vn(x, y, 1, 3) - 0.5f) * 0.4f, 0, 0.999f))));
        }
    }

    public static void neve(Canvas c, int[] pal) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, a(Pal.at(pal, Mth.clamp(c.vn(x, y, 4, 1) * 0.6f + c.vn(x, y, 1, 2) * 0.25f + 0.2f, 0, 0.999f))));
        for (int i = 0; i < 4; i++) c.set(c.r.nextInt(16), c.r.nextInt(16), 0xFFFFFFFF);
    }

    public static void gelo(Canvas c, int[] pal, int alfa) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, (alfa << 24) | Pal.at(pal, Mth.clamp(c.vn(x + y, y, 8, 2, 1) * 0.7f + 0.15f, 0, 0.999f)));
        for (int k = 0; k < 3; k++) {
            int x = c.r.nextInt(16), y = c.r.nextInt(16), dx = c.r.nextBoolean() ? 1 : -1;
            for (int i = 0; i < 9; i++) { c.wrap(x, y, (Math.min(255, alfa + 50) << 24) | pal[pal.length - 1]); x += dx; if (c.r.chance(0.6f)) y++; }
        }
    }

    public static void liquido(Canvas c, int[] pal, int alfa, int cel) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float n = c.vn(x, y, cel, 1) * 0.6f + c.vn(x, y, cel / 2, 2) * 0.4f;
            c.set(x, y, (alfa << 24) | Pal.at(pal, Mth.clamp((n - 0.5f) * 2f + 0.5f, 0, 0.999f)));
        }
    }

    /** Rachaduras com brilho (magma e afins). */
    public static void magma(Canvas c, int[] rocha, int[] lava) {
        int n = 6; float[] px = new float[n], py = new float[n];
        for (int i = 0; i < n; i++) { px[i] = c.r.nextFloat() * 16; py[i] = c.r.nextFloat() * 16; }
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float b1 = 1e9f, b2 = 1e9f;
            for (int i = 0; i < n; i++) {
                float dx = Math.abs(x - px[i]), dy = Math.abs(y - py[i]);
                if (dx > 8) dx = 16 - dx; if (dy > 8) dy = 16 - dy;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d < b1) { b2 = b1; b1 = d; } else if (d < b2) b2 = d;
            }
            float e = b2 - b1;
            if (e < 1.7f) c.set(x, y, a(Pal.at(lava, Mth.clamp(1 - e / 1.7f, 0, 0.999f))));
            else c.set(x, y, a(Pal.at(rocha, c.vn(x, y, 2, 3))));
        }
    }

    public static void metal(Canvas c, int[] p) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, a(Pal.at(p, Mth.clamp(0.5f + (c.vn(x, y, 8, 1, 1) - 0.5f) * 0.5f + (c.vn(x, y, 1, 2) - 0.5f) * 0.15f, 0, 0.999f))));
    }
}
