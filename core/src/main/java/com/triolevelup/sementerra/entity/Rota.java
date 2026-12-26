package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.world.World;
import java.util.HashMap;
import java.util.PriorityQueue;

/** Busca de caminho (A*) limitada, para criaturas que andam. */
public final class Rota {
    private Rota() {}
    private static final class No implements Comparable<No> { int x, y, z; float g, f; No pai; boolean fechado; @Override public int compareTo(No o) { return Float.compare(f, o.f); } }
    private static long k(int x, int y, int z) { return (x & 0xFFFFFL) << 32 | (z & 0xFFFFFL) << 12 | y & 0xFFFL; }

    /** Pode ficar em pé aqui? 0 não, 1 sim, 2 sim mas é perigoso ou lento. */
    static int pisavel(World w, int x, int y, int z, int alt, Mob m) {
        if (y < 1 || !w.carregado(x, z)) return 0;
        for (int i = 0; i < alt; i++) { Block b = w.bloco(x, y + i, z); if (b.solido && !(b instanceof com.triolevelup.sementerra.block.Build.Porta && m.esp.indole == Species.NPC)) return 0; if (b == Blocks.LAVA && !m.esp.imuneFogo) return 0; if (b.dano > 0 || b == Blocks.FOGO && !m.esp.imuneFogo) return 0; }
        Block c = w.bloco(x, y - 1, z); if (c == Blocks.LAVA && m.esp.poder == null) return 0;
        if (c.liquido || w.bloco(x, y, z).liquido) return 2;
        if (!c.solido) return 0; if (c.dano > 0) return 0;
        return c.shape == com.triolevelup.sementerra.block.Shapes.CERCA || c.shape == com.triolevelup.sementerra.block.Shapes.MURO ? 0 : 1;
    }

    /** Devolve {x,y,z,...} do passo seguinte até o destino (ou até o ponto mais perto), ou null. */
    public static int[] achar(World w, Mob m, int tx, int ty, int tz, int limite) {
        int alt = Math.max(1, (int) Math.ceil(m.alt - 0.2)), sx = m.bx(), sy = (int) Math.floor(m.y + 0.5), sz = m.bz();
        if (sx == tx && sy == ty && sz == tz) return null;
        HashMap<Long, No> t = new HashMap<Long, No>(); PriorityQueue<No> q = new PriorityQueue<No>(); No a = new No(); a.x = sx; a.y = sy; a.z = sz; a.f = h(a, tx, ty, tz); q.add(a); t.put(k(sx, sy, sz), a); No melhor = a; float mh = a.f; int n = 0;
        while (!q.isEmpty() && n++ < limite) {
            No c = q.poll(); if (c.fechado) continue; c.fechado = true; float ch = h(c, tx, ty, tz); if (ch < mh) { mh = ch; melhor = c; } if (ch < 1.1f) { melhor = c; break; }
            for (int i = 0; i < 8; i++) {
                int dx, dz; if (i < 4) { dx = Dir.X[i + 2]; dz = Dir.Z[i + 2]; } else { dx = (i & 1) == 0 ? 1 : -1; dz = (i & 2) == 0 ? 1 : -1; if (pisavel(w, c.x + dx, c.y, c.z, alt, m) == 0 || pisavel(w, c.x, c.y, c.z + dz, alt, m) == 0) continue; }
                int x = c.x + dx, z = c.z + dz, y = c.y, p = pisavel(w, x, y, z, alt, m);
                if (p == 0 && i < 4) { if ((p = pisavel(w, x, y + 1, z, alt, m)) != 0 && !w.bloco(c.x, c.y + alt, c.z).solido) y++; else { p = 0; if (!w.bloco(x, y, z).solido && !w.bloco(x, y + alt - 1, z).solido) for (int d = 1; d <= 3; d++) { if (w.bloco(x, y - d, z).solido) break; if ((p = pisavel(w, x, y - d, z, alt, m)) != 0) { y -= d; break; } } } }
                if (p == 0) continue;
                float g = c.g + (i < 4 ? 1 : 1.42f) + (p == 2 ? 3 : 0) + Math.abs(y - c.y) * 0.5f; long kk = k(x, y, z); No o = t.get(kk);
                if (o == null) { o = new No(); o.x = x; o.y = y; o.z = z; t.put(kk, o); } else if (o.fechado || o.g <= g) continue;
                No v = o.pai == null && o.g == 0 ? o : new No(); v.x = x; v.y = y; v.z = z; v.g = g; v.f = g + h(v, tx, ty, tz); v.pai = c; t.put(kk, v); q.add(v);
            }
        }
        if (melhor == a) return null; int c = 0; for (No o = melhor; o.pai != null; o = o.pai) c++; int[] r = new int[c * 3]; for (No o = melhor; o.pai != null; o = o.pai) { c--; r[c * 3] = o.x; r[c * 3 + 1] = o.y; r[c * 3 + 2] = o.z; } return r;
    }
    private static float h(No a, int x, int y, int z) { float dx = a.x - x, dy = a.y - y, dz = a.z - z; return (float) Math.sqrt(dx * dx + dy * dy + dz * dz); }
}
