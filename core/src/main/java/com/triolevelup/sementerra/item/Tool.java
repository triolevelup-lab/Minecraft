package com.triolevelup.sementerra.item;

/** Tipos de ferramenta. */
public final class Tool {
    private Tool() {}
    public static final int NADA = 0, PICARETA = 1, MACHADO = 2, PA = 3, ENXADA = 4, TESOURA = 5, ESPADA = 6, MARTELO = 7, FOICE = 8, MULTI = 9;
    public static final String[] NOME = {"", "Picareta", "Machado", "Pá", "Enxada", "Tesoura", "Espada", "Martelo", "Foice", "Multiferramenta"};

    /** A ferramenta t serve para blocos que pedem a ferramenta alvo? */
    public static boolean serve(int t, int alvo) {
        if (alvo == NADA) return true;
        return t == alvo || (t == MARTELO && alvo == PICARETA) || (t == FOICE && alvo == ENXADA) || (t == MULTI && alvo != TESOURA && alvo != ESPADA);
    }
}
