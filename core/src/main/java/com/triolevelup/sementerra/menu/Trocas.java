package com.triolevelup.sementerra.menu;

import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Enc;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.Swords;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/** Profissões dos moradores e o que cada uma compra e vende (preços em moedas). */
public final class Trocas {
    private Trocas() {}
    public static final String[] PROFS = {"fazendeiro", "padeiro", "pescador", "acougueiro", "ferreiro", "espadeiro", "armeiro", "bibliotecario", "alquimista", "pedreiro", "engenheiro", "joalheiro", "tecelao", "lenhador", "cartografo", "geneticista"};
    public static final String[] NOMES = {"Fazendeiro", "Padeiro", "Pescador", "Açougueiro", "Ferreiro", "Espadeiro", "Armeiro", "Bibliotecário", "Alquimista", "Pedreiro", "Engenheiro", "Joalheiro", "Tecelão", "Lenhador", "Cartógrafo", "Geneticista"};
    /** Por profissão: nível, "c"ompra ou "v"ende, item, quantidade, moedas, máximo de usos. */
    private static final Object[][][] T = {
        {{1, "c", "trigo", 16, 2, 12}, {1, "c", "batata", 18, 2, 12}, {1, "v", "pao", 4, 1, 16}, {2, "c", "mandioca", 14, 2, 12}, {2, "v", "sementes_trigo", 12, 1, 12}, {2, "v", "abobora", 2, 1, 12}, {3, "c", "melancia", 4, 2, 12}, {3, "v", "cafe", 4, 2, 12}, {3, "v", "maca", 6, 1, 16}, {4, "v", "guarana", 4, 3, 12}, {4, "v", "acai", 2, 3, 12}, {5, "v", "maca_dourada", 1, 24, 4}, {5, "v", "foice_titanio", 1, 34, 2}},
        {{1, "v", "pao_de_queijo", 4, 2, 16}, {1, "c", "farinha", 12, 2, 12}, {1, "c", "ovo", 10, 2, 12}, {2, "v", "bolo_fuba", 1, 2, 12}, {2, "v", "tapioca", 3, 2, 12}, {3, "v", "brigadeiro", 6, 2, 12}, {3, "v", "coxinha", 3, 3, 12}, {4, "v", "pudim", 2, 4, 12}, {5, "v", "feijoada", 1, 6, 8}},
        {{1, "c", "lambari", 8, 2, 16}, {1, "v", "vara_pesca", 1, 4, 6}, {2, "c", "tucunare", 5, 2, 16}, {2, "v", "tilapia_assado", 4, 2, 12}, {3, "c", "pirarucu", 2, 3, 12}, {3, "v", "barco", 1, 5, 6}, {4, "v", "moqueca", 1, 4, 10}, {5, "v", "tridente", 1, 40, 1}, {5, "v", "concha", 3, 4, 8}},
        {{1, "c", "frango", 10, 2, 16}, {1, "c", "carne_boi", 7, 2, 16}, {1, "v", "churrasco", 1, 2, 12}, {2, "c", "carvao", 12, 2, 16}, {3, "c", "carne_caca", 6, 3, 12}, {3, "v", "coxinha", 3, 3, 12}, {4, "v", "couro", 4, 3, 12}, {5, "v", "carne_semente", 2, 8, 8}},
        {{1, "c", "carvao", 14, 2, 16}, {1, "v", "picareta_ferro", 1, 9, 4}, {1, "c", "ferro_lingote", 5, 3, 12}, {2, "v", "machado_ferro", 1, 9, 4}, {2, "v", "pa_ferro", 1, 6, 4}, {3, "v", "picareta_aco", 1, 18, 3}, {3, "v", "martelo_ferro", 1, 22, 2}, {4, "c", "diamante", 1, 8, 8}, {4, "v", "picareta_diamante", 1, 36, 2}, {5, "v", "picareta_titanio", 1, 60, 1}, {5, "v", "bigorna", 1, 26, 2}},
        {{1, "v", "espada_ferro", 1, 8, 4}, {1, "c", "ferro_lingote", 5, 3, 12}, {2, "v", "@estilo", 1, 16, 2}, {2, "v", "flecha", 16, 2, 16}, {3, "v", "@estilo", 1, 22, 2}, {3, "v", "arco_longo", 1, 26, 2}, {4, "v", "espada_diamante", 1, 34, 2}, {4, "v", "@estilo", 1, 30, 1}, {5, "v", "@seed", 1, 64, 1}},
        {{1, "v", "elmo_ferro", 1, 6, 4}, {1, "v", "botas_ferro", 1, 5, 4}, {1, "v", "escudo_madeira", 1, 4, 6}, {2, "v", "peitoral_ferro", 1, 11, 4}, {2, "v", "calca_ferro", 1, 9, 4}, {3, "c", "couro", 8, 3, 12}, {3, "v", "peitoral_aco", 1, 22, 2}, {4, "v", "elmo_diamante", 1, 24, 2}, {4, "v", "botas_diamante", 1, 20, 2}, {5, "v", "peitoral_diamante", 1, 48, 1}, {5, "v", "escudo_titanio", 1, 36, 1}},
        {{1, "c", "papel", 20, 2, 16}, {1, "v", "@livro", 1, 14, 3}, {2, "c", "livro", 4, 2, 12}, {2, "v", "estante_magica", 1, 8, 6}, {3, "v", "@livro", 1, 20, 2}, {3, "v", "lanterna", 2, 2, 12}, {4, "v", "@livro", 1, 28, 2}, {4, "v", "relogio", 1, 6, 6}, {5, "v", "@livro", 1, 40, 1}, {5, "v", "etiqueta", 1, 12, 4}},
        {{1, "c", "carne_podre", 24, 2, 16}, {1, "v", "@pocao", 1, 5, 8}, {2, "v", "po_brasalume", 4, 3, 12}, {2, "c", "ouro_lingote", 3, 3, 12}, {3, "v", "@pocao", 1, 8, 6}, {3, "c", "olho_aranha", 6, 3, 12}, {4, "v", "perola_vazio", 1, 7, 8}, {5, "v", "cajado_cura", 1, 48, 1}, {5, "v", "cajado_fogo", 1, 52, 1}},
        {{1, "c", "argila", 10, 1, 16}, {1, "v", "tijolos", 12, 2, 16}, {2, "c", "pedra", 24, 2, 16}, {2, "v", "marmore_polida", 12, 3, 16}, {3, "v", "pedra_tijolos", 16, 2, 16}, {3, "v", "vidro", 10, 2, 16}, {4, "v", "quartzo_pilar", 8, 3, 16}, {4, "v", "telha_vermelha", 16, 3, 16}, {5, "v", "lunarito", 8, 4, 12}, {5, "v", "obsidiana", 6, 6, 10}},
        {{1, "c", "cobre_lingote", 6, 2, 12}, {1, "v", "engrenagem_ferro", 2, 3, 12}, {2, "v", "fio_cobre", 8, 2, 12}, {2, "c", "rubrita", 12, 2, 12}, {3, "v", "circuito", 2, 6, 10}, {3, "v", "eixo", 8, 3, 12}, {4, "v", "motor_eletrico_item", 1, 12, 6}, {4, "v", "bateria", 1, 14, 4}, {5, "v", "robo_item", 1, 56, 1}, {5, "v", "furadeira", 1, 48, 1}},
        {{1, "c", "ouro_bruto", 5, 3, 12}, {1, "c", "ametista", 4, 3, 12}, {2, "c", "topazio", 2, 4, 12}, {2, "v", "esmeralda", 1, 7, 8}, {3, "c", "rubi", 2, 7, 10}, {3, "c", "safira", 2, 7, 10}, {4, "v", "rubi", 1, 9, 6}, {4, "v", "safira", 1, 9, 6}, {5, "v", "diamante", 1, 14, 4}},
        {{1, "c", "la_branco", 12, 2, 16}, {1, "v", "tapete_vermelho", 6, 1, 16}, {2, "v", "cama_branco", 1, 3, 12}, {2, "c", "algodao", 14, 2, 12}, {3, "v", "@tapete", 12, 3, 12}, {3, "v", "elmo_couro", 1, 4, 6}, {4, "v", "planador", 1, 28, 1}, {4, "v", "mochila", 1, 18, 2}, {5, "v", "quadro_0", 1, 6, 8}},
        {{1, "c", "carvalho_tronco", 16, 2, 16}, {1, "v", "machado_pedra", 1, 2, 6}, {2, "v", "ipe_muda", 2, 2, 12}, {2, "v", "araucaria_muda", 2, 2, 12}, {3, "v", "jacaranda_muda", 2, 3, 12}, {3, "v", "cerejeira_muda", 2, 3, 12}, {4, "v", "baoba_muda", 4, 5, 8}, {5, "v", "motosserra", 1, 46, 1}},
        {{1, "v", "mapa", 1, 3, 8}, {1, "v", "bussola", 1, 4, 8}, {1, "c", "papel", 18, 2, 16}, {2, "v", "luneta", 1, 6, 6}, {3, "v", "bestiario", 1, 4, 6}, {4, "v", "gancho", 1, 16, 3}, {5, "v", "olho_guia", 1, 18, 6}},
        {{1, "v", "seringa", 2, 4, 12}, {1, "c", "essencia", 2, 6, 12}, {2, "v", "ovo_dna", 1, 14, 4}, {3, "c", "carne_semente", 6, 5, 12}, {3, "v", "ovo_dna", 1, 14, 4}, {4, "v", "incubadora", 1, 30, 2}, {5, "v", "semente_primordial", 1, 90, 1}}};
    /** Raridades do mercador viajante. */
    private static final Object[][] MERC = {{"ovo_dna", 1, 12, 2}, {"nucleo_arcano", 1, 20, 2}, {"disco_3", 1, 10, 1}, {"disco_10", 1, 10, 1}, {"disco_1", 1, 10, 1}, {"asas_estelares", 1, 160, 1}, {"totem", 1, 60, 1}, {"laco", 2, 4, 4}, {"cacto", 4, 2, 6}, {"coral_cerebro", 3, 3, 6}, {"perola_vazio", 2, 12, 4}, {"po_brasalume", 6, 4, 6}, {"flor_brasa", 2, 4, 6}, {"cogulume_ciano", 2, 5, 6}, {"cristal_igneo", 1, 14, 3}, {"flor_estelar", 1, 9, 4}, {"mochila", 1, 16, 1}, {"titanio_lingote", 1, 16, 3}, {"cajado_vento", 1, 60, 1}, {"boneco_espantalho", 1, 4, 4}, {"estatua_capivara", 1, 12, 2}, {"semente_primordial", 1, 80, 1}};

    public static int indice(String k) { for (int i = 0; i < PROFS.length; i++) if (PROFS[i].equals(k)) return i; return -1; }
    static int[] usos(Mob m, int n) { byte[] b = m.extra.bytes("usos"); long dia = m.w.tempo / 24000; if (m.extra.l("diaU") != dia) { b = null; m.extra.put("diaU", dia); m.extra.put("usos", new byte[n]); } int[] u = new int[n]; if (b != null) for (int i = 0; i < Math.min(n, b.length); i++) u[i] = b[i]; return u; }
    static void gravar(Mob m, int[] u) { byte[] b = new byte[u.length]; for (int i = 0; i < u.length; i++) b[i] = (byte) u[i]; m.extra.put("usos", b); }

    private static ItemStack especial(String k, int n, Rng r) {
        if (k.equals("@estilo")) return ItemStack.of("espada_" + r.pick(Swords.ESTILOS)[0]); if (k.equals("@seed")) return Swords.semente(r.nextLong());
        if (k.equals("@livro")) { ItemStack s = ItemStack.of("livro_encantado"); Enc e = r.pick(Enc.TODOS); s.enc(e.key, r.range(1, e.max)); return s; }
        if (k.equals("@pocao")) return Tools.pocao(r.nextInt(17) % 10, r.nextInt(3), false); if (k.equals("@tapete")) return ItemStack.of("tapete_" + com.triolevelup.sementerra.block.Blocks.COR[r.nextInt(16)], n);
        return ItemStack.of(k, n);
    }
    /** Ofertas do morador até o nível atual (sempre as mesmas para a mesma semente). */
    static List<Data> ofertas(Mob m) {
        Rng r = new Rng(m.extra.l("sem"), 77); List<Data> o = new ArrayList<Data>();
        if (m.esp.key.equals("mercador")) { List<Integer> ja = new ArrayList<Integer>(); while (ja.size() < 7) { int i = r.nextInt(MERC.length); if (ja.contains(i)) continue; ja.add(i); Object[] q = MERC[i]; o.add(oferta(ItemStack.of("moeda", Math.min(64, (Integer) q[2])), (Integer) q[2] > 64 ? ItemStack.of("moeda", (Integer) q[2] - 64) : null, ItemStack.of((String) q[0], (Integer) q[1]), (Integer) q[3], 1)); } return o; }
        int p = Math.max(0, indice(m.extra.s("prof"))), nv = Math.max(1, m.extra.i("nv", 1));
        for (Object[] q : T[p]) { ItemStack it = especial((String) q[2], (Integer) q[3], r); int preco = Math.max(1, Math.round((Integer) q[4] * (0.85f + r.nextFloat() * 0.3f))); if ((Integer) q[0] > nv) continue; if (q[1].equals("c")) o.add(oferta(it, null, ItemStack.of("moeda", preco), (Integer) q[5], (Integer) q[0])); else o.add(oferta(ItemStack.of("moeda", Math.min(64, preco)), preco > 64 ? ItemStack.of("moeda", preco - 64) : null, it, (Integer) q[5], (Integer) q[0])); }
        return o;
    }
    private static Data oferta(ItemStack a, ItemStack b, ItemStack s, int max, int nv) { Data d = new Data().put("a", a.salvar()).put("s", s.salvar()).put("max", max).put("nv", nv); if (b != null) d.put("b", b.salvar()); return d; }

    public static void abrir(Mob m, Player p) {
        if (m.bebe > 0) return; if (m.extra.l("sem") == 0) m.extra.put("sem", m.w.rng.nextLong() | 1); if (!m.extra.has("prof")) m.extra.put("prof", m.w.rng.pick(PROFS)); boolean mer = m.esp.key.equals("mercador"); int i = indice(m.extra.s("prof"));
        Data d = new Data().put("t", "troca").put("nome", mer ? "Mercador Viajante" : (m.apelido.isEmpty() ? "" : m.apelido + " - ") + NOMES[Math.max(0, i)]).put("prof", mer ? "mercador" : m.extra.s("prof")).put("nivel", Math.max(1, m.extra.i("nv", 1))).put("of", ofertas(m));
        MenuTroca t = new MenuTroca(p, d); t.mob = m; t.tick(); m.olhar(p, 180); p.abrir(t);
    }
    /** Confere se todos os itens existem (teste). */
    public static List<String> conferir() { List<String> e = new ArrayList<String>(); for (Object[][] a : T) for (Object[] q : a) if (!((String) q[2]).startsWith("@") && Items.achar((String) q[2]) == null) e.add("troca: " + q[2]); for (Object[] q : MERC) if (Items.achar((String) q[0]) == null) e.add("mercador: " + q[0]); return e; }
}
