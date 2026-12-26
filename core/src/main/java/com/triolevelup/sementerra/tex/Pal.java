package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Rampas de cor com deslocamento de matiz (sombras puxam para o azul, luzes para o amarelo), como em pixel art. */
public final class Pal {
    private Pal() {}

    /** n tons do escuro ao claro em volta da cor base. contraste ~0.15 (suave) a 0.6 (forte). */
    public static int[] ramp(int base, int n, float contraste) {
        float[] h = Mth.toHsv(base);
        int[] o = new int[n];
        for (int i = 0; i < n; i++) {
            float t = n == 1 ? 0 : (i / (float) (n - 1)) * 2 - 1;
            float v = Mth.clamp(h[2] * (1 + t * contraste), 0, 1);
            float sat = Mth.clamp(h[1] * (1 - t * contraste * 0.45f), 0, 1);
            int c = Mth.hsv(h[0], sat, v);
            c = t < 0 ? Mth.mix(c, 0x201840, -t * contraste * 0.28f) : Mth.mix(c, 0xFFF4D0, t * contraste * 0.18f);
            o[i] = c;
        }
        return o;
    }

    public static int[] ramp(int base) { return ramp(base, 5, 0.28f); }

    /** Tom i (0..1) de uma rampa. */
    public static int at(int[] r, float t) { return r[Mth.clamp((int) (t * r.length), 0, r.length - 1)]; }

    public static int[] of(int... c) { return c; }
}
