package com.triolevelup.sementerra.world;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.item.ItemStack;

/** O que um bloco com dados pode pedir ao desenhista: peças que giram, itens à mostra, feixes, líquidos. Não depende da placa de vídeo. */
public interface Desenho {
    /** Matriz local já no centro do bloco (1 unidade = 1 bloco); use util.M para girar e mover. */
    float[] matriz();
    /** Malha de uma forma com os ladrilhos do bloco, centrada no bloco, com a matriz atual. */
    void forma(Shape f, Block b, int meta);
    void item(ItemStack s);
    /** Miniatura de uma criatura de pé na origem da matriz atual (dna 0 = espécie feita à mão). Devolve falso se está longe demais para valer a pena. */
    boolean criatura(String especie, long dna, float altura);
    /** Caixa lisa em pixels (1/16) na matriz atual. */
    void caixa(float x0, float y0, float z0, float x1, float y1, float z1, int cor, boolean luz);
    /** Caixa com a textura de um ladrilho (líquidos em tanques). */
    void cheio(int ladrilho, float x0, float y0, float z0, float x1, float y1, float z1, int cor, int alfa, boolean luz);
    /** Feixe entre dois pontos relativos ao centro do bloco. */
    void feixe(float x0, float y0, float z0, float x1, float y1, float z1, float raio, int cor);
    /** Construção solta (moinho, veículo) com o bloco de origem no centro da matriz atual; rpm move as peças dela. */
    void montagem(com.triolevelup.sementerra.auto.Montagem q, float rpm);
    /** Item meio transparente (0..255). */
    void item(ItemStack s, int alfa);
    /** Letras viradas para o norte (−z), centradas na matriz atual. Quem está atrás não vê: desenhe de novo girado para ter dois lados. */
    void texto(Escrita e);
    /** Gira a matriz atual em torno do eixo vertical até a frente (−z) olhar para quem joga. */
    void encarar();
    /** Dali em diante, neste bloco, tudo aparece aceso, sem depender da luz do lugar. */
    void acender();
    /** Boneco de madeira de pé na origem, vestido: 0 a 3 armadura, 4 mão direita, 5 mão esquerda. pose: ângulos (ver Exposicao). */
    void manequim(com.triolevelup.sementerra.item.Inv veste, float[] pose);
    /** Segundos desde o início e fração do tick atual. */
    float tempo();
    float alfa();
}
