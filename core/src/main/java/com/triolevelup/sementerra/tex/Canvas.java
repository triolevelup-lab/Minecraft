package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;

/** Tela de 16×16 pixels ARGB onde os pintores desenham um ladrilho do atlas. */
public final class Canvas {
    public static final int S = 16;
    public final int[] p = new int[S * S];
    public final Rng r;
    private final long seed;

    public Canvas(long seed) { this.seed = seed; r = new Rng(seed); }

    public static int a(int rgb) { return 0xFF000000 | rgb; }

    public void set(int x, int y, int argb) { if (x >= 0 && y >= 0 && x < S && y < S) p[y * S + x] = argb; }
    /** Coloca com as bordas emendando (para texturas que se repetem). */
    public void wrap(int x, int y, int argb) { p[(y & 15) * S + (x & 15)] = argb; }
    public int get(int x, int y) { return p[(y & 15) * S + (x & 15)]; }
    public boolean vazio(int x, int y) { return x < 0 || y < 0 || x >= S || y >= S || (p[y * S + x] >>> 24) == 0; }
    public void fill(int argb) { java.util.Arrays.fill(p, argb); }

    public void rect(int x0, int y0, int x1, int y1, int argb) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) set(x, y, argb);
    }

    public void frame(int x0, int y0, int x1, int y1, int argb) {
        for (int x = x0; x <= x1; x++) { set(x, y0, argb); set(x, y1, argb); }
        for (int y = y0; y <= y1; y++) { set(x0, y, argb); set(x1, y, argb); }
    }

    public void line(int x0, int y0, int x1, int y1, int argb) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i++) { float t = n == 0 ? 0 : i / (float) n; set(Math.round(x0 + (x1 - x0) * t), Math.round(y0 + (y1 - y0) * t), argb); }
    }

    public void disc(float cx, float cy, float rad, int argb) {
        for (int y = 0; y < S; y++) for (int x = 0; x < S; x++) if (Mth.sq(x - cx) + Mth.sq(y - cy) <= rad * rad) set(x, y, argb);
    }

    private float lat(int x, int y, int px, int py, int s) {
        x = Math.floorMod(x, px); y = Math.floorMod(y, py);
        return (Rng.hash(seed + s * 7919L, x * 131L + y) >>> 40) * 0x1.0p-24f;
    }

    /** Ruído de valor 0..1 que emenda nas bordas; cx/cy = tamanho da célula em pixels (1, 2, 4, 8 ou 16). */
    public float vn(float x, float y, int cx, int cy, int s) {
        float fx = x / cx, fy = y / cy;
        int ix = Mth.floor(fx), iy = Mth.floor(fy), px = S / cx, py = S / cy;
        float u = fx - ix, v = fy - iy;
        u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v);
        return Mth.lerp(Mth.lerp(lat(ix, iy, px, py, s), lat(ix + 1, iy, px, py, s), u),
                Mth.lerp(lat(ix, iy + 1, px, py, s), lat(ix + 1, iy + 1, px, py, s), u), v);
    }

    public float vn(float x, float y, int c, int s) { return vn(x, y, c, c, s); }

    /** Ruído em duas escalas, contrastado, 0..1. */
    public float blot(int x, int y, int s) {
        float n = vn(x, y, 4, s) * 0.55f + vn(x, y, 2, s + 1) * 0.35f + vn(x, y, 1, s + 2) * 0.10f;
        return Mth.clamp((n - 0.5f) * 1.7f + 0.5f, 0, 0.9999f);
    }

    /** Multiplica o brilho de um pixel já pintado. */
    public void shade(int x, int y, float f) {
        if (x < 0 || y < 0 || x >= S || y >= S) return;
        int c = p[y * S + x];
        p[y * S + x] = (c & 0xFF000000) | Mth.shade(c, f);
    }

    public void mix(int x, int y, int rgb, float t) {
        if (x < 0 || y < 0 || x >= S || y >= S) return;
        int c = p[y * S + x];
        p[y * S + x] = (c & 0xFF000000) | Mth.mix(c & 0xFFFFFF, rgb, t);
    }

    /** Contorno escuro em volta de tudo que foi desenhado (para itens). */
    public void outline(int argb) {
        int[] o = p.clone();
        for (int y = 0; y < S; y++) for (int x = 0; x < S; x++) {
            if ((o[y * S + x] >>> 24) != 0) continue;
            boolean viz = (x > 0 && (o[y * S + x - 1] >>> 24) != 0) || (x < 15 && (o[y * S + x + 1] >>> 24) != 0)
                    || (y > 0 && (o[y * S + x - S] >>> 24) != 0) || (y < 15 && (o[y * S + x + S] >>> 24) != 0);
            if (viz) p[y * S + x] = argb;
        }
    }

    public void copy(Canvas o) { System.arraycopy(o.p, 0, p, 0, p.length); }

    /** Pinta outra tela por cima, respeitando a transparência. */
    public void over(Canvas o) { for (int i = 0; i < p.length; i++) if ((o.p[i] >>> 24) > 127) p[i] = o.p[i]; }

    /**
     * Desenha um sprite em texto: linhas separadas por '/', '.' = transparente, '0'..'9' = rampa principal,
     * 'a'..'j' = rampa secundária, 'A'..'J' = rampa terciária, 'K' = contorno, 'W' = branco.
     */
    public void sprite(String s, int[] r1, int[] r2, int[] r3) {
        String[] l = s.split("/");
        for (int y = 0; y < l.length && y < S; y++) for (int x = 0; x < l[y].length() && x < S; x++) {
            char c = l[y].charAt(x);
            int v;
            if (c == '.' || c == ' ') continue;
            else if (c == 'K') v = 0x1C1720;
            else if (c == 'W') v = 0xFFFFFF;
            else if (c >= '0' && c <= '9') v = pick(r1, c - '0');
            else if (c >= 'a' && c <= 'j') v = pick(r2, c - 'a');
            else if (c >= 'A' && c <= 'J') v = pick(r3, c - 'A');
            else continue;
            set(x, y, a(v));
        }
    }

    private static int pick(int[] r, int i) { return r == null ? 0xFF00FF : r[Math.min(i, r.length - 1)]; }
}
