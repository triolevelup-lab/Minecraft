package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Explosões: as pequenas lançam raios do centro; as enormes crescem em camadas ao longo de vários ticks. */
final class Explosao {
    private final WorldS w; private final Entity autor; private final double x, y, z; private final float forca; private final boolean fogo; private int raio, max;

    Explosao(WorldS w, Entity autor, double x, double y, double z, float forca, boolean fogo) { this.w = w; this.autor = autor; this.x = x; this.y = y; this.z = z; this.forca = forca; this.fogo = fogo; }

    /** Devolve true se já terminou. */
    boolean comecar() {
        w.som(Som.EXPLOSAO, x, y, z, Math.min(12, 2 + forca * 0.5f), forca > 9 ? 0.45f : 0.8f + w.rng.nextFloat() * 0.3f); w.fx(Fxs.EXPLOSAO, x, y, z, (int) Math.min(400, forca * forca * 3), forca, 0.2f, 0); ferir();
        if (!w.s.explosoesQuebram) return true; if (forca > 9) { max = (int) (forca * 1.35f); return false; }
        HashSet<Long> alvo = new HashSet<Long>();
        if (!w.bloco(Mth.floor(x), Mth.floor(y), Mth.floor(z)).liquido) for (int i = 0; i < 16; i++) for (int j = 0; j < 16; j++) for (int k = 0; k < 16; k++) {
            if (i != 0 && i != 15 && j != 0 && j != 15 && k != 0 && k != 15) continue; double dx = i / 7.5 - 1, dy = j / 7.5 - 1, dz = k / 7.5 - 1, n = Math.sqrt(dx * dx + dy * dy + dz * dz), px = x, py = y, pz = z; dx = dx / n * 0.3; dy = dy / n * 0.3; dz = dz / n * 0.3;
            for (float f = forca * (0.7f + w.rng.nextFloat() * 0.6f); f > 0; f -= 0.225f) { int X = Mth.floor(px), Y = Mth.floor(py), Z = Mth.floor(pz), id = w.id(X, Y, Z); if (id != 0) { f -= (Blocks.ALL[id].resistencia * 0.2f + 0.3f) * 0.3f; if (f > 0 && Y > 0) alvo.add(WorldS.pk(X, Y, Z)); } px += dx; py += dy; pz += dz; }
        }
        ArrayList<ItemStack> solta = new ArrayList<ItemStack>(); for (long k : alvo) destruir((int) (k >> 38), (int) (k & 255), (int) (k << 26 >> 38), 1 / Math.max(1, forca * 0.75f), solta);
        if (fogo) for (long k : alvo) { int X = (int) (k >> 38), Y = (int) (k & 255), Z = (int) (k << 26 >> 38); if (w.rng.nextInt(3) == 0 && w.id(X, Y, Z) == 0 && w.bloco(X, Y - 1, Z).opaco) { w.por(X, Y, Z, Blocks.FOGO, 0); Blocks.FOGO.colocado(w, X, Y, Z, 0, null, null); } }
        largar(solta); return true;
    }

    /** Uma casca da explosão gigante por tick. */
    boolean passo() {
        ArrayList<ItemStack> solta = new ArrayList<ItemStack>(); int a = raio, b = Math.min(max, raio + 2); raio = b; int cx = Mth.floor(x), cy = Mth.floor(y), cz = Mth.floor(z);
        for (int Y = -b; Y <= b; Y++) for (int Z = -b; Z <= b; Z++) for (int X = -b; X <= b; X++) {
            int d2 = X * X + Y * Y + Z * Z; if (d2 >= b * b || d2 < a * a || cy + Y <= 0) continue; int id = w.id(cx + X, cy + Y, cz + Z); if (id == 0) continue; Block q = Blocks.ALL[id]; float beira = Mth.sqrt(d2) / max; if (q.resistencia * (0.4f + beira) > forca * 3 * (1 - beira * beira) + w.rng.nextFloat() * 3) continue; destruir(cx + X, cy + Y, cz + Z, 0.004f, solta);
        }
        largar(solta); if (raio < max) return false;
        if (forca > 20) for (int i = 0; i < 120; i++) { int X = cx + (int) (w.rng.gauss() * max * 0.7f), Z = cz + (int) (w.rng.gauss() * max * 0.7f), Y = w.topo(X, Z); if (Y > 0 && w.id(X, Y, Z) == 0) { w.por(X, Y, Z, Blocks.FOGO, 0); Blocks.FOGO.colocado(w, X, Y, Z, 0, null, null); } } return true;
    }

    private void destruir(int X, int Y, int Z, float chance, List<ItemStack> solta) {
        int id = w.id(X, Y, Z); if (id == 0) return; Block b = Blocks.ALL[id]; if (b.dureza < 0 || b.liquido) return; int m = w.meta(X, Y, Z); BlockEntity e = w.be(X, Y, Z); if (w.rng.chance(chance) && !b.key.startsWith("tnt")) b.drops(w, X, Y, Z, m, null, w.rng, solta); if (e != null) e.derramar(); w.por(X, Y, Z, 0, 0, true); b.explodido(w, X, Y, Z, 1);
    }
    private void largar(List<ItemStack> l) {
        ArrayList<ItemStack> j = new ArrayList<ItemStack>(); for (ItemStack q : l) { boolean ok = false; for (ItemStack o : j) if (o.igual(q) && o.n + q.n <= o.max()) { o.n += q.n; ok = true; break; } if (!ok) j.add(q); }
        for (ItemStack q : j) w.soltar(q, x + w.rng.gauss() * forca * 0.3, y + 0.5, z + w.rng.gauss() * forca * 0.3);
    }

    private void ferir() {
        float r = Math.min(forca * 2, 60);
        for (Entity e : w.perto(x, y, z, r, null)) {
            double dx = e.x - x, dy = e.y + e.olhos() - y, dz = e.z - z, d = Math.sqrt(dx * dx + dy * dy + dz * dz), q = Math.sqrt(e.dist2(x, y, z)) / r; if (q > 1) continue; if (d < 0.01) d = 0.01;
            float ve = w.visivel(x, y + 0.3, z, e.x, e.y + e.alt * 0.5, e.z) || w.visivel(x, y + 0.3, z, e.x, e.y + e.olhos(), e.z) ? 1 : 0.25f; double k = (1 - q) * ve; if (e instanceof ItemEnt && k < 0.25) continue;
            if (e != autor || forca > 1) e.ferir((float) ((k * k + k) / 2 * 7 * r + 1) * (e == autor && !(autor instanceof ServerPlayer) ? 0 : 1), autor, "explosao"); double f = k; if (e instanceof Living) f *= Math.max(0.1, 1 - ((Living) e).protecao() * 0.01); e.vx += dx / d * f; e.vy += Math.max(0.1, dy / d) * f; e.vz += dz / d * f; e.noChao = false; w.velocidadeMudou(e);
        }
    }
}
