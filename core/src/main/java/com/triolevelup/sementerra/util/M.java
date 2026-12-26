package com.triolevelup.sementerra.util;


/** Matrizes 3×4 (por linhas) simples, sem criar objetos. Cada operação multiplica à direita. */
public final class M {
    private M() {}
    public static float[] nova() { float[] m = new float[12]; ident(m); return m; }
    public static float[] ident(float[] m) { java.util.Arrays.fill(m, 0); m[0] = m[5] = m[10] = 1; return m; }
    public static float[] copia(float[] a, float[] b) { System.arraycopy(a, 0, b, 0, 12); return b; }
    public static float[] mover(float[] m, float x, float y, float z) { for (int l = 0; l < 12; l += 4) m[l + 3] += m[l] * x + m[l + 1] * y + m[l + 2] * z; return m; }
    public static float[] escala(float[] m, float x, float y, float z) { for (int l = 0; l < 12; l += 4) { m[l] *= x; m[l + 1] *= y; m[l + 2] *= z; } return m; }
    public static float[] escala(float[] m, float k) { return escala(m, k, k, k); }
    public static float[] rx(float[] m, float g) { float s = Mth.sin(g * Mth.RAD), c = Mth.cos(g * Mth.RAD); for (int l = 0; l < 12; l += 4) { float a = m[l + 1], b = m[l + 2]; m[l + 1] = a * c + b * s; m[l + 2] = b * c - a * s; } return m; }
    public static float[] ry(float[] m, float g) { float s = Mth.sin(g * Mth.RAD), c = Mth.cos(g * Mth.RAD); for (int l = 0; l < 12; l += 4) { float a = m[l], b = m[l + 2]; m[l] = a * c - b * s; m[l + 2] = a * s + b * c; } return m; }
    public static float[] rz(float[] m, float g) { float s = Mth.sin(g * Mth.RAD), c = Mth.cos(g * Mth.RAD); for (int l = 0; l < 12; l += 4) { float a = m[l], b = m[l + 1]; m[l] = a * c + b * s; m[l + 1] = b * c - a * s; } return m; }
    /** m = m × n. */
    public static float[] vezes(float[] m, float[] n) { for (int l = 0; l < 12; l += 4) { float a = m[l], b = m[l + 1], c = m[l + 2]; m[l] = a * n[0] + b * n[4] + c * n[8]; m[l + 1] = a * n[1] + b * n[5] + c * n[9]; m[l + 2] = a * n[2] + b * n[6] + c * n[10]; m[l + 3] += a * n[3] + b * n[7] + c * n[11]; } return m; }
    /** Eixos novos (colunas) dados por três vetores. */
    public static float[] eixos(float[] m, float xx, float xy, float xz, float yx, float yy, float yz, float zx, float zy, float zz) { for (int l = 0; l < 12; l += 4) { float a = m[l], b = m[l + 1], c = m[l + 2]; m[l] = a * xx + b * xy + c * xz; m[l + 1] = a * yx + b * yy + c * yz; m[l + 2] = a * zx + b * zy + c * zz; } return m; }
    /** Claridade de uma face com esta normal (em eixos do mundo). */
    public static float sombra(float x, float y, float z) { float n = x * x + y * y + z * z; if (n < 1e-9f) return 1; return (x * x * 0.70f + z * z * 0.85f + y * y * (y > 0 ? 1f : 0.56f)) / n; }
}
