package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.model.Corpo;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DNA das criaturas-semente: uma criatura inteira (corpo, cores, temperamento, poder, voz e nome) cabe em 64 bits.
 * Nada é guardado além desse número, por isso cada mundo pode ter fauna própria quase de graça.
 */
public final class Genome {
    private Genome() {}
    /** Campos: posição inicial e quantidade de bits. */
    private static final int[][] CAMPO = {{0, 4}, {4, 4}, {8, 3}, {11, 3}, {14, 3}, {17, 3}, {20, 2}, {22, 3}, {25, 3}, {28, 3}, {31, 3}, {34, 3}, {37, 3}, {40, 2}, {42, 3}, {45, 5}, {50, 4}, {54, 4}, {58, 1}, {59, 2}, {61, 3}};
    static final int PLANO = 0, TAM = 1, CL = 2, CA = 3, CC = 4, PC = 5, PN = 6, NC = 7, KA = 8, FC = 9, ORELHA = 10, CHIFRE = 11, CAUDA = 12, ASA = 13, DORSO = 14, MATIZ = 15, MATIZ2 = 16, PADRAO = 17, BRILHO = 18, INDOLE = 19, PODER = 20;
    public static int gene(long d, int c) { return (int) (d >>> CAMPO[c][0]) & (1 << CAMPO[c][1]) - 1; }
    public static long comGene(long d, int c, int v) { long m = (1L << CAMPO[c][1]) - 1; return d & ~(m << CAMPO[c][0]) | (v & m) << CAMPO[c][0]; }

    private static final int[] PLANOS = {Corpo.QUAD, Corpo.QUAD, Corpo.QUAD, Corpo.BIPE, Corpo.AVE, Corpo.AVE, Corpo.PEIXE, Corpo.COBRA, Corpo.INSETO, Corpo.INSETO, Corpo.GOSMA, Corpo.FLUTUA, Corpo.POLVO, Corpo.DRAGAO, Corpo.RASTEIRO, Corpo.QUAD};
    private static final int[] PELES = {Corpo.PELO, Corpo.MANCHAS, Corpo.LISTRAS, Corpo.FAIXAS, Corpo.ESCAMAS, Corpo.ROSETAS, Corpo.BARRIGA, Corpo.DEGRADE, Corpo.MALHADO, Corpo.ZIGUEZAGUE, Corpo.ESPIRAL, Corpo.PINTAS, Corpo.VEIAS, Corpo.ESTRELAS, Corpo.BANDAS, Corpo.XADREZ};
    public static final String[] PODERES = {"nenhum", "salto", "investida", "veneno", "fogo", "gelo", "teleporte", "cura"};
    public static final String[] INDOLES = {"dócil", "tranquila", "arisca", "feroz"};

    private static final Map<Long, Corpo> CACHE = new LinkedHashMap<Long, Corpo>(64, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Corpo> e) { return size() > 256; } };

    public static int plano(long d) { return PLANOS[gene(d, PLANO)]; }
    public static int indole(long d) { return gene(d, INDOLE); }
    public static int poder(long d) { return gene(d, PODER); }
    public static int corA(long d) { return Mth.hsv(gene(d, MATIZ) / 32f, 0.28f + (gene(d, MATIZ2) & 3) * 0.17f, 0.5f + (gene(d, CC) & 3) * 0.14f); }
    public static int corB(long d) { return Mth.hsv(gene(d, MATIZ) / 32f + 0.08f + gene(d, MATIZ2) / 16f * 0.6f, 0.3f + (gene(d, KA) & 3) * 0.14f, 0.92f); }
    public static int corC(long d) { return Mth.hsv(gene(d, MATIZ2) / 16f + 0.5f, 0.55f, 0.4f + (gene(d, FC) & 3) * 0.17f); }

    /** Monta o corpo a partir do DNA. */
    public static synchronized Corpo corpo(long d) {
        Corpo c = CACHE.get(d); if (c != null) return c;
        c = new Corpo(); Rng r = new Rng(d ^ 0xB0D1L); c.plano = plano(d); c.corA = corA(d); c.corB = corB(d); c.corC = corC(d); c.pad = PELES[gene(d, PADRAO)]; c.escala = 0.5f + gene(d, TAM) * 0.1f; if (gene(d, TAM) == 15) c.escala = 2.6f;
        c.cl = 5 + gene(d, CL) * 1.15f; c.ca = 5 + gene(d, CA) * 1.05f; c.cc = 8 + gene(d, CC) * 1.8f; c.pc = 3 + gene(d, PC) * 1.7f; c.pl = 2 + gene(d, PN) * 0.8f + c.cl * 0.12f; c.pn = c.plano == Corpo.INSETO ? 4 + (gene(d, PN) & 3) * 2 : gene(d, PN) == 3 ? 6 : 4;
        c.nc = gene(d, NC) * 1.7f; c.na = 25 + (gene(d, KA) & 3) * 18; c.ka = 4 + gene(d, KA) * 0.75f; c.kl = c.ka * r.range(0.9f, 1.3f); c.kc = c.ka * r.range(0.85f, 1.25f); c.fc = Math.max(0, gene(d, FC) - 1); c.fl = c.kl * 0.6f; c.fa = c.ka * 0.5f; if (c.fc == 0) c.fl = 0;
        c.orelha = gene(d, ORELHA) == 7 ? 0 : gene(d, ORELHA); c.chifre = new int[]{0, 1, 2, 3, 4, 5, 7, 8}[gene(d, CHIFRE)]; c.cauda = new int[]{0, 1, 2, 3, 5, 6, 7, 9}[gene(d, CAUDA)]; c.asa = gene(d, ASA) == 0 || c.plano == Corpo.DRAGAO || c.plano == Corpo.AVE ? c.plano == Corpo.DRAGAO ? 2 : c.plano == Corpo.AVE ? 1 : 0 : gene(d, ASA) + (r.chance(0.5f) ? 1 : 0); c.dorso = new int[]{0, 1, 2, 3, 4, 5, 6, 9}[gene(d, DORSO)];
        if (c.asa > 0 && c.plano != Corpo.DRAGAO && c.plano != Corpo.AVE && gene(d, ASA) != 3) c.asa = 0;
        c.ct = 4 + r.nextInt(9); c.at = 9 + r.nextInt(8); c.ht = 3 + r.nextInt(5); c.dt = 3 + r.nextInt(4); c.boca = c.plano == Corpo.AVE ? r.chance(0.5f) ? 1 : 5 : new int[]{0, 3, 3, 2, 4, 6, 3, 7}[r.nextInt(8)]; c.olhos = r.chance(0.72f) ? 2 : r.pick(new int[]{1, 3, 4}); c.corO = r.chance(0.6f) ? 0x14141A : Mth.hsv(r.nextFloat(), 0.8f, 0.95f);
        if (gene(d, BRILHO) == 1) { c.brilho = 0.75f; c.olhoBrilha = true; } if (indole(d) == 3) c.olhoBrilha = true;
        if (c.plano == Corpo.GOSMA) { c.cl = c.cc = c.ca = 9 + gene(d, CL); } if (c.plano == Corpo.BIPE) { c.cc = c.cl * 0.8f; c.ca *= 1.25f; } if (c.plano == Corpo.COBRA) { c.cl = 3 + gene(d, CL) * 0.7f; c.ca = c.cl; c.pn = 8 + gene(d, CC); } if (c.plano == Corpo.PEIXE) { c.cl = 2 + gene(d, CL) * 0.8f; } if (c.plano == Corpo.RASTEIRO) { c.pc = 2 + gene(d, PC) * 0.4f; c.ca *= 0.7f; c.cauda = 6; c.ct = 12; c.nc = 0; if (c.fc < 3) { c.fc = 3; c.fl = c.kl * 0.7f; } }
        CACHE.put(d, c); return c;
    }

    // ------------------------------------------------------------------ números
    public static float vida(long d) { Corpo c = corpo(d); float v = c.cl * c.ca * c.cc / 60f * c.escala * c.escala; return Math.round(Mth.clamp(4 + v * (indole(d) >= 2 ? 1.5f : 1f) + (c.dorso == 2 ? 6 : 0), 4, 90)); }
    public static float dano(long d) { Corpo c = corpo(d); return Math.round((2 + c.escala * 2.6f + (c.chifre == 4 || c.chifre == 1 ? 1.5f : 0) + (c.boca == 2 || c.boca == 4 ? 1 : 0)) * (indole(d) == 3 ? 1.3f : 1)); }
    /** Velocidade em blocos por segundo. */
    public static float vel(long d) { Corpo c = corpo(d); return Mth.clamp(1.7f + c.pc * 0.14f + (gene(d, PADRAO) & 3) * 0.2f, 1.6f, 4.4f); }
    /** Como se move: 0 anda, 1 voa, 2 nada, 3 salta. */
    public static int anda(long d) { int p = plano(d); return p == Corpo.PEIXE ? 2 : p == Corpo.GOSMA ? 3 : p == Corpo.FLUTUA || p == Corpo.DRAGAO || p == Corpo.AVE && gene(d, ASA) >= 2 ? 1 : p == Corpo.POLVO ? 2 : 0; }
    private static final int[] EFEITOS = {-1, Fx.SALTO, Fx.VELOCIDADE, Fx.VISAO, Fx.ANTIFOGO, Fx.RESISTENCIA, Fx.PLUMA, Fx.REGENERACAO};
    /** Efeito de comer a carne: depende do poder da criatura. */
    public static int efeitoCarne(long d) { int e = EFEITOS[poder(d)]; return e >= 0 ? e : gene(d, BRILHO) == 1 ? Fx.BRILHO : -1; }

    // ------------------------------------------------------------------ nome
    private static final String[] S1 = {"Bru", "Zo", "Ka", "Mi", "Tor", "Lu", "Gra", "Fi", "Pa", "Xu", "Ne", "Vi", "Jo", "Ra", "Cu", "Ta", "Bo", "Sa", "Qui", "Mu", "Te", "Gu", "Dra", "Li", "Cho", "Ur", "I", "Ya", "Pi", "Mo", "Ze", "Ca"}, S2 = {"ra", "bi", "lo", "me", "ti", "go", "ru", "ne", "ca", "xi", "do", "va", "ju", "pi", "zu", "ri"}, S3 = {"no", "ra", "lho", "ca", "ré", "dor", "nga", "ú", "to", "lim", "xo", "pi", "ta", "çu", "ro", "bá", "nte", "la", "que", "zim", "co", "mo", "ju", "di"};
    public static String nome(long d) { long h = Rng.mix(d ^ 0x4E0EL); String s = S1[(int) (h & 31)]; if ((h >>> 5 & 3) != 0) s += S2[(int) (h >>> 7 & 15)]; return s + S3[(int) ((h >>> 12 & 0xFFFF) % S3.length)]; }

    public static void descrever(long d, List<String> o) {
        o.add("Corpo: " + Corpo.PLANO[plano(d)] + ", tamanho " + Math.round(corpo(d).escala * 100) + "%"); o.add("Índole: " + INDOLES[indole(d)]); o.add("Poder: " + PODERES[poder(d)]); o.add("Vida " + (int) vida(d) + "  Dano " + (int) dano(d)); if (gene(d, BRILHO) == 1) o.add("Bioluminescente"); o.add("DNA " + Long.toHexString(d).toUpperCase());
    }

    // ------------------------------------------------------------------ hereditariedade
    /** Filho de dois DNAs: cada gene vem de um dos pais, com chance de mutação. */
    public static long cruzar(long a, long b, Rng r, float mutacao) {
        long f = 0; for (int c = 0; c < CAMPO.length; c++) { int v = r.nextBoolean() ? gene(a, c) : gene(b, c); if (r.chance(mutacao)) v = r.nextInt(1 << CAMPO[c][1]); f = comGene(f, c, v); } return f;
    }
    /** DNA da k-ésima criatura nativa de um bioma neste mundo. tipo 0 mansa, 1 feroz, 2 chefe. */
    public static long nativa(long seed, int dim, int bioma, int k, int tipo) {
        long d = Rng.hash(Rng.hash(seed, dim * 1000L + bioma), k * 3L + tipo); int p = gene(d, PLANO);
        if (tipo == 0) { d = comGene(d, INDOLE, k & 1); if (PLANOS[p] == Corpo.PEIXE) d = comGene(d, PLANO, k % 3); } else { d = comGene(d, INDOLE, 3); if (PLANOS[p] == Corpo.PEIXE) d = comGene(d, PLANO, 8); if (gene(d, TAM) == 15) d = comGene(d, TAM, 9); }
        if (tipo == 2) { d = comGene(d, TAM, 15); d = comGene(d, BRILHO, 1); if (poder(d) == 0) d = comGene(d, PODER, 1 + (int) ((d >>> 33) % 7 + 7) % 7); }
        else if (gene(d, TAM) == 15) d = comGene(d, TAM, 11);
        return d;
    }
    /** Peixe nativo das águas deste mundo. */
    public static long peixe(long seed, int dim, int k) { long d = Rng.hash(Rng.hash(seed, dim, 0xF15L), k); d = comGene(d, PLANO, 6); d = comGene(d, INDOLE, k % 3 == 2 ? 2 : 0); return gene(d, TAM) > 10 ? comGene(d, TAM, 5) : d; }
    /** Aproximação do DNA de uma espécie comum, para poder cruzá-la no laboratório. */
    public static long deEspecie(Species s) {
        long d = Rng.hash(Rng.hash(s.key), 0xD9A); Corpo c = s.corpo; int p = 0; for (int i = 0; i < PLANOS.length; i++) if (PLANOS[i] == c.plano) p = i; d = comGene(d, PLANO, p); d = comGene(d, TAM, Mth.clamp(Math.round((c.escala - 0.5f) * 10), 0, 14)); d = comGene(d, CL, Mth.clamp(Math.round((c.cl - 5) / 1.15f), 0, 7)); d = comGene(d, CA, Mth.clamp(Math.round((c.ca - 5) / 1.05f), 0, 7)); d = comGene(d, CC, Mth.clamp(Math.round((c.cc - 8) / 1.8f), 0, 7)); d = comGene(d, PC, Mth.clamp(Math.round((c.pc - 3) / 1.7f), 0, 7));
        float[] h = Mth.toHsv(c.corA); d = comGene(d, MATIZ, (int) (h[0] * 31)); for (int i = 0; i < PELES.length; i++) if (PELES[i] == c.pad) d = comGene(d, PADRAO, i); d = comGene(d, INDOLE, s.indole == Species.HOSTIL ? 3 : s.indole == Species.NEUTRO ? 1 : 0); return d;
    }
    /** Qualquer texto vira um DNA (nomes, palavras, números). */
    public static long deTexto(String t) { try { return Long.parseUnsignedLong(t.trim(), 16); } catch (NumberFormatException e) { return Rng.hash(t.trim().toLowerCase()); } }
}
