package com.triolevelup.sementerra.model;

import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;

/** Desenhos de pele: 32 padrões de 64×64. Vermelho = brilho do pelo, verde = mistura entre a cor A e a B, azul = parte que acende. */
public final class Peles {
    private Peles() {}
    public static final int L = 512, A = 256, P = 64;
    private static int s; private static float lat(int x, int y, int q) { return (Rng.hash(977L * s + q * 7919L, x * 131071L + y) >>> 40) * 0x1.0p-24f; }
    private static float vn(float x, float y, float cx, float cy, int q) { float fx = x / cx, fy = y / cy; int ix = Mth.floor(fx), iy = Mth.floor(fy); float u = fx - ix, v = fy - iy; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); return Mth.lerp(Mth.lerp(lat(ix, iy, q), lat(ix + 1, iy, q), u), Mth.lerp(lat(ix, iy + 1, q), lat(ix + 1, iy + 1, q), u), v); }
    private static boolean mod(float a, int m, int k) { return Math.floorMod(Mth.floor(a), m) < k; }

    /** Pixels RGBA (0xAARRGGBB) da folha inteira. */
    public static int[] pintar() {
        int[] o = new int[L * A];
        for (s = 0; s < 32; s++) for (int y = 0; y < P; y++) for (int x = 0; x < P; x++) {
            float gr = lat(x, y, 0), b = 0.72f + (gr - 0.5f) * 0.10f, g = 0, l = 0;
            switch (s) {
                case Corpo.LISO: b = 0.72f + (vn(x, y, 3, 3, 1) - 0.5f) * 0.07f; break;
                case Corpo.PELO: b = 0.72f + (vn(x, y, 1, 3, 1) - 0.5f) * 0.26f + (gr - 0.5f) * 0.06f; break;
                case Corpo.MANCHAS: g = vn(x, y, 6, 6, 1) * 0.7f + vn(x, y, 3, 3, 2) * 0.3f > 0.56f ? 1 : 0; break;
                case Corpo.LISTRAS: { float w = x + (vn(x, y, 9, 5, 1) - 0.5f) * 5; g = mod(w, 7, 2) && vn(x, y, 5, 9, 2) > 0.3f ? 1 : 0; break; }
                case Corpo.FAIXAS: g = mod(x + 1, 6, 3) ? 1 : 0; b += (vn(x, y, 1, 2, 1) - 0.5f) * 0.12f; break;
                case Corpo.ESCAMAS: { int ly = y / 3, dx = Math.floorMod(x + (ly & 1) * 2, 4), dy = y % 3; b = dy == 2 || dx == 0 ? 0.60f : dy == 0 ? 0.80f : 0.72f; b += (lat((x + (ly & 1) * 2) / 4, ly, 3) - 0.5f) * 0.10f; g = lat((x + (ly & 1) * 2) / 4, ly, 4) > 0.86f ? 0.7f : 0; break; }
                case Corpo.ROSETAS: { float m = 99, i = 0; int cx = x / 7, cy = y / 6; for (int a = -1; a <= 1; a++) for (int q = -1; q <= 1; q++) { float px = (cx + a) * 7 + 1.5f + lat(cx + a, cy + q, 5) * 4, py = (cy + q) * 6 + 1.5f + lat(cx + a, cy + q, 6) * 3, d = Mth.sqrt((x - px) * (x - px) + (y - py) * (y - py) * 1.2f); if (d < m) { m = d; i = lat(cx + a, cy + q, 7); } } g = m > 1.3f && m < 2.6f ? lat(x, y, 8) > 0.16f ? 1 : 0.1f : m <= 1.3f ? 0.28f : 0; if (i > 0.8f && m < 1.4f) g = 1; break; }
                case Corpo.PENAS: { int ly = y / 3, dx = Math.floorMod(x + (ly & 1) * 2, 4), dy = y % 3; b = dy == 2 ? (dx == 1 || dx == 2 ? 0.58f : 0.70f) : dx == 0 ? 0.66f : 0.76f; b += (gr - 0.5f) * 0.05f; break; }
                case Corpo.PEDRA: b = 0.72f + (vn(x, y, 4, 3, 1) - 0.5f) * 0.34f + (gr - 0.5f) * 0.08f; { float q = Math.abs(vn(x, y, 9, 9, 2) - 0.5f); if (q < 0.022f) b = 0.44f; } g = vn(x, y, 5, 5, 3) > 0.7f ? 0.8f : 0; break;
                case Corpo.METAL: { int qx = x % 16, qy = y % 16; b = 0.72f + (vn(x, y, 12, 1, 1) - 0.5f) * 0.12f; if (qx == 0 || qy == 0) b = 0.5f; else if (qx == 1 || qy == 1) b = 0.86f; if ((qx == 3 || qx == 13) && (qy == 3 || qy == 13)) { b = 0.92f; g = 0.6f; } break; }
                case Corpo.MADEIRA: { int ty = y / 5; b = 0.72f + (vn(x, y, 14, 1, 1) - 0.5f) * 0.30f + (lat(ty, 3, 5) - 0.5f) * 0.10f; if (y % 5 == 4) b = 0.44f; if (Math.floorMod(x + ty * 11, 24) == 0) b = 0.48f; break; }
                case Corpo.CRISTAL: { float q = vn(x + y * 0.6f, y - x * 0.4f, 6, 9, 1), w = vn(x - y, x + y, 5, 7, 2); b = 0.56f + (int) (q * 5) / 5f * 0.40f; g = w > 0.62f ? 0.8f : w > 0.45f ? 0.35f : 0; l = q > 0.72f ? 0.6f : 0; break; }
                case Corpo.LIMO: { float q = vn(x, y, 5, 7, 1); b = 0.60f + q * 0.28f; g = vn(x, y, 3, 6, 2) > 0.62f ? 0.8f : 0; if (g > 0) b += 0.06f; break; }
                case Corpo.OSSO: b = 0.76f + (vn(x, y, 2, 6, 1) - 0.5f) * 0.18f; g = vn(x, y, 4, 4, 2) > 0.74f ? 0.6f : 0; break;
                case Corpo.TRAPOS: { b = 0.72f + ((x + y & 1) - 0.5f) * 0.05f + (vn(x, y, 3, 5, 1) - 0.5f) * 0.26f; g = vn(x, y, 4, 4, 2) > 0.72f ? 1 : 0; if (g == 0 && vn(x, y, 4, 4, 2) > 0.67f) b -= 0.16f; break; }
                case Corpo.CIRCUITO: { int qx = x % 12, qy = y % 10; b = 0.68f + (gr - 0.5f) * 0.05f; boolean t = qy == 3 && qx < 9 || qx == 9 && qy >= 3 && qy < 8 || qy == 7 && qx > 8; if (t) { g = 0.9f; l = 0.75f; } if (qx == 2 && qy == 6) { g = 1; l = 1; } if (qx == 0 && qy == 0) b = 0.9f; break; }
                case Corpo.ESTRELAS: { b = 0.64f + (vn(x, y, 10, 10, 1) - 0.5f) * 0.36f; float q = lat(x, y, 9); if (q > 0.968f) { g = 1; b = 0.95f; l = 1; } else if (vn(x, y, 12, 12, 3) > 0.62f) g = 0.22f; break; }
                case Corpo.VEIAS: { float q = Math.abs(vn(x, y, 8, 8, 1) - 0.5f), w = Math.abs(vn(x + 30, y, 5, 6, 2) - 0.5f); if (q < 0.035f || w < 0.018f) { g = 1; b = 0.9f; l = 0.95f; } else { if (q < 0.075f) g = 0.25f; b = 0.68f + (vn(x, y, 3, 3, 3) - 0.5f) * 0.2f; } break; }
                case Corpo.XADREZ: g = (x / 4 + y / 4 & 1) == 0 ? 1 : 0; break;
                case Corpo.MALHADO: { float m = 99, m2 = 99, i = 0; int cx = x / 9, cy = y / 9; for (int a = -1; a <= 1; a++) for (int q = -1; q <= 1; q++) { float px = (cx + a) * 9 + lat(cx + a, cy + q, 5) * 9, py = (cy + q) * 9 + lat(cx + a, cy + q, 6) * 9, d = Mth.sqrt((x - px) * (x - px) + (y - py) * (y - py)); if (d < m) { m2 = m; m = d; i = lat(cx + a, cy + q, 7); } else if (d < m2) m2 = d; } g = m2 - m > 1.5f && i > 0.38f ? 1 : 0; b = 0.72f + (vn(x, y, 1, 3, 1) - 0.5f) * 0.12f; break; }
                case Corpo.ZIGUEZAGUE: { int z = Math.abs(Math.floorMod(x, 8) - 4); g = Math.floorMod(y + z, 9) < 3 ? 1 : 0; b += (vn(x, y, 2, 2, 1) - 0.5f) * 0.1f; break; }
                case Corpo.ESPIRAL: { float dx = x % 16 - 7.5f, dy = y % 16 - 7.5f, d = Mth.sqrt(dx * dx + dy * dy), a = (float) Math.atan2(dy, dx) / Mth.TAU; g = Mth.frac(d / 4.2f - a) < 0.42f ? 1 : 0; break; }
                case Corpo.PINTAS: { int cx = x / 5, cy = y / 5; float px = cx * 5 + 1 + lat(cx, cy, 5) * 2.4f, py = cy * 5 + 1 + lat(cx, cy, 6) * 2.4f, R = 0.7f + lat(cx, cy, 7) * 1.1f; if (lat(cx, cy, 8) > 0.35f && (x - px) * (x - px) + (y - py) * (y - py) < R * R) { g = 1; l = 0.7f; } b += (vn(x, y, 3, 3, 1) - 0.5f) * 0.12f; break; }
                case Corpo.CHAMAS: { float q = vn(x, y, 3, 7, 1) * 0.65f + vn(x, y, 2, 4, 2) * 0.35f; g = q > 0.6f ? 1 : q > 0.48f ? 0.5f : 0; b = 0.62f + q * 0.34f; l = q > 0.42f ? 1 : 0.4f; break; }
                case Corpo.BANDAS: { int q = Math.floorMod(y + (x >> 4 & 1), 4); b = q == 3 ? 0.52f : 0.72f + (lat(y / 4, x / 16, 5) - 0.5f) * 0.18f; g = lat(y / 4, x / 16, 6) > 0.6f ? 0.8f : 0; break; }
                case Corpo.TECIDO: b = 0.72f + ((x + y & 1) - 0.5f) * 0.06f + (vn(x, y, 2, 7, 1) - 0.5f) * 0.14f; break;
                case Corpo.CASCO: { int ly = y / 6, q = Math.floorMod(x + (ly & 1) * 4, 8), w = y % 6; b = q == 0 || w == 0 ? 0.48f : q == 1 || w == 1 ? 0.86f : 0.72f; g = q > 2 && q < 6 && w > 2 && w < 5 ? 0.85f : 0; break; }
                case Corpo.FOLHAS: { float q = vn(x, y, 3, 3, 1) * 0.6f + gr * 0.4f; b = 0.48f + (int) (q * 5) / 5f * 0.46f; g = vn(x, y, 4, 4, 2) > 0.7f ? 0.7f : 0; break; }
                case Corpo.LA: { float q = vn(x, y, 2, 2, 1) * 0.6f + vn(x + 0.5f, y + 0.5f, 1, 1, 2) * 0.4f; b = 0.62f + q * 0.22f; break; }
                case Corpo.SOLIDO: b = 0.722f; break;
                default:
            }
            int px = s % 8 * P + x, py = s / 8 * P + y; o[py * L + px] = 0xFF000000 | c(b) << 16 | c(g) << 8 | c(l);
        }
        return o;
    }
    private static int c(float v) { return Mth.clamp((int) (v * 255), 0, 255); }
}
