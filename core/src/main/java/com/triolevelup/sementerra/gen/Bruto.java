package com.triolevelup.sementerra.gen;

/** Terreno cru de um chunk (sem árvores nem construções): resultado puro da seed, guardado em cache. */
final class Bruto {
    final int cx, cz; final short[][] sec = new short[16][]; final byte[] bioma = new byte[256];
    /** y do bloco sólido mais alto de cada coluna (-1 = nada). */
    final short[] alt = new short[256];
    Bruto(int cx, int cz) { this.cx = cx; this.cz = cz; }
    int id(int x, int y, int z) { if (y < 0 || y > 255) return 0; short[] s = sec[y >> 4]; return s == null ? 0 : s[(y & 15) << 8 | (z & 15) << 4 | (x & 15)]; }
    void set(int x, int y, int z, int id) { if (y < 0 || y > 255) return; short[] s = sec[y >> 4]; if (s == null) { if (id == 0) return; s = sec[y >> 4] = new short[4096]; } s[(y & 15) << 8 | (z & 15) << 4 | (x & 15)] = (short) id; }
    int alt(int x, int z) { return alt[(z & 15) << 4 | (x & 15)]; }
    int bioma(int x, int z) { return bioma[(z & 15) << 4 | (x & 15)] & 255; }
}
