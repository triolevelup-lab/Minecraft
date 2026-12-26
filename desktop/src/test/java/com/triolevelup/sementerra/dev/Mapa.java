package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.*;
import com.triolevelup.sementerra.gen.*;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.tex.*;
import com.triolevelup.sementerra.util.*;
import com.triolevelup.sementerra.world.*;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

/** Mapas de conferência: Mapa bioma|topo|corte saida.png dim seed x z lado passo. */
public final class Mapa {
    static final int[] COR = new int[4096];
    static int cor(Block b) { if (COR[b.id] == 0) { if (b.tex == null) return 0xFFFFFF; Canvas c = Tiles.paint(b.tex[1] >= 0 ? b.tex[1] : 0); long r = 0, g = 0, bl = 0; int n = 0; for (int p : c.p) if ((p >>> 24) > 100) { r += p >> 16 & 255; g += p >> 8 & 255; bl += p & 255; n++; } if (n == 0) n = 1; COR[b.id] = 1 << 24 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (bl / n); } return COR[b.id] & 0xFFFFFF; }
    public static void main(String[] a) throws Exception {
        Items.init(); String modo = a[0]; Dimension d = Dimension.get(Integer.parseInt(a[2])); Gerador g = new Gerador(d, Long.parseLong(a[3])); int cx, cz; if (a[4].matches("-?[0-9]+")) { cx = Integer.parseInt(a[4]); cz = Integer.parseInt(a[5]); } else { int[] q = g.est.localizar(a[4], Integer.parseInt(a[5]), 0); cx = q[0]; cz = q[1]; System.out.println(a[4] + " em " + cx + "," + cz + " y " + q[2] + " " + g.est.em(cx, q[2] + 1, cz)); } int L = Integer.parseInt(a[6]), P = Integer.parseInt(a[7]);
        BufferedImage o = new BufferedImage(L, modo.equals("corte") ? 256 : L, BufferedImage.TYPE_INT_RGB); long t = System.nanoTime();
        if (modo.equals("bioma")) {
            Map<Integer, Integer> cont = new TreeMap<Integer, Integer>(); int seco = 0; for (int z = 0; z < L; z++) for (int x = 0; x < L; x++) { int X = cx + (x - L / 2) * P, Z = cz + (z - L / 2) * P, b = g.biomaEm(X, Z), h = g.altura(X, Z), h2 = g.altura(X + P, Z + P); Integer q = cont.get(b); cont.put(b, q == null ? 1 : q + 1); Biome bi = g.biomaDe(b); int c = b < 9 && b != 4 && b != 6 ? bi.agua : new Random(b * 77L).nextInt(0x1000000) & 0x7F7F7F | bi.grama & 0x808080; c = mapaCor(bi); if (h >= 72) seco++; float s = 1 + Mth.clamp((h - h2) / (float) P * 0.35f, -0.4f, 0.4f); if (h < 72) s *= 0.55f + (h - 20) / 110f; o.setRGB(x, z, Mth.shade(c, s)); }
            for (Map.Entry<Integer, Integer> e : cont.entrySet()) System.out.print(g.biomaDe(e.getKey()).key + " " + Math.round(e.getValue() * 1000f / L / L) / 10f + "%  "); System.out.println("\nterra: " + seco * 100 / L / L + "%");
        } else if (modo.equals("topo")) {
            Map<Long, Chunk> cs = new HashMap<Long, Chunk>(); int n = 0; for (int z = 0; z < L; z++) for (int x = 0; x < L; x++) { int X = cx - L / 2 + x, Z = cz - L / 2 + z; long k = Mth.chunkKey(X >> 4, Z >> 4); Chunk c = cs.get(k); if (c == null) { cs.put(k, c = g.gerar(X >> 4, Z >> 4)); n++; } int y = 255; if (g.dim.id == 1) { y = 90; while (y > 0 && c.id(X, y, Z) != 0) y--; } while (y > 0 && c.id(X, y, Z) == 0) y--; Block b = Blocks.ALL[c.id(X, y, Z)]; int q = cor(b); Biome bi = g.biomaDe(c.bioma[(Z & 15) << 4 | X & 15] & 255); if (b.tinta == Block.T_GRAMA || b == Blocks.GRAMA) q = bi.grama; else if (b.tinta == Block.T_FOLHA) q = Mth.shade(bi.folha, 0.8f); else if (b.tinta == Block.T_AGUA) { int p = y; while (p > 0 && c.id(X, p, Z) == b.id) p--; q = Mth.shade(bi.agua, Mth.clamp(1.1f - (y - p) * 0.03f, 0.4f, 1.1f)); } int y2 = 255; Chunk c2 = c; if ((X & 15) > 0) { while (y2 > 0 && c2.id(X - 1, y2, Z) == 0) y2--; } else y2 = y; float s = y == 0 ? 0 : 0.62f + Mth.clamp((y - 40) / 170f, 0, 0.6f) + Mth.clamp((y - y2) * 0.09f, -0.25f, 0.25f); o.setRGB(x, z, Mth.shade(q, s)); }
            System.out.println(n + " chunks, " + (System.nanoTime() - t) / 1000000 / Math.max(1, n) + " ms cada");
        } else { Map<Integer, Chunk> cs = new HashMap<Integer, Chunk>(); for (int x = 0; x < L; x++) { int X = cx - L / 2 + x; Chunk c = cs.get(X >> 4); if (c == null) cs.put(X >> 4, c = g.gerar(X >> 4, cz >> 4)); for (int y = 0; y < 256; y++) { int id = c.id(X, y, cz); o.setRGB(x, 255 - y, id == 0 ? 0x90B8E8 : Blocks.ALL[id].tinta == Block.T_AGUA ? 0x3060D0 : Blocks.ALL[id].tinta == Block.T_GRAMA ? 0x60A030 : Blocks.ALL[id].tinta == Block.T_FOLHA ? 0x307020 : cor(Blocks.ALL[id])); } } }
        ImageIO.write(o, "png", new File(a[1])); System.out.println((System.nanoTime() - t) / 1000000 + " ms");
    }
    static int mapaCor(Biome b) { String k = b.key; int[] m = {0}; if (k.contains("oceano") || k.equals("recife") || k.startsWith("rio")) return b.agua; if (k.contains("nevad") || k.equals("tundra")) return 0xE8F0F8; if (k.startsWith("praia")) return 0xF0E0A0; if (k.equals("deserto")) return 0xF8D870; if (k.equals("mesa")) return 0xD86830; if (k.equals("vulcanico")) return 0x403038; if (k.equals("montanhas")) return 0x909090; if (k.equals("cerejeiras")) return 0xF8A0D0; if (k.equals("ipes")) return 0xE8C020; if (k.equals("campos_lavanda")) return 0xA080E0; if (k.equals("floresta_escura")) return 0x204010; if (k.equals("selva")) return 0x18A010; if (k.equals("bambuzal")) return 0x80E060; if (k.equals("caatinga")) return 0xC89858; if (k.equals("savana")) return 0xB8B048; if (k.equals("cerrado")) return 0x98A030; if (k.equals("pantano")) return 0x506038; if (k.equals("pantanal")) return 0x60B0A0; if (k.equals("mangue")) return 0x407858; if (k.equals("taiga")) return 0x306850; if (k.equals("araucarias")) return 0x508068; if (k.equals("ilha_cogumelos")) return 0xE040E0; if (k.equals("costa_rochosa")) return 0x787878; if (k.equals("floresta")) return 0x388028; if (k.equals("betulas")) return 0x70A850; if (k.equals("campina")) return 0xA0E080; return b.dim == 0 ? b.grama : Mth.hsv(b.id * 0.23f % 1, 0.6f, 0.9f); }
}
