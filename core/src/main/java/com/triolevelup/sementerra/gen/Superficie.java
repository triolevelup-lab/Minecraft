package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;

/** Construções soltas pela superfície. */
final class Superficie {
    private Superficie() {}
    private static final int N = 2, S = 3, O = 4, L = 5;
    private static Block b(String k) { return Blocks.get(k); }

    static void piramide(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 27, 27, e.y, 16, 24, m -> {
            Block a = b("arenito"), p = b("arenito_polida"), c = b("arenito_cinzelada"), t = b("terracota_laranja"), z = b("terracota_azul"), tj = b("arenito_tijolos"); m.base(0, 0, 26, 26, 0, a);
            for (int i = 0; i < 12; i++) m.cx(i + 1, 1 + i, i + 1, 25 - i, 1 + i, 25 - i, i % 4 == 3 ? t : i % 2 == 0 ? a : tj); m.p(13, 13, 13, "bloco_ouro");
            for (int i = 0; i < 9; i++) m.ar(i + 3, 1 + i, i + 3, 23 - i, 1 + i, 23 - i); m.cx(3, 0, 3, 23, 0, 23, p); for (int i = -4; i <= 4; i++) { int q = 4 - Math.abs(i); m.cx(13 - q, 0, 13 + i, 13 + q, 0, 13 + i, t); } m.cx(12, 0, 12, 14, 0, 14, z); m.p(13, 0, 13, t);
            for (int s = 0; s < 2; s++) { int x = s * 20; m.cx(x + 1, 0, 21, x + 5, 13, 25, p); m.ar(x + 2, 1, 22, x + 4, 12, 24); m.paredes(x + 1, 14, 21, x + 5, 14, 25, b("arenito_muro")); m.cx(x + 1, 5, 25, x + 5, 5, 25, t); m.cx(x + 1, 9, 25, x + 5, 9, 25, z); m.p(x + 3, 7, 25, c); m.ar(x + 3, 11, 25, x + 3, 11, 25); m.ar(s == 0 ? 5 : 21, 1, 22, s == 0 ? 6 : 20, 2, 22); for (int y = 1; y <= 13; y++) m.p(x + 2, y, 22, "escada_mao", S); }
            m.cx(10, 1, 22, 16, 7, 25, p); m.ar(12, 1, 19, 14, 4, 26); m.cx(11, 6, 26, 15, 6, 26, t); m.p(13, 6, 26, z); m.p(11, 3, 26, "tocha", S); m.p(15, 3, 26, "tocha", S); for (int i = 0; i < 4; i++) { int x = i % 2 == 0 ? 7 : 19, q = i < 2 ? 7 : 18; m.cx(x, 1, q, x, 5, q, "arenito_pilar"); m.p(x, 6, q, c); }
            // câmara do tesouro, com armadilha
            m.cx(8, -14, 8, 18, -1, 18, a); m.ar(9, -13, 9, 17, -2, 17); m.ar(12, -2, 12, 14, -1, 14); m.cx(9, -14, 9, 17, -14, 17, p); m.cx(12, -15, 12, 14, -15, 14, "tnt"); m.p(13, -13, 13, "placa_pedra"); for (int i = 0; i < 4; i++) { int d = Dir.H[i], x = 13 + Dir.X[d] * 4, q = 13 + Dir.Z[d] * 4; m.p(x, -12, q, Blocks.AR); m.bau(x, -13, q, Dir.opp(d), "templo_deserto"); m.p(x, -10, q, c); m.p(x + Dir.X[d], -10, q + Dir.Z[d], c); }
            m.cx(9, -13, 9, 9, -4, 9, "arenito_pilar"); m.cx(17, -13, 17, 17, -4, 17, "arenito_pilar"); m.cx(9, -13, 17, 9, -4, 17, "arenito_pilar"); m.cx(17, -13, 9, 17, -4, 9, "arenito_pilar"); m.p(9, -3, 13, "lanterna_almas"); m.gerador(13, -13, 10, "mumia"); for (int i = 0; i < 3; i++) m.fixo(i == 0 ? "escaravelho" : "mumia", 9 + i * 4, 1, 9, 12); if (m.r.nextInt(3) == 0) m.gerador(13, 1, 6, "escaravelho");
        });
    }

    static void selva(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 17, 21, e.y, 14, 20, m -> {
            Block[] mu = {b("pedregulho_musgoso"), b("pedregulho_musgoso"), b("pedra_tijolos_musgosos"), b("pedregulho"), b("musgo")}; m.base(0, 0, 16, 20, 0, mu[0]); for (int i = 0; i < 4; i++) m.mx(i, 1 + i * 3, i, 16 - i, 3 + i * 3, 18 - i, mu); m.ar(3, 1, 3, 13, 6, 15); m.ar(5, 7, 5, 11, 10, 13); m.ar(7, 1, 15, 9, 4, 20);
            for (int i = 0; i < 9; i++) for (int x = 6; x <= 10; x++) { m.p(x, i + 1, 20 - i > 11 ? 20 - i : 11, Blocks.AR); } for (int i = 0; i < 4; i++) { m.cx(5, 1, 19 - i, 5, 1 + i, 19 - i, mu[0]); m.cx(11, 1, 19 - i, 11, 1 + i, 19 - i, mu[0]); } m.mx(3, 0, 3, 13, 0, 15, mu); for (int z = 5; z < 15; z += 4) for (int s = 0; s < 2; s++) { int x = 5 + s * 6; m.cx(x, 1, z, x, 6, z, "pedra_tijolos_musgosos"); m.p(x, 3, z, "pedra_cinzelada"); }
            m.p(7, 0, 9, "magma"); m.cx(6, 1, 4, 10, 1, 5, "pedra_tijolos_musgosos"); m.p(8, 2, 4, "jade_cinzelada"); m.p(8, 3, 4, "bloco_esmeralda"); m.p(7, 2, 4, "lanterna"); m.p(9, 2, 4, "lanterna"); m.bau(4, 1, 4, S, "templo_selva"); m.gerador(12, 1, 4, "aranha_caverna"); m.cx(4, 4, 10, 4, 4, 10, "teia"); m.p(12, 5, 12, "teia"); m.p(9, 6, 14, "teia");
            // porão com corredor inundado
            m.mx(4, -10, 3, 12, -1, 16, mu); m.ar(5, -9, 4, 11, -5, 15); m.ar(11, -5, 14, 11, 0, 14); for (int y = -9; y <= 0; y++) m.p(11, y, 14, "escada_mao", N); m.cx(6, -10, 6, 10, -10, 12, Blocks.AGUA); m.cx(8, -10, 5, 8, -10, 13, "pedra_tijolos_musgosos"); m.bau(8, -9, 4, S, "templo_selva"); m.bau(5, -9, 4, S, "templo_selva"); m.p(6, -6, 4, "lanterna", 1); m.p(10, -6, 4, "lanterna", 1); m.fixo("zumbi", 8, -9, 8, 10); m.fixo("esqueleto", 8, -9, 6, 10); m.fixo("jararaca", 6, 1, 8, 8);
            for (int i = 0; i < 60; i++) { int x = m.r.nextInt(17), z = m.r.nextInt(19), y = 2 + m.r.nextInt(11); for (int h = 2; h < 6; h++) { int d = h; if (m.em(x, y, z).id == 0 && m.em(x - Dir.X[d], y, z - Dir.Z[d]).cheio) { m.p(x, y, z, "cipo", d); break; } } }
        });
    }

    static void cuca(Gerador g, Estrutura e, Rng r) {
        int y = Math.max(e.y, Gerador.MAR) + 2; Catalogo.centro(e, r, 11, 13, y, 14, 14, m -> {
            Block t = b("carvalho_escuro_tabuas"), l = b("mangue_tronco"), c = b("jacaranda_tabuas"); m.ar(0, 1, 0, 10, 7, 12); m.estacas(1, 1, 9, 11, -1, l); m.cx(1, 0, 1, 9, 0, 11, t); m.paredes(2, 1, 1, 8, 4, 8, c); m.quinas(2, 1, 1, 8, 5, 8, l); m.ar(3, 1, 2, 7, 4, 7); m.telhado(1, 0, 9, 9, 5, false, b("palha_escada"), b("palha"), c, true); m.porta(5, 1, 8, S, b("carvalho_escuro_porta")); m.p(2, 2, 4, "painel_roxo"); m.p(8, 2, 4, "painel_verde"); m.p(5, 2, 1, "painel_roxo"); m.paredes(1, 1, 9, 9, 1, 11, b("carvalho_escuro_cerca")); m.p(5, 1, 11, Blocks.AR); m.p(5, -1, 12, "escada_mao", S); m.p(5, 0, 12, t);
            m.p(5, 1, 4, "caldeirao", 3); m.p(3, 1, 2, "suporte_pocoes"); m.p(4, 1, 2, "estante_magica"); m.bau(7, 1, 2, S, "cabana"); m.bau(7, 1, 3, O, "cabana"); m.p(3, 1, 6, "chapeu_vermelho"); m.p(3, 2, 6, "vela_roxo", 2); m.p(7, 1, 6, "mesa"); m.p(7, 2, 6, "abobora_acesa", O); m.p(5, 5, 4, "lanterna_almas", 1); m.p(4, 4, 7, "teia"); m.p(6, 4, 2, "teia"); m.p(1, 1, 9, "abobora_acesa", S); m.p(9, 1, 9, "abobora_acesa", S); m.p(2, 1, 10, "cogumelo_vermelho"); m.fixo("cuca", 5, 1, 5, 16); m.fixo("jacare", 1, 1, 10, 14); m.fixo("sapo_cururu", 8, 1, 10, 12); m.gerador(3, -3, 4, "morcego");
        });
    }

    static void mago(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 17, 17, e.y, 12, 52, m -> {
            Block p = b("ardosia_tijolos"), q = b("purpurita_tijolos"), c = b("jacaranda_tabuas"), v = b("vidro_roxo"); int k = 8; for (int y = -8; y <= 0; y++) m.disco(k, k, y, 5.5f, 0, p); int[] cor = {0xA050E0}; for (int an = 0; an < 5; an++) { int y0 = an * 7; for (int y = y0 + 1; y <= y0 + 7; y++) { m.disco(k, k, y, 5.4f, 0, Blocks.AR); m.disco(k, k, y, 5.4f, 4.4f, y % 7 == 0 ? q : p); } m.disco(k, k, y0 + 7, 4.4f, 0, c); for (int i = 0; i < 4; i++) { int d = Dir.H[i]; if (an > 0 || i != 2) { m.p(k + Dir.X[d] * 5, y0 + 3, k + Dir.Z[d] * 5, v); m.p(k + Dir.X[d] * 5, y0 + 4, k + Dir.Z[d] * 5, v); } } m.p(k + 3, y0 + 6, k, "lanterna", 1); }
            m.disco(k, k, 0, 4.4f, 0, c); m.porta(k, 1, k + 5, S, b("jacaranda_porta")); m.p(k, 3, k + 5, q); m.caracol(k, k, 1, 34, b("jacaranda_laje"), b("jacaranda_tronco")); m.disco(k, k, 36, 6.6f, 0, q); m.disco(k, k, 37, 6.6f, 5.4f, b("purpurita_muro")); for (int i = 0; i < 9; i++) m.disco(k, k, 40 + i, 6.8f - i * 0.8f, i == 8 ? 0 : 5.4f - i * 0.8f, b(i % 3 == 2 ? "telha_azul" : "concreto_roxo")); for (int i = 0; i < 4; i++) { int d = Dir.H[i], d2 = Dir.H[i + 1 & 3], x = k + (Dir.X[d] + Dir.X[d2]) * 4, z = k + (Dir.Z[d] + Dir.Z[d2]) * 4; m.cx(x, 37, z, x, 40, z, "jacaranda_tronco"); } m.p(k, 49, k, "cristal_violeta"); m.p(k, 50, k, "broto_violeta"); m.ar(k + 1, 36, k - 1, k + 1, 36, k); m.p(k + 1, 35, k - 1, "jacaranda_laje"); m.p(k + 1, 36, k, "jacaranda_laje");
            // andares: cozinha, biblioteca, alquimia, encantamento, quarto
            m.p(k - 3, 1, k - 2, "fogao", S); m.p(k - 3, 1, k + 2, "barril", 1); m.p(k + 3, 1, k + 2, "mesa"); for (int i = 0; i < 3; i++) { m.p(k - 3, 8 + i, k - 2, "estante_magica"); m.p(k + 3, 8 + i, k - 2, "estante_magica"); m.p(k - 2, 8 + i, k - 3, "estante_magica"); m.p(k + 3, 8 + i, k + 2, "estante_magica"); m.p(k - 3, 8 + i, k + 2, "jacaranda_estante"); } m.bau(k - 3, 8, k, L, "torre_mago"); m.p(k - 3, 15, k - 2, "suporte_pocoes"); m.p(k - 3, 15, k + 2, "caldeirao", 3); m.p(k + 3, 15, k - 2, "bloco_ametista"); m.p(k + 3, 16, k - 2, "broto_violeta"); m.bau(k + 3, 15, k + 2, O, "torre_mago"); m.p(k - 3, 22, k, "mesa_encantamento"); for (int i = -2; i <= 2; i++) if (i != 0) m.p(k - 4, 22, k + i, "estante_magica"); m.p(k + 3, 22, k + 2, "altar"); m.cama(k - 3, 29, k - 1, S, "roxo"); m.bau(k + 3, 29, k + 2, O, "torre_mago"); m.p(k + 3, 29, k - 2, "quadro_11", 4); m.bau(k - 3, 37, k, L, "torre_mago");
            m.fixo("invocador", k - 2, 29, k + 2, 8); m.fixo("invocador", k + 3, 37, k + 1, 6); m.fixo("esqueleto", k + 2, 8, k + 2, 6); m.fixo("mimico", k - 2, 15, k + 1, 6); m.gerador(k, -4, k, "esqueleto");
        });
    }

    static void navio(Gerador g, Estrutura e, Rng r) {
        boolean aberto = r.nextBoolean(); Catalogo.centro(e, r, 13, 33, e.y, 4, 26, m -> {
            Block a = b("carvalho_escuro_tabuas"), c = b("carvalho_tabuas"), l = b("carvalho_escuro_tronco"); int k = 6; m.o.toca(0, 0, 0, 0);
            for (int z = 0; z < 33; z++) { float t = z / 32f, lar = z < 9 ? Mth.sqrt(z / 9f) * 5 : z > 27 ? 5 - (z - 27) * 0.35f : 5; int alto = z < 6 ? 8 : z > 25 ? 9 : 6; for (int y = 0; y <= alto; y++) { float w = lar * Mth.clamp(0.35f + y * 0.16f, 0, 1); int i = Math.round(w); if (m.r.nextInt(15) == 0 && y > 0) continue; for (int x = -i; x <= i; x++) { boolean casco = Math.abs(x) >= i - 0 || y == 0 || z == 0 && y > 0 || z == 32; if (casco) { if (m.r.nextInt(aberto ? 9 : 16) > 0) m.p(k + x, y, z, y > alto - 2 ? c : a); } else if (y == 5 && z > 3 && z < 30 && m.r.nextInt(7) > 0) m.p(k + x, y, z, c); else if (y == 2 && m.r.nextInt(5) > 0) m.p(k + x, y, z, a); } } }
            for (int q = 0; q < 2; q++) { int z = 11 + q * 11, h = q == 0 ? 20 : 15; if (q == 1 && aberto) h = 9; m.cx(k, 1, z, k, h, z, l); for (int s = 0; s < 2 && h > 10; s++) { int y = h - 2 - s * 6; for (int x = -4 + s; x <= 4 - s; x++) { m.p(k + x, y, z, l, 2); for (int v = 1; v < 5; v++) if (m.r.nextInt(3) > 0) m.p(k + x, y - v, z + 1, "la_branco"); } } } m.cx(k - 3, 9, 27, k + 3, 9, 31, c); m.p(k, 10, 28, "carvalho_escuro_cerca"); m.linha(k, 8, 1, k, 11, -2, l, 1);
            m.bau(k, 3, 29, N, "naufragio"); m.bau(k - 2, 3, 14, S, "naufragio"); if (m.r.nextBoolean()) m.bau(k + 1, 3, 6, S, "tesouro"); m.p(k + 2, 3, 15, "barril"); m.p(k + 1, 3, 18, "barril", 1); for (int i = 0; i < 3; i++) m.fixo("afogado", k - 1 + i, 3, 10 + i * 6, 14); m.fixo(m.r.nextInt(3) == 0 ? "tubarao" : "lula", k + 6, 8, 16, 20);
        });
    }

    static void portal(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 13, 13, e.y, 6, 12, m -> {
            Block ob = Blocks.OBSIDIANA, ch = b("obsidiana_chorona"), ro = b("rocha_ignea"), mg = b("magma"); m.discom(6, 6, 0, 5.4f, 0, ro, ro, ro, mg, b("rocha_ignea_tijolos"), b("rocha_ignea_tijolos_rachados")); m.discom(6, 6, -1, 4.4f, 0, ro, mg); m.p(2, 0, 9, Blocks.LAVA); m.p(9, 0, 9, Blocks.LAVA); for (int y = 1; y < 7; y++) for (int x = 4; x < 9; x++) m.p(x, y, 6, Blocks.AR);
            int falta = 0; for (int y = 0; y < 7; y++) for (int x = 4; x < 9; x++) if (x == 4 || x == 8 || y == 0 || y == 6) { if (y > 0 && m.r.nextInt(4) == 0 && falta < 5) { falta++; continue; } m.p(x, y, 6, m.r.nextInt(4) == 0 ? ch : ob); } m.p(3, 1, 6, "rocha_ignea_tijolos_escada", 1); m.p(9, 1, 6, "rocha_ignea_tijolos_escada", 3); m.cx(1, 1, 3, 1, 3, 3, "rocha_ignea_tijolos_muro"); m.p(1, 4, 3, "bloco_ouro"); m.cx(11, 1, 3, 11, 1 + m.r.nextInt(3), 3, "rocha_ignea_tijolos_muro"); m.p(4, 1, 9, "brasalume"); m.bau(6, 1, 9, S, "abismo"); m.p(8, 1, 10, "bloco_ouro"); if (m.r.nextBoolean()) m.fixo("javardo", 5, 1, 9, 10);
        });
    }

    static void moinho(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 17, 17, e.y, 10, 26, m -> {
            Block[] pd = {b("pedregulho"), b("pedregulho_musgoso"), b("pedregulho"), b("cascalho"), b("pedregulho")}; Block t = b("carvalho_escuro_tabuas"), l = b("carvalho_escuro_tronco"); for (int y = -6; y <= 0; y++) m.disco(8, 8, y, 4.6f, 0, pd[0]); for (int y = 1; y < 15; y++) { float R = 4.6f - y * 0.09f; m.disco(8, 8, y, R, 0, Blocks.AR); if (y < 12) m.discom(8, 8, y, R, R - 1.1f, pd); else m.discom(8, 8, y, R, R - 1.1f, pd[1], Blocks.AR, pd[0]); } m.disco(8, 8, 0, 3.5f, 0, t); m.discom(8, 8, 6, 3.3f, 0, t, t, t, Blocks.AR); for (int y = 1; y < 8; y++) m.p(6, y, 6, "escada_mao", S); m.ar(8, 1, 12, 8, 2, 13); m.p(8, 1, 12, "carvalho_escuro_porta", 2 | 4); m.p(8, 2, 12, "carvalho_escuro_porta", 2 | 4 | 8); for (int i = 0; i < 6; i++) m.discom(8, 8, 14 + i, 4.4f - i * 0.8f, 3.2f - i * 0.8f, t, t, Blocks.AR);
            m.cx(8, 11, 10, 8, 11, 13, l, 1); int[][] v = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}}; for (int q = 0; q < 4; q++) for (int i = 1; i <= (q == 2 ? 3 : 7); i++) { m.p(8 + v[q][0] * i, 11 + v[q][1] * i, 13, "carvalho_escuro_cerca"); if (i > 2 && m.r.nextInt(3) > 0) m.p(8 + v[q][0] * i, 11 + v[q][1] * (i - 1), 13, "la_branco"); }
            m.p(10, 5, 8, "teia"); m.p(7, 5, 10, "teia"); m.p(9, 9, 6, "teia"); m.p(8, 10, 9, "teia"); m.p(10, 1, 7, "feno"); m.p(10, 1, 8, "feno"); m.p(10, 2, 8, "feno"); m.p(5, 1, 8, "barril", 1); m.bau(8, 1, 5, S, "moinho"); m.bau(10, 7, 8, O, "moinho"); m.p(8, 7, 8, "bloco_engrenagem"); m.fixo("zumbi", 8, 1, 8, 10); m.fixo("aranha", 9, 7, 9, 10); m.fixo("morcego", 8, 9, 8, 10); if (m.r.nextInt(2) == 0) m.gerador(8, -2, 8, "zumbi"); for (int i = 0; i < 9; i++) m.p(m.r.nextInt(17), 1, m.r.nextInt(3), "cultivo_trigo", 4);
        });
    }

    static void circulo(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 27, 27, e.y, 10, 12, m -> {
            Block[] p = {b("pedra"), b("pedra"), b("andesito"), b("pedregulho_musgoso"), b("gnaisse")}; int n = 12; for (int i = 0; i < n; i++) { float a = i * Mth.TAU / n; int x = 13 + Math.round(Mth.cos(a) * 11), z = 13 + Math.round(Mth.sin(a) * 11); boolean caiu = m.r.nextInt(5) == 0; m.mx(x, -2, z, x, caiu ? 2 : 6, z, p); m.mx(x + (Math.abs(Mth.sin(a)) > 0.7f ? 1 : 0), -2, z + (Math.abs(Mth.sin(a)) > 0.7f ? 0 : 1), x + (Math.abs(Mth.sin(a)) > 0.7f ? 1 : 0), caiu ? 1 : 6, z + (Math.abs(Mth.sin(a)) > 0.7f ? 0 : 1), p); if (!caiu && i % 2 == 0) { float a2 = (i + 1) * Mth.TAU / n; int x2 = 13 + Math.round(Mth.cos(a2) * 11), z2 = 13 + Math.round(Mth.sin(a2) * 11); m.linha(x, 7, z, x2, 7, z2, p[2], 0); m.linha(x, 7, z + 1, x2, 7, z2 + 1, p[0], 0); } }
            for (int i = 0; i < 5; i++) { float a = i * Mth.TAU / 5 + 0.3f; int x = 13 + Math.round(Mth.cos(a) * 5), z = 13 + Math.round(Mth.sin(a) * 5); m.mx(x, -1, z, x, 4, z, p); m.p(x, 5, z, i == 0 ? "bloco_luminita" : "pedra_cinzelada"); } m.disco(13, 13, 0, 3.4f, 0, b("pedra_polida")); m.disco(13, 13, 0, 1.4f, 0, b("lunarito")); m.p(13, 1, 13, "altar"); m.p(12, 1, 13, "vela_branco", 1); m.p(14, 1, 13, "vela_branco", 1); m.cx(11, -6, 11, 15, -2, 15, "pedra_tijolos"); m.ar(12, -5, 12, 14, -3, 14); m.bau(13, -5, 12, S, "tesouro"); m.gerador(13, -5, 14, "fantasma"); m.fixo("mula", 13, 1, 18, 18);
        });
    }

    private static void barraca(Mestre m, int x, int z, String c) { for (int q = 0; q < 5; q++) { for (int a = 0; a < 3; a++) { m.p(x + a, 1 + a, z + q, "la_" + c); m.p(x + 4 - a, 1 + a, z + q, "la_" + c); } if (q == 0) m.p(x + 2, 1, z, "la_" + c); } m.p(x + 2, 2, z, "la_" + c); m.cama(x + 1, 1, z + 1, S, c.equals("preto") ? "cinza" : c); m.p(x + 3, 1, z + 1, "barril", 1); }
    static void saqueadores(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 37, 37, e.y, 12, 30, m -> {
            Block l = b("carvalho_escuro_tronco"), t = b("carvalho_escuro_tabuas"), p = b("pedregulho"); int a = 14; m.base(a, a, a + 8, a + 8, 0, p); m.paredes(a, 1, a, a + 8, 4, a + 8, p); m.quinas(a, 1, a, a + 8, 19, a + 8, l); m.ar(a + 1, 1, a + 1, a + 7, 20, a + 7); for (int y = 5; y <= 17; y += 6) { m.cx(a, y, a, a + 8, y, a + 8, t); if (y > 5) m.paredes(a, y + 1, a, a + 8, y + 1, a + 8, b("carvalho_escuro_cerca")); } m.paredes(a, 6, a, a + 8, 10, a + 8, t); for (int i = 2; i < 8; i += 2) for (int y = 7; y < 10; y++) { m.p(a + i, y, a, "painel"); m.p(a + i, y, a + 8, "painel"); m.p(a, y, a + i, "painel"); m.p(a + 8, y, a + i, "painel"); } m.telhado(a - 1, a - 1, a + 9, a + 9, 21, true, b("carvalho_escuro_escada"), t, t, false); m.cx(a, 20, a, a + 8, 20, a + 8, t); m.ar(a + 1, 20, a + 1, a + 7, 20, a + 7); m.porta(a + 4, 1, a + 8, S, b("carvalho_escuro_porta")); for (int y = 1; y <= 17; y++) m.p(a + 1, y, a + 1, "escada_mao", S); m.p(a + 4, 4, a + 4, "lanterna", 1); m.p(a + 4, 10, a + 4, "lanterna", 1); m.p(a + 4, 16, a + 4, "carvalho_escuro_cerca");
            m.bau(a + 7, 18, a + 7, O, "saqueadores"); m.bau(a + 7, 6, a + 1, S, "saqueadores"); m.p(a + 6, 6, a + 1, "bancada"); m.p(a + 7, 1, a + 1, "barril", 1); m.p(a + 7, 1, a + 2, "feno"); for (int y = 24; y < 30; y++) m.p(a + 4, y, a + 4, "carvalho_escuro_cerca"); for (int i = 1; i < 5; i++) for (int y = 27; y < 30; y++) m.p(a + 4 + i, y, a + 4, i == 2 && y == 28 ? "la_branco" : "la_preto");
            m.base(3, 5, 7, 9, 0, Blocks.TERRA); barraca(m, 3, 5, "cinza"); m.base(28, 6, 32, 10, 0, Blocks.TERRA); barraca(m, 28, 6, "preto"); m.base(27, 25, 31, 29, 0, Blocks.TERRA); barraca(m, 27, 25, "cinza"); m.disco(8, 28, 0, 1.5f, 0, p); m.p(8, 0, 28, "magma"); m.p(8, 1, 28, Blocks.FOGO); for (int i = 0; i < 4; i++) m.p(8 + Dir.X[Dir.H[i]] * 3, 1, 28 + Dir.Z[Dir.H[i]] * 3, l, 1 + (i & 1));
            m.paredes(18, 1, 2, 22, 3, 6, b("grade_ferro")); m.cx(18, 4, 2, 22, 4, 6, "carvalho_escuro_laje"); m.base(18, 2, 22, 6, 0, p); m.fixo(m.r.nextBoolean() ? "golem_ferro" : "cavalo", 20, 1, 4, 0); m.fixo("invocador", a + 4, 18, a + 4, 6); for (int i = 0; i < 3; i++) m.fixo("besteiro", a + 2 + i * 2, 18, a + 6, 6); for (int i = 0; i < 4; i++) m.fixo("saqueador", 6 + i * 7, 1, 24 + i % 2 * 3, 18); m.fixo("besteiro", 10, 1, 12, 18); m.bau(29, 1, 7, S, "saqueadores");
        });
    }

    static void iglu(Gerador g, Estrutura e, Rng r) {
        final boolean porao = r.nextInt(3) > 0; Catalogo.centro(e, r, 11, 13, e.y, 20, 8, m -> {
            Block n = Blocks.NEVE; for (int y = -3; y <= 0; y++) m.disco(5, 5, y, 4.4f, 0, n); for (int y = 1; y < 6; y++) { float R = Mth.sqrt(Math.max(0, 23 - y * y * 0.95f)); m.disco(5, 5, y, R, 0, n); float R2 = Mth.sqrt(Math.max(0, 13 - y * y * 0.95f)); if (y < 4) m.disco(5, 5, y, R2, 0, Blocks.AR); } m.cx(4, 1, 9, 6, 3, 11, n); m.ar(5, 1, 7, 5, 2, 12); m.disco(5, 5, 0, 3.2f, 0, b("tapete_branco")); m.disco(5, 5, 0, 3.4f, 0, b("gelo_compacto")); m.p(2, 2, 5, "gelo"); m.p(8, 2, 5, "gelo"); m.cama(3, 1, 4, S, "vermelho"); m.p(7, 1, 4, "fornalha", O); m.p(7, 1, 6, "bancada"); m.p(5, 1, 2, "bau", S); m.bau(5, 1, 2, S, "iglu"); m.p(5, 3, 3, "tocha", S); m.p(5, 1, 5, "tapete_azul_claro");
            if (porao) { m.p(5, 0, 5, "pinheiro_alcapao", 8); m.cx(2, -18, 2, 8, -12, 10, "pedra_tijolos"); m.cx(5, -12, 4, 5, -1, 4, "pedra_tijolos"); for (int y = -16; y < 0; y++) m.p(5, y, 5, "escada_mao", S); m.ar(3, -17, 3, 7, -13, 9); for (int y = -17; y < -12; y++) m.p(5, y, 5, "escada_mao", S); m.cx(5, -17, 4, 5, -13, 4, "pedra_tijolos"); m.p(3, -17, 3, "suporte_pocoes"); m.p(7, -17, 3, "caldeirao", 3); m.bau(3, -17, 9, N, "iglu"); m.bau(7, -17, 9, N, "tesouro"); m.p(5, -14, 7, "lanterna_almas", 1); m.p(4, -17, 6, "grade_ferro"); m.fixo("zumbi", 4, -17, 8, 4); m.morador("alquimista", 6, -17, 7, 4); }
        });
    }

    static void dirigivel(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 21, 41, e.y, 6, 30, m -> {
            Block a = b("la_vermelho"), c = b("la_branco"), t = b("jatoba_tabuas"), l = b("jatoba_tronco"), lt = b("chapa_bronze"); int k = 10;
            // balão tombado e rasgado
            for (int z = 0; z < 41; z++) { float q = (z - 20) / 20.5f, R = 7.6f * Mth.sqrt(Math.max(0, 1 - q * q)); int cy = 15 - Math.round(z * 0.16f); for (int x = -8; x <= 8; x++) for (int y = -8; y <= 8; y++) { float d = Mth.sqrt(x * x + y * y); if (d <= R && d > R - 1.15f) { boolean furo = z > 23 && y > 2 && m.r.nextInt(5) < 3 || m.r.nextInt(19) == 0; if (!furo) m.p(k + x + (z > 28 ? 1 : 0), cy + y, z, ((Mth.floor((Mth.atan2(y, x) + Mth.PI) * 4 / Mth.PI) & 1) == 0) ? a : c); } } if (z % 10 == 0) m.p(k, cy - Math.round(R), z, l); }
            // gôndola quebrada
            for (int z = 13; z < 30; z++) { int w = z < 15 || z > 27 ? 2 : 3; if (z == 23) continue; for (int x = -w; x <= w; x++) { if (m.r.nextInt(8) > 0) m.p(k + x, 1, z, t); if (Math.abs(x) == w && m.r.nextInt(6) > 0) { m.p(k + x, 2, z, t); if (z % 3 == 0) m.p(k + x, 3, z, l); else m.p(k + x, 3, z, "jatoba_cerca"); } else for (int y = 2; y < 6; y++) m.p(k + x, y, z, Blocks.AR); } } for (int i = 0; i < 4; i++) { int x = k + (i % 2 == 0 ? -3 : 3), z = i < 2 ? 15 : 27; m.cx(x, 3, z, x, 7, z, "corrente_bloco".equals("") ? l : b("jatoba_cerca")); } m.cx(k - 1, 2, 28, k + 1, 3, 30, lt); m.p(k, 3, 31, "bloco_engrenagem"); for (int i = -3; i <= 3; i++) if (i != 0) { m.p(k + i, 3, 32, "chapa_ferro"); m.p(k, 3 + i > 0 ? 3 + i : 1, 32, "chapa_ferro"); } m.p(k, 2, 27, "fornalha", N); m.p(k - 1, 2, 27, "lampada_vapor");
            m.bau(k + 2, 2, 25, O, "dirigivel"); m.bau(k - 1, 2, 16, S, "dirigivel"); m.p(k + 1, 2, 16, "barril", 1); m.p(k, 2, 14, "mesa"); m.p(k - 2, 2, 20, "barril"); m.p(k + 7, 1, 34, b("bloco_engrenagem")); m.p(k - 8, 1, 6, t); for (int i = 0; i < 3; i++) m.fixo(i == 0 ? "gargula" : "zumbi", k - 4 + i * 4, 2, 10 + i * 8, 16); m.fixo("ovelha_mecanica", k + 6, 1, 22, 12);
        });
    }

    static void arvore(Gerador g, Estrutura e, Rng r) {
        final String mad = e.y > 100 ? "pinheiro" : r.pick(new String[]{"carvalho", "jatoba", "ipe", "carvalho_escuro"}); Catalogo.centro(e, r, 45, 45, e.y, 10, 58, m -> {
            Block t = b(mad + "_tronco"), f = b(mad + "_folhas"), p = b(mad + "_tabuas"); int c = 22, H = 32; for (int i = 0; i < 9; i++) { float a = i * Mth.TAU / 9 + 0.2f, L = 8 + m.r.nextInt(4); for (int s = 0; s < 2; s++) m.linha(c + Mth.cos(a) * 3, 3 - s, c + Mth.sin(a) * 3, c + Mth.cos(a) * L, -3 - s, c + Mth.sin(a) * L, t, Math.abs(Mth.cos(a)) > 0.7f ? 2 : 1); }
            for (int y = -6; y <= H; y++) { float R = y < 5 ? 5.6f - y * 0.2f : 4.6f - (y - 5) * 0.06f; m.disco(c, c, y, R, 0, y < 0 || y > H - 4 ? t : Blocks.AR); m.disco(c, c, y, R, R - 1.25f, t); }
            for (int i = 0; i < 11; i++) { float a = i * 2.4f + 0.5f, y0 = 17 + i * 1.5f, L = 14 - i * 0.6f; float ex = c + Mth.cos(a) * L, ey = y0 + 7, ez = c + Mth.sin(a) * L; for (int s = 0; s < 2; s++) m.linha(c + Mth.cos(a) * 3, y0 + s, c + Mth.sin(a) * 3, ex, ey, ez, t, Math.abs(Mth.cos(a)) > 0.7f ? 2 : 1); copa(m, ex, ey + 1, ez, 5.2f + m.r.nextFloat() * 1.4f, f); } copa(m, c, H + 6, c, 9, f); copa(m, c + 5, H + 2, c - 4, 6, f); copa(m, c - 5, H + 3, c + 3, 6, f);
            // casa por dentro do tronco
            for (int y = 0; y <= 24; y += 8) { m.disco(c, c, y, 3.6f, 0, p); m.p(c + 2, y + 6, c, "lanterna", 1); m.p(c + 2, y + 7, c, p); } m.caracol(c, c, 1, 24, b(mad + "_laje"), t); m.ar(c, 1, c + 3, c, 2, c + 6); m.p(c, 1, c + 5, mad + "_porta", 2); m.p(c, 2, c + 5, mad + "_porta", 2 | 8); m.p(c - 2, 9, c - 1, "bancada"); m.bau(c - 2, 9, c + 1, L, "cabana"); m.p(c + 2, 9, c + 2, "estante_magica"); m.cama(c - 2, 17, c, S, "verde"); m.bau(c + 2, 17, c + 2, O, "tesouro"); m.p(c - 2, 25, c, "colmeia_selvagem"); for (int i = 0; i < 4; i++) { int d = Dir.H[i]; for (int y = 10; y < 28; y += 8) m.ar(c + Dir.X[d] * 4, y, c + Dir.Z[d] * 4, c + Dir.X[d] * 4, y + 1, c + Dir.Z[d] * 4); }
            m.fixo("curupira", c, 1, c + 9, 20); m.fixo("caipora", c + 9, 1, c, 20); for (int i = 0; i < 4; i++) m.fixo("vagalume", c - 8 + i * 5, 4, c + 8, 12); m.fixo("coruja", c, H + 14, c, 14); for (int i = 0; i < 26; i++) { int x = 6 + m.r.nextInt(33), z = 6 + m.r.nextInt(33); if (m.em(x, 0, z).key.equals("grama") && m.em(x, 1, z).id == 0) m.p(x, 1, z, m.r.pick(new String[]{"cogumelo_vermelho", "samambaia", "sino_azul", "cogumelo_marrom", "miosotis"})); }
        });
    }
    static void copa(Mestre m, float x, float y, float z, float R, Block f) { int q = Mth.ceil(R); for (int b = -q; b <= q; b++) for (int a = -q; a <= q; a++) for (int c = -q; c <= q; c++) { float d = a * a + b * b * 2.1f + c * c; if (d > R * R || d > (R - 1) * (R - 1) && m.r.nextInt(3) == 0) continue; int X = Math.round(x) + a, Y = Math.round(y) + b, Z = Math.round(z) + c; Block e = m.em(X, Y, Z); if (e.id == 0 || e.substituivel) m.p(X, Y, Z, f, 1); } }

    static void farol(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 13, 13, e.y, 14, 34, m -> {
            Block v = b("concreto_vermelho"), w = b("concreto_branco"), p = b("pedra_tijolos"); for (int y = -10; y <= 1; y++) m.disco(6, 6, y, 5.3f, 0, p); for (int y = 1; y < 25; y++) { float R = 4.6f - y * 0.05f; m.disco(6, 6, y, R, 0, Blocks.AR); m.disco(6, 6, y, R, R - 1.2f, (y - 1) / 5 % 2 == 0 ? w : v); } m.disco(6, 6, 1, 3.3f, 0, b("carvalho_tabuas")); m.caracol(6, 6, 2, 25, b("pedra_laje"), p); m.disco(6, 6, 25, 5.4f, 0, p); for (int i = 0; i < 2; i++) m.p(6 + i, 25, 5, Blocks.AR); m.disco(6, 6, 26, 5.4f, 4.4f, b("grade_ferro")); for (int y = 26; y < 30; y++) { m.disco(6, 6, y, 3.4f, 2.4f, b("vidro")); m.quinas(4, y, 4, 8, y, 8, b("bloco_ferro")); } m.p(6, 27, 6, "bloco_luminita"); m.p(6, 28, 6, "lampada_amarelo"); m.p(6, 26, 6, p); for (int i = 0; i < 4; i++) m.disco(6, 6, 30 + i, 4.2f - i, 0, v); m.p(6, 34, 6, "grade_ferro"); m.ar(6, 2, 9, 6, 3, 12); m.p(6, 2, 10, "carvalho_porta", 2); m.p(6, 3, 10, "carvalho_porta", 2 | 8); m.p(6, 1, 11, "pedra_tijolos_escada", 2); m.bau(4, 2, 5, L, "naufragio"); m.p(8, 2, 7, "barril", 1); m.cama(4, 2, 7, S, "azul"); m.morador("pescador", 6, 2, 8, 18); for (int y = 8; y < 24; y += 6) { m.p(6, y, 10, "vidro"); m.p(10, y, 6, "vidro"); }
        });
    }

    static void forte(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 27, 27, e.y, 12, 18, m -> {
            Block[] p = {b("pedra_tijolos"), b("pedra_tijolos_rachados"), b("pedra_tijolos_musgosos"), b("pedra_tijolos"), b("pedregulho_musgoso")}; int[][] t = {{3, 3}, {23, 3}, {3, 23}, {23, 23}}; for (int z = 3; z <= 23; z++) for (int x = 3; x <= 23; x++) if (x == 3 || z == 3 || x == 23 || z == 23) { if (z == 23 && Math.abs(x - 13) < 3) continue; int h = 3 + (int) (Math.abs(Mth.sin(x * 0.9f + z * 1.3f)) * 5) - m.r.nextInt(2); m.mx(x, -3, z, x, h, z, p); } for (int[] a : t) { int h = 6 + m.r.nextInt(8); for (int y = -4; y <= h; y++) m.discom(a[0], a[1], y, 3.2f, y <= 0 ? 0 : 2.1f, p); }
            m.mx(4, 0, 4, 22, 0, 22, b("pedregulho"), Blocks.GRAMA, b("pedregulho_musgoso"), b("cascalho"), Blocks.GRAMA); m.mparedes(8, 1, 6, 18, 5, 14, p); m.ar(9, 1, 7, 17, 5, 13); m.ar(12, 1, 14, 14, 3, 14); m.mx(8, 6, 6, 18, 6, 14, p[0], Blocks.AR, p[1], Blocks.AR, p[2]); m.p(13, 1, 8, "pedra_tijolos_escada", 2); m.p(10, 1, 8, "caldeirao"); m.bau(9, 1, 7, S, "vila_castelo"); m.p(16, 1, 7, "teia"); m.p(9, 5, 13, "teia"); m.p(17, 1, 12, "ferreiro"); m.p(13, 1, 10, "tapete_vermelho"); m.p(13, 1, 11, "tapete_vermelho"); m.p(11, 4, 7, "tocha_almas", S); m.p(15, 4, 7, "tocha_almas", S);
            m.mx(8, -8, 6, 18, -1, 14, p); m.ar(9, -7, 7, 17, -3, 13); m.ar(17, -3, 13, 17, 0, 13); for (int y = -7; y <= 0; y++) m.p(17, y, 13, "escada_mao", N); m.gerador(13, -7, 10, "esqueleto"); m.bau(9, -7, 7, S, "vila_castelo"); m.p(9, -7, 13, "grade_ferro"); m.fixo("cavaleiro_negro", 13, 1, 11, 12); for (int i = 0; i < 4; i++) m.fixo(i % 2 == 0 ? "esqueleto" : "zumbi", 6 + i * 5, 1, 18, 14); m.fixo("fantasma", 13, 2, 17, 14);
        });
    }

    static void ofuro(Gerador g, Estrutura e, Rng r) {
        Catalogo.centro(e, r, 21, 21, e.y, 6, 12, m -> {
            Block p = b("andesito_polida"), md = b("cerejeira_tronco"); for (int y = -3; y <= 0; y++) m.disco(10, 10, y, 7.4f, 0, p); m.disco(10, 10, 0, 7.4f, 5.6f, b("andesito")); for (int y = -1; y <= 0; y++) m.disco(10, 10, y, 5.6f, 0, Blocks.AGUA); m.disco(10, 10, 0, 1.5f, 0, p); m.p(10, 1, 10, "estatua_capivara", S); m.p(10, -2, 7, "magma"); m.p(13, -2, 11, "magma"); m.p(7, -2, 12, "magma"); for (int i = 0; i < 12; i++) { float a = i * Mth.TAU / 12; int x = 10 + Math.round(Mth.cos(a) * 7.6f), z = 10 + Math.round(Mth.sin(a) * 7.6f); if (i % 3 != 0) m.p(x, 1, z, i % 2 == 0 ? "andesito_muro" : "pedregulho_musgoso"); if (i % 4 == 2) m.p(x, 2, z, "lanterna"); }
            for (int s = 0; s < 2; s++) m.cx(8 + s * 4, 1, 19, 8 + s * 4, 5, 19, "cerejeira_descascado"); m.cx(6, 6, 19, 14, 6, 19, "concreto_vermelho"); m.cx(7, 4, 19, 13, 4, 19, "concreto_vermelho"); m.base(8, 17, 12, 19, 0, p); m.p(10, 5, 19, "bloco_ouro"); String[] f = {"petalas_rosa", "sino_azul", "margarida", "samambaia", "tulipa_rosa"}; for (int i = 0; i < 40; i++) { int x = m.r.nextInt(21), z = m.r.nextInt(17); if (m.em(x, 0, z).key.equals("grama") && m.em(x, 1, z).id == 0) m.p(x, 1, z, m.r.pick(f)); } m.bau(4, 1, 4, S, "tesouro"); m.p(3, 1, 4, "barril", 1); for (int i = 0; i < 6; i++) m.fixo("capivara", 7 + i, 1, i % 2 == 0 ? 7 : 13, 7); m.fixo("macaco_prego", 5, 1, 10, 9); m.fixo("beija_flor", 10, 4, 10, 10);
        });
    }
}
