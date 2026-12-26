package com.triolevelup.sementerra.client;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Dir;

/**
 * Transforma uma região 16×16×16 (mais uma borda de 1) em vértices compactos de 20 bytes:
 * posição (4 short, w = normal + vento), uv (2 ushort), luz (rgb + céu), cor (tinta + sombra).
 * Não toca em OpenGL nem no mundo, então roda em qualquer thread.
 */
public final class Mesher implements BlockView {
    public static final int B = 18, B2 = B * B, VOL = B * B * B;
    public final short[] ids = new short[VOL], luz = new short[VOL];
    public final byte[] metas = new byte[VOL];
    /** Cores do bioma por coluna (16×16). */
    public final int[] corGrama = new int[256], corFolha = new int[256], corAgua = new int[256];

    /** Vértices prontos de cada camada (5 ints por vértice). */
    public final Out[] out = {new Out(), new Out(), new Out()};
    /** Esconde faces entre folhas vizinhas (mais leve no celular). */
    public static boolean folhasRapidas;

    public static final class Out {
        public int[] a = new int[4096];
        public int n;
        void need(int k) { if (n + k > a.length) a = java.util.Arrays.copyOf(a, Math.max(a.length * 2, n + k)); }
    }

    // posições dos 4 vértices de cada face (inferior-esq, inferior-dir, superior-dir, superior-esq vistos de fora)
    private static final int[][][] CANTO = {
            {{1, 0, 1}, {0, 0, 1}, {0, 0, 0}, {1, 0, 0}}, {{0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}},
            {{1, 0, 0}, {0, 0, 0}, {0, 1, 0}, {1, 1, 0}}, {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}},
            {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}}, {{1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}}};
    /** Deslocamentos dos vizinhos usados na sombra suave: [face][vértice][lado1, lado2, canto]. */
    private static final int[][][] AO = new int[6][4][3];
    private static final int[] OFF = new int[6];
    private static final float[] FACE = {0.55f, 1f, 0.82f, 0.82f, 0.68f, 0.68f};
    private static final float[] SOMBRA = {0.52f, 0.7f, 0.86f, 1f};

    static {
        for (int d = 0; d < 6; d++) OFF[d] = Dir.Y[d] * B2 + Dir.Z[d] * B + Dir.X[d];
        for (int d = 0; d < 6; d++) for (int v = 0; v < 4; v++) {
            int[] c = CANTO[d][v];
            int sx = c[0] * 2 - 1, sy = c[1] * 2 - 1, sz = c[2] * 2 - 1, a, b;
            if (d < 2) { a = sx; b = sz * B; } else if (d < 4) { a = sx; b = sy * B2; } else { a = sz * B; b = sy * B2; }
            AO[d][v][0] = OFF[d] + a; AO[d][v][1] = OFF[d] + b; AO[d][v][2] = OFF[d] + a + b;
        }
    }

    public static int idx(int x, int y, int z) { return (y + 1) * B2 + (z + 1) * B + x + 1; }
    @Override public int id(int x, int y, int z) { return ids[idx(x, y, z)]; }
    @Override public int meta(int x, int y, int z) { return metas[idx(x, y, z)] & 255; }

    public void limpar() { for (Out o : out) o.n = 0; }

    /** Gera a malha dos 16³ blocos centrais. */
    public void gerar() {
        limpar();
        for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
            int i = idx(0, y, z);
            for (int x = 0; x < 16; x++, i++) {
                int id = ids[i];
                if (id == 0) continue;
                Block b = Blocks.ALL[id];
                if (b.shape == Shapes.CUBO) cubo(b, x, y, z, i, metas[i] & 255);
                else b.shape.malha(this, b, x, y, z, metas[i] & 255);
                if (b.submerso) liquido(Blocks.AGUA, x, y, z, 0);
            }
        }
    }

    /** Prepara a região com um único bloco iluminado no centro (ícones, itens na mão, veículos). */
    public void bloco(Block b, int meta) {
        java.util.Arrays.fill(ids, (short) 0); java.util.Arrays.fill(metas, (byte) 0); java.util.Arrays.fill(luz, (short) 0xF000);
        java.util.Arrays.fill(corGrama, 0x7CBD4B); java.util.Arrays.fill(corFolha, 0x5FAE3B); java.util.Arrays.fill(corAgua, 0x3F76E4);
        ids[idx(0, 0, 0)] = (short) b.id; metas[idx(0, 0, 0)] = (byte) meta;
        limpar();
        b.shape.malha(this, b, 0, 0, 0, meta);
    }

    /** Como bloco(), mas com vizinhos iguais dos dois lados: cercas ganham braços e canos ficam retos. */
    public void vitrine(Block b, int meta, boolean vizinhos) {
        bloco(b, meta); if (!vizinhos) return; limpar(); ids[idx(-1, 0, 0)] = ids[idx(1, 0, 0)] = (short) b.id; metas[idx(-1, 0, 0)] = metas[idx(1, 0, 0)] = (byte) meta; b.shape.malha(this, b, 0, 0, 0, meta);
    }
    /** Desenha outra forma com os ladrilhos deste bloco (peças que se movem). */
    public void forma(Shape s, Block b, int meta) { bloco(b, meta); limpar(); s.malha(this, b, 0, 0, 0, meta); }

    // ------------------------------------------------------------------ cor e luz
    public int tinta(Block b, int x, int z) {
        int t = b.tinta;
        if (t >= 0) return t;
        if (t == Block.T_NADA) return 0xFFFFFF;
        int i = (z & 15) << 4 | (x & 15);
        return t == Block.T_GRAMA ? corGrama[i] : t == Block.T_FOLHA ? corFolha[i] : corAgua[i];
    }

    /** Luz de uma célula espalhada em 4 bytes (0..60 cada, pronta para somar 4 amostras). */
    private static int esp(int l) { return (l >> 8 & 15) | (l & 0xF0) << 4 | (l & 15) << 16 | (l & 0xF000) << 12; }

    /** Luz plana de uma célula (ou a maior dos vizinhos, se o bloco for escuro por dentro). */
    public int luzCelula(int x, int y, int z) {
        int i = idx(x, y, z);
        Block b = Blocks.ALL[ids[i]];
        if (b.opacidade < 15) return esp(luz[i] & 0xFFFF) * 4;
        int r = 0, g = 0, bl = 0, s = 0;
        for (int d = 0; d < 6; d++) { int l = luz[i + OFF[d]] & 0xFFFF; r = Math.max(r, l >> 8 & 15); g = Math.max(g, l >> 4 & 15); bl = Math.max(bl, l & 15); s = Math.max(s, l >> 12); }
        return (r | g << 8 | bl << 16 | s << 24) * 4;
    }

    /** Laje, escada, caminho e terra arada tampam a luz sem encher a célula: quem encosta neles usa a maior luz em volta. */
    private int emVolta(int j, int x, int y, int z, int d) {
        boolean borda = d == 0 ? y == 0 : d == 1 ? y == 15 : d == 2 ? z == 0 : d == 3 ? z == 15 : d == 4 ? x == 0 : x == 15; int r = 0, g = 0, bl = 0, s = 0;
        for (int q = 0; q < 6; q++) { if (q == (d ^ 1) || q == d && borda) continue; int l = luz[j + OFF[q]] & 0xFFFF; r = Math.max(r, l & 0xF00); g = Math.max(g, l & 0xF0); bl = Math.max(bl, l & 15); s = Math.max(s, l & 0xF000); }
        return r | g | bl | s;
    }
    private int canto(int j, int base) { return esp(Blocks.ALL[ids[j]].opacidade >= 15 ? base : luz[j] & 0xFFFF); }

    private boolean esconde(Block b, int vizinho) {
        Block v = Blocks.ALL[vizinho];
        return v.opaco || (v == b && b.camada != Block.OPACO && b.shape == Shapes.CUBO && (folhasRapidas || b.vento != Block.V_FOLHA));
    }

    // ------------------------------------------------------------------ cubo com luz suave
    private final int[] vl = new int[4];
    private final float[] va = new float[4];

    public void cubo(Block b, int x, int y, int z, int i, int meta) {
        int corTopo = tinta(b, x, z), extra = Blocks.franja[b.id];
        boolean aceso = b.emite() && b.luz(meta) != 0; int sorte = b.varia == 0 ? 0 : sorte(x, y, z);
        for (int d = 0; d < 6; d++) {
            int viz = i + OFF[d], cor = extra != 0 && d != 1 ? 0xFFFFFF : corTopo;
            if (esconde(b, ids[viz])) continue;
            int base = Blocks.ALL[ids[viz]].opacidade >= 15 ? emVolta(viz, x, y, z, d) : luz[viz] & 0xFFFF;
            for (int v = 0; v < 4; v++) {
                int[] o = AO[d][v];
                boolean a1 = Blocks.escuro[ids[i + o[0]]], a2 = Blocks.escuro[ids[i + o[1]]], a3 = Blocks.escuro[ids[i + o[2]]];
                int soma = esp(base);
                soma += a1 ? esp(base) : canto(i + o[0], base);
                soma += a2 ? esp(base) : canto(i + o[1], base);
                soma += a3 || (a1 && a2) ? esp(base) : canto(i + o[2], base);
                vl[v] = soma;
                va[v] = aceso ? 1f : SOMBRA[a1 && a2 ? 0 : 3 - (a1 ? 1 : 0) - (a2 ? 1 : 0) - (a3 ? 1 : 0)];
            }
            int gi = b.giro(meta, d); boolean esp = false; if (b.varia != 0) { int q = sorte >> d * 3; esp = (q & 1) != 0; gi += b.varia == 2 ? q >> 1 & 3 : q & 2; }
            face(b.camada, d, x * 16, y * 16, z * 16, x * 16 + 16, y * 16 + 16, z * 16 + 16, esp ? 16 : 0, 0, esp ? 0 : 16, 16, b.face(meta, d), gi, cor, aceso, b.vento == Block.V_FOLHA ? 1 : 0);
        }
        if (extra != 0) for (int d = 2; d < 6; d++) { // franja de grama por cima da terra
            int viz = i + OFF[d];
            if (esconde(b, ids[viz])) continue;
            int l = esp(Blocks.ALL[ids[viz]].opacidade >= 15 ? emVolta(viz, x, y, z, d) : luz[viz] & 0xFFFF) * 4;
            for (int v = 0; v < 4; v++) { vl[v] = l; va[v] = 0.95f; }
            face(Block.RECORTE, d, x * 16, y * 16, z * 16, x * 16 + 16, y * 16 + 16, z * 16 + 16, 0, 0, 16, 16, extra, 0, Blocks.franjaTinta[b.id] ? corGrama[z << 4 | x] : 0xFFFFFF, false, 0);
        }
    }

    /** Número fixo de cada posição, para girar e espelhar texturas naturais. */
    private static int sorte(int x, int y, int z) { int h = x * 73856093 ^ y * 19349663 ^ z * 83492791; h = (h ^ h >>> 13) * 0x5BD1E995; h ^= h >>> 15; h *= 0x27D4EB2D; return h ^ h >>> 13; }

    /** Escreve uma face usando vl/va já preenchidos. Coordenadas em 1/16 de bloco, uv em pixels do ladrilho. */
    private void face(int camada, int d, float x0, float y0, float z0, float x1, float y1, float z1, float u0, float v0, float u1, float v1, int tile, int giro, int cor, boolean aceso, int onda) {
        Out o = out[camada]; o.need(20);
        int tu = (tile % Tiles.SIDE) * 256, tv = (tile / Tiles.SIDE) * 256;
        int ini = va[0] + va[2] < va[1] + va[3] ? 1 : 0; // vira a diagonal para a sombra ficar bonita
        float f = FACE[d];
        for (int k = 0; k < 4; k++) {
            int v = (k + ini) & 3, q = (v + giro) & 3;
            int[] c = CANTO[d][v];
            float px = c[0] == 0 ? x0 : x1, py = c[1] == 0 ? y0 : y1, pz = c[2] == 0 ? z0 : z1;
            float u = q == 0 || q == 3 ? u0 : u1, w = q < 2 ? v1 : v0;
            put(o, px, py, pz, d | onda << 3 | (aceso ? 64 : 0), tu + uv(u), tv + uv(w), aceso ? 0x3C3C3C3C : vl[v], cor, va[v] * f);
        }
    }

    /** Pixels do ladrilho para 1/16 de pixel, com um pequeno recuo que evita vazar o ladrilho vizinho. */
    private static int uv(float p) { return Math.round(p * 16f + (p <= 0 ? 0.6f : p >= 16 ? -0.6f : 0)); }

    private static void put(Out o, float x, float y, float z, int flags, int u, int v, int luz, int cor, float sombra) {
        int[] a = o.a; int n = o.n;
        a[n] = (Math.round(x * 16) & 0xFFFF) | (Math.round(y * 16) & 0xFFFF) << 16;
        a[n + 1] = (Math.round(z * 16) & 0xFFFF) | (flags & 0xFFFF) << 16;
        a[n + 2] = (u & 0xFFFF) | (v & 0xFFFF) << 16;
        a[n + 3] = luz;
        int s = Math.max(0, Math.min(255, (int) (sombra * 255)));
        a[n + 4] = (cor >> 16 & 255) | (cor & 0xFF00) | (cor & 255) << 16 | s << 24;
        o.n = n + 5;
    }

    // ------------------------------------------------------------------ caixas livres
    private int cl;
    private boolean cAceso;

    /** Define a luz usada pelas próximas caixas/planos deste bloco. */
    public void luzDe(Block b, int x, int y, int z, int meta) { cl = luzCelula(x, y, z); cAceso = b.emite() && b.luz(meta) != 0; }

    /**
     * Caixa em pixels (0..16) dentro do bloco, com textura mapeada pela posição.
     * tex tem 6 ladrilhos (por face local); f = orientação (2 = norte, sem girar).
     */
    public void caixa(Block b, int x, int y, int z, int f, float x0, float y0, float z0, float x1, float y1, float z1, int[] tex, int cor, int camada) {
        for (int ld = 0; ld < 6; ld++) if (tex[ld] >= 0) lado(b, x, y, z, f, ld, x0, y0, z0, x1, y1, z1, tex[ld], cor, camada, null);
    }

    public void caixa(Block b, int x, int y, int z, int f, float x0, float y0, float z0, float x1, float y1, float z1, int tile, int cor, int camada) {
        for (int ld = 0; ld < 6; ld++) lado(b, x, y, z, f, ld, x0, y0, z0, x1, y1, z1, tile, cor, camada, null);
    }

    /** Uma face de caixa; uvs (u0,v0,u1,v1) opcionais. */
    public void lado(Block b, int x, int y, int z, int f, int ld, float x0, float y0, float z0, float x1, float y1, float z1, int tile, int cor, int camada, float[] uvs) {
        int d = Shapes.mundo(f, ld);
        float a0, b0, c0, a1, b1, c1; // caixa girada
        switch (f) {
            case 3: a0 = 16 - x1; a1 = 16 - x0; c0 = 16 - z1; c1 = 16 - z0; b0 = y0; b1 = y1; break;
            case 5: a0 = 16 - z1; a1 = 16 - z0; c0 = x0; c1 = x1; b0 = y0; b1 = y1; break;
            case 4: a0 = z0; a1 = z1; c0 = 16 - x1; c1 = 16 - x0; b0 = y0; b1 = y1; break;
            case 1: a0 = x0; a1 = x1; b0 = 16 - z1; b1 = 16 - z0; c0 = y0; c1 = y1; break;
            case 0: a0 = x0; a1 = x1; b0 = z0; b1 = z1; c0 = 16 - y1; c1 = 16 - y0; break;
            default: a0 = x0; a1 = x1; b0 = y0; b1 = y1; c0 = z0; c1 = z1;
        }
        boolean borda = d == 0 ? b0 <= 0 : d == 1 ? b1 >= 16 : d == 2 ? c0 <= 0 : d == 3 ? c1 >= 16 : d == 4 ? a0 <= 0 : a1 >= 16;
        int l = cl;
        if (borda) {
            int viz = idx(x, y, z) + OFF[d];
            if (Blocks.ALL[ids[viz]].opaco) return;
            l = esp(luz[viz] & 0xFFFF) * 4;
            if (Blocks.ALL[ids[viz]].opacidade >= 15) l = cl;
        }
        float u0, v0, u1, v1;
        if (uvs != null) { u0 = uvs[0]; v0 = uvs[1]; u1 = uvs[2]; v1 = uvs[3]; }
        else switch (ld) {
            case 0: u0 = 16 - x1; u1 = 16 - x0; v0 = z0; v1 = z1; break;
            case 1: u0 = x0; u1 = x1; v0 = z0; v1 = z1; break;
            case 2: u0 = 16 - x1; u1 = 16 - x0; v0 = 16 - y1; v1 = 16 - y0; break;
            case 3: u0 = x0; u1 = x1; v0 = 16 - y1; v1 = 16 - y0; break;
            case 4: u0 = z0; u1 = z1; v0 = 16 - y1; v1 = 16 - y0; break;
            default: u0 = 16 - z1; u1 = 16 - z0; v0 = 16 - y1; v1 = 16 - y0;
        }
        for (int v = 0; v < 4; v++) { vl[v] = l; va[v] = 1f; }
        int giro = Shapes.GIRO[f][ld];
        u0 = clampUv(u0); u1 = clampUv(u1); v0 = clampUv(v0); v1 = clampUv(v1);
        face(camada, d, x * 16 + a0, y * 16 + b0, z * 16 + c0, x * 16 + a1, y * 16 + b1, z * 16 + c1, u0, v0, u1, v1, tile, giro, cor, cAceso, 0);
    }

    private static float clampUv(float v) { return v < 0 ? v + 16 : v > 16 ? v - 16 : v; }

    /** Quadrilátero livre (4 cantos x,y,z em pixels; uv em pixels), com opção de dois lados. */
    public void quad(int camada, int x, int y, int z, float[] p, float u0, float v0, float u1, float v1, int tile, int cor, int normal, int onda, boolean dupla) {
        Out o = out[camada]; o.need(40);
        int tu = (tile % Tiles.SIDE) * 256, tv = (tile / Tiles.SIDE) * 256;
        float s = normal > 5 ? 0.95f : FACE[normal];
        int l = cAceso ? 0x3C3C3C3C : cl;
        for (int lado = 0; lado < (dupla ? 2 : 1); lado++) for (int k = 0; k < 4; k++) {
            int v = lado == 0 ? k : 3 - k;
            boolean topo = v >= 2;
            float u = v == 0 || v == 3 ? u0 : u1, w = v < 2 ? v1 : v0;
            put(o, x * 16 + p[v * 3], y * 16 + p[v * 3 + 1], z * 16 + p[v * 3 + 2], normal | (topo || onda != 2 ? onda << 3 : 0) | (cAceso ? 64 : 0), tu + uv(u), tv + uv(w), l, cor, topo || onda != 2 ? s : s * 0.72f);
        }
    }

    private final float[] tmp = new float[12];

    public float[] pontos(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        float[] t = tmp;
        t[0] = ax; t[1] = ay; t[2] = az; t[3] = bx; t[4] = by; t[5] = bz; t[6] = cx; t[7] = cy; t[8] = cz; t[9] = dx; t[10] = dy; t[11] = dz;
        return t;
    }

    /** Duas lâminas cruzadas (flores, capim). */
    public void cruz(int camada, int x, int y, int z, int tile, int cor, float alt, float ox, float oz, float larg) {
        float a = 8 - larg, b = 8 + larg;
        quad(camada, x, y, z, pontos(a + ox, 0, a + oz, b + ox, 0, b + oz, b + ox, alt, b + oz, a + ox, alt, a + oz), 0, 0, 16, 16, tile, cor, 6, 2, true);
        quad(camada, x, y, z, pontos(a + ox, 0, b + oz, b + ox, 0, a + oz, b + ox, alt, a + oz, a + ox, alt, b + oz), 0, 0, 16, 16, tile, cor, 6, 2, true);
    }

    // ------------------------------------------------------------------ líquidos
    private static boolean mesmo(int id, int liq) { return id == liq || (liq == Blocks.AGUA.id && Blocks.ALL[id].submerso); }

    private float alturaCel(int x, int y, int z, int liq) {
        if (x < -1 || z < -1 || x > 16 || z > 16) return -1;
        int id = id(x, y, z);
        if (mesmo(id, liq)) {
            if (y < 16 && mesmo(id(x, y + 1, z), liq)) return 2;
            int m = id == liq ? meta(x, y, z) : 0;
            return m >= 8 || m == 0 ? 14.2f / 16f : (8 - m) / 9f;
        }
        return Blocks.ALL[id].solido ? -1 : 0;
    }

    private float canto(int x, int y, int z, int dx, int dz, int liq) {
        float s = 0, n = 0;
        for (int i = 0; i < 4; i++) {
            float h = alturaCel(x + (i & 1) * dx, y, z + (i >> 1) * dz, liq);
            if (h >= 2) return 16;
            if (h >= 0.8f) { s += h * 10; n += 10; } else if (h >= 0) { s += h; n++; }
        }
        return n == 0 ? 14 : s / n * 16;
    }

    public void liquido(Block b, int x, int y, int z, int meta) {
        int id = b.id, i = idx(x, y, z), cor = tinta(b, x, z);
        luzDe(b, x, y, z, meta);
        boolean cima = mesmo(ids[i + OFF[1]], id);
        float nw = 16, ne = 16, sw = 16, se = 16;
        if (!cima) { nw = canto(x, y, z, -1, -1, id); ne = canto(x, y, z, 1, -1, id); sw = canto(x, y, z, -1, 1, id); se = canto(x, y, z, 1, 1, id); }
        int camada = b.camada;
        if (!cima && !(Blocks.ALL[ids[i + OFF[1]]].opaco && Math.min(Math.min(nw, ne), Math.min(sw, se)) > 15.9f)) {
            float fx = (nw + sw) - (ne + se), fz = (nw + ne) - (sw + se);
            int giro = 0, tile = b.tex[1];
            if (Math.abs(fx) + Math.abs(fz) > 0.6f) { tile = b.tex[2]; giro = Math.abs(fx) > Math.abs(fz) ? (fx > 0 ? 3 : 1) : (fz > 0 ? 2 : 0); }
            else if (b.varia != 0) giro = sorte(x, y, z) & 3;
            int l = esp(luz[i + OFF[1]] & 0xFFFF) * 4; if (Blocks.ALL[ids[i + OFF[1]]].opacidade >= 15) l = cl;
            int guarda = cl; cl = l;
            Out o = out[camada]; o.need(40);
            int tu = (tile % Tiles.SIDE) * 256, tv = (tile / Tiles.SIDE) * 256;
            float[] px = {0, 16, 16, 0}, pz = {16, 16, 0, 0}, py = {sw, se, ne, nw};
            int lz = cAceso ? 0x3C3C3C3C : cl;
            for (int lado = 0; lado < 2; lado++) for (int k = 0; k < 4; k++) {
                int v = lado == 0 ? k : 3 - k, q = (v + giro) & 3;
                put(o, x * 16 + px[v], y * 16 + py[v], z * 16 + pz[v], 1 | (b.vento == Block.V_AGUA ? 3 << 3 : 0) | (cAceso ? 64 : 0), tu + uv(q == 0 || q == 3 ? 0 : 16), tv + uv(q < 2 ? 16 : 0), lz, cor, 1f);
            }
            cl = guarda;
        }
        if (!mesmo(ids[i + OFF[0]], id) && !Blocks.ALL[ids[i + OFF[0]]].opaco) quad(camada, x, y, z, pontos(16, 0, 16, 0, 0, 16, 0, 0, 0, 16, 0, 0), 0, 0, 16, 16, b.tex[0], cor, 0, 0, false);
        for (int d = 2; d < 6; d++) {
            int v = ids[i + OFF[d]];
            if (mesmo(v, id) || Blocks.ALL[v].opaco) continue;
            float hl, hr; float[] p;
            switch (d) {
                case 2: hl = ne; hr = nw; p = pontos(16, 0, 0, 0, 0, 0, 0, hr, 0, 16, hl, 0); break;
                case 3: hl = sw; hr = se; p = pontos(0, 0, 16, 16, 0, 16, 16, hr, 16, 0, hl, 16); break;
                case 4: hl = nw; hr = sw; p = pontos(0, 0, 0, 0, 0, 16, 0, hr, 16, 0, hl, 0); break;
                default: hl = se; hr = ne; p = pontos(16, 0, 16, 16, 0, 0, 16, hr, 0, 16, hl, 16);
            }
            quad(camada, x, y, z, p, 0, 0, 16, 16, b.tex[2], cor, d, 0, true);
        }
    }
}
