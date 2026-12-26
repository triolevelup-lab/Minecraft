package com.triolevelup.sementerra.net;

import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Section;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/** Escreve e lê colunas de blocos para a rede: bytes separados em planos (comprimem muito melhor). */
public final class CodChunk {
    private CodChunk() {}

    /** Cópia independente, segura para outra thread. Os dados das entidades de bloco vão em beDados. */
    public static Chunk copia(Chunk c) {
        Chunk n = new Chunk(c.cx, c.cz); n.ceuPadrao = c.ceuPadrao;
        for (int i = 0; i < 16; i++) if (c.sec[i] != null) n.sec[i] = c.sec[i].copia();
        System.arraycopy(c.bioma, 0, n.bioma, 0, 256); System.arraycopy(c.topo, 0, n.topo, 0, 256); n.costurado = true;
        return n;
    }

    public static void escrever(Chunk c, Buf b) {
        int m = 0; for (int i = 0; i < 16; i++) if (c.sec[i] != null) m |= 1 << i;
        b.i(c.cx).i(c.cz).bool(c.ceuPadrao).s(m).bytes(c.bioma, 0, 256);
        byte[] t = new byte[4096];
        for (int s = 0; s < 16; s++) {
            Section q = c.sec[s]; if (q == null) continue;
            for (int i = 0; i < 4096; i++) t[i] = (byte) q.id[i]; b.bytes(t, 0, 4096);
            for (int i = 0; i < 4096; i++) t[i] = (byte) (q.id[i] >> 8); b.bytes(t, 0, 4096);
            b.bytes(q.meta, 0, 4096);
            for (int i = 0; i < 4096; i++) t[i] = (byte) q.luz[i]; b.bytes(t, 0, 4096);
            for (int i = 0; i < 4096; i++) t[i] = (byte) (q.luz[i] >> 8); b.bytes(t, 0, 4096);
        }
        b.vi(c.beDados.size()); for (Data d : c.beDados) d.write(b);
    }

    public static Chunk ler(Buf b) {
        Chunk c = new Chunk(b.i(), b.i()); c.ceuPadrao = b.bool(); int m = b.us(); System.arraycopy(b.a, b.pos, c.bioma, 0, 256); b.pos += 256;
        for (int s = 0; s < 16; s++) {
            if ((m & 1 << s) == 0) continue;
            Section q = new Section(); byte[] a = b.a; int p = b.pos;
            for (int i = 0; i < 4096; i++) { q.id[i] = (short) (a[p + i] & 255 | a[p + 4096 + i] << 8); q.luz[i] = (short) (a[p + 12288 + i] & 255 | a[p + 16384 + i] << 8); }
            System.arraycopy(a, p + 8192, q.meta, 0, 4096); b.pos += 20480; q.recontar(); c.sec[s] = q;
        }
        int n = b.vi(); for (int i = 0; i < n; i++) c.beDados.add(Data.read(b));
        c.recalcTopos(); c.costurado = true; return c;
    }

    // ------------------------------------------------------------------ compressão
    public static byte[] comprimir(byte[] a, int n, int nivel) {
        Deflater d = new Deflater(nivel); d.setInput(a, 0, n); d.finish(); Buf o = new Buf(n / 4 + 64); byte[] t = new byte[8192];
        while (!d.finished()) { int k = d.deflate(t); o.bytes(t, 0, k); } d.end(); return o.array();
    }
    public static byte[] expandir(byte[] a, int pos, int n) throws java.io.IOException {
        Inflater d = new Inflater(); d.setInput(a, pos, n); Buf o = new Buf(n * 4 + 256); byte[] t = new byte[16384];
        try { while (!d.finished()) { int k = d.inflate(t); if (k == 0 && (d.needsInput() || d.needsDictionary())) throw new java.io.IOException("dados incompletos"); o.bytes(t, 0, k); if (o.len > 64 << 20) throw new java.io.IOException("grande demais"); } } catch (DataFormatException e) { throw new java.io.IOException("dados corrompidos"); } finally { d.end(); }
        return o.array();
    }
}
