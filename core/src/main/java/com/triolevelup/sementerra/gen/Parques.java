package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Quadros;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;
import java.util.List;

/**
 * O Parque Sementerra: uma vitrine com uma amostra de cada coisa do jogo, no mundo da semente "me surpreenda".
 * Aqui fica o que é fixo (pisos, muros, placas, trilhos, quadros, armas, criaturas); as máquinas são montadas por server.Parque.
 * Coordenadas: u = leste, v = sul, a partir do centro; dentro de um pavilhão, a = leste (-14 a 14) e c = sul (-12 muro, 2 beirada, 3 a 6 rua).
 */
public final class Parques {
    private Parques() {}
    /** O mesmo número que sai ao digitar "me surpreenda" no campo da semente. */
    public static final long SEMENTE = 129767205171987L;
    public static final int CX = -72, CZ = 208, /** Bloco do chão; as pessoas andam em Y + 1. */ Y = 80, RAIO = 84, ALAS = 15;
    /** Estação do trem: trilho do meio. */
    public static final int EST_H = 7, EST_V = 48;
    private static final int N = 2, S = 3, O = 4, L = 5;
    /** Letreiro, cor do muro, cor da letra. Linhas de sul para norte, colunas de oeste para leste. */
    private static final Object[][] ALA = {
            {"GARAGEM", "concreto_laranja", 1}, {"PRAÇA DO BROTO", "", 5}, {"LAGO DAS CAPIVARAS", "", 3},
            {"ÁGUA E VENTO", "concreto_azul", 3}, {"ENGRENAGENS", "terracota_marrom", 1}, {"RUBRITA", "concreto_vermelho", 14},
            {"ELETRICIDADE", "concreto_amarelo", 4}, {"VAPOR E FLUIDOS", "concreto_cinza", 0}, {"TUBOS E ENCOMENDAS", "concreto_ciano", 9},
            {"MAGIA", "concreto_roxo", 2}, {"LASERS", "concreto_preto", 5}, {"ROBÔS E DRONES", "bloco_aco", 8},
            {"PORTAIS", "rocha_negra_tijolos", 2}, {"ARSENAL", "pedra_vazia_tijolos", 4}, {"CRIATURAS", "concreto_verde", 5}};

    public static int ox(int i) { return CX + (i % 3 - 1) * 36; }
    public static int oz(int i) { return CZ + 40 - i / 3 * 19; }
    public static String nome(int i) { return (String) ALA[i][0]; }
    /** Nos jardins do Parque só moram os bichos do Parque. */
    public static boolean dentro(long seed, int dim, double x, double z) { return seed == SEMENTE && dim == 0 && Mth.sq(x - CX) + Mth.sq(z - CZ) < Mth.sq(RAIO + 12.0); }
    /** Onde nasce quem chega: em frente ao portão. */
    static int[] entrada() { return new int[]{CX, Y + 1, CZ + 62}; }

    /** Todas as peças, para refazer o que alguém quebrou. As 15 alas são as de índice 2 a 16. */
    public static List<Estrutura.Peca> pecas(Gerador g) { Estrutura e = new Estrutura(null, CX, Y, CZ); monta(g, e, new Rng(SEMENTE)); return e.pecas; }
    public static void fazer(Estrutura.Peca p, Obra o) { p.fazer(o, new Rng(p.semente)); }

    // ------------------------------------------------------------------ planta geral
    private static void peca(Estrutura e, Rng r, final int X, final int Z, int u0, int v0, int u1, int v1, int baixo, int alto, final Catalogo.Faz f) {
        e.add(new Estrutura.Peca() { @Override void fazer(Obra o, Rng q) { f.faz(new Mestre(o, X, Y + 1, Z, 0, 1, 1, q)); } }.caixa(X + u0, Y + 1 - baixo, Z + v0, X + u1, Y + 1 + alto, Z + v1), r);
    }
    static void monta(Gerador g, Estrutura e, Rng r) {
        e.nome = "Parque Sementerra"; for (int q = -1; q <= 1; q += 2) { final int s = q; peca(e, r, CX, CZ, s < 0 ? -21 : 15, -48, s < 0 ? -15 : 21, 47, 1, 9, m -> avenida(m, s)); }
        for (int i = 0; i < ALAS; i++) { final int k = i; peca(e, r, ox(i), oz(i), -14, -13, 14, 6, 6, 14, m -> { base(m, k); switch (k) { case 0: garagem(m); break; case 1: praca(m); break; case 2: lago(m); break; case 3: agua(m); break; case 4: engrenagens(m); break; case 5: rubrita(m); break; case 6: eletrica(m); break; case 7: vapor(m); break; case 8: tubos(m); break; case 9: magia(m); break; case 10: lasers(m); break; case 11: robos(m); break; case 12: portais(m); break; case 13: arsenal(m); break; default: criaturas(m); } }); }
        peca(e, r, CX, CZ, -56, 47, 56, 57, 1, 1, m -> pista(m, 0)); peca(e, r, CX, CZ, -56, -57, 56, -49, 1, 1, m -> pista(m, 1)); peca(e, r, CX, CZ, -57, -56, -51, 56, 1, 5, m -> pista(m, 2)); peca(e, r, CX, CZ, 51, -56, 57, 56, 1, 5, m -> pista(m, 3));
        peca(e, r, CX, CZ, -19, -51, 19, -49, 1, 20, m -> trilhos(m, 1)); for (int q = -1; q <= 1; q += 2) { final int s = q; peca(e, r, CX, CZ, s * 18, -50, s * 18, 48, 1, 9, m -> trilhos(m, s < 0 ? 2 : 3)); }
        peca(e, r, CX, CZ, -18, 44, 18, 53, 1, 20, Parques::portao); peca(e, r, CX, CZ, -19, 47, 19, 49, 1, 9, m -> trilhos(m, 0)); peca(e, r, CX, CZ, -52, 50, 52, 50, 1, 3, Parques::cercas); peca(e, r, CX, CZ, -54, 57, 40, 78, 1, 6, Parques::frente);
        peca(e, r, CX, CZ, -82, -18, -57, 18, 2, 8, Parques::reserva); peca(e, r, CX, CZ, 57, -26, 79, 26, 2, 10, Parques::fazenda); int[][] t = {{-47, 62}, {-60, 46}, {-61, 32}, {-61, -34}, {-58, -50}, {61, 42}, {60, 54}, {61, -36}, {58, -52}, {40, 62}, {46, 70}, {-30, 74}, {-6, 76}, {8, 76}, {-36, -62}, {-18, -64}, {0, -62}, {18, -64}, {36, -62}}; String[] mad = {"ipe", "jacaranda", "cerejeira", "ipe", "araucaria"};
        for (int i = 0; i < t.length; i++) { final int u = t[i][0], v = t[i][1]; final String k = mad[i % mad.length]; peca(e, r, CX, CZ, u - 7, v - 7, u + 7, v + 7, 1, 24, m -> { m.p(u, -1, v, "grama"); Arvores.gerar(m.o, m.X + u, m.Y, m.Z + v, k, m.r); }); }
    }
    private static void piso(Mestre m, int u0, int v0, int u1, int v1, String b) { m.cx(u0, -1, v0, u1, -1, v1, b); m.ar(u0, 0, v0, u1, 3, v1); }
    static void holo(Mestre m, int a, int h, int c, int tam, int alto, int cor, ItemStack item, String... l) { m.p(a, h, c, "projetor_holograma"); Data d = new Data().put("tam", tam).put("alto", alto); if (cor >= 0) d.put("cor", cor); for (int i = 0; i < l.length; i++) if (!l[i].isEmpty()) d.put("l" + i, l[i]); if (item != null) d.put("item", item.salvar()); m.dados(a, h, c, d); }
    /** Placa em pé na beirada, virada para a rua. */
    private static void aviso(Mestre m, int a, int c, String... l) { m.placa(a, 0, c, S, 0, "betula", 15, l); }

    /** Piso, muro com letreiro, colunas e rua da frente. */
    private static void base(Mestre m, int i) {
        String muro = (String) ALA[i][1]; int cor = (Integer) ALA[i][2]; m.cx(-14, -1, -12, 14, -1, 2, "quartzo_polida"); m.ar(-14, 0, -12, 14, 14, 6);
        for (int a = -14; a <= 14; a++) for (int c = 3; c <= 6; c++) m.p(a, -1, c, c == 3 || c == 6 ? "pedra_polida" : (a & 1) == 0 ? "pedra_ladrilhos" : "andesito_polida"); if (muro.isEmpty()) return;
        for (int a = -14; a <= 14; a++) { m.p(a, -1, 2, muro); m.p(a, -1, -11, muro); } for (int c = -11; c <= 2; c++) { m.p(-14, -1, c, muro); m.p(14, -1, c, muro); }
        m.cx(-14, 0, -12, 14, 5, -12, muro); m.cx(-14, 6, -12, 14, 6, -12, "quartzo_laje"); for (int a : new int[]{-14, 14}) { m.cx(a, 0, -12, a, 6, -12, "quartzo_pilar"); m.p(a, 7, -12, "lampada_branco"); m.cx(a, 0, 2, a, 2, 2, "quartzo_pilar"); m.p(a, 3, 2, "lampada_" + Blocks.COR[cor]); }
        if (i != 14) holo(m, i == 3 ? 6 : 0, 6, -12, 3, 2, cor, null, nome(i)); galeria(m, i);
    }
    /** Quadros grandes nas costas dos muros, para quem passa na rua de trás. */
    private static void galeria(Mestre m, int i) {
        if (i == 5 || i >= 12) return; int[] n = {-1, -1}; int k = i < 3 ? 0 : i - 2; List<Quadros.Obra> l = Quadros.TODAS; int a = 12; for (int q = 0; q < 2; q++) { Quadros.Obra b = l.get((k * 2 + q) % l.size()); m.quadro(a - (q == 0 ? 0 : 12), Math.min(4, 1 + b.h), -13, N, b); }
    }
    private static void avenida(Mestre m, int s) {
        int u0 = s < 0 ? -21 : 15; for (int v = -48; v <= 47; v++) for (int q = 0; q < 7; q++) { m.p(u0 + q, -1, v, q == 0 || q == 6 ? "tijolos" : q == 3 ? "travertino_ladrilhos" : (q + v & 1) == 0 ? "travertino_polida" : "travertino_ladrilhos"); for (int h = 0; h < 4; h++) m.p(u0 + q, h, v, Blocks.AR); }
        String[] f = {"tulipa_vermelha", "lavanda", "girassol", "hortensia", "rosa", "margarida", "estrelicia", "lirio"}; for (int k = 0; k < 8; k++) { int v = 44 - k * 12; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { m.p(s * 18 + a, -1, v + b, "grama"); if (a != 0 || b != 0) m.p(s * 18 + a, 0, v + b, f[(k * 2 + (s > 0 ? 1 : 0)) % f.length]); } }
    }
    /** Pista em volta do parque: 0 sul, 1 norte, 2 oeste, 3 leste. */
    private static void pista(Mestre m, int k) {
        if (k < 2) { int v0 = k == 0 ? 52 : -56; for (int u = -56; u <= 56; u++) for (int q = 0; q < 5; q++) faixa(m, u, v0 + q, q, u, Math.abs(u) > 51); if (k == 1) for (int u = -50; u <= 50; u++) for (int v = -51; v <= -49; v++) { m.p(u, -1, v, "pedra_ladrilhos"); m.ar(u, 0, v, u, 1, v); } else for (int u = -50; u <= 50; u++) { m.p(u, -1, 47, "pedra_ladrilhos"); for (int v = 48; v <= 51; v++) if (Math.abs(u) < 11) m.p(u, -1, v, "travertino_ladrilhos"); m.ar(u, 0, 47, u, 1, 51); } }
        else { int s = k == 2 ? -1 : 1; for (int v = -56; v <= 56; v++) { for (int q = 0; q < 5; q++) faixa(m, s < 0 ? -56 + q : 52 + q, v, q, v, Math.abs(v) > 51); m.p(s * 51, -1, v, "pedra_polida"); m.ar(s * 51, 0, v, s * 51, 1, v); if (Math.floorMod(v, 14) == 0 && Math.abs(v) > 19) { m.cx(s * 57, 0, v, s * 57, 3, v, "grade_ferro"); m.p(s * 57, 4, v, "lampada_amarelo"); } } }
    }
    private static void faixa(Mestre m, int u, int v, int q, int ao, boolean canto) { m.p(u, -1, v, !canto && q == 2 && Math.floorMod(ao, 6) < 3 ? "concreto_amarelo" : !canto && (q == 0 || q == 4) ? "concreto_branco" : "concreto_cinza"); m.ar(u, 0, v, u, 2, v); }

    // ------------------------------------------------------------------ trem de passeio
    /** Trilho com sua viga; imp = trilho impulsor sempre ligado. */
    private static void tr(Mestre m, int u, int h, int v, int forma, boolean imp) { m.p(u, h - 1, v, imp ? "bloco_rubrita" : Math.floorMod(u + v, 12) == 2 ? "lampada_amarelo" : "concreto_branco"); m.p(u, h, v, imp ? "trilho_eletrico" : "trilho", imp ? forma | 16 : forma); }
    private static void trilhos(Mestre m, int k) {
        int H = EST_H; if (k == 0) { for (int u = -17; u <= 17; u++) if (Math.abs(u) <= 1) { m.p(u, H - 1, EST_V, "quartzo_polida"); m.p(u, H, EST_V, "trilho_eletrico", 1); } else tr(m, u, H, EST_V, 1, u == -12 || u == -5); tr(m, -18, H, EST_V, 9, false); tr(m, 18, H, EST_V, 8, false); return; }
        if (k == 1) { for (int u = -17; u <= 17; u++) { int s = Math.abs(u), h = s >= 15 ? H : s <= 5 ? H + 9 : H + 14 - s; tr(m, u, h, -50, s >= 15 || s <= 5 ? 1 : u < 0 ? 2 : 3, u < -5 && u >= -14 && (u & 1) == 0); if (s % 4 == 2) for (int q = h - 2; q >= 0; q--) m.p(u, q, -50, q == h - 2 ? "quartzo_cinzelada" : "quartzo_pilar"); } tr(m, -18, H, -50, 6, false); tr(m, 18, H, -50, 7, false); return; }
        int u = k == 2 ? -18 : 18; for (int v = -49; v <= 47; v++) { tr(m, u, H, v, 0, Math.floorMod(v, 24) == 16); if (Math.floorMod(v, 12) == 8) { m.cx(u, 0, v, u, H - 3, v, "quartzo_pilar"); m.p(u, H - 2, v, "quartzo_cinzelada"); } }
    }
    /** Portão de entrada com a estação em cima. */
    private static void portao(Mestre m) {
        Block tj = Blocks.get("tijolos"), qz = Blocks.get("quartzo_polida"); for (int s = -1; s <= 1; s += 2) { int a = s < 0 ? -10 : 5, b = s < 0 ? -5 : 10; m.cx(a, 0, 45, b, 5, 51, tj); m.quinas(a, 0, 45, b, 5, 51, Blocks.get("quartzo_pilar")); m.cx(a, 0, 45, b, 0, 45, "granito_polida"); m.cx(a, 0, 51, b, 0, 51, "granito_polida"); for (int u = a + 1; u < b; u += 3) for (int h = 2; h <= 3; h++) { m.p(u, h, 51, "vidro_azul_claro"); m.p(u + 1, h, 51, "vidro_azul_claro"); m.p(u, h, 45, "vidro_azul_claro"); m.p(u + 1, h, 45, "vidro_azul_claro"); } m.cx(a + 1, 2, 46, b - 1, 3, 50, "lampada_amarelo"); }
        m.cx(-10, 6, 45, 10, 6, 51, "carvalho_escuro_tabuas"); m.cx(-10, 6, 51, 10, 6, 51, qz); m.cx(-10, 6, 45, 10, 6, 45, qz); for (int u = -4; u <= 4; u += 4) for (int v = 46; v <= 50; v += 4) m.p(u, 5, v, "lanterna"); m.cx(-4, 5, 51, -3, 5, 51, qz); m.cx(3, 5, 51, 4, 5, 51, qz); m.cx(-4, 5, 45, -3, 5, 45, qz); m.cx(3, 5, 45, 4, 5, 45, qz);
        m.ar(-10, 7, 45, 10, 11, 51); for (int u = -9; u <= 9; u++) { m.p(u, 7, 45, "carvalho_escuro_cerca"); m.p(u, 7, 51, "carvalho_escuro_cerca"); } for (int u : new int[]{-9, -3, 3, 9}) for (int v : new int[]{45, 51}) m.cx(u, 7, v, u, 10, v, "carvalho_escuro_descascado"); m.telhado(-11, 44, 11, 52, 11, true, Blocks.get("telha_verde_escada"), Blocks.get("telha_verde"), tj, false); m.cx(-9, 11, 46, 9, 11, 50, "carvalho_escuro_tabuas"); for (int u = -6; u <= 6; u += 4) m.p(u, 10, 50, "lanterna");
        // escadas dos dois lados
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 7; i++) for (int v = 50; v <= 51; v++) { int u = s * (17 - i); for (int h = 0; h < i; h++) m.p(u, h, v, tj); m.p(u, i, v, "quartzo_escada", s < 0 ? 3 : 1); m.ar(u, i + 1, v, u, i + 4, v); } for (int s = -1; s <= 1; s += 2) { m.ar(s * 10, 7, 50, s * 10, 9, 51); m.p(s * 9, 7, 50, Blocks.AR); m.p(s * 10, 7, 46, "carvalho_escuro_cerca"); m.p(s * 10, 7, 45, "carvalho_escuro_cerca"); m.p(s * 10, 7, 47, "carvalho_escuro_cerca"); m.p(s * 10, 7, 49, "carvalho_escuro_cerca"); }
        m.placa(-2, 7, 50, S, 0, "carvalho", 14, "TREM DO PARQUE", "Sente no carrinho:", "ele parte sozinho", "Agache para descer"); m.placa(2, 7, 46, N, 0, "carvalho", 14, "TREM DO PARQUE", "Sente no carrinho:", "ele parte sozinho", "Agache para descer"); m.p(-6, 7, 50, "cadeira", N); m.p(-7, 7, 50, "cadeira", N); m.p(6, 7, 46, "cadeira", S); m.p(7, 7, 46, "cadeira", S);
        m.moldura(-3, 9, 50, N, "moldura_luminosa", ItemStack.of("relogio")); m.moldura(3, 9, 46, S, "moldura_luminosa", ItemStack.of("relogio")); holo(m, 0, 16, 48, 3, 2, 5, null, "PARQUE SEMENTERRA");
        m.placa(-5, 2, 52, S, 8, "ipe", -1, "BEM-VINDO!", "Tudo aqui funciona:", "pode mexer à vontade"); m.placa(5, 2, 52, S, 8, "ipe", -1, "Quebrou? Escreva", "/parque refazer", "e tudo volta ao lugar"); m.placa(-8, 1, 52, S, 8, "ipe", -1, "Escada para o trem", "do lado esquerdo", "<--"); m.placa(8, 1, 52, S, 8, "ipe", -1, "Escada para o trem", "do lado direito", "-->");
    }
    private static void cercas(Mestre m) { for (int u = -50; u <= 50; u++) if (Math.abs(u) > 18) { m.p(u, 0, 50, "carvalho_folhas"); m.p(u, 1, 50, Math.floorMod(u, 5) == 0 ? "ipe_folhas" : "carvalho_folhas"); } }
    /** Largo de chegada, pista do avião e pátio do dirigível. */
    private static void frente(Mestre m) {
        m.disco(0, 62, -1, 6.4f, 0, Blocks.get("travertino_ladrilhos")); m.disco(0, 62, -1, 6.4f, 5.2f, Blocks.get("tijolos")); m.disco(0, 62, -1, 2.2f, 0, Blocks.get("marmore_polida")); for (int h = 0; h < 3; h++) m.disco(0, 62, h, 6.4f, 0, Blocks.AR); piso(m, -4, 57, 4, 58, "travertino_ladrilhos");
        piso(m, -52, 60, -12, 68, "concreto_cinza"); m.cx(-52, -1, 60, -12, -1, 60, "concreto_branco"); m.cx(-52, -1, 68, -12, -1, 68, "concreto_branco"); for (int u = -50; u < -24; u += 6) m.cx(u, -1, 64, u + 2, -1, 64, "concreto_branco"); piso(m, -11, 62, -7, 64, "travertino_ladrilhos");
        m.disco(24, 67, -1, 10.4f, 0, Blocks.get("pedra_ladrilhos")); m.disco(24, 67, -1, 10.4f, 9.2f, Blocks.get("concreto_amarelo")); m.disco(24, 67, -1, 4.2f, 3.2f, Blocks.get("concreto_branco")); for (int h = 0; h < 2; h++) m.disco(24, 67, h, 10.4f, 0, Blocks.AR); piso(m, 7, 62, 13, 64, "travertino_ladrilhos");
        m.placa(-10, 0, 61, S, 0, "carvalho", -1, "AVIÃO", "Sente no banco, acelere", "para a frente e puxe", "para cima (pular)"); m.placa(12, 0, 61, S, 0, "carvalho", -1, "DIRIGÍVEL", "Pular sobe, agachar desce", "Leva os amigos junto"); m.placa(-3, 0, 58, S, 0, "carvalho", -1, "COMO ANDAR", "PC: WASD, espaço, mouse", "Celular: bola da esquerda", "2 toques em pular: voar"); m.placa(3, 0, 58, S, 0, "carvalho", -1, "CHAME OS AMIGOS", "Menu > Abrir para a rede", "Mesmo Wi-Fi, eles entram", "e passeiam junto");
        for (int s = -1; s <= 1; s += 2) for (int v = 58; v <= 66; v += 8) { m.p(s * 7, -1, v, "pedra_polida"); m.cx(s * 7, 0, v, s * 7, 2, v, "grade_ferro"); m.p(s * 7, 3, v, "lampada_amarelo"); }
    }

    // ------------------------------------------------------------------ fileira 0
    private static void garagem(Mestre m) {
        m.cx(-13, -1, -10, 13, -1, 1, "concreto_cinza"); for (int a : new int[]{-14, -9, -4, 2, 8, 14}) if (Math.abs(a) < 14) m.cx(a, -1, -9, a, -1, -1, "concreto_amarelo"); for (int a = -14; a <= 14; a++) m.p(a, -1, 2, (a & 1) == 0 ? "concreto_amarelo" : "concreto_preto");
        String[][] t = {{"KART", "Leve e nervoso"}, {"CARRO", "4 lugares e porta-malas"}, {"TRATOR", "Ara e colhe andando"}, {"TUNELADORA", "Come pedra pela frente"}, {"HELICÓPTERO", "Sobe reto: segure pular"}}; int[] x = {-12, -7, -1, 5, 11}; for (int i = 0; i < 5; i++) m.placa(x[i], 2, -11, S, 8, "carvalho", -1, t[i][0], t[i][1], "Toque no banco para subir");
        aviso(m, 13, 2, "TODOS SÃO DE BLOCOS", "Monte o seu: chassi, rodas,", "motor, banco, volante", "e aperte com a chave"); m.cx(-13, 0, -11, -13, 1, -10, "bloco_ferro"); m.p(13, 0, -10, "bancada"); m.p(13, 0, -11, "barril", 1); m.p(12, 0, -11, "barril", 1);
    }
    private static void praca(Mestre m) {
        for (int a = -14; a <= 14; a++) for (int c = -11; c <= 2; c++) { double d = Math.sqrt(a * a + (c + 4) * (c + 4)); m.p(a, -1, c, d < 5.6 ? "marmore_polida" : d < 6.6 ? "tijolos" : (int) (d * 1.0) % 3 == 0 ? "travertino_polida" : "travertino_ladrilhos"); }
        // chafariz em volta do pedestal do cubo
        m.disco(0, -4, -1, 4.4f, 0, Blocks.get("ceramica_azul_claro")); m.disco(0, -4, 0, 4.4f, 3.5f, Blocks.get("quartzo_laje")); m.disco(0, -4, -1, 3.4f, 1.2f, Blocks.AGUA); m.disco(0, -4, -2, 4.4f, 0, Blocks.get("lampada_ciano")); m.disco(0, -4, -1, 1.1f, 0, Blocks.get("quartzo_polida"));
        // mural arco-íris: uma família por linha, uma cor por coluna
        String[] ord = {"vermelho", "laranja", "amarelo", "lima", "verde", "ciano", "azul_claro", "azul", "roxo", "magenta", "rosa", "branco", "cinza_claro", "cinza"}, fam = {"tijolo_", "ceramica_", "terracota_", "concreto_", "la_", "lampada_"};
        for (int a = -14; a <= 14; a++) for (int h = 0; h < 6; h++) m.p(a, h, -12, fam[h] + ord[Math.min(13, (a + 14) / 2)]); m.cx(-14, 6, -12, 14, 6, -12, "quartzo_laje"); galeria(m, 1);
        for (int s = -1; s <= 1; s += 2) { for (int c = -9; c <= 0; c += 9) { for (int a = 10; a <= 13; a++) { m.p(s * a, -1, c, "grama"); m.p(s * a, 0, c, new String[]{"rosa", "girassol", "lavanda", "tulipa_vermelha"}[a - 10]); } } m.p(s * 9, 0, -7, "cadeira", s < 0 ? L : O); m.p(s * 9, 0, -6, "cadeira", s < 0 ? L : O); m.p(s * 9, 0, -2, "cadeira", s < 0 ? L : O); m.p(s * 9, 0, -1, "cadeira", s < 0 ? L : O); m.cx(s * 8, 0, -11, s * 8, 2, -11, "grade_ferro"); m.p(s * 8, 3, -11, "lampada_amarelo"); m.cx(s * 14, 0, 2, s * 14, 2, 2, "grade_ferro"); m.p(s * 14, 3, 2, "lampada_amarelo"); }
        m.placa(-7, 0, 1, S, 0, "ipe", -1, "MAPA DO PARQUE (oeste)", "Garagem, Água e Vento,", "Eletricidade, Magia,", "Portais e a Reserva"); m.placa(0, 0, 2, S, 0, "ipe", -1, "MAPA DO PARQUE (centro)", "Praça, Engrenagens,", "Vapor, Lasers", "e o Arsenal"); m.placa(7, 0, 1, S, 0, "ipe", -1, "MAPA DO PARQUE (leste)", "Lago, Rubrita, Tubos,", "Robôs, Criaturas", "e a Fazenda");
        m.morador("bibliotecario", -11, 0, -4, 5); m.morador("cartografo", 11, 0, -5, 5); m.fixo("cachorro", 6, 0, 0, 7); m.fixo("gato", -6, 0, 0, 7);
    }
    private static void lago(Mestre m) {
        for (int a = -14; a <= 14; a++) for (int c = -12; c <= 2; c++) { float d = Mth.sqrt(Mth.sq(a / 12.6f) + Mth.sq((c + 5) / 6.4f)); m.p(a, -1, c, d < 1 ? "agua" : d < 1.16f ? "areia" : "grama"); if (d < 1) { int f = d < 0.55f ? 4 : d < 0.8f ? 3 : 2; for (int q = 2; q <= f; q++) m.p(a, -q, c, "agua"); m.p(a, -f - 1, c, (a + c & 3) == 0 ? "argila" : "areia"); m.p(a, -f - 2, c, "pedra"); } }
        for (int[] q : new int[][]{{-9, -7}, {-10, -4}, {8, -8}, {10, -5}, {7, -2}, {-6, -1}, {3, -10}}) m.p(q[0], 0, q[1], "vitoria_regia"); for (int[] q : new int[][]{{-13, -5}, {-12, -8}, {13, -6}, {12, -2}, {-11, -1}}) m.p(q[0], 0, q[1], "taboa"); for (int c = -3; c <= 2; c++) for (int a = -1; a <= 1; a++) m.p(a, 0, c, "ipe_laje"); for (int c = -3; c <= 1; c += 2) for (int s = -1; s <= 1; s += 2) m.p(s * 2, 0, c, "ipe_cerca"); m.p(-2, 1, -3, "lanterna", 1); m.p(2, 1, -3, "lanterna", 1);
        aviso(m, 4, 2, "LAGO DAS CAPIVARAS", "Lancha no fim do píer.", "Vara de pesca? Use", "o inventário criativo"); holo(m, 0, 0, -12, 3, 3, 3, null, nome(2)); for (int i = 0; i < 4; i++) m.fixo("capivara", -12 + i * 7, 0, i == 0 || i == 3 ? 0 : -12, 9); m.fixo("pato", 6, 0, -5, 7); m.fixo("pato", -6, 0, -6, 7); m.fixo("jabuti", 11, 0, 1, 5); m.fixo("tucunare", 5, -3, -5, 8); m.fixo("tucunare", -4, -3, -6, 8); m.fixo("pirarucu", 0, -3, -7, 8); m.fixo("boto", -5, -3, -4, 8);
    }

    // ------------------------------------------------------------------ fileiras 1 a 3: chão e avisos das máquinas
    private static void agua(Mestre m) {
        for (int a = -8; a <= 10; a++) for (int c = -7; c <= -5; c++) { m.p(a, -2, c, "ardosia_polida"); m.p(a, -1, c, a == 6 || a == 10 ? "basalto_polida" : a > 6 ? "lava" : "agua"); }
        // aqueduto, com um pilar entre cada roda
        m.cx(-8, 6, -9, 10, 6, -9, "calcario_tijolos"); for (int a : new int[]{-8, -4, 0, 6, 10}) m.cx(a, 0, -9, a, 5, -9, "calcario_pilar");
        // torre do moinho de vento
        for (int a = -12; a <= -10; a += 2) for (int c = -11; c <= -10; c++) m.cx(a, 0, c, a, 15, c, "tijolos"); m.cx(-12, 15, -11, -10, 15, -10, "tijolos");
        aviso(m, -6, 0, "RODA D'ÁGUA", "A água que cai gira a roda", "e o dínamo faz a luz"); aviso(m, -2, 0, "RODA DE COBRE", "Mais leve: gira o dobro"); aviso(m, 3, 0, "RODA GRANDE", "Lenta, com força em dobro"); aviso(m, 8, 0, "RODA DE MAGMA", "Movida a lava"); aviso(m, 12, 0, "RODA ESTELAR", "Só gira à noite,", "com o céu aberto"); aviso(m, -11, 0, "MOINHO DE VENTO", "Panos + rolamento.", "O eixo desce e gira", "a pedra que faz farinha");
    }
    private static void engrenagens(Mestre m) {
        m.cx(1, 0, -7, 11, 0, -6, "pedra_polida"); aviso(m, -11, -5, "TREM DE ENGRENAGENS", "Pequena com grande dobra", "a velocidade e", "divide a força"); aviso(m, -10, 2, "ESTEIRAS", "O que cai em cima anda"); aviso(m, 2, 0, "PRENSA", "Lingote vira placa"); aviso(m, 4, 0, "SERRA", "1 tronco = 6 tábuas"); aviso(m, 6, 0, "TRITURADOR", "Minério rende em dobro"); aviso(m, 8, 0, "COLHEITADEIRA", "Colhe sozinha"); aviso(m, 10, 0, "PLANTADEIRA", "Ara e planta sozinha"); aviso(m, 12, 0, "MOEDOR e MISTURADOR", "Farinha e ligas");
        aviso(m, -1, 1, "MANIVELA", "Suba na hélice e gire", "a manivela: o vento", "levanta você");
    }
    private static void rubrita(Mestre m) {
        m.cx(-13, -1, -10, 13, -1, 1, "concreto_cinza_claro"); String[][] p = {{"PORTA E", "Acende com as duas"}, {"PORTA OU", "Basta uma"}, {"OU-EXCLUSIVO", "Só uma, nunca as duas"}, {"NÃO-E", "Apaga com as duas"}}; for (int i = 0; i < 4; i++) aviso(m, -12 + i * 4, -6, p[i][0], p[i][1], "Mexa nas alavancas");
        aviso(m, 4, -6, "CONTADOR", "Relógio > contador > visor", "Conta de 0 a 15"); aviso(m, 7, -6, "CARA OU COROA", "Aperte o botão"); aviso(m, 13, -5, "PASSAGEM SECRETA", "A alavanca abre o muro", "com pistões e rádio"); aviso(m, -5, 2, "PIANO", "Pise nas placas", "Dó ré mi fá sol lá si dó"); aviso(m, -14, -5, "CAIXA DE MÚSICA", "O botão toca Beethoven:", "Ode à Alegria, só com", "repetidores e notas");
    }
    private static void eletrica(Mestre m) {
        aviso(m, -8, 0, "GERADORES", "Carvão, sol, lava,", "vento e urânio.", "Os cabos levam a energia"); aviso(m, -5, 0, "FORNOS E MÁQUINAS", "Forno, indução, triturador,", "compressor, serraria,", "centrífuga, fundidora..."); aviso(m, -1, 0, "REATOR NUCLEAR", "Sem água ele explode!", "Aqui o parque enche o", "tanque dele sozinho"); aviso(m, 4, 0, "ACUMULADORES", "Guardam para a noite.", "Clique para ver a carga"); aviso(m, 7, 0, "TORRE TESLA", "Raio em quem é do mal");
    }
    private static void vapor(Mestre m) {
        aviso(m, -8, 0, "BOMBA", "Puxa água do tanque", "e empurra pelos canos"); aviso(m, -4, 0, "CALDEIRA", "Água + fogo = vapor"); aviso(m, 1, 0, "TURBINA E MOTOR A VAPOR", "Um faz energia,", "o outro gira eixos"); aviso(m, 6, 0, "PETRÓLEO", "Refinaria e gerador", "a combustão"); aviso(m, -11, -2, "TANQUES", "Água, lava, óleo, seiva,", "vapor... cabe de tudo");
    }
    private static void tubos(Mestre m) {
        m.cx(-9, 0, -8, 11, 0, -8, "cristalito_polida"); aviso(m, -11, -3, "CENTRAL", "O extrator tira do baú", "e manda pela rede"); for (int i = 0; i < 4; i++) aviso(m, -6 + i * 5, -3, new String[]{"FERRO", "MADEIRA", "MAÇÃS", "DIAMANTES"}[i], "O filtro só deixa", "passar este item"); aviso(m, 11, -3, "TERMINAL", "Procure e peça qualquer", "coisa guardada na rede"); aviso(m, -3, 1, "TUBO COLETOR", "Jogue um item no chão", "(tecla Q) aqui perto", "e veja sumir"); aviso(m, 5, 1, "CIRCUITO SEM FIM", "Os baús devolvem tudo", "por baixo: nunca para");
    }
    private static void magia(Mestre m) {
        aviso(m, -6, 1, "CRISTAIS DE MANA", "Bebem a luz das flores", "em volta"); aviso(m, 0, 1, "PISCINA DE MANA", "Jogue um item nela:", "alguns se transformam"); aviso(m, 5, 1, "TOTENS", "Cura, voo, sorte, chuva,", "tempo... toque para", "ver até onde alcança"); aviso(m, 10, 1, "ENCANTAR", "Mesa + estantes =", "33 encantamentos"); m.cx(9, 0, -9, 13, 1, -9, "estante_magica"); m.cx(13, 0, -8, 13, 1, -5, "estante_magica"); m.p(11, 0, -7, "mesa_encantamento"); m.p(10, 0, -5, "altar"); m.p(12, 0, -4, "suporte_pocoes"); m.p(9, 0, -8, "lanterna_almas");
    }
    private static void lasers(Mestre m) {
        m.cx(-13, -1, -10, 13, -1, 1, "obsidiana_polida"); aviso(m, -8, 1, "SETE CORES", "Cada cor faz uma coisa:", "calor, frio, corte..."); aviso(m, 0, 2, "PRISMA E ESPELHOS", "O prisma abre a luz.", "Toque no espelho", "para girar"); aviso(m, 7, 1, "DIVISOR E FILTRO", "Um feixe vira dois;", "o filtro muda a cor"); aviso(m, -4, 1, "RECEPTOR", "Luz vira sinal", "ou eletricidade");
    }
    private static void robos(Mestre m) {
        m.cx(-13, -1, -10, 13, -1, 1, "concreto_cinza_claro"); aviso(m, -9, 1, "DRONES", "Levam caixas de uma", "doca para a outra"); aviso(m, -3, 1, "ROBÔS AJUDANTES", "Cortam, colhem, guardam", "e lutam por você"); aviso(m, 3, 1, "TORRETA", "Mira sozinha", "nos monstros"); aviso(m, 12, 1, "CAMPO DE FORÇA", "Monstro não passa,", "amigo passa");
    }

    // ------------------------------------------------------------------ fileira 4: mostruários
    private static final String[][] PORTAL = {{"portal_abismo", "obsidiana", "O ABISMO", "Lava, fortalezas e brasas", "14"}, {"portal_vazio", "pedra_vazia_tijolos", "O VAZIO ESTELAR", "Ilhas no céu e o dragão", "10"}, {"portal_crisalia", "bloco_ametista", "CRISÁLIA", "Um mundo de cristal", "3"}, {"portal_engrenaria", "bloco_latao", "ENGRENÁRIA", "Tudo é máquina viva", "4"}, {"portal_micelia", "chapeu_vermelho", "MICÉLIA", "Floresta de cogumelos", "5"}, {"portal_semente", "prismita_tijolos", "SONHOS", "Doces, nuvens e pesadelos", "6"}, {"portal_semente", "prismita_tijolos", "MUNDO-SEMENTE", "Um de um número sem fim", "2"}};
    private static void portais(Mestre m) {
        m.cx(-14, -1, -11, 14, -1, 2, "rocha_negra_ladrilhos"); m.cx(-14, -1, 1, 14, -1, 1, "lampada_roxo"); for (int i = 0; i < 7; i++) { String[] q = PORTAL[i]; int a = -14 + i * 4; m.cx(a, 0, -8, a + 3, 4, -8, q[1]); m.cx(a, 0, -7, a + 3, 0, -7, Blocks.get("rocha_negra_escada"), 2); for (int k = 1; k <= 2; k++) for (int h = 1; h <= 3; h++) { m.p(a + k, h, -8, q[0], 1); if (i >= 5) m.dados(a + k, h, -8, new Data().put("a", i == 5 ? 6 : Dimension.SEMENTE + 2026)); } holo(m, a + (i < 4 ? 1 : 2), 5, -8, 0, 0, Integer.parseInt(q[4]), null, q[2]); aviso(m, a + 1, -3, q[2], q[3], "Entre e espere um pouco"); }
        m.cx(14, 0, -8, 14, 4, -8, "rocha_negra_pilar"); aviso(m, 0, 1, "PORTAIS DE VERDADE", "Do outro lado nasce outro", "portal para voltar.", "Lá é perigoso: use /parque");
    }
    /** Tudo o que corta, em ordem; depois arcos, cajados, escudos e bugigangas. */
    private static List<Item> armas() {
        List<Item> l = new ArrayList<Item>(); for (Item i : Items.ALL) if (i.ferramenta == com.triolevelup.sementerra.item.Tool.ESPADA) l.add(i); for (String k : new String[]{"arco", "arco_longo", "arco_osso", "arco_titanio", "arco_estelar", "besta", "besta_repetidora", "cajado_fogo", "cajado_gelo", "cajado_raio", "cajado_cura", "cajado_vento", "cajado_terra", "cajado_vazio", "cajado_luz", "cajado_almas", "cajado_estelar", "escudo_madeira", "escudo_ferro", "escudo_titanio", "escudo_prisma", "mochila_jato", "planador", "asas_estelares", "furadeira", "motosserra", "gancho", "luneta", "martelo_adamante", "foice_estelar"}) l.add(Items.get(k)); return l;
    }
    /** Os conjuntos de armadura, na ordem do registro. */
    static List<String> conjuntos() { List<String> l = new ArrayList<String>(); for (Item i : Items.ALL) if (i.key.startsWith("peitoral_")) l.add(i.key.substring(9)); return l; }
    private static void arsenal(Mestre m) {
        m.cx(-13, -1, -10, 13, -1, 1, "rocha_negra_polida"); m.cx(-14, 7, -12, 14, 7, -12, "pedra_vazia_tijolos"); m.cx(-14, 6, -12, 14, 6, -12, "pedra_vazia_tijolos"); m.cx(-14, 8, -12, 14, 8, -12, "quartzo_laje"); m.p(-14, 8, -12, "lampada_branco"); m.p(14, 8, -12, "lampada_branco"); holo(m, 0, 8, -12, 3, 2, 4, null, nome(13)); for (int c = -10; c <= 2; c++) for (int a = -2; a <= 2; a++) if (c < 3) m.p(a, 0, c, a == -2 || a == 2 ? "tapete_amarelo" : "tapete_vermelho");
        List<Item> l = armas(); int col = 27; for (int i = 0; i < l.size() && i < col * 6; i++) { int a = -13 + i % col, h = 6 - i / col; m.moldura(a, h, -11, S, i % 9 == 4 ? "moldura_luminosa" : "moldura", new ItemStack(l.get(i), 1)); }
        List<String> q = conjuntos(); int n = Math.min(32, q.size()); String[] pc = {"botas_", "calca_", "peitoral_", "elmo_"}; for (int i = 0; i < n; i++) { int lado = i % 2 == 0 ? -1 : 1, k = i / 2, fila = k / 8, c = -9 + k % 8, a = lado * (13 - fila * 3), h = fila == 0 ? 1 : 0; if (fila == 0) m.p(a, 0, c, "pedra_vazia_polida"); ItemStack[] v = new ItemStack[6]; for (int j = 0; j < 4; j++) v[j] = ItemStack.of(pc[j] + q.get(i)); Item e = Items.achar("espada_" + q.get(i)); if (e != null) v[4] = new ItemStack(e, 1); m.suporte(a, h, c, lado < 0 ? L : O, i * 5 % 12, v); }
        for (int s = -1; s <= 1; s += 2) m.cx(s * 13, 0, -1, s * 13, 0, -1, "pedra_vazia_polida"); m.cx(0, 0, -3, 0, 1, -3, "quartzo_cinzelada"); holo(m, 0, 2, -3, 3, 0, 4, ItemStack.of("excalibur")); aviso(m, -5, 1, "101 ESPADAS", "Agache e clique numa", "moldura para pegar"); aviso(m, 5, 1, "32 ARMADURAS", "Clique na peça para", "pegar. Agachado e de mãos", "vazias: vista tudo");
    }
    /** Criaturas do museu: as comuns, na ordem do bestiário. */
    static List<Species> comuns() { List<Species> l = new ArrayList<Species>(); for (Species s : Species.TODAS) if (!s.oculta && !s.chefe && Items.achar("ovo_" + s.key) != null) l.add(s); return l; }
    static List<Species> chefes() { List<Species> l = new ArrayList<Species>(); for (Species s : Species.TODAS) if (s.chefe && Items.achar("ovo_" + s.key) != null) l.add(s); return l; }
    private static void criaturas(Mestre m) {
        for (int f = 0; f < 6; f++) { int c = -1 - f * 2; if (f > 0) m.cx(-14, 0, c - 1, 14, f - 1, c, f % 2 == 0 ? "jade_polida" : "calcario_polida"); if (f > 0) { m.cx(-14, f - 1, c, 14, f - 1, c, "quartzo_polida"); for (int a = -1; a <= 1; a++) m.p(a, f - 1, c + 1, "quartzo_escada", 2); } }
        List<Species> l = comuns(); int k = 0; for (int f = 0; f < 6; f++) for (int a = -14; a <= 14; a++) { if (Math.abs(a) <= 1) continue; if (k >= l.size()) break; holo(m, a, f, -1 - f * 2 - (f == 5 ? 0 : 0), 0, 0, 5, ItemStack.of("ovo_" + l.get(k++).key)); }
        List<Species> b = chefes(); m.cx(-14, 6, -12, 14, 6, -12, "quartzo_polida"); for (int i = 0; i < b.size() && i < 10; i++) holo(m, -13 + i * 3 - (i > 4 ? 1 : 0), 7, -12, 3, 0, 14, ItemStack.of("ovo_" + b.get(i).key)); aviso(m, -3, 1, "MUSEU DAS CRIATURAS", "Olhe para um projetor", "e leia o nome.", "Lá em cima: os chefes"); aviso(m, 3, 1, "QUER UMA?", "Pegue o ovo dela no", "inventário criativo"); holo(m, 0, 0, 2, 2, 5, 5, null, nome(14));
    }

    // ------------------------------------------------------------------ fora da pista
    /** Cercado das criaturas-semente: cada DNA é um bicho que não existe em outro mundo. */
    private static void reserva(Mestre m) {
        for (int u = -81; u <= -60; u++) for (int v = -16; v <= 16; v++) { boolean b = u == -81 || u == -60 || Math.abs(v) == 16; m.p(u, -1, v, b ? "pedra_polida" : "grama"); m.ar(u, 0, v, u, 3, v); if (b && !(u == -60 && Math.abs(v) <= 1)) { m.p(u, 0, v, "ipe_cerca"); m.p(u, 1, v, "ipe_cerca"); if (Math.floorMod(u + v, 8) == 0) m.p(u, 2, v, "lanterna"); } }
        for (int v = -1; v <= 1; v++) { m.p(-60, 0, v, "ipe_portao", 1); m.cx(-59, -1, v, -57, -1, v, "travertino_ladrilhos"); m.ar(-59, 0, v, -57, 2, v); } for (int u = -76; u <= -70; u++) for (int v = -3; v <= 3; v++) if (Mth.sq(u + 73) + Mth.sq(v) < 11) { m.p(u, -1, v, "agua"); m.p(u, -2, v, "areia"); }
        m.placa(-58, 0, -3, L, 0, "ipe", -1, "RESERVA DAS SEMENTES", "Cada bicho nasceu de um", "DNA sorteado: não há", "outro igual no mundo"); m.placa(-58, 0, 3, L, 0, "ipe", -1, "CRIE OS SEUS", "Seringa + sequenciador", "+ incubadora misturam", "dois DNAs num filhote"); m.p(-59, 0, -5, "sequenciador", L); m.p(-59, 0, 5, "incubadora", L); holo(m, -60, 2, -3, 2, 1, 2, null, "RESERVA DAS SEMENTES");
        int n = 0; for (long d = 1; n < 12 && d < 4000; d++) { long dna = Rng.mix(d * 0x9E3779B97F4A7C15L ^ SEMENTE); if (Genome.indole(dna) == 3 || Genome.anda(dna) != 0 || Genome.corpo(dna).larg() > 2.6f) continue; m.mob("semente", -78 + n % 4 * 5, 0, -12 + n / 4 * 10 + (n % 2) * 3, new Data().put("pers", true).put("dna", dna).put("cx", m.X - 70).put("cy", m.Y).put("cz", m.Z).put("cr", 12)); n++; }
    }
    private static void fazenda(Mestre m) {
        List<Block> cu = new ArrayList<Block>(); for (Block b : Blocks.ALL) if (b != null && b.key.startsWith("cultivo_") && !b.key.endsWith("bagalume") && !b.key.endsWith("solanita")) cu.add(b);
        for (int u = 60; u <= 78; u++) for (int v = -24; v <= 24; v++) { boolean b = u == 60 || u == 78 || Math.abs(v) == 24; m.p(u, -1, v, b ? "pedra_polida" : "grama"); m.ar(u, 0, v, u, 3, v); if (b && !(u == 60 && Math.abs(v) <= 1)) { m.p(u, 0, v, "carvalho_cerca"); if (Math.floorMod(u + v, 8) == 0) m.p(u, 1, v, "lanterna"); } } for (int v = -1; v <= 1; v++) { m.p(60, 0, v, "carvalho_portao", 1); m.cx(57, -1, v, 77, -1, v, "caminho"); m.ar(57, 0, v, 59, 2, v); }
        for (int i = 0; i < 20; i++) { int u = 62 + i % 4 * 4, v = -22 + i / 4 * 4; Block b = cu.get(i % cu.size()); m.cx(u, -1, v, u + 2, -1, v + 2, Blocks.TERRA_ARADA, 7); m.cx(u, 0, v, u + 2, 0, v + 2, b, 4); m.p(u + 1, -1, v + 1, "agua"); m.p(u + 1, 0, v + 1, "vitoria_regia"); } m.p(76, 0, -4, "boneco_espantalho", O); m.p(61, 0, -2, "feno"); m.p(61, 0, -3, "feno"); m.p(61, 1, -3, "feno");
        String[] bi = {"vaca", "porco", "ovelha", "galinha", "cavalo", "cabra"}; for (int i = 0; i < 6; i++) { int u = i % 2 == 0 ? 61 : 70, v = 3 + i / 2 * 7; for (int a = 0; a <= 8; a++) for (int c = 0; c <= 6; c++) if (a == 0 && u > 61 || c == 0 || a == 8 && u < 70) m.p(u + a - (u > 61 ? 1 : 0), 0, v + c, "carvalho_cerca"); m.p(u + 3, 0, v, "carvalho_portao", 0); for (int k = 0; k < 3; k++) m.fixo(bi[i], u + 2 + k * 2, 0, v + 3 + k % 2, 4); m.p(u + 5, 0, v + 5, "feno"); }
        m.placa(58, 0, -3, O, 0, "carvalho", -1, "FAZENDA", "18 plantações diferentes", "e os bichos do sítio"); m.placa(58, 0, 3, O, 0, "carvalho", -1, "COLHEITA RÁPIDA", "Clique na planta madura:", "colhe e já replanta"); m.morador("fazendeiro", 64, 0, -1, 9); holo(m, 60, 2, -3, 2, 1, 4, null, "FAZENDA");
    }
}
