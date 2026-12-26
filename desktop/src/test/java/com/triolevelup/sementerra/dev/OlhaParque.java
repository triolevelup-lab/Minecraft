package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.entity.Carrinho;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.gen.Parques;
import com.triolevelup.sementerra.server.Canteiro;
import java.io.File;
import java.util.TreeMap;

/** Olha de perto partes do Parque: OlhaParque pasta moinho|trem|fosso|noite|refaz|bichos|tubos. */
public final class OlhaParque extends Object {
    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); File raiz = new File(a[0]); raiz.mkdirs(); for (File f : raiz.listFiles()) if (f.isDirectory()) com.triolevelup.sementerra.server.Save.apagar(f);
        TesteParque.abre(com.triolevelup.sementerra.server.GameServer.parque(raiz)); TesteParque.vai(Parques.CX + 0.5, Parques.Y + 30, Parques.CZ + 0.5); TesteParque.s.manual = true; TesteParque.corre(120); String q = a[1];
        if (q.contains("moinho")) { TesteParque.corre(200); TesteParque.la(() -> { Canteiro c = TesteParque.ala(3); int[][] p = {{-11, 14, -9}, {-11, 14, -10}, {-11, 14, -11}, {-11, 13, -11}, {-11, 1, -11}, {-11, 0, -11}, {-11, 0, -10}, {-11, 0, -9}, {-11, 1, -9}}; for (int[] k : p) System.out.println(k[0] + "," + k[1] + "," + k[2] + " " + c.bl(k[0], k[1], k[2]).key + ":" + TesteParque.me(c, k[0], k[1], k[2]) + " " + (c.be(k[0], k[1], k[2]) == null ? "sem be" : c.be(k[0], k[1], k[2]).info())); }); }
        if (q.contains("trem")) TesteParque.la(() -> { for (int h = 5; h <= 9; h++) for (int v = 46; v <= 50; v++) { int n = 0; StringBuilder b = new StringBuilder(); for (int u = -18; u <= 18; u++) { String t = TesteParque.w.bloco(Parques.CX + u, Parques.Y + 1 + h, Parques.CZ + v).key; b.append(t.startsWith("trilho") ? t.length() > 7 ? "E" : "t" : t.equals("ar") ? "." : "#"); } System.out.println(h + " " + v + " " + b); } int X = Parques.CX, Y = Parques.Y + 1 + Parques.EST_H, Z = Parques.CZ + Parques.EST_V; for (int h = -2; h <= 1; h++) { for (int k = -3; k <= 3; k++) System.out.print(TesteParque.w.bloco(X + k, Y + h, Z).key + " "); System.out.println(); } for (Entity e : TesteParque.w.entidades) if (e instanceof Carrinho) System.out.println("carrinho " + e.x + " " + e.y + " " + e.z); });
        if (q.contains("fosso") || q.contains("noite")) { if (q.contains("noite")) { TesteParque.c.falar("/hora 15000"); } TesteParque.corre(700); TesteParque.la(() -> { Canteiro c = TesteParque.ala(11); for (Entity e : TesteParque.w.entidades) if (e instanceof Mob && ((Mob) e).esp.indole == 2) System.out.printf("%s em %.1f %.1f %.1f  (do parque %.0f, na ala %.1f %.1f %.1f)%n", ((Mob) e).esp.key, e.x, e.y, e.z, Math.hypot(e.x - Parques.CX, e.z - Parques.CZ), e.x - c.x, e.y - c.y, e.z - c.z); }); }
        if (q.contains("tubos")) { TesteParque.corre(500); TesteParque.la(() -> { Canteiro c = TesteParque.ala(8); for (int h = 0; h <= 3; h++) for (int d = -9; d <= 0; d++) for (int k = -13; k <= 13; k++) if (c.be(k, h, d) != null) { String i = c.be(k, h, d).info(); System.out.print(k + "," + h + "," + d + " " + c.bl(k, h, d).key + ":" + TesteParque.me(c, k, h, d) + " " + TesteParque.conta(c.be(k, h, d), null) + (i == null ? "" : " " + i) + " | "); } System.out.println(); }); }
        if (q.contains("musica")) for (int i = 0; i < 9; i++) { TesteParque.corre(60 + i * 7); TesteParque.musica(); }
        if (q.contains("bichos")) { final TreeMap<String, Integer> m = new TreeMap<String, Integer>(); TesteParque.la(() -> { for (Entity e : TesteParque.w.entidades) if (e instanceof Mob) m.merge(((Mob) e).esp.key, 1, Integer::sum); System.out.println(m); }); }
        if (q.contains("refaz")) {
            final int[][][][] antes = new int[Parques.ALAS][][][]; TesteParque.la(() -> { for (int i = 0; i < Parques.ALAS; i++) antes[i] = foto(i); }); TesteParque.c.falar("/parque refazer"); TesteParque.corre(260);
            TesteParque.la(() -> { for (int i = 0; i < Parques.ALAS; i++) { int[][][] n = foto(i); StringBuilder b = new StringBuilder(); int k = 0; for (int x = 0; x < 29; x++) for (int y = 0; y < 12; y++) for (int z = 0; z < 19; z++) if (n[x][y][z] != antes[i][x][y][z]) { if (k++ < 9) b.append(x - 14).append(',').append(y - 1).append(',').append(z - 12).append(' ').append(com.triolevelup.sementerra.block.Blocks.ALL[antes[i][x][y][z]].key).append('>').append(com.triolevelup.sementerra.block.Blocks.ALL[n[x][y][z]].key).append("  "); } System.out.println(Parques.nome(i) + ": " + k + "  " + b); } });
        }
        TesteParque.s.manual = false; TesteParque.s.parar(); System.exit(0);
    }
    static int[][][] foto(int i) { Canteiro q = TesteParque.ala(i); int[][][] r = new int[29][12][19]; for (int x = 0; x < 29; x++) for (int y = 0; y < 12; y++) for (int z = 0; z < 19; z++) r[x][y][z] = TesteParque.w.id(q.x + x - 14, q.y + y - 1, q.z + z - 12); return r; }
}
