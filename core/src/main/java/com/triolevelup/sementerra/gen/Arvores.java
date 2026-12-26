package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.World;

/** Formas de árvores de cada madeira. A mesma função serve para a geração e para mudas plantadas. */
public final class Arvores {
    private Arvores() {}

    /** Fruta que pode cair das folhas. */
    public static String fruta(String m) {
        switch (m) { case "carvalho": return "maca"; case "palmeira": return "coco"; case "jatoba": return "banana"; case "cerejeira": return "cereja"; case "araucaria": return "pinhao"; case "acacia": return "caju"; case "carvalho_escuro": return "jabuticaba"; case "seringueira": return "cupuacu"; case "ipe": return "manga"; case "jacaranda": return "pitanga"; case "mangue": return "acai_fruta"; case "salgueiro": return "maracuja"; case "betula": return "laranja"; default: return null; }
    }

    /** Muda cresce no mundo. Devolve false se não couber. */
    public static boolean crescer(World w, int x, int y, int z, String m, Rng r) {
        int h = m.equals("jatoba") ? 9 : 5;
        for (int i = 1; i < h; i++) { Block b = w.bloco(x, y + i, z); if (b.solido && !b.familia.equals("folhas")) return false; }
        w.ar(x, y, z);
        gerar(new Obra.Mundo(w), x, y, z, m, r);
        return true;
    }

    private static int T, F;

    /** Planta a árvore com a base do tronco em (x,y,z). */
    public static synchronized void gerar(Obra o, int x, int y, int z, String m, Rng r) {
        if (m.startsWith("cogu_")) { cogulume(o, x, y, z, m.substring(5), r); return; }
        if (m.equals("talo")) { talo(o, x, y, z, r); return; }
        if (m.equals("bengala")) { bengala(o, x, y, z, r); return; }
        T = Blocks.id(m + "_tronco"); F = Blocks.id(m + "_folhas");
        if (o.bloco(x, y - 1, z).key.equals("grama") || o.bloco(x, y - 1, z).key.equals("terra_arada")) o.set(x, y - 1, z, Blocks.TERRA, 0);
        switch (m) {
            case "pinheiro": pinheiro(o, x, y, z, r); break;
            case "jatoba": if (r.chance(0.35f)) gigante(o, x, y, z, r); else redonda(o, x, y, z, 6 + r.nextInt(5), 2.7f, r, true); break;
            case "acacia": acacia(o, x, y, z, r); break;
            case "carvalho_escuro": escuro(o, x, y, z, r); break;
            case "mangue": mangue(o, x, y, z, r); break;
            case "cerejeira": case "ipe": case "jacaranda": copa(o, x, y, z, r, m.equals("cerejeira")); break;
            case "araucaria": araucaria(o, x, y, z, r); break;
            case "baoba": baoba(o, x, y, z, r); break;
            case "palmeira": palmeira(o, x, y, z, r); break;
            case "salgueiro": salgueiro(o, x, y, z, r); break;
            case "seringueira": redonda(o, x, y, z, 7 + r.nextInt(4), 2.6f, r, false); break;
            case "carmesim": case "espectral": fungo(o, x, y, z, m, r); break;
            case "cristalino": cristal(o, x, y, z, r); break;
            case "engrenado": engrenado(o, x, y, z, r); break;
            case "fungico": fungico(o, x, y, z, r); break;
            case "sonho": sonho(o, x, y, z, r); break;
            case "betula": oval(o, x, y, z, 6 + r.nextInt(4), r); break;
            default: if (r.chance(0.12f)) carvalhao(o, x, y, z, r); else redonda(o, x, y, z, 4 + r.nextInt(3), 2.4f, r, false);
        }
    }

    private static void bola(Obra o, float cx, float cy, float cz, float rx, float ry, Rng r, float falha) {
        int a = Mth.ceil(rx), b = Mth.ceil(ry), X = Math.round(cx), Y = Math.round(cy), Z = Math.round(cz);
        for (int dy = -b; dy <= b; dy++) for (int dz = -a; dz <= a; dz++) for (int dx = -a; dx <= a; dx++) {
            float d = Mth.sq((X + dx - cx) / (rx + 0.25f)) + Mth.sq((Y + dy - cy) / (ry + 0.25f)) + Mth.sq((Z + dz - cz) / (rx + 0.25f));
            boolean fora = r.nextFloat() < falha; if (d > 1 || d > 0.72f && fora) continue;
            o.folha(X + dx, Y + dy, Z + dz, F, 0);
        }
    }
    private static void linha(Obra o, float x0, float y0, float z0, float x1, float y1, float z1, int id) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; int n = Math.max(1, Mth.ceil(Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))))); int ax = Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz) ? 0 : Math.abs(dz) > Math.abs(dx) ? 1 : 2;
        for (int i = 0; i <= n; i++) { float t = i / (float) n; o.tronco(Math.round(x0 + dx * t), Math.round(y0 + dy * t), Math.round(z0 + dz * t), id, ax); }
    }

    private static void redonda(Obra o, int x, int y, int z, int h, float rr, Rng r, boolean cipo) {
        for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0);
        for (int dy = -2; dy <= 1; dy++) { int q = dy < 0 ? (int) (rr + 0.4f) : 1; for (int dx = -q; dx <= q; dx++) for (int dz = -q; dz <= q; dz++) { boolean canto = Math.abs(dx) == q && Math.abs(dz) == q; boolean s = r.nextInt(2) == 0; if (canto && (dy >= 0 || s)) continue; o.folha(x + dx, y + h + dy - 1, z + dz, F, 0); } }
        o.folha(x, y + h, z, F, 0);
        if (cipo) for (int i = 0; i < 14; i++) { int d = 2 + r.nextInt(4), px = x + Dir.X[d] * 4 + (Dir.X[d] == 0 ? r.range(-2, 2) : 0), pz = z + Dir.Z[d] * 4 + (Dir.Z[d] == 0 ? r.range(-2, 2) : 0), py = y + h - 2 - r.nextInt(2), n = 2 + r.nextInt(5); int cp = Blocks.id("cipo"); if (o.id(px - Dir.X[d], py, pz - Dir.Z[d]) != F) continue; for (int k = 0; k < n && o.id(px, py - k, pz) == 0; k++) o.set(px, py - k, pz, cp, d); }
    }
    private static void oval(Obra o, int x, int y, int z, int h, Rng r) { for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0); bola(o, x, y + h - 1.4f, z, 1.9f, 2.9f, r, 0.35f); o.folha(x, y + h + 1, z, F, 0); }
    private static void carvalhao(Obra o, int x, int y, int z, Rng r) {
        int h = 8 + r.nextInt(6); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0); bola(o, x, y + h, z, 3, 2.4f, r, 0.4f);
        int n = 4 + r.nextInt(4); for (int i = 0; i < n; i++) { float a = r.nextFloat() * Mth.TAU, d = r.range(2.5f, 5.5f), b = r.range(0.45f, 0.95f) * h, X = x + Mth.cos(a) * d, Z = z + Mth.sin(a) * d, Y = y + b + d * 0.35f; linha(o, x, y + b - 1, z, X, Y, Z, T); bola(o, X, Y + 0.6f, Z, 2.4f, 1.8f, r, 0.45f); }
    }
    private static void pinheiro(Obra o, int x, int y, int z, Rng r) {
        int h = 7 + r.nextInt(7); if (r.chance(0.08f)) h += 9; for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0);
        int b = 2 + r.nextInt(2), mx = h > 12 ? 4 : 3; float raio = 0; int alt = 0; o.folha(x, y + h, z, F, 0); o.folha(x, y + h + 1, z, F, 0);
        for (int i = h - 1; i >= b; i--) { alt++; raio = alt % 3 == 0 ? Math.max(1, raio - 1.2f) : Math.min(mx, raio + 1f); int q = (int) raio; for (int dx = -q; dx <= q; dx++) for (int dz = -q; dz <= q; dz++) if (dx * dx + dz * dz <= q * q + 0.6f) o.folha(x + dx, y + i, z + dz, F, 0); }
    }
    private static void gigante(Obra o, int x, int y, int z, Rng r) {
        int h = 17 + r.nextInt(12); for (int i = -2; i < h; i++) for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) o.tronco(x + a, y + i, z + b, T, 0);
        for (int d = 0; d < 4; d++) { int q = Dir.H[d], bx = x + (d == 1 ? 2 : d == 3 ? -1 : r.nextInt(2)), bz = z + (d == 2 ? 2 : d == 0 ? -1 : r.nextInt(2)); for (int i = 0; i < 2 + r.nextInt(3); i++) o.tronco(bx, y + i, bz, T, 0); }
        bola(o, x + 0.5f, y + h, z + 0.5f, 5.2f, 2.6f, r, 0.4f); int n = 2 + r.nextInt(3); for (int i = 0; i < n; i++) { float a = r.nextFloat() * Mth.TAU, d = 4 + r.nextFloat() * 2, b = h * r.range(0.45f, 0.8f); linha(o, x, y + b, z, x + Mth.cos(a) * d, y + b + 2, z + Mth.sin(a) * d, T); bola(o, x + Mth.cos(a) * d, y + b + 3, z + Mth.sin(a) * d, 2.8f, 1.6f, r, 0.4f); }
        int cp = Blocks.id("cipo"); for (int i = 4; i < h - 2; i++) for (int d = 2; d < 6; d++) if (r.chance(0.2f)) { int px = x + (d == 5 ? 2 : d == 4 ? -1 : r.nextInt(2)), pz = z + (d == 3 ? 2 : d == 2 ? -1 : r.nextInt(2)); if (o.id(px, y + i, pz) == 0) o.set(px, y + i, pz, cp, d); }
    }
    private static void acacia(Obra o, int x, int y, int z, Rng r) {
        int h = 5 + r.nextInt(3), d = Dir.H[r.nextInt(4)], c = 2 + r.nextInt(2), px = x, pz = z; for (int i = 0; i < h; i++) { if (i >= h - c) { px += Dir.X[d]; pz += Dir.Z[d]; } o.tronco(px, y + i, pz, T, 0); } prato(o, px, y + h, pz, 3, r);
        if (r.chance(0.7f)) { int e = Dir.rot(d, 1 + r.nextInt(3)); px = x; pz = z; int b = h - c - 1; for (int i = b; i < h - 1; i++) { px += Dir.X[e]; pz += Dir.Z[e]; o.tronco(px, y + i, pz, T, 0); } prato(o, px, y + h - 1, pz, 2, r); }
    }
    private static void prato(Obra o, int x, int y, int z, int q, Rng r) { for (int dx = -q; dx <= q; dx++) for (int dz = -q; dz <= q; dz++) { if (Math.abs(dx) == q && Math.abs(dz) == q) continue; o.folha(x + dx, y, z + dz, F, 0); if (Math.abs(dx) + Math.abs(dz) <= q) o.folha(x + dx, y + 1, z + dz, F, 0); } }
    private static void escuro(Obra o, int x, int y, int z, Rng r) {
        int h = 6 + r.nextInt(4); for (int i = -1; i < h; i++) for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) o.tronco(x + a, y + i, z + b, T, 0);
        bola(o, x + 0.5f, y + h, z + 0.5f, 4.2f, 1.9f, r, 0.35f); for (int i = 0; i < 4; i++) { float a = r.nextFloat() * Mth.TAU; int b = h - 2 - r.nextInt(2); linha(o, x, y + b, z, x + Mth.cos(a) * 3.4f, y + b + 1, z + Mth.sin(a) * 3.4f, T); }
    }
    private static void mangue(Obra o, int x, int y, int z, Rng r) {
        int b = 2 + r.nextInt(3), h = b + 4 + r.nextInt(4); for (int i = b; i < h; i++) o.tronco(x, y + i, z, T, 0);
        for (int k = 0; k < 4 + r.nextInt(3); k++) { float a = r.nextFloat() * Mth.TAU, d = r.range(1.5f, 3.4f); linha(o, x, y + b, z, x + Mth.cos(a) * d, y - 1, z + Mth.sin(a) * d, T); int X = Math.round(x + Mth.cos(a) * d), Z = Math.round(z + Mth.sin(a) * d); for (int i = -2; i > -6 && !o.bloco(X, y + i, Z).solido; i--) o.set(X, y + i, Z, T, 0); }
        bola(o, x, y + h, z, 3.2f, 2, r, 0.4f); for (int k = 0; k < 2; k++) { float a = r.nextFloat() * Mth.TAU; linha(o, x, y + h - 3, z, x + Mth.cos(a) * 3, y + h - 1, z + Mth.sin(a) * 3, T); bola(o, x + Mth.cos(a) * 3, y + h, z + Mth.sin(a) * 3, 2, 1.4f, r, 0.4f); }
    }
    private static void copa(Obra o, int x, int y, int z, Rng r, boolean larga) {
        int h = 5 + r.nextInt(3); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0); int n = larga ? 3 + r.nextInt(2) : 2 + r.nextInt(3); float a0 = r.nextFloat() * Mth.TAU;
        for (int i = 0; i < n; i++) { float a = a0 + i * Mth.TAU / n + r.range(-0.4f, 0.4f), d = larga ? r.range(3f, 4.6f) : r.range(2f, 3.4f), t = h - 2 + r.nextInt(2), X = x + Mth.cos(a) * d, Z = z + Mth.sin(a) * d, Y = y + t + 2.2f; linha(o, x, y + t, z, X, Y - 0.6f, Z, T); bola(o, X, Y + 0.6f, Z, larga ? 2.9f : 2.5f, 1.9f, r, 0.35f); if (larga) for (int k = 0; k < 7; k++) { int fx = Math.round(X) + r.range(-3, 3), fz = Math.round(Z) + r.range(-3, 3); int fy = Math.round(Y) - 1; if (o.id(fx, fy + 1, fz) == F) for (int q = 0; q < 1 + r.nextInt(3); q++) o.folha(fx, fy - q, fz, F, 0); } }
        bola(o, x, y + h + 1.4f, z, larga ? 3.1f : 2.8f, 2.1f, r, 0.35f); o.tronco(x, y + h, z, T, 0);
        int pt = larga ? Blocks.id("petalas_rosa") : F == Blocks.id("ipe_folhas") ? Blocks.id("petalas_ipe") : 0; if (pt != 0) for (int k = 0; k < 16; k++) { int fx = x + r.range(-5, 5), fz = z + r.range(-5, 5); for (int q = 2; q > -3; q--) if (o.bloco(fx, y + q - 1, fz).key.equals("grama") && o.id(fx, y + q, fz) == 0) { o.set(fx, y + q, fz, pt, 0); break; } }
    }
    private static void araucaria(Obra o, int x, int y, int z, Rng r) {
        int h = 13 + r.nextInt(8); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0); int cam = 3 + r.nextInt(2);
        for (int c = 0; c < cam; c++) { int n = 7 + r.nextInt(3); float a0 = r.nextFloat(), d = 5f - c * 1.05f, yy = y + h - 3 + c * 1.6f; for (int i = 0; i < n; i++) { float a = a0 + i * Mth.TAU / n, X = x + Mth.cos(a) * d, Z = z + Mth.sin(a) * d; linha(o, x, yy - 1, z, X, yy + 0.8f, Z, T); int X0 = Math.round(X), Y0 = Math.round(yy + 1.2f), Z0 = Math.round(Z); for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { o.folha(X0 + dx, Y0, Z0 + dz, F, 0); if (dx == 0 || dz == 0) o.folha(X0 + dx, Y0 + 1, Z0 + dz, F, 0); } } }
        bola(o, x, y + h + cam * 1.3f - 1, z, 1.6f, 1.2f, r, 0.2f);
    }
    private static void baoba(Obra o, int x, int y, int z, Rng r) {
        int h = 9 + r.nextInt(5); for (int i = -2; i < h; i++) { float q = 2.3f - Math.abs(i - h * 0.35f) * 0.07f; int k = Mth.ceil(q); for (int dx = -k; dx <= k; dx++) for (int dz = -k; dz <= k; dz++) if (dx * dx + dz * dz <= q * q) o.tronco(x + dx, y + i, z + dz, T, 0); }
        int n = 5 + r.nextInt(3); float a0 = r.nextFloat(); for (int i = 0; i < n; i++) { float a = a0 + i * Mth.TAU / n, d = r.range(4f, 6.5f), X = x + Mth.cos(a) * d, Z = z + Mth.sin(a) * d, Y = y + h + r.range(1f, 3.4f); linha(o, x + Mth.cos(a), y + h - 1, z + Mth.sin(a), X, Y, Z, T); prato(o, Math.round(X), Math.round(Y) + 1, Math.round(Z), 2, r); }
    }
    private static void palmeira(Obra o, int x, int y, int z, Rng r) {
        int h = 7 + r.nextInt(5); float a = r.nextFloat() * Mth.TAU, c = r.range(1f, 3.4f), X = x, Z = z; for (int i = 0; i < h; i++) { float t = i / (float) h; X = x + Mth.cos(a) * c * t * t; Z = z + Mth.sin(a) * c * t * t; o.tronco(Math.round(X), y + i, Math.round(Z), T, 0); }
        int tx = Math.round(X), tz = Math.round(Z), ty = y + h; o.folha(tx, ty, tz, F, 0); for (int i = 0; i < 8; i++) { int dx = i == 0 || i == 1 || i == 7 ? 1 : i > 2 && i < 6 ? -1 : 0, dz = i > 0 && i < 4 ? 1 : i > 4 ? -1 : 0, n = dx != 0 && dz != 0 ? 3 : 4; for (int k = 1; k <= n; k++) o.folha(tx + dx * k, ty + (k == 1 ? 1 : k < 3 ? 0 : k == n ? -2 : -1) , tz + dz * k, F, 0); }
    }
    private static void salgueiro(Obra o, int x, int y, int z, Rng r) {
        int h = 5 + r.nextInt(3); for (int i = -1; i < h; i++) o.tronco(x, y + i, z, T, 0); bola(o, x, y + h, z, 4, 1.9f, r, 0.3f);
        for (int k = 0; k < 26; k++) { float a = r.nextFloat() * Mth.TAU, d = r.range(2.5f, 4.4f); int X = x + Math.round(Mth.cos(a) * d), Z = z + Math.round(Mth.sin(a) * d), n = 2 + r.nextInt(4); for (int q = 0; q < n; q++) o.folha(X, y + h - 1 - q, Z, F, 0); }
    }
    private static void fungo(Obra o, int x, int y, int z, String m, Rng r) {
        int h = 6 + r.nextInt(8), lu = Blocks.id("brasalume"), cp = Blocks.id("cipo_brasa"); boolean g = r.chance(0.15f); for (int i = 0; i < h; i++) { o.tronco(x, y + i, z, T, 0); if (g) { o.tronco(x + 1, y + i, z, T, 0); o.tronco(x, y + i, z + 1, T, 0); o.tronco(x - 1, y + i, z, T, 0); o.tronco(x, y + i, z - 1, T, 0); } }
        int q = 2 + (h > 8 ? 1 : 0); for (int dy = -3; dy <= 1; dy++) { int k = dy == 1 ? q - 1 : q; for (int dx = -k; dx <= k; dx++) for (int dz = -k; dz <= k; dz++) { boolean borda = Math.abs(dx) == k || Math.abs(dz) == k, canto = Math.abs(dx) == k && Math.abs(dz) == k; if (dy < 0 && !borda || canto && r.chance(0.6f) || dy == -3 && r.chance(0.6f)) continue; o.folha(x + dx, y + h + dy, z + dz, r.chance(0.07f) && dy > -2 ? lu : F, 0); if (dy == -3 && r.chance(0.2f)) for (int i = 1; i < 3 + r.nextInt(3); i++) if (o.id(x + dx, y + h + dy - i, z + dz) == 0) o.folha(x + dx, y + h + dy - i, z + dz, cp, dx == k ? 4 : dx == -k ? 5 : dz == k ? 2 : 3); } }
    }
    private static void cristal(Obra o, int x, int y, int z, Rng r) {
        int h = 7 + r.nextInt(8); for (int i = -1; i < h; i++) o.tronco(x, y + i, z, T, 0); String[] c = {"cristal_azul", "cristal_rosa", "cristal_verde", "cristal_dourado", "cristal_violeta"}; int cr = Blocks.id(r.pick(c)); for (int k = 0; k < 5; k++) { float a = r.nextFloat() * Mth.TAU, d = r.range(2f, 4f); int b = h / 2 + r.nextInt(h / 2); linha(o, x, y + b, z, x + Mth.cos(a) * d, y + b + 3, z + Mth.sin(a) * d, T); int X = Math.round(x + Mth.cos(a) * d), Y = y + b + 3, Z = Math.round(z + Mth.sin(a) * d); losango(o, X, Y, Z, 2, cr, r); }
        losango(o, x, y + h + 1, z, 3, cr, r);
    }
    private static void losango(Obra o, int x, int y, int z, int q, int cr, Rng r) { for (int dy = -q; dy <= q + 1; dy++) for (int dx = -q; dx <= q; dx++) for (int dz = -q; dz <= q; dz++) { int d = Math.abs(dx) + Math.abs(dz) + Math.max(0, Math.abs(dy) - 1); if (d <= q) o.folha(x + dx, y + dy, z + dz, d <= q - 2 || d == q && r.chance(0.12f) ? cr : F, 0); } }
    private static void engrenado(Obra o, int x, int y, int z, Rng r) {
        int h = 6 + r.nextInt(5), g = Blocks.id("bloco_engrenagem"), l = Blocks.id("lampada_vapor"); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, i % 4 == 3 ? g : T, 0);
        for (int c = 0; c < 2; c++) { int q = 4 - c * 2, Y = y + h - 1 + c * 2; for (int dx = -q; dx <= q; dx++) for (int dz = -q; dz <= q; dz++) { float d = Mth.sqrt(dx * dx + dz * dz), a = (float) Math.atan2(dz, dx); if (d <= q - 0.8f || d <= q + 0.3f && Mth.sin(a * 6) > 0) o.folha(x + dx, Y, z + dz, d < 1.2f ? g : F, 0); } } o.folha(x, y + h + 2, z, l, 0);
    }
    private static void fungico(Obra o, int x, int y, int z, Rng r) {
        int h = 6 + r.nextInt(7); float a = r.nextFloat() * Mth.TAU, c = r.range(0f, 2.2f); int X = x, Z = z; for (int i = 0; i < h; i++) { X = x + Math.round(Mth.cos(a) * c * i / h); Z = z + Math.round(Mth.sin(a) * c * i / h); o.tronco(X, y + i, Z, T, 0); }
        int q = 3 + r.nextInt(2); for (int dy = 0; dy < 3; dy++) { float k = q * (dy == 0 ? 1f : dy == 1 ? 0.85f : 0.5f); int n = Mth.ceil(k); for (int dx = -n; dx <= n; dx++) for (int dz = -n; dz <= n; dz++) { float d = Mth.sqrt(dx * dx + dz * dz); if (d <= k + 0.3f && (dy > 0 || d > k - 1.2f)) o.folha(X + dx, y + h - 1 + dy, Z + dz, F, 0); } } int cp = Blocks.id("cipo_lume"); for (int d = 2; d < 6; d++) for (int i = 0; i < 1 + r.nextInt(4); i++) { int vx = X + Dir.X[d] * (q + 1), vz = Z + Dir.Z[d] * (q + 1); if (o.id(vx - Dir.X[d], y + h - 1, vz - Dir.Z[d]) == F && o.id(vx, y + h - 1 - i, vz) == 0) o.set(vx, y + h - 1 - i, vz, cp, d); }
    }
    private static void sonho(Obra o, int x, int y, int z, Rng r) { int h = 5 + r.nextInt(6); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, T, 0); float q = r.range(2.4f, 3.9f); bola(o, x, y + h + q * 0.5f, z, q, q, r, 0.15f); for (int k = 0; k < 3; k++) { float a = r.nextFloat() * Mth.TAU; bola(o, x + Mth.cos(a) * q * 0.8f, y + h + r.range(0f, q), z + Mth.sin(a) * q * 0.8f, q * 0.55f, q * 0.5f, r, 0.2f); } }

    /** Cogumelo gigante luminoso da Micélia. */
    private static void cogulume(Obra o, int x, int y, int z, String cor, Rng r) {
        int pe = Blocks.id("pe_cogumelo"), ch = Blocks.id("chapeu_" + cor), cp = Blocks.id("cipo_lume"); int h = 7 + r.nextInt(12), q = 3 + r.nextInt(3); boolean grosso = h > 13;
        for (int i = -1; i < h; i++) { o.tronco(x, y + i, z, pe, 0); if (grosso) { o.tronco(x + 1, y + i, z, pe, 0); o.tronco(x, y + i, z + 1, pe, 0); o.tronco(x + 1, y + i, z + 1, pe, 0); } }
        int alt = cor.equals("magenta") ? 5 : cor.equals("ambar") ? 2 : 3; for (int dy = 0; dy <= alt; dy++) { float k = q * Mth.sqrt(1 - Mth.sq(dy / (alt + 0.6f))) + 0.2f; int n = Mth.ceil(k); for (int dx = -n; dx <= n; dx++) for (int dz = -n; dz <= n; dz++) { float d = Mth.sqrt(dx * dx + dz * dz); if (d <= k && (d > k - 1.3f || dy >= alt - 1)) o.folha(x + dx, y + h - (cor.equals("magenta") ? 2 : 0) + dy, z + dz, ch, 0); } }
        for (int d = 2; d < 6; d++) if (r.chance(0.6f)) for (int i = 1; i < 2 + r.nextInt(5); i++) { int vx = x + Dir.X[d] * q, vz = z + Dir.Z[d] * q, vy = y + h - (cor.equals("magenta") ? 2 : 0) - i; if (o.id(vx, vy, vz) != 0) break; o.set(vx, vy, vz, cp, Dir.opp(d)); }
    }
    /** Planta estelar ramificada. */
    private static void talo(Obra o, int x, int y, int z, Rng r) { ramo(o, x, y, z, 3 + r.nextInt(3), 4, r, Blocks.id("talo_estelar"), Blocks.id("flor_talo")); }
    private static void ramo(Obra o, int x, int y, int z, int h, int n, Rng r, int t, int f) {
        for (int i = 0; i < h; i++) { if (o.id(x, y + i, z) != 0 && i > 0) return; o.set(x, y + i, z, t, 0); } y += h; if (n == 0) { o.folha(x, y, z, f, 0); return; } int k = 1 + r.nextInt(3); boolean fez = false;
        for (int i = 0; i < k; i++) { int d = Dir.H[r.nextInt(4)], X = x + Dir.X[d], Z = z + Dir.Z[d]; if (o.id(X, y - 1, Z) != 0 || o.id(X, y, Z) != 0) continue; o.set(X, y - 1, Z, t, 0); ramo(o, X, y, Z, 1 + r.nextInt(3), n - 1, r, t, f); fez = true; } if (!fez) o.folha(x, y, z, f, 0);
    }
    private static void bengala(Obra o, int x, int y, int z, Rng r) { int b = Blocks.id("bengala"), h = 6 + r.nextInt(6), d = Dir.H[r.nextInt(4)], k = 2 + r.nextInt(2); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, b, 0); for (int i = 1; i <= k; i++) o.tronco(x + Dir.X[d] * i, y + h, z + Dir.Z[d] * i, b, Dir.axis(d)); o.tronco(x, y + h, z, b, 0); for (int i = 1; i < 3; i++) o.tronco(x + Dir.X[d] * k, y + h - i, z + Dir.Z[d] * k, b, 0); }

    /** Cogumelo gigante comum. */
    public static void cogumelao(Obra o, int x, int y, int z, boolean verm, Rng r) {
        int pe = Blocks.id("pe_cogumelo"), ch = Blocks.id(verm ? "chapeu_vermelho" : "chapeu_marrom"), h = 5 + r.nextInt(3); for (int i = 0; i < h; i++) o.tronco(x, y + i, z, pe, 0);
        if (verm) { for (int dy = -2; dy <= 1; dy++) { int q = dy == 1 ? 1 : 2; for (int dx = -q; dx <= q; dx++) for (int dz = -q; dz <= q; dz++) { boolean bo = Math.abs(dx) == q || Math.abs(dz) == q, ca = Math.abs(dx) == q && Math.abs(dz) == q; if (dy < 1 && (!bo || ca)) continue; o.folha(x + dx, y + h + dy - 1, z + dz, ch, 0); } } }
        else for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) if (Math.abs(dx) != 3 || Math.abs(dz) != 3) o.folha(x + dx, y + h, z + dz, ch, 0);
    }
}
