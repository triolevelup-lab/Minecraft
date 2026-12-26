package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.gen.*;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.world.*;

/** Lista as construções de um tipo em volta da origem: Vilarejo semente tipo quantas. Com "placas" x z raio: o que está escrito e exposto por ali. */
public final class Vilarejo {
    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); Items.init(); Gerador g = new Gerador(Dimension.get(0), Long.parseLong(a[0])); java.util.HashSet<String> ja = new java.util.HashSet<String>(); final int n = a.length > 3 ? 0 : Integer.parseInt(a[2]);
        if (a[1].equals("placas")) { int x = Integer.parseInt(a[2]), z = Integer.parseInt(a[3]), R = Integer.parseInt(a[4]); for (int i = (x - R) >> 4; i <= (x + R) >> 4; i++) for (int k = (z - R) >> 4; k <= (z + R) >> 4; k++) { Chunk c = g.gerar(i, k); for (com.triolevelup.sementerra.util.Data d : c.beDados) { String b = com.triolevelup.sementerra.block.Blocks.ALL[c.id(d.i("x"), d.i("y"), d.i("z"))].key; if (!b.contains("tabuleta") && !b.contains("moldura") && !b.contains("suporte_arm")) continue; StringBuilder t = new StringBuilder(); for (int l = 0; l < 4; l++) if (!d.s("l" + l).isEmpty()) t.append(d.s("l" + l)).append(" / "); for (com.triolevelup.sementerra.util.Data q : d.list("i")) t.append(q.s("i")).append(' '); System.out.println(d.i("x") + " " + d.i("y") + " " + d.i("z") + " m" + (c.meta(d.i("x"), d.i("y"), d.i("z")) & 7) + " " + b + ": " + t); } } return; }
        if (a[1].equals("corte")) { int x0 = Integer.parseInt(a[2]), y0 = Integer.parseInt(a[3]), z0 = Integer.parseInt(a[4]), x1 = Integer.parseInt(a[5]), y1 = Integer.parseInt(a[6]), z1 = Integer.parseInt(a[7]); for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) { StringBuilder t = new StringBuilder(x + " " + z + ":"); Chunk c = g.gerar(x >> 4, z >> 4); for (int y = y0; y <= y1; y++) t.append(' ').append(com.triolevelup.sementerra.block.Blocks.ALL[c.id(x, y, z)].key); System.out.println(t); } return; }
        for (int r = 0; r < 12 && ja.size() < n; r++) for (int i = -r; i <= r && ja.size() < n; i++) for (int k = -r; k <= r && ja.size() < n; k++) { if (Math.max(Math.abs(i), Math.abs(k)) != r) continue; Estrutura e = g.est.achar(a[1], i * 900, k * 900); if (e == null || !ja.add(e.x + "," + e.z)) continue; System.out.println(e.x + " " + e.y + " " + e.z + "  " + e.nome + "  peças " + e.pecas.size()); }
    }
}
