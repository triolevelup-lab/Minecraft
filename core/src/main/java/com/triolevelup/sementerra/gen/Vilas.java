package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Exposicao;
import com.triolevelup.sementerra.block.Quadros;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import java.util.ArrayList;
import java.util.List;

/** Vilas: seis estilos (conforme o bioma) e seis tamanhos, do acampamento à metrópole com muralha e castelo. */
final class Vilas {
    private Vilas() {}
    static final String[] TAMANHOS = {"Acampamento", "Aldeia", "Vila", "Vila Grande", "Cidade", "Metrópole"};
    private static final int[] RAIO = {15, 28, 40, 54, 70, 94}, PREDIOS = {5, 8, 14, 24, 38, 62};
    static int raio(int t) { return RAIO[t]; }
    static int tamanho(Gerador g, int x, int z) { float q = new Rng(g.seed, x, z, 606).nextFloat(); return q < 0.13f ? 0 : q < 0.36f ? 1 : q < 0.62f ? 2 : q < 0.81f ? 3 : q < 0.93f ? 4 : 5; }

    static final class Estilo {
        String nome; Block par, par2, quina, base, piso, esc, teto, laje, porta, cerca, portao, vidro, rua, tij, tijE, tijL, tijM, luz; boolean plano, palafita, ingreme; String cor, mad;
        Estilo(String n, String mad, String par, String par2, String base, String piso, String tel, String rua, String tij, String cor) {
            nome = n; this.mad = mad; this.par = Blocks.get(par); this.par2 = Blocks.get(par2); quina = Blocks.get(mad + "_tronco"); this.base = Blocks.get(base); this.piso = Blocks.get(piso); esc = Blocks.get(tel + "_escada"); teto = Blocks.get(Blocks.achar(tel) != null ? tel : tel + "_tabuas"); laje = Blocks.get(tel + "_laje"); porta = Blocks.get(mad + "_porta"); cerca = Blocks.get(mad + "_cerca"); portao = Blocks.get(mad + "_portao"); vidro = Blocks.get("painel"); this.rua = Blocks.get(rua); this.tij = Blocks.get(tij); tijE = Blocks.get(tij + "_escada"); tijL = Blocks.get(tij + "_laje"); tijM = Blocks.get(tij + "_muro"); luz = Blocks.get("lanterna"); this.cor = cor;
        }
        Estilo plano() { plano = true; return this; } Estilo palafita() { palafita = true; return this; } Estilo ingreme() { ingreme = true; return this; }
    }
    private static Estilo[] ES;
    private static synchronized Estilo[] estilos() {
        if (ES == null) ES = new Estilo[]{
            new Estilo("Planície", "carvalho", "carvalho_tabuas", "tijolos", "pedregulho", "carvalho_tabuas", "telha_vermelha", "caminho", "pedra_tijolos", "vermelho"),
            new Estilo("Deserto", "acacia", "arenito_polida", "terracota_branco", "arenito", "arenito_ladrilhos", "arenito", "arenito_vermelho_polida", "arenito_tijolos", "laranja").plano(),
            new Estilo("Nevada", "pinheiro", "pinheiro_tabuas", "carvalho_escuro_tabuas", "pedregulho", "pinheiro_tabuas", "telha_azul", "cascalho", "ardosia_tijolos", "azul").ingreme(),
            new Estilo("Palafita", "jatoba", "jatoba_tabuas", "bambu", "mangue_tabuas", "jatoba_tabuas", "palha", "mangue_tabuas", "tufo_tijolos", "verde").palafita(),
            new Estilo("Savana", "acacia", "terracota_laranja", "terracota_amarelo", "granito", "acacia_tabuas", "palha", "caminho", "granito_tijolos", "amarelo"),
            new Estilo("Oriental", "cerejeira", "concreto_branco", "cerejeira_tabuas", "andesito", "cerejeira_tabuas", "telha_escura", "andesito_polida", "marmore_tijolos", "rosa")};
        return ES;
    }
    static int estilo(int b) {
        if (b == Biome.DESERTO || b == Biome.MESA || b == Biome.CAATINGA) return 1; if (b == Biome.TAIGA || b == Biome.TAIGA_NEVADA || b == Biome.TUNDRA || b == Biome.ARAUCARIAS || b == Biome.PRAIA_NEVADA) return 2;
        if (b == Biome.PANTANAL || b == Biome.PANTANO || b == Biome.MANGUE || b == Biome.SELVA || b == Biome.BAMBUZAL) return 3; if (b == Biome.SAVANA || b == Biome.CERRADO) return 4; if (b == Biome.CEREJEIRAS || b == Biome.LAVANDA) return 5; return 0;
    }
    static boolean serve(Gerador g, int x, int z, Gerador.Col c, Rng r) {
        int b = c.bioma; if (c.alt < Gerador.MAR - 1 || c.alt > 104 || c.rio > 0.35f || b == Biome.PICOS || b == Biome.VULCAO || b == Biome.COGUMELOS || b == Biome.PRAIA || b == Biome.COSTA_ROCHOSA || b == Biome.RIO || b == Biome.RIO_GELADO || b == Biome.PRAIA_NEVADA || b <= Biome.RECIFE) return false;
        int t = tamanho(g, x, z), R = RAIO[t]; float mn = c.alt, mx = c.alt; int agua = 0; Gerador.Col q = new Gerador.Col(); for (int i = 0; i < 16; i++) { float a = i * Mth.TAU / 8, d = i < 8 ? R * 0.55f : R * 1.05f; g.crua(x + (int) (Mth.cos(a) * d), z + (int) (Mth.sin(a) * d), q); mn = Math.min(mn, q.alt); mx = Math.max(mx, q.alt); if (q.alt < Gerador.MAR - 3 || q.rio > 0.5f) agua++; } return mx - mn < 15 + t * 3 && agua <= 1 + t / 3;
    }

    private static final String[] N1 = {"Pedra", "Rio", "Monte", "Campo", "Serra", "Porto", "Vale", "Lagoa", "Morro", "Barra", "Ponte", "Arraial", "Poço", "Mata"}, N2 = {"Dourado", "do Ipê", "Claro", "Alto", "das Araras", "do Cedro", "Velho", "Formoso", "da Onça", "do Boi", "das Flores", "do Sol", "da Lua", "do Tatu", "Encantado", "do Jacaré", "dos Ventos", "da Mandioca", "do Saci", "Azul"};

    /** Nome de lugar com a concordância certa: "Rio Dourado", mas "Lagoa Dourada". */
    static String lugar(Rng r) { String a = r.pick(N1), b = r.pick(N2); if (b.endsWith("o") && b.indexOf(' ') < 0 && (a.endsWith("a") || a.equals("Ponte"))) b = b.substring(0, b.length() - 1) + "a"; return a + " " + b; }

    // ------------------------------------------------------------------ peças
    /** Prédio: tipo + tamanho + lado da frente. */
    private abstract static class Predio extends Estrutura.Peca {
        final Gerador g; final Estilo e; int X, Y, Z, k, w, d; Predio(Gerador g, Estilo e, int w, int d) { this.g = g; this.e = e; this.w = w; this.d = d; }
        Predio em(int X, int Y, int Z, int k) { this.X = X; this.Y = Y; this.Z = Z; this.k = k; boolean i = (k & 1) != 0; caixa(X, Y - 6, Z, X + (i ? d : w) - 1, Y + 26, Z + (i ? w : d) - 1); return this; }
        abstract void obra(Mestre m);
        @Override void fazer(Obra o, Rng r) { obra(new Mestre(o, X, Y, Z, k, w, d, r)); }
    }

    /** Casca comum: fundação, chão, paredes, quinas, telhado. y local 0 = piso. */
    private static void casca(Mestre m, Estilo e, int w, int d, int h, Block par, boolean cumX) {
        m.ar(0, 1, 0, w - 1, h + 7, d - 1); if (e.palafita) m.estacas(1, 1, w - 2, d - 2, -1, Mestre.b(e.mad + "_tronco")); else m.base(1, 1, w - 2, d - 2, -1, e.base);
        m.cx(1, 0, 1, w - 2, 0, d - 2, e.piso); m.paredes(1, 1, 1, w - 2, h, d - 2, par); if (!e.plano) m.quinas(1, e.palafita ? 0 : 1, 1, w - 2, h, d - 2, e.quina); if (!e.palafita) m.paredes(1, 0, 1, w - 2, 0, d - 2, e.base);
        if (e.plano) { m.cx(1, h + 1, 1, w - 2, h + 1, d - 2, e.teto); m.paredes(1, h + 2, 1, w - 2, h + 2, d - 2, e.laje); m.quinas(1, h + 2, 1, w - 2, h + 2, d - 2, e.par); } else { m.cx(2, h + 1, 2, w - 3, h + 1, d - 3, Blocks.AR); m.telhado(0, 0, w - 1, d - 1, h, cumX, e.esc, e.teto, par, e.ingreme); }
    }
    private static void janela(Mestre m, Estilo e, int x, int y, int z) { m.p(x, y, z, e.vidro); }
    private static final String[] TABUAS_COR = {"vermelho", "azul", "amarelo", "verde", "roxo", "laranja", "ciano", "branco"};

    private static Predio casa(Gerador g, Estilo e, final int tam, final String prof) {
        final int w = tam == 0 ? 7 : tam == 1 ? 9 : 11, d = tam == 0 ? 7 : tam == 1 ? 9 : 10;
        return new Predio(g, e, w, d) { @Override void obra(Mestre m) {
            int h = 3, c = w / 2; Block par = m.r.nextInt(3) == 0 ? e.par2 : e.par; boolean andar = tam == 2; if (andar) h = 7; String cor = m.r.pick(TABUAS_COR); casca(m, e, w, d, h, par, w >= d);
            m.porta(c, 1, d - 2, Mestre.S, e.porta); m.p(c, 0, d - 1, e.laje, 0); if (!e.palafita) m.base(c, d - 1, c, d - 1, -1, e.base); for (int i = 0; i <= (andar ? 1 : 0); i++) { int y = 2 + i * 4; janela(m, e, c - 2, y, d - 2); janela(m, e, c + 2, y, d - 2); janela(m, e, 1, y, d / 2); janela(m, e, w - 2, y, d / 2); janela(m, e, c, y, 1); if (i == 1) janela(m, e, c, y, d - 2); }
            m.cama(2, 1, 2, Mestre.S, cor); m.p(w - 3, 1, 2, "bau", Mestre.S); if (m.r.nextInt(2) == 0) m.bau(w - 3, 1, 2, Mestre.S, "vila_casa"); m.p(3, 1, 2, "bancada"); m.p(w - 3, 1, d - 3, m.r.nextInt(3) == 0 ? "fornalha" : "barril", Mestre.N); m.tocha(c, 3, 2, Mestre.S); m.p(c - 1 < 3 ? 3 : c - 1, 1, d / 2 + 1, "tapete_" + cor); m.p(c, 1, d / 2 + 1, "tapete_" + cor); m.p(c - 1, 3, d - 1, "tocha", Mestre.S);
            if (tam > 0) { m.p(w - 3, 1, d / 2, "mesa"); m.p(w - 4, 1, d / 2, "cadeira", Mestre.L); m.p(2, 1, d - 3, m.r.nextBoolean() ? "vaso" : e.mad + "_estante"); m.p(w - 3, 2, 2, Blocks.AR); }
            if (andar) { m.cx(2, 4, 2, w - 3, 4, d - 3, e.piso); for (int i = 0; i < 4; i++) { m.p(2, 1 + i, d - 3 - 1, Blocks.AR); m.p(2 + i, 1 + i, d - 3, Mestre.b(e.mad + "_escada"), 3); m.p(2 + i, 4, d - 3, i == 3 ? Mestre.b(e.mad + "_escada") : Blocks.AR, i == 3 ? 3 : 0); } m.cama(w - 3, 5, 2, Mestre.S, m.r.pick(TABUAS_COR)); m.p(3, 5, 2, e.mad + "_estante"); m.p(4, 5, 2, e.mad + "_estante"); m.p(2, 5, 2, "barril", 1); m.tocha(c, 7, 2, Mestre.S); if (m.r.nextInt(2) == 0) m.bau(w - 3, 5, d - 3, Mestre.N, "vila_casa"); }
            if (!e.plano && !e.palafita && m.r.nextInt(3) > 0) { Block ch = Blocks.get(e.tij.key); for (int y = 1; y <= h + 5; y++) m.p(w - 2, y, 2, ch); m.p(w - 2, h + 6, 2, e.tijM); m.p(w - 3, 1, 2, "fornalha", Mestre.O); }
            m.morador(prof, c, 1, d / 2, 22); if (tam > 0 && m.r.nextInt(2) == 0) m.morador("", c, 1, d / 2, 22);
            if (tam == 0) { if (m.r.nextInt(3) == 0) m.quadro(2, 3, 2, Mestre.L, 1, 2); } else for (int i = 0; i <= (andar ? 1 : 0); i++) { if (m.r.nextInt(3) > 0) m.quadro(2, 3 + i * 4, 3, Mestre.L, 2, 2); if (m.r.nextInt(3) > 0) m.quadro(w - 3, 3 + i * 4, d - 4, Mestre.O, 2, 2); }
        } };
    }
    private static Predio fazenda(Gerador g, Estilo e, final boolean grande) {
        return new Predio(g, e, grande ? 13 : 9, 9) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, w - 1, 4, d - 1); m.base(0, 0, w - 1, d - 1, 0, e.plano ? e.base : Blocks.TERRA); m.paredes(0, 0, 0, w - 1, 0, d - 1, e.quina); String[] cl = {"trigo", "cenoura", "batata", "milho", "mandioca", "tomate", "feijao", "algodao", "abacaxi", "morango", "cafe", "beterraba"}; String c = null;
            for (int x = 1; x < w - 1; x++) { boolean ag = x % 4 == 0 && w > 5 || x == w / 2 && !grande; if (x % 4 == 1 || c == null) c = m.r.pick(cl); for (int z = 1; z < d - 1; z++) { if (ag) { m.p(x, 0, z, Blocks.AGUA); m.p(x, -1, z, Blocks.TERRA); } else { m.p(x, 0, z, Blocks.TERRA_ARADA, 7); m.p(x, 1, z, "cultivo_" + c, Math.min(7, 2 + m.r.nextInt(6))); } } }
            m.p(0, 1, 0, e.cerca); m.p(0, 2, 0, "tocha", 1); m.p(w - 1, 1, d - 1, e.cerca); m.p(w - 1, 2, d - 1, "tocha", 1); if (m.r.nextInt(2) == 0) m.p(w / 2, 1, 0, "boneco_espantalho", Mestre.S); m.morador("fazendeiro", 1, 1, d - 1, 16);
        } };
    }
    private static Predio curral(Gerador g, Estilo e) {
        return new Predio(g, e, 11, 11) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, w - 1, 6, d - 1); m.base(0, 0, w - 1, d - 1, 0, e.plano ? Blocks.AREIA : e.palafita ? e.base : Blocks.GRAMA); m.paredes(0, 1, 0, w - 1, 1, d - 1, e.cerca); m.p(w / 2, 1, d - 1, e.portao, 2); for (int i = 0; i < 4; i++) { m.cx(1, 1, 1, 1, 3, 1, e.quina); m.cx(w - 2, 1, 1, w - 2, 3, 1, e.quina); m.cx(1, 1, 4, 1, 3, 4, e.quina); m.cx(w - 2, 1, 4, w - 2, 3, 4, e.quina); } m.cx(0, 4, 0, w - 1, 4, 5, e.laje); m.cx(2, 1, 1, 4, 1, 1, "feno"); m.p(2, 2, 1, "feno"); m.p(w - 3, 1, 1, "caldeirao"); m.p(w / 2, 3, 1, "lanterna", 1);
            String[] a = m.r.pick(new String[][]{{"vaca", "vaca", "vaca"}, {"ovelha", "ovelha", "cabra"}, {"cavalo", "cavalo", "burro"}, {"porco", "porco", "porco"}, {"galinha", "galinha", "pato"}, {"capivara", "capivara", "capivara"}}); for (int i = 0; i < a.length + m.r.nextInt(2); i++) m.fixo(a[i % a.length], 2 + m.r.nextInt(7), 1, 5 + m.r.nextInt(4), 0); m.morador("acougueiro", w / 2, 1, d - 2, 18);
        } };
    }
    /** Letreiro de cada oficina: o nome e o que se faz ali. */
    private static final String[][] LOJAS = {{"ferreiro", "FERRARIA", "ferramentas"}, {"padeiro", "PADARIA", "pão quentinho"}, {"pescador", "PEIXARIA", "pesca do dia"}, {"acougueiro", "AÇOUGUE", "cortes da roça"}, {"espadeiro", "ESPADAS", "fio garantido"}, {"armeiro", "ARMADURAS", "sob medida"}, {"bibliotecario", "LIVRARIA", "livros e feitiços"}, {"alquimista", "POÇÕES", "beba com calma"}, {"pedreiro", "PEDREIRO", "muros que duram"}, {"engenheiro", "ENGENHOCAS", "gira, liga, anda"}, {"joalheiro", "JOALHERIA", "pedras raras"}, {"tecelao", "TECIDOS", "lã de toda cor"}, {"lenhador", "MADEIREIRA", "tábuas e lenha"}, {"cartografo", "MAPAS", "não se perca"}, {"geneticista", "LABORATÓRIO", "DNA e mutações"}};
    private static ItemStack[] traje(Rng r, String[] mat) { String a = r.pick(mat); return new ItemStack[]{ItemStack.of("botas_" + a), ItemStack.of("calca_" + a), ItemStack.of("peitoral_" + a), ItemStack.of("elmo_" + a)}; }
    /** O que fica exposto na parede do fundo de cada loja. */
    private static void vitrine(Mestre m, String prof) {
        switch (prof) {
            case "espadeiro": for (int i = 0; i < 5; i++) m.moldura(2 + i, 3, 2, Mestre.S, i == 2 ? "moldura_luminosa" : "moldura", ItemStack.of("espada_" + m.r.pick(i == 2 ? new String[]{"ferro", "ouro", "prata"} : new String[]{"pedra", "silex", "osso", "cobre", "bronze", "ferro"}))); break;
            case "armeiro": for (int i = 0; i < 2; i++) m.suporte(5 + i, 1, 2, Mestre.S, m.r.nextInt(4), traje(m.r, new String[]{"couro", "cobre", "ferro", "ouro"})); m.moldura(3, 3, 2, Mestre.S, "moldura", ItemStack.of("escudo_ferro")); break;
            case "ferreiro": m.moldura(2, 3, 2, Mestre.S, "moldura", ItemStack.of("picareta_ferro")); m.moldura(4, 3, 2, Mestre.S, "moldura", ItemStack.of("machado_ferro")); m.moldura(6, 3, 2, Mestre.S, "moldura", ItemStack.of("pa_ferro")); break;
            case "joalheiro": m.moldura(2, 3, 2, Mestre.S, "moldura_luminosa", ItemStack.of("ametista")); m.moldura(4, 3, 2, Mestre.S, "moldura_luminosa", ItemStack.of(m.r.pick(new String[]{"rubi", "safira", "topazio"}))); m.moldura(6, 3, 2, Mestre.S, "moldura_luminosa", ItemStack.of("topazio")); break;
            case "pescador": m.moldura(3, 3, 2, Mestre.S, "moldura", ItemStack.of("pirarucu")); m.moldura(5, 3, 2, Mestre.S, "moldura", ItemStack.of("tucunare")); break;
            case "engenheiro": m.moldura(2, 3, 2, Mestre.S, "moldura", ItemStack.of("engrenagem_madeira")); m.moldura(4, 3, 2, Mestre.S, "moldura", ItemStack.of("engrenagem_ferro")); m.moldura(6, 3, 2, Mestre.S, "moldura", ItemStack.of("engrenagem_latao")); break;
            case "padeiro": m.moldura(5, 3, 2, Mestre.S, "moldura", ItemStack.of("pao")); m.quadro(2, 3, 2, Mestre.S, 1, 1); break;
            case "cartografo": m.quadro(3, 4, 2, Mestre.S, Quadros.de("mapa")); break;
            case "bibliotecario": m.quadro(3, 4, 2, Mestre.S, 3, 2); break;
            case "tecelao": case "lenhador": case "alquimista": m.quadro(3, 3, 2, Mestre.S, 2, 1); break;
            default: break;
        }
    }
    private static final String[] TAVERNAS = {"do Tucano", "da Capivara", "do Jacaré", "da Onça", "do Saci", "do Boto", "da Arara", "do Tatu", "da Coruja", "do Ipê"};
    /** Placa com o nome do lugar, virada para quem chega. */
    private static Predio entrada(Gerador g, Estilo e, final int dir, final String... l) { return new Predio(g, e, 1, 1) { @Override void obra(Mestre m) { if (e.palafita) m.estacas(0, 0, 0, 0, 0, e.quina); m.placa(0, 1, 0, dir, Exposicao.PE, e.mad, -1, l); } }; }

    /** Oficinas: uma sala com equipamento e um dono. */
    private static Predio oficina(Gerador g, Estilo e, final String prof) {
        return new Predio(g, e, 9, 10) { @Override void obra(Mestre m) {
            int h = 4, c = 4; casca(m, e, w, d, h, e.par2, false); m.porta(c, 1, d - 2, Mestre.S, e.porta); m.p(c, 0, d - 1, e.laje); for (int z = 3; z < d - 3; z += 3) { janela(m, e, 1, 2, z); janela(m, e, w - 2, 2, z); } janela(m, e, 2, 2, d - 2); janela(m, e, 6, 2, d - 2); m.tocha(c, 4, 2, Mestre.S); m.tocha(c, 4, d - 3, Mestre.N); m.p(c - 1, 3, d - 1, "tocha", Mestre.S); m.p(c + 1, 3, d - 1, "tocha", Mestre.S);
            String[] eq; String bau = "vila_casa"; switch (prof) {
                case "ferreiro": case "espadeiro": case "armeiro": eq = new String[]{"forja", "ferreiro", "bigorna", "fornalha", "caldeirao"}; bau = "vila_ferreiro"; break; case "bibliotecario": eq = new String[]{"estante_magica", "estante_magica", "mesa_encantamento", "estante_magica", "carvalho_estante"}; break; case "alquimista": eq = new String[]{"suporte_pocoes", "caldeirao", "estante_magica", "barril", "vaso"}; bau = "cabana"; break;
                case "padeiro": eq = new String[]{"fogao", "fornalha", "barril", "mesa", "feno"}; break; case "pedreiro": eq = new String[]{"cortador", "tijolos", "pedra_polida", "barril", "marmore"}; break; case "engenheiro": eq = new String[]{"montadora", "bancada", "bloco_engrenagem", "barril", "lampada_vapor"}; bau = "vila_ferreiro"; break; case "joalheiro": eq = new String[]{"altar", "bloco_ametista", "bau_ferro", "bancada", "vidro"}; bau = "vila_templo"; break;
                case "tecelao": eq = new String[]{"tear", "la_vermelho", "la_azul", "la_amarelo", "barril"}; break; case "lenhador": eq = new String[]{"bancada", "carvalho_tronco", "pinheiro_tronco", "barril", "feno"}; break; case "cartografo": eq = new String[]{"mesa", "carvalho_estante", "quadro_3", "barril", "bancada"}; break; case "geneticista": eq = new String[]{"sequenciador", "incubadora", "caldeirao", "vidro", "barril"}; bau = "laboratorio"; break; default: eq = new String[]{"barril", "barril", "caldeirao", "bancada", "mesa"}; }
            for (int i = 0; i < 5; i++) { int x = 2 + i; m.p(x, 1, 2, eq[i], Mestre.S); } m.bau(2, 1, 5, Mestre.L, bau); m.cama(6, 1, 5, Mestre.S, e.cor); m.p(2, 1, 6, eq[2], Mestre.L); for (int z = 5; z < 8; z++) m.p(c, 1, z, "tapete_" + e.cor); if (prof.equals("ferreiro")) { m.p(6, 1, 3, "caldeirao"); } m.p(6, 1, 7, "vaso"); int ip = java.util.Arrays.asList(com.triolevelup.sementerra.menu.Trocas.PROFS).indexOf(prof); m.morador(ip < 0 ? "" : prof, c, 1, 4, 20); for (String[] l : LOJAS) if (l[0].equals(prof)) m.placa(c, 3, d - 1, Mestre.S, Exposicao.PAREDE, e.mad, -1, l[1], l[2]); vitrine(m, prof);
        } };
    }
    private static Predio templo(Gerador g, Estilo e) {
        return new Predio(g, e, 11, 17) { @Override void obra(Mestre m) {
            int h = 6, c = 5; Estilo f = e; m.ar(0, 1, 0, w - 1, h + 14, d - 1); if (e.palafita) m.estacas(1, 1, w - 2, d - 2, -1, e.quina); else m.base(1, 1, w - 2, d - 2, -1, e.tij); m.cx(1, 0, 1, w - 2, 0, d - 2, Mestre.b("marmore_polida")); m.paredes(1, 1, 1, w - 2, h, d - 2, e.tij); m.quinas(1, 1, 1, w - 2, h, d - 2, e.quina);
            if (e.plano) { m.cx(1, h + 1, 1, w - 2, h + 1, d - 2, e.teto); m.paredes(1, h + 2, 1, w - 2, h + 2, d - 2, e.laje); } else m.telhado(0, 0, w - 1, d - 1, h, false, e.esc, e.teto, e.tij, false);
            String v = "vidro_" + e.cor; for (int z = 3; z < d - 5; z += 3) for (int y = 2; y < 5; y++) { m.p(1, y, z, v); m.p(w - 2, y, z, v); } for (int y = 3; y < 6; y++) { m.p(c - 1, y, 1, "vidro_amarelo"); m.p(c, y, 1, v); m.p(c + 1, y, 1, "vidro_amarelo"); }
            m.cx(c - 2, 1, d - 5, c + 2, h + 8, d - 1, e.tij); m.ar(c - 1, 1, d - 4, c + 1, h + 7, d - 2); m.ar(c - 1, 1, d - 5, c + 1, 4, d - 5); m.porta(c, 1, d - 1, Mestre.S, e.porta); for (int s = -1; s <= 1; s += 2) { m.ar(c + s, h + 5, d - 1, c + s, h + 6, d - 1); m.ar(c - 2, h + 5, d - 3, c - 2, h + 6, d - 3); m.ar(c + 2, h + 5, d - 3, c + 2, h + 6, d - 3); m.ar(c, h + 5, d - 1, c, h + 6, d - 1); } m.cx(c - 1, h + 3, d - 4, c + 1, h + 3, d - 2, e.piso); m.p(c - 1, h + 3, d - 4, Blocks.AR); for (int y = 1; y <= h + 3; y++) m.p(c - 1, y, d - 4, "escada_mao", Mestre.S); m.p(c, h + 7, d - 3, "sino"); m.piramide(c - 3, d - 6, c + 3, d, h + 9, e.esc, e.teto);
            for (int z = 5; z < d - 6; z += 2) { m.cx(2, 1, z, 3, 1, z, Mestre.b(e.mad + "_escada"), 2); m.cx(w - 4, 1, z, w - 3, 1, z, Mestre.b(e.mad + "_escada"), 2); } for (int z = 3; z < d - 5; z++) m.p(c, 1, z, "tapete_" + e.cor); m.p(c, 1, 2, "altar"); m.p(c - 1, 1, 2, "vela_branco", 2); m.p(c + 1, 1, 2, "vela_branco", 2); m.bau(2, 1, 2, Mestre.S, "vila_templo"); m.p(c, h - 1, 7, "lanterna", 1); m.p(c, h, 7, e.quina, 2); m.p(w - 3, 1, 2, "estante_magica"); m.morador("bibliotecario", c, 1, 4, 20);
        } };
    }
    private static Predio mercado(Gerador g, Estilo e) {
        return new Predio(g, e, 11, 7) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, w - 1, 5, d - 1); if (e.palafita) { m.cx(0, 0, 0, w - 1, 0, d - 1, e.piso); m.estacas(0, 0, w - 1, d - 1, -1, e.quina); } else m.base(0, 0, w - 1, d - 1, 0, e.base); String[] pr = {"fazendeiro", "padeiro", "pescador", "tecelao", "cartografo", "joalheiro"}; for (int q = 0; q < 2; q++) { int x = q * 6; String c1 = m.r.pick(TABUAS_COR); m.quinas(x, 1, 1, x + 4, 3, 5, e.cerca); for (int a = 0; a < 5; a++) for (int z = 1; z < 6; z++) m.p(x + a, 4, z, "la_" + (a % 2 == 0 ? c1 : "branco")); m.cx(x + 1, 1, 4, x + 3, 1, 4, Mestre.b(e.mad + "_laje"), 1); m.p(x + 1, 1, 1, "barril", 1); m.p(x + 2, 1, 1, m.r.pick(new String[]{"abobora", "melancia", "feno", "barril"}), 2); m.p(x + 1, 2, 4, m.r.pick(new String[]{"vaso", "vela_amarelo", "tapete_verde"})); m.p(x + 2, 3, 2, "lanterna", 1); m.morador(m.r.pick(pr), x + 2, 1, 3, 8); }
        } };
    }
    private static Predio taverna(Gerador g, Estilo e) {
        return new Predio(g, e, 13, 11) { @Override void obra(Mestre m) {
            casca(m, e, w, d, 7, e.par, true); m.cx(2, 4, 2, w - 3, 4, d - 3, e.piso); m.porta(6, 1, d - 2, Mestre.S, e.porta); m.p(6, 0, d - 1, e.laje); for (int y = 2; y < 8; y += 4) { for (int x = 3; x < w - 2; x += 3) if (x != 6) { janela(m, e, x, y, d - 2); janela(m, e, x, y, 1); } janela(m, e, 1, y, 5); janela(m, e, w - 2, y, 5); }
            m.cx(8, 1, 2, 8, 1, 5, Mestre.b(e.mad + "_laje"), 1); m.p(10, 1, 2, "fogao", Mestre.S); m.p(9, 1, 2, "barril", 1); m.p(9, 2, 2, "barril", 1); m.p(10, 1, 3, "barril", 1); for (int i = 0; i < 3; i++) { int x = 3 + (i & 1) * 3, z = 3 + i * 2; m.p(x, 1, z, "mesa"); m.p(x - 1, 1, z, "cadeira", Mestre.L); m.p(x + 1, 1, z, "cadeira", Mestre.O); } m.p(5, 3, 5, "lanterna", 1); m.p(9, 3, 4, "lanterna", 1); m.p(2, 1, 8, "vitrola"); for (int i = 0; i < 4; i++) { m.p(w - 3 - i, 1 + i, d - 3, Mestre.b(e.mad + "_escada"), 1); if (i > 0) m.cx(w - 3 - i, 1, d - 3, w - 3 - i, i, d - 3, e.par); m.p(w - 3 - i, 4, d - 3, i == 3 ? Mestre.b(e.mad + "_escada") : Blocks.AR, i == 3 ? 1 : 0); }
            for (int i = 0; i < 3; i++) { m.cama(3 + i * 3, 5, 2, Mestre.S, m.r.pick(TABUAS_COR)); m.p(4 + i * 3, 5, 2, "bau", Mestre.S); } m.tocha(6, 7, 2, Mestre.S); m.p(5, 3, d - 1, "lanterna", 1); m.p(7, 3, d - 1, "lanterna", 1); m.p(5, 4, d - 1, e.laje); m.p(7, 4, d - 1, e.laje); m.morador("padeiro", 9, 1, 4, 14); m.morador("", 4, 1, 4, 20); m.morador("", 5, 1, 6, 20); m.placa(6, 3, d - 1, Mestre.S, Exposicao.PAREDE, e.mad, -1, "TAVERNA", m.r.pick(TAVERNAS)); m.quadro(5, 3, 2, Mestre.S, 3, 2);
        } };
    }
    private static Predio torre(Gerador g, Estilo e) {
        return new Predio(g, e, 7, 7) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, 6, 16, 6); m.base(1, 1, 5, 5, 0, e.tij); m.paredes(1, 1, 1, 5, 10, 5, e.tij); m.ar(2, 1, 2, 4, 10, 4); m.cx(0, 11, 0, 6, 11, 6, e.tij); m.p(2, 11, 2, Blocks.AR); m.paredes(0, 12, 0, 6, 12, 6, e.tijM); m.quinas(0, 12, 0, 6, 14, 6, e.quina); m.piramide(-1, -1, 7, 7, 15, e.esc, e.teto); m.porta(3, 1, 5, Mestre.S, e.porta); for (int y = 1; y <= 11; y++) m.p(2, y, 2, "escada_mao", Mestre.S); m.cx(2, 5, 2, 4, 5, 4, e.piso); m.p(2, 5, 2, "escada_mao", Mestre.S); m.p(3, 7, 1, Blocks.AR); m.p(3, 7, 5, Blocks.AR); m.p(1, 7, 3, Blocks.AR); m.p(5, 7, 3, Blocks.AR); m.p(3, 14, 3, "lanterna", 1); m.p(3, 15, 3, e.teto); m.bau(4, 6, 4, Mestre.N, "vila_ferreiro"); m.p(3, 3, 6, "tocha", Mestre.S); m.fixo("guarda", 3, 12, 3, 4); m.fixo("guarda", 3, 1, 6, 24);
        } };
    }
    private static Predio moinho(Gerador g, Estilo e) {
        return new Predio(g, e, 11, 12) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, 10, 18, 11); if (e.palafita) m.estacas(2, 2, 8, 8, 0, e.quina); else m.base(2, 2, 8, 8, 0, e.base); m.cx(2, 0, 2, 8, 0, 8, e.piso); for (int y = 1; y <= 12; y++) { int i = y < 5 ? 0 : 1; m.paredes(2 + i, y, 2 + i, 8 - i, y, 8 - i, y < 5 ? e.tij : e.par); } m.quinas(3, 5, 3, 7, 12, 7, e.quina); m.piramide(2, 2, 8, 8, 13, e.esc, e.teto); m.porta(5, 1, 8, Mestre.S, e.porta); for (int y = 6; y < 12; y += 3) { janela(m, e, 5, y, 3); janela(m, e, 3, y, 5); janela(m, e, 7, y, 5); } m.cx(4, 6, 4, 6, 6, 6, e.piso); m.p(4, 6, 4, Blocks.AR); for (int y = 1; y <= 6; y++) m.p(4, y, 4, "escada_mao", Mestre.S); m.p(6, 1, 4, "barril", 1); m.p(6, 1, 5, "feno"); m.bau(6, 7, 4, Mestre.S, "moinho"); m.p(5, 5, 5, "lanterna", 1);
            // pás
            m.p(5, 10, 8, e.quina, 1); m.p(5, 10, 9, e.quina, 1); int[][] v = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}}; for (int[] q : v) for (int i = 1; i <= 6; i++) { m.p(5 + q[0] * i, 10 + q[1] * i, 9, e.cerca); if (i > 1) { m.p(5 + q[0] * i, 10 + q[1] * (i - 1), 9, "la_branco"); if (i > 2) m.p(5 + q[0] * i, 10 + q[1] * (i - 2), 9, "la_branco"); } } m.morador("padeiro", 5, 1, 5, 18); m.placa(5, 3, 9, Mestre.S, Exposicao.PAREDE, e.mad, -1, "MOINHO", "farinha do dia");
        } };
    }
    private static Predio jardim(Gerador g, Estilo e) {
        return new Predio(g, e, 9, 9) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, 8, 6, 8); m.base(0, 0, 8, 8, 0, e.plano ? Blocks.AREIA : Blocks.GRAMA); m.paredes(0, 1, 0, 8, 1, 8, e.cerca); m.p(4, 1, 8, e.portao, 2); m.cx(4, 0, 1, 4, 0, 7, e.rua); m.cx(1, 0, 4, 7, 0, 4, e.rua); m.cx(3, 0, 3, 5, 0, 5, e.tij); m.p(4, 0, 4, Blocks.AGUA); m.p(4, 1, 4, m.r.nextBoolean() ? "estatua_capivara" : "vaso", Mestre.S); String[] f = {"papoula", "tulipa_rosa", "girassol", "hortensia", "hibisco", "lirio", "rosa", "margarida", "violeta"}; if (!e.plano) for (int x = 1; x < 8; x++) for (int z = 1; z < 8; z++) if (x != 4 && z != 4 && (x < 3 || x > 5 || z < 3 || z > 5) && m.r.nextInt(5) > 0) m.p(x, 1, z, m.r.pick(f)); m.p(0, 2, 0, "tocha", 1); m.p(8, 2, 8, "tocha", 1);
        } };
    }
    private static Predio tenda(Gerador g, Estilo e, final int i) {
        return new Predio(g, e, 7, 7) { @Override void obra(Mestre m) {
            m.ar(0, 1, 0, 6, 5, 6); m.base(0, 0, 6, 6, 0, e.palafita ? e.base : e.plano ? Blocks.AREIA : Blocks.TERRA); String c = m.r.pick(TABUAS_COR); for (int z = 0; z < 6; z++) { for (int a = 0; a < 3; a++) { m.p(a, 1 + a, z, "la_" + (z % 2 == 0 ? c : "branco")); m.p(6 - a, 1 + a, z, "la_" + (z % 2 == 0 ? c : "branco")); } m.p(3, 4, z, e.laje); if (z == 0) m.cx(2, 1, 0, 4, 2, 0, "la_" + c); } m.p(3, 1, 0, e.cerca); m.p(3, 3, 1, "lanterna", 1); m.cama(2, 1, 1, Mestre.S, c); m.p(4, 1, 1, "barril", 1); m.bau(4, 1, 2, Mestre.O, "vila_casa"); String[] p = {"cartografo", "lenhador", "pescador", "tecelao", "geneticista"}; m.morador(p[i % p.length], 3, 1, 4, 14);
        } };
    }
    private static Predio praca(Gerador g, Estilo e, final int t) {
        final int n = t == 0 ? 7 : t < 3 ? 9 : t < 4 ? 13 : 17; return new Predio(g, e, n, n) { @Override void obra(Mestre m) {
            int c = n / 2; m.ar(0, 1, 0, n - 1, 9, n - 1); if (e.palafita) { m.cx(0, 0, 0, n - 1, 0, n - 1, e.piso); m.estacas(0, 0, n - 1, n - 1, -1, e.quina); } else m.base(0, 0, n - 1, n - 1, 0, t < 2 ? e.rua : e.tij); if (t == 0) { m.disco(c, c, 0, 1.5f, 0, Blocks.get("pedregulho")); m.p(c, 0, c, "magma"); m.p(c, 1, c, Blocks.FOGO); for (int i = 0; i < 4; i++) { int q = Dir.H[i]; m.p(c + Dir.X[q] * 3, 1, c + Dir.Z[q] * 3, e.quina, 2 - (i & 1)); } return; }
            if (t < 3) { m.paredes(c - 1, 1, c - 1, c + 1, 1, c + 1, e.tij); m.cx(c, -4, c, c, 0, c, Blocks.AGUA); m.paredes(c - 1, -4, c - 1, c + 1, 0, c + 1, e.tij); m.quinas(c - 1, 2, c - 1, c + 1, 3, c + 1, e.cerca); m.piramide(c - 2, c - 2, c + 2, c + 2, 4, e.esc, e.teto); m.p(c, 4, c, "lanterna", 1); m.p(c, 5, c, e.teto); }
            else { float R = t < 4 ? 3.4f : 4.6f; m.disco(c, c, 1, R, R - 1.2f, e.tij); m.disco(c, c, 1, R - 1.2f, 0, Blocks.AGUA); m.cx(c, 1, c, c, 4, c, e.tijM); m.disco(c, c, 4, 1.4f, 0.5f, e.tijL); m.p(c, 5, c, Blocks.AGUA); if (t > 3) { m.p(c, 1, c, e.tij); m.cx(c, 2, c, c, 5, c, "marmore_pilar"); m.p(c, 6, c, "estatua_capivara", Mestre.S); } for (int i = 0; i < 4; i++) { int q = Dir.H[i]; int x = c + Dir.X[q] * (c - 1) + Dir.X[Dir.rot(q, 1)] * (c - 1), z = c + Dir.Z[q] * (c - 1) + Dir.Z[Dir.rot(q, 1)] * (c - 1); m.p(x, 1, z, e.tijM); m.p(x, 2, z, e.tijM); m.p(x, 3, z, "lanterna"); } }
            m.p(1, 1, 1, "sino", Mestre.S); if (t > 1) m.fixo("golem_ferro", 2, 1, n - 2, 26); if (t > 3) m.fixo("golem_ferro", n - 2, 1, 2, 40); if (m.r.nextInt(3) == 0) m.mob("mercador", 1, 1, c, new Data()); m.p(n - 2, 1, n - 2, "quadro_" + m.r.nextInt(24)); 
        } };
    }
    private static Predio poste(Gerador g, Estilo e) { return new Predio(g, e, 1, 1) { @Override void obra(Mestre m) { if (e.palafita) m.estacas(0, 0, 0, 0, 0, e.quina); m.p(0, 1, 0, e.cerca); m.p(0, 2, 0, e.cerca); m.p(0, 3, 0, e.cerca); m.p(0, 4, 0, e.luz); } }; }

    // ------------------------------------------------------------------ cidade grande
    private static Predio castelo(Gerador g, Estilo e, final String lugar) {
        return new Predio(g, e, 33, 33) { @Override void obra(Mestre m) {
            Block p = e.tij, q = Blocks.get("marmore_polida"); m.ar(0, 1, 0, 32, 34, 32); m.base(1, 1, 31, 31, 0, p); m.cx(5, 0, 5, 27, 0, 27, q);
            // muralha externa e torres
            m.paredes(2, 1, 2, 30, 7, 30, p); m.paredes(3, 1, 3, 29, 6, 29, p); ameia(m, 2, 8, 2, 30, 30, p, e.tijM); int[][] t = {{3, 3}, {29, 3}, {3, 29}, {29, 29}}; for (int[] a : t) { for (int y = 0; y <= 13; y++) m.disco(a[0], a[1], y, 3, y == 0 || y == 7 || y == 12 ? 0 : 2, p); m.disco(a[0], a[1], 13, 3.6f, 2.4f, e.tijM); for (int i = 0; i < 5; i++) m.disco(a[0], a[1], 14 + i, 3.4f - i * 0.75f, 0, e.teto); m.p(a[0], 11, a[1], "lanterna", 1); }
            m.ar(14, 1, 29, 18, 4, 30); m.ar(15, 5, 29, 17, 5, 30); m.p(13, 3, 31, "tocha", Mestre.S); m.p(19, 3, 31, "tocha", Mestre.S);
            // salão
            m.paredes(8, 1, 6, 24, 12, 22, p); m.cx(8, 13, 6, 24, 13, 22, p); m.ar(9, 1, 7, 23, 12, 21); m.quinas(8, 1, 6, 24, 16, 22, e.quina); ameia(m, 8, 14, 6, 24, 22, p, e.tijM); m.ar(15, 1, 22, 17, 4, 22); m.porta(15, 1, 22, Mestre.S, e.porta); m.porta(16, 1, 22, Mestre.S, e.porta); m.p(17, 1, 22, p); m.p(17, 2, 22, p); for (int y = 3; y < 5; y++) for (int x = 15; x < 18; x++) m.p(x, y, 22, p);
            for (int z = 9; z < 21; z += 4) for (int y = 3; y < 10; y++) { if (y == 6) continue; m.p(8, y, z, "vidro_" + e.cor); m.p(24, y, z, "vidro_" + e.cor); } for (int z = 8; z < 22; z++) for (int x = 15; x < 18; x++) m.p(x, 1, z, "tapete_" + (x == 16 ? "amarelo" : e.cor)); m.cx(13, 1, 7, 19, 1, 9, q); m.p(16, 2, 8, Mestre.b("quartzo_escada"), 2); m.cx(15, 2, 7, 17, 5, 7, "bloco_ouro"); m.p(16, 5, 7, "bloco_rubi"); for (int z = 11; z < 21; z += 4) for (int s = 0; s < 2; s++) { int x = 11 + s * 10; m.cx(x, 1, z, x, 12, z, "marmore_pilar"); m.p(x, 4, z + 1, "tocha", Mestre.S); } m.p(16, 12, 12, "lanterna", 1); m.p(16, 12, 17, "lanterna", 1); m.bau(10, 1, 7, Mestre.S, "vila_castelo"); m.bau(22, 1, 7, Mestre.S, "vila_castelo"); m.p(11, 1, 7, "estante_magica"); m.p(21, 1, 7, "estante_magica");
            m.cx(9, 7, 7, 23, 7, 10, e.piso); m.cx(9, 8, 10, 23, 8, 10, e.cerca); for (int y = 1; y <= 7; y++) m.p(23, y, 10, "escada_mao", Mestre.O); m.p(23, 7, 10, "escada_mao", Mestre.O); m.p(23, 8, 10, Blocks.AR); m.cama(12, 8, 7, Mestre.S, "roxo"); m.cama(20, 8, 7, Mestre.S, "vermelho"); m.p(16, 8, 7, "mesa_encantamento"); m.p(15, 8, 7, "estante_magica"); m.p(17, 8, 7, "estante_magica");
            // torre central
            m.ar(13, 14, 11, 19, 14, 17); m.paredes(13, 14, 11, 19, 22, 17, p); m.cx(13, 23, 11, 19, 23, 17, p); ameia(m, 13, 24, 11, 19, 17, p, e.tijM); m.p(16, 24, 14, e.quina); for (int y = 25; y < 31; y++) m.p(16, y, 14, e.cerca); for (int a = 0; a < 4; a++) for (int y = 28; y < 31; y++) m.p(17 + a, y, 14, "la_" + e.cor); m.porta(16, 14, 17, Mestre.S, e.porta); m.bau(16, 14, 12, Mestre.S, "vila_castelo"); m.p(14, 14, 12, "bau_ouro", Mestre.S); m.p(16, 19, 11, "vidro"); m.p(16, 20, 14, "lanterna", 1); m.cx(14, 21, 12, 18, 21, 16, e.piso);
            for (int i = 0; i < 4; i++) m.fixo("guarda", 13 + i * 2, 1, 25, 14); m.fixo("golem_ferro", 16, 1, 27, 20); m.morador("joalheiro", 14, 1, 12, 14); m.morador("bibliotecario", 18, 1, 12, 14); m.morador("espadeiro", 16, 2, 9, 6); m.p(6, 1, 26, "ferreiro"); m.p(7, 1, 26, "bigorna"); m.p(5, 1, 24, "feno"); m.p(5, 2, 24, "feno"); m.fixo("cavalo", 26, 1, 26, 0); m.fixo("cavalo", 25, 1, 24, 0);
            m.placa(16, 6, 31, Mestre.S, Exposicao.PAREDE, e.mad, -1, "Castelo de", lugar); for (int i = 0; i < 2; i++) m.quadro(9, 5, 12 + i * 4, Mestre.L, 3, 2); m.quadro(23, 5, 14, Mestre.O, 3, 2); m.quadro(23, 5, 11, Mestre.O, 2, 2);
            for (int i = 0; i < 2; i++) for (int s = 0; s < 2; s++) { ItemStack[] v = java.util.Arrays.copyOf(traje(m.r, new String[]{"ferro", "ouro"}), 6); v[4] = ItemStack.of("espada_ferro"); if (i == 0) v[5] = ItemStack.of("escudo_ferro"); m.suporte(s == 0 ? 9 : 23, 1, 15 + i * 4, s == 0 ? Mestre.L : Mestre.O, i == 0 ? 4 : 1, v); }
        } };
    }
    private static void ameia(Mestre m, int x0, int y, int z0, int x1, int z1, Block cheio, Block muro) { for (int x = x0; x <= x1; x++) { m.p(x, y, z0, x % 2 == 0 ? cheio : muro); m.p(x, y, z1, x % 2 == 0 ? cheio : muro); } for (int z = z0; z <= z1; z++) { m.p(x0, y, z, z % 2 == 0 ? cheio : muro); m.p(x1, y, z, z % 2 == 0 ? cheio : muro); } }

    /** Trecho de muralha de 1 a 16 blocos ao longo de x (k=0) ou z (k=1). */
    private static Estrutura.Peca muralha(final Gerador g, final Estilo e, final int X, final int Y, final int Z, final int n, final boolean eixoX, final boolean porta) {
        Estrutura.Peca p = new Estrutura.Peca() { @Override void fazer(Obra o, Rng r) {
            Mestre m = new Mestre(o, X, Y, Z, 0, 1, 1, r); int H = 7; for (int i = 0; i < n; i++) for (int a = 0; a < 3; a++) { int x = eixoX ? i : a, z = eixoX ? a : i; boolean vao = porta && Math.abs(i - n / 2) <= 2; if (vao) { m.ar(x, 1, z, x, Math.abs(i - n / 2) == 2 ? 3 : 4, z); m.p(x, 0, z, e.rua); for (int y = Math.abs(i - n / 2) == 2 ? 4 : 5; y <= H; y++) m.p(x, y, z, e.tij); } else { for (int y = H; y > -10; y--) { Block b = m.em(x, y, z); if (y < 0 && b.solido && b.cheio) break; m.p(x, y, z, a == 1 && y > 0 && y < H ? e.base : r.nextInt(9) == 0 ? e.base : e.tij); } } m.ar(x, H + 1, z, x, H + 4, z); if (a != 1) m.p(x, H + 1, z, (i & 1) == 0 ? e.tij : e.tijM); if (a == 1 && i % 8 == 4) m.p(x, H + 1, z, "tocha", 1); }
            if (porta) for (int s = -1; s <= 1; s += 2) { int i = n / 2 + s * 3; if (eixoX) { m.p(i, 3, -1, "tocha", 2); m.p(i, 3, 3, "tocha", 3); } else { m.p(-1, 3, i, "tocha", 4); m.p(3, 3, i, "tocha", 5); } } if (porta) { m.fixo("guarda", eixoX ? n / 2 + 4 : 4, 1, eixoX ? 4 : n / 2 + 4, 10); m.fixo("guarda", eixoX ? n / 2 - 4 : 4, 1, eixoX ? 4 : n / 2 - 4, 10); }
        } }; return p.caixa(X - 1, Y - 10, Z - 1, X + (eixoX ? n : 3), Y + 12, Z + (eixoX ? 3 : n));
    }

    /** Rua reta acompanhando o terreno (ou passarela, nas palafitas). */
    private static Estrutura.Peca rua(final Gerador g, final Estilo e, final int x0, final int z0, final int x1, final int z1, final int y0) {
        Estrutura.Peca p = new Estrutura.Peca() { @Override void fazer(Obra o, Rng r) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) { if (!o.toca(x, z, x, z)) continue; int y = e.palafita ? y0 : g.altura(x, z); if (y < Gerador.MAR - 1 && !e.palafita) { o.set(x, Gerador.MAR - 1, z, Blocks.get(e.mad + "_tabuas"), 0); y = Gerador.MAR - 1; } else { Block b = r.nextInt(8) == 0 && e.rua == Blocks.CAMINHO ? Blocks.CASCALHO : e.rua; o.set(x, y, z, b, 0); if (e.palafita && (x + z) % 5 == 0) for (int q = y - 1; q > y - 9; q--) { Block f = o.bloco(x, q, z); if (f.solido && f.cheio) break; o.set(x, q, z, e.quina, 0); } } for (int q = 1; q < 5; q++) if (o.id(x, y + q, z) != 0) o.set(x, y + q, z, 0, 0); }
        } }; return p.caixa(x0, y0 - 12, z0, x1, y0 + 12, z1);
    }

    // ------------------------------------------------------------------ planejamento
    private static Predio sorteia(Gerador g, Estilo e, int t, int i, Rng r, boolean[] unico) {
        if (t == 0) return tenda(g, e, i + r.nextInt(5)); String[] of = {"ferreiro", "padeiro", "alquimista", "pescador", "pedreiro", "tecelao", "lenhador", "bibliotecario", "engenheiro", "espadeiro", "armeiro", "joalheiro", "cartografo", "geneticista"}; if (i == 0 && t > 1) return templo(g, e); if (i == 1 || i == 2 && t > 1) return e.palafita && i == 1 ? oficina(g, e, "pescador") : fazenda(g, e, t > 1); if (i == 3) return oficina(g, e, "ferreiro"); if (i == 4 && t > 1) return taverna(g, e); if (i == 5 && t > 1) return moinho(g, e); if (i == 6 && t > 0) return curral(g, e); if (i == 7 && t > 1) return torre(g, e); if (i == 8 && t > 1) return mercado(g, e);
        float q = r.nextFloat(); if (q < 0.5f) return casa(g, e, r.nextInt(t > 2 ? 3 : 2), r.nextInt(3) == 0 ? r.pick(of) : ""); if (q < 0.74f) return oficina(g, e, r.pick(of)); if (q < 0.83f) return e.palafita ? casa(g, e, 1, "pescador") : fazenda(g, e, r.nextBoolean()); if (q < 0.88f) return jardim(g, e); if (q < 0.92f) return mercado(g, e); if (q < 0.96f) return curral(g, e); return t > 2 ? torre(g, e) : casa(g, e, 0, "");
    }

    static void monta(final Gerador g, Estrutura s, Rng r) {
        int t = tamanho(g, s.x, s.z), R = RAIO[t]; Gerador.Col c = new Gerador.Col(); g.crua(s.x, s.z, c); Estilo e = estilos()[estilo(c.bioma)]; final String lg = lugar(r); s.nome = TAMANHOS[t] + " de " + lg; int y0 = e.palafita ? Math.max(s.y, Gerador.MAR) + 1 : s.y; s.raio = R + 8;
        Predio pr = praca(g, e, t); s.add(pr.em(s.x - pr.w / 2, y0, s.z - pr.d / 2, 0), r); List<Estrutura.Peca> ruas = new ArrayList<Estrutura.Peca>(); int meia = pr.w / 2, lar = t < 2 ? 1 : 2; List<int[]> eixos = new ArrayList<int[]>(); // {eixoX?1:0, coord, ini, fim}
        int alc = R - 4; if (t > 0) { eixos.add(new int[]{1, s.z, s.x - alc, s.x + alc}); if (t > 1 || r.nextBoolean()) eixos.add(new int[]{0, s.x, s.z - alc, s.z + alc}); }
        if (t > 2) { int dq = 27 + r.nextInt(3); for (int k = 1; k * dq < R - 12; k++) for (int q = -1; q <= 1; q += 2) { int f = k * dq * q, m = (int) Math.sqrt(Math.max(0, alc * alc - f * f)) - 4; if (m < 14) continue; eixos.add(new int[]{1, s.z + f, s.x - m, s.x + m}); if (k == 1 || t > 4) eixos.add(new int[]{0, s.x + f, s.z - m, s.z + m}); } }
        for (int[] q : eixos) { Estrutura.Peca p = q[0] == 1 ? rua(g, e, q[2], q[1] - lar, q[3], q[1] + lar, y0) : rua(g, e, q[1] - lar, q[2], q[1] + lar, q[3], y0); ruas.add(p); }
        List<Estrutura.Peca> pos = new ArrayList<Estrutura.Peca>(); pos.add(pr); int feito = 0; if (t == 5) { Predio cs = castelo(g, e, lg); int k = r.nextInt(4); int d = Dir.H[k]; int cx = s.x + Dir.X[d] * 54, cz = s.z + Dir.Z[d] * 54; cs.em(cx - 16, y0, cz - 16, Dir.h(Dir.opp(d)) - 2 & 3); s.add(cs, r); pos.add(cs); }
        for (int i = 0, tent = 0; feito < PREDIOS[t] && tent < PREDIOS[t] * 34; tent++) {
            Predio p = sorteia(g, e, t, i, r, null); int bx, bz, k, fx, fz; if (t == 0) { float a = i * Mth.TAU / 5 + r.range(-0.3f, 0.3f); bx = s.x + (int) (Mth.cos(a) * 10) - 3; bz = s.z + (int) (Mth.sin(a) * 10) - 3; k = Math.abs(Mth.cos(a)) > Math.abs(Mth.sin(a)) ? (Mth.cos(a) > 0 ? 1 : 3) : (Mth.sin(a) > 0 ? 2 : 0); fx = bx + 3; fz = bz + 3; }
            else { int[] q = eixos.get(r.nextInt(tent < PREDIOS[t] * 6 ? Math.min(2, eixos.size()) : eixos.size())); int lado = r.nextBoolean() ? 1 : -1, u = r.range(q[2] + 2, q[3] - 2), afs = lar + 1 + (r.nextInt(3) == 0 ? 1 : 0); if (q[0] == 1) { k = lado > 0 ? 2 : 0; bx = u - p.w / 2; bz = lado > 0 ? q[1] + afs : q[1] - afs - p.d + 1; fx = u; fz = q[1]; } else { k = lado > 0 ? 1 : 3; bz = u - p.w / 2; bx = lado > 0 ? q[1] + afs : q[1] - afs - p.d + 1; fx = q[1]; fz = u; } }
            int by = e.palafita ? y0 : g.altura(fx, fz); if (by < Gerador.MAR - 1) by = Gerador.MAR - 1; p.em(bx, by, bz, k); int mx = Math.max(Math.abs(p.x0 - s.x), Math.abs(p.x1 - s.x)), mz = Math.max(Math.abs(p.z0 - s.z), Math.abs(p.z1 - s.z)); if (t > 3 ? Math.max(mx, mz) > R - 9 : mx * mx + mz * mz > (R + 2) * (R + 2)) continue; boolean ok = true; for (Estrutura.Peca o : pos) if (p.cruza(o, 1)) { ok = false; break; } if (ok) for (Estrutura.Peca o : ruas) if (p.cruza(o, 0)) { ok = false; break; } if (!ok) continue; pos.add(p); s.add(p, r); feito++; i++;
        }
        List<Estrutura.Peca> pr2 = new ArrayList<Estrutura.Peca>(s.pecas); s.pecas.clear(); for (Estrutura.Peca p : ruas) s.add(p, r); s.pecas.addAll(pr2);
        if (t > 0) for (int[] q : eixos) for (int u = q[2] + 6; u < q[3]; u += 13) { int x = q[0] == 1 ? u : q[1] + lar + 1, z = q[0] == 1 ? q[1] + lar + 1 : u; Predio p = poste(g, e); p.em(x, e.palafita ? y0 : g.altura(x, z), z, 0); boolean ok = true; for (Estrutura.Peca o : pos) if (p.cruza(o, 0)) { ok = false; break; } if (ok) for (Estrutura.Peca o : ruas) if (p.cruza(o, 0)) { ok = false; break; } if (ok) s.add(p, r); }
        if (t > 3) { int W = R - 5, y = s.y; for (int l = 0; l < 4; l++) { boolean ex = l < 2; int fixo = l % 2 == 0 ? -W : W - 2; for (int u = -W; u < W; u += 16) { int n = Math.min(16, W - u); boolean pt = u <= 0 && u + n > 0; if (pt) { int ini = -8; if (u != ini) { if (u < ini) { s.add(muralha(g, e, ex ? s.x + u : s.x + fixo, y, ex ? s.z + fixo : s.z + u, ini - u, ex, false), r); } s.add(muralha(g, e, ex ? s.x + ini : s.x + fixo, y, ex ? s.z + fixo : s.z + ini, 17, ex, true), r); u = ini + 17 - 16; continue; } s.add(muralha(g, e, ex ? s.x + u : s.x + fixo, y, ex ? s.z + fixo : s.z + u, 17, ex, true), r); u++; continue; } s.add(muralha(g, e, ex ? s.x + u : s.x + fixo, y, ex ? s.z + fixo : s.z + u, n, ex, false), r); } } for (int q = 0; q < 4; q++) { Predio p = torre(g, e); s.add(p.em(s.x + (q % 2 == 0 ? -W - 2 : W - 5), y, s.z + (q < 2 ? -W - 2 : W - 5), q == 0 ? 3 : q == 1 ? 0 : q == 2 ? 2 : 1), r); } }
        // placas de chegada (sorteio à parte: não muda o resto da vila)
        Rng rp = new Rng(g.seed, s.x, s.z, 909); String[] tx = {TAMANHOS[t] + " de", lg, "", "Boas-vindas!"}; if (t == 0) { int by = e.palafita ? y0 : g.altura(s.x, s.z + 5); if (by >= Gerador.MAR - 1) s.add(entrada(g, e, Mestre.S, tx).em(s.x, by, s.z + 5, 0), rp); return; }
        for (int j = 0; j < Math.min(2, eixos.size()); j++) { int[] q = eixos.get(j); for (int f = 0; f < 2; f++) for (int n = 0; n < 12; n++) {
            int u = f == 0 ? q[2] - 1 + n / 2 * 2 : q[3] + 1 - n / 2 * 2, l = q[1] + ((n & 1) == f ? 1 : -1) * (lar + 1), x = q[0] == 1 ? u : l, z = q[0] == 1 ? l : u, by = e.palafita ? y0 : g.altura(x, z); if (by < Gerador.MAR - 1) continue;
            Predio p = entrada(g, e, q[0] == 1 ? f == 0 ? Mestre.O : Mestre.L : f == 0 ? Mestre.N : Mestre.S, tx); p.em(x, by, z, 0); boolean ok = true; for (Estrutura.Peca o : pos) if (p.cruza(o, 0)) { ok = false; break; } if (ok) for (Estrutura.Peca o : ruas) if (p.cruza(o, 0)) { ok = false; break; } if (ok) { s.add(p, rp); break; }
        } }
    }
}
