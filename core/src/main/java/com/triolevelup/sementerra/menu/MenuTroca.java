package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Ingred;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;
import java.util.ArrayList;
import java.util.List;

/** Comércio com moradores: lista de ofertas; tocar numa oferta faz a troca direto do inventário. */
public final class MenuTroca extends Menu {
    public static final class Oferta { public ItemStack a, b, sai; public int max; public int nivel; }
    public final List<Oferta> ofertas = new ArrayList<Oferta>(); public final String prof; public int nivel; Mob mob;
    public MenuTroca(Player p, Data d) {
        super(p); titulo = d.s("nome"); prof = d.s("prof"); nivel = d.i("nivel", 1); rede = d; List<Data> l = d.list("of");
        for (Data o : l) { Oferta f = new Oferta(); f.a = ItemStack.ler(o.data("a")); f.b = o.data("b") == null ? null : ItemStack.ler(o.data("b")); f.sai = ItemStack.ler(o.data("s")); f.max = o.i("max"); f.nivel = o.i("nv"); ofertas.add(f); }
        larg = 276; alt = 178; val = new int[ofertas.size() + 2]; jogador(108, 92);
    }
    /** val: usos de cada oferta, nível e experiência do morador. */
    @Override public void tick() { if (mob == null) return; int[] u = Trocas.usos(mob, ofertas.size()); System.arraycopy(u, 0, val, 0, u.length); val[ofertas.size()] = Math.max(1, mob.extra.i("nv", 1)); val[ofertas.size() + 1] = mob.extra.i("xp"); }
    @Override public boolean valido() { return mob == null || !mob.morta && p.dist2(mob) < 64; }
    @Override public void acao(int i, int qtd, String t) {
        if (mob == null || i < 0 || i >= ofertas.size()) return; Oferta o = ofertas.get(i); int[] u = Trocas.usos(mob, ofertas.size()); int feitas = 0;
        for (int k = 0; k < Math.max(1, Math.min(64, qtd)); k++) {
            if (u[i] >= o.max) break; Ingred a = new Ingred(o.a.item.key, o.a.n), b = o.b == null ? null : new Ingred(o.b.item.key, o.b.n); if (p.inv.conta(a) < o.a.n || b != null && p.inv.conta(b) < o.b.n) break; if (!p.inv.cabe(o.sai, 0, 36)) break;
            p.inv.remove(a, o.a.n); if (b != null) p.inv.remove(b, o.b.n); p.inv.add(o.sai.copy()); u[i]++; feitas++;
        }
        if (feitas == 0) { p.w.som(Som.ERRO, p.x, p.y, p.z, 0.5f, 1); return; }
        Trocas.gravar(mob, u); mob.extra.put("xp", mob.extra.i("xp") + feitas * (1 + o.nivel)); p.w.xp(mob.x, mob.y + 1, mob.z, feitas * 2); p.w.som(Som.MOEDA, mob.x, mob.y + 1, mob.z, 0.8f, 1); p.w.fx(Fxs.FELIZ, mob.x, mob.y + 1.6, mob.z, 5, 0.4f, 0.03f, 0);
        int nv = Math.max(1, mob.extra.i("nv", 1)); if (nv < 5 && mob.extra.i("xp") >= nv * nv * 10) { mob.extra.put("nv", nv + 1); p.w.som(Som.LEVELUP, mob.x, mob.y + 1, mob.z, 0.8f, 1); p.msg(mob.nome() + " subiu para o nível " + (nv + 1) + " e tem novas ofertas"); Trocas.abrir(mob, p); }
    }
}
