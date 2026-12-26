package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Items;

/** Todas as espécies: chave, nome e tipo. */
public final class Especies {
    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); Items.init(); StringBuilder b = new StringBuilder(); for (Species s : Species.TODAS) b.append(s.key).append('=').append(s.nome).append(s.indole == Species.HOSTIL ? "!" : s.indole == Species.NEUTRO ? "~" : "").append(s.chefe ? "*" : "").append(String.format(java.util.Locale.ROOT, " %.1fx%.1f; ", s.larg, s.alt)); System.out.println(b);
    }
}
