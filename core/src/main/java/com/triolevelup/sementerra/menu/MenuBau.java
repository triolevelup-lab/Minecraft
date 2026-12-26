package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;

/** Baús, barris, mochilas e qualquer caixa com colunas×linhas. */
public class MenuBau extends Menu {
    public MenuBau(Player p, Inv inv, String nome, int col, int lin) {
        super(p); titulo = nome; larg = Math.max(176, col * P + 14); alt = 17 + lin * P + 97;
        grade(inv, 0, col, lin, (larg - col * P) / 2 + 1, 18);
        jogador((larg - 162) / 2 + 1, 31 + lin * P);
    }
}
