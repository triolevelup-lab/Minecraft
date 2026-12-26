package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;

/** Bloco em queda livre (areia, cascalho, bigorna, estalactites). */
public final class BlocoCaindo extends Entity {
    public int id, meta;
    public BlocoCaindo() { larg = 0.98f; alt = 0.98f; passo = 0; }
    public BlocoCaindo(int id, int meta) { this(); this.id = id; this.meta = meta; }
    @Override public int tipo() { return BLOCO; }
    @Override public boolean clicavel() { return false; }
    @Override public void tick() {
        super.tick(); vy -= 0.04 * w.dim.gravidade; mover(vx, vy, vz); vx *= 0.9; vz *= 0.9; vy *= 0.98; Block b = Blocks.ALL[id];
        if (noChao) {
            int X = bx(), Y = by(), Z = bz(); Block a = w.bloco(X, Y, Z); morta = true;
            if (a.substituivel && !w.bloco(X, Y - 1, Z).substituivel) { w.por(X, Y, Z, b, meta); w.som(Som.COLOCA + b.som, x, y, z, 0.8f, 0.9f); } else { java.util.ArrayList<ItemStack> l = new java.util.ArrayList<ItemStack>(); b.drops(w, X, Y, Z, meta, null, w.rng, l); for (ItemStack s : l) w.soltar(s, x, y + 0.3, z); }
        } else if (idade > 600 || y < -30) morta = true;
        if (vy < -0.5 && (b.key.equals("bigorna") || b.dureza > 2)) for (Entity e : w.naCaixa(x - 0.5, y - 0.2, z - 0.5, x + 0.5, y + 0.6, z + 0.5, this)) if (e instanceof Living) e.ferir((float) Math.min(20, -vy * 12), null, "queda");
    }
    @Override public void salvar(Data d) { super.salvar(d); d.put("b", Blocks.ALL[id].key).put("m", meta); }
    @Override public void carregar(Data d) { super.carregar(d); Block b = Blocks.achar(d.s("b")); id = b == null ? 0 : b.id; meta = d.i("m"); if (id == 0) morta = true; }
    @Override public void escreverNasce(Buf b) { b.s(id).b(meta); }
    @Override public void lerNasce(Buf b) { id = b.us(); meta = b.ub(); }
}
