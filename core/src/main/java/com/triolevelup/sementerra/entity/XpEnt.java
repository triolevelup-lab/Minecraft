package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;

/** Orbe de experiência: corre para o jogador mais próximo. */
public final class XpEnt extends Entity {
    public int valor = 1;
    public XpEnt() { larg = alt = 0.3f; passo = 0; }
    public XpEnt(int v) { this(); valor = v; }
    @Override public int tipo() { return XP; }
    @Override public boolean clicavel() { return false; }
    @Override public void tick() {
        super.tick(); Player p = idade > 10 ? w.jogadorPerto(x, y, z, 8) : null;
        if (p != null && p.vida > 0) { double dx = p.x - x, dy = p.y + 0.8 - y, dz = p.z - z, d = Math.sqrt(dx * dx + dy * dy + dz * dz), f = Math.max(0, 1 - d / 8); f = f * f * 0.12; vx += dx / d * f; vy += dy / d * f + 0.02; vz += dz / d * f; if (d < 1.1) { morta = true; int q = valor; ItemStack[] l = {p.naMao(), p.armadura[0], p.armadura[1], p.armadura[2], p.armadura[3]}; for (ItemStack s : l) if (s != null && s.gasto > 0 && s.enc("remendo") > 0) { int c = Math.min(s.gasto, q * 2); s.gasto -= c; q -= c / 2; p.inv.mudar(); if (q <= 0) break; } if (q > 0) p.ganharXp(q); w.evento(this, 21, p.eid); w.som(Som.XP, x, y, z, 0.25f, 0.8f + w.rng.nextFloat() * 0.6f); return; } }
        fisicaSimples(0.03, 0.95); if (idade > 6000) morta = true;
        if (idade % 25 == 0) for (Entity e : w.perto(x, y, z, 1.2, this)) if (e instanceof XpEnt && valor < 500) { valor += ((XpEnt) e).valor; e.morta = true; }
    }
    @Override public void salvar(Data d) { super.salvar(d); d.put("v", valor); }
    @Override public void carregar(Data d) { super.carregar(d); valor = d.i("v", 1); }
    @Override public void escreverNasce(Buf b) { b.s(valor); }
    @Override public void lerNasce(Buf b) { valor = b.us(); }
}
