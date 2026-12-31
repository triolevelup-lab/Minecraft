package com.triolevelup.sementerra.util;

import java.nio.charset.Charset;
import java.util.Arrays;

/** Buffer de bytes que cresce sozinho; usado na rede e nos arquivos de mundo. */
public class Buf {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    public byte[] a;
    public int pos, len;
    /** Quando chegou (System.nanoTime), marcado por quem recebe. */
    public long hora;

    public Buf() { this(64); }
    public Buf(int cap) { a = new byte[cap]; }
    public Buf(byte[] dados) { a = dados; len = dados.length; }
    public Buf(byte[] dados, int n) { a = dados; len = n; }

    private void need(int n) { if (len + n > a.length) a = Arrays.copyOf(a, Math.max(a.length * 2, len + n)); }

    public Buf b(int v) { need(1); a[len++] = (byte) v; return this; }
    public Buf bool(boolean v) { return b(v ? 1 : 0); }
    public Buf s(int v) { need(2); a[len++] = (byte) (v >> 8); a[len++] = (byte) v; return this; }
    public Buf i(int v) { need(4); a[len++] = (byte) (v >> 24); a[len++] = (byte) (v >> 16); a[len++] = (byte) (v >> 8); a[len++] = (byte) v; return this; }
    public Buf l(long v) { i((int) (v >> 32)); return i((int) v); }
    public Buf f(float v) { return i(Float.floatToIntBits(v)); }
    public Buf d(double v) { return l(Double.doubleToLongBits(v)); }

    /** Inteiro de tamanho variável (bom para números pequenos). */
    public Buf vi(int v) {
        while ((v & ~0x7F) != 0) { b((v & 0x7F) | 0x80); v >>>= 7; }
        return b(v);
    }

    public Buf str(String v) { byte[] u = (v == null ? "" : v).getBytes(UTF8); vi(u.length); return bytes(u, 0, u.length); }
    public Buf bytes(byte[] v, int off, int n) { need(n); System.arraycopy(v, off, a, len, n); len += n; return this; }
    public Buf blob(byte[] v) { vi(v.length); return bytes(v, 0, v.length); }

    public byte b() { return a[pos++]; }
    public int ub() { return a[pos++] & 255; }
    public boolean bool() { return a[pos++] != 0; }
    public short s() { int v = (a[pos] & 255) << 8 | (a[pos + 1] & 255); pos += 2; return (short) v; }
    public int us() { return s() & 0xFFFF; }
    public int i() { int v = (a[pos] & 255) << 24 | (a[pos + 1] & 255) << 16 | (a[pos + 2] & 255) << 8 | (a[pos + 3] & 255); pos += 4; return v; }
    public long l() { return ((long) i() << 32) | (i() & 0xFFFFFFFFL); }
    public float f() { return Float.intBitsToFloat(i()); }
    public double d() { return Double.longBitsToDouble(l()); }

    public int vi() {
        int v = 0, d = 0, b;
        do { b = a[pos++]; v |= (b & 0x7F) << d; d += 7; } while ((b & 0x80) != 0 && d < 35);
        return v;
    }

    public String str() { int n = vi(); String t = new String(a, pos, n, UTF8); pos += n; return t; }
    public byte[] blob() { int n = vi(); byte[] v = Arrays.copyOfRange(a, pos, pos + n); pos += n; return v; }
    public byte[] array() { return Arrays.copyOf(a, len); }
    public boolean more() { return pos < len; }
}
