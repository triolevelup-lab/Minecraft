package com.triolevelup.sementerra.world;

/** Cubo de 16×16×16 blocos. Índice = y<<8 | z<<4 | x. */
public final class Section {
    public final short[] id, luz;
    public final byte[] meta;
    /** Quantos blocos não são ar e quantos recebem sorteio aleatório. */
    public int cheios, sorteados;

    public Section() { id = new short[4096]; luz = new short[4096]; meta = new byte[4096]; }
    private Section(Section o) { id = o.id.clone(); luz = o.luz.clone(); meta = o.meta.clone(); cheios = o.cheios; sorteados = o.sorteados; }
    public Section copia() { return new Section(this); }

    public void recontar() {
        cheios = sorteados = 0;
        com.triolevelup.sementerra.block.Block[] all = com.triolevelup.sementerra.block.Blocks.ALL;
        for (short s : id) if (s != 0) { cheios++; if (all[s].sorteado) sorteados++; }
    }
}
