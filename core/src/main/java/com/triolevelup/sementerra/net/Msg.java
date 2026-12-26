package com.triolevelup.sementerra.net;

/** Números das mensagens (primeiro byte de cada Buf). Até 63: cliente -> servidor; de 64 em diante: servidor -> cliente. */
public final class Msg {
    private Msg() {}
    public static final int VERSAO = 1;
    public static final int OLA = 1, POS = 2, ENTRADA = 3, CAVA = 4, USA = 5, USA_AR = 6, PARA = 7, GOLPE = 8, INTERAGE = 9, MAO = 10, CLIQUE = 11, FECHA = 12, ACAO = 13, CRAFTA = 14, CHAT = 15, CRIA = 16, INVENTARIO = 17,
            SOLTA = 18, RENASCE = 19, DISTANCIA = 20, DESMONTA = 21, TROCA_MAO = 22, PING = 23, PAUSA = 24, ESPIA = 25;
    public static final int BEMVINDO = 64, DIMENSAO = 65, CHUNK = 66, LARGA = 67, BLOCO = 68, BE = 69, NASCE = 70, MOVE = 71, ESTADO = 72, SOME = 73, EVENTO = 74, SOM = 75, FX = 76, HORA = 77, STATUS = 78, INV = 79, MENU = 80,
            SLOT = 81, VALOR = 82, FECHOU = 83, AVISO = 84, FALA = 85, VELOCIDADE = 86, TELEPORTE = 87, MONTA = 88, MORTE = 89, RACHA = 90, CONQUISTA = 91, TCHAU = 92, PONG = 93, EFEITOS = 94, TREMOR = 95, JOGADORES = 96, CAOS = 97, MAPA = 98, PACOTE = 100, BICHO = 99;
}
