package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.auto.AutoBlocks;
import com.triolevelup.sementerra.block.Blocks;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/** Todas as receitas. Boa parte é gerada a partir das famílias de materiais. */
public final class Recipes {
    private Recipes() {}
    public static final ArrayList<Recipe> ALL = new ArrayList<Recipe>();
    private static final LinkedHashMap<String, List<Recipe>> EST = new LinkedHashMap<String, List<Recipe>>();
    private static final HashMap<String, HashMap<Item, Recipe>> PROC = new HashMap<String, HashMap<Item, Recipe>>();
    private static final HashMap<Item, List<Recipe>> DE_SAIDA = new HashMap<Item, List<Recipe>>(), DE_ENTRADA = new HashMap<Item, List<Recipe>>();

    // ------------------------------------------------------------------ consultas
    /** Receitas de uma estação ("bancada" inclui as feitas à mão). */
    public static List<Recipe> de(String est) {
        if (est == null) return Collections.<Recipe>emptyList(); if (est.equals("bancada")) { List<Recipe> l = new ArrayList<Recipe>(de("mao")); List<Recipe> b = EST.get("bancada"); if (b != null) l.addAll(b); return l; }
        List<Recipe> l = EST.get(est); return l == null ? Collections.<Recipe>emptyList() : l;
    }
    public static Iterable<String> estacoes() { return EST.keySet(); }
    public static Recipe achar(Inv g, int lado) { if (g.vazio()) return null; for (Recipe r : de("mao")) if (r.serve(g, lado)) return r; if (lado > 2) { List<Recipe> l = EST.get("bancada"); if (l != null) for (Recipe r : l) if (r.serve(g, lado)) return r; } return null; }
    /** Receita de uma máquina com um só ingrediente. */
    public static Recipe processo(String est, ItemStack s) { return s == null ? null : processo(est, s.item); }
    public static Recipe processo(String est, Item i) { HashMap<Item, Recipe> m = PROC.get(est); return m == null ? null : m.get(i); }
    public static List<Recipe> paraFazer(Item i) { List<Recipe> l = DE_SAIDA.get(i); return l == null ? Collections.<Recipe>emptyList() : l; }
    public static List<Recipe> usos(Item i) { List<Recipe> l = DE_ENTRADA.get(i); return l == null ? Collections.<Recipe>emptyList() : l; }

    // ------------------------------------------------------------------ linguagem das receitas
    /** Se não for nulo (testes), chaves erradas são anotadas aqui em vez de lançar exceção. */
    public static List<String> erros;
    private static final Recipe VAZIA = new Recipe("", null);
    private static boolean falta(String sai, String... ks) { if (erros == null) return false; boolean f = false; for (String k : ks) { k = k.split(" ")[0]; if (k.startsWith("#") ? !Items.grupos0().containsKey(k.substring(1)) : Items.achar(k) == null) { erros.add(sai + "<-" + k); f = true; } } return f; }
    private static Recipe reg(Recipe r) {
        r.id = ALL.size(); ALL.add(r); List<Recipe> l = EST.get(r.est); if (l == null) EST.put(r.est, l = new ArrayList<Recipe>()); l.add(r);
        junta(DE_SAIDA, r.sai.item, r); for (Ingred g : r.in) for (Item i : g.itens()) junta(DE_ENTRADA, i, r); return r;
    }
    private static void junta(HashMap<Item, List<Recipe>> m, Item i, Recipe r) { List<Recipe> l = m.get(i); if (l == null) m.put(i, l = new ArrayList<Recipe>()); if (!l.contains(r)) l.add(r); }
    private static ItemStack st(String s) { int k = s.indexOf(' '); return k < 0 ? ItemStack.of(s) : ItemStack.of(s.substring(0, k), Integer.parseInt(s.substring(k + 1))); }
    private static Ingred in(String s) { int k = s.indexOf(' '); return k < 0 ? new Ingred(s, 1) : new Ingred(s.substring(0, k), Integer.parseInt(s.substring(k + 1))); }
    /** Com forma: g("tocha 4", "C|G", "C=#carvao", "G=graveto"). Linhas separadas por |. */
    public static Recipe g(String sai, String forma, String... leg) {
        for (String l : leg) if (falta(sai, l.substring(2))) return VAZIA; if (falta("", sai)) return VAZIA;
        String[] ln = forma.split("\\|"); int w = 0; for (String l : ln) w = Math.max(w, l.length()); HashMap<Character, String> m = new HashMap<Character, String>(); for (String l : leg) m.put(l.charAt(0), l.substring(2));
        Ingred[] cel = new Ingred[w * ln.length]; LinkedHashMap<String, Integer> tot = new LinkedHashMap<String, Integer>();
        for (int y = 0; y < ln.length; y++) for (int x = 0; x < ln[y].length(); x++) { char c = ln[y].charAt(x); if (c == ' ') continue; String k = m.get(c); if (k == null) throw new IllegalArgumentException(sai + ": falta legenda de " + c); cel[y * w + x] = new Ingred(k, 1); Integer n = tot.get(k); tot.put(k, n == null ? 1 : n + 1); }
        Ingred[] in = new Ingred[tot.size()]; int i = 0; for (String k : tot.keySet()) in[i++] = new Ingred(k, tot.get(k)); Recipe r = new Recipe(w <= 2 && ln.length <= 2 ? "mao" : "bancada", st(sai), in); r.w = w; r.h = ln.length; r.cel = cel; return reg(r);
    }
    /** Sem forma, na grade. */
    public static Recipe x(String sai, String... ing) { if (falta(sai, ing) | falta("", sai)) return VAZIA; int t = 0; Ingred[] q = new Ingred[ing.length]; for (int i = 0; i < q.length; i++) { q[i] = in(ing[i]); t += q[i].n; } if (t > 9) throw new IllegalArgumentException(sai + ": ingredientes demais"); return reg(new Recipe(t <= 4 ? "mao" : "bancada", st(sai), q)); }
    /** Estação de lista. */
    public static Recipe e(String est, String sai, String... ing) { if (falta(sai, ing) | falta("", sai)) return VAZIA; Ingred[] q = new Ingred[ing.length]; for (int i = 0; i < q.length; i++) q[i] = in(ing[i]); return reg(new Recipe(est, st(sai), q)); }
    /** Máquina de um ingrediente. */
    public static Recipe p(String est, String ing, String sai, int tempo, float xp) { if (falta(sai, ing) | falta("", sai)) return new Recipe("", null); Recipe r = reg(new Recipe(est, st(sai), in(ing))).tempo(tempo).xp(xp); HashMap<Item, Recipe> m = PROC.get(est); if (m == null) PROC.put(est, m = new HashMap<Item, Recipe>()); for (Item i : r.in[0].itens()) if (!m.containsKey(i)) m.put(i, r); return r; }
    private static boolean tem(String k) { return Items.achar(k) != null; }

    // ------------------------------------------------------------------ famílias
    private static void madeiras() {
        g("graveto 4", "T|T", "T=#tabuas"); g("bancada", "TT|TT", "T=#tabuas"); g("tigela 4", "T T| T ", "T=#tabuas"); g("bau", "TTT|T T|TTT", "T=#tabuas"); g("barril", "TLT|T T|TLT", "T=#tabuas", "L=#lajes_madeira"); g("escada_mao 3", "G G|GGG|G G", "G=graveto"); g("estante_magica", "TTT|LAL|TTT", "T=carvalho_escuro_tabuas", "L=livro", "A=lazulita"); g("andaime 6", "BLB|B B|B B", "B=bambu", "L=linha");
        for (Blocks.Madeira m : Blocks.MADEIRAS) { String k = m.key, t = k + "_tabuas"; x(t + " 4", "#tronco_" + k); g(k + "_escada 4", "T  |TT |TTT", "T=" + t); g(k + "_laje 6", "TTT", "T=" + t); g(k + "_cerca 3", "TGT|TGT", "T=" + t, "G=graveto"); g(k + "_portao", "GTG|GTG", "T=" + t, "G=graveto"); g(k + "_porta 3", "TT|TT|TT", "T=" + t); g(k + "_alcapao 2", "TTT|TTT", "T=" + t); g(k + "_estante", "TTT|LLL|TTT", "T=" + t, "L=livro"); g(k + "_placa", "TT", "T=" + t); g(k + "_tabuleta 3", "TTT|TTT| G ", "T=" + t, "G=graveto"); x(k + "_botao", t); p("serra", k + "_tronco", t + " 6", 60, 0); p("serra", k + "_descascado", t + " 6", 60, 0); p("fornalha", k + "_tronco", "carvao_vegetal", 200, 0.15f); e("cortador", k + "_descascado", k + "_tronco"); }
    }
    private static void pedras() {
        for (Blocks.Rocha r : Blocks.ROCHAS) {
            String b = r.key, t = b + "_tijolos"; boolean pol = tem(b + "_polida"); String po = pol ? b + "_polida" : b;
            if (pol) g(po + " 4", "PP|PP", "P=" + b); if (tem(t)) g(t + " 4", "PP|PP", "P=" + po); if (tem(b + "_ladrilhos")) g(b + "_ladrilhos 4", "PP|PP", "P=" + t); if (tem(b + "_cinzelada")) g(b + "_cinzelada", "L|L", "L=" + b + "_laje"); if (tem(b + "_pilar")) g(b + "_pilar 2", "P|P", "P=" + po);
            if (tem(t + "_rachados")) p("fornalha", t, t + "_rachados", 200, 0.1f); if (tem(t + "_musgosos")) x(t + "_musgosos", t, "cipo"); degraus(b, b); if (tem(t + "_escada")) degraus(t, t);
            for (String s : new String[]{"_polida", "_tijolos", "_cinzelada", "_ladrilhos", "_pilar", "_escada", "_muro", "_tijolos_escada", "_tijolos_muro"}) if (tem(b + s)) e("cortador", b + s, b); for (String s : new String[]{"_laje", "_tijolos_laje"}) if (tem(b + s)) e("cortador", b + s + " 2", b);
        }
        degraus("pedregulho", "pedregulho"); degraus("tijolos", "tijolos"); for (String s : new String[]{"palha", "telha_vermelha", "telha_azul", "telha_verde", "telha_escura"}) degraus(s, s); x("pedregulho_musgoso", "pedregulho", "cipo"); p("fornalha", "pedregulho", "pedra", 200, 0.1f); g("tijolos", "TT|TT", "T=tijolo"); p("fornalha", "bola_argila", "tijolo", 200, 0.3f); p("fornalha", "argila", "terracota", 200, 0.35f); g("argila", "BB|BB", "B=bola_argila");
        g("palha 2", "TT|TT", "T=trigo"); g("telha_vermelha 6", "TTT|TTT", "T=terracota"); for (String[] q : new String[][]{{"azul", "azul"}, {"verde", "verde"}, {"escura", "preto"}}) x("telha_" + q[0] + " 4", "telha_vermelha 4", "corante_" + q[1]);
        p("fornalha", "#areia", "vidro", 200, 0.1f); g("painel 16", "VVV|VVV", "V=vidro"); x("vidro_temperado 2", "vidro 2", "titanio_po"); g("obsidiana_chorona", " L |LOL| L ", "L=lagrima_abismo", "O=obsidiana"); p("moedor", "pedra", "cascalho", 80, 0); p("moedor", "pedregulho", "cascalho", 80, 0); p("moedor", "cascalho", "areia", 80, 0).extra("silex", 1, 0.3f); p("moedor", "arenito", "areia 4", 80, 0); p("moedor", "arenito_vermelho", "areia_vermelha 4", 80, 0);
        g("arenito", "AA|AA", "A=areia"); g("arenito_vermelho", "AA|AA", "A=areia_vermelha"); g("neve", "BB|BB", "B=bola_neve"); g("camada_neve 6", "NNN", "N=neve"); g("gelo_compacto", "GGG|GGG|GGG", "G=gelo"); g("gelo_azul", "GGG|GGG|GGG", "G=gelo_compacto"); g("quartzo", "QQ|QQ", "Q=cristal_igneo"); x("cristal_igneo 4", "quartzo"); g("magma", "CC|CC", "C=fel_magma"); g("musgo", "TT|TT", "T=tapete_musgo"); g("tapete_musgo 3", "MM", "M=musgo"); g("grade_ferro 16", "FFF|FFF", "F=ferro_lingote"); g("lama", "TB", "T=terra", "B=frasco_agua"); g("osso_bloco", "FFF|FFF|FFF", "F=farinha_osso"); x("farinha_osso 9", "osso_bloco"); x("farinha_osso 3", "osso"); p("moedor", "osso", "farinha_osso 5", 60, 0);
    }
    private static void degraus(String b, String s) { if (tem(s + "_escada")) g(s + "_escada 4", "P  |PP |PPP", "P=" + b); if (tem(s + "_laje")) g(s + "_laje 6", "PPP", "P=" + b); if (tem(s + "_muro")) g(s + "_muro 6", "PPP|PPP", "P=" + b); }

    private static void cores() {
        String[][] fl = {{"vermelho", "papoula", "tulipa_vermelha", "beterraba", "hibisco", "rosa 1"}, {"amarelo", "dente_de_leao", "girassol", "petalas_ipe"}, {"azul", "lazulita", "miosotis", "sino_azul"}, {"azul_claro", "hortensia"}, {"branco", "farinha_osso", "lirio", "edelvais"}, {"preto", "tinta_lula"}, {"rosa", "tulipa_rosa", "petalas_rosa", "begonia"}, {"laranja", "tulipa_laranja", "estrelicia", "flor_cerrado"}, {"magenta", "alho_roxo", "cravo"}, {"roxo", "violeta", "orquidea", "lavanda"}, {"cinza_claro", "margarida", "tulipa_branca"}, {"marrom", "cacau"}, {"ciano", "bromelia"}};
        for (String[] f : fl) for (int i = 1; i < f.length; i++) { String k = f[i].split(" ")[0]; if (tem(k)) x("corante_" + f[0] + (k.equals("girassol") || k.equals("hortensia") ? " 2" : ""), k); }
        p("fornalha", "cacto", "corante_verde", 200, 0.2f); String[][] mx = {{"lima", "verde", "branco"}, {"cinza", "preto", "branco"}, {"cinza_claro", "cinza", "branco"}, {"ciano", "azul", "verde"}, {"roxo", "azul", "vermelho"}, {"rosa", "vermelho", "branco"}, {"laranja", "vermelho", "amarelo"}, {"azul_claro", "azul", "branco"}, {"magenta", "roxo", "rosa"}}; for (String[] m : mx) x("corante_" + m[0] + " 2", "corante_" + m[1], "corante_" + m[2]);
        g("la_branco", "LL|LL", "L=linha"); e("tear", "la_fio 2", "#la"); e("tear", "la_fio", "algodao 2"); e("tear", "linha 3", "algodao"); e("tear", "linha 2", "teia_seda"); e("tear", "corda 2", "linha 4"); x("corda", "cipo 3"); p("fornalha", "favo", "cera", 100, 0.1f); x("cera 2", "favo 1", "frasco_agua"); 
        for (String c : Blocks.COR) {
            String d = "corante_" + c; if (!c.equals("branco")) x("la_" + c, "#la", d); g("tapete_" + c + " 3", "LL", "L=la_" + c); e("tear", "tapete_" + c + " 4", "la_" + c + " 2"); x("po_" + c + " 8", "areia 4", "cascalho 4", d); g("terracota_" + c + " 8", "TTT|TCT|TTT", "T=terracota", "C=" + d); p("fornalha", "terracota_" + c, "ceramica_" + c, 200, 0.1f); g("tijolo_" + c + " 8", "TTT|TCT|TTT", "T=tijolos", "C=" + d); g("vidro_" + c + " 8", "VVV|VCV|VVV", "V=vidro", "C=" + d); g("painel_" + c + " 16", "VVV|VVV", "V=vidro_" + c); x("vela_" + c + " 2", "cera", "linha", d); g("lampada_" + c + " 4", " V |VLV| V ", "V=vidro_" + c, "L=#luz"); g("cama_" + c, "LLL|TTT", "L=la_" + c, "T=#tabuas");
        }
        g("cama_sonho", "FLF|LCL|FLF", "F=fragmento_sonho", "L=#la", "C=#gema");
    }

    private static void metais() {
        for (String k : Items.metais()) { String l = k + "_lingote"; g(l, "PPP|PPP|PPP", "P=" + k + "_pepita"); x(k + "_pepita 9", l); if (tem("bloco_" + k)) { g("bloco_" + k, "LLL|LLL|LLL", "L=" + l); x(l + " 9", "bloco_" + k); } p("fornalha", k + "_po", l, 200, 0.5f); p("moedor", l, k + "_po", 100, 0); }
        for (Blocks.Minerio q : Blocks.MINERIOS) {
            String k = q.key; if (q.metal) { p("fornalha", k + "_bruto", k + "_lingote", 200, 0.7f); p("moedor", k + "_bruto", k + "_po 2", 160, 0).extra(k + "_po", 1, 0.25f); for (String m : new String[]{"minerio_" + k, "minerio_fundo_" + k}) if (tem(m)) { p("fornalha", m, k + "_lingote", 200, 0.7f); p("moedor", m, k + "_po 2", 200, 0).extra(k + "_po", 1, 0.5f); } }
            else { if (tem("bloco_" + k)) { g("bloco_" + k, "LLL|LLL|LLL", "L=" + k); x(k + " 9", "bloco_" + k); } for (String m : new String[]{"minerio_" + k, "minerio_fundo_" + k}) if (tem(m)) { p("fornalha", m, k, 200, 0.8f); p("moedor", m, k + (q.key.equals("rubrita") || q.key.equals("lazulita") ? " 8" : " 2"), 200, 0).extra(k, 1, 0.4f); } }
        }
        e("forja", "bronze_lingote 4", "cobre_lingote 3", "estanho_lingote"); e("forja", "latao_lingote 3", "cobre_lingote 2", "zinco_lingote"); e("forja", "aco_lingote 2", "ferro_lingote 2", "#carvao 2"); e("forja", "aco_lingote 3", "ferro_lingote 3", "coque"); e("forja", "eletro_lingote 2", "ouro_lingote", "prata_lingote", "rubrita 2"); e("forja", "aurelia_lingote 2", "ouro_lingote 2", "platina_lingote", "topazio"); e("altar", "estelar_lingote", "estrela_vazio", "adamante_lingote", "mithril_lingote", "luminita 4", "essencia 2");
        x("bronze_po 4", "cobre_po 3", "estanho_po"); x("latao_po 3", "cobre_po 2", "zinco_po"); x("eletro_po 2", "ouro_po", "prata_po"); p("fornalha", "carvao", "coque", 600, 0.2f);
        for (String s : new String[]{"ferro", "cobre", "ouro", "latao", "aco", "bronze", "titanio", "estanho"}) { e("forja", s + "_placa 2", s + "_lingote 3"); p("prensa", s + "_lingote", s + "_placa", 60, 0); }
        for (String[] f : new String[][]{{"fio_cobre", "cobre_placa"}, {"fio_ouro", "ouro_placa"}}) { e("montadora", f[0] + " 4", f[1]); g(f[0] + " 2", "PP", "P=" + f[1]); } e("montadora", "fio_eletro 4", "eletro_lingote", "silicio"); g("corrente 6", "F|P|F", "F=ferro_pepita", "P=ferro_lingote"); p("moedor", "quartzo", "silicio 2", 120, 0); p("fornalha", "quartzito", "silicio", 200, 0.2f);
        g("engrenagem_madeira", " G |GTG| G ", "G=graveto", "T=#tabuas"); g("engrenagem_ferro", " F |FEF| F ", "F=ferro_lingote", "E=engrenagem_madeira"); g("engrenagem_latao", " L |LEL| L ", "L=latao_lingote", "E=engrenagem_madeira"); g("helice", "P P| F |P P", "P=ferro_placa", "F=ferro_lingote"); g("rolamento_item 2", " P |PGP| P ", "P=ferro_pepita", "G=engrenagem_ferro"); g("ima", "R L|F F|FFF", "R=rubrita", "L=lazulita", "F=ferro_lingote"); e("montadora", "motor_eletrico_item", "ima 2", "fio_cobre 4", "ferro_placa 2", "engrenagem_ferro"); g("circuito", "FFF|RPR|FFF", "F=fio_cobre", "R=rubrita", "P=#tabuas"); e("montadora", "circuito 2", "fio_cobre 3", "rubrita 2", "silicio"); e("montadora", "circuito_avancado", "circuito 2", "fio_ouro 3", "silicio 2", "lazulita 2"); e("montadora", "processador", "circuito_avancado 2", "fio_eletro 2", "diamante", "luminita 2");
        g("lente 2", " V |VQV| V ", "V=vidro", "Q=quartzo"); g("prisma_optico", " A |ALA| A ", "A=ametista", "L=lente"); e("altar", "nucleo_arcano", "perola_vazio", "ametista 2", "ouro_lingote 2", "luminita 2"); e("montadora", "nucleo_robo", "processador", "motor_eletrico_item", "ferro_placa 2", "rubi"); e("montadora", "barra_uranio", "uranio_lingote 3", "aco_placa 2"); p("fornalha", "latex", "borracha", 200, 0.2f); p("fornalha", "asfalto", "plastico", 200, 0.2f); e("montadora", "fibra_carbono 2", "coque 2", "plastico"); e("tear", "vela_tecido 2", "la_fio 3", "graveto"); 
    }

    private static void ferramentas() {
        String[] k = {"", "picareta", "machado", "pa", "enxada", "", "", "martelo", "foice"}, f = {"", "III| G | G ", "II|IG| G", "I|G|G", "II| G| G", "", "", "III|III| G ", "III|  G| G "}; int[] q = {0, 3, 3, 1, 2, 0, 0, 6, 4};
        for (Items.Mat m : Items.MATS) for (int t : new int[]{1, 2, 3, 4, 7, 8}) {
            String s = k[t] + "_" + m.key; if (m.est.equals("bancada")) g(s, f[t], "I=" + m.ing, "G=graveto"); else if (m.est.equals("ferreiro")) e(m.est, s, k[t] + "_diamante", m.ing + " " + Math.max(1, (q[t] + 1) / 2)); else if (m.est.equals("altar")) e(m.est, s, m.ing + " " + q[t], "vara_brasa 2", "nucleo_arcano"); else e(m.est, s, m.ing + " " + q[t], "graveto 2");
        }
        for (Object[] m : Swords.MATERIAIS) { String s = "espada_" + m[0], i = (String) m[7]; int r = (Integer) m[8]; if (r < 2 && !i.equals("obsidiana")) g(s, "I|I|G", "I=" + i, "G=graveto"); else if (r == 3) e("ferreiro", s, "espada_diamante", i + " 2"); else if (r == 4) e("altar", s, i + " 2", "vara_brasa", "nucleo_arcano", "essencia 3"); else e("forja", s, i + " 2", "graveto"); }
        for (Object[] m : Swords.ESTILOS) { String s = (String) m[0]; if (!tem(s)) s = "espada_" + s; float d = Items.get(s).dano; int n = Math.max(1, Math.round(d / 2.3f)); e("forja", s, m[8] + " " + n, d > 9 ? "couro 2" : "couro", "graveto" + (s.contains("lanca") || s.contains("foice") || s.contains("tridente") ? " 3" : "")); }
        int[] n = {4, 7, 8, 5}; String[] pk = {"botas", "calca", "peitoral", "elmo"}, pf = {"M M|M M", "MMM|M M|M M", "M M|MMM|MMM", "MMM|M M"};
        for (Armor a : Armor.TODAS) for (int i = 0; i < 4; i++) {
            String s = pk[i] + "_" + a.key; if (a.estacao.equals("bancada")) { g(s, pf[i], "M=" + a.material); continue; }
            if (a.estacao.equals("ferreiro")) { e("ferreiro", s, pk[i] + "_diamante", a.material + " " + (i == 2 ? 4 : i == 1 ? 3 : 2)); continue; } String ex = extra(a.key, i); if (ex == null) e(a.estacao, s, a.material + " " + n[i]); else e(a.estacao, s, a.material + " " + n[i], ex);
        }
    }
    private static String extra(String a, int i) {
        if (a.equals("folhagem")) return "linha 2"; if (a.equals("cangaceiro")) return i == 3 ? "ouro_pepita 5" : "ouro_pepita 2"; if (a.equals("engenheiro")) return i == 3 ? "lente 2" : "couro 2"; if (a.equals("mergulhador")) return i == 3 ? "vidro 2" : "borracha 2"; if (a.equals("onca")) return "couro 2"; if (a.equals("arcana")) return "nucleo_arcano"; if (a.equals("nano")) return i == 2 ? "bateria_avancada 2" : "circuito_avancado 2"; if (a.equals("estelar")) return "essencia 4"; if (a.equals("mithril")) return "couro 1"; return null;
    }

    private static boolean pronto;
    public static void init() {
        if (pronto) return; pronto = true; Items.grupo("luz", "Pó luminoso", "luminita", "po_brasalume");
        madeiras(); pedras(); cores(); metais(); ferramentas(); Cozinha.receitas(); Oficina.receitas(); AutoBlocks.receitas();
    }
}
