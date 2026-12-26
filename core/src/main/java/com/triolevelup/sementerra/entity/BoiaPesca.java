package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Loot;
import com.triolevelup.sementerra.util.Buf;

/** Boia da vara de pescar. */
public final class BoiaPesca extends Entity {
    public Player dono; public int donoId = -1; private int espera = 100, fisgou; private Entity presa;
    public BoiaPesca() { larg = alt = 0.25f; passo = 0; }
    public BoiaPesca(Player p) { this(); dono = p; donoId = p.eid; espera = 100 + p.w.rng.nextInt(300); }
    @Override public int tipo() { return BOIA; }
    @Override public boolean persiste() { return false; }
    @Override public boolean clicavel() { return false; }
    @Override public void tick() {
        super.tick();
        if (dono == null || dono.morta || dono.boia != this || dist2(dono) > 1100 || dono.itemMao() == null || !dono.itemMao().key.startsWith("vara_pesca")) { if (dono != null && dono.boia == this) dono.boia = null; morta = true; return; }
        if (presa != null) { if (presa.morta) presa = null; else { x = presa.x; y = presa.y + presa.alt * 0.7; z = presa.z; return; } }
        if (!naAgua) for (Entity e : w.naCaixa(x - 0.3, y - 0.3, z - 0.3, x + 0.3, y + 0.3, z + 0.3, this)) if (e instanceof Living && e != dono) { presa = e; return; }
        fisicaSimples(0.03, 0.92);
        if (naAgua) {
            vx *= 0.7; vz *= 0.7;
            if (fisgou > 0) { if (--fisgou == 0) espera = 100 + w.rng.nextInt(400); else if (fisgou % 5 == 0) vy -= 0.08; }
            else { int l = dono.naMao().enc("isca"); espera -= 1 + (l > 0 && w.rng.nextInt(4) < l ? 1 : 0) + (w.chove(bx(), by() + 1, bz()) && w.rng.nextInt(4) == 0 ? 1 : 0); if (espera < 40 && espera % 4 == 0) { double a = espera * 0.3, r = espera * 0.08; w.fx(Fxs.BOLHA, x + Math.cos(a) * r, y + 0.1, z + Math.sin(a) * r, 2, 0.1f, 0.01f, 0); } if (espera <= 0) { fisgou = 25; vy = -0.25; w.som(Som.AGUA, x, y, z, 0.6f, 1.2f); w.fx(Fxs.RESPINGO, x, y + 0.2, z, 12, 0.2f, 0.1f, 0); } }
        }
    }
    /** Puxa a linha; devolve o desgaste da vara. */
    public int puxar() {
        int g = 0;
        if (presa != null) { presa.vx += (dono.x - x) * 0.1; presa.vy += (dono.y - y) * 0.1 + 0.25; presa.vz += (dono.z - z) * 0.1; g = 3; }
        else if (fisgou > 0) {
            ItemStack s = Loot.pesca(w, bx(), bz(), w.rng, dono.naMao().enc("sorte_mar"));
            ItemEnt i = new ItemEnt(s); i.pos(x, y + 0.3, z); i.vx = (dono.x - x) * 0.1; i.vy = (dono.y - y) * 0.1 + Math.sqrt(Math.sqrt(dist2(dono))) * 0.08; i.vz = (dono.z - z) * 0.1; w.nascer(i); w.xp(dono.x, dono.y, dono.z, 1 + w.rng.nextInt(6)); g = 1; dono.cansar(0.1f);
        } else if (noChao) g = 2;
        morta = true; dono.boia = null; return g;
    }
    @Override public void escreverNasce(Buf b) { b.i(donoId); }
    @Override public void lerNasce(Buf b) { donoId = b.i(); }
}
