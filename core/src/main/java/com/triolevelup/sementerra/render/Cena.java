package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;

/** Desenha um quadro do mundo em 3D. */
public final class Cena {
    public final Atlas atlas; final Terreno terreno = new Terreno(); final Ceu ceu = new Ceu(); final Lote lote = new Lote();
    private final ShaderProgram spOpaco, spRecorte, spAgua; final ShaderProgram spLiso, spTextura, spRecorteLote;
    /** Câmera: posição do olho e direção. */
    public double cx, cy, cz; public float yaw, pitch, campo = 75; final Matrix4 proj = new Matrix4(), vista = new Matrix4(), vp = new Matrix4(), inv = new Matrix4(), tmp = new Matrix4(); final float[] planos = new float[24];
    /** Opções de qualidade. */
    public int dist = 8, raioNuvens = 26; public boolean nuvens = true, vento = true; public float gama = 0.15f;
    /** 0 primeira pessoa, 1 por trás, 2 de frente. */
    public int visao; public float tempo; public float relampago, tremor;
    private ClientWorld w; float nevIni, nevFim; float alfa;

    public Cena() {
        atlas = new Atlas(); spOpaco = Gfx.sombreador("terreno", Sombras.TERRENO_V, Sombras.TERRENO_F, ""); spRecorte = Gfx.sombreador("recorte", Sombras.TERRENO_V, Sombras.TERRENO_F, "#define RECORTE\n"); spAgua = Gfx.sombreador("água", Sombras.TERRENO_V, Sombras.TERRENO_F, "#define AGUA\n");
        spLiso = Gfx.sombreador("liso", Sombras.LOTE_V, Sombras.LOTE_F, "#define LISO\n"); spTextura = Gfx.sombreador("textura", Sombras.LOTE_V, Sombras.LOTE_F, ""); spRecorteLote = Gfx.sombreador("recorte solto", Sombras.LOTE_V, Sombras.LOTE_F, "#define RECORTE\n");
    }
    public void dispose() { atlas.dispose(); terreno.dispose(); ceu.dispose(); lote.dispose(); spOpaco.dispose(); spRecorte.dispose(); spAgua.dispose(); spLiso.dispose(); spTextura.dispose(); spRecorteLote.dispose(); }
    public int pendentes() { return terreno.naoFeitas; }
    public int secoes() { return terreno.secoes; }
    public void refazer() { terreno.refazerTudo(); }

    // ------------------------------------------------------------------ câmera
    private void camera(Cliente c, float alfa, float dt) {
        Eu eu = c.eu; double x = eu.px + (eu.x - eu.px) * alfa, y = eu.py + (eu.y - eu.py) * alfa, z = eu.pz + (eu.z - eu.pz) * alfa; float ol = eu.olhos(); olho += (ol - olho) * Math.min(1, dt * 14); y += olho - Mth.lerp(eu.pDegrau, eu.degrau, alfa); yaw = eu.yaw; pitch = eu.pitch; float balF = Mth.lerp(eu.pBalancoF, eu.balancoF, alfa), bal = Mth.lerp(eu.pBalanco, eu.balanco, alfa);
        cx = x; cy = y; cz = z; if (visao != 0) { float s = visao == 2 ? -1 : 1, cp = Mth.cos(pitch * Mth.RAD); double dx = -Mth.sin(yaw * Mth.RAD) * cp * s, dy = Mth.sin(pitch * Mth.RAD) * s, dz = Mth.cos(yaw * Mth.RAD) * cp * s; float md = eu.montaria != null ? 6 + eu.montaria.larg : 4; double d = md; for (int i = 0; i < 8; i++) { double a = ((i & 1) * 2 - 1) * 0.1, b = ((i >> 1 & 1) * 2 - 1) * 0.1, e = ((i >> 2 & 1) * 2 - 1) * 0.1; World.Raio r = c.w.raio(x + a, y + b, z + e, dx, dy, dz, d, false); if (r != null && c.w.bloco(r.x, r.y, r.z).solido) d = Math.min(d, r.dist - 0.1); } d = Math.max(0.2, d); cx += dx * d; cy += dy * d; cz += dz * d; if (visao == 2) { yaw += 180; pitch = -pitch; } }
        vista.idt(); float dor = eu.ferido > 0 ? (eu.ferido - alfa) / 10f : 0; if (dor > 0) vista.mul(tmp.setToRotation(0, 0, 1, Mth.sin(dor * dor * dor * Mth.PI) * 6)); if (tremor > 0.01f) { vista.mul(tmp.setToRotation(0, 0, 1, Mth.sin(tempo * 47) * tremor * 2.4f)); vista.mul(tmp.setToRotation(1, 0, 0, Mth.sin(tempo * 61 + 1) * tremor * 1.8f)); tremor *= Math.max(0, 1 - dt * 5); }
        if (visao == 0 && eu.montaria == null && !eu.voando) { vista.mul(tmp.setToTranslation(Mth.sin(balF * Mth.PI) * bal * 0.45f, -Math.abs(Mth.cos(balF * Mth.PI) * bal) * 0.8f, 0)); vista.mul(tmp.setToRotation(0, 0, 1, Mth.sin(balF * Mth.PI) * bal * 2.4f)); vista.mul(tmp.setToRotation(1, 0, 0, Math.abs(Mth.cos(balF * Mth.PI - 0.2f) * bal) * 4)); }
        if (eu.tem(Fx.ATORDOADO) || c.veu > 0.05f) { float q = Math.max(c.veu, eu.tem(Fx.ATORDOADO) ? 0.6f : 0); vista.mul(tmp.setToRotation(0.3f, 1, 0.5f, Mth.sin(tempo * 2) * 7 * q)); }
        vista.mul(tmp.setToRotation(1, 0, 0, pitch)); vista.mul(tmp.setToRotation(0, 1, 0, yaw));
    }
    private float olho = 1.62f, zoom = 1; public float zoomAlvo = 1;

    private void planos() { float[] m = vp.val; for (int i = 0; i < 6; i++) { int e = i >> 1; float s = (i & 1) == 0 ? 1 : -1; for (int k = 0; k < 4; k++) planos[i * 4 + k] = m[k * 4 + 3] + s * m[k * 4 + e]; } }

    // ------------------------------------------------------------------ quadro
    public void desenhar(Cliente c, float alfa, float dt, int larg, int alt) {
        if (c.w == null) return; if (w != c.w) { w = c.w; terreno.trocarMundo(w); } this.alfa = alfa; tempo += dt; if (tempo > 36000) tempo = 0; GL20 gl = Gdx.gl20; Eu eu = c.eu; camera(c, alfa, dt); relampago = Math.max(0, relampago - dt * 3); Gfx.desenhos = Gfx.triangulos = 0;
        float alvo = zoomAlvo * (eu.correndo && !eu.agachado ? 1.08f : 1) * (eu.planando ? 1.12f : 1) * (eu.usando > 0 && eu.naMao() != null && eu.naMao().item instanceof com.triolevelup.sementerra.item.Tools.Arco ? 1 - Math.min(1, eu.usando / 20f) * 0.15f : 1); zoom += (alvo - zoom) * Math.min(1, dt * 9); float f = Mth.clamp(campo * zoom, 8, 130), longe = Math.max(dist * 16 * 1.6f, raioNuvens * 12 + 120); proj.setToProjection(0.05f, longe, f, larg / (float) alt); vp.set(proj).mul(vista); inv.set(vp).inv(); planos();
        ceu.calcular(w, alfa, cx, cz, dt, relampago); atlas.atualizar(tempo); float ne = w.dim.neblina; nevFim = (dist * 16 - 10) / Math.max(1, ne * 0.8f + 0.2f); nevIni = nevFim * (ne > 1 ? 0.25f : 0.62f); if (w.chuva > 0) nevIni *= 1 - w.chuva * 0.35f;
        Block cab = w.bloco(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)); mergulho = null; if (cab.liquido && (w.meta(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)) != 0 || cy - Math.floor(cy) < 0.88 || w.bloco(Mth.floor(cx), Mth.floor(cy) + 1, Mth.floor(cz)).liquido) || cab.submerso) { mergulho = cab.submerso ? Blocks.AGUA : cab; submergir(eu); } if (eu.tem(Fx.CEGUEIRA) || eu.dormindo > 60) { nevIni = 0; nevFim = eu.dormindo > 60 ? 12 : 5; ceu.nevoa[0] = ceu.nevoa[1] = ceu.nevoa[2] = 0; System.arraycopy(ceu.nevoa, 0, ceu.clarao, 0, 3); System.arraycopy(ceu.nevoa, 0, ceu.zenite, 0, 3); }
        terreno.atualizar(cx, cy, cz, naEspera ? 12000000L : 3500000L); terreno.ver(cx, cy, cz, dist, planos);

        gl.glViewport(0, 0, larg, alt); gl.glClearColor(ceu.nevoa[0], ceu.nevoa[1], ceu.nevoa[2], 1); gl.glDepthMask(true); gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT); gl.glEnable(GL20.GL_DEPTH_TEST); gl.glDepthFunc(GL20.GL_LEQUAL); gl.glDisable(GL20.GL_BLEND); gl.glEnable(GL20.GL_CULL_FACE); gl.glCullFace(GL20.GL_BACK); gl.glActiveTexture(GL20.GL_TEXTURE0); atlas.tex.bind();
        preparar(spOpaco, eu); terreno.desenhar(Block.OPACO, spOpaco, cx, cy, cz); gl.glDisable(GL20.GL_CULL_FACE); preparar(spRecorte, eu); terreno.desenhar(Block.RECORTE, spRecorte, cx, cy, cz);
        mira(eu); ceu.desenhar(inv, tempo, w.chuva);
        gl.glEnable(GL20.GL_BLEND); gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); if (nuvens && mergulho == null) ceu.nuvens(vp, cx, cy, cz, tempo, raioNuvens, w.chuva);
        atlas.tex.bind(); preparar(spAgua, eu); spAgua.setUniformf("u_zenite", ceu.zenite[0], ceu.zenite[1], ceu.zenite[2]); spAgua.setUniformf("u_brilhoSol", ceu.brilhoSol); terreno.desenhar(Block.TRANSLUCIDO, spAgua, cx, cy, cz); lote.despejar();
        gl.glDisable(GL20.GL_BLEND); gl.glDisable(GL20.GL_DEPTH_TEST); gl.glBindBuffer(GL20.GL_ELEMENT_ARRAY_BUFFER, 0); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0);
    }
    public Block mergulho; public boolean naEspera;

    private void submergir(Eu eu) {
        int cor = mergulho == Blocks.AGUA ? w.bioma(Mth.floor(cx), Mth.floor(cz)).agua : mergulho == Blocks.LAVA ? 0xE8600C : Atlas.media(mergulho.tex[1]); float l = mergulho == Blocks.LAVA ? 1 : Math.max(0.12f, Math.max(ceu.luz[1] * w.ceu(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)) / 15f, w.luzBloco(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)) / 20f)); for (float[] a : new float[][]{ceu.nevoa, ceu.clarao, ceu.zenite}) { a[0] = (cor >> 16 & 255) / 255f * l * 0.62f; a[1] = (cor >> 8 & 255) / 255f * l * 0.72f; a[2] = (cor & 255) / 255f * l * 0.85f; }
        nevIni = 0; nevFim = mergulho == Blocks.AGUA ? eu.tem(Fx.RESPIRAR) || eu.criativo() ? 70 : 38 : mergulho == Blocks.LAVA ? 2.5f : 9;
    }

    /** Uniformes de luz e névoa. */
    void preparar(ShaderProgram s, Eu eu) {
        s.bind(); s.setUniformMatrix("u_vp", vp); s.setUniformi("u_tex", 0); ceu.nevoa(s, nevIni, nevFim); luzes(s, eu); s.setUniformf("u_cam", (float) (cx - Math.floor(cx / 512) * 512), (float) cy, (float) (cz - Math.floor(cz / 512) * 512)); s.setUniformf("u_tempo", tempo); s.setUniformf("u_vento", vento ? 1 + w.chuva * 0.8f : 0); s.setUniformf("u_dirigida", ceu.dirigida);
    }
    void luzes(ShaderProgram s, Eu eu) {
        float tr = 0.95f + 0.05f * Mth.sin(tempo * 7.3f) * Mth.sin(tempo * 3.1f), v = eu.tem(Fx.VISAO) ? 0.75f : 0; s.setUniformf("u_sol", ceu.luz[0], ceu.luz[1], ceu.luz[2]); s.setUniformf("u_amb", Math.max(v, ceu.amb[0] + gama * 0.05f), Math.max(v, ceu.amb[1] + gama * 0.05f), Math.max(v * 1.05f, ceu.amb[2] + gama * 0.055f)); s.setUniformf("u_tocha", 1.12f * tr, 1.06f * tr, 1.0f * tr); s.setUniformf("u_gama", gama);
    }

    // ------------------------------------------------------------------ contorno do bloco mirado
    private final BoxList cb = new BoxList();
    private void mira(final Eu eu) {
        World.Raio m = eu.mira; if (m == null || m.ent != null || eu.espectador() || visao == 2) return; Block b = w.bloco(m.x, m.y, m.z); if (b.ar()) return; cb.clear(); b.contorno(w, m.x, m.y, m.z, w.meta(m.x, m.y, m.z), cb); comecar(spLiso, 0, eu); float cor = Lote.cor(0x0A0A0A, 255), ac = Lote.cor(0, 255);
        for (int i = 0; i < cb.n && i < 12; i++) { double[] v = cb.v; int k = i * 6; float e = 0.003f; caixaLinhas((float) (m.x + v[k] - cx) - e, (float) (m.y + v[k + 1] - cy) - e, (float) (m.z + v[k + 2] - cz) - e, (float) (m.x + v[k + 3] - cx) + e, (float) (m.y + v[k + 4] - cy) + e, (float) (m.z + v[k + 5] - cz) + e, cor, ac); } lote.despejar();
    }
    /** Doze arestas finas; a espessura cresce com a distância para não sumir. */
    void caixaLinhas(float x0, float y0, float z0, float x1, float y1, float z1, float a, float b) {
        float mx = (x0 + x1) / 2, my = (y0 + y1) / 2, mz = (z0 + z1) / 2, t = 0.0022f * Mth.sqrt(mx * mx + my * my + mz * mz) + 0.002f; for (int i = 0; i < 4; i++) { float p = (i & 1) == 0 ? y0 : y1, q = (i & 2) == 0 ? z0 : z1, r = (i & 1) == 0 ? x0 : x1, s = (i & 2) == 0 ? y0 : y1; barra(x0, p, q, x1, p, q, t, a, b); barra(r, y0, q, r, y1, q, t, a, b); barra(r, s, z0, r, s, z1, t, a, b); }
    }
    private void barra(float x0, float y0, float z0, float x1, float y1, float z1, float t, float a, float b) { solido(x0 - t, y0 - t, z0 - t, x1 + t, y1 + t, z1 + t, a, b, 0); }
    /** Caixa sólida alinhada aos eixos (uv 0). */
    void solido(float x0, float y0, float z0, float x1, float y1, float z1, float a, float b, float l) {
        lote.reservar(6); Lote o = lote; o.vert(x0, y0, z0, 0, 0, a, b, l); o.vert(x1, y0, z0, 0, 0, a, b, l); o.vert(x1, y0, z1, 0, 0, a, b, l); o.vert(x0, y0, z1, 0, 0, a, b, l); o.vert(x0, y1, z1, 0, 0, a, b, l); o.vert(x1, y1, z1, 0, 0, a, b, l); o.vert(x1, y1, z0, 0, 0, a, b, l); o.vert(x0, y1, z0, 0, 0, a, b, l);
        o.vert(x1, y0, z0, 0, 0, a, b, l); o.vert(x0, y0, z0, 0, 0, a, b, l); o.vert(x0, y1, z0, 0, 0, a, b, l); o.vert(x1, y1, z0, 0, 0, a, b, l); o.vert(x0, y0, z1, 0, 0, a, b, l); o.vert(x1, y0, z1, 0, 0, a, b, l); o.vert(x1, y1, z1, 0, 0, a, b, l); o.vert(x0, y1, z1, 0, 0, a, b, l);
        o.vert(x0, y0, z0, 0, 0, a, b, l); o.vert(x0, y0, z1, 0, 0, a, b, l); o.vert(x0, y1, z1, 0, 0, a, b, l); o.vert(x0, y1, z0, 0, 0, a, b, l); o.vert(x1, y0, z1, 0, 0, a, b, l); o.vert(x1, y0, z0, 0, 0, a, b, l); o.vert(x1, y1, z0, 0, 0, a, b, l); o.vert(x1, y1, z1, 0, 0, a, b, l);
    }
    void comecar(final ShaderProgram s, int tex, final Eu eu) { lote.comecar(s, tex, vp); lote.antes = new Runnable() { @Override public void run() { ceu.nevoa(s, nevIni, nevFim); luzes(s, eu); } }; }
}
