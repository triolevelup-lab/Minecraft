package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Pintura de máquinas: um "casco" (material da carcaça) + um desenho (função da face). */
public final class Mach {
    private Mach() {}
    static int a(int rgb) { return 0xFF000000 | rgb; }

    public static final int PEDRA = 0, MADEIRA = 1, LATAO = 2, ACO = 3, COBRE = 4, ARCANO = 5, OPTICO = 6, ROBO = 7, IGNEO = 8, ESCURO = 9;
    private static final int[][] CASCOS = {
            Pal.ramp(0x9A9A9E, 5, 0.16f), Pal.ramp(0xA07A4A, 5, 0.25f), Pal.ramp(0xD9A94A, 5, 0.3f), Pal.ramp(0xB9C0C8, 5, 0.2f), Pal.ramp(0xC8734A, 5, 0.28f),
            Pal.ramp(0x4A3F66, 5, 0.3f), Pal.ramp(0xE4E6EC, 5, 0.14f), Pal.ramp(0x6F8FA8, 5, 0.25f), Pal.ramp(0x4A2A2E, 5, 0.3f), Pal.ramp(0x3A3D45, 5, 0.25f)};

    public static int[] pal(int casco) { return CASCOS[casco]; }

    public static void casco(Canvas c, int t) {
        int[] p = CASCOS[t];
        switch (t) {
            case PEDRA: Paint.pedra(c, p); Paint.polido(c); break;
            case MADEIRA:
                Paint.tabuas(c, p);
                { int[] f = CASCOS[ACO]; moldura(c, f); for (int i = 0; i < 4; i++) { int x = i % 2 == 0 ? 0 : 13, y = i < 2 ? 0 : 13; c.rect(x, y, x + 2, y + 2, a(f[2])); c.set(x + 1, y + 1, a(f[4])); c.set(x + 1, y + 2, a(f[0])); } }
                break;
            case ARCANO:
                Paint.pedra(c, p); Paint.polido(c); c.frame(1, 1, 14, 14, a(p[0]));
                c.set(2, 2, a(0xB48CFF)); c.set(13, 2, a(0xB48CFF)); c.set(2, 13, a(0xB48CFF)); c.set(13, 13, a(0xB48CFF)); break;
            default:
                Paint.metal(c, p); moldura(c, p);
                c.set(2, 2, a(p[4])); c.set(13, 2, a(p[4])); c.set(2, 13, a(p[4])); c.set(13, 13, a(p[4]));
                c.set(2, 3, a(p[0])); c.set(13, 3, a(p[0])); c.set(2, 14, a(p[0])); c.set(13, 14, a(p[0]));
        }
    }

    private static void moldura(Canvas c, int[] p) {
        for (int i = 0; i < 16; i++) { c.set(i, 0, a(p[4])); c.set(0, i, a(p[3])); c.set(i, 15, a(p[0])); c.set(15, i, a(p[1])); }
        c.set(15, 0, a(p[2])); c.set(0, 15, a(p[2]));
    }

    /** Desenha a função da face sobre o casco. */
    public static void face(Canvas c, int casco, String d, int cor) {
        casco(c, casco);
        int[] p = CASCOS[casco]; int esc = a(0x1B1A20), claro = a(p[4]), somb = a(p[0]), k = a(cor), k2 = a(Mth.shade(cor, 0.62f)), k3 = a(Mth.mix(cor, 0xFFFFFF, 0.55f));
        if (d.equals("liso")) return;
        if (d.equals("forno") || d.equals("forno_on")) {
            c.rect(3, 8, 12, 13, esc); c.frame(2, 7, 13, 14, somb); c.rect(4, 3, 11, 4, somb); c.rect(4, 5, 11, 5, claro);
            if (d.equals("forno_on")) for (int x = 3; x < 13; x++) { int h = 2 + (int) (c.vn(x, 0, 2, 16, 3) * 4.5f); for (int j = 0; j < h; j++) c.set(x, 13 - j, a(j < h * 0.4f ? 0xFFE27A : j < h * 0.75f ? 0xFF9A2E : 0xD9441E)); }
            else { c.rect(4, 12, 11, 13, a(0x35323A)); c.set(6, 12, a(0x5A3A2A)); c.set(9, 13, a(0x5A3A2A)); }
        } else if (d.equals("grade")) {
            c.frame(2, 2, 13, 13, somb); for (int y = 3; y < 13; y++) for (int x = 3; x < 13; x++) c.set(x, y, (y & 1) == 1 ? esc : a(p[3]));
        } else if (d.equals("ventoinha")) {
            c.disc(7.5f, 7.5f, 6.3f, somb); c.disc(7.5f, 7.5f, 5.5f, esc);
            for (int q = 0; q < 4; q++) for (float r = 1; r < 5.3f; r += 0.4f) { float an = q * Mth.PI / 2 + r * 0.16f; c.set(Math.round(7.5f + Mth.cos(an) * r), Math.round(7.5f + Mth.sin(an) * r), a(p[4])); an += 0.38f; c.set(Math.round(7.5f + Mth.cos(an) * r), Math.round(7.5f + Mth.sin(an) * r), a(p[2])); }
            c.rect(7, 7, 8, 8, k);
        } else if (d.equals("tela")) {
            c.rect(3, 3, 12, 10, a(0x10222A)); c.frame(2, 2, 13, 11, somb);
            for (int i = 0; i < 4; i++) c.line(4, 4 + i * 2, 5 + c.r.nextInt(7), 4 + i * 2, i == 0 ? k3 : k); c.set(4, 13, k); c.set(6, 13, a(0xE8504A)); c.set(8, 13, a(0xF0C04A)); c.rect(10, 13, 12, 13, somb);
        } else if (d.equals("medidor")) {
            c.disc(7.5f, 7.5f, 5.6f, somb); c.disc(7.5f, 7.5f, 4.6f, a(0xF2EEDC)); for (int i = 0; i < 7; i++) { float an = Mth.PI * (0.85f + i * 0.22f); c.set(Math.round(7.5f + Mth.cos(an) * 3.8f), Math.round(7.5f + Mth.sin(an) * 3.8f), i > 4 ? a(0xD8382E) : esc); }
            c.line(7, 8, 10, 5, k); c.set(7, 8, esc); c.set(8, 8, esc);
        } else if (d.equals("janela")) {
            c.frame(3, 2, 12, 13, somb); c.rect(4, 3, 11, 12, a(0x22333C)); c.rect(4, 7, 11, 12, k); c.line(4, 7, 11, 7, k3); c.line(5, 4, 5, 11, a(0xBFDDE8)); c.set(6, 4, a(0xBFDDE8));
        } else if (d.equals("bobina")) {
            c.rect(3, 2, 12, 13, esc); for (int y = 3; y < 13; y++) for (int x = 4; x < 12; x++) c.set(x, y, (y % 3) == 0 ? k2 : (x + y) % 5 == 0 ? k3 : k);
        } else if (d.equals("serra")) {
            c.rect(2, 6, 13, 9, esc); c.disc(7.5f, 7.5f, 5, a(0xC8CDD4)); for (int i = 0; i < 12; i++) { float an = i * Mth.TAU / 12; c.set(Math.round(7.5f + Mth.cos(an) * 5.8f), Math.round(7.5f + Mth.sin(an) * 5.8f), a(0xE8ECF0)); } c.disc(7.5f, 7.5f, 1.6f, a(0x5A5E66)); c.line(5, 4, 9, 4, a(0xF4F6F8));
        } else if (d.equals("furo")) {
            c.disc(7.5f, 7.5f, 4.6f, somb); c.disc(7.5f, 7.5f, 3.6f, esc); c.set(5, 5, claro);
        } else if (d.equals("eixo")) {
            c.disc(7.5f, 7.5f, 4.2f, somb); c.disc(7.5f, 7.5f, 3.2f, a(p[1])); c.rect(6, 6, 9, 9, a(0x8A8F98)); c.rect(7, 7, 8, 8, a(0xC8CDD4));
        } else if (d.equals("broca")) {
            c.disc(7.5f, 7.5f, 5.5f, esc); for (float r = 0; r < 5.4f; r += 0.25f) { float an = r * 1.9f; for (int q = 0; q < 3; q++) c.set(Math.round(7.5f + Mth.cos(an + q * 2.09f) * r), Math.round(7.5f + Mth.sin(an + q * 2.09f) * r), a(q == 0 ? 0xF0F2F4 : 0x9AA0A8)); }
        } else if (d.equals("solar")) {
            c.rect(1, 1, 14, 14, a(0x16305E)); for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) for (int y = 0; y < 4; y++) for (int x = 0; x < 4; x++) c.set(1 + i * 5 + x, 1 + j * 5 + y, a(Mth.mix(0x2450A0, 0x58A0E8, (x + (3 - y)) / 7f)));
            for (int i = 1; i < 15; i++) { c.set(5, i, a(0xB8C4D0)); c.set(10, i, a(0xB8C4D0)); c.set(i, 5, a(0xB8C4D0)); c.set(i, 10, a(0xB8C4D0)); }
        } else if (d.equals("raio")) {
            c.disc(7.5f, 7.5f, 5.8f, esc); int[][] q = {{9, 2}, {8, 3}, {7, 4}, {6, 5}, {5, 6}, {5, 7}, {6, 7}, {7, 7}, {8, 7}, {9, 7}, {10, 7}, {9, 8}, {8, 9}, {7, 10}, {6, 11}, {6, 12}, {8, 4}, {7, 5}, {6, 6}, {7, 6}, {8, 8}, {7, 9}, {8, 6}, {7, 8}};
            for (int[] v : q) c.set(v[0], v[1], v[1] < 6 ? k3 : k);
        } else if (d.equals("gota")) {
            c.disc(7.5f, 7.5f, 5.8f, somb); c.disc(7.5f, 9, 3.2f, k); c.line(7, 3, 7, 7, k); c.line(8, 3, 8, 7, k); c.line(6, 5, 6, 8, k); c.line(9, 5, 9, 8, k); c.set(6, 9, k3); c.set(6, 10, k3); c.set(9, 11, k2); c.set(10, 10, k2);
        } else if (d.equals("runa")) {
            c.disc(7.5f, 7.5f, 5.6f, a(p[1])); int m = c.r.nextInt(4);
            c.frame(5, 3, 10, 12, k); if (m == 0) { c.line(5, 7, 10, 7, k3); c.line(7, 3, 7, 12, k3); } else if (m == 1) { c.line(5, 3, 10, 12, k3); c.line(10, 3, 5, 12, k3); } else if (m == 2) { c.disc(7.5f, 7.5f, 2, k3); } else { c.line(5, 5, 10, 5, k3); c.line(5, 10, 10, 10, k3); c.line(8, 5, 8, 10, k3); }
        } else if (d.equals("lente")) {
            c.disc(7.5f, 7.5f, 6, somb); c.disc(7.5f, 7.5f, 5, k2); c.disc(7.5f, 7.5f, 3.6f, k); c.disc(7, 7, 1.7f, k3); c.set(5, 5, a(0xFFFFFF)); c.set(6, 5, a(0xFFFFFF)); c.set(5, 6, a(0xFFFFFF));
        } else if (d.equals("engrenagem")) {
            engrenagem(c, 7.5f, 7.5f, 5.8f, 8, k, k2, k3);
        } else if (d.equals("seta")) {
            c.line(7, 3, 7, 12, k); c.line(8, 3, 8, 12, k2); for (int i = 0; i < 4; i++) { c.set(7 - i, 3 + i, k3); c.set(8 + i, 3 + i, k); c.set(7 - i, 4 + i, k); c.set(8 + i, 4 + i, k2); }
        } else if (d.equals("boca")) {
            c.disc(7.5f, 9, 3.6f, somb); c.disc(7.5f, 9, 2.7f, esc); c.rect(4, 3, 5, 5, esc); c.rect(10, 3, 11, 5, esc); c.set(4, 3, k); c.set(10, 3, k);
        } else if (d.equals("bico")) {
            c.rect(4, 4, 5, 5, esc); c.rect(10, 4, 11, 5, esc); c.rect(5, 9, 10, 11, esc); c.line(5, 8, 10, 8, somb); c.line(5, 12, 10, 12, claro); c.set(5, 9, k); c.set(10, 9, k);
        } else if (d.equals("olho")) {
            c.rect(3, 4, 12, 11, esc); c.disc(7.5f, 7.5f, 3.4f, a(0xE8E8E8)); c.disc(7.5f, 7.5f, 1.9f, k); c.rect(7, 7, 8, 8, esc); c.set(6, 6, 0xFFFFFFFF);
        } else if (d.equals("gaveta")) {
            c.frame(2, 2, 13, 13, somb); c.frame(3, 3, 12, 12, claro); c.rect(6, 7, 9, 8, k); c.set(6, 9, somb); c.set(9, 9, somb);
        } else if (d.equals("nucleo")) {
            c.disc(7.5f, 7.5f, 6, somb); for (int y = 1; y < 15; y++) for (int x = 1; x < 15; x++) { float r = (float) Math.sqrt(Mth.sq(x - 7.5f) + Mth.sq(y - 7.5f)); if (r < 5.2f) c.set(x, y, a(Mth.mix(0xFFFFFF, cor, Mth.clamp(r / 4.2f, 0, 1)))); }
        } else if (d.equals("botoes")) {
            for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) { int x = 3 + i * 4, y = 3 + j * 4; int q = (i + j * 3) % 4 == 0 ? k : (i * 7 + j) % 3 == 0 ? a(0xF0C04A) : a(p[4]); c.rect(x, y, x + 1, y + 1, q); c.set(x + 2, y + 1, somb); c.set(x, y + 2, somb); c.set(x + 1, y + 2, somb); }
        } else if (d.equals("nota")) {
            c.disc(6, 11, 2.2f, k); c.line(8, 3, 8, 11, k); c.line(8, 3, 12, 5, k); c.line(8, 4, 12, 6, k2); c.set(12, 7, k2);
        } else if (d.equals("alvo")) {
            c.disc(7.5f, 7.5f, 7, a(0xF2EEE4)); c.disc(7.5f, 7.5f, 5.4f, k); c.disc(7.5f, 7.5f, 3.6f, a(0xF2EEE4)); c.disc(7.5f, 7.5f, 1.7f, k);
        } else if (d.equals("antena")) {
            c.line(7, 5, 7, 12, a(p[4])); c.line(8, 5, 8, 12, somb); c.disc(7.5f, 4, 1.5f, k); for (int i = 1; i < 3; i++) for (int s = -1; s <= 1; s += 2) { c.set(7 + s * (1 + i * 2) + (s > 0 ? 1 : 0), 3, k3); c.set(7 + s * (1 + i * 2) + (s > 0 ? 1 : 0), 4, k); c.set(7 + s * (1 + i * 2) + (s > 0 ? 1 : 0), 5, k3); }
        } else if (d.equals("cruz")) {
            c.rect(6, 3, 9, 12, k); c.rect(3, 6, 12, 9, k); c.line(6, 3, 9, 3, k3); c.line(3, 6, 5, 6, k3); c.line(6, 12, 9, 12, k2);
        } else if (d.equals("tampa")) {
            c.frame(3, 3, 12, 12, somb); c.frame(4, 4, 11, 11, claro); c.rect(6, 6, 9, 9, k);
        } else if (d.equals("led")) {
            c.rect(3, 5, 12, 10, esc); for (int i = 0; i < 4; i++) { c.rect(4 + i * 2, 6, 4 + i * 2, 9, i < 3 ? k : k2); }
        } else if (d.equals("hexa")) {
            for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++) { int x = 2 + i * 4 - (j & 1) * 2, y = 2 + j * 3; if (x > 0 && x < 13) { c.rect(x, y, x + 2, y + 1, (i + j) % 3 == 0 ? k3 : k); c.set(x + 1, y + 2, k2); } }
        } else if (d.equals("rosto")) {
            c.rect(2, 4, 13, 10, esc); c.rect(4, 5, 5, 8, k); c.rect(10, 5, 11, 8, k); c.set(4, 5, k3); c.set(10, 5, k3); c.line(6, 9, 9, 9, k2); c.rect(5, 12, 10, 12, somb);
        } else if (d.equals("listras")) {
            for (int y = 11; y < 15; y++) for (int x = 1; x < 15; x++) c.set(x, y, ((x + y) >> 1) % 2 == 0 ? a(0xF0C030) : esc); c.frame(3, 2, 12, 9, somb);
        }
    }

    public static void engrenagem(Canvas c, float cx, float cy, float r, int dentes, int k, int k2, int k3) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            float dx = x - cx, dy = y - cy, d = (float) Math.sqrt(dx * dx + dy * dy), an = (float) Math.atan2(dy, dx);
            float lim = r - 1.3f + (Mth.cos(an * dentes) > 0.1f ? 1.3f : 0);
            if (d < lim && d > r * 0.24f) c.set(x, y, d > r * 0.62f ? (dx + dy < 0 ? k3 : k) : (dx + dy < 0 ? k : k2));
        }
    }
}
