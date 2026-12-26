package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.*;
import com.triolevelup.sementerra.gen.*;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.tex.*;
import com.triolevelup.sementerra.util.*;
import com.triolevelup.sementerra.world.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

/** Vista isométrica por software: Iso saida.png dim seed tipo|x z lado [corte] [giro]. corte = altura relativa acima da qual nada é desenhado. */
public final class Iso {
    static int[][] TX;
    /** Iso pasta dim seed x tipo:lado[:corte[:giro]]... (corte conta a partir da base da construção; tipo "x,z" = ponto qualquer) */
    public static void main(String[] a) throws Exception {
        Items.init(); TX = new int[Tiles.count()][]; final Gerador g = new Gerador(Dimension.get(Integer.parseInt(a[1])), Long.parseLong(a[2])); final int px = Integer.parseInt(a[3]); final String pasta = a[0]; java.util.concurrent.ExecutorService ex = java.util.concurrent.Executors.newFixedThreadPool(4);
        for (int i = 4; i < a.length; i++) { final String q = a[i]; ex.execute(() -> { try { um(g, pasta, px, q); } catch (Throwable t) { System.out.println(q + " FALHOU"); t.printStackTrace(System.out); } }); } ex.shutdown(); ex.awaitTermination(10, java.util.concurrent.TimeUnit.MINUTES);
    }
    static void um(Gerador g, String pasta, int px, String spec) throws Exception {
        String[] a = spec.split(":"); int cx, cy, cz, mn, mx; Estrutura es = null; if (a[0].contains(",")) { String[] q = a[0].split(","); cx = Integer.parseInt(q[0]); cz = Integer.parseInt(q[1]); cy = g.topoLivre(cx, cz); mn = cy - 14; mx = cy + 46; } else { es = g.est.achar(a[0], px, px / 3); if (es == null) { System.out.println(a[0] + ": não encontrado"); return; } cx = es.x; cy = es.y; cz = es.z; mn = 255; mx = 0; for (Estrutura.Peca p : es.pecas) { mn = Math.min(mn, p.y0); mx = Math.max(mx, p.y1); } }
        final int L = a.length > 1 && !a[1].isEmpty() ? Integer.parseInt(a[1]) : 40, R = L / 2; if (a.length > 2 && !a[2].isEmpty()) mx = mn + Integer.parseInt(a[2]); int giro = a.length > 3 ? Integer.parseInt(a[3]) : 0; Map<Long, Chunk> cs = new HashMap<Long, Chunk>(); long t = System.nanoTime(); final int[] vol = new int[L * L * 256]; Map<String, Integer> mobs = new TreeMap<String, Integer>(); int baus = 0;
        for (int z = 0; z < L; z++) for (int x = 0; x < L; x++) { int X = cx - R + x, Z = cz - R + z; long k = Mth.chunkKey(X >> 4, Z >> 4); Chunk c = cs.get(k); if (c == null) { cs.put(k, c = g.gerar(X >> 4, Z >> 4)); for (Data m : c.nascer) { Integer q = mobs.get(m.s("esp")); mobs.put(m.s("esp"), q == null ? 1 : q + 1); } baus += c.beDados.size(); } for (int y = 0; y < 256; y++) vol[(z * L + x) * 256 + y] = c.id(X, y, Z) | c.meta(X, y, Z) << 16; }
        System.out.println(a[0] + " " + cx + "," + cy + "," + cz + (es == null ? "" : " peças " + es.pecas.size() + " y " + mn + ".." + mx) + "  " + cs.size() + " chunks " + (System.nanoTime() - t) / 1000000 / cs.size() + " ms, dados " + baus + ", " + mobs);
        final int YM = Math.min(254, mx), BY = Math.max(0, mn), W = 900, H = 680; final BufferedImage o = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB); double an = Math.PI / 4 + giro * Math.PI / 2, inc = 0.62; final double dx = Math.cos(an) * Math.cos(inc), dy = -Math.sin(inc), dz = Math.sin(an) * Math.cos(inc), rx = -Math.sin(an), rz = Math.cos(an), upx = Math.cos(an) * Math.sin(inc), upy = Math.cos(inc), upz = Math.sin(an) * Math.sin(inc), esc = Math.min(W / (L * 1.42), H / (L * 0.86 + (YM - BY) * 0.82)), my = (YM + BY) / 2.0;
        BoxList cb = new BoxList(); for (int py = 0; py < H; py++) for (int qx = 0; qx < W; qx++) { double sx = (qx - W / 2.0) / esc, sy = (H / 2.0 - py) / esc; o.setRGB(qx, py, raio(vol, L, BY, YM, R + rx * sx + upx * sy - dx * 400, my + upy * sy - dy * 400, R + rz * sx + upz * sy - dz * 400, dx, dy, dz, cb)); }
        ImageIO.write(o, "png", new File(pasta, a[0].replace(',', '_') + ".png"));
    }
    static int[] tx(int t) { int[] p = TX[t]; if (p == null) synchronized (TX) { p = TX[t]; if (p == null) TX[t] = p = Tiles.paint(t).p.clone(); } return p; }
    static int raio(int[] vol, int L, int y0, int y1, double ox, double oy, double oz, double dx, double dy, double dz, BoxList cb) {
        double t0 = 0, t1 = 1e9; double[] o = {ox, oy, oz}, d = {dx, dy, dz}; double[] mn = {0, y0, 0}, mx = {L, y1 + 1, L}; int eixo = 0; for (int i = 0; i < 3; i++) { double a = (mn[i] - o[i]) / d[i], b = (mx[i] - o[i]) / d[i]; if (a > b) { double q = a; a = b; b = q; } if (a > t0) { t0 = a; eixo = i; } t1 = Math.min(t1, b); } if (t0 >= t1) return 0x9CC4E8;
        double t = t0 + 1e-6; int r = 0, g = 0, bl = 0; double al = 0; int X = (int) Math.floor(ox + dx * t), Y = (int) Math.floor(oy + dy * t), Z = (int) Math.floor(oz + dz * t); int[] c = {X, Y, Z}, st = {d[0] > 0 ? 1 : -1, d[1] > 0 ? 1 : -1, d[2] > 0 ? 1 : -1}; double[] tm = new double[3], dt = new double[3]; for (int i = 0; i < 3; i++) { dt[i] = Math.abs(1 / d[i]); tm[i] = ((d[i] > 0 ? c[i] + 1 : c[i]) - o[i]) / d[i]; }
        while (t < t1) {
            if (c[0] >= 0 && c[2] >= 0 && c[0] < L && c[2] < L && c[1] >= y0 && c[1] <= y1) { int v = vol[(c[2] * L + c[0]) * 256 + c[1]], id = v & 0xFFFF, me = v >>> 16; if (id != 0) { Block b = Blocks.ALL[id]; double prox = Math.min(tm[0], Math.min(tm[1], tm[2])); double[] h = b.liquido || b.cheio && b.shape == Shapes.CUBO ? new double[]{t, eixo, 0, 0, 0} : forma(b, me, o, d, c, t, prox, cb); if (h != null) { int face = h[1] == 1 ? 1 : h[1] == 0 ? (d[0] > 0 ? 4 : 5) : (d[2] > 0 ? 2 : 3); int tl = b.estagios != null ? b.estagios[Math.min(me & 7, b.estagios.length - 1)] : b.face(me, face); if (tl >= 0) { double hx = o[0] + d[0] * h[0] - c[0], hy = o[1] + d[1] * h[0] - c[1], hz = o[2] + d[2] * h[0] - c[2]; double u = h[1] == 1 ? hx : h[1] == 0 ? hz : hx, w = h[1] == 1 ? hz : 1 - hy; int p = tx(tl)[Math.max(0, Math.min(15, (int) (w * 16))) * 16 + Math.max(0, Math.min(15, (int) (u * 16)))]; double A = (p >>> 24) / 255.0; if (b.liquido) A = Math.max(A, 0.75); if (A > 0.02) { double s = (h[1] == 1 ? 1 : h[1] == 0 ? 0.8 : 0.62) * (b.lr + b.lg + b.lb > 10 ? 1.15 : 1); int R = p >> 16 & 255, G = p >> 8 & 255, B = p & 255; if (b.tinta == Block.T_GRAMA && (face == 1 || b.planta)) { R = R * 0x7C / 255; G = G * 0xBD / 255; B = B * 0x4A / 255; } else if (b.tinta == Block.T_FOLHA) { R = R * 0x5A / 255; G = G * 0x9E / 255; B = B * 0x30 / 255; } else if (b.tinta == Block.T_AGUA) { R = R * 0x38 / 255; G = G * 0x74 / 255; B = B * 0xE0 / 255; } double k = (1 - al) * A; r += R * s * k; g += G * s * k; bl += B * s * k; al += k; if (al > 0.97) break; } } } } }
            int i = tm[0] < tm[1] ? (tm[0] < tm[2] ? 0 : 2) : (tm[1] < tm[2] ? 1 : 2); t = tm[i]; tm[i] += dt[i]; c[i] += st[i]; eixo = i;
        }
        r += (1 - al) * 0x9C; g += (1 - al) * 0xC4; bl += (1 - al) * 0xE8; return Math.min(255, r) << 16 | Math.min(255, g) << 8 | Math.min(255, bl);
    }
    static final BlockView NADA = new BlockView() { public int id(int x, int y, int z) { return 0; } public int meta(int x, int y, int z) { return 0; } };
    static double[] forma(Block b, int me, double[] o, double[] d, int[] c, double t, double tf, BoxList cb) {
        if (b.shape == Shapes.CRUZ || b.shape == Shapes.PLANTIO) { double bt = 1e9; int e = 0; for (int s = -1; s <= 1; s += 2) { double k = (c[0] + 0.5 - o[0]) + s * (c[2] + 0.5 - o[2]), q = d[0] + s * d[2]; if (Math.abs(q) < 1e-6) continue; double h = k / q; if (h >= t && h <= tf && h < bt) bt = h; } return bt > 1e8 ? null : new double[]{bt, 2}; }
        cb.clear(); try { b.shape.caixas(NADA, b, 0, 0, 0, me, cb); } catch (RuntimeException e) { return new double[]{t, 1}; } double bt = 1e9; int be = 0; for (int i = 0; i < cb.n; i++) { double a = 0, z = 1e9; int ex = 0; for (int k = 0; k < 3; k++) { double p = (c[k] + cb.v[i * 6 + k] - o[k]) / d[k], q = (c[k] + cb.v[i * 6 + 3 + k] - o[k]) / d[k]; if (p > q) { double w = p; p = q; q = w; } if (p > a) { a = p; ex = k; } z = Math.min(z, q); } if (a < z && a < bt) { bt = a; be = ex; } } return bt > 1e8 ? null : new double[]{bt, be};
    }
}
