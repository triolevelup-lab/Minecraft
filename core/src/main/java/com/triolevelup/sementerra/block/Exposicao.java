package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.Peca;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.Escrita;

import com.triolevelup.sementerra.world.World;

/** Para mostrar e contar coisas: placas com texto, molduras, suportes de armadura e projetores de holograma. */
public final class Exposicao {
    private Exposicao() {}

    // ------------------------------------------------------------------ placas de texto
    /** Bits 0-2: para onde está virada (2..5); bits 3-4: 0 em pé, 1 na parede, 2 pendurada no teto. */
    private static final class FormaPlaca extends Shape {
        private final Shapes.Caixas[] f = {
                new Shapes.Caixas(Shapes.cx(0.5f, 7.5f, 7.3f, 15.5f, 15.5f, 8.7f), Shapes.cx(0, 15, 7, 16, 16, 9, 6), Shapes.cx(0, 7, 7, 16, 8, 9, 6), Shapes.cx(7.2f, 0, 7.2f, 8.8f, 7, 8.8f, 6)),
                new Shapes.Caixas(Shapes.cx(0.5f, 4, 14.6f, 15.5f, 12, 16), Shapes.cx(0, 11.5f, 14.2f, 16, 12.5f, 16, 6), Shapes.cx(0, 3.5f, 14.2f, 16, 4.5f, 16, 6)),
                new Shapes.Caixas(Shapes.cx(0.5f, 1.5f, 7.3f, 15.5f, 9.5f, 8.7f), Shapes.cx(0, 9, 7, 16, 10, 9, 6), Shapes.cx(0, 1, 7, 16, 2, 9, 6), Shapes.cx(2.5f, 10, 7.5f, 3.5f, 16, 8.5f, 7), Shapes.cx(12.5f, 10, 7.5f, 13.5f, 16, 8.5f, 7))};
        private Shapes.Caixas de(int meta) { return f[Math.min(2, meta >> 3 & 3)]; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { de(meta).malha(m, b, x, y, z, meta); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { de(meta).caixas(w, b, x, y, z, meta, o); }
    }
    private static final Shape PLACA = new FormaPlaca(); public static final int PE = 0, PAREDE = 8, TETO = 16;
    /** Meio do texto (altura e distância do centro do bloco à face da tábua). */
    private static final float[] PY = {11.5f / 16 - 0.5f, 0, 5.5f / 16 - 0.5f}, PZ = {-0.7f / 16 - 0.004f, 14.6f / 16 - 0.504f, -0.7f / 16 - 0.004f};

    public static final class Placa extends Block {
        final int natural;
        Placa(String k, String n, int natural) { super(k, n); this.natural = natural; }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) {
            int d = p == null ? 2 : Dir.opp(Dir.fromYaw(p.yaw)); if (face > 1 && podeFicar(w, x, y, z, face | PAREDE)) return face | PAREDE; if (face == 0 && podeFicar(w, x, y, z, d | TETO)) return d | TETO; if (podeFicar(w, x, y, z, d)) return d; return podeFicar(w, x, y, z, d | TETO) ? d | TETO : -1;
        }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) {
            int modo = m & 24; if (modo == PAREDE) { int d = Dir.opp(m & 7); return w.bloco(x + Dir.X[d], y, z + Dir.Z[d]).solido; } if (modo == TETO) { Block c = w.bloco(x, y + 1, z); return c.solido || c instanceof Placa && (w.meta(x, y + 1, z) & 24) == TETO; } return w.bloco(x, y - 1, z).solido;
        }
        @Override public BlockEntity novaEntidade() { return new PlacaBE(natural); }
        @Override public boolean interativo() { return true; }
        @Override public int metaVitrine() { return 2; }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack st) { if (!w.cliente && p != null) abrir(w, x, y, z, p); }
        private static void abrir(World w, int x, int y, int z, Player p) { BlockEntity e = w.be(x, y, z); if (e == null) return; Menu q = e.menu(p); q.be = e; p.abrir(q); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int face, float hx, float hy, float hz) {
            BlockEntity b = w.be(x, y, z); if (!(b instanceof PlacaBE)) return false; PlacaBE e = (PlacaBE) b; ItemStack s = p.naMao(); String k = s == null ? "" : s.item.key;
            if (e.cera) { if (s != null && s.item.ferramenta == Tool.MACHADO) { e.cera = false; w.som(Som.QUEBRA + Mat.MADEIRA, x + 0.5, y + 0.5, z + 0.5, 0.7f, 1.4f); p.msg("A cera saiu: dá para escrever de novo"); e.mudou(); } else if (!e.t.vazia()) p.msg("Placa selada com cera (um machado tira)"); return true; }
            if (s != null && s.item instanceof Tools.Corante) { int c = ((Tools.Corante) s.item).cor; if (e.t.cor == c) return true; e.t.cor = c; e.t.malha = null; p.gastarMao(s); w.som(Som.AGUA, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.6f); e.mudou(); return true; }
            if (k.equals("luminita")) { if (e.t.luz) return true; e.t.luz = true; e.t.malha = null; p.gastarMao(s); w.som(Som.ENCANTAR, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1.6f); w.fx(Fxs.MAGIA, x + 0.5, y + 0.6, z + 0.5, 6, 0.4f, 0.03f, 0xFFF0A0); e.mudou(); return true; }
            if (k.equals("cera")) { e.cera = true; p.gastarMao(s); w.som(Som.POP, x + 0.5, y + 0.5, z + 0.5, 0.6f, 0.8f); p.msg("Placa selada: ninguém muda o texto"); e.mudou(); return true; }
            abrir(w, x, y, z, p); return true;
        }
    }
    public static final class PlacaBE extends BlockEntity {
        public final Escrita t; public boolean cera;
        PlacaBE(int natural) { t = new Escrita(0.9f, 7f / 16, 0.021f, natural, false); }
        void mudou() { sincronizar(); marcar(); }
        @Override public Menu menu(Player p) { Menu m = new Menu(p) {{ alt = 116; for (int i = 0; i < 4; i++) peca(Peca.CAMPO, 8, 20 + i * 18, 160, 16).acao(i).val(-1, 28); peca(Peca.BOTAO, 48, 94, 80, 16).txt("Pronto").acao(9); }}; m.titulo = bloco.nome; if (t.vazia()) m.focar = 0; return m; }
        @Override public String textoCampo(int a) { return a >= 0 && a < 4 ? t.l[a] : null; }
        @Override public void acao(Player p, int a, int v, String s) { if (a == 9) { p.fechar(); return; } if (!cera && t.por(a, Escrita.limpa(s, 28))) mudou(); }
        @Override public String info() { String s = t.corrido(); return s.isEmpty() ? null : (s.length() > 60 ? s.substring(0, 59) + "…" : s); }
        @Override public boolean desenha() { return !t.vazia(); }
        @Override public void desenhar(Desenho d) { int m = meta(), modo = Math.min(2, m >> 3 & 3); for (int l = 0; l < (modo == 1 ? 1 : 2); l++) { float[] q = d.matriz(); M.ry(q, l * 180 - Dir.yaw(m & 7)); M.mover(q, 0, PY[modo], PZ[modo]); d.texto(t); } }
        @Override public void salvar(Data d) { t.salvar(d); if (cera) d.put("cera", 1); } @Override public void carregar(Data d) { t.ler(d); cera = d.b("cera"); }
        @Override public Data sync() { Data d = new Data(); salvar(d); return d; } @Override public void lerSync(Data d) { carregar(d); }
    }

    // ------------------------------------------------------------------ molduras
    private static final Shape MOLDURA = new Shapes.Caixas(Shapes.cx(2, 2, 15.2f, 14, 14, 16, 6), Shapes.cx(1, 1, 14.6f, 15, 2.4f, 16), Shapes.cx(1, 13.6f, 14.6f, 15, 15, 16), Shapes.cx(1, 2.4f, 14.6f, 2.4f, 13.6f, 16), Shapes.cx(13.6f, 2.4f, 14.6f, 15, 13.6f, 16));

    public static final class Moldura extends Block {
        Moldura(String k, String n) { super(k, n); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { int d = Dir.opp(m & 7); return w.bloco(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]).solido; }
        @Override public BlockEntity novaEntidade() { return new MolduraBE(); }
        @Override public boolean interativo() { return true; }
        @Override public int metaVitrine() { return 2; }
        @Override public int leitura(World w, int x, int y, int z, int m) { BlockEntity e = w.be(x, y, z); return e instanceof MolduraBE && ((MolduraBE) e).inv.get(0) != null ? ((MolduraBE) e).giro + 1 : 0; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int face, float hx, float hy, float hz) {
            BlockEntity b = w.be(x, y, z); if (!(b instanceof MolduraBE)) return false; MolduraBE e = (MolduraBE) b; ItemStack s = p.naMao(), v = e.inv.get(0);
            if (v == null) { if (s == null) return true; e.giro = 0; e.inv.set(0, s.copy(1)); gastar(p, s); w.som(Som.POP, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1.3f); }
            else if (p.agachado) { e.inv.set(0, null); p.dar(v); w.som(Som.POP, x + 0.5, y + 0.5, z + 0.5, 0.5f, 0.9f); }
            else { e.giro = e.giro + 1 & 7; w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.1f + e.giro * 0.05f); }
            e.sincronizar(); e.marcar(); w.avisarVizinhos(x, y, z); return true;
        }
    }
    static void gastar(Player p, ItemStack s) { if (p.criativo()) return; s.n--; p.inv.set(p.mao, s); }
    public static final class MolduraBE extends BlockEntity {
        public final Inv inv = new Inv(1) { @Override public int limite() { return 1; } }; public int giro;
        @Override public void derramar() { if (inv.get(0) != null) w.soltar(inv.get(0), x + 0.5, y + 0.5, z + 0.5); }
        @Override public String info() { ItemStack s = inv.get(0); return s == null ? "§7use um item para expor" : "§f" + s.nome(); }
        @Override public boolean desenha() { return inv.get(0) != null; }
        @Override public void desenhar(Desenho d) {
            ItemStack s = inv.get(0); int f = meta() & 7; float[] m = d.matriz(); if (f == 1) M.rx(m, 90); else if (f == 0) M.rx(m, -90); else M.ry(m, -Dir.yaw(f)); if (bloco.emite()) d.acender();
            boolean cubo = s.item.bloco != null && s.item.bloco.shape != Shapes.CRUZ; M.mover(m, 0, 0, cubo ? 0.36f : 0.42f); M.rz(m, giro * -45); M.ry(m, 180); if (cubo) M.escala(m, 0.46f, 0.46f, 0.24f); else M.escala(m, 0.6f); d.item(s);
        }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); if (giro != 0) d.put("g", giro); } @Override public void carregar(Data d) { inv.ler(d, "i"); giro = d.i("g") & 7; }
        @Override public Data sync() { Data d = new Data(); salvar(d); return d; } @Override public void lerSync(Data d) { carregar(d); }
    }

    // ------------------------------------------------------------------ suporte de armadura
    /** Bits 0-2: frente; 3: metade de cima; 4: só para o ícone (o boneco aparece inteiro num bloco). */
    private static final Shape SUPORTE = new Shape() {
        private final Shapes.Caixas base = new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 1, 14)), icone = new Shapes.Caixas(Shapes.cx(3, 0, 3, 13, 1, 13), Shapes.cx(6, 1, 7.4f, 7.2f, 6.6f, 8.6f, 6), Shapes.cx(8.8f, 1, 7.4f, 10, 6.6f, 8.6f, 6), Shapes.cx(5.2f, 6.6f, 7, 10.8f, 11.4f, 9, 6), Shapes.cx(3.8f, 6.6f, 7.4f, 5, 11.4f, 8.6f, 6), Shapes.cx(11, 6.6f, 7.4f, 12.2f, 11.4f, 8.6f, 6), Shapes.cx(6, 11.6f, 6, 10, 15.6f, 10, 6));
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { if ((meta & 16) != 0) icone.malha(m, b, x, y, z, meta); else if ((meta & 8) == 0) base.malha(m, b, x, y, z, meta); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { Shapes.add(o, 2, 3, 0, 3, 13, (meta & 8) != 0 ? 14 : 16, 13); }
    };
    public static final String[] POSES = {"de pé", "sentido", "acenando", "vitória", "guarda alta", "assombração", "andando", "herói", "apontando", "dançando", "pensando", "descanso"};
    /** cabeça x, y; braço direito x, z e antebraço; braço esquerdo x, z e antebraço; perna e canela direitas; esquerdas. */
    private static final float[][] POSE = {
            {0, 0, -4, 7, 8, 4, 7, 8, 2, 0, -2, 0}, {0, 0, 0, 2, 0, 0, 2, 0, 0, 0, 0, 0}, {4, -14, 4, 150, 16, 0, 6, 8, 0, 0, 0, 0}, {-12, 0, 8, 152, 10, 8, 152, 10, 0, 0, 0, 0}, {0, 20, 74, 4, 30, 42, 10, 74, 16, -10, -18, 0}, {8, 0, 84, 0, 6, 80, 0, 6, 0, 0, 0, 0}, {0, 0, -32, 6, 20, 32, 6, 26, 28, -8, -28, -26},
            {-8, 0, -14, 40, 84, -14, 40, 84, 0, 0, 0, 0}, {0, 0, 90, 4, 0, -10, 12, 30, 10, 0, -10, 0}, {10, 24, 20, 120, 40, 30, 70, 60, 34, -40, -6, 0}, {18, 12, 38, -14, 112, 26, -10, 64, 0, 0, 0, 0}, {6, -10, 12, 6, 66, 12, 6, 66, 6, 0, -6, -8}};

    public static final class Suporte extends Block {
        Suporte(String k, String n) { super(k, n); }
        @Override public int metaVitrine() { return 2 | 16; }
        @Override public boolean interativo() { return true; }
        @Override public BlockEntity novaEntidade() { return new SuporteBE(); }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { return y > 254 || !w.bloco(x, y + 1, z).substituivel && w.id(x, y + 1, z) != 0 ? -1 : p == null ? 2 : Dir.opp(Dir.fromYaw(p.yaw)); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack st) { w.por(x, y + 1, z, id, m | 8, false); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return (m & 8) != 0 ? w.bloco(x, y - 1, z) == this : w.bloco(x, y - 1, z).solido; }
        @Override public void vizinho(World w, int x, int y, int z, int m) {
            if ((m & 8) != 0) { if (w.bloco(x, y - 1, z) != this) w.ar(x, y, z); return; } if (w.bloco(x, y + 1, z) != this || !w.bloco(x, y - 1, z).solido) { w.quebrar(x, y, z, true); return; }
            BlockEntity b = w.be(x, y, z); if (!(b instanceof SuporteBE)) return; SuporteBE e = (SuporteBE) b; int s = w.sinalEm(x, y, z); if (s == e.sinal) return; e.sinal = s; if (s > 0) { e.pose = (s - 1) % POSE.length; e.mudou(); }
        }
        @Override public void removido(World w, int x, int y, int z, int m) { int o = (m & 8) != 0 ? y - 1 : y + 1; if (w.bloco(x, o, z) == this) { if ((m & 8) != 0) w.quebrar(x, o, z, true); else w.ar(x, o, z); } }
        @Override public void drops(World w, int x, int y, int z, int m, ItemStack f, com.triolevelup.sementerra.util.Rng r, java.util.List<ItemStack> o) { if ((m & 8) == 0) super.drops(w, x, y, z, m, f, r, o); }
        @Override public int leitura(World w, int x, int y, int z, int m) { BlockEntity b = w.be(x, (m & 8) != 0 ? y - 1 : y, z); if (!(b instanceof SuporteBE)) return 0; int n = 0; for (int i = 0; i < 6; i++) if (((SuporteBE) b).inv.get(i) != null) n++; return n * 2; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int face, float hx, float hy, float hz) {
            float alt = hy + ((m & 8) != 0 ? 1 : 0); if ((m & 8) != 0) y--; BlockEntity b = w.be(x, y, z); if (!(b instanceof SuporteBE)) return false; SuporteBE e = (SuporteBE) b; ItemStack s = p.naMao(); int som = Som.CLIQUE;
            if (s == null && p.agachado) { boolean algo = false; for (int i = 0; i < 4; i++) { ItemStack a = p.armadura[i], c = e.inv.get(i); algo |= a != null || c != null; p.armadura[i] = c; e.inv.set(i, a); } if (!algo) e.pose = (e.pose + 1) % POSE.length; }
            else if (s != null && s.item.key.equals("graveto")) { e.pose = (e.pose + 1) % POSE.length; p.msg("Pose: " + POSES[e.pose]); }
            else if (s != null) { int k = s.item.vestir >= 0 && s.item.vestir < 4 ? s.item.vestir : s.item.escudo ? 5 : e.inv.get(4) == null || e.inv.get(5) != null ? 4 : 5; ItemStack v = e.inv.get(k); e.inv.set(k, s.copy(1)); gastar(p, s); if (v != null) p.dar(v); }
            else { int k = alt > 1.4f ? 3 : alt > 0.75f ? 2 : alt > 0.32f ? 1 : 0; if (e.inv.get(k) == null) { k = -1; for (int q : new int[]{4, 5, 3, 2, 1, 0}) if (k < 0 && e.inv.get(q) != null) k = q; } if (k < 0) { e.pose = (e.pose + 1) % POSE.length; p.msg("Pose: " + POSES[e.pose]); } else { p.dar(e.inv.get(k)); e.inv.set(k, null); som = Som.POP; } }
            w.som(som, x + 0.5, y + 1, z + 0.5, 0.6f, 0.9f); e.mudou(); w.avisarVizinhos(x, y, z); return true;
        }
    }
    public static final class SuporteBE extends BlockEntity {
        /** 0 a 3 como no corpo de quem joga (botas, calça, peito, capacete); 4 mão direita, 5 mão esquerda. */
        public final Inv inv = new Inv(6) { @Override public int limite() { return 1; } @Override public boolean aceita(int i, ItemStack s) { return i > 3 || s.item.vestir == i; } }; public int pose; int sinal;
        void mudou() { sincronizar(); marcar(); }
        @Override public Inv inv() { return w != null && (meta() & 8) != 0 ? null : inv; }
        @Override public String info() { return "§7pose: " + POSES[Mth.clamp(pose, 0, POSES.length - 1)]; }
        @Override public boolean desenha() { return (meta() & 8) == 0; }
        @Override public void desenhar(Desenho d) { float[] m = d.matriz(); M.mover(m, 0, -0.44f, 0); M.ry(m, -Dir.yaw(meta() & 7)); d.manequim(inv, POSE[Mth.clamp(pose, 0, POSE.length - 1)]); }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); if (pose != 0) d.put("p", pose); if (sinal != 0) d.put("s", sinal); } @Override public void carregar(Data d) { inv.ler(d, "i"); pose = d.i("p"); sinal = d.i("s"); }
        @Override public Data sync() { Data d = new Data(); salvar(d); return d; } @Override public void lerSync(Data d) { carregar(d); }
    }

    // ------------------------------------------------------------------ holograma
    /** Projetor: texto que flutua no ar virado para quem olha, visível de longe. Bit 0: apagado por um sinal de rubrita. */
    public static final class Projetor extends Stations.ComMenu {
        Projetor(String k, String n) { super(k, n); }
        @Override public BlockEntity novaEntidade() { return new HoloBE(); }
        @Override public int luz(int m) { return (m & 1) != 0 ? 0 : super.luz(m); }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) { return 0; }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack st) { vizinho(w, x, y, z, w.meta(x, y, z)); if (!w.cliente && p != null) super.usar(w, x, y, z, m, p, 1, 0, 0, 0); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { int l = w.ligado(x, y, z) ? 1 : 0; if (l != (m & 1)) { w.porMeta(x, y, z, l); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.5f, l == 1 ? 0.8f : 1.4f); } }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) {
            BlockEntity b = w.be(x, y, z); if (!(b instanceof HoloBE)) return false; HoloBE e = (HoloBE) b; ItemStack s = p.naMao(); if (s != null && s.item instanceof Tools.Corante) { e.t.cor = ((Tools.Corante) s.item).cor; e.t.malha = null; w.som(Som.ENCANTAR, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.7f); e.mudou(); return true; }
            return super.usar(w, x, y, z, m, p, f, hx, hy, hz);
        }
    }
    private static final float[] TAM = {0.016f, 0.028f, 0.05f, 0.09f}; private static final String[] TAMN = {"Tamanho: pequeno", "Tamanho: médio", "Tamanho: grande", "Tamanho: gigante"};
    public static final class HoloBE extends BlockEntity {
        public final Escrita t = new Escrita(1e6f, 1e6f, TAM[1], 0x7AE8FF, true); public int tam = 1, alto = 1; /** Só a imagem de um item, sem gastá-lo. */ public ItemStack mostra; /** Ovo mostra a criatura de dentro. */ private String bicho; private long dna;
        void mudou() { sincronizar(); marcar(); }
        @Override public Menu menu(Player p) {
            Menu m = new Menu(p) {{ alt = 154; for (int i = 0; i < 4; i++) peca(Peca.CAMPO, 8, 20 + i * 18, 160, 16).acao(i).val(-1, 40); peca(Peca.BOTAO, 8, 94, 104, 16).ops(TAMN).val(0, -1).acao(5); peca(Peca.BOTAO, 116, 94, 52, 16).ops("Alto: 1", "Alto: 2", "Alto: 3", "Alto: 4", "Alto: 6", "Alto: 9").val(1, -1).acao(6); peca(Peca.BOTAO, 8, 113, 160, 16).ops(cores()).val(2, -1).acao(7); peca(Peca.BOTAO, 8, 132, 160, 16).ops("Mostrar o item da mão", "Tirar o item").val(3, -1).acao(8); }
                @Override public void tick() { val = new int[]{tam, alto, t.cor + 1, mostra == null ? 0 : 1}; } }; m.titulo = bloco.nome; if (t.vazia()) m.focar = 0; return m;
        }
        private static String[] cores() { String[] o = new String[17]; o[0] = "Cor: Holograma"; for (int i = 0; i < 16; i++) o[i + 1] = "Cor: " + Blocks.COR_NOME[i]; return o; }
        @Override public String textoCampo(int a) { return a >= 0 && a < 4 ? t.l[a] : null; }
        @Override public void acao(Player p, int a, int v, String s) { int q = v < 0 ? -1 : 1; if (a == 5) tam = Math.floorMod(tam + q, TAM.length); else if (a == 6) alto = Math.floorMod(alto + q, 6); else if (a == 7) t.cor = Math.floorMod(t.cor + 1 + q, 17) - 1; else if (a == 8) { if (mostra != null) mostra = null; else if (p.naMao() != null) mostra = p.naMao().copy(1); else { p.msg("Segure o item que quer mostrar"); return; } } else if (a > 3 || !t.por(a, Escrita.limpa(s, 40))) return; arruma(); mudou(); }
        private void arruma() {
            t.max = TAM[Mth.clamp(tam, 0, TAM.length - 1)]; t.malha = null; bicho = null; dna = 0; if (mostra == null || !mostra.item.key.startsWith("ovo_")) return;
            if (mostra.item.key.equals("ovo_dna")) { if (mostra.tag != null) dna = mostra.tag.l("dna"); } else if (com.triolevelup.sementerra.entity.Species.achar(mostra.item.key.substring(4)) != null) bicho = mostra.item.key.substring(4);
        }
        @Override public String info() { return (meta() & 1) != 0 ? "§7desligado por sinal" : dna != 0 ? "§b" + com.triolevelup.sementerra.entity.Genome.nome(dna) : bicho != null ? "§b" + com.triolevelup.sementerra.entity.Species.get(bicho).nome : null; }
        @Override public boolean desenha() { return (meta() & 1) == 0; }
        @Override public float alcance() { return 12; }
        @Override public void desenhar(Desenho d) {
            float s = Mth.sin(d.tempo() * 1.7f + (x * 7 + z * 13) % 10), base = new float[]{0.9f, 1.8f, 2.8f, 3.8f, 5.8f, 8.8f}[Mth.clamp(alto, 0, 5)], k = t.max; int n = 0; for (String q : t.l) if (!q.isEmpty()) n++; float meio = base + n * 11 * k / 2 + s * 0.03f; d.acender();
            float[] m = d.matriz(); for (int i = 0; i < 4; i++) { float r = 1.6f + i * 1.1f, y0 = 6 + i * (base * 16 - 2) / 4, y1 = 6 + (i + 1) * (base * 16 - 2) / 4; d.cheio(com.triolevelup.sementerra.tex.Tiles.get("holo_luz"), 8 - r, y0, 8 - r, 8 + r, y1, 8 + r, t.rgb(), 60 - i * 13, true); }
            if (!t.vazia()) { m = d.matriz(); M.mover(m, 0, meio, 0); d.encarar(); d.texto(t); }
            if (bicho != null || dna != 0) { m = d.matriz(); M.mover(m, 0, base + n * 11 * k + s * 0.03f, 0); M.ry(m, d.tempo() * 26 + (x + z) * 31 % 360); if (d.criatura(bicho, dna, new float[]{0.8f, 1.3f, 2.1f, 3.2f}[Mth.clamp(tam, 0, 3)])) return; }
            if (mostra != null) { m = d.matriz(); float e = 0.55f + tam * 0.35f; M.mover(m, 0, base + n * 11 * k + e * 0.75f + s * 0.05f, 0); M.ry(m, d.tempo() * 40); M.escala(m, mostra.item.bloco != null && mostra.item.bloco.cheio ? e * 0.7f : e); d.item(mostra, 200); }
        }
        @Override public void salvar(Data d) { t.salvar(d); d.put("tam", tam).put("alto", alto); if (mostra != null) d.put("item", mostra.salvar()); } @Override public void carregar(Data d) { t.ler(d); tam = d.i("tam", 1); alto = d.i("alto", 1); mostra = d.data("item") == null ? null : ItemStack.ler(d.data("item")); arruma(); }
        @Override public Data sync() { Data d = new Data(); salvar(d); return d; } @Override public void lerSync(Data d) { carregar(d); }
    }

    // ------------------------------------------------------------------ registro
    /** Claridade percebida (0 a 1), para escolher letra clara ou escura. */
    private static float brilho(int c) { float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f; return 0.2126f * r * r + 0.7152f * g * g + 0.0722f * b * b; }
    static void placa(Blocks.Madeira m, String de, int som) {
        Placa b = Blocks.reg(new Placa(m.key + "_tabuleta", "Placa" + de, brilho(m.cor) < 0.25f ? 0xF4EBD6 : 0x2A1E14)); b.tex(Blocks.t(m.key + "_tabuas", null)).forma(PLACA).opac(0).semColisao().orient(Block.O_FRENTE4).d(1f).f(Tool.MACHADO, 0).som(som).aba(Blocks.A_DECOR).fogo().comb(200).fam("tabuleta").dica("Clique para escrever. Corante pinta, luminita acende, cera tranca");
        b.estagios = new int[]{Blocks.t(m.key + "_tronco", null), Blocks.t("tabuleta_corrente", c -> { int[] p = Pal.ramp(0x8A90A0, 5, 0.3f); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, 0xFF000000 | p[(y + x) % 4 == 0 ? 0 : (y & 1) == 0 ? 4 : 2]); })};
    }
    static void registrar() {
        int madeira = Blocks.t("moldura_borda", c -> Paint.tabuas(c, Pal.ramp(0xA8794A, 6, 0.24f))), couro = Blocks.t("moldura_fundo", c -> { int[] p = Pal.ramp(0xC8A878, 5, 0.12f); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, 0xFF000000 | p[Mth.clamp((int) (c.vn(x, y, 4, 5) * 5), 0, 4)]); });
        Block b = Blocks.reg(new Moldura("moldura", "Moldura")); b.tex(madeira).forma(MOLDURA).opac(0).semColisao().orient(Block.O_PAREDE).d(0.4f).som(Mat.MADEIRA).aba(Blocks.A_DECOR).fam("moldura").dica("Expõe um item. Clique gira; agachado e de mão vazia, tira"); b.estagios = new int[]{couro};
        b = Blocks.reg(new Moldura("moldura_luminosa", "Moldura Luminosa")); b.tex(Blocks.t("moldura_borda_luz", c -> Paint.tabuas(c, Pal.ramp(0xE8B850, 6, 0.2f)))).forma(MOLDURA).opac(0).semColisao().orient(Block.O_PAREDE).d(0.4f).som(Mat.MADEIRA).luz(8, 7, 5).aba(Blocks.A_DECOR).fam("moldura").dica("Uma moldura que acende o que mostra"); b.estagios = new int[]{Blocks.t("moldura_fundo_luz", c -> { int[] p = Pal.ramp(0xFFE8A8, 5, 0.1f); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, 0xFF000000 | p[Mth.clamp((int) (c.vn(x, y, 4, 5) * 5), 0, 4)]); })};
        b = Blocks.reg(new Suporte("suporte_armadura", "Suporte de Armadura")); b.tex(Blocks.t("suporte_base", c -> { Paint.pedra(c, Pal.ramp(0x9A9AA0, 5, 0.16f)); Paint.polido(c); })).forma(SUPORTE).opac(0).semColisao().orient(Block.O_FRENTE4).d(0.8f).som(Mat.MADEIRA).aba(Blocks.A_DECOR).fam("suporte").dica("Veste armaduras e segura itens. Agachado e de mão vazia: troca de roupa com ele. Graveto ou sinal: muda a pose"); b.estagios = new int[]{madeira};
        Blocks.t("holo_fundo", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, (y % 4 == 3 ? 0x86 : 0x6A) << 24 | (x == 0 || y == 0 || x == 15 || y == 15 ? 0xFFFFFF : 0x1A2030)); }); Blocks.t("holo_luz", c -> c.fill(0xFFFFFFFF));
        b = Blocks.reg(new Projetor("projetor_holograma", "Projetor de Holograma")); b.tex(Blocks.t("holo_topo", c -> Mach.face(c, Mach.OPTICO, "medidor", 0x3AC8E8)), Blocks.t("holo_base", c -> Mach.casco(c, Mach.OPTICO)), Blocks.t("holo_lado", c -> Mach.face(c, Mach.OPTICO, "liso", 0x3AC8E8))).forma(new Shapes.Caixas(Shapes.cx(1, 0, 1, 15, 3, 15), Shapes.cx(4, 3, 4, 12, 5, 12, 6), Shapes.cx(6, 5, 6, 10, 6, 10, 7))).opac(0).d(2f, 4f).f(Tool.PICARETA, 0).som(Mat.METAL).luz(4, 8, 10).aba(Blocks.A_DECOR).fam("holograma").dica("Escreve no ar, virado para quem olha. Um sinal de rubrita apaga");
        b.estagios = new int[]{Blocks.t("holo_anel", c -> Mach.casco(c, Mach.ESCURO)), Blocks.t("holo_lente", c -> { c.fill(0xFF1A6A88); c.disc(7.5f, 7.5f, 7, 0xFF3AC8E8); c.disc(6.5f, 6.5f, 3.5f, 0xFFC8F8FF); })};
        Quadros.registrar();
    }
}
