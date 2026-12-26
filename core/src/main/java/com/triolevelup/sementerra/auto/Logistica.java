package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.Slot;
import com.triolevelup.sementerra.tex.Canvas;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/** Tubos de itens: tiram de um baú e entregam em outro, com filtros e um terminal que enxerga a rede inteira. */
public final class Logistica {
    private Logistica() {}

    /** Caminho de um extrator até um inventário. */
    static final class Rota { int x, y, z, lado, dist; int[] pts; final ArrayList<long[]> filtros = new ArrayList<long[]>(); }
    /** Todas as rotas a partir de um tubo, da mais curta à mais longa. */
    static List<Rota> rotas(World w, int x, int y, int z) {
        ArrayList<Rota> o = new ArrayList<Rota>(); ArrayList<Long> f = new ArrayList<Long>(); HashMap<Long, Long> pai = new HashMap<Long, Long>(); long ini = Mth.key(x, y, z); f.add(ini); pai.put(ini, ini);
        for (int i = 0; i < f.size() && i < 1024; i++) { long k = f.get(i); int X = Mth.keyX(k), Y = Mth.keyY(k), Z = Mth.keyZ(k); Block q = w.bloco(X, Y, Z); if (!(q instanceof Maq.Tubo) || !((Maq.Tubo) q).passa(w, X, Y, Z)) continue; boolean ext = q instanceof Extrator && !(q instanceof Filtro) && k != ini; for (int d = 0; d < 6; d++) { int nx = X + Dir.X[d], ny = Y + Dir.Y[d], nz = Z + Dir.Z[d]; if (ny < 0 || ny > 255) continue; Block n = w.bloco(nx, ny, nz); long c = Mth.key(nx, ny, nz); if (n instanceof Maq.Tubo) { if (((Maq.Tubo) n).tipo == Maq.ITENS && !pai.containsKey(c)) { pai.put(c, k); f.add(c); } } else if (!ext && Maq.porta(n, Maq.ITENS)) o.add(rota(w, pai, ini, k, nx, ny, nz, Dir.opp(d))); } }
        Collections.sort(o, new Comparator<Rota>() { @Override public int compare(Rota a, Rota b) { int p = (a.filtros.isEmpty() ? 1 : 0) - (b.filtros.isEmpty() ? 1 : 0); return p != 0 ? p : a.dist - b.dist; } }); return o;
    }
    private static Rota rota(World w, HashMap<Long, Long> pai, long ini, long k, int x, int y, int z, int lado) {
        Rota r = new Rota(); r.x = x; r.y = y; r.z = z; r.lado = lado; ArrayList<Long> c = new ArrayList<Long>(); c.add(Mth.key(x, y, z)); for (long q = k; ; q = pai.get(q)) { c.add(q); if (w.bloco(Mth.keyX(q), Mth.keyY(q), Mth.keyZ(q)) instanceof Filtro) r.filtros.add(new long[]{q}); if (q == ini) break; } r.dist = c.size(); Collections.reverse(c);
        ArrayList<Integer> p = new ArrayList<Integer>(); for (int i = 0; i < c.size(); i++) { long a = c.get(i); if (i > 0 && i < c.size() - 1) { long an = c.get(i - 1), de = c.get(i + 1); if (Mth.keyX(a) - Mth.keyX(an) == Mth.keyX(de) - Mth.keyX(a) && Mth.keyY(a) - Mth.keyY(an) == Mth.keyY(de) - Mth.keyY(a) && Mth.keyZ(a) - Mth.keyZ(an) == Mth.keyZ(de) - Mth.keyZ(a)) continue; } p.add(Mth.keyX(a)); p.add(Mth.keyY(a)); p.add(Mth.keyZ(a)); } r.pts = new int[p.size()]; for (int i = 0; i < r.pts.length; i++) r.pts[i] = p.get(i); return r;
    }
    static boolean deixa(World w, Rota r, ItemStack s) { for (long[] f : r.filtros) { BlockEntity b = w.be(Mth.keyX(f[0]), Mth.keyY(f[0]), Mth.keyZ(f[0])); if (b instanceof FiltroBE && !((FiltroBE) b).passa(s)) return false; } return true; }
    /** Entrega pela melhor rota; devolve a sobra. */
    static ItemStack envia(World w, List<Rota> rs, ItemStack s, BlockEntity menos, int[] vez) {
        int n = rs.size(); if (n == 0) return s; int com = 0; while (com < n && !rs.get(com).filtros.isEmpty()) com++; for (int g = 0; g < 2 && s != null; g++) { int a = g == 0 ? 0 : com, q = g == 0 ? com : n - com; for (int i = 0; i < q && s != null; i++) { Rota r = rs.get(a + (vez == null ? i : (i + vez[0]) % q)); if (!deixa(w, r, s)) continue; BlockEntity b = w.be(r.x, r.y, r.z); if (b == null || b == menos || b.inv() == null || b instanceof TerminalBE) continue; int antes = s.n; ItemStack c = s.copy(); s = Rubrita.inserir(b, s, r.lado); if (s == null || s.n < antes) { w.pacote(c, r.pts); if (vez != null) vez[0]++; return s; } } } return s;
    }

    // ------------------------------------------------------------------ tubo extrator, filtro e coletor
    public static class PontaBE extends MaqBE {
        public void poeFiltro(String item) { filtro.add(ItemStack.of(item)); } /** Deixa passar só este item (null = tudo). */ public void soFiltro(String item) { filtro.limpar(); if (item != null) poeFiltro(item); marcar(); }
        final Inv filtro = new Inv(5); boolean exceto; private Maq.Rede rede; private List<Rota> rotas = new ArrayList<Rota>(); final int[] vez = new int[1];
        List<Rota> rotas() { Maq.Rede r = Maq.rede(w, Maq.ITENS, x, y, z); if (r != rede || r == null) { rede = r; rotas = Logistica.rotas(w, x, y, z); } return rotas; }
        boolean passa(ItemStack s) { boolean tem = false; for (int i = 0; i < 5; i++) if (filtro.get(i) != null) { tem = true; if (filtro.get(i).item == s.item) return !exceto; } return !tem || exceto; }
        @Override public void derramar() {}
        @Override public void salvar(Data d) { filtro.salvar(d, "fi"); d.put("ex", exceto); } @Override public void carregar(Data d) { filtro.ler(d, "fi"); exceto = d.b("ex"); }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 1) { exceto = !exceto; marcar(); } }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 1) { @Override public void tick() { val[0] = exceto ? 1 : 0; } }; m.texto(8, 18, 160, dica(), -1, -1).filtro(filtro, 5, 44, 42).botao(34, 64, 108, 1, 0, "Só estes itens", "Todos menos estes").mochila(); return m; }
        String dica() { return ""; } @Override public String info() { return null; }
    }
    static final class ExtratorBE extends PontaBE {
        @Override String dica() { return "Tira dos baús encostados e manda pela rede"; }
        @Override public void tick() {
            if ((w.tempo + x + z) % 8 != 0 || w.sinalEm(x, y, z) > 0) return; for (int k = 0; k < 6; k++) { int d = (int) (w.tempo / 8 + k) % 6, X = x + Dir.X[d], Y = y + Dir.Y[d], Z = z + Dir.Z[d]; if (Y < 0 || Y > 255 || w.bloco(X, Y, Z) instanceof Maq.Tubo) continue; BlockEntity b = w.be(X, Y, Z); if (b == null || b.inv() == null) continue; Inv i = b.inv(); for (int q = 0; q < i.size(); q++) { ItemStack s = i.get(q); if (s == null || !i.extrai(q) || !passa(s)) continue; ItemStack t = s.copy(Math.min(16, s.n)); int n = t.n; ItemStack r = envia(w, rotas(), t, b, vez); int foi = n - (r == null ? 0 : r.n); if (foi <= 0) continue; s.n -= foi; i.set(q, s); b.marcar(); return; } }
        }
    }
    static final class FiltroBE extends PontaBE { @Override String dica() { return "Só deixa passar o que combina com o filtro"; } @Override public boolean ativa() { return false; } }
    static final class ColetorBE extends PontaBE {
        @Override String dica() { return "Aspira itens caídos a até 4 blocos"; }
        @Override public void tick() { if ((w.tempo + x) % 4 != 0 || w.sinalEm(x, y, z) > 0) return; double X = x + 0.5, Y = y + 0.5, Z = z + 0.5; for (Entity e : w.perto(X, Y, Z, 4.5, null)) if (e instanceof ItemEnt && passa(((ItemEnt) e).st)) { ItemEnt i = (ItemEnt) e; double d = Math.sqrt(e.dist2(X, Y, Z)); if (d > 1.1) { e.vx += (X - e.x) / d * 0.16; e.vy += (Y - e.y) / d * 0.16 + 0.06; e.vz += (Z - e.z) / d * 0.16; continue; } int n = i.st.n; ItemStack r = envia(w, rotas(), i.st, null, vez); if (r == null) { i.morta = true; w.som(Som.POP, X, Y, Z, 0.2f, 1.6f); } else { i.st = r; if (r.n != n) w.evento(i, 20, r.n); } return; } }
    }
    static class Extrator extends Maq.Tubo {
        private final Maq.Nova f; Extrator(String k, String n, Maq.Nova f) { super(k, n, Maq.ITENS, 1000, 3.2f); this.f = f; }
        @Override public boolean interativo() { return true; } @Override public BlockEntity novaEntidade() { return f.nova(); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float a, float b, float c) { BlockEntity e = w.be(x, y, z); Menu q = e == null ? null : e.menu(p); if (q == null) return false; q.be = e; q.tick(); p.abrir(q); return true; }
    }
    static final class Filtro extends Extrator { Filtro() { super("tubo_filtro", "Tubo com Filtro", FiltroBE::new); } }

    // ------------------------------------------------------------------ terminal
    static final class TerminalBE extends MaqBE {
        @Override public boolean ativa() { return false; }
        /** Rotas a partir de qualquer tubo encostado. */
        List<Rota> rede() { ArrayList<Rota> l = new ArrayList<Rota>(); for (int d = 0; d < 6; d++) { int Y = y + Dir.Y[d]; if (Y < 0 || Y > 255) continue; Block b = w.bloco(x + Dir.X[d], Y, z + Dir.Z[d]); if (b instanceof Maq.Tubo && ((Maq.Tubo) b).tipo == Maq.ITENS) for (Rota r : rotas(w, x + Dir.X[d], Y, z + Dir.Z[d])) { boolean ja = false; for (Rota q : l) if (q.x == r.x && q.y == r.y && q.z == r.z) { ja = true; if (q.filtros.isEmpty() && !r.filtros.isEmpty()) q.filtros.addAll(r.filtros); } if (!ja) l.add(r); } } return l; }
        @Override public Menu menu(Player p) { return new MenuTerminal(p, this); } @Override public String info() { return null; }
    }
    /** Mostra tudo que existe na rede; clicar tira, soltar guarda. */
    static final class MenuTerminal extends Menu {
        static final int N = 45; private final TerminalBE t; private final Inv vis = new Inv(N) { @Override public int limite() { return 1000000; } }; private String busca = ""; private int pag, espera; private List<Rota> rs;
        MenuTerminal(Player p, TerminalBE t) { super(p); this.t = t; titulo = "Terminal da Rede"; alt = 212; val = new int[2]; peca(com.triolevelup.sementerra.menu.Peca.CAMPO, 8, 18, 92, 14).acao(0); peca(com.triolevelup.sementerra.menu.Peca.BOTAO, 104, 18, 14, 14).acao(1).val(-1, -1).txt("<"); peca(com.triolevelup.sementerra.menu.Peca.TEXTO, 121, 21, 24, 9).txt("%d/%m").val(0, 1).cor(0xB8C0D0); peca(com.triolevelup.sementerra.menu.Peca.BOTAO, 153, 18, 14, 14).acao(2).val(-1, -1).txt(">"); grade(vis, 0, 9, 5, 8, 36); jogador(8, 130); }
        private static String limpo(String s) { return s.toLowerCase(java.util.Locale.ROOT); }
        private void ler() {
            rs = t.rede(); HashMap<String, ItemStack> m = new HashMap<String, ItemStack>(); ArrayList<ItemStack> l = new ArrayList<ItemStack>(); String b = limpo(busca.trim()); for (Rota r : rs) { BlockEntity e = t.w.be(r.x, r.y, r.z); Inv i = e == null ? null : e.inv(); if (i == null) continue; for (int k = 0; k < i.size(); k++) { ItemStack s = i.get(k); if (s == null || !i.extrai(k) || !b.isEmpty() && !limpo(s.item.nome).contains(b)) continue; String c = s.item.key + "/" + s.gasto + (s.tag == null ? "" : s.tag.toString()); ItemStack q = m.get(c); if (q == null) { m.put(c, q = s.copy()); l.add(q); } else q.n += s.n; } }
            Collections.sort(l, new Comparator<ItemStack>() { @Override public int compare(ItemStack a, ItemStack c) { return a.n != c.n ? c.n - a.n : a.item.nome.compareTo(c.item.nome); } }); int pg = Math.max(1, (l.size() + N - 1) / N); pag = Mth.clamp(pag, 0, pg - 1); val[0] = pag + 1; val[1] = pg; for (int i = 0; i < N; i++) { int q = pag * N + i; vis.it[i] = q < l.size() ? l.get(q) : null; }
        }
        @Override public void tick() { if (p.w.cliente) return; if (espera-- <= 0) { espera = 10; ler(); } }
        @Override public void acao(int a, int v, String s) { if (a == 0) { busca = s == null ? "" : s; pag = 0; } else pag += a == 1 ? -1 : 1; espera = 0; tick(); }
        private ItemStack tira(ItemStack q, int n) { ItemStack o = null; for (Rota r : rs) { BlockEntity e = t.w.be(r.x, r.y, r.z); Inv i = e == null ? null : e.inv(); if (i == null) continue; for (int k = 0; k < i.size() && n > 0; k++) { ItemStack s = i.get(k); if (s == null || !i.extrai(k) || !s.igual(q)) continue; ItemStack c = s.tirar(Math.min(n, s.n)); i.set(k, s); e.marcar(); n -= c.n; if (o == null) o = c; else o.n += c.n; } } return o; }
        @Override public void clique(int s, int botao, int modo) {
            if (s < 0 || s >= slots.size() || slots.get(s).inv != vis) { if (s >= 0 && s < slots.size() && modo == RAPIDO) { Slot q = slots.get(s); ItemStack c = q.get(); if (c == null) return; ler(); q.set(envia(t.w, rs, c, null, null)); espera = 0; tick(); return; } super.clique(s, botao, modo); return; } if (p.w.cliente) return; ler(); if (p.cursor != null && modo != BARRA) { ItemStack c = botao == 1 ? p.cursor.tirar(1) : p.cursor, r = envia(t.w, rs, c, null, null); if (botao == 1) { if (r != null) p.cursor.n += r.n; if (p.cursor.n <= 0) p.cursor = null; } else p.cursor = r; espera = 0; tick(); return; }
            ItemStack v = vis.get(s); if (v == null || modo == JUNTAR || modo == CLONAR) return; int n = Math.min(v.n, v.max()); if (botao == 1 && modo == NORMAL) n = (n + 1) / 2; ItemStack c = tira(v, n); if (c != null) { if (modo == RAPIDO || modo == BARRA) p.dar(c); else p.cursor = c; } espera = 0; tick();
        }
    }
    static final class LixoBE extends MaqBE { LixoBE() { inv = new Inv(9) { @Override public boolean extrai(int i) { return false; } }; fMax = 1000; } @Override public void tick() { if (fq > 0) { fq = 0; ft = 0; } if (w.tempo % 40 == 0) for (int i = 0; i < 9; i++) inv.it[i] = null; } @Override public String info() { return "§7apaga tudo que entra"; } @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 0); m.quadro(inv, 0, 9, 1, 8, 35).texto(8, 58, 160, "O que ficar aqui some em 2 segundos", -1, -1).mochila(); return m; } }

    // ------------------------------------------------------------------ registro
    private static void vidro(Canvas c, int anel) { c.fill(0); int[] p = Pal.ramp(0x8A929C, 5, 0.2f); for (int i = 0; i < 16; i++) { c.set(i, 0, Maq.a(p[3])); c.set(i, 1, Maq.a(p[1])); c.set(i, 15, Maq.a(p[1])); c.set(i, 14, Maq.a(p[3])); } for (int i = 0; i < 16; i += 8) for (int y = 0; y < 16; y++) { c.set(i, y, Maq.a(anel != 0 ? anel : p[2])); c.set(i + 7, y, Maq.a(anel != 0 ? Mth.shade(anel, 0.7f) : p[1])); } }
    static void registrar() {
        int fl = Maq.t("tubo_fl", c -> { Mach.casco(c, Mach.ACO); }), nor = Maq.t("tubo_v", c -> vidro(c, 0)); String[] k = {"tubo", "tubo_extrator", "tubo_filtro", "tubo_coletor"}; int[] cor = {0, 0xE09030, 0x4AA0F0, 0xB060E0};
        for (int i = 0; i < 4; i++) { Maq.Tubo t = i == 0 ? new Maq.Tubo("tubo", "Tubo de Itens", Maq.ITENS, 1000, 3) : i == 1 ? new Extrator(k[1], "Tubo Extrator", ExtratorBE::new) : i == 2 ? new Filtro() : new Extrator(k[3], "Tubo Coletor", ColetorBE::new); Maq.r(t); t.vazado(Block.RECORTE); final int cr = cor[i]; int q = i == 0 ? nor : Maq.t("tubo_c" + i, c -> { Mach.casco(c, Mach.ACO); c.rect(3, 3, 12, 12, Maq.a(cr)); c.rect(5, 5, 10, 10, Maq.a(Mth.mix(cr, 0xFFFFFF, 0.5f))); }); t.tex(nor); t.tex[0] = fl; t.tex[1] = q; if (i > 0) t.estagios = new int[]{q}; }
        Blocks.get("tubo").dica("Liga baús e máquinas. Os itens viajam por dentro"); Blocks.get("tubo_extrator").dica("Encoste num baú: tira os itens e manda pela rede"); Blocks.get("tubo_filtro").dica("Só passa o que você escolher"); Blocks.get("tubo_coletor").dica("Aspira itens do chão para a rede");
        Maq.Bloco b = Maq.r(new Maq.Bloco("terminal", "Terminal da Rede", TerminalBE::new)); b.orient(Block.O_FRENTE4); Eletrica.face(b, Mach.ACO, "grade", "liso", "tela", null, 0x50E0A0, 0); b.dica("Encoste num tubo: veja, busque e tire itens de todos os baús da rede");
        b = Maq.r(new Maq.Bloco("lixeira", "Lixeira", LixoBE::new)); Eletrica.face(b, Mach.ESCURO, "furo", "listras", "listras", null, 0xC03028, 0); b.dica("Apaga itens e líquidos que entram");
    }
}
