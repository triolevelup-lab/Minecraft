package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.auto.*;
import com.triolevelup.sementerra.item.Items;

/** Caixa de cada projeto de veículo, em blocos. */
public final class Medidas {
    public static void main(String[] a) throws Exception {
        Items.init(); for (String[] m : Veiculos.MODELOS) { Montagem q = Veiculos.modelo(m[0]); int[] n = {99, 99, 99}, x = {-99, -99, -99}; for (Montagem.Peca p : q.l) { int[] c = {p.x, p.y, p.z}; for (int i = 0; i < 3; i++) { n[i] = Math.min(n[i], c[i]); x[i] = Math.max(x[i], c[i]); } } System.out.println(m[0] + " x " + n[0] + ".." + x[0] + "  y " + n[1] + ".." + x[1] + "  z " + n[2] + ".." + x[2] + "  peças " + q.l.size()); }
    }
}
