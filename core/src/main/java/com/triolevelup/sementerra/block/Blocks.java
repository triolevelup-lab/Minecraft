package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.tex.Canvas;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Painter;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.tex.Plants;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Registro de todos os blocos. As famílias (pedras, madeiras, cores) multiplicam materiais por variantes. */
public final class Blocks {
    private Blocks() {}
    public static final int MAX = 4096;
    public static final Block[] ALL = new Block[MAX];
    /** Bloco que escurece os cantos (sombra suave). */
    public static final boolean[] escuro = new boolean[MAX];
    /** Ladrilho extra pendurado nas laterais (grama sobre terra). */
    public static final int[] franja = new int[MAX];
    public static final boolean[] franjaTinta = new boolean[MAX];
    public static int total;
    private static final HashMap<String, Block> MAPA = new HashMap<String, Block>();

    // abas do modo criativo
    public static final int A_NATUREZA = 0, A_PEDRA = 1, A_MADEIRA = 2, A_COR = 3, A_DECOR = 4, A_RUBRITA = 5, A_MAQUINA = 6;
    public static final String[] ABAS = {"Natureza", "Pedras", "Madeiras", "Cores", "Decoração", "Rubrita", "Máquinas", "Ferramentas", "Espadas", "Armaduras", "Comidas", "Materiais", "Criaturas"};

    public static Block AR, PEDRA, PEDREGULHO, TERRA, GRAMA, AREIA, AREIA_V, CASCALHO, ARGILA, AGUA, LAVA, ROCHA_MAE, GELO, NEVE, NEVE_CAMADA, ARDOSIA, OBSIDIANA, TERRA_ARADA, CAMINHO, FOGO, PODZOL, LAMA, MUSGO, BASALTO, OLEO, SEIVA, CALDA;

    // ------------------------------------------------------------------ registro
    public static <T extends Block> T reg(T b) {
        if (MAPA.containsKey(b.key)) throw new IllegalStateException("bloco repetido: " + b.key);
        b.id = total++;
        ALL[b.id] = b; MAPA.put(b.key, b);
        return b;
    }

    public static Block get(String key) {
        Block b = MAPA.get(key);
        if (b == null) throw new IllegalArgumentException("bloco desconhecido: " + key);
        return b;
    }

    public static Block achar(String key) { return MAPA.get(key); }
    public static int id(String key) { return get(key).id; }

    static Block b(String key, String nome) { return reg(new Block(key, nome)); }
    static int t(String nome, Painter p) { return Tiles.def(nome, p); }

    // ------------------------------------------------------------------ materiais de pedra
    /** Um material de pedra e seu pintor base (usado também como fundo dos minérios). */
    public static final class Rocha {
        public final String key, nome; final boolean fem; public final Painter base; final float dureza; final int nivel; public final int cor;
        int topo = -1; int luz;
        Rocha(String key, String nome, boolean fem, int cor, float dureza, int nivel, Painter base) { this.key = key; this.nome = nome; this.fem = fem; this.cor = cor; this.dureza = dureza; this.nivel = nivel; this.base = base; }
    }

    public static final List<Rocha> ROCHAS = new ArrayList<Rocha>();

    private static void rocha(String key, String nome, boolean fem, int cor, float dureza, int nivel, Painter base) { ROCHAS.add(new Rocha(key, nome, fem, cor, dureza, nivel, base)); }

    private static void rochas() {
        rocha("pedra", "Pedra", true, 0x85868A, 1.5f, 1, c -> Paint.pedra(c, Pal.ramp(0x85868A, 6, 0.2f)));
        rocha("granito", "Granito", false, 0x9C6B58, 1.5f, 1, c -> Paint.salpicado(c, Pal.ramp(0x9C6B58, 5, 0.16f), new int[]{0xC99682, 0x7A4C3E, 0xD8B4A4, 0x5E3A30}, 0.42f));
        rocha("diorito", "Diorito", false, 0xC6C6CA, 1.5f, 1, c -> Paint.salpicado(c, Pal.ramp(0xC6C6CA, 5, 0.09f), new int[]{0x8C8C92, 0xEFEFF2, 0x74747A, 0xF7F7F8}, 0.46f));
        rocha("andesito", "Andesito", false, 0x86897F, 1.5f, 1, c -> Paint.salpicado(c, Pal.ramp(0x878A86, 5, 0.13f), new int[]{0xA4A8A2, 0x6A6D69}, 0.24f));
        rocha("ardosia", "Ardósia", true, 0x4E5059, 3f, 1, c -> Paint.camadas(c, Pal.ramp(0x4E5059, 6, 0.3f), 0.55f));
        rocha("basalto", "Basalto", false, 0x4B4B52, 1.8f, 1, c -> Paint.colunas(c, Pal.ramp(0x4F4F57, 6, 0.32f)));
        rocha("calcario", "Calcário", false, 0xCBBE9A, 1.2f, 1, c -> { Paint.camadas(c, Pal.ramp(0xCBBE9A, 5, 0.12f), 0.35f); for (int i = 0; i < 3; i++) { int x = c.r.nextInt(14), y = c.r.nextInt(14); c.set(x, y, 0xFFA89A74); c.set(x + 1, y, 0xFFE6DCC0); c.set(x, y + 1, 0xFFE6DCC0); c.set(x + 1, y + 1, 0xFFA89A74); } });
        rocha("marmore", "Mármore", false, 0xE6E5EA, 1.8f, 1, c -> Paint.marmore(c, Pal.ramp(0xE8E7EC, 5, 0.07f), 0x9A9AA8));
        rocha("arenito", "Arenito", false, 0xDCCB94, 0.9f, 1, c -> Paint.camadas(c, Pal.ramp(0xDCCB94, 6, 0.14f), 0.62f));
        rocha("arenito_vermelho", "Arenito Vermelho", false, 0xB9632C, 0.9f, 1, c -> Paint.camadas(c, Pal.ramp(0xB9632C, 6, 0.17f), 0.62f));
        rocha("tufo", "Tufo", false, 0x6C6F63, 1.3f, 1, c -> Paint.salpicado(c, Pal.ramp(0x6C6F63, 6, 0.24f), new int[]{0x8E9184, 0x4F5249}, 0.16f));
        rocha("calcita", "Calcita", true, 0xDFE0DA, 0.9f, 1, c -> Paint.pedra(c, Pal.ramp(0xE0E1DC, 5, 0.07f)));
        rocha("gnaisse", "Gnaisse", false, 0x8E8088, 1.8f, 1, c -> Paint.faixas(c, Pal.ramp(0x93858D, 6, 0.27f)));
        rocha("xisto", "Xisto Verde", false, 0x5E7C64, 1.4f, 1, c -> Paint.camadas(c, Pal.ramp(0x5E7C64, 6, 0.26f), 0.45f));
        rocha("quartzito", "Quartzito", false, 0xDBC4C2, 2f, 1, c -> Paint.cristal(c, Pal.ramp(0xDBC4C2, 6, 0.1f), 255));
        rocha("travertino", "Travertino", false, 0xDAC8A8, 1.3f, 1, c -> { Paint.camadas(c, Pal.ramp(0xDAC8A8, 5, 0.1f), 0.5f); for (int i = 0; i < 10; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); c.wrap(x, y, 0xFF9A8464); c.wrap(x + 1, y, 0xFFAC9676); } });
        rocha("rocha_ignea", "Rocha Ígnea", true, 0x7A2E2C, 0.6f, 1, c -> Paint.poroso(c, Pal.ramp(0x7A2E2C, 6, 0.32f), 0x3C1214, 0.8f));
        rocha("rocha_negra", "Rocha Negra", true, 0x2E2932, 1.6f, 1, c -> Paint.pedra(c, Pal.ramp(0x332E38, 6, 0.36f)));
        rocha("quartzo", "Quartzo Ígneo", false, 0xECE5DD, 0.9f, 1, c -> Paint.marmore(c, Pal.ramp(0xEDE6DF, 5, 0.05f), 0xD2C4BA));
        rocha("pedra_vazia", "Pedra Vazia", true, 0xCFD6B4, 3f, 1, c -> Paint.poroso(c, Pal.ramp(0xCFD6B4, 5, 0.12f), 0x9CA886, 0.6f));
        rocha("purpurita", "Purpurita", true, 0xA878AC, 1.6f, 1, c -> Paint.ceramica(c, 0xA878AC, 3));
        rocha("cristalito", "Cristalito", false, 0x7FC4DE, 1.6f, 1, c -> Paint.cristal(c, Pal.ramp(0x7FC4DE, 7, 0.26f), 255));
        rocha("prismita", "Prismita", true, 0xC4A6F4, 1.6f, 1, c -> { Paint.cristal(c, Pal.ramp(0xC4A6F4, 7, 0.2f), 255); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.mix(x, y, Mth.hsv((x + y) / 32f, 0.55f, 1f), 0.28f); });
        rocha("ferrugita", "Ferrugita", true, 0x9A5E3C, 1.8f, 1, c -> Paint.chapas(c, Pal.ramp(0x8A6A58, 6, 0.24f), 0xB4582A));
        rocha("latonita", "Latonita", true, 0xC49A48, 1.8f, 1, c -> Paint.salpicado(c, Pal.ramp(0xB8924C, 6, 0.22f), new int[]{0xF0CC72, 0x8A6A30, 0xE0B85A}, 0.22f));
        rocha("micelita", "Micelita", true, 0x5A4A70, 1.3f, 1, c -> { Paint.poroso(c, Pal.ramp(0x5A4A70, 6, 0.28f), 0x33284A, 0.7f); for (int i = 0; i < 6; i++) c.set(c.r.nextInt(16), c.r.nextInt(16), 0xFF7FF0C8); });
        rocha("sonholita", "Sonholita", true, 0xF2BEDC, 1.1f, 1, c -> Paint.redemoinho(c, Pal.ramp(0xF2BEDC, 5, 0.08f), Pal.ramp(0xBFE4F4, 4, 0.06f)));
        rocha("obsidiana", "Obsidiana", true, 0x1A1424, 40f, 4, c -> Paint.obsidiana(c, Pal.ramp(0x1C1626, 6, 0.5f), 0x6A4A9C));
        rocha("lunarito", "Lunarito", false, 0x9EA8C0, 1.8f, 1, c -> Paint.poroso(c, Pal.ramp(0x9EA8C0, 5, 0.12f), 0x6C7690, 0.9f));
        rocha("jade", "Jade", false, 0x4FAE7C, 1.8f, 2, c -> Paint.marmore(c, Pal.ramp(0x4FAE7C, 6, 0.18f), 0xA8E4C0));
        int m = 0;
        for (Rocha r : ROCHAS) familiaPedra(r, m++);
    }

    private static void familiaPedra(final Rocha r, final int motivo) {
        final Painter p = r.base; String k = r.key, n = r.nome, de = " de " + n, o = r.fem ? "a" : "o"; float d = r.dureza, rs = d * 4;
        int tb = t(k, p), tp = t(k + "_polida", c -> { p.paint(c); Paint.polido(c); }), tt = t(k + "_tijolos", c -> { p.paint(c); Paint.tijolos(c); }),
                tr = t(k + "_tijolos_rachados", c -> { p.paint(c); Paint.tijolos(c); Paint.rachar(c); }), tm = t(k + "_tijolos_musgosos", c -> { p.paint(c); Paint.tijolos(c); Paint.musgo(c, 0.42f); }),
                tc = t(k + "_cinzelada", c -> { p.paint(c); Paint.cinzelado(c, motivo); }), tl = t(k + "_ladrilhos", c -> { p.paint(c); Paint.ladrilhos(c); }),
                pl = t(k + "_pilar", c -> { p.paint(c); Paint.pilarLado(c); }), pt = t(k + "_pilar_topo", c -> { p.paint(c); Paint.pilarTopo(c); });
        Block raw = pd(b(k, n), r).tex(tb);
        if (k.startsWith("arenito")) raw.tex(tp, tp, tb);
        if (k.equals("basalto")) raw.tex(pt, pt, tb).orient(Block.O_EIXO);
        pd(b(k + "_polida", n + " Polid" + o), r).tex(tp);
        pd(b(k + "_tijolos", "Tijolos" + de), r).tex(tt);
        pd(b(k + "_tijolos_rachados", "Tijolos Rachados" + de), r).tex(tr);
        pd(b(k + "_tijolos_musgosos", "Tijolos Musgosos" + de), r).tex(tm);
        pd(b(k + "_cinzelada", n + " Cinzelad" + o), r).tex(tp, tp, tc);
        pd(b(k + "_ladrilhos", "Ladrilhos" + de), r).tex(tl);
        pd(b(k + "_pilar", "Pilar" + de), r).tex(pt, pt, pl).orient(Block.O_EIXO);
        pd(reg(new Build.Escada(k + "_escada", "Escada" + de)), r).tex(tb);
        pd(reg(new Build.Laje(k + "_laje", "Laje" + de)), r).tex(tb);
        pd(b(k + "_muro", "Muro" + de), r).tex(tb).forma(Shapes.MURO).opac(0);
        pd(reg(new Build.Escada(k + "_tijolos_escada", "Escada de Tijolos" + de)), r).tex(tt);
        pd(reg(new Build.Laje(k + "_tijolos_laje", "Laje de Tijolos" + de)), r).tex(tt);
        pd(b(k + "_tijolos_muro", "Muro de Tijolos" + de), r).tex(tt).forma(Shapes.MURO).opac(0);
    }

    private static Block pd(Block b, Rocha r) { return b.d(r.dureza, r.dureza * 4).f(Tool.PICARETA, r.nivel).som(r.key.startsWith("crista") || r.key.startsWith("prism") ? Mat.CRISTAL : Mat.PEDRA).aba(A_PEDRA).fam(r.key); }

    // ------------------------------------------------------------------ madeiras
    public static final class Madeira {
        public final String key, nome; public final int cor, casca, folha; final int estilo; final boolean tinge; final int[] enfeite; final int forma;
        Madeira(String k, String n, int cor, int casca, int estilo, int folha, boolean tinge, int[] enfeite, int forma) { key = k; nome = n; this.cor = cor; this.casca = casca; this.estilo = estilo; this.folha = folha; this.tinge = tinge; this.enfeite = enfeite; this.forma = forma; }
    }

    public static final List<Madeira> MADEIRAS = new ArrayList<Madeira>();
    private static void mad(String k, String n, int cor, int casca, int estilo, int folha, boolean tinge, int[] enf, int forma) { MADEIRAS.add(new Madeira(k, n, cor, casca, estilo, folha, tinge, enf, forma)); }

    private static void madeiras() {
        mad("carvalho", "Carvalho", 0xB18E58, 0x6B5536, 0, 0, true, null, 0);
        mad("betula", "Bétula", 0xD9CA92, 0xE6E4DC, 1, 0x86A65A, false, null, 0);
        mad("pinheiro", "Pinheiro", 0x80603A, 0x4A3420, 0, 0x4A7550, false, null, 1);
        mad("jatoba", "Jatobá", 0xAA6A44, 0x6E5A3C, 0, 0, true, null, 0);
        mad("acacia", "Acácia", 0xB9622F, 0x7A746C, 0, 0, true, null, 2);
        mad("carvalho_escuro", "Carvalho-Escuro", 0x4E321A, 0x3E2F1E, 0, 0, true, null, 0);
        mad("mangue", "Mangue", 0x7E3D35, 0x5E4C38, 3, 0x6F9A3A, false, null, 0);
        mad("cerejeira", "Cerejeira", 0xE8B9B0, 0x47303A, 0, 0xF2AECB, false, new int[]{0xFFE2EE}, 0);
        mad("ipe", "Ipê", 0x93642F, 0x67564A, 0, 0xF6C928, false, new int[]{0xFFF08A}, 0);
        mad("araucaria", "Araucária", 0xC79E68, 0x674A3C, 4, 0x3A7040, false, null, 2);
        mad("baoba", "Baobá", 0xC5A67E, 0x9E8874, 3, 0x86A84A, false, null, 2);
        mad("palmeira", "Palmeira", 0xCCA86E, 0xA5895F, 2, 0x5FA43C, false, null, 2);
        mad("jacaranda", "Jacarandá", 0x64353F, 0x55443C, 0, 0x9068D6, false, new int[]{0xC8A8FA}, 0);
        mad("seringueira", "Seringueira", 0xBB9E7C, 0x8F8576, 3, 0x5E9440, false, null, 0);
        mad("salgueiro", "Salgueiro", 0x928D60, 0x534E3A, 0, 0x84A044, false, null, 0);
        mad("carmesim", "Carmesim", 0x82324A, 0x5E1C2E, 0, 0x9A1420, false, new int[]{0xFF8A3A}, 1);
        mad("espectral", "Espectral", 0x31827B, 0x3D2D48, 0, 0x17A28E, false, new int[]{0x9AFFE8}, 1);
        mad("cristalino", "Cristalino", 0xA4E0F0, 0x74BAD8, 6, 0xBEEFFF, false, new int[]{0xFFFFFF}, 0);
        mad("engrenado", "Bronze Vivo", 0xB8843E, 0x7E5E2E, 5, 0x62B098, false, new int[]{0xE8B860}, 0);
        mad("fungico", "Fúngico", 0xCCBCA4, 0xDCD0BC, 7, 0x7E54D4, false, new int[]{0xC8FFE8}, 2);
        mad("sonho", "Algodão-Doce", 0xF7D6E8, 0xDAACEA, 8, 0xB6EEE0, false, new int[]{0xFFC8EC}, 0);
        int i = 0;
        for (Madeira m : MADEIRAS) familiaMadeira(m, i++);
    }

    private static void familiaMadeira(final Madeira m, final int est) {
        final String k = m.key, de = " de " + m.nome; final int[] cp = Pal.ramp(m.casca, 6, m.estilo == 1 ? 0.06f : 0.3f), mp = Pal.ramp(m.cor, 6, 0.2f);
        final int metal = m.estilo == 5 ? 0xE8C060 : est % 3 == 0 ? 0xC8CCD2 : est % 3 == 1 ? 0x3E3E44 : 0xD8A83E;
        final int[] fp = m.tinge ? new int[]{0x6E6E6E, 0x8A8A8A, 0xA2A2A2, 0xBABABA, 0xD4D4D4} : Pal.ramp(m.folha, 5, 0.3f);
        boolean cristal = m.estilo == 6; int som = cristal ? Mat.CRISTAL : m.estilo == 5 ? Mat.METAL : m.estilo == 7 ? Mat.FUNGO : Mat.MADEIRA;
        int lado = t(k + "_tronco", c -> Paint.casca(c, cp, m.estilo)), topo = t(k + "_tronco_topo", c -> Paint.aneis(c, cp, mp)), desc = t(k + "_descascado", c -> Paint.descascado(c, mp)),
                dtopo = t(k + "_descascado_topo", c -> Paint.aneis(c, mp, mp)), tab = t(k + "_tabuas", c -> { if (m.estilo == 6) { Paint.cristal(c, mp, 255); Paint.ladrilhos(c); } else if (m.estilo == 5) Paint.chapas(c, mp, 0x7FAF9A); else Paint.tabuas(c, mp); }),
                fol = t(k + "_folhas", c -> Paint.folhas(c, fp, m.estilo == 1 ? 0.28f : 0.24f, m.enfeite, m.enfeite == null ? 0 : 5)), mud = t(k + "_muda", c -> Paint.muda(c, m.tinge ? Pal.ramp(0x5E9A3C, 5, 0.3f) : fp, cp, m.forma)),
                pb = t(k + "_porta_baixo", c -> Paint.porta(c, mp, false, est, metal)), pc = t(k + "_porta_cima", c -> Paint.porta(c, mp, true, est, metal)), al = t(k + "_alcapao", c -> Paint.alcapao(c, mp, est, metal)), ets = t(k + "_estante", c -> Paint.estante(c, mp));
        md(b(k + "_tronco", "Tronco" + de), som).tex(topo, topo, lado).orient(Block.O_EIXO).comb(300).d(2f, 2f);
        md(b(k + "_descascado", "Tronco Descascado" + de), som).tex(dtopo, dtopo, desc).orient(Block.O_EIXO).comb(300).d(2f, 2f);
        md(b(k + "_tabuas", "Tábuas" + de), som).tex(tab).comb(300);
        Block fo = reg(new Nature.Folhas(k + "_folhas", "Folhas" + de, k)).tex(fol).vazado(Block.RECORTE).opac(1).d(0.2f).f(Tool.ENXADA, 0).som(cristal ? Mat.CRISTAL : Mat.FOLHA).vento(cristal || m.estilo == 5 ? 0 : Block.V_FOLHA).aba(A_NATUREZA).fogo().fam("folhas");
        if (m.tinge) fo.tinta(Block.T_FOLHA);
        if (cristal || m.estilo == 7) fo.luz(cristal ? 3 : 5, cristal ? 6 : 3, 8);
        reg(new Nature.Muda(k + "_muda", "Muda" + de, k)).tex(mud).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0f).som(Mat.GRAMA).vento(Block.V_PLANTA).aba(A_NATUREZA).comb(100);
        md(reg(new Build.Escada(k + "_escada", "Escada" + de)), som).tex(tab).comb(300);
        md(reg(new Build.Laje(k + "_laje", "Laje" + de)), som).tex(tab).comb(150);
        md(b(k + "_cerca", "Cerca" + de), som).tex(tab).forma(Shapes.CERCA).opac(0).comb(300);
        md(reg(new Build.Portao(k + "_portao", "Portão" + de)), som).tex(tab).forma(Shapes.PORTAO).opac(0).comb(300);
        Block po = md(reg(new Build.Porta(k + "_porta", "Porta" + de, false)), som).forma(Shapes.PORTA).vazado(Block.RECORTE).comb(200); po.tex(tab); po.tex[2] = pb; po.tex[3] = pc;
        md(reg(new Build.Alcapao(k + "_alcapao", "Alçapão" + de, false)), som).tex(al).forma(Shapes.ALCAPAO).vazado(Block.RECORTE).comb(300);
        md(b(k + "_estante", "Estante" + de), som).tex(tab, tab, ets).comb(300).fam("estante").solta("livro", 3, 3);
        md(reg(new com.triolevelup.sementerra.auto.Rubrita.Placa(k + "_placa", "Placa de Pressão" + de, 0)), som).tex(tab).aba(A_RUBRITA).d(0.5f).comb(300);
        md(reg(new com.triolevelup.sementerra.auto.Rubrita.Botao(k + "_botao", "Botão" + de, 30)), som).tex(tab).aba(A_RUBRITA).d(0.5f).comb(100);
        Exposicao.placa(m, de, som);
    }

    private static Block md(Block b, int som) { b.d(2f, 3f).f(Tool.MACHADO, 0).som(som).aba(A_MADEIRA).fogo(); if (b.familia.isEmpty()) b.fam(b.key.substring(b.key.lastIndexOf('_') + 1)); return b; }

    // ------------------------------------------------------------------ cores
    public static final String[] COR = {"branco", "laranja", "magenta", "azul_claro", "amarelo", "lima", "rosa", "cinza", "cinza_claro", "ciano", "roxo", "azul", "marrom", "verde", "vermelho", "preto"};
    public static final String[] COR_NOME = {"Branco", "Laranja", "Magenta", "Azul-Claro", "Amarelo", "Lima", "Rosa", "Cinza", "Cinza-Claro", "Ciano", "Roxo", "Azul", "Marrom", "Verde", "Vermelho", "Preto"};
    public static final String[] COR_F = {"Branca", "Laranja", "Magenta", "Azul-Clara", "Amarela", "Lima", "Rosa", "Cinza", "Cinza-Clara", "Ciano", "Roxa", "Azul", "Marrom", "Verde", "Vermelha", "Preta"};
    public static final int[] COR_RGB = {0xEDF0F2, 0xF08A22, 0xC650BC, 0x4FB6E0, 0xF8CC30, 0x7CC424, 0xF294B4, 0x44494D, 0x9A9C96, 0x1A9296, 0x8034B4, 0x3A44A8, 0x7A4C2C, 0x587A20, 0xB23028, 0x1E1D22};

    private static void cores() {
        for (int i = 0; i < 16; i++) {
            final int k = i, rgb = COR_RGB[i]; String c = COR[i], n = COR_NOME[i], f = COR_F[i];
            int la = t("la_" + c, q -> Paint.la(q, Pal.ramp(rgb, 5, 0.16f))), co = t("concreto_" + c, q -> Paint.concreto(q, rgb)), te = t("terracota_" + c, q -> Paint.terracota(q, Mth.mix(rgb, 0x985A3C, 0.52f))),
                    ce = t("ceramica_" + c, q -> Paint.ceramica(q, rgb, k)), vi = t("vidro_" + c, q -> Paint.vidro(q, rgb, 110)), ti = t("tijolo_" + c, q -> { Paint.terracota(q, Mth.mix(rgb, 0x9A5040, 0.22f)); Paint.tijolos(q); }),
                    lo = t("lampada_" + c, q -> Paint.lampada(q, rgb, true)), ve = t("vela_" + c, q -> { q.fill(Canvas.a(rgb)); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) q.shade(x, y, 1.08f - (x & 7) * 0.03f - (y > 12 ? 0.08f : 0)); }), po = t("po_" + c, q -> Paint.areia(q, Pal.ramp(rgb, 5, 0.12f)));
            b("la_" + c, "Lã " + f).tex(la).d(0.8f).f(Tool.TESOURA, 0).som(Mat.LA).aba(A_COR).fogo().fam("la").comb(100);
            b("tapete_" + c, "Tapete " + n).tex(la).forma(new Shapes.Altura(1)).opac(0).d(0.1f).som(Mat.LA).aba(A_COR).fogo().fam("tapete").comb(60);
            b("concreto_" + c, "Concreto " + n).tex(co).d(1.8f).f(Tool.PICARETA, 1).aba(A_COR).fam("concreto");
            reg(new Nature.PoConcreto("po_" + c, "Concreto em Pó " + n, "concreto_" + c)).tex(po).d(0.5f).f(Tool.PA, 0).som(Mat.AREIA).aba(A_COR).fam("po");
            b("terracota_" + c, "Terracota " + f).tex(te).d(1.25f, 4.2f).f(Tool.PICARETA, 1).aba(A_COR).fam("terracota");
            b("ceramica_" + c, "Cerâmica Esmaltada " + f).tex(ce).orient(Block.O_FRENTE4).d(1.4f).f(Tool.PICARETA, 1).aba(A_COR).fam("ceramica");
            b("tijolo_" + c, "Tijolos " + (n.endsWith("o") ? n + "s" : n.equals("Azul") ? "Azuis" : n.equals("Marrom") ? "Marrons" : n)).tex(ti).d(2f, 6f).f(Tool.PICARETA, 1).aba(A_COR).fam("tijolo");
            b("vidro_" + c, "Vidro " + n).tex(vi).vazado(Block.TRANSLUCIDO).d(0.3f).som(Mat.VIDRO).aba(A_COR).solta("").fam("vidro");
            b("painel_" + c, "Vidraça " + f).tex(vi).forma(Shapes.PAINEL).vazado(Block.TRANSLUCIDO).d(0.3f).som(Mat.VIDRO).aba(A_COR).solta("").fam("painel");
            int R = Math.max(2, Math.round((rgb >> 16 & 255) / 17f)), G = Math.max(2, Math.round((rgb >> 8 & 255) / 17f)), B = Math.max(2, Math.round((rgb & 255) / 17f)); int mx = Math.max(R, Math.max(G, B));
            b("lampada_" + c, "Lâmpada " + f).tex(lo).luz(R * 15 / mx, G * 15 / mx, B * 15 / mx).d(0.4f).som(Mat.VIDRO).aba(A_COR).fam("lampada");
            Block v = reg(new Build.Vela("vela_" + c, "Vela " + f)).forma(Shapes.VELA).vazado(Block.RECORTE).semColisao().d(0.1f).som(Mat.LA).aba(A_COR).luz(8, 6, 3).fam("vela"); v.tex(ve); v.tex[1] = t("chama_vela", q -> { q.set(1, 0, 0xFFFFF2B0); q.set(1, 1, 0xFFFFD860); q.set(0, 1, 0xFFFFA030); q.set(1, 2, 0xFFFF9A30); q.set(0, 2, 0xFFFF7A20); q.set(1, 3, 0xFF4A4A5A); });
        }
    }

    // ------------------------------------------------------------------ minérios
    /** Um minério ou metal: usado para blocos, itens, ferramentas e geração. */
    public static final class Minerio {
        public final String key, nome; public final int cor; public final boolean metal; public final int nivel, yMin, yMax, veios, tam; public final String host; public final int estilo;
        Minerio(String k, String n, int cor, boolean metal, int nivel, int yMin, int yMax, int veios, int tam, String host, int estilo) { key = k; nome = n; this.cor = cor; this.metal = metal; this.nivel = nivel; this.yMin = yMin; this.yMax = yMax; this.veios = veios; this.tam = tam; this.host = host; this.estilo = estilo; }
        /** Item solto pelo minério. */
        public String solto() { return metal ? key + "_bruto" : key.equals("rubrita") ? "rubrita" : key; }
        public String lingote() { return metal ? key + "_lingote" : key; }
    }

    public static final List<Minerio> MINERIOS = new ArrayList<Minerio>();
    private static void min(String k, String n, int cor, boolean metal, int nivel, int a, int z, int veios, int tam, String host, int estilo) { MINERIOS.add(new Minerio(k, n, cor, metal, nivel, a, z, veios, tam, host, estilo)); }

    private static void minerios() {
        min("carvao", "Carvão", 0x35343A, false, 1, 20, 180, 12, 14, "pedra", 1);
        min("cobre", "Cobre", 0xDE7E52, true, 2, 24, 110, 9, 9, "pedra", 1);
        min("estanho", "Estanho", 0xC6D2D8, true, 2, 30, 100, 7, 7, "pedra", 1);
        min("ferro", "Ferro", 0xDCB494, true, 2, 6, 100, 11, 8, "pedra", 1);
        min("zinco", "Zinco", 0xB4C6AE, true, 2, 10, 70, 6, 8, "pedra", 1);
        min("prata", "Prata", 0xDDE8F2, true, 3, 6, 48, 4, 7, "pedra", 2);
        min("ouro", "Ouro", 0xFBD24A, true, 3, 4, 40, 3, 8, "pedra", 2);
        min("rubrita", "Rubrita", 0xE8202C, false, 3, 2, 22, 6, 7, "pedra", 3);
        min("lazulita", "Lazulita", 0x2C5AD2, false, 2, 4, 38, 2, 7, "pedra", 1);
        min("enxofre", "Enxofre", 0xEBDC44, false, 2, 4, 44, 4, 8, "pedra", 3);
        min("salitre", "Salitre", 0xEFEDE2, false, 1, 30, 90, 4, 8, "pedra", 3);
        min("diamante", "Diamante", 0x5CE6E2, false, 3, 2, 20, 2, 6, "pedra", 0);
        min("esmeralda", "Esmeralda", 0x2ED46E, false, 3, 60, 200, 3, 3, "pedra", 0);
        min("rubi", "Rubi", 0xE22E50, false, 3, 2, 30, 2, 4, "pedra", 0);
        min("safira", "Safira", 0x2F62EA, false, 3, 2, 30, 2, 4, "pedra", 0);
        min("ametista", "Ametista", 0xA45CE2, false, 2, 4, 50, 1, 5, "pedra", 0);
        min("topazio", "Topázio", 0xF6A426, false, 3, 2, 34, 2, 4, "pedra", 0);
        min("platina", "Platina", 0xA6D8DE, true, 4, 2, 18, 2, 5, "pedra", 2);
        min("titanio", "Titânio", 0x8E98AE, true, 4, 2, 24, 3, 5, "pedra", 1);
        min("cobalto", "Cobalto", 0x2B58CE, true, 4, 2, 26, 3, 5, "pedra", 1);
        min("uranio", "Urânio", 0x74E44E, true, 4, 2, 16, 2, 5, "pedra", 1);
        min("mithril", "Mithril", 0x86E2FC, true, 5, 2, 12, 1, 5, "pedra", 2);
        min("adamante", "Adamante", 0xC63E6A, true, 5, 1, 9, 1, 4, "pedra", 2);
        min("cristal_igneo", "Quartzo Ígneo", 0xF0E8E0, false, 1, 8, 118, 14, 10, "rocha_ignea", 0);
        min("ignio", "Ígnio", 0xFF8026, true, 4, 8, 118, 6, 6, "rocha_ignea", 3);
        min("abissalita", "Abissalita", 0x6A4E5E, true, 5, 6, 30, 2, 3, "rocha_ignea", 2);
        min("vazium", "Vázium", 0xB26EFF, true, 5, 4, 120, 4, 5, "pedra_vazia", 0);
        min("prisma", "Prisma", 0xF4C8FF, false, 4, 4, 140, 8, 5, "cristalito", 0);
        min("luminita", "Luminita", 0xFFF2A6, false, 2, 4, 140, 9, 7, "cristalito", 3);
        min("cronita", "Cronita", 0x5ED2C2, true, 5, 4, 120, 5, 5, "latonita", 2);
        min("esporita", "Esporita", 0x7EFFB2, false, 4, 4, 120, 6, 6, "micelita", 3);
        min("onirita", "Onirita", 0xFF9EE2, false, 4, 4, 140, 6, 6, "sonholita", 0);
        for (final Minerio m : MINERIOS) {
            final int[] g = Pal.ramp(m.cor, 5, m.key.equals("carvao") ? 0.45f : 0.38f);
            Rocha h = rochaDe(m.host); minerioEm(m, h, g, "minerio_" + m.key, "Minério de " + m.nome);
            if (m.host.equals("pedra")) minerioEm(m, rochaDe("ardosia"), g, "minerio_fundo_" + m.key, "Minério Profundo de " + m.nome);
        }
        // blocos de armazenamento (um por material), mais ligas
        for (final Minerio m : MINERIOS) if (!m.key.equals("abissalita") || true) blocoDe(m.key, m.nome, m.cor, m.metal);
        blocoDe("bronze", "Bronze", 0xD2914A, true); blocoDe("aco", "Aço", 0x8C939E, true); blocoDe("latao", "Latão", 0xE2B450, true); blocoDe("eletro", "Electro", 0xF2E48A, true);
        blocoDe("aurelia", "Liga Áurea", 0xFFB84A, true); blocoDe("estelar", "Liga Estelar", 0xB8C8FF, true);
    }

    public static Rocha rochaDe(String k) { for (Rocha r : ROCHAS) if (r.key.equals(k)) return r; throw new IllegalArgumentException(k); }
    public static Minerio minerio(String k) { for (Minerio m : MINERIOS) if (m.key.equals(k)) return m; return null; }

    private static void minerioEm(final Minerio m, final Rocha h, final int[] g, String key, String nome) {
        int ti = t(key, c -> { h.base.paint(c); Paint.minerio(c, g, m.estilo); });
        Block b = reg(new Nature.Minerio(key, nome, m)).tex(ti).d(h.dureza + 1.5f, 6).f(Tool.PICARETA, m.nivel).aba(A_PEDRA).fam("minerio").solta(m.solto());
        if (!m.metal) b.xp(m.nivel - 1, m.nivel * 2);
        if (m.key.equals("rubrita") || m.key.equals("lazulita")) b.solta(m.key, 4, 6); else if (m.key.equals("luminita") || m.key.equals("enxofre") || m.key.equals("salitre")) b.solta(m.key, 2, 4);
        if (m.key.equals("luminita")) b.luz(12, 11, 7); else if (m.key.equals("uranio")) b.luz(2, 6, 1); else if (m.key.equals("rubrita")) b.luz(5, 0, 0); else if (m.key.equals("esporita")) b.luz(2, 8, 5); else if (m.key.equals("ignio")) b.luz(7, 3, 0); else if (m.key.equals("prisma")) b.luz(5, 3, 6);
    }

    private static void blocoDe(final String k, String nome, final int cor, final boolean metal) {
        if (k.equals("carvao")) { b("bloco_" + k, "Bloco de " + nome).tex(t("bloco_" + k, c -> Paint.pedra(c, Pal.ramp(0x24232A, 5, 0.4f)))).d(5, 6).f(Tool.PICARETA, 1).aba(A_PEDRA).fam("bloco").comb(16000).fogo(); return; }
        Block b = k.equals("rubrita") ? reg(new com.triolevelup.sementerra.auto.Rubrita.Fonte("bloco_" + k, "Bloco de " + nome)) : b("bloco_" + k, "Bloco de " + nome);
        b.tex(t("bloco_" + k, c -> { int[] p = Pal.ramp(cor, 5, 0.3f); if (metal) Paint.blocoMetal(c, p); else Paint.blocoGema(c, p); })).d(5, 6).f(Tool.PICARETA, 2).som(metal ? Mat.METAL : Mat.CRISTAL).aba(A_PEDRA).fam("bloco");
        if (k.equals("luminita")) b.luz(15, 14, 9); if (k.equals("uranio")) b.luz(3, 9, 2); if (k.equals("prisma")) b.luz(8, 5, 9);
    }

    // ------------------------------------------------------------------ natureza
    private static final int[] PTERRA = Pal.ramp(0x866043, 5, 0.2f);
    private static int tTerra;

    private static Block solo(String k, String n, Painter p, float d) { return b(k, n).tex(t(k, p)).d(d).f(Tool.PA, 0).som(Mat.TERRA).aba(A_NATUREZA).fam("solo"); }

    private static Block turfa(String k, String n, final int[] cor, int base, boolean tinge, int fundoTerra) {
        final int[] p = cor;
        int topo = t(k + "_topo", c -> { if (tinge) Paint.gramaTopo(c); else { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, Canvas.a(Pal.at(p, Mth.clamp((c.vn(x, y, 1, 2, 1) * 0.45f + c.vn(x, y, 2, 2) * 0.35f + c.vn(x, y, 4, 3) * 0.2f - 0.5f) * 1.8f + 0.5f, 0, 0.999f)))); } });
        int fr = t(k + "_franja", c -> Paint.gramaFranja(c, tinge ? new int[]{0x8E8E8E, 0xA6A6A6, 0xB8B8B8, 0xCACACA, 0xDEDEDE} : p));
        Block b = reg(new Nature.Grama(k, n, base)).tex(topo, fundoTerra, fundoTerra).d(0.6f).f(Tool.PA, 0).som(Mat.GRAMA).aba(A_NATUREZA).fam("turfa");
        franja[b.id] = fr; franjaTinta[b.id] = tinge;
        return b;
    }

    static Block planta(String k, String n, Painter p) { return reg(new Nature.Planta(k, n)).tex(t(k, p)).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0f).som(Mat.GRAMA).vento(Block.V_PLANTA).aba(A_NATUREZA).fogo().fam("planta"); }
    static Block flor(String k, String n, int cor, int miolo, int forma) { return planta(k, n, c -> Plants.flor(c, cor, miolo, forma)).fam("flor"); }

    private static void natureza() {
        tTerra = t("terra", c -> Paint.terra(c, PTERRA));
        TERRA = solo("terra", "Terra", c -> Paint.terra(c, PTERRA), 0.5f);
        GRAMA = turfa("grama", "Bloco de Grama", null, TERRA.id, true, tTerra).tinta(Block.T_GRAMA); GRAMA.solta("terra");
        // a terra embaixo da grama não pode ser tingida: a lateral usa tinta neutra (ver Mesher.cubo)
        solo("terra_grossa", "Terra Grossa", c -> { Paint.terra(c, Pal.ramp(0x77543A, 5, 0.24f)); for (int i = 0; i < 12; i++) c.wrap(c.r.nextInt(16), c.r.nextInt(16), 0xFFA08468); }, 0.5f);
        solo("terra_roxa", "Terra Roxa", c -> Paint.terra(c, Pal.ramp(0x7A3B28, 5, 0.2f)), 0.5f);
        PODZOL = turfa("podzol", "Podzol", Pal.ramp(0x7A5630, 5, 0.3f), TERRA.id, false, tTerra); PODZOL.solta("terra");
        turfa("micelio", "Micélio", Pal.ramp(0x84757E, 5, 0.18f), TERRA.id, false, tTerra).solta("terra");
        LAMA = solo("lama", "Lama", c -> Paint.liquido(c, Pal.ramp(0x4A3F3A, 5, 0.22f), 255, 4), 0.5f); LAMA.velocidade = 0.75f; LAMA.som = Mat.GOSMA;
        solo("turfa_solo", "Turfa", c -> Paint.camadas(c, Pal.ramp(0x46372A, 5, 0.25f), 0.4f), 0.6f).comb(800);
        ARGILA = solo("argila", "Argila", c -> Paint.liquido(c, Pal.ramp(0x9FA5B4, 5, 0.08f), 255, 8), 0.6f).solta("bola_argila", 4, 4);
        AREIA = reg(new Block("areia", "Areia")).tex(t("areia", c -> Paint.areia(c, Pal.ramp(0xDFD2A2, 5, 0.09f)))).d(0.5f).f(Tool.PA, 0).som(Mat.AREIA).aba(A_NATUREZA).fam("areia"); AREIA.gravidade = true;
        AREIA_V = reg(new Block("areia_vermelha", "Areia Vermelha")).tex(t("areia_vermelha", c -> Paint.areia(c, Pal.ramp(0xBE6A2C, 5, 0.12f)))).d(0.5f).f(Tool.PA, 0).som(Mat.AREIA).aba(A_NATUREZA).fam("areia"); AREIA_V.gravidade = true;
        Block an = reg(new Block("areia_negra", "Areia Vulcânica")).tex(t("areia_negra", c -> Paint.areia(c, Pal.ramp(0x3C3A42, 5, 0.24f)))).d(0.5f).f(Tool.PA, 0).som(Mat.AREIA).aba(A_NATUREZA).fam("areia"); an.gravidade = true;
        CASCALHO = reg(new Nature.Cascalho("cascalho", "Cascalho")).tex(t("cascalho", c -> Paint.cascalho(c, Pal.ramp(0x827C78, 5, 0.26f), Pal.ramp(0x9A8478, 5, 0.25f)))).d(0.6f).f(Tool.PA, 0).som(Mat.CASCALHO).aba(A_NATUREZA); CASCALHO.gravidade = true;
        NEVE = solo("neve", "Bloco de Neve", c -> Paint.neve(c, Pal.ramp(0xEEF4FA, 5, 0.05f)), 0.3f).som(Mat.NEVE);
        NEVE_CAMADA = reg(new Nature.CamadaNeve("camada_neve", "Neve")).tex(t("neve", null)).forma(Shapes.CAMADA).opac(0).d(0.1f).f(Tool.PA, 0).som(Mat.NEVE).aba(A_NATUREZA);
        GELO = reg(new Nature.Gelo("gelo", "Gelo")).tex(t("gelo", c -> Paint.gelo(c, Pal.ramp(0x92BCF6, 5, 0.12f), 190))).vazado(Block.TRANSLUCIDO).opac(2).d(0.5f).f(Tool.PICARETA, 0).som(Mat.VIDRO).aba(A_NATUREZA).solta(""); GELO.atrito = 0.98f;
        Block gc = b("gelo_compacto", "Gelo Compactado").tex(t("gelo_compacto", c -> Paint.gelo(c, Pal.ramp(0x8CB4F0, 5, 0.1f), 255))).d(0.6f).f(Tool.PICARETA, 0).som(Mat.VIDRO).aba(A_NATUREZA); gc.atrito = 0.98f;
        Block ga = b("gelo_azul", "Gelo Azul").tex(t("gelo_azul", c -> Paint.gelo(c, Pal.ramp(0x6AA0F2, 5, 0.12f), 255))).d(2.8f).f(Tool.PICARETA, 0).som(Mat.VIDRO).aba(A_NATUREZA); ga.atrito = 0.989f;
        TERRA_ARADA = reg(new Nature.TerraArada("terra_arada", "Terra Arada")).tex(t("terra_arada", c -> { Paint.terra(c, Pal.ramp(0x6E4A30, 5, 0.2f)); for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) c.shade(x, y, (y & 3) == 0 ? 0.68f : (y & 3) == 1 ? 1.12f : 1f); }), tTerra, tTerra).forma(new Shapes.Altura(15)).opac(15).d(0.6f).f(Tool.PA, 0).som(Mat.TERRA).solta("terra"); TERRA_ARADA.sorteado = true; TERRA_ARADA.estagios = new int[]{TERRA_ARADA.tex[1], t("terra_arada_molhada", c -> { Paint.terra(c, Pal.ramp(0x4A2F1E, 5, 0.22f)); for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) c.shade(x, y, (y & 3) == 0 ? 0.68f : (y & 3) == 1 ? 1.12f : 1f); })};
        CAMINHO = b("caminho", "Caminho de Terra").tex(t("caminho_topo", c -> Paint.terra(c, Pal.ramp(0xA5875A, 5, 0.14f))), tTerra, t("caminho_lado", c -> { Paint.terra(c, PTERRA); int[] p = Pal.ramp(0xA5875A, 5, 0.14f); for (int x = 0; x < 16; x++) for (int y = 1; y < 3 + (x * 7 & 1); y++) c.set(x, y, Canvas.a(p[(x + y) % 5])); })).forma(new Shapes.Altura(15)).opac(15).d(0.65f).f(Tool.PA, 0).som(Mat.GRAMA).solta("terra").aba(A_NATUREZA);
        MUSGO = solo("musgo", "Bloco de Musgo", c -> { int[] p = {0x4A6426, 0x587530, 0x68883A, 0x7A9C46, 0x8CB054}; for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, Canvas.a(Pal.at(p, c.blot(x, y, 1)))); }, 0.1f).som(Mat.GRAMA);
        b("tapete_musgo", "Tapete de Musgo").tex(t("musgo", null)).forma(new Shapes.Altura(1)).opac(0).d(0.1f).som(Mat.GRAMA).aba(A_NATUREZA);
        ROCHA_MAE = b("rocha_mae", "Rocha-Mãe").tex(t("rocha_mae", c -> Paint.salpicado(c, Pal.ramp(0x4A4A4E, 5, 0.6f), new int[]{0x1A1A1E, 0x8A8A90}, 0.4f))).d(-1, 3600000).aba(A_NATUREZA).solta("");
        PEDREGULHO = b("pedregulho", "Pedregulho").tex(t("pedregulho", c -> Paint.pedregulho(c, Pal.ramp(0x828386, 6, 0.36f)))).d(2, 6).f(Tool.PICARETA, 1).aba(A_PEDRA);
        PEDRA = get("pedra").solta("pedregulho"); ARDOSIA = get("ardosia"); OBSIDIANA = get("obsidiana"); BASALTO = get("basalto");
        b("pedregulho_musgoso", "Pedregulho Musgoso").tex(t("pedregulho_musgoso", c -> { Paint.pedregulho(c, Pal.ramp(0x828386, 6, 0.36f)); Paint.musgo(c, 0.42f); })).d(2, 6).f(Tool.PICARETA, 1).aba(A_PEDRA);
        reg(new Build.Escada("pedregulho_escada", "Escada de Pedregulho")).tex(PEDREGULHO.tex[0]).d(2, 6).f(Tool.PICARETA, 1).aba(A_PEDRA);
        reg(new Build.Laje("pedregulho_laje", "Laje de Pedregulho")).tex(PEDREGULHO.tex[0]).d(2, 6).f(Tool.PICARETA, 1).aba(A_PEDRA);
        b("pedregulho_muro", "Muro de Pedregulho").tex(PEDREGULHO.tex[0]).forma(Shapes.MURO).opac(0).d(2, 6).f(Tool.PICARETA, 1).aba(A_PEDRA);
        reg(new Nature.Magma("magma", "Bloco de Magma")).tex(t("magma", c -> Paint.magma(c, Pal.ramp(0x4A2420, 5, 0.3f), new int[]{0xB03A12, 0xE86A1A, 0xFFA62E, 0xFFE07A}))).d(0.6f).f(Tool.PICARETA, 1).luz(9, 4, 0).aba(A_NATUREZA);
        b("obsidiana_chorona", "Obsidiana Chorona").tex(t("obsidiana_chorona", c -> { Paint.obsidiana(c, Pal.ramp(0x1C1626, 6, 0.5f), 0xA45CF0); for (int i = 0; i < 5; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(12); for (int j = 0; j < 4; j++) c.wrap(x, y + j, Canvas.a(Mth.mix(0xC890FF, 0x5A2A9A, j / 4f))); } })).d(40, 1200).f(Tool.PICARETA, 4).luz(6, 2, 9).aba(A_PEDRA);
        b("esponja", "Esponja").tex(t("esponja", c -> Paint.poroso(c, Pal.ramp(0xD6CC4C, 5, 0.16f), 0x8A8022, 1.2f))).d(0.6f).som(Mat.LA).aba(A_NATUREZA);
        reg(new Nature.Teia("teia", "Teia de Aranha")).tex(t("teia", c -> { for (int i = 0; i < 8; i++) { float ag = i * Mth.PI / 4; for (float q = 0; q < 10.5f; q += 0.5f) c.set(Math.round(7.5f + Mth.cos(ag) * q), Math.round(7.5f + Mth.sin(ag) * q), 0xFFE8E8EC); } for (int q = 2; q < 8; q += 2) for (int i = 0; i < 40; i++) { float ag = i * Mth.TAU / 40, rr = q * (1 - 0.12f * Math.abs(Mth.sin(ag * 4))); c.set(Math.round(7.5f + Mth.cos(ag) * rr), Math.round(7.5f + Mth.sin(ag) * rr), 0xFFD0D0D6); } })).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(4).f(Tool.ESPADA, 0).solta("linha").aba(A_DECOR);

        // líquidos
        AGUA = reg(new Nature.Liquido("agua", "Água", 5, 1)).tex(t("agua", c -> Paint.liquido(c, new int[]{0x9AA8B8, 0xB0BCC8, 0xC4CED8, 0xDCE4EA, 0xF6FAFC}, 150, 8)), t("agua", null), t("agua_corrente", c -> Paint.liquido(c, new int[]{0x9AA8B8, 0xB0BCC8, 0xC4CED8, 0xDCE4EA, 0xF6FAFC}, 160, 4))).forma(Shapes.LIQUIDO).vazado(Block.TRANSLUCIDO).opac(2).semColisao().tinta(Block.T_AGUA).vento(Block.V_AGUA).d(-1, 100).som(Mat.LIQUIDO).solta("");
        LAVA = reg(new Nature.Liquido("lava", "Lava", 20, 2)).tex(t("lava", c -> Paint.liquido(c, new int[]{0xB83408, 0xD85410, 0xF07A18, 0xFFA42C, 0xFFD65A}, 255, 8)), t("lava", null), t("lava_corrente", c -> Paint.liquido(c, new int[]{0xB83408, 0xD85410, 0xF07A18, 0xFFA42C, 0xFFD65A}, 255, 4))).forma(Shapes.LIQUIDO).opac(15).semColisao().luz(15, 8, 2).d(-1, 100).som(Mat.LIQUIDO).solta("");
        OLEO = reg(new Nature.Liquido("oleo", "Óleo de Máquina", 12, 2)).tex(t("oleo", c -> Paint.liquido(c, new int[]{0x140F0A, 0x1F1710, 0x2C2116, 0x3E301E, 0x5E4A2C}, 235, 8)), t("oleo", null), t("oleo", null)).forma(Shapes.LIQUIDO).vazado(Block.TRANSLUCIDO).opac(6).semColisao().vento(Block.V_AGUA).d(-1, 100).som(Mat.LIQUIDO).solta("");
        SEIVA = reg(new Nature.Liquido("seiva", "Seiva Luminosa", 10, 1)).tex(t("seiva", c -> Paint.liquido(c, new int[]{0x1E7A66, 0x2CA486, 0x42CCA4, 0x72EEC2, 0xC0FFE6}, 190, 8)), t("seiva", null), t("seiva", null)).forma(Shapes.LIQUIDO).vazado(Block.TRANSLUCIDO).opac(1).semColisao().vento(Block.V_AGUA).luz(3, 12, 9).d(-1, 100).som(Mat.LIQUIDO).solta("");
        CALDA = reg(new Nature.Liquido("calda", "Calda de Caramelo", 14, 1)).tex(t("calda", c -> Paint.liquido(c, new int[]{0xA85A1A, 0xC87826, 0xE09A3A, 0xF2BA5C, 0xFFE0A0}, 215, 8)), t("calda", null), t("calda", null)).forma(Shapes.LIQUIDO).vazado(Block.TRANSLUCIDO).opac(2).semColisao().vento(Block.V_AGUA).d(-1, 100).som(Mat.LIQUIDO).solta("");
        FOGO = reg(new Nature.Fogo("fogo", "Fogo")).tex(t("fogo", c -> { for (int x = 0; x < 16; x++) { int h = 6 + (int) (c.vn(x, 0, 4, 16, 1) * 7 + c.vn(x, 0, 1, 16, 2) * 3); for (int j = 0; j < h; j++) { float q = j / (float) h; c.set(x, 15 - j, Canvas.a(q < 0.35f ? 0xFFF0A0 : q < 0.65f ? 0xFFB030 : q < 0.85f ? 0xF06A18 : 0xB03010)); } } })).forma(Shapes.FOGO).vazado(Block.RECORTE).semColisao().luz(15, 9, 3).d(0).som(Mat.LA).solta(""); FOGO.sorteado = true; FOGO.substituivel = true;

        // capins e afins
        final int[] cinza = {0x6A6A6A, 0x8A8A8A, 0xA6A6A6, 0xC2C2C2, 0xDEDEDE};
        reg(new Nature.Planta("capim", "Capim")).tex(t("capim", c -> Plants.capim(c, cinza, 11, 9))).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0f).som(Mat.GRAMA).vento(Block.V_PLANTA).tinta(Block.T_GRAMA).aba(A_NATUREZA).fogo().fam("capim").substituivel = true;
        planta("capim_alto", "Capim Alto", c -> Plants.capim(c, cinza, 16, 10)).tinta(Block.T_GRAMA).fam("capim").substituivel = true;
        planta("samambaia", "Samambaia", c -> Plants.samambaia(c, cinza)).tinta(Block.T_GRAMA).fam("capim").substituivel = true;
        planta("capim_dourado", "Capim-Dourado", c -> Plants.capim(c, Pal.ramp(0xD8A83A, 5, 0.32f), 14, 9)).solta("capim_dourado");
        planta("capim_seco", "Capim Seco", c -> Plants.capim(c, Pal.ramp(0xB8A062, 5, 0.25f), 12, 9)).fam("capim").substituivel = true;
        planta("arbusto_morto", "Arbusto Morto", c -> Plants.arbusto(c, new int[]{0x6A4A28, 0x8A6236, 0x573A1E})).solta("graveto", 0, 2).fam("capim").substituivel = true;
        planta("taboa", "Taboa", c -> { Plants.capim(c, Plants_VERDE, 14, 6); for (int k = 0; k < 2; k++) { int x = 5 + k * 5; for (int y = 3 + k; y < 16; y++) c.set(x, y, 0xFF6A8A3A); c.rect(x - 1, 3 + k, x + 1, 7 + k, 0xFF6A3E1E); c.set(x - 1, 4 + k, 0xFF8A5630); } });
        planta("broto_bambu", "Broto de Bambu", c -> { c.line(8, 15, 7, 7, 0xFF7FB04A); c.line(9, 15, 8, 8, 0xFF5A8A30); c.set(6, 9, 0xFF8FC05A); c.set(10, 11, 0xFF8FC05A); });

        flor("papoula", "Papoula", 0xE0302A, 0x2A1A1A, 1); flor("dente_de_leao", "Dente-de-Leão", 0xFFD83A, 0xF0A820, 0); flor("margarida", "Margarida", 0xF6F6F2, 0xF2C230, 0); flor("tulipa_vermelha", "Tulipa Vermelha", 0xD8283A, 0, 1);
        flor("tulipa_laranja", "Tulipa Laranja", 0xF08020, 0, 1); flor("tulipa_branca", "Tulipa Branca", 0xF2F2EA, 0, 1); flor("tulipa_rosa", "Tulipa Rosa", 0xF2A0C8, 0, 1); flor("rosa", "Rosa", 0xC01838, 0x7A0A20, 2);
        flor("lavanda", "Lavanda", 0x9A7AD8, 0, 3); flor("violeta", "Violeta", 0x6A3AC0, 0xF2C84A, 8); flor("orquidea", "Orquídea", 0xD868D0, 0xFFE070, 4); flor("lirio", "Lírio", 0xF4F0E0, 0xF0A030, 5);
        flor("girassol", "Girassol", 0xFFC81E, 0x5A3414, 7); flor("hortensia", "Hortênsia", 0x6E9AF0, 0, 6); flor("hibisco", "Hibisco", 0xF0384E, 0xFFE27A, 8); flor("sino_azul", "Sino-Azul", 0x4A78E0, 0, 9);
        flor("bromelia", "Bromélia", 0xF04A6A, 0xFFC83A, 5); flor("begonia", "Begônia", 0xF27A5A, 0xFFE8A0, 2); flor("edelvais", "Edelvais", 0xE8F0E4, 0xE8D45A, 8); flor("estrelicia", "Estrelícia", 0xF58A1E, 0x3A5AE0, 4);
        flor("alho_roxo", "Flor de Alho", 0xB878E0, 0, 6); flor("miosotis", "Miosótis", 0x7AC0F0, 0xFFE070, 0); flor("cravo", "Cravo", 0xF06AA0, 0xB03060, 2); flor("flor_cerrado", "Flor-do-Cerrado", 0xF2EAD0, 0xF08A9A, 6);
        for (Block f : ALL) if (f != null && f.familia.equals("flor")) f.dica = "Flor";

        reg(new Nature.Planta("cogumelo_marrom", "Cogumelo Marrom")).tex(t("cogumelo_marrom", c -> Plants.cogumelo(c, Pal.ramp(0x9A7252, 5, 0.25f), Pal.ramp(0xD8CCB4, 4, 0.12f), -1))).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0).som(Mat.FUNGO).aba(A_NATUREZA).luz(1, 1, 0).fam("cogumelo");
        reg(new Nature.Planta("cogumelo_vermelho", "Cogumelo Vermelho")).tex(t("cogumelo_vermelho", c -> Plants.cogumelo(c, Pal.ramp(0xD02A22, 5, 0.25f), Pal.ramp(0xE4DCCC, 4, 0.12f), 0xF6F0EA))).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0).som(Mat.FUNGO).aba(A_NATUREZA).fam("cogumelo");
        Block cg = b("chapeu_marrom", "Bloco de Cogumelo Marrom").tex(t("chapeu_marrom", c -> Paint.terracota(c, 0x9A7252))).d(0.2f).f(Tool.MACHADO, 0).som(Mat.FUNGO).aba(A_NATUREZA).solta("cogumelo_marrom", 0, 2);
        b("chapeu_vermelho", "Bloco de Cogumelo Vermelho").tex(t("chapeu_vermelho", c -> { Paint.terracota(c, 0xC8281E); for (int i = 0; i < 4; i++) c.disc(c.r.nextInt(16), c.r.nextInt(16), 1.6f, 0xFFF0E6DC); })).d(0.2f).f(Tool.MACHADO, 0).som(Mat.FUNGO).aba(A_NATUREZA).solta("cogumelo_vermelho", 0, 2);
        b("pe_cogumelo", "Pé de Cogumelo").tex(t("chapeu_dentro", c -> Paint.terracota(c, 0xCAB48A)), t("chapeu_dentro", null), t("pe_cogumelo", c -> Paint.casca(c, Pal.ramp(0xD8CEBC, 5, 0.1f), 3))).orient(Block.O_EIXO).d(0.2f).f(Tool.MACHADO, 0).som(Mat.FUNGO).aba(A_NATUREZA);

        reg(new Nature.Empilha("cacto", "Cacto", 3, true)).tex(t("cacto_topo", c -> Plants.cacto(c, Pal.ramp(0x5A8E3A, 5, 0.28f), 0xE8E4C0, true)), t("cacto_topo", null), t("cacto", c -> Plants.cacto(c, Pal.ramp(0x4E8434, 5, 0.3f), 0xE8E4C0, false))).forma(Shapes.CACTO).vazado(Block.RECORTE).d(0.4f).som(Mat.LA).aba(A_NATUREZA).dano = 1;
        reg(new Nature.Empilha("mandacaru", "Mandacaru", 6, true)).tex(t("mandacaru_topo", c -> Plants.cacto(c, Pal.ramp(0x6A9A5A, 5, 0.25f), 0xF0D8D0, true)), t("mandacaru_topo", null), t("mandacaru", c -> Plants.cacto(c, Pal.ramp(0x5E8E54, 5, 0.3f), 0xF0E8D8, false))).forma(Shapes.CACTO).vazado(Block.RECORTE).d(0.4f).som(Mat.LA).aba(A_NATUREZA).dano = 1;
        reg(new Nature.Empilha("cana", "Cana-de-Açúcar", 3, false)).tex(t("cana", c -> Plants.bambu(c, Pal.ramp(0x9AC86A, 5, 0.22f), true))).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0).som(Mat.GRAMA).aba(A_NATUREZA);
        reg(new Nature.Empilha("bambu", "Bambu", 12, false)).tex(t("bambu", c -> Plants.bambu(c, Pal.ramp(0x7AA83A, 5, 0.28f), true))).forma(Shapes.CRUZ).vazado(Block.RECORTE).semColisao().d(0.6f).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_NATUREZA).comb(50);
        reg(new Nature.Cipo("cipo", "Cipó")).tex(t("cipo", c -> Plants.cipo(c, cinza))).forma(new Shapes.Parede(1, true)).vazado(Block.RECORTE).semColisao().orient(Block.O_PAREDE).tinta(Block.T_FOLHA).d(0.2f).f(Tool.TESOURA, 0).som(Mat.GRAMA).aba(A_NATUREZA).fogo().substituivel = true;
        reg(new Nature.Vitoria("vitoria_regia", "Vitória-Régia")).tex(t("vitoria_regia", c -> Plants.vitoria(c, Pal.ramp(0x3E8A3A, 5, 0.25f)))).forma(Shapes.DEITADA).vazado(Block.RECORTE).d(0).som(Mat.GRAMA).aba(A_NATUREZA);
        planta("petalas_rosa", "Pétalas de Cerejeira", c -> { for (int i = 0; i < 26; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); c.wrap(x, y, 0xFFF2AECB); c.wrap(x + 1, y, 0xFFE48AB2); } }).forma(Shapes.DEITADA).vento(0);
        planta("petalas_ipe", "Pétalas de Ipê", c -> { for (int i = 0; i < 26; i++) { int x = c.r.nextInt(16), y = c.r.nextInt(16); c.wrap(x, y, 0xFFF8D038); c.wrap(x + 1, y, 0xFFE0AE20); } }).forma(Shapes.DEITADA).vento(0);
        reg(new Nature.Alga("alga", "Alga")).tex(t("alga", c -> Plants.alga(c, Pal.ramp(0x3A7A34, 5, 0.3f), true))).forma(Shapes.CRUZ).vazado(Block.RECORTE).opac(2).semColisao().d(0).som(Mat.GRAMA).vento(Block.V_PLANTA).aba(A_NATUREZA);
        reg(new Nature.Alga("alga_gigante", "Alga Gigante")).tex(t("alga_gigante", c -> Plants.alga(c, Pal.ramp(0x5A7A24, 5, 0.3f), false))).forma(Shapes.CRUZ).vazado(Block.RECORTE).opac(2).semColisao().d(0).som(Mat.GRAMA).vento(Block.V_PLANTA).aba(A_NATUREZA);
        String[] cn = {"tubo", "cerebro", "bolha", "fogo", "chifre", "rosa"}, cN = {"Tubo", "Cérebro", "Bolha", "Fogo", "Chifre", "Rosa"}; int[] cc = {0x2E54D8, 0xE060A4, 0xA82CB4, 0xD83232, 0xE8D43C, 0xFF8A70};
        for (int i = 0; i < 6; i++) { final int q = i, cor = cc[i];
            b("coral_" + cn[i], "Bloco de Coral " + cN[i]).tex(t("coral_" + cn[i], c -> Paint.poroso(c, Pal.ramp(cor, 5, 0.25f), Mth.shade(cor, 0.5f), 0.9f))).d(1.5f).f(Tool.PICARETA, 0).som(Mat.PEDRA).aba(A_NATUREZA).fam("coral");
            reg(new Nature.Alga("coral_planta_" + cn[i], "Coral " + cN[i])).tex(t("coral_planta_" + cn[i], c -> Plants.coral(c, Pal.ramp(cor, 5, 0.3f), q))).forma(Shapes.CRUZ).vazado(Block.RECORTE).opac(2).semColisao().d(0).som(Mat.GRAMA).aba(A_NATUREZA).luz(q == 3 ? 4 : 1, 1, q == 0 ? 4 : 1); }

        // abóbora e melancia
        b("abobora", "Abóbora").tex(t("abobora_topo", c -> { Paint.colunas(c, Pal.ramp(0xD8862A, 5, 0.2f)); c.disc(7.5f, 7.5f, 2.2f, 0xFF6A7A2A); }), t("abobora_topo", null), t("abobora", c -> { Paint.colunas(c, Pal.ramp(0xD8862A, 5, 0.2f)); for (int x = 0; x < 16; x += 5) for (int y = 0; y < 16; y++) c.shade(x, y, 0.72f); })).d(1).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_NATUREZA);
        for (int k = 0; k < 2; k++) { final boolean on = k == 1; Block ab = b(on ? "abobora_acesa" : "abobora_esculpida", on ? "Abóbora Iluminada" : "Abóbora Esculpida").tex(t("abobora_topo", null), t("abobora_topo", null), t(on ? "abobora_acesa" : "abobora_esculpida", c -> { Paint.colunas(c, Pal.ramp(0xD8862A, 5, 0.2f)); int q = on ? 0xFFFFE27A : 0xFF4A2A0E; String[] s = "................/................/................/..KK........KK../..KKK......KKK../...KKK....KKK.../................/................/..K..K..K..K..../..KKKKKKKKKKKK../...KKKKKKKKKK.../....KK.KK.KK....".split("/"); for (int y = 0; y < s.length; y++) for (int x = 0; x < 16; x++) if (s[y].charAt(x) == 'K') c.set(x, y + 1, q); }), t("abobora", null), t("abobora", null)).orient(Block.O_FRENTE4).d(1).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_NATUREZA); if (on) ab.luz(15, 11, 4); }
        b("melancia", "Melancia").tex(t("melancia_topo", c -> Paint.colunas(c, Pal.ramp(0x7A9A2A, 5, 0.25f))), t("melancia_topo", null), t("melancia", c -> { Paint.colunas(c, Pal.ramp(0x5E8A24, 5, 0.3f)); for (int x = 1; x < 16; x += 4) for (int y = 0; y < 16; y++) c.set(x + (c.vn(x, y, 2, 1) > 0.5f ? 1 : 0), y, 0xFF9AB83A); })).d(1).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_NATUREZA).solta("fatia_melancia", 3, 7);
        b("colmeia_selvagem", "Colmeia").tex(t("colmeia_topo", c -> Paint.aneis(c, Pal.ramp(0xC88A2A, 5, 0.2f), Pal.ramp(0xE0AC4A, 5, 0.2f))), t("colmeia_topo", null), t("colmeia_frente", c -> { Paint.camadas(c, Pal.ramp(0xD89A38, 5, 0.2f), 0.7f); c.rect(5, 8, 10, 10, 0xFF3A220A); c.rect(6, 7, 9, 11, 0xFF3A220A); }), t("colmeia_lado", c -> Paint.camadas(c, Pal.ramp(0xD89A38, 5, 0.2f), 0.7f)), t("colmeia_lado", null)).orient(Block.O_FRENTE4).d(0.6f).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_NATUREZA).solta("favo", 2, 4);
        solo("cinza_vulcanica", "Cinza Vulcânica", c -> Paint.areia(c, Pal.ramp(0x5A5658, 5, 0.16f)), 0.5f);
        b("osso_bloco", "Bloco de Osso").tex(t("osso_topo", c -> Paint.aneis(c, Pal.ramp(0xE4DEC4, 5, 0.08f), Pal.ramp(0xD8D0B0, 5, 0.12f))), t("osso_topo", null), t("osso_lado", c -> Paint.colunas(c, Pal.ramp(0xE4DEC4, 5, 0.1f)))).orient(Block.O_EIXO).d(2).f(Tool.PICARETA, 1).som(Mat.OSSO).aba(A_NATUREZA);
        b("sal", "Bloco de Sal").tex(t("sal", c -> Paint.cristal(c, Pal.ramp(0xF2E4E2, 6, 0.08f), 255))).d(1).f(Tool.PICARETA, 0).som(Mat.CRISTAL).aba(A_NATUREZA).solta("sal", 4, 4);
    }

    static final int[] Plants_VERDE = {0x2C5A1E, 0x3A7327, 0x4C8C32, 0x64A543, 0x82BE58};

    // ------------------------------------------------------------------ plantações
    /** chave, nome, estilo do desenho, cor do fruto, item colhido, item que planta. */
    public static final String[][] CULTIVOS = {
            {"trigo", "Trigo", "0", "DCB848", "trigo", "sementes_trigo"}, {"cenoura", "Cenouras", "1", "F08A1E", "cenoura", "cenoura"}, {"batata", "Batatas", "1", "D8B056", "batata", "batata"}, {"beterraba", "Beterrabas", "1", "9A2438", "beterraba", "beterraba"},
            {"milho", "Milho", "2", "F6D038", "milho", "milho"}, {"arroz", "Arroz", "0", "EDE6C0", "arroz", "arroz"}, {"feijao", "Feijão", "3", "5A2A1E", "feijao", "feijao"}, {"mandioca", "Mandioca", "2", "8A5A34", "mandioca", "mandioca"},
            {"tomate", "Tomates", "3", "E0301E", "tomate", "tomate"}, {"soja", "Soja", "3", "C8B45A", "soja", "soja"}, {"cafe", "Café", "3", "B8281E", "cafe", "cafe"}, {"algodao", "Algodão", "3", "F6F6F0", "algodao", "algodao"},
            {"morango", "Morangos", "4", "E8283A", "morango", "morango"}, {"pimenta", "Pimentas", "3", "F03A10", "pimenta", "pimenta"}, {"abacaxi", "Abacaxis", "1", "E8B02E", "abacaxi", "abacaxi"}, {"amendoim", "Amendoins", "4", "C89A5E", "amendoim", "amendoim"},
            {"guarana", "Guaraná", "3", "D8202A", "guarana", "guarana"}, {"uva", "Uvas", "3", "6A2A9A", "uva", "uva"}, {"bagalume", "Bagalume", "3", "7EFFE0", "bagalume", "bagalume"}, {"solanita", "Solanita", "0", "FF7A20", "solanita", "solanita"}};

    private static void cultivos() {
        for (final String[] q : CULTIVOS) {
            final int est = Integer.parseInt(q[2]), cor = Integer.parseInt(q[3], 16), n = 5; int[] ts = new int[n];
            final int[] fol = q[0].equals("solanita") ? Pal.ramp(0x8A3A2A, 5, 0.3f) : q[0].equals("bagalume") ? Pal.ramp(0x3A6A8A, 5, 0.3f) : Plants_VERDE;
            for (int i = 0; i < n; i++) { final float g = i / (float) (n - 1); ts[i] = t("cultivo_" + q[0] + "_" + i, c -> Plants.cultivo(c, est, g, fol, cor)); }
            Block b = reg(new Nature.Cultivo("cultivo_" + q[0], q[1], q[4], q[5])).tex(ts[n - 1]).forma(Shapes.PLANTIO).vazado(Block.RECORTE).semColisao().d(0).som(Mat.GRAMA).vento(Block.V_PLANTA).fam("cultivo");
            b.estagios = ts; b.sorteado = true;
            if (q[0].equals("bagalume")) b.luz(2, 9, 8); if (q[0].equals("solanita")) b.luz(8, 4, 1);
        }
    }

    // ------------------------------------------------------------------ dimensões
    private static Block vege(String k, String n, Painter p, int r, int g, int bl) { return planta(k, n, p).luz(r, g, bl); }
    private static Block bl(String k, String n, Painter p, float d, int ferr, int som) { return b(k, n).tex(t(k, p)).d(d).f(ferr, 0).som(som).aba(A_NATUREZA); }

    private static void dimensoes() {
        // Abismo Ígneo
        int ti = t("rocha_ignea", null), tmi = t("micelita", null), tso = t("sonholita", null), tcr = t("cristalito", null), tla = t("latonita", null), tpv = t("pedra_vazia", null);
        turfa("nilio_carmesim", "Nílio Carmesim", Pal.ramp(0x9A1E26, 5, 0.3f), id("rocha_ignea"), false, ti).solta("rocha_ignea").som(Mat.FUNGO); turfa("nilio_espectral", "Nílio Espectral", Pal.ramp(0x1E8A7C, 5, 0.3f), id("rocha_ignea"), false, ti).solta("rocha_ignea").som(Mat.FUNGO);
        Block al = bl("areia_almas", "Areia das Almas", c -> { Paint.areia(c, Pal.ramp(0x54402F, 5, 0.22f)); for (int i = 0; i < 3; i++) { int x = c.r.range(1, 11), y = c.r.range(1, 11); c.set(x, y, 0xFF2C1F16); c.set(x + 3, y, 0xFF2C1F16); c.set(x + 1, y + 2, 0xFF2C1F16); c.set(x + 2, y + 2, 0xFF2C1F16); } }, 0.5f, Tool.PA, Mat.AREIA); al.velocidade = 0.45f;
        bl("brasalume", "Brasalume", c -> { Paint.salpicado(c, Pal.ramp(0xC88A3A, 5, 0.3f), new int[]{0xFFE28A, 0xFFF6C8, 0xF0B050}, 0.6f); }, 0.3f, 0, Mat.VIDRO).luz(15, 12, 6).solta("po_brasalume", 2, 4);
        vege("fungo_carmesim", "Fungo Carmesim", c -> Plants.cogumelo(c, Pal.ramp(0xC02030, 5, 0.3f), Pal.ramp(0xE0A070, 4, 0.15f), 0xFFC060), 3, 1, 0); vege("fungo_espectral", "Fungo Espectral", c -> Plants.cogumelo(c, Pal.ramp(0x20A090, 5, 0.3f), Pal.ramp(0xB08AC0, 4, 0.15f), 0xFF9A40), 1, 3, 3);
        planta("raizes_carmesim", "Raízes Carmesins", c -> Plants.capim(c, Pal.ramp(0xA02030, 5, 0.3f), 11, 8)); planta("raizes_espectrais", "Raízes Espectrais", c -> Plants.capim(c, Pal.ramp(0x20907E, 5, 0.3f), 11, 8));
        vege("flor_brasa", "Flor de Brasa", c -> Plants.flor(c, 0xFF7A1A, 0xFFF0A0, 8), 9, 5, 1);
        reg(new Nature.Cipo("cipo_brasa", "Cipó de Brasa")).tex(t("cipo_brasa", c -> { Plants.cipo(c, Pal.ramp(0x8A2A20, 5, 0.3f)); for (int i = 0; i < 6; i++) { int x = c.r.nextInt(15), y = c.r.nextInt(15); c.set(x, y, 0xFFFFC04A); c.set(x + 1, y + 1, 0xFFFF8A20); } })).forma(new Shapes.Parede(1, true)).vazado(Block.RECORTE).semColisao().orient(Block.O_PAREDE).luz(8, 4, 1).d(0.2f).som(Mat.GRAMA).aba(A_NATUREZA);
        // Vazio Estelar
        turfa("grama_estelar", "Relva Estelar", Pal.ramp(0x7A5AB8, 5, 0.3f), id("pedra_vazia"), false, tpv).solta("pedra_vazia"); vege("flor_estelar", "Flor Estelar", c -> Plants.flor(c, 0xD8B4FF, 0xFFFFFF, 8), 5, 4, 8); planta("capim_estelar", "Capim Estelar", c -> Plants.capim(c, Pal.ramp(0x8A6AD0, 5, 0.3f), 12, 8));
        reg(new Nature.Coluna("talo_estelar", "Talo Estelar")).tex(t("talo_estelar", c -> Paint.casca(c, Pal.ramp(0x8E5C9C, 5, 0.25f), 3))).forma(new Shapes.Cano(4)).opac(0).d(0.4f).f(Tool.MACHADO, 0).som(Mat.FUNGO).aba(A_NATUREZA).solta("fruta_estelar", 0, 1).fam("talo");
        bl("flor_talo", "Botão Estelar", c -> { Paint.la(c, Pal.ramp(0xE0C8F0, 5, 0.12f)); c.disc(7.5f, 7.5f, 4, 0xFFB26EFF); c.disc(7.5f, 7.5f, 2, 0xFFFFFFFF); }, 0.4f, Tool.MACHADO, Mat.FUNGO).luz(6, 3, 9);
        // Crisália
        turfa("grama_cristal", "Relva de Cristal", Pal.ramp(0x6EE0E8, 5, 0.22f), id("cristalito"), false, tcr).solta("cristalito").som(Mat.CRISTAL);
        bl("areia_cristal", "Areia de Cristal", c -> Paint.areia(c, Pal.ramp(0xD6EEFA, 5, 0.12f)), 0.5f, Tool.PA, Mat.AREIA).gravidade = true;
        String[] cq = {"azul", "rosa", "verde", "dourado", "violeta", "rubro"}, cQ = {"Azul", "Rosa", "Verde", "Dourado", "Violeta", "Rubro"}; int[] co = {0x4FA8FF, 0xFF8AD0, 0x6EF0A0, 0xFFD45E, 0xB07AFF, 0xFF5A5A}; int[][] lz = {{3, 8, 14}, {14, 6, 11}, {4, 14, 7}, {14, 11, 4}, {9, 5, 14}, {14, 4, 4}};
        for (int i = 0; i < 6; i++) { final int cor = co[i];
            b("cristal_" + cq[i], "Cristal " + cQ[i]).tex(t("cristal_" + cq[i], c -> Paint.cristal(c, Pal.ramp(cor, 7, 0.32f), 205))).vazado(Block.TRANSLUCIDO).luz(lz[i][0], lz[i][1], lz[i][2]).d(0.8f).f(Tool.PICARETA, 0).som(Mat.CRISTAL).aba(A_NATUREZA).fam("cristal");
            planta("broto_" + cq[i], "Broto de Cristal " + cQ[i], c -> { int[] p = Pal.ramp(cor, 5, 0.32f); for (int k = 0; k < 5; k++) { int x = 2 + k * 3, h = 5 + c.r.nextInt(9); for (int j = 0; j < h; j++) { int s = (k - 2) * j / 6; c.set(x + s, 15 - j, Canvas.a(p[3])); c.set(x + 1 + s, 15 - j, Canvas.a(p[1])); if (j < h - 2) c.set(x - 1 + s, 15 - j, Canvas.a(p[4])); } } }).vento(0).som(Mat.CRISTAL).luz(lz[i][0] * 2 / 3, lz[i][1] * 2 / 3, lz[i][2] * 2 / 3).fam("broto"); }
        planta("capim_cristal", "Capim de Vidro", c -> Plants.capim(c, Pal.ramp(0xA8F0F8, 5, 0.2f), 12, 8)).luz(1, 3, 3); vege("flor_prisma", "Flor-Prisma", c -> { Plants.flor(c, 0xFFFFFF, 0xFFF0A0, 0); for (int y = 0; y < 10; y++) for (int x = 0; x < 16; x++) if (!c.vazio(x, y)) c.mix(x, y, Mth.hsv((x + y) / 14f, 0.8f, 1), 0.7f); }, 7, 7, 7);
        // Engrenária
        turfa("grama_cobre", "Relva de Pátina", Pal.ramp(0x5CAE94, 5, 0.25f), id("latonita"), false, tla).solta("latonita").som(Mat.METAL);
        bl("limalha", "Limalha de Ferro", c -> Paint.areia(c, Pal.ramp(0x8A8E96, 5, 0.25f)), 0.5f, Tool.PA, Mat.AREIA).gravidade = true; planta("capim_cobre", "Capim de Cobre", c -> Plants.capim(c, Pal.ramp(0xD88A5A, 5, 0.3f), 11, 7)).som(Mat.METAL); planta("flor_engrenagem", "Flor-Engrenagem", c -> { for (int y = 8; y < 16; y++) c.set(8, y, 0xFF8A6A30); c.set(7, 12, 0xFFB08A40); c.set(9, 13, 0xFFB08A40); Mach.engrenagem(c, 8, 5, 5, 7, 0xE0B050, 0x9A7430, 0xFFE090); }).som(Mat.METAL); planta("mola", "Mola Selvagem", c -> { for (int y = 3; y < 16; y++) { int x = 8 + Math.round(Mth.sin(y * 1.6f) * 3.4f); c.set(x, y, 0xFFC0C6D0); c.set(x + 1, y, 0xFF7A808C); } }).som(Mat.METAL);
        bl("chapa_bronze", "Chapa de Bronze", c -> Paint.chapas(c, Pal.ramp(0xC88E4A, 6, 0.25f), 0x5FAE95), 2.5f, Tool.PICARETA, Mat.METAL).f(Tool.PICARETA, 1); bl("chapa_ferro", "Chapa de Ferro", c -> Paint.chapas(c, Pal.ramp(0x9AA0AA, 6, 0.2f), 0xA86A48), 2.5f, Tool.PICARETA, Mat.METAL).f(Tool.PICARETA, 1);
        bl("bloco_engrenagem", "Bloco de Engrenagens", c -> { Paint.metal(c, Pal.ramp(0x4A3E2C, 5, 0.3f)); Mach.engrenagem(c, 5, 5, 5.5f, 8, 0xD0A048, 0x8A6A2E, 0xF8D888); Mach.engrenagem(c, 11.5f, 11, 4.6f, 7, 0xB8BEC8, 0x70767F, 0xE8ECF2); }, 2.5f, Tool.PICARETA, Mat.METAL).f(Tool.PICARETA, 1);
        bl("lampada_vapor", "Lâmpada de Vapor", c -> { Paint.metal(c, Pal.ramp(0x9A7434, 5, 0.3f)); c.rect(3, 3, 12, 12, 0xFF5A3E14); c.rect(4, 4, 11, 11, 0xFFFFD88A); c.disc(7.5f, 7.5f, 2.6f, 0xFFFFFBE8); c.line(8, 3, 8, 12, 0xFF9A7434); c.line(3, 8, 12, 8, 0xFF9A7434); }, 1f, 0, Mat.METAL).luz(15, 11, 6);
        // Micélia
        turfa("relva_micelia", "Relva Micélia", Pal.ramp(0x4A3AA8, 5, 0.3f), id("micelita"), false, tmi).solta("micelita").som(Mat.FUNGO).luz(1, 1, 3);
        String[] ch = {"ciano", "magenta", "ambar", "verde"}, cH = {"Ciano", "Magenta", "Âmbar", "Verde"}; int[] cx = {0x2ED0E0, 0xE04AC8, 0xF0A030, 0x5EE06A}; int[][] lx = {{2, 11, 12}, {12, 4, 11}, {13, 9, 2}, {4, 13, 5}};
        for (int i = 0; i < 4; i++) { final int cor = cx[i]; b("chapeu_" + ch[i], "Chapéu Luminoso " + cH[i]).tex(t("chapeu_" + ch[i], c -> { Paint.terracota(c, cor); for (int q = 0; q < 6; q++) c.disc(c.r.nextInt(16), c.r.nextInt(16), 1.2f, Canvas.a(Mth.mix(cor, 0xFFFFFF, 0.6f))); })).luz(lx[i][0], lx[i][1], lx[i][2]).d(0.3f).f(Tool.MACHADO, 0).som(Mat.FUNGO).aba(A_NATUREZA).salto = i == 1 ? 1.8f : 1f;
            vege("cogulume_" + ch[i], "Cogulume " + cH[i], c -> Plants.cogumelo(c, Pal.ramp(cor, 5, 0.3f), Pal.ramp(0xC8C0E0, 4, 0.12f), Mth.mix(cor, 0xFFFFFF, 0.7f)), lx[i][0] * 2 / 3, lx[i][1] * 2 / 3, lx[i][2] * 2 / 3).som(Mat.FUNGO); }
        planta("capim_esporo", "Capim de Esporos", c -> { Plants.capim(c, Pal.ramp(0x6A5AD0, 5, 0.3f), 12, 8); for (int i = 0; i < 4; i++) c.set(c.r.nextInt(16), c.r.range(3, 9), 0xFF9AFFE0); }); bl("esporoduto", "Bloco de Esporos", c -> Paint.poroso(c, Pal.ramp(0x7EE0B0, 5, 0.25f), 0x2A7A5A, 1f), 0.4f, 0, Mat.FUNGO).luz(3, 9, 6);
        reg(new Nature.Cipo("cipo_lume", "Cipó-Lume")).tex(t("cipo_lume", c -> { Plants.cipo(c, Pal.ramp(0x2A5A7A, 5, 0.3f)); for (int i = 0; i < 7; i++) { int x = c.r.nextInt(15), y = c.r.nextInt(15); c.set(x, y, 0xFFC0FFF0); c.set(x + 1, y + 1, 0xFF4AE0D0); } })).forma(new Shapes.Parede(1, true)).vazado(Block.RECORTE).semColisao().orient(Block.O_PAREDE).luz(3, 9, 9).d(0.2f).som(Mat.GRAMA).aba(A_NATUREZA);
        // Oníria
        turfa("relva_onirica", "Relva Onírica", Pal.ramp(0x9AE8C8, 5, 0.14f), id("sonholita"), false, tso).solta("sonholita");
        Block nu = bl("nuvem", "Nuvem", c -> Paint.neve(c, Pal.ramp(0xF4F6FF, 5, 0.05f)), 0.2f, 0, Mat.LA); nu.vazado(Block.TRANSLUCIDO); nu.opacidade = 1; nu.tex(t("nuvem", null)); nu.salto = 1.3f;
        Block ju = bl("jujuba_rosa", "Jujuba Rosa", c -> { Paint.vidro(c, 0xFF7AB0, 190); }, 0.2f, 0, Mat.GOSMA).vazado(Block.TRANSLUCIDO); ju.salto = 2.4f; Block jv = bl("jujuba_azul", "Jujuba Azul", c -> { Paint.vidro(c, 0x7AB8FF, 190); }, 0.2f, 0, Mat.GOSMA).vazado(Block.TRANSLUCIDO); jv.salto = 2.4f;
        bl("chocolate", "Bloco de Chocolate", c -> { Paint.concreto(c, 0x6A3E22); Paint.ladrilhos(c); }, 0.8f, Tool.PICARETA, Mat.TERRA); bl("biscoito", "Bloco de Biscoito", c -> { Paint.salpicado(c, Pal.ramp(0xD8A862, 5, 0.14f), new int[]{0x5A3218, 0x6A3E22}, 0.14f); }, 0.8f, 0, Mat.TERRA); bl("bengala", "Bengala Doce", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, ((x + y) & 7) < 4 ? 0xFFE8344A : 0xFFFAF4F2); }, 0.8f, Tool.PICARETA, Mat.VIDRO).orient(Block.O_EIXO);
        planta("pirulito", "Pirulito", c -> { for (int y = 8; y < 16; y++) c.set(8, y, 0xFFF4F0E8); for (int y = 0; y < 10; y++) for (int x = 3; x < 14; x++) { float dx = x - 8, dy = y - 4.5f, r = (float) Math.sqrt(dx * dx + dy * dy); if (r < 4.6f) c.set(x, y, Mth.sin((float) Math.atan2(dy, dx) * 2 + r * 1.6f) > 0 ? 0xFFFF6AA0 : 0xFFFFF4FA); } }); planta("capim_algodao", "Capim-Algodão", c -> { Plants.capim(c, Pal.ramp(0x8AE0C0, 5, 0.15f), 10, 7); for (int i = 0; i < 4; i++) c.disc(c.r.range(2, 13), c.r.range(4, 8), 1.4f, 0xFFFFE0F2); });
        vege("estrela_caida", "Estrela Caída", c -> Plants.flor(c, 0xFFF08A, 0xFFFFFF, 8), 12, 11, 6);
    }

    // ------------------------------------------------------------------ decoração
    private static void decoracao() {
        b("vidro", "Vidro").tex(t("vidro", c -> { Paint.vidro(c, 0xD8ECF2, 0); })).vazado(Block.RECORTE).d(0.3f).som(Mat.VIDRO).aba(A_DECOR).solta("").fam("vidro"); b("painel", "Vidraça").tex(t("vidro", null)).forma(Shapes.PAINEL).vazado(Block.RECORTE).d(0.3f).som(Mat.VIDRO).aba(A_DECOR).solta("").fam("painel");
        b("vidro_temperado", "Vidro Temperado").tex(t("vidro_temperado", c -> { Paint.vidro(c, 0xA8D0C8, 60); c.frame(1, 1, 14, 14, 0xFF7A8A90); })).vazado(Block.TRANSLUCIDO).d(4, 60).f(Tool.PICARETA, 1).som(Mat.VIDRO).aba(A_DECOR);
        int grd = t("grade_ferro", c -> { for (int i = 1; i < 16; i += 4) for (int y = 0; y < 16; y++) { c.set(i, y, 0xFF8A8F98); c.set(i + 1, y, 0xFF5A5E66); } for (int x = 0; x < 16; x++) { c.set(x, 0, 0xFF6A6E76); c.set(x, 15, 0xFF4A4E56); } }); b("grade_ferro", "Grade de Ferro").tex(grd).forma(Shapes.PAINEL).vazado(Block.RECORTE).d(4, 6).f(Tool.PICARETA, 1).som(Mat.METAL).aba(A_DECOR);
        final int[][] chamas = {{0xFFFFF2B0, 0xFFFFC84A, 0xFFFF8A20}, {0xFFE0FCFF, 0xFF6AE0F0, 0xFF2A9AC0}, {0xFFE8FFD8, 0xFF8AF06A, 0xFF3AA84A}};
        String[] tk = {"tocha", "tocha_almas", "tocha_esporo"}, tn = {"Tocha", "Tocha das Almas", "Tocha de Esporos"}; int[][] tl = {{14, 11, 6}, {5, 11, 13}, {6, 13, 6}};
        for (int i = 0; i < 3; i++) { final int[] ch = chamas[i]; reg(new Build.Tocha(tk[i], tn[i], false)).tex(t(tk[i], c -> { for (int y = 8; y < 16; y++) { c.set(7, y, 0xFF8A6438); c.set(8, y, 0xFF6A4A28); } c.set(7, 6, ch[0]); c.set(8, 6, ch[1]); c.set(7, 7, ch[1]); c.set(8, 7, ch[2]); })).forma(Shapes.TOCHA).vazado(Block.RECORTE).semColisao().orient(Block.O_PAREDE).luz(tl[i][0], tl[i][1], tl[i][2]).d(0).som(Mat.MADEIRA).aba(A_DECOR);
            reg(new Build.Lanterna(i == 0 ? "lanterna" : i == 1 ? "lanterna_almas" : "lanterna_esporo", i == 0 ? "Lanterna" : i == 1 ? "Lanterna das Almas" : "Lanterna de Esporos")).tex(t(tk[i] + "_lanterna", c -> { c.rect(1, 0, 6, 5, 0xFF4A4E58); c.frame(1, 0, 6, 5, 0xFF33363E); c.rect(2, 6, 7, 12, ch[1]); c.frame(2, 6, 7, 12, 0xFF3A3D46); c.rect(4, 8, 5, 11, ch[0]); c.rect(10, 6, 13, 7, 0xFF4A4E58); for (int y = 0; y < 6; y++) c.set(11 + (y & 1), y, 0xFF5A5E68); })).forma(Shapes.LANTERNA).vazado(Block.RECORTE).luz(15, tl[i][1] + 1, tl[i][2] + (i == 1 ? 2 : 1)).d(1.5f).f(Tool.PICARETA, 0).som(Mat.METAL).aba(A_DECOR); if (i > 0) get(i == 1 ? "lanterna_almas" : "lanterna_esporo").luz(tl[i][0] + 1, tl[i][1] + 1, tl[i][2] + 1); }
        b("escada_mao", "Escada de Mão").tex(t("escada_mao", c -> { for (int y = 0; y < 16; y++) { c.set(2, y, 0xFF9A7444); c.set(3, y, 0xFF7A5830); c.set(12, y, 0xFF9A7444); c.set(13, y, 0xFF7A5830); } for (int k = 0; k < 4; k++) for (int x = 1; x < 15; x++) { c.set(x, 1 + k * 4, 0xFFB08A54); c.set(x, 2 + k * 4, 0xFF7A5830); } })).forma(new Shapes.Parede(3, false)).vazado(Block.RECORTE).orient(Block.O_PAREDE).d(0.4f).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_DECOR).comb(300).escalavel = true;
        b("andaime", "Andaime").tex(t("andaime_topo", c -> { c.frame(0, 0, 15, 15, 0xFFD0B070); c.line(0, 0, 15, 15, 0xFFB89858); c.line(15, 0, 0, 15, 0xFFB89858); }), t("andaime_topo", null), t("andaime_lado", c -> { for (int y = 0; y < 16; y++) { c.rect(0, y, 1, y, 0xFFD0B070); c.rect(14, y, 15, y, 0xFFB89858); } c.rect(0, 0, 15, 1, 0xFFD8BA7A); c.rect(0, 14, 15, 15, 0xFFA88848); })).vazado(Block.RECORTE).semColisao().d(0.1f).som(Mat.MADEIRA).aba(A_DECOR).comb(50).escalavel = true;
        b("feno", "Fardo de Feno").tex(t("feno_topo", c -> Paint.aneis(c, Pal.ramp(0xC8A030, 5, 0.2f), Pal.ramp(0xD8B440, 5, 0.2f))), t("feno_topo", null), t("feno", c -> { Paint.camadas(c, Pal.ramp(0xD0AC38, 5, 0.22f), 0.3f); for (int x = 0; x < 16; x++) { c.set(x, 3, 0xFFA83A24); c.set(x, 12, 0xFFA83A24); } })).orient(Block.O_EIXO).d(0.5f).f(Tool.ENXADA, 0).som(Mat.GRAMA).aba(A_DECOR).fogo();
        Block gs = b("bloco_gosma", "Bloco de Gosma").tex(t("bloco_gosma", c -> { c.fill(0xB47AC860); c.frame(0, 0, 15, 15, 0xFF5AA848); c.rect(4, 4, 11, 11, 0xD064B84E); })).vazado(Block.TRANSLUCIDO).d(0).som(Mat.GOSMA).aba(A_DECOR); gs.salto = 3f; gs.atrito = 0.8f;
        Block ml = b("bloco_mel", "Bloco de Mel").tex(t("bloco_mel", c -> { c.fill(0xC8F0A020); c.frame(0, 0, 15, 15, 0xFFD88410); c.rect(3, 3, 12, 12, 0xD8FFBE3A); })).vazado(Block.TRANSLUCIDO).d(0).som(Mat.GOSMA).aba(A_DECOR); ml.velocidade = 0.4f; ml.salto = 0.5f;
        b("tijolos", "Tijolos").tex(t("tijolos", c -> { Paint.terracota(c, 0xA2523E); Paint.tijolos(c); })).d(2, 6).f(Tool.PICARETA, 1).aba(A_DECOR); reg(new Build.Escada("tijolos_escada", "Escada de Tijolos")).tex(t("tijolos", null)).d(2, 6).f(Tool.PICARETA, 1).aba(A_DECOR); reg(new Build.Laje("tijolos_laje", "Laje de Tijolos")).tex(t("tijolos", null)).d(2, 6).f(Tool.PICARETA, 1).aba(A_DECOR); b("tijolos_muro", "Muro de Tijolos").tex(t("tijolos", null)).forma(Shapes.MURO).opac(0).d(2, 6).f(Tool.PICARETA, 1).aba(A_DECOR);
        b("terracota", "Terracota").tex(t("terracota", c -> Paint.terracota(c, 0x9A5E44))).d(1.25f, 4.2f).f(Tool.PICARETA, 1).aba(A_DECOR); b("palha", "Telhado de Palha").tex(t("palha", c -> Paint.camadas(c, Pal.ramp(0xB89A50, 6, 0.25f), 0.25f))).d(0.5f).f(Tool.ENXADA, 0).som(Mat.GRAMA).aba(A_DECOR).fogo(); reg(new Build.Escada("palha_escada", "Escada de Palha")).tex(t("palha", null)).d(0.5f).som(Mat.GRAMA).aba(A_DECOR).fogo(); reg(new Build.Laje("palha_laje", "Laje de Palha")).tex(t("palha", null)).d(0.5f).som(Mat.GRAMA).aba(A_DECOR).fogo();
        int[] tel = {0xA8432E, 0x3E5A7A, 0x4A6A3A, 0x3A3A42}; String[] tk2 = {"telha_vermelha", "telha_azul", "telha_verde", "telha_escura"}, tn2 = {"Telha Vermelha", "Telha Azul", "Telha Verde", "Telha Escura"};
        for (int i = 0; i < 4; i++) { final int cor = tel[i]; int tt = t(tk2[i], c -> { int[] p = Pal.ramp(cor, 5, 0.28f); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { int l = y >> 2, u = (x + (l & 1) * 2) & 3, v = y & 3; c.set(x, y, Canvas.a(Pal.at(p, Mth.clamp(0.75f - v * 0.17f - (u == 3 ? 0.3f : 0) + (c.vn(x >> 2, l, 1, 1) - 0.5f) * 0.3f, 0, 0.999f)))); } });
            b(tk2[i], tn2[i]).tex(tt).d(1.5f, 5).f(Tool.PICARETA, 1).aba(A_DECOR).fam("telha"); reg(new Build.Escada(tk2[i] + "_escada", "Escada de " + tn2[i])).tex(tt).d(1.5f, 5).f(Tool.PICARETA, 1).aba(A_DECOR); reg(new Build.Laje(tk2[i] + "_laje", "Laje de " + tn2[i])).tex(tt).d(1.5f, 5).f(Tool.PICARETA, 1).aba(A_DECOR); }
        b("portao_ferro_grade", "Bloco de Correntes").tex(t("correntes", c -> { for (int k = 0; k < 4; k++) for (int y = 0; y < 16; y++) { int x = 1 + k * 4; c.set(x + ((y >> 1) & 1), y, 0xFF6A6E78); c.set(x + 1 - ((y >> 1) & 1) + 1, y, 0xFF3A3D46); } })).vazado(Block.RECORTE).d(3, 6).f(Tool.PICARETA, 1).som(Mat.METAL).aba(A_DECOR);
        for (int i = 0; i < 24; i++) { final int s = i; Block q = b("quadro_" + i, "Quadro Semente nº " + (i + 1)).tex(t("quadro_" + i, c -> quadro(c, s)), t("quadro_fundo", c -> Paint.tabuas(c, Pal.ramp(0x7A5A34, 5, 0.2f))), t("quadro_" + i, null)).forma(new Shapes.Parede(1, false)).vazado(Block.RECORTE).semColisao().orient(Block.O_PAREDE).d(0.3f).som(Mat.MADEIRA).aba(A_DECOR).fam("quadro"); q.dica = "Pintura gerada pela semente " + (i + 1); }
        b("vaso", "Vaso de Barro").tex(t("vaso", c -> Paint.terracota(c, 0xA8583C))).forma(new Shapes.Caixas(Shapes.cx(4, 0, 4, 12, 2, 12), Shapes.cx(3, 2, 3, 13, 10, 13), Shapes.cx(5, 10, 5, 11, 12, 11), Shapes.cx(4, 12, 4, 12, 14, 12))).opac(0).d(0.3f).som(Mat.VIDRO).aba(A_DECOR).fam("jarro");
        b("estatua_capivara", "Estátua de Capivara").tex(t("marmore", null)).forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 2, 14), Shapes.cx(5, 2, 5, 11, 8, 13), Shapes.cx(5.5f, 5, 1.5f, 10.5f, 10, 6), Shapes.cx(5.5f, 10, 4, 7, 11, 5), Shapes.cx(9, 10, 4, 10.5f, 11, 5))).orient(Block.O_FRENTE4).opac(0).d(1.5f).f(Tool.PICARETA, 1).aba(A_DECOR);
        b("boneco_espantalho", "Espantalho").tex(t("feno", null), t("feno", null), t("feno", null)).forma(new Shapes.Caixas(Shapes.cx(7, 0, 7, 9, 16, 9), Shapes.cx(1, 9, 7, 15, 11, 9), Shapes.cx(4, 6, 5, 12, 14, 11))).orient(Block.O_FRENTE4).opac(0).d(0.6f).som(Mat.GRAMA).aba(A_DECOR);
        b("mesa", "Mesa de Madeira").tex(t("carvalho_tabuas", null)).forma(new Shapes.Caixas(Shapes.cx(0, 13, 0, 16, 16, 16), Shapes.cx(1, 0, 1, 4, 13, 4), Shapes.cx(12, 0, 1, 15, 13, 4), Shapes.cx(1, 0, 12, 4, 13, 15), Shapes.cx(12, 0, 12, 15, 13, 15))).opac(0).d(1).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_DECOR).comb(200);
        reg(new Build.Cadeira("cadeira", "Cadeira de Madeira")).tex(t("carvalho_tabuas", null)).forma(new Shapes.Caixas(Shapes.cx(2, 7, 2, 14, 9, 14), Shapes.cx(2, 0, 2, 4, 7, 4), Shapes.cx(12, 0, 2, 14, 7, 4), Shapes.cx(2, 0, 12, 4, 7, 14), Shapes.cx(12, 0, 12, 14, 7, 14), Shapes.cx(2, 9, 12, 14, 20, 14))).orient(Block.O_FRENTE4).opac(0).d(1).f(Tool.MACHADO, 0).som(Mat.MADEIRA).aba(A_DECOR).comb(200);
    }

    /** Quadro procedural: composição escolhida pela semente. */
    private static void quadro(Canvas c, int s) {
        float h = c.r.nextFloat(); int ceu = Mth.hsv(h, 0.45f, 0.9f), ceu2 = Mth.hsv(h + 0.08f, 0.6f, 0.65f), chao = Mth.hsv(h + 0.4f + c.r.nextFloat() * 0.2f, 0.5f, 0.45f), sol = Mth.hsv(h + 0.5f, 0.3f, 1);
        int tipo = s % 4;
        for (int y = 1; y < 15; y++) for (int x = 1; x < 15; x++) {
            int k = Mth.mix(ceu2, ceu, y / 14f);
            if (tipo == 0 && y > 9 + Mth.sin(x * 0.6f + s) * 1.8f) k = Mth.shade(chao, 1.15f - (y - 9) * 0.07f);
            if (tipo == 1) { int m = (int) (10 - Math.abs(x - 4 - s % 7) * 0.9f), m2 = (int) (12 - Math.abs(x - 10) * 0.8f); if (15 - y < m) k = Mth.shade(chao, y < 16 - m + 2 ? 1.7f : 1f); if (15 - y < m2 - 4) k = Mth.shade(chao, 0.7f); }
            if (tipo == 2) k = Mth.hsv(h + c.vn(x, y, 4, 1) * 0.5f, 0.6f, 0.4f + c.vn(x, y, 2, 2) * 0.6f);
            if (tipo == 3) { boolean a = ((x * (1 + s % 3) + y * (1 + s / 4 % 3)) / 4 & 1) == 0, q = Mth.sq(x - 7.5f) + Mth.sq(y - 7.5f) < 18; k = a ^ q ? ceu : chao; }
            c.set(x, y, Canvas.a(k));
        }
        if (tipo < 2) c.disc(4 + s % 8, 4, 1.7f, Canvas.a(sol));
        c.frame(0, 0, 15, 15, 0xFF6A4A26); for (int i = 0; i < 16; i++) c.set(i, 0, 0xFF9A7240);
    }

    // ------------------------------------------------------------------ consultas usadas pelas formas
    public static boolean ligaFio(Block b, int meta, int lado) { return b.ligaFio(null, 0, 0, 0, meta, lado); }

    /** Canos, cabos e talos: este bloco se liga ao vizinho em d? */
    public static boolean conecta(BlockView w, Block b, int x, int y, int z, int d) {
        int X = x + Dir.X[d], Y = y + Dir.Y[d], Z = z + Dir.Z[d]; Block v = ALL[w.id(X, Y, Z)];
        if (b instanceof Ligavel) return ((Ligavel) b).liga(w, x, y, z, d, v, X, Y, Z);
        return v == b || (d == 0 && v.cheio && v.solido);
    }

    /** Desenha o colar onde o cano encosta numa máquina. */
    public static boolean pontaMaquina(BlockView w, Block b, int x, int y, int z, int d) { Block v = ALL[w.id(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d])]; return b instanceof Ligavel && v.getClass() != b.getClass(); }

    /** Bloco que decide com quem se conecta (canos, cabos, dutos). */
    public interface Ligavel { boolean liga(BlockView w, int x, int y, int z, int d, Block viz, int vx, int vy, int vz); }

    // ------------------------------------------------------------------ início
    private static boolean pronto;

    /** Blocos naturais viram e espelham a textura conforme o lugar, para não formar listras repetidas. */
    private static void variar() {
        String livres = " granito diorito andesito tufo rocha_ignea pedra_vazia micelita lunarito latonita cristalito quartzito prismita sonholita "; for (Rocha r : ROCHAS) { Block b = get(r.key); if (b.orient == Block.O_NADA) b.varia = livres.contains(" " + r.key + " ") ? 2 : 1; }
        for (Block b : MAPA.values()) { String f = b.familia; if (b.shape != Shapes.CUBO || b.orient != Block.O_NADA) continue; if (f.equals("solo") || f.equals("areia") || f.equals("turfa") || f.equals("folhas")) b.varia = 2; else if (f.equals("minerio")) b.varia = 1; }
        for (String k : new String[]{"cascalho", "argila", "neve", "lama", "musgo", "lava", "terra", "gelo", "pedregulho"}) { Block b = MAPA.get(k); if (b != null) b.varia = 2; }
    }
    public static synchronized void init() {
        if (pronto) return;
        pronto = true;
        AR = b("ar", "Ar").vazado(0).semColisao().d(0).solta(""); AR.substituivel = true; AR.forma(new Shapes.Animado(0, 0, 0, 0, 0, 0));
        rochas(); madeiras(); cores(); minerios(); natureza(); cultivos(); dimensoes(); decoracao();
        Stations.registrar();
        Exposicao.registrar();
        com.triolevelup.sementerra.auto.AutoBlocks.registrar();
        variar(); for (int i = 0; i < MAX; i++) { if (ALL[i] == null) ALL[i] = AR; escuro[i] = ALL[i].opaco && ALL[i].cheio; }
    }
}
