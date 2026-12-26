package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;

/**
 * Sombras projetadas pelo sol e pela lua. O mundo é visto de cima, na direção da luz, e a distância de cada ponto fica guardada numa textura.
 * São dois mapas: o do terreno, refeito só quando a luz anda, a câmera se afasta ou um bloco muda, e um pequeno, a cada quadro, com tudo o que se mexe.
 */
final class SombraSol {
    /** Até onde há sombra (blocos) e o lado de cada mapa, para cada escolha do menu. */
    private static final int[] RAIO = {0, 40, 72, 120}, LADO = {0, 1024, 2048, 4096}, LADO_M = {0, 512, 1024, 2048}; private static final float FOLGA = 8, RAIO_M = 28;
    /** Como guardar a distância: comparada pela placa, textura de profundidade simples ou quatro cores de 8 bits. */
    private static final int COMPARA = 1, SIMPLES = 2, CORES = 3; private int modo;
    private static final class Mapa { int fbo, tex, extra, tam; }

    int nivel, secoes, refeitos; float forca, ms; private float raio, fundo; private Mapa parado, movel;
    /** Direção da luz usada nos mapas e os outros dois eixos (a para o lado, b para cima). */
    final float[] dir = {0, 1, 0}, luzSol = {1, 1, 1}, luzSomb = {1, 1, 1}; private final float[] a = {1, 0, 0}, b = {0, 0, 1}, alvo = {0, 1, 0};
    private double pa, pb, ps, px, py, pz, ma, mb, ms2; private boolean valido, temMovel; private int sujo, quadros;
    final Matrix4 vpParado = new Matrix4(), vpMovel = new Matrix4(); private final Matrix4 usar = new Matrix4(); final float[] planos = new float[24]; private final ArrayList<Terreno.Sec> lista = new ArrayList<Terreno.Sec>();
    ShaderProgram solo, soloR, liso, recorte;

    // ------------------------------------------------------------------ texturas
    private static boolean pc() { return Gdx.app.getType() == Application.ApplicationType.Desktop; }
    /** Muda a qualidade. Devolve falso se a placa não aceitar (fica desligado). */
    boolean nivel(int n) {
        dispose(); if (n <= 0) return true; int[] max = new int[1]; java.nio.IntBuffer q = com.badlogic.gdx.utils.BufferUtils.newIntBuffer(16); Gdx.gl20.glGetIntegerv(GL20.GL_MAX_TEXTURE_SIZE, q); max[0] = Math.max(1024, q.get(0)); int prova = Integer.getInteger("sementerra.sombra", 0);
        for (int m = prova > 0 ? prova : pc() ? COMPARA : SIMPLES; m <= CORES; m++) { modo = m; parado = criar(Math.min(max[0], LADO[n])); movel = parado == null ? null : criar(Math.min(max[0], LADO_M[n])); if (movel != null) break; dispose(); }
        if (movel == null) return false; nivel = n; raio = RAIO[n]; fundo = raio * 1.35f + 70; valido = false;
        String d = modo == CORES ? "#define EMPACOTA\n" : ""; solo = Gfx.sombreador("sombra", Sombras.PROJ_V, Sombras.PROJ_F, d + "#define TERRENO\n"); soloR = Gfx.sombreador("sombra recorte", Sombras.PROJ_V, Sombras.PROJ_F, d + "#define TERRENO\n#define RECORTE\n"); liso = Gfx.sombreador("sombra lisa", Sombras.PROJ_V, Sombras.PROJ_F, d); recorte = Gfx.sombreador("sombra solta", Sombras.PROJ_V, Sombras.PROJ_F, d + "#define RECORTE\n"); return true;
    }
    /** O que os sombreadores que recebem sombra precisam saber. */
    String defs() { return "#define SOMBRA\n" + (modo == COMPARA ? "#define COMPARA\n" : modo == CORES ? "#define EMPACOTA\n" : "") + (nivel > 1 ? "#define SUAVE\n" : ""); }
    private static void textura(int t, int interno, int formato, int tipo, int tam) { GL20 gl = Gdx.gl20; gl.glBindTexture(GL20.GL_TEXTURE_2D, t); gl.glTexImage2D(GL20.GL_TEXTURE_2D, 0, interno, tam, tam, 0, formato, tipo, null); }
    private static void ajuste(int filtro) { GL20 gl = Gdx.gl20; gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, filtro); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, filtro); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE); }
    private static boolean pronto() { return Gdx.gl20.glCheckFramebufferStatus(GL20.GL_FRAMEBUFFER) == GL20.GL_FRAMEBUFFER_COMPLETE; }
    private Mapa criar(int tam) {
        GL20 gl = Gdx.gl20; for (int i = 0; i < 8 && gl.glGetError() != 0; i++) { /* limpa erros antigos */ } Mapa m = new Mapa(); m.tam = tam; m.tex = gl.glGenTexture(); m.fbo = gl.glGenFramebuffer(); boolean ok = false; gl.glActiveTexture(GL20.GL_TEXTURE0);
        if (modo == CORES) { textura(m.tex, GL20.GL_RGBA, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, tam); ajuste(GL20.GL_NEAREST); m.extra = gl.glGenRenderbuffer(); gl.glBindRenderbuffer(GL20.GL_RENDERBUFFER, m.extra); gl.glRenderbufferStorage(GL20.GL_RENDERBUFFER, GL20.GL_DEPTH_COMPONENT16, tam, tam); gl.glBindRenderbuffer(GL20.GL_RENDERBUFFER, 0); gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, m.fbo); gl.glFramebufferTexture2D(GL20.GL_FRAMEBUFFER, GL20.GL_COLOR_ATTACHMENT0, GL20.GL_TEXTURE_2D, m.tex, 0); gl.glFramebufferRenderbuffer(GL20.GL_FRAMEBUFFER, GL20.GL_DEPTH_ATTACHMENT, GL20.GL_RENDERBUFFER, m.extra); ok = pronto() && gl.glGetError() == 0; }
        else for (int t = 0; t < 3 && !ok; t++) {
            textura(m.tex, t == 2 ? GL20.GL_DEPTH_COMPONENT16 : GL20.GL_DEPTH_COMPONENT, GL20.GL_DEPTH_COMPONENT, t == 0 ? GL20.GL_UNSIGNED_INT : GL20.GL_UNSIGNED_SHORT, tam); ajuste(modo == COMPARA ? GL20.GL_LINEAR : GL20.GL_NEAREST); if (modo == COMPARA) { gl.glTexParameteri(GL20.GL_TEXTURE_2D, 0x884C, 0x884E); gl.glTexParameteri(GL20.GL_TEXTURE_2D, 0x884D, GL20.GL_LEQUAL); }
            gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, m.fbo); gl.glFramebufferTexture2D(GL20.GL_FRAMEBUFFER, GL20.GL_DEPTH_ATTACHMENT, GL20.GL_TEXTURE_2D, m.tex, 0); ok = pronto();
            if (!ok) { if (m.extra == 0) m.extra = gl.glGenTexture(); textura(m.extra, GL20.GL_RGBA, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, tam); ajuste(GL20.GL_NEAREST); gl.glFramebufferTexture2D(GL20.GL_FRAMEBUFFER, GL20.GL_COLOR_ATTACHMENT0, GL20.GL_TEXTURE_2D, m.extra, 0); ok = pronto(); } ok &= gl.glGetError() == 0;
        }
        gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, 0); gl.glBindTexture(GL20.GL_TEXTURE_2D, 0); if (!ok) { apagar(m); return null; } return m;
    }
    private void apagar(Mapa m) { if (m == null) return; GL20 gl = Gdx.gl20; gl.glDeleteFramebuffer(m.fbo); gl.glDeleteTexture(m.tex); if (m.extra != 0) { if (modo == CORES) gl.glDeleteRenderbuffer(m.extra); else gl.glDeleteTexture(m.extra); } }
    void dispose() { apagar(parado); apagar(movel); parado = movel = null; nivel = 0; forca = 0; valido = false; for (ShaderProgram s : new ShaderProgram[]{solo, soloR, liso, recorte}) if (s != null) s.dispose(); solo = soloR = liso = recorte = null; }

    // ------------------------------------------------------------------ a luz deste instante
    private static float mix(float x, float y, float k) { return x + (y - x) * k; }
    /** Direção, força e cores da luz direta. Falso quando não há sombra nenhuma para mostrar. */
    boolean calcular(Ceu c, ClientWorld w) {
        Dimension d = w.dim; float alt = c.solDir[1], f; boolean fixo = d.horaFixa >= 0, noite = !fixo && alt < 0; if (fixo) f = alt > 0.15f && (c.dirigida > 0 || c.brilhoSol > 0) ? 0.8f : 0; else if (noite) f = Mth.clamp((-alt - 0.05f) / 0.12f, 0, 1) * (0.25f + 0.55f * Math.abs(c.lua * 2 - 1)); else f = Mth.clamp((alt - 0.02f) / 0.09f, 0, 1);
        f *= 1 - w.chuva * 0.92f; forca = f; if (nivel == 0 || f < 0.02f) { forca = 0; for (int i = 0; i < 3; i++) luzSol[i] = luzSomb[i] = 1; return false; } float s = noite ? -1 : 1, p = noite || fixo ? 0 : c.poente; for (int i = 0; i < 3; i++) alvo[i] = c.solDir[i] * s;
        float[] l = luzSol, o = luzSomb; if (noite) { l[0] = l[1] = l[2] = 1.35f; o[0] = 0.60f; o[1] = 0.62f; o[2] = 0.70f; } else { l[0] = mix(1.10f, 1.42f, p); l[1] = mix(1.06f, 1.08f, p); l[2] = mix(0.98f, 0.80f, p); o[0] = mix(0.52f, 0.56f, p); o[1] = mix(0.59f, 0.64f, p); o[2] = mix(0.73f, 0.88f, p); } for (int i = 0; i < 3; i++) { l[i] = mix(1, l[i], f); o[i] = mix(1, o[i], f); } return true;
    }

    // ------------------------------------------------------------------ desenhar os mapas
    /** Uma malha mudou: vale a pena refazer o mapa? (um bloco mexido refaz na hora; terreno chegando espera um pouco) */
    void mudou(Terreno.Sec s, boolean conhecida) { if (nivel == 0 || !valido) return; double x = s.x * 16 + 8 - px, y = s.y * 16 + 8 - py, z = s.z * 16 + 8 - pz, u = x * a[0] + y * a[1] + z * a[2], v = x * b[0] + y * b[1] + z * b[2], r = raio + FOLGA + 14; if (Math.abs(u) < r && Math.abs(v) < r) sujo = Math.max(sujo, conhecida ? 2 : 1); }
    void esquecer() { valido = false; }
    private double ponto(float[] e, double x, double y, double z) { return x * e[0] + y * e[1] + z * e[2]; }
    /** Leva posições relativas à câmera ao mapa (recorte de -1 a 1). */
    private void matriz(Matrix4 m, double x, double y, double z, double ca, double cb, double cs, float r) { float[] o = m.val; for (int i = 0; i < 3; i++) { o[i * 4] = a[i] / r; o[i * 4 + 1] = b[i] / r; o[i * 4 + 2] = -dir[i] / fundo; o[i * 4 + 3] = 0; } o[12] = (float) ((ponto(a, x, y, z) - ca) / r); o[13] = (float) ((ponto(b, x, y, z) - cb) / r); o[14] = (float) (-(ponto(dir, x, y, z) - cs) / fundo); o[15] = 1; }
    private void alvo(Mapa m) { GL20 gl = Gdx.gl20; gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, m.fbo); gl.glViewport(0, 0, m.tam, m.tam); gl.glDepthRangef(0, 1); gl.glEnable(GL20.GL_DEPTH_TEST); gl.glDepthFunc(GL20.GL_LEQUAL); gl.glDepthMask(true); gl.glDisable(GL20.GL_BLEND); gl.glClearColor(1, 1, 1, 1); gl.glClear(modo == CORES || m.extra != 0 ? GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT : GL20.GL_DEPTH_BUFFER_BIT); if (modo != CORES) gl.glColorMask(false, false, false, false); }

    /** Refaz os mapas que precisam. No fim volta ao desenho da tela. */
    void projetar(Cena c, com.triolevelup.sementerra.client.Cliente cl, float alfa) {
        long t0 = System.nanoTime(); GL20 gl = Gdx.gl20; double x = c.cx, y = c.cy, z = c.cz; quadros++; float r = raio + FOLGA; double q = Mth.sq(x - px) + Mth.sq(y - py) + Mth.sq(z - pz); float ang = 1 - (dir[0] * alvo[0] + dir[1] * alvo[1] + dir[2] * alvo[2]);
        if (!valido || q > (FOLGA - 1) * (FOLGA - 1) || ang > 2.4e-6f || sujo > 1 || sujo == 1 && quadros >= 5) {
            System.arraycopy(alvo, 0, dir, 0, 3); float n = Mth.sqrt(dir[0] * dir[0] + dir[1] * dir[1]); if (n < 1e-4f) { a[0] = 1; a[1] = a[2] = 0; } else { a[0] = -dir[1] / n; a[1] = dir[0] / n; a[2] = 0; if (a[0] < 0) { a[0] = -a[0]; a[1] = -a[1]; } } b[0] = dir[1] * a[2] - dir[2] * a[1]; b[1] = dir[2] * a[0] - dir[0] * a[2]; b[2] = dir[0] * a[1] - dir[1] * a[0];
            double tx = 2.0 * r / parado.tam; px = x; py = y; pz = z; pa = Math.floor(ponto(a, x, y, z) / tx) * tx; pb = Math.floor(ponto(b, x, y, z) / tx) * tx; ps = ponto(dir, x, y, z); matriz(vpParado, x, y, z, pa, pb, ps, r); planos(vpParado, planos); c.terreno.tapam(x, y, z, planos, lista); secoes = lista.size();
            alvo(parado); gl.glEnable(GL20.GL_CULL_FACE); gl.glCullFace(GL20.GL_BACK); solo.bind(); solo.setUniformMatrix("u_vp", vpParado); c.terreno.desenhar(Block.OPACO, solo, x, y, z, lista); gl.glDisable(GL20.GL_CULL_FACE); gl.glActiveTexture(GL20.GL_TEXTURE0); c.atlas.tex.bind(); soloR.bind(); soloR.setUniformMatrix("u_vp", vpParado); soloR.setUniformi("u_tex", 0); c.terreno.desenhar(Block.RECORTE, soloR, x, y, z, lista); valido = true; sujo = 0; quadros = 0; refeitos++;
        }
        double tx = 2.0 * RAIO_M / movel.tam; ma = Math.floor(ponto(a, x, y, z) / tx) * tx; mb = Math.floor(ponto(b, x, y, z) / tx) * tx; ms2 = ponto(dir, x, y, z); matriz(vpMovel, x, y, z, ma, mb, ms2, RAIO_M); planos(vpMovel, planos); alvo(movel); gl.glDisable(GL20.GL_CULL_FACE); int d = Gfx.desenhos; c.projetarMoveis(cl, alfa); temMovel = Gfx.desenhos != d;
        gl.glColorMask(true, true, true, true); gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, 0); ms += ((System.nanoTime() - t0) / 1e6f - ms) * 0.1f;
    }
    /** Pirâmide de visão da luz, sem o lado de onde ela vem: o que está atrás também tapa. */
    private static void planos(Matrix4 v, float[] p) { Cena.planos(v, p); p[16] = p[17] = p[18] = 0; p[19] = 1; }

    // ------------------------------------------------------------------ quem recebe a sombra
    /** Cores da luz direta e da sombra (também usadas no horizonte distante, que só escurece o lado oposto ao sol). */
    void cores(ShaderProgram s) { s.setUniformf("u_dirLuz", dir[0], dir[1], dir[2]); s.setUniformf("u_luzSol", luzSol[0], luzSol[1], luzSol[2]); s.setUniformf("u_luzSomb", luzSomb[0], luzSomb[1], luzSomb[2]); }
    void uniformes(ShaderProgram s, double x, double y, double z) {
        GL20 gl = Gdx.gl20; float r = raio + FOLGA, tx = 2 * r / parado.tam, k = r / RAIO_M; matriz(usar, x, y, z, pa, pb, ps, r); float[] o = usar.val; for (int i = 0; i < 4; i++) for (int j = 0; j < 3; j++) o[i * 4 + j] = o[i * 4 + j] * 0.5f + (i == 3 ? 0.5f : 0); o[14] -= 0.035f / (2 * fundo); s.setUniformMatrix("u_matSomb", usar);
        s.setUniformf("u_ajuste", tx * (nivel > 1 ? 2.3f : 1.4f) + 0.01f, 0.4f / (2 * fundo), 0, 0); s.setUniformf("u_alc", raio * 0.82f, 1 / (raio * 0.18f), temMovel ? RAIO_M * 0.78f : -2, temMovel ? 1 / (RAIO_M * 0.2f) : 1); s.setUniformf("u_mapB", (float) (0.5 - 0.5 * k + (pa - ma) / (2 * RAIO_M)), (float) (0.5 - 0.5 * k + (pb - mb) / (2 * RAIO_M)), k, (float) ((ms2 - ps) / (2 * fundo))); s.setUniformf("u_tamA", parado.tam, 1f / parado.tam); s.setUniformf("u_tamB", movel.tam, 1f / movel.tam);
        gl.glActiveTexture(GL20.GL_TEXTURE1); gl.glBindTexture(GL20.GL_TEXTURE_2D, parado.tex); gl.glActiveTexture(GL20.GL_TEXTURE2); gl.glBindTexture(GL20.GL_TEXTURE_2D, movel.tex); gl.glActiveTexture(GL20.GL_TEXTURE0); s.setUniformi("u_sombA", 1); s.setUniformi("u_sombB", 2);
    }
    /** O sol alcança este ponto? Usado na mão do jogador, que é desenhada fora do mundo. */
    boolean alcanca(ClientWorld w, double x, double y, double z) { for (float d = 0.4f; d < 48; d += 0.45f) { Block k = w.bloco(Mth.floor(x + alvo[0] * d), Mth.floor(y + alvo[1] * d), Mth.floor(z + alvo[2] * d)); if (k.opaco || k.camada == Block.RECORTE && k.solido && k.opacidade > 0) return false; } return true; }
    String numeros() { return nivel == 0 ? "sombras desligadas" : forca == 0 ? "sombras sem luz direta" : "sombras " + RAIO[nivel] + " blocos · " + secoes + " seções · " + refeitos + " mapas · " + String.format(java.util.Locale.ROOT, "%.2f ms", ms); }
}
