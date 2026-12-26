package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.gen.*;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.util.*;
import com.triolevelup.sementerra.world.*;
import java.util.*;

/** Confere o horizonte distante contra o mundo de verdade: Distancia dim seed amostras. Mostra, por bioma, o erro de altura e de cor. */
public final class Distancia {
    static int topo(Longe.Folha f, int i) { return Math.max(f.topo[i], f.copa[i]); }
    static int cor(Longe.Folha f, int i) { return f.copa[i] > f.topo[i] ? f.copaCor[i] : f.cor[i]; }
    static final class Soma { int n, ca, cb; double dh, adh; double[] a = new double[3], b = new double[3], la = new double[3], lb = new double[3]; }
    public static void main(String[] v) throws Exception {
        Atlas.pintar(); Dimension d = Dimension.get(Integer.parseInt(v[0])); long seed = Long.parseLong(v[1]); int quantos = Integer.parseInt(v[2]); Gerador g = new Gerador(d, seed); Longe calc = new Longe(d, seed), real = new Longe(d, seed); Rng r = new Rng(seed, 5); Map<String, Soma> m = new TreeMap<String, Soma>(); long tg = 0, tf = 0, ts = 0; int nf = 0;
        Map<Integer, Integer> vistos = new HashMap<Integer, Integer>(); int feitos = 0; for (int k = 0; k < quantos * 60 && feitos < quantos; k++) {
            int cx = r.range(-900, 900), cz = r.range(-900, 900), bi = g.biomaEm(cx * 16 + 8, cz * 16 + 8); if (g.biomaEm(cx * 16, cz * 16) != bi || g.biomaEm(cx * 16 + 15, cz * 16 + 15) != bi || g.biomaEm(cx * 16, cz * 16 + 15) != bi || g.biomaEm(cx * 16 + 15, cz * 16) != bi) continue; Integer q = vistos.get(bi); if (q != null && q >= 14) continue; vistos.put(bi, q == null ? 1 : q + 1); feitos++;
            long t = System.nanoTime(); Chunk c = g.gerar(cx, cz); tg += System.nanoTime() - t; t = System.nanoTime(); real.guardar(c); ts += System.nanoTime() - t; int tx = Math.floorDiv(cx, 8), tz = Math.floorDiv(cz, 8); t = System.nanoTime(); Longe.Folha a = calc.folha(0, tx, tz); tf += System.nanoTime() - t; nf++; Longe.Folha b = real.folha(0, tx, tz); Soma s = m.get(g.biomaDe(bi).key); if (s == null) m.put(g.biomaDe(bi).key, s = new Soma());
            int ox = (cx - tx * 8) * 4, oz = (cz - tz * 8) * 4; for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++) { int x = (oz + j + 1) * Longe.M + ox + i + 1; s.n++; double t1 = topo(a, x) / 8.0, t2 = topo(b, x) / 8.0; s.dh += t1 - t2; s.adh += Math.abs(t1 - t2); if (a.copa[x] != Longe.NADA) s.ca++; if (b.copa[x] != Longe.NADA) s.cb++; for (int e = 0; e < 3; e++) { int sh = 16 - e * 8; s.a[e] += cor(a, x) >> sh & 255; s.b[e] += cor(b, x) >> sh & 255; } }
        }
        System.out.printf("%-18s %4s %6s %6s  %-12s %-12s %4s %7s %7s%n", "bioma", "n", "alt", "|alt|", "cor longe", "cor real", "dif", "copas", "reais"); double pior = 0; for (Map.Entry<String, Soma> e : m.entrySet()) { Soma s = e.getValue(); double q = 0; for (int i = 0; i < 3; i++) q += Math.abs(s.a[i] - s.b[i]) / s.n; pior = Math.max(pior, q); System.out.printf("%-18s %4d %6.1f %6.1f  %-12s %-12s %4.0f %6d%% %6d%%%n", e.getKey(), s.n / 16, s.dh / s.n, s.adh / s.n, c(s.a, s.n), c(s.b, s.n), q, s.ca * 100 / s.n, s.cb * 100 / s.n); }
        System.out.printf("chunk de verdade %.2f ms, ladrilho 128x128 %.2f ms, resumo %.3f ms%n", tg / 1e6 / nf, tf / 1e6 / nf, ts / 1e6 / nf);
    }
    static String c(double[] a, int n) { return Math.round(a[0] / n) + "," + Math.round(a[1] / n) + "," + Math.round(a[2] / n); }
}
