package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.MenuBau;
import com.triolevelup.sementerra.menu.MenuBigorna;
import com.triolevelup.sementerra.menu.MenuEncantar;
import com.triolevelup.sementerra.menu.MenuInv;
import com.triolevelup.sementerra.menu.MenuLista;
import com.triolevelup.sementerra.menu.Peca;
import com.triolevelup.sementerra.menu.Slot;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Painter;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Dimension;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Blocos com função: bancadas, fornalhas, baús, camas, encantamento, poções, laboratório de DNA, portais. */
public final class Stations {
    private Stations() {}
    static int t(String n, Painter p) { return Blocks.t(n, p); }
    static int a(int c) { return 0xFF000000 | c; }

    // ------------------------------------------------------------------ bases
    /** Bloco com entidade e menu. */
    public abstract static class ComMenu extends Block {
        protected ComMenu(String k, String n) { super(k, n); }
        @Override public boolean interativo() { return true; }
        @Override public abstract BlockEntity novaEntidade();
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { BlockEntity e = w.be(x, y, z); if (e == null) return false; Menu q = e.menu(p); if (q == null) return false; q.be = e; q.tick(); p.abrir(q); abriu(w, x, y, z, e); return true; }
        protected void abriu(World w, int x, int y, int z, BlockEntity e) {}
        @Override public int leitura(World w, int x, int y, int z, int m) { BlockEntity e = w.be(x, y, z); return e == null || e.inv() == null ? -1 : cheiura(e.inv()); }
    }
    /** Quanto do inventário está ocupado, de 0 a 15 (comparador). */
    public static int cheiura(Inv i) { float s = 0; boolean q = false; for (int k = 0; k < i.size(); k++) { ItemStack v = i.get(k); if (v != null) { q = true; s += v.n / (float) Math.min(v.max(), i.limite()); } } return q ? 1 + (int) (s / i.size() * 14) : 0; }

    /** Estação de receitas em lista. */
    public static final class Mesa extends Block {
        final String est;
        Mesa(String k, String n) { super(k, n); est = k; orient(O_FRENTE4); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { MenuLista q = new MenuLista(p, est, nome); q.rede = new Data().put("t", "lista").put("e", est).put("n", nome); q.em(x, y, z); p.abrir(q); return true; }
    }
    static final class Bancada extends Block {
        Bancada() { super("bancada", "Bancada de Trabalho"); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { MenuInv q = new MenuInv(p, 3, new double[]{x, y, z}); q.rede = new Data().put("t", "bancada"); p.abrir(q); return true; }
    }

    // ------------------------------------------------------------------ fornalhas
    public static final class Forno extends ComMenu {
        final int vel; final String tipo;
        Forno(String k, String n, String tipo, int vel) { super(k, n); this.tipo = tipo; this.vel = vel; orient(O_FRENTE4); }
        @Override public int luz(int m) { return (m & 8) != 0 ? 13 << 8 | 9 << 4 | 4 : 0; }
        @Override public int face(int m, int d) { int f = super.face(m & 7, d); return (m & 8) != 0 && f == tex[2] ? estagios[0] : f; }
        @Override public int giro(int m, int d) { return super.giro(m & 7, d); }
        @Override public BlockEntity novaEntidade() { return new FornoBE(); }
    }
    public static final class FornoBE extends BlockEntity {
        /** 0 entrada, 1 combustível, 2 saída, 3 bônus. */
        public final Inv inv = new Inv(4) { @Override public boolean aceita(int i, ItemStack s) { return i == 0 || i == 1 && s.item.combustivel > 0; } @Override public boolean extrai(int i) { return i >= 2 || i == 1 && get(1) != null && get(1).item.key.equals("balde"); } };
        int queima, queimaMax, prog; float xp;
        @Override public int[] faixa(int lado) { return lado == 1 ? new int[]{0, 1} : new int[]{1, 2}; }
        @Override public Inv inv() { return inv; } @Override public boolean ativa() { return true; }
        private Recipe rec() { ItemStack s = inv.get(0); if (s == null) return null; Forno f = (Forno) bloco; Recipe r = Recipes.processo("fornalha", s); if (r == null) return null; boolean comida = r.sai.item.fome > 0; return f.tipo.equals("alto_forno") && comida || f.tipo.equals("defumador") && !comida ? null : r; }
        private boolean cabe(Recipe r) { ItemStack o = inv.get(2); return o == null || o.igual(r.sai) && o.n + r.sai.n <= o.max(); }
        @Override public void tick() {
            int vel = ((Forno) bloco).vel; Recipe r = rec(); boolean ok = r != null && cabe(r); boolean antes = queima > 0; if (queima > 0) queima -= vel;
            if (queima <= 0 && ok) { ItemStack c = inv.get(1); if (c != null && c.item.combustivel > 0) { queima = queimaMax = c.item.combustivel; String dv = c.item.devolve; c.n--; inv.it[1] = c.n <= 0 ? dv == null ? null : ItemStack.of(dv) : c; marcar(); } }
            if (queima > 0 && ok) { prog += vel; if (prog >= r.tempo) { prog = 0; ItemStack o = inv.get(2); if (o == null) inv.it[2] = r.sai.copy(); else o.n += r.sai.n; if (r.extra != null && w.rng.chance(r.chance)) { ItemStack e = inv.get(3); if (e == null) inv.it[3] = r.extra.copy(); else if (e.igual(r.extra) && e.n < e.max()) e.n += r.extra.n; } ItemStack i = inv.get(0); i.n--; inv.set(0, i); xp += r.xp; marcar(); } } else if (prog > 0) prog = Math.max(0, prog - 2);
            boolean on = queima > 0; if (on != antes) w.porMeta(x, y, z, meta() & 7 | (on ? 8 : 0));
            if (on && w.tempo % 40 == 0) { int f = meta() & 7; w.fx(Fxs.CHAMA, x + 0.5 + Dir.X[f] * 0.55, y + 0.3, z + 0.5 + Dir.Z[f] * 0.55, 2, 0.12f, 0.01f, 0); w.som(Som.FORNALHA, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1); }
        }
        @Override public Menu menu(final Player p) {
            Menu m = new Menu(p) { { slot(new Slot(inv, 0, 56, 17)); slot(new Slot(inv, 1, 56, 53)); slot(new Slot(inv, 2, 112, 35) { @Override public void retirou(Player q, ItemStack s) { if (xp >= 1 && !q.w.cliente) { q.w.xp(q.x, q.y + 0.5, q.z, (int) xp); xp -= (int) xp; } } }.saida()); slot(new Slot(inv, 3, 138, 35).saida()); jogador(8, 84); val = new int[4]; peca(Peca.FOGO, 57, 36, 14, 14).val(0, 1); peca(Peca.SETA, 79, 35, 24, 16).val(2, 3); }
                @Override public void tick() { val[0] = queima; val[1] = Math.max(1, queimaMax); val[2] = prog; Recipe r = rec(); val[3] = r == null ? 200 : r.tempo; } };
            m.titulo = bloco.nome; m.estacao = "fornalha"; return m;
        }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); d.put("q", queima).put("qm", queimaMax).put("p", prog).put("xp", xp); }
        @Override public void carregar(Data d) { inv.ler(d, "i"); queima = d.i("q"); queimaMax = d.i("qm"); prog = d.i("p"); xp = d.f("xp"); }
    }

    // ------------------------------------------------------------------ baús
    public static class Bau extends ComMenu {
        final int col, lin;
        Bau(String k, String n, int c, int l) { super(k, n); col = c; lin = l; }
        @Override public BlockEntity novaEntidade() { return new BauBE(col * lin); }
        @Override protected void abriu(World w, int x, int y, int z, BlockEntity e) { ((BauBE) e).abertos++; ((BauBE) e).confere = 5; e.sincronizar(); w.som(key.equals("barril") ? Som.PORTA_ABRE : Som.BAU_ABRE, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1); }
    }
    public static final class BauBE extends BlockEntity {
        public final Inv inv; public int abertos, confere; public float tampa, pTampa; public String saque = ""; long semente;
        BauBE(int n) { inv = new Inv(n) { @Override public ItemStack get(int i) { sortear(); return super.get(i); } }; }
        /** Baús de estruturas só sorteiam o conteúdo quando alguém abre. */
        public void sortear() { if (saque.isEmpty() || w == null || w.cliente) return; String s = saque; saque = ""; com.triolevelup.sementerra.item.Loot.encher(inv, s, new Rng(semente ^ w.seed, x, y, z)); marcar(); }
        @Override public Inv inv() { return inv; }
        @Override public boolean ativa() { return true; }
        @Override public void tick() { if (abertos > 0 && --confere <= 0) { confere = 5; int n = 0; for (Player p : w.jogadores()) if (p.menu != null && p.menu.be == this) n++; if (n != abertos) { abertos = n; sincronizar(); if (n == 0) w.som(bloco.key.equals("barril") ? Som.PORTA_FECHA : Som.BAU_FECHA, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1); } } }
        @Override public Menu menu(Player p) { sortear(); Bau b = (Bau) bloco; return new MenuBau(p, inv, b.nome, b.col, b.lin); }
        @Override public void animar(float dt) { float a = abertos > 0 ? 1 : 0; tampa += (a - tampa) * Math.min(1, dt * 10); }
        @Override public boolean desenha() { return bloco.shape == Shapes.BAU; }
        @Override public void desenhar(com.triolevelup.sementerra.world.Desenho d) { tampa(d, bloco, meta(), tampa); }
        @Override public Data sync() { return new Data().put("a", abertos); }
        @Override public void lerSync(Data d) { abertos = d.i("a"); }
        @Override public void derramar() { sortear(); super.derramar(); }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); if (!saque.isEmpty()) d.put("saque", saque).put("sem", semente); }
        @Override public void carregar(Data d) { inv.ler(d, "i"); saque = d.s("saque"); semente = d.l("sem"); }
    }
    static void tampa(com.triolevelup.sementerra.world.Desenho d, Block b, int meta, float aberta) { float[] m = d.matriz(); int f = meta & 7; com.triolevelup.sementerra.util.M.ry(m, f == 3 ? 180 : f == 4 ? 90 : f == 5 ? -90 : 0); com.triolevelup.sementerra.util.M.mover(m, 0, 0.125f, 0.4375f); com.triolevelup.sementerra.util.M.rx(m, aberta * (2 - aberta) * 82); com.triolevelup.sementerra.util.M.mover(m, 0, -0.125f, -0.4375f); d.forma(Shapes.TAMPA, b, 2); }
    /** Baú pessoal: cada jogador vê o próprio conteúdo, em qualquer lugar do mundo. */
    static final class Cofre extends Block {
        Cofre() { super("bau_pessoal", "Baú Pessoal"); orient(O_FRENTE4); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { Menu q = new MenuBau(p, p.cofre, nome, 9, 3); q.rede = new Data().put("t", "bau").put("n", nome).put("c", 9).put("l", 3); p.abrir(q); w.som(Som.BAU_ABRE, x + 0.5, y + 0.5, z + 0.5, 0.6f, 0.7f); w.fx(Fxs.PORTAL, x + 0.5, y + 1, z + 0.5, 12, 0.4f, 0.05f, 0); return true; }
    }

    // ------------------------------------------------------------------ cama
    /** Bits 0-1 direção da cabeceira, 2 = metade da cabeceira. */
    public static final class Cama extends Block {
        final boolean sonho;
        Cama(String k, String n, boolean s) { super(k, n); sonho = s; forma(Shapes.CAMA); opacidade = 0; }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { int d = p == null ? 0 : Dir.h(Dir.fromYaw(p.yaw)), e = Dir.H[d]; return w.bloco(x + Dir.X[e], y, z + Dir.Z[e]).substituivel || w.id(x + Dir.X[e], y, z + Dir.Z[e]) == 0 ? d : -1; }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack st) { int e = Dir.H[m & 3]; w.por(x + Dir.X[e], y, z + Dir.Z[e], id, m & 3 | 4, false); }
        private int[] par(int x, int z, int m) { int e = Dir.H[m & 3], s = (m & 4) != 0 ? -1 : 1; return new int[]{x + Dir.X[e] * s, z + Dir.Z[e] * s}; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { int[] o = par(x, z, m); if (w.bloco(o[0], y, o[1]) != this) w.ar(x, y, z); }
        @Override public void drops(World w, int x, int y, int z, int m, ItemStack f, Rng r, List<ItemStack> o) { if ((m & 4) == 0) super.drops(w, x, y, z, m, f, r, o); }
        @Override public void removido(World w, int x, int y, int z, int m) { if ((m & 4) != 0) { int[] o = par(x, z, m); if (w.bloco(o[0], y, o[1]) == this) w.quebrar(o[0], y, o[1], true); } }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { if ((m & 4) == 0) { int[] o = par(x, z, m); x = o[0]; z = o[1]; } p.deitar(x, y, z, sonho); return true; }
        @Override public void pisar(World w, int x, int y, int z, int m, Entity e) { if (e.vy < 0) e.queda = 0; }
    }

    // ------------------------------------------------------------------ encantamento, bigorna, poções
    static final class MesaEnc extends Block {
        MesaEnc() { super("mesa_encantamento", "Mesa de Encantamento"); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { int n = 0; for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) if (Math.abs(i) == 2 || Math.abs(k) == 2) for (int j = 0; j < 2; j++) { String q = w.bloco(x + i, y + j, z + k).key; if (q.equals("estante_magica") || q.endsWith("_estante")) n++; } MenuEncantar q = new MenuEncantar(p, Math.min(15, n)); q.em(x, y, z); p.abrir(q); return true; }
    }
    static final class Bigorna extends Block {
        Bigorna() { super("bigorna", "Bigorna"); orient(O_FRENTE4); gravidade = true; }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { MenuBigorna q = new MenuBigorna(p); q.em(x, y, z); p.abrir(q); return true; }
    }
    static final class Alambique extends ComMenu { Alambique() { super("suporte_pocoes", "Alambique de Poções"); } @Override public BlockEntity novaEntidade() { return new AlambiqueBE(); } }
    public static final class AlambiqueBE extends BlockEntity {
        /** 0-2 frascos, 3 ingrediente, 4 combustível. */
        public final Inv inv = new Inv(5) { @Override public boolean aceita(int i, ItemStack s) { return i < 3 ? s.item.key.equals("frasco_agua") || s.item.key.startsWith("pocao") : i == 4 ? s.item.key.equals("po_brasa") || s.item.key.equals("vara_brasa") : true; } @Override public int limite() { return 64; } @Override public boolean extrai(int i) { return i < 3; } };
        int prog, comb;
        @Override public Inv inv() { return inv; } @Override public boolean ativa() { return true; }
        /** Resultado de um frasco com o ingrediente, ou null. */
        static ItemStack mistura(ItemStack f, ItemStack g) {
            if (f == null || g == null) return null; String k = g.item.key; if (f.item.key.equals("frasco_agua")) { for (int i = 0; i < Tools.POCOES.length; i++) if (Tools.POCOES[i][3].equals(k)) return Tools.pocao(i, 0, false); return null; }
            if (f.tag == null) return null; int t = f.tag.i("p"), m = f.tag.i("m"); boolean ar = f.item.key.equals("pocao_arremesso"); if (k.equals("rubrita") && m == 0 && (Integer) Tools.POCOES[t][1] >= 0) return Tools.pocao(t, 1, ar); if (k.equals("po_brasalume") && m == 0) return Tools.pocao(t, 2, ar); if (k.equals("polvora") && !ar) return Tools.pocao(t, m, true); return null;
        }
        @Override public void tick() {
            if (comb <= 0 && inv.get(4) != null) { comb = inv.get(4).item.key.equals("vara_brasa") ? 40 : 20; ItemStack c = inv.get(4); c.n--; inv.set(4, c); marcar(); }
            boolean ok = false; ItemStack g = inv.get(3); for (int i = 0; i < 3 && !ok; i++) ok = mistura(inv.get(i), g) != null; if (!ok || comb <= 0) { prog = 0; return; }
            if (prog % 40 == 0) w.som(Som.POCAO, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.2f); if (prog % 10 == 0) w.fx(Fxs.VAPOR, x + 0.5, y + 0.9, z + 0.5, 1, 0.1f, 0.02f, 0);
            if (++prog >= 300) { prog = 0; comb--; for (int i = 0; i < 3; i++) { ItemStack r = mistura(inv.get(i), g); if (r != null) inv.set(i, r); } g.n--; inv.set(3, g); w.som(Som.POCAO, x + 0.5, y + 0.5, z + 0.5, 1, 1); marcar(); }
        }
        @Override public Menu menu(Player p) { Menu m = new Menu(p) { { for (int i = 0; i < 3; i++) slot(new Slot(inv, i, 56 + i * 23, i == 1 ? 58 : 51)); slot(new Slot(inv, 3, 79, 17)); slot(new Slot(inv, 4, 17, 17)); jogador(8, 84); val = new int[3]; peca(Peca.SETA, 100, 17, 24, 16).val(0, 1); peca(Peca.BARRA, 14, 38, 24, 6).val(2, -1).cor(0xF0A020); }
                @Override public void tick() { val[0] = prog; val[1] = 300; val[2] = comb * 100 / 40; } }; m.titulo = bloco.nome; m.estacao = "pocao"; return m; }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); d.put("p", prog).put("c", comb); }
        @Override public void carregar(Data d) { inv.ler(d, "i"); prog = d.i("p"); comb = d.i("c"); }
    }
    static final class Caldeirao extends Block {
        Caldeirao() { super("caldeirao", "Caldeirão"); }
        @Override public boolean interativo() { return true; }
        @Override public int leitura(World w, int x, int y, int z, int m) { return m * 5; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { ItemStack s = p.naMao(); if (s == null) return false; String k = s.item.key;
            if (k.equals("balde_agua") && m < 3) { w.porMetaAviso(x, y, z, 3); troca(p, s, "balde"); w.som(Som.BALDE, x, y, z, 0.8f, 0.8f); return true; } if (k.equals("balde") && m == 3) { w.porMetaAviso(x, y, z, 0); troca(p, s, "balde_agua"); w.som(Som.BALDE, x, y, z, 0.8f, 1); return true; } if (k.equals("frasco") && m > 0) { w.porMetaAviso(x, y, z, m - 1); troca(p, s, "frasco_agua"); w.som(Som.AGUA, x, y, z, 0.6f, 1.4f); return true; } if (k.equals("frasco_agua") && m < 3) { w.porMetaAviso(x, y, z, m + 1); troca(p, s, "frasco"); return true; }
            if (m > 0 && k.startsWith("po_") && Blocks.achar(k.replaceFirst("po_", "concreto_")) != null) { p.dar(ItemStack.of(k.replaceFirst("po_", "concreto_"), s.n)); if (!p.criativo()) p.inv.set(p.mao, null); return true; } return false; }
        private static void troca(Player p, ItemStack s, String n) { if (p.criativo()) return; s.n--; if (s.n <= 0) p.inv.set(p.mao, ItemStack.of(n)); else p.dar(ItemStack.of(n)); }
        @Override public void sorteio(World w, int x, int y, int z, int m, Rng r) { if (m < 3 && w.chove(x, y + 1, z)) w.porMetaAviso(x, y, z, m + 1); }
    }

    // ------------------------------------------------------------------ música, sino, gerador de monstros
    public static final class Vitrola extends Block {
        Vitrola() { super("vitrola", "Vitrola"); }
        @Override public BlockEntity novaEntidade() { return new VitrolaBE(); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { VitrolaBE e = (VitrolaBE) w.be(x, y, z); if (e == null) return false; if (e.disco >= 0) { w.soltar(ItemStack.of("disco_" + e.disco), x + 0.5, y + 1.1, z + 0.5); e.tocar(-1); return true; } ItemStack s = p.naMao(); if (s == null || !s.item.key.startsWith("disco_")) return false; e.tocar(Integer.parseInt(s.item.key.substring(6))); p.gastarMao(s); w.aviso(null, "Tocando: " + s.item.nome.replace("Disco: ", "")); return true; }
        @Override public int leitura(World w, int x, int y, int z, int m) { VitrolaBE e = (VitrolaBE) w.be(x, y, z); return e == null ? 0 : e.disco + 1; }
    }
    public static final class VitrolaBE extends BlockEntity {
        public int disco = -1;
        void tocar(int d) { disco = d; marcar(); sincronizar(); w.avisarVizinhos(x, y, z); }
        @Override public boolean ativa() { return true; }
        @Override public void tick() { if (disco >= 0 && w.tempo % 14 == 0) w.fx(Fxs.NOTA, x + 0.5, y + 1.2, z + 0.5, 1, 0.2f, 0.05f, w.rng.nextInt(24)); }
        @Override public Data sync() { return new Data().put("d", disco); } @Override public void lerSync(Data d) { disco = d.i("d", -1); }
        @Override public void salvar(Data d) { d.put("d", disco); } @Override public void carregar(Data d) { disco = d.i("d", -1); }
        @Override public void derramar() { if (disco >= 0) w.soltar(ItemStack.of("disco_" + disco), x + 0.5, y + 0.5, z + 0.5); }
    }
    static final class Sino extends Block {
        Sino() { super("sino", "Sino"); orient(O_FRENTE4); }
        @Override public boolean interativo() { return true; }
        void tocar(World w, int x, int y, int z) { w.som(Som.SINO, x + 0.5, y + 0.5, z + 0.5, 2.5f, 1); for (Entity e : w.perto(x, y, z, 32, null)) if (e instanceof Mob) { Mob m = (Mob) e; if (m.indole == Species.HOSTIL && !m.ehChefe()) m.efeito(com.triolevelup.sementerra.entity.Fx.BRILHO, 100, 0); else if (m.esp == Species.ALDEAO && m.casaY >= 0) m.destino(m.casaX + 0.5, m.casaY, m.casaZ + 0.5); } }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { tocar(w, x, y, z); return true; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { boolean l = w.ligado(x, y, z); if (l != ((m & 8) != 0)) { w.porMeta(x, y, z, m & 7 | (l ? 8 : 0)); if (l) tocar(w, x, y, z); } }
    }
    static final class Gerador extends Block {
        Gerador() { super("spawner", "Gerador de Monstros"); vazado(RECORTE); }
        @Override public BlockEntity novaEntidade() { return new GeradorBE(); }
        @Override public void drops(World w, int x, int y, int z, int m, ItemStack f, Rng r, List<ItemStack> o) { w.xp(x + 0.5, y + 0.5, z + 0.5, 15 + r.nextInt(29)); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { ItemStack s = p.naMao(); if (s == null || !s.item.key.startsWith("ovo_") || !p.criativo()) return false; GeradorBE e = (GeradorBE) w.be(x, y, z); e.esp = s.item.key.substring(4); e.sincronizar(); e.marcar(); return true; }
        @Override public boolean interativo() { return true; }
    }
    public static final class GeradorBE extends BlockEntity {
        public String esp = "zumbi"; public int espera = 100; public float giro; public Mob mini;
        @Override public boolean ativa() { return true; }
        @Override public void tick() {
            if (w.tempo % 5 != 0) return; if (w.jogadorPerto(x + 0.5, y + 0.5, z + 0.5, 16) == null) return; w.fx(Fxs.CHAMA, x + 0.5, y + 0.5, z + 0.5, 1, 0.5f, 0.01f, 0); espera -= 5; if (espera > 0 || Species.achar(esp) == null) return; espera = 200 + w.rng.nextInt(500); int n = 0; for (Entity e : w.perto(x, y, z, 9, null)) if (e instanceof Mob && ((Mob) e).esp.key.equals(esp)) n++; if (n >= 6) return;
            for (int i = 0; i < 4; i++) { Mob m = Species.criar(esp); double X = x + 0.5 + w.rng.gauss() * 2.5, Z = z + 0.5 + w.rng.gauss() * 2.5; int Y = y + w.rng.range(-1, 1); if (!w.livre(X - m.larg / 2, Y, Z - m.larg / 2, X + m.larg / 2, Y + m.alt, Z + m.larg / 2) || w.luzTotal(Mth.floor(X), Y, Mth.floor(Z)) > 9 && m.indole == Species.HOSTIL && w.dim.id == 0) continue; m.pos(X, Y, Z); m.yaw = w.rng.nextFloat() * 360; w.nascer(m); w.fx(Fxs.CHAMA, X, Y + 0.7, Z, 12, 0.4f, 0.03f, 0); }
        }
        @Override public void animar(float dt) { giro += dt * 160; }
        @Override public boolean desenha() { return true; }
        @Override public void desenhar(com.triolevelup.sementerra.world.Desenho d) { float[] m = d.matriz(); com.triolevelup.sementerra.util.M.mover(m, 0, -0.42f, 0); com.triolevelup.sementerra.util.M.ry(m, giro % 360); com.triolevelup.sementerra.util.M.rx(m, -18); d.criatura(esp, 0, 0.62f); }
        @Override public Data sync() { return new Data().put("e", esp); } @Override public void lerSync(Data d) { esp = d.s("e"); mini = null; }
        @Override public void salvar(Data d) { d.put("e", esp).put("t", espera); } @Override public void carregar(Data d) { esp = d.s("e", "zumbi"); espera = d.i("t", 100); }
    }

    // ------------------------------------------------------------------ laboratório de DNA
    static final class Sequenciador extends ComMenu { Sequenciador() { super("sequenciador", "Sequenciador de DNA"); orient(O_FRENTE4); } @Override public BlockEntity novaEntidade() { return new SequenciadorBE(); } }
    /** Cruza duas amostras usando essência; botões ajustam a taxa de mutação e travam o tamanho. */
    public static final class SequenciadorBE extends BlockEntity {
        public final Inv inv = new Inv(4) { @Override public boolean aceita(int i, ItemStack s) { return i < 2 ? s.item.key.equals("dna") : i == 2 && s.item.key.equals("essencia"); } @Override public boolean extrai(int i) { return i == 3; } }; int prog, mut = 1;
        static final float[] MUT = {0, 0.08f, 0.3f, 0.7f}; static final String[] NM = {"Mutação: nenhuma", "Mutação: baixa", "Mutação: alta", "Mutação: extrema"};
        @Override public Inv inv() { return inv; } @Override public boolean ativa() { return true; }
        @Override public void tick() { ItemStack a = inv.get(0), b = inv.get(1), e = inv.get(2); if (a == null || b == null || e == null || a.tag == null || b.tag == null || inv.get(3) != null) { prog = 0; return; } if (prog % 20 == 0) { w.som(Som.MAQUINA, x + 0.5, y + 0.5, z + 0.5, 0.3f, 1.6f); w.fx(Fxs.MAGIA, x + 0.5, y + 1, z + 0.5, 3, 0.2f, 0.04f, 0x60F0A0); } if (++prog < 160) return; prog = 0; ItemStack r = ItemStack.of("dna"); r.tag().put("dna", Genome.cruzar(a.tag.l("dna"), b.tag.l("dna"), w.rng, MUT[mut])); inv.set(3, r); e.n--; inv.set(2, e); marcar(); w.som(Som.ACHOU, x + 0.5, y + 0.5, z + 0.5, 0.7f, 1.2f); }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 0) mut = (mut + 1) % 4; }
        @Override public Menu menu(Player p) { Menu m = new Menu(p) { { slot(new Slot(inv, 0, 26, 20)); slot(new Slot(inv, 1, 62, 20)); slot(new Slot(inv, 2, 44, 46)); slot(new Slot(inv, 3, 124, 33).saida()); jogador(8, 84); val = new int[3]; peca(Peca.SETA, 88, 33, 24, 16).val(0, 1); peca(Peca.BOTAO, 72, 60, 98, 14).val(2, -1).ops(NM).acao(0); } @Override public void tick() { val[0] = prog; val[1] = 160; val[2] = mut; } }; m.titulo = bloco.nome; return m; }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); d.put("m", mut); } @Override public void carregar(Data d) { inv.ler(d, "i"); mut = d.i("m", 1) & 3; }
    }
    static final class Incubadora extends ComMenu { Incubadora() { super("incubadora", "Incubadora"); orient(O_FRENTE4); } @Override public int luz(int m) { return (m & 8) != 0 ? 12 << 8 | 9 << 4 | 4 : 0; } @Override public int face(int m, int d) { int f = super.face(m & 7, d); return (m & 8) != 0 && f == tex[2] ? estagios[0] : f; } @Override public int giro(int m, int d) { return super.giro(m & 7, d); } @Override public BlockEntity novaEntidade() { return new IncubadoraBE(); } }
    /** DNA + ovo + essência = ovo-semente dócil. */
    public static final class IncubadoraBE extends BlockEntity {
        public final Inv inv = new Inv(4) { @Override public boolean aceita(int i, ItemStack s) { return i == 0 ? s.item.key.equals("dna") : i == 1 ? s.item.key.equals("ovo") : i == 2 && s.item.key.equals("essencia"); } @Override public boolean extrai(int i) { return i == 3; } }; int prog;
        @Override public Inv inv() { return inv; } @Override public boolean ativa() { return true; }
        @Override public void tick() { ItemStack a = inv.get(0), b = inv.get(1), e = inv.get(2); boolean ok = a != null && a.tag != null && b != null && e != null && inv.get(3) == null; if (ok != ((meta() & 8) != 0)) w.porMeta(x, y, z, meta() & 7 | (ok ? 8 : 0)); if (!ok) { prog = 0; return; } if (prog % 30 == 0) w.fx(Fxs.CORACAO, x + 0.5, y + 1.1, z + 0.5, 1, 0.2f, 0.02f, 0); if (++prog < 400) return; prog = 0; ItemStack r = ItemStack.of("ovo_dna"); r.tag().put("dna", a.tag.l("dna")).put("filhote", true).put("manso", Genome.indole(a.tag.l("dna")) < 3); inv.set(3, r); b.n--; inv.set(1, b); e.n--; inv.set(2, e); marcar(); w.som(Som.ACHOU, x + 0.5, y + 0.5, z + 0.5, 0.7f, 1.4f); }
        @Override public Menu menu(Player p) { Menu m = new Menu(p) { { slot(new Slot(inv, 0, 30, 20)); slot(new Slot(inv, 1, 30, 40)); slot(new Slot(inv, 2, 52, 30)); slot(new Slot(inv, 3, 124, 30).saida()); jogador(8, 84); val = new int[2]; peca(Peca.SETA, 84, 30, 24, 16).val(0, 1); peca(Peca.TEXTO, 8, 62, 160, 10).txt("DNA + ovo + essência = criatura dócil"); } @Override public void tick() { val[0] = prog; val[1] = 400; } }; m.titulo = bloco.nome; return m; }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); d.put("p", prog); } @Override public void carregar(Data d) { inv.ler(d, "i"); prog = d.i("p"); }
    }

    // ------------------------------------------------------------------ portais
    /** Véu de portal: leva à dimensão indicada. */
    public static final class Portal extends Block {
        public final int dim; final String quadro; public final int cor;
        Portal(String k, String n, int dim, String quadro, int cor) { super(k, n); this.dim = dim; this.quadro = quadro; this.cor = cor; forma(Shapes.PORTAL).vazado(TRANSLUCIDO).semColisao().d(-1, 60000).som(Mat.VIDRO).solta(""); luz(Math.max(3, (cor >> 16 & 255) / 18), Math.max(3, (cor >> 8 & 255) / 18), Math.max(3, (cor & 255) / 18)); sorteado = true; }
        @Override public BlockEntity novaEntidade() { return dim >= Dimension.SEMENTE ? new PortalBE() : null; }
        @Override public void tocar(World w, int x, int y, int z, int m, Entity e) { if (w.cliente) return; int d = dim; if (dim >= Dimension.SEMENTE) { BlockEntity b = w.be(x, y, z); if (!(b instanceof PortalBE)) return; d = ((PortalBE) b).alvo; } w.atravessar(e, d, x, y, z); }
        @Override public void vizinho(World w, int x, int y, int z, int m) {
            if (quadro == null) return; Block q = Blocks.get(quadro); int[][] l = m == 1 ? new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}} : m == 2 ? new int[][]{{0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}} : new int[][]{{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
            for (int[] o : l) { Block b = w.bloco(x + o[0], y + o[1], z + o[2]); if (b != this && b != q) { w.som(Som.VIDRO, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1); w.ar(x, y, z); return; } }
        }
        @Override public void sorteio(World w, int x, int y, int z, int m, Rng r) { w.som(Som.PORTAL, x + 0.5, y + 0.5, z + 0.5, 0.35f, 0.8f + r.nextFloat() * 0.4f); }
        @Override public void contorno(BlockView w, int x, int y, int z, int m, BoxList o) {}
    }
    public static final class PortalBE extends BlockEntity { public int alvo = Dimension.SEMENTE; @Override public void salvar(Data d) { d.put("a", alvo); } @Override public void carregar(Data d) { alvo = d.i("a", Dimension.SEMENTE); } }

    /** Procura uma moldura retangular vertical do bloco q em volta de (x,y,z) e acende o portal. */
    public static boolean tentarPortal(World w, int x, int y, int z, Block q, Block portal) {
        for (int eixo = 1; eixo <= 2; eixo++) {
            int ax = eixo == 1 ? 1 : 0, az = 1 - ax; int y0 = y; while (y0 > 1 && y - y0 < 22 && vazio(w, x, y0 - 1, z, portal)) y0--; if (w.bloco(x, y0 - 1, z) != q) continue; int e = 0; while (e < 22 && vazio(w, x - ax * (e + 1), y0, z - az * (e + 1), portal)) e++; int x0 = x - ax * e, z0 = z - az * e, l = 0; while (l < 22 && vazio(w, x0 + ax * l, y0, z0 + az * l, portal)) l++; int h = 0; while (h < 22 && vazio(w, x0, y0 + h, z0, portal)) h++; if (l < 2 || h < 3 || l > 21 || h > 21) continue;
            boolean ok = true; for (int i = 0; i < l && ok; i++) { ok = w.bloco(x0 + ax * i, y0 - 1, z0 + az * i) == q && w.bloco(x0 + ax * i, y0 + h, z0 + az * i) == q; for (int j = 0; j < h && ok; j++) ok = vazio(w, x0 + ax * i, y0 + j, z0 + az * i, portal); } for (int j = 0; j < h && ok; j++) ok = w.bloco(x0 - ax, y0 + j, z0 - az) == q && w.bloco(x0 + ax * l, y0 + j, z0 + az * l) == q; if (!ok) continue;
            for (int i = 0; i < l; i++) for (int j = 0; j < h; j++) w.por(x0 + ax * i, y0 + j, z0 + az * i, portal.id, eixo, false); w.som(Som.PORTAL, x + 0.5, y + 0.5, z + 0.5, 1.5f, 1); w.fx(Fxs.PORTAL, x + 0.5, y + 1, z + 0.5, 40, 1, 0.1f, 0); return true;
        } return false;
    }
    private static boolean vazio(World w, int x, int y, int z, Block p) { Block b = w.bloco(x, y, z); return b.ar() || b == Blocks.FOGO || b == p; }
    public static boolean acenderPortal(World w, int x, int y, int z) { return tentarPortal(w, x, y, z, Blocks.OBSIDIANA, Blocks.get("portal_abismo")); }

    /** Cristal no alto dos pilares do Vazio: cura o dragão até ser destruído (e explode). */
    static final class VigiaCristal extends Block {
        VigiaCristal() { super("cristal_vigia", "Cristal Vigia"); d(0.8f, 1).som(Mat.VIDRO).luz(15, 8, 14).solta("").vazado(TRANSLUCIDO).forma(new Shapes.Caixas(Shapes.cx(3, 1, 3, 13, 13, 13), Shapes.cx(5, 13, 5, 11, 16, 11), Shapes.cx(1, 0, 1, 15, 1, 15))); }
        @Override public void removido(World w, int x, int y, int z, int m) { if (!w.cliente) { w.som(Som.VIDRO, x + 0.5, y + 0.5, z + 0.5, 2, 0.6f); w.explodir(null, x + 0.5, y + 0.5, z + 0.5, 3, false); } }
    }

    /** Moldura do portal do Vazio: recebe um Olho-Guia; doze olhos acendem o centro. Meta: 0-3 direção, bit 3 = com olho. */
    static final class Moldura extends Block {
        Moldura() { super("moldura_vazio", "Moldura do Portal do Vazio"); orient(O_FRENTE4); }
        @Override public boolean interativo() { return true; }
        @Override public int luz(int m) { return (m & 8) != 0 ? 4 << 8 | 9 << 4 | 7 : 0; }
        @Override public int face(int m, int d) { return d == 1 && (m & 8) != 0 ? estagios[0] : super.face(m & 7, d); }
        @Override public int giro(int m, int d) { return super.giro(m & 7, d); }
        @Override public int leitura(World w, int x, int y, int z, int m) { return (m & 8) != 0 ? 15 : 0; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) {
            ItemStack s = p.naMao(); if (s == null || !s.item.key.equals("olho_guia") || (m & 8) != 0) return false; p.gastarMao(s); w.porMeta(x, y, z, m | 8); w.som(Som.ENCANTAR, x + 0.5, y + 1, z + 0.5, 1, 0.8f); w.fx(Fxs.PORTAL, x + 0.5, y + 1, z + 0.5, 16, 0.3f, 0.05f, 0);
            for (int cx = x - 3; cx <= x + 3; cx++) for (int cz = z - 3; cz <= z + 3; cz++) if (anel(w, cx, y, cz)) { for (int i = -1; i <= 1; i++) for (int k = -1; k <= 1; k++) w.por(cx + i, y, cz + k, Blocks.get("portal_vazio").id, 0, false); w.som(Som.TROVAO, cx, y, cz, 3, 0.5f); w.aviso(null, "O portal do Vazio Estelar se abriu!"); return true; } return true;
        }
        private boolean anel(World w, int cx, int y, int cz) { for (int i = -1; i <= 1; i++) if (!ok(w, cx + i, y, cz - 2) || !ok(w, cx + i, y, cz + 2) || !ok(w, cx - 2, y, cz + i) || !ok(w, cx + 2, y, cz + i)) return false; return true; }
        private boolean ok(World w, int x, int y, int z) { return w.bloco(x, y, z) == this && (w.meta(x, y, z) & 8) != 0; }
    }
    /** Arco das Sementes: consome uma Semente Primordial e abre um portal para a dimensão do nome digitado. */
    static final class Arco extends ComMenu { Arco() { super("arco_sementes", "Arco das Sementes"); } @Override public BlockEntity novaEntidade() { return new ArcoBE(); } }
    public static final class ArcoBE extends BlockEntity {
        public String nome = ""; public int alvo;
        @Override public void acao(Player p, int a, int v, String t) {
            if (a == 0) { nome = t == null ? "" : t.length() > 24 ? t.substring(0, 24) : t; return; } if (a != 1) return; int n; try { n = Integer.parseInt(nome.trim()); } catch (NumberFormatException e) { n = (int) (Rng.hash(nome.trim().toLowerCase()) & 0x3FFFFFFF); } if (nome.trim().isEmpty()) n = w.rng.nextInt(1000000); n = Math.abs(n) % 1000000000; if (!p.criativo()) { boolean tem = false; for (int i = 0; i < 36 && !tem; i++) { ItemStack s = p.inv.get(i); if (s != null && s.item.key.equals("semente_primordial")) { s.n--; p.inv.set(i, s); tem = true; } } if (!tem) { p.msg("É preciso uma Semente Primordial"); w.som(Som.ERRO, x, y, z, 0.6f, 1); return; } }
            alvo = Dimension.SEMENTE + n; Block pt = Blocks.get("portal_semente"); for (int i = -1; i <= 1; i++) for (int j = 1; j <= 3; j++) if (w.bloco(x + i, y + j, z).substituivel || w.id(x + i, y + j, z) == 0 || w.bloco(x + i, y + j, z) == pt) { w.ar(x + i, y + j, z); w.por(x + i, y + j, z, pt.id, 1, false); BlockEntity b = w.be(x + i, y + j, z); if (b instanceof PortalBE) ((PortalBE) b).alvo = alvo; }
            w.som(Som.PORTAL, x + 0.5, y + 2, z + 0.5, 2, 1.2f); w.fx(Fxs.PORTAL, x + 0.5, y + 2, z + 0.5, 60, 1.2f, 0.1f, 0); w.aviso(null, "O Arco abriu caminho para " + Dimension.get(alvo).nome); marcar(); p.fechar();
        }
        @Override public Menu menu(Player p) { Menu m = new Menu(p) { { alt = 100; peca(Peca.TEXTO, 8, 20, 160, 10).txt("Escreva um nome ou número:"); peca(Peca.CAMPO, 8, 32, 160, 16).acao(0); peca(Peca.BOTAO, 28, 56, 120, 18).txt("Abrir portal").acao(1); peca(Peca.TEXTO, 8, 78, 160, 10).txt("Cada nome é uma dimensão diferente"); } }; m.titulo = bloco.nome; return m; }
        @Override public void salvar(Data d) { d.put("n", nome).put("a", alvo); } @Override public void carregar(Data d) { nome = d.s("n"); alvo = d.i("a"); }
    }

    // ------------------------------------------------------------------ registro
    private static <T extends Block> T r(T b) { return Blocks.reg(b); }
    private static void mesa(String k, String n, int casco, String topo, String frente, String lado, int cor, float dur, int som, String dica) { r(new Mesa(k, n)).tex(t(k + "_topo", c -> Mach.face(c, casco, topo, cor)), t(k + "_base", c -> Mach.face(c, casco, "liso", cor)), t(k + "_frente", c -> Mach.face(c, casco, frente, cor)), t(k + "_lado", c -> Mach.face(c, casco, lado, cor)), t(k + "_lado", null)).d(dur, dur * 2).f(som == Mat.MADEIRA ? Tool.MACHADO : Tool.PICARETA, 0).som(som).aba(Blocks.A_DECOR).fam("estacao").dica(dica); }

    static void registrar() {
        final int[] cv = Pal.ramp(0xA8804C, 5, 0.22f);
        r(new Bancada()).tex(t("bancada_topo", c -> { Paint.tabuas(c, cv); c.frame(0, 0, 15, 15, 0xFF5E3E1E); c.line(5, 1, 5, 14, 0xFF6A4826); c.line(10, 1, 10, 14, 0xFF6A4826); c.line(1, 5, 14, 5, 0xFF6A4826); c.line(1, 10, 14, 10, 0xFF6A4826); }), t("carvalho_tabuas", null), t("bancada_frente", c -> { Paint.tabuas(c, cv); c.rect(0, 0, 15, 2, 0xFF6A4826); c.line(3, 5, 3, 12, 0xFFB8BEC8); c.rect(2, 5, 5, 6, 0xFF8A9098); c.line(11, 5, 11, 12, 0xFF7A5230); c.rect(9, 5, 13, 7, 0xFFB8BEC8); }), t("bancada_lado", c -> { Paint.tabuas(c, cv); c.rect(0, 0, 15, 2, 0xFF6A4826); c.rect(4, 6, 11, 7, 0xFF8A9098); for (int i = 4; i < 12; i += 2) c.set(i, 8, 0xFFB8BEC8); c.rect(2, 5, 3, 8, 0xFF5A3A1A); }), t("bancada_lado", null)).d(2.5f).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(Blocks.A_DECOR).comb(300).fam("estacao").dica("Receitas de 3×3");
        String[][] fo = {{"fornalha", "Fornalha", "1", "0"}, {"alto_forno", "Alto-Forno", "2", "3"}, {"defumador", "Defumador", "2", "1"}};
        for (String[] f : fo) { final int casco = Integer.parseInt(f[3]); Forno b = r(new Forno(f[0], f[1], f[0], Integer.parseInt(f[2]))); b.tex(t(f[0] + "_topo", c -> Mach.face(c, casco, casco == 0 ? "liso" : "grade", 0x888888)), t(f[0] + "_topo", null), t(f[0] + "_frente", c -> Mach.face(c, casco, "forno", 0x888888)), t(f[0] + "_lado", c -> Mach.face(c, casco, "liso", 0x888888)), t(f[0] + "_lado", null)).d(3.5f).f(casco == 1 ? Tool.MACHADO : Tool.PICARETA, casco == 1 ? 0 : 1).som(casco == 1 ? Mat.MADEIRA : casco == 3 ? Mat.METAL : Mat.PEDRA).aba(Blocks.A_DECOR).fam("estacao"); b.estagios = new int[]{t(f[0] + "_acesa", c -> Mach.face(c, casco, "forno_on", 0xFFA030))}; }
        Blocks.get("alto_forno").dica("Derrete minérios duas vezes mais rápido"); Blocks.get("defumador").dica("Assa comidas duas vezes mais rápido");
        mesa("forja", "Forja", Mach.PEDRA, "forno_on", "forno_on", "liso", 0xFF8A20, 3.5f, Mat.PEDRA, "Armas e armaduras pesadas"); mesa("tear", "Tear", Mach.MADEIRA, "listras", "listras", "liso", 0xE8E0D0, 2, Mat.MADEIRA, "Roupas de couro e tecido, tapetes e velas de barco"); mesa("cortador", "Cortador de Pedra", Mach.PEDRA, "serra", "liso", "liso", 0xD0D6DE, 3.5f, Mat.PEDRA, "Corta pedras em tijolos, pilares, escadas...");
        mesa("altar", "Altar de Infusão", Mach.ARCANO, "runa", "runa", "runa", 0xB070FF, 5, Mat.PEDRA, "Itens arcanos, cajados e forja estelar"); mesa("ferreiro", "Mesa de Ferraria", Mach.ACO, "cruz", "medidor", "liso", 0xE0A030, 3, Mat.METAL, "Aprimora equipamentos com metais dimensionais"); mesa("montadora", "Montadora", Mach.ACO, "hexa", "tela", "led", 0x40D0F0, 4, Mat.METAL, "Circuitos, motores e engenhocas elétricas"); mesa("fogao", "Fogão a Lenha", Mach.COBRE, "grade", "forno_on", "liso", 0xFFA030, 3, Mat.PEDRA, "Pratos que dão efeitos");
        final int[] m2 = Pal.ramp(0x5A3A6A, 5, 0.25f); b("estante_magica", "Estante Mágica").tex(t("carvalho_escuro_tabuas", null), t("carvalho_escuro_tabuas", null), t("estante_magica", c -> { Paint.estante(c, m2); for (int i = 0; i < 6; i++) c.set(2 + c.r.nextInt(12), 2 + c.r.nextInt(12), 0xFFE0A0FF); })).d(1.5f).f(Tool.MACHADO, 0).som(Mat.MADEIRA).luz(3, 1, 4).aba(Blocks.A_DECOR).comb(300);
        MesaEnc me = r(new MesaEnc()); me.tex(t("mesa_enc_topo", c -> { Paint.obsidiana(c, Pal.ramp(0x2A1F3E, 5, 0.3f), 0x8A5AD0); c.rect(3, 3, 12, 12, 0xFFA02838); c.frame(3, 3, 12, 12, 0xFFE0B040); c.rect(6, 6, 9, 9, 0xFFF0D870); }), t("obsidiana", null), t("mesa_enc_lado", c -> { Paint.obsidiana(c, Pal.ramp(0x2A1F3E, 5, 0.3f), 0x8A5AD0); c.rect(0, 3, 15, 5, 0xFFA02838); c.line(0, 5, 15, 5, 0xFFE0B040); for (int i = 0; i < 4; i++) c.set(2 + i * 4, 9 + (i & 1) * 2, 0xFF60E8F0); })).forma(new Shapes.Altura(12)).opac(0).d(5, 1200).f(Tool.PICARETA, 1).luz(6, 3, 9).aba(Blocks.A_DECOR).fam("estacao").dica("Cerque com estantes para mais poder");
        r(new Bigorna()).tex(t("bigorna", c -> { Paint.metal(c, Pal.ramp(0x4A4C54, 5, 0.25f)); })).forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 4, 14), Shapes.cx(4, 4, 3, 12, 5, 13), Shapes.cx(6, 5, 4, 10, 10, 12), Shapes.cx(3, 10, 0, 13, 16, 16))).opac(0).d(5, 1200).f(Tool.PICARETA, 1).som(Mat.METAL).aba(Blocks.A_DECOR).fam("estacao").dica("Conserta, combina e renomeia");
        r(new Alambique()).tex(t("alambique", c -> { Paint.pedra(c, Pal.ramp(0x7A7C80, 5, 0.2f)); }), t("alambique", null), t("alambique_haste", c -> { c.fill(0xFFF0B030); for (int i = 0; i < 16; i += 3) c.line(0, i, 15, i, 0xFFC88410); })).forma(new Shapes.Caixas(Shapes.cx(1, 0, 1, 15, 2, 15, 0), Shapes.cx(7, 2, 7, 9, 14, 9, 2), Shapes.cx(2, 9, 7, 14, 10, 9, 2))).opac(0).luz(3, 2, 0).d(0.5f).f(Tool.PICARETA, 0).aba(Blocks.A_DECOR).fam("estacao").dica("Frasco de água + ingrediente");
        Caldeirao cd = r(new Caldeirao()); cd.tex(t("caldeirao", c -> Paint.metal(c, Pal.ramp(0x43454C, 5, 0.25f)))).forma(new Shapes.Caixas(Shapes.cx(0, 3, 0, 16, 5, 16), Shapes.cx(0, 3, 0, 2, 16, 16), Shapes.cx(14, 3, 0, 16, 16, 16), Shapes.cx(2, 3, 0, 14, 16, 2), Shapes.cx(2, 3, 14, 14, 16, 16), Shapes.cx(0, 0, 0, 4, 3, 4), Shapes.cx(12, 0, 0, 16, 3, 4), Shapes.cx(0, 0, 12, 4, 3, 16), Shapes.cx(12, 0, 12, 16, 3, 16))).opac(0).d(2).f(Tool.PICARETA, 1).som(Mat.METAL).aba(Blocks.A_DECOR).sorteia();
        // baús
        Object[][] bs = {{"bau", "Baú", 9, 3, 0xA8742E, 0x5A3A1A, Mat.MADEIRA}, {"bau_ferro", "Baú de Ferro", 9, 6, 0xC8CCD4, 0x7A8090, Mat.METAL}, {"bau_ouro", "Baú de Ouro", 12, 6, 0xF0C840, 0xA07818, Mat.METAL}, {"bau_diamante", "Baú de Diamante", 12, 9, 0x6AE8E0, 0x2A8A90, Mat.METAL}};
        for (Object[] q : bs) { final int c1 = (Integer) q[4], c2 = (Integer) q[5]; final String k = (String) q[0]; r(new Bau(k, (String) q[1], (Integer) q[2], (Integer) q[3])).tex(t(k + "_topo", c -> bau(c, c1, c2, 0)), t(k + "_topo", null), t(k + "_frente", c -> bau(c, c1, c2, 2)), t(k + "_lado", c -> bau(c, c1, c2, 1)), t(k + "_lado", null)).orient(Block.O_FRENTE4).forma(Shapes.BAU).opac(0).d(2.5f).f((Integer) q[6] == Mat.MADEIRA ? Tool.MACHADO : Tool.PICARETA, 0).som((Integer) q[6]).aba(Blocks.A_DECOR).fam("bau").dica((Integer) q[2] * (Integer) q[3] + " espaços"); }
        r(new Bau("barril", "Barril", 9, 3)).tex(t("barril_topo", c -> { Paint.aneis(c, Pal.ramp(0x6A4A26, 5, 0.2f), Pal.ramp(0x9A7240, 5, 0.2f)); c.rect(5, 5, 10, 10, 0xFF4A3218); }), t("barril_base", c -> Paint.aneis(c, Pal.ramp(0x6A4A26, 5, 0.2f), Pal.ramp(0x9A7240, 5, 0.2f))), t("barril_lado", c -> { Paint.tabuasV(c, Pal.ramp(0x9A7240, 5, 0.22f)); c.rect(0, 3, 15, 4, 0xFF5A5E66); c.rect(0, 11, 15, 12, 0xFF5A5E66); })).d(2.5f).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(Blocks.A_DECOR).fam("bau").dica("27 espaços");
        r(new Cofre()).tex(t("cofre_topo", c -> { Paint.obsidiana(c, Pal.ramp(0x1E2A34, 5, 0.3f), 0x3AC0A0); c.frame(0, 0, 15, 15, 0xFF0E161C); }), t("cofre_topo", null), t("cofre_frente", c -> { Paint.obsidiana(c, Pal.ramp(0x1E2A34, 5, 0.3f), 0x3AC0A0); c.rect(0, 5, 15, 5, 0xFF0E161C); c.rect(6, 4, 9, 9, 0xFF6AF0D0); c.rect(7, 6, 8, 7, 0xFF0E3A34); }), t("cofre_lado", c -> { Paint.obsidiana(c, Pal.ramp(0x1E2A34, 5, 0.3f), 0x3AC0A0); c.rect(0, 5, 15, 5, 0xFF0E161C); }), t("cofre_lado", null)).forma(new Shapes.Caixas(Shapes.cx(1, 0, 1, 15, 14, 15))).opac(0).luz(2, 7, 6).d(20, 600).f(Tool.PICARETA, 1).aba(Blocks.A_DECOR).dica("O conteúdo segue você");
        // camas
        for (int i = 0; i < 17; i++) { final int cor = i == 16 ? 0x8A6AF0 : Blocks.COR_RGB[i]; String k = i == 16 ? "sonho" : Blocks.COR[i]; Block q = r(new Cama("cama_" + k, i == 16 ? "Cama dos Sonhos" : "Cama " + (i < 16 ? Blocks.COR_F[i] : ""), i == 16)); q.tex[0] = t("carvalho_tabuas", null); q.tex[1] = q.tex[4] = q.tex[5] = t("cama_" + k, c -> { Paint.la(c, Pal.ramp(cor, 5, 0.12f)); if (cor == 0x8A6AF0) for (int j = 0; j < 7; j++) c.set(c.r.nextInt(16), c.r.nextInt(16), 0xFFFFF0A0); }); q.tex[2] = t("colchao", c -> Paint.la(c, Pal.ramp(0xE8E4DA, 5, 0.06f))); q.tex[3] = t("travesseiro", c -> Paint.la(c, Pal.ramp(0xFAFAF6, 5, 0.04f))); q.d(0.2f).som(Mat.MADEIRA).aba(Blocks.A_COR).fam("cama").dica(i == 16 ? "Durma nela para sonhar com Oníria; durma de novo para acordar" : "Pula a noite e marca seu renascimento"); if (i == 16) q.luz(4, 3, 8); }
        r(new Vitrola()).tex(t("vitrola_topo", c -> { Paint.tabuas(c, Pal.ramp(0x7A4A2E, 5, 0.2f)); c.disc(7.5f, 7.5f, 5, 0xFF1A1A20); c.disc(7.5f, 7.5f, 1.5f, 0xFFE05A3A); c.line(12, 2, 10, 6, 0xFFD8DCE4); }), t("vitrola_lado", c -> { Paint.tabuas(c, Pal.ramp(0x7A4A2E, 5, 0.2f)); c.frame(0, 0, 15, 15, 0xFF4A2A18); c.rect(4, 5, 11, 10, 0xFF3A2214); for (int x = 5; x < 11; x += 2) c.line(x, 6, x, 9, 0xFFD8B060); }), t("vitrola_lado", null)).d(2).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(Blocks.A_DECOR).dica("Toca discos com música gerada");
        r(new Sino()).tex(t("sino", c -> Paint.metal(c, Pal.ramp(0xE0B040, 5, 0.25f))), t("sino", null), t("carvalho_escuro_tabuas", null)).forma(new Shapes.Caixas(Shapes.cx(0, 0, 6, 2, 16, 10, 2), Shapes.cx(14, 0, 6, 16, 16, 10, 2), Shapes.cx(2, 13, 7, 14, 15, 9, 2), Shapes.cx(5, 5, 5, 11, 12, 11, 0), Shapes.cx(4, 3, 4, 12, 5, 12, 0))).opac(0).d(5).f(Tool.PICARETA, 0).som(Mat.METAL).aba(Blocks.A_DECOR).dica("Alerta a vila e revela monstros");
        r(new Gerador()).tex(t("spawner", c -> { for (int i = 0; i < 16; i += 5) { c.line(i, 0, i, 15, 0xFF2A3A46); c.line(0, i, 15, i, 0xFF2A3A46); } c.frame(0, 0, 15, 15, 0xFF1A262E); for (int i = 0; i < 16; i += 5) for (int j = 0; j < 16; j += 5) c.set(i, j, 0xFF4A6A7A); })).d(5).f(Tool.PICARETA, 1).som(Mat.METAL).aba(Blocks.A_DECOR).luz(3, 2, 1).solta("");
        // DNA
        r(new Sequenciador()).tex(t("seq_topo", c -> Mach.face(c, Mach.ROBO, "led", 0x60F0A0)), t("seq_base", c -> Mach.face(c, Mach.ROBO, "liso", 0)), t("seq_frente", c -> Mach.face(c, Mach.ROBO, "tela", 0x60F0A0)), t("seq_lado", c -> Mach.face(c, Mach.ROBO, "listras", 0x60F0A0)), t("seq_lado", null)).luz(2, 6, 4).d(3).f(Tool.PICARETA, 1).som(Mat.METAL).aba(Blocks.A_MAQUINA).fam("dna").dica("Cruza duas amostras de DNA");
        Incubadora ic = r(new Incubadora()); ic.tex(t("inc_topo", c -> Mach.face(c, Mach.ROBO, "grade", 0xF0C060)), t("seq_base", null), t("inc_frente", c -> { Mach.face(c, Mach.ROBO, "janela", 0x3A4A5A); c.disc(7.5f, 9, 2.6f, 0xFFF0E4C8); }), t("inc_lado", c -> Mach.face(c, Mach.ROBO, "liso", 0)), t("inc_lado", null)).d(3).f(Tool.PICARETA, 1).som(Mat.METAL).aba(Blocks.A_MAQUINA).fam("dna").dica("DNA + ovo + essência"); ic.estagios = new int[]{t("inc_frente_on", c -> { Mach.face(c, Mach.ROBO, "janela", 0xFFB040); c.disc(7.5f, 9, 2.6f, 0xFFFFF4DC); })};
        // portais
        portal("portal_abismo", "Portal do Abismo", Dimension.ABISMO, "obsidiana", 0xD0402A); portal("portal_vazio", "Portal do Vazio", Dimension.VAZIO, null, 0x2A1A5A); portal("portal_crisalia", "Portal de Crisália", Dimension.CRISALIA, "bloco_ametista", 0xE08AF0); portal("portal_engrenaria", "Portal de Engrenária", Dimension.ENGRENARIA, "bloco_latao", 0xE0A840); portal("portal_micelia", "Portal de Micélia", Dimension.MICELIA, "chapeu_vermelho", 0x40E0C0); portal("portal_semente", "Portal das Sementes", Dimension.SEMENTE, null, 0x7CF0A0);
        VigiaCristal vc = r(new VigiaCristal()); vc.tex(t("cristal_vigia", c -> { int[] q = Pal.ramp(0xF07AE8, 6, 0.3f); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { int d = Math.abs(x - 7) + Math.abs(y - 8); c.set(x, y, q[Math.max(0, Math.min(5, 5 - d / 2 + ((x * 3 + y * 5) % 7 == 0 ? 1 : 0)))]); } c.frame(0, 0, 15, 15, q[1]); c.set(5, 5, 0xFFFFFFFF); c.set(6, 4, 0xFFFFFFFF); }));
        Moldura mo = r(new Moldura()); mo.tex(t("moldura_topo", c -> { Paint.pedra(c, Pal.ramp(0xC8C48A, 5, 0.16f)); c.rect(4, 4, 11, 11, 0xFF2A5A50); c.frame(3, 3, 12, 12, 0xFF7A8A5A); }), t("pedra_vazia", null), t("moldura_lado", c -> { Paint.pedra(c, Pal.ramp(0xC8C48A, 5, 0.16f)); c.rect(0, 0, 15, 3, 0xFF3A7A6A); c.line(0, 4, 15, 4, 0xFF2A5A50); })).forma(new Shapes.Altura(13)).opac(0).d(-1, 60000).aba(Blocks.A_DECOR); mo.estagios = new int[]{t("moldura_olho", c -> { Paint.pedra(c, Pal.ramp(0xC8C48A, 5, 0.16f)); c.disc(7.5f, 7.5f, 4.4f, 0xFF4AC090); c.disc(7.5f, 7.5f, 2, 0xFF123A30); c.set(6, 6, 0xFFE0FFF0); })};
        r(new Arco()).tex(t("arco_topo", c -> { Mach.casco(c, Mach.ARCANO); c.disc(7.5f, 7.5f, 5, 0xFF1E3A2E); c.disc(7.5f, 7.5f, 3, 0xFF7CF0A0); c.disc(7.5f, 7.5f, 1.2f, 0xFFF0FFE0); }), t("arco_lado", c -> { Mach.casco(c, Mach.ARCANO); for (int i = 0; i < 12; i++) { int y = 2 + i, x = (int) (7.5f + 3.5f * Mth.sin(i * 0.7f)), z = (int) (7.5f - 3.5f * Mth.sin(i * 0.7f)); c.set(x, y, 0xFF7CF0A0); c.set(z, y, 0xFFE8C84A); } }), t("arco_lado", null)).luz(5, 12, 7).d(8, 800).f(Tool.PICARETA, 1).aba(Blocks.A_DECOR).dica("Abre portais para dimensões criadas por um nome");
        Block lz = b("luz_magica", "Luz Mágica"); lz.tex(t("luz_magica", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float d = (float) Math.sqrt(Mth.sq(x - 7.5f) + Mth.sq(y - 7.5f)); if (d < 4) c.set(x, y, a(Mth.mix(0xFFFFFF, 0xFFE890, d / 4))); } })).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().luz(15, 14, 11).d(0).solta("").som(Mat.VIDRO); lz.substituivel = true;
        // fundos dos espaços de armadura
        String[] sl = {"slot_capacete", "slot_peito", "slot_calca", "slot_botas", "slot_escudo"}; for (int i = 0; i < 5; i++) { final int q = i; t(sl[i], c -> { if (q == 4) { c.rect(4, 3, 11, 10, 0x60303038); c.rect(6, 11, 9, 13, 0x60303038); } else com.triolevelup.sementerra.tex.Blade.armadura(c, 3 - q, 0, 0x303038, 0x282830, -1); for (int k = 0; k < 256; k++) if ((c.p[k] >>> 24) > 0) c.p[k] = 0x60202028; }); }
    }
    private static Block b(String k, String n) { return Blocks.b(k, n); }
    private static void portal(String k, String n, int dim, String quadro, final int cor) { r(new Portal(k, n, dim, quadro, cor)).tex(t(k, c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float v = c.vn(x, y, 4, 1) * 0.6f + c.vn(x + Mth.sin(y * 0.8f) * 2, y, 3, 2) * 0.4f; c.set(x, y, 0xC0000000 | Mth.mix(Mth.shade(cor, 0.45f), Mth.mix(cor, 0xFFFFFF, 0.35f), v)); } })); }
    /** Lados de baú: 0 topo, 1 lado, 2 frente com fecho. */
    private static void bau(com.triolevelup.sementerra.tex.Canvas c, int c1, int c2, int q) { if (c1 == 0xA8742E) Paint.tabuas(c, Pal.ramp(c1, 5, 0.2f)); else Paint.metal(c, Pal.ramp(c1, 5, 0.2f)); c.frame(0, 0, 15, 15, a(c2)); if (q > 0) { c.line(0, 6, 15, 6, a(Mth.shade(c2, 0.7f))); c.line(0, 7, 15, 7, a(Mth.shade(c2, 1.2f))); } if (q == 2) { c.rect(6, 5, 9, 9, a(0xE0E4EA)); c.frame(6, 5, 9, 9, a(0x8A909A)); c.set(7, 7, a(0x3A3D45)); c.set(8, 7, a(0x3A3D45)); } }

    /** Itens que acendem portais (chamado depois que os itens existem). */
    public static void itens() { ativador("prisma_optico", "bloco_ametista", "portal_crisalia"); ativador("engrenagem_latao", "bloco_latao", "portal_engrenaria"); ativador("tinta_lume", "chapeu_vermelho", "portal_micelia"); }
    private static void ativador(String item, final String quadro, final String portal) { Item i = Items.get(item); i.noBloco = (w, p, st, x, y, z, f) -> { if (w.bloco(x, y, z) != Blocks.get(quadro)) return false; if (!tentarPortal(w, x + Dir.X[f], y + Dir.Y[f], z + Dir.Z[f], Blocks.get(quadro), Blocks.get(portal))) return false; p.gastarMao(st); return true; }; }
}
