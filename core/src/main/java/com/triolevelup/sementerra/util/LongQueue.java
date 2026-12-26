package com.triolevelup.sementerra.util;

/** Fila circular de long, sem alocação por elemento. */
public final class LongQueue {
    private long[] a;
    private int head, size;

    public LongQueue(int cap) { a = new long[Integer.highestOneBit(Math.max(16, cap - 1)) << 1]; }

    public void add(long v) {
        if (size == a.length) {
            long[] b = new long[a.length * 2];
            for (int i = 0; i < size; i++) b[i] = a[(head + i) & (a.length - 1)];
            a = b; head = 0;
        }
        a[(head + size++) & (a.length - 1)] = v;
    }

    public long poll() { long v = a[head]; head = (head + 1) & (a.length - 1); size--; return v; }
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public void clear() { head = size = 0; }
}
