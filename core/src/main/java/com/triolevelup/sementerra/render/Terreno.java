package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.LongMap;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Section;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;

/** Malhas das seções 16³: refaz as que mudaram em threads auxiliares, decide o que está à vista e desenha. */
final class Terreno {
    static final class Sec { final int x, y, z; final int[] vbo = new int[3], nv = new int[3]; long vis = -1; boolean naFila, fora, urgente; int versao, feita = -1; Sec(int x, int y, int z) { this.x = x; this.y = y; this.z = z; } }
    private static final class Trab { final Mesher m = new Mesher(); Sec s; int versao; long vis; }

    private final LongMap<Sec[]> cols = new LongMap<Sec[]>(); private final ArrayList<Sec> fila = new ArrayList<Sec>();
    private final LinkedBlockingQueue<Trab> aFazer = new LinkedBlockingQueue<Trab>(); private final ConcurrentLinkedQueue<Trab> feitos = new ConcurrentLinkedQueue<Trab>(); private final ArrayList<Trab> livres = new ArrayList<Trab>();
    private final Thread[] ts; private volatile boolean vivo = true; private ClientWorld w; int naoFeitas, secoes;
    private ByteBuffer buf = BufferUtils.newByteBuffer(1 << 21); private IntBuffer ibuf = buf.asIntBuffer();
    static final int PASSO = 20;

    Terreno() {
        int n = Mth.clamp(Runtime.getRuntime().availableProcessors() - 2, 1, 4); ts = new Thread[n]; for (int i = 0; i < n * 6; i++) livres.add(new Trab());
        for (int i = 0; i < n; i++) { ts[i] = new Thread("malha-" + i) { @Override public void run() { while (vivo) { Trab t; try { t = aFazer.take(); } catch (InterruptedException e) { return; } if (t.s == null) return; try { t.m.gerar(); t.vis = conexoes(t.m); } catch (Throwable e) { e.printStackTrace(); t.m.limpar(); t.vis = -1; } feitos.add(t); } } }; ts[i].setDaemon(true); ts[i].setPriority(Thread.NORM_PRIORITY - 1); ts[i].start(); }
    }

    /** Joga fora tudo (mudou de mundo). */
    void trocarMundo(ClientWorld n) { for (Sec[] c : cols.values()) apagar(c); cols.clear(); fila.clear(); w = n; if (n != null) for (Chunk c : n.chunks.values()) if (n.pronta(c.cx, c.cz)) n.sujas.put(Mth.chunkKey(c.cx, c.cz), new int[]{0xFFFF}); }
    private void apagar(Sec[] c) { for (Sec s : c) if (s != null) { s.fora = true; for (int i = 0; i < 3; i++) if (s.vbo[i] != 0) { Gdx.gl20.glDeleteBuffer(s.vbo[i]); s.vbo[i] = 0; s.nv[i] = 0; } } }
    void refazerTudo() { if (w != null) for (LongMap.Entry<Sec[]> e : cols.entries()) w.sujas.put(e.key, new int[]{0xFFFF}); }
    void dispose() { vivo = false; for (Thread t : ts) t.interrupt(); for (Sec[] c : cols.values()) apagar(c); cols.clear(); }
    boolean temMalha(int cx, int cz) { Sec[] c = cols.get(Mth.chunkKey(cx, cz)); if (c == null) return false; for (Sec s : c) if (s != null && s.feita < 0) return false; return true; }

    /** Quanto das malhas em volta (círculo de r colunas) já está pronto, de 0 a 1. */
    float perto(int cx, int cz, int r) { int n = 0, t = 0; for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if (a * a + b * b <= r * r && w != null && w.pronta(cx + a, cz + b)) { t++; if (temMalha(cx + a, cz + b)) n++; } return t == 0 ? 0 : n / (float) t; }

    // ------------------------------------------------------------------ refazer malhas
    void atualizar(double x, double y, double z, long limiteNs) {
        if (w == null) return; long t0 = System.nanoTime();
        if (!w.largadas.isEmpty()) { for (long k : w.largadas) { Sec[] c = cols.remove(k); if (c != null) apagar(c); } w.largadas.clear(); }
        if (w.sujas.size > 0) {
            for (LongMap.Entry<int[]> e : w.sujas.entries()) {
                int cx = Mth.keyCx(e.key), cz = Mth.keyCz(e.key); Chunk c = w.chunk(cx, cz); if (c == null || !w.pronta(cx, cz)) continue; Sec[] l = cols.get(e.key); boolean nova = l == null; if (nova) cols.put(e.key, l = new Sec[16]);
                for (int q = 0; q < 16; q++) { if ((e.value[0] & 1 << q) == 0) continue; Section t = c.sec[q]; if (l[q] == null) { if (t == null || t.cheios == 0) continue; l[q] = new Sec(cx, q, cz); } Sec s = l[q]; s.versao++; if (!nova && s.feita >= 0) s.urgente = true; if (!s.naFila) { s.naFila = true; fila.add(s); } }
            } w.sujas.clear();
        }
        Trab r; while ((r = feitos.poll()) != null) { if (!r.s.fora) { if (r.versao >= r.s.feita) { subir(r); r.s.feita = r.versao; } } r.s = null; livres.add(r); if (System.nanoTime() - t0 > limiteNs) break; }
        while (!livres.isEmpty() && !fila.isEmpty()) {
            int m = -1; double md = 1e18; for (int i = 0; i < fila.size(); i++) { Sec s = fila.get(i); if (s.fora) { int u = fila.size() - 1; fila.set(i--, fila.get(u)); fila.remove(u); continue; } double dx = s.x * 16 + 8 - x, dy = (s.y * 16 + 8 - y) * 0.7, dz = s.z * 16 + 8 - z, d = dx * dx + dy * dy + dz * dz; if (s.urgente) d *= 0.02; if (d < md) { md = d; m = i; } }
            if (m < 0) break; Sec s = fila.get(m); int u = fila.size() - 1; fila.set(m, fila.get(u)); fila.remove(u); s.naFila = false; s.urgente = false; if (!w.pronta(s.x, s.z)) continue; Trab t = livres.remove(livres.size() - 1); juntar(s, t.m); t.s = s; t.versao = s.versao; aFazer.add(t); if (System.nanoTime() - t0 > limiteNs) break;
        }
        naoFeitas = fila.size() + aFazer.size();
    }

    /** Copia a seção e uma camada de vizinhos. */
    private void juntar(Sec s, Mesher m) {
        Chunk meio = w.chunk(s.x, s.z); w.cores(meio); int bx = 256; for (int i = 0; i < 256; i++) bx = Math.min(bx, meio.topo[i]); meio.baixo = bx; System.arraycopy(meio.corGrama, 0, m.corGrama, 0, 256); System.arraycopy(meio.corFolha, 0, m.corFolha, 0, 256); System.arraycopy(meio.corAgua, 0, m.corAgua, 0, 256);
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
            Chunk c = w.chunk(s.x + a, s.z + b); int x0 = a < 0 ? -1 : a == 0 ? 0 : 16, lx = a < 0 ? 15 : 0, nx = a == 0 ? 16 : 1, z0 = b < 0 ? -1 : b == 0 ? 0 : 16, lz = b < 0 ? 15 : 0, nz = b == 0 ? 16 : 1;
            for (int q = -1; q <= 1; q++) {
                int sy = s.y + q, y0 = q < 0 ? -1 : q == 0 ? 0 : 16, ly = q < 0 ? 15 : 0, ny = q == 0 ? 16 : 1; Section t = sy < 0 || sy > 15 ? null : c.sec[sy]; short vazia = sy < 0 ? 0 : c.ceuPadrao ? (short) 0xF000 : 0;
                for (int y = 0; y < ny; y++) for (int z = 0; z < nz; z++) { int i = Mesher.idx(x0, y0 + y, z0 + z), j = (ly + y) << 8 | (lz + z) << 4 | lx; if (t == null) { for (int x = 0; x < nx; x++) { m.ids[i + x] = 0; m.metas[i + x] = 0; m.luz[i + x] = vazia; } } else if (nx == 1) { m.ids[i] = t.id[j]; m.metas[i] = t.meta[j]; m.luz[i] = t.luz[j]; } else { System.arraycopy(t.id, j, m.ids, i, nx); System.arraycopy(t.meta, j, m.metas, i, nx); System.arraycopy(t.luz, j, m.luz, i, nx); } }
            }
        }
    }

    private void subir(Trab t) {
        Sec s = t.s; s.vis = t.vis; GL20 gl = Gdx.gl20;
        for (int k = 0; k < 3; k++) {
            Mesher.Out o = t.m.out[k]; if (o.n == 0) { if (s.vbo[k] != 0) { gl.glDeleteBuffer(s.vbo[k]); s.vbo[k] = 0; } s.nv[k] = 0; continue; }
            if (o.n > ibuf.capacity()) { buf = BufferUtils.newByteBuffer(o.n * 5); ibuf = buf.asIntBuffer(); } ibuf.clear(); ibuf.put(o.a, 0, o.n); buf.position(0); buf.limit(o.n * 4); if (s.vbo[k] == 0) s.vbo[k] = gl.glGenBuffer(); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, s.vbo[k]); gl.glBufferData(GL20.GL_ARRAY_BUFFER, o.n * 4, buf, GL20.GL_STATIC_DRAW); s.nv[k] = o.n / 5;
        }
        gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0); if (sol != null) sol.mudou(s, s.feita >= 0);
    }
    SombraSol sol;
    /** Seções que podem tapar a luz dentro da caixa do mapa de sombra: rocha funda, toda cercada de terreno mais alto, fica de fora. */
    void tapam(double x, double y, double z, float[] p, ArrayList<Sec> o) {
        o.clear(); if (w == null) return; for (LongMap.Entry<Sec[]> e : cols.entries()) {
            int cx = Mth.keyCx(e.key), cz = Mth.keyCz(e.key), m = 256; double X = cx * 16 - x, Z = cz * 16 - z; for (int i = 0; i < 9 && m > 0; i++) { Chunk c = w.chunk(cx + i % 3 - 1, cz + i / 3 - 1); m = Math.min(m, c == null ? 0 : c.baixo); }
            for (int q = 15; q >= 0 && q * 16 + 16 >= m; q--) { Sec s = e.value[q]; if (s != null && s.feita >= 0 && s.nv[0] + s.nv[1] > 0 && dentro(p, X, q * 16 - y, Z)) o.add(s); }
        }
    }

    // ------------------------------------------------------------------ por onde a vista passa
    private static final ThreadLocal<int[]> PILHA = new ThreadLocal<int[]>() { @Override protected int[] initialValue() { return new int[4096]; } };
    private static final ThreadLocal<boolean[]> VISTO = new ThreadLocal<boolean[]>() { @Override protected boolean[] initialValue() { return new boolean[4096]; } };
    /** Quais faces da seção se enxergam por dentro (36 bits: de*6+para). */
    static long conexoes(Mesher m) {
        boolean[] v = VISTO.get(); int[] p = PILHA.get(); int cheio = 0; for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) { int i = Mesher.idx(0, y, z); for (int x = 0; x < 16; x++) { boolean o = Blocks.ALL[m.ids[i + x]].opaco; v[y << 8 | z << 4 | x] = o; if (o) cheio++; } } if (cheio < 256) return -1; if (cheio == 4096) return 0; long r = 0;
        for (int ini = 0; ini < 4096; ini++) {
            if (v[ini]) continue; int x0 = ini & 15, z0 = ini >> 4 & 15, y0 = ini >> 8; if (x0 != 0 && x0 != 15 && y0 != 0 && y0 != 15 && z0 != 0 && z0 != 15) continue; int n = 0, f = 0; p[n++] = ini; v[ini] = true;
            while (n > 0) { int q = p[--n], x = q & 15, z = q >> 4 & 15, y = q >> 8; if (y == 0) f |= 1; else if (!v[q - 256]) { v[q - 256] = true; p[n++] = q - 256; } if (y == 15) f |= 2; else if (!v[q + 256]) { v[q + 256] = true; p[n++] = q + 256; } if (z == 0) f |= 4; else if (!v[q - 16]) { v[q - 16] = true; p[n++] = q - 16; } if (z == 15) f |= 8; else if (!v[q + 16]) { v[q + 16] = true; p[n++] = q + 16; } if (x == 0) f |= 16; else if (!v[q - 1]) { v[q - 1] = true; p[n++] = q - 1; } if (x == 15) f |= 32; else if (!v[q + 1]) { v[q + 1] = true; p[n++] = q + 1; } }
            for (int a = 0; a < 6; a++) if ((f & 1 << a) != 0) r |= (long) f << a * 6;
        } return r;
    }

    private int R = -1, L; private int[] marca, fq; private byte[] dirs, ent; private int quadro; final ArrayList<Sec> visiveis = new ArrayList<Sec>();
    /** Percorre as seções a partir da câmera, sem atravessar rocha maciça nem voltar para trás. */
    void ver(double x, double y, double z, int dist, float[] planos) {
        visiveis.clear(); if (w == null) return; int r = dist + 1; if (r != R) { R = r; L = 2 * r + 1; marca = new int[L * L * 16]; dirs = new byte[L * L * 16]; ent = new byte[L * L * 16]; fq = new int[L * L * 16]; quadro = 0; } quadro++;
        int cx = Mth.floor(x) >> 4, cy = Mth.floor(y) >> 4, cz = Mth.floor(z) >> 4, n = 0; if (cy >= 0 && cy < 16) { int i = (cy * L + r) * L + r; marca[i] = quadro; dirs[i] = 0; ent[i] = -1; fq[n++] = i; } else { int q = cy < 0 ? 0 : 15; for (int a = 0; a < L; a++) for (int b = 0; b < L; b++) { int i = (q * L + a) * L + b; if (!dentro(planos, (cx + b - r) * 16 - x, q * 16 - y, (cz + a - r) * 16 - z)) continue; marca[i] = quadro; dirs[i] = 0; ent[i] = -1; fq[n++] = i; } }
        secoes = 0; for (int k = 0; k < n; k++) {
            int i = fq[k], bx = i % L, bz = i / L % L, by = i / (L * L); Sec[] c = cols.get(Mth.chunkKey(cx + bx - r, cz + bz - r)); Sec s = c == null ? null : c[by]; if (s != null && s.feita >= 0) { visiveis.add(s); secoes++; } int dd = dirs[i], en = ent[i]; long vis = s == null ? -1 : s.vis;
            for (int d = 0; d < 6; d++) {
                if ((dd & 1 << Dir.opp(d)) != 0 || en >= 0 && (vis >> en * 6 + d & 1) == 0) continue; int X = bx + Dir.X[d], Y = by + Dir.Y[d], Z = bz + Dir.Z[d]; if (X < 0 || Z < 0 || Y < 0 || X >= L || Z >= L || Y > 15) continue; int j = (Y * L + Z) * L + X; if (marca[j] == quadro) continue; int ax = X - r, az = Z - r; if (ax * ax + az * az > (dist + 0.8f) * (dist + 0.8f)) continue; if (!dentro(planos, (cx + ax) * 16 - x, Y * 16 - y, (cz + az) * 16 - z)) continue;
                marca[j] = quadro; dirs[j] = (byte) (dd | 1 << d); ent[j] = (byte) Dir.opp(d); fq[n++] = j;
            }
        }
    }
    /** Caixa 16³ (canto relativo à câmera) dentro da pirâmide de visão? */
    static boolean dentro(float[] p, double x, double y, double z) { for (int i = 0; i < 24; i += 4) { double a = p[i] > 0 ? x + 17 : x - 1, b = p[i + 1] > 0 ? y + 17 : y - 1, c = p[i + 2] > 0 ? z + 17 : z - 1; if (p[i] * a + p[i + 1] * b + p[i + 2] * c + p[i + 3] < 0) return false; } return true; }

    // ------------------------------------------------------------------ desenhar
    void desenhar(int camada, ShaderProgram sp, double x, double y, double z) { desenhar(camada, sp, x, y, z, visiveis); }
    void desenhar(int camada, ShaderProgram sp, double x, double y, double z, ArrayList<Sec> visiveis) {
        GL20 gl = Gdx.gl20; int p = sp.getAttributeLocation("a_pos"), u = sp.getAttributeLocation("a_uv"), l = sp.getAttributeLocation("a_luz"), c = sp.getAttributeLocation("a_cor"), off = sp.getUniformLocation("u_off"); gl.glEnableVertexAttribArray(p); if (u >= 0) gl.glEnableVertexAttribArray(u); if (l >= 0) gl.glEnableVertexAttribArray(l); if (c >= 0) gl.glEnableVertexAttribArray(c); Gfx.ligarIndices(); int t = visiveis.size();
        for (int k = 0; k < t; k++) {
            Sec s = visiveis.get(camada == Block.TRANSLUCIDO ? t - 1 - k : k); int n = s.nv[camada]; if (n == 0) continue; gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, s.vbo[camada]); gl.glUniform3f(off, (float) (s.x * 16 - x), (float) (s.y * 16 - y), (float) (s.z * 16 - z));
            for (int i = 0; i < n; i += Gfx.QMAX * 4) { int q = Math.min(n - i, Gfx.QMAX * 4) / 4, b = i * PASSO; gl.glVertexAttribPointer(p, 4, GL20.GL_SHORT, false, PASSO, b); if (u >= 0) gl.glVertexAttribPointer(u, 2, GL20.GL_UNSIGNED_SHORT, false, PASSO, b + 8); if (l >= 0) gl.glVertexAttribPointer(l, 4, GL20.GL_UNSIGNED_BYTE, false, PASSO, b + 12); if (c >= 0) gl.glVertexAttribPointer(c, 4, GL20.GL_UNSIGNED_BYTE, true, PASSO, b + 16); gl.glDrawElements(GL20.GL_TRIANGLES, q * 6, GL20.GL_UNSIGNED_SHORT, 0); Gfx.desenhos++; Gfx.triangulos += q * 2; }
        }
        gl.glDisableVertexAttribArray(p); if (u >= 0) gl.glDisableVertexAttribArray(u); if (l >= 0) gl.glDisableVertexAttribArray(l); if (c >= 0) gl.glDisableVertexAttribArray(c); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0);
    }
}
