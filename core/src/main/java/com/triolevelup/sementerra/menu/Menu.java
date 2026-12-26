package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.world.BlockEntity;
import java.util.ArrayList;

/**
 * Um menu aberto (inventário, baú, máquina...). A mesma classe existe nos dois lados: o servidor resolve os cliques
 * e o cliente só desenha. Medidas em pixels de interface.
 */
public class Menu {
    public static final int P = 18;
    public int id;
    public final Player p;
    public String titulo = "";
    public int larg = 176, alt = 166;
    public final ArrayList<Slot> slots = new ArrayList<Slot>();
    public final ArrayList<Peca> pecas = new ArrayList<Peca>();
    /** Valores sincronizados (progresso, energia, fluidos...). */
    public int[] val = new int[0];
    /** Estação cujas receitas aparecem na lista lateral (null = nenhuma). */
    public String estacao;
    public BlockEntity be;
    /** Para menus sem bloco: tipo e dados enviados ao cliente (ver Menus). */
    public com.triolevelup.sementerra.util.Data rede;
    /** Campo que já abre pronto para escrever (a ação dele) ou -1. */
    public int focar = -1;
    /** Primeiro slot do inventário do jogador. */
    public int iniJog = -1;

    public Menu(Player p) { this.p = p; }

    protected Slot slot(Slot s) { slots.add(s); return s; }
    protected Slot slot(Inv inv, int i, int x, int y) { return slot(new Slot(inv, i, x, y)); }
    protected void grade(Inv inv, int ini, int col, int lin, int x, int y) { for (int l = 0; l < lin; l++) for (int c = 0; c < col; c++) slot(inv, ini + l * col + c, x + c * P, y + l * P); }
    /** Mochila (3 linhas) e barra do jogador. */
    protected void jogador(int x, int y) { iniJog = slots.size(); grade(p.inv, 9, 9, 3, x, y); grade(p.inv, 0, 9, 1, x, y + 3 * P + 4); }
    public Peca peca(int tipo, int x, int y, int w, int h) { Peca q = new Peca(tipo, x, y, w, h); pecas.add(q); return q; }

    /** Servidor: atualiza val. */
    public void tick() {}
    public void fechou() {}
    private static final Inv[] NADA = {};
    /** Espaços que só existem enquanto a tela está aberta (grade, bigorna, mesa de encantar): são salvos junto com o jogador. */
    public Inv[] soltos() { return NADA; }
    /** Botão apertado. */
    public void acao(int a, int v, String t) { if (be != null) be.acao(p, a, v, t); }
    private double ancX, ancY = -999, ancZ;
    /** Prende o menu a um lugar: afastar-se fecha. */
    public void ancora(int x, int y, int z) { ancX = x + 0.5; ancY = y + 0.5; ancZ = z + 0.5; }
    public boolean valido() { return be != null ? !be.removida && p.dist2(be.x + 0.5, be.y + 0.5, be.z + 0.5) < 100 : ancY < -900 || p.dist2(ancX, ancY, ancZ) < 100; }

    // ------------------------------------------------------------------ cliques (servidor)
    public static final int NORMAL = 0, RAPIDO = 1, BARRA = 2, JOGAR = 3, CLONAR = 4, JUNTAR = 5;

    /** botao: 0 esquerdo, 1 direito (ou número da barra no modo BARRA). s = -1: clicou fora. */
    public void clique(int s, int botao, int modo) {
        if (s < 0) {
            if (p.cursor != null) { p.w.soltar(botao == 1 ? p.cursor.tirar(1) : p.cursor, p.x, p.y + 1.3, p.z); if (botao != 1 || p.cursor.n <= 0) p.cursor = null; }
            return;
        }
        if (s >= slots.size()) return;
        Slot q = slots.get(s); ItemStack t = q.get();
        if (q.fantasma) { if (p.cursor == null) q.set(null); else q.set(p.cursor.copy(1)); return; }
        if (modo == CLONAR) { if (p.criativo() && t != null && p.cursor == null) p.cursor = t.copy(t.max()); return; }
        if (modo == JOGAR) { if (t != null && q.podeTirar(p)) { ItemStack f = botao == 1 ? t.tirar(t.n) : t.tirar(1); q.set(t); q.retirou(p, f); p.w.soltar(f, p.x, p.y + 1.3, p.z); } return; }
        if (modo == RAPIDO) { if (t != null && q.podeTirar(p)) rapido(s); return; }
        if (modo == BARRA) {
            ItemStack b = botao == 40 ? p.segunda.get(0) : p.inv.get(botao); Inv bi = botao == 40 ? p.segunda : p.inv; int ix = botao == 40 ? 0 : botao;
            if (q.inv == bi && q.i == ix) return;
            if (t != null && !q.podeTirar(p)) return;
            if (b == null) { if (t != null) { q.set(null); bi.set(ix, t); q.retirou(p, t); } }
            else if (q.aceita(b) && b.n <= q.max(b)) { q.set(b); bi.set(ix, t); if (t != null) q.retirou(p, t); }
            return;
        }
        if (modo == JUNTAR) { // duplo clique: junta iguais no cursor
            if (p.cursor == null) return;
            for (Slot o : slots) { if (p.cursor.n >= p.cursor.max()) break; ItemStack v = o.get(); if (o.saida || o.fantasma || v == null || !v.igual(p.cursor)) continue; int k = Math.min(v.n, p.cursor.max() - p.cursor.n); v.n -= k; p.cursor.n += k; o.set(v); }
            return;
        }
        if (p.cursor == null) {
            if (t == null || !q.podeTirar(p)) return;
            ItemStack f = t.tirar(botao == 1 && !q.saida ? (t.n + 1) / 2 : t.n); q.set(t); p.cursor = f; q.retirou(p, f);
        } else if (t == null) {
            if (!q.aceita(p.cursor)) return;
            ItemStack f = p.cursor.tirar(botao == 1 ? 1 : Math.min(p.cursor.n, q.max(p.cursor))); if (p.cursor.n <= 0) p.cursor = null; q.set(f);
        } else if (t.igual(p.cursor)) {
            if (q.saida) { if (p.cursor.n + t.n <= p.cursor.max() && q.podeTirar(p)) { ItemStack f = t.tirar(t.n); q.set(t); p.cursor.n += f.n; q.retirou(p, f); } return; }
            if (!q.aceita(p.cursor)) return;
            int k = Math.min(botao == 1 ? 1 : p.cursor.n, q.max(t) - t.n); if (k <= 0) return; t.n += k; p.cursor.n -= k; if (p.cursor.n <= 0) p.cursor = null; q.set(t);
        } else if (!q.saida && q.aceita(p.cursor) && p.cursor.n <= q.max(p.cursor) && q.podeTirar(p)) { ItemStack c = p.cursor; q.set(c); p.cursor = t; q.retirou(p, t); }
    }

    /** Shift+clique: manda para o outro lado do menu. */
    protected void rapido(int s) {
        Slot q = slots.get(s);
        for (int volta = 0; volta < 64; volta++) {
            ItemStack t = q.get(); if (t == null) return;
            ItemStack f = t.copy(); int antes = f.n;
            if (iniJog >= 0 && s >= iniJog) { f = por(f, 0, iniJog); if (f != null && f.n == antes) f = s < iniJog + 27 ? por(f, iniJog + 27, iniJog + 36) : por(f, iniJog, iniJog + 27); }
            else if (iniJog >= 0) { f = por(f, iniJog + 27, iniJog + 36); f = f == null ? null : por(f, iniJog, iniJog + 27); }
            int foi = antes - (f == null ? 0 : f.n); if (foi <= 0) return;
            ItemStack tirado = t.tirar(foi); q.set(t); q.retirou(p, tirado);
            if (!q.saida) return;
        }
    }

    private ItemStack por(ItemStack s, int de, int ate) {
        for (int k = 0; k < 2; k++) for (int i = de; i < ate; i++) {
            Slot q = slots.get(i); ItemStack t = q.get();
            if (q.fantasma || q.saida || !q.aceita(s)) continue;
            if (k == 0) { if (t == null || !t.igual(s)) continue; int d = Math.min(s.n, q.max(t) - t.n); if (d <= 0) continue; t.n += d; s.n -= d; q.set(t); }
            else { if (t != null) continue; q.set(s.tirar(Math.min(s.n, q.max(s)))); }
            if (s.n <= 0) return null;
        }
        return s;
    }
}
