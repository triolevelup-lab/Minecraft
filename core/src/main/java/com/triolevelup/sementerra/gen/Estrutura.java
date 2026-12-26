package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/** Uma construção já planejada: lista de peças que são escritas chunk a chunk. */
public final class Estrutura {
    /** Parte de uma construção com sua caixa de ocupação. */
    public abstract static class Peca {
        public int x0, y0, z0, x1, y1, z1; long semente;
        abstract void fazer(Obra o, Rng r);
        Peca caixa(int ax, int ay, int az, int bx, int by, int bz) { x0 = Math.min(ax, bx); y0 = Math.min(ay, by); z0 = Math.min(az, bz); x1 = Math.max(ax, bx); y1 = Math.max(ay, by); z1 = Math.max(az, bz); return this; }
        boolean cruza(Peca p, int m) { return x1 + m >= p.x0 && x0 - m <= p.x1 && z1 + m >= p.z0 && z0 - m <= p.z1; }
    }
    public final Estruturas.Tipo tipo; public final int x, y, z; public final List<Peca> pecas = new ArrayList<Peca>();
    /** Escrita antes das árvores? (subterrâneas) */
    public boolean antes; public String nome = ""; int raio;
    Estrutura(Estruturas.Tipo t, int x, int y, int z) { tipo = t; this.x = x; this.y = y; this.z = z; }
    Peca add(Peca p, Rng r) { p.semente = r.nextLong(); pecas.add(p); return p; }
    void fazer(Obra o, Gerador g) { for (int i = 0; i < pecas.size(); i++) { Peca p = pecas.get(i); if (o.toca(p.x0, p.z0, p.x1, p.z1)) p.fazer(o, new Rng(p.semente)); } }
}
