package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.BufferUtils;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.tex.Anim;
import com.triolevelup.sementerra.tex.Canvas;
import com.triolevelup.sementerra.tex.Dyn;
import com.triolevelup.sementerra.tex.Tiles;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Textura única com todos os ladrilhos 16×16, pintados pelo próprio jogo, com reduções próprias por ladrilho (sem vazar o vizinho). */
public final class Atlas {
    public static final int L = Tiles.SIDE * 16, NIVEIS = 11;
    public final Texture tex; private final TextureRegion[] reg = new TextureRegion[Tiles.MAX];
    /** Pintura pronta (ARGB), guardada para ícones, itens em 3D e partículas. */
    private static int[][] px;
    /** Andamento da pintura, 0..1 (lido pela tela de abertura). */
    public static volatile float andamento;

    /** Pinta tudo (demora um pouco; pode rodar fora da thread de vídeo). */
    public static synchronized void pintar() {
        if (px != null) return; Items.init(); com.triolevelup.sementerra.tex.Sprites.init(); com.triolevelup.sementerra.ui.Fonte.init(); com.triolevelup.sementerra.ui.Icones.init(); Anim.TODAS.size(); final int n = Tiles.count(); final int[][] p = new int[Tiles.MAX][]; final AtomicInteger prox = new AtomicInteger(); int k = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors())); Thread[] ts = new Thread[k];
        for (int i = 0; i < k; i++) { ts[i] = new Thread(null, new Runnable() { @Override public void run() { int q; while ((q = prox.getAndIncrement()) < n) { try { p[q] = Tiles.paint(q).p; } catch (RuntimeException e) { System.err.println("ladrilho " + Tiles.name(q) + ": " + e); p[q] = Tiles.paint(0).p; } if ((q & 31) == 0) andamento = q / (float) n; } } }, "pintor-" + i, 1 << 20); ts[i].start(); }
        for (Thread t : ts) try { t.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } px = p; andamento = 1;
    }
    /** Pixels ARGB de um ladrilho. */
    public static int[] pixels(int t) { int[] a = px[t]; return a == null ? px[0] : a; }
    /** Cor média dos pixels visíveis. */
    public static int media(int t) { int[] a = pixels(t); long r = 0, g = 0, b = 0; int n = 0; for (int q : a) if (q >>> 24 > 127) { r += q >> 16 & 255; g += q >> 8 & 255; b += q & 255; n++; } return n == 0 ? 0x808080 : (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n); }

    public Atlas() {
        pintar(); Pixmap pm = new Pixmap(L, L, Pixmap.Format.RGBA8888); pm.setBlending(Pixmap.Blending.None); tex = new Texture(pm); pm.dispose(); tex.bind();
        int[][] n = new int[Tiles.MAX][]; for (int i = 0; i < Tiles.MAX; i++) n[i] = px[i]; int s = 16;
        for (int niv = 0; niv < NIVEIS; niv++) {
            int lado = Math.max(1, L >> niv); ByteBuffer b = BufferUtils.newByteBuffer(lado * lado * 4);
            if (s >= 1) { for (int t = 0; t < Tiles.MAX; t++) { int[] a = n[t]; if (a == null) continue; int ox = (t % Tiles.SIDE) * s, oy = (t / Tiles.SIDE) * s; for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) cor(b, ((oy + y) * lado + ox + x) * 4, a[y * s + x]); } if (s > 1) for (int t = 0; t < Tiles.MAX; t++) if (n[t] != null) n[t] = metade(n[t], s); s >>= 1; ult = lado; }
            else for (int i = 0; i < lado * lado; i++) cor(b, i * 4, 0xFF808080);
            b.position(0); b.limit(lado * lado * 4); Gdx.gl.glTexImage2D(GL20.GL_TEXTURE_2D, niv, GL20.GL_RGBA, lado, lado, 0, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, b);
        }
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, GL20.GL_NEAREST_MIPMAP_LINEAR); Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, GL20.GL_NEAREST);
        Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE); Gdx.gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE);
    }
    private int ult;
    private static void cor(ByteBuffer b, int i, int c) { b.put(i, (byte) (c >> 16)); b.put(i + 1, (byte) (c >> 8)); b.put(i + 2, (byte) c); b.put(i + 3, (byte) (c >>> 24)); }

    /** Reduz à metade ponderando pela opacidade; o recorte não some de longe. */
    private static int[] metade(int[] a, int s) {
        int h = s / 2; int[] o = new int[h * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < h; x++) { int r = 0, g = 0, b = 0, al = 0, mx = 0; for (int k = 0; k < 4; k++) { int c = a[(y * 2 + (k >> 1)) * s + x * 2 + (k & 1)], q = c >>> 24; r += (c >> 16 & 255) * q; g += (c >> 8 & 255) * q; b += (c & 255) * q; al += q; mx = Math.max(mx, q); } int m = al == 0 ? 0 : Math.min(255, (al / 4 + mx) / 2); if (al == 0) { o[y * h + x] = 0; continue; } o[y * h + x] = m << 24 | r / al << 16 | g / al << 8 | b / al; } return o;
    }

    private final ByteBuffer tmp = BufferUtils.newByteBuffer(16 * 16 * 4);
    private void subir(int t, int[] a) {
        px[t] = a; int s = 16; int ox = t % Tiles.SIDE, oy = t / Tiles.SIDE;
        for (int niv = 0; niv < 5; niv++) { tmp.clear(); for (int i = 0; i < s * s; i++) cor(tmp, i * 4, a[i]); tmp.position(0); tmp.limit(s * s * 4); Gdx.gl.glTexSubImage2D(GL20.GL_TEXTURE_2D, niv, ox * s, oy * s, s, s, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, tmp); if (s > 1) a = metade(a, s); s >>= 1; }
    }
    private int quadro = -1;
    /** Sobe ladrilhos criados durante o jogo e avança os animados (água, lava, fogo, portais). */
    public void atualizar(float tempo) {
        List<Object[]> l = Dyn.pegar(); int q = (int) (tempo * 12); if (l == null && q == quadro) return; tex.bind();
        if (l != null) for (Object[] o : l) subir((Integer) o[0], ((Canvas) o[1]).p); if (q != quadro) { quadro = q; for (int i = 0; i < Anim.TODAS.size(); i++) { Anim a = Anim.TODAS.get(i); if ((q + i) % a.cada == 0) subir(a.tile, a.quadro(q / a.cada)); } }
    }

    public TextureRegion regiao(int t) { TextureRegion r = reg[t]; if (r == null) { reg[t] = r = new TextureRegion(tex, t % Tiles.SIDE * 16, t / Tiles.SIDE * 16, 16, 16); } return r; }
    public void dispose() { tex.dispose(); }
}
