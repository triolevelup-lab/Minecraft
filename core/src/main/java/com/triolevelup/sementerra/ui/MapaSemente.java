package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.triolevelup.sementerra.gen.Longe;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Dimension;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/** O mundo de uma semente visto de cima, antes de existir: ladrilhos calculados aos poucos em outra thread, do centro para fora. */
final class MapaSemente implements Runnable {
    private static final int N = Longe.N;
    private static final class Lad { int n, x, z, tex, visto; int[] cor; boolean fazendo, velho; int lado() { return Longe.CEL * N << n; } }
    final long seed; private volatile boolean vivo = true; volatile int[] nasce; volatile List<Longe.Vila> vilas = new ArrayList<Longe.Vila>(); /** Bioma do último lugar perguntado. */ volatile String bioma = ""; private volatile int perX, perZ; private volatile boolean pergunta;
    private final HashMap<Long, Lad> lads = new HashMap<Long, Lad>(); private final List<Lad> fila = new ArrayList<Lad>(); private double meioX, meioZ; private int quadro, enviados; private volatile int[] area = {0, 0, 0, 0}; private volatile boolean perto; private final IntBuffer buf = BufferUtils.newIntBuffer(N * N);

    MapaSemente(long s) { seed = s; Thread t = new Thread(null, this, "mapa da semente", 2 << 20); t.setDaemon(true); t.setPriority(Thread.NORM_PRIORITY - 1); t.start(); }
    /** Para a conta e solta as texturas. */
    synchronized void fechar() { vivo = false; notifyAll(); for (Lad l : lads.values()) if (l.tex != 0) Gdx.gl20.glDeleteTexture(l.tex); lads.clear(); fila.clear(); }
    /** As texturas sumiram junto com o contexto de vídeo: calcula tudo de novo. */
    synchronized void semVideo() { for (Lad l : lads.values()) l.tex = 0; }
    private static long chave(int n, int x, int z) { return (long) n << 58 ^ (x & 0x1FFFFFFFL) << 29 ^ z & 0x1FFFFFFFL; }
    /** Pergunta o bioma de um lugar; a resposta aparece em "bioma" logo depois. */
    void perguntar(int x, int z) { x &= ~7; z &= ~7; if (x == perX && z == perZ && !bioma.isEmpty()) return; synchronized (this) { perX = x; perZ = z; pergunta = true; notifyAll(); } }

    // ------------------------------------------------------------------ a conta
    @Override public void run() {
        try {
            Longe l = new Longe(Dimension.get(Dimension.SUPERFICIE), seed); nasce = l.nascer(); int[] feita = {1, 1, 0, 0}; java.util.HashSet<Long> obras = new java.util.HashSet<Long>();
            while (vivo) {
                Lad q = null; if (pergunta) { int x = perX, z = perZ; pergunta = false; bioma = l.bioma(x, z); } int[] a = area; if (a[2] > a[0] && (a[0] < feita[0] || a[1] < feita[1] || a[2] > feita[2] || a[3] > feita[3])) { feita = new int[]{a[0] - 512, a[1] - 512, a[2] + 512, a[3] + 512}; vilas = l.vilas(feita[0], feita[1], feita[2], feita[3], vilas); }
                synchronized (this) { double md = 1e18; for (Lad c : fila) { double d = Mth.sq((c.x + 0.5) * c.lado() - meioX) + Mth.sq((c.z + 0.5) * c.lado() - meioZ); if (d < md) { md = d; q = c; } } if (q != null) { fila.remove(q); q.fazendo = true; q.velho = false; } }
                if (q != null) { int[] c = pintar(l.folha(q.n, q.x, q.z), q.n); synchronized (this) { q.cor = c; q.fazendo = false; } continue; }
                boolean fez = false; for (Longe.Vila v : vilas) if (v.nome == null && v.x > a[0] && v.x < a[2] && v.z > a[1] && v.z < a[3]) { v.nome = l.nome(v); fez = true; break; }
                if (!fez && perto) { long mk = 0; double md = 1e18; int qx = 0, qz = 0; for (int z = a[1] >> 8; z <= a[3] >> 8; z++) for (int x = a[0] >> 8; x <= a[2] >> 8; x++) { long k = Mth.chunkKey(x, z); double d = Mth.sq(x * 256 + 128 - meioX) + Mth.sq(z * 256 + 128 - meioZ); if (d < md && !obras.contains(k)) { md = d; mk = k; qx = x; qz = z; } } if (md < 1e18) { fez = true; obras.add(mk); int[] o = l.obras(qx, qz); if (o != null) refazer(o); } }
                if (!fez) synchronized (this) { if (vivo && fila.isEmpty() && !pergunta) wait(200); }
            }
        } catch (InterruptedException e) { /* fechou */ } catch (Throwable e) { e.printStackTrace(); }
    }
    /** Uma construção apareceu: refaz os ladrilhos finos que ela toca (os antigos ficam na tela até lá). */
    private synchronized void refazer(int[] o) { for (Lad c : lads.values()) { int L = c.lado(); if (c.n < 2 && (c.x + 1) * L >= o[0] && c.x * L <= o[2] && (c.z + 1) * L >= o[1] && c.z * L <= o[3]) c.velho = true; } }
    /** Cores com relevo: encostas viradas para o noroeste clareiam, as outras escurecem; copas de árvore entram por cima do chão. */
    private static int[] pintar(Longe.Folha f, int n) {
        int M = Longe.M, k = Longe.CEL << n; int[] o = new int[N * N]; for (int j = 1; j <= N; j++) for (int i = 1; i <= N; i++) { int q = j * M + i, c = f.cor[q]; if (f.copa[q] != Longe.NADA) c = f.meia[q] == 0 ? f.copaCor[q] : Mth.mix(c, f.copaCor[q], 0.65f); float d = (alto(f, q) * 2 - alto(f, q - 1) - alto(f, q - M)) / 8f / k, s = f.agua[q] ? 1 : Mth.clamp(1 + d * 0.42f, 0.62f, 1.28f); int r = Math.min(255, (int) ((c >> 16 & 255) * s)), g = Math.min(255, (int) ((c >> 8 & 255) * s)), b = Math.min(255, (int) ((c & 255) * s)); o[(j - 1) * N + i - 1] = 0xFF000000 | b << 16 | g << 8 | r; } return o;
    }
    private static int alto(Longe.Folha f, int q) { return f.copa[q] != Longe.NADA && f.meia[q] == 0 ? f.copa[q] : f.topo[q]; }

    // ------------------------------------------------------------------ na tela
    /** Desenha a região com centro em (cx, cz); "b" é quantos blocos cabem num pixel da interface. */
    void desenhar(Pincel p, float x, float y, float w, float h, double cx, double cz, float b) {
        quadro++; enviados = 0; int n = 0; while (n < 6 && (Longe.CEL << n + 1) <= b * 0.75f) n++; int L = Longe.CEL * N << n; double x0 = cx - w * b / 2, z0 = cz - h * b / 2; int a0 = Mth.floor(x0 / L), a1 = Mth.floor((x0 + w * b) / L), c0 = Mth.floor(z0 / L), c1 = Mth.floor((z0 + h * b) / L); area = new int[]{(int) x0, (int) z0, (int) (x0 + w * b), (int) (z0 + h * b)}; perto = b <= 9;
        p.ret(x, y, w, h, 0x10131A); p.recorte(x, y, w, h); synchronized (this) {
            meioX = cx; meioZ = cz; fila.clear();
            for (int c = c0; c <= c1; c++) for (int a = a0; a <= a1; a++) {
                long k = chave(n, a, c); Lad l = lads.get(k); if (l == null) { lads.put(k, l = new Lad()); l.n = n; l.x = a; l.z = c; } if (!l.fazendo && (l.velho || l.cor == null && l.tex == 0)) fila.add(l); l.visto = quadro; float t = L / b, X = (float) (x + (a * (double) L - x0) / b), Y = (float) (y + (c * (double) L - z0) / b);
                if (pronta(l)) p.imagem(l.tex, X, Y, t, t, 0, 0, 1, 1, 0xFFFFFF, 255); else for (int m = 1; m <= 3; m++) { Lad g = lads.get(chave(n + m, a >> m, c >> m)); if (g == null || !pronta(g)) continue; float u = (a & (1 << m) - 1) / (float) (1 << m), v = (c & (1 << m) - 1) / (float) (1 << m), q = 1f / (1 << m); p.imagem(g.tex, X, Y, t, t, u, v, u + q, v + q, 0xFFFFFF, 255); break; }
            }
            if (lads.size() > 1400) for (Iterator<Lad> i = lads.values().iterator(); i.hasNext(); ) { Lad l = i.next(); if (l.fazendo || quadro - l.visto < 90) continue; if (l.tex != 0) Gdx.gl20.glDeleteTexture(l.tex); i.remove(); } if (!fila.isEmpty()) notifyAll();
        } p.semRecorte();
    }
    /** Vilas, o lugar de nascer, o norte e a escala por cima do mapa. */
    void marcas(Pincel p, Ui u, float x, float y, float w, float h, double cx, double cz, float b, int[] lugar, boolean grande) {
        float mx = x + w / 2, my = y + h / 2; Longe.Vila perto = null; float pd = 14; for (Longe.Vila v : vilas) { float X = (float) (mx + (v.x - cx) / b), Y = (float) (my + (v.z - cz) / b); if (X < x - 6 || Y < y - 6 || X > x + w + 6 || Y > y + h + 6) continue; float d = Math.max(Math.abs(u.x - X), Math.abs(u.y - Y)); if (grande && d < pd) { pd = d; perto = v; } casa(p, X, Y, grande ? 1 : 0.8f); }
        if (grande) { placas.clear(); if (perto != null) placa(p, perto, mx, my, cx, cz, b, x, y, w, h, 0xFFE68A); List<Longe.Vila> o = vilas; if (b <= 9) for (int d = 1; d <= 6; d++) for (Longe.Vila v : o) { double q = Math.max(Math.abs(v.x - cx) / w, Math.abs(v.z - cz) / h) / b * 12; if (v != perto && q >= d - 1 && q < d) placa(p, v, mx, my, cx, cz, b, x, y, w, h, 0xFFFFFF); } }
        int[] n = nasce; if (n != null) { float X = (float) (mx + (n[0] - cx) / b), Y = (float) (my + (n[2] - cz) / b); if (lugar == null) bandeira(p, X, Y, 0xE84A3C); else p.ret(X - 1.5f, Y - 1.5f, 3, 3, 0xE84A3C, 200); } if (lugar != null) bandeira(p, (float) (mx + (lugar[0] - cx) / b), (float) (my + (lugar[1] - cz) / b), 0x5AD04A);
        p.centro("N", x + w - 8, y + 9, 0xFFFFFF); for (int i = 0; i < 4; i++) p.ret(x + w - 8.5f - i, y + 3 + i, 1 + i * 2, 1, 0xFFE68A); if (!grande) return; int[] tam = {20, 50, 100, 200, 500, 1000, 2000, 5000}; int t = tam[0]; for (int q : tam) if (q / b <= 90) t = q; float L = t / b; p.ret(x + 5, y + h - 8, L + 2, 4, 0, 180); p.ret(x + 6, y + h - 7, L, 2, 0xFFFFFF); p.texto(t + " blocos", x + 6, y + h - 19, 0xFFFFFF);
    }
    /** Nome de vila com fundo escuro, só se não atropelar outro já escrito. */
    private void placa(Pincel p, Longe.Vila v, float mx, float my, double cx, double cz, float b, float x, float y, float w, float h, int cor) {
        if (v.nome == null) return; float X = (float) (mx + (v.x - cx) / b), Y = (float) (my + (v.z - cz) / b), l = Fonte.larg(v.nome) + 6; if (X < x || Y < y || X > x + w || Y > y + h - 6) return; float X0 = (int) Mth.clamp(X - l / 2, x + 1, x + w - l - 1), Y0 = (int) (Y + 7); for (float[] q : placas) if (X0 < q[0] + q[2] && q[0] < X0 + l && Y0 < q[1] + 12 && q[1] < Y0 + 12) return; placas.add(new float[]{X0, Y0, l}); p.ret(X0, Y0, l, 11, 0x0E1118, 150); p.texto(v.nome, X0 + 3, Y0 + 2, cor);
    }
    private final List<float[]> placas = new ArrayList<float[]>();
    private static void casa(Pincel p, float x, float y, float k) { for (int i = 0; i < 5; i++) p.ret(x - (i + 2) * k, y + (i - 5) * k, (2 * i + 4) * k, k * 1.01f, 0x000000); p.ret(x - 4 * k, y, 8 * k, 5 * k, 0x000000); for (int i = 0; i < 4; i++) p.ret(x - (i + 1) * k, y + (i - 4) * k, (2 * i + 2) * k, k * 1.01f, 0xD8503A); p.ret(x - 3 * k, y, 6 * k, 4 * k, 0xF4E2B8); p.ret(x - k, y + k, 2 * k, 3 * k, 0x7A4A28); }
    private static void bandeira(Pincel p, float x, float y, int cor) { p.ret(x - 1, y - 13, 10, 8, 0); p.ret(x - 1, y - 13, 3, 14, 0); p.ret(x - 2.5f, y - 0.5f, 6, 2.5f, 0, 150); p.ret(x, y - 12, 1, 12, 0xF4F4F4); p.ret(x + 1, y - 12, 7, 6, cor); p.ret(x + 1, y - 12, 7, 1.5f, Mth.shade(cor, 1.25f)); }
    private boolean pronta(Lad l) {
        int[] c = l.cor; if (c == null) return l.tex != 0; if (enviados++ > 40) return l.tex != 0; l.cor = null; GL20 g = Gdx.gl20; boolean nova = l.tex == 0; if (nova) l.tex = g.glGenTexture(); g.glBindTexture(GL20.GL_TEXTURE_2D, l.tex); if (nova) { g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, GL20.GL_NEAREST); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, GL20.GL_NEAREST); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE); }
        buf.clear(); buf.put(c); buf.flip(); g.glTexImage2D(GL20.GL_TEXTURE_2D, 0, GL20.GL_RGBA, N, N, 0, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, buf); return true;
    }
}
