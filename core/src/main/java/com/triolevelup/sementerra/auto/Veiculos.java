package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Veiculo;
import com.triolevelup.sementerra.gen.Giro;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.BoxList;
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
import java.util.LinkedHashSet;

/** Peças de veículo e o chassi, que transforma uma construção em carro, barco, dirigível, avião ou helicóptero. */
public final class Veiculos {
    private Veiculos() {}
    static final int OPACO = Block.OPACO, RECORTE = Block.RECORTE, TRANSLUCIDO = Block.TRANSLUCIDO;
    public static final int MAX = 420, LONGE = 15;
    private static final HashMap<Block, Float> MASSA = new HashMap<Block, Float>();
    /** Massa de uma peça de veículo, ou -1 se for um bloco comum. */
    public static float massa(Block b) { Float f = MASSA.get(b); return f == null ? -1 : f; }
    /** Gruda no chassi sem precisar de cola. */
    public static boolean auto(Block b) { return b.familia != null && b.familia.equals("chassi") || b instanceof Maquinas.Ferramenta; }

    // ------------------------------------------------------------------ peças simples
    /** Peça sem dados próprios. */
    static class Parte extends Block {
        private final boolean olhar; Parte(String k, String n, boolean olhar) { super(k, n); this.olhar = olhar; d(1.2f, 4).f(Tool.PICARETA, 0).som(Mat.METAL); if (olhar) orient(O_FRENTE4); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return olhar ? p == null ? 2 : Dir.fromYaw(p.yaw) : super.aoColocar(w, x, y, z, f, a, b, c, p); }
    }
    /** Pneu: parado é um bloco comum; no veículo, gira conforme a distância andada. */
    public static final class Roda extends Parte implements Montagem.Solto {
        public final float raio; private final Rodas.Solido f;
        Roda(String k, String n, Rodas.Solido f, float raio) { super(k, n, false); this.raio = raio; this.f = f; orient(O_EIXO); final Shape a = f.para(3), b = f.para(5); forma(new Shape() { @Override public void malha(Mesher m, Block q, int x, int y, int z, int meta) { ((meta & 3) == 1 ? a : b).malha(m, q, x, y, z, meta); } @Override public void caixas(BlockView w, Block q, int x, int y, int z, int meta, BoxList o) { Shapes.add(o, (meta & 3) == 1 ? 2 : 5, 0.5f, 0.5f, 3, 15.5f, 15.5f, 13); } }).vazado(OPACO); som(Mat.LA); }
        @Override public int aoColocar(World w, int x, int y, int z, int face, float a, float b, float c, Player p) { return Dir.axis(face) != 0 ? Dir.axis(face) : p == null ? 2 : 3 - Dir.axis(Dir.fromYaw(p.yaw)); }
        @Override public void girar(Desenho d, int m, float graus, Maq.MaqBE e) { Rodas.eixo(d, m & 3, graus); d.forma(f, this, 0); }
    }
    /** Hélice: na horizontal empurra; virada para cima ou para baixo, sustenta como um rotor. */
    static final class Helice extends Parte implements Montagem.Solto {
        /** Pás compridas de helicóptero. */ private static final Rodas.Solido ROTOR = Rodas.s(l -> { l.add(Rodas.cx(0, 5.5f, 3, 5.5f, 10.5f, 13, 10.5f, Rodas.FERRO)); for (int i = 0; i < 4; i++) { l.add(Rodas.cx(i * 90, 9, 9.6f, 6.4f, 46, 10.5f, 9.6f, Rodas.PRETO)); l.add(Rodas.cx(i * 90, 40, 9.5f, 6.3f, 44, 10.6f, 9.7f, Rodas.LATAO)); } }); private static final Shape CUBO = new Shapes.Caixas(Shapes.cx(4, 4, 6, 12, 12, 16), Shapes.cx(6, 6, 2, 10, 10, 6));
        Helice() { super("helice_propulsora", "Hélice Propulsora", false); orient(O_FRENTE6); final Shape[] p = new Shape[6]; for (int i = 0; i < 6; i++) p[i] = (i < 2 ? ROTOR : Rodas.PROPULSOR).para(i); forma(new Shape() { @Override public void malha(Mesher m, Block q, int x, int y, int z, int meta) { CUBO.malha(m, q, x, y, z, meta); p[Math.min(5, meta & 7)].malha(m, q, x, y, z, meta); } @Override public void caixas(BlockView w, Block q, int x, int y, int z, int meta, BoxList o) { CUBO.caixas(w, q, x, y, z, meta, o); } }).vazado(OPACO); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return f; }
        @Override public void girar(Desenho d, int m, float rpm, Maq.MaqBE e) { d.matriz(); d.forma(CUBO, this, m); Rodas.rumo(d, m & 7, rpm); d.forma((m & 7) < 2 ? ROTOR : Rodas.PROPULSOR, this, 0); }
    }

    // ------------------------------------------------------------------ peças com reserva
    /** Queima carvão, madeira ou combustível: a reserva fica em "en" (ticks). */
    static class CombBE extends Maq.MaqBE {
        CombBE() { enMax = 48000; } @Override public int papel() { return -1; } @Override public int recebe(int q) { return 0; } @Override public boolean ativa() { return false; }
        @Override public boolean mao(Player p, int f) { ItemStack s = p.naMao(); if (s == null || s.item.combustivel <= 0) return false; if (w.cliente) return true; if (en >= enMax) { w.aviso(p, "O tanque está cheio"); return true; } en = Math.min(enMax, en + s.item.combustivel * 2); abastecer(p, s); w.som(Som.FORNALHA, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1); marcar(); sincronizar(); return true; }
        @Override public String info() { return en == 0 ? "§7sem combustível: use carvão ou um balde de combustível" : "§6combustível §f" + tempo(en); }
    }
    public static String tempo(int t) { t /= 20; return t >= 60 ? t / 60 + " min " + (t % 60 < 10 ? "0" : "") + t % 60 + " s" : t + " s"; }
    /** Gasta uma unidade da mão, devolvendo o balde vazio. */
    public static void abastecer(Player p, ItemStack s) { String v = s.item.devolve; p.gastarMao(s); if (v != null && !p.criativo()) p.dar(ItemStack.of(v)); }
    static final class TracaoBE extends Maq.MaqBE { TracaoBE() { enMax = 400000; } }

    // ------------------------------------------------------------------ chassi
    private static int ch(int x, int y, int z) { return (x + 64) << 14 | (y + 64) << 7 | z + 64; }
    private static int cx(int k) { return (k >> 14 & 127) - 64; } private static int cy(int k) { return (k >> 7 & 127) - 64; } private static int cz(int k) { return (k & 127) - 64; }
    static final class ChassiBE extends Maq.MaqBE {
        final LinkedHashSet<Integer> cola = new LinkedHashSet<Integer>(); private ArrayList<int[]> vistos; private float relogio; private Resumo r = new Resumo(); private int lido;
        @Override public int papel() { return -1; } @Override public boolean ativa() { return false; }
        /** Blocos que vão junto. */
        LinkedHashSet<Long> coletar() {
            LinkedHashSet<Long> v = new LinkedHashSet<Long>(); ArrayDeque<int[]> f = new ArrayDeque<int[]>(); f.add(new int[]{x, y, z}); v.add(Mth.key(x, y, z)); while (!f.isEmpty() && v.size() < MAX) { int[] c = f.poll(); for (int d = 0; d < 6; d++) { int X = c[0] + Dir.X[d], Y = c[1] + Dir.Y[d], Z = c[2] + Dir.Z[d]; long k = Mth.key(X, Y, Z); if (Y < 1 || Y > 254 || v.contains(k) || Math.abs(X - x) > LONGE || Math.abs(Y - y) > LONGE || Math.abs(Z - z) > LONGE) continue; Block b = w.bloco(X, Y, Z); if (b.ar() || b.key.equals("chassi") || !auto(b) && !cola.contains(ch(X - x, Y - y, Z - z)) || !Montagem.serve(w, X, Y, Z)) continue; v.add(k); f.add(new int[]{X, Y, Z}); } } return v;
        }
        /** Passa cola em tudo o que está ligado e não é natural. */
        int colarTudo(int X, int Y, int Z, int max) {
            LinkedHashSet<Long> v = coletar(); ArrayDeque<int[]> f = new ArrayDeque<int[]>(); HashSet<Long> visto = new HashSet<Long>(); int n = 0; if (X == x && Y == y && Z == z) for (long k : v) { f.add(new int[]{Mth.keyX(k), Mth.keyY(k), Mth.keyZ(k)}); visto.add(k); } else { f.add(new int[]{X, Y, Z}); visto.add(Mth.key(X, Y, Z)); if (!auto(w.bloco(X, Y, Z)) && cola.add(ch(X - x, Y - y, Z - z))) n++; }
            while (!f.isEmpty() && n < max && visto.size() < MAX) { int[] c = f.poll(); for (int d = 0; d < 6; d++) { int A = c[0] + Dir.X[d], B = c[1] + Dir.Y[d], C = c[2] + Dir.Z[d]; long k = Mth.key(A, B, C); if (B < 1 || B > 254 || visto.contains(k) || Math.abs(A - x) > LONGE || Math.abs(B - y) > LONGE || Math.abs(C - z) > LONGE || !Montagem.serve(w, A, B, C)) continue; Block b = w.bloco(A, B, C); if (Montagem.natural(b) || b.key.equals("chassi")) continue; visto.add(k); f.add(new int[]{A, B, C}); if (!auto(b) && cola.add(ch(A - x, B - y, C - z))) n++; } } mudou(); return n;
        }
        void mudou() { marcar(); sincronizar(); lido = 0; }
        @Override public Data sync() { Data d = super.sync(); int[] v = new int[cola.size()]; int i = 0; for (int k : cola) v[i++] = k; return d.put("cl", v); }
        @Override public void lerSync(Data d) { super.lerSync(d); ler(d); vistos = null; }
        private void ler(Data d) { cola.clear(); int[] v = d.ints("cl"); if (v != null) for (int k : v) cola.add(k); }
        @Override public void salvar(Data d) { super.salvar(d); if (cola.isEmpty()) return; int[] v = new int[cola.size()]; int i = 0; for (int k : cola) v[i++] = k; d.put("cl", v); }
        @Override public void carregar(Data d) { super.carregar(d); ler(d); }
        @Override public String info() { return "§7chave monta o veículo · cola une outros blocos"; }
        // no cliente: mostra o que vai junto quando se segura a chave ou a cola
        @Override public float alcance() { return LONGE * 1.8f; }
        private boolean olhando() { for (Player p : w.jogadores()) if (p instanceof Eu && p.naMao() != null && (p.naMao().item.key.equals("cola") || p.naMao().item.key.equals("chave"))) return true; return false; }
        @Override public void animar(float dt) { relogio += dt; if (relogio > 0.4f) { relogio = 0; if (olhando()) { vistos = new ArrayList<int[]>(); for (long k : coletar()) vistos.add(new int[]{Mth.keyX(k) - x, Mth.keyY(k) - y, Mth.keyZ(k) - z}); } else vistos = null; } }
        @Override public boolean desenha() { return vistos != null && !vistos.isEmpty(); }
        @Override public void desenhar(Desenho d) { d.matriz(); int al = 58 + (int) (22 * Mth.sin(d.tempo() * 4)); for (int[] v : vistos) d.cheio(BRANCO, v[0] * 16 - 0.35f, v[1] * 16 - 0.35f, v[2] * 16 - 0.35f, v[0] * 16 + 16.35f, v[1] * 16 + 16.35f, v[2] * 16 + 16.35f, 0x50F090, al, true); }
        // tela
        @Override public void acao(Player p, int a, int v, String t) {
            if (a == 1) { String e = montar(w, p, x, y, z); if (e != null) w.aviso(p, e); } else if (a == 2) { int n = colarTudo(x, y, z, MAX); w.aviso(p, n == 0 ? "Nada novo para colar" : n + " blocos colados"); w.som(Som.POCAO, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1.3f); } else if (a == 3) { cola.clear(); mudou(); w.aviso(p, "A cola foi retirada"); } else if (a == 4) { int[] g = {0, 0, 5, 4, 2, 3}; w.porMeta(x, y, z, g[Math.max(2, Math.min(5, meta() & 7))]); lido = 0; }
        }
        @Override public Menu menu(Player p) {
            Maq.Tela m = new Maq.Tela(p, this, 12) { @Override public void tick() { if (w.cliente) return; if (lido-- <= 0) { lido = 15; r = resumir(Montagem.espiar(w, coletar(), x, y, z), meta() & 7); } val[0] = r.blocos; val[1] = MAX; val[2] = Math.round(r.massa); val[3] = r.rodas; val[4] = r.motores; val[5] = r.assentos; val[6] = r.tipo; val[7] = Math.round(r.sustenta); val[8] = r.falta; } };
            m.texto(8, 18, 80, "Blocos %d/%m", 0, 1).texto(92, 18, 80, "Massa %d", 2, -1).texto(8, 30, 80, "Rodas %d", 3, -1).texto(92, 30, 80, "Motores %d", 4, -1).texto(8, 42, 80, "Assentos %d", 5, -1).texto(92, 42, 80, "Sustenta %d", 7, -1)
                .diz(8, 56, 160, 6, TIPOS).diz(8, 68, 164, 8, FALTA).botao(8, 84, 160, 1, -1, "Montar veículo").botao(8, 102, 78, 2, -1, "Colar tudo").botao(90, 102, 78, 3, -1, "Tirar cola").botao(8, 120, 160, 4, -1, "Virar a frente"); return m;
        }
    }
    static final String[] TIPOS = {"Vai ser um carro", "Vai ser um barco", "Vai ser um dirigível", "Vai ser um avião", "Vai ser um helicóptero", "Ainda não anda"};
    static final String[] FALTA = {"Tudo pronto!", "Falta um assento", "Falta motor ou pedais", "Falta: rodas, hélice ou balões", "Pesado demais para voar", "Faltam rodas (pelo menos 2)", "Falta um queimador nos balões", "Falta uma hélice que empurre"};

    /** Uma avaliação rápida do que a construção consegue fazer. */
    static final class Resumo { int blocos, rodas, motores, assentos, tipo = 5, falta = 3; float massa, sustenta; }
    static Resumo resumir(Montagem q, int frente) {
        Resumo r = new Resumo(); Veiculo v = new Veiculo(); v.definir(q, frente); r.blocos = v.q.l.size(); r.massa = v.massa; r.rodas = v.rodas.size(); r.motores = v.nComb + v.nElet + v.nPed; r.assentos = v.assentos.size(); r.sustenta = v.sustentacaoMaxima(); r.tipo = v.classe();
        r.falta = r.assentos == 0 ? 1 : r.motores == 0 && r.tipo != Veiculo.BALAO ? 2 : v.baloes > 0 && v.nQueim == 0 && r.tipo != Veiculo.BALAO ? 6 : v.baloes > 3 && r.tipo != Veiculo.BALAO ? 4 : v.rodas.size() == 1 ? 5 : r.tipo == Veiculo.NADA ? 3 : (r.tipo == Veiculo.BARCO_ || r.tipo == Veiculo.AVIAO) && v.helH == 0 && v.rodas.isEmpty() ? 7 : 0; return r;
    }
    /** Transforma os blocos em veículo; devolve o motivo se não der. */
    public static String montar(World w, Player p, int x, int y, int z) {
        BlockEntity e = w.be(x, y, z); if (!(e instanceof ChassiBE)) return null; ChassiBE c = (ChassiBE) e; int fr = w.meta(x, y, z) & 7; LinkedHashSet<Long> k = c.coletar(); Resumo r = resumir(Montagem.espiar(w, k, x, y, z), fr); if (r.assentos == 0) return "Falta um assento encostado no chassi"; if (r.tipo == Veiculo.NADA) return FALTA[r.falta] + ". Abra o chassi para ver os detalhes";
        Montagem q = Montagem.recolher(w, k, x, y, z); Veiculo v = new Veiculo(); v.definir(q, fr); v.pos(x + 0.5, y + 0.5 - v.base, z + 0.5); v.yaw = v.pyaw = v.ayaw = Dir.yaw(fr); w.nascer(v); v.acomodar(); w.som(Som.BIGORNA, x + 0.5, y + 0.5, z + 0.5, 0.7f, 1.5f); w.fx(Fxs.FAGULHA, x + 0.5, y + 0.8, z + 0.5, 20, 0.8f, 0.12f, 0); if (p != null) w.aviso(p, TIPOS[r.tipo].substring(8) + "! " + (r.falta == 2 ? "Sem motor, só flutua com o vento" : "Clique no assento para dirigir")); return null;
    }
    /** O chassi mais próximo de um ponto. */
    static ChassiBE perto(World w, int x, int y, int z) {
        ChassiBE m = null; double md = 1e9; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { com.triolevelup.sementerra.world.Chunk c = w.chunk((x >> 4) + a, (z >> 4) + b); if (c == null) continue; for (BlockEntity e : c.bes.values()) if (e instanceof ChassiBE && Math.abs(e.x - x) <= LONGE && Math.abs(e.y - y) <= LONGE && Math.abs(e.z - z) <= LONGE) { double d = Mth.sq(e.x - x) + Mth.sq(e.y - y) + Mth.sq(e.z - z); if (d < md) { md = d; m = (ChassiBE) e; } } } return m;
    }
    /** Clique com a cola. */
    public static boolean colar(World w, Player p, ItemStack st, int x, int y, int z) {
        if (w.cliente) return true; ChassiBE c = perto(w, x, y, z); if (c == null) { w.aviso(p, "Coloque um chassi por perto primeiro"); return true; } if (c.x == x && c.y == y && c.z == z) { w.aviso(p, "Clique nos blocos que devem ir junto (agachado, pega todos os ligados)"); return true; }
        if (!Montagem.serve(w, x, y, z)) { w.aviso(p, "Isto não pode ser colado"); return true; } Block b = w.bloco(x, y, z); int n;
        if (p.agachado) { n = c.colarTudo(x, y, z, 200); w.aviso(p, n == 0 ? "Tudo aqui já estava colado" : n + " blocos colados"); } else if (auto(b)) { w.aviso(p, b.nome + " já gruda sozinho"); return true; } else { int k = ch(x - c.x, y - c.y, z - c.z); if (c.cola.remove(k)) { c.mudou(); w.aviso(p, "Cola retirada"); w.som(Som.POP, x + 0.5, y + 0.5, z + 0.5, 0.6f, 0.8f); return true; } c.cola.add(k); c.mudou(); n = 1; }
        w.som(Som.POCAO, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1.4f); w.fx(Fxs.FELIZ, x + 0.5, y + 0.6, z + 0.5, 6, 0.6f, 0.02f, 0); if (n > 0 && !p.criativo()) { st.gasto += 1 + n / 12; if (st.gasto >= st.item.durabilidade(st)) { p.gastarMao(st); w.aviso(p, "A cola acabou"); } else p.inv.mudar(); } return true;
    }
    /** Depois de desmontar, o chassi lembra o que estava colado. */
    public static void lembrar(World w, int x, int y, int z, Montagem q, int k) { BlockEntity e = w.be(x, y, z); if (!(e instanceof ChassiBE)) return; ChassiBE c = (ChassiBE) e; c.cola.clear(); for (Montagem.Peca p : q.l) if (!auto(p.b)) { int[] r = Montagem.girar(p.x, p.z, k); if (Math.abs(r[0]) <= LONGE && Math.abs(p.y) <= LONGE && Math.abs(r[1]) <= LONGE) c.cola.add(ch(r[0], p.y, r[1])); } c.mudou(); }

    // ------------------------------------------------------------------ registro
    static int BRANCO;
    /** Itens de projeto, um por modelo. */
    public static void itens() { for (int i = 0; i < MODELOS.length; i++) Items.reg(new Planta(i)); }
    private static <T extends Block> T r(T b, float massa) { b.fam("chassi"); MASSA.put(b, massa); return Maq.r(b); }
    private static int lata(final int cor, final String k) { return Maq.t("lata_" + k, c -> { int[] p = Pal.ramp(cor, 6, 0.14f); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, Maq.a(p[y < 2 ? 5 : y < 6 ? 4 : y < 12 ? 3 : 2])); for (int x = 0; x < 16; x++) { c.set(x, 0, Maq.a(p[5])); c.set(x, 15, Maq.a(p[0])); } for (int i = 0; i < 5; i++) { c.shade(2 + i, 4 - i / 2, 1.25f); c.shade(3 + i, 4 - i / 2, 1.18f); } c.set(1, 14, Maq.a(p[0])); c.set(14, 14, Maq.a(p[0])); }); }
    static void registrar() {
        BRANCO = Maq.t("branco_liso", c -> c.fill(0xFFFFFFFF)); final int[] cores = Blocks.COR_RGB;
        Maq.Bloco b = r(new Maq.Bloco("chassi", "Chassi", ChassiBE::new) { @Override public int aoColocar(World w, int x, int y, int z, int f, float hx, float hy, float hz, Player p) { return p == null ? 2 : Dir.fromYaw(p.yaw); } }, 2); b.orient(Block.O_FRENTE4); Cinetica.casco(b, "chassi", Mach.ACO, "grade", "hexa", "tela", 0x58E08A);
        b.forma(new Shapes.Caixas(Shapes.cx(0, 0, 0, 16, 16, 16), Shapes.cx(7, 16, 6, 9, 16.6f, 13, 2), Shapes.cx(4, 16, 4, 12, 16.6f, 6, 2), Shapes.cx(6, 16, 2, 10, 16.6f, 4, 2))).vazado(OPACO); b.dica("O coração do veículo: a seta mostra a frente. Clique para ver os detalhes");
        Block t = r(new Parte("trelica", "Treliça Leve", false), 0.5f); t.tex(Maq.t("trelica", c -> { int[] p = Pal.ramp(0xAEB6C2, 5, 0.2f); for (int i = 0; i < 16; i++) { c.set(i, i, Maq.a(p[2])); c.set(i, 15 - i, Maq.a(p[3])); if (i < 15) { c.set(i + 1, i, Maq.a(p[1])); c.set(i, 14 - i, Maq.a(p[1])); } } c.frame(0, 0, 15, 15, Maq.a(p[4])); c.frame(1, 1, 14, 14, Maq.a(p[2])); c.rect(6, 6, 9, 9, Maq.a(p[3])); c.set(7, 7, Maq.a(p[0])); })).vazado(RECORTE).dica("Estrutura leve: metade do peso da madeira");
        for (int i = 0; i < 16; i++) { Block q = r(new Parte("lataria_" + Blocks.COR[i], "Lataria " + Blocks.COR_F[i], false), 0.8f); q.tex(lata(cores[i], Blocks.COR[i])); }
        t = r(new Parte("para_brisa", "Para-brisa", true), 0.4f); { int u = Maq.t("para_brisa", c -> { c.fill(0x38BFE4F4); c.frame(0, 0, 15, 15, 0xFF3A414C); c.set(3, 6, 0x90FFFFFF); c.set(4, 5, 0x90FFFFFF); c.set(5, 4, 0x90FFFFFF); c.set(4, 6, 0x60FFFFFF); c.set(5, 5, 0x60FFFFFF); }), l = Maq.t("para_brisa_tras", c -> { c.fill(0x18BFE4F4); c.frame(0, 0, 15, 15, 0xFF3A414C); }); t.tex(u, u, u, l, u); } t.forma(new Shapes.Caixas(Shapes.cx(0, 0, 0, 16, 15, 1.6f))).vazado(TRANSLUCIDO).som(Mat.VIDRO); 
        t = r(new Parte("asa", "Asa", true), 0.4f); { int u = Maq.t("asa_pano", c -> { Paint.la(c, Pal.ramp(0xF0E8D4, 5, 0.1f)); for (int y = 0; y < 16; y++) { c.shade(0, y, 0.72f); c.shade(5, y, 0.86f); c.shade(10, y, 0.86f); } for (int x = 0; x < 16; x++) c.shade(x, 0, 0.7f); }), l = Maq.t("asa_lado", c -> Paint.tabuas(c, Pal.ramp(0x9C6B3C, 5, 0.2f))); t.tex(u, u, l, l, l); } t.forma(new Shapes.Caixas(Shapes.cx(0, 6, 0, 16, 8.6f, 16))).vazado(OPACO).som(Mat.LA).f(Tool.MACHADO, 0).dica("Sustenta o avião quando ele ganha velocidade");
        r(new Roda("roda_veiculo", "Roda de Veículo", Rodas.PNEU, 0.6f), 1.5f).tex(Maq.t("pneu", c -> Paint.la(c, Pal.ramp(0x26262C, 5, 0.3f)))).dica("Sobe degraus de um bloco"); r(new Roda("roda_trator", "Roda de Trator", Rodas.PNEUZAO, 1.025f), 3).tex(Maq.t("pneu", null)).dica("Sobe um bloco e meio e não atola na areia nem na neve");
        b = r(new Maq.Bloco("pedais", "Pedais", Maq.MaqBE::new) { @Override public BlockEntity novaEntidade() { return null; } @Override public int aoColocar(World w, int x, int y, int z, int f, float hx, float hy, float hz, Player p) { return p == null ? 2 : Dir.fromYaw(p.yaw); } }, 0.8f); b.orient(Block.O_FRENTE4); b.semTela(); Cinetica.casco(b, "pedais", Mach.LATAO, "engrenagem", "liso", "engrenagem", 0x8A8F98); b.forma(new Shapes.Caixas(Shapes.cx(3, 0, 3, 13, 3, 13), Shapes.cx(6.5f, 3, 6.5f, 9.5f, 9, 9.5f), Shapes.cx(2, 7, 7, 14, 8.4f, 9, 1), Shapes.cx(1, 5, 4, 5, 6, 9, 1), Shapes.cx(11, 9, 7, 15, 10, 12, 1))).vazado(OPACO); b.dica("Motor movido a perna: fraco, mas nunca acaba");
        b = r(new Maq.Bloco("motor_combustao", "Motor a Combustão", CombBE::new), 4); motor(b, Mach.ACO, "hexa", "grade", "furo", 0xD8703A); b.dica("Queima carvão, madeira, óleo ou combustível");
        b = r(new Maq.Bloco("motor_tracao", "Motor Elétrico de Tração", TracaoBE::new), 4); motor(b, Mach.LATAO, "bobina", "grade", "raio", 0x50C8F0); b.dica("Forte e silencioso. Carregue com cabos ou baterias");
        String[] as = {"vermelho", "azul", "verde", "amarelo", "branco", "preto"}; for (final String a : as) { int i = 0; while (!Blocks.COR[i].equals(a)) i++; final int cor = cores[i]; t = r(new Parte("assento_" + a, "Assento " + Blocks.COR_NOME[i], true), 0.8f); int f = Maq.t("estofado_" + a, c -> { Paint.la(c, Pal.ramp(cor, 5, 0.16f)); for (int k = 0; k < 16; k++) { c.shade(k, 5, 0.75f); c.shade(k, 10, 0.75f); c.shade(5, k, 0.8f); c.shade(10, k, 0.8f); } c.frame(0, 0, 15, 15, Maq.a(Mth.shade(cor, 0.6f))); }); t.tex(f).forma(new Shapes.Caixas(Shapes.cx(1, 2, 1, 15, 7, 15), Shapes.cx(1.5f, 7, 12, 14.5f, 20, 15), Shapes.cx(0, 7, 3, 2, 10, 13), Shapes.cx(14, 7, 3, 16, 10, 13), Shapes.cx(3, 0, 3, 13, 2, 13))).vazado(OPACO).som(Mat.LA); }
        t = r(new Parte("direcao", "Volante", true), 0.5f); { int a = Maq.t("direcao_haste", c -> Paint.metal(c, Pal.ramp(0x565C68, 5, 0.2f))), l = Maq.t("direcao_aro", c -> Paint.la(c, Pal.ramp(0x2A2C34, 5, 0.25f))), g = Maq.t("direcao_painel", c -> { Paint.metal(c, Pal.ramp(0x3A3F4A, 5, 0.15f)); c.disc(4.5f, 7.5f, 3, 0xFFE8ECF0); c.disc(11, 7.5f, 3, 0xFFE8ECF0); c.line(4, 7, 6, 5, 0xFFD03028); c.line(11, 7, 9, 6, 0xFFD03028); }); t.tex(a, a, l, g, a); } t.forma(new Shapes.Caixas(Shapes.cx(1, 0, 1, 15, 9, 6, 3), Shapes.cx(7, 5, 6, 9, 9, 10, 0), Shapes.cx(3, 5, 10, 13, 6.4f, 11.5f, 2), Shapes.cx(3, 13, 10, 13, 14.4f, 11.5f, 2), Shapes.cx(3, 6.4f, 10, 4.4f, 13, 11.5f, 2), Shapes.cx(11.6f, 6.4f, 10, 13, 13, 11.5f, 2), Shapes.cx(4.4f, 9, 10.2f, 11.6f, 10.4f, 11.2f, 0))).vazado(OPACO).dica("O assento logo atrás é o do motorista");
        t = r(new Parte("farol_veicular", "Farol", true), 0.4f); { int a = Maq.t("farol_casco", c -> Paint.metal(c, Pal.ramp(0xC2C8D2, 5, 0.2f))), l = Maq.t("farol_lente", c -> { c.fill(0xFFB8A050); c.disc(7.5f, 7.5f, 7, 0xFFFFF2B0); c.disc(7.5f, 7.5f, 4, 0xFFFFFFF0); }); t.tex(a, a, l, a, a); } t.forma(new Shapes.Caixas(Shapes.cx(3, 3, 6, 13, 13, 16), Shapes.cx(2, 2, 3, 14, 14, 6))).vazado(OPACO).luz(11, 10, 7).dica("Ilumina o caminho à frente do veículo");
        t = r(new Parte("buzina", "Buzina", true), 0.3f); { int a = Maq.t("buzina", c -> Paint.metal(c, Pal.ramp(0xE8B840, 5, 0.25f))); t.tex(a); } t.forma(new Shapes.Caixas(Shapes.cx(6, 0, 7, 10, 5, 11), Shapes.cx(6, 5, 5, 10, 9, 14), Shapes.cx(5, 4, 3, 11, 10, 5), Shapes.cx(4, 3, 1, 12, 11, 3))).vazado(OPACO).dica("Pular enquanto dirige um carro ou barco: toca a buzina");
        t = r(new Parte("escapamento", "Escapamento", false), 0.3f); { int a = Maq.t("escapamento", c -> Paint.metal(c, Pal.ramp(0x8A9098, 5, 0.3f))), g = Maq.t("escapamento_boca", c -> { Paint.metal(c, Pal.ramp(0x8A9098, 5, 0.3f)); c.disc(7.5f, 7.5f, 5, 0xFF16181C); }); t.tex(a, a, g, g, a); t.orient(Block.O_FRENTE6); } t.forma(new Shapes.Caixas(Shapes.cx(5, 5, 0, 11, 11, 14), Shapes.cx(3, 3, 14, 13, 13, 16))).vazado(OPACO).dica("A fumaça do motor sai por aqui");
        r(new Helice(), 1.5f).tex(Maq.t("helice_cubo", c -> Paint.metal(c, Pal.ramp(0x7A828E, 5, 0.25f)))).dica("Empurra no ar e na água. Virada para cima, vira rotor de helicóptero");
        b = r(new Maq.Bloco("queimador", "Queimador", CombBE::new), 1.5f); b.tela = false; Cinetica.casco(b, "queimador", Mach.COBRE, "forno_on", "grade", "forno", 0xF08030); b.forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 9, 14), Shapes.cx(4, 9, 4, 12, 13, 12), Shapes.cx(3, 13, 3, 13, 15, 13))).vazado(OPACO); b.luz(10, 6, 2); b.dica("Enche os balões de ar quente. Queima carvão");
        for (int i = 0; i < 16; i++) { final int cor = cores[i]; t = r(new Parte("balao_" + Blocks.COR[i], "Balão " + Blocks.COR_NOME[i], false), 0.1f); t.tex(Maq.t("balao_" + Blocks.COR[i], c -> { int[] p = Pal.ramp(cor, 5, 0.12f); Paint.la(c, p); for (int k = 0; k < 16; k++) { c.shade(0, k, 0.78f); c.shade(k, 0, 0.84f); c.shade(8, k, 1.1f); } })).d(0.5f, 1).f(Tool.TESOURA, 0).som(Mat.LA); if (i == 0) t.dica("Com ar quente, cada um sustenta o peso de um bloco de madeira"); }
        t = r(new Parte("flutuador", "Flutuador", false), 0.3f); { int a = Maq.t("flutuador_topo", c -> Paint.la(c, Pal.ramp(0xE8662A, 5, 0.18f))), l = Maq.t("flutuador_lado", c -> { Paint.la(c, Pal.ramp(0xE8662A, 5, 0.18f)); c.rect(0, 5, 15, 10, 0xFFF0F0EA); for (int x = 0; x < 16; x++) { c.shade(x, 5, 0.85f); c.shade(x, 10, 0.8f); } }); t.tex(a, a, l); } t.som(Mat.LA).dica("Mantém à tona até veículos de metal");
    }
    private static void motor(Maq.Bloco b, int casco, String topo, String lado, String frente, int cor) { b.orient(Block.O_FRENTE4); b.semTela(); Cinetica.casco(b, b.key, casco, topo, lado, frente, cor); b.forma(new Shapes.Caixas(Shapes.cx(1, 0, 0, 15, 10, 16), Shapes.cx(3, 10, 1, 13, 14, 15), Shapes.cx(0, 3, 2, 1, 8, 6, 0), Shapes.cx(0, 3, 10, 1, 8, 14, 0), Shapes.cx(15, 3, 2, 16, 8, 6, 0), Shapes.cx(15, 3, 10, 16, 8, 14, 0))).vazado(OPACO); }

    // ------------------------------------------------------------------ modelos prontos
    /** chave, nome, descrição, cor do desenho. */
    public static final String[][] MODELOS = {
        {"kart", "Kart", "Pequeno e veloz, para um"}, {"carro", "Conversível", "Quatro lugares e porta-malas"}, {"trator", "Trator Colhedor", "Colhe e replanta a roça"}, {"tuneladora", "Tuneladora", "Abre túneis de 3 por 3 e guarda tudo nos baús"},
        {"lancha_grande", "Barco de Passeio", "Navega com hélice, quatro lugares"}, {"dirigivel", "Dirigível", "Convés, balões e hélices: pular sobe, agachar desce"}, {"aviao", "Avião", "Corra pela pista e segure o pulo para decolar"}, {"helicoptero", "Helicóptero", "Sobe reto do chão"}};
    private static final class Mod {
        final Montagem q = new Montagem(); void p(int x, int y, int z, String k, int m) { Montagem.Peca a = q.em(x, y, z); if (a != null) q.tirar(a); q.add(x, y, z, Blocks.get(k), m, null); } void p(int x, int y, int z, String k) { p(x, y, z, k, 0); }
        void c(int x0, int y0, int z0, int x1, int y1, int z1, String k) { for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) p(x, y, z, k, 0); }
        void par(int x, int y, int z, String k, int m) { p(-x, y, z, k, m); p(x, y, z, k, m); }
    }
    /** Frente para o norte, chassi na origem. */
    public static Montagem modelo(String n) {
        Mod a = new Mod();
        if (n.equals("kart")) { a.p(0, 0, -2, "lataria_vermelho"); a.p(0, 0, -1, "trelica"); a.p(0, 0, 1, "trelica"); a.p(0, 0, 0, "chassi", 2); a.par(1, 0, -1, "roda_veiculo", 2); a.par(1, 0, 0, "lataria_vermelho", 0); a.par(1, 0, 1, "roda_veiculo", 2); a.p(0, 0, 2, "motor_combustao", 3); a.p(0, 1, -1, "direcao", 2); a.p(0, 1, 0, "assento_preto", 2); a.p(0, 1, 2, "escapamento", 1); }
        else if (n.equals("carro")) {
            a.c(-1, 0, -3, 1, 0, 3, "lataria_azul"); a.p(0, 0, 0, "chassi", 2); a.par(1, 0, -3, "farol_veicular", 2); a.par(1, 0, -2, "roda_veiculo", 2); a.par(1, 0, 2, "roda_veiculo", 2); a.p(0, 0, -2, "motor_combustao", 2); a.p(0, 0, 2, "motor_combustao", 3); a.p(0, 0, 1, "trelica"); a.p(0, 0, -1, "trelica"); a.c(-1, 1, -3, 1, 1, -2, "lataria_azul"); a.p(-1, 1, -1, "direcao", 2); a.p(0, 1, -1, "lataria_preto"); a.p(1, 1, -1, "lataria_preto"); a.par(1, 1, 0, "assento_branco", 2); a.par(1, 1, 1, "assento_branco", 2); a.p(0, 1, 0, "buzina", 2); a.c(-1, 1, 2, 1, 1, 3, "lataria_azul"); a.p(0, 1, 2, "bau", 3); a.p(1, 0, 3, "escapamento", 3); a.p(-1, 0, 3, "escapamento", 3); for (int x = -1; x <= 1; x++) a.p(x, 2, -1, "para_brisa", 2); }
        else if (n.equals("trator")) {
            a.p(0, 0, 0, "chassi", 2); a.p(0, 0, -1, "motor_combustao", 2); a.p(0, 0, 1, "trelica"); a.p(0, 0, -2, "trelica"); a.par(1, 0, -1, "roda_veiculo", 2); a.par(1, 0, 1, "roda_trator", 2); for (int x = -2; x <= 2; x++) { a.p(x, 0, -3, "colheitadeira", 2); } a.par(1, 0, -2, "trelica", 0); a.p(0, 1, -1, "lataria_verde"); a.p(0, 1, 0, "direcao", 2); a.p(0, 1, 1, "assento_amarelo", 2); a.p(0, 1, -2, "farol_veicular", 2); a.p(0, 0, 2, "bau", 3); a.par(1, 0, 2, "bau", 3); a.p(0, 2, -1, "escapamento", 1); }
        else if (n.equals("tuneladora")) {
            for (int x = -1; x <= 1; x++) for (int y = 0; y <= 2; y++) a.p(x, y, -3, "furadeira_mecanica", 2); a.c(-1, 0, -2, 1, 2, -2, "lataria_amarelo"); a.p(0, 0, -1, "trelica"); a.p(0, 0, 0, "chassi", 2); a.p(0, 0, 1, "motor_combustao", 3); a.p(0, 0, 2, "motor_combustao", 3); a.par(1, 0, -1, "roda_veiculo", 2); a.par(1, 0, 0, "trelica", 0); a.par(1, 0, 1, "roda_veiculo", 2); a.par(1, 0, 2, "lataria_amarelo", 0); a.p(0, 1, -1, "direcao", 2); a.p(0, 1, 0, "assento_preto", 2); a.par(1, 1, -1, "lataria_preto", 0); a.par(1, 1, 1, "bau", 3); a.par(1, 1, 2, "bau", 3); a.p(0, 1, 2, "escapamento", 1); a.par(1, 2, -1, "farol_veicular", 2); a.p(0, 1, 1, "motor_combustao", 3); }
        else if (n.equals("lancha_grande")) {
            a.c(-1, 0, -3, 1, 0, 2, "carvalho_tabuas"); a.p(0, 0, -4, "carvalho_tabuas"); a.p(0, 0, 0, "chassi", 2); a.p(0, 0, 1, "motor_combustao", 3); a.p(0, 0, 3, "helice_propulsora", 3); a.c(-1, 1, -3, -1, 1, 2, "lataria_branco"); a.c(1, 1, -3, 1, 1, 2, "lataria_branco"); a.p(0, 1, -4, "lataria_branco"); a.p(0, 1, -3, "farol_veicular", 2); a.c(-1, 0, 2, 1, 0, 2, "flutuador"); a.p(0, 1, -2, "direcao", 2); a.p(0, 1, -1, "assento_azul", 2); a.p(0, 1, 0, "assento_azul", 2); a.p(0, 1, 1, "assento_azul", 2); a.p(0, 1, 2, "bau", 3); a.par(1, 2, -2, "lataria_azul", 0); a.p(0, 2, -2, "para_brisa", 2); a.p(-1, 2, 2, "buzina", 2); }
        else if (n.equals("dirigivel")) {
            a.c(-1, 0, -4, 1, 0, 3, "carvalho_tabuas"); a.p(0, 0, 0, "chassi", 2); a.p(0, 0, -5, "carvalho_tabuas"); for (int z = -4; z <= 3; z++) if (z != 1) a.par(1, 1, z, "carvalho_cerca", 0); a.p(0, 1, -5, "farol_veicular", 2); a.p(0, 1, -4, "direcao", 2); a.p(0, 1, -3, "assento_vermelho", 2); a.p(0, 0, 3, "motor_combustao", 3); a.par(1, 0, 4, "helice_propulsora", 3); a.p(0, 1, 3, "bau", 3); a.p(0, 1, 0, "queimador", 2); a.p(0, 1, 2, "assento_vermelho", 2); a.par(1, 2, -4, "carvalho_cerca", 0); a.par(1, 2, 3, "carvalho_cerca", 0); a.par(1, 3, -4, "carvalho_cerca", 0); a.par(1, 3, 3, "carvalho_cerca", 0);
            for (int y = 4; y <= 7; y++) for (int z = -7; z <= 6; z++) for (int x = -2; x <= 2; x++) { double r = Mth.sq(x / 2.7) + Mth.sq((y - 5.5) / 2.3) + Mth.sq((z + 0.5) / 7.4); if (r > 1) continue; a.p(x, y, z, Math.floorMod(z, 4) < 2 ? "balao_vermelho" : "balao_branco"); } a.par(3, 5, 5, "balao_vermelho", 0); a.par(3, 5, 6, "balao_vermelho", 0); a.p(0, 8, 5, "balao_vermelho"); a.p(0, 8, 6, "balao_vermelho"); }
        else if (n.equals("aviao")) {
            a.c(0, 1, -2, 0, 1, 4, "lataria_branco"); a.p(0, 0, 0, "chassi", 2); a.p(0, 0, -1, "trelica"); a.p(0, 0, 1, "trelica"); a.par(1, 0, -1, "roda_veiculo", 2); a.p(0, 0, 4, "roda_veiculo", 2); a.p(0, 1, -3, "motor_combustao", 2); a.p(0, 1, -4, "helice_propulsora", 2); a.p(0, 1, 0, "assento_vermelho", 2); a.p(0, 1, -1, "direcao", 2); a.p(0, 1, 1, "assento_vermelho", 2); for (int x = 1; x <= 5; x++) for (int z = -1; z <= 0; z++) a.par(x, 1, z, "asa", 2); a.par(1, 1, 4, "asa", 2); a.par(2, 1, 4, "asa", 2); a.p(0, 2, 4, "lataria_vermelho"); a.p(0, 3, 4, "lataria_vermelho"); a.p(0, 2, -2, "para_brisa", 3); a.par(6, 1, 0, "lataria_vermelho", 0); }
        else {
            a.p(0, 0, 0, "chassi", 2); a.p(0, 0, 1, "motor_combustao", 3); a.p(0, 0, -1, "trelica"); a.par(1, 0, 0, "trelica", 0); a.par(1, 0, -1, "trelica", 0); a.par(1, 0, 1, "trelica", 0); a.p(0, 1, -1, "direcao", 2); a.p(0, 1, 0, "assento_azul", 2); a.p(0, 1, 1, "lataria_laranja"); a.p(0, 2, 1, "lataria_laranja"); a.p(0, 3, 1, "trelica"); a.p(0, 3, 0, "trelica"); a.p(0, 4, 0, "helice_propulsora", 1); a.p(0, 4, 1, "trelica"); a.p(0, 2, 2, "trelica"); a.p(0, 2, 3, "trelica"); a.p(0, 2, 4, "trelica"); a.p(0, 3, 4, "lataria_laranja"); a.p(1, 2, 4, "helice_propulsora", 5); a.par(1, 1, 1, "lataria_laranja", 0); a.p(0, 2, -1, "para_brisa", 2); a.par(1, 1, -1, "para_brisa", 2); a.p(0, 4, 2, "helice_propulsora", 1); a.p(0, 3, 2, "trelica"); }
        return a.q;
    }
    /** Projeto: gasta as peças da mochila (qualquer cor serve) e entrega o veículo montado. */
    public static final class Planta extends Item {
        final String qual; private String lista;
        Planta(int i) { super("planta_" + MODELOS[i][0], "Projeto: " + MODELOS[i][1]); qual = MODELOS[i][0]; final int n = i; icone(Tiles.def("i_planta_" + qual, c -> desenho(c, FIG[n]))); pilha(1).raro(1).aba(Items.F); dica = MODELOS[i][2]; }
        @Override public void descrever(ItemStack st, java.util.List<String> l) { super.descrever(st, l); if (lista == null) { StringBuilder b = new StringBuilder(); for (java.util.Map.Entry<String, Integer> e : materiais(modelo(qual)).entrySet()) b.append(b.length() > 0 ? ", " : "").append(e.getValue()).append(' ').append(e.getKey()); lista = b.toString(); } l.add("§8Leva: " + lista); }
        @Override public boolean usar(World w, Player p, ItemStack st) { if (w.cliente) return true; String e = usarPlanta(w, p, qual); if (e != null) { w.aviso(p, e); w.som(Som.ERRO, p.x, p.y + 1, p.z, 0.5f, 1); } return true; }
        @Override public boolean usarEm(World w, Player p, ItemStack st, int x, int y, int z, int f, float hx, float hy, float hz) { return usar(w, p, st); }
    }
    /** Famílias em que qualquer cor serve. */
    private static String fam(Block b) { String k = b.key; return k.startsWith("lataria_") ? "lataria_" : k.startsWith("balao_") ? "balao_" : k.startsWith("assento_") ? "assento_" : null; }
    static java.util.LinkedHashMap<String, Integer> materiais(Montagem q) { java.util.LinkedHashMap<String, Integer> m = new java.util.LinkedHashMap<String, Integer>(); for (Montagem.Peca p : q.l) { String f = fam(p.b), n = f == null ? p.b.nome : f.equals("lataria_") ? "Lataria" : f.equals("balao_") ? "Balão" : "Assento"; Integer k = m.get(n); m.put(n, k == null ? 1 : k + 1); } return m; }
    public static String usarPlanta(World w, Player p, String nome) {
        Montagem q = modelo(nome); HashMap<Item, Integer> tem = new HashMap<Item, Integer>(), gasta = new HashMap<Item, Integer>(); java.util.LinkedHashMap<String, Integer> falta = new java.util.LinkedHashMap<String, Integer>();
        if (!p.criativo()) { for (int i = 0; i < p.inv.size(); i++) { ItemStack s = p.inv.get(i); if (s != null && s.item.bloco != null) { Integer k = tem.get(s.item); tem.put(s.item, (k == null ? 0 : k) + s.n); } }
            for (int passe = 0; passe < 2; passe++) for (Montagem.Peca a : q.l) { if (passe == 0 && a.g != 0 || passe == 1 && a.g != 0) continue; Item u = a.b.item; Integer k = tem.get(u); if (k == null || k == 0) { if (passe == 0) continue; String f = fam(a.b); u = null; if (f != null) for (java.util.Map.Entry<Item, Integer> e : tem.entrySet()) if (e.getValue() > 0 && e.getKey().bloco.key.startsWith(f)) { u = e.getKey(); break; } if (u == null) { String n = f == null ? a.b.nome : f.equals("lataria_") ? "Lataria" : f.equals("balao_") ? "Balão" : "Assento"; Integer z = falta.get(n); falta.put(n, z == null ? 1 : z + 1); continue; } k = tem.get(u); a.b = u.bloco; } a.g = 1; tem.put(u, k - 1); Integer z = gasta.get(u); gasta.put(u, z == null ? 1 : z + 1); }
            if (!falta.isEmpty()) { StringBuilder b = new StringBuilder("Falta: "); int n = 0; for (java.util.Map.Entry<String, Integer> e : falta.entrySet()) { if (n++ > 0) b.append(", "); if (n > 6) { b.append("..."); break; } b.append(e.getValue()).append(' ').append(e.getKey()); } return b.toString(); } for (Montagem.Peca a : q.l) a.g = 0; }
        double dx = Math.sin(p.yaw * Math.PI / 180), dz = -Math.cos(p.yaw * Math.PI / 180), dy = -Math.sin(p.pitch * Math.PI / 180), cp = Math.cos(p.pitch * Math.PI / 180); int f = Dir.fromYaw(p.yaw); World.Raio r = w.raio(p.x, p.y + p.olhos(), p.z, dx * cp, dy, dz * cp, 12, true); double Y = r == null ? p.y : r.face == 1 ? r.py : p.y; Veiculo v = new Veiculo(); v.definir(q, 2); double d = Math.max(v.q.z1 + 2.2, r == null ? 0 : Math.hypot(r.px - p.x, r.pz - p.z)); v.pos(p.x + Dir.X[f] * d, Y + 0.02, p.z + Dir.Z[f] * d); v.yaw = v.pyaw = v.ayaw = Dir.yaw(f); v.w = w; if (!v.cabeAqui(4)) return "Não há espaço aqui: procure um lugar aberto";
        if (!p.criativo()) { for (java.util.Map.Entry<Item, Integer> e : gasta.entrySet()) { int n = e.getValue(); for (int i = 0; i < p.inv.size() && n > 0; i++) { ItemStack s = p.inv.get(i); if (s == null || s.item != e.getKey()) continue; int k = Math.min(n, s.n); s.n -= k; n -= k; p.inv.set(i, s.n <= 0 ? null : s); } } } v.comb = p.criativo() ? v.combMax : Math.min(v.combMax, 2400); v.en = p.criativo() ? v.enMax : 0; w.nascer(v); w.som(Som.BIGORNA, v.x, v.y + 1, v.z, 0.8f, 1.4f); w.fx(Fxs.FAGULHA, v.x, v.y + 1, v.z, 24, v.larg * 0.3f, 0.12f, 0); w.aviso(p, "Pronto! Clique no assento para " + (v.classe() == Veiculo.CARRO || v.classe() == Veiculo.BARCO_ ? "dirigir" : "pilotar")); return null;
    }
    private static void desenho(com.triolevelup.sementerra.tex.Canvas c, String[] fig) {
        for (int y = 1; y < 15; y++) for (int x = 1; x < 15; x++) c.set(x, y, Maq.a(x % 4 == 2 || y % 4 == 2 ? 0x3E6EC0 : 0x2A56A4)); c.frame(0, 0, 15, 15, Maq.a(0x1A3870)); c.rect(1, 1, 14, 1, Maq.a(0x5A8ADA)); c.set(0, 0, 0); c.set(15, 15, 0); c.set(15, 0, 0); c.set(0, 15, 0); c.set(14, 14, Maq.a(0xD8E8FF)); c.set(13, 14, Maq.a(0xA8C4F0)); c.set(14, 13, Maq.a(0xA8C4F0));
        for (int y = 0; y < fig.length; y++) for (int x = 0; x < fig[y].length(); x++) if (fig[y].charAt(x) == '#') c.set(2 + x, 3 + y, 0xFFFFFFFF); else if (fig[y].charAt(x) == 'o') c.set(2 + x, 3 + y, Maq.a(0xFFD860));
    }
    private static final String[][] FIG = {
        {"", "", "....##......", "...#..#.....", ".#########..", ".#..##..##..", "..oo..oo....", "..oo..oo...."}, {"", "....####....", "...#.#..#...", "..#..#...#..", "############", "#..........#", "#.oo####oo.#", "..oo....oo.."}, {"......#.....", ".####.#.....", ".#..#.#.....", ".#..######..", "ooo.#....#..", "o.o#######.#", "ooo....oo.##", "ooo....oo..#"},
        {"", "..#######...", "..#.....##..", ".########.#.", ".#......###o", ".#......###o", ".########.#.", "..oo..oo.#.."}, {"", "......#.....", "...####.....", "...#..#.....", "############", ".#........#.", "o.########..", "............"}, {"..########..", ".#........#.", "#..........#", ".#........#.", "..########..", "...#....#...", "..o######...", "...######..."},
        {"#..........o", "##.........o", "#.#########o", "#..o#####..o", "....#####...", "......###...", ".........#..", "............"}, {"oooooooooooo", "......#.....", "#....####...", "#######..#..", "#....#...#..", ".....#####..", "......#..#..", "....#######."}};
    /** Põe um veículo pronto no mundo. */
    public static Veiculo criar(World w, String n, double x, double y, double z, float yaw) { Veiculo v = new Veiculo(); v.definir(modelo(n), 2); v.pos(x, y, z); v.yaw = v.pyaw = v.ayaw = Dir.yaw(Dir.fromYaw(yaw)); v.comb = v.combMax / 2; v.en = v.enMax / 2; w.nascer(v); v.acomodar(); return v; }
}
