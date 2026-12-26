package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.LongMap;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.gen.Longe;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Chunk;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Horizonte distante: mostra o mundo além dos chunks carregados, em ladrilhos que ficam mais grossos com a distância.
 * Uma thread calcula tudo com {@link Longe}; aqui só se escolhe o que pedir, o que mostrar e onde o terreno de verdade já está pronto.
 */
final class Horizonte implements ClientWorld.Ouvinte {
    static final int PASSO = 12; private static final int N = Longe.N, M = Longe.M, SUB = 8;
    /** Até onde se enxerga, em blocos (0 = desligado). */
    int alcance; int ladrilhos, faltando; float ms;

    private static final class Lad { final int n, x, z; int vbo, q, y0, y1; final int[] terra = new int[SUB * SUB + 1], agua = new int[SUB * SUB + 1]; long uso, feito; boolean pedido, pronto, velho; Lad(int n, int x, int z) { this.n = n; this.x = x; this.z = z; } int lado() { return N * Longe.CEL << n; } }
    /** Trabalho para a thread: um ladrilho, um quadrado de construções ou um chunk a resumir. */
    private static final class Trab { Lad l; int[] obra; Chunk c; Longe g; long versao; int[] v = new int[0]; int n, y0, y1; int[] terra, agua, mudou; }

    private final LinkedBlockingQueue<Trab> aFazer = new LinkedBlockingQueue<Trab>(); private final ConcurrentLinkedQueue<Trab> feitos = new ConcurrentLinkedQueue<Trab>(); private final ArrayList<Trab> livres = new ArrayList<Trab>(); private final Thread th; private volatile long versao;
    private final LongMap<Lad> lads = new LongMap<Lad>(), obras = new LongMap<Lad>(); private final ArrayList<Lad> lista = new ArrayList<Lad>(); private ClientWorld w; private Longe longe; private long quadro; private int naFila;
    private ByteBuffer buf = BufferUtils.newByteBuffer(1 << 18); private IntBuffer ibuf = buf.asIntBuffer(); private final ShaderProgram spTerra, spAgua;

    Horizonte() {
        spTerra = Gfx.sombreador("horizonte", Sombras.LONGE_V, Sombras.LONGE_F, ""); spAgua = Gfx.sombreador("água distante", Sombras.LONGE_V, Sombras.LONGE_F, "#define AGUA\n"); for (int i = 0; i < 3; i++) livres.add(new Trab());
        th = new Thread("horizonte") { @Override public void run() { while (true) { Trab t; try { t = aFazer.take(); } catch (InterruptedException e) { return; } if (t.versao == versao) try { fazer(t); } catch (Throwable e) { e.printStackTrace(); t.n = 0; } feitos.add(t); } } }; th.setDaemon(true); th.setPriority(Thread.MIN_PRIORITY); th.start();
    }
    void dispose() { limpar(); th.interrupt(); spTerra.dispose(); spAgua.dispose(); }
    private void limpar() { for (Lad l : lads.values()) if (l.vbo != 0) Gdx.gl20.glDeleteBuffer(l.vbo); lads.clear(); obras.clear(); lista.clear(); versao++; }

    void trocarMundo(ClientWorld n, long seed) { limpar(); w = n; longe = n != null && Longe.serve(n.dim) ? new Longe(n.dim, seed) : null; if (n != null) { n.ouvinte = this; for (Chunk c : n.chunks.values()) chunk(c, false); } }
    boolean ativo() { return alcance > 0 && longe != null; }
    /** Um chunk chegou ou saiu: vale guardar como ele é de verdade. */
    @Override public void chunk(Chunk c, boolean saiu) { if (longe == null || alcance == 0) return; Trab t = new Trab(); t.c = c; t.g = longe; t.versao = versao; aFazer.add(t); }

    // ------------------------------------------------------------------ na thread
    private void fazer(Trab t) {
        if (t.c != null) { if (t.g.guardar(t.c)) t.mudou = new int[]{t.c.cx << 4, t.c.cz << 4, (t.c.cx << 4) + 16, (t.c.cz << 4) + 16}; } else if (t.obra != null) t.mudou = t.g.obras(t.obra[0], t.obra[1]); else malha(t, t.g.folha(t.l.n, t.l.x, t.l.z));
    }
    private static final int[] VIZ = {-M, M, -1, 1};
    private void malha(Trab t, Longe.Folha f) {
        t.n = 0; t.y0 = 9999; t.y1 = -9999; t.terra = new int[SUB * SUB + 1]; t.agua = new int[SUB * SUB + 1]; int p = Longe.CEL << t.l.n, k = N / SUB, sem = (t.l.x * 73 ^ t.l.z * 179) & 0xFFFF; for (int s = 0; s < SUB * SUB; s++) { t.terra[s] = t.n; for (int c = 0; c < f.camadas; c++) for (int j = 0; j < k; j++) for (int i = 0; i < k; i++) celula(t, f, c * M * M, s % SUB * k + i, s / SUB * k + j, p, sem); } t.terra[SUB * SUB] = t.n;
        boolean[] ja = new boolean[k * k]; for (int s = 0; s < SUB * SUB; s++) { t.agua[s] = t.n; for (int c = 0; c < f.camadas; c++) aguas(t, f, c * M * M, s % SUB * k, s / SUB * k, k, p, ja); } t.agua[SUB * SUB] = t.n;
    }
    private static int cor(int c, float f, int luz) { return Mth.clamp((int) ((c >> 16 & 255) * f), 0, 255) | Mth.clamp((int) ((c >> 8 & 255) * f), 0, 255) << 8 | Mth.clamp((int) ((c & 255) * f), 0, 255) << 16 | luz << 24; }
    private static void v(Trab t, int x, int y, int z, int n, int c) { int[] v = t.v; int i = t.n; v[i] = x & 0xFFFF | y << 16; v[i + 1] = z & 0xFFFF | n << 16; v[i + 2] = c; t.n = i + 3; }
    private static void cabe(Trab t) { if (t.v.length - t.n < 12) t.v = java.util.Arrays.copyOf(t.v, Math.max(1 << 15, t.v.length * 2)); }

    private void celula(Trab t, Longe.Folha f, int c0, int i, int j, int p, int sem) {
        int q = c0 + (j + 1) * M + i + 1, h = f.topo[q]; if (h == Longe.NADA || f.agua[q]) return; int base = f.base[q], luz = f.luz[q] & 255, sombra = 0; for (int d = 0; d < 4; d++) { int o = f.topo[q + VIZ[d]]; if (o > h) sombra += Math.min(o - h, 64); }
        float ao = (1 - sombra / 256f * 0.42f) * (f.copa[q] != Longe.NADA ? 0.62f : 1), va = 0.955f + (Rng.hash(sem, i, j) >>> 61) * 0.0125f; int x0 = i * p * 8, z0 = j * p * 8, x1 = x0 + p * 8, z1 = z0 + p * 8, c = cor(f.cor[q], ao * va, luz); cabe(t); v(t, x0, h, z1, 1, c); v(t, x1, h, z1, 1, c); v(t, x1, h, z0, 1, c); v(t, x0, h, z0, 1, c); t.y1 = Math.max(t.y1, h); t.y0 = Math.min(t.y0, h);
        int chunk = 16 / p, saia = (t.l.n == 0 ? 4 : p + 3) * 8; for (int d = 0; d < 4; d++) {
            int o = f.topo[q + VIZ[d]], ate = o == Longe.NADA ? base : Math.max(o, base); if (ate == Longe.NADA) ate = h; int pos = d < 2 ? j : i; boolean ultimo = (d & 1) == 1, borda = pos == (ultimo ? N - 1 : 0) || chunk > 0 && (pos + (ultimo ? 1 : 0)) % chunk == 0; if (borda && !(f.agua[q + VIZ[d]])) ate = Math.min(ate, Math.min(h - saia, o == Longe.NADA ? ate : f.piso[q + VIZ[d]] - 8)); ate = Math.max(ate, Math.max(base, 0)); if (ate >= h) continue; t.y0 = Math.min(t.y0, ate);
            float s = Mesher_FACE[d + 2] * va; int a = cor(f.lado[q], s * (0.5f + 0.5f * ao), luz), b = cor(f.lado[q], s * (0.5f + 0.5f * ao) * Mth.clamp(1 - (h - ate) * 0.004f, 0.72f, 0.96f), luz); parede(t, d, x0, z0, x1, z1, h, ate, a, b);
        }
        if (f.copa[q] != Longe.NADA) arvore(t, f, q, i, j, p, va, chunk);
        if (base != Longe.NADA && base > 0) { c = cor(f.lado[q], 0.5f, luz); cabe(t); v(t, x0, base, z0, 0, c); v(t, x1, base, z0, 0, c); v(t, x1, base, z1, 0, c); v(t, x0, base, z1, 0, c); t.y0 = Math.min(t.y0, base); }
    }
    /** Copa suspensa: folhas em caixa e, nas árvores que dá para ver de lado, um tronco até o chão. */
    private void arvore(Trab t, Longe.Folha f, int q, int i, int j, int p, float va, int chunk) {
        int h = f.copa[q], b = Math.min(f.copaBase[q], h - 8), me = f.meia[q], x0 = i * p * 8, z0 = j * p * 8, x1 = x0 + p * 8, z1 = z0 + p * 8, chao = f.topo[q], vista = 0; if (h <= chao) return; if (b < chao) b = chao; if (me != 0) { int s = (int) (Rng.hash(q, h, x0) >>> 40), folga = Math.max(0, p * 4 - me), cx = x0 + p * 4 + (folga == 0 ? 0 : s % (folga * 2 + 1) - folga), cz = z0 + p * 4 + (folga == 0 ? 0 : (s >> 10) % (folga * 2 + 1) - folga); x0 = cx - me; x1 = cx + me; z0 = cz - me; z1 = cz + me; }
        int sombra = 0; if (me == 0) for (int d = 0; d < 4; d++) { int o = f.copa[q + VIZ[d]]; if (o > h) sombra += Math.min(o - h, 48); } int e = f.copaLuz[q] & 255, c = cor(f.copaCor[q], va * (1 - sombra / 192f * 0.4f), e); cabe(t); v(t, x0, h, z1, 1, c); v(t, x1, h, z1, 1, c); v(t, x1, h, z0, 1, c); v(t, x0, h, z0, 1, c); t.y1 = Math.max(t.y1, h);
        for (int d = 0; d < 4; d++) {
            int ate = b; if (me == 0) { int pos = d < 2 ? j : i, u = d & 1; boolean borda = pos == (u == 1 ? N - 1 : 0) || chunk > 0 && (pos + u) % chunk == 0; int o = q + VIZ[d]; if (!borda && f.copa[o] != Longe.NADA && f.meia[o] == 0 && f.copaBase[o] <= b + 12) ate = Math.max(b, f.copa[o]); else if (f.topo[o] > ate) ate = f.topo[o]; } if (ate >= h) continue; if (ate == b) vista++;
            float s = Mesher_FACE[d + 2] * va; parede(t, d, x0, z0, x1, z1, h, ate, cor(f.copaLado[q], s, e), cor(f.copaLado[q], s * Mth.clamp(1 - (h - ate) * 0.0075f, 0.55f, 1), e));
        }
        if (vista == 0 || b - chao < 6) return; int mx = (x0 + x1) / 2, mz = (z0 + z1) / 2, g = me == 0 ? 5 : Math.max(4, me / 5); for (int d = 0; d < 4; d++) { int a = cor(0x5A4430, Mesher_FACE[d + 2] * 0.8f, 0); parede(t, d, mx - g, mz - g, mx + g, mz + g, b, chao, a, a); }
    }
    private void parede(Trab t, int d, int x0, int z0, int x1, int z1, int h, int ate, int a, int b) {
        cabe(t); switch (d) {
            case 0: v(t, x1, ate, z0, 2, b); v(t, x0, ate, z0, 2, b); v(t, x0, h, z0, 2, a); v(t, x1, h, z0, 2, a); break; case 1: v(t, x0, ate, z1, 3, b); v(t, x1, ate, z1, 3, b); v(t, x1, h, z1, 3, a); v(t, x0, h, z1, 3, a); break;
            case 2: v(t, x0, ate, z0, 4, b); v(t, x0, ate, z1, 4, b); v(t, x0, h, z1, 4, a); v(t, x0, h, z0, 4, a); break; default: v(t, x1, ate, z1, 5, b); v(t, x1, ate, z0, 5, b); v(t, x1, h, z0, 5, a); v(t, x1, h, z1, 5, a);
        }
    }
    private static final float[] Mesher_FACE = {0.55f, 1f, 0.82f, 0.82f, 0.68f, 0.68f};
    /** Água: junta células iguais em retângulos (o mar aberto vira poucos polígonos). */
    private void aguas(Trab t, Longe.Folha f, int c0, int i0, int j0, int k, int p, boolean[] ja) {
        java.util.Arrays.fill(ja, false); for (int j = 0; j < k; j++) for (int i = 0; i < k; i++) {
            int q = c0 + (j0 + j + 1) * M + i0 + i + 1; if (ja[j * k + i] || f.topo[q] == Longe.NADA || !f.agua[q]) continue; int h = f.topo[q], c = f.cor[q], a = 1, b = 1; while (i + a < k && !ja[j * k + i + a] && f.agua[q + a] && f.cor[q + a] == c && f.topo[q + a] == h) a++;
            fora: while (j + b < k) { for (int e = 0; e < a; e++) { int o = q + b * M + e; if (ja[(j + b) * k + i + e] || !f.agua[o] || f.cor[o] != c || f.topo[o] != h) break fora; } b++; } for (int e = 0; e < b; e++) for (int g = 0; g < a; g++) ja[(j + e) * k + i + g] = true;
            int x0 = (i0 + i) * p * 8, z0 = (j0 + j) * p * 8, x1 = x0 + a * p * 8, z1 = z0 + b * p * 8, r = cor(c, 1, f.luz[q] & 255); cabe(t); v(t, x0, h, z1, 1, r); v(t, x1, h, z1, 1, r); v(t, x1, h, z0, 1, r); v(t, x0, h, z0, 1, r); t.y1 = Math.max(t.y1, h); t.y0 = Math.min(t.y0, h);
        }
    }

    // ------------------------------------------------------------------ escolher e pedir
    private static long chave(int n, int x, int z) { return (long) n << 58 ^ (x & 0x1FFFFFFFL) << 29 ^ z & 0x1FFFFFFFL; }
    private Lad pegar(int n, int x, int z) { long k = chave(n, x, z); Lad l = lads.get(k); if (l == null) lads.put(k, l = new Lad(n, x, z)); l.uso = quadro; return l; }
    private double cx, cz; private float[] pl; private double cy; private int nMax, raioPerto, perto; private boolean[] pronto = new boolean[0]; private int pcx, pcz, conta;
    private static double fora(double v, double a, double b) { return v < a ? a - v : v > b ? v - b : 0; }
    private double dist(int n, int x, int z) { int L = N * Longe.CEL << n; double dx = fora(cx, (double) x * L, (x + 1.0) * L), dz = fora(cz, (double) z * L, (z + 1.0) * L); return Math.sqrt(dx * dx + dz * dz); }

    private Trab melhor; private Lad pedir; private double pedirD;
    private void querer(Lad l, double d) { if (l.pedido || l.pronto && !l.velho) return; if (!l.pronto) faltando++; else { if (quadro - l.feito < 90) return; d += 3000; } double p = l.n == nMax ? d * 0.35 : d; if (pedir == null || p < pedirD) { pedir = l; pedirD = p; } }
    /** Decide se o ladrilho aparece inteiro ou dividido em quatro mais finos. */
    private void visitar(int n, int x, int z) {
        double d = dist(n, x, z); if (d > alcance) return; Lad l = pegar(n, x, z); querer(l, d);
        if (n > 0 && d < Math.max(perto + 24, alcance >> nMax - n + 1)) {
            boolean todos = true; for (int k = 0; k < 4; k++) { int X = x * 2 + (k & 1), Z = z * 2 + (k >> 1); double e = dist(n - 1, X, Z); if (e > alcance) continue; Lad f = pegar(n - 1, X, Z); querer(f, e); if (!f.pronto) todos = false; }
            if (todos || !l.pronto) { for (int k = 0; k < 4; k++) visitar(n - 1, x * 2 + (k & 1), z * 2 + (k >> 1)); return; }
        } else if (!l.pronto && n > 0) { for (int k = 0; k < 4; k++) { Lad f = lads.get(chave(n - 1, x * 2 + (k & 1), z * 2 + (k >> 1))); if (f != null && f.pronto) { f.uso = quadro; mostrar(f); } } return; }
        if (l.pronto) mostrar(l);
    }
    private void mostrar(Lad l) { if (l.q == 0) return; int L = l.lado(); double x = (double) l.x * L - cx - 4, z = (double) l.z * L - cz - 4, y0 = l.y0 / 8.0 - cy, y1 = l.y1 / 8.0 - cy; for (int i = 0; i < 24; i += 4) { double a = pl[i] > 0 ? x + L + 8 : x, b = pl[i + 1] > 0 ? y1 : y0, c = pl[i + 2] > 0 ? z + L + 8 : z; if (pl[i] * a + pl[i + 1] * b + pl[i + 2] * c + pl[i + 3] < 0) return; } lista.add(l); }

    /** Um passo: recebe o que ficou pronto, pede o que falta e monta a lista do que aparece neste quadro. */
    void atualizar(double x, double y, double z, int dist, float[] planos, Terreno t, boolean espera) {
        long t0 = System.nanoTime(); quadro++; cx = x; cy = y; cz = z; pl = planos; perto = dist * 16; nMax = alcance > 600 ? 2 : 1; faltando = 0; lista.clear(); pedir = null; Trab r; int subiu = 0;
        while (subiu < (espera ? 8 : 2) && (r = feitos.poll()) != null) { if (r.mudou != null && r.versao == versao) sujar(r.mudou); r.mudou = null; if (r.c != null) continue; if (r.l != null) { if (r.versao == versao) { subir(r); subiu++; } r.l = null; } r.obra = null; livres.add(r); }
        int pcx = Mth.floor(x) >> 4, pcz = Mth.floor(z) >> 4; if (pcx != this.pcx || pcz != this.pcz || raioPerto != dist || --conta < 0) { conta = 5; this.pcx = pcx; this.pcz = pcz; raioPerto = dist; int L = 2 * dist + 3; if (pronto.length != L * L) pronto = new boolean[L * L]; for (int a = 0; a < L; a++) for (int b = 0; b < L; b++) { int dx = b - dist - 1, dz = a - dist - 1; pronto[a * L + b] = dx * dx + dz * dz <= (dist + 0.8f) * (dist + 0.8f) && t.temMalha(pcx + dx, pcz + dz); } }
        int L = N * Longe.CEL << nMax, R = alcance / L + 1, a0 = Mth.floor(x / L), b0 = Mth.floor(z / L); for (int q = 0; q <= R; q++) for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) if (Math.max(Math.abs(a), Math.abs(b)) == q) visitar(nMax, a0 + a, b0 + b);
        if (!livres.isEmpty() && pedir != null) { Trab n = livres.remove(livres.size() - 1); n.l = pedir; n.g = longe; n.versao = versao; pedir.pedido = true; pedir.velho = false; aFazer.add(n); } else if (faltando == 0 && livres.size() == 3) construir();
        if ((quadro & 127) == 0) { Iterator<LongMap.Entry<Lad>> it = lads.entries().iterator(); while (it.hasNext()) { Lad l = it.next().value; if (quadro - l.uso > 900 && !l.pedido) { if (l.vbo != 0) Gdx.gl20.glDeleteBuffer(l.vbo); it.remove(); } } }
        ladrilhos = lista.size(); ms += ((System.nanoTime() - t0) / 1e6f - ms) * 0.05f;
    }
    /** Com o relevo pronto, ergue as construções do mais perto ao mais longe. */
    private void construir() { int R = Math.min(alcance, 1300) / 256 + 1, a0 = Mth.floor(cx / 256), b0 = Mth.floor(cz / 256); for (int q = 0; q <= R; q++) for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) { if (Math.max(Math.abs(a), Math.abs(b)) != q) continue; long k = Mth.chunkKey(a0 + a, b0 + b); if (obras.containsKey(k)) continue; obras.put(k, null); Trab n = livres.remove(livres.size() - 1); n.obra = new int[]{a0 + a, b0 + b}; n.g = longe; n.versao = versao; aFazer.add(n); return; } }
    private void sujar(int[] r) { for (Lad l : lads.values()) { int L = l.lado(); if (r[0] < (l.x + 1) * L + 32 && r[2] > l.x * L - 32 && r[1] < (l.z + 1) * L + 32 && r[3] > l.z * L - 32) l.velho = true; } }
    private void subir(Trab t) {
        Lad l = t.l; l.pedido = false; l.pronto = true; l.feito = quadro; l.q = t.n / 12; l.y0 = t.y0; l.y1 = t.y1; if (t.terra != null) { System.arraycopy(t.terra, 0, l.terra, 0, l.terra.length); System.arraycopy(t.agua, 0, l.agua, 0, l.agua.length); for (int i = 0; i < l.terra.length; i++) { l.terra[i] /= 12; l.agua[i] /= 12; } } if (t.n == 0) return;
        if (t.n > ibuf.capacity()) { buf = BufferUtils.newByteBuffer(t.n * 5); ibuf = buf.asIntBuffer(); } ibuf.clear(); ibuf.put(t.v, 0, t.n); buf.position(0); buf.limit(t.n * 4); GL20 gl = Gdx.gl20; if (l.vbo == 0) l.vbo = gl.glGenBuffer(); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, l.vbo); gl.glBufferData(GL20.GL_ARRAY_BUFFER, t.n * 4, buf, GL20.GL_STATIC_DRAW); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0);
    }

    // ------------------------------------------------------------------ desenhar
    private boolean escondido(int cx, int cz) { int L = 2 * raioPerto + 3, a = cz - pcz + raioPerto + 1, b = cx - pcx + raioPerto + 1; return a >= 0 && b >= 0 && a < L && b < L && pronto[a * L + b]; }
    /** O pedaço s do ladrilho já está coberto pelo terreno de verdade? */
    private boolean coberto(Lad l, int s) { int k = 1 << l.n, x = (l.x * SUB + s % SUB) * k, z = (l.z * SUB + s / SUB) * k; for (int a = 0; a < k; a++) for (int b = 0; b < k; b++) if (!escondido(x + b, z + a)) return false; return true; }

    void desenhar(Cena c, com.badlogic.gdx.math.Matrix4 vp, com.triolevelup.sementerra.client.Eu eu) {
        if (lista.isEmpty()) return; GL20 gl = Gdx.gl20; gl.glEnable(GL20.GL_CULL_FACE); for (int m = 0; m < 2; m++) {
            ShaderProgram s = m == 0 ? spTerra : spAgua; boolean pos = false; int p = s.getAttributeLocation("a_pos"), q = s.getAttributeLocation("a_cor"), off = s.getUniformLocation("u_off");
            for (int i = 0; i < lista.size(); i++) {
                Lad l = lista.get(i); int[] f = m == 0 ? l.terra : l.agua; if (f[SUB * SUB] == f[0]) continue; if (!pos) { pos = true; c.preparar(s, eu); s.setUniformMatrix("u_vp", vp); if (m == 1) { s.setUniformf("u_zenite", c.ceu.zenite[0], c.ceu.zenite[1], c.ceu.zenite[2]); s.setUniformf("u_brilhoSol", c.ceu.brilhoSol); } gl.glEnableVertexAttribArray(p); gl.glEnableVertexAttribArray(q); Gfx.ligarIndices(); }
                int L = l.lado(); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, l.vbo); gl.glUniform3f(off, (float) ((double) l.x * L - cx), (float) -cy, (float) ((double) l.z * L - cz));
                if (dist(l.n, l.x, l.z) > perto + 20) { faixa(gl, p, q, f[0], f[SUB * SUB]); continue; } int de = -1; for (int k = 0; k < SUB * SUB; k++) { boolean fora = coberto(l, k); if (!fora && de < 0) de = f[k]; else if (fora && de >= 0) { faixa(gl, p, q, de, f[k]); de = -1; } } if (de >= 0) faixa(gl, p, q, de, f[SUB * SUB]);
            }
            if (pos) { gl.glDisableVertexAttribArray(p); gl.glDisableVertexAttribArray(q); }
        }
        gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0); gl.glDisable(GL20.GL_CULL_FACE);
    }
    private static void faixa(GL20 gl, int p, int c, int de, int ate) { while (de < ate) { int n = Math.min(ate - de, Gfx.QMAX), b = de * 4 * PASSO; gl.glVertexAttribPointer(p, 4, GL20.GL_SHORT, false, PASSO, b); gl.glVertexAttribPointer(c, 4, GL20.GL_UNSIGNED_BYTE, true, PASSO, b + 8); gl.glDrawElements(GL20.GL_TRIANGLES, n * 6, GL20.GL_UNSIGNED_SHORT, 0); Gfx.desenhos++; Gfx.triangulos += n * 2; de += n; } }
}
