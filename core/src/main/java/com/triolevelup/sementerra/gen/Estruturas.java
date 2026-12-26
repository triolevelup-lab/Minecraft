package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Decide onde cada construção aparece (uma grade por tipo) e guarda as já planejadas. */
public final class Estruturas {
    public static final class Tipo {
        final String key, nome; final int dim, espaco, sep, raio, plano; final long sal; final Monta monta; Vale vale;
        Tipo(String k, String n, int dim, int espaco, int sep, int raio, int plano, Monta m, Vale v) { key = k; nome = n; this.dim = dim; this.espaco = espaco; this.sep = sep; this.raio = raio; this.plano = plano; monta = m; vale = v; sal = Rng.hash(k); }
        public String nome() { return nome; } public String key() { return key; }
    }
    interface Monta { void monta(Gerador g, Estrutura e, Rng r); }
    interface Vale { boolean vale(Gerador g, int x, int z, Gerador.Col c, Rng r); }
    /** Região que a construção aplaina. */
    static final class Plano { int x, z, y, raio; /** Chão perfeitamente plano (Parque), sem cavernas nem rios por baixo. */ boolean exato; }

    private final Gerador g; final List<Tipo> tipos = new ArrayList<Tipo>();
    Estruturas(Gerador g) { this.g = g; for (Tipo t : Catalogo.TODOS) if (t.key.equals("parque") && g.seed != Parques.SEMENTE) continue; else if (t.dim == g.dim.id || t.dim == -1 && g.dim.id != 0 || t.dim == -2 && g.dim.id >= 100) tipos.add(t); }

    private static final Object NAO = new Object();
    private final LinkedHashMap<Long, Object> cache = new LinkedHashMap<Long, Object>(256, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Object> e) { return size() > 600; } };
    private final LinkedHashMap<Long, Object> cachePlano = new LinkedHashMap<Long, Object>(256, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Object> e) { return size() > 4000; } };

    /** Até que posição da lista "perto" pode olhar: cada tipo só desvia dos que vêm antes dele (evita dependência circular). */
    private final ThreadLocal<int[]> limite = new ThreadLocal<int[]>() { @Override protected int[] initialValue() { return new int[]{Integer.MAX_VALUE}; } };
    private boolean vale(Tipo t, Gerador g, int x, int z, Gerador.Col c, Rng r) { if (t.vale == null) return true; int[] l = limite.get(); int antes = l[0]; l[0] = tipos.indexOf(t); try { return t.vale.vale(g, x, z, c, r); } finally { l[0] = antes; } }

    /** Posição sorteada na célula, se o lugar servir. */
    private Plano lugar(Tipo t, int gx, int gz) {
        long k = Rng.hash(t.sal, gx, gz); synchronized (cachePlano) { Object o = cachePlano.get(k); if (o != null) return o == NAO ? null : (Plano) o; }
        Rng r = new Rng(g.seed ^ t.sal, gx, gz); int s = Math.max(1, t.espaco - t.sep), x = (gx * t.espaco + r.nextInt(s)) * 16 + 8, z = (gz * t.espaco + r.nextInt(s)) * 16 + 8; Plano p = null;
        boolean parque = t.key.equals("parque"); if (t.espaco == 1000) { x = parque ? Parques.CX : 0; z = parque ? Parques.CZ : 0; if (gx != 0 || gz != 0) { synchronized (cachePlano) { cachePlano.put(k, NAO); } return null; } }
        boolean livre = parque || g.seed != Parques.SEMENTE || g.dim.id != 0 || Mth.sq(x - Parques.CX) + Mth.sq(z - Parques.CZ) > Mth.sq(Parques.RAIO + 40 + t.raio); Gerador.Col c = new Gerador.Col(); g.crua(x, z, c); if (livre && vale(t, g, x, z, c, r)) { p = new Plano(); p.x = x; p.z = z; p.y = parque ? Parques.Y : Mth.floor(c.alt); p.raio = t.plano; p.exato = parque; }
        synchronized (cachePlano) { cachePlano.put(k, p == null ? NAO : p); } return p;
    }
    private Estrutura pega(Tipo t, int gx, int gz) {
        Plano p = lugar(t, gx, gz); if (p == null) return null; long k = Rng.hash(t.sal, gx, gz); synchronized (cache) { Object o = cache.get(k); if (o != null) return o == NAO ? null : (Estrutura) o; }
        Estrutura e = new Estrutura(t, p.x, p.y, p.z); e.raio = t.raio; t.monta.monta(g, e, new Rng(g.seed ^ t.sal, p.x, p.z)); synchronized (cache) { cache.put(k, e.pecas.isEmpty() ? NAO : e); } return e.pecas.isEmpty() ? null : e;
    }
    /** Os tipos únicos (espaço 1000) moram sempre na célula 0. */
    private static int cel(int c, int e) { return e == 1000 ? 0 : Math.floorDiv(c, e); }

    List<Estrutura> noChunk(int cx, int cz) {
        List<Estrutura> l = new ArrayList<Estrutura>(); for (Tipo t : tipos) { int R = (t.raio >> 4) + 1; for (int gz = cel(cz - R, t.espaco); gz <= cel(cz + R, t.espaco); gz++) for (int gx = cel(cx - R, t.espaco); gx <= cel(cx + R, t.espaco); gx++) { Plano p = lugar(t, gx, gz); if (p == null || Math.abs((p.x >> 4) - cx) > R || Math.abs((p.z >> 4) - cz) > R) continue; Estrutura e = pega(t, gx, gz); if (e != null) l.add(e); } } return l;
    }
    /** Regiões aplainadas que tocam o chunk. */
    List<Plano> planos(int cx, int cz) {
        int lim = Math.min(tipos.size(), limite.get()[0]); List<Plano> l = new ArrayList<Plano>(); for (int i = 0; i < lim; i++) { Tipo t = tipos.get(i); if (t.plano <= 0) continue; int R = (t.plano + 40 >> 4) + 1; for (int gz = cel(cz - R, t.espaco); gz <= cel(cz + R, t.espaco); gz++) for (int gx = cel(cx - R, t.espaco); gx <= cel(cx + R, t.espaco); gx++) { Plano p = lugar(t, gx, gz); if (p != null && Math.abs((p.x >> 4) - cx) <= R && Math.abs((p.z >> 4) - cz) <= R) l.add(raioReal(t, p)); } } return l;
    }
    private Plano raioReal(Tipo t, Plano p) { if (!t.key.equals("vila")) return p; Plano q = new Plano(); q.x = p.x; q.z = p.z; q.y = p.y; q.raio = Vilas.raio(Vilas.tamanho(g, p.x, p.z)); return q; }
    void acomodar(int x, int z, Gerador.Col c) { acomodar(planos(x >> 4, z >> 4), x, z, c); }
    void acomodar(List<Plano> l, int x, int z, Gerador.Col c) { for (Plano p : l) { float d = Mth.sqrt(Mth.sq(x - p.x) + Mth.sq(z - p.z)), k = Mth.smooth(p.raio + 34, p.raio, d); if (k <= 0) continue; float alvo = p.y + 0.5f + (p.exato ? 0 : Mth.clamp((c.alt - p.y) * 0.1f, -1.4f, 1.6f)); c.alt = Mth.lerp(c.alt, alvo, k); c.amp *= 1 - k; if (k > 0.4f) c.mesa = 0; if (p.exato && k > 0.25f) { c.bioma = com.triolevelup.sementerra.world.Biome.PLANICIE; c.tempe = 0.5f; c.rio = 0; c.firme = k > 0.6f; } } }
    /** Regiões aplainadas que tocam um retângulo de chunks. */
    List<Plano> planosNaArea(int cx0, int cz0, int cx1, int cz1) {
        List<Plano> l = new ArrayList<Plano>(); for (Tipo t : tipos) { if (t.plano <= 0) continue; int R = (t.plano + 40 >> 4) + 1; for (int gz = cel(cz0 - R, t.espaco); gz <= cel(cz1 + R, t.espaco); gz++) for (int gx = cel(cx0 - R, t.espaco); gx <= cel(cx1 + R, t.espaco); gx++) { Plano p = lugar(t, gx, gz); if (p != null && (p.x >> 4) >= cx0 - R && (p.x >> 4) <= cx1 + R && (p.z >> 4) >= cz0 - R && (p.z >> 4) <= cz1 + R) l.add(raioReal(t, p)); } } return l;
    }
    /** Lugar reservado para uma construção que ainda não foi montada. */
    static final class Alvo { Tipo tipo; int gx, gz; Plano p; }
    /** Construções (menos as dos tipos dados) com centro num retângulo de chunks. */
    List<Alvo> alvos(int cx0, int cz0, int cx1, int cz1, java.util.Set<String> menos) {
        List<Alvo> l = new ArrayList<Alvo>(); for (Tipo t : tipos) { if (menos.contains(t.key)) continue; for (int gz = cel(cz0, t.espaco); gz <= cel(cz1, t.espaco); gz++) for (int gx = cel(cx0, t.espaco); gx <= cel(cx1, t.espaco); gx++) { Plano p = lugar(t, gx, gz); if (p == null || (p.x >> 4) < cx0 || (p.x >> 4) > cx1 || (p.z >> 4) < cz0 || (p.z >> 4) > cz1) continue; Alvo a = new Alvo(); a.tipo = t; a.gx = gx; a.gz = gz; a.p = p; l.add(a); } } return l;
    }
    Estrutura montar(Alvo a) { return pega(a.tipo, a.gx, a.gz); }
    /** Árvores não nascem dentro de vilas e pátios. */
    boolean ocupado(int x, int z) { for (Plano p : planos(x >> 4, z >> 4)) if (Mth.sq(x - p.x) + Mth.sq(z - p.z) < Mth.sq(p.raio + 3)) return true; return false; }
    /** Há vila ou construção grande por perto? */
    boolean perto(int x, int z, int m) { for (Plano p : planos(x >> 4, z >> 4)) if (Mth.sq(x - p.x) + Mth.sq(z - p.z) < Mth.sq(p.raio + m)) return true; return false; }

    /** Construção mais próxima do tipo dado: {x, z, y}. */
    public int[] localizar(String key, int x, int z) {
        for (Tipo t : tipos) if (t.key.equals(key)) { int gx = cel(x >> 4, t.espaco), gz = cel(z >> 4, t.espaco); double melhor = 1e18; int[] o = null; for (int R = 0; R < 40; R++) { for (int a = -R; a <= R; a++) for (int b = -R; b <= R; b++) { if (Math.max(Math.abs(a), Math.abs(b)) != R) continue; Plano p = lugar(t, gx + a, gz + b); if (p == null) continue; double d = (double) (p.x - x) * (p.x - x) + (double) (p.z - z) * (p.z - z); if (d < melhor) { melhor = d; o = new int[]{p.x, p.z, p.y}; } } if (o != null && R > 1 && Math.sqrt(melhor) < (R - 1) * t.espaco * 16.0) return o; if (o != null && R > 3) return o; } return o; } return null;
    }
    /** Construção planejada do tipo dado mais próxima de (x,z), ou null. */
    public Estrutura achar(String key, int x, int z) { int[] q = localizar(key, x, z); if (q == null) return null; for (Estrutura e : noChunk(q[0] >> 4, q[1] >> 4)) if (e.tipo.key.equals(key) && e.x == q[0] && e.z == q[1]) return e; return null; }
    public List<String> chaves() { List<String> l = new ArrayList<String>(); for (Tipo t : tipos) l.add(t.key); return l; }
    /** Nome da construção que contém o ponto (para avisos e música), ou null. */
    public Estrutura em(int x, int y, int z) { for (Estrutura e : noChunk(x >> 4, z >> 4)) for (Estrutura.Peca p : e.pecas) if (x >= p.x0 - 1 && x <= p.x1 + 1 && z >= p.z0 - 1 && z <= p.z1 + 1 && y >= p.y0 - 2 && y <= p.y1 + 3) return e; return null; }
}
