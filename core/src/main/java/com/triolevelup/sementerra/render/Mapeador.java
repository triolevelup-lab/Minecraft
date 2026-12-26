package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.LongMap;
import com.badlogic.gdx.utils.BufferUtils;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Chunk;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.IntBuffer;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Mapa que se desenha sozinho enquanto o jogador explora: regiões de 128×128 blocos, uma cor por coluna. */
public final class Mapeador {
    static final int R = 128; public static final class Regiao { public final int x, z; final int[] cor = new int[R * R]; public int tex; boolean muda = true, grava, enviada; Regiao(int x, int z) { this.x = x; this.z = z; } }
    /** Pasta onde os mapas ficam guardados (null = só na memória). */
    public File pasta; private ClientWorld w; private long seed; private int giro; private final LongMap<Regiao> regs = new LongMap<Regiao>(); private final LongMap<Long> visto = new LongMap<Long>();

    private void trocar(Cliente c) { fechar(); w = c.w; seed = c.seed; giro = 0; ler(); }
    public void fechar() { gravar(); for (Regiao r : regs.values()) if (r.tex != 0) Gdx.gl20.glDeleteTexture(r.tex); regs.clear(); visto.clear(); w = null; }

    /** Um passo: olha algumas colunas em volta do jogador, das mais perto às mais longe. */
    public void tick(Cliente c) {
        if (c.w != w) trocar(c); if (w == null) return; int px = c.eu.bx() >> 4, pz = c.eu.bz() >> 4; for (int k = 0, f = 0; k < 90 && f < 4; k++) { int n = giro++ % 441, ray = 0, resto = n; while (resto >= (ray == 0 ? 1 : ray * 8)) { resto -= ray == 0 ? 1 : ray * 8; ray++; } int dx = 0, dz = 0; if (ray > 0) { int lado = resto / (ray * 2), o = resto % (ray * 2); dx = lado == 0 ? -ray + o : lado == 1 ? ray : lado == 2 ? ray - o : -ray; dz = lado == 0 ? -ray : lado == 1 ? -ray + o : lado == 2 ? ray : ray - o; } if (coluna(px + dx, pz + dz, ray < 2 ? 40 : 400)) f++; }
    }
    /** Desenha uma coluna; falso se ela não chegou ou foi vista há pouco. */
    private boolean coluna(int cx, int cz, int cada) {
        Chunk ch = w.chunk(cx, cz); if (ch == null || w.chunk(cx, cz - 1) == null) return false; long k = Mth.chunkKey(cx, cz); Long v = visto.get(k); if (v != null && w.tempo - v < cada) return false; visto.put(k, w.tempo); int rx = cx * 16 >> 7, rz = cz * 16 >> 7; long rk = Mth.chunkKey(rx, rz); Regiao r = regs.get(rk); if (r == null) regs.put(rk, r = new Regiao(rx, rz)); boolean m = false;
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) { int X = cx * 16 + x, Z = cz * 16 + z, c = cor(X, Z), i = (Z & 127) * R + (X & 127); if (r.cor[i] != c) { r.cor[i] = c; m = true; } } if (m) { r.muda = true; r.grava = true; } return true;
    }
    private int cor(int x, int z) {
        int y = w.dim.temCeu ? w.topo(x, z) : teto(x, z), id = 0; Block b = null; while (y > 0) { id = w.id(x, y, z); b = Blocks.ALL[id]; if (id != 0 && b.tex[1] != 0 && !Itens3D.plano(b)) break; y--; } if (b == null || y <= 0) return 0xFF000000 | 0x101018;
        int c = Atlas.media(b.tex[1]); if (b.tinta != Block.T_NADA) { int t = w.tinta(b, x, z); c = (c >> 16 & 255) * (t >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (t >> 8 & 255) / 255 << 8 | (c & 255) * (t & 255) / 255; }
        if (b.liquido) { int f = y; while (f > 0 && Blocks.ALL[w.id(x, f, z)].liquido) f--; return 0xFF000000 | Mth.shade(b.tinta == Block.T_AGUA ? w.tinta(b, x, z) : c, Mth.clamp(1.02f - (y - f) * 0.045f, 0.5f, 1)); } int n = w.dim.temCeu ? w.topo(x, z - 1) : teto(x, z - 1); return 0xFF000000 | Mth.shade(c, n > y ? 0.78f : n < y ? 1.12f : 0.96f);
    }
    /** Em dimensões com teto, olha o chão na altura do jogador. */
    private int teto(int x, int z) { int y = alt; if (w.id(x, y, z) == 0) { while (y > 1 && w.id(x, y, z) == 0) y--; return y; } while (y < 240 && w.id(x, y + 1, z) != 0) y++; return y; }
    public int alt = 60;

    private static final IntBuffer BUF = BufferUtils.newByteBuffer(R * R * 4).order(java.nio.ByteOrder.nativeOrder()).asIntBuffer(); private static final int[] LIN = new int[R * R]; private int enviadas;
    /** Textura da região (0 se nunca vista). */
    public int textura(int rx, int rz) {
        Regiao r = regs.get(Mth.chunkKey(rx, rz)); if (r == null) return 0; GL20 g = Gdx.gl20; if (r.tex == 0) { r.tex = g.glGenTexture(); g.glBindTexture(GL20.GL_TEXTURE_2D, r.tex); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, GL20.GL_NEAREST); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, GL20.GL_NEAREST); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE); g.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE); r.muda = true; }
        if (r.muda && (enviadas++ & 3) == 0 || r.muda && r.tex != 0 && !r.enviada) { r.muda = false; r.enviada = true; for (int i = 0; i < LIN.length; i++) { int c = r.cor[i]; LIN[i] = c & 0xFF00FF00 | (c & 255) << 16 | c >> 16 & 255; } BUF.clear(); BUF.put(LIN); BUF.flip(); g.glBindTexture(GL20.GL_TEXTURE_2D, r.tex); g.glTexImage2D(GL20.GL_TEXTURE_2D, 0, GL20.GL_RGBA, R, R, 0, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, BUF); } return r.tex;
    }

    // ------------------------------------------------------------------ disco
    private File arq() { return pasta == null || w == null ? null : new File(pasta, "mapa_" + Long.toHexString(seed) + "_" + w.dim.id + ".gz"); }
    private void gravar() {
        File f = arq(); if (f == null || regs.size == 0) return; boolean g = false; for (Regiao r : regs.values()) g |= r.grava; if (!g) return; try { pasta.mkdirs(); DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(new FileOutputStream(f)), 1 << 16)); o.writeInt(regs.size); for (Regiao r : regs.values()) { o.writeInt(r.x); o.writeInt(r.z); for (int c : r.cor) o.writeInt(c); } o.close(); } catch (Exception e) { System.err.println("mapa: " + e); }
    }
    private void ler() { File f = arq(); if (f == null || !f.exists()) return; try { DataInputStream i = new DataInputStream(new BufferedInputStream(new GZIPInputStream(new FileInputStream(f)), 1 << 16)); int n = i.readInt(); for (int k = 0; k < n && k < 4096; k++) { Regiao r = new Regiao(i.readInt(), i.readInt()); for (int q = 0; q < r.cor.length; q++) r.cor[q] = i.readInt(); regs.put(Mth.chunkKey(r.x, r.z), r); } i.close(); } catch (Exception e) { System.err.println("mapa: " + e); } }
}
