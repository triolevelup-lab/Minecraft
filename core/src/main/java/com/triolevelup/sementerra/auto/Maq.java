package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.block.Stations;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Ingred;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.Peca;
import com.triolevelup.sementerra.menu.Slot;
import com.triolevelup.sementerra.tex.Painter;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/** Base comum das máquinas: energia, líquidos, redes de cabos, canos e tubos, e a máquina que segue receitas. */
public final class Maq {
    private Maq() {}
    /** Tipos de rede. */
    public static final int ENERGIA = 0, FLUIDO = 1, ITENS = 2;
    /** Papel de quem se liga à rede elétrica. */
    public static final int GASTA = 0, GERA = 1, GUARDA = 2;

    static int t(String n, Painter p) { return Tiles.def(n, p); }
    static int a(int c) { return 0xFF000000 | c; }
    static <T extends Block> T r(T b) { b.aba(Blocks.A_MAQUINA); return Blocks.reg(b); }

    /** Guarda e troca energia elétrica (unidade: E). */
    public interface Energia { int energia(); int energiaMax(); int recebe(int q); int papel(); }
    /** Guarda líquidos (unidade: mB; 1000 = um balde). */
    public interface Tanque { int enche(int tipo, int q, boolean faz); int saiTipo(); int saiQtd(); void tira(int q); boolean temTanque(); }
    public interface Nova { MaqBE nova(); }

    // ------------------------------------------------------------------ redes
    /** Este bloco é um cabo, cano ou tubo? */
    public static boolean tubo(int id) { return Blocks.ALL[id] instanceof Tubo; }
    /** Quais blocos aceitam cabo, cano ou tubo (calculado depois do registro). */
    private static final boolean[][] PORTA = new boolean[3][];
    public static boolean porta(Block b, int tipo) { return PORTA[tipo] != null && PORTA[tipo][b.id]; }
    static void portas() {
        for (int i = 0; i < 3; i++) PORTA[i] = new boolean[Blocks.ALL.length]; HashSet<Block> v = new HashSet<Block>(); for (Block b : Blocks.ALL) { if (b == null || !v.add(b)) continue; BlockEntity e = b.novaEntidade(); if (e == null || b instanceof Tubo) continue; e.bloco = b; PORTA[0][b.id] = e instanceof Energia && ((Energia) e).energiaMax() > 0 && ((Energia) e).papel() >= 0; PORTA[1][b.id] = e instanceof Tanque && ((Tanque) e).temTanque(); PORTA[2][b.id] = e.inv() != null; }
    }

    /** Cabo, cano ou tubo: liga-se sozinho aos iguais e às máquinas. */
    public static class Tubo extends Block implements Blocks.Ligavel {
        public final int tipo, limite;
        Tubo(String k, String n, int tipo, int limite, float raio) { super(k, n); this.tipo = tipo; this.limite = limite; forma(new Shapes.Cano(raio)).vazado(OPACO).d(0.6f, 3).f(Tool.PICARETA, 0).som(tipo == ENERGIA ? Mat.LA : Mat.METAL).fam(tipo == ENERGIA ? "cabo" : tipo == FLUIDO ? "cano" : "tubo"); }
        @Override public boolean liga(BlockView w, int x, int y, int z, int d, Block v, int X, int Y, int Z) { return v instanceof Tubo ? ((Tubo) v).tipo == tipo : porta(v, tipo); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { mexeu(w, tipo, x, y, z); }
        @Override public void removido(World w, int x, int y, int z, int m) { mexeu(w, tipo, x, y, z); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { mexeu(w, tipo, x, y, z); }
        /** Fechado (válvula) não deixa passar. */
        public boolean passa(World w, int x, int y, int z) { return true; }
    }
    public static final class Ponta {
        final int x, y, z, lado, dist, lim; private int passou; private long quando = -1; Ponta(int x, int y, int z, int lado, int dist, int lim) { this.x = x; this.y = y; this.z = z; this.lado = lado; this.dist = dist; this.lim = lim; }
        /** Quanto ainda cabe neste ramal neste tick. */
        int cabe(World w) { if (quando != w.tempo) { quando = w.tempo; passou = 0; } return lim - passou; }
    }
    /** Um conjunto de tubos ligados e as máquinas nas pontas. */
    public static final class Rede {
        final ArrayList<Long> tubos = new ArrayList<Long>(); final ArrayList<Ponta> pontas = new ArrayList<Ponta>(); int limite, passou, vez; long quando = -1;
        private int sobra(World w, int q) { if (quando != w.tempo) { quando = w.tempo; passou = 0; } return Math.min(q, limite - passou); }
        /** Ramal por onde esta máquina conversa com a rede. */
        private Ponta ramal(World w, BlockEntity e) { Ponta m = null; for (Ponta p : pontas) if (p.x == e.x && p.y == e.y && p.z == e.z && (m == null || p.cabe(w) > m.cabe(w))) m = p; return m; }
        int energia(World w, BlockEntity de, int q, boolean bateria) {
            q = sobra(w, q); Ponta sai = ramal(w, de); if (sai != null) q = Math.min(q, sai.cabe(w)); if (q <= 0) return 0; int foi = 0; for (int passe = 0; passe < (bateria ? 1 : 2) && foi < q; passe++) {
                ArrayList<Energia> l = new ArrayList<Energia>(); ArrayList<Ponta> lp = new ArrayList<Ponta>(); for (Ponta p : pontas) { BlockEntity e = w.be(p.x, p.y, p.z); if (e == de || !(e instanceof Energia) || p.cabe(w) <= 0) continue; Energia g = (Energia) e; if (g.papel() == (passe == 0 ? GASTA : GUARDA) && g.energia() < g.energiaMax() && !l.contains(g)) { l.add(g); lp.add(p); } }
                int n = l.size(); vez++; for (int volta = 0; volta < 2 && foi < q; volta++) for (int i = 0; i < n && foi < q; i++) { int j = (i + vez) % n; Ponta p = lp.get(j); int k = l.get(j).recebe(Math.min(p.cabe(w), volta == 0 ? (q - foi + n - i - 1) / (n - i) : q - foi)); p.passou += k; foi += k; }
            } if (sai != null) sai.passou += foi; passou += foi; return foi;
        }
        int fluido(World w, BlockEntity de, int tipo, int q) {
            q = sobra(w, q); if (q <= 0) return 0; int foi = 0; ArrayList<Tanque> l = new ArrayList<Tanque>(); for (Ponta p : pontas) { BlockEntity e = w.be(p.x, p.y, p.z); if (e != de && e instanceof Tanque && !(p.lado == 0 && e instanceof Tubulacao.TanqueBE) && !l.contains(e) && ((Tanque) e).enche(tipo, 1, false) > 0) l.add((Tanque) e); }
            int n = l.size(); vez++; for (int i = 0; i < n && foi < q; i++) foi += l.get((i + vez) % n).enche(tipo, (q - foi + n - i - 1) / (n - i), true); passou += foi; return foi;
        }
    }
    static final class Redes { final ArrayList<HashMap<Long, Rede>> m = new ArrayList<HashMap<Long, Rede>>(); Redes() { for (int i = 0; i < 3; i++) m.add(new HashMap<Long, Rede>()); } }
    private static Redes redes(World w) { Redes r = (Redes) w.sistemas.get("redes"); if (r == null) w.sistemas.put("redes", r = new Redes()); return r; }
    static void mexeu(World w, int tipo, int x, int y, int z) { if (w.cliente) return; HashMap<Long, Rede> m = redes(w).m.get(tipo); if (m.isEmpty()) return; derruba(m, x, y, z); for (int d = 0; d < 6; d++) derruba(m, x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]); }
    private static void derruba(HashMap<Long, Rede> m, int x, int y, int z) { Rede r = m.get(Mth.key(x, y, z)); if (r != null) for (long t : r.tubos) m.remove(t); }
    /** Um pedaço do mundo carregou: as redes podem ter crescido. */
    public static void carregou(World w) { Redes r = (Redes) w.sistemas.get("redes"); if (r != null) for (HashMap<Long, Rede> m : r.m) m.clear(); }
    static Rede rede(World w, int tipo, int x, int y, int z) {
        HashMap<Long, Rede> m = redes(w).m.get(tipo); long ini = Mth.key(x, y, z); Rede r = m.get(ini); if (r != null) return r; Block b = w.bloco(x, y, z); if (!(b instanceof Tubo) || ((Tubo) b).tipo != tipo) return null; r = new Rede(); HashMap<Long, Integer> v = new HashMap<Long, Integer>(); v.put(ini, 0); r.tubos.add(ini);
        for (int i = 0; i < r.tubos.size() && i < 4096; i++) { long k = r.tubos.get(i); int X = Mth.keyX(k), Y = Mth.keyY(k), Z = Mth.keyZ(k), di = v.get(k); m.put(k, r); Tubo q = (Tubo) w.bloco(X, Y, Z); r.limite = Math.max(r.limite, q.limite); if (!q.passa(w, X, Y, Z)) continue; for (int d = 0; d < 6; d++) { int nx = X + Dir.X[d], ny = Y + Dir.Y[d], nz = Z + Dir.Z[d]; if (ny < 0 || ny > 255) continue; Block n = w.bloco(nx, ny, nz); if (n instanceof Tubo) { long c = Mth.key(nx, ny, nz); if (((Tubo) n).tipo == tipo && !v.containsKey(c)) { v.put(c, di + 1); r.tubos.add(c); } } else if (porta(n, tipo)) r.pontas.add(new Ponta(nx, ny, nz, Dir.opp(d), di, q.limite)); } } return r;
    }
    /** Empurra energia para vizinhos e cabos; devolve quanto saiu. */
    static int empurra(World w, MaqBE de, int q) {
        int foi = 0; boolean bat = de.papel() == GUARDA; for (int k = 0; k < 6 && foi < q; k++) { int d = (int) (k + w.tempo) % 6, X = de.x + Dir.X[d], Y = de.y + Dir.Y[d], Z = de.z + Dir.Z[d]; if (Y < 0 || Y > 255) continue; Block b = w.bloco(X, Y, Z); if (b instanceof Tubo) { if (((Tubo) b).tipo == ENERGIA) { Rede r = rede(w, ENERGIA, X, Y, Z); if (r != null) foi += r.energia(w, de, q - foi, bat); } } else if (porta(b, ENERGIA)) { BlockEntity e = w.be(X, Y, Z); if (e instanceof Energia) { int p = ((Energia) e).papel(); if (p == GASTA || p == GUARDA && !bat) foi += ((Energia) e).recebe(q - foi); } } } return foi;
    }
    /** Empurra líquido por uma face (ou por todas, com lado -1). */
    static int empurraF(World w, BlockEntity de, int tipo, int q, int lado) {
        int foi = 0; for (int d = 0; d < 6 && foi < q; d++) { if (lado >= 0 && d != lado) continue; int X = de.x + Dir.X[d], Y = de.y + Dir.Y[d], Z = de.z + Dir.Z[d]; if (Y < 0 || Y > 255) continue; Block b = w.bloco(X, Y, Z); if (b instanceof Tubo) { if (((Tubo) b).tipo == FLUIDO) { Rede r = rede(w, FLUIDO, X, Y, Z); if (r != null) foi += r.fluido(w, de, tipo, q - foi); } } else if (porta(b, FLUIDO)) { BlockEntity e = w.be(X, Y, Z); if (e instanceof Tanque) foi += ((Tanque) e).enche(tipo, q - foi, true); } } return foi;
    }

    // ------------------------------------------------------------------ bloco e dados de máquina
    /** Máquina: bits 0-2 orientação, bit 3 ligada. */
    public static class Bloco extends Stations.ComMenu {
        protected final Nova nova; public boolean tela = true; public int luzOn;
        public Bloco(String k, String n, Nova f) { super(k, n); nova = f; d(3.5f, 8).f(Tool.PICARETA, 0).som(Mat.METAL); }
        @Override public BlockEntity novaEntidade() { return nova.nova(); }
        @Override public boolean interativo() { return tela; }
        @Override public int face(int m, int d) { int f = super.face(m & 7, d); return (m & 8) != 0 && estagios != null && f == tex[2] ? estagios[0] : f; }
        @Override public int giro(int m, int d) { return super.giro(m & 7, d); }
        @Override public int luz(int m) { return (m & 8) != 0 ? luzOn : super.luz(m); }
        @Override public int leitura(World w, int x, int y, int z, int m) { BlockEntity e = w.be(x, y, z); return e instanceof MaqBE ? ((MaqBE) e).medida() : super.leitura(w, x, y, z, m); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { BlockEntity e = w.be(x, y, z); if (e instanceof MaqBE && ((MaqBE) e).mao(p, f)) return true; return tela && super.usar(w, x, y, z, m, p, f, hx, hy, hz); }
        public Bloco semTela() { tela = false; return this; }
        public Bloco brilha(int r, int g, int b) { luzOn = r << 8 | g << 4 | b; return this; }
        public Bloco on(int ladrilho) { estagios = new int[]{ladrilho}; return this; }
    }

    /** Dados comuns: itens, energia, tanque, progresso e rotação. Cada máquina usa só o que precisa. */
    public static class MaqBE extends BlockEntity implements Energia, Tanque {
        public Inv inv; public int en, enMax, ft, fq, fMax; public float prog; public int progMax;
        /** Rotação atual (sinal = sentido) e força usada/disponível na rede de eixos. */
        public float rpm, tens, cap; public boolean sobre; int estado; private int enSync, fqSync, ftSync, parada;
        // valores temporários usados pelo cálculo da rede de eixos
        float fator; int marca;
        /** Rotação produzida (0 = não é gerador), força por RPM e peso por RPM. */
        public float gera() { return 0; } public float forca() { return 0; } public float carga() { return bloco instanceof Cinetica.Peca ? ((Cinetica.Peca) bloco).peso : 0; } protected void mudouRpm() {}
        @Override public void iniciar() { if (!w.cliente && bloco instanceof Cinetica.Peca) Cinetica.sujar(w, x, y, z); }
        @Override public void sair(boolean q) { if (!w.cliente && bloco instanceof Cinetica.Peca) Cinetica.sujarVolta(w, x, y, z); }
        @Override public boolean desenha() { return bloco instanceof Montagem.Movel; }
        @Override public void desenhar(Desenho d) { ((Montagem.Movel) bloco).girar(d, meta(), rpm, this); }
        @Override public boolean ativa() { return true; }
        @Override public Inv inv() { return inv; }
        @Override public int energia() { return en; } @Override public int energiaMax() { return enMax; } @Override public int papel() { return GASTA; }
        @Override public int recebe(int q) { int k = Math.min(q, enMax - en); if (k <= 0) return 0; en += k; return k; }
        public boolean gasta(int q) { if (en < q) return false; en -= q; return true; }
        // tanque simples
        @Override public boolean temTanque() { return fMax > 0; }
        protected boolean aceitaF(int tipo) { return true; }
        @Override public int enche(int tipo, int q, boolean faz) { if (fMax == 0 || tipo == 0 || fq > 0 && ft != tipo || !aceitaF(tipo)) return 0; int k = Math.min(q, fMax - fq); if (k <= 0) return 0; if (faz) { ft = tipo; fq += k; } return k; }
        @Override public int saiTipo() { return fq > 0 ? ft : 0; } @Override public int saiQtd() { return fq; } @Override public void tira(int q) { fq = Math.max(0, fq - q); if (fq == 0) ft = 0; }
        public boolean ligada() { return (meta() & 8) != 0; }
        /** Muda o estado visível; ao desligar espera um pouco para não piscar. */
        protected void ligar(boolean v) { if (v) parada = 0; else if (ligada() && ++parada < 12) return; int m = meta(); if (v != ((m & 8) != 0)) w.porMeta(x, y, z, m & ~8 | (v ? 8 : 0)); }
        /** Clique com a mão antes de abrir a tela; true = já resolveu. */
        public boolean mao(Player p, int face) { return baldes(p); }
        protected boolean baldes(Player p) { return fMax > 0 && Fluidos.balde(w, p, this); }
        /** Valor lido pelo comparador. */
        public int medida() { return inv != null ? Stations.cheiura(inv) : enMax > 0 ? Math.min(15, (int) (en * 15L / enMax)) : fMax > 0 ? Math.min(15, (int) (fq * 15L / fMax)) : Math.min(15, (int) (Math.abs(rpm) / 16)); }
        @Override public void tick() { if ((w.tempo + x + z & 15) == 0 && mostraDados() && (Math.abs(en - enSync) * 40L > enMax || Math.abs(fq - fqSync) * 40L > fMax || ft != ftSync) && (en != enSync || fq != fqSync || ft != ftSync)) sincronizar(); }
        protected boolean mostraDados() { return enMax > 0 || fMax > 0; }
        @Override public Data sync() { enSync = en; fqSync = fq; ftSync = ft; Data d = new Data(); if (rpm != 0) d.put("r", rpm); if (tens != 0) d.put("t", tens); if (cap != 0) d.put("c", cap); if (sobre) d.put("s", true); if (en != 0) d.put("e", en); if (fq != 0) d.put("f", fq).put("ft", ft); return d; }
        @Override public void lerSync(Data d) { rpm = d.f("r"); tens = d.f("t"); cap = d.f("c"); sobre = d.b("s"); en = d.i("e"); fq = d.i("f"); ft = d.i("ft"); }
        @Override public void salvar(Data d) { if (inv != null) inv.salvar(d, "i"); if (en > 0) d.put("en", en); if (fq > 0) d.put("fq", fq).put("ft", ft); if (prog > 0) d.put("pg", prog); }
        @Override public void carregar(Data d) { if (inv != null) inv.ler(d, "i"); en = d.i("en"); fq = d.i("fq"); ft = d.i("ft"); prog = d.f("pg"); }
        /** Texto que aparece ao olhar para a máquina. */
        @Override public String info() {
            StringBuilder b = new StringBuilder(); if (bloco instanceof Cinetica.Peca) { if (sobre) b.append("§cRede sobrecarregada§7 "); else b.append(rpm == 0 ? "§7parado" : "§e" + Math.round(Math.abs(rpm)) + " RPM"); if (cap > 0) b.append(" §7força ").append(Math.round(tens)).append("/").append(Math.round(cap)); }
            if (enMax > 0) { if (b.length() > 0) b.append("  "); b.append("§c").append(curto(en)).append("§7/").append(curto(enMax)).append(" E"); } if (fMax > 0) { if (b.length() > 0) b.append("  "); b.append("§b").append(fq == 0 ? "vazio" : Fluidos.nome(ft) + " " + curto(fq)).append("§7/").append(curto(fMax)).append(" mB"); } return b.length() == 0 ? null : b.toString();
        }
        // ajudantes de tela
        protected Menu base(Player p, final Runnable valores, int n) { Menu m = new Menu(p) { @Override public void tick() { valores.run(); } }; m.val = new int[n]; m.titulo = bloco.nome; return m; }
    }
    public static String curto(int v) { return v >= 1000000 ? v / 100000 / 10f + "M" : v >= 10000 ? v / 1000 + "k" : "" + v; }

    /** Menu montável em poucas linhas. */
    public static class Tela extends Menu {
        protected final MaqBE e;
        Tela(Player p, MaqBE e, int valores) { super(p); this.e = e; val = new int[valores]; titulo = e.bloco.nome; }
        Tela s(int i, int x, int y) { slot(new Slot(e.inv, i, x, y)); return this; }
        Tela sai(int i, int x, int y) { slot(new Slot(e.inv, i, x, y).saida()); return this; }
        Tela mochila() { jogador(8, 84); return this; }
        Tela quadro(Inv i, int ini, int col, int lin, int x, int y) { grade(i, ini, col, lin, x, y); return this; }
        Tela com(Slot s) { slot(s); return this; }
        Tela filtro(Inv i, int n, int x, int y) { for (int k = 0; k < n; k++) slot(new Slot(i, k, x + k * 18, y).fantasma()); return this; }
        Tela energia(int x, int y, int v) { peca(Peca.BARRA, x, y, 12, 52).val(v, v + 1).cor(0xE04030).txt("Energia"); return this; }
        Tela tanque(int x, int y, int v, int max) { peca(Peca.TANQUE, x, y, 18, 52).val(v, max); return this; }
        Tela barra(int x, int y, int w, int h, int v, int cor, String t) { peca(Peca.BARRA, x, y, w, h).val(v, v + 1).cor(cor).txt(t); return this; }
        Tela campo(int x, int y, int w, int acao) { peca(Peca.CAMPO, x, y, w, 14).acao(acao); return this; }
        Tela seta(int x, int y, int v) { peca(Peca.SETA, x, y, 24, 16).val(v, v + 1); return this; }
        Tela fogo(int x, int y, int v) { peca(Peca.FOGO, x, y, 14, 14).val(v, v + 1); return this; }
        Tela roda(int x, int y, int v) { peca(Peca.ENGRENAGEM, x, y, 16, 16).val(v, -1); return this; }
        Tela texto(int x, int y, int w, String t, int v, int max) { peca(Peca.TEXTO, x, y, w, 9).txt(t).val(v, max).cor(0xB8C0D0); return this; }
        Tela diz(int x, int y, int w, int v, String... o) { peca(Peca.TEXTO, x, y, w, 9).ops(o).val(v, -1).cor(0xF0C060); return this; }
        Tela botao(int x, int y, int w, int acao, int v, String... o) { Peca q = peca(Peca.BOTAO, x, y, w, 14).acao(acao).val(v, -1); if (o.length > 1) q.ops(o); else q.txt(o[0]); return this; }
    }

    // ------------------------------------------------------------------ máquina de receitas
    /** Itens que servem de ingrediente numa estação. */
    private static final HashMap<String, HashSet<Item>> SERVEM = new HashMap<String, HashSet<Item>>();
    static boolean serve(String est, Item i) { HashSet<Item> h = SERVEM.get(est); if (h == null) { h = new HashSet<Item>(); for (Recipe r : Recipes.de(est)) for (Ingred g : r.in) h.addAll(g.itens()); SERVEM.put(est, h); } return h.contains(i); }
    /** Máquina com receitas: entradas, saídas, e energia elétrica ou rotação. */
    public static final class Proc extends Bloco {
        final String est; final int entra; final float vel; final int uso; final boolean gira;
        Proc(String k, String n, String est, int entra, float vel, int uso, boolean gira) { super(k, n, null); this.est = est; this.entra = entra; this.vel = vel; this.uso = uso; this.gira = gira; orient(O_FRENTE4); }
        @Override public BlockEntity novaEntidade() { return new ProcBE(entra, gira ? 0 : Math.max(8000, uso * 400)); }
    }
    /** Mesma lógica para blocos elétricos (Proc) e de eixo (Cinetica.Oficina). */
    public interface Processa { String estacao(); int entradas(); float velocidade(MaqBE e); boolean pagar(MaqBE e); int som(); }
    public static class ProcBE extends MaqBE {
        final int ne; private Recipe rec; private boolean mudou = true; private float xp;
        public ProcBE(final int entra, int cap) { ne = entra; enMax = cap; inv = new Inv(entra + 4) { @Override public boolean aceita(int i, ItemStack s) { if (i >= ne || bloco == null || !serve(est(), s.item)) return false; if (ne > 1) for (int k = 0; k < ne; k++) if (k != i && it[k] != null && it[k].igual(s)) return false; return true; } @Override public boolean extrai(int i) { return i >= ne; } }; inv.mudou = new Runnable() { @Override public void run() { mudou = true; } }; }
        String est() { return bloco instanceof Proc ? ((Proc) bloco).est : ((Processa) bloco).estacao(); }
        @Override public int[] faixa(int lado) { return new int[]{0, ne}; }
        private Recipe achar() { if (ne == 1) return Recipes.processo(est(), inv.get(0)); for (Recipe r : Recipes.de(est())) { boolean ok = true; int dif = 0; for (Ingred g : r.in) { int n = 0; for (int i = 0; i < ne; i++) if (inv.get(i) != null && g.serve(inv.get(i))) n += inv.get(i).n; if (n < g.n) { ok = false; break; } dif++; } if (ok && dif > 0) return r; } return null; }
        private boolean cabe(ItemStack s) { return s == null || sobraDe(s, false) == 0; }
        private int sobraDe(ItemStack s, boolean faz) { int n = s.n; for (int volta = 0; volta < 2; volta++) for (int i = ne; i < ne + 4 && n > 0; i++) { ItemStack t = inv.get(i); if (volta == 0 && t != null && t.igual(s)) { int k = Math.min(n, t.max() - t.n); if (faz) t.n += k; n -= k; } else if (volta == 1 && t == null) { int k = Math.min(n, s.max()); if (faz) inv.it[i] = s.copy(k); n -= k; } } return n; }
        @Override public void tick() {
            super.tick(); if (w.tempo % 5 == 0 && bloco instanceof Montagem.Movel) { ItemStack s = mostra(); if ((s == null ? null : s.item) != vistoSync) sincronizar(); } if (mudou) { mudou = false; Recipe r = achar(); if (r != rec) { rec = r; prog = 0; } } Processa q = bloco instanceof Processa ? (Processa) bloco : null; Proc pr = q == null ? (Proc) bloco : null; float v = q != null ? q.velocidade(this) : en >= pr.uso ? pr.vel : 0; boolean ok = rec != null && cabe(rec.sai);
            estado = rec == null ? 0 : !cabe(rec.sai) ? 4 : v > 0 ? 0 : q != null && pr == null && q.som() >= 0 && enMax == 0 ? sobre ? 2 : 1 : 3; if (ok && v > 0) { if (q != null ? !q.pagar(this) : !gasta(pr.uso)) return; progMax = rec.tempo; prog += v; ligar(true); if ((w.tempo + x * 7) % 32 == 0) w.som(q != null ? q.som() : Som.MAQUINA, x + 0.5, y + 0.5, z + 0.5, 0.35f, 0.9f + v * 0.05f); while (prog >= rec.tempo) { prog -= rec.tempo; terminar(); if (rec == null) break; } marcar(); } else { ligar(false); if (prog > 0 && rec == null) prog = 0; }
        }
        private void terminar() {
            Recipe r = rec; for (Ingred g : r.in) { int n = g.n; for (int i = 0; i < ne && n > 0; i++) { ItemStack s = inv.get(i); if (s != null && g.serve(s)) { int k = Math.min(n, s.n); String dv = s.item.devolve; s.n -= k; n -= k; inv.it[i] = s.n <= 0 ? null : s; if (dv != null) sobraDe(ItemStack.of(dv, k), true); } } } sobraDe(r.sai, true); if (r.extra != null && w.rng.chance(r.chance)) sobraDe(r.extra, true); xp += r.xp; rec = achar(); if (rec == null || !cabe(rec.sai)) prog = 0; mudou = false; inv.mudar(); feito(r);
        }
        protected void feito(Recipe r) {}
        /** Primeiro item de entrada, para aparecer em cima da máquina. */
        public ItemStack mostra() { if (w.cliente) return visto; for (int i = 0; i < ne; i++) if (inv.get(i) != null) return inv.get(i); return null; }
        private ItemStack visto; private com.triolevelup.sementerra.item.Item vistoSync;
        @Override public Data sync() { Data d = super.sync(); ItemStack s = mostra(); vistoSync = s == null ? null : s.item; if (s != null) d.put("m", s.item.key); return d; }
        @Override public void lerSync(Data d) { super.lerSync(d); String k = d.s("m"); visto = k.isEmpty() || com.triolevelup.sementerra.item.Items.achar(k) == null ? null : ItemStack.of(k); }
        @Override public Menu menu(Player p) {
            Tela m = new Tela(p, this, 6) { @Override public void tick() { val[0] = enMax > 0 ? en : Math.round(Math.abs(rpm)); val[1] = enMax; val[2] = (int) prog; val[3] = Math.max(1, progMax); val[4] = estado; } }; if (ne == 1) m.s(0, 52, 35); else for (int i = 0; i < ne; i++) m.s(i, 34 + i % 2 * 18, 26 + i / 2 * 18); m.sai(ne, 106, 26).sai(ne + 1, 124, 26).sai(ne + 2, 106, 44).sai(ne + 3, 124, 44); m.seta(78, 35, 2); if (enMax > 0) m.energia(10, 18, 0); else m.roda(10, 35, 0); { int dx = ne > 4 ? 74 : 34; if (enMax > 0) m.diz(dx, 68, 168 - dx, 4, "", "", "", "Sem energia", "Saída cheia"); else m.diz(dx, 68, 168 - dx, 4, "", "Parada: ligue um eixo", "Eixos sobrecarregados", "", "Saída cheia"); } m.mochila(); m.estacao = est(); return m;
        }
    }
}
