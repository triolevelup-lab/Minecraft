package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;

/** Estação de receitas em lista: escolhe-se a receita e o material sai do inventário. */
public class MenuLista extends Menu {
    public MenuLista(Player p, String estacao, String nome) { super(p); this.estacao = estacao; titulo = nome; alt = 100; jogador(8, 18); }
    public void em(int x, int y, int z) { ancora(x, y, z); }
}
