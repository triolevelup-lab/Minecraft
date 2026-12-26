package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Build;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.world.World;

/** Colocação de blocos: o mesmo código roda no servidor (valendo) e no cliente (previsão imediata). */
public final class Colocar {
    private Colocar() {}
    /** Onde o último bloco foi parar (para reenviar em caso de recusa). */
    public static final int NADA = 0, OK = 1;

    /** Posição que receberia o bloco ao clicar na face dada. */
    public static int[] alvo(World w, Block b, int x, int y, int z, int face) {
        Block a = w.bloco(x, y, z); int m = w.meta(x, y, z);
        if (a == b && b.shape == Shapes.LAJE && (m & 3) != 2 && (face == 1 && (m & 3) == 0 || face == 0 && (m & 3) == 1)) return new int[]{x, y, z, 2};
        if (a == b && b instanceof Build.Vela && (m & 3) < 3) return new int[]{x, y, z, m + 1};
        if (a == b && b == Blocks.NEVE_CAMADA && (m & 7) < 7 && face == 1) return new int[]{x, y, z, m + 1};
        if (!(a.substituivel && a != b)) { x += Dir.X[face]; y += Dir.Y[face]; z += Dir.Z[face]; a = w.bloco(x, y, z); m = w.meta(x, y, z); }
        if (a == b && b.shape == Shapes.LAJE && (m & 3) != 2) return new int[]{x, y, z, 2};
        if (a == b && b instanceof Build.Vela && (m & 3) < 3) return new int[]{x, y, z, m + 1};
        if (a == b && b == Blocks.NEVE_CAMADA && (m & 7) < 7) return new int[]{x, y, z, m + 1};
        return new int[]{x, y, z, -1};
    }

    public static boolean por(World w, Player p, ItemStack st, int x, int y, int z, int face, float hx, float hy, float hz) {
        Block b = st.item.bloco; if (b == null) return false;
        int[] a = alvo(w, b, x, y, z, face); int X = a[0], Y = a[1], Z = a[2]; if (Y < 0 || Y > 255 || !w.carregado(X, Z)) return false;
        int meta;
        if (a[3] >= 0) meta = a[3];
        else {
            Block t = w.bloco(X, Y, Z); if (!t.ar() && !t.substituivel && !t.liquido) return false; if (t.dureza < 0 && !t.ar() && !t.liquido) return false;
            meta = b.aoColocar(w, X, Y, Z, X == x && Y == y && Z == z ? 1 : face, hx, hy, hz, p); if (meta < 0 || !b.podeFicar(w, X, Y, Z, meta) && !(b instanceof Build.Porta)) return false;
        }
        if (b.solido && ocupado(w, b, X, Y, Z, meta)) return false;
        w.por(X, Y, Z, b.id, meta); if (!w.cliente || b instanceof Build.Porta || b.familia.equals("cama")) b.colocado(w, X, Y, Z, meta, p, st);
        if (!w.cliente && p != null) p.colocou(b, X, Y, Z);
        w.som(Som.COLOCA + b.som, X + 0.5, Y + 0.5, Z + 0.5, 0.9f, 0.8f + w.rng.nextFloat() * 0.15f);
        return true;
    }

    /** Há alguém no lugar? */
    public static boolean ocupado(World w, Block b, int x, int y, int z, int meta) {
        BoxList l = new BoxList(); b.caixas(w, x, y, z, meta, l);
        for (int i = 0; i < l.n; i++) { int k = i * 6; double[] v = l.v; double e = 0.002; for (Entity q : w.naCaixa(x + v[k] + e, y + v[k + 1] + e, z + v[k + 2] + e, x + v[k + 3] - e, y + v[k + 4] - e, z + v[k + 5] - e, null)) if ((q instanceof Living || q.tipo() == Entity.BARCO || q.tipo() == Entity.CARRINHO) && !(q instanceof Player && ((Player) q).espectador())) return true; }
        for (int i = 0; i < w.veiculos.size(); i++) if (w.veiculos.get(i).ocupa(x, y, z)) return true;
        return false;
    }
}
