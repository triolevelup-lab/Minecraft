package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/** Ladrilhos que se mexem: líquidos, fogo e véus de portal. Os quadros são pintados na primeira vez que aparecem. */
public final class Anim {
    public static final List<Anim> TODAS = new ArrayList<Anim>();
    public final int tile, cada; private final int n; private final int[][] q; private final Quadro f; private final long sem;
    private interface Quadro { void pinta(Canvas c, int k, int n); }

    private Anim(String nome, int cada, int n, Quadro f) { tile = Tiles.get(nome); this.cada = cada; this.n = n; this.f = f; q = new int[n][]; sem = Rng.hash(nome); TODAS.add(this); }
    public int[] quadro(int i) { i = Math.floorMod(i, n); if (q[i] == null) { Canvas c = new Canvas(sem); f.pinta(c, i, n); q[i] = c.p; } return q[i]; }

    /** Líquido: dois ruídos que se cruzam em direções opostas; "corre" desce sem parar. */
    private static void liquido(String nome, final int[] cor, final int alfa, final int esc, final boolean corre, int cada) {
        new Anim(nome, cada, 32, new Quadro() { @Override public void pinta(Canvas c, int k, int n) {
            float d = k * 16f / n; for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                float a = corre ? c.vn(x, y - d * 2, esc, esc * 2, 1) : c.vn(x + d, y, esc, esc, 1), b = corre ? c.vn(x + 5, y - d, Math.max(2, esc / 2), esc, 2) : c.vn(x, y - d, esc, esc, 2), e = corre ? c.vn(x, y - d * 3, 2, 4, 3) : c.vn(x - d, y + d, Math.max(2, esc / 2), Math.max(2, esc / 2), 3);
                float v = a * 0.42f + b * 0.36f + e * 0.22f, m = Math.abs(a - b); if (!corre && m < 0.07f && v > 0.45f) v += 0.22f; int i = Mth.clamp((int) ((v - 0.18f) * 1.45f * cor.length), 0, cor.length - 1); c.set(x, y, alfa << 24 | cor[i]);
            } } });
    }
    private static void fogo(String nome, final int c0, final int c1, final int c2, final int c3) {
        new Anim(nome, 1, 24, new Quadro() { @Override public void pinta(Canvas c, int k, int n) {
            float t = k * 16f / n; for (int x = 0; x < 16; x++) { float a = c.vn(x, t, 4, 8, 1), b = c.vn(x, t * 2, 2, 4, 2); int h = 4 + (int) (a * 9 + b * 5); for (int j = 0; j < h && j < 16; j++) { float q = j / (float) h, r = c.vn(x, 15 - j + t * 2, 2, 4, 3); if (q > 0.55f && r < 0.3f) continue; c.set(x, 15 - j, Canvas.a(q < 0.3f ? c0 : q < 0.58f ? c1 : q < 0.82f ? c2 : c3)); } }
        } });
    }
    private static void veu(String nome, final int cor) {
        new Anim(nome, 1, 40, new Quadro() { @Override public void pinta(Canvas c, int k, int n) {
            float t = k * Mth.TAU / n; for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) { float dx = x - 7.5f, dy = y - 7.5f, d = Mth.sqrt(dx * dx + dy * dy), a = (float) Math.atan2(dy, dx); float v = 0.5f + 0.5f * Mth.sin(a * 2 + d * 0.75f - t * 2); v = v * 0.6f + c.vn(x, y, 4, 4, 1) * 0.4f; int q = v > 0.78f ? Mth.mix(cor, 0xFFFFFF, 0.55f) : v > 0.52f ? cor : v > 0.3f ? Mth.mix(cor, 0x000000, 0.32f) : Mth.mix(cor, 0x000000, 0.6f); c.set(x, y, 205 << 24 | q); }
        } });
    }

    static {
        int[] ag = {0x93A2B4, 0xA4B2C0, 0xB2BECA, 0xC0CCD6, 0xD2DCE4, 0xF2F8FC}, lv = {0xB03008, 0xCC4A0C, 0xE46614, 0xF4861E, 0xFFAE34, 0xFFE070}, ol = {0x140F0A, 0x1F1710, 0x2C2116, 0x3E301E, 0x5E4A2C}, sv = {0x1E7A66, 0x2CA486, 0x42CCA4, 0x72EEC2, 0xC0FFE6}, cd = {0xA85A1A, 0xC87826, 0xE09A3A, 0xF2BA5C, 0xFFE0A0};
        liquido("agua", ag, 160, 8, false, 1); liquido("agua_corrente", ag, 165, 4, true, 1); liquido("lava", lv, 255, 8, false, 2); liquido("lava_corrente", lv, 255, 4, true, 2); liquido("oleo", ol, 238, 8, false, 3); liquido("seiva", sv, 195, 8, false, 2); liquido("calda", cd, 220, 8, false, 3);
        fogo("fogo", 0xFFF4B8, 0xFFB838, 0xF07018, 0xB83210); String[] p = {"portal_abismo", "portal_vazio", "portal_crisalia", "portal_engrenaria", "portal_micelia", "portal_semente"}; int[] pc = {0xD0402A, 0x3A2A7A, 0xE08AF0, 0xE0A840, 0x3AE0C0, 0x7AF07A};
        for (int i = 0; i < p.length; i++) if (Tiles.has(p[i])) veu(p[i], pc[i]); if (Tiles.has("fogo_almas")) fogo("fogo_almas", 0xE8FFFF, 0x7AF0F0, 0x2AB4C8, 0x1A6A88);
    }
}
