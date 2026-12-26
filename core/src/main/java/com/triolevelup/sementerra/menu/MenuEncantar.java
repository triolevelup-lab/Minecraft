package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Enc;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Rng;
import java.util.List;

/** Mesa de encantamento: item + lazulita, três ofertas. val: custo, encantamento e nível de cada oferta. */
public final class MenuEncantar extends Menu {
    final Inv in = new Inv(2) { @Override public boolean aceita(int i, ItemStack s) { return i == 0 ? s.n == 1 || true : s.item.key.equals("lazulita"); } }; final int poder; private long sem;
    public MenuEncantar(Player p, int poder) {
        super(p); this.poder = poder; titulo = "Mesa de Encantamento"; rede = new Data().put("t", "encantar").put("p", poder); sem = p.sementeEnc; val = new int[10]; val[9] = poder;
        slot(new Slot(in, 0, 15, 47) { @Override public int max(ItemStack s) { return 1; } }); slot(new Slot(in, 1, 35, 47)); for (int i = 0; i < 3; i++) peca(Peca.ENCANTO, 60, 14 + i * 19, 108, 18).val(i * 3, -1).acao(i); jogador(8, 84);
    }
    private int custo(int i) { Rng r = new Rng(sem, i); int b = 1 + r.nextInt(8) + poder / 2 + r.nextInt(poder + 1); return Math.max(1, i == 0 ? b / 3 : i == 1 ? b * 2 / 3 + 1 : Math.max(b, poder * 2)); }
    private List<Object[]> lista(int i) { ItemStack s = in.get(0); return s == null || s.tag != null && s.tag.data("enc") != null ? new java.util.ArrayList<Object[]>() : Enc.sortear(s.item, custo(i), new Rng(sem, i, s.item.id)); }
    @Override public void tick() { for (int i = 0; i < 3; i++) { List<Object[]> l = lista(i); if (l.isEmpty()) { val[i * 3] = 0; continue; } val[i * 3] = custo(i); int k = 0; for (int q = 0; q < Enc.TODOS.length; q++) if (Enc.TODOS[q] == l.get(0)[0]) k = q; val[i * 3 + 1] = k; val[i * 3 + 2] = (Integer) l.get(0)[1]; } }
    @Override public void acao(int i, int v, String t) {
        if (i < 0 || i > 2 || in.get(0) == null) return; List<Object[]> l = lista(i); int c = custo(i); ItemStack la = in.get(1); if (l.isEmpty()) return; if (!p.criativo()) { if (p.xpNivel < c) { p.msg("Precisa do nível " + c); return; } if (la == null || la.n < i + 1) { p.msg("Precisa de " + (i + 1) + " lazulita"); return; } p.gastarNiveis(i + 1); la.n -= i + 1; in.set(1, la); }
        ItemStack s = in.get(0); if (s.item.key.equals("livro")) { s = ItemStack.of("livro_encantado"); } for (Object[] o : l) s.enc(((Enc) o[0]).key, (Integer) o[1]); in.set(0, s); sem = p.sementeEnc = p.w.rng.nextLong(); p.w.som(Som.ENCANTAR, p.x, p.y + 1, p.z, 1, 1); p.w.fx(Fxs.MAGIA, x + 0.5, y + 1.2, z + 0.5, 30, 0.5f, 0.1f, 0xC080FF); p.feito("encantador");
    }
    private double x, y, z; public void em(int X, int Y, int Z) { x = X; y = Y; z = Z; ancora(X, Y, Z); }
    @Override public Inv[] soltos() { return new Inv[]{in}; }
    @Override public void fechou() { for (int i = 0; i < 2; i++) if (in.get(i) != null) { p.dar(in.get(i)); in.set(i, null); } }
}
