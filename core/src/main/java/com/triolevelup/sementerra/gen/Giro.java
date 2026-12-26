package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.util.Dir;

/** Gira os dados de um bloco junto com a construção (casas viradas, veículos, moinhos). */
public final class Giro {
    private Giro() {}
    private static final int[] TR = {1, 0, 5, 4, 2, 3, 7, 8, 9, 6};
    /** k quartos de volta no sentido horário visto de cima. */
    public static int meta(Block b, int m, int k) {
        k &= 3; if (k == 0) return m; Shape s = b.shape;
        if (s == Shapes.ESCADA || s == Shapes.PORTAO || s == Shapes.PORTA || s == Shapes.ALCAPAO || s == Shapes.CAMA || s == Shapes.CHAPA) return m & ~3 | (m + k & 3);
        if (s == Shapes.TRILHO) { int t = m & 15; if (t < 10) for (int i = 0; i < k; i++) t = TR[t]; return m & ~15 | t; }
        if (s == Shapes.PORTAL) return (m & 3) == 0 || (k & 1) == 0 ? m : m ^ 3;
        if (b.orient == Block.O_EIXO) return (k & 1) == 0 || (m & 3) == 0 ? m : m & ~3 | 3 - (m & 3);
        if (b.orient == Block.O_FRENTE4 || b.orient == Block.O_FRENTE6 || b.orient == Block.O_PAREDE || s == Shapes.TOCHA || s == Shapes.BOTAO || s == Shapes.ALAVANCA || s == Shapes.BAU || s == Shapes.PISTAO || s == Shapes.CABECA) { int d = m & 7; return d < 2 || d > 5 ? m : m & ~7 | Dir.rot(d, k); }
        return m;
    }
}
