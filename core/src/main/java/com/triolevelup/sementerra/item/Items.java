package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.tex.Art;
import com.triolevelup.sementerra.tex.Blade;
import com.triolevelup.sementerra.tex.Painter;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registro de todos os itens (inclusive os que representam blocos) e grupos de ingredientes. */
public final class Items {
    private Items() {}
    public static final ArrayList<Item> ALL = new ArrayList<Item>();
    private static final HashMap<String, Item> MAPA = new HashMap<String, Item>();
    private static final LinkedHashMap<String, List<Item>> GRUPO = new LinkedHashMap<String, List<Item>>();
    private static final HashMap<String, String> GNOME = new HashMap<String, String>();

    public static <T extends Item> T reg(T i) {
        if (MAPA.containsKey(i.key)) throw new IllegalStateException("item repetido: " + i.key);
        i.id = ALL.size(); ALL.add(i); MAPA.put(i.key, i); return i;
    }
    public static Item get(String k) { Item i = MAPA.get(k); if (i == null) throw new IllegalArgumentException("item desconhecido: " + k); return i; }
    public static Item achar(String k) { return MAPA.get(k); }
    public static List<Item> grupo(String g) { List<Item> l = GRUPO.get(g); if (l == null) throw new IllegalArgumentException("grupo desconhecido: " + g); return l; }
    public static String nomeGrupo(String g) { String n = GNOME.get(g); return n == null ? g : n; }
    static void grupo(String g, String nome, String... ks) { List<Item> l = GRUPO.get(g); if (l == null) { GRUPO.put(g, l = new ArrayList<Item>()); GNOME.put(g, nome); } for (String k : ks) { Item i = get(k); if (!l.contains(i)) l.add(i); } }

    public static final int F = 7, C = 10, M = 11; // abas: ferramentas, comidas, materiais
    static int ic(String k, Painter p) { return Tiles.def("i_" + k, p); }
    static Item m(String k, String n, Painter p) { return reg(new Item(k, n)).icone(ic(k, p)).aba(M); }

    // ------------------------------------------------------------------ materiais de ferramentas
    /** Material de ferramenta. */
    public static final class Mat {
        public final String key, nome, ing, est; public final int cor, cabo, nivel, dur, enc, raro; public final float vel, dano;
        Mat(String k, String n, int cor, int cabo, int nivel, int dur, float vel, float dano, int enc, String ing, String est, int raro) { key = k; nome = n; this.cor = cor; this.cabo = cabo; this.nivel = nivel; this.dur = dur; this.vel = vel; this.dano = dano; this.enc = enc; this.ing = ing; this.est = est; this.raro = raro; }
    }
    public static final List<Mat> MATS = new ArrayList<Mat>();
    private static void mt(String k, String n, int cor, int cabo, int niv, int dur, float vel, float dano, int enc, String ing, String est, int raro) { MATS.add(new Mat(k, n, cor, cabo, niv, dur, vel, dano, enc, ing, est, raro)); }

    private static void ferramentas() {
        int g = 0x8A6438;
        mt("madeira", "de Madeira", 0xA07A4A, g, 1, 60, 2, 0, 15, "#tabuas", "bancada", 0); mt("pedra", "de Pedra", 0x9A9A9E, g, 2, 132, 4, 1, 5, "#pedregulho", "bancada", 0); mt("osso", "de Osso", 0xE4DCC0, 0x6A4A34, 2, 160, 4.5f, 1.4f, 12, "osso", "bancada", 0);
        mt("cobre", "de Cobre", 0xDE7E52, g, 2, 190, 5, 1.5f, 10, "cobre_lingote", "bancada", 0); mt("ouro", "de Ouro", 0xFBD24A, g, 1, 40, 12, 0, 22, "ouro_lingote", "bancada", 0); mt("bronze", "de Bronze", 0xD2914A, g, 3, 320, 6, 2, 12, "bronze_lingote", "bancada", 0);
        mt("ferro", "de Ferro", 0xDCE0E6, g, 3, 250, 6, 2, 14, "ferro_lingote", "bancada", 0); mt("prata", "de Prata", 0xE4EEF8, 0x4A5A8A, 3, 200, 8, 2, 20, "prata_lingote", "bancada", 0); mt("aco", "de Aço", 0xA0A8B4, 0x3A3A40, 3, 640, 7, 2.5f, 14, "aco_lingote", "forja", 1);
        mt("diamante", "de Diamante", 0x5CE6E2, g, 4, 1561, 8, 3, 10, "diamante", "bancada", 1); mt("esmeralda", "de Esmeralda", 0x2ED46E, 0xC8A040, 4, 1100, 9, 3, 24, "esmeralda", "forja", 1); mt("rubi", "de Rubi", 0xE22E50, 0x4A1E24, 4, 1300, 8.5f, 3.5f, 14, "rubi", "forja", 1);
        mt("safira", "de Safira", 0x2F62EA, 0xB8C4D8, 4, 1400, 8.5f, 3, 16, "safira", "forja", 1); mt("titanio", "de Titânio", 0x8E98AE, 0x2E3446, 5, 2200, 9, 3.5f, 12, "titanio_lingote", "forja", 2); mt("cobalto", "de Cobalto", 0x2B58CE, 0xD0D8E8, 5, 1500, 11, 3.5f, 15, "cobalto_lingote", "forja", 2);
        mt("platina", "de Platina", 0xA6D8DE, 0x3A5A66, 5, 1800, 10, 3.5f, 20, "platina_lingote", "forja", 2); mt("mithril", "de Mithril", 0x86E2FC, 0xE8F0F8, 5, 2000, 13, 4, 24, "mithril_lingote", "forja", 2); mt("adamante", "de Adamante", 0xC63E6A, 0x2A1420, 6, 3200, 12, 5, 14, "adamante_lingote", "forja", 3);
        mt("abissalita", "de Abissalita", 0x5A4450, 0xF07A2A, 6, 2600, 11, 5, 16, "abissalita_lingote", "ferreiro", 3); mt("vazium", "de Vázium", 0x9A5AF0, 0x1A1024, 6, 2400, 13, 5, 20, "vazium_lingote", "ferreiro", 3); mt("cronita", "de Cronita", 0x5ED2C2, 0xD8A83E, 6, 2800, 14, 4.5f, 18, "cronita_lingote", "ferreiro", 3);
        mt("estelar", "Estelar", 0xC8D4FF, 0xFFE48A, 7, 5000, 16, 7, 30, "estelar_lingote", "altar", 4);
        String[] k = {"", "picareta", "machado", "pa", "enxada", "", "", "martelo", "foice"}, n = {"", "Picareta", "Machado", "Pá", "Enxada", "", "", "Martelo", "Foice"}; float[] dn = {0, 2, 6.5f, 2.5f, 1.5f, 0, 0, 8, 4}, cd = {0, 1.2f, 0.95f, 1, 2.5f, 0, 0, 0.75f, 1.3f};
        for (final int t : new int[]{1, 2, 3, 4, 7, 8}) for (final Mat m : MATS) {
            Item i = reg(new Tools.Ferr(k[t] + "_" + m.key, n[t] + " " + m.nome, t, m)).aba(F).pilha(1).raro(m.raro).icone(ic(k[t] + "_" + m.key, c -> Blade.ferramenta(c, t, m.cor, m.cabo)));
            i.ferramenta = t; i.nivel = m.nivel; i.eficiencia = t == 7 ? m.vel * 0.42f : t == 8 ? m.vel * 0.8f : m.vel; i.durabilidade = t == 7 ? m.dur * 3 : t == 8 ? m.dur * 2 : m.dur; i.dano = dn[t] + m.dano; i.cadencia = cd[t]; i.empunha = true; i.cura = m.enc; i.reparo = m.ing; if (m.key.equals("madeira")) i.combustivel = 200;
            if (t == 7) i.dica = "Quebra uma área de 3×3"; if (t == 8) i.dica = "Colhe e replanta 3×3; corta mato e folhas";
        }
    }

    // ------------------------------------------------------------------ matérias-primas
    private static void materiais() {
        m("graveto", "Graveto", c -> Art.graveto(c, 0x9A7040)).comb(100); m("silex", "Sílex", c -> Art.lasca(c, 0x4A4A52)); m("bola_argila", "Bola de Argila", c -> Art.bolinha(c, 0xA0A6B6, 5)); m("tijolo", "Tijolo", c -> Art.tijolinho(c, 0xB05A42)); m("tijolo_igneo_item", "Tijolo Ígneo", c -> Art.tijolinho(c, 0x5A2024));
        m("linha", "Linha", c -> Art.corda(c, 0xF0F0F4)); m("corda", "Corda", c -> Art.corda(c, 0xB8925A)); m("pena", "Pena", c -> Art.pena(c, 0xEDEDF2)); m("pena_arara", "Pena de Arara", c -> Art.pena(c, 0x2A7AE0)); m("couro", "Couro", c -> Art.couro(c, 0xB06A3A)); m("pele_onca", "Pele de Onça", c -> { Art.couro(c, 0xE8A83A); for (int i = 0; i < 9; i++) { int x = 3 + c.r.nextInt(10), y = 4 + c.r.nextInt(8); c.set(x, y, 0xFF3A2410); c.set(x + 1, y + 1, 0xFF3A2410); } }); m("la_fio", "Tecido", c -> Art.placa(c, 0xE8E0D0));
        m("osso", "Osso", c -> Art.osso(c, 0xECE6D0)); m("farinha_osso", "Farinha de Osso", c -> Art.po(c, 0xF0ECDC)); m("polvora", "Pólvora", c -> Art.po(c, 0x5A5A60)); m("papel", "Papel", c -> Art.papel(c, 0xF0ECDC)); m("livro", "Livro", c -> Art.livro(c, 0x8A4A2A, 0xE8C84A)); m("gosma", "Bola de Gosma", c -> Art.bolinha(c, 0x7AC860, 5.5f)); m("cera", "Cera", c -> Art.quadrado(c, 0xF0C050, 0xFFE8A0)); m("borracha", "Borracha", c -> Art.quadrado(c, 0x2E2E34, 0x4A4A54)); m("latex", "Látex", c -> Art.bolinha(c, 0xF4F0E0, 5));
        m("carvao_vegetal", "Carvão Vegetal", c -> Art.bruto(c, 0x4A3A30)).comb(1600); m("coque", "Coque", c -> Art.bruto(c, 0x5A5E68)).comb(3200); m("silicio", "Silício", c -> Art.gema(c, 0x6A7080, 3)); m("po_brasalume", "Pó de Brasalume", c -> Art.po(c, 0xFFD060)); m("moeda", "Moeda de Ouro", c -> { Art.bolinha(c, 0xF8CC40, 5.4f); c.frame(6, 5, 9, 10, 0xFFB88410); }); m("teia_seda", "Seda de Aranha", c -> Art.bobina(c, 0xF4F4F8)); m("bola_neve", "Bola de Neve", c -> Art.bolinha(c, 0xF4F8FC, 5.2f));
        m("vara_brasa", "Vara de Brasa", c -> Art.graveto(c, 0xF8B030)); m("po_brasa", "Pó de Brasa", c -> Art.po(c, 0xF8A020)); m("lagrima_abismo", "Lágrima do Abismo", c -> Art.gema(c, 0xD8E8F0, 2)); m("perola_vazio", "Pérola do Vazio", c -> Art.perola(c, 0x1E7A70, 0x9AF0E0)); m("olho_vazio", "Olho do Vazio", c -> Art.olho(c, 0x3AA080, 0xF0C040)); m("olho_aranha", "Olho de Aranha", c -> Art.olho(c, 0x9A2030, 0xE04050)); m("fel_magma", "Creme de Magma", c -> Art.bolinha(c, 0xE87A2A, 5)); m("pata_coelho", "Pata de Coelho", c -> Art.coxa(c, 0xC8A070)); m("cristal_igneo", "Quartzo Ígneo", c -> Art.gema(c, 0xF0E8E0, 5));
        m("membrana", "Membrana Noturna", c -> Art.couro(c, 0x6A7090)); m("escama_jacare", "Escama de Jacaré", c -> Art.escama(c, 0x5A7A3A)); m("concha", "Concha", c -> Art.escama(c, 0xF0C8B0)); m("tinta_lula", "Bolsa de Tinta", c -> Art.gema(c, 0x2A2A38, 2)); m("tinta_lume", "Tinta Luminosa", c -> Art.gema(c, 0x40E0D0, 2)); m("prismarinho", "Fragmento Marinho", c -> Art.lasca(c, 0x5AA898)); m("favo", "Favo de Mel", c -> Art.gema(c, 0xF0A830, 4)); m("casco", "Casco de Tatu", c -> Art.escama(c, 0x9A8468)); m("dente", "Dente de Piranha", c -> Art.garra(c, 0xF0ECDC)); m("chifre", "Chifre", c -> Art.garra(c, 0xD8C8A0));
        // chefes e dimensões
        m("coroa_caveira", "Coroa do Rei Caveira", c -> Art.estrela(c, 0xE8C040, 5)).raro(4); m("escama_boitata", "Escama do Boitatá", c -> Art.escama(c, 0xF07A20)).raro(4); m("garra_mapinguari_item", "Garra do Mapinguari", c -> Art.garra(c, 0x6A3A24)).raro(4); m("coracao_abismo", "Coração do Abismo", c -> Art.coracao(c, 0xE0401A)).raro(4); m("estrela_vazio", "Estrela do Vazio", c -> Art.estrela(c, 0xC080FF, 4)).raro(4); m("nucleo_prisma", "Núcleo Prismático", c -> Art.gema(c, 0xF0B0FF, 4)).raro(4); m("mola_mestra", "Mola-Mestra", c -> Art.engrenagem(c, 0x5ED2C2)).raro(4); m("esporo_mae", "Esporo-Mãe", c -> Art.perola(c, 0x5A2AA0, 0x90FFD0)).raro(4); m("fragmento_sonho", "Fragmento de Sonho", c -> Art.estrela(c, 0xFFB0E0, 6)).raro(3); m("essencia", "Essência Vital", c -> Art.chama(c, 0x60E8C0)).raro(2).dica("Alma condensada de criaturas-semente"); m("semente_primordial", "Semente Primordial", c -> Art.gema(c, 0x7CF0A0, 1)).raro(4).dica("Digite qualquer número no Arco das Sementes para abrir uma dimensão nova");
        // metais e gemas
        for (final Blocks.Minerio q : Blocks.MINERIOS) {
            if (q.metal) { m(q.key + "_bruto", q.nome + " Bruto", c -> Art.bruto(c, q.cor)).raro(q.nivel >= 5 ? 2 : 0); metal(q.key, q.nome, q.key.equals("ferro") ? 0xD6DAE0 : q.cor, q.nivel >= 5 ? 2 : 0); }
            else if (q.key.equals("rubrita") || q.key.equals("luminita") || q.key.equals("enxofre") || q.key.equals("salitre")) { if (!q.key.equals("rubrita")) m(q.key, q.nome, c -> Art.po(c, q.cor)); else reg(new Tools.Rubrita("rubrita", "Rubrita em Pó")).icone(ic("rubrita", c -> Art.po(c, q.cor))).aba(M); }
            else if (MAPA.get(q.key) == null) { int f = q.key.equals("carvao") ? -1 : q.key.equals("esmeralda") ? 1 : q.key.equals("rubi") || q.key.equals("esporita") ? 4 : q.key.equals("safira") || q.key.equals("onirita") ? 2 : q.key.equals("ametista") || q.key.equals("prisma") ? 5 : q.key.equals("topazio") ? 3 : 0; final int ff = f; m(q.key, q.nome, c -> { if (ff < 0) Art.bruto(c, q.cor); else if (q.key.equals("lazulita")) Art.bruto(c, q.cor); else Art.gema(c, q.cor, ff); }).raro(q.nivel >= 4 ? 2 : q.nivel >= 3 ? 1 : 0); }
        }
        get("carvao").combustivel = 1600; get("luminita").dica = "Brilha e carrega máquinas ópticas";
        metal("bronze", "Bronze", 0xD2914A, 0); metal("aco", "Aço", 0x8C939E, 0); metal("latao", "Latão", 0xE2B450, 0); metal("eletro", "Electro", 0xF2E48A, 1); metal("aurelia", "Liga Áurea", 0xFFB84A, 2); metal("estelar", "Liga Estelar", 0xB8C8FF, 4);
        for (String s : new String[]{"ferro", "cobre", "ouro", "latao", "aco", "bronze", "titanio", "estanho"}) { final int cor = corMetal(s); m(s + "_placa", "Placa de " + nomeMetal(s), c -> Art.placa(c, cor)); }
        m("fio_cobre", "Fio de Cobre", c -> Art.bobina(c, 0xDE7E52)); m("fio_ouro", "Fio de Ouro", c -> Art.bobina(c, 0xFBD24A)); m("fio_eletro", "Fio Supercondutor", c -> Art.bobina(c, 0x90E8F8)).raro(1); m("corrente", "Corrente", c -> { for (int i = 0; i < 5; i++) { int x = 3 + i * 2, y = 12 - i * 2; c.frame(x - 1, y - 1, x + 1, y + 1, i % 2 == 0 ? 0xFF9AA0AA : 0xFF6A7078); } c.outline(0xFF1C1720); });
        m("engrenagem_madeira", "Engrenagem de Madeira", c -> Art.engrenagem(c, 0xA07A4A)); m("engrenagem_ferro", "Engrenagem de Ferro", c -> Art.engrenagem(c, 0xC8CED6)); m("engrenagem_latao", "Engrenagem de Latão", c -> Art.engrenagem(c, 0xE2B450)); m("helice", "Hélice", c -> Art.helice(c, 0xC8CED6)); m("motor_eletrico_item", "Motor Elétrico", c -> Art.motor(c, 0x4A7AC0)); m("ima", "Ímã", c -> { for (float t = 0; t < Mth.PI; t += 0.08f) for (float r = 3.4f; r < 6; r += 0.5f) c.set(Math.round(7.5f + Mth.cos(t) * r), Math.round(8 + Mth.sin(t) * r), 0xFFD03028); c.rect(2, 3, 4, 7, 0xFFD8DCE2); c.rect(11, 3, 13, 7, 0xFFB0B6C0); c.outline(0xFF1C1720); }); m("rolamento_item", "Rolamento", c -> Art.lente(c, 0x9AA2AE));
        m("circuito", "Circuito Básico", c -> Art.chip(c, 0x2E8A4A, 0)); m("circuito_avancado", "Circuito Avançado", c -> Art.chip(c, 0x2A6AC0, 1)).raro(1); m("processador", "Processador Quântico", c -> Art.chip(c, 0x8A3AC8, 3)).raro(2); m("lente", "Lente", c -> Art.lente(c, 0xB8E4F4)); m("prisma_optico", "Prisma Óptico", c -> Art.gema(c, 0xE0F0FF, 3)); m("nucleo_arcano", "Núcleo Arcano", c -> Art.perola(c, 0x4A2A8A, 0xE0A0FF)).raro(1); m("nucleo_robo", "Núcleo Robótico", c -> Art.robo(c, 0x7AA0C0)).raro(1); m("barra_uranio", "Barra de Urânio", c -> Art.bateria(c, 0x74E44E)).raro(2); m("asfalto", "Piche", c -> Art.bolinha(c, 0x2A2420, 5)); m("plastico", "Plástico", c -> Art.placa(c, 0xE8E8F0)); m("fibra_carbono", "Fibra de Carbono", c -> Art.placa(c, 0x34363E)); m("vela_tecido", "Lona", c -> Art.placa(c, 0xF0E4C8));
        m("folha_erva", "Erva-Mate", c -> Art.graos(c, 0x4A8A3A)); m("essencia_mana", "Essência de Mana", c -> Art.chama(c, 0x6A7AF8)).raro(1);
        for (int i = 0; i < 16; i++) { final int cor = Blocks.COR_RGB[i]; String nm = Blocks.COR_NOME[i]; reg(new Tools.Corante("corante_" + Blocks.COR[i], "Corante " + nm, i)).icone(ic("corante_" + Blocks.COR[i], c -> Art.tinta(c, cor))).aba(M); }
    }
    private static final LinkedHashMap<String, Object[]> METAIS = new LinkedHashMap<String, Object[]>();
    public static int corMetal(String k) { return (Integer) METAIS.get(k)[1]; }
    static String nomeMetal(String k) { return (String) METAIS.get(k)[0]; }
    public static Iterable<String> metais() { return METAIS.keySet(); }
    private static void metal(String k, String n, final int cor, int raro) {
        METAIS.put(k, new Object[]{n, cor}); m(k + "_lingote", "Lingote de " + n, c -> Art.lingote(c, cor)).raro(raro); m(k + "_po", "Pó de " + n, c -> Art.po(c, cor)).raro(raro); m(k + "_pepita", "Pepita de " + n, c -> Art.bolinha(c, cor, 2.8f));
    }

    // ------------------------------------------------------------------ comidas
    private static Item com(String k, String n, int f, float s, Painter p) { return reg(new Item(k, n)).comida(f, s).icone(ic(k, p)).aba(C); }
    private static Item prato(String k, String n, int f, float s, int efeito, int seg, int nivel, Painter p) { Item i = reg(new Tools.Prato(k, n, efeito, seg, nivel)).comida(f, s).icone(ic(k, p)).aba(C); return i; }
    /** Carnes: crua, assada, nomes e cores. */
    public static final String[][] CARNES = {{"carne_boi", "Carne Bovina", "Bife", "C8404A", "7A4A2E", "3"}, {"carne_porco", "Carne de Porco", "Costeleta", "F09A9A", "D8A060", "3"}, {"frango", "Frango Cru", "Frango Assado", "F0C8B0", "D8923A", "2"}, {"carne_ovelha", "Carne de Ovelha", "Cordeiro Assado", "D05A5A", "8A5030", "2"}, {"coelho", "Coelho Cru", "Coelho Assado", "E8B0A0", "C07A40", "2"}, {"carne_caca", "Carne de Caça", "Assado de Caça", "A83A3A", "6A3A24", "3"}, {"carne_jacare", "Carne de Jacaré", "Jacaré Grelhado", "E8C0B0", "C89050", "3"}, {"lula", "Lula Crua", "Lula à Dorê", "F0D0D8", "E8B050", "2"}};
    public static final String[][] PEIXES = {{"tilapia", "Tilápia", "A8B0B8", "E8E0D8"}, {"salmao", "Salmão", "E07A5A", "F0C0A0"}, {"piranha", "Piranha", "8A3A3A", "E0602A"}, {"pirarucu", "Pirarucu", "5A7A6A", "D04A3A"}, {"tucunare", "Tucunaré", "C8B03A", "F0E8B0"}, {"lambari", "Lambari", "C0C8D0", "F0F4F8"}, {"peixe_abissal", "Peixe Abissal", "2A3A6A", "40E0D0"}};

    private static void comidas() {
        com("maca", "Maçã", 4, 2.4f, c -> Art.fruta(c, 0xD8302A, 0x4A8A2A)); com("banana", "Banana", 4, 2.4f, c -> Art.garra(c, 0xF6D838)); com("coco", "Coco", 4, 3, c -> Art.fruta(c, 0x7A5434, -1)); com("manga", "Manga", 5, 3, c -> Art.fruta(c, 0xF6A030, 0x4A8A2A)); com("caju", "Caju", 4, 3, c -> { Art.fruta(c, 0xF0702A, -1); c.rect(7, 13, 9, 15, 0xFF8A6A4A); }); com("jabuticaba", "Jabuticaba", 3, 2, c -> Art.bagas(c, 0x3A1E3A, 5)); com("cereja", "Cereja", 3, 1.6f, c -> Art.bagas(c, 0xD01838, 2)); com("pitanga", "Pitanga", 3, 2, c -> Art.bagas(c, 0xE83A20, 3)); com("acai_fruta", "Açaí", 3, 2, c -> Art.bagas(c, 0x4A1E5A, 6)); com("pinhao", "Pinhão", 3, 3, c -> Art.gema(c, 0x9A5A2E, 2)); com("maracuja", "Maracujá", 4, 2.4f, c -> Art.fruta(c, 0xF0C830, 0x4A8A2A)); com("cupuacu", "Cupuaçu", 5, 3.4f, c -> Art.fruta(c, 0x8A5A34, -1)); com("laranja", "Laranja", 4, 2.4f, c -> Art.fruta(c, 0xF6901E, 0x3A7A2A));
        com("maca_dourada", "Maçã Dourada", 4, 9.6f, c -> Art.fruta(c, 0xFBD24A, 0xE8A020)).raro(2).sempreCome = true;
        // colheitas
        m("sementes_trigo", "Sementes de Trigo", c -> Art.graos(c, 0x7AA83A)); m("trigo", "Trigo", c -> { for (int k = 0; k < 4; k++) for (int y = 2; y < 15; y++) { int x = 4 + k * 2 + (y > 9 ? (k - 1) / 2 : 0); c.set(x, y, 0xFF000000 | Mth.shade(0xDCB848, y < 7 ? (y % 2 == 0 ? 1.15f : 0.85f) : 0.7f)); if (y < 7) c.set(x + 1, y, 0xFF000000 | Mth.shade(0xDCB848, 0.8f)); } c.rect(4, 10, 11, 10, 0xFF9A3A24); c.outline(0xFF5A4418); });
        com("cenoura", "Cenoura", 3, 3.6f, c -> Art.raiz(c, 0xF08A1E, 0x4A9A2A)); com("batata", "Batata", 1, 0.6f, c -> Art.bruto(c, 0xD8B056)); com("beterraba", "Beterraba", 1, 1.2f, c -> Art.fruta(c, 0x9A2438, 0x4A8A2A)); com("milho", "Milho", 2, 1, c -> Art.espiga(c, 0xF6D038, 0x5AA03A)); m("arroz", "Arroz", c -> Art.graos(c, 0xF4F0DC)); m("feijao", "Feijão", c -> Art.graos(c, 0x5A2A1E)); m("mandioca", "Mandioca", c -> Art.raiz(c, 0x8A5A34, 0x5A9A3A)); com("tomate", "Tomate", 3, 1.6f, c -> Art.fruta(c, 0xE0301E, 0x3A8A2A)); m("soja", "Soja", c -> Art.graos(c, 0xD8C878)); m("cafe", "Grãos de Café", c -> Art.graos(c, 0x6A3A1E)); m("algodao", "Algodão", c -> Art.bagas(c, 0xF8F8F4, 4)); com("morango", "Morango", 3, 1.6f, c -> { Art.fruta(c, 0xE8283A, 0x3A9A2A); for (int i = 0; i < 6; i++) c.set(4 + c.r.nextInt(7), 7 + c.r.nextInt(6), 0xFFFFE080); }); com("pimenta", "Pimenta", 1, 0.4f, c -> Art.garra(c, 0xF03A10)); com("abacaxi", "Abacaxi", 5, 3, c -> { Art.fruta(c, 0xE8B02E, -1); for (int i = 0; i < 5; i++) c.line(8, 4, 4 + i * 2, 0, 0xFF4A8A2A); }); com("amendoim", "Amendoim", 2, 2, c -> Art.bagas(c, 0xC89A5E, 2)); com("guarana", "Guaraná", 2, 1, c -> Art.bagas(c, 0xD8202A, 4)); com("uva", "Uvas", 3, 1.8f, c -> Art.bagas(c, 0x6A2A9A, 6)); com("bagalume", "Bagalume", 2, 2, c -> Art.bagas(c, 0x7EFFE0, 3)); com("solanita", "Solanita", 3, 2, c -> Art.chama(c, 0xFF7A20)); com("fatia_melancia", "Fatia de Melancia", 2, 1.2f, c -> { Art.poly(c, 0xFF4A8A2A, 1, 4, 15, 4, 12, 13, 4, 13); Art.poly(c, 0xFFE8384A, 3, 4, 13, 4, 11, 11, 5, 11); c.set(6, 6, 0xFF2A1A1A); c.set(9, 7, 0xFF2A1A1A); c.set(7, 9, 0xFF2A1A1A); c.outline(0xFF1E3A14); }); com("fruta_estelar", "Fruta Estelar", 4, 2.4f, c -> Art.estrela(c, 0xC88AF0, 5)).sempreCome = true;
        for (final String[] q : CARNES) { final int cr = Integer.parseInt(q[3], 16), as = Integer.parseInt(q[4], 16); final boolean coxa = q[0].equals("frango") || q[0].equals("coelho"); int f = Integer.parseInt(q[5]); com(q[0], q[1], f, f * 0.6f, c -> { if (coxa) Art.coxa(c, cr); else Art.carne(c, cr, 0xF8E0D8); }); com(q[0] + "_assado", q[2], f == 3 ? 8 : 6, f == 3 ? 12.8f : 7.2f, c -> { if (coxa) Art.coxa(c, as); else Art.carne(c, as, 0xE8C080); }); }
        for (final String[] q : PEIXES) { final int a = Integer.parseInt(q[2], 16), b = Integer.parseInt(q[3], 16); com(q[0], q[1], 2, 0.4f, c -> Art.peixe(c, a, b)); com(q[0] + "_assado", q[1] + " na Brasa", 6, 7.2f, c -> Art.peixe(c, Mth.mix(a, 0xB87A3A, 0.6f), 0xE8C890)); }
        com("carne_podre", "Carne Podre", 4, 0.8f, c -> Art.carne(c, 0x8A6A3A, 0x6A8A4A)); com("ovo", "Ovo", 1, 0.6f, c -> Art.ovo(c, 0xF0DEC0, 0xE0C8A0)); com("batata_assada", "Batata Assada", 5, 6, c -> Art.bruto(c, 0xC88A3A));
        reg(new Tools.CarneSemente("carne_semente", "Carne-Semente", false)).comida(3, 2).aba(-1).icone(ic("carne_semente", c -> Art.carne(c, 0x9AE0A0, 0xE8FFE8))); reg(new Tools.CarneSemente("carne_semente_assada", "Carne-Semente Assada", true)).comida(7, 9).aba(-1).icone(ic("carne_semente_assada", c -> Art.carne(c, 0xB08A50, 0xE8D0A0)));
        com("pipoca", "Pipoca", 4, 2, c -> Art.bagas(c, 0xF8F0D0, 6)); com("alga_seca", "Alga Seca", 2, 1, c -> Art.placa(c, 0x2E4A2A));
        // ingredientes
        m("acucar", "Açúcar", c -> Art.po(c, 0xF6F6FA)); m("sal", "Sal", c -> Art.po(c, 0xF0E4E4)); m("farinha", "Farinha de Trigo", c -> Art.po(c, 0xF0E8D8)); m("fuba", "Fubá", c -> Art.po(c, 0xF6D050)); m("polvilho", "Polvilho", c -> Art.po(c, 0xF8F6EE)); m("massa", "Massa", c -> Art.bolinha(c, 0xE8D0A0, 5.4f)); m("cacau", "Cacau", c -> Art.graos(c, 0x7A4424)); m("azeite", "Azeite de Dendê", c -> Art.garrafa(c, 0xE87A1A, 0xF8D080)); com("queijo", "Queijo", 4, 5, c -> Art.bolo(c, 0xF6CC50, 0xF8DC78, 0xF6CC50)); com("manteiga", "Manteiga", 1, 3, c -> Art.quadrado(c, 0xF8E48A, 0xFFF4B8)); m("creme", "Creme de Leite", c -> Art.frasco(c, 0xF8F4E8, true));
        // pratos
        com("pao", "Pão", 5, 6, c -> Art.pao(c, 0xC88A3E)); com("pao_de_queijo", "Pão de Queijo", 5, 7, c -> Art.bolinhas(c, 0xF0C860, 3, 0xF8E090)); com("tapioca", "Tapioca", 6, 6, c -> Art.poly(c, 0xFFF4F0E4, 2, 5, 14, 5, 12, 13, 4, 13)); com("cuscuz", "Cuscuz", 7, 7, c -> Art.tigela(c, 0xF6D050, 0xE8B830, 0xFFF0A0)); com("pamonha", "Pamonha", 6, 8, c -> Art.espiga(c, 0xF0E070, 0x9AB84A)); com("farofa", "Farofa", 5, 5, c -> Art.tigela(c, 0xE0B868, 0xB0803A, 0xF0D890)); com("polenta", "Polenta Frita", 6, 7, c -> Art.quadrado(c, 0xF6C840, 0xFFE880));
        prato("feijoada", "Feijoada", 12, 18, Fx.FORCA, 90, 0, c -> Art.tigela(c, 0x3A201A, 0xB04A3A, 0xF0E0C0)); prato("moqueca", "Moqueca", 11, 16, Fx.RESPIRAR, 180, 0, c -> Art.tigela(c, 0xF08A2A, 0xF4F0E0, 0x4A9A3A)); prato("acaraje", "Acarajé", 8, 10, Fx.ANTIFOGO, 120, 0, c -> Art.bolinhas(c, 0xC86A20, 3, 0xF0A040)); prato("vatapa", "Vatapá", 9, 12, Fx.RESISTENCIA, 90, 0, c -> Art.tigela(c, 0xF0B040, 0xF08A60, 0xF8E0A0)); prato("churrasco", "Espetinho", 9, 13, Fx.FORCA, 45, 0, c -> Art.espeto(c, 0x8A4A2A, 0xD8A040)); prato("acai", "Açaí na Tigela", 8, 9, Fx.VELOCIDADE, 90, 1, c -> Art.tigela(c, 0x4A1E5A, 0xF6D838, 0xE8283A)); prato("coxinha", "Coxinha", 7, 9, -1, 0, 0, c -> Art.gema(c, 0xE09A3A, 2)); prato("pastel", "Pastel", 7, 8, Fx.PRESSA, 45, 0, c -> { Art.poly(c, 0xFFE8B050, 2, 4, 14, 4, 14, 12, 2, 12); for (int i = 2; i < 14; i += 2) { c.set(i, 4, 0xFFB07828); c.set(i, 11, 0xFFB07828); } c.outline(0xFF6A4414); });
        prato("brigadeiro", "Brigadeiro", 4, 3, Fx.PRESSA, 60, 0, c -> Art.bolinhas(c, 0x4A2414, 3, 0x7A4A2A)); prato("quindim", "Quindim", 5, 4, Fx.BRILHO, 30, 0, c -> Art.bolo(c, 0xF6B820, 0xFFD850, 0xF6B820)); prato("rapadura", "Rapadura", 4, 2, Fx.VELOCIDADE, 45, 0, c -> Art.quadrado(c, 0x9A5A24, 0xC88A4A)); prato("bolo_cenoura", "Bolo de Cenoura", 7, 8, Fx.VISAO, 120, 0, c -> Art.bolo(c, 0xF09A3A, 0x4A2414, 0x4A2414)); prato("bolo_fuba", "Bolo de Fubá", 7, 8, -1, 0, 0, c -> Art.bolo(c, 0xF6D050, 0xE8B030, 0xF6D050)); prato("pudim", "Pudim", 6, 5, Fx.ABSORCAO, 60, 0, c -> Art.bolo(c, 0xF0C060, 0xA85A1A, 0xF0C060)); prato("canjica", "Canjica", 8, 9, Fx.REGENERACAO, 8, 0, c -> Art.tigela(c, 0xF8F4E8, 0xF0E0A0, 0xA85A24)); prato("sorvete", "Sorvete", 5, 3, Fx.ANTIFOGO, 60, 0, c -> { Art.poly(c, 0xFFD8A050, 4, 8, 12, 8, 8, 16); c.disc(7.5f, 6, 4, 0xFFF8B0D0); c.disc(6, 5, 1.6f, 0xFFFFE0F0); c.outline(0xFF6A3A2A); }); prato("chocolate_barra", "Barra de Chocolate", 4, 3, Fx.VELOCIDADE, 20, 0, c -> Art.quadrado(c, 0x6A3A1E, 0x8A5434)); prato("biscoitos", "Biscoitos", 3, 2, -1, 0, 0, c -> Art.bolinhas(c, 0xD8A862, 3, 0x5A3218)); prato("torta_maca", "Torta de Maçã", 8, 8, Fx.ABSORCAO, 30, 0, c -> Art.bolo(c, 0xE0B070, 0xC8803A, 0xD8302A));
        prato("sopa_cogumelo", "Sopa de Cogumelos", 6, 7.2f, -1, 0, 0, c -> Art.tigela(c, 0xC89A6A, 0xD02A22, 0x9A7252)); prato("ensopado", "Ensopado de Carne", 10, 12, -1, 0, 0, c -> Art.tigela(c, 0x9A5A2A, 0xF08A1E, 0x7A4A2E)); prato("caldo_piranha", "Caldo de Piranha", 8, 10, Fx.FORCA, 60, 1, c -> Art.tigela(c, 0xD8602A, 0xE8E0D8, 0x4A9A3A)); prato("salada", "Salada", 6, 6, Fx.REGENERACAO, 4, 0, c -> Art.tigela(c, 0x6AAA3A, 0xE0301E, 0xF08A1E)); prato("omelete", "Omelete", 6, 7, -1, 0, 0, c -> Art.poly(c, 0xFFF8D850, 2, 6, 13, 4, 14, 10, 4, 12)); prato("sushi", "Sushi", 6, 8, Fx.RESPIRAR, 60, 0, c -> { c.rect(3, 6, 12, 12, 0xFFF6F4F0); c.rect(3, 4, 12, 7, 0xFFF08A60); c.rect(6, 4, 9, 12, 0xFF22382A); c.outline(0xFF1C1720); }); prato("pizza", "Pizza", 9, 10, -1, 0, 0, c -> { Art.poly(c, 0xFFF0C050, 1, 3, 15, 3, 8, 15); Art.poly(c, 0xFFC87A30, 1, 2, 15, 2, 14, 5, 2, 5); c.disc(6, 7, 1.4f, 0xFFD03A24); c.disc(10, 7, 1.4f, 0xFFD03A24); c.disc(8, 10, 1.2f, 0xFFD03A24); c.outline(0xFF5A2A14); }); prato("hamburguer", "Hambúrguer", 11, 14, -1, 0, 0, c -> { c.disc(7.5f, 7, 5.5f, 0xFFD89040); c.rect(1, 8, 14, 9, 0xFF5AAA3A); c.rect(2, 10, 13, 11, 0xFF6A3A1E); c.rect(1, 9, 14, 9, 0xFFF0C040); c.rect(2, 12, 13, 13, 0xFFC87A30); c.outline(0xFF1C1720); });
        // bebidas
        beb("agua_coco", "Água de Coco", 2, 3, Fx.REGENERACAO, 4, c -> Art.copo(c, 0xE8F4F0, 0x4A8A2A)); beb("caldo_cana", "Caldo de Cana", 3, 2, Fx.VELOCIDADE, 45, c -> Art.copo(c, 0xB8C84A, 0x5A9A3A)); beb("refri_guarana", "Refrigerante de Guaraná", 3, 2, Fx.PRESSA, 90, c -> Art.garrafa(c, 0x3A7A2A, 0xD8202A)); beb("cafe_xicara", "Cafezinho", 2, 2, Fx.VELOCIDADE, 120, c -> Art.copo(c, 0x4A2A1A, -1)); beb("suco_uva", "Suco de Uva", 3, 3, Fx.RESISTENCIA, 30, c -> Art.copo(c, 0x6A2A9A, 0xF0F0F0)); beb("suco_laranja", "Suco de Laranja", 3, 3, Fx.SALTO, 45, c -> Art.copo(c, 0xF6A030, 0xF0F0F0)); beb("vitamina", "Vitamina de Banana", 5, 6, Fx.FORCA, 30, c -> Art.copo(c, 0xF4E4B0, 0xE03A50)); beb("chimarrao", "Chimarrão", 2, 4, Fx.VISAO, 120, c -> { Art.tigela(c, 0x5A8A3A, 0x7AAA4A, 0x4A7A2A); c.line(8, 6, 13, 0, 0xFFD0D4DA); }); beb("mel_frasco", "Frasco de Mel", 6, 2.4f, -1, 0, c -> Art.frasco(c, 0xF0A020, true)); beb("leite_frasco", "Copo de Leite", 2, 2, -1, 0, c -> Art.copo(c, 0xF8F8F8, -1));
        comb("tigela", c -> Art.tigela(c, 0x6A4424, 0x7A5030, 0x5A3A1E)); 
    }
    private static void comb(String k, Painter p) { m(k, "Tigela", p); for (String s : new String[]{"cuscuz", "farofa", "feijoada", "moqueca", "vatapa", "acai", "canjica", "sopa_cogumelo", "ensopado", "caldo_piranha", "salada"}) { get(s).devolve = "tigela"; get(s).pilha = 16; } }
    private static void beb(String k, String n, int f, float s, int ef, int seg, Painter p) { Item i = prato(k, n, f, s, ef, seg, 0, p); i.bebida = true; i.sempreCome = true; i.pilha = 16; i.devolve = "frasco"; }

    // ------------------------------------------------------------------ blocos como itens
    private static void itensDeBloco() {
        for (int i = 1; i < Blocks.total; i++) { Block b = Blocks.ALL[i]; if (b.liquido || b == Blocks.FOGO || b.familia.equals("cultivo") || b.familia.equals("oculto") || MAPA.containsKey(b.key)) { if (MAPA.containsKey(b.key)) b.item = MAPA.get(b.key); continue; } Item t = reg(new Item(b.key, b.nome)); t.bloco = b; t.aba = b.aba; t.combustivel = b.combustivel; t.dica = b.dica; t.icone = -1; b.item = t; }
        for (String[] q : Blocks.CULTIVOS) { Item s = get(q[5]); s.bloco = Blocks.get("cultivo_" + q[0]); Blocks.get("cultivo_" + q[0]).item = s; }
        get("rubrita").bloco = Blocks.get("fio_rubrita"); Blocks.get("fio_rubrita").item = get("rubrita");
        for (int i = 0; i < 16; i++) { String c = Blocks.COR[i]; get("la_" + c); }
    }

    private static void grupos() {
        for (Blocks.Madeira m : Blocks.MADEIRAS) { grupo("tabuas", "Tábuas (qualquer)", m.key + "_tabuas"); grupo("troncos", "Tronco (qualquer)", m.key + "_tronco", m.key + "_descascado"); grupo("folhas", "Folhas (qualquer)", m.key + "_folhas"); grupo("mudas", "Muda (qualquer)", m.key + "_muda"); grupo("lajes_madeira", "Laje de madeira", m.key + "_laje"); grupo("tronco_" + m.key, "Tronco de " + m.nome, m.key + "_tronco", m.key + "_descascado"); }
        for (String c : Blocks.COR) { grupo("la", "Lã (qualquer)", "la_" + c); grupo("vidros", "Vidro (qualquer)", "vidro_" + c); grupo("corantes", "Corante (qualquer)", "corante_" + c); grupo("velas", "Vela (qualquer)", "vela_" + c); }
        grupo("vidros", "Vidro (qualquer)", "vidro"); grupo("pedregulho", "Pedra bruta (qualquer)", "pedregulho", "ardosia", "basalto", "tufo", "granito", "diorito", "andesito", "rocha_ignea", "rocha_negra", "calcario", "gnaisse", "xisto"); grupo("carvao", "Carvão ou coque", "carvao", "carvao_vegetal", "coque"); grupo("areia", "Areia (qualquer)", "areia", "areia_vermelha", "areia_negra");
        grupo("peixe_cru", "Peixe cru", "tilapia", "salmao", "tucunare", "lambari", "piranha", "pirarucu"); grupo("penas", "Pena (qualquer)", "pena", "pena_arara"); grupo("carne_crua", "Carne crua", "carne_boi", "carne_porco", "carne_ovelha", "carne_caca", "carne_jacare", "frango"); grupo("frutas", "Fruta (qualquer)", "maca", "banana", "manga", "caju", "laranja", "morango", "uva", "cereja", "pitanga", "abacaxi", "maracuja"); grupo("cristais", "Cristal (qualquer)", "cristal_azul", "cristal_rosa", "cristal_verde", "cristal_dourado", "cristal_violeta", "cristal_rubro"); grupo("cogumelos", "Cogumelo (qualquer)", "cogumelo_marrom", "cogumelo_vermelho"); grupo("gema", "Gema (qualquer)", "rubi", "safira", "topazio", "ametista", "esmeralda");
    }

    private static boolean pronto;
    /** Registra tudo na ordem certa. Pode ser chamado várias vezes. */
    public static synchronized void init() {
        if (pronto) return;
        pronto = true;
        Blocks.init(); com.triolevelup.sementerra.world.Biome.init();
        ferramentas(); materiais(); comidas(); Swords.init(); Armor.init(); Tools.init();
        itensDeBloco(); grupos();
        com.triolevelup.sementerra.entity.Species.init();
        Tools.ovos();
        Recipes.init();
        Loot.init();
        com.triolevelup.sementerra.block.Stations.itens();
    }

    public static Map<String, List<Item>> grupos0() { return GRUPO; }
}
