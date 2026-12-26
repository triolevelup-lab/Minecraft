package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;

/** Construções escondidas debaixo da terra. Todas são escritas antes das árvores. */
final class Subsolo {
    private Subsolo() {}
    private static final int N = 2, S = 3, O = 4, L = 5;
    private static Block b(String k) { return Blocks.get(k); }
    private static int fundo(Estrutura e, Rng r, int mn, int folga) { e.antes = true; return r.range(mn, Math.max(mn + 1, Math.min(58, e.y - folga))); }

    static void masmorra(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 12, 16); final String mob = r.pick(new String[]{"zumbi", "zumbi", "esqueleto", "aranha", "pavio", "gosma"}); Catalogo.centro(e, r, 9 + r.nextInt(2) * 2, 9, y, 2, 7, m -> {
            Block p = b("pedregulho"), q = b("pedregulho_musgoso"); int w = m.w - 1, d = m.d - 1; m.mx(0, 0, 0, w, 0, d, p, q, q); for (int i = 1; i < 6; i++) m.mparedes(0, i, 0, w, i, d, p, p, q); m.mx(0, 6, 0, w, 6, d, p, q); m.ar(1, 1, 1, w - 1, 5, d - 1); for (int i = 0; i < 3; i++) { int s = m.r.nextInt(4); int x = s < 2 ? 2 + m.r.nextInt(w - 3) : s == 2 ? 0 : w, z = s >= 2 ? 2 + m.r.nextInt(d - 3) : s == 0 ? 0 : d; m.ar(x, 1, z, x, 2, z); } m.gerador(w / 2, 1, d / 2, mob); m.bau(1, 1, d / 2, L, "masmorra"); if (m.r.nextInt(3) > 0) m.bau(w - 1, 1, d / 2, O, "masmorra"); m.p(1, 5, 1, "teia"); m.p(w - 1, 5, d - 1, "teia"); if (m.r.nextInt(4) == 0) m.p(w / 2 + 1, 1, 1, "osso_bloco");
        });
    }

    static void mina(Gerador g, final Estrutura e, Rng r) {
        final int y = fundo(e, r, 16, 26); final boolean mesa = g.biomaEm(e.x, e.z) == com.triolevelup.sementerra.world.Biome.MESA; final String mad = mesa ? "carvalho_escuro" : "carvalho";
        Catalogo.pc(e, r, e.x - 5, y, e.z - 5, 0, 11, 11, 1, 8, m -> { m.ar(0, 1, 0, 10, 6, 10); m.mx(0, 0, 0, 10, 0, 10, b("terra"), b("cascalho"), b("terra_grossa")); m.quinas(1, 1, 1, 9, 6, 9, b(mad + "_tronco")); m.p(5, 1, 5, "lanterna"); m.bau(2, 1, 8, L, "mina"); m.p(8, 1, 2, "bancada"); m.p(8, 1, 3, "barril"); });
        for (int d = 0; d < 4; d++) corredor(e, r, e.x + Dir.X[Dir.H[d]] * 6, y + (d == 1 ? 0 : 0), e.z + Dir.Z[Dir.H[d]] * 6, d, 0, mad);
    }
    private static void corredor(final Estrutura e, Rng r, final int x, final int y, final int z, final int dir, final int prof, final String mad) {
        if (prof > 6 || Math.abs(x - e.x) > 58 || Math.abs(z - e.z) > 58 || e.pecas.size() > 46) return; final int n = 10 + r.nextInt(3) * 5, D = Dir.H[dir], dx = Dir.X[D], dz = Dir.Z[D], tipo = r.nextInt(12), desce = r.nextInt(6) == 0 && y > 22 ? -1 : r.nextInt(8) == 0 && y < 50 ? 1 : 0; final int lx = Dir.X[Dir.rot(D, 1)], lz = Dir.Z[Dir.rot(D, 1)];
        final int x1 = x + dx * (n - 1), z1 = z + dz * (n - 1), y1 = y + desce * (n / 2); Estrutura.Peca p = new Estrutura.Peca() { @Override void fazer(Obra o, Rng q) {
            Block c = b(mad + "_cerca"), t = b(mad + "_tabuas"); for (int i = 0; i < n; i++) { int Y = y + desce * Math.min(n / 2, i / 2 + (i & 1)); for (int a = -1; a <= 1; a++) { int X = x + dx * i + lx * a, Z = z + dz * i + lz * a; for (int h = 1; h < 4; h++) if (q.nextInt(26) > 0 || h < 3) o.set(X, Y + h, Z, 0, 0); if (!o.bloco(X, Y, Z).solido) o.set(X, Y, Z, t, 0); if (h3(q, 9)) o.set(X, Y + 3, Z, b("teia"), 0); } int X = x + dx * i, Z = z + dz * i; if (i % 5 == 2) { for (int s = -1; s <= 1; s += 2) for (int h = 1; h < 3; h++) o.set(X + lx * s, Y + h, Z + lz * s, c, 0); for (int s = -1; s <= 1; s++) if (q.nextInt(7) > 0) o.set(X + lx * s, Y + 3, Z + lz * s, t, 0); if (q.nextInt(3) == 0) o.set(X + dx, Y + 3, Z + dz, b("tocha"), D); } else if (tipo % 3 != 2 && q.nextInt(5) > 0 && desce == 0) o.set(X, Y + 1, Z, b("trilho"), dz != 0 ? 0 : 1); }
            if (tipo == 0 || tipo == 5) { int i = 6, X = x + dx * i + lx, Z = z + dz * i + lz; o.set(X, y + 1, Z, b("bau"), Dir.rot(D, 3)); o.dados(X, y + 1, Z, new com.triolevelup.sementerra.util.Data().put("saque", "mina").put("sem", q.nextLong())); } if (tipo == 1) { int i = n / 2; for (int k = 0; k < 40; k++) { int X = x + dx * (i + q.range(-3, 3)) + lx * q.range(-1, 1), Z = z + dz * (i + q.range(-3, 3)) + lz * q.range(-1, 1); o.set(X, y + q.range(1, 3), Z, b("teia"), 0); } o.set(x + dx * i, y + 1, z + dz * i, b("spawner"), 0); o.dados(x + dx * i, y + 1, z + dz * i, new com.triolevelup.sementerra.util.Data().put("e", "aranha_caverna").put("t", 40)); }
        } }; e.add(p.caixa(Math.min(x, x1) - 1, Math.min(y, y1) - 1, Math.min(z, z1) - 1, Math.max(x, x1) + 1, Math.max(y, y1) + 5, Math.max(z, z1) + 1), r);
        int nx = x1 + dx, nz = z1 + dz; int q = r.nextInt(10); if (q < 5) corredor(e, r, nx, y1, nz, dir, prof + 1, mad); if (q > 2) corredor(e, r, x1 + lx * 2, y1, z1 + lz * 2, dir + 1 & 3, prof + 1, mad); if (q > 5 || q < 2) corredor(e, r, x1 - lx * 2, y1, z1 - lz * 2, dir + 3 & 3, prof + 1, mad);
    }
    private static boolean h3(Rng q, int n) { return q.nextInt(n * 6) == 0; }

    static void geodo(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 16, 22); final float R = r.range(6.2f, 9.4f); final String cor = r.pick(new String[]{"violeta", "azul", "rosa", "verde", "dourado", "rubro"}); Catalogo.centro(e, r, 21, 21, y, 11, 11, m -> {
            int c = 10, q = Mth.ceil(R) + 1; Block cr = b("cristal_" + cor), br = b("broto_" + cor), ba = b("basalto"), ca = b("calcita"), am = cor.equals("violeta") ? b("bloco_ametista") : cr; for (int j = -q; j <= q; j++) for (int i = -q; i <= q; i++) for (int k = -q; k <= q; k++) { float d = Mth.sqrt(i * i + j * j + k * k) + m.o.id(0, 0, 0) * 0; if (d > R) continue; Block x = d > R - 1.1f ? ba : d > R - 2.1f ? ca : d > R - 3.1f ? am : Blocks.AR; m.p(c + i, j, c + k, x); }
            for (int j = -q; j <= q; j++) for (int i = -q; i <= q; i++) for (int k = -q; k <= q; k++) { float d = Mth.sqrt(i * i + j * j + k * k); if (d <= R - 3.1f && d > R - 4.3f && m.r.nextInt(3) == 0) { if (Mth.sqrt(i * i + (j - 1) * (j - 1) + k * k) > R - 3.1f) m.p(c + i, j, c + k, br); else if (m.r.nextInt(5) == 0) m.p(c + i, j, c + k, cr); } } for (int i = 0; i < 3; i++) m.ar(c + i - 1, -1, c + (int) R - 4, c + i - 1, 1, c + (int) R + 1); if (m.r.nextInt(3) == 0) m.bau(c, -(int) (R - 3.6f), c, S, "tesouro");
        });
    }

    static void cripta(Gerador g, Estrutura e, Rng r) {
        final int y = fundo(e, r, 20, 24), Y0 = e.y; e.nome = "Cripta dos Esquecidos"; Catalogo.centro(e, r, 41, 41, y, 3, 10, m -> {
            Block[] p = {b("ardosia_tijolos"), b("ardosia_tijolos"), b("ardosia_tijolos_rachados"), b("pedra_tijolos_musgosos")}; int c = 20; salao(m, 13, 13, 27, 27, 7, p); for (int i = 0; i < 4; i++) { int x = i % 2 == 0 ? 16 : 24, z = i < 2 ? 16 : 24; m.cx(x, 1, z, x, 6, z, "ardosia_pilar"); m.p(x, 3, z + (i < 2 ? 1 : -1), "tocha_almas", i < 2 ? S : N); } salao(m, 1, 17, 12, 23, 5, p); salao(m, 28, 17, 39, 23, 5, p); salao(m, 17, 1, 23, 12, 5, p); salao(m, 17, 28, 23, 39, 5, p); m.ar(12, 1, 19, 13, 3, 21); m.ar(27, 1, 19, 28, 3, 21); m.ar(19, 1, 12, 21, 3, 13); m.ar(19, 1, 27, 21, 3, 28);
            m.cx(18, 1, 18, 22, 1, 22, "ardosia_polida"); m.cx(19, 2, 19, 21, 2, 21, "ardosia_laje"); m.p(20, 2, 20, "bloco_ouro"); m.p(18, 2, 18, "vela_preto", 3); m.p(22, 2, 22, "vela_preto", 3); m.p(20, 6, 20, "lanterna_almas", 1);
            for (int i = 0; i < 4; i++) { tumulo(m, 3 + i * 2 + (i > 1 ? 1 : 0), 18, i == 0); tumulo(m, 30 + i * 2 + (i > 1 ? 1 : 0), 18, i == 3); m.p(3 + i * 2 + (i > 1 ? 1 : 0), 1, 22, "ardosia_laje"); } for (int i = 0; i < 3; i++) { m.cx(18, 1, 2 + i * 3, 18, 1, 3 + i * 3, "calcita"); m.p(18, 2, 2 + i * 3, "vaso"); m.cx(22, 1, 2 + i * 3, 22, 1, 3 + i * 3, "calcita"); m.bau(22, 1, 11, N, "cripta"); } m.bau(20, 1, 2, S, "cripta"); m.gerador(20, 1, 7, "esqueleto"); m.bau(18, 1, 38, N, "cripta"); m.bau(22, 1, 38, N, "tesouro"); m.gerador(20, 1, 33, "zumbi"); m.p(2, 1, 20, "estatua_capivara", L); m.p(38, 1, 20, "mesa_encantamento"); m.p(14, 6, 14, "teia"); m.p(26, 6, 14, "teia"); m.p(14, 6, 26, "teia"); m.p(26, 5, 26, "teia");
            m.fixo("cavaleiro_negro", 20, 3, 20, 10); m.fixo("fantasma", 15, 2, 20, 12); m.fixo("esqueleto", 25, 1, 20, 12); m.fixo("mumia", 5, 1, 20, 9); m.fixo("mumia", 34, 1, 20, 9);
            // escadaria até a superfície, coberta por uma lápide
            int H = Math.min(60, Y0 - m.Y); for (int h = 0; h <= H; h++) { m.p(14, h + 1, 14, "ardosia_tijolos"); } m.caracol(14, 14, 1, H, b("ardosia_laje"), p[0]); for (int h = 8; h <= H; h++) for (int a = -2; a <= 2; a++) for (int d = -2; d <= 2; d++) if (Math.max(Math.abs(a), Math.abs(d)) == 2) m.p(14 + a, h, 14 + d, p[m.r.nextInt(4)]); m.cx(12, H, 12, 16, H, 16, p[0]); m.ar(13, H, 13, 15, H, 15); m.p(14, H, 14, p[0]); for (int a = 0; a < 5; a++) { m.p(12 + a, H + 1, 12, "ardosia_muro"); m.p(12, H + 1, 12 + a, "ardosia_muro"); } m.p(14, H + 1, 12, "ardosia_cinzelada"); m.p(14, H + 2, 12, "ardosia_cinzelada"); m.p(16, H + 1, 16, "lanterna_almas");
        });
    }
    private static void tumulo(Mestre m, int x, int z, boolean bau) { m.p(x, 1, z, "ardosia_tijolos"); m.p(x, 1, z + 1, "ardosia_laje"); m.p(x, 2, z, "ardosia_muro"); if (bau) m.bau(x, 1, z + 1, S, "cripta"); }
    /** Sala com casca de blocos misturados. */
    static void salao(Mestre m, int x0, int z0, int x1, int z1, int h, Block... p) { m.mx(x0, 0, z0, x1, 0, z1, p); m.mx(x0, h, z0, x1, h, z1, p); for (int y = 1; y < h; y++) m.mparedes(x0, y, z0, x1, y, z1, p); m.ar(x0 + 1, 1, z0 + 1, x1 - 1, h - 1, z1 - 1); }

    /** Caverna oval escavada, com chão nivelado. */
    private static void gruta(Mestre m, float cx, float cz, float rx, float ry, float rz, Block chao) { int X = Mth.ceil(rx), Y = Mth.ceil(ry), Z = Mth.ceil(rz); for (int y = 0; y <= Y; y++) for (int x = -X; x <= X; x++) for (int z = -Z; z <= Z; z++) { float o = Mth.sin(x * 0.7f + z * 0.4f) * 0.06f + Mth.cos(z * 0.6f - x * 0.3f + y) * 0.06f, d = Mth.sq(x / rx) + Mth.sq(y / ry) + Mth.sq(z / rz) + o; if (d < 1) m.p(Math.round(cx) + x, y + 1, Math.round(cz) + z, Blocks.AR); if (y == 0 && d < 1.06f) m.p(Math.round(cx) + x, 0, Math.round(cz) + z, chao); } }

    static void goblins(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 18, 30); Catalogo.centro(e, r, 51, 45, y, 3, 18, m -> {
            gruta(m, 25, 22, 24, 13, 20, b("terra_grossa")); Block t = b("carvalho_escuro_tabuas"), l = b("carvalho_escuro_tronco"), q = b("chapeu_marrom"), v = b("chapeu_vermelho"), pe = b("pe_cogumelo"); float[][] c = {{11, 15}, {39, 16}, {14, 31}, {37, 31}, {25, 9}}; for (int i = 0; i < 5; i++) { int x = (int) c[i][0], z = (int) c[i][1]; m.disco(x, z, 0, 3.6f, 0, t); for (int h = 1; h < 4; h++) m.disco(x, z, h, 3.2f, 2.2f, pe); m.disco(x, z, 4, 4.3f, 0, i % 2 == 0 ? q : v); m.disco(x, z, 5, 3, 0, i % 2 == 0 ? q : v); m.disco(x, z, 6, 1.5f, 0, i % 2 == 0 ? q : v); int d = z > 22 ? -1 : 1; m.ar(x, 1, z + d * 3, x, 2, z + d * 3); m.p(x, 3, z, "lanterna", 1); m.cama(x - 1, 1, z - d, d > 0 ? S : N, "marrom"); if (i < 4) m.bau(x + 1, 1, z - d, d > 0 ? S : N, "goblin"); else m.bau(x + 1, 1, z - d, S, "tesouro"); m.p(x + 2, 1, z, "barril", 1); }
            m.disco(25, 22, 0, 2.2f, 0, b("pedregulho")); m.p(25, 0, 22, "magma"); m.p(25, 1, 22, Blocks.FOGO); m.p(23, 1, 22, l, 1); m.p(27, 1, 22, l, 1); m.p(25, 1, 24, l, 2); m.cx(30, 1, 24, 30, 1, 27, "feno"); m.p(20, 1, 26, "caldeirao", 3); m.p(33, 1, 23, "bigorna"); m.p(32, 1, 23, "fornalha", O); m.p(19, 1, 16, "bloco_cobre"); m.p(20, 1, 16, "bloco_cobre"); m.p(20, 2, 16, "bloco_ouro"); m.cx(22, 1, 36, 28, 3, 36, "carvalho_escuro_cerca"); String[] cg = {"cogumelo_vermelho", "cogumelo_marrom", "cogulume_ciano", "cogulume_ambar"}; for (int i = 0; i < 40; i++) { int x = 6 + m.r.nextInt(39), z = 6 + m.r.nextInt(33); if (m.em(x, 0, z).key.equals("terra_grossa") && m.em(x, 1, z).id == 0) m.p(x, 1, z, m.r.pick(cg)); }
            for (int i = 0; i < 8; i++) m.fixo("goblin", 17 + i * 2, 1, 19 + i % 3 * 3, 20); m.fixo("goblin_xama", 25, 1, 19, 12); m.fixo("goblin_xama", 38, 1, 21, 12); m.gerador(25, 1, 9, "goblin"); m.fixo("queixada", 24, 1, 33, 8);
        });
    }

    static void laboratorio(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 16, 34); Catalogo.centro(e, r, 45, 31, y, 3, 9, m -> {
            Block p = b("concreto_cinza_claro"), c = b("ceramica_branco".length() > 0 && Blocks.achar("ceramica_branco") != null ? "ceramica_branco" : "concreto_branco"), f = b("chapa_ferro"), v = b("vidro_temperado"), lz = b("lampada_ciano"); for (int[] s : new int[][]{{0, 0, 16, 14}, {16, 0, 30, 30}, {30, 0, 44, 14}, {0, 14, 16, 30}, {30, 14, 44, 30}}) { salao(m, s[0], s[1], s[2], s[3], 6, p, p, p, f); m.cx(s[0] + 1, 0, s[1] + 1, s[2] - 1, 0, s[3] - 1, c); for (int x = s[0] + 4; x < s[2] - 2; x += 6) for (int z = s[1] + 4; z < s[3] - 2; z += 6) m.p(x, 6, z, m.r.nextInt(3) == 0 ? b("lampada_vermelho") : lz); } for (int[] q : new int[][]{{16, 7}, {16, 22}, {30, 7}, {30, 22}}) { m.ar(q[0], 1, q[1] - 1, q[0], 3, q[1] + 1); } m.cx(20, 0, 2, 26, 0, 28, "chapa_ferro");
            // tubos de clonagem
            String[] liq = {"agua", "seiva", "calda", "agua"}; for (int i = 0; i < 4; i++) { int x = 19 + (i % 2) * 8, z = 6 + (i / 2) * 16; m.disco(x, z, 0, 1.5f, 0, f); for (int h = 1; h < 5; h++) { m.disco(x, z, h, 1.5f, 0.5f, i == 3 ? (m.r.nextInt(3) > 0 ? v : Blocks.AR) : v); m.p(x, h, z, i == 3 ? Blocks.AR : b(liq[i])); } m.disco(x, z, 5, 1.5f, 0, f); } m.p(23, 1, 15, "sequenciador", S); m.p(22, 1, 15, "incubadora", S); m.p(24, 1, 15, "montadora", S); m.p(23, 1, 2, "lampada_vapor");
            for (int i = 0; i < 4; i++) { m.p(2 + i * 3, 1, 1, "estante_magica"); m.p(2 + i * 3, 2, 1, "estante_magica"); m.p(3 + i * 3, 1, 1, "barril", 1); } m.cx(4, 1, 7, 9, 1, 7, "quartzo_laje"); m.p(5, 2, 7, "vaso"); m.p(8, 2, 7, "suporte_pocoes"); m.bau(14, 1, 2, O, "laboratorio"); m.bau(2, 1, 28, L, "laboratorio"); m.bau(42, 1, 2, O, "laboratorio"); m.bau(42, 1, 28, O, "tesouro"); for (int i = 0; i < 3; i++) { int x = 3 + i * 4; m.cx(x - 1, 1, 24, x + 1, 3, 24, "grade_ferro"); m.cx(x + 2, 1, 24, x + 2, 4, 29, p); m.mob("semente", x, 1, 27, new com.triolevelup.sementerra.util.Data().put("pers", true).put("dna", m.r.nextLong() | 1)); }
            m.cx(34, 1, 4, 34, 3, 10, "bloco_engrenagem"); m.p(36, 1, 4, "forja", S); m.p(38, 1, 4, "ferreiro", S); m.p(40, 1, 7, "bloco_rubrita"); m.p(40, 2, 7, "lampada_rubrita"); m.gerador(37, 1, 22, "aranha_bobina"); m.p(33, 5, 16, "teia"); m.p(42, 5, 15, "teia"); m.fixo("sentinela", 23, 1, 24, 12); m.fixo("sentinela", 23, 1, 8, 12); m.fixo("drone", 36, 2, 8, 10); m.fixo("automato", 8, 1, 18, 8); m.p(6, 1, 18, "cama_branco", 4); m.p(6, 1, 19, "cama_branco", 0);
        });
    }

    static void ninho(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 16, 26); Catalogo.centro(e, r, 25, 25, y, 3, 14, m -> {
            gruta(m, 12, 12, 10.5f, 9, 10.5f, b("ardosia")); Block t = b("teia"); for (int i = 0; i < 260; i++) { int x = m.r.nextInt(25), z = m.r.nextInt(25), h = 1 + m.r.nextInt(10); if (m.em(x, h, z).id != 0) continue; if (h > 4 || m.r.nextInt(3) == 0 || Mth.sq(x - 12) + Mth.sq(z - 12) > 50) m.p(x, h, z, t); } for (int i = 0; i < 9; i++) { float a = i * Mth.TAU / 9; int x = 12 + Math.round(Mth.cos(a) * 6), z = 12 + Math.round(Mth.sin(a) * 6); m.p(x, 1, z, "la_branco"); if (i % 3 == 0) m.p(x, 2, z, "la_branco"); if (i % 4 == 1) m.bau(x, 1, z, S, "ninho"); } m.gerador(12, 1, 12, "aranha"); m.gerador(12, 5, 9, "aranha_caverna"); m.cx(12, 5, 10, 12, 9, 10, t); m.p(15, 1, 12, "osso_bloco"); m.p(9, 1, 14, "osso_bloco", 1); for (int i = 0; i < 4; i++) m.fixo(i % 2 == 0 ? "aranha" : "aranha_caverna", 9 + i * 2, 1, 9 + i, 12);
        });
    }

    static void santuario(Gerador g, Estrutura e, Rng r) {
        e.antes = true; Catalogo.centro(e, r, 31, 31, e.y - 1, 10, 24, m -> {
            Block p = b("cristalito_tijolos"), q = b("cristalito_polida"), lz = b("lampada_ciano"), v = b("vidro_ciano"), a = Blocks.AGUA; int c = 15; for (int y = -8; y <= 0; y++) m.disco(c, c, y, 13.4f, 0, y == 0 ? q : p); for (int y = 1; y <= 13; y++) { float R = Mth.sqrt(Math.max(0, 13.4f * 13.4f - y * y * 1.05f)); m.disco(c, c, y, R, 0, y > 1 ? v : p); m.disco(c, c, y, R - 1.3f, 0, Blocks.AR); } for (int i = 0; i < 8; i++) { float an = i * Mth.TAU / 8 + 0.2f; for (int y = 1; y < 14; y++) { float R = Mth.sqrt(Math.max(0, 13.2f * 13.2f - y * y * 1.05f)); m.p(c + Math.round(Mth.cos(an) * R), y, c + Math.round(Mth.sin(an) * R), p); } } m.disco(c, c, 13, 3.2f, 0, p); m.p(c, 12, c, "bloco_luminita");
            for (int i = 0; i < 4; i++) { int d = Dir.H[i]; for (int s = -1; s <= 1; s += 2) { int x = c + Dir.X[d] * 8 + Dir.X[Dir.rot(d, 1)] * s * 4, z = c + Dir.Z[d] * 8 + Dir.Z[Dir.rot(d, 1)] * s * 4; m.cx(x, 1, z, x, 6, z, "cristalito_pilar"); m.p(x, 7, z, lz); } } m.disco(c, c, 1, 4.4f, 0, p); m.disco(c, c, 2, 3.2f, 0, q); m.disco(c, c, 2, 2.2f, 0, a); m.disco(c, c, 1, 2.2f, 0, lz); m.p(c, 2, c, p); m.p(c, 3, c, "bloco_safira"); m.bau(c - 10, 1, c, L, "santuario"); m.bau(c + 10, 1, c, O, "santuario"); m.bau(c, 1, c - 10, S, "santuario"); m.p(c + 9, 1, c + 3, "coral_rosa"); m.p(c - 9, 1, c + 4, "coral_fogo");
            // eclusa de entrada
            m.cx(c - 2, 1, c + 11, c + 2, 4, c + 15, p); m.ar(c - 1, 1, c + 10, c + 1, 3, c + 13); m.cx(c - 1, 1, c + 14, c + 1, 3, c + 15, a); m.porta(c, 1, c + 13, S, b("mangue_porta")); m.p(c - 1, 1, c + 13, p); m.p(c + 1, 1, c + 13, p); m.p(c - 1, 2, c + 13, v); m.p(c + 1, 2, c + 13, v); for (int x = -1; x <= 1; x++) m.p(c + x, 3, c + 13, p); m.fixo("iara", c, 3, c + 2, 10); for (int i = 0; i < 4; i++) m.fixo("afogado", c - 6 + i * 4, 1, c - 5, 10); m.fixo("tubarao", c, 17, c, 24); m.fixo("lula_lume", c + 4, 18, c + 4, 20); m.gerador(c, -4, c, "afogado");
        });
    }

    static void forja(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 14, 40); Catalogo.centro(e, r, 47, 33, y, 5, 18, m -> {
            Block[] p = {b("gnaisse_tijolos"), b("gnaisse_tijolos"), b("gnaisse_tijolos_rachados"), b("gnaisse_polida")}; Block lt = b("bloco_latao"), lv = Blocks.LAVA; salao(m, 0, 0, 46, 32, 15, p); m.cx(1, 0, 1, 45, 0, 31, "gnaisse_ladrilhos"); for (int x = 7; x < 44; x += 8) for (int s = 0; s < 2; s++) { int z = 8 + s * 16; m.cx(x, 1, z, x + 1, 14, z + 1, "gnaisse_tijolos"); m.cx(x, 1, z, x + 1, 1, z + 1, lt); m.cx(x, 10, z, x + 1, 10, z + 1, lt); m.p(x, 4, z + (s == 0 ? 2 : -1), "tocha", s == 0 ? S : N); m.linha(x, 13, z + (s == 0 ? 2 : -1), x, 14, z + (s == 0 ? 4 : -3), p[0], 0); }
            m.cx(2, -1, 14, 44, -1, 18, p[0]); m.cx(2, 0, 14, 44, 0, 18, p[0]); m.cx(3, 0, 15, 40, 0, 17, lv); for (int x = 9; x < 40; x += 9) m.cx(x, 0, 14, x + 1, 0, 18, "gnaisse_ladrilhos"); m.cx(41, 1, 12, 45, 5, 20, p[0]); m.cx(41, 1, 14, 43, 3, 18, lv); m.cx(41, 1, 14, 41, 1, 18, b("grade_ferro")); m.cx(40, 6, 14, 45, 14, 18, "ardosia_tijolos"); m.p(40, 5, 16, lv);
            int[] bx = {12, 20, 28, 36}; for (int i = 0; i < 4; i++) { m.p(bx[i], 1, 5, "bigorna"); m.p(bx[i] + 1, 1, 5, "forja", S); m.p(bx[i] + 2, 1, 5, "ferreiro", S); m.p(bx[i], 1, 28, "alto_forno", N); m.p(bx[i] + 1, 1, 28, "caldeirao", 3); m.p(bx[i] + 2, 1, 28, "barril", 1); } m.cx(2, 1, 2, 4, 3, 2, "bloco_carvao"); m.cx(2, 1, 3, 3, 1, 3, "bloco_carvao"); m.p(6, 1, 2, "bloco_ferro"); m.p(7, 1, 2, "bloco_ferro"); m.p(7, 2, 2, "bloco_aco"); m.p(44, 1, 2, "bloco_bronze"); m.bau(2, 1, 30, N, "forja_ana"); m.bau(44, 1, 30, N, "forja_ana"); m.bau(23, 1, 1, S, "forja_ana"); m.p(22, 1, 1, lt); m.p(24, 1, 1, lt); m.p(23, 2, 1, b("bloco_mithril"), 0); for (int s = 0; s < 2; s++) { int z = s == 0 ? 11 : 21; m.cx(3, 1, z, 3, 5, z, lt); m.p(3, 6, z, "lampada_vapor"); }
            m.ar(0, 1, 15, 0, 4, 17); m.fixo("golem_pedra", 24, 1, 11, 16); m.fixo("golem_pedra", 24, 1, 22, 16); m.fixo("salamandra", 30, 1, 12, 16); for (int i = 0; i < 3; i++) m.fixo("goblin", 10 + i * 10, 1, 24, 14); m.gerador(35, 1, 11, "salamandra");
        });
    }

    static void fossil(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 20, 24); Catalogo.centro(e, r, 13, 33, y, 2, 14, m -> {
            Block o = b("osso_bloco"); int k = 6; for (int h = 0; h < 12; h++) for (int x = 0; x < 13; x++) for (int z = 0; z < 33; z++) if (Mth.sq((x - 6) / 6.6f) + Mth.sq((h - 1) / 10f) + Mth.sq((z - 16) / 17f) < 1) m.p(x, h + 1, z, Blocks.AR); m.mx(1, 0, 3, 11, 0, 30, b("cascalho"), Blocks.PEDRA, b("terra_grossa"), Blocks.PEDRA); for (int z = 8; z < 32; z++) { int alt = 7 - Math.max(0, z - 22) / 3; m.p(k, alt, z, o, 1); if (z > 9 && z < 24 && z % 3 == 0) { float R = z < 18 ? 5 : 4; for (int i = 0; i <= 10; i++) { float a = i * Mth.PI / 10; int x = Math.round(Mth.cos(a) * R), h = alt - Math.round((1 - Mth.sin(a)) * 0 + (1 - Math.abs(Mth.sin(a))) * R * 1.1f); m.p(k + x, h, z, o, 2); } } }
            m.esfera(k, 6, 4, 4.4f, 3.2f, o); m.cx(k - 2, 2, 0, k + 2, 5, 2, o); m.ar(k - 1, 3, 1, k + 1, 4, 3); for (int s = -1; s <= 1; s += 2) { m.ar(k + s * 2, 6, 0, k + s * 3, 7, 1); m.p(k + s * 2, 1, 0, o); m.p(k + s, 2, 0, o); } if (m.r.nextInt(2) == 0) m.bau(k, 4, 4, N, "fossil"); else m.bau(k, 1, 16, S, "fossil"); for (int i = 0; i < 12; i++) m.p(m.r.nextInt(13), m.r.nextInt(9), m.r.nextInt(33), "bloco_carvao");
        });
    }

    static void jardim(Gerador g, Estrutura e, Rng r) {
        int y = fundo(e, r, 20, 34); final String cor = r.pick(new String[]{"ciano", "magenta", "ambar", "verde"}); Catalogo.centro(e, r, 45, 45, y, 6, 20, m -> {
            gruta(m, 22, 22, 20, 16, 20, Blocks.GRAMA); for (int q = -3; q < 0; q++) m.disco(22, 22, q, 19, 0, Blocks.TERRA); m.disco(22, 22, 0, 5.2f, 0, Blocks.AGUA); m.disco(22, 22, -1, 5.2f, 0, Blocks.AREIA); Block pe = b("pe_cogumelo"), ch = b("chapeu_" + cor); for (int i = 0; i < 6; i++) { float a = i * Mth.TAU / 6 + 0.4f; int x = 22 + Math.round(Mth.cos(a) * 12), z = 22 + Math.round(Mth.sin(a) * 12), h = 5 + m.r.nextInt(5); m.cx(x, 1, z, x, h, z, pe); m.disco(x, z, h + 1, 3.4f, 0, ch); m.disco(x, z, h, 4.2f, 3.2f, ch); m.disco(x, z, h + 2, 1.8f, 0, ch); } String[] f = {"sino_azul", "orquidea", "samambaia", "miosotis", "cogulume_" + cor, "lirio", "capim", "capim_alto", "hibisco"}; for (int i = 0; i < 400; i++) { int x = m.r.nextInt(45), z = m.r.nextInt(45); if (m.em(x, 0, z).key.equals("grama") && m.em(x, 1, z).id == 0) m.p(x, 1, z, m.r.pick(f)); } for (int i = 0; i < 90; i++) { int x = 4 + m.r.nextInt(37), z = 4 + m.r.nextInt(37); for (int h = 6; h < 18; h++) if (m.em(x, h, z).id == 0 && m.em(x, h + 1, z).cheio && m.em(x, h + 1, z).vento == 0) { int n = 1 + m.r.nextInt(6); for (int q = 0; q < n; q++) m.p(x, h - q, z, "cipo_lume"); break; } } m.p(20, 1, 22, "vitoria_regia"); m.p(24, 1, 20, "vitoria_regia"); m.p(22, 0, 22, "musgo"); m.p(22, 1, 22, "bloco_luminita"); m.bau(22, 1, 14, S, "tesouro"); m.fixo("borboleta", 20, 5, 26, 18); m.fixo("borboleta", 26, 6, 18, 18); m.fixo("vagalume", 15, 4, 22, 18); m.fixo("fada", 28, 4, 22, 18); m.fixo("mico_leao", 16, 1, 16, 12); m.fixo("beija_flor", 24, 6, 24, 18);
        });
    }

    // ------------------------------------------------------------------ fortaleza com o portal do Vazio
    static void fortalezaVazio(Gerador g, final Estrutura e, Rng r) {
        final int y = fundo(e, r, 20, 40); final Block[] p = {b("pedra_tijolos"), b("pedra_tijolos"), b("pedra_tijolos_rachados"), b("pedra_tijolos_musgosos")}; e.nome = "Fortaleza do Vazio";
        // salão do portal
        Catalogo.pc(e, r, e.x - 10, y, e.z - 12, 0, 21, 25, 4, 11, m -> {
            salao(m, 0, 0, 20, 24, 9, p); for (int i = 0; i < 4; i++) m.cx(i < 2 ? 3 : 17, 1, i % 2 == 0 ? 3 : 21, i < 2 ? 3 : 17, 8, i % 2 == 0 ? 3 : 21, "pedra_pilar"); m.cx(5, 1, 5, 15, 3, 13, p[0]); for (int i = 0; i < 3; i++) m.cx(8, 1 + i, 16 - i, 12, 1 + i, 16 - i, b("pedra_tijolos_escada"), 2); m.cx(8, 1, 14, 12, 2, 14, p[0]); m.cx(8, 1, 15, 12, 1, 15, p[0]); m.ar(6, 4, 6, 14, 7, 12); m.cx(8, 1, 7, 12, 3, 11, p[0]); m.cx(9, 1, 8, 11, 2, 10, Blocks.LAVA); m.ar(9, 3, 8, 11, 3, 10); for (int i = 0; i < 3; i++) { mold(m, 9 + i, 4, 7, S); mold(m, 9 + i, 4, 11, N); mold(m, 8, 4, 8 + i, L); mold(m, 12, 4, 8 + i, O); } m.gerador(10, 3, 14, "larva_vazio"); m.p(2, 1, 12, Blocks.LAVA); m.p(18, 1, 12, Blocks.LAVA); m.p(1, 4, 12, "tocha_almas", L); m.p(19, 4, 12, "tocha_almas", O); m.p(10, 5, 1, "tocha_almas", S); m.p(5, 5, 23, "tocha_almas", N); m.p(15, 5, 23, "tocha_almas", N); m.ar(9, 1, 24, 11, 3, 24); m.ar(0, 1, 18, 0, 3, 20); m.ar(20, 1, 18, 20, 3, 20); m.fixo("andarilho", 5, 1, 18, 10);
        });
        ramo(e, r, e.x, y, e.z + 13, 2, 0, p); ramo(e, r, e.x - 11, y, e.z + 7, 3, 0, p); ramo(e, r, e.x + 11, y, e.z + 7, 1, 0, p);
    }
    private static void mold(Mestre m, int x, int y, int z, int d) { m.p(x, y, z, b("moldura_vazio"), m.r.nextInt(10) == 0 ? d | 8 : d); }
    /** Corredor + sala, recursivo. dir: 0 N, 1 L, 2 S, 3 O. */
    private static void ramo(final Estrutura e, Rng r, int x, final int y, int z, final int dir, int prof, final Block[] p) {
        if (prof > 5 || Math.abs(x - e.x) > 62 || Math.abs(z - e.z) > 62 || e.pecas.size() > 34) return; final int n = 7 + r.nextInt(8), D = Dir.H[dir], dx = Dir.X[D], dz = Dir.Z[D], lx = Dir.X[Dir.rot(D, 1)], lz = Dir.Z[Dir.rot(D, 1)]; int x1 = x + dx * (n - 1), z1 = z + dz * (n - 1); final int fx = x, fz = z;
        Estrutura.Peca c = new Estrutura.Peca() { @Override void fazer(Obra o, Rng q) { for (int i = 0; i < n; i++) for (int a = -2; a <= 2; a++) for (int h = 0; h < 5; h++) { boolean casca = Math.abs(a) == 2 || h == 0 || h == 4; o.set(fx + dx * i + lx * a, y + h, fz + dz * i + lz * a, casca ? p[q.nextInt(4)] : Blocks.AR, 0); } o.set(fx + dx * (n / 2) + lx, y + 3, fz + dz * (n / 2) + lz, b("tocha"), Dir.rot(D, 3)); if (q.nextInt(3) == 0) { o.set(fx + dx * 2, y + 1, fz + dz * 2, b("grade_ferro"), 0); } } }; c.caixa(Math.min(x, x1) - Math.abs(lx) * 2, y, Math.min(z, z1) - Math.abs(lz) * 2, Math.max(x, x1) + Math.abs(lx) * 2, y + 5, Math.max(z, z1) + Math.abs(lz) * 2); for (Estrutura.Peca o : e.pecas) if (c.cruza(o, -1)) return;
        final int w = 11 + r.nextInt(3) * 2, tipo = r.nextInt(6); final int cx = x1 + dx * (w / 2 + 1), cz = z1 + dz * (w / 2 + 1); Estrutura.Peca t = new Estrutura.Peca() { @Override void fazer(Obra o, Rng q) { } }; t.caixa(cx - w / 2, y, cz - w / 2, cx + w / 2, y + 8, cz + w / 2); for (Estrutura.Peca o : e.pecas) if (t.cruza(o, 0)) return; e.add(c, r);
        Catalogo.pc(e, r, cx - w / 2, y, cz - w / 2, 0, w, w, 1, 9, m -> {
            int q = w - 1, k = w / 2; salao(m, 0, 0, q, q, 7, p); for (int i = 0; i < 4; i++) { int d = Dir.H[i]; int X = k + Dir.X[d] * k, Z = k + Dir.Z[d] * k; m.ar(X - Math.abs(Dir.Z[d]), 1, Z - Math.abs(Dir.X[d]), X + Math.abs(Dir.Z[d]), 3, Z + Math.abs(Dir.X[d])); } m.p(1, 4, 2, "tocha", L); m.p(q - 1, 4, q - 2, "tocha", O);
            switch (tipo) {
                case 0: for (int zz = 1; zz < q; zz += 2) if (zz != k) { for (int h = 1; h < 5; h++) { m.p(1, h, zz, "estante_magica"); m.p(q - 1, h, zz, "estante_magica"); if (zz < k - 1 || zz > k + 1) { m.p(3, h, zz, "carvalho_estante"); m.p(q - 3, h, zz, "carvalho_estante"); } } } m.p(k, 6, k, "lanterna", 1); m.p(k, 1, k, "mesa_encantamento"); m.bau(k - 1, 1, k + 1, S, "torre_mago"); break;
                case 1: for (int i = 0; i < 2; i++) { int xx = 1 + i * (q - 4); m.cx(xx, 1, 3, xx + 2, 3, 3, "grade_ferro"); m.cx(xx, 1, q - 3, xx + 2, 3, q - 3, "grade_ferro"); } m.gerador(k, 1, k, "esqueleto"); m.p(1, 1, 1, "feno"); m.bau(q - 1, 1, 1, O, "masmorra"); break;
                case 2: m.disco(k, k, 0, 2.3f, 0, Blocks.AGUA); m.disco(k, k, -1, 2.3f, 0, p[0]); m.cx(k, 0, k, k, 4, k, "pedra_pilar"); m.p(k, 5, k, "bloco_luminita"); break;
                case 3: for (int i = 0; i < 4; i++) { m.p(1 + i % 2, 1 + i / 2, 1, "barril", i % 2); m.p(q - 1, 1 + i / 2, 1 + i % 2, "barril", 1); } m.bau(1, 1, q - 1, N, "masmorra"); m.bau(q - 1, 1, q - 1, N, "forja_ana"); m.p(k, 6, k, "lanterna", 1); break;
                case 4: m.cx(k - 1, 1, k - 1, k + 1, 1, k + 1, "pedra_tijolos_laje"); m.p(k, 1, k, "bloco_rubrita"); m.p(k, 2, k, "vela_vermelho", 3); m.gerador(1, 1, 1, "zumbi"); m.p(q - 1, 6, 1, "teia"); break;
                default: m.p(k - 2, 1, k - 2, "pedra_pilar"); m.p(k + 2, 1, k + 2, "pedra_pilar"); m.p(k - 2, 2, k - 2, "lanterna_almas"); m.p(k + 2, 2, k + 2, "lanterna_almas"); m.fixo("andarilho", k, 1, k, 6);
            } m.fixo(m.r.nextBoolean() ? "zumbi" : "esqueleto", k + 1, 1, k - 1, 9);
        });
        int L = w / 2 + 1, q = r.nextInt(8); if (q != 7) ramo(e, r, cx + dx * L, y, cz + dz * L, dir, prof + 1, p); if (q > 1) ramo(e, r, cx + lx * L, y, cz + lz * L, dir + 1 & 3, prof + 1, p); if (q < 6) ramo(e, r, cx - lx * L, y, cz - lz * L, dir + 3 & 3, prof + 1, p);
    }
}
