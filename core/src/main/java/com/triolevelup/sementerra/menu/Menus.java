package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;

/** Reconstrói no cliente os menus que não pertencem a um bloco (tipo + dados). */
public final class Menus {
    private Menus() {}
    /** Baú genérico ligado a uma entidade (carrinho, robô, veículo). */
    public static void bau(Player p, Inv inv, String nome, int col, int lin, final Entity dono) {
        Menu m = new MenuBau(p, inv, nome, col, lin) { @Override public boolean valido() { return !dono.morta && p.dist2(dono) < 100; } };
        m.rede = new Data().put("t", "bau").put("n", nome).put("c", col).put("l", lin); p.abrir(m);
    }
    public static Menu deRede(Player p, Data d) {
        String t = d.s("t");
        if (t.equals("bau")) return new MenuBau(p, new Inv(d.i("c") * d.i("l")), d.s("n"), d.i("c"), d.i("l"));
        if (t.equals("inv")) return new MenuInv(p, 2, null);
        if (t.equals("lista")) return new MenuLista(p, d.s("e"), d.s("n"));
        if (t.equals("troca")) return new MenuTroca(p, d);
        if (t.equals("robo")) return new MenuRobo(p, new Inv(18), null);
        if (t.equals("bancada")) return new MenuInv(p, 3, null);
        if (t.equals("encantar")) return new MenuEncantar(p, d.i("p"));
        if (t.equals("bigorna")) return new MenuBigorna(p);
        if (t.equals("mochila")) { ItemStack s = p.naMao(); return s == null ? null : new MenuMochila(p, s, d.i("l")); }
        return null;
    }
}
