package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Robo;
import com.triolevelup.sementerra.item.Inv;

/** Programação do robô: oito cartões em sequência, liga/desliga e compartimento de carga. */
public final class MenuRobo extends Menu {
    private final Robo r;
    public MenuRobo(Player p, Inv inv, Robo r) {
        super(p); this.r = r; titulo = "Robô Ajudante"; larg = 230; alt = 222; val = new int[Robo.CARTOES + 4];
        for (int i = 0; i < Robo.CARTOES; i++) peca(Peca.BOTAO, 8 + (i % 2) * 108, 18 + (i / 2) * 18, 104, 16).val(i, -1).ops(Robo.TAREFAS).acao(i);
        peca(Peca.BARRA, 8, 92, 104, 10).val(Robo.CARTOES, Robo.CARTOES + 1).cor(0x40C8F0); peca(Peca.BOTAO, 116, 90, 50, 14).val(Robo.CARTOES + 2, -1).ops("Ligar", "Desligar").acao(20); peca(Peca.BOTAO, 170, 90, 50, 14).txt("Base aqui").acao(21);
        grade(inv, 0, 9, 2, 35, 106); jogador(35, 146);
    }
    @Override public void tick() { if (r == null) return; for (int i = 0; i < Robo.CARTOES; i++) val[i] = r.prog[i]; val[Robo.CARTOES] = r.energia; val[Robo.CARTOES + 1] = Robo.EMAX; val[Robo.CARTOES + 2] = r.ligado ? 1 : 0; val[Robo.CARTOES + 3] = r.passoP; }
    @Override public void acao(int a, int v, String t) { if (r != null) r.botao(a, v); }
    @Override public boolean valido() { return r == null || !r.morta && p.dist2(r) < 64; }
}
