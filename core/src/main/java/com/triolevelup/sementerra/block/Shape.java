package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.util.BoxList;

/** Forma de um bloco: como desenhar e quais caixas ocupam espaço. */
public abstract class Shape {
    public abstract void malha(Mesher m, Block b, int x, int y, int z, int meta);
    public abstract void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList out);
    public void contorno(BlockView w, Block b, int x, int y, int z, int meta, BoxList out) { caixas(w, b, x, y, z, meta, out); }
    /** Esta face cobre todo o lado do cubo? (para apoio de tochas, trilhos etc.) */
    public boolean faceCheia(int meta, int d) { return false; }
}
