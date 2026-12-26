package com.triolevelup.sementerra.util;

/** Lista reutilizável de caixas (6 floats por caixa). */
public final class BoxList {
    public double[] v = new double[6 * 16];
    public int n;

    public void clear() { n = 0; }

    public void add(double x0, double y0, double z0, double x1, double y1, double z1) {
        if (n * 6 + 6 > v.length) v = java.util.Arrays.copyOf(v, v.length * 2);
        int i = n++ * 6;
        v[i] = x0; v[i + 1] = y0; v[i + 2] = z0; v[i + 3] = x1; v[i + 4] = y1; v[i + 5] = z1;
    }
}
