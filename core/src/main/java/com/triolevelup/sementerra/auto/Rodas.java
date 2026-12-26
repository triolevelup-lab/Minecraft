package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Desenho;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Peças que giram: caixas giradas em volta do eixo vertical (+Y é a frente), montadas uma vez e reaproveitadas. */
public final class Rodas {
    private Rodas() {}
    // materiais: índice negativo = ladrilho comum daqui; 0..5 = ladrilho do próprio bloco
    static final int ACO = -1, MADEIRA = -2, FERRO = -3, LATAO = -4, COBRE = -5, LAMINA = -6, PRETO = -7, VERMELHO = -8, PEDRA = -9, BORRACHA = -10, BROCA = -11, PANO = -12;
    private static final String[] NOME = {"cin_aco", "cin_madeira", "cin_ferro", "cin_latao", "cin_cobre", "cin_lamina", "cin_preto", "cin_vermelho", "cin_pedra", "cin_borracha", "cin_broca", "cin_pano"};
    private static final int[] TILE = new int[NOME.length];
    static void ladrilhos() {
        final int[] cor = {0x9AA2AC, 0x9C6B3C, 0xC0C6CE, 0xDDB04E, 0xC8734A, 0xDDE3EA, 0x34363E, 0xB8392E, 0x8C8C92, 0x26262C, 0x7C858F, 0xEDE4CF};
        for (int i = 0; i < NOME.length; i++) { final int c0 = cor[i], k = i; TILE[i] = Tiles.def(NOME[i], c -> { int[] p = Pal.ramp(c0, 5, 0.26f); if (k == 1) Paint.tabuas(c, p); else if (k == 8) Paint.pedra(c, p); else if (k == 11 || k == 9) Paint.la(c, p); else { Paint.metal(c, p); if (k == 10) for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) if ((x + y & 7) < 3) c.shade(x, y, 1.3f); if (k == 5) for (int y = 0; y < 16; y++) c.shade(y, 15 - y, 1.12f); } }); }
    }

    /** Sólido feito de caixas {ângulo, x0, y0, z0, x1, y1, z1, material}. */
    public static final class Solido extends Shape {
        private final float[][] c; private final int dir;
        Solido(List<float[]> l) { this(l.toArray(new float[0][]), 1); }
        Solido(float[]... c) { this(c, 1); }
        private Solido(float[][] c, int dir) { this.c = c; this.dir = dir; }
        /** Cópia com a frente virada para outra direção (ícones). */
        public Solido para(int d) { return new Solido(c, d); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) {}
        private static final float[] P = new float[12]; // só a thread de desenho usa
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int cor = m.tinta(b, x, z); float[] t = new float[3], n = new float[3], p = new float[12];
            for (float[] k : c) {
                float s = Mth.sin(k[0] * Mth.RAD), co = Mth.cos(k[0] * Mth.RAD), x0 = k[1] - 8, y0 = k[2] - 8, z0 = k[3] - 8, x1 = k[4] - 8, y1 = k[5] - 8, z1 = k[6] - 8; int mt = (int) k[7], tile = mt < 0 ? TILE[-1 - mt] : b.tex[mt];
                for (int d = 0; d < 6; d++) {
                    float[][] q = d == 0 ? new float[][]{{x1, y0, z1}, {x0, y0, z1}, {x0, y0, z0}, {x1, y0, z0}} : d == 1 ? new float[][]{{x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}, {x0, y1, z0}} : d == 2 ? new float[][]{{x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}, {x1, y1, z0}}
                            : d == 3 ? new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}} : d == 4 ? new float[][]{{x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}} : new float[][]{{x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}};
                    for (int v = 0; v < 4; v++) { vira(dir, q[v][0] * co + q[v][2] * s, q[v][1], q[v][2] * co - q[v][0] * s, t); p[v * 3] = t[0] + 8; p[v * 3 + 1] = t[1] + 8; p[v * 3 + 2] = t[2] + 8; }
                    float nx = Dir.X[d], ny = Dir.Y[d], nz = Dir.Z[d]; vira(dir, nx * co + nz * s, ny, nz * co - nx * s, n); int nd = 1; float mx = -1; for (int e = 0; e < 6; e++) { float v = n[0] * Dir.X[e] + n[1] * Dir.Y[e] + n[2] * Dir.Z[e]; if (v > mx) { mx = v; nd = e; } }
                    float du = Math.min(16, d < 4 ? x1 - x0 : z1 - z0), dv = Math.min(16, d < 2 ? z1 - z0 : y1 - y0), u = (16 - du) / 2, w = (16 - dv) / 2; m.quad(Block.OPACO, x, y, z, p, u, w, u + du, w + dv, tile, cor, nd, 0, false);
                }
            }
        }
    }
    /** Leva +Y para a direção d. */
    private static void vira(int d, float x, float y, float z, float[] o) {
        switch (d) { case 0: o[0] = x; o[1] = -y; o[2] = -z; break; case 3: o[0] = x; o[1] = -z; o[2] = y; break; case 2: o[0] = x; o[1] = z; o[2] = -y; break; case 5: o[0] = y; o[1] = -x; o[2] = z; break; case 4: o[0] = -y; o[1] = x; o[2] = z; break; default: o[0] = x; o[1] = y; o[2] = z; }
    }

    // ------------------------------------------------------------------ construtores
    static float[] cx(float ang, float x0, float y0, float z0, float x1, float y1, float z1, int mat) { return new float[]{ang, x0, y0, z0, x1, y1, z1, mat}; }
    /** n dentes (ou pás) em volta, do raio r0 ao r1. */
    static void dentes(List<float[]> l, int n, float r0, float r1, float larg, float y0, float y1, float ini, int mat) { for (int i = 0; i < n; i++) l.add(cx(ini + i * 360f / n, 8 + r0, y0, 8 - larg / 2, 8 + r1, y1, 8 + larg / 2, mat)); }
    /** Aro formado por n segmentos retos. */
    static void aro(List<float[]> l, int n, float r0, float r1, float y0, float y1, int mat) { dentes(l, n, r0, r1, 2 * r1 * (float) Math.tan(Math.PI / n), y0, y1, 180f / n, mat); }
    /** n barras que passam pelo centro. */
    static void raios(List<float[]> l, int n, float r, float larg, float y0, float y1, int mat) { for (int i = 0; i < n; i++) l.add(cx(i * 180f / n, 8 - r, y0 + i * 0.03f, 8 - larg / 2, 8 + r, y1 - i * 0.03f, 8 + larg / 2, mat)); }
    private interface Faz { void faz(List<float[]> l); }
    private static Solido s(Faz f) { List<float[]> l = new ArrayList<float[]>(); f.faz(l); return new Solido(l); }

    public static final Solido EIXO = new Solido(cx(0, 6, 0, 6, 10, 16, 10, ACO)), MEIO = new Solido(cx(0, 6, 8, 6, 10, 16, 10, ACO)), PONTA = new Solido(cx(0, 6, 15.5f, 6, 10, 16.02f, 10, ACO)), BARRA = new Solido(cx(0, 6.5f, -2, 6.5f, 9.5f, 18, 9.5f, ACO));
    public static final Solido PEQUENA = s(l -> { l.add(cx(0, 6, 0, 6, 10, 16, 10, ACO)); l.add(cx(0, 2.4f, 6, 2.4f, 13.6f, 10, 13.6f, MADEIRA)); l.add(cx(45, 2.4f, 6.04f, 2.4f, 13.6f, 9.96f, 13.6f, MADEIRA)); dentes(l, 8, 6.4f, 9.3f, 3f, 6.3f, 9.7f, 0, MADEIRA); l.add(cx(0, 5, 5.2f, 5, 11, 10.8f, 11, FERRO)); });
    /** Só a coroa dentada, sem eixo (máquinas que são movidas por engrenagem). */
    public static final Solido COROA = s(l -> { l.add(cx(0, 2.6f, 6, 2.6f, 13.4f, 10, 13.4f, MADEIRA)); l.add(cx(45, 2.6f, 6.04f, 2.6f, 13.4f, 9.96f, 13.4f, MADEIRA)); dentes(l, 8, 6.2f, 9.2f, 3f, 6.3f, 9.7f, 0, MADEIRA); });
    public static final Solido GRANDE = s(l -> { l.add(cx(0, 6, 0, 6, 10, 16, 10, ACO)); raios(l, 2, 12.2f, 4, 6.6f, 9.4f, MADEIRA); aro(l, 16, 10.6f, 13.8f, 6, 10, MADEIRA); dentes(l, 16, 13.6f, 16.7f, 2.9f, 6.3f, 9.7f, 0, MADEIRA); l.add(cx(0, 4.2f, 5.4f, 4.2f, 11.8f, 10.6f, 11.8f, FERRO)); });
    // rodas de líquido: material 0 = estrutura, 1 = pás
    public static final Solido RODA = s(l -> { l.add(cx(0, 6, 0, 6, 10, 16, 10, ACO)); l.add(cx(0, 4, 1, 4, 12, 15, 12, 0)); l.add(cx(45, 4, 1.05f, 4, 12, 14.95f, 12, 0)); dentes(l, 8, 4, 15.6f, 1.5f, 1.3f, 14.7f, 0, 1); aro(l, 8, 11, 12.6f, 1, 2.6f, 0); aro(l, 8, 11, 12.6f, 13.4f, 15, 0); });
    public static final Solido RODONA = s(l -> { l.add(cx(0, 6, 0, 6, 10, 16, 10, ACO)); l.add(cx(0, 3, 0.8f, 3, 13, 15.2f, 13, 0)); l.add(cx(45, 3, 0.85f, 3, 13, 15.15f, 13, 0)); raios(l, 3, 19, 2.6f, 1.2f, 2.8f, 0); raios(l, 3, 19, 2.6f, 13.2f, 14.8f, 0); dentes(l, 12, 13, 24.5f, 1.8f, 1.6f, 14.4f, 0, 1); aro(l, 12, 18, 20.4f, 1, 3, 0); aro(l, 12, 18, 20.4f, 13, 15, 0); });
    // pontas de máquinas (frente = +Y, saindo do bloco)
    public static final Solido BROCAS = s(l -> { for (int i = 0; i < 6; i++) { float r = 6.4f - i * 1.02f, y = 12.5f + i * 2.2f; l.add(cx(i * 22, 8 - r, y, 8 - r * 0.62f, 8 + r, y + 2.4f, 8 + r * 0.62f, BROCA)); l.add(cx(i * 22 + 90, 8 - r, y + 0.03f, 8 - r * 0.62f, 8 + r, y + 2.37f, 8 + r * 0.62f, BROCA)); } l.add(cx(0, 7.2f, 25, 7.2f, 8.8f, 27, 8.8f, LAMINA)); });
    public static final Solido HELICES = s(l -> { l.add(cx(0, 6, 9, 6, 10, 15.4f, 10, FERRO)); for (int i = 0; i < 3; i++) { l.add(cx(i * 60, 1.2f, 12.4f + i * 0.05f, 5.8f, 8, 13.4f, 9.4f, LAMINA)); l.add(cx(i * 60, 8, 11.6f + i * 0.05f, 6.6f, 14.8f, 12.6f, 10.2f, LAMINA)); } });
    public static final Solido DISCO = s(l -> { l.add(cx(0, 6.6f, 7, 6.6f, 9.4f, 9, 9.4f, FERRO)); for (int i = 0; i < 4; i++) l.add(cx(i * 22.5f, 1.6f, 7.7f + i * 0.02f, 1.6f, 14.4f, 8.3f - i * 0.02f, 14.4f, LAMINA)); });
    /** Tambor de colheita: deitado, gira em volta do próprio eixo. */
    public static final Solido TAMBOR = s(l -> { l.add(cx(0, 6.4f, 0.5f, 6.4f, 9.6f, 15.5f, 9.6f, FERRO)); for (int i = 0; i < 4; i++) { dentes(l, 6, 2, 6.6f, 1.1f, 1.2f + i * 3.7f, 2.5f + i * 3.7f, i * 15, LAMINA); } });
    public static final Solido ROLO = s(l -> { l.add(cx(0, 4.6f, 1.2f, 4.6f, 11.4f, 14.8f, 11.4f, PEDRA)); l.add(cx(45, 4.6f, 1.25f, 4.6f, 11.4f, 14.75f, 11.4f, PEDRA)); for (int i = 0; i < 3; i++) dentes(l, 8, 4, 5.8f, 1.6f, 2.4f + i * 4.2f, 4.4f + i * 4.2f, i * 22, ACO); });
    public static final Solido MO = s(l -> { l.add(cx(0, 2.2f, 5, 2.2f, 13.8f, 9, 13.8f, PEDRA)); l.add(cx(45, 2.2f, 5.05f, 2.2f, 13.8f, 8.95f, 13.8f, PEDRA)); l.add(cx(0, 6, 9, 6, 10, 10.4f, 10, ACO)); });
    public static final Solido BATEDOR = s(l -> { l.add(cx(0, 7, 3, 7, 9, 16, 9, ACO)); for (int i = 0; i < 2; i++) { l.add(cx(i * 90, 3, 2.6f, 7.5f, 13, 3.6f, 8.5f, FERRO)); l.add(cx(i * 90, 3, 3.6f, 7.5f, 4, 8, 8.5f, FERRO)); l.add(cx(i * 90, 12, 3.6f, 7.5f, 13, 8, 8.5f, FERRO)); l.add(cx(i * 90, 3, 8, 7.5f, 13, 8.8f, 8.5f, FERRO)); } });
    public static final Solido MANIVELA = new Solido(cx(0, 6.6f, 0, 6.6f, 9.4f, 9, 9.4f, ACO), cx(0, 6.4f, 7, 6.4f, 15.6f, 9.4f, 9.6f, MADEIRA), cx(0, 12.6f, 9.4f, 6.8f, 15, 14.6f, 9.2f, LATAO));
    public static final Solido VOLANTE = s(l -> { l.add(cx(0, 6, 0, 6, 10, 16, 10, ACO)); aro(l, 12, 9.4f, 12.4f, 6, 10, FERRO); raios(l, 2, 9.6f, 2.2f, 7, 9, VERMELHO); });
    public static final Solido PLATO = s(l -> { l.add(cx(0, 6, 8, 6, 10, 14, 10, ACO)); l.add(cx(0, 1.6f, 13, 1.6f, 14.4f, 16, 14.4f, FERRO)); l.add(cx(45, 1.6f, 13.05f, 1.6f, 14.4f, 15.95f, 14.4f, FERRO)); l.add(cx(0, 5, 15.8f, 5, 11, 16.4f, 11, LATAO)); });
    public static final Solido PNEU = s(l -> { raios(l, 2, 5.4f, 9, 4.6f, 11.4f, LATAO); raios(l, 4, 8.9f, 7.3f, 4, 12, BORRACHA); dentes(l, 16, 8.4f, 9.6f, 1.7f, 4.2f, 11.8f, 11.25f, BORRACHA); l.add(cx(0, 6, 3.4f, 6, 10, 12.6f, 10, FERRO)); });
    public static final Solido PNEUZAO = s(l -> { raios(l, 2, 8, 12, 2.6f, 13.4f, LATAO); raios(l, 4, 14.6f, 12f, 1.6f, 14.4f, BORRACHA); dentes(l, 16, 14, 16.4f, 3, 1.8f, 14.2f, 11.25f, BORRACHA); l.add(cx(0, 5.4f, 1, 5.4f, 10.6f, 15, 10.6f, FERRO)); });
    public static final Solido ESTEIRINHA = s(l -> { l.add(cx(0, 5.2f, 0.4f, 5.2f, 10.8f, 15.6f, 10.8f, FERRO)); l.add(cx(45, 5.2f, 0.45f, 5.2f, 10.8f, 15.55f, 10.8f, FERRO)); });
    public static final Solido PROPULSOR = s(l -> { l.add(cx(0, 6, 4, 6, 10, 14, 10, LATAO)); for (int i = 0; i < 4; i++) { l.add(cx(i * 90, 9, 9.4f, 6.2f, 23, 10.4f, 8.6f, MADEIRA)); l.add(cx(i * 90, 9, 10.2f, 7.6f, 23, 11.2f, 10.4f, MADEIRA)); } });
    public static final Solido TURBINA = s(l -> { l.add(cx(0, 6.2f, 5, 6.2f, 9.8f, 13, 9.8f, FERRO)); for (int i = 0; i < 3; i++) { l.add(cx(i * 120, 8, 8.4f, 6.8f, 27, 9.4f, 9.6f, PANO)); l.add(cx(i * 120, 8, 9.3f, 8.2f, 25, 10.1f, 10.8f, PANO)); } });

    // ------------------------------------------------------------------ orientação ao desenhar
    /** Matriz com +Y sobre o eixo (0=y 1=z 2=x), girada em volta dele. */
    public static float[] eixo(Desenho d, int ax, float ang) { float[] m = d.matriz(); if (ax == 1) M.rx(m, 90); else if (ax == 2) M.rz(m, -90); return M.ry(m, ang); }
    /** Matriz com +Y apontando para dir; ang é medido no sentido positivo do eixo do mundo. */
    public static float[] rumo(Desenho d, int dir, float ang) { float[] m = d.matriz(); virar(m, dir); return M.ry(m, (dir & 1) == 1 ? ang : -ang); }
    public static void virar(float[] m, int dir) { switch (dir) { case 0: M.rx(m, 180); break; case 2: M.rx(m, -90); break; case 3: M.rx(m, 90); break; case 4: M.rz(m, 90); break; case 5: M.rz(m, -90); break; default: } }
    /** Matriz de um modelo desenhado olhando para o norte, virado para f. */
    public static float[] frente(Desenho d, int f) { float[] m = d.matriz(); if (f == 1) M.rx(m, 90); else if (f == 0) M.rx(m, -90); else M.ry(m, -Dir.yaw(f)); return m; }
    /** Ângulo atual (graus) de algo que gira a rpm; todos os blocos usam o mesmo relógio, então os dentes ficam casados. */
    public static float ang(float rpm) { return (float) (System.nanoTime() / 1e9 % 240.0 * rpm * 6 % 360); }
}
