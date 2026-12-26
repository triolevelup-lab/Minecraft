package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.*;
import com.triolevelup.sementerra.item.Items;

/** Chave e nome de tudo que está numa aba: AbaLista rubrita|maquina|decor... */
public final class AbaLista {
    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); Items.init(); int n = a[0].equals("rubrita") ? Blocks.A_RUBRITA : a[0].equals("maquina") ? Blocks.A_MAQUINA : Blocks.A_DECOR; StringBuilder b = new StringBuilder(); for (Block k : Blocks.ALL) if (k != null && k.aba == n) b.append(k.key).append('=').append(k.nome).append("; "); System.out.println(b);
    }
}
