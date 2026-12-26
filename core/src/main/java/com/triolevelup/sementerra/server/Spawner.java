package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.Chunk;
import java.util.List;

/** Faz nascer as criaturas: população inicial das terras novas, monstros da noite e das cavernas, peixes e as espécies do DNA do mundo. */
final class Spawner {
    private final WorldS w; private int hostis, mansos, aquaticos;
    Spawner(WorldS w) { this.w = w; }

    // ------------------------------------------------------------------ população inicial
    /** Bichos que já moravam na coluna quando ela foi descoberta. */
    void povoar(Chunk c) {
        Rng r = new Rng(w.seed ^ 0xB1C40L, c.cx, c.cz, w.dim.id); int x = (c.cx << 4) + r.nextInt(16), z = (c.cz << 4) + r.nextInt(16); Biome b = w.bioma(x, z); boolean semente = w.dim.numero != 0 || w.dim.id >= 100;
        if (!r.chance(semente ? 0.16f : 0.11f)) { if (r.chance(0.10f)) agua(r, x, z, b); return; }
        boolean dna = semente || r.chance(b.animais.isEmpty() ? 0.5f : 0.3f); int y = chao(x, z, r); if (y < 0) return;
        if (dna) { long d = Genome.nativa(w.seed, w.dim.id, b.id, r.nextInt(semente ? 3 : 2), 0); grupo(null, d, x, y, z, 2 + r.nextInt(3), r, true); }
        else { Species s = sorteia(b.animais, r, false); if (s != null) grupo(s, 0, x, y, z, r.range(s.grupoMin, s.grupoMax), r, true); }
    }
    private void agua(Rng r, int x, int z, Biome b) {
        int y = w.topo(x, z) - 2; if (y < 4 || !w.bloco(x, y, z).liquido) return; int f = y; while (f > 4 && w.bloco(x, f - 1, z).liquido) f--; y = f + (y > f ? r.nextInt(y - f + 1) : 0);
        if (r.chance(0.25f)) { grupo(null, Genome.peixe(w.seed, w.dim.id, r.nextInt(6)), x, y, z, 2 + r.nextInt(4), r, true); return; } Species s = sorteia(b.animais, r, true); if (s != null) grupo(s, 0, x, y, z, r.range(s.grupoMin, s.grupoMax), r, true);
    }
    /** Primeiro lugar pisável de cima para baixo (ou a partir de uma altura sorteada, em dimensões com teto). */
    private int chao(int x, int z, Rng r) {
        if (!w.carregado(x, z)) return -1; boolean teto = !w.dim.temCeu; int y = teto ? 20 + r.nextInt(90) : w.topo(x, z); if (y <= 1) return -1; if (!teto) return w.bloco(x, y - 1, z).liquido ? -1 : y; for (int i = 0; i < 40 && y > 4; i++, y--) if (livre(x, y, z) && w.bloco(x, y - 1, z).solido) return y; return -1;
    }
    private boolean livre(int x, int y, int z) { Block a = w.bloco(x, y, z), b = w.bloco(x, y + 1, z); return !a.solido && !a.liquido && !b.solido && !b.liquido; }

    private Species sorteia(List<Object[]> l, Rng r, boolean agua) {
        float t = 0; for (Object[] o : l) if (((Species) o[0]).anda == Species.NADA == agua) t += ((Number) o[1]).floatValue(); if (t <= 0) return null; float v = r.nextFloat() * t; for (Object[] o : l) if (((Species) o[0]).anda == Species.NADA == agua) { v -= ((Number) o[1]).floatValue(); if (v <= 0) return (Species) o[0]; } return null;
    }

    private int grupo(Species s, long dna, int x, int y, int z, int n, Rng r, boolean fixo) {
        if (com.triolevelup.sementerra.gen.Parques.dentro(w.seed, w.dim.id, x, z)) return 0; int feitos = 0; for (int i = 0; i < n * 3 && feitos < n; i++) {
            int X = x + (feitos == 0 ? 0 : r.range(-4, 4)), Z = z + (feitos == 0 ? 0 : r.range(-4, 4)), Y = y; if (!w.carregado(X, Z)) continue; Mob m = dna != 0 ? Species.criarDna(dna) : new Mob(s); boolean nada = m.anda == Species.NADA, voa = m.anda == Species.VOA;
            if (nada) { if (!w.bloco(X, Y, Z).liquido) continue; } else { boolean ok = false; for (int d = 3; d >= -3 && !ok; d--) if (livre(X, y + d, Z) && (w.bloco(X, y + d - 1, Z).solido)) { Y = y + d; ok = true; } if (!ok) continue; if (voa) Y += r.nextInt(4); }
            double f = m.larg / 2; if (!w.livre(X + 0.5 - f, Y + 0.01, Z + 0.5 - f, X + 0.5 + f, Y + m.alt, Z + 0.5 + f)) { if (feitos == 0 && i > 4) return 0; continue; }
            m.pos(X + 0.5, Y, Z + 0.5); m.yaw = r.nextFloat() * 360; m.corpoYaw = m.yaw; if (s != null && s.tosquia) { int q = r.nextInt(100); m.cor = q < 6 ? 15 : q < 12 ? 7 : q < 18 ? 8 : q < 22 ? 12 : q < 23 ? 6 : 0; } if (s != null && m.esp.corpo.plano == com.triolevelup.sementerra.model.Corpo.GOSMA) m.tamGosma(1 << r.nextInt(3)); if (fixo && m.indole != Species.HOSTIL && feitos > 0 && r.chance(0.12f) && !nada) { m.bebe = 24000; } w.nascer(m); feitos++;
        } return feitos;
    }

    // ------------------------------------------------------------------ a cada tick
    void tick() {
        if (w.jogs.isEmpty()) return;
        if (w.tempo % 20 == 0) contar(); if (w.s.dificuldade > 0 && w.s.monstros) for (int k = 0; k < 2; k++) hostil(); if (w.tempo % 60 == 0) manso();
    }
    private void contar() {
        hostis = mansos = aquaticos = 0;
        for (Entity e : w.entidades) { if (!(e instanceof Mob)) continue; Mob m = (Mob) e; if (m.anda == Species.NADA) aquaticos++; else if (m.indole == Species.HOSTIL) hostis++; else if (m.indole != Species.NPC) mansos++;
            if (m.persistente || m.manso || m.ehChefe() || m.indole != Species.HOSTIL && m.anda != Species.NADA || !m.apelido.isEmpty()) continue; double d = 1e18; for (ServerPlayer p : w.jogs) d = Math.min(d, p.dist2(m)); if (d > 120 * 120 || d > 40 * 40 && m.idade > 800 && w.rng.nextInt(30) == 0 || w.s.dificuldade == 0 && m.indole == Species.HOSTIL) m.morta = true; }
    }

    private void hostil() {
        int lim = 34 + 16 * w.jogs.size(); if (w.dim.id == 0 && w.dia()) lim = lim * 2 / 3; if (w.dim.id == 6 || w.dim.id == 3) lim /= 2; if (hostis >= lim) return; Rng r = w.rng; ServerPlayer p = r.pick(w.jogs); if (p.espectador()) return;
        float a = r.nextFloat() * Mth.TAU, d = 22 + r.nextFloat() * 50; int x = Mth.floor(p.x + Mth.cos(a) * d), z = Mth.floor(p.z + Mth.sin(a) * d); if (!w.carregado(x, z)) return; int t = w.topo(x, z), y = w.dim.temCeu && r.nextInt(3) == 0 ? t : r.range(3, Math.max(4, Math.min(t, p.by() + 40)));
        for (int i = 0; i < 12 && y > 2 && !(livre(x, y, z) && w.bloco(x, y - 1, z).solido); i++) y--; if (y < 3) return; Block chao = w.bloco(x, y - 1, z); if (!livre(x, y, z) || !chao.solido) { mar(x, z, r); return; } if (chao == Blocks.ROCHA_MAE && !w.dim.temCeu) return; if (w.jogadorPerto(x, y, z, 22) != null || com.triolevelup.sementerra.auto.Arcana.protegido(w, x, y, z)) return;
        boolean sup = w.dim.id == 0, fora = w.veCeu(x, y, z); if (w.luzBloco(x, y, z) > (sup ? 4 : 10)) return; if (sup && w.luzTotal(x, y, z) > 6) return; Biome b = w.bioma(x, z);
        boolean dna = r.nextFloat() < (w.dim.id >= 100 ? 1f : b.monstros.isEmpty() ? 0.4f : 0.12f); if (dna) { hostis += grupo(null, Genome.nativa(w.seed, w.dim.id, b.id, r.nextInt(w.dim.id >= 100 ? 2 : 1), 1), x, y, z, 1 + r.nextInt(2), r, false); return; }
        for (int i = 0; i < 6; i++) { Species s = sorteia(b.monstros, r, false); if (s == null) return; if (s.chefe || s.caverna && fora && sup) continue; hostis += grupo(s, 0, x, y, z, r.range(s.grupoMin, s.grupoMax), r, false); return; }
    }
    private void mar(int x, int z, Rng r) { if (aquaticos > 24) return; int y = w.topo(x, z) - 1 - r.nextInt(12); if (y < 3 || !w.bloco(x, y, z).liquido) return; Biome b = w.bioma(x, z); boolean fera = r.nextInt(4) == 0; Species s = sorteia(fera ? b.monstros : b.animais, r, true); if (s != null) aquaticos += grupo(s, 0, x, y, z, r.range(s.grupoMin, s.grupoMax), r, false); }
    private void manso() {
        if (mansos > 14 * w.jogs.size()) return; Rng r = w.rng; ServerPlayer p = r.pick(w.jogs); float a = r.nextFloat() * Mth.TAU, d = 28 + r.nextFloat() * 40; int x = Mth.floor(p.x + Mth.cos(a) * d), z = Mth.floor(p.z + Mth.sin(a) * d); if (!w.carregado(x, z)) return; int y = chao(x, z, r); if (y < 0 || w.luzTotal(x, y, z) < 8 && w.dim.id == 0) return; Biome b = w.bioma(x, z);
        if (r.nextFloat() < (w.dim.id >= 100 || b.animais.isEmpty() ? 1f : 0.3f)) { if (w.dim.id != 1 || r.nextInt(3) == 0) mansos += grupo(null, Genome.nativa(w.seed, w.dim.id, b.id, r.nextInt(2), 0), x, y, z, 1 + r.nextInt(3), r, false); } else { Species s = sorteia(b.animais, r, false); if (s != null) mansos += grupo(s, 0, x, y, z, r.range(s.grupoMin, s.grupoMax), r, false); }
    }
}
