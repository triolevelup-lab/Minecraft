package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Mth;

/** Fogos de artifício: cada foguete abre um desenho no céu. Quem está planando pega carona no impulso. */
public final class Fogos {
    private Fogos() {}
    /** chave, nome, cor do invólucro, cor da ponta, ingrediente que dá o formato. */
    public static final String[][] LISTA = {
            {"festa", "Foguete de Festa", "D8483A", "F8D048", "#corantes"}, {"estrela", "Foguete Estrela", "3A62D0", "FFF0A0", "ouro_pepita"}, {"saturno", "Foguete Saturno", "6A3AB0", "F0A860", "ferro_pepita"}, {"coracao", "Foguete Coração", "F05A8A", "FFD8E4", "maca"},
            {"salgueiro", "Foguete Salgueiro", "3A3026", "FFC040", "carvao"}, {"capivara", "Foguete Capivara", "8A5A30", "5AB0E8", "melancia"}, {"arco_iris", "Foguete Arco-Íris", "F4F4F8", "60E0A0", "quartzo"}, {"broto", "Foguete Broto", "5AA83A", "8A5A34", "sementes_trigo"}};
    public static final int FORMAS = LISTA.length;
    /** Formato pela chave do item, ou -1. */
    public static int forma(String key) { if (key.startsWith("foguete_")) for (int i = 0; i < FORMAS; i++) if (LISTA[i][0].equals(key.substring(8))) return i; return -1; }

    static void registrar() {
        for (int i = 0; i < FORMAS; i++) {
            final int f = i, a = Integer.parseInt(LISTA[i][2], 16), b = Integer.parseInt(LISTA[i][3], 16); Item t = Items.reg(new Item("foguete_" + LISTA[i][0], LISTA[i][1])).icone(Tiles.def("i_foguete_" + LISTA[i][0], c -> {
                int A = 0xFF000000 | a, B = 0xFF000000 | b, C = 0xFF000000 | Mth.shade(a, 0.68f), D = 0xFF000000 | Mth.mix(a, 0xFFFFFF, 0.35f); for (int y = 4; y <= 11; y++) { c.set(6, y, D); c.set(7, y, A); c.set(8, y, A); c.set(9, y, C); } for (int x = 6; x <= 9; x++) { c.set(x, 6, B); c.set(x, 9, B); } c.set(7, 1, B); c.set(8, 1, B); c.rect(6, 2, 9, 3, B); c.set(5, 3, B); c.set(10, 3, B); c.set(5, 11, C); c.set(10, 11, C); c.set(5, 12, C); c.set(10, 12, C); c.line(10, 12, 12, 15, 0xFFC8A878); c.set(7, 12, 0xFFFFB040); c.set(8, 12, 0xFFFFE070); c.set(7, 13, 0xFFFF7A20);
            })).aba(Items.F).dica("Solte no chão ou num ejetor. Planando, dá um empurrão");
            t.uso((w, p, st) -> {
                if (p.planando) { p.gastarMao(st); w.evento(p, 40, 30); w.som(Som.FOGUETE, p.x, p.y, p.z, 0.8f, 1); w.fx(Fxs.CHAMA, p.x, p.y, p.z, 14, 0.3f, 0.06f, 0); return true; }
                float s = p.yaw * Mth.RAD; Projetil.foguete(w, p.x + Mth.sin(s) * 0.8, p.y + 0.6, p.z - Mth.cos(s) * 0.8, f, w.rng); p.gastarMao(st); return true;
            }).usoBloco((w, p, st, x, y, z, l) -> { if (p.planando || l == 0) return false; Projetil.foguete(w, x + 0.5 + com.triolevelup.sementerra.util.Dir.X[l] * 0.6, y + (l == 1 ? 1.05 : 0.4), z + 0.5 + com.triolevelup.sementerra.util.Dir.Z[l] * 0.6, f, w.rng); p.gastarMao(st); return true; });
        }
    }
}
