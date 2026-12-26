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
    /** Nome do aparelho, para sugerir um apelido. */
    String aparelho();
}
