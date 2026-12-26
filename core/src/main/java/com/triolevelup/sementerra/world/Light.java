package com.triolevelup.sementerra.world;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.LongQueue;

/** Propagação de luz em 4 canais (céu, vermelho, verde, azul), cada um de 0 a 15, por busca em largura. */
public final class Light {
    public static final int CEU = 12, R = 8, G = 4, B = 0;
    private static final int[] CANAIS = {CEU, R, G, B};
    private final World w;
    private final LongQueue add = new LongQueue(4096), rem = new LongQueue(4096);

    public Light(World w) { this.w = w; }

    // posição empacotada: x 26 bits, z 26 bits, y 8 bits, nível 4 bits
    private static long pk(int x, int y, int z, int n) { return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | (long) (y & 255) << 4 | n; }
    private static int px(long k) { return (int) (k >> 38); }
    private static int pz(long k) { return (int) (k << 26 >> 38); }
    private static int py(long k) { return (int) (k >> 4 & 255); }

    private int get(int x, int y, int z, int ch) {
        if (y < 0) return 0;
        if (y > 255) return ch == CEU && w.dim.temCeu ? 15 : 0;
        Chunk c = w.chunk(x >> 4, z >> 4);
        if (c == null) return 0;
        Section s = c.sec[y >> 4];
        if (s == null) return ch == CEU && w.dim.temCeu ? 15 : 0;
        return s.luz[(y & 15) << 8 | (z & 15) << 4 | (x & 15)] >> ch & 15;
    }

    private boolean set(int x, int y, int z, int ch, int v) {
        if (y < 0 || y > 255) return false;
        Chunk c = w.chunk(x >> 4, z >> 4);
        if (c == null) return false;
        Section s = c.sec[y >> 4];
        if (s == null) { if (v == (ch == CEU && w.dim.temCeu ? 15 : 0)) return true; s = c.novaSecao(y >> 4); }
        int i = (y & 15) << 8 | (z & 15) << 4 | (x & 15);
        s.luz[i] = (short) (s.luz[i] & ~(15 << ch) | v << ch);
        int lx = x & 15, ly = y & 15, lz = z & 15;
        w.luzMudou(c.cx, y >> 4, c.cz);
        if (w.cliente) { // blocos de borda afetam a malha da seção vizinha
            if (lx == 0) w.luzMudou(c.cx - 1, y >> 4, c.cz); else if (lx == 15) w.luzMudou(c.cx + 1, y >> 4, c.cz);
            if (lz == 0) w.luzMudou(c.cx, y >> 4, c.cz - 1); else if (lz == 15) w.luzMudou(c.cx, y >> 4, c.cz + 1);
            if (ly == 0) w.luzMudou(c.cx, (y >> 4) - 1, c.cz); else if (ly == 15) w.luzMudou(c.cx, (y >> 4) + 1, c.cz);
        }
        return true;
    }

    private int emissao(int x, int y, int z, int ch) { if (ch == CEU) return 0; Block b = w.bloco(x, y, z); return b.emite() ? b.luz(w.meta(x, y, z)) >> ch & 15 : 0; }

    /** O bloco em (x,y,z) já foi trocado; acerta a luz em volta. */
    public void mudou(int x, int y, int z, Block novo, int meta) {
        for (int ch : CANAIS) {
            if (ch == CEU && !w.dim.temCeu) continue;
            int cur = get(x, y, z, ch), emi = ch == CEU ? 0 : novo.luz(meta) >> ch & 15;
            boolean vizinha = false;
            if (cur == 0 && emi == 0) { for (int d = 0; d < 6 && !vizinha; d++) vizinha = get(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d], ch) > 0; if (!vizinha) continue; }
            add.clear(); rem.clear();
            if (cur > 0) set(x, y, z, ch, 0);
            rem.add(pk(x, y, z, cur));
            while (!rem.isEmpty()) {
                long k = rem.poll(); int X = px(k), Y = py(k), Z = pz(k), n = (int) (k & 15);
                for (int d = 0; d < 6; d++) {
                    int nx = X + Dir.X[d], ny = Y + Dir.Y[d], nz = Z + Dir.Z[d], l = get(nx, ny, nz, ch);
                    if (l == 0) continue;
                    if (l < n || (ch == CEU && d == 0 && n == 15 && l == 15)) {
                        if (!set(nx, ny, nz, ch, 0)) continue;
                        rem.add(pk(nx, ny, nz, l));
                        int e = emissao(nx, ny, nz, ch);
                        if (e > 0) { set(nx, ny, nz, ch, e); add.add(pk(nx, ny, nz, 0)); }
                    } else if (ny >= 0 && ny < 256) add.add(pk(nx, ny, nz, 0));
                    else if (ny > 255 && novo.opacidade < 15 && X == x && Z == z) { set(X, Y, Z, ch, novo.opacidade == 0 ? 15 : 15 - novo.opacidade); add.add(pk(X, Y, Z, 0)); }
                }
            }
            if (emi > 0) { set(x, y, z, ch, emi); add.add(pk(x, y, z, 0)); }
            espalhar(ch);
        }
    }

    private void espalhar(int ch) {
        while (!add.isEmpty()) {
            long k = add.poll(); int x = px(k), y = py(k), z = pz(k), n = get(x, y, z, ch);
            if (n <= 1) continue;
            for (int d = 0; d < 6; d++) {
                int nx = x + Dir.X[d], ny = y + Dir.Y[d], nz = z + Dir.Z[d];
                if (ny < 0 || ny > 255) continue;
                Chunk c = w.chunk(nx >> 4, nz >> 4);
                if (c == null) continue;
                int o = Blocks.ALL[c.id(nx, ny, nz)].opacidade;
                if (o >= 15) continue;
                int v = ch == CEU && d == 0 && n == 15 && o == 0 ? 15 : n - Math.max(1, o);
                if (v > get(nx, ny, nz, ch) && set(nx, ny, nz, ch, v) && v > 1) add.add(pk(nx, ny, nz, 0));
            }
        }
    }

    /** Une a luz de um chunk recém-chegado com a dos vizinhos já carregados. */
    public void costurar(Chunk c) {
        for (int ch : CANAIS) {
            if (ch == CEU && !w.dim.temCeu) continue;
            add.clear();
            for (int lado = 0; lado < 4; lado++) {
                int dx = lado == 0 ? -1 : lado == 1 ? 1 : 0, dz = lado == 2 ? -1 : lado == 3 ? 1 : 0;
                Chunk v = w.chunk(c.cx + dx, c.cz + dz);
                if (v == null) continue;
                for (int s = 0; s < 16; s++) {
                    if (c.sec[s] == null && v.sec[s] == null) continue;
                    for (int q = 0; q < 256; q++) {
                        int y = s << 4 | q >> 4, t = q & 15;
                        int ax = (c.cx << 4) + (dx == 0 ? t : dx < 0 ? 0 : 15), az = (c.cz << 4) + (dz == 0 ? t : dz < 0 ? 0 : 15), bx = ax + dx, bz = az + dz;
                        int la = get(ax, y, az, ch), lb = get(bx, y, bz, ch);
                        if (la > lb + 1) add.add(pk(ax, y, az, 0)); else if (lb > la + 1) add.add(pk(bx, y, bz, 0));
                    }
                }
            }
            espalhar(ch);
        }
        c.costurado = true;
    }

    // ------------------------------------------------------------------ luz inicial de um chunk isolado (sem mundo, em qualquer thread)
    public static void inicial(Chunk c, boolean temCeu) {
        c.ceuPadrao = temCeu;
        int alto = -1;
        for (int s = 0; s < 16; s++) if (c.sec[s] != null) alto = s;
        if (alto < 0) return;
        for (int s = 0; s <= alto; s++) { if (c.sec[s] == null) c.sec[s] = new Section(); java.util.Arrays.fill(c.sec[s].luz, (short) 0); }
        int topoY = (alto << 4) + 15;
        LongQueue f = new LongQueue(8192);
        if (temCeu) {
            for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                int n = 15;
                for (int y = topoY; y >= 0 && n > 0; y--) {
                    Section s = c.sec[y >> 4]; int i = (y & 15) << 8 | z << 4 | x, o = Blocks.ALL[s.id[i]].opacidade;
                    if (o >= 15) break;
                    if (o > 0) n -= o; else if (n < 15) n--;
                    if (n <= 0) break;
                    s.luz[i] = (short) (n << 12);
                }
            }
            for (int y = 0; y <= topoY; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                int n = loc(c, x, y, z, CEU);
                if (n < 2) continue;
                if ((x > 0 && fraco(c, x - 1, y, z, n)) || (x < 15 && fraco(c, x + 1, y, z, n)) || (z > 0 && fraco(c, x, y, z - 1, n)) || (z < 15 && fraco(c, x, y, z + 1, n)) || (y > 0 && fraco(c, x, y - 1, z, n))) f.add(y << 8 | z << 4 | x);
            }
            local(c, f, CEU, topoY);
        }
        for (int ch = 8; ch >= 0; ch -= 4) {
            for (int s = 0; s <= alto; s++) {
                Section q = c.sec[s];
                if (q.cheios == 0) continue;
                for (int i = 0; i < 4096; i++) {
                    int id = q.id[i];
                    if (id == 0) continue;
                    Block b = Blocks.ALL[id];
                    if (!b.emite()) continue;
                    int e = b.luz(q.meta[i] & 255) >> ch & 15;
                    if (e > 0) { q.luz[i] = (short) (q.luz[i] & ~(15 << ch) | e << ch); f.add(s << 12 | i); }
                }
            }
            local(c, f, ch, topoY);
        }
    }

    private static int loc(Chunk c, int x, int y, int z, int ch) { return c.sec[y >> 4].luz[(y & 15) << 8 | z << 4 | x] >> ch & 15; }
    private static boolean fraco(Chunk c, int x, int y, int z, int n) { return loc(c, x, y, z, CEU) < n - 1 && Blocks.ALL[c.sec[y >> 4].id[(y & 15) << 8 | z << 4 | x]].opacidade < 15; }

    private static void local(Chunk c, LongQueue f, int ch, int topoY) {
        while (!f.isEmpty()) {
            int k = (int) f.poll(), x = k & 15, z = k >> 4 & 15, y = k >> 8, n = loc(c, x, y, z, ch);
            if (n <= 1) continue;
            for (int d = 0; d < 6; d++) {
                int nx = x + Dir.X[d], ny = y + Dir.Y[d], nz = z + Dir.Z[d];
                if (nx < 0 || nz < 0 || nx > 15 || nz > 15 || ny < 0 || ny > topoY) continue;
                Section s = c.sec[ny >> 4]; int i = (ny & 15) << 8 | nz << 4 | nx, o = Blocks.ALL[s.id[i]].opacidade;
                if (o >= 15) continue;
                int v = ch == CEU && d == 0 && n == 15 && o == 0 ? 15 : n - Math.max(1, o);
                if (v > (s.luz[i] >> ch & 15)) { s.luz[i] = (short) (s.luz[i] & ~(15 << ch) | v << ch); if (v > 1) f.add(ny << 8 | nz << 4 | nx); }
            }
        }
    }
}
