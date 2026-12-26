package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.gen.Gerador;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.world.Dimension;

/** Grade de alturas do terreno: semente x z raio passo. */
public final class Alturas {
    public static void main(String[] a) throws Exception {
        Items.init(); Gerador g = new Gerador(Dimension.get(0), Long.parseLong(a[0])); int X = Integer.parseInt(a[1]), Z = Integer.parseInt(a[2]), r = Integer.parseInt(a[3]), p = Integer.parseInt(a[4]);
        for (int z = Z - r; z <= Z + r; z += p) { StringBuilder b = new StringBuilder(String.format("%5d |", z)); for (int x = X - r; x <= X + r; x += p) b.append(String.format("%4d", g.altura(x, z))); System.out.println(b); }
    }
}
