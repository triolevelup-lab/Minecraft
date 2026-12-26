package com.triolevelup.sementerra.render;

import com.badlogic.gdx.utils.IntMap;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.ui.Fonte;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;

/** Itens em 3D: desenhos de 16×16 ganham espessura; blocos usam a malha de verdade. */
public final class Itens3D {
    public static final class Malha { public int q; public float[] v = new float[64 * 20]; public int[] cor = new int[64]; public byte[] n = new byte[64]; public boolean[] luz = new boolean[64], vidro = new boolean[64]; public boolean bloco, temVidro; void mais() { if (q == cor.length) { v = java.util.Arrays.copyOf(v, v.length * 2); cor = java.util.Arrays.copyOf(cor, q * 2); n = java.util.Arrays.copyOf(n, q * 2); luz = java.util.Arrays.copyOf(luz, q * 2); vidro = java.util.Arrays.copyOf(vidro, q * 2); } } }
    private final IntMap<Malha> sprites = new IntMap<Malha>(), blocos = new IntMap<Malha>(); private final Mesher mesher = new Mesher();

    public Malha de(ItemStack s) { int i = s.item.icone(s); return i >= 0 ? sprite(i) : bloco(s.item.bloco, 0, true); }
    public static boolean chato(ItemStack s) { return s.item.icone(s) >= 0 || s.item.bloco != null && plano(s.item.bloco); }
    public void esquecer(int tile) { sprites.remove(tile); }

    public Malha sprite(int tile) {
        Malha m = sprites.get(tile); if (m != null) return m; m = new Malha(); int[] p = Atlas.pixels(tile); float e = 1 / 32f; float U = tile % Tiles.SIDE / 64f, V = tile / Tiles.SIDE / 64f, k = 1 / 1024f;
        quad(m, 2, 0.5f, -0.5f, -e, -0.5f, -0.5f, -e, -0.5f, 0.5f, -e, 0.5f, 0.5f, -e, U + 16 * k, V + 16 * k, U, V + 16 * k, U, V, U + 16 * k, V); quad(m, 3, -0.5f, -0.5f, e, 0.5f, -0.5f, e, 0.5f, 0.5f, e, -0.5f, 0.5f, e, U, V + 16 * k, U + 16 * k, V + 16 * k, U + 16 * k, V, U, V);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            if (!ch(p, x, y)) continue; float x0 = x / 16f - 0.5f, x1 = x0 + 1 / 16f, y1 = 0.5f - y / 16f, y0 = y1 - 1 / 16f, u = U + (x + 0.5f) * k, w = V + (y + 0.5f) * k;
            if (!ch(p, x, y - 1) && !(ch(p, x - 1, y) && !ch(p, x - 1, y - 1))) { int f = x; while (f < 15 && ch(p, f + 1, y) && !ch(p, f + 1, y - 1)) f++; float xx = (f + 1) / 16f - 0.5f, uu = U + (f + 1) * k, u0 = U + x * k; quad(m, 1, x0, y1, e, xx, y1, e, xx, y1, -e, x0, y1, -e, u0, w, uu, w, uu, w, u0, w); }
            if (!ch(p, x, y + 1) && !(ch(p, x - 1, y) && !ch(p, x - 1, y + 1))) { int f = x; while (f < 15 && ch(p, f + 1, y) && !ch(p, f + 1, y + 1)) f++; float xx = (f + 1) / 16f - 0.5f, uu = U + (f + 1) * k, u0 = U + x * k; quad(m, 0, xx, y0, e, x0, y0, e, x0, y0, -e, xx, y0, -e, uu, w, u0, w, u0, w, uu, w); }
            if (!ch(p, x - 1, y) && !(ch(p, x, y - 1) && !ch(p, x - 1, y - 1))) { int f = y; while (f < 15 && ch(p, x, f + 1) && !ch(p, x - 1, f + 1)) f++; float yy = 0.5f - (f + 1) / 16f, vv = V + (f + 1) * k, v0 = V + y * k; quad(m, 4, x0, yy, -e, x0, yy, e, x0, y1, e, x0, y1, -e, u, vv, u, vv, u, v0, u, v0); }
            if (!ch(p, x + 1, y) && !(ch(p, x, y - 1) && !ch(p, x + 1, y - 1))) { int f = y; while (f < 15 && ch(p, x, f + 1) && !ch(p, x + 1, f + 1)) f++; float yy = 0.5f - (f + 1) / 16f, vv = V + (f + 1) * k, v0 = V + y * k; quad(m, 5, x1, yy, e, x1, yy, -e, x1, y1, -e, x1, y1, e, u, vv, u, vv, u, v0, u, v0); }
        }
        sprites.put(tile, m); return m;
    }
    private static boolean ch(int[] p, int x, int y) { return x >= 0 && y >= 0 && x < 16 && y < 16 && p[y * 16 + x] >>> 24 > 127; }
    private static void quad(Malha m, int n, float... q) { m.mais(); int o = m.q * 20; for (int i = 0; i < 4; i++) { m.v[o + i * 5] = q[i * 3]; m.v[o + i * 5 + 1] = q[i * 3 + 1]; m.v[o + i * 5 + 2] = q[i * 3 + 2]; m.v[o + i * 5 + 3] = q[12 + i * 2]; m.v[o + i * 5 + 4] = q[13 + i * 2]; } m.cor[m.q] = 0xFFFFFF; m.n[m.q] = (byte) n; m.q++; }

    /** Blocos que ficam melhores como desenho plano com espessura (flores, trilhos, tochas...). */
    static boolean plano(Block b) { com.triolevelup.sementerra.block.Shape s = b.shape; return s == Shapes.CRUZ || s == Shapes.PLANTIO || s == Shapes.DEITADA || s == Shapes.TRILHO || s == Shapes.FIO || s == Shapes.TOCHA || s == Shapes.FOGO || s == Shapes.PORTAL; }
    public static int tilePlano(Block b) { return b.shape == Shapes.TRILHO || b.shape == Shapes.DEITADA ? b.tex[1] : b.tex[2]; }

    /** Malha de um bloco, centrada na origem, com 1 unidade = 1 bloco. item: monta a versão de vitrine (porta inteira, cerca com braços, baú com tampa). */
    public Malha bloco(Block b, int meta, boolean item) {
        int ch = b.id << 9 | meta & 255 | (item ? 256 : 0); Malha m = blocos.get(ch); if (m != null) return m; m = new Malha(); m.bloco = true;
        if (item && plano(b)) { Malha s = sprite(tilePlano(b)); if (b.tinta != Block.T_NADA) { Malha c = new Malha(); c.q = s.q; c.v = s.v; c.n = s.n; c.luz = s.luz.clone(); c.vidro = s.vidro; c.cor = s.cor.clone(); java.util.Arrays.fill(c.cor, tinta(b)); s = c; } else if (b.emite()) { Malha c = new Malha(); c.q = s.q; c.v = s.v; c.n = s.n; c.luz = s.luz.clone(); c.vidro = s.vidro; c.cor = s.cor; java.util.Arrays.fill(c.luz, true); s = c; } blocos.put(ch, s); return s; }
        if (!item) { mesher.bloco(b, meta); ler(mesher, m, -0.5f, -0.5f, -0.5f); }
        else if (b.shape == Shapes.PORTA) { mesher.bloco(b, 0); ler(mesher, m, -0.5f, -1, -0.5f - 0.40625f); mesher.bloco(b, 8); ler(mesher, m, -0.5f, 0, -0.5f - 0.40625f); encolher(m, 0.56f); }
        else if (b.shape == Shapes.CAMA) { mesher.bloco(b, 0); ler(mesher, m, -0.5f, -0.5f, 0); mesher.bloco(b, 4); ler(mesher, m, -0.5f, -0.5f, -1); encolher(m, 0.62f); }
        else if (b.shape instanceof Shapes.Conecta || b.shape instanceof Shapes.Cano) { mesher.vitrine(b, 0, true); ler(mesher, m, -0.5f, -0.5f, -0.5f); }
        else { mesher.bloco(b, b.metaVitrine()); ler(mesher, m, -0.5f, -0.5f, -0.5f); if (b.movel != null) { mesher.forma(b.movel, b, b.metaVitrine()); ler(mesher, m, -0.5f, -0.5f, -0.5f); } float mx = 0; for (int i = 0; i < m.q * 20; i++) if (i % 5 < 3) mx = Math.max(mx, Math.abs(m.v[i])); if (mx > 0.6f) encolher(m, 0.58f / mx); }
        if (m.q == 0) m = b.tex[2] != 0 ? sprite(b.tex[2]) : m; blocos.put(ch, m); return m;
    }
    /** Malha única de uma construção solta, com a origem no centro do bloco (0,0,0). */
    public Malha montagem(com.triolevelup.sementerra.auto.Montagem q) {
        Malha m = new Malha(); m.bloco = true; if (q.l.isEmpty()) return m; for (int sy = q.y0 >> 4; sy <= q.y1 >> 4; sy++) for (int sz = q.z0 >> 4; sz <= q.z1 >> 4; sz++) for (int sx = q.x0 >> 4; sx <= q.x1 >> 4; sx++) {
            java.util.Arrays.fill(mesher.ids, (short) 0); java.util.Arrays.fill(mesher.metas, (byte) 0); java.util.Arrays.fill(mesher.luz, (short) 0xF000); java.util.Arrays.fill(mesher.corGrama, 0x7CBD4B); java.util.Arrays.fill(mesher.corFolha, 0x5FAE3B); java.util.Arrays.fill(mesher.corAgua, 0x3F76E4); boolean tem = false;
            for (com.triolevelup.sementerra.auto.Montagem.Peca p : q.l) { int x = p.x - sx * 16, y = p.y - sy * 16, z = p.z - sz * 16; if (x < -1 || y < -1 || z < -1 || x > 16 || y > 16 || z > 16) continue; int i = Mesher.idx(x, y, z); mesher.ids[i] = (short) p.b.id; mesher.metas[i] = (byte) p.meta; tem |= x >= 0 && y >= 0 && z >= 0 && x < 16 && y < 16 && z < 16; }
            if (tem) { mesher.gerar(); ler(mesher, m, sx * 16 - 0.5f, sy * 16 - 0.5f, sz * 16 - 0.5f); }
        } return m;
    }
    /** Só a parte que se move de um bloco (tampa, engrenagem, hélice). */
    public Malha movel(com.triolevelup.sementerra.block.Shape f, Block b, int meta, int chave) { long k = (long) System.identityHashCode(f) << 32 | b.id << 12 | (meta & 255) << 4 | chave; Malha m = moveis.get(k); if (m == null) { m = new Malha(); m.bloco = true; mesher.forma(f, b, meta); ler(mesher, m, -0.5f, -0.5f, -0.5f); moveis.put(k, m); } return m; }
    private final com.badlogic.gdx.utils.LongMap<Malha> moveis = new com.badlogic.gdx.utils.LongMap<Malha>();
    public static int tintaDe(Block b) { return tinta(b); }
    static int tinta(Block b) { return b.tinta >= 0 ? b.tinta : b.tinta == Block.T_GRAMA ? 0x7CBD4B : b.tinta == Block.T_FOLHA ? 0x5FAE3B : b.tinta == Block.T_AGUA ? 0x3F76E4 : 0xFFFFFF; }
    private static void encolher(Malha m, float k) { for (int i = 0; i < m.q * 4; i++) { m.v[i * 5] *= k; m.v[i * 5 + 1] *= k; m.v[i * 5 + 2] *= k; } }

    // ------------------------------------------------------------------ palavras
    /** Letras de uma placa ou holograma: um quadrado por letra, viradas para o norte e centradas na origem. */
    static Malha letras(com.triolevelup.sementerra.world.Escrita e) {
        Malha m = new Malha(); m.temVidro = true; int a = 0, b = com.triolevelup.sementerra.world.Escrita.LINHAS - 1; while (a < b && e.l[a].trim().isEmpty()) a++; while (b > a && e.l[b].trim().isEmpty()) b--; if (e.vazia()) return m;
        int n = b - a + 1, w = 1; for (int i = a; i <= b; i++) w = Math.max(w, Fonte.larg(e.l[i])); float k = Math.min(e.max, Math.min(e.alt / (n * Fonte.ENTRE), e.larg / w)), meio = (3 + (n - 1) * Fonte.ENTRE + 10) / 2f;
        if (e.fundo) { int t = com.triolevelup.sementerra.tex.Tiles.get("holo_fundo"); float x = (w / 2f + 5) * k, y = (n * Fonte.ENTRE / 2f + 3) * k; float U = t % Tiles.SIDE / 64f, V = t / Tiles.SIDE / 64f, p = 1 / 64f; quad(m, 2, x, -y, 0.012f, -x, -y, 0.012f, -x, y, 0.012f, x, y, 0.012f, U, V + p, U + p, V + p, U + p, V, U, V); m.cor[m.q - 1] = Mth.mix(e.rgb(), 0x20304A, 0.45f); m.luz[m.q - 1] = m.vidro[m.q - 1] = true; }
        int cor = e.rgb(), borda = Mth.shade(cor, 0.30f); for (int passe = e.luz ? 0 : 1; passe < 2; passe++) for (int i = a; i <= b; i++) {
            String s = e.l[i]; float x = Fonte.larg(s) / 2f, y = meio - (i - a) * Fonte.ENTRE; int c = cor; for (int q = 0; q < s.length(); q++) {
                char h = s.charAt(q); if (h == '§' && q + 1 < s.length()) { int v = Character.digit(s.charAt(++q), 16); c = v < 0 ? cor : Fonte.COR[v]; continue; } int t = Fonte.ladrilho(h), g = Fonte.largura(h);
                if (t > 0) { if (passe == 0) for (int d = 0; d < 4; d++) letra(m, t, x + (d == 0 ? 1 : d == 1 ? -1 : 0), y + (d == 2 ? 1 : d == 3 ? -1 : 0), g, 0.004f, k, c == cor ? borda : Mth.shade(c, 0.3f), true); else letra(m, t, x, y, g, 0, k, c, e.luz); } x -= g + 1;
            }
        } return m;
    }
    private static void letra(Malha m, int t, float x, float y, int w, float z, float k, int cor, boolean luz) {
        float U = t % Tiles.SIDE / 64f, V = t / Tiles.SIDE / 64f, p = 1 / 1024f, x0 = x * k, x1 = (x - w) * k, y1 = y * k, y0 = (y - Fonte.LIN) * k; quad(m, 2, x0, y0, z, x1, y0, z, x1, y1, z, x0, y1, z, U + p, V + 14 * p, U + (1 + w) * p, V + 14 * p, U + (1 + w) * p, V + 2 * p, U + p, V + 2 * p); m.cor[m.q - 1] = cor; m.luz[m.q - 1] = luz; m.vidro[m.q - 1] = true;
    }

    /** Converte o que o construtor de malhas escreveu. */
    public static void ler(Mesher me, Malha m, float ox, float oy, float oz) {
        for (int c = 0; c < 3; c++) { Mesher.Out o = me.out[c]; for (int i = 0; i + 19 < o.n; i += 20) { m.mais(); int d = m.q * 20, fl = 0; float s = 0; for (int k = 0; k < 4; k++) { int a = o.a[i + k * 5], b = o.a[i + k * 5 + 1], t = o.a[i + k * 5 + 2], co = o.a[i + k * 5 + 4]; m.v[d] = (short) a / 256f + ox; m.v[d + 1] = (short) (a >> 16) / 256f + oy; m.v[d + 2] = (short) b / 256f + oz; m.v[d + 3] = (t & 0xFFFF) / 16384f; m.v[d + 4] = (t >>> 16) / 16384f; d += 5; fl = b >> 16; if (k == 0) m.cor[m.q] = (co & 255) << 16 | co & 0xFF00 | co >> 16 & 255; } m.n[m.q] = (byte) (fl & 7); m.luz[m.q] = (fl & 64) != 0; m.vidro[m.q] = c == 2; m.temVidro |= c == 2; m.q++; } }
    }

    /** Desenha com a matriz dada. passe: 0 só o opaco, 1 só o translúcido, 2 tudo. */
    public static void desenhar(Lote l, Malha m, float[] t, float luz, int passe, float claro, int alfa) {
        float[] v = m.v; for (int q = 0; q < m.q; q++) {
            if (passe == 0 && m.vidro[q] || passe == 1 && !m.vidro[q]) continue; int n = m.n[q], ax = n < 2 ? 1 : n < 4 ? 2 : 0; float sg = (n & 1) == 0 ? -1 : 1, nx = 0, ny = 1, nz = 0; if (n < 6) { nx = t[ax] * sg; ny = t[4 + ax] * sg; nz = t[8 + ax] * sg; } float s = m.luz[q] || n == 6 ? 1 : M.sombra(nx, ny, nz); if (!m.bloco && s < 0.8f) s = 0.8f; int c = m.cor[q]; if (s != 1 || claro > 0) c = clarear(Mth.shade(c, s), claro); float a = Lote.cor(c, alfa), b = Lote.cor(0, m.luz[q] ? 255 : 0); l.reservar(1); int i = q * 20; for (int k = 0; k < 4; k++, i += 5) { float x = v[i], y = v[i + 1], z = v[i + 2]; l.vert(t[0] * x + t[1] * y + t[2] * z + t[3], t[4] * x + t[5] * y + t[6] * z + t[7], t[8] * x + t[9] * y + t[10] * z + t[11], v[i + 3], v[i + 4], a, b, luz); }
        }
    }
    static int clarear(int c, float k) { return k <= 0 ? c : Mth.mix(c, 0xFFFFFF, k); }
}
