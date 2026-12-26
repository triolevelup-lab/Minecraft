package com.triolevelup.sementerra.util;

/** Ruído de gradiente (Perlin melhorado) 2D/3D com tabela de permutação própria por seed. Imutável, serve a várias threads. */
public final class Noise {
    private final byte[] p = new byte[512];
    private final double ox, oy, oz;

    public Noise(long seed) {
        Rng r = new Rng(seed);
        ox = r.nextDouble() * 256; oy = r.nextDouble() * 256; oz = r.nextDouble() * 256;
        byte[] a = new byte[256];
        for (int i = 0; i < 256; i++) a[i] = (byte) i;
        for (int i = 255; i > 0; i--) { int j = r.nextInt(i + 1); byte t = a[i]; a[i] = a[j]; a[j] = t; }
        for (int i = 0; i < 512; i++) p[i] = a[i & 255];
    }

    private static int floor(double v) { int i = (int) v; return v < i ? i - 1 : i; }
    private static float fade(float t) { return t * t * t * (t * (t * 6 - 15) + 10); }
    private static float lerp(float t, float a, float b) { return a + t * (b - a); }

    private static float g2(int h, float x, float y) {
        switch (h & 7) {
            case 0: return x + y;
            case 1: return -x + y;
            case 2: return x - y;
            case 3: return -x - y;
            case 4: return x * 1.4142f;
            case 5: return -x * 1.4142f;
            case 6: return y * 1.4142f;
            default: return -y * 1.4142f;
        }
    }

    private static float g3(int h, float x, float y, float z) {
        switch (h & 15) {
            case 0: return x + y;
            case 1: return -x + y;
            case 2: return x - y;
            case 3: return -x - y;
            case 4: return x + z;
            case 5: return -x + z;
            case 6: return x - z;
            case 7: return -x - z;
            case 8: return y + z;
            case 9: return -y + z;
            case 10: return y - z;
            case 11: return -y - z;
            case 12: return x + y;
            case 13: return -y + z;
            case 14: return -x + y;
            default: return -y - z;
        }
    }

    /** Aproximadamente -1..1. */
    public float get(double x, double y) {
        x += ox; y += oy;
        int xi = floor(x), yi = floor(y);
        float xf = (float) (x - xi), yf = (float) (y - yi);
        int X = xi & 255, Y = yi & 255;
        float u = fade(xf), v = fade(yf);
        int a = (p[X] & 255) + Y, b = (p[X + 1] & 255) + Y;
        return lerp(v, lerp(u, g2(p[a], xf, yf), g2(p[b], xf - 1, yf)),
                lerp(u, g2(p[a + 1], xf, yf - 1), g2(p[b + 1], xf - 1, yf - 1)));
    }

    public float get(double x, double y, double z) {
        x += ox; y += oy; z += oz;
        int xi = floor(x), yi = floor(y), zi = floor(z);
        float xf = (float) (x - xi), yf = (float) (y - yi), zf = (float) (z - zi);
        int X = xi & 255, Y = yi & 255, Z = zi & 255;
        float u = fade(xf), v = fade(yf), w = fade(zf);
        int A = (p[X] & 255) + Y, AA = (p[A & 511] & 255) + Z, AB = (p[(A + 1) & 511] & 255) + Z;
        int B = (p[X + 1] & 255) + Y, BA = (p[B & 511] & 255) + Z, BB = (p[(B + 1) & 511] & 255) + Z;
        return lerp(w,
                lerp(v, lerp(u, g3(p[AA], xf, yf, zf), g3(p[BA], xf - 1, yf, zf)),
                        lerp(u, g3(p[AB], xf, yf - 1, zf), g3(p[BB], xf - 1, yf - 1, zf))),
                lerp(v, lerp(u, g3(p[(AA + 1) & 511], xf, yf, zf - 1), g3(p[(BA + 1) & 511], xf - 1, yf, zf - 1)),
                        lerp(u, g3(p[(AB + 1) & 511], xf, yf - 1, zf - 1), g3(p[(BB + 1) & 511], xf - 1, yf - 1, zf - 1))));
    }

    /** Soma de oitavas, normalizada para cerca de -1..1. */
    public float fbm(double x, double y, int oct) {
        float s = 0, a = 1, n = 0;
        for (int i = 0; i < oct; i++) { s += a * get(x, y); n += a; a *= 0.5f; x = x * 2.03 + 17.3; y = y * 2.03 - 9.1; }
        return s / n;
    }

    public float fbm(double x, double y, double z, int oct) {
        float s = 0, a = 1, n = 0;
        for (int i = 0; i < oct; i++) { s += a * get(x, y, z); n += a; a *= 0.5f; x = x * 2.03 + 17.3; y = y * 2.03 - 9.1; z = z * 2.03 + 4.7; }
        return s / n;
    }

    /** Cristas: 0..1, com 1 nas linhas de crista. */
    public float ridge(double x, double y, int oct) {
        float s = 0, a = 1, n = 0;
        for (int i = 0; i < oct; i++) { float v = 1 - Math.abs(get(x, y)); s += a * v * v; n += a; a *= 0.5f; x = x * 2.03 + 31.7; y = y * 2.03 + 11.9; }
        return s / n;
    }
}
