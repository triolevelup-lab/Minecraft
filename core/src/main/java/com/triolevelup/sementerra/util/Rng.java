package com.triolevelup.sementerra.util;

/** Gerador pseudoaleatório rápido (splitmix64). A mesma seed dá sempre a mesma sequência em qualquer aparelho. */
public final class Rng {
    private long s;

    public Rng(long seed) { s = seed; }
    public Rng(long seed, long a) { s = hash(seed, a); }
    public Rng(long seed, long a, long b) { s = hash(seed, a, b); }
    public Rng(long seed, long a, long b, long c) { s = hash(hash(seed, a, b), c, 0x5EED); }

    public void seed(long seed) { s = seed; }

    public static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public static long hash(long a, long b) { return mix(mix(a + 0x9E3779B97F4A7C15L) ^ (b * 0xD6E8FEB86659FD93L)); }
    public static long hash(long a, long b, long c) { return hash(hash(a, b), c); }

    public static long hash(String t) {
        long h = 1125899906842597L;
        for (int i = 0; i < t.length(); i++) h = 31 * h + t.charAt(i);
        return mix(h);
    }

    public long nextLong() { s += 0x9E3779B97F4A7C15L; return mix(s); }
    public int nextInt() { return (int) (nextLong() >>> 32); }
    /** 0 (incluso) até n (excluso). */
    public int nextInt(int n) { return n <= 1 ? 0 : (int) ((nextLong() >>> 33) % n); }
    /** a até b, ambos inclusos. */
    public int range(int a, int b) { return b <= a ? a : a + nextInt(b - a + 1); }
    public float nextFloat() { return (nextLong() >>> 40) * 0x1.0p-24f; }
    public float range(float a, float b) { return a + (b - a) * nextFloat(); }
    public double nextDouble() { return (nextLong() >>> 11) * 0x1.0p-53; }
    public boolean nextBoolean() { return nextLong() < 0; }
    public boolean chance(float p) { return nextFloat() < p; }
    public float gauss() { return (nextFloat() + nextFloat() + nextFloat() + nextFloat() - 2f) * 0.866f; }
    public <T> T pick(T[] a) { return a[nextInt(a.length)]; }
    public int pick(int[] a) { return a[nextInt(a.length)]; }
    public <T> T pick(java.util.List<T> a) { return a.get(nextInt(a.size())); }
}
