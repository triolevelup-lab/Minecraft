package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.world.World;

/** Onde árvores e construções escrevem blocos: um chunk em geração ou o mundo vivo. */
public abstract class Obra {
    public abstract int id(int x, int y, int z);
    public abstract int meta(int x, int y, int z);
    public abstract void set(int x, int y, int z, int id, int meta);
    /** A região interessa (para pular trabalho fora do chunk)? */
    public boolean toca(int x0, int z0, int x1, int z1) { return true; }
    /** Dados de baú, gerador de monstros etc. */
    public void dados(int x, int y, int z, Data d) {}
    /** Criatura que nasce junto com a construção. */
    public void nascer(String especie, double x, double y, double z, Data extra) {}

    public final void set(int x, int y, int z, Block b, int meta) { set(x, y, z, b.id, meta); }
    public final void set(int x, int y, int z, Block b) { set(x, y, z, b.id, 0); }
    public final Block bloco(int x, int y, int z) { return Blocks.ALL[id(x, y, z)]; }
    /** Pode ser coberto por folhas e galhos? */
    public final boolean vago(int x, int y, int z) { Block b = bloco(x, y, z); return b.id == 0 || b.substituivel || b.planta || b.familia.equals("folhas") || !b.solido && !b.liquido; }
    public final void folha(int x, int y, int z, int id, int meta) { Block b = bloco(x, y, z); if (b.id == 0 || b.substituivel || !b.solido && !b.liquido) set(x, y, z, id, meta); }
    public final void tronco(int x, int y, int z, int id, int meta) { if (vago(x, y, z) || bloco(x, y, z).liquido) set(x, y, z, id, meta); }

    /** Escreve no mundo já carregado (mudas que crescem, feitiços). */
    public static final class Mundo extends Obra {
        private final World w;
        public Mundo(World w) { this.w = w; }
        @Override public int id(int x, int y, int z) { return w.id(x, y, z); }
        @Override public int meta(int x, int y, int z) { return w.meta(x, y, z); }
        @Override public void set(int x, int y, int z, int id, int meta) { w.por(x, y, z, id, meta); }
        @Override public void dados(int x, int y, int z, Data d) { com.triolevelup.sementerra.world.BlockEntity b = w.be(x, y, z); if (b != null) { b.carregar(d); b.sincronizar(); b.marcar(); } }
    }
}
