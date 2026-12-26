package com.triolevelup.sementerra.ui;

import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Ingred;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Lista de receitas ao lado do inventário: busca, filtro do que dá para fazer e botão que fabrica com um toque. */
final class PainelReceitas {
    private final Jogo j; private final List<Recipe> todas = new ArrayList<Recipe>(), lista = new ArrayList<Recipe>(); private final Inv grade; private boolean velha; private int marca = -1; private String busca = ""; private static boolean soPossiveis; private String chave = null; private int[] qtd = new int[0]; private Recipe sel; private final Ui.Rolo rolo = new Ui.Rolo(); private double ultClique; ItemStack sobre;
    PainelReceitas(Jogo j, String est, Inv grade) { this.j = j; this.grade = grade; todas.addAll(Recipes.de(est)); if (est.equals("bancada")) todas.addAll(Recipes.de("mao")); }
    boolean vazio() { return todas.isEmpty(); }

    /** Atualiza o que dá para fazer. A ordem só muda com "parada" falso: a lista não pode se mexer debaixo do dedo ou do mouse. */
    private void refazer(Inv inv, boolean parada) {
        int h = 17; for (int i = 0; i < inv.size(); i++) { ItemStack s = inv.get(i); h = h * 31 + (s == null ? 0 : s.item.id * 131 + s.n); } if (grade != null) for (int i = 0; i < grade.size(); i++) { ItemStack s = grade.get(i); h = h * 31 + (s == null ? 0 : s.item.id * 131 + s.n); }
        if (qtd.length < Recipes.ALL.size()) qtd = new int[Recipes.ALL.size()]; if (h != marca) { marca = h; velha = true; for (Recipe r : todas) if (r.sai != null) qtd[r.id] = r.quantas(inv, grade); }
        String c = busca + soPossiveis; if (c.equals(chave) && (!velha || parada)) return; chave = c; velha = false; lista.clear(); String[] t = Dicas.simples(busca).trim().split("\\s+");
        for (Recipe r : todas) { if (r.sai == null || soPossiveis && qtd[r.id] == 0 || !busca.isEmpty() && !Dicas.acha(r.sai.item, t)) continue; lista.add(r); } Collections.sort(lista, new Comparator<Recipe>() { @Override public int compare(Recipe a, Recipe b) { int x = qtd[a.id] > 0 ? 0 : 1, y = qtd[b.id] > 0 ? 0 : 1; return x != y ? x - y : a.id < b.id ? -1 : a.id > b.id ? 1 : 0; } }); if (sel != null && !lista.contains(sel)) sel = null;
    }

    void desenhar(Ui u, float x, float y, float w, float h, Player eu) {
        Pincel p = u.p; sobre = null; p.painel(x, y, w, h); refazer(eu.inv, u.sobre(x, y, w, h) || u.agora - ultClique < 3); int col = Math.max(3, (int) ((w - 12) / 18)); float gx = x + (w - 4 - col * 18) / 2 + 1; String b = u.campo("rec", busca, "Buscar receita", x + 5, y + 5, w - 29, 14, 24); if (!b.equals(busca)) { busca = b; rolo.topo(); } if (u.icone("recf", Icones.TROFEU, x + w - 21, y + 4, 16, soPossiveis ? "Mostrando só o que dá para fazer" : "Mostrar só o que dá para fazer", soPossiveis)) soPossiveis = !soPossiveis;
        float dh = 57, gy = y + 23, gh = h - 26 - dh; int lin = (lista.size() + col - 1) / col; float oy = u.rolar(rolo, x + 3, gy, w - 5, gh, lin * 18 + 2); for (int i = 0; i < lista.size(); i++) { float cx = gx + i % col * 18, cy = oy + 1 + i / col * 18; if (cy + 18 < gy || cy > gy + gh) continue; Recipe r = lista.get(i); boolean da = qtd[r.id] > 0, em = u.sobre(cx - 1, cy - 1, 18, 18); p.ret(cx - 1, cy - 1, 17, 17, r == sel ? 0x4A7A3A : em ? 0x46506A : da ? 0x2C4030 : 0x1A1E29); p.pilha(r.sai, cx, cy); if (!da) p.ret(cx - 1, cy - 1, 17, 17, 0x151923, 130); if (em) sobre = r.sai; if (u.clicou("r" + r.id, cx - 1, cy - 1, 18, 18)) { u.clique.run(); boolean duplo = sel == r && u.agora - ultClique < 0.35; ultClique = u.agora; sel = r; if (da) { if (duplo) j.cli.craftar(r.id, 1); else if (grade != null) j.cli.craftar(r.id, 0); } } } u.rolou(); u.fimRolagem(); if (lista.isEmpty()) p.centro(soPossiveis ? "Junte materiais" : "Nada encontrado", x + w / 2, gy + gh / 2 - 4, Pincel.SUAVE);
        float dy = y + h - dh; p.ret(x + 3, dy, w - 6, 1, 0x3A4458); if (sel == null) { List<String> l = Fonte.quebra("Toque numa receita para ver os materiais.", (int) w - 14); for (int i = 0; i < l.size(); i++) p.centro(l.get(i), x + w / 2, dy + 14 + i * 11, 0x7A849A); return; }
        int n = qtd[sel.id]; p.texto(Fonte.corta((sel.sai.n > 1 ? sel.sai.n + "× " : "") + sel.sai.nome(), (int) w - 12), x + 6, dy + 5, Hud.raro(sel.sai.item.raridade)); float ix = x + 6; int k = sel.in.length; float passo = Math.min(22, (w - 14) / Math.max(1, k)); for (Ingred g : sel.in) { List<Item> l = g.itens(); if (l.isEmpty()) continue; Item it = l.get((int) (u.agora * 0.9) % l.size()); ItemStack s = new ItemStack(it, 1); p.slot(ix, dy + 17); int tem = eu.inv.conta(g) + (grade == null ? 0 : grade.conta(g)); p.pilha(s, ix, dy + 17, "" + g.n); if (tem < g.n) p.ret(ix, dy + 17, 16, 16, 0xC02020, 90); if (u.sobre(ix - 1, dy + 16, 18, 18)) sobre = s; ix += passo; }
        float bw = (w - 16) / 3, by = dy + 38; boolean ok = n > 0; int um = sel.sai.n, muito = Math.min(n, Math.max(1, sel.sai.max() / Math.max(1, um))); if (u.botao("fz1", "Fazer", x + 5, by, bw, 14, 0x3F8F34, ok)) j.cli.craftar(sel.id, 1); if (u.botao("fz5", "×" + Math.min(5, Math.max(1, n)), x + 8 + bw, by, bw, 14, 0x3F6F54, n > 1)) j.cli.craftar(sel.id, Math.min(5, n)); if (u.botao("fzt", n > 5 ? "×" + muito : "Tudo", x + 11 + bw * 2, by, bw, 14, 0x3F6F54, n > 5)) j.cli.craftar(sel.id, muito);
    }
    boolean tecla(int k) { return false; }
}
