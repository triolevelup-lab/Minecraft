package com.triolevelup.sementerra.model;

import static com.triolevelup.sementerra.model.Modelo.*;

import com.triolevelup.sementerra.item.Armor;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.HashMap;

/** Peças de armadura em 3D por cima do corpo humano: dez formas de elmo, oito de peito e materiais com desenho próprio. */
public final class Armaduras {
    public static final class Peca { public int papel, lado; public Caixa c; }
    private static final Peca[] NADA = {}; private static final HashMap<Item, Peca[]> CACHE = new HashMap<Item, Peca[]>();
    private final ArrayList<Peca> l = new ArrayList<Peca>(); private int cor, cor2, bri, pad;
    private Armaduras() {}

    public static Peca[] de(Item it) { Peca[] p = CACHE.get(it); if (p == null) { p = it.armadura != null ? new Armaduras().montar(it.armadura, it.vestir) : new Armaduras().solta(it); CACHE.put(it, p); } return p; }

    private Caixa b(int papel, int lado, double x, double y, double z, double lx, double ly, double lz, int c, int p) {
        Caixa k = new Caixa(); k.x0 = (float) (x - lx / 2); k.x1 = (float) (x + lx / 2); k.y0 = (float) (y - ly / 2); k.y1 = (float) (y + ly / 2); k.z0 = (float) (z - lz / 2); k.z1 = (float) (z + lz / 2); k.corA = c; k.corB = Mth.mix(c, cor2, 0.45f); k.pad = p; int h = l.size() * 13 + papel * 7; k.u = h % 40; k.v = h * 5 % 40; Peca q = new Peca(); q.papel = papel; q.lado = lado; q.c = k; l.add(q); return k;
    }
    private Caixa a(int papel, int lado, double x, double y, double z, double lx, double ly, double lz) { return b(papel, lado, x, y, z, lx, ly, lz, cor, pad); }
    private Caixa e(int papel, int lado, double x, double y, double z, double lx, double ly, double lz) { return b(papel, lado, x, y, z, lx, ly, lz, cor2, pad == Corpo.METAL ? Corpo.LISO : pad); }
    private void luz(int papel, int lado, double x, double y, double z, double lx, double ly, double lz) { if (bri < 0) return; b(papel, lado, x, y, z, lx, ly, lz, bri, Corpo.SOLIDO).modo |= LUZ; }

    private static int pele(String k) {
        if (k.equals("couro") || k.equals("cangaceiro") || k.equals("engenheiro")) return Corpo.LISO; if (k.equals("folhagem")) return Corpo.FOLHAS; if (k.equals("osso")) return Corpo.OSSO; if (k.equals("malha")) return Corpo.ESCAMAS; if (k.equals("onca")) return Corpo.ROSETAS; if (k.equals("arcana")) return Corpo.ESTRELAS;
        if (k.equals("diamante") || k.equals("esmeralda") || k.equals("rubi") || k.equals("safira") || k.equals("prisma") || k.equals("vazium")) return Corpo.CRISTAL; if (k.equals("abissalita") || k.equals("adamante")) return Corpo.VEIAS; if (k.equals("esporita")) return Corpo.PINTAS; if (k.equals("cronita")) return Corpo.CIRCUITO; return Corpo.METAL;
    }

    private Peca[] montar(Armor s, int k) {
        cor = s.cor; cor2 = s.cor2; bri = s.brilho; pad = pele(s.key);
        if (k == 0) { for (int q = -1; q <= 1; q += 2) { a(CANELA, q, 0, -4.1, 0, 4.9, 3.8, 4.9); a(CANELA, q, 0, -5.2, -1, 4.92, 1.7, 5.7); e(CANELA, q, 0, -2.2, 0, 5.2, 0.9, 5.2); if (s.peito == 5 || s.peito == 7) for (int i = 0; i < 2; i++) e(CANELA, q, q * 2.7, -2.4 + i * 1.1, 1 + i * 0.8, 0.5, 1, 2.2); luz(CANELA, q, 0, -3.8, -2.55, 1.2, 1.2, 0.3); } }
        else if (k == 1) { a(PEITO, 0, 0, 0.9, 0, 8.7, 2.6, 4.8); e(PEITO, 0, 0, 1.4, 0, 8.9, 1, 5); luz(PEITO, 0, 0, 1.4, -2.6, 1.8, 1.4, 0.4); for (int q = -1; q <= 1; q += 2) { a(PERNA, q, 0, -2.8, 0, 4.55, 6.4, 4.55); a(CANELA, q, 0, -1, 0, 4.45, 2.4, 4.45); e(CANELA, q, 0, -0.3, -1.9, 2.8, 2.2, 1.4); if (s.peito == 1 || s.peito == 4 || s.peito == 2) a(PERNA, q, q * 1.9, -1.4, 0, 1.4, 3.6, 4.9); } }
        else if (k == 2) peito(s.peito); else elmo(s.elmo, s.key); return l.toArray(NADA);
    }

    private void peito(int t) {
        a(PEITO, 0, 0, 8.7, 0, 8.9, 6.8, 5); a(PEITO, 0, 0, 3.4, 0, 8.5, 4.4, 4.7); e(PEITO, 0, 0, 5.5, 0, 9, 0.7, 5.1); for (int q = -1; q <= 1; q += 2) { a(BRACO, q, 0, -0.7, 0, 4.4, 5, 4.4); if (t != 3) a(ANTEBRACO, q, 0, -2.6, 0, 4.1, 3.4, 4.1); }
        if (t != 6) luz(PEITO, 0, 0, 9.4, -2.7, 1.8, 1.8, 0.5);
        switch (t) {
            case 1: for (int q = -1; q <= 1; q += 2) { a(BRACO, q, q * 0.4, 1.2, 0, 5.4, 2.6, 5.8); e(BRACO, q, q * 0.5, 2.6, 0, 4.6, 0.8, 5); a(BRACO, q, q * 0.9, -0.8, 0, 4.8, 1.8, 5.2); } break;
            case 2: for (int q = -1; q <= 1; q += 2) { a(BRACO, q, q * 0.4, 1.2, 0, 5.2, 2.6, 5.4); for (int i = -1; i <= 1; i++) { e(BRACO, q, q * 0.8, 3.2, i * 1.8, 1.1, 2.2, 1.1); e(BRACO, q, q * 1.2, 4.7, i * 1.8, 0.6, 1.2, 0.6); } } e(PEITO, 0, 0, 7, -2.8, 1, 5, 0.8); break;
            case 3: for (int i = 0; i < 6; i++) e(PEITO, 0, -3.4 + i * 1.36, 3.4 + i * 1.5, -2.6, 1.9, 2.1, 0.6); for (int i = 0; i < 6; i++) e(PEITO, 0, -3.4 + i * 1.36, 3.4 + i * 1.5, 2.6, 1.9, 2.1, 0.6); for (int i = 0; i < 4; i++) luz(PEITO, 0, -2.6 + i * 1.7, 4.2 + i * 1.9, -3, 0.7, 0.9, 0.4); break;
            case 4: a(PEITO, 0, 0, 9.4, -2.5, 6.6, 4.4, 1); a(PEITO, 0, 0, 4.2, -2.4, 5, 3.4, 0.8); e(PEITO, 0, 0, 11.4, 0, 7, 1.4, 5.6); for (int q = -1; q <= 1; q += 2) { a(BRACO, q, q * 0.5, 1.3, 0, 5.8, 3, 6); e(BRACO, q, q * 0.9, -0.6, 0, 5.2, 0.7, 5.6); a(ANTEBRACO, q, q * 0.5, -2.4, 0, 4.2, 4, 4.8); luz(BRACO, q, q * 3.4, 1.3, 0, 0.4, 1, 2.6); } break;
            case 5: { Caixa c = b(CAPA, 0, 0, -8.4, 0.7, 9.6, 17, 0.7, cor2, pad == Corpo.FOLHAS ? Corpo.FOLHAS : Corpo.TECIDO); c.corB = cor; e(PEITO, 0, 0, 11.6, 0.8, 9.4, 1.5, 5); for (int q = -1; q <= 1; q += 2) { a(BRACO, q, q * 0.3, 1.4, 0, 4.9, 2, 5); luz(PEITO, 0, q * 3.4, 11.2, -2.4, 1.1, 1.1, 0.6); } break; }
            case 6: for (int q = -1; q <= 1; q += 2) { b(PEITO, 0, q * 1.9, 6.6, 4.4, 3.2, 8.4, 3.4, Mth.shade(cor2, 1.1f), Corpo.METAL); e(PEITO, 0, q * 1.9, 11.2, 4.4, 1.6, 1, 1.6); e(PEITO, 0, q * 3.2, 7.4, -0.2, 1, 8.6, 5.6); } a(PEITO, 0, 0, 6.6, 4.4, 7.2, 1, 3.8); luz(PEITO, 0, 0, 8.8, 6.2, 1.4, 1.4, 0.5); luz(PEITO, 0, 1.8, 8.6, -2.7, 1.3, 1.3, 0.5); break;
            case 7: for (int q = -1; q <= 1; q += 2) for (int i = 0; i < 4; i++) { luz(PEITO, 0, q * (3 + i * 2.6), 10 + i * 1.6 - i * i * 0.2, 3 + i * 0.5, 2.6, 6.2 - i, 0.4); } break;
            default:
        }
    }

    private void casco() { a(CABECA, 0, 0, 8.3, 0, 9.2, 1.4, 9.2); a(CABECA, 0, 0, 4.8, 4.3, 9.2, 6.4, 0.9); for (int q = -1; q <= 1; q += 2) a(CABECA, 0, q * 4.3, 5.2, 0.8, 0.9, 5.6, 7.4); a(CABECA, 0, 0, 7, -4.3, 9.2, 1.6, 0.9); e(CABECA, 0, 0, 6.3, 0, 9.5, 0.7, 9.5); }
    private void elmo(int t, String key) {
        switch (t) {
            case 0: casco(); a(CABECA, 0, 0, 4.7, -4.5, 1.1, 3, 0.7); break;
            case 1: casco(); for (int i = 0; i < 4; i++) e(CABECA, 0, 0, 10 + (i == 1 || i == 2 ? 0.8 : 0), -3.2 + i * 2.6, 1.2, 2.6 + (i == 1 || i == 2 ? 1 : 0), 2.6); luz(CABECA, 0, 0, 7.2, -4.8, 1.4, 1.2, 0.4); break;
            case 2: casco(); for (int q = -1; q <= 1; q += 2) { e(CABECA, 0, q * 5.2, 7.4, 0, 1.8, 1.8, 1.8); e(CABECA, 0, q * 6.4, 8.8, 0, 1.4, 2.4, 1.4); e(CABECA, 0, q * 6.7, 10.8, -0.3, 0.9, 2.2, 0.9); } luz(CABECA, 0, 0, 7.4, -4.8, 1.4, 1.4, 0.4); break;
            case 3: a(CABECA, 0, 0, 7.9, 0, 9.4, 1.8, 9.4); for (int q = -1; q <= 1; q += 2) for (int i = -1; i <= 1; i++) { a(CABECA, 0, i * 3.6, 9.8 + (i == 0 ? 0.7 : 0), q * 4.3, 1.5, 2.4 + (i == 0 ? 1.4 : 0), 0.9); a(CABECA, 0, q * 4.3, 9.8 + (i == 0 ? 0.7 : 0), i * 3.4, 0.9, 2.4 + (i == 0 ? 1.4 : 0), 1.5); } e(CABECA, 0, 0, 7.2, 0, 9.6, 0.6, 9.6); if (bri < 0) bri = cor2; luz(CABECA, 0, 0, 8.3, -4.9, 1.5, 1.5, 0.5); for (int q = -1; q <= 1; q += 2) luz(CABECA, 0, q * 3, 8.2, -4.9, 0.9, 0.9, 0.5); break;
            case 4: a(CABECA, 0, 0, 4.2, 0, 9.3, 9, 9.3); e(CABECA, 0, 0, 8.9, 0, 7.6, 0.8, 7.6); b(CABECA, 0, 0, 4.7, -4.7, 7.4, 1.6, 0.4, 0x14141A, Corpo.SOLIDO); if (bri >= 0) for (int q = -1; q <= 1; q += 2) luz(CABECA, 0, q * 1.9, 4.7, -4.85, 1.8, 0.8, 0.3); e(CABECA, 0, 0, 2.2, -4.9, 2, 3.6, 0.8); for (int q = -1; q <= 1; q += 2) for (int i = 0; i < 2; i++) b(CABECA, 0, q * 2.8, 1.4 + i * 1.3, -4.72, 1.6, 0.5, 0.3, 0x14141A, Corpo.SOLIDO); break;
            case 5: if (key.equals("cangaceiro")) { a(CABECA, 0, 0, 8.8, 0.2, 9, 3, 8.8); for (int q = -1; q <= 1; q += 2) { double z = q * 4.9; a(CABECA, 0, 0, 10.2, z, 11.4, 5.2, 0.9); a(CABECA, 0, 0, 13, z, 8, 1.2, 0.9); for (int w = -1; w <= 1; w += 2) a(CABECA, 0, w * 6.2, 9.6, z, 1.6, 2.6, 0.9); } luz(CABECA, 0, 0, 11, -5.5, 2.4, 0.8, 0.3); luz(CABECA, 0, 0, 11, -5.5, 0.8, 2.4, 0.3); for (int q = -1; q <= 1; q += 2) luz(CABECA, 0, q * 3.4, 10.4, -5.5, 1.1, 1.1, 0.3); }
                else { a(CABECA, 0, 0, 8, 0, 14.4, 0.9, 14.4); a(CABECA, 0, 0, 9.8, 0, 9.4, 3, 9.4); a(CABECA, 0, 0, 11.7, 0, 6.8, 1.2, 6.8); e(CABECA, 0, 0, 8.9, 0, 9.7, 1, 9.7); for (int i = 0; i < 5; i++) luz(CABECA, 0, -5 + i * 2.5, 8.6, -5 + (i * 7 % 5) * 2.4, 1.3, 0.5, 1.3); } break;
            case 6: a(CABECA, 0, 0, 8.4, 0.3, 9.4, 1.2, 9.2); a(CABECA, 0, 0, 3.8, 4.5, 9.4, 9.4, 1); a(CABECA, 0, 0, 7.2, 5.4, 5, 3.4, 1.6); for (int q = -1; q <= 1; q += 2) a(CABECA, 0, q * 4.5, 3.8, 0.2, 1, 9.4, 8.8); a(CABECA, 0, 0, 7.8, -4.5, 9.4, 1.3, 1); e(CABECA, 0, 0, 0, 0.4, 10, 1.6, 9.6); luz(CABECA, 0, 0, 7.8, -5.1, 1.2, 1.2, 0.4); break;
            case 7: a(CABECA, 0, 0, 8.3, 0, 9, 1.2, 9); a(CABECA, 0, 0, 6, 4.3, 9, 4.4, 0.8); e(CABECA, 0, 0, 6.2, 0, 9.1, 1.3, 9.1); if (bri < 0) bri = 0x60E0F0; for (int q = -1; q <= 1; q += 2) { b(CABECA, 0, q * 2.1, 5, -4.7, 3.4, 3, 1.2, Mth.shade(cor2, 0.7f), Corpo.METAL); luz(CABECA, 0, q * 2.1, 5, -5.25, 2.4, 2, 0.3); a(CABECA, 0, q * 4.6, 5, 0, 0.8, 2.4, 2.4); } break;
            case 8: { a(CABECA, 0, 0, 9, 0, 9.8, 1.6, 9.8); a(CABECA, 0, 0, 0.1, 0, 10.4, 1.8, 10.4); a(CABECA, 0, 0, 4.6, 4.8, 9.8, 8, 1.2); for (int q = -1; q <= 1; q += 2) { a(CABECA, 0, q * 4.6, 4.6, -4.6, 1.4, 8, 1.4); a(CABECA, 0, q * 4.8, 4.6, 2.4, 1.2, 8, 4); e(CABECA, 0, q * 5.3, 4.8, 0, 0.9, 4, 4); } e(CABECA, 0, 0, 8, -5.1, 9, 1, 0.8); Caixa v = b(CABECA, 0, 0, 4.4, -4.9, 8, 6.4, 0.3, bri < 0 ? 0x9AE0F0 : bri, Corpo.SOLIDO); v.modo |= VIDRO; for (int q = -1; q <= 1; q += 2) { v = b(CABECA, 0, q * 4.9, 4.6, -1.8, 0.3, 6, 4.4, bri < 0 ? 0x9AE0F0 : bri, Corpo.SOLIDO); v.modo |= VIDRO; } break; }
            default: a(CABECA, 0, 0, 8.4, 0.3, 9.4, 1.2, 9.2); a(CABECA, 0, 0, 4.4, 4.5, 9.4, 8.4, 1); for (int q = -1; q <= 1; q += 2) { a(CABECA, 0, q * 4.5, 4.8, 0.8, 1, 7.6, 7.6); a(CABECA, 0, q * 3, 10.2, -0.6, 2.8, 2.8, 1.4); b(CABECA, 0, q * 3, 10, -1.35, 1.5, 1.6, 0.3, 0xE8A8A0, Corpo.LISO); } a(CABECA, 0, 0, 8.6, -4.7, 5, 2.6, 1.4); b(CABECA, 0, 0, 7.8, -5.6, 2, 1, 0.6, 0x14141A, Corpo.LISO); for (int q = -1; q <= 1; q += 2) luz(CABECA, 0, q * 1.7, 9.1, -5.45, 0.9, 0.7, 0.3);
        }
    }

    /** Itens de vestir que não fazem parte de um conjunto. */
    private Peca[] solta(Item it) {
        pad = Corpo.LISO; bri = -1; if (it.key.equals("mochila_jato")) { cor = 0x9AA4B4; cor2 = 0x4A5260; pad = Corpo.METAL; bri = 0xFF9A30; for (int q = -1; q <= 1; q += 2) { a(PEITO, 0, q * 2.3, 6.4, 4.4, 3.6, 9, 3.8); e(PEITO, 0, q * 2.3, 11.3, 4.4, 2.2, 1.2, 2.4); e(PEITO, 0, q * 2.3, 1.2, 4.4, 2.6, 1.6, 2.8); luz(PEITO, 0, q * 2.3, 0.3, 4.4, 1.8, 0.4, 2); e(PEITO, 0, q * 3.1, 7.6, -0.2, 1, 8.8, 5); } a(PEITO, 0, 0, 7.6, 3.6, 2.4, 5, 2); luz(PEITO, 0, 0, 8.4, 4.7, 1, 1.6, 0.4); }
        else if (it.key.equals("planador")) { cor = 0x8A6438; cor2 = 0xE86A3A; a(PEITO, 0, 0, 7, 3, 1, 12, 1); for (int q = -1; q <= 1; q += 2) { b(PEITO, 0, q * 2.4, 6, 3.4, 2.2, 13, 0.8, 0xE86A3A, Corpo.TECIDO); b(PEITO, 0, q * 4.2, 7.4, 3.4, 1.4, 10, 0.7, 0xF8E8C8, Corpo.TECIDO); a(PEITO, 0, q * 3.1, 7.6, -0.1, 0.9, 8.8, 5); } }
        else if (it.key.equals("gorro_saci")) { cor = 0xE02A20; cor2 = 0xF8F0E0; pad = Corpo.TECIDO; e(CABECA, 0, 0, 7.4, 0, 9.4, 1.6, 9.4); a(CABECA, 0, 0, 9.2, 0.2, 8.6, 2.4, 8.6); a(CABECA, 0, 0, 11, 1, 6, 2, 6); a(CABECA, 0, 0, 12, 3.4, 3.4, 2, 4); a(CABECA, 0, 0, 10.8, 5.8, 2.2, 2.6, 2); }
        else if (it.key.startsWith("coroa")) { cor = 0xFBD24A; cor2 = 0x3AA84A; bri = 0x7AFF9A; pad = Corpo.METAL; elmo(3, ""); }
        else if (it.vestir == 3) { cor = 0x8A9098; cor2 = 0x4A4E58; pad = Corpo.METAL; bri = 0x60E0F0; elmo(7, ""); } else if (it.vestir == 0) { cor = 0x8A9098; cor2 = 0x4A4E58; pad = Corpo.METAL; bri = 0x70FF9A; for (int q = -1; q <= 1; q += 2) { a(CANELA, q, 0, -4.1, 0, 4.9, 3.8, 4.9); a(CANELA, q, 0, -5.2, -1, 4.92, 1.7, 5.7); luz(CANELA, q, 0, -5.9, 0.4, 3, 0.4, 3); } }
        else { cor = 0x8A5A2E; cor2 = 0xE8C040; a(PEITO, 0, 0, 7, 3.6, 7, 8, 3); e(PEITO, 0, 0, 7.4, 5.2, 1.6, 1.6, 0.6); } return l.toArray(NADA);
    }
}
