package com.triolevelup.sementerra.util;

/** Pequenas funções matemáticas usadas em todo canto. */
public final class Mth {
    private Mth() {}
    public static final float PI = (float) Math.PI, TAU = PI * 2, RAD = PI / 180f, DEG = 180f / PI;

    public static int floor(double v) { int i = (int) v; return v < i ? i - 1 : i; }
    public static int floor(float v) { int i = (int) v; return v < i ? i - 1 : i; }
    public static int ceil(double v) { return -floor(-v); }
    public static float clamp(float v, float a, float b) { return v < a ? a : v > b ? b : v; }
    public static double clamp(double v, double a, double b) { return v < a ? a : v > b ? b : v; }
    public static int clamp(int v, int a, int b) { return v < a ? a : v > b ? b : v; }
    public static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    public static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    public static float smooth(float a, float b, float v) { float t = clamp((v - a) / (b - a), 0, 1); return t * t * (3 - 2 * t); }
    public static float sin(float v) { return (float) Math.sin(v); }
    public static float cos(float v) { return (float) Math.cos(v); }
    public static float atan2(float y, float x) { return (float) Math.atan2(y, x); }
    public static float sqrt(float v) { return (float) Math.sqrt(v); }
    public static float sq(float v) { return v * v; }
    public static double sq(double v) { return v * v; }
    public static float frac(float v) { return v - (float) Math.floor(v); }

    /** Diferença angular em graus, -180..180. */
    public static float wrap(float g) { g %= 360f; if (g >= 180f) g -= 360f; if (g < -180f) g += 360f; return g; }
    public static float lerpAngle(float a, float b, float t) { return a + wrap(b - a) * t; }
    public static float approach(float v, float alvo, float passo) { return v < alvo ? Math.min(alvo, v + passo) : Math.max(alvo, v - passo); }

    public static float approachAngle(float v, float alvo, float passo) {
        float d = wrap(alvo - v);
        return v + clamp(d, -passo, passo);
    }

    /** HSV (0..1) para 0xRRGGBB. */
    public static int hsv(float h, float s, float v) {
        h = frac(h) * 6f; int i = (int) h; float f = h - i;
        float p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f)), r, g, b;
        switch (i) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            default: r = v; g = p; b = q;
        }
        return rgb(r, g, b);
    }

    public static float[] toHsv(int rgb) {
        float r = (rgb >> 16 & 255) / 255f, g = (rgb >> 8 & 255) / 255f, b = (rgb & 255) / 255f;
        float mx = Math.max(r, Math.max(g, b)), mn = Math.min(r, Math.min(g, b)), d = mx - mn, h = 0;
        if (d > 0) {
            if (mx == r) h = ((g - b) / d) / 6f; else if (mx == g) h = (2 + (b - r) / d) / 6f; else h = (4 + (r - g) / d) / 6f;
            if (h < 0) h += 1;
        }
        return new float[]{h, mx == 0 ? 0 : d / mx, mx};
    }

    public static int rgb(float r, float g, float b) {
        return clamp((int) (r * 255f + 0.5f), 0, 255) << 16 | clamp((int) (g * 255f + 0.5f), 0, 255) << 8 | clamp((int) (b * 255f + 0.5f), 0, 255);
    }

    /** Mistura duas cores 0xRRGGBB. */
    public static int mix(int a, int b, float t) {
        int r = (int) lerp(a >> 16 & 255, b >> 16 & 255, t), g = (int) lerp(a >> 8 & 255, b >> 8 & 255, t), bl = (int) lerp(a & 255, b & 255, t);
        return clamp(r, 0, 255) << 16 | clamp(g, 0, 255) << 8 | clamp(bl, 0, 255);
    }

    /** Multiplica o brilho de uma cor 0xRRGGBB. */
    public static int shade(int c, float f) {
        return clamp((int) ((c >> 16 & 255) * f), 0, 255) << 16 | clamp((int) ((c >> 8 & 255) * f), 0, 255) << 8 | clamp((int) ((c & 255) * f), 0, 255);
    }

    public static long key(int x, int y, int z) { return ((long) (x & 0x3FFFFFF) << 34) | ((long) (z & 0x3FFFFFF) << 8) | (y & 0xFF); }
    public static int keyX(long k) { return (int) (k << 4 >> 38); }
    public static int keyY(long k) { return (int) (k & 0xFF); }
    public static int keyZ(long k) { return (int) (k << 30 >> 38); }
    public static long chunkKey(int cx, int cz) { return ((long) cx << 32) | (cz & 0xFFFFFFFFL); }
    public static int keyCx(long k) { return (int) (k >> 32); }
    public static int keyCz(long k) { return (int) k; }
}
