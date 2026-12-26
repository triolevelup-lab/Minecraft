package com.triolevelup.sementerra.world;

import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Data;

/** Palavras escritas no mundo (placas, hologramas). O bloco guarda o texto; o desenhista guarda as letras já montadas. */
public final class Escrita {
    public static final int LINHAS = 4;
    public final String[] l = {"", "", "", ""};
    /** Corante usado (0..15) ou -1 para a cor natural. */
    public int cor = -1; public boolean luz;
    /** Espaço para o texto, em blocos, e o maior tamanho de um pixel de letra. */
    public float larg, alt, max; public final int natural; /** Chapa escura atrás das letras (hologramas). */ public final boolean fundo;
    /** Malha pronta, feita pelo desenhista; null pede para refazer. */
    public Object malha;

    public Escrita(float larg, float alt, float max, int natural, boolean fundo) { this.larg = larg; this.alt = alt; this.max = max; this.natural = natural; this.fundo = fundo; }

    public int rgb() { return cor < 0 ? natural : cor == 15 ? 0x14131A : Blocks.COR_RGB[cor & 15]; }
    public boolean vazia() { for (String s : l) if (!s.isEmpty()) return false; return true; }
    /** Tudo numa linha só, para o painel de mira e para a busca. */
    public String corrido() { StringBuilder b = new StringBuilder(); for (String s : l) if (!s.trim().isEmpty()) b.append(b.length() > 0 ? " " : "").append(s.trim()); return b.toString(); }
    /** O que um jogador digitou, sem códigos de cor nem caracteres de controle. */
    public static String limpa(String s, int max) { if (s == null) return ""; StringBuilder b = new StringBuilder(); for (int i = 0; i < s.length() && b.length() < max; i++) { char c = s.charAt(i); if (c >= 32 && c != 127 && c != '§') b.append(c); } return b.toString(); }
    public boolean por(int i, String s) { if (i < 0 || i >= LINHAS || s.equals(l[i])) return false; l[i] = s; malha = null; return true; }

    public Data salvar(Data d) { for (int i = 0; i < LINHAS; i++) if (!l[i].isEmpty()) d.put("l" + i, l[i]); if (cor >= 0) d.put("cor", cor); if (luz) d.put("luz", 1); return d; }
    public void ler(Data d) { for (int i = 0; i < LINHAS; i++) l[i] = d.s("l" + i); cor = d.i("cor", -1); luz = d.b("luz"); malha = null; }
}
