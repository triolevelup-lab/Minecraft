package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;

/** Desenhos só do cliente: partículas, rachaduras, sombra redonda, algarismos e chuva. */
public final class Sprites {
    private Sprites() {}
    public static int BRANCO, SOMBRA, FUMACA, CHAMA, FAGULHA, CORACAO, CRITICO, BOLHA, RESPINGO, MAGIA, EXPLOSAO, NOTA, NEVE, ALMA, ESPORO, BRAVO, FELIZ, BRILHO, FOLHA, GOTA, ANEL, DIGITOS, LUZ, CORRENTE, RACHA;
    private interface P { void p(Canvas c); }
    private static int t(String k, final P p) { return Tiles.def("fx_" + k, new Painter() { @Override public void paint(Canvas c) { p.p(c); } }); }
    private static void mapa(Canvas c, String[] l, int... cor) { int oy = (16 - l.length) / 2; for (int y = 0; y < l.length; y++) { int ox = (16 - l[y].length()) / 2; for (int x = 0; x < l[y].length(); x++) { int k = l[y].charAt(x) - '1'; if (k >= 0 && k < cor.length) c.set(ox + x, oy + y, Canvas.a(cor[k])); } } }
    /** Algarismos 3×5: 0-9 em duas linhas de cinco. */
    private static final String[] ALG = {"111101101101111", "010110010010111", "111001111100111", "111001111001111", "101101111001001", "111100111001111", "111100111101111", "111001010010010", "111101111101111", "111101111001111"};

    private static boolean feito;
    public static synchronized void init() {
        if (feito) return; feito = true;
        BRANCO = t("branco", c -> c.rect(0, 0, 15, 15, 0xFFFFFFFF));
        SOMBRA = t("sombra", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float d = Mth.sqrt((x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)) / 8; int a = d >= 1 ? 0 : (int) ((1 - d * d) * 170); c.set(x, y, a << 24); } });
        LUZ = t("luz", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float d = Mth.sqrt((x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)) / 8; int a = d >= 1 ? 0 : (int) ((1 - d) * (1 - d) * 255); c.set(x, y, a << 24 | 0xFFFFFF); } });
        FUMACA = t("fumaca", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float d = Mth.sqrt((x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)) / 7.6f + (c.vn(x, y, 4, 1) - 0.5f) * 0.7f; if (d < 0.86f) { float v = 0.72f + c.vn(x, y, 3, 2) * 0.28f; int g = (int) (255 * v); c.set(x, y, 0xFF000000 | g << 16 | g << 8 | g); } } });
        CHAMA = t("chama", c -> mapa(c, new String[]{"...1....", "..11....", "..121.1.", ".12211..", ".122321.", "12233221", "12344321", "12344321", ".123321.", "..1221.."}, 0xE85A18, 0xF8902A, 0xFFC84A, 0xFFF4B0));
        FAGULHA = t("fagulha", c -> mapa(c, new String[]{".1.", "121", ".1."}, 0xFFD070, 0xFFFFFF)); CORACAO = t("coracao", c -> mapa(c, new String[]{".11.11.", "1321121", "1211111", "1111111", ".11111.", "..111..", "...1..."}, 0xE8304A, 0xF87A8A, 0xFFFFFF));
        CRITICO = t("critico", c -> mapa(c, new String[]{"...1...", ".1.1.1.", "..121..", "1122211", "..121..", ".1.1.1.", "...1..."}, 0xD8B070, 0xFFF4D0)); BOLHA = t("bolha", c -> mapa(c, new String[]{".1111.", "12...1", "1.2..1", "1....1", "1...21", ".1111."}, 0xA8D8FF, 0xFFFFFF));
        RESPINGO = t("respingo", c -> mapa(c, new String[]{"..1..", ".121.", ".111.", "..1.."}, 0x6AA8F0, 0xD0E8FF)); GOTA = t("gota", c -> mapa(c, new String[]{"..1..", "..1..", ".111.", "12111", "11111", ".111."}, 0xFFFFFF, 0xFFFFFF)); MAGIA = t("magia", c -> mapa(c, new String[]{"...1...", "...2...", "..222..", "1223221", "..222..", "...2...", "...1..."}, 0xB0B0B0, 0xE0E0E0, 0xFFFFFF));
        EXPLOSAO = t("explosao", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float d = Mth.sqrt((x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)) / 8 + (c.vn(x, y, 3, 3) - 0.5f) * 0.55f; if (d < 0.94f) c.set(x, y, Canvas.a(d < 0.35f ? 0xFFFFF0 : d < 0.55f ? 0xFFE890 : d < 0.75f ? 0xD8D8D8 : 0xA0A0A0)); } });
        NOTA = t("nota", c -> mapa(c, new String[]{"...1111", "...1..1", "...1..1", "...1..1", ".111111", "1111.11", ".11...."}, 0xFFFFFF)); NEVE = t("neve", c -> mapa(c, new String[]{"..1..", ".111.", "11111", ".111.", "..1.."}, 0xFFFFFF)); ALMA = t("alma", c -> mapa(c, new String[]{".1111.", "122221", "123231", "122221", "122221", ".12121", "..1.1."}, 0x3AC8D0, 0xA8FFFA, 0x0A3A4A));
        ESPORO = t("esporo", c -> mapa(c, new String[]{".1.", "111", ".1."}, 0xFFFFFF)); BRAVO = t("bravo", c -> mapa(c, new String[]{"1.....1", ".11.11.", "..1.1..", ".......", "..1.1..", ".11.11.", "1.....1"}, 0xD03028)); FELIZ = t("feliz", c -> mapa(c, new String[]{"...1...", ".1.2.1.", "..222..", "1223221", "..222..", ".1.2.1.", "...1..."}, 0x2AA83A, 0x5AE05A, 0xD0FFC0));
        BRILHO = t("brilho", c -> mapa(c, new String[]{"....1....", "....1....", "....2....", "...232...", "112333211", "...232...", "....2....", "....1....", "....1...."}, 0xC0C0C0, 0xF0F0F0, 0xFFFFFF)); FOLHA = t("folha", c -> mapa(c, new String[]{"..111", ".1221", "12121", "1211.", "11..."}, 0xD0D0D0, 0xFFFFFF)); ANEL = t("anel", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float d = Mth.sqrt((x - 7.5f) * (x - 7.5f) + (y - 7.5f) * (y - 7.5f)); if (d > 5.6f && d < 8) c.set(x, y, 0xFFFFFFFF); } });
        DIGITOS = t("digitos", c -> { for (int n = 0; n < 10; n++) for (int i = 0; i < 15; i++) if (ALG[n].charAt(i) == '1') c.set(n % 5 * 3 + i % 3 + (n % 5 > 0 ? 0 : 0), n / 5 * 6 + i / 3, 0xFFFFFFFF); }); CORRENTE = t("linha", c -> c.rect(0, 0, 15, 15, 0xFFE8E8E8));
        for (int e = 0; e < 10; e++) { final int n = e; int i = t("racha" + e, c -> { com.triolevelup.sementerra.util.Rng r = new com.triolevelup.sementerra.util.Rng(771); int k = 2 + n; for (int q = 0; q < k; q++) { float x = 8, y = 8, g = q * 2.4f + r.nextFloat(), l = 2.5f + n * 0.75f + r.nextFloat() * 2; for (int p = 0; p < l; p++) { x += Mth.cos(g); y += Mth.sin(g); g += (r.nextFloat() - 0.5f) * 1.5f; int ix = Mth.floor(x), iy = Mth.floor(y); if (ix < 0 || iy < 0 || ix > 15 || iy > 15) break; c.set(ix, iy, 0xB0000000); if (r.chance(0.4f) && ix < 15) c.set(ix + 1, iy, 0x60000000); if (r.chance(0.3f) && iy < 15) c.set(ix, iy + 1, 0x50FFFFFF); } } c.set(8, 8, 0xB0000000); }); if (e == 0) RACHA = i; }
    }
}
