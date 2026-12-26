package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Barco;
import com.triolevelup.sementerra.entity.BoiaPesca;
import com.triolevelup.sementerra.entity.Carrinho;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.tex.Art;
import com.triolevelup.sementerra.tex.Blade;
import com.triolevelup.sementerra.tex.Dyn;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;
import java.util.List;

/** Itens com comportamento: ferramentas, baldes, arcos, cajados, poções, ovos, veículos, engenhocas. */
public final class Tools {
    private Tools() {}

    /** Ferramenta comum: arar, descascar, fazer caminho. */
    public static final class Ferr extends Item {
        public final Items.Mat mat;
        Ferr(String k, String n, int t, Items.Mat m) { super(k, n); mat = m; }
        @Override public boolean usarEm(World w, Player p, ItemStack st, int x, int y, int z, int face, float hx, float hy, float hz) {
            Block b = w.bloco(x, y, z); boolean livre = !w.bloco(x, y + 1, z).solido && !w.bloco(x, y + 1, z).liquido; int novo = -1, meta = w.meta(x, y, z);
            if ((ferramenta == Tool.ENXADA) && face != 0 && livre && (b == Blocks.TERRA || b == Blocks.GRAMA || b == Blocks.PODZOL || b.key.equals("terra_roxa") || b.key.equals("terra_grossa") || b == Blocks.CAMINHO || b.key.equals("micelio"))) { novo = Blocks.TERRA_ARADA.id; meta = 0; }
            else if (ferramenta == Tool.PA && face != 0 && livre && (b == Blocks.TERRA || b == Blocks.GRAMA || b == Blocks.PODZOL)) { novo = Blocks.CAMINHO.id; meta = 0; }
            else if (ferramenta == Tool.MACHADO && b.key.endsWith("_tronco")) novo = Blocks.id(b.key.replace("_tronco", "_descascado"));
            if (novo < 0) return false;
            if (!w.bloco(x, y + 1, z).ar() && face != 0 && novo != 0 && ferramenta != Tool.MACHADO) w.quebrar(x, y + 1, z, true);
            w.por(x, y, z, novo, meta); w.som(Som.COLOCA + b.som, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1.2f); p.desgastar(st, 1); p.golpear(); return true;
        }
    }

    /** Pó de rubrita: coloca fio no chão. */
    public static final class Rubrita extends Item { Rubrita(String k, String n) { super(k, n); } }

    /** Corante: tinge ovelhas e lã. */
    public static final class Corante extends Item {
        public final int cor;
        Corante(String k, String n, int cor) { super(k, n); this.cor = cor; }
        @Override public boolean usarNela(World w, Player p, ItemStack st, Living a) { if (a instanceof Mob && ((Mob) a).tingir(cor)) { p.gastarMao(st); return true; } return false; }
        @Override public boolean usarEm(World w, Player p, ItemStack st, int x, int y, int z, int face, float hx, float hy, float hz) {
            Block b = w.bloco(x, y, z); String[] fam = {"la_", "tapete_", "concreto_", "terracota_", "vidro_", "painel_", "lampada_", "vela_", "cama_", "ceramica_", "tijolo_"};
            for (String f : fam) if (b.key.startsWith(f) || b.key.equals("terracota") && f.equals("terracota_") || b.key.equals("vidro") && f.equals("vidro_")) { Block n = Blocks.achar(f + Blocks.COR[cor]); if (n == null || n == b || f.equals("cama_")) return false; w.por(x, y, z, n, w.meta(x, y, z)); p.gastarMao(st); return true; }
            return false;
        }
    }

    /** Prato com efeito. */
    public static final class Prato extends Item {
        public final int ef, seg, niv;
        Prato(String k, String n, int ef, int seg, int niv) { super(k, n); this.ef = ef; this.seg = seg; this.niv = niv; if (ef >= 0) dica = Fx.NOME[ef] + (niv > 0 ? " II" : "") + " (" + seg + " s)"; }
        @Override public void consumido(World w, Player p, ItemStack st) { if (ef >= 0) p.efeito(ef, seg * 20, niv); if (key.equals("leite_frasco")) p.curarEfeitos(); }
    }

    /** Carne de criatura-semente: cor, nome e efeito vêm do DNA. */
    public static final class CarneSemente extends Item {
        final boolean assada;
        CarneSemente(String k, String n, boolean a) { super(k, n); assada = a; raridade = 1; }
        static long dna(ItemStack s) { return s.tag == null ? 0 : s.tag.l("dna"); }
        @Override public String nome(ItemStack s) { if (s.tag == null) return nome; return (assada ? "Carne Assada de " : "Carne de ") + Genome.nome(dna(s)); }
        @Override public int icone(ItemStack s) { if (s.tag == null) return icone; final long d = dna(s); return Dyn.tile("cs" + assada + d, c -> { int cor = Genome.corA(d); Art.carne(c, assada ? Mth.mix(cor, 0x7A4420, 0.55f) : Mth.mix(cor, 0xE05A5A, 0.35f), Genome.corB(d)); }); }
        @Override public void consumido(World w, Player p, ItemStack s) { if (s.tag == null) return; int e = Genome.efeitoCarne(dna(s)); if (e >= 0) p.efeito(e, assada ? 900 : 300, 0); if (!assada && w.rng.chance(0.25f)) p.efeito(Fx.FOME, 300, 0); }
        @Override public void descrever(ItemStack s, List<String> o) { if (s.tag == null) return; int e = Genome.efeitoCarne(dna(s)); if (e >= 0) o.add("Efeito: " + Fx.NOME[e]); }
    }

    // ------------------------------------------------------------------ baldes
    static final String[][] BALDES = {{"agua", "Água", "3F76E4"}, {"lava", "Lava", "F07A18"}, {"oleo", "Óleo", "2A2014"}, {"seiva", "Seiva", "42CCA4"}, {"calda", "Calda", "E09A3A"}};
    private static void baldes() {
        Item v = r("balde", "Balde", c -> Art.balde(c, -1)).pilha(16);
        v.noAr = (w, p, st) -> {
            World.Raio q = mira(w, p, 5, true); if (q == null) return false; Block b = w.bloco(q.x, q.y, q.z);
            if (!b.liquido || w.meta(q.x, q.y, q.z) != 0) return false;
            for (String[] s : BALDES) if (b.key.equals(s[0])) { w.ar(q.x, q.y, q.z); w.som(Som.BALDE, p.x, p.y, p.z, 0.8f, 1); trocar(p, st, ItemStack.of("balde_" + s[0])); return true; }
            return false;
        };
        for (final String[] s : BALDES) { final int cor = Integer.parseInt(s[2], 16); Item b = r("balde_" + s[0], "Balde de " + s[1], c -> Art.balde(c, cor)).pilha(1); b.devolve = "balde"; if (s[0].equals("lava")) b.combustivel = 20000; if (s[0].equals("oleo")) b.combustivel = 6400;
            b.noAr = (w, p, st) -> {
                World.Raio q = mira(w, p, 5, false); if (q == null) return false; int x = q.x, y = q.y, z = q.z; Block a = w.bloco(x, y, z); if (!a.substituivel && !(a.shape == com.triolevelup.sementerra.block.Shapes.CRUZ)) { x += Dir.X[q.face]; y += Dir.Y[q.face]; z += Dir.Z[q.face]; a = w.bloco(x, y, z); }
                if (a.solido && !a.substituivel) return false;
                if (s[0].equals("agua") && w.dim.semAgua) { w.fx(Fxs.VAPOR, x + 0.5, y + 0.5, z + 0.5, 12, 0.4f, 0.05f, 0); w.som(Som.GELO, x, y, z, 0.7f, 1.8f); trocar(p, st, ItemStack.of("balde")); return true; }
                if (!a.ar() && !a.liquido) w.quebrar(x, y, z, true);
                Block l = Blocks.get(s[0]); w.por(x, y, z, l, 0); l.colocado(w, x, y, z, 0, p, st); w.som(Som.BALDE, x, y, z, 0.8f, 0.8f); trocar(p, st, ItemStack.of("balde")); return true;
            }; }
        Item l = r("balde_leite", "Balde de Leite", c -> Art.balde(c, 0xF8F8F4)).pilha(1); l.aba = Items.C; l.sempreCome = true; l.bebida = true; l.duracao = 32; l.devolve = "balde"; l.dica = "Remove todos os efeitos";
        Item f = r("frasco", "Frasco de Vidro", c -> Art.frasco(c, 0, false)); f.aba = Items.M;
        f.noAr = (w, p, st) -> { World.Raio q = mira(w, p, 5, true); if (q == null) return false; Block b = w.bloco(q.x, q.y, q.z); if (b == Blocks.AGUA || b == Blocks.GELO) { trocar(p, st, ItemStack.of("frasco_agua")); w.som(Som.AGUA, p.x, p.y, p.z, 0.6f, 1.4f); return true; } if (b.key.equals("colmeia_selvagem")) { trocar(p, st, ItemStack.of("mel_frasco")); return true; } return false; };
        Item fa = r("frasco_agua", "Frasco de Água", c -> Art.frasco(c, 0x3F76E4, true)).pilha(16); fa.aba = Items.M; fa.bebida = true; fa.sempreCome = true; fa.duracao = 32; fa.devolve = "frasco";
    }
    /** Troca uma unidade do item na mão por outro. */
    static void trocar(Player p, ItemStack st, ItemStack novo) { if (p.criativo()) return; if (st.n == 1) p.inv.set(p.mao, novo); else { st.n--; p.dar(novo); } }
    public static World.Raio mira(World w, Player p, double d, boolean liq) { float cp = Mth.cos(p.pitch * Mth.RAD); return w.raio(p.x, p.y + p.olhos(), p.z, Mth.sin(p.yaw * Mth.RAD) * cp, -Mth.sin(p.pitch * Mth.RAD), -Mth.cos(p.yaw * Mth.RAD) * cp, d, liq); }

    private static Item r(String k, String n, com.triolevelup.sementerra.tex.Painter t) { return Items.reg(new Item(k, n)).icone(Tiles.def("i_" + k, t)).aba(Items.F); }

    // ------------------------------------------------------------------ arcos
    /** Tipos de flecha: chave, nome, cor da ponta. */
    public static final String[][] FLECHAS = {{"flecha", "Flecha", "C8CCD4"}, {"flecha_fogo", "Flecha de Fogo", "FF8A20"}, {"flecha_gelo", "Flecha de Gelo", "A0E0FF"}, {"flecha_veneno", "Flecha Venenosa", "6ABF3A"}, {"flecha_explosiva", "Flecha Explosiva", "D03028"}, {"flecha_lume", "Flecha Luminosa", "FFF0A0"}, {"flecha_raio", "Flecha Elétrica", "60F0FF"}, {"flecha_corda", "Flecha com Corda", "B8925A"}};

    public static final class Arco extends Item {
        final float forca; final boolean besta; final int rapido;
        Arco(String k, String n, float forca, boolean besta, int rapido, int dur) { super(k, n); this.forca = forca; this.besta = besta; this.rapido = rapido; pilha = 1; durabilidade = dur; duracao = 72000; aoSoltar = true; aba = 7; cura = 12; dica = "Dano " + (int) (forca * 6) + " com carga total"; }
        static int flecha(Player p) { for (int i = 0; i < 36; i++) { ItemStack s = p.inv.get(i); if (s != null && s.item.key.startsWith("flecha")) return i; } return -1; }
        @Override public boolean usar(World w, Player p, ItemStack st) { return p.criativo() || flecha(p) >= 0; }
        @Override public void soltou(World w, Player p, ItemStack st, int t) {
            float c = Math.min(1, t / (float) rapido); c = besta ? (c >= 1 ? 1 : 0) : (c * c + c * 2) / 3; if (c < 0.12f) return;
            int i = flecha(p); if (i < 0 && !p.criativo()) return; ItemStack f = i < 0 ? ItemStack.of("flecha") : p.inv.get(i).copy(1); boolean inf = st.enc("infinito") > 0 && f.item.key.equals("flecha");
            int n = 1 + st.enc("multiplo") * 2;
            for (int k = 0; k < n; k++) {
                Projetil q = new Projetil(p, Projetil.FLECHA, f); q.mirar(p.yaw + (k - n / 2) * 8, p.pitch, c * (besta ? 3.4f : 3f), besta ? 0.4f : 1f);
                q.dano = 2 * forca + st.enc("poder") * 0.5f + (st.enc("poder") > 0 ? 0.5f : 0); q.critico = c >= 1; q.empurra = st.enc("impacto"); if (st.enc("chama") > 0) q.fogo = 2000; q.pegavel = !p.criativo() && !inf && k == n / 2; w.nascer(q);
            }
            if (!p.criativo() && !inf) { ItemStack s = p.inv.get(i); s.n--; p.inv.set(i, s); }
            w.som(Som.ARCO, p.x, p.y + 1.4, p.z, 1, 0.8f + c * 0.4f); p.desgastar(st, 1);
        }
    }

    // ------------------------------------------------------------------ poções
    /** Poções: nome, efeito, segundos, nível, ingrediente. */
    public static final Object[][] POCOES = {{"Velocidade", Fx.VELOCIDADE, 180, "acucar"}, {"Cura", -2, 1, "fatia_melancia"}, {"Regeneração", Fx.REGENERACAO, 45, "lagrima_abismo"}, {"Força", Fx.FORCA, 180, "po_brasa"}, {"Resistência ao Fogo", Fx.ANTIFOGO, 180, "fel_magma"}, {"Visão Noturna", Fx.VISAO, 180, "cenoura"}, {"Invisibilidade", Fx.INVISIVEL, 180, "tinta_lume"}, {"Respiração Aquática", Fx.RESPIRAR, 180, "concha"}, {"Supersalto", Fx.SALTO, 180, "pata_coelho"}, {"Queda de Pluma", Fx.PLUMA, 90, "membrana"},
            {"Veneno", Fx.VENENO, 45, "olho_aranha"}, {"Fraqueza", Fx.FRAQUEZA, 90, "carne_podre"}, {"Lentidão", Fx.LENTIDAO, 90, "gosma"}, {"Dano", -3, 1, "dente"}, {"Resistência", Fx.RESISTENCIA, 90, "casco"}, {"Pressa", Fx.PRESSA, 180, "guarana"}, {"Sorte", Fx.SORTE, 300, "esmeralda"}, {"Levitação", Fx.LEVITAR, 12, "fruta_estelar"}, {"Vampirismo", Fx.VAMPIRO, 90, "carne_semente"}, {"Congelamento", Fx.GELO, 20, "gelo_azul"}, {"Espinhos", Fx.ESPINHOS, 120, "cacto"}, {"Definhar", Fx.DEFINHAR, 30, "olho_vazio"}};
    public static int corPocao(int i) { int e = (Integer) POCOES[i][1]; return e == -2 ? 0xF03A3A : e == -3 ? 0x5A1A2A : Fx.COR[e]; }
    public static ItemStack pocao(int tipo, int mod, boolean arremesso) { ItemStack s = ItemStack.of(arremesso ? "pocao_arremesso" : "pocao"); s.tag().put("p", tipo).put("m", mod); return s; }
    /** Aplica a poção (m: 0 normal, 1 longa, 2 forte). */
    public static void aplicar(Living a, ItemStack s, Living autor, float q) {
        if (s.tag == null) return; int t = s.tag.i("p"), m = s.tag.i("m"); if (t < 0 || t >= POCOES.length) return; int e = (Integer) POCOES[t][1], seg = (Integer) POCOES[t][2]; boolean mv = Swords.mortoVivo(a);
        if (e == -2 || e == -3) { float v = (m == 2 ? 8 : 4) * q; if ((e == -2) != mv) a.curar(v); else a.ferir(v, autor, "magia"); } else a.efeito(e, (int) (seg * 20 * q * (m == 1 ? 2.4f : m == 2 ? 0.5f : 1)), m == 2 ? 1 : 0);
    }
    public static final class Pocao extends Item {
        final boolean arr;
        Pocao(String k, String n, boolean arr) { super(k, n); this.arr = arr; pilha = 16; aba = -1; if (!arr) { bebida = true; sempreCome = true; duracao = 32; devolve = "frasco"; } }
        @Override public String nome(ItemStack s) { if (s.tag == null) return nome; int m = s.tag.i("m"); return (arr ? "Poção Arremessável de " : "Poção de ") + POCOES[s.tag.i("p")][0] + (m == 2 ? " II" : m == 1 ? " (longa)" : ""); }
        @Override public int icone(ItemStack s) { if (s.tag == null) return icone; final int c1 = corPocao(s.tag.i("p")); return Dyn.tile("po" + arr + c1, c -> Art.pocao(c, c1, arr)); }
        @Override public void consumido(World w, Player p, ItemStack st) { aplicar(p, st, p, 1); }
        @Override public boolean usar(World w, Player p, ItemStack st) { if (!arr) return false; Projetil q = new Projetil(p, Projetil.POCAO, st.copy(1)); q.mirar(p.yaw, p.pitch - 15, 0.6f, 0.5f); w.nascer(q); w.som(Som.ARCO, p.x, p.y + 1, p.z, 0.5f, 0.6f); p.gastarMao(st); return true; }
        @Override public void descrever(ItemStack s, List<String> o) { if (s.tag == null) return; int t = s.tag.i("p"), e = (Integer) POCOES[t][1], seg = (Integer) POCOES[t][2], m = s.tag.i("m"); if (e >= 0) o.add((Fx.ruim(e) ? "- " : "+ ") + Fx.NOME[e] + (m == 2 ? " II" : "") + " " + (int) (seg * (m == 1 ? 2.4f : m == 2 ? 0.5f : 1)) + " s"); }
    }

    // ------------------------------------------------------------------ cajados
    private static void cajado(String k, String n, final int cor, int mana, final int elem, String dica) {
        Item i = r("cajado_" + k, "Cajado " + n, c -> Art.cajado(c, 0x7A5434, cor)).pilha(1).raro(2).dica(dica); i.durabilidade = 420; i.custoMana = mana; i.empunha = true; i.dano = 4;
        i.noAr = (w, p, st) -> { if (!p.criativo()) { if (p.mana < st.item.custoMana) { p.msg("Mana insuficiente"); return false; } p.mana -= st.item.custoMana; } magia(w, p, elem, cor); w.som(Som.FEITICO, p.x, p.y + 1.4, p.z, 0.8f, 0.8f + elem * 0.08f); p.desgastar(st, 1); p.golpear(); return true; };
    }
    /** Lança um feitiço (usado por cajados e por criaturas). */
    public static void magia(World w, Living p, int elem, int cor) {
        switch (elem) {
            case 3: p.curar(6); for (Entity e : w.perto(p.x, p.y, p.z, 6, p)) if (e instanceof Player) ((Living) e).curar(6); w.fx(Fxs.CORACAO, p.x, p.y + 1.5, p.z, 12, 0.8f, 0.05f, 0); break;
            case 4: for (Entity e : w.perto(p.x, p.y, p.z, 6, p)) if (e instanceof Living) { ((Living) e).empurrar(e.x - p.x, e.z - p.z, 1.4f); e.vy = 0.6; } p.vy = 0.9; p.queda = 0; w.velocidadeMudou(p); w.fx(Fxs.ONDA, p.x, p.y + 0.3, p.z, 1, 5, 0, cor); break;
            case 5: { int d = Dir.fromYaw(p.yaw), e = Dir.rot(d, 1); for (int a = -2; a <= 2; a++) for (int h = 0; h < 3; h++) { int x = p.bx() + Dir.X[d] * 3 + Dir.X[e] * a, y = p.by() + h, z = p.bz() + Dir.Z[d] * 3 + Dir.Z[e] * a; if (w.id(x, y, z) == 0) w.por(x, y, z, Blocks.get("pedregulho_musgoso"), 0); } break; }
            case 6: { double[] v = dirDe(p); World.Raio q = w.raio(p.x, p.y + p.olhos(), p.z, v[0], v[1], v[2], 24, false); double X = q == null ? p.x + v[0] * 24 : q.px - v[0] * 0.6, Y = q == null ? p.y + v[1] * 24 : q.py - (q.face == 0 ? 2 : 0), Z = q == null ? p.z + v[2] * 24 : q.pz - v[2] * 0.6; w.fx(Fxs.PORTAL, p.x, p.y + 1, p.z, 24, 0.5f, 0.1f, 0); if (w.livre(X - 0.3, Y, Z - 0.3, X + 0.3, Y + 1.8, Z + 0.3)) { w.teleportar(p, X, Y, Z); p.queda = 0; w.som(Som.TELEPORTE, X, Y, Z, 1, 1.2f); } break; }
            case 7: { World.Raio q = p instanceof Player ? mira(w, (Player) p, 20, false) : null; if (q != null) { int x = q.x + Dir.X[q.face], y = q.y + Dir.Y[q.face], z = q.z + Dir.Z[q.face]; if (w.id(x, y, z) == 0) w.por(x, y, z, Blocks.get("luz_magica"), 0); } break; }
            case 8: if (p instanceof Player) for (int i = 0; i < 2; i++) { Mob m = Species.criar("espirito_lobo"); m.pos(p.x + w.rng.range(-2, 2), p.y + 0.5, p.z + w.rng.range(-2, 2)); m.dono = ((Player) p).nick; m.manso = true; m.vidaCurta = 900; w.nascer(m); } break;
            default: { Projetil q = new Projetil(p, Projetil.ORBE, null); q.elem = elem; q.cor = cor; q.dano = elem == 9 ? 12 : 7; q.mirar(p.yaw, p.pitch, elem == 2 ? 2.4f : 1.5f, 0); w.nascer(q); }
        }
    }
    public static double[] dirDe(Living p) { float cp = Mth.cos(p.pitch * Mth.RAD); return new double[]{Mth.sin(p.yaw * Mth.RAD) * cp, -Mth.sin(p.pitch * Mth.RAD), -Mth.cos(p.yaw * Mth.RAD) * cp}; }

    // ------------------------------------------------------------------ registro
    static void init() {
        baldes();
        Item i = r("tesoura", "Tesoura", c -> Art.tesoura(c, 0xC8CED6)).pilha(1); i.durabilidade = 238; i.ferramenta = Tool.TESOURA; i.nivel = 1; i.eficiencia = 5; i.usoAlvo((w, p, st, a) -> { if (a instanceof Mob && ((Mob) a).tosquiar()) { p.desgastar(st, 1); w.som(Som.CLIQUE, a.x, a.y, a.z, 1, 1.4f); return true; } return false; });
        i = r("isqueiro", "Isqueiro", Art::isqueiro).pilha(1); i.durabilidade = 64;
        i.noBloco = (w, p, st, x, y, z, f) -> { Block b = w.bloco(x, y, z); w.som(Som.ISQUEIRO, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1); p.desgastar(st, 1); if (b.key.equals("tnt") || b.key.equals("abobora_esculpida")) { if (b.key.equals("tnt")) { b.explodido(w, x, y, z, 0); w.ar(x, y, z); } else w.por(x, y, z, Blocks.get("abobora_acesa"), w.meta(x, y, z)); return true; } int X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; if (w.id(X, Y, Z) != 0) return false; w.por(X, Y, Z, Blocks.FOGO, 0); Blocks.FOGO.colocado(w, X, Y, Z, 0, p, st); return true; };
        Item fo = Items.get("farinha_osso"); fo.noBloco = (w, p, st, x, y, z, f) -> { if (!w.bloco(x, y, z).adubar(w, x, y, z, w.meta(x, y, z), w.rng)) return false; w.fx(Fxs.FELIZ, x + 0.5, y + 0.8, z + 0.5, 12, 0.5f, 0.02f, 0); p.gastarMao(st); return true; };
        // arcos e escudos
        arco("arco", "Arco", 1, 20, 384, 0x9A6A3A); arco("arco_longo", "Arco Longo Élfico", 1.35f, 26, 620, 0x5A9A5A); arco("arco_osso", "Arco de Osso", 1.15f, 18, 450, 0xE4DCC0); arco("arco_titanio", "Arco Composto", 1.6f, 16, 1200, 0x8E98AE); arco("arco_estelar", "Arco Estelar", 2.2f, 14, 2400, 0xC8D4FF);
        Item be = Items.reg(new Arco("besta", "Besta", 1.7f, true, 25, 465)).icone(Tiles.def("i_besta", c -> Blade.besta(c, 0x7A5434, 0xA0A8B4))); be.aba = 7; be = Items.reg(new Arco("besta_repetidora", "Besta Repetidora", 1.5f, true, 9, 900)).icone(Tiles.def("i_besta_repetidora", c -> Blade.besta(c, 0x3A3A44, 0xE2B450))); be.raridade = 2;
        for (final String[] q : FLECHAS) { final int cor = Integer.parseInt(q[2], 16); r(q[0], q[1], c -> Blade.flecha(c, cor, q[0].equals("flecha") ? 0xF0F0F0 : cor)); }
        String[][] es = {{"madeira", "Escudo de Madeira", "336", "A07A4A", "8A9098", "C83A2A"}, {"ferro", "Escudo de Ferro", "620", "C8CED6", "6A7078", "3A6AC8"}, {"titanio", "Escudo de Titânio", "1600", "8E98AE", "2E3446", "40D8F0"}, {"prisma", "Escudo Prismático", "2200", "E0C8FF", "7AE0F0", "FFFFFF"}};
        for (final String[] q : es) { i = r("escudo_" + q[0], q[1], c -> Blade.escudo(c, Integer.parseInt(q[3], 16), Integer.parseInt(q[4], 16), Integer.parseInt(q[5], 16))).pilha(1); i.durabilidade = Integer.parseInt(q[2]); i.escudo = true; i.duracao = 72000; i.dica = "Segure usar para bloquear"; }
        // pesca, criaturas
        i = r("vara_pesca", "Vara de Pescar", c -> Art.vara(c, 0x9A7040)).pilha(1); i.durabilidade = 64; i.empunha = true; i.noAr = Tools::pescar; i = r("vara_pesca_bambu", "Vara de Bambu Reforçada", c -> Art.vara(c, 0x7AA83A)).pilha(1); i.durabilidade = 220; i.empunha = true; i.noAr = Tools::pescar;
        r("laco", "Laço", c -> Art.laco(c, 0xB8925A)).dica("Prende uma criatura para puxá-la").usoAlvo((w, p, st, a) -> { if (!(a instanceof Mob) || ((Mob) a).esp.chefe) return false; Mob m = (Mob) a; if (m.lacoDe != null) { m.lacoDe = null; p.dar(ItemStack.of("laco")); } else { m.lacoDe = p; p.gastarMao(st); } return true; });
        r("sela", "Sela", c -> Art.sela(c, 0x9A5A2E)).pilha(1).dica("Para cavalos, antas, onças e criaturas-semente grandes").usoAlvo((w, p, st, a) -> { if (a instanceof Mob && ((Mob) a).selar()) { p.gastarMao(st); return true; } return false; });
        r("etiqueta", "Etiqueta de Nome", c -> Art.papel(c, 0xE8D8A0)).dica("Renomeie na bigorna e use numa criatura").usoAlvo((w, p, st, a) -> { if (a instanceof Mob && st.tag != null && st.tag.has("nome")) { ((Mob) a).apelido = st.tag.s("nome"); p.gastarMao(st); return true; } return false; });
        // orientação
        r("bussola", "Bússola", c -> Art.bussola(c, 0xB0B6C0, false)).dica("Aponta para o ponto de renascimento"); r("relogio", "Relógio", c -> Art.bussola(c, 0xF0C040, true)); r("mapa", "Mapa", Art::mapa).pilha(1).dica("Mostra os arredores"); r("bestiario", "Bestiário", c -> Art.livro(c, 0x2A6A4A, 0xF0D060)).pilha(1).dica("Registra as criaturas encontradas"); r("guia", "Guia de Sementerra", c -> Art.livro(c, 0x3A5AA8, 0x7CF0A0)).pilha(1).dica("Manual do jogo"); r("luneta", "Luneta", c -> Art.tubo(c, 0xD8A040)).pilha(1).dica("Segure para aproximar a visão").duracao = 72000;
        i = r("livro_encantado", "Livro Encantado", c -> Art.livro(c, 0x7A3AB0, 0xF0A0FF)).pilha(1).raro(2); i.aba = -1;
        // arremessáveis
        arremesso("bola_neve", Projetil.NEVE, 1.5f); arremesso("ovo", Projetil.OVO, 1.5f); arremesso("perola_vazio", Projetil.PEROLA, 1.5f);
        i = r("olho_guia", "Olho-Guia", c -> Art.olho(c, 0x4AC090, 0xFFD040)).dica("Voa na direção da fortaleza mais próxima"); i.noAr = (w, p, st) -> { int[] a = w.localizar("fortaleza_vazio", p.bx(), p.bz()); if (a == null) { p.msg("O olho não sente nada nesta dimensão"); return false; } Projetil q = new Projetil(p, Projetil.OLHO, st.copy(1)); double dx = a[0] - p.x, dz = a[1] - p.z, d = Math.max(1, Math.sqrt(dx * dx + dz * dz)); q.vx = dx / d * 0.5; q.vz = dz / d * 0.5; q.vy = d < 14 ? -0.4 : 0.25; w.nascer(q); w.som(Som.PORTAL, p.x, p.y, p.z, 0.6f, 1.6f); p.gastarMao(st); return true; };
        r("faca_arremesso", "Faca de Arremesso", c -> Blade.espada(c, Swords.FORMA.get("adaga"), 0xD0D6DE, 0x4A4A52, 0x2A2A30, -1, -1)).pilha(16).uso((w, p, st) -> { Projetil q = new Projetil(p, Projetil.FACA, st.copy(1)); q.dano = 5; q.mirar(p.yaw, p.pitch, 2f, 0.5f); w.nascer(q); w.som(Som.ARCO, p.x, p.y + 1, p.z, 0.6f, 1.5f); p.gastarMao(st); return true; });
        // DNA
        i = r("seringa", "Seringa de DNA", c -> Art.seringa(c, -1)).pilha(16).dica("Colha DNA de criaturas-semente"); i.naCriatura = (w, p, st, a) -> { if (!(a instanceof Mob)) return false; Mob m = (Mob) a; long d = m.dna != 0 ? m.dna : Genome.deEspecie(m.esp); ItemStack n = ItemStack.of("dna"); n.tag().put("dna", d); p.gastarMao(st); p.dar(n); a.ferir(1, null, "espinho"); w.som(Som.AGUA, a.x, a.y, a.z, 0.6f, 1.8f); return true; };
        Item dn = Items.reg(new Item("dna", "Amostra de DNA") {
            @Override public String nome(ItemStack s) { return s.tag == null ? nome : "DNA de " + Genome.nome(s.tag.l("dna")); }
            @Override public int icone(ItemStack s) { if (s.tag == null) return icone; final int c1 = Genome.corA(s.tag.l("dna")); return Dyn.tile("dn" + c1, c -> Art.seringa(c, c1)); }
            @Override public void descrever(ItemStack s, List<String> o) { if (s.tag != null) Genome.descrever(s.tag.l("dna"), o); }
        }).icone(Tiles.def("i_dna", c -> Art.seringa(c, 0x60E890))).aba(Items.M).pilha(1); dn.raridade = 1;
        Item od = Items.reg(new Item("ovo_dna", "Ovo-Semente") {
            @Override public String nome(ItemStack s) { return s.tag == null ? nome : "Ovo de " + Genome.nome(s.tag.l("dna")); }
            @Override public int icone(ItemStack s) { if (s.tag == null) return icone; final long d = s.tag.l("dna"); return Dyn.tile("od" + d, c -> Art.ovo(c, Genome.corA(d), Genome.corB(d))); }
            @Override public boolean usarEm(World w, Player p, ItemStack st, int x, int y, int z, int f, float hx, float hy, float hz) { Mob m = Species.criarDna(st.tag == null ? w.rng.nextLong() : st.tag.l("dna")); m.pos(x + Dir.X[f] + 0.5, y + (f == 1 ? 1 : f == 0 ? -m.alt : 0), z + Dir.Z[f] + 0.5); if (st.tag != null && st.tag.b("filhote")) m.bebe = 6000; if (st.tag != null && st.tag.b("manso")) { m.manso = true; m.dono = p.nick; } w.nascer(m); p.gastarMao(st); return true; }
            @Override public void descrever(ItemStack s, List<String> o) { if (s.tag != null) Genome.descrever(s.tag.l("dna"), o); }
        }).icone(Tiles.def("i_ovo_dna", c -> Art.ovo(c, 0x7CF0A0, 0xE8C84A))).aba(12).pilha(16); od.raridade = 1;
        // poções
        Items.reg(new Pocao("pocao", "Poção", false)).icone(Tiles.def("i_pocao", c -> Art.pocao(c, 0xE060C0, false))); Items.reg(new Pocao("pocao_arremesso", "Poção Arremessável", true)).icone(Tiles.def("i_pocao_arremesso", c -> Art.pocao(c, 0xE060C0, true)));
        // cajados
        cajado("fogo", "de Fogo", 0xFF6A1A, 5, 0, "Bola de fogo"); cajado("gelo", "de Gelo", 0x9AE8FF, 4, 1, "Congela o alvo"); cajado("raio", "do Raio", 0xFFF060, 6, 2, "Descarga elétrica veloz"); cajado("cura", "da Cura", 0xFF7AB0, 8, 3, "Cura você e aliados"); cajado("vento", "do Vento", 0xD8F8E8, 5, 4, "Salta e empurra inimigos"); cajado("terra", "da Terra", 0x8A6A3A, 5, 5, "Ergue um muro de pedra"); cajado("vazio", "do Vazio", 0xA050F0, 6, 6, "Teleporta para onde olhar"); cajado("luz", "da Luz", 0xFFF4B0, 1, 7, "Cria luz permanente"); cajado("almas", "das Almas", 0x60F0C0, 12, 8, "Invoca lobos espirituais"); cajado("estelar", "Estelar", 0xC0D0FF, 9, 9, "Orbe estelar explosivo");
        // engenhocas
        r("chave", "Chave Inglesa", c -> Art.chave(c, 0xD8A040)).pilha(1).dica("Gira máquinas; agachado, recolhe. Monta veículos no Chassi").usoBloco((w, p, st, x, y, z, f) -> com.triolevelup.sementerra.auto.AutoBlocks.chave(w, p, x, y, z, f));
        r("cola", "Cola de Montagem", c -> Art.garrafa(c, 0xF0E8D0, 0xD04A3A)).pilha(1).dica("Une blocos ao Chassi. Agachado, cola tudo o que está ligado").usoBloco((w, p, st, x, y, z, f) -> com.triolevelup.sementerra.auto.Veiculos.colar(w, p, st, x, y, z)).durabilidade = 120; r("controle", "Controle Remoto", c -> Art.cartao(c, 0x3A3D45)).pilha(1).dica("Liga e desliga aparelhos à distância (use num receptor)").usoBloco((w, p, st, x, y, z, f) -> { if (!w.bloco(x, y, z).key.equals("receptor")) return false; st.tag().put("x", x).put("y", y).put("z", z); p.msg("Controle vinculado"); return true; }).uso((w, p, st) -> { if (st.tag == null) return false; int x = st.tag.i("x"), y = st.tag.i("y"), z = st.tag.i("z"); if (!w.bloco(x, y, z).key.equals("receptor")) { p.msg("Receptor fora de alcance"); return false; } w.porMetaAviso(x, y, z, w.meta(x, y, z) ^ 1); w.som(Som.CLIQUE, p.x, p.y, p.z, 0.6f, 1.6f); return true; });
        eletrico("furadeira", "Furadeira Elétrica", Tool.MULTI, 6, 18, 20000, c -> { Art.motor(c, 0xE0A030); c.line(12, 8, 15, 8, 0xFFE8ECF2); }, "Pica pedra, terra e madeira em alta velocidade"); eletrico("motosserra", "Motosserra", Tool.MACHADO, 6, 30, 20000, c -> { Art.motor(c, 0xD04A2A); for (int k = 10; k < 16; k++) { c.set(k, 7, 0xFFE8ECF2); c.set(k, 9, 0xFF8A9098); c.set(k, 8, 0xFFB8BEC8); } }, "Derruba a árvore inteira"); eletrico("furadeira_titanio", "Perfuratriz de Titânio", Tool.MULTI, 7, 34, 80000, c -> { Art.motor(c, 0x40C8E8); c.line(12, 8, 15, 8, 0xFFE8ECF2); c.line(12, 9, 14, 9, 0xFFA0A8B4); }, "A mais rápida; abre túneis de 3×3");
        i = r("bateria", "Bateria Portátil", c -> Art.bateria(c, 0x40C860)).pilha(1); i.energiaMax = 40000; i.dica = "Recarregue num Carregador; alimenta itens elétricos"; i = r("bateria_avancada", "Bateria de Cristal", c -> Art.bateria(c, 0x60C8F8)).pilha(1).raro(2); i.energiaMax = 400000; i.dica = "Recarregue num Carregador; alimenta itens elétricos";
        i = r("mochila_jato", "Mochila a Jato", c -> Art.jato(c, 0x8A94A4)).pilha(1).raro(2); i.vestir = 2; i.protecao = 3; i.energiaMax = 60000; i.dica = "Segure pular para voar"; i = r("planador", "Asa-Delta", c -> Art.planador(c, 0xE86A3A, 0x8A6438)).pilha(1).raro(1); i.vestir = 2; i.durabilidade = 432; i.dica = "Pule no ar para planar"; i = r("asas_estelares", "Asas Estelares", c -> Art.planador(c, 0xC8D4FF, 0xFFE48A)).pilha(1).raro(4); i.vestir = 2; i.protecao = 6; i.durabilidade = 3000; i.dica = "Plana muito mais longe; impulso ao pular"; i = r("botas_mola", "Botas de Mola", c -> { Blade.armadura(c, 0, 1, 0x8A94A4, 0xE0B050, -1); }).pilha(1); i.vestir = 0; i.protecao = 2; i.durabilidade = 300; i.dica = "Pulos altos e sem dano de queda";
        r("gancho", "Gancho de Escalada", c -> { Art.corda(c, 0xB8925A); c.line(10, 1, 14, 5, 0xFFC8CED6); c.line(14, 1, 14, 5, 0xFFC8CED6); }).pilha(1).dica("Puxa você até onde mirar").uso((w, p, st) -> { Projetil q = new Projetil(p, Projetil.GANCHO, null); q.mirar(p.yaw, p.pitch, 2.6f, 0); w.nascer(q); w.som(Som.ARCO, p.x, p.y + 1, p.z, 0.7f, 0.7f); return true; });
        i = r("gorro_saci", "Gorro do Saci", c -> Blade.armadura(c, 3, 1, 0xE02A20, 0xF8F0E0, -1)).pilha(1).raro(3); i.vestir = 3; i.protecao = 2; i.durabilidade = 600; i.efVeste = com.triolevelup.sementerra.entity.Fx.VELOCIDADE; i.efVesteN = 1; i.dica = "Quem veste corre como um redemoinho"; i = r("coroa_sapo", "Coroa do Sapo-Rei", c -> Blade.armadura(c, 3, 4, 0xF8CC40, 0xE03050, -1)).pilha(1).raro(3); i.vestir = 3; i.protecao = 2; i.durabilidade = 600; i.efVeste = com.triolevelup.sementerra.entity.Fx.SALTO; i.efVesteN = 2; i.dica = "Pulos de rei";
        i = r("carga_fogo", "Carga de Fogo", c -> Art.bolinha(c, 0xE86A20, 5)); i.dica = "Acende como um isqueiro; ejetores a disparam";
        mochila("mochila", "Mochila", 3, 0x9A5A2E, 0); mochila("mochila_ferro", "Mochila Reforçada", 4, 0x8A94A4, 1); mochila("mochila_estelar", "Mochila Dimensional", 6, 0x5A3A9A, 3); r("ima_bolso", "Ímã de Bolso", c -> { Art.bolinha(c, 0xD03028, 5); c.rect(2, 9, 5, 12, 0xFFD8DCE2); c.rect(10, 9, 13, 12, 0xFFB0B6C0); }).pilha(1).raro(1).dica("No inventário, atrai itens em volta"); r("totem", "Totem do Boto", c -> { c.rect(4, 2, 11, 14, 0xFFF0A8C0); c.rect(5, 4, 6, 6, 0xFF2A1A2A); c.rect(9, 4, 10, 6, 0xFF2A1A2A); c.rect(6, 9, 9, 9, 0xFFC04A70); c.rect(2, 7, 3, 10, 0xFFE088A8); c.rect(12, 7, 13, 10, 0xFFC06A8A); c.outline(0xFF1C1720); }).pilha(1).raro(3).dica("Na mochila: salva da morte uma vez");
        // transporte
        com.triolevelup.sementerra.auto.Veiculos.itens();
        Fogos.registrar();
        r("quadro_grande", "Quadro Grande", c -> { c.rect(1, 3, 14, 12, 0xFF7A5230); c.frame(1, 3, 14, 12, 0xFFB8862E); c.rect(3, 5, 12, 10, 0xFFF0A050); c.rect(3, 8, 12, 10, 0xFF6A4A7A); c.disc(9, 6.5f, 1.2f, 0xFFFFF6D0); c.line(4, 8, 6, 6, 0xFF6A4A7A); c.line(6, 6, 8, 8, 0xFF6A4A7A); c.line(5, 2, 8, 0, 0xFF5A4030); c.line(8, 0, 10, 2, 0xFF5A4030); }).aba(com.triolevelup.sementerra.block.Blocks.A_DECOR).dica("Pinta uma obra do tamanho da parede. Clique nela para trocar por outra igual").usoBloco((w, p, st, x, y, z, f) -> { if (f < 2) return false; if (w.cliente) return true; if (!w.bloco(x, y, z).substituivel) { x += com.triolevelup.sementerra.util.Dir.X[f]; z += com.triolevelup.sementerra.util.Dir.Z[f]; } if (!com.triolevelup.sementerra.block.Quadros.pendurar(w, x, y, z, f, w.rng)) return false; p.gastarMao(st); w.som(Som.COLOCA + com.triolevelup.sementerra.block.Mat.LA, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1); return true; });
        r("barco", "Canoa", c -> Art.barco(c, 0xA0703E)).pilha(1).uso((w, p, st) -> barco(w, p, st, 0)); r("jangada", "Jangada a Vela", c -> { Art.barco(c, 0xC8A060); Art.poly(c, 0xFFF4ECD8, 8, 0, 13, 5, 8, 5); }).pilha(1).uso((w, p, st) -> barco(w, p, st, 1)); r("lancha", "Lancha a Motor", c -> { Art.barco(c, 0xD04A3A); c.rect(1, 5, 3, 7, 0xFF3A3D45); }).pilha(1).raro(1).uso((w, p, st) -> barco(w, p, st, 2)); r("carrinho", "Carrinho de Mina", c -> Art.carrinho(c, -1)).pilha(1).usoBloco((w, p, st, x, y, z, f) -> carrinho(w, p, st, x, y, z, 0)); r("carrinho_bau", "Carrinho com Baú", c -> Art.carrinho(c, 0xA07A4A)).pilha(1).usoBloco((w, p, st, x, y, z, f) -> carrinho(w, p, st, x, y, z, 1)); r("carrinho_motor", "Locomotiva a Carvão", c -> Art.carrinho(c, 0x3A3D45)).pilha(1).usoBloco((w, p, st, x, y, z, f) -> carrinho(w, p, st, x, y, z, 2));
        r("robo_item", "Robô Ajudante", c -> Art.robo(c, 0x7AA0C0)).pilha(1).raro(2).dica("Programe tarefas: minerar, plantar, cortar, guardar").usoBloco((w, p, st, x, y, z, f) -> { com.triolevelup.sementerra.entity.Robo q = new com.triolevelup.sementerra.entity.Robo(); if (st.tag != null) q.lerTag(st.tag); q.dono = p.nick; q.pos(x + Dir.X[f] + 0.5, y + (f == 1 ? 1 : 0), z + Dir.Z[f] + 0.5); w.nascer(q); p.gastarMao(st); return true; });
        String[] dc = {"Alvorada", "Capivara Zen", "Cavernas", "Forró de Pixel", "Abismo", "Estrelas", "Chuva na Mata", "Engrenagens", "Cogulume", "Algodão-Doce", "Baião do Boitatá", "Infinita"}; for (int k = 0; k < 12; k++) { final int cor = Mth.hsv(k / 12f, 0.7f, 0.95f); r("disco_" + k, "Disco: " + dc[k], c -> Art.disco(c, cor)).pilha(1).raro(1).aba = 7; }
    }
    private static void arremesso(String k, final int tipo, final float vel) { Items.get(k).noAr = (w, p, st) -> { Projetil q = new Projetil(p, tipo, st.copy(1)); q.mirar(p.yaw, p.pitch, vel, 1); w.nascer(q); w.som(Som.ARCO, p.x, p.y + 1, p.z, 0.5f, 0.6f); p.gastarMao(st); return true; }; if (tipo == Projetil.PEROLA) Items.get(k).pilha = 16; }
    private static void arco(String k, String n, float f, int rap, int dur, final int cor) { Items.reg(new Arco(k, n, f, false, rap, dur)).icone(Tiles.def("i_" + k, c -> Blade.arco(c, cor, 0xE8E8E8, 0))); }
    private static void eletrico(String k, String n, int t, int niv, float ef, int cap, com.triolevelup.sementerra.tex.Painter a, String dica) { Item i = r(k, n, a).pilha(1).raro(2).dica(dica); i.ferramenta = t; i.nivel = niv; i.eficiencia = ef; i.energiaMax = cap; i.dano = 7; i.empunha = true; }
    private static void mochila(String k, String n, final int lin, final int cor, int raro) { r(k, n, c -> Art.mochila(c, cor, 0xE8C060)).pilha(1).raro(raro).dica(lin * 9 + " espaços; use para abrir").uso((w, p, st) -> { p.abrir(new com.triolevelup.sementerra.menu.MenuMochila(p, st, lin)); return true; }); }
    private static boolean pescar(World w, Player p, ItemStack st) { if (p.boia != null) { int g = p.boia.puxar(); p.desgastar(st, g); w.som(Som.PESCA, p.x, p.y, p.z, 0.7f, 1.2f); } else { BoiaPesca b = new BoiaPesca(p); double[] d = dirDe(p); b.pos(p.x + d[0] * 0.6, p.y + p.olhos() - 0.1, p.z + d[2] * 0.6); b.vx = d[0] * 0.9; b.vy = d[1] * 0.9 + 0.15; b.vz = d[2] * 0.9; p.boia = b; w.nascer(b); w.som(Som.PESCA, p.x, p.y, p.z, 0.7f, 0.8f); } p.golpear(); return true; }
    private static boolean barco(World w, Player p, ItemStack st, int tipo) { World.Raio q = mira(w, p, 5, true); if (q == null) return false; Barco b = new Barco(); b.modelo = tipo; b.pos(q.px, q.py + 0.05, q.pz); b.yaw = b.pyaw = p.yaw; if (!w.livre(b.x - 0.6, b.y + 0.1, b.z - 0.6, b.x + 0.6, b.y + 0.6, b.z + 0.6)) return false; w.nascer(b); p.gastarMao(st); return true; }
    private static boolean carrinho(World w, Player p, ItemStack st, int x, int y, int z, int tipo) { if (w.bloco(x, y, z).shape != com.triolevelup.sementerra.block.Shapes.TRILHO) return false; Carrinho c = new Carrinho(); c.modelo = tipo; c.pos(x + 0.5, y + 0.1, z + 0.5); w.nascer(c); p.gastarMao(st); return true; }

    /** Ovos de cada espécie criada à mão (aba Criaturas). */
    static void ovos() {
        for (final Species s : Species.TODAS) { if (s.oculta) continue; Item i = Items.reg(new Item("ovo_" + s.key, "Ovo de " + s.nome)).icone(Tiles.def("i_ovo_" + s.key, c -> Art.ovo(c, s.corA, s.corB))).aba(12);
            i.noBloco = (w, p, st, x, y, z, f) -> { Mob m = Species.criar(s.key); m.pos(x + Dir.X[f] + 0.5, y + (f == 1 ? 1 : f == 0 ? -m.alt : 0), z + Dir.Z[f] + 0.5); m.yaw = p.yaw + 180; m.persistente = true; w.nascer(m); p.gastarMao(st); return true; }; }
    }
}
