package com.triolevelup.sementerra;

import java.io.File;

/** O que muda entre computador e celular. */
public interface Plataforma {
    /** Pasta onde ficam mundos, opções e fotos. */
    File pasta();
    boolean celular();
    /** Deixa o aparelho ouvir os avisos da rede Wi-Fi (Android precisa de permissão especial). */
    void ouvirRede(boolean v);
    /** Mostra ou esconde o teclado do celular. */
    void teclado(boolean v);
    void vibrar(int ms);
    /** Lê o controle de videogame: eixos (alavancas x/y e gatilhos 0 a 1) e botões na ordem de {@link com.triolevelup.sementerra.ui.Controle}. Devolve o nome, ou null se não houver nenhum. */
    String controle(float[] eixos, boolean[] botoes);
    /** Nome do aparelho, para sugerir um apelido. */
    String aparelho();
}
