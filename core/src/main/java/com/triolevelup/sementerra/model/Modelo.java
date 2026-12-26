package com.triolevelup.sementerra.model;

import com.triolevelup.sementerra.util.Mth;

/** Corpo 3D feito de ossos com caixas. O mesmo modelo serve a todas as criaturas iguais: a pose é refeita antes de cada desenho. */
public final class Modelo {
    // papéis dos ossos (a animação trabalha por papel)
    public static final int RAIZ = 0, CORPO = 1, PEITO = 2, PESCOCO = 3, CABECA = 4, MAXILAR = 5, PERNA = 6, CANELA = 7, BRACO = 8, ANTEBRACO = 9, MAO = 10, CAUDA = 11, ASA = 12, ASA2 = 13, ORELHA = 14, ANTENA = 15, SEGMENTO = 16, TENTACULO = 17, BARBATANA = 18, TROMBA = 19,
            CAPA = 20, CHAMA = 21, GIRA = 22, ORBITA = 23, PALPEBRA = 24, MANDIBULA = 25, LEME = 26, TAMPA = 27, PATA = 28, ABDOME = 29, PINCA = 30;
    // modos das caixas
    public static final int LUZ = 1, VIDRO = 2, LA = 4, DETALHE = 8, TINGE = 16, SELA = 32, VEIO = 64, CABELO = 128;

    public static final class Caixa { public float x0, y0, z0, x1, y1, z1, u, v; public int pad, corA, corB, modo; }
    public static final class Osso {
        public int papel, i, lado, seg; public Osso pai; public float x, y, z, rx, ry, rz, comp; Caixa[] cx = new Caixa[2]; int n;
        // pose do quadro atual (graus, pixels e escala)
        public float ax, ay, az, ox, oy, oz, sx = 1, sy = 1, sz = 1; public boolean some; public final float[] m = new float[12];
        void poe(Caixa c) { if (n == cx.length) cx = java.util.Arrays.copyOf(cx, n * 2); cx[n++] = c; }
        public int n() { return n; } public Caixa caixa(int i) { return cx[i]; }
    }
    public Osso[] ossos; public Corpo corpo; public Osso cabeca, maoD, maoE, raiz; public float altura, medPerna = 8; public boolean longo;

    public void zerar() { for (Osso o : ossos) { o.ax = o.ay = o.az = o.ox = o.oy = o.oz = 0; o.sx = o.sy = o.sz = 1; o.some = false; } }

    private float[] med;
    /** Caixa que envolve o corpo parado, em pixels: {x0, y0, z0, x1, y1, z1}. Desfaz a pose atual na primeira vez. */
    public float[] medidas() {
        if (med != null) return med; zerar(); matrizes(new float[]{1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0}); float[] r = {9e9f, 9e9f, 9e9f, -9e9f, -9e9f, -9e9f};
        for (Osso o : ossos) for (int i = 0; i < o.n; i++) for (int k = 0; k < 8; k++) { Caixa c = o.cx[i]; float X = (k & 1) == 0 ? c.x0 : c.x1, Y = (k & 2) == 0 ? c.y0 : c.y1, Z = (k & 4) == 0 ? c.z0 : c.z1; for (int l = 0; l < 3; l++) { float v = o.m[l * 4] * X + o.m[l * 4 + 1] * Y + o.m[l * 4 + 2] * Z + o.m[l * 4 + 3]; r[l] = Math.min(r[l], v); r[l + 3] = Math.max(r[l + 3], v); } } return med = r;
    }

    /** Calcula a matriz de cada osso a partir da matriz (3×4, por linhas) da criatura no mundo. */
    public void matrizes(float[] base) {
        for (Osso o : ossos) {
            float[] p = o.pai == null ? base : o.pai.m, m = o.m; if (o.pai != null && o.pai.some) o.some = true; if (o.some) continue;
            float a = (o.rx + o.ax) * Mth.RAD, b = (o.ry + o.ay) * Mth.RAD, c = (o.rz + o.az) * Mth.RAD, sa = Mth.sin(a), ca = Mth.cos(a), sb = Mth.sin(b), cb = Mth.cos(b), sc = Mth.sin(c), cc = Mth.cos(c);
            // R = Ry · Rx · Rz
            float r00 = (cb * cc + sb * sa * sc) * o.sx, r01 = (-cb * sc + sb * sa * cc) * o.sy, r02 = sb * ca * o.sz, r10 = ca * sc * o.sx, r11 = ca * cc * o.sy, r12 = -sa * o.sz, r20 = (-sb * cc + cb * sa * sc) * o.sx, r21 = (sb * sc + cb * sa * cc) * o.sy, r22 = cb * ca * o.sz;
            float x = o.x + o.ox, y = o.y + o.oy, z = o.z + o.oz;
            for (int l = 0; l < 12; l += 4) { float p0 = p[l], p1 = p[l + 1], p2 = p[l + 2]; m[l] = p0 * r00 + p1 * r10 + p2 * r20; m[l + 1] = p0 * r01 + p1 * r11 + p2 * r21; m[l + 2] = p0 * r02 + p1 * r12 + p2 * r22; m[l + 3] = p0 * x + p1 * y + p2 * z + p[l + 3]; }
        }
    }
    private float larg = -1, alto = -1;
    /** Tamanho do modelo parado, em pixels (para caber em caixas da interface). */
    public float largura() { medir(); return larg; } public float altura() { medir(); return alto; }
    private void medir() { if (larg >= 0) return; zerar(); matrizes(com.triolevelup.sementerra.util.M.ident(new float[12])); float r = 1, y1 = 1; for (Osso o : ossos) for (int i = 0; i < o.n; i++) { Caixa c = o.cx[i]; for (int k = 0; k < 8; k++) { float x = (k & 1) == 0 ? c.x0 : c.x1, y = (k & 2) == 0 ? c.y0 : c.y1, z = (k & 4) == 0 ? c.z0 : c.z1; float[] m = o.m; float X = m[0] * x + m[1] * y + m[2] * z + m[3], Y = m[4] * x + m[5] * y + m[6] * z + m[7], Z = m[8] * x + m[9] * y + m[10] * z + m[11]; r = Math.max(r, X * X + Z * Z); y1 = Math.max(y1, Y); } } larg = Mth.sqrt(r) * 2; alto = y1; }
    public Osso acha(int papel, int lado) { for (Osso o : ossos) if (o.papel == papel && o.lado == lado) return o; return null; }
}
