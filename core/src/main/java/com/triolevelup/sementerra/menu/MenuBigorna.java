package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Enc;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;

/** Bigorna: conserta com material ou item igual, junta encantamentos e renomeia. */
public final class MenuBigorna extends Menu {
    final Inv in = new Inv(2), sai = new Inv(1); private String nome = ""; private int custo, gasta; private boolean ocupado;
    public MenuBigorna(Player p) {
        super(p); titulo = "Bigorna"; rede = new Data().put("t", "bigorna"); val = new int[1]; peca(Peca.CAMPO, 30, 20, 116, 14).acao(0); slot(new Slot(in, 0, 27, 47)); slot(new Slot(in, 1, 76, 47));
        slot(new Slot(sai, 0, 134, 47) { @Override public boolean podeTirar(Player q) { return q.criativo() || q.xpNivel >= custo; } @Override public void retirou(Player q, ItemStack s) { ocupado = true; q.gastarNiveis(custo); in.set(0, null); ItemStack b = in.get(1); if (b != null) { b.n -= Math.max(1, gasta); in.set(1, b); } ocupado = false; q.w.som(Som.BIGORNA, q.x, q.y, q.z, 0.8f, 1); calcular(); } }.saida());
        peca(Peca.TEXTO, 60, 68, 100, 10).txt("Custo: %d níveis").val(0, -1).cor(0x80FF60); jogador(8, 84); if (!p.w.cliente) in.mudou = () -> { if (!ocupado) calcular(); };
    }
    @Override public void tick() { val[0] = custo; }
    @Override public void acao(int a, int v, String t) { if (a == 0) { nome = t == null ? "" : t.length() > 32 ? t.substring(0, 32) : t; calcular(); } }
    private void calcular() {
        custo = 0; gasta = 0; ItemStack a = in.get(0), b = in.get(1); if (a == null) { sai.it[0] = null; return; } ItemStack r = a.copy();
        if (b != null) {
            if (r.gasto > 0 && r.item.reparo != null && new com.triolevelup.sementerra.item.Ingred(r.item.reparo, 1).serve(b)) { int d = r.item.durabilidade(r); while (gasta < b.n && r.gasto > 0) { r.gasto = Math.max(0, r.gasto - d / 4); gasta++; custo++; } }
            else if (b.item == a.item && a.item.durabilidade > 0 || b.item.key.equals("livro_encantado") && a.item.durabilidade > 0) {
                gasta = 1; if (b.item == a.item && r.gasto > 0) { int d = r.item.durabilidade(r); r.gasto = Math.max(0, r.gasto - (d - b.gasto) - d / 8); custo += 2; }
                for (Enc e : Enc.TODOS) { int n = b.enc(e.key); if (n == 0 || !e.serve(a.item) && !a.item.key.equals("livro_encantado")) continue; int m = a.enc(e.key), k = Math.min(e.max, m == n ? n + 1 : Math.max(m, n)); if (k > m) { r.enc(e.key, k); custo += k * 2; } } if (custo == 0) { sai.it[0] = null; return; }
            } else { sai.it[0] = null; return; }
        }
        String at = a.tag == null ? "" : a.tag.s("nome"); if (!nome.equals(at) && !(nome.isEmpty() && at.isEmpty()) && !nome.equals(a.item.nome)) { if (nome.isEmpty()) r.tag().remove("nome"); else r.tag().put("nome", nome); custo++; }
        sai.it[0] = custo == 0 ? null : r;
    }
    public void em(int X, int Y, int Z) { ancora(X, Y, Z); }
    @Override public Inv[] soltos() { return new Inv[]{in}; }
    @Override public void fechou() { for (int i = 0; i < 2; i++) if (in.get(i) != null) { p.dar(in.get(i)); in.it[i] = null; } }
}
