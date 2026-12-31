package com.triolevelup.sementerra.ui;

import com.triolevelup.sementerra.Jogo;

/** Uma tela aberta por cima do mundo (ou do fundo do título). */
public abstract class Tela {
    protected Jogo j;
    /** Congela o mundo quando se joga sozinho. */
    public boolean pausa() { return false; }
    /** Esconde o que estiver atrás? */
    public boolean escurece() { return true; }
    public void abriu() {}
    public void tick() {}
    public abstract void desenhar(Ui u);
    /** Esc ou botão voltar. */
    public void voltar() { j.fechar(this); }
    /** O botão de voltar da própria tela: ela termina de se desenhar e só então fecha, para não piscar vazia. */
    protected final void sair() { sai = true; } private boolean sai;
    public final void fimQuadro() { if (sai) { sai = false; voltar(); } }
    /** Tecla apertada; devolve true se usou. */
    public boolean tecla(int k) { return false; }
    /** LB/RB no controle: aba ou página vizinha. */
    public void lado(int d) {}
    public void fechou() {}
    /** O contexto de vídeo se perdeu: as texturas que a tela criou não existem mais. */
    public void semVideo() {}
    /** Tamanho mínimo que precisa caber (0 = tanto faz). */
    public float larguraMin() { return 316; } public float alturaMin() { return 176; }
    public final Tela com(Jogo j) { this.j = j; return this; }
}
