package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.tex.Tiles;

/** Inventário do jogador (armadura + grade 2×2) e bancada (grade 3×3). */
public class MenuInv extends Menu {
    public final Inv grade, saida = new Inv(1);
    private final int lado;
    private Recipe rec;
    private boolean ocupado;

    public MenuInv(final Player p, final int lado, double[] pos) {
        super(p); if (pos != null) ancora((int) pos[0], (int) pos[1], (int) pos[2]); this.lado = lado; titulo = lado == 2 ? "Inventário" : "Bancada de Trabalho"; estacao = lado == 2 ? "mao" : "bancada";
        grade = new Inv(lado * lado);
        int gx = lado == 2 ? 98 : 30, gy = lado == 2 ? 18 : 17;
        grade(grade, 0, lado, lado, gx, gy);
        slot(new Slot(saida, 0, lado == 2 ? 154 : 124, lado == 2 ? 28 : 35) {
            @Override public void retirou(Player q, ItemStack s) { ocupado = true; for (int i = 0; i < grade.size(); i++) { ItemStack g = grade.get(i); if (g == null) continue; String dv = g.item.devolve; g.n--; grade.it[i] = g.n <= 0 ? null : g; if (dv != null) { ItemStack r = ItemStack.of(dv, 1); if (grade.it[i] == null) grade.it[i] = r; else q.dar(r); } } ocupado = false; recalcular(); }
        }.saida());
        if (lado == 2) {
            String[] f = {"slot_botas", "slot_calca", "slot_peito", "slot_capacete"};
            for (int i = 0; i < 4; i++) slot(p.vestes, 3 - i, 8, 8 + i * P).fundo(Tiles.get(f[3 - i]));
            slot(p.segunda, 0, 77, 62).fundo(Tiles.get("slot_escudo"));
        }
        jogador(8, 84);
        if (!p.w.cliente) { grade.mudou = new Runnable() { public void run() { if (!ocupado) recalcular(); } }; recalcular(); }
    }

    private void recalcular() { rec = Recipes.achar(grade, lado); saida.it[0] = rec == null ? null : rec.sai.copy(); }

    /** Preenche a grade com uma receita (toque na lista). */
    public void preencher(Recipe r) {
        devolver();
        ItemStack[] m = r.montar(p.inv, lado); if (m != null) for (int i = 0; i < m.length; i++) grade.it[i] = m[i];
        recalcular();
    }

    /** Tudo o que está na grade volta para a mochila. */
    public void devolver() { for (int i = 0; i < grade.size(); i++) if (grade.it[i] != null) { ItemStack g = grade.it[i]; grade.it[i] = null; p.dar(g); } recalcular(); }

    @Override public void fechou() { devolver(); saida.it[0] = null; }
    @Override public Inv[] soltos() { return new Inv[]{grade}; }
}
