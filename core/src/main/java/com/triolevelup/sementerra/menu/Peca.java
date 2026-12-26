package com.triolevelup.sementerra.menu;

/** Elemento visual de um menu ligado a um valor sincronizado: barra, seta de progresso, tanque, botão, texto. */
public final class Peca {
    public static final int SETA = 0, FOGO = 1, BARRA = 2, TANQUE = 3, BOTAO = 4, TEXTO = 5, ENGRENAGEM = 6, CAMPO = 7, ENCANTO = 8;
    public final int tipo, x, y, w, h;
    /** Índice em Menu.val do valor e do máximo (-1 = não usa). */
    public int v = -1, m = -1, cor = 0xE04030, acao = -1;
    /** Formato do texto: %d é trocado pelo valor. */
    public String texto = "";
    /** Se não vazio, textos por valor. */
    public String[] opcoes;

    public Peca(int tipo, int x, int y, int w, int h) { this.tipo = tipo; this.x = x; this.y = y; this.w = w; this.h = h; }
    public Peca val(int v, int m) { this.v = v; this.m = m; return this; }
    public Peca cor(int c) { cor = c; return this; }
    public Peca txt(String t) { texto = t; return this; }
    public Peca acao(int a) { acao = a; return this; }
    public Peca ops(String... o) { opcoes = o; return this; }
}
