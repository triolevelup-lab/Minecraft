package com.triolevelup.sementerra.audio;

import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;

/** Oficina de sons: ruído, filtros, corpos que ressoam, cordas e gargantas, tudo calculado. Mono, 32 kHz. */
final class Synth {
    static final int SR = 32000; private static final double T2 = Math.PI * 2;
    float[] o; int n; final Rng r;
    Synth(double seg, long seed) { n = (int) (seg * SR); o = new float[n]; r = new Rng(seed); }

    /** Filtro de estado variável: passa-baixa, passa-banda e passa-alta ao mesmo tempo. */
    static final class F { float a, b, g, k, a1, a2, a3, lp, bp, hp; F() {} F(double hz, double q) { set(hz, q); } F set(double hz, double q) { g = (float) Math.tan(Math.PI * Math.min(Math.max(hz, 12), SR * 0.45) / SR); k = (float) (1 / q); a1 = 1 / (1 + g * (g + k)); a2 = g * a1; a3 = g * a2; return this; } void p(float v) { float v3 = v - b, v1 = a1 * a + a2 * v3, v2 = b + a2 * a + a3 * v3; a = 2 * v1 - a; b = 2 * v2 - b; lp = v2; bp = v1; hp = v - k * v1 - v2; } }
    private float ru() { return r.nextFloat() * 2 - 1; } double rd(double a, double b) { return a + r.nextFloat() * (b - a); }

    /** Envelope: sobe em atk segundos, cai com a curva dada até o fim. */
    private static double env(double t, double dur, double atk, double curva) { if (t < 0 || t >= dur) return 0; double s = t < atk ? t / atk : 1, q = t < atk ? 1 : 1 - (t - atk) / Math.max(1e-6, dur - atk); return s * Math.pow(q, curva); }
    /** Sopro de ruído numa faixa (hz com ressonância q), deslizando de h0 a h1. tipo 0 = grave, 1 = faixa, 2 = agudo. */
    Synth ruido(double t0, double dur, double atk, double curva, int tipo, double h0, double h1, double q, double vol) { F f = new F(); int a = (int) (t0 * SR), m = (int) (dur * SR); for (int i = 0; i < m; i++) { if ((i & 31) == 0) f.set(h0 * Math.pow(h1 / h0, i / (double) m), q); f.p(ru()); if (a + i >= 0 && a + i < n) o[a + i] += (float) ((tipo == 0 ? f.lp : tipo == 1 ? f.bp : f.hp) * env(i / (double) SR, dur, atk, curva) * vol); } return this; }
    /** Onda simples deslizando de f0 a f1. onda 0 = seno, 1 = triângulo, 2 = serra macia, 3 = quadrada macia. */
    Synth tom(double t0, double dur, double atk, double curva, double f0, double f1, int onda, double vol) { return tom(t0, dur, atk, curva, f0, f1, onda, vol, 0, 0); }
    Synth tom(double t0, double dur, double atk, double curva, double f0, double f1, int onda, double vol, double vibHz, double vibK) {
        int a = (int) (t0 * SR), m = (int) (dur * SR); double fa = r.nextFloat(); for (int i = 0; i < m; i++) { double t = i / (double) SR, h = f0 * Math.pow(f1 / f0, t / dur) * (1 + vibK * Math.sin(T2 * vibHz * t)); fa += h / SR; fa -= Math.floor(fa); if (a + i >= 0 && a + i < n) o[a + i] += (float) (onda(fa, onda, h) * env(t, dur, atk, curva) * vol); } return this;
    }
    private static double onda(double p, int o, double h) { switch (o) { case 1: return 1 - 4 * Math.abs(p - 0.5); case 2: { double s = 0; int k = (int) Math.min(12, SR * 0.4 / h); for (int i = 1; i <= k; i++) s += Mth.sin((float) (T2 * p * i)) / i; return s * 0.6; } case 3: { double s = 0; int k = (int) Math.min(13, SR * 0.4 / h); for (int i = 1; i <= k; i += 2) s += Mth.sin((float) (T2 * p * i)) / i; return s * 1.1; } default: return Math.sin(T2 * p); } }
    /** Batida num corpo que ressoa: pares (frequência relativa, força, duração relativa). */
    Synth corpo(double t0, double f, double dec, double vol, double... m) { int a = (int) (t0 * SR); for (int k = 0; k + 2 < m.length; k += 3) { double h = f * m[k]; if (h > SR * 0.45) continue; double d = dec * m[k + 2], w = T2 * h / SR, fa = r.nextFloat() * 0.6; int q = (int) Math.min(n - a, d * 7 * SR); double g = Math.exp(-1 / (d * SR)), e = m[k + 1] * vol, c = 2 * Math.cos(w), y1 = Math.sin(fa - w), y0 = Math.sin(fa - 2 * w); for (int i = 0; i < q; i++) { double y = c * y1 - y0; y0 = y1; y1 = y; if (a + i >= 0) o[a + i] += (float) (y * e * Math.min(1, i / 24.0)); e *= g; } } return this; }
    /** Muitos grãozinhos de ruído: folhas, cascalho, brasas. */
    Synth graos(double t0, double dur, int q, double h0, double h1, double tam, double vol) { for (int i = 0; i < q; i++) { double u = r.nextFloat(), t = t0 + dur * (0.75 * u + 0.25 * u * u); ruido(t, tam * rd(0.5, 1.6), tam * 0.12, 2, 1, rd(h0, h1), rd(h0, h1), rd(0.8, 2.6), vol * rd(0.35, 1) * (1 - 0.55 * u)); } return this; }
    /** Sino, metal e máquinas por modulação. */
    Synth fm(double t0, double dur, double atk, double curva, double f, double razao, double ind0, double ind1, double vol) { int a = (int) (t0 * SR), m = (int) (dur * SR); for (int i = 0; i < m && a + i < n; i++) { double t = i / (double) SR, e = env(t, dur, atk, curva), x = ind0 + (ind1 - ind0) * t / dur; o[a + i] += (float) (Math.sin(T2 * f * t + x * Math.sin(T2 * f * razao * t)) * e * vol); } return this; }
    /** Corda dedilhada (Karplus-Strong). */
    Synth corda(double t0, double f, double brilho, double dur, double vol) { int a = (int) (t0 * SR), p = (int) (SR / f); float[] b = new float[p + 1]; F q = new F(Math.min(12000, f * (4 + brilho * 26)), 0.7); double fr = SR / f - p; for (int i = 0; i <= p; i++) { q.p(ru()); b[i] = q.lp; } float ant = 0; double g = Math.pow(0.001, 1 / (dur * f)); for (int i = 0, k = 0; i < dur * SR * 1.1 && a + i < n; i++) { float x = b[k], y = b[(k + 1) % p], z = (float) (x * (1 - fr) + y * fr), w = (float) ((z * (0.5 + brilho * 0.42) + ant * (0.5 - brilho * 0.42)) * g); ant = z; b[k] = w; k = (k + 1) % p; o[a + i] += (float) (z * vol * Math.min(1, i / 20.0)); } return this; }

    // ------------------------------------------------------------------ garganta
    /** Voz: pulso das cordas vocais passando por três ressonâncias. f = curva de altura e v = vogais, ambos em (tempo 0..1, valor…). */
    Synth voz(double t0, double dur, double atk, double curva, double[] f, double[][] v, double ar, double aspero, double asperoHz, double vol) {
        int a = (int) (t0 * SR), m = (int) (dur * SR); F[] q = {new F(), new F(), new F()}; double fa = 0, jit = 1; float ant = 0; for (int i = 0; i < m; i++) { double u = i / (double) m, h = curva(f, u) * jit; if ((i & 63) == 0) { jit = 1 + ru() * 0.012 * (1 + aspero * 3); for (int k = 0; k < 3; k++) { double z = v.length == 1 ? v[0][k] : vogal(v, u, k); q[k].set(z, 5 + k * 3); } } fa += h / SR; fa -= Math.floor(fa); float pulso = (float) (fa < 0.62 ? Math.pow(Math.sin(Math.PI * fa / 0.62), 2) : -0.25 * Math.sin(Math.PI * (fa - 0.62) / 0.38)); float d = pulso - ant; ant = pulso; float x = d * 9 + pulso * 0.35f + ru() * (float) ar; double am = 1 - aspero * (0.5 + 0.5 * Math.sin(T2 * asperoHz * i / SR + Math.sin(i * 0.0007) * 2)); for (F z : q) z.p(x); if (a + i >= 0 && a + i < n) o[a + i] += (float) ((q[0].bp * 1 + q[1].bp * 0.62 + q[2].bp * 0.34) * env(i / (double) SR, dur, atk, curva) * am * vol); } return this;
    }
    private static double curva(double[] c, double u) { for (int i = 2; i < c.length; i += 2) if (u <= c[i]) { double k = (u - c[i - 2]) / (c[i] - c[i - 2]); k = k * k * (3 - 2 * k); return c[i - 1] + (c[i + 1] - c[i - 1]) * k; } return c[c.length - 1]; }
    private static double vogal(double[][] v, double u, int k) { double p = u * (v.length - 1); int i = Math.min(v.length - 2, (int) p); double q = p - i; return v[i][k] + (v[i + 1][k] - v[i][k]) * q; }
    static final double[] A = {760, 1250, 2550}, E = {480, 1850, 2500}, I = {300, 2250, 3000}, O = {480, 860, 2450}, U = {320, 720, 2250}, M = {250, 950, 2100};
    static double[] x(double[] v, double k) { return new double[]{v[0] * k, v[1] * k, v[2] * k}; }

    // ------------------------------------------------------------------ acabamento
    Synth filtro(int tipo, double h0, double h1, double q) { F f = new F(); for (int i = 0; i < n; i++) { if ((i & 31) == 0) f.set(h0 * Math.pow(h1 / h0, i / (double) n), q); f.p(o[i]); o[i] = tipo == 0 ? f.lp : tipo == 1 ? f.bp : f.hp; } return this; }
    Synth satura(double k) { for (int i = 0; i < n; i++) o[i] = (float) Math.tanh(o[i] * k); return this; }
    Synth eco(double t, double g, int vezes) { int d = (int) (t * SR); for (int k = 1; k <= vezes; k++) { float q = (float) Math.pow(g, k); for (int i = n - 1; i >= d; i--) if (k == 1) o[i] += o[i - d] * q; } return this; }
    /** Sala: alguns rebatimentos misturados. */
    Synth sala(double seg, double g) { int[] d = {1117, 1361, 1613, 1867}; float[] s = new float[n]; for (int z : d) { float[] b = new float[z]; float lp = 0, q = (float) Math.pow(0.001, z / (seg * SR)); for (int i = 0, k = 0; i < n; i++) { float y = b[k]; lp += (y - lp) * 0.45f; b[k] = o[i] + lp * q; k = k + 1 == z ? 0 : k + 1; s[i] += y * 0.25f; } } for (int i = 0; i < n; i++) o[i] += s[i] * (float) g; return this; }
    Synth tremula(double hz, double k) { for (int i = 0; i < n; i++) o[i] *= (float) (1 - k * (0.5 + 0.5 * Math.sin(T2 * hz * i / SR))); return this; }
    /** Vira números de 16 bits com pico na força pedida e pontas sem estalo. */
    short[] fim(double pico) { float m = 1e-6f; for (float v : o) m = Math.max(m, Math.abs(v)); float k = (float) (pico * 32000 / m); int u = n; while (u > 64 && Math.abs(o[u - 1]) * k < 12) u--; short[] s = new short[u]; int f = Math.min(400, u / 6); for (int i = 0; i < u; i++) { float q = i > u - f ? (u - i) / (float) f : i < 12 ? i / 12f : 1; s[i] = (short) (o[i] * k * q); } return s; }
    /** Faz o fim emendar no começo (para sons contínuos). */
    short[] volta(double pico, double emenda) { int e = (int) (emenda * SR), m = n - e; for (int i = 0; i < e; i++) { float q = i / (float) e; o[i] = o[i] * Mth.sqrt(q) + o[m + i] * Mth.sqrt(1 - q); } float x = 1e-6f; for (int i = 0; i < m; i++) x = Math.max(x, Math.abs(o[i])); short[] s = new short[m]; float k = (float) (pico * 32000 / x); for (int i = 0; i < m; i++) s[i] = (short) (o[i] * k); return s; }
}
