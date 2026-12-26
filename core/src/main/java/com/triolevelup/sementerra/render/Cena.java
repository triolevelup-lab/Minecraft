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
    public final Atlas atlas; final Terreno terreno = new Terreno(); final Ceu ceu = new Ceu(); final Lote lote = new Lote(); final Horizonte horizonte = new Horizonte();
    private final ShaderProgram spOpaco, spRecorte, spAgua; final ShaderProgram spLiso, spTextura, spRecorteLote, spPele;
    public final Criaturas criaturas; public final Particulas particulas = new Particulas(); private final Clima clima = new Clima(particulas); private final Mao mao; final Moveis moveis;
    /** Eixos da câmera no mundo: direita, cima e para trás. */
    public final float[] dirX = new float[3], cimaX = new float[3], trasX = new float[3]; public boolean semMao;
    /** Câmera: posição do olho e direção. */
    public double cx, cy, cz; public float yaw, pitch, campo = 75; final Matrix4 proj = new Matrix4(), vista = new Matrix4(), vp = new Matrix4(), inv = new Matrix4(), tmp = new Matrix4(); final float[] planos = new float[24]; private final Matrix4 projL = new Matrix4(), vpL = new Matrix4(); private final float[] planosL = new float[24];
    /** Opções de qualidade. */
    public int dist = 8, raioNuvens = 26, alcance; public boolean nuvens = true, vento = true, balanco = true; public float gama = 0.15f;
    /** 0 primeira pessoa, 1 por trás, 2 de frente. */
    public int visao; public float tempo, campoAgora = 75; public float relampago, tremor;
    /** Sombras do sol: 0 desligadas a 3 ultra. "projetando" enquanto o mundo é visto pela luz; "sombreando" quando a imagem usa as sombras. */
    public int sombras; private int sombrasAgora; public boolean semSombras; final SombraSol sol = new SombraSol(); boolean projetando, sombreando; private float maoSol = -1, aoSol = 1; private ShaderProgram sOpaco, sRecorte, sAgua, sRecorteLote, sPele;
    private ClientWorld w; float nevIni, nevFim; float alfa;

    public Cena() {
        atlas = new Atlas(); spOpaco = Gfx.sombreador("terreno", Sombras.TERRENO_V, Sombras.TERRENO_F, ""); spRecorte = Gfx.sombreador("recorte", Sombras.TERRENO_V, Sombras.TERRENO_F, "#define RECORTE\n"); spAgua = Gfx.sombreador("água", Sombras.TERRENO_V, Sombras.TERRENO_F, "#define AGUA\n");
        spLiso = Gfx.sombreador("liso", Sombras.LOTE_V, Sombras.LOTE_F, "#define LISO\n"); spTextura = Gfx.sombreador("textura", Sombras.LOTE_V, Sombras.LOTE_F, ""); spRecorteLote = Gfx.sombreador("recorte solto", Sombras.LOTE_V, Sombras.LOTE_F, "#define RECORTE\n"); spPele = Gfx.sombreador("pele", Sombras.LOTE_V, Sombras.LOTE_F, "#define PELE\n");
        criaturas = new Criaturas(this); mao = new Mao(this); moveis = new Moveis(this); terreno.sol = sol;
    }
    /** Cria ou solta tudo o que as sombras usam. Se a placa não aguentar, o jogo segue sem elas. */
    private void trocarSombras() {
        sombrasAgora = sombras; for (ShaderProgram s : new ShaderProgram[]{sOpaco, sRecorte, sAgua, sRecorteLote, sPele}) if (s != null) s.dispose(); sOpaco = sRecorte = sAgua = sRecorteLote = sPele = null; semSombras = false;
        try { if (!sol.nivel(sombras)) { semSombras = true; return; } if (sombras == 0) return; String d = sol.defs(); sOpaco = Gfx.sombreador("terreno ao sol", Sombras.TERRENO_V, Sombras.TERRENO_F, d); sRecorte = Gfx.sombreador("recorte ao sol", Sombras.TERRENO_V, Sombras.TERRENO_F, d + "#define RECORTE\n"); sAgua = Gfx.sombreador("água ao sol", Sombras.TERRENO_V, Sombras.TERRENO_F, d + "#define AGUA\n"); sRecorteLote = Gfx.sombreador("peças ao sol", Sombras.LOTE_V, Sombras.LOTE_F, d + "#define RECORTE\n"); sPele = Gfx.sombreador("pele ao sol", Sombras.LOTE_V, Sombras.LOTE_F, d + "#define PELE\n"); }
        catch (RuntimeException e) { System.err.println("Sombras do sol desligadas: " + e.getMessage()); sol.dispose(); semSombras = true; }
    }
    /** Situação das sombras para a tela de números. */
    public String sombra() { return semSombras ? "esta placa não faz sombras do sol" : sol.numeros(); }
    public void dispose() { atlas.dispose(); terreno.dispose(); horizonte.dispose(); ceu.dispose(); lote.dispose(); spOpaco.dispose(); spRecorte.dispose(); spAgua.dispose(); spLiso.dispose(); spTextura.dispose(); spRecorteLote.dispose(); spPele.dispose(); criaturas.dispose(); sombras = 0; trocarSombras(); }
    public int pendentes() { return terreno.naoFeitas; }
    /** Quanto do terreno em volta do jogador já dá para ver, de 0 a 1. */
    public float pronto(Cliente c, int r) { return c.w == null || w != c.w ? 0 : terreno.perto(c.eu.bx() >> 4, c.eu.bz() >> 4, r); }
    public int secoes() { return terreno.secoes; }
    /** Situação do horizonte distante para a tela de números. */
    public String longe() { return !horizonte.ativo() ? "horizonte desligado" : "horizonte " + horizonte.alcance + " blocos · " + horizonte.ladrilhos + " ladrilhos" + (horizonte.faltando > 0 ? " · faltam " + horizonte.faltando : "") + String.format(java.util.Locale.ROOT, " · %.2f ms", horizonte.ms); }
    public void refazer() { terreno.refazerTudo(); }

    // ------------------------------------------------------------------ câmera
    /** Câmera que não é a do jogador (gravações): devolve x, y, z, yaw e pitch de cada quadro. */
    public interface Guia { void em(Cliente c, float alfa, double[] o); }
    public Guia guia; private final double[] lugar = new double[5];
    private void camera(Cliente c, float alfa, float dt) {
        Eu eu = c.eu; double x = eu.px + (eu.x - eu.px) * alfa, y = eu.py + (eu.y - eu.py) * alfa, z = eu.pz + (eu.z - eu.pz) * alfa; float ol = eu.olhos(); olho += (ol - olho) * Math.min(1, dt * 14); y += olho - Mth.lerp(eu.pDegrau, eu.degrau, alfa); yaw = eu.yaw - eu.giroMont * (1 - alfa); pitch = eu.pitch; float balF = Mth.lerp(eu.pBalancoF, eu.balancoF, alfa), bal = Mth.lerp(eu.pBalanco, eu.balanco, alfa);
        cx = x; cy = y; cz = z; if (visao != 0) { float s = visao == 2 ? -1 : 1, cp = Mth.cos(pitch * Mth.RAD); double dx = -Mth.sin(yaw * Mth.RAD) * cp * s, dy = Mth.sin(pitch * Mth.RAD) * s, dz = Mth.cos(yaw * Mth.RAD) * cp * s; float md = eu.montaria == null ? 4 : eu.montaria.porPartes() ? 4.5f + eu.montaria.larg * 0.72f : 6 + eu.montaria.larg; double d = md; for (int i = 0; i < 8; i++) { double a = ((i & 1) * 2 - 1) * 0.1, b = ((i >> 1 & 1) * 2 - 1) * 0.1, e = ((i >> 2 & 1) * 2 - 1) * 0.1; World.Raio r = c.w.raio(x + a, y + b, z + e, dx, dy, dz, d, false); if (r != null && c.w.bloco(r.x, r.y, r.z).solido) d = Math.min(d, r.dist - 0.1); } d = Math.max(0.2, d); cx += dx * d; cy += dy * d; cz += dz * d; if (visao == 2) { yaw += 180; pitch = -pitch; } }
        if (guia != null) { guia.em(c, alfa, lugar); cx = lugar[0]; cy = lugar[1]; cz = lugar[2]; yaw = (float) lugar[3]; pitch = (float) lugar[4]; }
        vista.idt(); float dor = eu.ferido > 0 ? (eu.ferido - alfa) / 10f : 0; if (dor > 0) vista.mul(tmp.setToRotation(0, 0, 1, Mth.sin(dor * dor * dor * Mth.PI) * 6)); if (tremor > 0.01f) { vista.mul(tmp.setToRotation(0, 0, 1, Mth.sin(tempo * 47) * tremor * 2.4f)); vista.mul(tmp.setToRotation(1, 0, 0, Mth.sin(tempo * 61 + 1) * tremor * 1.8f)); tremor *= Math.max(0, 1 - dt * 5); }
        if (visao == 0 && guia == null && balanco && eu.montaria == null && !eu.voando) { vista.mul(tmp.setToTranslation(Mth.sin(balF * Mth.PI) * bal * 0.45f, -Math.abs(Mth.cos(balF * Mth.PI) * bal) * 0.8f, 0)); vista.mul(tmp.setToRotation(0, 0, 1, Mth.sin(balF * Mth.PI) * bal * 2.4f)); vista.mul(tmp.setToRotation(1, 0, 0, Math.abs(Mth.cos(balF * Mth.PI - 0.2f) * bal) * 4)); }
        if (eu.tem(Fx.ATORDOADO) || c.veu > 0.05f) { float q = Math.max(c.veu, eu.tem(Fx.ATORDOADO) ? 0.6f : 0); vista.mul(tmp.setToRotation(0.3f, 1, 0.5f, Mth.sin(tempo * 2) * 7 * q)); }
        vista.mul(tmp.setToRotation(1, 0, 0, pitch)); vista.mul(tmp.setToRotation(0, 1, 0, yaw));
    }
    private float olho = 1.62f, zoom = 1; public float zoomAlvo = 1;

    static void planos(Matrix4 v, float[] planos) { float[] m = v.val; for (int i = 0; i < 6; i++) { int e = i >> 1; float s = (i & 1) == 0 ? 1 : -1; for (int k = 0; k < 4; k++) planos[i * 4 + k] = m[k * 4 + 3] + s * m[k * 4 + e]; } }

    // ------------------------------------------------------------------ quadro
    public void desenhar(Cliente c, float alfa, float dt, int larg, int alt) {
        if (c.w == null) return; if (w != c.w) { w = c.w; terreno.trocarMundo(w); horizonte.trocarMundo(w, c.seed); sol.esquecer(); particulas.limpar(); particulas.w = w; } this.alfa = alfa; tempo += dt; if (tempo > 36000) tempo = 0; GL20 gl = Gdx.gl20; Eu eu = c.eu; camera(c, alfa, dt); relampago = Math.max(0, relampago - dt * 3); Gfx.desenhos = Gfx.triangulos = 0;
        float alvo = zoomAlvo * (eu.correndo && !eu.agachado ? 1.08f : 1) * (eu.planando ? 1.12f : 1) * (eu.usando > 0 && eu.naMao() != null && eu.naMao().item instanceof com.triolevelup.sementerra.item.Tools.Arco ? 1 - Math.min(1, eu.usando / 20f) * 0.15f : 1); zoom += (alvo - zoom) * Math.min(1, dt * 9); float f = campoAgora = Mth.clamp(campo * zoom, 8, 130), longe = Math.max(dist * 16 * 1.6f, raioNuvens * 12 + 120); proj.setToProjection(0.05f, longe, f, larg / (float) alt); vp.set(proj).mul(vista); inv.set(vp).inv(); planos(vp, planos); lampadas(eu);
        ceu.calcular(w, alfa, cx, cz, dt, relampago); atlas.atualizar(tempo); float ne = w.dim.neblina; nevFim = (dist * 16 - 10) / Math.max(1, ne * 0.8f + 0.2f); nevIni = nevFim * (ne > 1 ? 0.25f : 0.62f); horizonte.alcance = alcance > dist * 16 + 48 ? alcance : 0; boolean hor = horizonte.ativo(); if (hor) { nevFim = horizonte.alcance * 0.985f / Math.max(1, ne * 0.8f + 0.2f) * (1 - w.chuva * 0.45f); nevIni = nevFim * (ne > 1 ? 0.03f : 0.09f); } if (w.chuva > 0) nevIni *= 1 - w.chuva * 0.35f;
        Block cab = w.bloco(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)); mergulho = null; if (cab.liquido && (w.meta(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)) != 0 || cy - Math.floor(cy) < 0.88 || w.bloco(Mth.floor(cx), Mth.floor(cy) + 1, Mth.floor(cz)).liquido) || cab.submerso) { mergulho = cab.submerso ? Blocks.AGUA : cab; submergir(eu); } if (eu.tem(Fx.CEGUEIRA) || eu.dormindo > 60) { nevIni = 0; nevFim = eu.dormindo > 60 ? 12 : 5; ceu.nevoa[0] = ceu.nevoa[1] = ceu.nevoa[2] = 0; System.arraycopy(ceu.nevoa, 0, ceu.clarao, 0, 3); System.arraycopy(ceu.nevoa, 0, ceu.zenite, 0, 3); }
        hor &= mergulho == null && nevFim > 40; if (hor) { projL.setToProjection(6, horizonte.alcance * 1.5f + 300, f, larg / (float) alt); vpL.set(projL).mul(vista); planos(vpL, planosL); horizonte.atualizar(cx, cy, cz, dist, planosL, terreno, naEspera); } int nuv = hor ? Math.max(raioNuvens, Math.min(84, horizonte.alcance / 12)) : raioNuvens; float divisa = hor ? 0.75f : 1, corte = hor ? Math.max(48, dist * 16 - 8) : 0;
        float[] vv = vista.val; dirX[0] = vv[0]; dirX[1] = vv[4]; dirX[2] = vv[8]; cimaX[0] = vv[1]; cimaX[1] = vv[5]; cimaX[2] = vv[9]; trasX[0] = vv[2]; trasX[1] = vv[6]; trasX[2] = vv[10];
        terreno.atualizar(cx, cy, cz, naEspera ? 14000000L : (long) (Mth.clamp(dt * 0.15f, 0.0035f, 0.025f) * 1e9f)); if (naEspera) return; terreno.ver(cx, cy, cz, dist, planos);
        if (sombras != sombrasAgora) trocarSombras(); sombreando = sol.calcular(ceu, w); if (sombreando) sol.projetar(this, c, alfa); aoSol += ((sombreando && sol.alcanca(w, cx, cy, cz) ? 1 : 0) - aoSol) * Math.min(1, dt * 9); ShaderProgram pOpaco = sombreando ? sOpaco : spOpaco, pRecorte = sombreando ? sRecorte : spRecorte, pAgua = sombreando ? sAgua : spAgua;

        gl.glViewport(0, 0, larg, alt); gl.glClearColor(ceu.nevoa[0], ceu.nevoa[1], ceu.nevoa[2], 1); gl.glDepthMask(true); gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT); gl.glEnable(GL20.GL_DEPTH_TEST); gl.glDepthFunc(GL20.GL_LEQUAL); gl.glDisable(GL20.GL_BLEND); gl.glEnable(GL20.GL_CULL_FACE); gl.glCullFace(GL20.GL_BACK); gl.glActiveTexture(GL20.GL_TEXTURE0); atlas.tex.bind(); gl.glDepthRangef(0, divisa);
        preparar(pOpaco, eu); terreno.desenhar(Block.OPACO, pOpaco, cx, cy, cz); gl.glDisable(GL20.GL_CULL_FACE); preparar(pRecorte, eu); terreno.desenhar(Block.RECORTE, pRecorte, cx, cy, cz);
        criaturas.desenhar(c, alfa, dt); int antes = criaturas.fila.size(); comecar(spPele, criaturas.pele.getTextureObjectHandle(), eu); moveis.desenhar(w, dt); moveis.pacotes(w, c); lote.despejar(); comecar(spRecorteLote, atlas.tex.getTextureObjectHandle(), eu); for (int i = antes; i < criaturas.fila.size(); i++) { Criaturas.Peca3D p = criaturas.fila.get(i); Itens3D.desenhar(lote, p.m, p.t, p.luz, 0, p.claro, 255); } lote.despejar();
        mira(eu); if (hor) { gl.glDepthRangef(divisa, 1); horizonte.desenhar(this, vpL, eu); } ceu.desenhar(inv, tempo, w.chuva);
        gl.glEnable(GL20.GL_BLEND); gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); if (nuvens && mergulho == null) { if (hor) { gl.glDepthRangef(0, divisa); ceu.nuvens(vp, cx, cy, cz, tempo, nuv, w.chuva, corte, 1); gl.glDepthRangef(divisa, 1); ceu.nuvens(vpL, cx, cy, cz, tempo, nuv, w.chuva, corte, -1); } else ceu.nuvens(vp, cx, cy, cz, tempo, nuv, w.chuva, 0, 0); } gl.glDepthRangef(0, divisa);
        gl.glDepthMask(true); rachaduras(c, eu); sombras(); criaturas.vidros(); comecar(spTextura, atlas.tex.getTextureObjectHandle(), eu); criaturas.coisas.despejar(lote); gl.glDepthMask(false); lote.despejar(); gl.glDepthMask(true);
        atlas.tex.bind(); preparar(pAgua, eu); pAgua.setUniformf("u_zenite", ceu.zenite[0], ceu.zenite[1], ceu.zenite[2]); pAgua.setUniformf("u_brilhoSol", ceu.brilhoSol); terreno.desenhar(Block.TRANSLUCIDO, pAgua, cx, cy, cz); lote.despejar();
        comecar(spTextura, atlas.tex.getTextureObjectHandle(), eu); gl.glDepthMask(false); particulas.desenhar(this, lote, alfa, false); clima.desenhar(this, w, lote, tempo, raioChuva); lote.despejar(); if (particulas.longe) { final Runnable velho = lote.antes; lote.antes = () -> { if (velho != null) velho.run(); ceu.nevoa(spTextura, 9000, 9999); }; gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE); particulas.desenhar(this, lote, alfa, true); lote.despejar(); gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); lote.antes = velho; } gl.glDepthMask(true);
        if (visao == 0 && guia == null && !semMao && !eu.espectador() && eu.vida > 0 && eu.dormindo == 0) { gl.glDisable(GL20.GL_BLEND); gl.glClear(GL20.GL_DEPTH_BUFFER_BIT); if (sombreando) maoSol = aoSol; sombreando = false; mao.desenhar(eu, alfa, dt, larg / (float) alt); maoSol = -1; }
        gl.glDepthRangef(0, 1); gl.glDisable(GL20.GL_BLEND); gl.glDisable(GL20.GL_DEPTH_TEST); gl.glBindBuffer(GL20.GL_ELEMENT_ARRAY_BUFFER, 0); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0);
    }
    public Block mergulho; public boolean naEspera;
    /** Tudo o que se mexe perto da câmera, visto pela luz (o próprio jogador também). */
    void projetarMoveis(Cliente c, float alfa) {
        projetando = true; criaturas.desenhar(c, alfa, 0); int antes = criaturas.fila.size(); comecar(spPele, criaturas.pele.getTextureObjectHandle(), c.eu); moveis.desenhar(w, 0); lote.despejar(); comecar(spRecorteLote, atlas.tex.getTextureObjectHandle(), c.eu); for (int i = antes; i < criaturas.fila.size(); i++) { Criaturas.Peca3D p = criaturas.fila.get(i); Itens3D.desenhar(lote, p.m, p.t, p.luz, 0, p.claro, 255); } lote.despejar(); criaturas.coisas.esquecer(); projetando = false;
    }

    private void submergir(Eu eu) {
        int cor = mergulho == Blocks.AGUA ? w.bioma(Mth.floor(cx), Mth.floor(cz)).agua : mergulho == Blocks.LAVA ? 0xE8600C : Atlas.media(mergulho.tex[1]); float l = mergulho == Blocks.LAVA ? 1 : Math.max(0.12f, Math.max(ceu.luz[1] * w.ceu(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)) / 15f, w.luzBloco(Mth.floor(cx), Mth.floor(cy), Mth.floor(cz)) / 20f)); for (float[] a : new float[][]{ceu.nevoa, ceu.clarao, ceu.zenite}) { a[0] = (cor >> 16 & 255) / 255f * l * 0.62f; a[1] = (cor >> 8 & 255) / 255f * l * 0.72f; a[2] = (cor & 255) / 255f * l * 0.85f; }
        nevIni = 0; nevFim = mergulho == Blocks.AGUA ? eu.tem(Fx.RESPIRAR) || eu.criativo() ? 70 : 38 : mergulho == Blocks.LAVA ? 2.5f : 9;
    }

    /** Uniformes de luz e névoa. */
    void preparar(ShaderProgram s, Eu eu) {
        s.bind(); s.setUniformMatrix("u_vp", vp); s.setUniformi("u_tex", 0); ceu.nevoa(s, nevIni, nevFim); luzes(s, eu); s.setUniformf("u_cam", (float) (cx - Math.floor(cx / 512) * 512), (float) cy, (float) (cz - Math.floor(cz / 512) * 512)); s.setUniformf("u_tempo", tempo); s.setUniformf("u_vento", vento ? 1 + w.chuva * 0.8f : 0); s.setUniformf("u_dirigida", ceu.dirigida); sol.cores(s); if (sombreando) sol.uniformes(s, cx, cy, cz);
    }
    /** Luzes que andam: tochas na mão, faróis, coisas em chamas. As quatro mais fortes por perto. */
    private final float[] lamp = new float[16], lampCor = new float[12], lampP = new float[4];
    private static final float[] APAGADAS = new float[16];
    private void lampada(double x, double y, double z, float raio, float r, float g, float b) {
        float X = (float) (x - cx), Y = (float) (y - cy), Z = (float) (z - cz), p = raio * 2 - Mth.sqrt(X * X + Y * Y + Z * Z), m = p; int k = -1; for (int i = 0; i < 4; i++) if (lampP[i] < m) { m = lampP[i]; k = i; } if (k < 0) return;
        lampP[k] = p; lamp[k * 4] = X; lamp[k * 4 + 1] = Y; lamp[k * 4 + 2] = Z; lamp[k * 4 + 3] = 1 / raio; lampCor[k * 3] = r; lampCor[k * 3 + 1] = g; lampCor[k * 3 + 2] = b;
    }
    private void lampada(double x, double y, double z, com.triolevelup.sementerra.item.ItemStack s) { if (s == null || s.item.bloco == null) return; int l = s.item.bloco.luz(s.item.bloco.metaVitrine()), r = l >> 8 & 15, g = l >> 4 & 15, b = l & 15, m = Math.max(r, Math.max(g, b)); if (m > 3) lampada(x, y, z, m + 1, r / 11.5f, g / 11.5f, b / 11.5f); }
    private void lampadas(Eu eu) {
        for (int i = 0; i < 4; i++) { lampP[i] = -40; lamp[i * 4] = 0; lamp[i * 4 + 1] = -9999; lamp[i * 4 + 2] = 0; lamp[i * 4 + 3] = 1; lampCor[i * 3] = lampCor[i * 3 + 1] = lampCor[i * 3 + 2] = 0; }
        for (int i = 0; i < w.entidades.size(); i++) {
            com.triolevelup.sementerra.entity.Entity e = w.entidades.get(i); if (e.morta) continue; double x = e.px + (e.x - e.px) * alfa, y = e.py + (e.y - e.py) * alfa, z = e.pz + (e.z - e.pz) * alfa; if (Mth.sq(x - cx) + Mth.sq(y - cy) + Mth.sq(z - cz) > 2300) continue;
            if (e instanceof com.triolevelup.sementerra.entity.Player) { com.triolevelup.sementerra.entity.Player p = (com.triolevelup.sementerra.entity.Player) e; if (p.espectador()) continue; lampada(x, y + 1.1, z, p.naMao()); lampada(x, y + 1.1, z, p.segunda.get(0)); }
            else if (e instanceof com.triolevelup.sementerra.entity.ItemEnt) lampada(x, y + 0.3, z, ((com.triolevelup.sementerra.entity.ItemEnt) e).st);
            else if (e instanceof com.triolevelup.sementerra.entity.Veiculo) { com.triolevelup.sementerra.entity.Veiculo v = (com.triolevelup.sementerra.entity.Veiculo) e; if (!v.farois.isEmpty() && v.comPiloto) { float a = (v.pyaw + Mth.wrap(v.yaw - v.pyaw) * alfa) * Mth.RAD, d = -v.farois.get(0).z + 4.5f; double X = x + Mth.sin(a) * d, Z = z - Mth.cos(a) * d; lampada(X, y + 1.2, Z, 12, 1.7f, 1.6f, 1.3f); lampada(X + Mth.sin(a) * 9, y + 1.4, Z - Mth.cos(a) * 9, 13, 1.4f, 1.32f, 1.06f); } }
            else if (e instanceof com.triolevelup.sementerra.entity.Projetil) { int q = ((com.triolevelup.sementerra.entity.Projetil) e).qual; if (q == com.triolevelup.sementerra.entity.Projetil.FOGO || q == com.triolevelup.sementerra.entity.Projetil.BOLA_FOGO) lampada(x, y, z, 10, 0.9f, 0.6f, 0.25f); else if (q == com.triolevelup.sementerra.entity.Projetil.LASER) lampada(x, y, z, 7, 0.5f, 0.2f, 0.2f); }
            else if (e instanceof com.triolevelup.sementerra.entity.Carrinho && ((com.triolevelup.sementerra.entity.Carrinho) e).modelo == 2 && ((com.triolevelup.sementerra.entity.Carrinho) e).comb > 0) { float a = e.yaw * Mth.RAD; lampada(x + Mth.sin(a) * 4, y + 1, z - Mth.cos(a) * 4, 11, 1.4f, 1.2f, 0.8f); }
            if (e.fogo > 0) lampada(x, y + e.alt / 2, z, 9, 0.85f, 0.55f, 0.22f);
        }
    }
    void luzes(ShaderProgram s, Eu eu) {
        s.setUniform4fv("u_lamp", lamp, 0, 16); s.setUniform3fv("u_lampCor", lampCor, 0, 12);
        float tr = 0.95f + 0.05f * Mth.sin(tempo * 7.3f) * Mth.sin(tempo * 3.1f), v = eu.tem(Fx.VISAO) ? 0.75f : 0; float[] lz = ceu.luz, ls = sol.luzSol, lo = sol.luzSomb; if (maoSol < 0) s.setUniformf("u_sol", lz[0], lz[1], lz[2]); else s.setUniformf("u_sol", lz[0] * Mth.lerp(lo[0], ls[0], maoSol), lz[1] * Mth.lerp(lo[1], ls[1], maoSol), lz[2] * Mth.lerp(lo[2], ls[2], maoSol)); s.setUniformf("u_amb", Math.max(v, ceu.amb[0] + gama * 0.05f), Math.max(v, ceu.amb[1] + gama * 0.05f), Math.max(v * 1.05f, ceu.amb[2] + gama * 0.055f)); s.setUniformf("u_tocha", 1.12f * tr, 1.06f * tr, 1.0f * tr); s.setUniformf("u_gama", gama);
    }

    /** Esquece o mundo (ao sair dele). */
    public void sair() { w = null; terreno.trocarMundo(null); particulas.limpar(); particulas.w = null; mapa.fechar(); }
    /** Monta malhas sem mostrar nada (tela de carregamento). */
    public void preparando(Cliente c, float dt) { naEspera = true; desenhar(c, 0, dt, 32, 18); naEspera = false; }
    /** Raio da câmera passando por um ponto da tela (0..1, y para baixo). */
    public void raio(float px, float py, float aspecto, float[] o) { float k = (float) Math.tan(campoAgora * Mth.RAD / 2), a = (px * 2 - 1) * k * aspecto, b = (1 - py * 2) * k; float n = 0; for (int i = 0; i < 3; i++) { o[i] = -trasX[i] + dirX[i] * a + cimaX[i] * b; n += o[i] * o[i]; } n = Mth.sqrt(n); for (int i = 0; i < 3; i++) o[i] /= n; }
    public final Mapeador mapa = new Mapeador();
    public int raioChuva = 9;
    /** Um passo de 1/20 s: partículas e vida ao redor. */
    public void tick(Cliente c, int qtdAmbiente) { if (c.w == null || particulas.w != c.w) return; mapa.tick(c); clima.ambiente(c.w, c.eu, qtdAmbiente); particulas.tick(); }
    /** Esfera (relativa à câmera) aparece na tela? */
    public boolean visivel(float x, float y, float z, float r) { float[] planos = projetando ? sol.planos : this.planos; for (int i = 0; i < 24; i += 4) { float a = planos[i], b = planos[i + 1], c = planos[i + 2], d = planos[i + 3]; if (a * x + b * y + c * z + d < -r * Mth.sqrt(a * a + b * b + c * c)) return false; } return true; }
    /** Ponto do mundo na tela: {x, y em pixels, profundidade} ou null se estiver atrás. */
    public float[] projetar(double X, double Y, double Z, int larg, int alt, float[] o) { float x = (float) (X - cx), y = (float) (Y - cy), z = (float) (Z - cz); float[] m = vp.val; float w = m[3] * x + m[7] * y + m[11] * z + m[15]; if (w <= 0.05f) return null; o[0] = ((m[0] * x + m[4] * y + m[8] * z + m[12]) / w * 0.5f + 0.5f) * larg; o[1] = (0.5f - (m[1] * x + m[5] * y + m[9] * z + m[13]) / w * 0.5f) * alt; o[2] = w; return o; }

    private void sombras() {
        for (int i = 0; i < w.entidades.size(); i++) { com.triolevelup.sementerra.entity.Entity e = w.entidades.get(i); if (!(e instanceof com.triolevelup.sementerra.entity.Living) || e.morta || e == criaturas.eu && visao == 0 || e.montaria != null) continue; double x = e.px + (e.x - e.px) * alfa, y = e.py + (e.y - e.py) * alfa, z = e.pz + (e.z - e.pz) * alfa, d2 = (x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz); if (d2 > 1100 || !visivel((float) (x - cx), (float) (y - cy), (float) (z - cz), 3)) continue; if (((com.triolevelup.sementerra.entity.Living) e).tem(Fx.INVISIVEL) || e instanceof com.triolevelup.sementerra.entity.Player && ((com.triolevelup.sementerra.entity.Player) e).espectador()) continue; criaturas.corLuz = Lote.cor(0, 0, 0, 0); criaturas.coisas.sombra(x, y, z, Mth.clamp(e.larg * 0.72f, 0.25f, 2.6f), (sombreando ? 0.75f - 0.45f * sol.forca : 0.75f) * (float) Math.min(1, (34 - Math.sqrt(d2)) / 10)); }
    }
    /** Rachaduras do bloco que está sendo quebrado (por mim e pelos outros). */
    private void rachaduras(Cliente c, Eu eu) {
        comecar(spTextura, atlas.tex.getTextureObjectHandle(), eu); if (eu.dY >= 0 && eu.dProg > 0) racha(eu.dX, eu.dY, eu.dZ, (int) (eu.dProg * 10)); for (com.badlogic.gdx.utils.IntMap.Entry<int[]> e : c.rachas) if (e.key != eu.eid) racha(e.value[0], e.value[1], e.value[2], e.value[3]); lote.despejar();
    }
    private void racha(int x, int y, int z, int est) {
        if (est < 0) return; Block b = w.bloco(x, y, z); if (b.ar()) return; int t = com.triolevelup.sementerra.tex.Sprites.RACHA + Math.min(9, est); cb.clear(); b.contorno(w, x, y, z, w.meta(x, y, z), cb); float e = 0.0035f, U = t % com.triolevelup.sementerra.tex.Tiles.SIDE / 64f, V = t / com.triolevelup.sementerra.tex.Tiles.SIDE / 64f, k = 1 / 64f, a = Lote.cor(0xFFFFFF, 230), q = Lote.cor(0, 255);
        for (int i = 0; i < cb.n && i < 10; i++) { double[] v = cb.v; int o = i * 6; float x0 = (float) (x + v[o] - cx) - e, y0 = (float) (y + v[o + 1] - cy) - e, z0 = (float) (z + v[o + 2] - cz) - e, x1 = (float) (x + v[o + 3] - cx) + e, y1 = (float) (y + v[o + 4] - cy) + e, z1 = (float) (z + v[o + 5] - cz) + e; float a0 = (float) v[o], b0 = (float) v[o + 1], c0 = (float) v[o + 2], a1 = (float) v[o + 3], b1 = (float) v[o + 4], c1 = (float) v[o + 5]; Lote l = lote; l.reservar(6);
            l.vert(x0, y0, z1, U + a0 * k, V + c1 * k, a, q, 0); l.vert(x0, y0, z0, U + a0 * k, V + c0 * k, a, q, 0); l.vert(x1, y0, z0, U + a1 * k, V + c0 * k, a, q, 0); l.vert(x1, y0, z1, U + a1 * k, V + c1 * k, a, q, 0); l.vert(x0, y1, z0, U + a0 * k, V + c0 * k, a, q, 0); l.vert(x0, y1, z1, U + a0 * k, V + c1 * k, a, q, 0); l.vert(x1, y1, z1, U + a1 * k, V + c1 * k, a, q, 0); l.vert(x1, y1, z0, U + a1 * k, V + c0 * k, a, q, 0);
            l.vert(x1, y0, z0, U + (1 - a1) * k, V + (1 - b0) * k, a, q, 0); l.vert(x0, y0, z0, U + (1 - a0) * k, V + (1 - b0) * k, a, q, 0); l.vert(x0, y1, z0, U + (1 - a0) * k, V + (1 - b1) * k, a, q, 0); l.vert(x1, y1, z0, U + (1 - a1) * k, V + (1 - b1) * k, a, q, 0); l.vert(x0, y0, z1, U + a0 * k, V + (1 - b0) * k, a, q, 0); l.vert(x1, y0, z1, U + a1 * k, V + (1 - b0) * k, a, q, 0); l.vert(x1, y1, z1, U + a1 * k, V + (1 - b1) * k, a, q, 0); l.vert(x0, y1, z1, U + a0 * k, V + (1 - b1) * k, a, q, 0);
            l.vert(x0, y0, z0, U + c0 * k, V + (1 - b0) * k, a, q, 0); l.vert(x0, y0, z1, U + c1 * k, V + (1 - b0) * k, a, q, 0); l.vert(x0, y1, z1, U + c1 * k, V + (1 - b1) * k, a, q, 0); l.vert(x0, y1, z0, U + c0 * k, V + (1 - b1) * k, a, q, 0); l.vert(x1, y0, z1, U + (1 - c1) * k, V + (1 - b0) * k, a, q, 0); l.vert(x1, y0, z0, U + (1 - c0) * k, V + (1 - b0) * k, a, q, 0); l.vert(x1, y1, z0, U + (1 - c0) * k, V + (1 - b1) * k, a, q, 0); l.vert(x1, y1, z1, U + (1 - c1) * k, V + (1 - b1) * k, a, q, 0); }
    }

    // ------------------------------------------------------------------ contorno do bloco mirado
    private final BoxList cb = new BoxList();
    private void mira(final Eu eu) {
        World.Raio m = eu.mira; if (m == null || m.ent != null || eu.espectador() || visao == 2 || guia != null) return; Block b = w.bloco(m.x, m.y, m.z); if (b.ar()) return; cb.clear(); b.contorno(w, m.x, m.y, m.z, w.meta(m.x, m.y, m.z), cb); comecar(spLiso, 0, eu); float cor = Lote.cor(0x0A0A0A, 255), ac = Lote.cor(0, 255);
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
    /** Para telas 2D: luz cheia, sem névoa. */
    void solto(final ShaderProgram s, int tex, Matrix4 m) { lote.comecar(s, tex, m); lote.antes = new Runnable() { @Override public void run() { s.setUniform3fv("u_lampCor", APAGADAS, 0, 12); s.setUniformf("u_nevoa", 0, 0, 0); s.setUniformf("u_clarao", 0, 0, 0); s.setUniformf("u_solDir", 0, 1, 0); s.setUniformf("u_dist", 1e6f, 0.001f); s.setUniformf("u_sol", 1, 1, 1); s.setUniformf("u_amb", 0.2f, 0.2f, 0.2f); s.setUniformf("u_tocha", 1, 1, 1); s.setUniformf("u_gama", 0); } }; }
    public Lote lote() { return lote; }
    /** Liga o desenho de interface: atlas, transparência e luz cheia. */
    public void solto2D(Matrix4 m) { solto(spTextura, atlas.tex.getTextureObjectHandle(), m); }
    public void solto2D(Matrix4 m, int tex) { solto(spTextura, tex, m); }
    void comecar(ShaderProgram qual, int tex, final Eu eu) {
        if (projetando) { lote.comecar(qual == spPele ? sol.liso : sol.recorte, tex, sol.vpMovel); lote.antes = null; return; }
        final ShaderProgram s = !sombreando ? qual : qual == spPele ? sPele : qual == spRecorteLote ? sRecorteLote : qual; final boolean so = s != qual; lote.comecar(s, tex, vp); lote.antes = new Runnable() { @Override public void run() { ceu.nevoa(s, nevIni, nevFim); luzes(s, eu); if (so) { sol.cores(s); sol.uniformes(s, cx, cy, cz); } } };
    }
}
