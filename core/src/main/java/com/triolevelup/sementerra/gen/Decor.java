package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.Chunk;
import java.util.List;

/** Vegetação e enfeites naturais. "Grandes" podem atravessar a borda do chunk; "pequenos" ocupam uma coluna só. */
final class Decor {
    private final Gerador g; private final int brasalume = Blocks.id("brasalume");
    Decor(Gerador g) { this.g = g; }

    private static String pesado(String[] l, Rng r) { int t = 0; for (int i = 1; i < l.length; i += 2) t += Integer.parseInt(l[i]); int k = r.nextInt(t); for (int i = 0; i < l.length; i += 2) if ((k -= Integer.parseInt(l[i + 1])) < 0) return l[i]; return l[0]; }
    /** y do espaço livre sobre o chão, ou -1. */
    private int chao(Bruto b, int x, int z, Rng r) { if (!g.teto) { int y = b.alt(x, z); return y < 1 ? -1 : y + 1; } int y = g.mar + 1 + r.nextInt(78); if (b.id(x, y, z) != 0) return -1; while (y > g.mar && b.id(x, y - 1, z) == 0) y--; return y <= g.mar || !Blocks.ALL[b.id(x, y - 1, z)].solido ? -1 : y; }
    private static boolean terroso(Block b, Biome bi) { String f = b.key; return b == bi.topo || b == bi.meio || b == Blocks.GRAMA || b == Blocks.TERRA || b == Blocks.PODZOL || f.startsWith("areia") || b.gravidade || f.equals("lama") || f.equals("musgo"); }

    void grandes(Obra o, Bruto b, Rng r) {
        int bx = b.cx << 4, bz = b.cz << 4; if (!o.toca(bx - 9, bz - 9, bx + 24, bz + 24)) return;
        if (g.teto) { Rng q = new Rng(r.nextLong()); for (int i = 0; i < 9; i++) luzTeto(o, b, bx + q.nextInt(16), bz + q.nextInt(16), q); }
        Biome meio = g.biomaDe(b.bioma(8, 8)); int passes = g.teto ? 3 : g.ilhas ? 1 : 1; Rng re = new Rng(r.nextLong());
        for (String e : meio.extras) { int n = vezes(e, re); for (int i = 0; i < n; i++) { int x = bx + re.nextInt(16), z = bz + re.nextInt(16); int y = chao(b, x, z, re); long s = re.nextLong(); if (y > 0 && !g.est.ocupado(x, z)) grande(o, b, e, x, y, z, new Rng(s)); } }
        for (int i = 0; i < 16 * passes; i++) {
            int x = bx + r.nextInt(16), z = bz + r.nextInt(16); float p = r.nextFloat(); long s = r.nextLong(); Biome bi = g.biomaDe(b.bioma(x, z)); if (bi.densArvores <= 0 || p * 16 > bi.densArvores) continue;
            Rng q = new Rng(s); int y = chao(b, x, z, q); if (y < 0 || g.est.ocupado(x, z)) continue; String m = pesado(bi.arvores, q); if (y < g.mar && !(m.equals("mangue") && y >= g.mar - 3)) continue; Block c = Blocks.ALL[b.id(x, y - 1, z)]; if (!terroso(c, bi) || c.key.startsWith("areia") && !m.equals("palmeira") && g.tipo == 0) continue;
            if (m.startsWith("cogu_") || !m.equals("talo")) { int alto = 0; while (alto < 6 && b.id(x, y + alto, z) == 0) alto++; if (alto < 6 && !m.equals("mangue")) continue; } Arvores.gerar(o, x, y, z, m, q);
        }
    }

    private int vezes(String e, Rng r) {
        switch (e) { case "rochedo": return r.nextInt(6) == 0 ? 1 : 0; case "iceberg": return r.nextInt(7) == 0 ? 1 : 0; case "espinhos_gelo": return r.nextInt(5) == 0 ? 1 + r.nextInt(2) : 0; case "cogumelao": return g.dim.id == 0 && r.nextInt(3) > 0 ? 1 : r.nextInt(3); case "osso": return r.nextInt(70) == 0 ? 1 : 0; case "fossil": return r.nextInt(16) == 0 ? 1 : 0; case "magma": return r.nextInt(3) == 0 ? 1 : 0;
            case "basalto": case "pilares_basalto": return r.nextInt(3) + 1; case "rochedo_vazio": return r.nextInt(7) == 0 ? 1 : 0; case "espinhos_cristal": return r.nextInt(3); case "engrenagens": return r.nextInt(5) == 0 ? 1 : 0; case "sucata": return r.nextInt(5) == 0 ? 1 : 0; case "chamines": return r.nextInt(6) == 0 ? 1 : 0; case "jujubas": return r.nextInt(3); default: return 0; }
    }

    private static void blob(Obra o, int x, int y, int z, float rx, float ry, int id, int id2, Rng r) { int a = Mth.ceil(rx) + 1, h = Mth.ceil(ry) + 1; for (int dy = -h; dy <= h; dy++) for (int dz = -a; dz <= a; dz++) for (int dx = -a; dx <= a; dx++) { float d = Mth.sq(dx / rx) + Mth.sq(dy / ry) + Mth.sq(dz / rx); boolean alt = r.nextInt(4) == 0; if (d <= 1.05f) o.set(x + dx, y + dy, z + dz, alt ? id2 : id, 0); } }
    /** Cone inclinado: espinhos de gelo, cristais. */
    private static void espinho(Obra o, float x, float y, float z, float dx, float dy, float dz, float r0, int n, int id) { for (int i = 0; i < n * 2; i++) { float t = i / (n * 2f), q = r0 * (1 - t) + 0.35f, X = x + dx * n * t, Y = y + dy * n * t, Z = z + dz * n * t; int k = Mth.ceil(q); for (int a = -k; a <= k; a++) for (int b = -k; b <= k; b++) for (int c = -k; c <= k; c++) if (a * a + b * b + c * c <= q * q) o.set(Math.round(X) + a, Math.round(Y) + b, Math.round(Z) + c, id, 0); } }

    private void grande(Obra o, Bruto b, String e, int x, int y, int z, Rng r) {
        boolean seco = y >= g.mar;
        switch (e) {
            case "rochedo": if (seco) { int p = Blocks.id(g.dim.id == 0 ? r.pick(new String[]{"pedregulho", "andesito", "pedra"}) : g.dim.pedra), q = g.dim.id == 0 ? Blocks.id("pedregulho_musgoso") : p; blob(o, x, y, z, r.range(1.2f, 2.6f), r.range(1.1f, 2f), p, q, r); if (r.nextBoolean()) blob(o, x + r.range(-2, 2), y, z + r.range(-2, 2), 1.4f, 1.2f, p, q, r); } break;
            case "iceberg": if (y < g.mar - 4) { int gc = Blocks.id("gelo_compacto"), ga = Blocks.id("gelo_azul"), h = 5 + r.nextInt(12); float q = r.range(3.5f, 7f); for (int dy = -7; dy <= h; dy++) { float k = dy < 0 ? q * (1 + dy / 9f) : q * (1 - dy / (h + 1.5f)); int m = Mth.ceil(k); for (int dx = -m; dx <= m; dx++) for (int dz = -m; dz <= m; dz++) if (dx * dx + dz * dz <= k * k * r.range(0.75f, 1.05f)) o.set(x + dx, g.mar + dy, z + dz, dy > h * 0.55f ? Blocks.NEVE.id : dy < -3 ? ga : gc, 0); } } break;
            case "espinhos_gelo": if (seco) { int gc = Blocks.id("gelo_compacto"); int h = r.chance(0.1f) ? 26 + r.nextInt(16) : 7 + r.nextInt(8); espinho(o, x, y - 2, z, 0, 1, 0, h > 20 ? 3.2f : 2.1f, h, gc); } break;
            case "cogumelao": if (seco) { if (g.dim.id == 0) Arvores.cogumelao(o, x, y, z, r.nextBoolean(), r); else Arvores.gerar(o, x, y, z, r.pick(new String[]{"cogu_ciano", "cogu_magenta", "cogu_ambar", "cogu_verde"}), r); } break;
            case "osso": case "fossil": { int os = Blocks.id("osso_bloco"), n = 5 + r.nextInt(4), d = r.nextInt(2); int yy = e.equals("osso") ? y - 1 : y; for (int i = 0; i < n * 2; i++) { int X = x + (d == 0 ? i : 0), Z = z + (d == 0 ? 0 : i); o.set(X, yy + 1, Z, os, d == 0 ? 2 : 1); if (i % 2 == 0 && i < n * 2 - 3) for (int s = -1; s <= 1; s += 2) for (int k = 1; k < 5; k++) { int w = k < 3 ? k : 5 - k + 1, h = k < 3 ? 1 : k == 3 ? 2 : 3; o.set(X + (d == 0 ? 0 : s * w), yy + h, Z + (d == 0 ? s * w : 0), os, 0); } } int X = x + (d == 0 ? n * 2 + 1 : 0), Z = z + (d == 0 ? 0 : n * 2 + 1); for (int a = -1; a <= 1; a++) for (int c = 0; c < 3; c++) for (int k = -1; k <= 1; k++) if (!(c == 1 && a == (d == 0 ? 1 : 0) * 0 && k == 1)) o.set(X + a, yy + 1 + c, Z + k, os, 0); break; }
            case "magma": if (seco || g.teto) { float q = r.range(1.6f, 3.8f); int m = Mth.ceil(q) + 1, bs = Blocks.id(g.dim.id == 0 ? "basalto" : "rocha_negra"); for (int dx = -m; dx <= m; dx++) for (int dz = -m; dz <= m; dz++) { float d = dx * dx + dz * dz; if (d <= q * q) { o.set(x + dx, y - 1, z + dz, Blocks.LAVA.id, 0); o.set(x + dx, y - 2, z + dz, bs, 0); o.set(x + dx, y, z + dz, 0, 0); } else if (d <= (q + 1.3f) * (q + 1.3f)) { o.set(x + dx, y - 1, z + dz, r.nextInt(3) == 0 ? Blocks.id("magma") : bs, 0); o.set(x + dx, y - 2, z + dz, bs, 0); } } } break;
            case "basalto": case "pilares_basalto": { int bs = Blocks.id("basalto"), n = 3 + r.nextInt(5); for (int i = 0; i < n; i++) { int X = x + r.range(-2, 2), Z = z + r.range(-2, 2), h = (e.equals("basalto") ? 2 : 4) + r.nextInt(e.equals("basalto") ? 5 : 11); for (int k = -4; k < h; k++) o.set(X, y + k, Z, bs, 0); } break; }
            case "rochedo_vazio": { int p = Blocks.id("pedra_vazia"), q = Blocks.id("minerio_vazium"); espinho(o, x, y - 2, z, r.range(-0.4f, 0.4f), 1, r.range(-0.4f, 0.4f), r.range(1.6f, 3f), 7 + r.nextInt(10), p); o.set(x, y, z, q, 0); break; }
            case "espinhos_cristal": { String c = r.pick(new String[]{"azul", "rosa", "verde", "dourado", "violeta", "rubro"}); int id = Blocks.id("cristal_" + c), br = Blocks.id("broto_" + c), n = 2 + r.nextInt(4); for (int i = 0; i < n; i++) espinho(o, x + r.range(-1, 1), y - 2, z + r.range(-1, 1), r.range(-0.6f, 0.6f), 1, r.range(-0.6f, 0.6f), r.range(0.6f, 1.7f), 4 + r.nextInt(9), id); for (int i = 0; i < 8; i++) { int X = x + r.range(-4, 4), Z = z + r.range(-4, 4), Y = g.teto ? y : g.idCru(X, y - 1, Z) != 0 ? y : y - 1; if (o.id(X, Y, Z) == 0 && o.bloco(X, Y - 1, Z).cheio) o.set(X, Y, Z, br, 0); } break; }
            case "engrenagens": { int R = 4 + r.nextInt(6), id = Blocks.id(r.pick(new String[]{"bloco_latao", "bloco_bronze", "bloco_cobre", "bloco_engrenagem"})), ax = r.nextInt(2), cy = y + R / 2 - r.nextInt(3); for (int a = -R - 1; a <= R + 1; a++) for (int c = -R - 1; c <= R + 1; c++) { float d = Mth.sqrt(a * a + c * c), an = (float) Math.atan2(a, c); boolean dente = d <= R + 1.2f && Math.sin(an * (R + 3)) > 0.1; if ((d <= R + 0.3f && d > R - 2.2f || dente && d > R - 1 || d < 1.6f || (Math.abs(a) < 1 || Math.abs(c) < 1) && d < R)) for (int k = 0; k < 2; k++) o.set(x + (ax == 0 ? a : k), cy + c, z + (ax == 0 ? k : a), id, 0); } break; }
            case "sucata": { int n = 14 + r.nextInt(18); String[] it = {"chapa_ferro", "chapa_bronze", "limalha", "bloco_engrenagem", "ferrugita", "latonita"}; for (int i = 0; i < n; i++) { int X = x + (int) (r.gauss() * 2), Z = z + (int) (r.gauss() * 2), h = Math.max(0, 3 - Math.abs(X - x) - Math.abs(Z - z) + r.nextInt(2)); for (int k = -1; k <= h; k++) o.set(X, y + k, Z, Blocks.id(r.pick(it)), 0); } break; }
            case "chamines": { int h = 6 + r.nextInt(9), id = Blocks.id("tijolos"), lt = Blocks.id("bloco_latao"); for (int k = -2; k <= h; k++) for (int a = -1; a <= 1; a++) for (int c = -1; c <= 1; c++) if (a != 0 || c != 0) o.set(x + a, y + k, z + c, k == h || k % 5 == 0 ? lt : id, 0); else o.set(x, y + k, z, k < 0 ? Blocks.id("magma") : 0, 0); break; }
            case "jujubas": { int n = 1 + r.nextInt(3); for (int i = 0; i < n; i++) { int id = Blocks.id(r.nextBoolean() ? "jujuba_rosa" : "jujuba_azul"), X = x + r.range(-3, 3), Z = z + r.range(-3, 3); int s = 1 + r.nextInt(2); for (int a = 0; a < s; a++) for (int c = 0; c < s; c++) for (int k = -1; k < s; k++) o.set(X + a, y + k, Z + c, id, 0); } break; }
            default:
        }
    }

    /** Cachos de brasalume no teto das cavernas do Abismo. */
    private void luzTeto(Obra o, Bruto b, int x, int z, Rng r) { int y = 50 + r.nextInt(70); if (b.id(x, y, z) != 0) return; while (y < 122 && b.id(x, y + 1, z) == 0) y++; if (y >= 122) return; int lz = g.tipo == 1 ? brasalume : Blocks.id("bloco_luminita"); for (int i = 0; i < 26; i++) { int X = x + (int) (r.gauss() * 1.7), Z = z + (int) (r.gauss() * 1.7), Y = y - r.nextInt(4); if (o.id(X, Y, Z) == 0 && (o.id(X, Y + 1, Z) == lz || Y == y || o.id(X + 1, Y, Z) == lz)) o.set(X, Y, Z, lz, 0); } }

    // ------------------------------------------------------------------ plantas de uma coluna
    void pequenos(Obra o, Chunk c, Bruto b, Rng r, List<Estrutura> es) {
        int bx = c.cx << 4, bz = c.cz << 4; Biome meio = g.biomaDe(b.bioma(8, 8)); int voltas = g.teto ? 3 : 1;
        for (String e : meio.extras) miudo(o, c, b, e, r);
        for (int i = 0; i < 26 * voltas; i++) {
            int x = bx + r.nextInt(16), z = bz + r.nextInt(16); Biome bi = g.biomaDe(b.bioma(x, z)); float p = r.nextFloat(); String k = null; if (bi.flores.length > 0 && p * 26 < bi.densFlores) k = r.pick(bi.flores); else if (bi.densPlantas > 0 && p * 26 < bi.densFlores + bi.densPlantas) k = pesado(bi.plantas, r); if (k == null) continue;
            int id = Blocks.id(k), n = k.startsWith("petalas") || k.equals("lavanda") ? 7 : bi.densPlantas > 12 ? 5 : 4; for (int j = 0; j < n; j++) { int X = x + (j == 0 ? 0 : r.range(-3, 3)), Z = z + (j == 0 ? 0 : r.range(-3, 3)); if (X >> 4 != c.cx || Z >> 4 != c.cz) continue; int y = chao(b, X, Z, r); if (y < 1 || y < g.mar) continue; planta(o, X, y, Z, id, bi, k); }
        }
    }
    private void planta(Obra o, int x, int y, int z, int id, Biome bi, String k) {
        if (o.id(x, y, z) != 0) return; Block s = o.bloco(x, y - 1, z); if (!s.solido || !(s == bi.topo || s == Blocks.GRAMA || s == Blocks.PODZOL || k.equals("arbusto_morto") && s.key.startsWith("areia") || k.equals("taboa") && s.key.equals("lama"))) return; o.set(x, y, z, id, 0);
        if (Blocks.ALL[id].shape == com.triolevelup.sementerra.block.Shapes.CRUZ && k.equals("capim_alto") && o.id(x, y + 1, z) != 0) o.set(x, y, z, Blocks.id("capim"), 0);
    }
    private void miudo(Obra o, Chunk c, Bruto b, String e, Rng r) {
        int bx = c.cx << 4, bz = c.cz << 4, n = 0; switch (e) { case "alga": n = 22; break; case "alga_gigante": n = 14; break; case "coral": n = 34; break; case "conchas": n = r.nextInt(3) == 0 ? 1 : 0; break; case "cana": n = r.nextInt(3) == 0 ? 12 : 0; break; case "abobora": n = r.nextInt(26) == 0 ? 6 : 0; break; case "melancia": n = r.nextInt(9) == 0 ? 5 : 0; break; case "cogumelos": n = r.nextInt(3); break; case "cacto": n = r.nextInt(3); break; case "mandacaru": n = 1 + r.nextInt(3); break; case "bambu": n = 34; break; case "vitoria": n = 14; break; case "cipo": n = 0; break; case "fogo_almas": n = r.nextInt(3); break; default: return; }
        int px = bx + r.nextInt(16), pz = bz + r.nextInt(16); String cor = r.pick(new String[]{"tubo", "cerebro", "bolha", "fogo", "chifre", "rosa"});
        for (int i = 0; i < n; i++) {
            boolean junto = e.equals("cana") || e.equals("abobora") || e.equals("melancia"); int x = junto ? px + (int) (r.gauss() * 3) : bx + r.nextInt(16), z = junto ? pz + (int) (r.gauss() * 3) : bz + r.nextInt(16); if (x >> 4 != c.cx || z >> 4 != c.cz) continue; int y = chao(b, x, z, r); if (y < 1) continue; Block s = o.bloco(x, y - 1, z); boolean ag = o.bloco(x, y, z) == Blocks.AGUA; int prof = g.mar - y;
            switch (e) {
                case "alga": if (ag && prof > 1) o.set(x, y, z, Blocks.id("alga"), 0); break;
                case "alga_gigante": if (ag && prof > 6) { int h = 3 + r.nextInt(Math.max(1, prof - 4)); for (int k = 0; k < h && o.bloco(x, y + k, z) == Blocks.AGUA; k++) o.set(x, y + k, z, Blocks.id("alga_gigante"), 0); } break;
                case "coral": if (ag && prof > 1) { String q = r.nextInt(3) > 0 ? cor : r.pick(new String[]{"tubo", "cerebro", "bolha", "fogo", "chifre", "rosa"}); int h = r.nextInt(3) == 0 ? 1 + r.nextInt(Math.min(5, prof)) : 0; int id = Blocks.id("coral_" + q); for (int k = 0; k < h; k++) { o.set(x, y + k, z, id, 0); if (k > 0 || h == 1) { int d = 2 + r.nextInt(4); int X = x + Dir.X[d], Z = z + Dir.Z[d]; if (X >> 4 == c.cx && Z >> 4 == c.cz && o.bloco(X, y + k, Z) == Blocks.AGUA) o.set(X, y + k, Z, id, 0); } } if (h < prof - 1 && o.bloco(x, y + h, z) == Blocks.AGUA) o.set(x, y + h, z, Blocks.id("coral_planta_" + q), 0); } break;
                case "cana": if (y >= g.mar && y <= g.mar + 1 && o.id(x, y, z) == 0 && (s == Blocks.GRAMA || s == Blocks.AREIA || s == Blocks.TERRA || s == Blocks.LAMA) && aguaPerto(b, x, y - 1, z)) { int h = 2 + r.nextInt(3); for (int k = 0; k < h; k++) o.set(x, y + k, z, Blocks.id("cana"), 0); } break;
                case "abobora": case "melancia": if (y >= g.mar && s == Blocks.GRAMA && Blocks.ALL[o.id(x, y, z)].substituivel) o.set(x, y, z, Blocks.id(e), e.equals("abobora") ? 2 + r.nextInt(4) : 0); break;
                case "cogumelos": if (y >= g.mar && o.id(x, y, z) == 0 && s.cheio) o.set(x, y, z, Blocks.id(r.nextBoolean() ? "cogumelo_marrom" : "cogumelo_vermelho"), 0); break;
                case "cacto": case "mandacaru": if (y >= g.mar && o.id(x, y, z) == 0 && (s.key.startsWith("areia") || s.key.equals("terra_grossa")) && vazioEmVolta(o, x, y, z)) { int h = 1 + r.nextInt(3) + (e.equals("mandacaru") ? 1 : 0); for (int k = 0; k < h; k++) o.set(x, y + k, z, Blocks.id(e), 0); } break;
                case "bambu": if (y >= g.mar && o.id(x, y, z) == 0 && (s == Blocks.GRAMA || s == Blocks.PODZOL)) { int h = 7 + r.nextInt(9); for (int k = 0; k < h; k++) o.set(x, y + k, z, Blocks.id("bambu"), 0); } break;
                case "vitoria": if (ag && o.bloco(x, g.mar - 1, z) == Blocks.AGUA && o.id(x, g.mar, z) == 0) o.set(x, g.mar, z, Blocks.id("vitoria_regia"), r.nextInt(4)); break;
                case "conchas": break;
                case "fogo_almas": if (o.id(x, y, z) == 0 && s.key.equals("areia_almas")) o.set(x, y, z, Blocks.FOGO.id, 0); break;
                default:
            }
        }
    }
    private static boolean aguaPerto(Bruto b, int x, int y, int z) { for (int d = 2; d < 6; d++) { int X = (x & 15) + Dir.X[d], Z = (z & 15) + Dir.Z[d]; if (X >= 0 && X < 16 && Z >= 0 && Z < 16 && b.id(X, y, Z) == Blocks.AGUA.id) return true; } return false; }
    private static boolean vazioEmVolta(Obra o, int x, int y, int z) { for (int d = 2; d < 6; d++) if (o.id(x + Dir.X[d], y, z + Dir.Z[d]) != 0) return false; return true; }
}
