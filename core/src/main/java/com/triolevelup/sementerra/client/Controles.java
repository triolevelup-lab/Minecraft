package com.triolevelup.sementerra.client;

/** O que o jogador está pedindo agora, venha do teclado, do mouse ou dos dedos. */
public final class Controles {
    public float frente, lado;
    public boolean pulo, agachar, correr, atacar, usar;
    /** Cliques que ainda não foram atendidos. */
    public int cliqueAtaque, cliqueUso, cliquePulo;
    /** Pula sozinho ao encostar num degrau (padrão no celular). */
    public boolean autoPulo;
    /** Direção do dedo na tela, quando não é a do centro. */
    public boolean raioLivre; public float rx, ry, rz;
    /** A criatura em que o dedo encostou: o golpe é dela mesmo que ela ande antes de o dedo soltar. */
    public com.triolevelup.sementerra.entity.Living alvo;

    public void soltar() { frente = lado = 0; pulo = agachar = correr = atacar = usar = false; cliqueAtaque = cliqueUso = cliquePulo = 0; raioLivre = false; alvo = null; }
}
