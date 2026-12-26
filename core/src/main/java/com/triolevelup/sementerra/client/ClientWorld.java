package com.triolevelup.sementerra.client;

import com.badlogic.gdx.utils.LongMap;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Dimension;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** O pedaço do mundo que este aparelho conhece. */
public final class ClientWorld extends World {
    private final Cliente cli;
    /** Seções cuja malha precisa ser refeita: coluna -> um bit por seção. */
    public final LongMap<int[]> sujas = new LongMap<int[]>();
    /** Colunas que saíram e ainda têm malha na placa de vídeo. */
    public final ArrayList<Long> largadas = new ArrayList<Long>();
    private final ArrayList<Player> jogs = new ArrayList<Player>();

    /** Quem quer saber dos chunks que chegam e saem (o horizonte distante guarda a silhueta deles). */
    public interface Ouvinte { void chunk(Chunk c, boolean saiu); }
    public Ouvinte ouvinte;

    public ClientWorld(Dimension d, long seed, Cliente c) { super(d, seed, true); cli = c; }

    @Override public List<Player> jogadores() { jogs.clear(); for (Entity e : entidades) if (e instanceof Player) jogs.add((Player) e); return jogs; }

    // ------------------------------------------------------------------ colunas
    void instalar(Chunk c) {
        long k = Mth.chunkKey(c.cx, c.cz); Chunk v = chunks.get(k); if (v != null) for (BlockEntity b : v.bes.values()) { b.sair(false); b.removida = true; } chunks.put(k, c); esquecerCache(); if (ouvinte != null) ouvinte.chunk(c, false);
        for (Data d : c.beDados) { int x = d.i("x"), y = d.i("y"), z = d.i("z"); Block b = Blocks.ALL[c.id(x, y, z)]; BlockEntity e = b.novaEntidade(); if (e == null) continue; porBE(e, x, y, z, b); if (d.data("s") != null) e.lerSync(d.data("s")); } c.beDados.clear();
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (pronta(c.cx + a, c.cz + b)) sujar(c.cx + a, c.cz + b, 0xFFFF);
    }
    void largar(int cx, int cz) { Chunk c = chunks.remove(Mth.chunkKey(cx, cz)); esquecerCache(); if (c == null) return; if (ouvinte != null) ouvinte.chunk(c, true); for (BlockEntity b : c.bes.values()) { b.sair(false); b.removida = true; } sujas.remove(Mth.chunkKey(cx, cz)); largadas.add(Mth.chunkKey(cx, cz)); }
    /** Tem os oito vizinhos? Só então a malha pode ser feita sem buracos. */
    public boolean pronta(int cx, int cz) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (chunk(cx + a, cz + b) == null) return false; return true; }

    private void sujar(int cx, int cz, int bits) { long k = Mth.chunkKey(cx, cz); int[] m = sujas.get(k); if (m == null) sujas.put(k, m = new int[1]); m[0] |= bits; }
    private void sujarSec(int cx, int sy, int cz) { if (sy >= 0 && sy < 16) sujar(cx, cz, 1 << sy); }
    @Override public void luzMudou(int cx, int sy, int cz) { sujarSec(cx, sy, cz); }
    @Override protected void mudouBloco(int x, int y, int z, int id, int meta) {
        int cx = x >> 4, cz = z >> 4, s = y >> 4, lx = x & 15, ly = y & 15, lz = z & 15; for (int a = lx == 0 ? -1 : 0; a <= (lx == 15 ? 1 : 0); a++) for (int b = lz == 0 ? -1 : 0; b <= (lz == 15 ? 1 : 0); b++) for (int q = ly == 0 ? -1 : 0; q <= (ly == 15 ? 1 : 0); q++) sujarSec(cx + a, s + q, cz + b);
        ultimaMudanca = tempo;
    }
    public long ultimaMudanca;

    /** Cores de grama, folha e água suavizadas entre biomas vizinhos. */
    public void cores(Chunk c) {
        if (c.corGrama != null) return; int R = 3; int[] g = new int[256], f = new int[256], a = new int[256]; int bx = c.cx << 4, bz = c.cz << 4; int L = 16 + 2 * R; Biome[] m = new Biome[L * L]; boolean igual = true; for (int z = 0; z < L; z++) for (int x = 0; x < L; x++) { m[z * L + x] = bioma(bx + x - R, bz + z - R); if (m[z * L + x] != m[0]) igual = false; }
        if (igual) { java.util.Arrays.fill(g, m[0].grama); java.util.Arrays.fill(f, m[0].folha); java.util.Arrays.fill(a, m[0].agua); }
        else for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) { long r = 0, v = 0, b = 0, r2 = 0, v2 = 0, b2 = 0, r3 = 0, v3 = 0, b3 = 0; int n = 0; for (int q = 0; q <= 2 * R; q++) for (int p = 0; p <= 2 * R; p++) { Biome o = m[(z + q) * L + x + p]; n++; r += o.grama >> 16 & 255; v += o.grama >> 8 & 255; b += o.grama & 255; r2 += o.folha >> 16 & 255; v2 += o.folha >> 8 & 255; b2 += o.folha & 255; r3 += o.agua >> 16 & 255; v3 += o.agua >> 8 & 255; b3 += o.agua & 255; } int i = z << 4 | x; g[i] = (int) (r / n) << 16 | (int) (v / n) << 8 | (int) (b / n); f[i] = (int) (r2 / n) << 16 | (int) (v2 / n) << 8 | (int) (b2 / n); a[i] = (int) (r3 / n) << 16 | (int) (v3 / n) << 8 | (int) (b3 / n); }
        c.corGrama = g; c.corFolha = f; c.corAgua = a;
    }

    /** Cor de um bloco tingido pelo bioma. */
    public int tinta(Block b, int x, int z) { int t = b.tinta; if (t >= 0) return t; Chunk c = chunk(x >> 4, z >> 4); if (t == Block.T_NADA || c == null) return 0xFFFFFF; cores(c); int i = (z & 15) << 4 | x & 15; return t == Block.T_GRAMA ? c.corGrama[i] : t == Block.T_FOLHA ? c.corFolha[i] : c.corAgua[i]; }

    // ------------------------------------------------------------------ previsões viram som e partículas na hora
    @Override public void som(int n, double x, double y, double z, float vol, float tom) { cli.palco.som(n, x, y, z, vol, tom); }
    @Override public void fx(int t, double x, double y, double z, int n, float esp, float vel, int dado) { cli.palco.fx(t, x, y, z, n, esp, vel, dado); }
}
