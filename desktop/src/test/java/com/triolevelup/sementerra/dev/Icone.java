package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Rng;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.*;
import java.util.*;
import javax.imageio.ImageIO;

/** Desenha o ícone do jogo com as próprias texturas: um cubo de terra com um broto de luz. Uso: Icone pastaDoProjeto */
public final class Icone {
    static final int T = 1024; static Graphics2D g; static double cx, cy, u;
    static Color cor(int c, double l) { return new Color(lim((c >> 16 & 255) * l), lim((c >> 8 & 255) * l), lim((c & 255) * l)); } static int lim(double v) { return v < 0 ? 0 : v > 255 ? 255 : (int) v; }
    static void quad(Color c, double... p) { Path2D q = new Path2D.Double(); q.moveTo(p[0], p[1]); for (int i = 2; i < p.length; i += 2) q.lineTo(p[i], p[i + 1]); q.closePath(); g.setColor(c); g.fill(q); g.setStroke(new BasicStroke(1.2f)); g.draw(q); }
    /** Um voxel de 1/16 de bloco, com cores próprias em cima, à esquerda e à direita. */
    static void voxel(double x, double y, double z, int cima, int esq, int dir, double luz) {
        double X = cx + (x - z) * u * 0.866, Y = cy + (x + z) * u * 0.5 - y * u, a = u * 0.866, b = u * 0.5;
        if (esq != -1) quad(cor(esq, 0.80 * luz), X - a, Y + b, X, Y + 2 * b, X, Y + 2 * b + u, X - a, Y + b + u); if (dir != -1) quad(cor(dir, 0.58 * luz), X, Y + 2 * b, X + a, Y + b, X + a, Y + b + u, X, Y + 2 * b + u); if (cima != -1) quad(cor(cima, 1.06 * luz), X, Y, X + a, Y + b, X, Y + 2 * b, X - a, Y + b);
    }
    static int[] tile(String... k) { for (String s : k) if (Tiles.has(s)) return Tiles.paint(Tiles.get(s)).p.clone(); throw new Error("sem tile " + Arrays.toString(k)); }
    static int[] tinge(int[] p) { int[] o = p.clone(); for (int i = 0; i < 256; i++) o[i] = p[i] & 0xFF000000 | lim((p[i] >> 16 & 255) * 0.50) << 16 | lim((p[i] >> 8 & 255) * 0.86) << 8 | lim((p[i] & 255) * 0.30); return o; }
    static void cubo(double tam, double ox, double oy) {
        u = tam / 32; cx = ox; cy = oy; int[] topo = tinge(tile("grama_topo")), lado = tile("terra"), franja = tinge(tile("grama_franja")); for (int i = 0; i < 256; i++) if (franja[i] >>> 24 > 127) lado[i] = franja[i]; for (int i = 0; i < 16; i++) lado[i] = topo[i]; Rng r = new Rng(77, 5); int[][] alto = new int[16][16]; for (int[] l : alto) for (int i = 0; i < 16; i++) l[i] = r.nextInt(100) < 16 ? 1 : 0;
        for (int y = 0; y < 16; y++) for (int s = 0; s < 31; s++) for (int x = 0; x < 16; x++) { int z = s - x; if (z < 0 || z > 15) continue; boolean e = z == 15, d = x == 15, c = y == 15; if (!e && !d && !c) continue; voxel(x, y, z, c ? topo[z * 16 + x] : -1, e ? lado[(15 - y) * 16 + x] : -1, d ? lado[(15 - y) * 16 + 15 - z] : -1, 1); }
        for (int s = 0; s < 31; s++) for (int x = 0; x < 16; x++) { int z = s - x; if (z < 0 || z > 15 || alto[x][z] == 0 || Math.abs(x - 7.5) < 2 && Math.abs(z - 7.5) < 2) continue; int c = topo[z * 16 + x]; voxel(x, 16, z, c, c, c, 1.1); }
        // caule e duas folhas abertas para os lados da tela
        TreeMap<Double, Runnable> f = new TreeMap<Double, Runnable>(); for (int y = 0; y < 8; y++) for (int i = 0; i < 4; i++) por(f, 7 + (i & 1), 16 + y, 7 + (i >> 1), y > 5 ? 0x9BE34A : 0x5FB52E, 1.05);
        for (int l = -1; l <= 1; l += 2) for (int k = 0; k <= 8; k++) { double larg = k == 0 ? 0.6 : k < 3 ? 1.6 : k < 6 ? 2.6 : k < 8 ? 1.6 : 0.6; int h = 23 + (int) Math.round(Math.sin(k / 8.0 * 2.5) * 4.4); for (int w = -3; w <= 3; w++) { if (Math.abs(w) > larg) continue; double x = 7.5 + l * k * 0.82 + w * 0.72, z = 7.5 - l * k * 0.82 + w * 0.72; por(f, x, h, z, w == 0 ? 0xD9FF7A : (k + w & 1) == 0 ? 0x86DC3C : 0x6CC634, 1.04 + k * 0.012); } }
        for (Runnable q : f.values()) q.run();
    }
    static int nn; static void por(TreeMap<Double, Runnable> f, final double x, final double y, final double z, final int c, final double l) { f.put(x + z + y * 1.02 + nn++ * 1e-7, new Runnable() { @Override public void run() { voxel(x, y, z, c, c, c, l); } }); }
    static void brilho(double x, double y, double r, int c, int a) { g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new float[]{0, 0.35f, 1}, new Color[]{new Color(c >> 16 & 255, c >> 8 & 255, c & 255, a), new Color(c >> 16 & 255, c >> 8 & 255, c & 255, a * 45 / 100), new Color(c >> 16 & 255, c >> 8 & 255, c & 255, 0)})); g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r)); }
    static void ceu(boolean estrelas) {
        g.setPaint(new LinearGradientPaint(0, 0, 0, T, new float[]{0, 0.55f, 1}, new Color[]{new Color(0x10243F), new Color(0x1F6E8C), new Color(0x62C7B4)})); g.fillRect(0, 0, T, T); Rng r = new Rng(9, 3); if (estrelas) for (int i = 0; i < 46; i++) { int s = 6 + r.nextInt(3) * 5; g.setColor(new Color(255, 255, 255, 40 + r.nextInt(130))); g.fillRect(r.nextInt(T), r.nextInt(T * 55 / 100), s, s); }
        g.setColor(new Color(255, 255, 255, 36)); int q = 46; int[][] nu = {{0, 13, 6}, {1, 14, 5}, {16, 11, 6}, {17, 12, 6}, {18, 10, 3}, {0, 18, 9}, {13, 17, 9}}; for (int[] n : nu) g.fillRect(n[0] * q, n[1] * q, n[2] * q, q);
    }
    static BufferedImage nova() { BufferedImage b = new BufferedImage(T, T, BufferedImage.TYPE_INT_ARGB); g = b.createGraphics(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE); return b; }
    static void figura(double tam) {
        double v = tam / 32, y = T / 2.0 + 1.5 * v; brilho(T / 2.0, y - 15 * v, 22 * v, 0xF6FF9A, 240); cubo(tam, T / 2.0, y); Rng r = new Rng(4, 8);
        for (int i = 0; i < 12; i++) { double a = r.nextFloat() * 6.283, d = v * (9 + r.nextFloat() * 7), px = T / 2.0 + Math.cos(a) * d * 1.15, py = y - 15 * v + Math.sin(a) * d * 0.8; int s = (int) (v * (0.6 + 0.5 * r.nextFloat())); if (py > y - 8 * v) continue; g.setColor(new Color(0xF4, 0xFF, 0xA0, 220)); g.fillRect((int) px, (int) py, s, s); }
    }
    static BufferedImage menor(BufferedImage b, int n) { BufferedImage o = new BufferedImage(n, n, BufferedImage.TYPE_INT_ARGB); int W = b.getWidth(); for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) { double A = 0, R = 0, G = 0, B = 0, k = 0; int x0 = x * W / n, x1 = Math.max(x0 + 1, (x + 1) * W / n), y0 = y * W / n, y1 = Math.max(y0 + 1, (y + 1) * W / n); for (int j = y0; j < y1; j++) for (int i = x0; i < x1; i++) { int c = b.getRGB(i, j), a = c >>> 24; A += a; R += (c >> 16 & 255) * a; G += (c >> 8 & 255) * a; B += (c & 255) * a; k++; } o.setRGB(x, y, A < 1 ? 0 : (int) (A / k + 0.5) << 24 | (int) (R / A + 0.5) << 16 | (int) (G / A + 0.5) << 8 | (int) (B / A + 0.5)); } return o; }
    static void salva(BufferedImage b, String f) throws IOException { File q = new File(f); q.getParentFile().mkdirs(); ImageIO.write(b, "png", q); }
    public static void main(String[] a) throws Exception {
        Items.init(); String p = a[0]; BufferedImage b = nova(); g.setClip(new RoundRectangle2D.Double(24, 24, T - 48, T - 48, 230, 230)); ceu(true); figura(690); g.setClip(null); g.setColor(new Color(255, 255, 255, 70)); g.setStroke(new BasicStroke(14)); g.draw(new RoundRectangle2D.Double(31, 31, T - 62, T - 62, 218, 218));
        for (int n : new int[]{16, 32, 64, 128, 256}) salva(menor(b, n), p + "/desktop/src/main/resources/icone/icone" + n + ".png"); salva(menor(b, 512), p + "/android/res/drawable-nodpi/icone.png"); salva(menor(b, 512), p + "/docs/imagens/icone.png");
        b = nova(); ceu(true); BufferedImage f = new BufferedImage(T, T, BufferedImage.TYPE_INT_RGB); f.createGraphics().drawImage(b, 0, 0, null); salva(menor(f, 432), p + "/android/res/drawable-nodpi/icone_fundo.png"); b = nova(); figura(440); salva(menor(b, 432), p + "/android/res/drawable-nodpi/icone_frente.png");
        ByteArrayOutputStream dados = new ByteArrayOutputStream(); int[] ns = {16, 24, 32, 48, 64, 128, 256}; ByteBuffer h = ByteBuffer.allocate(6 + 16 * ns.length).order(ByteOrder.LITTLE_ENDIAN); h.putShort((short) 0).putShort((short) 1).putShort((short) ns.length); b = ImageIO.read(new File(p + "/android/res/drawable-nodpi/icone.png")); int de = h.capacity();
        for (int n : ns) { ByteArrayOutputStream o = new ByteArrayOutputStream(); if (n == 256) ImageIO.write(menor(b, n), "png", o); else o.write(bmp(menor(b, n))); byte[] q = o.toByteArray(); h.put((byte) n).put((byte) n).put((byte) 0).put((byte) 0).putShort((short) 1).putShort((short) 32).putInt(q.length).putInt(de); de += q.length; dados.write(q); }
        FileOutputStream o = new FileOutputStream(p + "/desktop/src/main/resources/icone/sementerra.ico"); o.write(h.array()); dados.writeTo(o); o.close(); System.out.println("icones prontos");
    }
    /** Imagem no formato antigo do Windows (de baixo para cima, com máscara), que todo programa entende. */
    static byte[] bmp(BufferedImage b) { int n = b.getWidth(), m = (n + 31) / 32 * 4; ByteBuffer q = ByteBuffer.allocate(40 + n * n * 4 + m * n).order(ByteOrder.LITTLE_ENDIAN); q.putInt(40).putInt(n).putInt(n * 2).putShort((short) 1).putShort((short) 32).putInt(0).putInt(n * n * 4 + m * n).putInt(0).putInt(0).putInt(0).putInt(0); for (int y = n - 1; y >= 0; y--) for (int x = 0; x < n; x++) q.putInt(b.getRGB(x, y)); return q.array(); }
}
