package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;

/** Item caído no chão. */
public final class ItemEnt extends Entity {
    public ItemStack st; public int espera = 10; /** Já saiu de uma transformação: não entra de novo. */ public boolean pronto;
    public ItemEnt() { larg = alt = 0.25f; passo = 0; }
    public ItemEnt(ItemStack s) { this(); st = s; }
    @Override public int tipo() { return ITEM; }
    @Override public boolean clicavel() { return false; }
    @Override public void tick() {
        super.tick(); if (espera > 0) espera--;
        if (idade % 2 == 0 && w.preso(x, y + 0.12, z)) escapar();
        fisicaSimples(0.04, 0.98);
        if (naLava) { if (!st.item.key.contains("abissalita") && !st.item.key.contains("ignio")) { morta = true; w.som(Som.GELO, x, y, z, 0.3f, 2f); return; } vy = 0.1; }
        if (idade >= 6000 || y < -40) { morta = true; return; }
        if (idade % 20 == eid % 20 && st.n < st.max()) for (Entity e : w.perto(x, y, z, 0.8, this)) if (e instanceof ItemEnt) { ItemEnt o = (ItemEnt) e; if (o.st.igual(st) && o.st.n + st.n <= st.max()) { st.n += o.st.n; o.morta = true; idade = Math.min(idade, o.idade); w.evento(this, 20, st.n); } }
        if (espera == 0) for (Player p : w.jogadores()) if (!p.morta && p.vida > 0 && !p.espectador() && p.dist2(x, y - 0.6, z) < 2.4) {
            int n = st.n; ItemStack r = p.inv.add(st);
            if (r == null || r.n < n) { w.evento(this, 21, p.eid); w.som(Som.POP, x, y, z, 0.3f, 1.4f + w.rng.nextFloat() * 0.6f); if (r == null) { morta = true; return; } st = r; w.evento(this, 20, st.n); }
        }
    }
    /** Preso dentro de um bloco cheio: sai pelo lado livre mais próximo. */
    private void escapar() { if (!w.preso(x, y + 1.1, z)) { vy = 0.2; return; } for (int d = 2; d < 6; d++) if (!w.preso(x + com.triolevelup.sementerra.util.Dir.X[d], y + 0.12, z + com.triolevelup.sementerra.util.Dir.Z[d])) { vx = com.triolevelup.sementerra.util.Dir.X[d] * 0.2; vz = com.triolevelup.sementerra.util.Dir.Z[d] * 0.2; vy = 0.04; return; } vy = 0.2; }
    @Override public boolean ferir(float d, Entity a, String c) { if (c.equals("explosao") || c.equals("fogo") || c.equals("lava")) { morta = true; return true; } return false; }
    @Override public void salvar(Data d) { super.salvar(d); d.put("st", st.salvar()).put("idade", idade); }
    @Override public void carregar(Data d) { super.carregar(d); st = ItemStack.ler(d.data("st")); idade = d.i("idade"); if (st == null) morta = true; }
    @Override public void escreverNasce(Buf b) { ItemStack.write(b, st); }
    @Override public void lerNasce(Buf b) { st = ItemStack.read(b); }
    @Override public void evento(int cod, int dado) { if (cod == 20 && st != null) st.n = dado; }
}
