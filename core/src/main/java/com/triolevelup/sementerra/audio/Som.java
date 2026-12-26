package com.triolevelup.sementerra.audio;

/** Números dos sons do jogo; a síntese de cada um está em Synth. */
public final class Som {
    private Som() {}
    // 0..15 passo, 16..31 quebra, 32..47 coloca (por material de bloco)
    public static final int PASSO = 0, QUEBRA = 16, COLOCA = 32;
    public static final int CLIQUE = 48, POP = 49, DOR = 50, MORTE = 51, EXPLOSAO = 52, FOGO = 53, AGUA = 54, NADAR = 55, COMER = 56, BEBER = 57, ARCO = 58, FLECHA = 59, ESPADA = 60, CRITICO = 61, ESCUDO = 62, XP = 63,
            NIVEL = 64, BAU_ABRE = 65, BAU_FECHA = 66, PORTA_ABRE = 67, PORTA_FECHA = 68, PISTAO = 69, PISTAO_VOLTA = 70, FERRAMENTA_QUEBRA = 71, BIGORNA = 72, FORNALHA = 73, PORTAL = 74, TELEPORTE = 75, TROVAO = 76, CHUVA = 77,
            RUGIDO = 78, FEITICO = 79, CHOQUE = 80, GELO = 81, MAQUINA = 82, SERRA = 83, PRENSA = 84, VAPOR = 85, LASER = 86, MOTOR = 87, SINO = 88, NOTA = 89, BALDE = 90, ENCANTAR = 91, POCAO = 92, VIDRO = 93, ROBO = 94,
            ACHOU = 95, ALAVANCA = 96, TNT = 97, LEVELUP = 98, CAVERNA = 99, VENTO = 100, ISQUEIRO = 101, PESCA = 102, CURA = 103, MOEDA = 104, ERRO = 105, CHICOTE = 106, ASA = 107, BUZINA = 108, FOGUETE = 109, ESTOURO = 110;
    /** Vozes de criaturas: VOZ + espécie*3 + (0 parada, 1 dor, 2 morte). DNA: VOZ_DNA com o gene no dado. */
    public static final int VOZ = 1000, VOZ_DNA = 9000;
}
