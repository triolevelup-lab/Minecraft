package com.triolevelup.sementerra.entity;

/** Efeitos temporários (poções, venenos, bênçãos) que uma criatura pode ter. */
public final class Fx {
    private Fx() {}
    public static final int VELOCIDADE = 0, LENTIDAO = 1, PRESSA = 2, FADIGA = 3, FORCA = 4, FRAQUEZA = 5, REGENERACAO = 6, VENENO = 7, DEFINHAR = 8, RESISTENCIA = 9, ANTIFOGO = 10, SALTO = 11,
            VISAO = 12, INVISIVEL = 13, RESPIRAR = 14, PLUMA = 15, LEVITAR = 16, FOME = 17, SACIEDADE = 18, BRILHO = 19, CEGUEIRA = 20, SORTE = 21, GELO = 22, CHOQUE = 23, ABSORCAO = 24, VAMPIRO = 25, ESPINHOS = 26, ATORDOADO = 27, VOO = 28;
    public static final int N = 29;
    public static final String[] NOME = {"Velocidade", "Lentidão", "Pressa", "Fadiga", "Força", "Fraqueza", "Regeneração", "Veneno", "Definhar", "Resistência", "Resistência ao Fogo", "Supersalto",
            "Visão Noturna", "Invisibilidade", "Respiração Aquática", "Queda de Pluma", "Levitação", "Fome", "Saciedade", "Brilho", "Cegueira", "Sorte", "Congelamento", "Choque", "Absorção", "Vampirismo", "Espinhos", "Atordoamento", "Voo"};
    public static final int[] COR = {0x7CC8F0, 0x5A6C81, 0xD9C043, 0x4A4217, 0xE03A2A, 0x6A6A6A, 0xF06AB0, 0x5FA030, 0x3A2A2A, 0x9A5A3A, 0xF09A3A, 0x3AF06A,
            0x2A4AE0, 0xB0B8C8, 0x2EA0C8, 0xF0F0E0, 0xD0F0FF, 0x5A7A3A, 0xF0A030, 0xFFE070, 0x1A1A24, 0x4AD04A, 0xA0E0FF, 0xFFF060, 0xF0C020, 0xA01030, 0x4A8A2A, 0xE0E060, 0xF0F4FF};
    /** Efeitos ruins para quem recebe. */
    public static boolean ruim(int f) { return f == LENTIDAO || f == FADIGA || f == FRAQUEZA || f == VENENO || f == DEFINHAR || f == LEVITAR || f == FOME || f == CEGUEIRA || f == GELO || f == CHOQUE || f == ATORDOADO; }
}
