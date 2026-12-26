package com.triolevelup.sementerra.world;

import com.badlogic.gdx.utils.IntMap;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Data;
import java.util.ArrayList;
import java.util.List;

/** Coluna de 16×16×256 blocos. */
public final class Chunk {
    public static final int H = 256;
    public final int cx, cz;
    public final Section[] sec = new Section[16];
    public final byte[] bioma = new byte[256];
    /** y do primeiro ar acima do bloco mais alto que tampa a chuva. */
    public final short[] topo = new short[256];
    public final IntMap<BlockEntity> bes = new IntMap<BlockEntity>();
    /** Mudou em relação ao que o gerador faria: precisa ser salvo. */
    public boolean modificado;
    /** Luz já costurada com os vizinhos presentes. */
    public boolean costurado;
    /** Criaturas a nascer quando o chunk entrar no mundo (vindas da geração ou do arquivo). */
    public List<Data> nascer = new ArrayList<Data>();
    /** Entidades de bloco pendentes (estruturas/arquivo): posição -> dados. */
    public List<Data> beDados = new ArrayList<Data>();
    /** Ticks agendados que estavam pendentes quando a coluna foi guardada. */
    public List<Data> agenda = new ArrayList<Data>();
    public long visto;
    /** Quantas criaturas foram gravadas com a coluna da última vez. */
    public int salvoCom;
    /** Marca de estruturas já povoadas etc. */
    public boolean povoado;

    // cores suavizadas (cliente)
    public int[] corGrama, corFolha, corAgua;
    /** Menor altura do terreno na coluna (cliente): o que fica todo abaixo dela não projeta sombra. */
    public int baixo;

    public Chunk(int cx, int cz) { this.cx = cx; this.cz = cz; }

    public static int beKey(int x, int y, int z) { return y << 8 | (z & 15) << 4 | (x & 15); }

    public int id(int x, int y, int z) {
        if (y < 0 || y >= H) return 0;
        Section s = sec[y >> 4];
        return s == null ? 0 : s.id[(y & 15) << 8 | (z & 15) << 4 | (x & 15)];
    }

    public int meta(int x, int y, int z) {
        if (y < 0 || y >= H) return 0;
        Section s = sec[y >> 4];
        return s == null ? 0 : s.meta[(y & 15) << 8 | (z & 15) << 4 | (x & 15)] & 255;
    }

    /** Escrita crua: não avisa vizinhos nem recalcula luz (geração). */
    public void set(int x, int y, int z, int id, int meta) {
        if (y < 0 || y >= H) return;
        Section s = sec[y >> 4];
        if (s == null) { if (id == 0) return; s = novaSecao(y >> 4); }
        int i = (y & 15) << 8 | (z & 15) << 4 | (x & 15);
        int v = s.id[i];
        if (v != id) {
            if (v == 0) s.cheios++; else if (id == 0) s.cheios--;
            if (Blocks.ALL[v].sorteado) s.sorteados--;
            if (Blocks.ALL[id].sorteado) s.sorteados++;
            s.id[i] = (short) id;
        }
        s.meta[i] = (byte) meta;
    }

    public Section novaSecao(int i) {
        Section s = new Section();
        if (ceuPadrao) java.util.Arrays.fill(s.luz, (short) 0xF000);
        return sec[i] = s;
    }

    /** Seções novas nascem com céu cheio? (dimensões sem céu usam false) */
    public boolean ceuPadrao = true;

    public void recalcTopo(int x, int z) {
        for (int y = H - 1; y >= 0; y--) {
            Section s = sec[y >> 4];
            if (s == null || s.cheios == 0) { y &= ~15; continue; }
            Block b = Blocks.ALL[s.id[(y & 15) << 8 | z << 4 | x]];
            if (b.id != 0 && (b.solido || b.liquido || b.opacidade > 0)) { topo[z << 4 | x] = (short) (y + 1); return; }
        }
        topo[z << 4 | x] = 0;
    }

    public void recalcTopos() { for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) recalcTopo(x, z); }
}
