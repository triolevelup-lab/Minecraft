package com.triolevelup.sementerra.item;

import java.util.ArrayList;
import java.util.List;

/** Ingrediente de receita: um item ou um grupo ("#tabuas"). */
public final class Ingred {
    public final String key;
    public final int n;
    private List<Item> itens;

    public Ingred(String key, int n) { this.key = key; this.n = n; }

    public List<Item> itens() {
        if (itens == null) {
            itens = new ArrayList<Item>();
            if (key.startsWith("#")) itens.addAll(Items.grupo(key.substring(1))); else itens.add(Items.get(key));
            if (itens.isEmpty()) throw new IllegalStateException("grupo vazio: " + key);
        }
        return itens;
    }

    public boolean serve(ItemStack s) { return s != null && itens().contains(s.item); }
    public boolean serve(Item i) { return itens().contains(i); }
    public String nome() { return key.startsWith("#") ? Items.nomeGrupo(key.substring(1)) : itens().get(0).nome; }
}
