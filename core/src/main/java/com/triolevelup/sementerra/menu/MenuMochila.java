package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;

/** Mochila carregada pelo jogador: o conteúdo fica gravado no próprio item. */
public final class MenuMochila extends MenuBau {
    private final ItemStack st; private final Inv dentro;
    public MenuMochila(Player p, ItemStack st, int lin) { this(p, st, lin, abre(st, lin)); }
    private MenuMochila(Player p, ItemStack st, int lin, Inv i) { super(p, i, st.nome(), 9, lin); this.st = st; dentro = i; rede = new Data().put("t", "mochila").put("l", lin); }
    private static Inv abre(ItemStack st, int lin) {
        Inv i = new Inv(lin * 9) { @Override public boolean aceita(int k, ItemStack s) { return !s.item.key.startsWith("mochila"); } };
        if (st.tag != null && st.tag.data("dentro") != null) i.ler(st.tag.data("dentro"), "i"); return i;
    }
    @Override public void tick() { guardar(); }
    @Override public void fechou() { guardar(); }
    private void guardar() { if (p.w != null && p.w.cliente) return; Data d = new Data(); dentro.salvar(d, "i"); st.tag().put("dentro", d); }
    @Override public boolean valido() { return p.naMao() == st; }
}
