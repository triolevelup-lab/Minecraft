package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.item.*;

/** Lista chaves: Lista itens regex | blocos regex | receitas regex | conta. */
public final class Lista {
    public static void main(String[] a) {
        Items.init(); StringBuilder b = new StringBuilder(); if (a[0].equals("itens")) { for (Item i : Items.ALL) if (i.bloco == null && i.key.matches(a[1])) b.append(i.key).append(' '); }
        else if (a[0].equals("blocos")) { for (int i = 1; i < Blocks.total; i++) if (Blocks.ALL[i].key.matches(a[1])) b.append(Blocks.ALL[i].key).append(' '); }
        else if (a[0].equals("receitas")) { for (Recipe r : Recipes.ALL) if (r.sai.item.key.matches(a[1]) || r.est.matches(a[1])) { b.append(r.est).append(": ").append(r.sai.item.key).append(" x").append(r.sai.n).append(" <- "); for (Ingred g : r.in) b.append(g.n).append(' ').append(g.itens().isEmpty() ? "?" : g.itens().get(0).key).append(g.itens().size() > 1 ? "+" : "").append(", "); b.append('\n'); } }
        else if (a[0].equals("conta")) { java.util.TreeMap<String, Integer> m = new java.util.TreeMap<String, Integer>(); for (int i = 1; i < Blocks.total; i++) { String k = "aba" + Blocks.ALL[i].aba; m.put(k, m.containsKey(k) ? m.get(k) + 1 : 1); } b.append(m).append(" total ").append(Blocks.total); }
        System.out.println(b);
    }
}
