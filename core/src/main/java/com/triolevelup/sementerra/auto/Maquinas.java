package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Nature;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/** Máquinas movidas por eixo: prensa, moinho, serra, broca, ventilador, colheita, esteiras e braços. */
public final class Maquinas {
    private Maquinas() {}

    // ------------------------------------------------------------------ ferramentas que também trabalham presas a moinhos e veículos
    public interface Ferramenta { void agir(World w, int x, int y, int z, int dir, float forca, Bordo b); }
    /** Baús ligados à máquina (ou a bordo do veículo). */
    public interface Bordo { /** Guarda e devolve o que sobrou. */ ItemStack guarda(ItemStack s); /** Tira uma semente, ou null. */ ItemStack semente(); }
    static final class Vizinhos implements Bordo {
        final BlockEntity e; final int fora; Vizinhos(BlockEntity e, int fora) { this.e = e; this.fora = fora; }
        private BlockEntity em(int d) { if (d == fora) return null; int Y = e.y + Dir.Y[d]; BlockEntity v = Y < 0 || Y > 255 ? null : e.w.be(e.x + Dir.X[d], Y, e.z + Dir.Z[d]); return v == null || v.inv() == null ? null : v; }
        @Override public ItemStack guarda(ItemStack s) { for (int d = 0; d < 6 && s != null; d++) { BlockEntity v = em(d); if (v != null) s = Rubrita.inserir(v, s, Dir.opp(d)); } return s; }
        @Override public ItemStack semente() { ItemStack s = tirarSemente(e.inv()); for (int d = 0; d < 6 && s == null; d++) { BlockEntity v = em(d); if (v != null) s = tirarSemente(v.inv()); } return s; }
    }
    public static Block cultivoDe(ItemStack s) { if (s == null) return null; String k = s.item.key; Block b = Blocks.achar("cultivo_" + (k.equals("sementes_trigo") ? "trigo" : k)); if (b != null) return b; if (CULT == null) { CULT = new HashMap<String, Block>(); for (Block q : Blocks.ALL) if (q instanceof Nature.Cultivo) CULT.put(((Nature.Cultivo) q).semente, q); } return CULT.get(k); }
    private static HashMap<String, Block> CULT;
    public static ItemStack tirarSemente(Inv i) { if (i == null) return null; for (int k = 0; k < i.size(); k++) { ItemStack s = i.get(k); if (cultivoDe(s) != null) { ItemStack r = s.tirar(1); i.set(k, s); return r; } } return null; }
    public static void entrega(World w, double x, double y, double z, ItemStack s, Bordo b) { if (s == null || s.n <= 0) return; if (b != null) s = b.guarda(s); if (s != null) w.soltar(s, x, y, z); }
    private static final ItemStack[] FERR = new ItemStack[1];
    static ItemStack ferr() { if (FERR[0] == null) FERR[0] = ItemStack.of("picareta_diamante"); return FERR[0]; }
    /** Quebra um bloco e entrega os itens. */
    public static boolean minerar(World w, int x, int y, int z, Bordo b) { Block q = w.bloco(x, y, z); if (q.ar() || q.liquido || q.dureza < 0) return false; List<ItemStack> l = new ArrayList<ItemStack>(); q.drops(w, x, y, z, w.meta(x, y, z), ferr(), w.rng, l); w.quebrar(x, y, z, false); for (ItemStack s : l) entrega(w, x + 0.5, y + 0.5, z + 0.5, s, b); return true; }
    /** Colhe o que estiver maduro (e replanta). */
    public static boolean colher(World w, int x, int y, int z, Bordo b) {
        Block q = w.bloco(x, y, z); int m = w.meta(x, y, z); if (q instanceof Nature.Cultivo) { if (m < 4) return false; List<ItemStack> l = new ArrayList<ItemStack>(); q.drops(w, x, y, z, m, ferr(), w.rng, l); boolean pagou = false; for (ItemStack s : l) if (!pagou && s.item.key.equals(((Nature.Cultivo) q).semente)) { s.n--; pagou = true; } w.porMeta(x, y, z, 0); w.fx(Fxs.BLOCO, x + 0.5, y + 0.4, z + 0.5, 6, 0.4f, 0.05f, q.id); w.som(Som.QUEBRA + Mat.GRAMA, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.1f); for (ItemStack s : l) entrega(w, x + 0.5, y + 0.5, z + 0.5, s, b); return true; }
        if (q.key.equals("melancia") || q.key.equals("abobora") || (q.key.equals("cana") || q.key.equals("bambu") || q.key.equals("cacto")) && w.bloco(x, y - 1, z) == q) return minerar(w, x, y, z, b); return false;
    }
    /** Ara a terra e planta. */
    public static boolean plantar(World w, int x, int y, int z, Bordo b) {
        Block a = w.bloco(x, y, z), c = w.bloco(x, y - 1, z); if (!a.ar() && !(a.substituivel && !a.liquido)) return false; if (c == Blocks.GRAMA || c == Blocks.TERRA || c.key.equals("terra_roxa")) { w.ar(x, y, z); w.por(x, y - 1, z, Blocks.TERRA_ARADA, 0); w.som(Som.QUEBRA + Mat.TERRA, x + 0.5, y, z + 0.5, 0.4f, 1); c = Blocks.TERRA_ARADA; } if (c != Blocks.TERRA_ARADA) return false; ItemStack s = b == null ? null : b.semente(); if (s == null) return false; Block q = cultivoDe(s); if (q == null || !q.podeFicar(w, x, y, z, 0)) { entrega(w, x + 0.5, y + 0.5, z + 0.5, s, b); return false; } w.por(x, y, z, q, 0); w.som(Som.COLOCA + Mat.GRAMA, x + 0.5, y, z + 0.5, 0.5f, 1); return true;
    }
    /** Derruba a árvore inteira a partir de um tronco. */
    public static boolean derrubar(World w, int x, int y, int z, Bordo b) {
        Block t = w.bloco(x, y, z); if (!t.key.endsWith("_tronco")) return false; ArrayDeque<int[]> f = new ArrayDeque<int[]>(); HashSet<Long> v = new HashSet<Long>(); f.add(new int[]{x, y, z}); v.add(Mth.key(x, y, z)); int n = 0; while (!f.isEmpty() && n < 220) { int[] c = f.poll(); n++; for (int a = -1; a <= 1; a++) for (int e = 0; e <= 1; e++) for (int g = -1; g <= 1; g++) { int X = c[0] + a, Y = c[1] + e, Z = c[2] + g; long k = Mth.key(X, Y, Z); if (Y < 256 && !v.contains(k) && w.bloco(X, Y, Z) == t) { v.add(k); f.add(new int[]{X, Y, Z}); } } minerar(w, c[0], c[1], c[2], b); } return true;
    }

    // ------------------------------------------------------------------ oficina: máquinas de receita
    private static final Rodas.Solido RAM = new Rodas.Solido(Rodas.cx(0, 3.6f, 8, 3.6f, 12.4f, 11, 12.4f, Rodas.FERRO), Rodas.cx(0, 6.5f, 11, 6.5f, 9.5f, 16, 9.5f, Rodas.ACO));
    static class OficinaBE extends Maq.ProcBE {
        private float dano; OficinaBE(int n) { super(n, 0); }
        @Override protected void feito(Recipe r) { Oficina o = (Oficina) bloco; if (o.t == 3 && w.rng.chance(0.3f)) { ItemStack s = inv.produz(r.sai.copy(), 1, 5); if (s != null) w.soltar(s, x + 0.5, y + 1.1, z + 0.5); } }
        @Override public void tick() {
            super.tick(); Oficina o = (Oficina) bloco; if (rpm == 0) return; if (ligada() && w.tempo % 6 == 0) { ItemStack s = mostra(); if (s != null) w.fx(s.item.bloco != null ? Fxs.BLOCO : Fxs.POEIRA, x + 0.5, y + (o.t == 1 ? 0.5 : 0.75), z + 0.5, 2, 0.25f, 0.04f, s.item.bloco != null ? s.item.bloco.id : 0); }
            if (o.t == 3 && w.tempo % 10 == 0) for (Entity e : w.naCaixa(x + 0.1, y + 0.6, z + 0.1, x + 0.9, y + 1.3, z + 0.9, null)) { if (e instanceof Living) e.ferir(4, null, "maquina"); else if (e instanceof ItemEnt) { ItemEnt i = (ItemEnt) e; ItemStack r = inv.add(i.st, 0, 1); if (r == null) i.morta = true; else i.st = r; } }
            if (o.t == 4) { int f = meta() & 7, X = x + Dir.X[f], Z = z + Dir.Z[f]; Block q = w.bloco(X, y, Z); if (q.key.endsWith("_tronco")) { dano += Math.abs(rpm) / 32f / 40; if (w.tempo % 8 == 0) { w.som(Som.SERRA, x + 0.5, y + 0.5, z + 0.5, 0.5f, 0.9f); w.fx(Fxs.BLOCO, X + 0.5 - Dir.X[f] * 0.4, y + 0.5, Z + 0.5 - Dir.Z[f] * 0.4, 4, 0.2f, 0.08f, q.id); } if (dano >= 1) { dano = 0; derrubar(w, X, y, Z, new Vizinhos(this, f)); } } else dano = 0; if (w.tempo % 10 == 0) for (Entity e : w.naCaixa(X + 0.1, y, Z + 0.1, X + 0.9, y + 1, Z + 0.9, null)) if (e instanceof Living) e.ferir(5, null, "maquina"); }
        }
    }
    /** 0 prensa, 1 misturador, 2 moedor, 3 triturador, 4 serra. */
    static final class Oficina extends Cinetica.Peca implements Maq.Processa, Ferramenta {
        final int t, ne, sm; final String est;
        Oficina(String k, String n, int t, String est, int ne, float p, int sm, Shapes.Caixas f, Rodas.Solido mv) { super(k, n, null); this.t = t; this.ne = ne; this.est = est; this.sm = sm; peso = p; orient(O_FRENTE4); d(3, 8); forma(f).vazado(OPACO); movel = mv; }
        @Override public BlockEntity novaEntidade() { return new OficinaBE(ne); }
        @Override public String estacao() { return est; } @Override public int entradas() { return ne; } @Override public float velocidade(MaqBE e) { return e.rpm == 0 ? 0 : Mth.clamp(Math.abs(e.rpm) / 32f, 0.1f, 8) * (t == 3 ? 2 : 1); } @Override public boolean pagar(MaqBE e) { return true; } @Override public int som() { return sm; }
        @Override public int eixoDe(int m) { return t == 1 || t == 2 ? 0 : 3 - Dir.axis(m & 7); }
        @Override public boolean eixo(int m, int d) { return t == 1 ? d == 1 : t == 2 ? d == 0 : super.eixo(m, d); }
        @Override public int dente(int m) { return t == 1 || t == 2 ? 1 : 0; }
        @Override public void agir(World w, int x, int y, int z, int dir, float forca, Bordo b) { if (t == 4) derrubar(w, x, y, z, b); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) {
            int f = m & 7, ax = eixoDe(m); boolean on = (m & 8) != 0 && rpm != 0; ItemStack s = e instanceof Maq.ProcBE ? ((Maq.ProcBE) e).mostra() : null; float a = Rodas.ang(rpm); if (t == 0 || t > 2) pontas(d, m, rpm, e);
            if (t == 0) { float q = on ? 0.5f - 0.5f * Mth.cos(Rodas.ang(Math.abs(rpm) * 1.5f) * Mth.RAD) : 0; float[] g = d.matriz(); M.mover(g, 0, -q * 0.27f, 0); d.forma(RAM, this, 0); item(d, s, -0.2f, 0); }
            else if (t == 1) { Rodas.eixo(d, 0, a + Cinetica.par(0, e) * 22.5f); d.forma(Rodas.COROA, this, 0); Rodas.eixo(d, 0, a * 2); d.forma(Rodas.BATEDOR, this, 0); item(d, s, -0.32f, a * 2); }
            else if (t == 2) { Rodas.eixo(d, 0, a + Cinetica.par(0, e) * 22.5f); d.forma(Rodas.COROA, this, 0); float[] g = Rodas.eixo(d, 0, a); M.mover(g, 0, 0.29f, 0); d.forma(Rodas.MO, this, 0); item(d, s, 0.5f, a); }
            else if (t == 3) { for (int i = 0; i < 2; i++) { float[] g = d.matriz(); float k = i == 0 ? -0.24f : 0.24f; M.mover(g, ax == 1 ? k : 0, 0.12f, ax == 2 ? k : 0); if (ax == 1) M.rx(g, 90); else M.rz(g, -90); M.ry(g, (i == 0 ? a : -a) * 1); d.forma(Rodas.ROLO, this, 0); } item(d, s, 0.42f, 0); }
            else { float[] g = d.matriz(); M.mover(g, Dir.X[f] * 0.28f, 0.1f, Dir.Z[f] * 0.28f); if (ax == 1) M.rx(g, 90); else M.rz(g, -90); M.ry(g, a * 2); d.forma(Rodas.DISCO, this, 0); }
        }
    }
    static void item(Desenho d, ItemStack s, float y, float giro) { if (s == null) return; float[] m = d.matriz(); M.mover(m, 0, y, 0); M.ry(m, giro); if (s.item.bloco == null) M.rx(m, -90); M.escala(m, 0.42f); d.item(s); }

    // ------------------------------------------------------------------ broca, colheita, plantio
    static final class BrocaBE extends MaqBE {
        private float dano; private int ult; private int passo;
        BrocaBE(int n) { if (n > 0) inv = new Inv(n) { @Override public boolean aceita(int i, ItemStack s) { return cultivoDe(s) != null; } }; }
        @Override public void tick() {
            if (rpm == 0) return; int f = meta() & 7, t = ((Broca) bloco).t; float v = Math.abs(rpm) / 32f; Bordo b = new Vizinhos(this, f);
            if (t == 0) {
                int X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; if (Y < 0 || Y > 255) return; Block q = w.bloco(X, Y, Z); if (q.id != ult) { ult = q.id; dano = 0; } if (!q.ar() && !q.liquido && q.dureza >= 0) { dano += v / (Math.max(0.15f, q.dureza) * 18); if (w.tempo % 6 == 0) { w.som(Som.PASSO + q.som, X + 0.5, Y + 0.5, Z + 0.5, 0.6f, 0.7f); w.fx(Fxs.BLOCO, X + 0.5 - Dir.X[f] * 0.5, Y + 0.5 - Dir.Y[f] * 0.5, Z + 0.5 - Dir.Z[f] * 0.5, 4, 0.2f, 0.07f, q.id); } if (dano >= 1) { dano = 0; minerar(w, X, Y, Z, b); } }
                if (w.tempo % 10 == 0) for (Entity e : w.naCaixa(X, Y, Z, X + 1, Y + 1, Z + 1, null)) if (e instanceof Living) e.ferir(2 + v, null, "maquina");
            } else { dano += v / 12; if (dano < 1) return; dano = 0; passo = passo % 6 + 1; int X = x + Dir.X[f] * passo, Z = z + Dir.Z[f] * passo; for (int k = -1; k <= 0; k++) if (t == 1 ? colher(w, X, y + k, Z, b) : plantar(w, X, y + k, Z, b)) break; }
        }
        @Override public Menu menu(Player p) { if (inv == null) return null; Maq.Tela m = new Maq.Tela(p, this, 1); m.quadro(inv, 0, 9, 1, 8, 35); m.texto(8, 60, 160, "Sementes (ou deixe num baú encostado)", -1, -1); m.mochila(); return m; }
    }
    /** 0 broca, 1 colheitadeira, 2 plantadeira. */
    static final class Broca extends Cinetica.Peca implements Ferramenta {
        final int t; Broca(String k, String n, int t, float p, Shapes.Caixas f, Rodas.Solido mv) { super(k, n, null); this.t = t; peso = p; orient(t == 0 ? O_FRENTE6 : O_FRENTE4); d(2.5f, 6); forma(f).vazado(OPACO); movel = mv; tela = t == 2; }
        @Override public BlockEntity novaEntidade() { return new BrocaBE(t == 2 ? 9 : 0); }
        @Override public int eixoDe(int m) { return t == 0 ? Dir.axis(m & 7) : 3 - Dir.axis(m & 7); }
        @Override public boolean eixo(int m, int d) { return t == 0 ? d == Dir.opp(m & 7) : super.eixo(m, d); }
        @Override public void agir(World w, int x, int y, int z, int dir, float forca, Bordo b) { if (t == 0) minerar(w, x, y, z, b); else if (t == 1) colher(w, x, y, z, b); else plantar(w, x, y, z, b); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { int f = m & 7; pontas(d, m, rpm, e); if (t == 0) { Rodas.rumo(d, f, Rodas.ang(rpm)); d.forma(Rodas.BROCAS, this, 0); } else if (t == 1) { float[] g = d.matriz(); M.mover(g, Dir.X[f] * 0.36f, 0, Dir.Z[f] * 0.36f); if (eixoDe(m) == 1) M.rx(g, 90); else M.rz(g, -90); M.ry(g, Rodas.ang(rpm)); d.forma(Rodas.TAMBOR, this, 0); } }
    }

    // ------------------------------------------------------------------ ventilador
    /** O que o vento faz com um item: 1 lava com água, 2 assa no fogo, 3 funde na lava. */
    static Recipe sopro(int tipo, ItemStack s) { if (tipo == 1) return Recipes.processo("lavar", s); Recipe r = tipo == 0 ? null : Recipes.processo("fornalha", s); return r != null && (tipo == 3 || r.sai.item.fome > 0) ? r : null; }
    static final class VentBE extends MaqBE {
        int alc, tipo, onde; private final HashMap<Integer, Integer> trab = new HashMap<Integer, Integer>();
        private void medir() { int f = meta() & 7, mx = rpm == 0 ? 0 : Math.min(14, 2 + (int) (Math.abs(rpm) / 12)); alc = tipo = 0; for (int i = 1; i <= mx; i++) { int Y = y + Dir.Y[f] * i; if (Y < 0 || Y > 255) break; Block b = w.bloco(x + Dir.X[f] * i, Y, z + Dir.Z[f] * i); if (b.solido && b.cheio) break; alc = i; if (tipo == 0) { tipo = b == Blocks.LAVA ? 3 : b == Blocks.FOGO || b.key.startsWith("fogueira") ? 2 : b == Blocks.AGUA || b.submerso ? 1 : 0; onde = i; } } }
        private double[] caixa() { int f = meta() & 7; double a = x + Math.min(Dir.X[f], Dir.X[f] * alc), b = y + Math.min(Dir.Y[f], Dir.Y[f] * alc), c = z + Math.min(Dir.Z[f], Dir.Z[f] * alc); return new double[]{a, b, c, x + 1 + Math.max(0, Dir.X[f] * alc), y + 1 + Math.max(0, Dir.Y[f] * alc), z + 1 + Math.max(0, Dir.Z[f] * alc)}; }
        private void soprar(Entity e, float k) { int f = meta() & 7; float q = k * Mth.clamp(Math.abs(rpm) / 128f, 0.15f, 1) * (e instanceof ItemEnt ? 0.05f : 0.075f); e.vx += Dir.X[f] * q; e.vz += Dir.Z[f] * q; if (f == 1) { e.vy = Math.min(0.5, e.vy + q * 1.7 + 0.02 * k); e.queda = 0; } else if (f == 0) e.vy -= q; }
        @Override public void tick() {
            if (rpm == 0) return; if (w.tempo % 5 == 0) medir(); if (alc == 0) return; int f = meta() & 7; double[] c = caixa(); for (Entity e : w.naCaixa(c[0], c[1], c[2], c[3], c[4], c[5], null)) { if (!(e instanceof Player)) soprar(e, 1); double di = (e.x - x - 0.5) * Dir.X[f] + (e.y + 0.1 - y - 0.5) * Dir.Y[f] + (e.z - z - 0.5) * Dir.Z[f]; if (tipo > 0 && di > onde - 0.6) { if (e instanceof ItemEnt) fazer((ItemEnt) e); else if (tipo == 1) e.fogo = 0; else if (w.tempo % 20 == 0) e.fogo = Math.max(e.fogo, 60); } }
            if (tipo > 0 && w.tempo % 4 == 0) for (int i = onde; i <= alc; i++) for (int k = 0; k > -2; k--) { BlockEntity b = w.be(x + Dir.X[f] * i, y + Dir.Y[f] * i + k, z + Dir.Z[f] * i); if (b instanceof EsteiraBE) ((EsteiraBE) b).soprar(tipo); }
            if (w.tempo % 3 == 0) { double q = 0.6 + w.rng.nextFloat() * alc; w.fx(tipo == 1 ? Fxs.RESPINGO : tipo == 2 ? Fxs.FUMACA : tipo == 3 ? Fxs.CHAMA : Fxs.POEIRA, x + 0.5 + Dir.X[f] * q, y + 0.5 + Dir.Y[f] * q, z + 0.5 + Dir.Z[f] * q, 1, 0.3f, 0.02f, 0); } if (w.tempo % 50 == 0) { w.som(Som.VENTO, x + 0.5, y + 0.5, z + 0.5, 0.25f, 1.2f); if (trab.size() > 64) trab.clear(); }
        }
        private void fazer(ItemEnt i) { Recipe r = sopro(tipo, i.st); if (r == null) return; Integer t = trab.get(i.eid); int n = t == null ? 1 : t + 1; if (n < 60 + i.st.n) { trab.put(i.eid, n); return; } trab.remove(i.eid); int q = i.st.n; w.fx(tipo == 1 ? Fxs.RESPINGO : Fxs.FUMACA, i.x, i.y + 0.2, i.z, 8, 0.2f, 0.05f, 0); w.som(tipo == 1 ? Som.NADAR : Som.GELO, i.x, i.y, i.z, 0.5f, 1.2f); i.morta = true; solta(r, q, i.x, i.y, i.z); }
        private void solta(Recipe r, int q, double X, double Y, double Z) { for (int t = r.sai.n * q; t > 0; ) { int k = Math.min(t, r.sai.max()); w.soltar(r.sai.copy(k), X, Y, Z); t -= k; } if (r.extra != null) { int n = 0; for (int k = 0; k < q; k++) if (w.rng.chance(r.chance)) n += r.extra.n; if (n > 0) w.soltar(r.extra.copy(Math.min(n, r.extra.max())), X, Y, Z); } }
        /** O jogador local é empurrado pelo próprio cliente. */
        @Override public void animar(float dt) { if (rpm == 0) return; medir(); if (alc == 0) return; double[] c = caixa(); for (Player p : w.jogadores()) if (p instanceof Eu && !p.voando && !p.espectador() && p.x + 0.3 > c[0] && p.x - 0.3 < c[3] && p.y + p.alt > c[1] && p.y < c[4] && p.z + 0.3 > c[2] && p.z - 0.3 < c[5]) soprar(p, Math.min(2, dt * 20)); }
    }
    static final class Ventilador extends Cinetica.Peca {
        Ventilador() { super("ventilador", "Ventilador", VentBE::new); orient(O_FRENTE6); d(2.5f, 6); peso = 2; movel = Rodas.HELICES.para(2); semTela(); forma(new Shapes.Caixas(Shapes.cx(0, 13.6f, 0, 16, 16, 16), Shapes.cx(0, 0, 0, 16, 2.4f, 16), Shapes.cx(0, 2.4f, 0, 2.4f, 13.6f, 16), Shapes.cx(13.6f, 2.4f, 0, 16, 13.6f, 16), Shapes.cx(2.4f, 2.4f, 12, 13.6f, 13.6f, 16))).vazado(OPACO); }
        @Override public boolean eixo(int m, int d) { return d == Dir.opp(m & 7); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { pontas(d, m, rpm, e); Rodas.rumo(d, m & 7, Rodas.ang(rpm * 2)); d.forma(Rodas.HELICES, this, 0); }
    }

    // ------------------------------------------------------------------ esteira
    static final class EsteiraBE extends MaqBE {
        final float[] pos = new float[4]; private final int[] trab = new int[4]; private boolean sujo;
        EsteiraBE() { inv = new Inv(4) { @Override public boolean aceita(int i, ItemStack s) { return it[i] == null && livre(0.35f, -1); } }; }
        /** Sobra espaço em volta desta posição? */
        boolean livre(float p, int menos) { for (int i = 0; i < 4; i++) if (i != menos && inv.it[i] != null && Math.abs((pos[i] < 0 ? 0.35f : pos[i]) - p) < 0.24f) return false; return true; }
        boolean receber(ItemStack s, float p) { if (!livre(p, -1)) return false; for (int i = 0; i < 4; i++) if (inv.it[i] == null) { inv.it[i] = s; pos[i] = p; trab[i] = 0; sujo = true; marcar(); return true; } return false; }
        float veloc() { return Math.abs(rpm) / 480f; }
        private void andar(float v) { float lim = 1; for (int n = 0; n < 4; n++) { int k = -1; for (int i = 0; i < 4; i++) if (inv.it[i] != null && pos[i] <= lim + 1e-4f && (k < 0 || pos[i] > pos[k]) && !feito(i, n)) k = i; if (k < 0) break; ord[n] = k; float t = n == 0 ? 1 : pos[ord[n - 1]] - 0.25f; if (pos[k] < t) pos[k] = Math.min(t, pos[k] + v); lim = pos[k]; } }
        private final int[] ord = new int[4]; private boolean feito(int i, int n) { for (int k = 0; k < n; k++) if (ord[k] == i) return true; return false; }
        @Override public void tick() {
            for (int i = 0; i < 4; i++) if (inv.it[i] == null) { if (pos[i] >= 0) { pos[i] = -1; sujo = true; } } else if (pos[i] < 0) { pos[i] = 0.35f; trab[i] = 0; sujo = true; }
            if (rpm != 0) { andar(veloc()); for (int i = 0; i < 4; i++) if (inv.it[i] != null && pos[i] >= 0.9999f) passar(i); } if (sujo) { sujo = false; sincronizar(); marcar(); }
        }
        private void passar(int i) {
            int f = meta() & 7, X = x + Dir.X[f], Z = z + Dir.Z[f]; ItemStack s = inv.it[i]; Block b = w.bloco(X, y, Z); BlockEntity e = w.be(X, y, Z); if (e == null && !b.solido) { BlockEntity g = w.be(X, y - 1, Z); if (g instanceof EsteiraBE) e = g; }
            if (e instanceof EsteiraBE) { int g = e.meta() & 7; if (g == Dir.opp(f) && e.y == y) return; if (((EsteiraBE) e).receber(s, g == f && e.y == y ? 0 : 0.4f)) { inv.it[i] = null; pos[i] = -1; sujo = true; } return; }
            if (e != null && e.inv() != null) { ItemStack r = Rubrita.inserir(e, s, Dir.opp(f)); if (r == null || r.n < s.n) { inv.it[i] = r; if (r == null) pos[i] = -1; sujo = true; } return; }
            if (!b.solido) { ItemEnt n = new ItemEnt(s); n.pos(X + 0.5 - Dir.X[f] * 0.3, y + 0.85, Z + 0.5 - Dir.Z[f] * 0.3); n.vx = Dir.X[f] * veloc() * 1.2; n.vz = Dir.Z[f] * veloc() * 1.2; w.nascer(n); inv.it[i] = null; pos[i] = -1; sujo = true; }
        }
        void soprar(int tipo) { for (int i = 0; i < 4; i++) { ItemStack s = inv.it[i]; Recipe r = s == null ? null : sopro(tipo, s); if (r == null || (trab[i] += 4) < 60 + s.n) continue; trab[i] = 0; int q = Math.min(s.n, Math.max(1, r.sai.max() / r.sai.n)); inv.it[i] = r.sai.copy(r.sai.n * q); if (r.extra != null && w.rng.chance(r.chance)) w.soltar(r.extra.copy(), x + 0.5, y + 1.1, z + 0.5); s.n -= q; if (s.n > 0) w.soltar(s, x + 0.5, y + 1.1, z + 0.5); w.som(tipo == 1 ? Som.NADAR : Som.GELO, x + 0.5, y + 1, z + 0.5, 0.4f, 1.2f); sujo = true; } }
        @Override public void salvar(Data d) { super.salvar(d); for (int i = 0; i < 4; i++) if (inv.it[i] != null) d.put("p" + i, pos[i]); } @Override public void carregar(Data d) { super.carregar(d); for (int i = 0; i < 4; i++) pos[i] = inv.it[i] == null ? -1 : d.f("p" + i, 0.35f); }
        @Override public Data sync() { Data d = super.sync(); List<Data> l = new ArrayList<Data>(); for (int i = 0; i < 4; i++) if (inv.it[i] != null) l.add(new Data().put("s", inv.it[i].salvar()).put("p", pos[i]).put("i", i)); if (!l.isEmpty()) d.put("i", l); return d; }
        @Override public void lerSync(Data d) { super.lerSync(d); java.util.Arrays.fill(inv.it, null); for (Data q : d.list("i")) { int i = q.i("i"); inv.it[i] = ItemStack.ler(q.data("s")); pos[i] = q.f("p"); } }
        @Override public void animar(float dt) { if (rpm != 0) andar(veloc() * 20 * dt); }
        @Override public String info() { return super.info(); }
    }
    static final class Esteira extends Cinetica.Peca {
        Esteira() { super("esteira", "Esteira", EsteiraBE::new); orient(O_FRENTE4); d(1.2f, 4); peso = 0.5f; semTela(); som(Mat.LA); forma(new Shapes.Caixas(Shapes.cx(1, 9, 0, 15, 13, 16, 1), Shapes.cx(0, 7.5f, 0, 1, 14, 16, 4), Shapes.cx(15, 7.5f, 0, 16, 14, 16, 4))).vazado(OPACO); }
        @Override public int eixoDe(int m) { return 3 - Dir.axis(m & 7); }
        @Override public boolean emenda(int m, int d) { return Dir.axis(d) == Dir.axis(m & 7); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return p == null ? 2 : Dir.fromYaw(p.yaw); }
        @Override public void pisar(World w, int x, int y, int z, int m, Entity e) {
            BlockEntity q = w.be(x, y, z); if (!(q instanceof EsteiraBE) || ((EsteiraBE) q).rpm == 0) return; EsteiraBE b = (EsteiraBE) q; int f = m & 7; float v = b.veloc(); if (e instanceof ItemEnt) { if (w.cliente) return; ItemEnt i = (ItemEnt) e; float p = Mth.clamp((float) ((e.x - x - 0.5) * Dir.X[f] + (e.z - z - 0.5) * Dir.Z[f]) + 0.5f, 0, 0.95f); if (i.idade > 4 && b.receber(i.st, p)) i.morta = true; return; } if (e instanceof Player && e.montaria != null) return; e.vx += Dir.X[f] * v * 0.46; e.vz += Dir.Z[f] * v * 0.46;
        }
        @Override public void drops(World w, int x, int y, int z, int m, ItemStack f, com.triolevelup.sementerra.util.Rng r, List<ItemStack> o) { super.drops(w, x, y, z, m, f, r, o); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) {
            int f = m & 7, ax = eixoDe(m); pontas(d, m, rpm, e); float v = Math.abs(rpm) / 480f * 20, t = (float) (System.nanoTime() / 1e9 % 240.0 * v % 0.5); for (int i = 0; i < 2; i++) { float[] g = Rodas.frente(d, f); M.mover(g, 0, 0, 0.5f - (i * 0.5f + t)); d.caixa(1.2f, 12.95f, 7.6f, 14.8f, 13.25f, 8.4f, 0x4A4A55, false); }
            for (int i = 0; i < 2; i++) { float[] g = d.matriz(); M.mover(g, Dir.X[f] * (i == 0 ? 0.28f : -0.28f), -0.02f, Dir.Z[f] * (i == 0 ? 0.28f : -0.28f)); if (ax == 1) M.rx(g, 90); else M.rz(g, -90); M.ry(g, Rodas.ang(-Math.abs(rpm))); M.escala(g, 0.62f, 0.8f, 0.62f); d.forma(Rodas.ESTEIRINHA, this, 0); }
            if (e instanceof EsteiraBE) { EsteiraBE b = (EsteiraBE) e; for (int i = 0; i < 4; i++) { ItemStack s = b.inv.it[i]; if (s == null) continue; int q = s.n > 16 ? 3 : s.n > 1 ? 2 : 1; for (int k = 0; k < q; k++) { float[] g = d.matriz(); M.mover(g, Dir.X[f] * (b.pos[i] - 0.5f), 0.34f + k * 0.045f + (s.item.bloco != null ? 0.13f : 0), Dir.Z[f] * (b.pos[i] - 0.5f)); M.ry(g, i * 40 + k * 25); if (s.item.bloco == null) M.rx(g, -90); M.escala(g, s.item.bloco == null ? 0.42f : 0.3f); d.item(s); } } }
        }
    }

    // ------------------------------------------------------------------ braço mecânico
    static float suave(float t) { return t * t * (3 - 2 * t); }
    static final class BracoBE extends MaqBE {
        ItemStack carga; int est; float fase; int alc = 1; final Inv filtro = new Inv(3);
        private float veloc() { return Math.abs(rpm) / 32f / 16f; }
        @Override public void tick() {
            if (rpm == 0) return; int f = meta() & 7; if (est == 0) { if (w.tempo % 4 != 0 || w.sinalEm(x, y, z) > 0) return; int X = x - Dir.X[f] * alc, Z = z - Dir.Z[f] * alc; ItemStack s = null; BlockEntity a = w.be(X, y, Z); if (a != null && a.inv() != null) s = tirar(a); if (s == null) for (Entity e : w.naCaixa(X - 0.1, y - 0.2, Z - 0.1, X + 1.1, y + 1, Z + 1.1, null)) if (e instanceof ItemEnt && passa(((ItemEnt) e).st)) { ItemEnt i = (ItemEnt) e; s = i.st.tirar(16); if (i.st.n <= 0) i.morta = true; else w.evento(i, 20, i.st.n); break; } if (s != null) { carga = s; est = 1; fase = 0; muda(); } }
            else { fase = Math.min(1, fase + veloc()); if (fase >= 1) { if (est == 1) { if (carga == null || entregar(f)) { est = 2; fase = 0; muda(); } } else { est = 0; fase = 0; muda(); } } }
        }
        private void muda() { sincronizar(); marcar(); if (est != 0) w.som(Som.PISTAO, x + 0.5, y + 0.5, z + 0.5, 0.15f, 1.7f); }
        private boolean passa(ItemStack s) { boolean tem = false; for (int i = 0; i < 3; i++) if (filtro.get(i) != null) { tem = true; if (filtro.get(i).item == s.item) return true; } return !tem; }
        private ItemStack tirar(BlockEntity a) { Inv i = a.inv(); for (int k = 0; k < i.size(); k++) { ItemStack s = i.get(k); if (s == null || !i.extrai(k) || !passa(s)) continue; ItemStack r = s.tirar(16); i.set(k, s); a.marcar(); return r; } return null; }
        private boolean entregar(int f) { int X = x + Dir.X[f] * alc, Z = z + Dir.Z[f] * alc; BlockEntity b = w.be(X, y, Z); if (b != null && b.inv() != null) { ItemStack r = Rubrita.inserir(b, carga, Dir.opp(f)); if (r != null && r.n == carga.n) return false; carga = r; if (r != null) { sincronizar(); return false; } return true; } if (w.bloco(X, y, Z).solido) { if (!w.bloco(X, y + 1, Z).ar()) return false; w.soltar(carga, X + 0.5, y + 1.2, Z + 0.5); carga = null; return true; } w.soltar(carga, X + 0.5, y + 0.4, Z + 0.5); carga = null; return true; }
        @Override public void derramar() { if (carga != null) w.soltar(carga, x + 0.5, y + 0.5, z + 0.5); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 2) { @Override public void tick() { val[0] = Math.round(Math.abs(rpm)); val[1] = alc; } }; m.roda(20, 26, 0); m.filtro(filtro, 3, 62, 26); m.texto(62, 16, 100, "Filtro", -1, -1); m.botao(62, 52, 102, 1, 1, "", "Alcance: 1 bloco", "Alcance: 2 blocos", "Alcance: 3 blocos"); m.mochila(); return m; }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 1) { alc = alc % 3 + 1; est = 0; if (carga != null) { w.soltar(carga, x + 0.5, y + 1, z + 0.5); carga = null; } muda(); } }
        @Override public void salvar(Data d) { d.put("es", est).put("fa", fase).put("al", alc); if (carga != null) d.put("cg", carga.salvar()); filtro.salvar(d, "fi"); } @Override public void carregar(Data d) { est = d.i("es"); fase = d.f("fa"); alc = Mth.clamp(d.i("al", 1), 1, 3); carga = d.data("cg") == null ? null : ItemStack.ler(d.data("cg")); filtro.ler(d, "fi"); }
        @Override public Data sync() { Data d = super.sync().put("es", est).put("fa", fase).put("al", alc); if (carga != null) d.put("cg", carga.salvar()); return d; } @Override public void lerSync(Data d) { super.lerSync(d); est = d.i("es"); fase = d.f("fa"); alc = d.i("al", 1); carga = d.data("cg") == null ? null : ItemStack.ler(d.data("cg")); }
        @Override public void animar(float dt) { if (est != 0) fase = Math.min(1, fase + veloc() * 20 * dt); }
    }
    static final class Braco extends Cinetica.Peca {
        Braco() { super("braco_mecanico", "Braço Mecânico", BracoBE::new); orient(O_FRENTE4); d(2.5f, 6); peso = 2; forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 4, 14), Shapes.cx(4, 4, 4, 12, 7, 12))).vazado(OPACO); movel = new Rodas.Solido(Rodas.cx(0, 6, 7, 7, 8, 16, 9, Rodas.LATAO), Rodas.cx(0, 7, 14, 1, 9, 16, 9, Rodas.LATAO), Rodas.cx(0, 6, 9, 0, 10, 15, 3, Rodas.ACO)); }
        @Override public int eixoDe(int m) { return 0; } @Override public boolean eixo(int m, int d) { return d == 0; }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) {
            int f = m & 7; BracoBE b = e instanceof BracoBE ? (BracoBE) e : null; float t = b == null ? 0 : b.est == 1 ? suave(b.fase) : b.est == 2 ? 1 - suave(b.fase) : 0, h = Mth.sin(t * Mth.PI), al = b == null ? 1 : b.alc, dist = (al - 0.12f) * (1 - h * 0.35f), alt = 0.35f + h * 0.45f; // mão: distância e altura
            float ang = -Dir.yaw(f) + 180 - 180 * t, dx = dist, dy = alt - 0.05f, L = (float) Math.sqrt(dx * dx + dy * dy), k = Math.max(0.55f, 0.62f * al), q = Mth.clamp(L / (2 * k), 0, 1), ab = (float) Math.toDegrees(Math.acos(q)), el = (float) Math.toDegrees(Math.atan2(dy, dx));
            for (int i = 0; i < 2; i++) { float[] g = d.matriz(); M.mover(g, 0, -0.05f, 0); M.ry(g, ang); if (i == 1) { M.rx(g, el + ab); M.mover(g, 0, 0, -k); M.rx(g, -2 * ab); } else M.rx(g, el + ab); float c = k * 16; d.caixa(6.8f, 6.8f, 8 - c - 0.8f, 9.2f, 9.2f, 8.8f, i == 0 ? 0xD9A94A : 0xC08A38, false); d.caixa(6.2f, 6.2f, 6.2f, 9.8f, 9.8f, 9.8f, 0x6A707A, false); if (i == 1) d.caixa(5.6f, 6.4f, 8 - c - 2.4f, 10.4f, 9.6f, 8 - c - 0.4f, 0x4A4E58, false); }
            if (b != null && b.carga != null) { float[] g = d.matriz(); M.ry(g, ang); M.mover(g, 0, alt - 0.22f, -dist); if (b.carga.item.bloco == null) M.rx(g, -60); M.escala(g, 0.4f); d.item(b.carga); }
        }
    }

    // ------------------------------------------------------------------ registro
    private static Shapes.Caixas f(float[]... c) { return new Shapes.Caixas(c); }
    private static float[] q(float... v) { return v; }
    static void registrar() {
        Cinetica.casco(Maq.r(new Oficina("prensa", "Prensa Mecânica", 0, "prensa", 1, 8, Som.PRENSA, f(q(0, 0, 0, 16, 4, 16), q(0, 4, 4, 3, 12, 12), q(13, 4, 4, 16, 12, 12), q(0, 12, 2, 16, 16, 14)), RAM)), "prensa", Mach.ACO, "liso", "listras", "liso", 0xD0A030); Blocks.get("prensa").dica("Lingotes viram placas. Ligue um eixo na lateral");
        Cinetica.casco(Maq.r(new Oficina("misturador", "Misturador", 1, "misturador", 4, 4, Som.MAQUINA, f(q(0, 0, 0, 16, 1.5f, 16), q(0, 1.5f, 0, 2, 5.5f, 16), q(14, 1.5f, 0, 16, 5.5f, 16), q(2, 1.5f, 0, 14, 5.5f, 2), q(2, 1.5f, 14, 14, 5.5f, 16), q(0.3f, 5.5f, 0.3f, 2.3f, 13, 2.3f), q(13.7f, 5.5f, 13.7f, 15.7f, 13, 15.7f), q(0.3f, 13, 0.3f, 15.7f, 16, 15.7f)), Rodas.BATEDOR)), "mistur", Mach.LATAO, "eixo", "liso", "liso", 0xD9A94A); Blocks.get("misturador").dica("Ligas e massas. Eixo em cima ou engrenagem ao lado");
        Cinetica.casco(Maq.r(new Oficina("moedor", "Moedor de Pedra", 2, "moedor", 1, 4, Som.PASSO + Mat.PEDRA, f(q(1, 0, 1, 15, 5.6f, 15)), Rodas.MO)), "moedor", Mach.PEDRA, "liso", "liso", "boca", 0x8A8A92); Blocks.get("moedor").dica("Dobra os minérios em pó. Eixo embaixo ou engrenagem ao lado");
        Cinetica.casco(Maq.r(new Oficina("triturador", "Triturador de Rolos", 3, "moedor", 1, 8, Som.PASSO + Mat.CASCALHO, f(q(0, 0, 0, 16, 4, 16), q(0, 4, 0, 1.6f, 14, 16), q(14.4f, 4, 0, 16, 14, 16), q(1.6f, 4, 0, 14.4f, 9, 1.6f), q(1.6f, 4, 14.4f, 14.4f, 9, 16)), null)), "tritur", Mach.ACO, "grade", "eixo", "listras", 0xC0A030); Blocks.get("triturador").dica("Mais rápido que o moedor e às vezes rende o dobro. Cuidado: tritura quem pisar");
        Cinetica.casco(Maq.r(new Oficina("serra_mecanica", "Serra Mecânica", 4, "serra", 1, 4, Som.SERRA, f(q(0, 0, 0, 16, 4, 16), q(0, 4, 5, 6.6f, 12, 16), q(9.4f, 4, 5, 16, 12, 16), q(6.6f, 4, 11, 9.4f, 12, 16)), Rodas.DISCO)), "serram", Mach.MADEIRA, "liso", "eixo", "boca", 0xC8CDD4); Blocks.get("serra_mecanica").dica("Corta troncos em 6 tábuas e derruba a árvore em frente");
        Cinetica.casco(Maq.r(new Broca("furadeira_mecanica", "Broca Mecânica", 0, 4, f(q(0, 0, 6, 16, 16, 16), q(2, 2, 3, 14, 14, 6)), Rodas.BROCAS.para(2))), "brocam", Mach.LATAO, "eixo", "liso", "liso", 0xD9A94A); Blocks.get("furadeira_mecanica").dica("Quebra o bloco em frente; guarda no baú encostado");
        Cinetica.casco(Maq.r(new Broca("colheitadeira", "Colheitadeira", 1, 2, f(q(1, 3, 9, 15, 13, 16), q(0, 5, 1, 1.4f, 11, 16), q(14.6f, 5, 1, 16, 11, 16)), Rodas.TAMBOR.para(5))), "colhe", Mach.MADEIRA, "eixo", "eixo", "liso", 0xC03028); Blocks.get("colheitadeira").dica("Colhe e replanta até 6 blocos à frente (ou em veículos e rolamentos)");
        Cinetica.casco(Maq.r(new Broca("plantadeira", "Plantadeira", 2, 2, f(q(2, 7, 3, 14, 16, 14), q(3, 1, 6, 5, 7, 8), q(7, 1, 6, 9, 7, 8), q(11, 1, 6, 13, 7, 8), q(0, 6, 6, 16, 10, 10)), null)), "planta", Mach.MADEIRA, "gaveta", "eixo", "liso", 0x5AA03A); Blocks.get("plantadeira").dica("Ara a terra e planta até 6 blocos à frente");
        Cinetica.casco(Maq.r(new Ventilador()), "ventil", Mach.ACO, "eixo", "liso", "grade", 0x4A78C8); Blocks.get("ventilador").dica("Sopra tudo. Com água na frente, lava itens; com fogo, assa; com lava, funde");
        Block e = Maq.r(new Esteira()); int bo = Maq.t("est_topo", c -> { com.triolevelup.sementerra.tex.Paint.la(c, com.triolevelup.sementerra.tex.Pal.ramp(0x2A2A32, 5, 0.2f)); for (int y = 0; y < 16; y += 4) c.line(1, y, 14, y, 0xFF3C3C48); }), la = Maq.t("est_lado", c -> Mach.face(c, Mach.LATAO, "liso", 0)); e.tex(la); e.tex[1] = bo; e.tex[2] = e.tex[3] = bo; e.dica("Leva itens e criaturas. Um eixo na lateral move a fileira toda");
        Cinetica.casco(Maq.r(new Braco()), "braco", Mach.LATAO, "liso", "liso", "eixo", 0xD9A94A); Blocks.get("braco_mecanico").dica("Pega itens atrás e entrega na frente. Eixo embaixo");
    }
}
