package com.triolevelup.sementerra.item;

import java.util.ArrayList;
import java.util.List;

/** Uma receita: numa grade (com ou sem forma) ou processada por uma estação. */
public final class Recipe {
    public int id;
    /** "mao", "bancada", "fornalha", "forja", "moedor"... */
    public final String est; public final Ingred[] in; public final ItemStack sai;
    /** Receita com forma: largura, altura e células (null = vazio). */
    public int w, h; public Ingred[] cel;
    /** Ticks de processamento. */
    public int tempo = 200; public float xp;
    public ItemStack extra; public float chance;

    public Recipe(String est, ItemStack sai, Ingred... in) { this.est = est; this.sai = sai; this.in = in; }

    public Recipe tempo(int t) { tempo = t; return this; }
    public Recipe xp(float x) { xp = x; return this; }
    public Recipe extra(String k, int n, float ch) { extra = ItemStack.of(k, n); chance = ch; return this; }

    /** Confere a grade lado×lado. */
    public boolean serve(Inv g, int lado) {
        if (cel == null) {
            int[] falta = new int[in.length]; int tot = 0, ocup = 0; for (int i = 0; i < in.length; i++) { falta[i] = in[i].n; tot += in[i].n; }
            for (int i = 0; i < g.size(); i++) if (g.get(i) != null) ocup++;
            if (ocup != tot) return false;
            for (int i = 0; i < g.size(); i++) { ItemStack s = g.get(i); if (s == null) continue; boolean ok = false; for (int k = 0; k < in.length && !ok; k++) if (falta[k] > 0 && in[k].serve(s)) { falta[k]--; ok = true; } if (!ok) return false; }
            return true;
        }
        for (int oy = 0; oy + h <= lado; oy++) for (int ox = 0; ox + w <= lado; ox++) for (int esp = 0; esp < 2; esp++) {
            boolean ok = true;
            for (int y = 0; y < lado && ok; y++) for (int x = 0; x < lado && ok; x++) {
                int cx = x - ox, cy = y - oy; Ingred q = cx >= 0 && cy >= 0 && cx < w && cy < h ? cel[cy * w + (esp == 1 ? w - 1 - cx : cx)] : null; ItemStack s = g.get(y * lado + x);
                if (q == null ? s != null : !q.serve(s)) ok = false;
            }
            if (ok) return true;
        }
        return false;
    }

    public boolean cabe(int lado) { if (cel != null) return w <= lado && h <= lado; int t = 0; for (Ingred i : in) t += i.n; return t <= lado * lado; }

    /** Quantas vezes dá para fazer com o inventário (limitado a 64). Itens podem servir a mais de um ingrediente; a conta é conservadora. */
    public int quantas(Inv inv) { return quantas(inv, null); }
    /** O mesmo, contando também o que já está na grade de montar. */
    public int quantas(Inv inv, Inv grade) {
        int m = 64;
        for (Ingred i : in) { m = Math.min(m, (inv.conta(i) + (grade == null ? 0 : grade.conta(i))) / i.n); if (m == 0) return 0; }
        return m;
    }

    /** Retira os ingredientes do inventário; false se faltou. */
    public boolean pagar(Inv inv, List<ItemStack> devolve) {
        if (quantas(inv) < 1) return false;
        for (Ingred g : in) { int q = g.n; for (int i = 0; i < inv.size() && q > 0; i++) { ItemStack s = inv.get(i); if (s == null || !g.serve(s)) continue; int k = Math.min(q, s.n); if (s.item.devolve != null && devolve != null) devolve.add(ItemStack.of(s.item.devolve, k)); s.n -= k; q -= k; inv.set(i, s); } if (q > 0) return false; }
        return true;
    }

    /** Tira do inventário o necessário para montar a grade (para preencher com um toque). */
    public ItemStack[] montar(Inv inv, int lado) {
        if (quantas(inv) < 1 || !cabe(lado)) return null;
        ItemStack[] o = new ItemStack[lado * lado]; List<Ingred> c = new ArrayList<Ingred>();
        if (cel != null) { for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (cel[y * w + x] != null) o[y * lado + x] = pega(inv, cel[y * w + x]); }
        else { for (Ingred g : in) for (int k = 0; k < g.n; k++) c.add(g); for (int i = 0; i < c.size(); i++) o[i] = pega(inv, c.get(i)); }
        return o;
    }
    private static ItemStack pega(Inv inv, Ingred g) { for (int i = 0; i < inv.size(); i++) { ItemStack s = inv.get(i); if (s != null && g.serve(s)) { ItemStack r = s.tirar(1); inv.set(i, s); return r; } } return null; }
}
