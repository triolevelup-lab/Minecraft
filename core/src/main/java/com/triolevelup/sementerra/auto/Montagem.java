package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.gen.Giro;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

/** Um punhado de blocos tirados do mundo para se mover juntos: pás de moinho, rolamentos e veículos. Posições relativas à origem. */
public final class Montagem implements BlockView {
    /** Bloco com peças que se movem mesmo quando está preso a uma montagem. */
    public interface Movel { void girar(Desenho d, int meta, float rpm, Maq.MaqBE e); }
    /** Peça que gira solta (roda, hélice): num veículo recebe o ângulo já acumulado, em graus, no lugar da rotação. */
    public interface Solto extends Movel {}
    public static final int MAX = 700;
    public static final class Peca { public int x, y, z, meta; public Block b; public Data be; /** Uso livre da lógica (rotação da roda, trabalho da broca). */ public float g; /** Quanto está virada para o lado (roda da frente). */ public float vira; public BlockEntity viva; }
    public final ArrayList<Peca> l = new ArrayList<Peca>(); private final HashMap<Integer, Peca> onde = new HashMap<Integer, Peca>();
    public int x0, y0, z0, x1, y1, z1; public float massa;
    /** Malha pronta (só no cliente) e peças que giram. */
    public Object malha; public ArrayList<Peca> moveis;

    private static int ch(int x, int y, int z) { return (x + 512) << 20 | (y + 512) << 10 | z + 512; }
    public Peca em(int x, int y, int z) { return onde.get(ch(x, y, z)); }
    @Override public int id(int x, int y, int z) { Peca p = em(x, y, z); return p == null ? 0 : p.b.id; }
    @Override public int meta(int x, int y, int z) { Peca p = em(x, y, z); return p == null ? 0 : p.meta; }
    public void add(int x, int y, int z, Block b, int m, Data d) {
        Peca p = new Peca(); p.x = x; p.y = y; p.z = z; p.b = b; p.meta = m; p.be = d; if (l.isEmpty()) { x0 = x1 = x; y0 = y1 = y; z0 = z1 = z; } else { x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y); z0 = Math.min(z0, z); z1 = Math.max(z1, z); } l.add(p); onde.put(ch(x, y, z), p); massa += peso(b);
    }
    public void tirar(Peca p) { if (l.remove(p)) { onde.remove(ch(p.x, p.y, p.z)); massa -= peso(p.b); malha = null; moveis = null; } }
    /** Peso aproximado de um bloco (1 = madeira). */
    public static float peso(Block b) { float v = Veiculos.massa(b); if (v >= 0) return v; if (b.key.startsWith("balao")) return 0.1f; if (b.key.startsWith("la_") || b.key.contains("folha") || b.key.startsWith("pano_") || !b.solido) return 0.25f; return b.som == com.triolevelup.sementerra.block.Mat.METAL ? 1.8f : b.som == com.triolevelup.sementerra.block.Mat.PEDRA ? 2f : b.som == com.triolevelup.sementerra.block.Mat.VIDRO ? 0.8f : 1f; }

    /** Pode ser levado numa montagem? */
    public static boolean serve(World w, int x, int y, int z) { Block b = w.bloco(x, y, z); return !b.ar() && !b.liquido && !b.submerso && !b.substituivel && b.dureza >= 0 && b.dureza < 60 && !b.key.endsWith("_portal"); }
    /** Bloco natural: a cola não se espalha por ele. */
    public static boolean natural(Block b) { return b.varia != 0 || b.planta || b.gravidade || b.key.endsWith("_tronco") || b.key.endsWith("_folhas") || b.key.startsWith("minerio"); }

    /** Cópia dos blocos sem tirá-los do mundo. */
    public static Montagem espiar(World w, Collection<Long> c, int ox, int oy, int oz) { Montagem m = new Montagem(); for (long k : c) { int x = Mth.keyX(k), y = Mth.keyY(k), z = Mth.keyZ(k); Block b = w.bloco(x, y, z); if (!b.ar()) m.add(x - ox, y - oy, z - oz, b, w.meta(x, y, z), null); } return m; }
    /** Recolhe blocos do mundo (chaves Mth.key), com origem em ox,oy,oz. */
    public static Montagem recolher(World w, Collection<Long> c, int ox, int oy, int oz) {
        Montagem m = new Montagem(); List<int[]> v = new ArrayList<int[]>(); for (long k : c) { int x = Mth.keyX(k), y = Mth.keyY(k), z = Mth.keyZ(k); Block b = w.bloco(x, y, z); if (b.ar()) continue; BlockEntity e = w.be(x, y, z); Data d = null; if (e != null) { d = new Data(); e.salvar(d); if (d.m.isEmpty()) d = null; } m.add(x - ox, y - oy, z - oz, b, w.meta(x, y, z), d); v.add(new int[]{x, y, z}); }
        for (int passe = 0; passe < 2; passe++) for (int[] q : v) if (w.bloco(q[0], q[1], q[2]).cheio == (passe == 1)) w.por(q[0], q[1], q[2], 0, 0, false); for (int[] q : v) w.avisarVizinhos(q[0], q[1], q[2]); return m;
    }
    /** Devolve os blocos ao mundo, girados k quartos de volta (visto de cima, sentido horário). Onde não couber, solta o item. */
    public void devolver(World w, int ox, int oy, int oz, int k) {
        List<int[]> v = new ArrayList<int[]>(); for (int passe = 0; passe < 2; passe++) for (Peca p : l) {
            if (p.b.cheio != (passe == 0)) continue; int[] r = girar(p.x, p.z, k); int x = ox + r[0], y = oy + p.y, z = oz + r[1]; Block a = w.bloco(x, y, z); if (y < 1 || y > 254 || !a.ar() && !a.substituivel && !a.liquido) { if (p.b.item != null) w.soltar(new com.triolevelup.sementerra.item.ItemStack(p.b.item, 1), x + 0.5, y + 0.5, z + 0.5); conteudo(w, p, x, y, z); continue; }
            w.por(x, y, z, p.b.id, Giro.meta(p.b, p.meta, k), false); BlockEntity e = w.be(x, y, z); if (e != null && p.be != null) { e.carregar(p.be); e.iniciar(); e.sincronizar(); } v.add(new int[]{x, y, z});
        }
        for (int[] q : v) { w.avisar(q[0], q[1], q[2]); w.avisarVizinhos(q[0], q[1], q[2]); }
    }
    /** Solta o que havia dentro de um bloco que não coube de volta. */
    private static void conteudo(World w, Peca p, int x, int y, int z) { if (p.be == null) return; BlockEntity e = p.b.novaEntidade(); if (e == null) return; e.w = w; e.x = x; e.y = y; e.z = z; e.bloco = p.b; e.carregar(p.be); e.derramar(); }
    /** Gira (x,z) k quartos de volta no sentido horário visto de cima. */
    public static int[] girar(int x, int z, int k) { switch (k & 3) { case 1: return new int[]{-z, x}; case 2: return new int[]{-x, -z}; case 3: return new int[]{z, -x}; default: return new int[]{x, z}; } }

    /** rede: sem os dados internos dos blocos. */
    public Data salvar(boolean rede) {
        Data d = new Data(); StringBuilder nomes = new StringBuilder(); HashMap<Block, Integer> pal = new HashMap<Block, Integer>(); byte[] b = new byte[l.size() * 9]; List<Data> bes = new ArrayList<Data>(); int i = 0;
        for (Peca p : l) { Integer k = pal.get(p.b); if (k == null) { k = pal.size(); pal.put(p.b, k); if (k > 0) nomes.append(' '); nomes.append(p.b.key); } b[i++] = (byte) (p.x >> 8); b[i++] = (byte) p.x; b[i++] = (byte) (p.y >> 8); b[i++] = (byte) p.y; b[i++] = (byte) (p.z >> 8); b[i++] = (byte) p.z; b[i++] = (byte) (k >> 8); b[i++] = (byte) (int) k; b[i++] = (byte) p.meta; if (!rede) { if (p.viva != null) { p.be = new Data(); p.viva.salvar(p.be); } if (p.be != null && !p.be.m.isEmpty()) bes.add(p.be.copy().put("#", i / 9 - 1)); } }
        d.put("p", nomes.toString()).put("b", b); if (!bes.isEmpty()) d.put("d", bes); return d;
    }
    public static Montagem ler(Data d) {
        Montagem m = new Montagem(); if (d == null) return m; String[] n = d.s("p").split(" "); byte[] b = d.bytes("b"); if (b == null) return m; Data[] bes = new Data[b.length / 9]; for (Data q : d.list("d")) { int i = q.i("#", -1); if (i >= 0 && i < bes.length) { q.remove("#"); bes[i] = q; } }
        for (int i = 0; i + 8 < b.length; i += 9) { int k = (b[i + 6] & 255) << 8 | b[i + 7] & 255; Block q = k < n.length ? Blocks.achar(n[k]) : null; if (q != null) m.add(b[i] << 8 | b[i + 1] & 255, b[i + 2] << 8 | b[i + 3] & 255, b[i + 4] << 8 | b[i + 5] & 255, q, b[i + 8] & 255, bes[i / 9]); } return m;
    }
    /** Blocos com partes animadas. */
    public List<Peca> moveis() { if (moveis == null) { ArrayList<Peca> v = new ArrayList<Peca>(); for (Peca p : l) if (p.b instanceof Movel) v.add(p); moveis = v; } return moveis; }
    /** Dados do bloco vivos (baús a bordo): criados na primeira vez. */
    public BlockEntity viva(World w, Peca p) { if (p.viva == null) { BlockEntity e = p.b.novaEntidade(); if (e == null) return null; e.w = w; e.bloco = p.b; e.y = -1; if (p.be != null) e.carregar(p.be); p.viva = e; } return p.viva; }
}
