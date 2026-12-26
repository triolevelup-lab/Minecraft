package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Tesouros: baús de estruturas, pesca e escambo. Entradas "item min max peso"; prefixos: * encantado, @ um da família. */
public final class Loot {
    private Loot() {}
    private static final class Ent { String k; int a, b, p; }
    private static final class Tab { int min, max; final List<Ent> e = new ArrayList<Ent>(); int soma; final List<Ent> raro = new ArrayList<Ent>(); float chRaro; }
    private static final HashMap<String, Tab> T = new HashMap<String, Tab>();

    private static void t(String nome, int min, int max, float chRaro, String comuns, String raros) { Tab t = new Tab(); t.min = min; t.max = max; t.chRaro = chRaro; ler(comuns, t.e); ler(raros, t.raro); for (Ent e : t.e) t.soma += e.p; T.put(nome, t); }
    private static void ler(String s, List<Ent> o) { for (String q : s.split(";")) { q = q.trim(); if (q.isEmpty()) continue; String[] v = q.split(" "); Ent e = new Ent(); e.k = v[0]; e.a = v.length > 1 ? Integer.parseInt(v[1]) : 1; e.b = v.length > 2 ? Integer.parseInt(v[2]) : e.a; e.p = v.length > 3 ? Integer.parseInt(v[3]) : 10; o.add(e); } }

    private static ItemStack cria(Ent e, Rng r) {
        String k = e.k; boolean enc = k.startsWith("*"); if (enc) k = k.substring(1); Item i;
        if (k.equals("@espada")) i = r.pick(Swords.TODAS.subList(0, 24)); else if (k.equals("@estilo")) i = r.pick(Swords.TODAS.subList(Swords.MATERIAIS.length, Swords.MATERIAIS.length + Swords.ESTILOS.length)); else if (k.equals("@lendaria")) i = r.pick(Swords.LENDARIAS); else if (k.equals("@armadura")) i = Armor.TODAS.get(r.nextInt(12)).pecas[r.nextInt(4)]; else if (k.equals("@armadura_boa")) i = Armor.TODAS.get(12 + r.nextInt(12)).pecas[r.nextInt(4)];
        else if (k.equals("@pocao")) return Tools.pocao(r.nextInt(Tools.POCOES.length), r.nextInt(3), r.chance(0.3f)); else if (k.equals("@livro")) { ItemStack s = ItemStack.of("livro_encantado"); Enc q = Enc.TODOS[r.nextInt(Enc.TODOS.length)]; s.enc(q.key, 1 + r.nextInt(q.max)); return s; } else if (k.equals("@semente")) { ItemStack s = ItemStack.of("ovo_dna"); s.tag().put("dna", r.nextLong()).put("filhote", true).put("manso", true); return s; } else if (k.equals("@dna")) { ItemStack s = ItemStack.of("dna"); s.tag().put("dna", r.nextLong()); return s; } else if (k.equals("@cajado")) { List<Item> c = new ArrayList<Item>(); for (Item q : Items.ALL) if (q.key.startsWith("cajado_")) c.add(q); i = r.pick(c); } else if (k.equals("@disco")) i = Items.get("disco_" + r.nextInt(12)); else if (k.equals("@espada_semente")) return Swords.semente(r.nextLong());
        else i = Items.get(k);
        ItemStack s = new ItemStack(i, Math.min(i.pilha, r.range(e.a, e.b))); if (i.durabilidade > 0 && r.chance(0.6f)) s.gasto = r.nextInt(Math.max(1, i.durabilidade * 2 / 3)); if (enc) for (Object[] q : Enc.sortear(i, 8 + r.nextInt(22), r)) s.enc(((Enc) q[0]).key, (Integer) q[1]); return s;
    }
    private static Ent um(List<Ent> l, int soma, Rng r) { int k = r.nextInt(Math.max(1, soma)); for (Ent e : l) if ((k -= e.p) < 0) return e; return l.get(l.size() - 1); }
    public static boolean existe(String t) { return T.containsKey(t); }
    public static ItemStack sortear(String tab, Rng r) { Tab t = T.get(tab); if (t == null) throw new IllegalArgumentException("tabela desconhecida: " + tab); if (!t.raro.isEmpty() && r.chance(t.chRaro)) { int s = 0; for (Ent e : t.raro) s += e.p; return cria(um(t.raro, s, r), r); } return cria(um(t.e, t.soma, r), r); }
    public static void encher(Inv inv, String tab, Rng r) { Tab t = T.get(tab); if (t == null) return; int n = r.range(t.min, t.max); for (int i = 0; i < n; i++) { ItemStack s = sortear(tab, r); for (int k = 0; k < 20; k++) { int q = r.nextInt(inv.size()); if (inv.it[q] == null) { inv.it[q] = s; break; } } } }

    /** O que sai da água. */
    public static ItemStack pesca(World w, int x, int z, Rng r, int sorte) {
        float tes = 0.06f + sorte * 0.03f, lixo = Math.max(0.02f, 0.12f - sorte * 0.03f), q = r.nextFloat(); if (q < tes) return sortear("pesca_tesouro", r); if (q < tes + lixo) return sortear("pesca_lixo", r);
        if (r.chance(0.14f)) { ItemStack s = ItemStack.of("carne_semente"); s.tag().put("dna", Genome.peixe(w.seed, w.dim.id, r.nextInt(5))); return s; }
        Biome b = w.bioma(x, z); String k = b.key; boolean mar = k.startsWith("oceano") || k.equals("recife") || k.startsWith("praia"); String[] l = mar ? new String[]{"salmao", "salmao", "tilapia", "lula", "peixe_abissal"} : k.equals("pantanal") || k.equals("selva") || k.equals("mangue") ? new String[]{"piranha", "piranha", "pirarucu", "tucunare", "lambari"} : new String[]{"tilapia", "tilapia", "lambari", "lambari", "tucunare", "salmao", "piranha", "pirarucu"}; if (w.dim.id > 0) return ItemStack.of("peixe_abissal"); return ItemStack.of(l[r.nextInt(l.length)]);
    }

    private static boolean pronto;
    public static void init() {
        if (pronto) return; pronto = true;
        t("pesca_tesouro", 1, 1, 0, "*arco 1 1 8;*vara_pesca 1 1 8;@livro 1 1 14;etiqueta 1 1 8;sela 1 1 6;concha 1 3 14;prismarinho 2 6 12;moeda 1 5 14;@dna 1 1 6;ouro_pepita 3 9 10;*tridente 1 1 2;totem 1 1 1", "");
        t("pesca_lixo", 1, 1, 0, "graveto 1 3;couro 1 1;osso 1 2;linha 1 2;tigela 1 1;alga 1 3;vitoria_regia 1 1;botas_couro 1 1 6;carne_podre 1 2;frasco 1 1;tinta_lula 1 2", "");
        t("vila_casa", 3, 7, 0.06f, "pao 1 4 16;maca 1 5 14;batata 1 5 10;cenoura 1 5 10;trigo 2 8 12;sementes_trigo 2 6 10;graveto 1 6 8;tocha 2 8 10;papel 1 4 6;livro 1 1 4;linha 1 4 6;moeda 1 3 8;carvao 1 4 8;pao_de_queijo 1 3 8;brigadeiro 1 3 5;cafe_xicara 1 1 4;corda 1 2 4", "esmeralda 1 2;@disco 1 1;bussola 1 1;@livro 1 1");
        t("vila_ferreiro", 3, 7, 0.14f, "ferro_lingote 1 5 16;ouro_lingote 1 3 8;bronze_lingote 1 4 10;carvao 2 8 12;ferro_pepita 3 9 10;espada_ferro 1 1 6;picareta_ferro 1 1 6;@armadura 1 1 12;maca 1 3 8;obsidiana 1 3 4;aco_lingote 1 2 5;engrenagem_ferro 1 2 4", "diamante 1 2;*@estilo 1 1;sela 1 1;chave 1 1");
        t("vila_templo", 2, 6, 0.15f, "livro 1 3 12;papel 2 6 10;vela_branco 1 4 10;moeda 2 6 10;lazulita 2 6 10;frasco_agua 1 2 8;@pocao 1 1 10;ouro_pepita 2 8 8", "@livro 1 1;maca_dourada 1 1;totem 1 1 3");
        t("vila_castelo", 5, 9, 0.35f, "moeda 4 16 14;ouro_lingote 1 5 12;esmeralda 1 3 8;@armadura 1 1 10;@estilo 1 1 8;livro 1 3 8;feijoada 1 1 6;churrasco 1 3 8;rubi 1 2 5;safira 1 2 5;@pocao 1 2 8", "*@armadura_boa 1 1;*@estilo 1 1;@lendaria 1 1 2;@livro 1 1;@semente 1 1 4");
        t("masmorra", 4, 8, 0.16f, "osso 1 6 14;carne_podre 1 5 12;polvora 1 5 10;linha 1 5 10;trigo 1 4 8;ferro_lingote 1 4 10;balde 1 1 5;rubrita 1 6 9;pao 1 2 8;cenoura 1 3 5;moeda 1 4 8;corda 1 3 5", "sela 1 1;etiqueta 1 1;@disco 1 1 14;maca_dourada 1 1;@livro 1 1 12;*@espada 1 1;@dna 1 1");
        t("mina", 4, 8, 0.1f, "trilho 4 12 16;trilho_eletrico 1 4 6;tocha 2 10 14;carvao 3 8 12;ferro_lingote 1 5 12;ouro_lingote 1 3 6;rubrita 4 9 8;lazulita 4 9 8;pao 1 3 12;cobre_lingote 2 6 10;estanho_lingote 1 4 8;corda 1 4 6;tnt 1 2 4", "diamante 1 3;picareta_aco 1 1;etiqueta 1 1;carrinho_motor 1 1 6;@livro 1 1");
        t("templo_deserto", 4, 8, 0.3f, "areia 1 8 6;osso 2 6 12;ouro_lingote 1 5 12;carne_podre 2 6 10;esmeralda 1 3 6;polvora 1 6 8;topazio 1 3 8;moeda 2 8 10;ferro_lingote 1 4 8", "diamante 1 3;maca_dourada 1 1;@livro 1 1;khopesh 1 1 8;*khopesh 1 1 5;@lendaria 1 1 1");
        t("templo_selva", 4, 8, 0.3f, "ouro_lingote 1 5 10;osso 2 6 10;bambu 2 6 8;esmeralda 1 3 8;jade 1 4 10;cacau 2 5 8;flecha_veneno 2 8 10;cipo 2 5 6;carne_podre 1 4 8", "diamante 1 3;macuahuitl 1 1 12;@livro 1 1;@semente 1 1 8;@lendaria 1 1 1;pele_onca 1 3");
        t("naufragio", 4, 9, 0.22f, "carvao 1 4 8;papel 1 6 8;moeda 3 12 14;ouro_pepita 3 9 10;ferro_pepita 3 9 10;polvora 1 5 8;corda 1 4 8;lula_assado 1 3 4;prismarinho 1 5 8;concha 1 3 8;batata 1 5 6;esmeralda 1 3 6", "bussola 1 1;mapa 1 1;sabre 1 1;*cimitarra 1 1;barco 1 1;luneta 1 1;@disco 1 1;elmo_mergulhador 1 1 6");
        t("torre_mago", 5, 9, 0.35f, "livro 1 3 12;lazulita 3 9 12;luminita 2 8 10;@pocao 1 1 14;frasco 1 4 8;ametista 1 4 8;perola_vazio 1 2 6;tinta_lula 1 3 6;olho_aranha 1 4 8;vela_roxo 1 4 6", "@livro 1 1 14;@cajado 1 1 14;nucleo_arcano 1 1 10;elmo_arcana 1 1 6;peitoral_arcana 1 1 5;@semente 1 1 4;semente_primordial 1 1 5");
        t("cripta", 4, 8, 0.24f, "osso 2 8 16;carne_podre 2 7 12;moeda 2 8 12;prata_lingote 1 4 8;vela_preto 1 4 8;linha 1 5 8;farinha_osso 2 8 8;espada_osso 1 1 5;elmo_osso 1 1 5", "*espada_prata 1 1;@livro 1 1;totem 1 1 4;@disco 1 1;@lendaria 1 1 1;foice_guerra 1 1 5");
        t("goblin", 3, 7, 0.16f, "carne_caca 1 4 10;osso 1 5 10;moeda 2 9 14;cobre_lingote 2 6 10;ferro_lingote 1 3 8;corda 1 3 6;cogumelo_marrom 1 4 8;silex 1 5 8;adaga 1 1 6;tocha 2 6 8", "rubi 1 2;esmeralda 1 3;*adaga 1 1;ladra 1 1 2;ouro_lingote 2 5;chave 1 1");
        t("laboratorio", 5, 9, 0.35f, "circuito 1 4 14;rubrita 3 9 12;fio_cobre 2 8 12;ferro_placa 1 4 10;frasco 1 4 8;vidro 1 5 6;@dna 1 1 12;seringa 1 2 8;silicio 1 5 10;bateria 1 1 8;borracha 1 4 6", "circuito_avancado 1 2 14;essencia 1 3 12;processador 1 1 5;nucleo_robo 1 1 4;@semente 1 1 10;motor_eletrico_item 1 2 10;controle 1 1 5");
        t("ninho", 2, 5, 0.12f, "teia_seda 1 5 14;linha 2 8 14;olho_aranha 1 4 10;osso 1 5 10;carne_podre 1 3 6;flecha 2 8 8", "*arco 1 1;@livro 1 1;etiqueta 1 1");
        t("santuario", 4, 8, 0.3f, "prismarinho 2 9 14;concha 1 4 12;moeda 2 9 8;ouro_lingote 1 5 10;safira 1 3 8;peixe_abissal 1 3 6;tinta_lume 1 3 8", "tridente 1 1 8;*tridente 1 1 6;canto_iara 1 1 2;@livro 1 1;elmo_mergulhador 1 1;esponja 1 2");
        t("forja_ana", 5, 9, 0.35f, "ferro_lingote 2 8 12;aco_lingote 2 6 12;carvao 3 9 8;titanio_bruto 1 4 8;mithril_bruto 1 2 4;ouro_lingote 1 6 8;engrenagem_ferro 1 3 8;tijolos 2 8 4", "@armadura_boa 1 1 12;*machado_duplo 1 1 8;martelo_aco 1 1 8;mithril_lingote 1 2 8;adamante_lingote 1 1 4;@lendaria 1 1 2");
        t("saqueadores", 3, 7, 0.2f, "flecha 3 9 14;trigo 1 5 8;ferro_lingote 1 4 10;moeda 1 6 10;carne_boi 1 3 8;batata 1 4 6;escudo_madeira 1 1 5;corda 1 3 6", "*besta 1 1;@livro 1 1;machado_duplo 1 1;etiqueta 1 1;@estilo 1 1");
        t("cabana", 3, 6, 0.3f, "olho_aranha 1 4 12;cogumelo_vermelho 1 4 10;frasco 1 4 10;gosma 1 4 8;acucar 1 4 6;@pocao 1 1 14;luminita 1 4 6", "@livro 1 1;caldeirao 1 1 4;@dna 1 1;cuca_vem 1 1 2");
        t("iglu", 2, 5, 0.12f, "bola_neve 2 8 10;carvao 1 4 10;tilapia_assado 1 3 10;couro 1 3 8;maca 1 3 8;tocha 2 6 8;osso 1 4 6", "maca_dourada 1 1;inverno 1 1 1;@livro 1 1");
        t("dirigivel", 4, 8, 0.35f, "latao_lingote 2 6 14;engrenagem_latao 1 4 12;vela_tecido 1 5 12;corda 1 5 10;carvao 2 8 8;cobre_lingote 2 6 8;mapa 1 1 4;helice 1 2 6;cola 1 3 6", "planador 1 1 12;elmo_engenheiro 1 1 8;chave 1 1 10;luneta 1 1 8;mochila_jato 1 1 1;motor_eletrico_item 1 1 8");
        t("moinho", 2, 6, 0.1f, "trigo 3 12 16;farinha 2 8 14;pao 1 4 10;sementes_trigo 3 9 10;engrenagem_madeira 1 3 8;corda 1 2 6;milho 1 6 8", "engrenagem_latao 1 2;chave 1 1;feijoada 1 1");
        t("fossil", 2, 5, 0.3f, "osso 3 9 16;farinha_osso 3 9 12;carvao 1 5 8;argila 1 4 6;silex 1 4 8", "@dna 1 1 20;@semente 1 1 8;casco 1 2 6;chifre 1 2 6");
        t("fortaleza_rei", 5, 10, 0.4f, "ouro_lingote 2 7 12;osso 2 8 10;ferro_lingote 2 8 10;moeda 4 16 12;aco_lingote 1 5 8;@pocao 1 1 8;diamante 1 2 5;olho_guia 1 1 5;perola_vazio 1 2 6", "*@armadura_boa 1 1 12;*@estilo 1 1 12;@livro 1 1 12;maca_dourada 1 2 8;@lendaria 1 1 4;@semente 1 1 4");
        t("templo_boitata", 5, 10, 0.4f, "ignio_bruto 1 3 6;rubi 1 4 10;ouro_lingote 2 7 12;po_brasa 1 4 8;flecha_fogo 3 9 8;magma 1 5 6;topazio 1 4 8;moeda 4 14 10", "peitoral_rubi 1 1 6;elmo_rubi 1 1 6;@livro 1 1 12;espada_ignio 1 1 6;flamberge 1 1 8;@lendaria 1 1 4;@semente 1 1 6");
        t("covil_mapinguari", 5, 10, 0.4f, "carne_caca 1 5 10;couro 2 7 10;esmeralda 1 5 10;jade 1 5 8;ouro_lingote 1 6 10;osso 2 8 10;acai_fruta 2 6 6;pele_onca 1 3 8", "*@armadura_boa 1 1 12;@livro 1 1 12;espinho_curupira 1 1 3;@lendaria 1 1 4;@semente 1 1 10;maca_dourada 1 2 8");
        t("abismo", 4, 8, 0.24f, "ouro_lingote 1 6 14;vara_brasa 1 3 8;cristal_igneo 2 9 12;obsidiana 1 4 8;ignio_bruto 1 3 8;po_brasalume 2 6 8;fel_magma 1 3 8;carne_podre 1 4 6;abissalita_bruto 1 1 3", "abissalita_lingote 1 1 8;*espada_ouro 1 1;@livro 1 1 12;@disco 1 1;sela 1 1;@armadura_boa 1 1 6;abismo 1 1 1");
        t("vazio", 4, 8, 0.35f, "perola_vazio 1 4 12;diamante 1 3 8;ferro_lingote 2 7 10;ouro_lingote 2 7 10;fruta_estelar 1 5 8;vazium_bruto 1 2 5;safira 1 4 8", "asas_estelares 1 1 6;*espada_diamante 1 1 8;*@armadura_boa 1 1 14;vazium_lingote 1 2 8;@livro 1 1 12;gravidade 1 1 1");
        t("crisalia", 4, 8, 0.3f, "ametista 2 7 12;prisma 1 3 8;luminita 2 8 12;safira 1 4 8;lente 1 3 6;prisma_optico 1 1 6;topazio 1 4 8", "nucleo_arcano 1 1 10;@livro 1 1 12;prisma_rainha 1 1 1;@armadura_boa 1 1 10;@semente 1 1 6");
        t("engrenaria", 4, 8, 0.3f, "engrenagem_latao 1 5 14;latao_lingote 2 7 12;cronita_bruto 1 2 6;circuito 1 4 10;mola 1 4 8;rubrita 3 9 8;aco_placa 1 4 8;cobre_lingote 2 8 8", "circuito_avancado 1 2 10;relogio 1 1 6;elmo_engenheiro 1 1 8;nucleo_robo 1 1 5;robo_item 1 1 2;relojoeiro 1 1 1;cronita_lingote 1 2 8");
        t("micelia", 4, 8, 0.28f, "esporita 1 4 10;cogulume_ciano 1 4 10;cogulume_magenta 1 4 10;tinta_lume 1 4 10;gosma 1 5 8;bagalume 1 5 8;osso 1 5 6", "@dna 1 1 12;@semente 1 1 10;@livro 1 1 12;mae_fungo 1 1 1;essencia 1 2 10");
        t("oniria", 4, 8, 0.28f, "onirita 1 4 10;chocolate_barra 1 4 10;brigadeiro 1 5 10;la_rosa 1 5 8;fragmento_sonho 1 2 6;estrela_caida 1 3 8;acucar 2 8 8", "sonho_lucido 1 1 1;@livro 1 1 12;@semente 1 1 8;maca_dourada 1 2 8;@disco 1 1 8");
        t("tesouro", 5, 8, 0.5f, "moeda 6 20 14;ouro_lingote 3 9 12;diamante 1 4 8;esmeralda 1 5 10;rubi 1 4 8;safira 1 4 8", "*@armadura_boa 1 1 14;*@estilo 1 1 14;@lendaria 1 1 6;@livro 1 1 12;@semente 1 1 8;totem 1 1 6;@espada_semente 1 1 10");
        t("escambo", 1, 1, 0, "obsidiana 1 1 10;perola_vazio 1 3 8;linha 3 9 10;cristal_igneo 5 12 10;po_brasalume 2 5 8;couro 2 4 10;carga_fogo 1 1 10;cascalho 8 16 10;rocha_negra 8 16 10;ferro_pepita 9 30 8;flecha_fogo 4 10 8;fel_magma 1 3 8;botas_ouro 1 1 3;ignio_bruto 1 1 3;abissalita_bruto 1 1 1", "");
    }
    /** Chaves inexistentes citadas nas tabelas (para teste). */
    public static List<String> conferir() { List<String> f = new ArrayList<String>(); for (String n : T.keySet()) for (List<Ent> l : new List[]{T.get(n).e, T.get(n).raro}) for (Ent e : l) { String k = e.k.startsWith("*") ? e.k.substring(1) : e.k; if (!k.startsWith("@") && Items.achar(k) == null) f.add(n + ":" + k); } return f; }
}
