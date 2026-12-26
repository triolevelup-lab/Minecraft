package com.triolevelup.sementerra.world;

import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Uma dimensão: regras físicas, céu e cores. As de número 100 em diante nascem de um número digitado pelo jogador. */
public final class Dimension {
    public static final int SUPERFICIE = 0, ABISMO = 1, VAZIO = 2, CRISALIA = 3, ENGRENARIA = 4, MICELIA = 5, ONIRIA = 6, SEMENTE = 100;
    /** Desenho do céu: 0 sol e lua, 1 brasas sem céu, 2 estrelas do vazio, 3 aurora, 4 engrenagens, 5 noite de esporos, 6 sonho, 7 semente. */
    public int ceu;
    public final int id; public final String key, nome;
    public boolean temCeu = true, semAgua;
    public float horaFixa = -1, brilhoCeu = 1, gravidade = 1, ambiente = 0.02f, neblina = 1;
    public int corTopo = 0x6FA6F6, corBaixo = 0xBFDCFF, corNoite = 0x05070F;
    public String descricao = "";
    /** Só para dimensões-semente: receita do mundo. */
    public long numero; public Biome[] biomas; public String pedra = "pedra", liquido = "agua"; public int relevo, sois = 1, luas = 1; public int corSol = 0xFFF6D8, corLua = 0xE8EEFF; public boolean aneis;

    private Dimension(int id, String key, String nome) { this.id = id; this.key = key; this.nome = nome; }

    public static final List<Dimension> FIXAS = new ArrayList<Dimension>();
    private static final HashMap<Integer, Dimension> TODAS = new HashMap<Integer, Dimension>();

    private static Dimension d(int id, String k, String n, int ceu, String desc) { Dimension d = new Dimension(id, k, n); d.ceu = ceu; d.descricao = desc; FIXAS.add(d); TODAS.put(id, d); return d; }
    private Dimension cores(int topo, int baixo) { corTopo = topo; corBaixo = baixo; return this; }

    static {
        d(SUPERFICIE, "superficie", "Superfície", 0, "O mundo onde tudo começa");
        Dimension a = d(ABISMO, "abismo", "Abismo Ígneo", 1, "Cavernas de fogo sem fim").cores(0x2A0A08, 0x5A1A10); a.temCeu = false; a.semAgua = true; a.horaFixa = 18000; a.brilhoCeu = 0; a.ambiente = 0.24f; a.neblina = 1.45f;
        a = d(VAZIO, "vazio", "Vazio Estelar", 2, "Ilhas soltas no escuro entre as estrelas").cores(0x0A0618, 0x1A1030); a.horaFixa = 18000; a.brilhoCeu = 0.36f; a.gravidade = 0.8f; a.ambiente = 0.13f;
        a = d(CRISALIA, "crisalia", "Crisália", 3, "Mundo de cristal, gravidade leve e auroras").cores(0x2A3A8A, 0xE8B8F0); a.horaFixa = 6000; a.brilhoCeu = 0.85f; a.gravidade = 0.5f; a.ambiente = 0.06f;
        a = d(ENGRENARIA, "engrenaria", "Engrenária", 4, "Um relógio do tamanho de um mundo").cores(0x8A7450, 0xE8C890); a.horaFixa = 6000; a.brilhoCeu = 0.9f; a.ambiente = 0.04f; a.neblina = 1.5f;
        a = d(MICELIA, "micelia", "Micélia", 5, "Noite eterna acesa por cogumelos").cores(0x080A22, 0x1E1A4A); a.horaFixa = 18000; a.brilhoCeu = 0.22f; a.ambiente = 0.09f; a.gravidade = 0.85f; a.neblina = 1.4f;
        a = d(ONIRIA, "oniria", "Oníria", 6, "O lugar para onde os sonhos vão").cores(0x9AC8FF, 0xFFD0F0); a.horaFixa = 6000; a.brilhoCeu = 1f; a.gravidade = 0.7f; a.ambiente = 0.24f;
    }

    public static synchronized Dimension get(int id) {
        Dimension d = TODAS.get(id);
        if (d == null) { d = semente(id < SEMENTE ? SEMENTE : id); TODAS.put(id, d); }
        return d;
    }

    private static final String[] SIL = {"za", "ru", "ko", "li", "mar", "te", "vor", "ny", "xa", "bel", "tu", "quil", "or", "dra", "men", "sai", "fe", "gor", "ul", "pi"}, FIM = {"nia", "rion", "lis", "dor", "ria", "thal", "max", "vel", "zar", "num"};
    private static final String[] ROCHAS = {"pedra", "granito", "ardosia", "basalto", "marmore", "calcario", "xisto", "quartzito", "travertino", "lunarito", "tufo", "gnaisse", "rocha_negra", "prismita", "purpurita", "ferrugita", "micelita", "sonholita", "cristalito", "calcita", "jade"};

    /** Monta uma dimensão inteira a partir do número. */
    private static Dimension semente(int id) {
        long n = id - SEMENTE; Rng r = new Rng(Rng.hash(n, 0xD1A5L)); StringBuilder nm = new StringBuilder(); int q = 1 + r.nextInt(2); for (int i = 0; i < q; i++) nm.append(r.pick(SIL)); nm.append(r.pick(FIM)); nm.setCharAt(0, Character.toUpperCase(nm.charAt(0)));
        Dimension d = new Dimension(id, "semente_" + n, nm.toString()); d.numero = n; d.ceu = 7; d.descricao = "Dimensão nascida do número " + n;
        float h = r.nextFloat(); boolean escura = r.chance(0.25f);
        d.corTopo = Mth.hsv(h, r.range(0.4f, 0.8f), escura ? 0.16f : r.range(0.55f, 0.95f)); d.corBaixo = Mth.hsv(h + r.range(-0.2f, 0.2f), r.range(0.15f, 0.5f), escura ? 0.32f : 0.95f);
        d.gravidade = r.pick(new Float[]{0.35f, 0.5f, 0.7f, 0.85f, 1f, 1f, 1.2f, 1.5f}); d.pedra = r.pick(ROCHAS); d.liquido = r.chance(0.55f) ? "agua" : r.pick(new String[]{"seiva", "calda", "lava", "oleo"});
        if (r.chance(0.5f)) { d.horaFixa = escura ? 18000 : 6000; d.brilhoCeu = escura ? 0.3f : 1f; } d.ambiente = escura ? 0.08f : 0.03f; d.relevo = r.nextInt(7); if (d.relevo == 1) d.ambiente = escura ? 0.14f : 0.22f; else if (d.relevo == 5) d.ambiente = 0.16f; d.sois = 1 + (r.chance(0.35f) ? 1 : 0) + (r.chance(0.1f) ? 1 : 0); d.luas = 1 + r.nextInt(3); d.corSol = Mth.hsv(r.nextFloat(), 0.35f, 1); d.corLua = Mth.hsv(r.nextFloat(), 0.25f, 1); d.aneis = r.chance(0.3f); d.semAgua = d.liquido.equals("lava");
        d.biomas = new Biome[5]; for (int i = 0; i < 5; i++) d.biomas[i] = Biome.semente(d, i, r);
        return d;
    }

    /** Multiplica alturas de pulo e quedas: descrição curta para a tela. */
    /** Chove e neva aqui? */
    public boolean temClima() { return id == SUPERFICIE || id >= SEMENTE && temCeu && !semAgua && brilhoCeu > 0.2f; }
    /** Partículas soltas no ar: 0 nenhuma, 1 brasas, 2 poeira estelar, 3 brilho de cristal, 4 vapor, 5 esporos, 6 sonho. */
    public int ambiente() { return id > 0 && id < 7 ? id : id >= SEMENTE ? (int) (numero >>> 7 & 7) % 7 : 0; }
    public String gravidadeTexto() { return gravidade == 1 ? "normal" : gravidade < 1 ? "leve (" + Math.round(gravidade * 100) + "%)" : "pesada (" + Math.round(gravidade * 100) + "%)"; }
}
