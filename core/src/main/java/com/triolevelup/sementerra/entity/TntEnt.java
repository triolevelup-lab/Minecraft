package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;

/** Explosivo aceso. */
public final class TntEnt extends Entity {
    public int pavio = 80; public float forca = 4; public Entity autor; public int id;
    public TntEnt() { larg = 0.98f; alt = 0.98f; passo = 0; }
    @Override public int tipo() { return TNT; }
    @Override public boolean clicavel() { return false; }
    @Override public void tick() { super.tick(); fisicaSimples(0.04, 0.98); if (idade % 4 == 0) w.fx(Fxs.FUMACA, x, y + 1.05, z, 1, 0.05f, 0.02f, 0); if (--pavio <= 0) { morta = true; w.explodir(autor, x, y + 0.5, z, forca, false); } }
    @Override public void salvar(Data d) { super.salvar(d); d.put("p", pavio).put("f", forca).put("b", com.triolevelup.sementerra.block.Blocks.ALL[id].key); }
    @Override public void carregar(Data d) { super.carregar(d); pavio = d.i("p"); forca = d.f("f"); com.triolevelup.sementerra.block.Block b = com.triolevelup.sementerra.block.Blocks.achar(d.s("b")); if (b != null) id = b.id; }
    @Override public void escreverNasce(Buf b) { b.s(pavio).s(id); }
    @Override public void lerNasce(Buf b) { pavio = b.s(); id = b.us(); }
    @Override public void tickCliente() { super.tickCliente(); pavio--; }
}
