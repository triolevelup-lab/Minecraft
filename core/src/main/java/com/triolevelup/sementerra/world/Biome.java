package com.triolevelup.sementerra.world;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/** Um bioma: cores, blocos da superfície, vegetação e clima. */
public final class Biome {
    public static final int NADA = 0, CHUVA = 1, NEVE = 2;
    public static final Biome[] ALL = new Biome[256];
    public static final List<Biome> LISTA = new ArrayList<Biome>();

    public final int id, dim; public final String key, nome;
    public float temperatura = 0.5f, umidade = 0.5f; public int chuva = CHUVA;
    public int grama = 0x7FB64C, folha = 0x66A336, agua = 0x3F76E4, ceu = -1, neblina = -1;
    private String kTopo = "grama", kMeio = "terra", kFundo = "areia";
    public Block topo, meio, fundo;
    /** Árvores: madeira e peso; quantas por chunk (fração = chance). */
    public String[] arvores = {}; public float densArvores;
    /** Plantas rasteiras: chave e peso; tentativas por chunk. */
    public String[] plantas = {}; public int densPlantas;
    public String[] flores = {}; public float densFlores;
    /** Enfeites especiais: rochedos, cactos, bambu, vitórias-régias, abóboras... tratados por Decor. */
    public String[] extras = {};
    /** Espécies que nascem aqui (preenchido por Species). */
    public final List<Object[]> animais = new ArrayList<Object[]>(), monstros = new ArrayList<Object[]>();
    /** Para dimensões-semente: desvio de cor que tinge blocos neutros. */
    public long semente;

    private Biome(int id, int dim, String key, String nome) { this.id = id; this.dim = dim; this.key = key; this.nome = nome; }

    private static int prox;
    private static Biome b(int dim, String k, String n, float t, float u) { Biome b = new Biome(prox++, dim, k, n); b.temperatura = t; b.umidade = u; b.chuva = t < 0.2f ? NEVE : u < 0.2f ? NADA : CHUVA; ALL[b.id] = b; LISTA.add(b); return b; }
    private Biome cor(int g, int f) { grama = g; folha = f; return this; }
    private Biome agua(int a) { agua = a; return this; }
    private Biome ceu(int c, int n) { ceu = c; neblina = n; return this; }
    private Biome solo(String t, String m, String f) { kTopo = t; kMeio = m; kFundo = f; return this; }
    private Biome arv(float d, String... a) { densArvores = d; arvores = a; return this; }
    private Biome pl(int d, String... a) { densPlantas = d; plantas = a; return this; }
    private Biome fl(float d, String... a) { densFlores = d; flores = a; return this; }
    private Biome ex(String... a) { extras = a; return this; }
    private Biome seco() { chuva = NADA; return this; }

    public static Biome get(String k) { for (Biome b : LISTA) if (b.key.equals(k)) return b; throw new IllegalArgumentException("bioma desconhecido: " + k); }

    public static int OCEANO, OCEANO_FUNDO, OCEANO_GELADO, RECIFE, PRAIA, PRAIA_NEVADA, COSTA_ROCHOSA, RIO, RIO_GELADO, PLANICIE, FLORESTA, BETULAS, CEREJEIRAS, IPES, LAVANDA, TAIGA, TAIGA_NEVADA, TUNDRA, PICOS, MONTANHA, ARAUCARIAS, DESERTO, SAVANA, CERRADO, CAATINGA, MESA, SELVA, BAMBUZAL, PANTANO, MANGUE, PANTANAL, COGUMELOS, VULCAO, FLORESTA_ESCURA, CAMPINA;

    static {
        String[] cm = {"capim", "8", "capim_alto", "2"};
        OCEANO = b(0, "oceano", "Oceano", 0.5f, 0.5f).solo("areia", "areia", "areia").ex("alga").id; OCEANO_FUNDO = b(0, "oceano_profundo", "Oceano Profundo", 0.5f, 0.5f).agua(0x2E5AC8).solo("cascalho", "cascalho", "cascalho").ex("alga", "alga_gigante").id;
        OCEANO_GELADO = b(0, "oceano_congelado", "Oceano Congelado", 0, 0.5f).agua(0x3938C9).solo("cascalho", "cascalho", "cascalho").ex("iceberg").id; RECIFE = b(0, "recife", "Recife de Corais", 0.8f, 0.6f).agua(0x2ED0E8).solo("areia", "areia", "areia").ex("coral", "alga").id;
        PRAIA = b(0, "praia", "Praia", 0.8f, 0.5f).agua(0x35C0E6).cor(0x8AC050, 0x6AAA3A).solo("areia", "areia", "areia").arv(0.22f, "palmeira", "1").ex("conchas").id; PRAIA_NEVADA = b(0, "praia_nevada", "Praia Nevada", 0.05f, 0.4f).cor(0x80B497, 0x60A17B).solo("areia", "areia", "cascalho").id;
        COSTA_ROCHOSA = b(0, "costa_rochosa", "Costa Rochosa", 0.4f, 0.4f).solo("pedra", "pedra", "cascalho").id; RIO = b(0, "rio", "Rio", 0.5f, 0.6f).solo("grama", "terra", "areia").ex("alga", "cana").id; RIO_GELADO = b(0, "rio_congelado", "Rio Congelado", 0.05f, 0.5f).cor(0x80B497, 0x60A17B).solo("grama", "terra", "cascalho").id;
        PLANICIE = b(0, "planicie", "Planície", 0.7f, 0.45f).cor(0x91BD59, 0x77AB2F).arv(0.12f, "carvalho", "1").pl(14, cm).fl(1.4f, "papoula", "dente_de_leao", "margarida", "miosotis").ex("abobora").id;
        FLORESTA = b(0, "floresta", "Floresta", 0.6f, 0.7f).cor(0x79C05A, 0x59AE30).arv(8, "carvalho", "7", "betula", "2").pl(7, cm).fl(1, "papoula", "lirio", "rosa", "sino_azul").ex("cogumelos").id;
        BETULAS = b(0, "betulas", "Bosque de Bétulas", 0.5f, 0.6f).cor(0x88BB67, 0x6BA941).arv(8, "betula", "1").pl(7, cm).fl(1.6f, "lirio", "tulipa_branca", "miosotis").id;
        CEREJEIRAS = b(0, "cerejeiras", "Vale das Cerejeiras", 0.5f, 0.75f).cor(0xA8D26A, 0xF2AECB).ceu(0x8FB8FF, 0xF0D8EC).agua(0x5DB7EF).arv(3.4f, "cerejeira", "1").pl(12, cm).fl(2, "petalas_rosa", "tulipa_rosa", "cravo").id;
        IPES = b(0, "ipes", "Bosque de Ipês", 0.75f, 0.6f).cor(0xA0C048, 0xC8B030).ceu(0x78B4FF, 0xF4E8C0).arv(4.2f, "ipe", "5", "jacaranda", "2").pl(12, "capim", "6", "capim_dourado", "2").fl(2, "petalas_ipe", "hibisco", "begonia").id;
        LAVANDA = b(0, "campos_lavanda", "Campos de Lavanda", 0.6f, 0.5f).cor(0x9AC070, 0x86B060).ceu(0x86A4FF, 0xDCD0F8).arv(0.3f, "carvalho", "1", "jacaranda", "1").pl(10, cm).fl(16, "lavanda", "lavanda", "lavanda", "violeta", "alho_roxo").id;
        TAIGA = b(0, "taiga", "Taiga", 0.25f, 0.7f).cor(0x86B783, 0x68A464).arv(8, "pinheiro", "1").pl(8, "samambaia", "7", "capim", "3").fl(0.5f, "miosotis", "sino_azul").ex("rochedo", "cogumelos").id;
        TAIGA_NEVADA = b(0, "taiga_nevada", "Taiga Nevada", 0.05f, 0.6f).cor(0x80B497, 0x60A17B).arv(6, "pinheiro", "1").pl(3, "samambaia", "1").ex("rochedo").id;
        TUNDRA = b(0, "tundra", "Tundra Gelada", 0, 0.3f).cor(0x80B497, 0x60A17B).arv(0.12f, "pinheiro", "1").pl(2, "capim", "1").ex("espinhos_gelo").id;
        PICOS = b(0, "picos_nevados", "Picos Nevados", 0, 0.5f).cor(0x80B497, 0x60A17B).solo("neve", "neve", "cascalho").fl(0.2f, "edelvais").id;
        MONTANHA = b(0, "montanhas", "Montanhas", 0.3f, 0.4f).cor(0x8AB689, 0x6DA36B).arv(1.2f, "pinheiro", "3", "carvalho", "1").pl(4, cm).fl(0.5f, "edelvais", "sino_azul").ex("rochedo").id;
        ARAUCARIAS = b(0, "araucarias", "Mata de Araucárias", 0.4f, 0.65f).cor(0x86B45C, 0x5E9A48).ceu(0x8CB2F0, 0xD0DCE4).arv(4.5f, "araucaria", "5", "carvalho", "1").pl(9, "capim", "5", "samambaia", "5").fl(0.8f, "hortensia", "begonia").id;
        DESERTO = b(0, "deserto", "Deserto", 1, 0).cor(0xBFB755, 0xAEA42A).ceu(0x6EB1FF, 0xF0DCB0).solo("areia", "areia", "areia").pl(1, "arbusto_morto", "1").ex("cacto", "osso").seco().id;
        SAVANA = b(0, "savana", "Savana", 0.95f, 0.25f).cor(0xBFB755, 0xAEA42A).arv(1, "acacia", "4", "baoba", "1").pl(16, "capim", "6", "capim_alto", "5").fl(0.2f, "estrelicia").seco().id;
        CERRADO = b(0, "cerrado", "Cerrado", 0.85f, 0.35f).cor(0xB4B050, 0x8AA03A).solo("grama", "terra_roxa", "areia").arv(1.8f, "ipe", "2", "jatoba", "1", "acacia", "3").pl(16, "capim_dourado", "4", "capim", "4", "capim_seco", "3").fl(0.9f, "flor_cerrado", "hibisco").id;
        CAATINGA = b(0, "caatinga", "Caatinga", 1, 0.15f).cor(0xC4B06A, 0xB0A058).ceu(0x70B4FF, 0xF4E4C4).solo("terra_grossa", "terra_grossa", "areia").arv(0.7f, "acacia", "2", "baoba", "1").pl(8, "capim_seco", "5", "arbusto_morto", "3").fl(0.4f, "bromelia").ex("mandacaru", "rochedo").seco().id;
        MESA = b(0, "mesa", "Mesa", 1, 0.05f).cor(0x90814D, 0x9E814D).ceu(0x6EB1FF, 0xF0C8A0).solo("areia_vermelha", "terracota", "areia_vermelha").pl(1, "arbusto_morto", "1").ex("cacto").seco().id;
        SELVA = b(0, "selva", "Selva", 0.95f, 0.95f).cor(0x59C93C, 0x30BB0B).agua(0x2AA08A).arv(9, "jatoba", "3", "palmeira", "1", "seringueira", "2", "carvalho", "3").pl(16, "samambaia", "4", "capim_alto", "4", "capim", "4").fl(1.4f, "orquidea", "bromelia", "hibisco", "estrelicia").ex("melancia", "cipo").id;
        BAMBUZAL = b(0, "bambuzal", "Bambuzal", 0.9f, 0.9f).cor(0x64C044, 0x44B024).arv(1.2f, "jatoba", "1", "palmeira", "1").pl(8, "samambaia", "1", "capim", "1").ex("bambu").id;
        PANTANO = b(0, "pantano", "Pântano", 0.7f, 0.9f).cor(0x6A7039, 0x6A7039).agua(0x617B64).ceu(0x78A0C0, 0xB0C0A0).solo("grama", "lama", "argila").arv(2.4f, "salgueiro", "1").pl(8, "capim", "4", "taboa", "4").fl(0.5f, "orquidea", "lirio").ex("vitoria", "cogumelos", "cana").id;
        MANGUE = b(0, "mangue", "Manguezal", 0.85f, 0.95f).cor(0x6E8A3A, 0x7FA038).agua(0x3A7A6A).ceu(0x78A8D0, 0xC0D0B0).solo("lama", "lama", "lama").arv(5, "mangue", "1").pl(3, "taboa", "1").id;
        PANTANAL = b(0, "pantanal", "Pantanal", 0.85f, 0.85f).cor(0x8AC048, 0x6EA834).agua(0x4A9AA8).ceu(0x74B4F8, 0xE0E8D0).arv(0.8f, "ipe", "1", "palmeira", "2").pl(16, "capim_alto", "4", "taboa", "3", "capim", "5").fl(1, "lirio", "orquidea").ex("vitoria", "cana").id;
        COGUMELOS = b(0, "ilha_cogumelos", "Ilha dos Cogumelos", 0.8f, 1).cor(0x55C93F, 0x2BBB0F).solo("micelio", "terra", "areia").ex("cogumelao", "cogumelos").id;
        VULCAO = b(0, "vulcanico", "Vale Vulcânico", 1, 0.1f).cor(0x8A8A50, 0x7A7A40).agua(0x905050).ceu(0x7A6A70, 0x8A6A60).solo("areia_negra", "cinza_vulcanica", "areia_negra").pl(2, "arbusto_morto", "1", "capim_seco", "1").ex("magma", "basalto").seco().id;
        FLORESTA_ESCURA = b(0, "floresta_escura", "Floresta Sombria", 0.55f, 0.8f).cor(0x507A32, 0x59AE30).arv(11, "carvalho_escuro", "4", "carvalho", "2").pl(5, "samambaia", "2", "capim", "3").fl(0.4f, "rosa", "violeta").ex("cogumelao", "cogumelos").id;
        CAMPINA = b(0, "campina", "Campina Alta", 0.45f, 0.55f).cor(0x83BB6D, 0x63A948).arv(0.15f, "carvalho", "1", "betula", "1").pl(16, cm).fl(4, "miosotis", "margarida", "alho_roxo", "girassol", "sino_azul", "tulipa_vermelha", "tulipa_laranja").id;
        prox = 40; // Abismo Ígneo
        b(1, "campos_igneos", "Campos Ígneos", 2, 0).solo("rocha_ignea", "rocha_ignea", "rocha_ignea").ceu(0x3A0E0A, 0x5A1810).pl(2, "cogumelo_vermelho", "1", "cogumelo_marrom", "1").seco(); b(1, "bosque_carmesim", "Bosque Carmesim", 2, 0).solo("nilio_carmesim", "rocha_ignea", "rocha_ignea").ceu(0x3A0608, 0x6A1010).arv(6, "carmesim", "1").pl(16, "raizes_carmesim", "6", "fungo_carmesim", "2", "flor_brasa", "1").seco(); b(1, "bosque_espectral", "Bosque Espectral", 2, 0).solo("nilio_espectral", "rocha_ignea", "rocha_ignea").ceu(0x0A2A2A, 0x144A48).arv(6, "espectral", "1").pl(16, "raizes_espectrais", "6", "fungo_espectral", "2").seco();
        b(1, "vale_almas", "Vale das Almas", 2, 0).solo("areia_almas", "areia_almas", "areia_almas").ceu(0x14282E, 0x1E3C44).ex("fossil", "fogo_almas").seco(); b(1, "delta_basalto", "Delta de Basalto", 2, 0).solo("basalto", "basalto", "rocha_negra").ceu(0x3A3034, 0x5A4448).ex("pilares_basalto", "magma").seco();
        prox = 50; // Vazio Estelar
        b(2, "ilha_dragao", "Ilha do Dragão", 0.5f, 0).solo("pedra_vazia", "pedra_vazia", "pedra_vazia").seco(); b(2, "ilhas_estelares", "Jardins Estelares", 0.5f, 0).solo("grama_estelar", "pedra_vazia", "pedra_vazia").arv(1, "talo", "1").pl(10, "capim_estelar", "5", "flor_estelar", "1").seco(); b(2, "deserto_estelar", "Deserto Estelar", 0.5f, 0).solo("pedra_vazia", "pedra_vazia", "pedra_vazia").ex("rochedo_vazio").seco(); b(2, "campos_vidro", "Campos de Purpurita", 0.5f, 0).solo("purpurita", "pedra_vazia", "pedra_vazia").arv(0.4f, "talo", "1").seco();
        prox = 60; // Crisália
        b(3, "prado_prisma", "Prado Prismático", 0.4f, 0.4f).solo("grama_cristal", "cristalito", "areia_cristal").agua(0x9A7AF0).arv(0.7f, "cristalino", "1").pl(14, "capim_cristal", "6", "flor_prisma", "1", "broto_azul", "1").seco(); b(3, "floresta_cristalina", "Floresta Cristalina", 0.4f, 0.6f).solo("grama_cristal", "cristalito", "areia_cristal").agua(0x7AB0F0).arv(6, "cristalino", "1").pl(8, "capim_cristal", "3", "broto_rosa", "1", "broto_verde", "1").seco(); b(3, "dunas_cristal", "Dunas de Cristal", 0.6f, 0).solo("areia_cristal", "areia_cristal", "areia_cristal").agua(0xF0A0D8).ex("espinhos_cristal").pl(2, "broto_dourado", "1").seco(); b(3, "vale_violeta", "Vale Violeta", 0.2f, 0.4f).solo("prismita", "cristalito", "areia_cristal").agua(0xB08AFF).ex("espinhos_cristal").pl(4, "broto_violeta", "2", "broto_rubro", "1").seco();
        prox = 70; // Engrenária
        b(4, "planicie_patina", "Planície de Pátina", 0.6f, 0.4f).solo("grama_cobre", "latonita", "limalha").agua(0x8AA870).arv(0.5f, "engrenado", "1").pl(12, "capim_cobre", "6", "flor_engrenagem", "2", "mola", "1").ex("engrenagens").seco(); b(4, "bosque_bronze", "Bosque de Bronze", 0.6f, 0.6f).solo("grama_cobre", "latonita", "limalha").arv(6, "engrenado", "1").pl(8, "capim_cobre", "4", "mola", "1").seco(); b(4, "deserto_limalha", "Deserto de Limalha", 0.9f, 0).solo("limalha", "limalha", "limalha").ex("sucata").pl(2, "mola", "1").seco(); b(4, "chapadas_vapor", "Chapadas de Vapor", 0.8f, 0.3f).solo("ferrugita", "latonita", "limalha").ex("chamines", "engrenagens").pl(3, "capim_cobre", "1").seco();
        prox = 80; // Micélia
        b(5, "bosque_ciano", "Bosque Ciano", 0.4f, 0.9f).solo("relva_micelia", "micelita", "lama").agua(0x40E0C0).arv(4, "cogu_ciano", "3", "fungico", "2").pl(16, "capim_esporo", "6", "cogulume_ciano", "2").seco(); b(5, "selva_magenta", "Selva Magenta", 0.6f, 1).solo("relva_micelia", "micelita", "lama").arv(6, "cogu_magenta", "3", "fungico", "2").pl(16, "capim_esporo", "6", "cogulume_magenta", "2").seco(); b(5, "pantano_ambar", "Pântano Âmbar", 0.7f, 1).solo("relva_micelia", "lama", "lama").arv(2.6f, "cogu_ambar", "1").pl(12, "capim_esporo", "5", "cogulume_ambar", "2").seco(); b(5, "planicie_esporos", "Planície de Esporos", 0.4f, 0.5f).solo("esporoduto", "micelita", "micelita").arv(0.6f, "cogu_verde", "1").pl(14, "capim_esporo", "4", "cogulume_verde", "2").seco();
        prox = 90; // Oníria
        b(6, "colinas_algodao", "Colinas de Algodão", 0.5f, 0.5f).solo("relva_onirica", "sonholita", "biscoito").agua(0xFFB0D8).arv(2.4f, "sonho", "1").pl(14, "capim_algodao", "6", "estrela_caida", "1").fl(1, "tulipa_rosa", "miosotis").seco(); b(6, "floresta_doce", "Floresta Doce", 0.6f, 0.6f).solo("relva_onirica", "sonholita", "biscoito").agua(0xFF9AC8).arv(3, "sonho", "2", "bengala", "2").pl(12, "pirulito", "3", "capim_algodao", "3").seco(); b(6, "mar_nuvens", "Mar de Nuvens", 0.4f, 0.4f).solo("nuvem", "nuvem", "nuvem").pl(3, "estrela_caida", "1").seco(); b(6, "deserto_biscoito", "Deserto de Biscoito", 0.9f, 0).solo("biscoito", "chocolate", "biscoito").ex("jujubas").pl(2, "pirulito", "1").seco();
    }

    /** Resolve os blocos depois do registro. */
    public static void init() { for (Biome b : LISTA) b.resolver(); }
    private void resolver() { topo = Blocks.get(kTopo); meio = Blocks.get(kMeio); fundo = Blocks.get(kFundo); }

    private static final String[] TOPOS = {"grama", "grama", "grama", "grama_estelar", "grama_cristal", "relva_micelia", "relva_onirica", "nilio_carmesim", "nilio_espectral", "areia", "areia_vermelha", "areia_cristal", "areia_negra", "musgo", "neve", "micelio", "grama_cobre", "cinza_vulcanica"};
    private static final String[] VEG = {"capim", "capim_alto", "samambaia", "capim_estelar", "capim_cristal", "capim_esporo", "capim_algodao", "raizes_carmesim", "raizes_espectrais", "capim_dourado", "capim_cobre"}, ENF = {"flor_estelar", "flor_prisma", "flor_brasa", "cogulume_ciano", "cogulume_magenta", "cogulume_ambar", "cogulume_verde", "estrela_caida", "broto_azul", "broto_rosa", "broto_verde", "broto_dourado", "broto_violeta", "pirulito", "orquidea", "hibisco", "lavanda", "girassol", "mola"};
    private static final String[] ARV = {"carvalho", "betula", "pinheiro", "jatoba", "acacia", "cerejeira", "ipe", "araucaria", "baoba", "palmeira", "jacaranda", "salgueiro", "carmesim", "espectral", "cristalino", "engrenado", "fungico", "sonho", "cogu_ciano", "cogu_magenta", "cogu_ambar", "cogu_verde", "bengala"}, EXT = {"rochedo", "espinhos_cristal", "cogumelao", "pilares_basalto", "engrenagens", "magma", "espinhos_gelo", "bambu", "cacto"};

    /** Bioma inventado para uma dimensão-semente. */
    static Biome semente(Dimension d, int i, Rng r) {
        Biome b = new Biome(200 + i, d.id, "semente_" + i, r.pick(new String[]{"Planaltos", "Campos", "Bosques", "Ermos", "Jardins", "Vales", "Charcos"}) + " " + r.pick(new String[]{"de ", "de ", "de "}) + d.nome);
        float h = r.nextFloat(); b.grama = Mth.hsv(h, r.range(0.35f, 0.85f), r.range(0.55f, 0.95f)); b.folha = Mth.hsv(h + r.range(-0.15f, 0.15f), r.range(0.4f, 0.9f), r.range(0.5f, 0.95f)); b.agua = Mth.hsv(r.nextFloat(), 0.6f, 0.9f); b.temperatura = r.nextFloat(); b.umidade = r.nextFloat(); b.chuva = r.chance(0.4f) ? CHUVA : r.chance(0.3f) ? NEVE : NADA;
        String t = r.pick(TOPOS); b.solo(t, t.startsWith("areia") || t.equals("neve") || t.equals("cinza_vulcanica") ? t : t.equals("grama") || t.equals("micelio") || t.equals("musgo") ? "terra" : d.pedra, r.pick(new String[]{"areia", "cascalho", "argila", "areia_cristal", "areia_negra"}));
        int na = 1 + r.nextInt(2); b.arvores = new String[na * 2]; for (int k = 0; k < na; k++) { b.arvores[k * 2] = r.pick(ARV); b.arvores[k * 2 + 1] = "" + (1 + r.nextInt(4)); } b.densArvores = r.chance(0.2f) ? 0 : r.range(0.2f, 7f);
        b.plantas = new String[]{r.pick(VEG), "6", r.pick(VEG), "3", r.pick(ENF), "1"}; b.densPlantas = r.range(2, 16); if (r.chance(0.6f)) b.extras = new String[]{r.pick(EXT)}; b.semente = r.nextLong();
        b.resolver(); return b;
    }
}
