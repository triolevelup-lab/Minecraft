package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.World;
import java.util.List;

/** Blocos de construção com estados: escadas, lajes, portas, portões, alçapões, tochas, velas e móveis. */
public final class Build {
    private Build() {}

    public static final class Escada extends Block {
        public Escada(String k, String n) { super(k, n); forma(Shapes.ESCADA); opacidade = 15; }
        /** Bits 0-1: lado baixo voltado para o jogador. */
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { int d = p == null ? 0 : Dir.h(Dir.opp(Dir.fromYaw(p.yaw))); return d | (face == 0 || (face > 1 && hy > 0.5f) ? 4 : 0); }
    }

    public static final class Laje extends Block {
        public Laje(String k, String n) { super(k, n); forma(Shapes.LAJE); opacidade = 15; }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { return face == 0 || (face > 1 && hy > 0.5f) ? 1 : 0; }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) { o.add(new ItemStack(item, (meta & 3) == 2 ? 2 : 1)); }
    }

    public static final class Portao extends Block {
        public Portao(String k, String n) { super(k, n); }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { return p == null ? 0 : Dir.h(Dir.opp(Dir.fromYaw(p.yaw))); }
        @Override public boolean usar(World w, int x, int y, int z, int meta, Player p, int face, float hx, float hy, float hz) {
            int m = meta ^ 4; if ((m & 4) != 0 && p != null) m = m & ~3 | Dir.h(Dir.fromYaw(p.yaw)) & 2 | meta & 1;
            w.porMeta(x, y, z, m); w.som((m & 4) != 0 ? Som.PORTA_ABRE : Som.PORTA_FECHA, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1f); return true;
        }
        @Override public boolean interativo() { return true; }
        @Override public void vizinho(World w, int x, int y, int z, int meta) { boolean l = w.ligado(x, y, z); if (l != ((meta & 8) != 0)) { w.porMeta(x, y, z, meta & 3 | (l ? 12 : 0)); w.som(l ? Som.PORTA_ABRE : Som.PORTA_FECHA, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1f); } }
    }

    /** Bits: 0-1 frente, 2 aberta, 3 metade de cima, 4 dobradiça à direita, 5 energizada. */
    public static final class Porta extends Block {
        public final boolean ferro;
        public Porta(String k, String n, boolean ferro) { super(k, n); this.ferro = ferro; }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) {
            if (y > 254 || !w.bloco(x, y + 1, z).substituivel && w.id(x, y + 1, z) != 0 || !w.apoio(x, y - 1, z, 1)) return -1;
            int f = p == null ? 0 : Dir.h(Dir.opp(Dir.fromYaw(p.yaw))), e = Dir.H[(f + 1) & 3]; // vizinho do lado esquerdo de quem olha
            boolean dir = w.bloco(x + Dir.X[e], y, z + Dir.Z[e]) instanceof Porta && (w.meta(x + Dir.X[e], y, z + Dir.Z[e]) & 16) == 0;
            return f | (dir ? 16 : 0);
        }
        @Override public void colocado(World w, int x, int y, int z, int meta, Player p, ItemStack st) { w.por(x, y + 1, z, id, meta | 8, false); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { return (meta & 8) != 0 ? w.bloco(x, y - 1, z) == this : w.bloco(x, y + 1, z) == this && w.bloco(x, y - 1, z).solido; }
        @Override public void vizinho(World w, int x, int y, int z, int meta) {
            boolean cima = (meta & 8) != 0; int o = cima ? y - 1 : y + 1;
            if (w.bloco(x, o, z) != this) { w.ar(x, y, z); return; }
            if (!cima && !w.bloco(x, y - 1, z).solido) { w.quebrar(x, y, z, true); return; }
            boolean l = w.ligado(x, y, z) || w.ligado(x, o, z);
            if (l != ((meta & 32) != 0)) { int m = (meta & ~36) | (l ? 36 : 0); boolean mudou = ((m ^ meta) & 4) != 0; w.porMeta(x, y, z, m); w.porMeta(x, o, z, m ^ 8); if (mudou) w.som(l ? Som.PORTA_ABRE : Som.PORTA_FECHA, x + 0.5, y + 0.5, z + 0.5, 0.9f, ferro ? 0.7f : 1f); }
        }
        public void alternar(World w, int x, int y, int z, boolean abrir) { int meta = w.meta(x, y, z); if (((meta & 4) != 0) == abrir) return; int o = (meta & 8) != 0 ? y - 1 : y + 1; w.porMeta(x, y, z, meta ^ 4); if (w.bloco(x, o, z) == this) w.porMeta(x, o, z, w.meta(x, o, z) ^ 4); w.som(abrir ? Som.PORTA_ABRE : Som.PORTA_FECHA, x + 0.5, y + 0.5, z + 0.5, 0.9f, ferro ? 0.7f : 1f); }
        @Override public boolean usar(World w, int x, int y, int z, int meta, Player p, int face, float hx, float hy, float hz) { if (ferro) return false; alternar(w, x, y, z, (meta & 4) == 0); return true; }
        @Override public boolean interativo() { return !ferro; }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) { if ((meta & 8) == 0) super.drops(w, x, y, z, meta, f, r, o); }
        @Override public void removido(World w, int x, int y, int z, int meta) { int o = (meta & 8) != 0 ? y - 1 : y + 1; if (w.bloco(x, o, z) == this) { if ((meta & 8) != 0) w.quebrar(x, o, z, true); else w.ar(x, o, z); } }
    }

    public static final class Alcapao extends Block {
        public final boolean ferro;
        public Alcapao(String k, String n, boolean ferro) { super(k, n); this.ferro = ferro; escalavel = false; }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { int f = face > 1 ? Dir.h(face) : p == null ? 0 : Dir.h(Dir.opp(Dir.fromYaw(p.yaw))); return f | (face == 0 || (face > 1 && hy > 0.5f) ? 8 : 0); }
        @Override public boolean usar(World w, int x, int y, int z, int meta, Player p, int face, float hx, float hy, float hz) { if (ferro) return false; muda(w, x, y, z, meta ^ 4); return true; }
        private void muda(World w, int x, int y, int z, int m) { w.porMeta(x, y, z, m); w.som((m & 4) != 0 ? Som.PORTA_ABRE : Som.PORTA_FECHA, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1.2f); }
        @Override public boolean interativo() { return !ferro; }
        @Override public void vizinho(World w, int x, int y, int z, int meta) { boolean l = w.ligado(x, y, z); if (l != ((meta & 16) != 0)) muda(w, x, y, z, (meta & ~20) | (l ? 20 : 0)); }
    }

    public static final class Tocha extends Block {
        public Tocha(String k, String n, boolean rubra) { super(k, n); }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) {
            if (face != 0 && podeFicar(w, x, y, z, face)) return face;
            for (int d = 1; d < 6; d++) if (podeFicar(w, x, y, z, d)) return d;
            return -1;
        }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { int f = meta & 7; if (f < 2) { Block b = w.bloco(x, y - 1, z); return w.apoio(x, y - 1, z, 1) || b.shape instanceof Shapes.Conecta || b == Blocks.TERRA_ARADA; } return super.podeFicar(w, x, y, z, meta); }
    }

    public static final class Lanterna extends Block {
        public Lanterna(String k, String n) { super(k, n); }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { int m = face == 0 ? 1 : 0; return podeFicar(w, x, y, z, m) ? m : podeFicar(w, x, y, z, 1 - m) ? 1 - m : -1; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, meta == 1 ? y + 1 : y - 1, z); return b.solido; }
    }

    public static final class Vela extends Block {
        public Vela(String k, String n) { super(k, n); }
        @Override public int luz(int meta) { int q = (meta & 3) + 1; return Math.min(15, lr / 2 + q * 3) << 8 | Math.min(15, lg / 2 + q * 2) << 4 | Math.min(15, lb + q / 2); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { return w.apoio(x, y - 1, z, 1); }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) { o.add(new ItemStack(item, (meta & 3) + 1)); }
    }

    /** Sentar: o jogador monta num assento invisível. */
    public static final class Cadeira extends Block {
        public Cadeira(String k, String n) { super(k, n); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int meta, Player p, int face, float hx, float hy, float hz) { p.sentar(x + 0.5, y + 0.15, z + 0.5); return true; }
    }
}
