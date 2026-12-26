package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.util.Data;
import java.util.ArrayList;
import java.util.List;

/** Inventário simples de n espaços. */
public class Inv {
    public final ItemStack[] it;
    /** Chamado quando algo muda. */
    public Runnable mudou;

    public Inv(int n) { it = new ItemStack[n]; }
    public int size() { return it.length; }
    public ItemStack get(int i) { return it[i]; }
    public void set(int i, ItemStack s) { it[i] = s != null && s.n <= 0 ? null : s; if (mudou != null) mudou.run(); }
    public void mudar() { if (mudou != null) mudou.run(); }
    /** Filtro por espaço (sobrescrito por máquinas). */
    public boolean aceita(int i, ItemStack s) { return true; }
    /** Pode ser retirado por automação? */
    public boolean extrai(int i) { return true; }
    public int limite() { return 64; }

    /** Tenta guardar; devolve o que sobrou (ou null). */
    public ItemStack add(ItemStack s) { return add(s, 0, it.length); }

    public ItemStack add(ItemStack s, int de, int ate) { return add(s, de, ate, false); }
    /** Guarda sem perguntar se o espaço aceita: é a própria máquina pondo o que fabricou. */
    public ItemStack produz(ItemStack s, int de, int ate) { return add(s, de, ate, true); }

    private ItemStack add(ItemStack s, int de, int ate, boolean forca) {
        if (s == null || s.n <= 0) return null;
        s = s.copy();
        for (int i = de; i < ate && s.n > 0; i++) {
            ItemStack t = it[i];
            if (t != null && t.igual(s) && (forca || aceita(i, s))) { int q = Math.min(s.n, Math.min(t.max(), limite()) - t.n); if (q > 0) { t.n += q; s.n -= q; } }
        }
        for (int i = de; i < ate && s.n > 0; i++) if (it[i] == null && (forca || aceita(i, s))) { int q = Math.min(s.n, Math.min(s.max(), limite())); it[i] = s.copy(q); s.n -= q; }
        if (mudou != null) mudou.run();
        return s.n > 0 ? s : null;
    }

    /** Cabe tudo? */
    public boolean cabe(ItemStack s, int de, int ate) {
        int r = s.n;
        for (int i = de; i < ate && r > 0; i++) {
            if (!aceita(i, s)) continue;
            if (it[i] == null) r -= Math.min(s.max(), limite()); else if (it[i].igual(s)) r -= Math.min(s.max(), limite()) - it[i].n;
        }
        return r <= 0;
    }
    public boolean cabe(ItemStack s) { return cabe(s, 0, it.length); }

    public int conta(Ingred g) { int c = 0; for (ItemStack s : it) if (s != null && g.serve(s)) c += s.n; return c; }
    public int conta(Item i) { int c = 0; for (ItemStack s : it) if (s != null && s.item == i) c += s.n; return c; }

    /** Remove q unidades que servem ao ingrediente. */
    public boolean remove(Ingred g, int q) {
        if (conta(g) < q) return false;
        for (int i = 0; i < it.length && q > 0; i++) if (it[i] != null && g.serve(it[i])) { int k = Math.min(q, it[i].n); it[i].n -= k; q -= k; if (it[i].n <= 0) it[i] = null; }
        if (mudou != null) mudou.run();
        return true;
    }

    public boolean vazio() { for (ItemStack s : it) if (s != null) return false; return true; }
    public void limpar() { java.util.Arrays.fill(it, null); if (mudou != null) mudou.run(); }

    /** Leitura do comparador: 0..15 conforme a ocupação. */
    public int cheio() {
        float f = 0; int k = 0;
        for (ItemStack s : it) if (s != null) { f += s.n / (float) Math.min(limite(), s.max()); k++; }
        return k == 0 ? 0 : 1 + (int) (f / it.length * 14);
    }

    public void salvar(Data d, String k) {
        List<Data> l = new ArrayList<Data>();
        for (int i = 0; i < it.length; i++) if (it[i] != null) l.add(it[i].salvar().put("s", i));
        d.put(k, l);
    }

    public void ler(Data d, String k) {
        java.util.Arrays.fill(it, null);
        for (Data q : d.list(k)) { int s = q.i("s"); if (s >= 0 && s < it.length) it[s] = ItemStack.ler(q); }
    }
}
