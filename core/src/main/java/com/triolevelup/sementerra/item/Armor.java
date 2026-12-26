package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.tex.Blade;
import com.triolevelup.sementerra.tex.Tiles;
import java.util.ArrayList;
import java.util.List;

/** Conjunto de armadura: proteção, visual 3D (formas de elmo, peito e pernas), bônus de conjunto e onde é feito. */
public final class Armor {
    public final String key, nome, estacao, material; public final int cor, cor2, brilho;
    /** Elmo: 0 simples, 1 crista, 2 chifres, 3 coroa, 4 visor fechado, 5 chapéu de aba, 6 capuz, 7 óculos, 8 escafandro, 9 orelhas. */
    public final int elmo;
    /** Peito: 0 liso, 1 ombreiras, 2 espinhos, 3 faixa, 4 placas, 5 capa, 6 tanque nas costas, 7 asas de energia. */
    public final int peito;
    public final int[] prot; public final float ten; public final int dur;
    /** Efeito dado pelo conjunto completo (-1 = nenhum) e o segundo. */
    public final int ef1, ef2; public final String bonus;
    public final Item[] pecas = new Item[4];

    public static final List<Armor> TODAS = new ArrayList<Armor>();
    private static final String[] PK = {"botas", "calca", "peitoral", "elmo"}, PN = {"Botas", "Calça", "Peitoral", "Elmo"};
    private static final int[] DUR = {13, 15, 16, 11};

    private Armor(String key, String nome, String est, String mat, int cor, int cor2, int brilho, int elmo, int peito, int[] prot, float ten, int dur, int ef1, int ef2, String bonus) {
        this.key = key; this.nome = nome; estacao = est; material = mat; this.cor = cor; this.cor2 = cor2; this.brilho = brilho; this.elmo = elmo; this.peito = peito; this.prot = prot; this.ten = ten; this.dur = dur; this.ef1 = ef1; this.ef2 = ef2; this.bonus = bonus;
    }

    private static void a(final String key, String nome, String est, String mat, final int cor, final int cor2, final int brilho, final int elmo, final int peito, int b, int c, int p, int e, float ten, int dur, int ef1, int ef2, String bonus, int raro) {
        final Armor s = new Armor(key, nome, est, mat, cor, cor2, brilho, elmo, peito, new int[]{b, c, p, e}, ten, dur, ef1, ef2, bonus); TODAS.add(s); final int nu = TODAS.size();
        String[] nm = PN.clone(); if (elmo == 5) nm[3] = "Chapéu"; else if (elmo == 6 || elmo == 9) nm[3] = "Capuz"; else if (elmo == 3) nm[3] = "Coroa"; else if (elmo == 7) nm[3] = "Óculos"; else if (elmo == 8) nm[3] = "Escafandro"; if (peito == 5 && elmo == 6) { nm[2] = "Manto"; }
        for (int i = 0; i < 4; i++) {
            final int k = i, det = i == 3 ? (elmo == 1 ? 1 : elmo == 2 || elmo == 9 ? 2 : elmo == 3 ? 3 : elmo == 4 || elmo == 8 || elmo == 7 ? 4 : 0) : i == 2 ? (peito > 4 ? peito - 4 : peito) : nu;
            Item it = Items.reg(new Item(PK[i] + "_" + key, nm[i] + " " + nome)).aba(9).pilha(1).raro(raro).icone(Tiles.def("i_" + PK[i] + "_" + key, q -> Blade.armadura(q, k, det, cor, cor2, brilho)));
            it.vestir = i; it.protecao = s.prot[i]; it.tenacidade = ten; it.durabilidade = DUR[i] * dur; it.armadura = s; it.reparo = mat; it.cura = raro * 5 + 8; s.pecas[i] = it;
            if (!bonus.isEmpty()) it.dica = "Conjunto completo: " + bonus;
        }
    }

    static void init() {
        a("couro", "de Couro", "tear", "couro", 0x9A6238, 0x6A4022, -1, 0, 3, 1, 2, 3, 1, 0, 5, -1, -1, "", 0);
        a("folhagem", "de Folhagem", "tear", "#folhas", 0x4E8A34, 0x8A6A3A, -1, 6, 5, 1, 1, 2, 1, 0, 6, Fx.REGENERACAO, -1, "regenera vida sob o sol", 1);
        a("osso", "de Osso", "bancada", "osso", 0xE4DCC0, 0x8A7E62, -1, 2, 2, 1, 3, 4, 2, 0, 9, Fx.ESPINHOS, -1, "devolve parte do dano", 0);
        a("cangaceiro", "de Cangaceiro", "tear", "couro", 0x8A5A2E, 0xE8B83A, 0xFFE070, 5, 3, 2, 3, 4, 2, 0, 12, Fx.FORCA, -1, "Força", 1);
        a("malha", "de Malha", "bancada", "corrente", 0xA8ACB4, 0x5A5E68, -1, 6, 0, 1, 4, 5, 2, 0, 15, -1, -1, "", 0);
        a("cobre", "de Cobre", "bancada", "cobre_lingote", 0xDE7E52, 0x8A4A30, -1, 0, 1, 1, 3, 4, 2, 0, 11, -1, -1, "imune a raios", 0);
        a("bronze", "de Bronze", "bancada", "bronze_lingote", 0xD2914A, 0x7A4A1E, -1, 1, 1, 2, 4, 5, 2, 0, 18, -1, -1, "", 0);
        a("ferro", "de Ferro", "bancada", "ferro_lingote", 0xD0D4DA, 0x7A808A, -1, 0, 0, 2, 5, 6, 2, 0, 15, -1, -1, "", 0);
        a("ouro", "de Ouro", "bancada", "ouro_lingote", 0xFBD24A, 0xC8501E, -1, 3, 3, 1, 3, 5, 2, 0, 7, Fx.SORTE, -1, "Sorte", 0);
        a("prata", "de Prata", "forja", "prata_lingote", 0xDDE8F2, 0x6A7AA8, -1, 1, 5, 2, 5, 5, 2, 0.5f, 16, Fx.REGENERACAO, -1, "regenera à noite", 1);
        a("aco", "de Aço", "forja", "aco_lingote", 0x8C939E, 0x3A4048, -1, 4, 4, 3, 5, 7, 3, 1, 26, -1, -1, "", 1);
        a("engenheiro", "de Engenheiro", "forja", "latao_lingote", 0xE2B450, 0x6A4022, 0x60E0F0, 7, 6, 2, 4, 5, 2, 0.5f, 20, Fx.PRESSA, -1, "Pressa", 1);
        a("mergulhador", "de Mergulhador", "forja", "cobre_lingote", 0xC8743E, 0x2E4A5A, 0x9AE0F0, 8, 6, 2, 3, 5, 3, 0, 18, Fx.RESPIRAR, -1, "respira debaixo d'água", 1);
        a("onca", "de Pele de Onça", "tear", "pele_onca", 0xE8A83A, 0x3A2410, 0xFFF08A, 9, 5, 2, 4, 5, 2, 0, 14, Fx.VELOCIDADE, Fx.VISAO, "Velocidade e visão noturna", 2);
        a("diamante", "de Diamante", "bancada", "diamante", 0x5CE6E2, 0x2A8A98, -1, 0, 1, 3, 6, 8, 3, 2, 33, -1, -1, "", 1);
        a("esmeralda", "de Esmeralda", "forja", "esmeralda", 0x2ED46E, 0xE8C84A, 0xB0FFD0, 3, 1, 3, 6, 7, 3, 1.5f, 30, Fx.SORTE, -1, "Sorte II", 2);
        a("rubi", "de Rubi", "forja", "rubi", 0xE22E50, 0x4A1420, 0xFFB0A0, 2, 4, 3, 6, 8, 3, 2, 31, Fx.ANTIFOGO, -1, "imune ao fogo", 2);
        a("safira", "de Safira", "forja", "safira", 0x2F62EA, 0xC8D8F0, 0xA0D0FF, 1, 5, 3, 6, 8, 3, 2, 31, Fx.RESPIRAR, -1, "respira e nada como peixe", 2);
        a("arcana", "Arcano", "altar", "la_roxo", 0x5A3A9A, 0xE8C84A, 0xE0A0FF, 6, 5, 2, 3, 5, 2, 1, 22, -1, -1, "mana regenera em dobro", 2);
        a("platina", "de Platina", "forja", "platina_lingote", 0xA6D8DE, 0x4A6A78, -1, 4, 1, 3, 6, 8, 3, 2.5f, 36, Fx.REGENERACAO, -1, "Regeneração", 2);
        a("titanio", "de Titânio", "forja", "titanio_lingote", 0x8E98AE, 0x2E3446, 0x70C0FF, 4, 4, 4, 7, 8, 4, 3, 42, Fx.RESISTENCIA, -1, "Resistência", 2);
        a("cobalto", "de Cobalto", "forja", "cobalto_lingote", 0x2B58CE, 0xE0E8F8, 0x8AB0FF, 1, 1, 3, 7, 8, 3, 2.5f, 34, Fx.VELOCIDADE, -1, "Velocidade II", 2);
        a("mithril", "de Mithril", "forja", "mithril_lingote", 0x86E2FC, 0xF0F4FA, 0xE0FAFF, 3, 5, 3, 7, 8, 4, 2.5f, 40, Fx.PLUMA, Fx.SALTO, "queda de pluma e supersalto", 3);
        a("adamante", "de Adamante", "forja", "adamante_lingote", 0xC63E6A, 0x2A1420, 0xFF90B0, 2, 2, 4, 8, 9, 4, 4, 60, Fx.RESISTENCIA, Fx.FORCA, "Resistência e Força", 3);
        a("abissalita", "de Abissalita", "ferreiro", "abissalita_lingote", 0x4A3844, 0xF07A2A, 0xFFB040, 2, 4, 4, 8, 9, 4, 4, 48, Fx.ANTIFOGO, Fx.FORCA, "imune ao fogo e à lava", 3);
        a("vazium", "de Vázium", "ferreiro", "vazium_lingote", 0x6A3AA8, 0x1A1024, 0xE0A0FF, 4, 5, 4, 8, 8, 4, 3.5f, 44, Fx.PLUMA, Fx.VISAO, "não sofre queda; escapa do vazio", 3);
        a("prisma", "de Prisma", "ferreiro", "prisma", 0xF4C8FF, 0x7AE0F0, 0xFFFFFF, 3, 2, 4, 7, 9, 4, 3, 42, Fx.SALTO, Fx.REGENERACAO, "supersalto e regeneração", 3);
        a("cronita", "de Cronita", "ferreiro", "cronita_lingote", 0x5ED2C2, 0xD8A83E, 0xC0FFF4, 7, 6, 4, 7, 9, 4, 3.5f, 46, Fx.PRESSA, Fx.VELOCIDADE, "Pressa e Velocidade II", 3);
        a("esporita", "de Esporita", "ferreiro", "esporita", 0x7EFFB2, 0x5A2A8A, 0xD0FFE8, 5, 2, 3, 7, 8, 4, 2, 38, Fx.REGENERACAO, Fx.ESPINHOS, "regenera no escuro e envenena agressores", 3);
        a("onirita", "de Onirita", "ferreiro", "onirita", 0xFF9EE2, 0xFFF4B0, 0xFFFFFF, 9, 5, 3, 7, 8, 4, 2, 38, Fx.PLUMA, Fx.SACIEDADE, "queda de pluma e saciedade", 3);
        a("nano", "Nanotecnológico", "montadora", "titanio_placa", 0x2A2E38, 0x40D8F0, 0x80F8FF, 4, 6, 4, 8, 9, 4, 3, 55, Fx.FORCA, Fx.VISAO, "Força, visão noturna e impulso", 3);
        a("estelar", "Estelar", "altar", "estelar_lingote", 0xB8C8FF, 0xFFE48A, 0xFFFFFF, 3, 7, 5, 9, 10, 5, 5, 90, Fx.REGENERACAO, Fx.RESISTENCIA, "voo livre, regeneração e resistência", 4);
        if (TODAS.size() < 24 || Blocks.total == 0) throw new IllegalStateException();
    }

    /** Conjunto completo vestido por alguém, ou null. */
    public static Armor conjunto(ItemStack[] v) {
        Armor s = null;
        for (int i = 0; i < 4; i++) { if (v[i] == null || v[i].item.armadura == null) return null; if (s == null) s = v[i].item.armadura; else if (s != v[i].item.armadura) return null; }
        return s;
    }
}
