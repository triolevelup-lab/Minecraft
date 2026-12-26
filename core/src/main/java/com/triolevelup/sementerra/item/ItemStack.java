package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;

/** Pilha de itens. Um espaço vazio é representado por null. */
public final class ItemStack {
    public final Item item;
    public int n;
    /** Desgaste acumulado (0 = novo). */
    public int gasto;
    /** Dados extras: encantamentos, DNA, carga elétrica, nome... */
    public Data tag;

    public ItemStack(Item item, int n) { this.item = item; this.n = n; }
    public static ItemStack of(String key, int n) { return new ItemStack(Items.get(key), n); }
    public static ItemStack of(String key) { return of(key, 1); }

    public ItemStack copy() { ItemStack s = new ItemStack(item, n); s.gasto = gasto; s.tag = tag == null ? null : tag.copy(); return s; }
    public ItemStack copy(int q) { ItemStack s = copy(); s.n = q; return s; }

    public Data tag() { if (tag == null) tag = new Data(); return tag; }
    public String nome() { return item.nome(this); }
    public int max() { return item.pilha; }

    public boolean igual(ItemStack o) {
        if (o == null || o.item != item || o.gasto != gasto) return false;
        boolean a = tag == null || tag.m.isEmpty(), b = o.tag == null || o.tag.m.isEmpty();
        return a && b || (!a && !b && tag.equals(o.tag));
    }

    /** Separa até q unidades numa nova pilha. */
    public ItemStack tirar(int q) { q = Math.min(q, n); ItemStack s = copy(q); n -= q; return s; }

    /** Desgasta a ferramenta; devolve true se quebrou. */
    public boolean gastar(int q) {
        int d = item.durabilidade(this);
        if (d <= 0) return false;
        gasto += q;
        return gasto >= d;
    }

    public int enc(String k) { Data e = tag == null ? null : tag.data("enc"); return e == null ? 0 : e.i(k); }
    public void enc(String k, int nivel) { Data e = tag().data("enc"); if (e == null) tag().put("enc", e = new Data()); e.put(k, nivel); }

    public static void write(Buf b, ItemStack s) {
        if (s == null || s.n <= 0) { b.vi(0); return; }
        b.vi(s.item.id + 1).vi(s.n).vi(s.gasto);
        boolean t = s.tag != null && !s.tag.m.isEmpty();
        b.bool(t); if (t) s.tag.write(b);
    }

    public static ItemStack read(Buf b) {
        int id = b.vi();
        if (id == 0) return null;
        ItemStack s = new ItemStack(Items.ALL.get(id - 1), b.vi());
        s.gasto = b.vi();
        if (b.bool()) s.tag = Data.read(b);
        return s;
    }

    /** Formato de arquivo: usa a chave de texto, que continua válida se a ordem dos itens mudar. */
    public Data salvar() { Data d = new Data().put("i", item.key).put("n", n); if (gasto > 0) d.put("g", gasto); if (tag != null && !tag.m.isEmpty()) d.put("t", tag); return d; }

    public static ItemStack ler(Data d) {
        if (d == null) return null;
        Item i = Items.achar(d.s("i"));
        if (i == null || d.i("n") <= 0) return null;
        ItemStack s = new ItemStack(i, d.i("n")); s.gasto = d.i("g"); s.tag = d.data("t");
        return s;
    }

    @Override public String toString() { return n + "x" + item.key; }
}
