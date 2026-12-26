package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;

/** Um espaço clicável de um menu. */
public class Slot {
    public final Inv inv; public final int i, x, y;
    /** Só retira (resultado). */
    public boolean saida;
    /** Filtro: guarda só uma cópia do item. */
    public boolean fantasma;
    /** Ladrilho de dica desenhado quando vazio (-1 = nenhum). */
    public int fundo = -1;

    public Slot(Inv inv, int i, int x, int y) { this.inv = inv; this.i = i; this.x = x; this.y = y; }
    public Slot saida() { saida = true; return this; }
    public Slot fantasma() { fantasma = true; return this; }
    public Slot fundo(int t) { fundo = t; return this; }

    public ItemStack get() { return inv.get(i); }
    public void set(ItemStack s) { inv.set(i, s); }
    public boolean aceita(ItemStack s) { return !saida && inv.aceita(i, s); }
    public int max(ItemStack s) { return Math.min(s.max(), inv.limite()); }
    /** Chamado quando o jogador retira q unidades. */
    public void retirou(Player p, ItemStack s) {}
    public boolean podeTirar(Player p) { return true; }
}
