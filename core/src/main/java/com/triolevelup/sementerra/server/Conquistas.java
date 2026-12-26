package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Swords;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Conquistas: metas que ensinam o jogo, em ordem aproximada de progresso. */
public final class Conquistas {
    private Conquistas() {}
    public static final class C { public final String key, nome, desc, icone; public final int grupo; C(String k, String n, String d, String i, int g) { key = k; nome = n; desc = d; icone = i; grupo = g; } }
    public static final LinkedHashMap<String, C> TODAS = new LinkedHashMap<String, C>();
    public static final String[] GRUPOS = {"Primeiros passos", "Forja e batalha", "Exploração", "Outras dimensões", "Vida e DNA", "Engenharia"};
    private static final Map<String, String> ITEM = new HashMap<String, String>(), MATA = new HashMap<String, String>(), LUGAR = new HashMap<String, String>();
    private static int g;
    private static void c(String k, String n, String d, String i) { TODAS.put(k, new C(k, n, d, i, g)); }
    private static void item(String k, String n, String d, String i, String... itens) { c(k, n, d, i); for (String q : itens) ITEM.put(q, k); }
    private static void mata(String k, String n, String d, String i, String... esp) { c(k, n, d, i); for (String q : esp) MATA.put(q, k); }
    private static void lugar(String k, String n, String d, String i, String... l) { c(k, n, d, i); for (String q : l) LUGAR.put(q, k); }
    public static C get(String k) { return TODAS.get(k); }

    static {
        g = 0;
        c("madeira", "Cheiro de Mato", "Derrube um tronco", "carvalho_tronco"); item("bancada", "Mãos à Obra", "Monte uma bancada de trabalho", "bancada", "bancada"); item("picareta", "Hora de Cavar", "Faça a primeira picareta", "picareta_madeira", "picareta_madeira"); item("fornalha", "Tá Pegando Fogo", "Monte uma fornalha", "fornalha", "fornalha"); item("pao", "Pão Nosso", "Colha trigo maduro: três viram pão", "pao", "trigo"); c("comeu", "Barriga Cheia", "Coma alguma coisa", "maca"); c("dormiu", "Boa Noite", "Deite numa cama", "cama_vermelho"); item("bau", "Colecionador", "Faça um baú", "bau", "bau"); c("mina100", "Formiguinha", "Quebre 100 blocos", "pa_pedra"); c("constroi100", "Mestre de Obras", "Coloque 100 blocos", "tijolos");
        g = 1;
        item("ferro", "Idade do Ferro", "Consiga um lingote de ferro", "ferro_lingote", "ferro_lingote"); item("bronze", "Liga Metálica", "Misture cobre e estanho: bronze", "bronze_lingote", "bronze_lingote"); item("aco", "Nervos de Aço", "Produza aço", "aco_lingote", "aco_lingote"); item("diamante", "Brilho Eterno", "Encontre um diamante", "diamante", "diamante"); item("mithril", "Prata Verdadeira", "Encontre mithril", "mithril_lingote", "mithril_lingote", "mithril_bruto"); item("adamante", "Inquebrável", "Encontre adamante", "adamante_lingote", "adamante_lingote", "adamante_bruto"); item("escudo", "Hoje Não", "Tenha um escudo", "escudo_ferro", "escudo_madeira", "escudo_ferro", "escudo_titanio", "escudo_prisma"); mata("primeira", "Caçador da Noite", "Derrote um monstro", "espada_pedra"); c("espadas10", "Arsenal", "Empunhe 10 espadas diferentes", "espada_ferro"); c("lendaria", "Escolhido", "Empunhe uma espada lendária", "espada_diamante"); c("encantou", "Palavras Antigas", "Encante um equipamento", "livro_encantado"); c("nivel30", "Sábio", "Alcance o nível 30", "mesa_encantamento"); c("totem", "De Volta da Morte", "Seja salvo da morte por um Totem do Boto", "totem");
        g = 2;
        lugar("vila", "Boa Vizinhança", "Encontre uma vila", "sino", "vila"); lugar("templo", "Aventureiro", "Entre num templo antigo", "bussola", "templo_deserto", "templo_selva", "santuario"); lugar("torre", "Torre de Marfim", "Visite a torre de um mago", "livro", "torre_mago"); lugar("naufragio", "Tesouro Afundado", "Encontre um naufrágio", "barco", "naufragio"); lugar("dirigivel", "Queda Livre", "Encontre um dirigível caído", "helice", "dirigivel"); lugar("goblin", "Lá Embaixo", "Encontre a vila dos goblins", "tocha", "vila_goblin"); lugar("ana", "Cavaram Fundo Demais", "Encontre a forja dos anões", "bigorna", "forja_ana"); lugar("laboratorio", "Não Toque em Nada", "Encontre o laboratório perdido", "dna", "laboratorio");
        mata("rei", "Rei Deposto", "Derrote o senhor da fortaleza", "coroa_caveira", "cavaleiro_rei", "rei_esqueleto", "rei_caido"); mata("boitata", "Cobra de Fogo", "Derrote o Boitatá", "po_brasa", "boitata"); mata("mapinguari", "O Guardião da Mata", "Derrote o Mapinguari", "couro", "mapinguari"); mata("cuca", "A Cuca Não Pega Mais", "Derrote a Cuca", "suporte_pocoes", "cuca"); c("troca", "Bom Negócio", "Negocie com um morador", "moeda"); c("biomas10", "Pé na Estrada", "Visite 10 biomas", "mapa"); c("biomas25", "Desbravador", "Visite 25 biomas", "mapa");
        g = 3;
        c("dim1", "Para Baixo e Além", "Entre no Abismo Ígneo", "ignio_bruto"); c("dim2", "Fim da Linha?", "Entre no Vazio Estelar", "olho_guia"); mata("dragao", "Silêncio Entre as Estrelas", "Derrote o dragão do Vazio", "estrela_vazio", "dragao_vazio", "dragao", "dragao_estelar"); c("dim3", "Mundo de Cristal", "Entre em Crisália", "prisma"); c("dim4", "Tique-Taque", "Entre em Engrenária", "engrenagem_latao"); c("dim5", "Noite dos Esporos", "Entre em Micélia", "tinta_lume"); c("dim6", "Sonho Lúcido", "Sonhe com Oníria", "cama_sonho"); c("semente", "Semente de Mundo", "Crie e visite uma dimensão nova", "semente_primordial"); c("chefes5", "Lenda Viva", "Derrote 5 chefes diferentes", "elmo_estelar");
        g = 4;
        c("domou", "Melhor Amigo", "Ganhe a confiança de uma criatura", "osso"); c("bestiario25", "Naturalista", "Registre 25 criaturas no bestiário", "bestiario"); c("bestiario100", "Darwin", "Registre 100 criaturas no bestiário", "bestiario"); c("carne", "Sabor Desconhecido", "Coma carne de criatura-semente", "carne_semente_assada"); item("dna", "Código da Vida", "Recolha uma amostra de DNA", "dna", "dna"); item("ovo_dna", "Criador", "Choque um ovo na Incubadora", "ovo_dna", "ovo_dna"); mata("alfa", "Alfa", "Derrote uma criatura-semente colossal", "espada_semente");
        g = 5;
        item("rubrita", "Faísca", "Encontre rubrita", "rubrita", "rubrita"); c("pistao", "Empurrãozinho", "Coloque um pistão", "pistao"); c("roda", "Força das Águas", "Coloque uma roda d'água", "roda_dagua"); c("energia", "Haja Luz", "Coloque um gerador elétrico", "gerador_carvao"); c("nuclear", "Átomo Domado", "Coloque um reator nuclear", "barra_uranio"); c("robo", "Eu, Robô", "Tenha um robô", "robo_item"); c("carro", "Pé na Tábua", "Dirija um veículo construído por você", "chassi"); c("voou", "Mais Leve que o Ar", "Voe num veículo construído por você", "balao_vermelho"); c("laser", "Luz Afiada", "Coloque um emissor laser", "emissor_laser"); c("mana", "Fluxo Arcano", "Coloque uma piscina de mana", "piscina_mana");
    }

    static void quebrou(ServerPlayer p, Block b) { if (b.key.endsWith("_tronco")) p.feito("madeira"); if (++p.quebrou >= 100) p.feito("mina100"); }
    static void colocou(ServerPlayer p, Block b) {
        if (++p.colocou >= 100) p.feito("constroi100"); String k = b.key; if (k.startsWith("pistao")) p.feito("pistao"); else if (k.startsWith("roda_dagua")) p.feito("roda"); else if (k.startsWith("gerador_") || k.equals("painel_solar") || k.equals("turbina_eolica") || k.equals("dinamo")) p.feito("energia"); else if (k.equals("reator_nuclear")) p.feito("nuclear"); else if (k.equals("emissor_laser")) p.feito("laser"); else if (k.equals("piscina_mana")) p.feito("mana");
    }
    static void comeu(ServerPlayer p, Item i) { p.feito("comeu"); if (i.key.startsWith("carne_semente")) p.feito("carne"); }
    static void andou(ServerPlayer p) {}
    static void entrou(ServerPlayer p, String tipo) { String k = LUGAR.get(tipo); if (k != null) p.feito(k); }
    static void matou(ServerPlayer p, Mob m) {
        if (m.indole == Species.HOSTIL) p.feito("primeira"); String k = MATA.get(m.esp.key); if (k != null) p.feito(k); if (m.dna != 0 && m.ehChefe()) p.feito("alfa");
        if (m.ehChefe()) { p.chefes.add(m.dna != 0 ? "semente" : m.esp.key); if (p.chefes.size() >= 5) p.feito("chefes5"); }
    }
    static void abriu(ServerPlayer p, Menu m) { if (m instanceof com.triolevelup.sementerra.menu.MenuTroca) p.feito("troca"); }
    static void obteve(ServerPlayer p, ItemStack s) {
        String k = ITEM.get(s.item.key); if (k != null) p.feito(k); if (s.tag != null && s.tag.data("enc") != null && s.item.durabilidade > 0) p.feito("encantou"); if (s.item.key.equals("robo_item")) p.feito("robo");
        if (s.item.ferramenta == Tool.ESPADA) { if (Swords.LENDARIAS.contains(s.item)) p.feito("lendaria"); if (p.espadas.add(s.item.key) && p.espadas.size() >= 10) p.feito("espadas10"); }
    }
    /** Mundo com regras de chefes: usado nos avisos. */
    static boolean conhecida(String k) { return TODAS.containsKey(k); }
}
