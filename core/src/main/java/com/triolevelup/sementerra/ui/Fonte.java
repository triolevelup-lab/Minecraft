package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.utils.IntMap;
import com.triolevelup.sementerra.tex.Canvas;
import com.triolevelup.sementerra.tex.Painter;
import com.triolevelup.sementerra.tex.Tiles;
import java.util.ArrayList;
import java.util.List;

/** Letras em pixels, com todos os acentos do português. Cada letra ocupa um ladrilho do atlas, então texto e ícones saem no mesmo desenho. */
public final class Fonte {
    private Fonte() {}
    /** Linhas de cada letra: três de acento, sete de corpo e duas de perna. */
    public static final int LIN = 12, ENTRE = 11;
    static final class G { int w, tile; int[] l = new int[LIN]; }
    private static final G[] A = new G[384]; private static final IntMap<G> B = new IntMap<G>();
    /** letra, largura e linhas de cima para baixo (base 32, um bit por pixel). */
    private static final String[] D = {
        "05ehjlphe", "154c4444v", "25eh168hv", "35eh161he", "45359hv11", "55vgu11he", "6568guhhe", "75vh12444", "85ehhehhe", "95ehhf12c",
        "A5ehhvhhh", "B5uhuhhhu", "C5ehgggHe".replace('H', 'h'), "D5uhhhhhu", "E5vgsgggv", "F5vgsgggg", "G5fgjhhhe", "H5hhvhhhh", "I37222227", "J511111he", "K5hisihhh", "L5ggggggv", "M5hrlhhhh", "N5hpljhhh", "O5ehhhhhe", "P5uhugggg", "Q5ehhhhid", "R5uhuhhhh", "S5fge11he", "T5v444444", "U5hhhhhhe", "V5hhhhaa4", "W5hhhhlrh", "X5ha4ahhh", "Y5ha44444", "Z5v1248gv",
        "a500e1fhf", "b5ggmphhu", "c500ehghe", "d511djhhf", "e500ehvgf", "f434f4444", "g500fhhf1u", "h5ggmphhh", "i11011111", "j3101111152".replace("j3101", "j3101"), "k4889aca9", "l22222221", "m500qllhh", "n500uhhhh", "o500ehhhe", "p500mphugg", "q500djhf11", "r500mpggg", "s500fge1u", "t32272221", "u500hhhhf", "v500hhha4", "w500hhllf", "x500ha4ah", "y500hhhf1u", "z500v248v",
        "!11111101", "\"355", "#5aavavaa", "$54fge1u4", "%5hi2489h", "&54a4dmid", "'111", "(31244421", ")34211124", "*3525", "+5044v44", ",100000111", "-400000f0".replace("00000f0", "000f"), ".10000011", "/511248gg", ":10110011", ";101100111", "<41248421", "=500v0v", ">48421248", "?5eh12404", "@5ehnnmge", "[37444447", "\\5gg84211", "]37111117", "^54ah", "_50000000v", "`221", "{31224221", "|11111111", "}34221224", "~5009m",
        "°3252", "º325207", "ª335307", "–5000v", "•2003300", "·10001", "›3042124", "×500ha4ah", "÷5040v04", "→5042v24", "←5048v84", "↑54el4444", "↓54444le4", "♥50avve4", "★544veah", "✓50012k8", "«5005aka5", "»500kaka".replace("ka5k", "ka5k"), "ı10011111", "¿54048ghe", "¡11011111", "▲500044eev".replace("0044eev", "4evv"), "▼500vve44", "●400ff6".replace("ff6", "6ff6"), "○4006996", "■400ffff", "©5vhnllhv", "…5000000l"};
    private static final String[] AC = {"áÁ24", "àÀ84", "âÂ4a", "ãÃ9m", "äÄ0a", "éÉ24", "èÈ84", "êÊ4a", "ëË0a", "óÓ24", "òÒ84", "ôÔ4a", "õÕ9m", "öÖ0a", "úÚ24", "ùÙ84", "ûÛ4a", "üÜ0a", "ñÑ9m"};
    private static final String BASE = "aaaaaeeeeooooouuuun";

    private static int v(char c) { return Character.digit(c, 32); }
    private static G nova(char c, int w) { G g = new G(); g.w = w; if (c < 384) A[c] = g; else B.put(c, g); return g; }
    private static boolean feito, montada;
    /** Só os desenhos das letras, sem ladrilhos (para a tela de abertura). */
    static synchronized void montar() {
        if (montada) return; montada = true;
        for (String s : D) { G g = nova(s.charAt(0), v(s.charAt(1))); for (int i = 2; i < s.length() && i - 2 < LIN - 3; i++) g.l[i + 1] = v(s.charAt(i)); }
        for (int i = 0; i < AC.length; i++) { String s = AC[i]; char b = BASE.charAt(i); G m = nova(s.charAt(0), 5), a = A[b], M = nova(s.charAt(1), 5), k = A[Character.toUpperCase(b)]; System.arraycopy(a.l, 0, m.l, 0, LIN); System.arraycopy(k.l, 0, M.l, 0, LIN); m.l[2] = v(s.charAt(2)); m.l[3] = v(s.charAt(3)); M.l[0] = v(s.charAt(2)); M.l[1] = v(s.charAt(3)); }
        String[] q = {"í12", "î25", "ì42", "ï05"}; for (String s : q) { G g = nova(s.charAt(0), 3); g.l[2] = v(s.charAt(1)); g.l[3] = v(s.charAt(2)); for (int i = 5; i < 10; i++) g.l[i] = 2; } String[] Q = {"Í12", "Î25", "Ì42", "Ï05"}; for (String s : Q) { G g = nova(s.charAt(0), 3); System.arraycopy(A['I'].l, 0, g.l, 0, LIN); g.l[0] = v(s.charAt(1)); g.l[1] = v(s.charAt(2)); }
        for (char c : new char[]{'ç', 'Ç'}) { G g = nova(c, 5); System.arraycopy(A[c == 'ç' ? 'c' : 'C'].l, 0, g.l, 0, LIN); g.l[10] = 4; g.l[11] = 8; }
        G e = nova(' ', 3); e.tile = -1; alias('\u00A0', ' '); alias('—', '–'); alias('“', '"'); alias('”', '"'); alias('’', '\''); alias('‘', '\'');
    }
    public static synchronized void init() {
        if (feito) return; feito = true; montar();
        for (int i = 0; i < 384; i++) if (A[i] != null) tile(A[i], i); for (IntMap.Entry<G> g : B) tile(g.value, g.key);
    }
    private static void alias(char a, char b) { G g = de(b); if (a < 384) A[a] = g; else B.put(a, g); }
    private static void tile(final G g, int c) { if (g.tile != 0) return; g.tile = Tiles.def("letra_" + c, new Painter() { @Override public void paint(Canvas k) { for (int y = 0; y < LIN; y++) for (int x = 0; x < g.w; x++) if ((g.l[y] >> g.w - 1 - x & 1) != 0) k.set(x + 1, y + 2, 0xFFFFFFFF); } }); }
    /** Desenho da letra: linhas de cima para baixo, um bit por pixel. */
    static int[] linhas(char c) { montar(); return de(c).l; } public static int largura(char c) { montar(); return de(c).w; } /** Ladrilho do atlas com a letra (−1 no espaço). */ public static int ladrilho(char c) { return de(c).tile; }
    static G de(char c) { G g = c < 384 ? A[c] : B.get(c); return g == null ? A['?'] : g; }

    /** Largura em pixels (códigos de cor §x não contam). */
    public static int larg(String s) { int t = 0; for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c == '§') { i++; continue; } t += de(c).w + 1; } return Math.max(0, t - 1); }
    /** Quebra em linhas que cabem na largura; respeita \n e leva a cor para a linha seguinte. */
    public static List<String> quebra(String s, int larg) {
        List<String> o = new ArrayList<String>(); for (String par : s.split("\n", -1)) { String cor = "", l = ""; for (String p : par.split(" ")) { String t = l.isEmpty() ? cor + p : l + " " + p; if (larg(t) <= larg || l.isEmpty()) l = t; else { o.add(l); cor = ultima(l); l = cor + p; } while (larg(l) > larg && l.length() > 4) { int k = l.length() - 1; while (k > 3 && larg(l.substring(0, k)) > larg) k--; if (l.charAt(k - 1) == '§') k--; o.add(l.substring(0, k)); l = ultima(l.substring(0, k)) + l.substring(k); } } o.add(l); } return o;
    }
    private static String ultima(String s) { int i = s.lastIndexOf('§'); return i < 0 || i + 1 >= s.length() ? "" : s.substring(i, i + 2); }
    /** Corta com reticências. */
    public static String corta(String s, int larg) { if (larg(s) <= larg) return s; int k = s.length(); while (k > 0 && larg(s.substring(0, k)) + 6 > larg) k--; return s.substring(0, k) + "…"; }
    public static final int[] COR = {0x000000, 0x4A70E0, 0x3FA34D, 0x2AA1A8, 0xB83A3A, 0xB050D0, 0xF0A830, 0xAAB2C0, 0x5A6272, 0x7A9CFF, 0x7CE05A, 0x5AE0E0, 0xFF6A5A, 0xFF7AD8, 0xFFE65A, 0xFFFFFF};
}
