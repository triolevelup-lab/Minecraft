package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Dimension;
import com.triolevelup.sementerra.world.Section;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * O mundo visto de longe: altura, cor e luz numa grade larga, calculadas direto da seed, sem criar nenhum chunk.
 * Por onde o jogador já passou, vale o que existe de verdade (inclusive o que ele construiu). Uma thread só usa cada objeto.
 */
public final class Longe {
    /** Células por lado de um ladrilho, células com a moldura de vizinhos e blocos por célula no nível mais fino. */
    public static final int N = 32, M = N + 2, CEL = 4;
    /** Altura de célula vazia. */
    public static final short NADA = Short.MIN_VALUE;

    /** Um ladrilho calculado: uma camada no chão comum, várias nas dimensões de ilhas. Alturas em oitavos de bloco. As copas das árvores ficam à parte do chão. */
    public static final class Folha {
        public final int camadas; public final short[] topo, base; public final int[] cor, lado; public final byte[] luz; public final boolean[] agua;
        public final byte[] copaLuz;
        /** Copa sobre a célula: topo (NADA = sem árvore), base, meia largura (0 = célula inteira) e cores. "piso" é o ponto mais baixo do chão na célula. */
        public final short[] copa, copaBase, piso; public final byte[] meia; public final int[] copaCor, copaLado;
        /** Luz: 0 a 127 = claridade de lampiões; 128 a 255 = o próprio bloco brilha. */
        Folha(int k) { camadas = k; int n = k * M * M; topo = new short[n]; base = new short[n]; cor = new int[n]; lado = new int[n]; luz = new byte[n]; agua = new boolean[n]; copa = new short[n]; copaBase = new short[n]; piso = new short[n]; meia = new byte[n]; copaLuz = new byte[n]; copaCor = new int[n]; copaLado = new int[n]; Arrays.fill(topo, NADA); Arrays.fill(base, NADA); Arrays.fill(copa, NADA); }
        void arvore(int i, int t, int b, int m, int c, int l, int e) { copaLuz[i] = (byte) e; copa[i] = (short) t; copaBase[i] = (short) b; meia[i] = (byte) m; copaCor[i] = c; copaLado[i] = l; }
        void por(int i, int t, int b, int c, int l, int e, boolean a) { topo[i] = piso[i] = (short) t; base[i] = (short) b; cor[i] = c; lado[i] = l; luz[i] = (byte) e; agua[i] = a; }
    }
    /** Resumo de um chunk conhecido ou construído: 4×4 células de 4 blocos; "tem" diz quais valem, "agua" quais são água. */
    private static final class Resumo { final short[] topo = new short[16], base = new short[16], copa = new short[16], copaBase = new short[16], piso = new short[16]; final int[] cor = new int[16], lado = new int[16], copaCor = new int[16], copaLado = new int[16]; final byte[] luz = new byte[16], copaLuz = new byte[16]; int tem, agua; boolean real; Resumo() { Arrays.fill(copa, NADA); }
        boolean igual(Resumo o) { return o != null && tem == o.tem && agua == o.agua && Arrays.equals(topo, o.topo) && Arrays.equals(cor, o.cor) && Arrays.equals(luz, o.luz) && Arrays.equals(copa, o.copa) && Arrays.equals(copaCor, o.copaCor); } }
    /** Medidas de uma árvore típica: colunas cobertas, altura e o bloco que se vê de cima. */
    private static final class Copa { float area, alto; Block folha; }
    /** Vegetação alta de um bioma: fração do chão coberta e que copas aparecem; cor e força das flores. */
    private static final class Mata { float f, kFlor; Copa[] c = {}; float[] ate; int flor; Copa sorteia(int r) { float q = (r & 1023) / 1024f; for (int i = 0; i < c.length; i++) if (q < ate[i]) return c[i]; return c[c.length - 1]; } }

    /** Blocos que são copa e tronco de árvore. */
    private static final boolean[] FOLHA = new boolean[Blocks.ALL.length], TRONCO = new boolean[Blocks.ALL.length]; static { for (Block b : Blocks.ALL) if (b != null) { FOLHA[b.id] = b.vento == Block.V_FOLHA || b.familia.equals("folhas") || b.key.endsWith("_folhas"); TRONCO[b.id] = b.key.endsWith("_tronco"); } }
    /** Construções que não aparecem por cima do chão. */
    private static final Set<String> ESCONDIDAS = new HashSet<String>(Arrays.asList("masmorra", "mina", "geodo", "cripta", "vila_goblin", "laboratorio", "ninho", "santuario", "forja_ana", "fossil", "jardim_oculto", "fortaleza_vazio", "naufragio"));

    private static final Set<String> SO_VILAS = new HashSet<String>() { @Override public boolean contains(Object o) { return !"vila".equals(o); } };

    private final Gerador g; public final int camadas; private final int andares;
    private final int[] cores = new int[Blocks.ALL.length * 2]; private final HashMap<String, Copa> copas = new HashMap<String, Copa>(); private final Mata[] matas = new Mata[256];
    private final LinkedHashMap<Long, Resumo> resumos = new LinkedHashMap<Long, Resumo>(1024, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Resumo> e) { return size() > 24000; } };
    private final Gerador.Col col = new Gerador.Col(), col2 = new Gerador.Col(); private final int[] fx = new int[8], hs = new int[16], hi = new int[16];
    private final int neve, gelo; private final float alfaAgua; private final Block liquido;

    /** Dá para ver longe nesta dimensão? (As que têm teto de rocha, não.) */
    public static boolean serve(Dimension d) { return d.id < Dimension.SEMENTE ? d.id != Dimension.ABISMO : d.relevo != 5; }

    public Longe(Dimension d, long seed) {
        g = new Gerador(d, seed); g.guardados = 24; andares = g.ilhas ? g.tipo == 6 ? 4 : 3 : 1; camadas = g.ilhas ? andares + 1 : 1;
        neve = Atlas.media(Blocks.NEVE_CAMADA.tex[1]); gelo = Atlas.media(Blocks.GELO.tex[1]); liquido = Blocks.ALL[g.liq]; long s = 0; int[] px = Atlas.pixels(Blocks.AGUA.tex[1]); for (int q : px) s += q >>> 24; alfaAgua = s / (255f * px.length);
    }

    // ------------------------------------------------------------------ cores
    /** Brilho próprio de um bloco, no formato das folhas de horizonte (0 = nenhum). */
    private static int brilho(Block b) { int l = Math.max(b.lr, Math.max(b.lg, b.lb)); return l < 3 ? 0 : 128 + l * 8; }
    /** Cor média de uma face, já tingida pelo bioma. */
    private int cor(Block b, boolean cima, Biome bi) { int i = b.id * 2 + (cima ? 1 : 0), c = cores[i]; if (c == 0) cores[i] = c = 1 << 24 | Atlas.media(b.tex[cima ? 1 : 2]); c &= 0xFFFFFF; int t = b.tinta; if (t == Block.T_NADA) return c; return vezes(c, t >= 0 ? t : t == Block.T_GRAMA ? bi.grama : t == Block.T_FOLHA ? bi.folha : bi.agua); }
    private static int vezes(int a, int b) { return (a >> 16 & 255) * (b >> 16 & 255) / 255 << 16 | (a >> 8 & 255) * (b >> 8 & 255) / 255 << 8 | (a & 255) * (b & 255) / 255; }
    /** De lado, um barranco mistura a cor de cima com a terra que aparece nos degraus. */
    private int barranco(Block b, Biome bi, int topo) { Block m = b == bi.topo || b == Blocks.GRAMA || b == Blocks.PODZOL ? bi.meio == Blocks.GRAMA ? Blocks.TERRA : bi.meio : b; return Mth.mix(topo, cor(m, false, bi), 0.45f); }
    /** Água vista de cima: o fundo some com a profundidade. */
    private int agua(Biome bi, int fundo, int prof) { float l = Math.max(0, 15 - Math.max(1, Blocks.AGUA.opacidade) * Math.min(prof, 14)) / 15f; l = l / (3 - 2 * l); return Mth.mix(Mth.shade(fundo, 0.1f + 0.9f * l), vezes(Atlas.media(Blocks.AGUA.tex[1]), bi.agua), alfaAgua); }

    // ------------------------------------------------------------------ árvores
    /** Planta a árvore num vaso imaginário e mede a copa. */
    private Copa copa(String m) {
        Copa c = copas.get(m); if (c != null) return c; copas.put(m, c = new Copa()); final int S = 48, H = 80, C = 8; final short[] v = new short[S * S * H];
        Obra o = new Obra() {
            private int i(int x, int y, int z) { return x < 0 || z < 0 || y < C || x >= S || z >= S || y >= H ? -1 : (y * S + z) * S + x; }
            @Override public int id(int x, int y, int z) { int i = i(x, y, z); return i < 0 ? y < C ? y == C - 1 ? Blocks.GRAMA.id : Blocks.TERRA.id : 0 : v[i]; }
            @Override public int meta(int x, int y, int z) { return 0; }
            @Override public void set(int x, int y, int z, int id, int meta) { int i = i(x, y, z); if (i >= 0) v[i] = (short) id; }
        };
        int cols = 0, soma = 0; int[] vezes = new int[Blocks.ALL.length], alturas = new int[H]; for (int k = 0; k < 4; k++) { Arrays.fill(v, (short) 0); Arvores.gerar(o, S / 2, C, S / 2, m, new Rng(m.hashCode(), k)); for (int i = 0; i < S * S; i++) for (int y = H - 1; y >= C; y--) { int id = v[y * S * S + i]; if (id == 0 || !Blocks.ALL[id].solido) continue; cols++; alturas[y - C]++; vezes[id]++; break; } }
        c.area = cols / 4f; for (int y = 0; y < H; y++) { soma += alturas[y]; if (soma >= cols * 0.8f) { c.alto = y + 1; break; } } int mel = Blocks.TERRA.id; for (int i = 1; i < vezes.length; i++) if (vezes[i] > vezes[mel]) mel = i; c.folha = Blocks.ALL[mel]; return c;
    }
    private Mata mata(Biome bi) {
        Mata m = matas[bi.id]; if (m != null) return m; matas[bi.id] = m = new Mata(); int n = bi.arvores.length / 2; boolean bambu = Arrays.asList(bi.extras).contains("bambu"); float total = 0, pesos = 0; m.c = new Copa[n + (bambu ? 1 : 0)]; m.ate = new float[m.c.length];
        for (int i = 0; i < n; i++) { float p = Float.parseFloat(bi.arvores[i * 2 + 1]); m.c[i] = copa(bi.arvores[i * 2]); pesos += p; total += m.ate[i] = p * m.c[i].area; } float cobre = pesos == 0 ? 0 : Math.min(16, bi.densArvores) * 0.92f * total / pesos;
        if (bambu) { Copa b = new Copa(); b.area = 1; b.alto = 11; b.folha = Blocks.get("bambu"); m.c[n] = b; m.ate[n] = total == 0 ? 1 : total * 90 / Math.max(1, cobre); total += m.ate[n]; cobre += 90; }
        if (total > 0) { float s = 0; for (int i = 0; i < m.c.length; i++) m.ate[i] = (s += m.ate[i] / total); m.f = 1 - (float) Math.exp(-cobre / 256); }
        if (bi.flores.length > 0 && bi.densFlores > 0) { long r = 0, v = 0, a = 0; int moita = 0; for (String k : bi.flores) { Block b = Blocks.get(k); int c = cor(b, true, bi); r += c >> 16 & 255; v += c >> 8 & 255; a += c & 255; moita += k.startsWith("petalas") || k.equals("lavanda") ? 7 : 4; } int q = bi.flores.length; m.flor = (int) (r / q) << 16 | (int) (v / q) << 8 | (int) (a / q); m.kFlor = 0.62f * (1 - (float) Math.exp(-bi.densFlores * moita / q / 256f)); } return m;
    }

    // ------------------------------------------------------------------ células
    private static boolean ocupado(List<Estruturas.Plano> l, int x, int z) { for (int i = 0; i < l.size(); i++) { Estruturas.Plano p = l.get(i); if (Mth.sq(x - p.x) + Mth.sq(z - p.z) < Mth.sq(p.raio + 3)) return true; } return false; }
    /** y do bloco mais alto do terreno. */
    private float alto(Gerador.Col c, int X, int Z) { return c.amp > 0.4f ? c.alt + g.d3.fbm(X / 34.0, c.alt / 26, Z / 34.0, 2) * c.amp * 1.6f : c.alt; }
    private boolean frio(Biome bi, int y, int X, int Z) { return (g.tipo == 0 || g.tipo >= 10) && (bi.chuva == Biome.NEVE || g.tipo == 0 && y > 132 + g.nDet.get(X / 16.0, Z / 16.0) * 9); }

    private void chao(int x, int z, int p, Folha f, int i, List<Estruturas.Plano> pl) {
        Gerador.Col c = col; int X = x + p / 2, Z = z + p / 2; g.crua(X, Z, c); if (!pl.isEmpty()) g.est.acomodar(pl, X, Z, c); float h = alto(c, X, Z);
        if (p > 8) { for (int k = 0; k < 4; k++) { int X2 = x + (k & 1) * p / 2 + p / 4, Z2 = z + (k >> 1) * p / 2 + p / 4; g.crua(X2, Z2, col2); if (!pl.isEmpty()) g.est.acomodar(pl, X2, Z2, col2); h += alto(col2, X2, Z2); } h /= 5; }
        int y = Mth.floor(h); Biome bi = g.biomaDe(c.bioma);
        if (y < g.mar - 1) {
            if (liquido != Blocks.AGUA) { int q = cor(liquido, true, bi); f.por(i, g.mar * 8 - 1, NADA, q, q, brilho(liquido), false); return; }
            if (frio(bi, g.mar, X, Z) && (bi.id != Biome.OCEANO_GELADO || g.nDet.get(X / 14.0, Z / 14.0) > -0.25f)) { f.por(i, g.mar * 8, NADA, gelo, gelo, 0, false); return; }
            int q = agua(bi, cor(Blocks.ALL[g.superficieDe(bi, c, 0, y, true, X, Z, g.rocha)], true, bi), Math.min(11, g.mar - 1 - y)); f.por(i, g.mar * 8 - 1, NADA, q, q, 0, true); return;
        }
        Block b = Blocks.ALL[g.superficieDe(bi, c, 0, y, false, X, Z, g.rocha)]; planta(f, i, bi, b, X, Z, p, y + 1, NADA, !ocupado(pl, X, Z));
    }
    /** Escreve um pedaço de chão seco com a vegetação que houver por cima. */
    private void planta(Folha f, int i, Biome bi, Block b, int X, int Z, int p, int y, int base, boolean livre) {
        int t = cor(b, true, bi), l = barranco(b, bi, t); Mata m = mata(bi); boolean fr = frio(bi, y, X, Z), verde = b == bi.topo || b == Blocks.GRAMA || b == Blocks.PODZOL; if (verde && m.kFlor > 0) t = Mth.mix(t, m.flor, m.kFlor); if (fr) { t = neve; l = Mth.mix(l, neve, 0.4f); }
        float h = y; int s = (int) (Rng.hash(g.seed, X, Z) >>> 24) & 0x7FFFFFFF;
        if (livre && m.f > 0 && Decor.terroso(b, bi) && !(g.tipo == 0 && b.key.startsWith("areia") && bi.id != Biome.PRAIA)) {
            float r = (s & 4095) / 4096f; Copa q = m.sorteia(s >> 12); boolean densa = m.f >= 0.42f; int a = Mth.shade(cor(q.folha, true, bi), 0.94f), a2 = fr ? Mth.mix(a, neve, 0.95f) : a;
            if (p > 8) { h += q.alto * m.f * (0.75f + 0.5f * r); t = Mth.mix(t, a2, m.f); l = Mth.mix(l, a, m.f); }
            else if (r < (densa ? m.f : Math.min(1, m.f * p * p / Math.max(4, q.area)))) { float v = q.alto * (0.86f + (s >> 22 & 7) * 0.035f), tronco = Math.min(v * 0.45f, 7); int me = densa ? 0 : Mth.clamp((int) (Mth.sqrt(q.area) * (3.6f + (s >> 25 & 3) * 0.3f)), 8, 100); f.arvore(i, Math.round((y + v) * 8), Math.round((y + tronco) * 8), me, a2, fr ? Mth.mix(a, neve, 0.25f) : a, brilho(q.folha)); }
        }
        f.por(i, Math.round(h * 8), base, t, l, Math.max(brilho(b), p > 8 && livre && m.f > 0.3f ? brilho(m.c[0].folha) : 0), false);
    }
    /** Dimensões de ilhas: cada andar vira uma camada com fundo. */
    private void ares(int x, int z, int p, Folha f, int i) {
        int X = x + p / 2, Z = z + p / 2; g.crua(X, Z, col); Biome bi = g.biomaDe(col.bioma); g.ilha(X, Z, fx); for (int k = 0; k < 3; k++) { if (fx[k * 2 + 1] < fx[k * 2]) continue; int j = k * M * M + i; planta(f, j, bi, bi.topo, X, Z, p, fx[k * 2 + 1] + 1, fx[k * 2] * 8, k == 0); f.lado[j] = Mth.mix(f.lado[j], cor(Blocks.ALL[g.rocha], false, bi), 0.55f); }
        if (andares > 3 && fx[7] >= fx[6]) { int q = cor(Blocks.get("nuvem"), true, bi); f.por(3 * M * M + i, fx[7] * 8 + 8, fx[6] * 8, q, q, 0, false); }
    }

    /** Troca o calculado pelo que se conhece de verdade ou pelo que foi construído ali. */
    private void conhecido(int x, int z, int p, Folha f, int i) {
        if (g.ilhas) i += andares * M * M; int n = p / CEL, q = 0;
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) { int X = x + b * CEL, Z = z + a * CEL, j = (Z >> 2 & 3) << 2 | X >> 2 & 3; Resumo s = resumos.get(Mth.chunkKey(X >> 4, Z >> 4)); if (s == null || (s.tem >> j & 1) == 0) continue; if (n == 1) { f.por(i, s.topo[j], s.base[j], s.cor[j], s.lado[j], s.luz[j], (s.agua >> j & 1) != 0); f.piso[i] = s.piso[j]; if (s.copa[j] != NADA) f.arvore(i, s.copa[j], s.copaBase[j], 0, s.copaCor[j], s.copaLado[j], s.copaLuz[j]); else f.copa[i] = NADA; return; } hs[q] = s.topo[j] << 12 | a << 4 | b; q++; if (q == 16) break; }
        if (q == 0) return; int tot = n * n; if (q < tot * 0.6f && q < 2) return; Arrays.sort(hs, 0, q); int k = hs[Math.min(q - 1, (int) (q * 0.7f))] >> 12; if (q < tot * 0.6f && f.topo[i] != NADA && k < f.topo[i] + 40) return;
        long r = 0, v = 0, a2 = 0, r2 = 0, v2 = 0, a3 = 0; int m = 0, luz = 0, ag = 0, base = Short.MAX_VALUE; f.copa[i] = NADA; int ct = 0, cb = 0, nc = 0, cc = 0, cl = 0, le = 0; for (int e = 0; e < q; e++) { int a = hs[e] >> 4 & 15, b = hs[e] & 15, X = x + b * CEL, Z = z + a * CEL, j = (Z >> 2 & 3) << 2 | X >> 2 & 3; Resumo s = resumos.get(Mth.chunkKey(X >> 4, Z >> 4)); if (s.copa[j] == NADA) continue; ct += s.copa[j]; cb += s.copaBase[j]; cc = nc == 0 ? s.copaCor[j] : Mth.mix(cc, s.copaCor[j], 1f / (nc + 1)); cl = nc == 0 ? s.copaLado[j] : Mth.mix(cl, s.copaLado[j], 1f / (nc + 1)); le = Math.max(le, s.copaLuz[j] & 255); nc++; } if (nc * 5 >= q * 2) f.arvore(i, ct / nc, cb / nc, 0, cc, cl, le); for (int e = 0; e < q; e++) { int a = hs[e] >> 4 & 15, b = hs[e] & 15, X = x + b * CEL, Z = z + a * CEL, j = (Z >> 2 & 3) << 2 | X >> 2 & 3; if (Math.abs((hs[e] >> 12) - k) > 32) continue; Resumo s = resumos.get(Mth.chunkKey(X >> 4, Z >> 4)); int c = s.cor[j], l = s.lado[j]; r += c >> 16 & 255; v += c >> 8 & 255; a2 += c & 255; r2 += l >> 16 & 255; v2 += l >> 8 & 255; a3 += l & 255; luz = Math.max(luz, s.luz[j] & 255); if ((s.agua >> j & 1) != 0) ag++; base = Math.min(base, s.base[j]); m++; }
        f.por(i, k, base, (int) (r / m) << 16 | (int) (v / m) << 8 | (int) (a2 / m), (int) (r2 / m) << 16 | (int) (v2 / m) << 8 | (int) (a3 / m), luz, ag * 2 > m);
    }

    /** Calcula um ladrilho. Nível 0 = células de 4 blocos; cada nível dobra o tamanho. */
    public Folha folha(int nivel, int tx, int tz) {
        int p = CEL << nivel, L = N * p, x0 = tx * L, z0 = tz * L; Folha f = new Folha(camadas); List<Estruturas.Plano> pl = g.ilhas ? new java.util.ArrayList<Estruturas.Plano>() : g.est.planosNaArea(x0 - p >> 4, z0 - p >> 4, x0 + L + p >> 4, z0 + L + p >> 4);
        for (int j = 0; j < M; j++) for (int i = 0; i < M; i++) { int x = x0 + (i - 1) * p, z = z0 + (j - 1) * p, q = j * M + i; if (g.ilhas) ares(x, z, p, f, q); else chao(x, z, p, f, q, pl); if (!resumos.isEmpty()) conhecido(x, z, p, f, q); } return f;
    }

    // ------------------------------------------------------------------ construções
    /** Chunk imaginário onde uma construção é erguida só para saber sua silhueta e cores. */
    private static final class Rasc { final short[] topo = new short[256], base = new short[256], cTopo = new short[256], cBase = new short[256]; final int[] id = new int[256], cId = new int[256], soma = new int[256 * 4], luz = new int[16]; final boolean[] mexeu = new boolean[256]; Biome bi; }
    private final class Rascunho extends Obra {
        final HashMap<Long, Rasc> m = new HashMap<Long, Rasc>(); final List<Estruturas.Plano> pl; Rasc ult; int ux = Integer.MIN_VALUE, uz; Rascunho(List<Estruturas.Plano> pl) { this.pl = pl; }
        Rasc em(int x, int z) { int cx = x >> 4, cz = z >> 4; if (cx == ux && cz == uz) return ult; long k = Mth.chunkKey(cx, cz); Rasc r = m.get(k); if (r == null) m.put(k, r = novo(cx, cz)); ux = cx; uz = cz; return ult = r; }
        private Rasc novo(int cx, int cz) {
            Rasc r = new Rasc(); int bx = cx << 4, bz = cz << 4; float[] h = new float[25]; Gerador.Col c = new Gerador.Col(); for (int i = 0; i < 25; i++) { int X = bx + i % 5 * 4, Z = bz + i / 5 * 4; g.crua(X, Z, c); if (g.ilhas) { int[] q = new int[8]; g.ilha(X, Z, q); h[i] = Math.max(-1, Math.max(q[1], Math.max(q[3], q[5]))); } else { if (!pl.isEmpty()) g.est.acomodar(pl, X, Z, c); h[i] = c.alt; } if (i == 12) r.bi = g.biomaDe(c.bioma); }
            for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) { int i = (z >> 2) * 5 + (x >> 2); float u = (x & 3) / 4f, v = (z & 3) / 4f; r.topo[z << 4 | x] = (short) (Mth.floor(Mth.lerp(Mth.lerp(h[i], h[i + 1], u), Mth.lerp(h[i + 5], h[i + 6], u), v)) + 1); r.base[z << 4 | x] = Short.MAX_VALUE; } return r;
        }
        @Override public int id(int x, int y, int z) { Rasc r = em(x, z); int i = (z & 15) << 4 | x & 15; return y < r.topo[i] ? g.rocha : y < g.mar ? g.liq : 0; }
        @Override public int meta(int x, int y, int z) { return 0; }
        @Override public void set(int x, int y, int z, int id, int meta) {
            Rasc r = em(x, z); int i = (z & 15) << 4 | x & 15; Block b = Blocks.ALL[id]; if (id == 0) { if (y == r.topo[i] - 1) { r.topo[i]--; r.id[i] = 0; r.mexeu[i] = true; } return; } if (b.lr > 6 || b.lg > 6 || b.lb > 6) if (y >= r.topo[i] - 3) { int q = (z >> 2 & 3) << 2 | x >> 2 & 3; r.luz[q] = Math.max(r.luz[q], Math.max(b.lr, Math.max(b.lg, b.lb)) * 7); } if (!b.solido && !b.liquido || b.planta || b.tex == null) return;
            if (FOLHA[id]) { if (y < r.topo[i]) return; if (r.cTopo[i] == 0 || y < r.cBase[i]) r.cBase[i] = (short) y; if (y + 1 > r.cTopo[i]) { r.cTopo[i] = (short) (y + 1); r.cId[i] = id; } return; }
            if (y >= r.topo[i] - 1) { r.topo[i] = (short) (y + 1); r.id[i] = id; r.mexeu[i] = true; } if (y < r.base[i]) r.base[i] = (short) y; int c = cor(b, false, r.bi); r.soma[i * 4] += c >> 16 & 255; r.soma[i * 4 + 1] += c >> 8 & 255; r.soma[i * 4 + 2] += c & 255; r.soma[i * 4 + 3]++;
        }
    }
    /** Ergue de mentira as construções com centro num quadrado de 16×16 chunks. Devolve o retângulo de blocos que mudou, ou null. */
    public int[] obras(int qx, int qz) {
        int[] o = null; for (Estruturas.Alvo a : g.est.alvos(qx * 16, qz * 16, qx * 16 + 15, qz * 16 + 15, ESCONDIDAS)) {
            Estrutura e = g.est.montar(a); if (e == null || e.antes) continue; int r = (a.tipo.raio >> 4) + 2, cx = a.p.x >> 4, cz = a.p.z >> 4; Rascunho s = new Rascunho(g.ilhas ? new java.util.ArrayList<Estruturas.Plano>() : g.est.planosNaArea(cx - r, cz - r, cx + r, cz + r));
            for (Estrutura.Peca p : e.pecas) { if (p.y1 < a.p.y - 6 && !g.ilhas) continue; p.fazer(s, new Rng(p.semente)); }
            for (Map.Entry<Long, Rasc> q : s.m.entrySet()) { int x = Mth.keyCx(q.getKey()), z = Mth.keyCz(q.getKey()); if (!resumir(q.getKey(), q.getValue())) continue; x <<= 4; z <<= 4; if (o == null) o = new int[]{x, z, x + 16, z + 16}; else { o[0] = Math.min(o[0], x); o[1] = Math.min(o[1], z); o[2] = Math.max(o[2], x + 16); o[3] = Math.max(o[3], z + 16); } }
        } return o;
    }
    // ------------------------------------------------------------------ mapa da semente
    /** Uma vila no mapa; o nome só se sabe depois de montar a planta dela. */
    public static final class Vila { public int x, z; public volatile String nome; private Estruturas.Alvo alvo; }
    /** Vilas com centro num retângulo de blocos; as que já estavam na lista antiga são aproveitadas. */
    public List<Vila> vilas(int x0, int z0, int x1, int z1, List<Vila> antes) {
        List<Vila> o = new java.util.ArrayList<Vila>(); for (Estruturas.Alvo a : g.est.alvos(x0 >> 4, z0 >> 4, x1 >> 4, z1 >> 4, SO_VILAS)) { Vila v = null; for (Vila q : antes) if (q.x == a.p.x && q.z == a.p.z) v = q; if (v == null) { v = new Vila(); v.x = a.p.x; v.z = a.p.z; v.alvo = a; } o.add(v); } return o;
    }
    public String nome(Vila v) { Estrutura e = g.est.montar(v.alvo); return e == null || e.nome.isEmpty() ? "Vila" : e.nome; }
    public String bioma(int x, int z) { g.crua(x, z, col); return g.biomaDe(col.bioma).nome; }
    public int[] nascer() { return g.nascimento(); }

    private boolean resumir(long k, Rasc q) {
        Resumo v = resumos.get(k); if (v != null && v.real) return false; Resumo s = v == null ? new Resumo() : v; boolean mudou = false;
        for (int j = 0; j < 16; j++) {
            int x0 = (j & 3) * 4, z0 = (j >> 2) * 4, toc = 0, n = 0, fo = 0, ct = 0, cb = 0, cc = 0, cl = 0; for (int a = 0; a < 16; a++) { int i = z0 + (a >> 2) << 4 | x0 + (a & 3); hs[n++] = Math.max(q.topo[i], g.mar); if (q.mexeu[i]) toc++; if (q.cTopo[i] > 0) { Block b = Blocks.ALL[q.cId[i]]; ct += q.cTopo[i]; cb += q.cBase[i]; cc = fo == 0 ? cor(b, true, q.bi) : Mth.mix(cc, cor(b, true, q.bi), 1f / (fo + 1)); cl = Math.max(cl, brilho(b)); fo++; } }
            if (fo >= 7) { s.copa[j] = (short) (ct * 8 / fo); s.copaBase[j] = (short) (cb * 8 / fo); s.copaCor[j] = Mth.shade(cc, 0.94f); s.copaLado[j] = Mth.shade(cc, 0.9f); s.copaLuz[j] = (byte) cl; mudou = true; if (toc < 4 && (s.tem >> j & 1) == 0) toc = 4; } if (toc < 4) continue; Arrays.sort(hs, 0, 16); int h = hs[g.ilhas ? 13 : 11], m = 0, base = Short.MAX_VALUE; if ((s.tem >> j & 1) != 0 && s.topo[j] >= h * 8) continue;
            int r = 0, vd = 0, az = 0, r2 = 0, v2 = 0, a2 = 0, m2 = 0; for (int a = 0; a < 16; a++) { int i = z0 + (a >> 2) << 4 | x0 + (a & 3); if (q.soma[i * 4 + 3] > 0) { int d = q.soma[i * 4 + 3]; r2 += q.soma[i * 4] / d; v2 += q.soma[i * 4 + 1] / d; a2 += q.soma[i * 4 + 2] / d; m2++; } base = Math.min(base, q.base[i]); if (!q.mexeu[i] && fo < 7 || q.topo[i] < h - 1) continue; int c = cor(q.id[i] == 0 ? q.bi.topo : Blocks.ALL[q.id[i]], true, q.bi); r += c >> 16 & 255; vd += c >> 8 & 255; az += c & 255; m++; }
            if (m == 0) continue; mudou = true; s.tem |= 1 << j; s.topo[j] = (short) (h * 8); s.piso[j] = (short) (hs[0] * 8); s.base[j] = g.ilhas ? (short) (Math.min(base, h - 1) * 8) : NADA; s.cor[j] = r / m << 16 | vd / m << 8 | az / m; s.lado[j] = m2 == 0 ? s.cor[j] : r2 / m2 << 16 | v2 / m2 << 8 | a2 / m2; int e = q.luz[j]; for (int d = 0; d < 4; d++) { int a = (j & 3) + (d == 0 ? 1 : d == 1 ? -1 : 0), b = (j >> 2) + (d == 2 ? 1 : d == 3 ? -1 : 0); if (a >= 0 && b >= 0 && a < 4 && b < 4) e = Math.max(e, q.luz[b << 2 | a] / 2); } s.luz[j] = (byte) e;
        } if (mudou) resumos.put(k, s); return mudou;
    }

    // ------------------------------------------------------------------ o que o jogador já viu
    /** Guarda a silhueta de um chunk de verdade. Devolve se ela é diferente da que já se tinha. */
    public boolean guardar(Chunk c) {
        if (g.ilhas) return false; long k = Mth.chunkKey(c.cx, c.cz); Resumo s = new Resumo(); s.real = true; s.tem = 0xFFFF; int[] ct = new int[16], cb = new int[16], cc = new int[16];
        for (int j = 0; j < 16; j++) {
            int x0 = (j & 3) * 4, z0 = (j >> 2) * 4, luz = 0, folhas = 0, le = 0, st = 0, sb = 0, sc = 0, sl = 0;
            for (int a = 0; a < 16; a++) {
                int x = x0 + (a & 3), z = z0 + (a >> 2), y = Math.min(255, (int) c.topo[z << 4 | x]); ct[a] = 0; while (y > 0) { Block b = Blocks.ALL[c.id(x, y, z)]; if (b.id != 0 && (b.solido || b.liquido) && !b.planta || b == Blocks.NEVE_CAMADA) break; y--; } int yl = y;
                Block b = Blocks.ALL[c.id(x, y, z)], sob = b == Blocks.NEVE_CAMADA && y > 0 ? Blocks.ALL[c.id(x, y - 1, z)] : b;
                if (FOLHA[sob.id]) { Biome bi = g.biomaDe(c.bioma[z << 4 | x] & 255); int cor = cor(sob, true, bi); le = Math.max(le, brilho(sob)); ct[a] = y + 1; cc[a] = b == sob ? cor : neve; cb[a] = y; while (y > 0) { b = Blocks.ALL[c.id(x, y, z)]; if (FOLHA[b.id]) cb[a] = y; else if (b.id != 0 && (b.solido || b.liquido) && !b.planta && !TRONCO[b.id]) break; y--; } st += ct[a]; sb += cb[a]; sc = folhas == 0 ? cc[a] : Mth.mix(sc, cc[a], 1f / (folhas + 1)); sl = folhas == 0 ? cor : Mth.mix(sl, cor, 1f / (folhas + 1)); folhas++; }
                hs[a] = y << 8 | a; Section t = yl < 255 ? c.sec[yl + 1 >> 4] : null; if (t != null) { int l = t.luz[(yl + 1 & 15) << 8 | z << 4 | x]; luz += Math.max(l >> 8 & 15, Math.max(l >> 4 & 15, l & 15)); }
            }
            if (folhas >= 7) { s.copa[j] = (short) (st * 8 / folhas); s.copaBase[j] = (short) (sb * 8 / folhas); s.copaCor[j] = Mth.shade(sc, 0.94f); s.copaLado[j] = Mth.shade(sl, 0.92f); s.copaLuz[j] = (byte) le; }
            Arrays.sort(hs, 0, 16); int h = hs[folhas >= 7 ? 8 : 11] >> 8, r = 0, v = 0, a = 0, m = 0, r2 = 0, v2 = 0, a2 = 0, m2 = 0, ag = 0; boolean fino = false;
            for (int e = 0; e < 16; e++) { int y = hs[e] >> 8, x = x0 + (hs[e] & 3), z = z0 + (hs[e] >> 2 & 3); if (Math.abs(y - h) > 2) continue; Biome bi = g.biomaDe(c.bioma[z << 4 | x] & 255); Block b = Blocks.ALL[c.id(x, y, z)]; int q; if (b == Blocks.AGUA) { int f = y; while (f > 0 && Blocks.ALL[c.id(x, f, z)].liquido) f--; q = agua(bi, cor(Blocks.ALL[c.id(x, f, z)], true, bi), y - f); ag++; } else q = cor(b, true, bi); if (b == Blocks.NEVE_CAMADA && y == h) fino = true; r += q >> 16 & 255; v += q >> 8 & 255; a += q & 255; m++; for (int d = 1; d <= 4; d++) { Block o = Blocks.ALL[c.id(x, y - d, z)]; if (o.id == 0 || o.tex == null) continue; q = o == Blocks.GRAMA ? Mth.mix(cor(o, true, bi), cor(Blocks.TERRA, false, bi), 0.5f) : cor(o, false, bi); r2 += q >> 16 & 255; v2 += q >> 8 & 255; a2 += q & 255; m2++; } }
            s.cor[j] = r / m << 16 | v / m << 8 | a / m; s.lado[j] = m2 == 0 ? s.cor[j] : Mth.mix(r2 / m2 << 16 | v2 / m2 << 8 | a2 / m2, s.cor[j], 0.3f); boolean agua = ag * 2 > m; if (agua) s.agua |= 1 << j; s.topo[j] = (short) (h * 8 + (fino ? 1 : agua ? 7 : 8)); s.base[j] = NADA; s.piso[j] = (short) ((hs[0] >> 8) * 8); int e2 = brilho(Blocks.ALL[c.id(x0 + 2, h, z0 + 2)]); s.luz[j] = (byte) (e2 > 0 ? e2 : Math.min(127, luz * 8 / 16));
        }
        Resumo v = resumos.get(k); if (s.igual(v)) return false; resumos.put(k, s); return true;
    }
}
