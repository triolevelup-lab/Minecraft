package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.world.World;

/** Líquidos e gases que correm em canos e tanques. Quantidades em mB (1000 = um balde). */
public final class Fluidos {
    private Fluidos() {}
    public static final int NADA = 0, AGUA = 1, LAVA = 2, OLEO = 3, SEIVA = 4, CALDA = 5, VAPOR = 6, LEITE = 7, COMBUSTIVEL = 8, MEL = 9, N = 10;
    private static final String[] NOME = {"Vazio", "Água", "Lava", "Óleo", "Seiva", "Calda", "Vapor", "Leite", "Combustível", "Mel"}, BLOCO = {"", "agua", "lava", "oleo", "seiva", "calda", "", "", "", ""};
    private static final int[] COR = {0, 0x3F76E4, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xFFFFFF, 0xDDE4EC, 0xF8F4EA, 0xE0A030, 0xF0A020};
    public static String nome(int f) { return NOME[f < 0 || f >= N ? 0 : f]; }
    /** Bloco que representa o líquido no mundo (null = não existe solto). */
    public static Block bloco(int f) { return f <= 0 || f >= N || BLOCO[f].isEmpty() ? null : Blocks.achar(BLOCO[f]); }
    public static int de(Block b) { if (!b.liquido) return NADA; for (int i = 1; i < N; i++) if (BLOCO[i].equals(b.key)) return i; return NADA; }
    /** Ladrilho e tinta para desenhar o líquido parado. */
    public static int ladrilho(int f) { Block b = bloco(f); return b != null ? b.tex[1] : Tiles.get("agua"); }
    public static int cor(int f) { return f < 0 || f >= N ? 0xFFFFFF : COR[f]; }
    private static final String[] BALDE = {"", "balde_agua", "balde_lava", "balde_oleo", "balde_seiva", "balde_calda", "", "balde_leite", "balde_combustivel", ""};
    public static int doBalde(String k) { for (int i = 1; i < N; i++) if (BALDE[i].equals(k)) return i; return NADA; }
    public static String balde(int f) { return f <= 0 || f >= N || BALDE[f].isEmpty() || Items.achar(BALDE[f]) == null ? null : BALDE[f]; }
    /** Enche ou esvazia um tanque com o balde da mão. */
    static boolean balde(World w, Player p, Maq.Tanque t) {
        ItemStack s = p.naMao(); if (s == null) return false; int f = doBalde(s.item.key); if (f != NADA) { if (t.enche(f, 1000, false) < 1000) return true; t.enche(f, 1000, true); if (!p.criativo()) { p.gastarMao(s); p.dar(ItemStack.of("balde")); } w.som(Som.BALDE, p.x, p.y + 1, p.z, 0.8f, 0.9f); return true; }
        if (s.item.key.equals("balde") && t.saiQtd() >= 1000 && balde(t.saiTipo()) != null) { ItemStack c = ItemStack.of(balde(t.saiTipo())); t.tira(1000); if (!p.criativo()) { s.n--; p.inv.set(p.mao, s); } p.dar(c); w.som(Som.BALDE, p.x, p.y + 1, p.z, 0.8f, 1.2f); return true; } return false;
    }
}
