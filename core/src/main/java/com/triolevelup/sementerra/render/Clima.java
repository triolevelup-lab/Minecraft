package com.triolevelup.sementerra.render;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.tex.Sprites;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;

/** Chuva, neve e a vida ao redor: chamas de tocha, folhas caindo, vaga-lumes, cinzas e esporos. */
final class Clima {
    private final Particulas p; private final Rng r = new Rng(991); Clima(Particulas p) { this.p = p; }

    /** Chuva e neve em riscos: posições vêm da coluna, sem guardar nada. */
    void desenhar(Cena c, ClientWorld w, Lote l, float tempo, int raio) {
        if (w.chuva < 0.02f || !w.dim.temClima()) return; int X = Mth.floor(c.cx), Z = Mth.floor(c.cz), y0 = Mth.floor(c.cy) - 9, y1 = Mth.floor(c.cy) + 11; float U = Sprites.BRANCO % Tiles.SIDE / 64f + 4 / 1024f, V = Sprites.BRANCO / Tiles.SIDE / 64f + 4 / 1024f, NU = Sprites.NEVE % Tiles.SIDE / 64f, NV = Sprites.NEVE / Tiles.SIDE / 64f, k16 = 16 / 1024f, b = Lote.cor(0, 0);
        for (int dx = -raio; dx <= raio; dx++) for (int dz = -raio; dz <= raio; dz++) {
            int d2 = dx * dx + dz * dz; if (d2 > raio * raio) continue; int bx = X + dx, bz = Z + dz, tipo = w.bioma(bx, bz).chuva; if (tipo == Biome.NADA) continue; int topo = Math.max(y0, w.topo(bx, bz)); if (topo >= y1) continue; long h = Rng.hash(bx, bz); int n = d2 < 16 ? 4 : d2 < 49 ? 3 : 2; float lz = Criaturas.luz(w.luzCrua(bx, topo + 1, bz)), dist = Mth.sqrt(d2), al = Mth.clamp(1.15f - dist / raio, 0, 1) * Math.min(1, w.chuva * 1.4f);
            for (int i = 0; i < n; i++) {
                if (r2(h, i * 5 + 3) > w.chuva * 1.3f) continue; float ox = r2(h, i * 5), oz = r2(h, i * 5 + 1), f = r2(h, i * 5 + 2);
                if (tipo == Biome.CHUVA) { float per = 20, y = y1 - Mth.frac(f + tempo * (0.95f + f * 0.25f)) * per; if (y < topo + 0.02f) continue; float cx = (float) (bx + ox - c.cx), cz = (float) (bz + oz - c.cz), cy = (float) (y - c.cy), len = 0.75f, larg = 0.012f + dist * 0.0016f, rx = c.dirX[0] * larg, rz = c.dirX[2] * larg, e = Math.max(topo + 0.01f, y - len) - y; float ca = Lote.cor(0x9ABCE8, (int) (120 * al)); l.reservar(1); l.vert(cx - rx, cy + e, cz - rz, U, V, ca, b, lz); l.vert(cx + rx, cy + e, cz + rz, U, V, ca, b, lz); l.vert(cx + rx + 0.05f, cy, cz + rz, U, V, ca, b, lz); l.vert(cx - rx + 0.05f, cy, cz - rz, U, V, ca, b, lz); }
                else { float y = y1 - Mth.frac(f + tempo * (0.085f + f * 0.03f)) * 20; if (y < topo + 0.05f) continue; float cx = (float) (bx + ox - c.cx) + Mth.sin(tempo * 0.9f + f * 40) * 0.35f, cz = (float) (bz + oz - c.cz) + Mth.cos(tempo * 0.7f + f * 31) * 0.35f, cy = (float) (y - c.cy), s = 0.045f + f * 0.03f; float ca = Lote.cor(0xFFFFFF, (int) (240 * al)); float[] D = c.dirX, C = c.cimaX; l.reservar(1); l.vert(cx - (D[0] + C[0]) * s, cy - (D[1] + C[1]) * s, cz - (D[2] + C[2]) * s, NU, NV + k16, ca, b, lz); l.vert(cx + (D[0] - C[0]) * s, cy + (D[1] - C[1]) * s, cz + (D[2] - C[2]) * s, NU + k16, NV + k16, ca, b, lz); l.vert(cx + (D[0] + C[0]) * s, cy + (D[1] + C[1]) * s, cz + (D[2] + C[2]) * s, NU + k16, NV, ca, b, lz); l.vert(cx - (D[0] - C[0]) * s, cy - (D[1] - C[1]) * s, cz - (D[2] - C[2]) * s, NU, NV, ca, b, lz); }
            }
        }
    }
    private static float r2(long h, int i) { return (Rng.mix(h + i * 0x9E37L) >>> 40) * 0x1.0p-24f; }

    /** Uma vez por tick: sorteia lugares próximos e deixa cada bloco soltar suas partículas. */
    void ambiente(ClientWorld w, Eu eu, int qtd) {
        int X = eu.bx(), Y = Mth.floor(eu.y + 1), Z = eu.bz(); if (w.chuva > 0.25f && w.dim.temClima()) for (int i = 0; i < 10 * w.chuva; i++) { int bx = X + r.range(-8, 8), bz = Z + r.range(-8, 8), t = w.topo(bx, bz); if (Math.abs(t - Y) < 9 && w.bioma(bx, bz).chuva == Biome.CHUVA) { Block b = w.bloco(bx, t, bz); if (!b.ar()) p.fx(Fxs.RESPINGO, bx + r.nextFloat(), t + 1.02, bz + r.nextFloat(), 1, 0, 0.02f, 0); } }
        for (int i = 0; i < qtd; i++) { int raio = (i & 1) == 0 ? 7 : 15, bx = X + r.range(-raio, raio), by = Y + r.range(-raio, raio), bz = Z + r.range(-raio, raio), id = w.id(bx, by, bz); if (id == 0) { ar(w, bx, by, bz); continue; } bloco(w, Blocks.ALL[id], bx, by, bz, w.meta(bx, by, bz)); }
    }
    private void ar(ClientWorld w, int x, int y, int z) {
        if (r.nextInt(10) != 0) return; double X = x + r.nextFloat(), Y = y + r.nextFloat(), Z = z + r.nextFloat(); switch (w.dim.ambiente()) {
            case 1: p.fx(Fxs.ESPORO, X, Y, Z, 1, 0.1f, 0.02f, r.chance(0.5f) ? 0xFF8A3A : 0x4A4040); break; case 2: p.fx(Fxs.ESPORO, X, Y, Z, 1, 0.1f, 0.01f, 0x9A6AF0); break; case 3: p.fx(Fxs.BRILHO, X, Y, Z, 1, 0.1f, 0.01f, Mth.hsv(r.nextFloat(), 0.35f, 1)); break; case 4: if (r.chance(0.5f)) p.fx(Fxs.VAPOR, X, Y, Z, 1, 0.1f, 0.01f, 0); break; case 5: p.fx(Fxs.ESPORO, X, Y, Z, 1, 0.1f, 0.015f, r.chance(0.6f) ? 0x7AFFC8 : 0xE08AFF); break; case 6: p.fx(Fxs.ESPORO, X, Y, Z, 1, 0.1f, 0.012f, Mth.hsv(r.nextFloat(), 0.5f, 1)); break;
            default: if (w.dim.id == 0 && w.sol() < 0.35f && w.chuva < 0.2f && y >= w.topo(x, z) && y < w.topo(x, z) + 4 && r.chance(0.35f)) { Biome b = w.bioma(x, z); if (b.temperatura > 0.35f && b.umidade > 0.3f) p.fx(Fxs.ESPORO, X, Y, Z, 1, 0.1f, 0.03f, 0xE8FF6A); } }
    }
    private void bloco(ClientWorld w, Block b, int x, int y, int z, int m) {
        String k = b.key; double cx = x + 0.5, cy = y, cz = z + 0.5; if (b.liquido) { if (b == Blocks.LAVA) { if (w.id(x, y + 1, z) == 0 && r.nextInt(6) == 0) { p.fx(Fxs.FAGULHA, x + r.nextFloat(), y + 1, z + r.nextFloat(), 1, 0, 0.05f, 0xFF9A30); if (r.nextInt(4) == 0) p.fx(Fxs.FUMACA, x + r.nextFloat(), y + 1.1, z + r.nextFloat(), 1, 0, 0.01f, 0); } } else if (b == Blocks.AGUA && r.nextInt(24) == 0) p.fx(Fxs.BOLHA, x + r.nextFloat(), y + r.nextFloat() * 0.6, z + r.nextFloat(), 1, 0, 0, 0); if (r.nextInt(8) == 0 && w.bloco(x, y - 1, z).cheio && w.id(x, y - 2, z) == 0) p.fx(Fxs.GOTA, x + r.nextFloat(), y - 1.05, z + r.nextFloat(), 1, 0, 0, b == Blocks.LAVA ? 0xFF8A2A : 0); return; }
        if (b.shape == com.triolevelup.sementerra.block.Shapes.TOCHA) { if ((m & 8) != 0 && b.estagios != null) return; int f = m & 7; double tx = cx, ty = y + 0.68, tz = cz; if (f >= 2) { tx -= com.triolevelup.sementerra.util.Dir.X[f] * 0.24; tz -= com.triolevelup.sementerra.util.Dir.Z[f] * 0.24; ty = y + 0.86; } if (k.contains("rubrita")) p.fx(Fxs.FAGULHA, tx, ty, tz, 1, 0.08f, 0.01f, 0xFF3A2A); else if (k.contains("alma")) { p.fx(Fxs.ALMA, tx, ty, tz, r.nextInt(4) == 0 ? 1 : 0, 0.03f, 0, 0); } else { p.fx(Fxs.CHAMA, tx, ty, tz, 1, 0.02f, 0.002f, 0); if (r.nextInt(3) == 0) p.fx(Fxs.FUMACA, tx, ty + 0.1, tz, 1, 0.02f, 0.004f, 0); } return; }
        if (b == Blocks.FOGO || k.startsWith("fogueira")) { if (k.contains("apagada")) return; p.fx(Fxs.FUMACA, x + r.nextFloat(), y + 0.8, z + r.nextFloat(), 1, 0.1f, 0.02f, 0); if (r.chance(0.4f)) p.fx(Fxs.FAGULHA, x + r.nextFloat(), y + 0.5, z + r.nextFloat(), 1, 0.1f, 0.04f, 0xFFA040); return; }
        if (b.vento == Block.V_FOLHA && b.shape == com.triolevelup.sementerra.block.Shapes.CUBO) { if (w.id(x, y - 1, z) == 0 && r.nextInt(k.contains("cerejeira") || k.contains("ipe") || k.contains("jacaranda") ? 5 : 26) == 0) { int c = Atlas.media(b.tex[2]); if (b.tinta != Block.T_NADA) c = Mth.mix(0, Itens3D.tinta(b), (c & 255) / 255f * 1.2f); p.fx(Fxs.FOLHA, x + r.nextFloat(), y - 0.05, z + r.nextFloat(), 1, 0, 0, c | 1); } return; }
        if (k.startsWith("portal_")) { if (r.nextInt(3) == 0) p.fx(Fxs.PORTAL, x + r.nextFloat(), y + r.nextFloat(), z + r.nextFloat(), 1, 0.2f, 0.05f, Atlas.media(b.tex[2]) | 0x101010); return; }
        if (k.startsWith("fornalha") || k.startsWith("forno") || k.startsWith("alto_forno")) { if (b.luz(m) != 0) { p.fx(Fxs.FUMACA, cx, y + 1.02, cz, 1, 0.15f, 0.01f, 0); int f = m & 7; if (f >= 2) p.fx(Fxs.CHAMA, cx + com.triolevelup.sementerra.util.Dir.X[f] * 0.54 + (r.nextFloat() - 0.5) * 0.4, y + 0.3, cz + com.triolevelup.sementerra.util.Dir.Z[f] * 0.54, 1, 0.05f, 0, 0); } return; }
        if (k.startsWith("vela_") && b.luz(m) != 0 || k.equals("abobora_acesa")) { if (r.nextInt(3) == 0) p.fx(Fxs.CHAMA, cx, y + 0.6, cz, 1, 0.05f, 0, 0); return; }
        if (b.emite() && r.nextInt(14) == 0 && w.luzCrua(x, y + 1, z) != 0) { int c = b.lr * 17 << 16 | b.lg * 17 << 8 | b.lb * 17; p.fx(k.contains("cogumelo") || k.contains("esporo") || k.contains("micel") ? Fxs.ESPORO : Fxs.BRILHO, x + r.nextFloat(), y + 0.3 + r.nextFloat(), z + r.nextFloat(), 1, 0.1f, 0.01f, c); return; }
        if (k.equals("mesa_encantamento") || k.equals("altar")) for (int i = 0; i < 2; i++) p.fx(Fxs.MAGIA, cx, y + 1.1, cz, 1, 0.5f, 0.03f, 0x9A7AF0);
    }
}
