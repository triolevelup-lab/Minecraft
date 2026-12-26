package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.Dimension;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/** Céu de cada dimensão: cores do dia, sol, lua com fases, estrelas, auroras, nebulosas e nuvens em blocos. */
final class Ceu {
    final float[] zenite = new float[3], nevoa = new float[3], clarao = new float[3], luz = new float[3], amb = new float[3], solDir = {0, 1, 0}, solA = {1, 0, 0}, solB = {0, 0, 1}; float estrelas, brilhoSol, dirigida, dia, lua, poente;
    private final float[] cz = new float[3], cn = new float[3]; private boolean novo = true; private Dimension dim;
    private final ShaderProgram simples, aurora, nebula, nuvem; private final int vboCeu, vboNuvem; private final ByteBuffer bc = BufferUtils.newByteBuffer(4 * 20); private final FloatBuffer fc = bc.asFloatBuffer();

    Ceu() { simples = Gfx.sombreador("céu", Sombras.CEU_V, Sombras.CEU_F, ""); aurora = Gfx.sombreador("aurora", Sombras.CEU_V, Sombras.CEU_F, "#define AURORA\n"); nebula = Gfx.sombreador("nebulosa", Sombras.CEU_V, Sombras.CEU_F, "#define NEBULA\n"); nuvem = Gfx.sombreador("nuvem", Sombras.NUVEM_V, Sombras.NUVEM_F, ""); vboCeu = Gdx.gl20.glGenBuffer(); vboNuvem = Gdx.gl20.glGenBuffer(); }
    void dispose() { simples.dispose(); aurora.dispose(); nebula.dispose(); nuvem.dispose(); Gdx.gl20.glDeleteBuffer(vboCeu); Gdx.gl20.glDeleteBuffer(vboNuvem); }

    private static void rgb(int c, float[] o) { o[0] = (c >> 16 & 255) / 255f; o[1] = (c >> 8 & 255) / 255f; o[2] = (c & 255) / 255f; }
    private static void mix(float[] a, float r, float g, float b, float k) { a[0] += (r - a[0]) * k; a[1] += (g - a[1]) * k; a[2] += (b - a[2]) * k; }
    private static void mult(float[] a, float r, float g, float b) { a[0] *= r; a[1] *= g; a[2] *= b; }
    private final float[] t = new float[3];

    /** Calcula todas as cores deste instante. */
    void calcular(ClientWorld w, float alfa, double x, double z, float dt, float relampago) {
        Dimension d = w.dim; if (d != dim) { dim = d; novo = true; } Biome b = w.bioma(Mth.floor(x), Mth.floor(z)); float k = novo ? 1 : Math.min(1, dt * 0.8f); boolean sup = d.id == 0;
        rgb(sup && b.ceu >= 0 ? b.ceu : d.corTopo, t); mix(cz, t[0], t[1], t[2], k); rgb(b.neblina >= 0 ? b.neblina : d.corBaixo, t); mix(cn, t[0], t[1], t[2], k); novo = false;
        float h = d.horaFixa >= 0 ? d.horaFixa : (w.hora % 24000) + alfa, a = (h - 6000) / 24000f * Mth.TAU, alt = Mth.cos(a), lado = -Mth.sin(a), inc = 0.32f; float n = Mth.sqrt(1 + inc * inc * alt * alt); solDir[0] = lado / n; solDir[1] = alt / n; solDir[2] = inc * Math.abs(alt) / n; float m = Mth.sqrt(solDir[0] * solDir[0] + solDir[1] * solDir[1] + solDir[2] * solDir[2]); for (int i = 0; i < 3; i++) solDir[i] /= m;
        solA[0] = 0; solA[1] = -solDir[2]; solA[2] = solDir[1]; m = Math.max(0.001f, Mth.sqrt(solA[1] * solA[1] + solA[2] * solA[2])); solA[1] /= m; solA[2] /= m; solB[0] = solDir[1] * solA[2] - solDir[2] * solA[1]; solB[1] = solDir[2] * solA[0] - solDir[0] * solA[2]; solB[2] = solDir[0] * solA[1] - solDir[1] * solA[0];
        System.arraycopy(cz, 0, zenite, 0, 3); System.arraycopy(cn, 0, nevoa, 0, 3); System.arraycopy(cn, 0, clarao, 0, 3); lua = (w.hora / 24000 % 8) / 8f; brilhoSol = 0; estrelas = 0; dirigida = 0; poente = 0;
        if (d.horaFixa < 0) {
            dia = Mth.clamp(alt * 2.4f + 0.42f, 0, 1); float por = Mth.clamp(1 - Math.abs(alt - 0.02f) * 3.4f, 0, 1); poente = por = por * por * (3 - 2 * por); rgb(d.corNoite, t); float nq = 1 - dia; mix(zenite, t[0], t[1], t[2], nq); mix(nevoa, t[0] * 1.8f + 0.02f, t[1] * 1.8f + 0.03f, t[2] * 1.8f + 0.055f, nq); System.arraycopy(nevoa, 0, clarao, 0, 3);
            mix(clarao, 1.0f, 0.52f, 0.22f, por * 0.95f); mix(nevoa, 0.86f, 0.56f, 0.52f, por * 0.42f); mix(zenite, 0.36f, 0.27f, 0.52f, por * 0.38f); estrelas = Mth.clamp(-alt * 3.2f + 0.25f, 0, 1); brilhoSol = Mth.clamp(alt * 5, 0, 1) * (0.6f + por * 0.5f); dirigida = 0.24f * Mth.clamp(alt * 4, 0, 1);
            luz[0] = 0.165f + 0.835f * dia; luz[1] = 0.205f + 0.795f * dia; luz[2] = 0.34f + 0.66f * dia; mix(luz, luz[0] * 1.08f, luz[1] * 0.80f, luz[2] * 0.66f, por * 0.8f); if (d.id >= Dimension.SEMENTE) { rgb(d.corSol, t); mult(luz, 0.5f + t[0] * 0.5f, 0.5f + t[1] * 0.5f, 0.5f + t[2] * 0.5f); }
            float ch = w.chuva; if (ch > 0) { float c = (zenite[0] + zenite[1] + zenite[2]) / 3; mix(zenite, c * 0.62f, c * 0.66f, c * 0.72f, ch * 0.85f); c = (nevoa[0] + nevoa[1] + nevoa[2]) / 3; mix(nevoa, c * 0.72f, c * 0.75f, c * 0.8f, ch * 0.85f); mix(clarao, nevoa[0], nevoa[1], nevoa[2], ch * 0.9f); float q = 1 - ch * 0.28f - w.trovao * 0.24f; mult(luz, q, q, q); mult(zenite, 1 - w.trovao * 0.45f, 1 - w.trovao * 0.45f, 1 - w.trovao * 0.42f); mult(nevoa, 1 - w.trovao * 0.4f, 1 - w.trovao * 0.4f, 1 - w.trovao * 0.38f); brilhoSol *= 1 - ch; dirigida *= 1 - ch; }
        } else { dia = d.brilhoCeu; estrelas = d.ceu == 2 ? 1 : d.ceu == 5 ? 0.75f : d.ceu == 3 ? 0.35f : d.ceu == 7 && d.brilhoCeu < 0.5f ? 0.8f : 0; float q = d.brilhoCeu; luz[0] = luz[1] = luz[2] = q; if (d.ceu == 3) { mult(luz, 0.96f, 0.92f, 1.08f); dirigida = 0.12f; } else if (d.ceu == 4) { mult(luz, 1.08f, 0.96f, 0.78f); dirigida = 0.15f; } else if (d.ceu == 5) mult(luz, 0.62f, 0.8f, 1.5f); else if (d.ceu == 2) mult(luz, 0.9f, 0.8f, 1.15f); else if (d.ceu == 6) { mult(luz, 1.04f, 0.96f, 1.02f); dirigida = 0.1f; } if (d.ceu == 7 && q > 0.5f) brilhoSol = 0.8f; }
        if (relampago > 0) { mix(zenite, 0.85f, 0.9f, 1, relampago * 0.7f); mix(nevoa, 0.8f, 0.85f, 1, relampago * 0.6f); mix(luz, 1, 1, 1, relampago * 0.9f); }
        float am = d.ambiente; amb[0] = am * (d.ceu == 1 ? 1.35f : 1); amb[1] = am * (d.ceu == 1 ? 0.85f : 1); amb[2] = am * (d.ceu == 1 ? 0.72f : d.ceu == 5 ? 1.5f : d.ceu == 6 ? 1.35f : 1.1f);
    }

    /** Uniformes comuns a tudo que recebe névoa. */
    void nevoa(ShaderProgram s, float ini, float fim) { s.setUniformf("u_nevoa", nevoa[0], nevoa[1], nevoa[2]); s.setUniformf("u_clarao", clarao[0], clarao[1], clarao[2]); s.setUniformf("u_solDir", solDir[0], solDir[1], solDir[2]); s.setUniformf("u_dist", ini, 1 / Math.max(0.01f, fim - ini)); }

    void desenhar(Matrix4 inv, float tempo, float chuva) {
        if (dim == null) return; ShaderProgram s = dim.ceu == 3 || dim.ceu == 6 || dim.ceu == 5 ? aurora : dim.ceu == 2 ? nebula : simples; GL20 gl = Gdx.gl20; fc.clear(); float[] m = inv.val; for (int i = 0; i < 4; i++) { float X = i == 0 || i == 3 ? -1 : 1, Y = i < 2 ? -1 : 1, wq = m[3] * X + m[7] * Y + m[11] + m[15]; fc.put(X).put(Y).put((m[0] * X + m[4] * Y + m[8] + m[12]) / wq).put((m[1] * X + m[5] * Y + m[9] + m[13]) / wq).put((m[2] * X + m[6] * Y + m[10] + m[14]) / wq); }
        bc.position(0); bc.limit(80); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, vboCeu); gl.glBufferData(GL20.GL_ARRAY_BUFFER, 80, bc, GL20.GL_STREAM_DRAW); s.bind(); nevoa(s, 0, 1); s.setUniformf("u_zenite", zenite[0], zenite[1], zenite[2]); s.setUniformf("u_solA", solA[0], solA[1], solA[2]); s.setUniformf("u_solB", solB[0], solB[1], solB[2]); s.setUniformf("u_tempo", tempo); s.setUniformf("u_estrelas", estrelas); s.setUniformf("u_lua", lua); s.setUniformf("u_chuva", chuva);
        rgb(dim.corSol, t); s.setUniformf("u_corSol", t[0], t[1], t[2]); rgb(dim.corLua, t); s.setUniformf("u_corLua", t[0], t[1], t[2]); boolean sol = dim.ceu == 0 || dim.ceu == 7; s.setUniformf("u_modo", sol ? 1 : 0, dim.ceu == 3 ? 0.55f : dim.ceu == 5 ? 0.35f : dim.ceu == 6 ? 0.22f : 1, dim.ceu == 2 ? 1 : 0, 0); if (dim.ceu == 2) s.setUniformf("u_extra", 0.75f, 0.32f, 0.95f); else s.setUniformf("u_extra", 0.42f, 0.5f, 0.75f);
        int p = s.getAttributeLocation("a_pos"), q = s.getAttributeLocation("a_dir"); gl.glEnableVertexAttribArray(p); gl.glEnableVertexAttribArray(q); gl.glVertexAttribPointer(p, 2, GL20.GL_FLOAT, false, 20, 0); gl.glVertexAttribPointer(q, 3, GL20.GL_FLOAT, false, 20, 8); gl.glDepthMask(false); Gfx.quads(1); gl.glDepthMask(true); gl.glDisableVertexAttribArray(p); gl.glDisableVertexAttribArray(q);
    }

    // ------------------------------------------------------------------ nuvens
    private int nx = Integer.MIN_VALUE, nz, nq, nr; private ByteBuffer bn = BufferUtils.newByteBuffer(1 << 19); private long sem;
    private static float ruido(long s, int x, int z) { return (Rng.hash(s, x, z) >>> 40) * 0x1.0p-24f; }
    private static float suave(long s, float x, float z) { int a = Mth.floor(x), b = Mth.floor(z); float u = x - a, v = z - b; u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v); return Mth.lerp(Mth.lerp(ruido(s, a, b), ruido(s, a + 1, b), u), Mth.lerp(ruido(s, a, b + 1), ruido(s, a + 1, b + 1), u), v); }
    private boolean cheia(int x, int z) { return suave(sem, x / 7f, z / 7f) * 0.55f + suave(sem + 1, x / 3f, z / 3f) * 0.33f + ruido(sem + 2, x, z) * 0.12f > 0.56f; }

    /** Nuvens em blocos. Com "lado" 1 só aparecem as que estão a menos de "corte" blocos; com -1, só as que estão além. */
    void nuvens(Matrix4 vp, double x, double y, double z, float tempo, int raio, float chuva, float corte, float lado) {
        if (dim == null || !(dim.ceu == 0 || dim.ceu == 6 || dim.ceu == 7 && dim.brilhoCeu > 0.5f)) return; double desl = tempo * 0.6, X = x + desl; int cx = Mth.floor(X / 12), cz2 = Mth.floor(z / 12); sem = 91 + dim.id; GL20 gl = Gdx.gl20; gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, vboNuvem); boolean cima = y > 196;
        if (cx != nx || cz2 != nz || raio != nr || cima != (nq < 0)) {
            nx = cx; nz = cz2; nr = raio; int cap = raio > 40 ? 1 << 21 : 1 << 19; if (bn.capacity() < cap) bn = BufferUtils.newByteBuffer(cap); bn.clear(); ShortBuffer s = bn.asShortBuffer(); int L = raio * 2 + 3; boolean[] c = new boolean[L * L]; for (int a = 0; a < L; a++) for (int b = 0; b < L; b++) c[a * L + b] = cheia(cx + b - raio - 1, cz2 + a - raio - 1); int q = 0, max = s.capacity() / 16 - 6;
            for (int a = -raio; a <= raio && q < max; a++) for (int b = -raio; b <= raio && q < max; b++) { if (a * a + b * b > raio * raio) continue; int i = (a + raio + 1) * L + b + raio + 1; if (!c[i]) continue; short x0 = (short) b, x1 = (short) (b + 1), z0 = (short) a, z1 = (short) (a + 1); quad(s, x0, 0, z0, x1, 0, z0, x1, 0, z1, x0, 0, z1, 0); quad(s, x0, 1, z1, x1, 1, z1, x1, 1, z0, x0, 1, z0, 3); q += 2; if (!c[i - 1]) { quad(s, x0, 0, z0, x0, 0, z1, x0, 1, z1, x0, 1, z0, 1); q++; } if (!c[i + 1]) { quad(s, x1, 0, z1, x1, 0, z0, x1, 1, z0, x1, 1, z1, 1); q++; } if (!c[i - L]) { quad(s, x1, 0, z0, x0, 0, z0, x0, 1, z0, x1, 1, z0, 2); q++; } if (!c[i + L]) { quad(s, x0, 0, z1, x1, 0, z1, x1, 1, z1, x0, 1, z1, 2); q++; } }
            nq = cima ? -q - 1 : q; bn.position(0); bn.limit(q * 32); gl.glBufferData(GL20.GL_ARRAY_BUFFER, q * 32, bn, GL20.GL_STATIC_DRAW);
        }
        int q = nq < 0 ? -nq - 1 : nq; if (q == 0) return; nuvem.bind(); nuvem.setUniformMatrix("u_vp", vp); nuvem.setUniformf("u_corte", corte, lado); nevoa(nuvem, raio * 12 * 0.55f, raio * 12 * 0.98f); nuvem.setUniformf("u_off", (float) (cx * 12 - X), (float) (192 - y), (float) (cz2 * 12 - z)); float[] l = luz; float r = 0.18f + l[0] * 0.95f, g = 0.19f + l[1] * 0.93f, b = 0.24f + l[2] * 0.88f, k = 1 - chuva * 0.35f; if (dim.ceu == 6) { r = 1.05f; g = 0.86f; b = 1.02f; } nuvem.setUniformf("u_cor", Math.min(1.1f, r * k), Math.min(1.1f, g * k), Math.min(1.12f, b * k), 0.82f);
        int p = nuvem.getAttributeLocation("a_pos"); gl.glEnableVertexAttribArray(p); gl.glVertexAttribPointer(p, 4, GL20.GL_SHORT, false, 8, 0); gl.glEnable(GL20.GL_CULL_FACE); for (int i = 0; i < q; i += Gfx.QMAX) { gl.glVertexAttribPointer(p, 4, GL20.GL_SHORT, false, 8, i * 32); Gfx.quads(Math.min(Gfx.QMAX, q - i)); } gl.glDisable(GL20.GL_CULL_FACE); gl.glDisableVertexAttribArray(p);
    }
    private static void quad(ShortBuffer s, int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l, int q) { s.put((short) a).put((short) b).put((short) c).put((short) q).put((short) d).put((short) e).put((short) f).put((short) q).put((short) g).put((short) h).put((short) i).put((short) q).put((short) j).put((short) k).put((short) l).put((short) q); }
}
