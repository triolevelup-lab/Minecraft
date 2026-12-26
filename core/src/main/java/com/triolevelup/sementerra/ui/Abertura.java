package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.util.Mth;

/** Tela enquanto o jogo pinta as próprias texturas: letras de terra e grama crescendo. */
public final class Abertura {
    private final ShapeRenderer s = new ShapeRenderer(8000); private float t, mostra;
    private void cor(int c) { s.setColor((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1); }

    public void desenhar(float dt) {
        t += dt; int L = Gdx.graphics.getBackBufferWidth(), A = Gdx.graphics.getBackBufferHeight(); Gdx.gl.glViewport(0, 0, L, A); Gdx.gl.glClearColor(0.055f, 0.07f, 0.11f, 1); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); s.getProjectionMatrix().setToOrtho2D(0, 0, L, A); s.updateMatrices(); s.begin(ShapeRenderer.ShapeType.Filled); String n = "SEMENTERRA"; int larg = 0; for (int i = 0; i < n.length(); i++) larg += Fonte.largura(n.charAt(i)) + 1; float k = Math.min(L * 0.8f / larg, A * 0.22f / 7), x = (L - (larg - 1) * k) / 2, y0 = A * 0.60f;
        for (int i = 0; i < n.length(); i++) { int[] g = Fonte.linhas(n.charAt(i)); int w = Fonte.largura(n.charAt(i)); float sobe = Mth.clamp(t * 2.2f - i * 0.13f, 0, 1); sobe = sobe * sobe * (3 - 2 * sobe); for (int l = 0; l < 7; l++) for (int c = 0; c < w; c++) if ((g[l + 3] >> w - 1 - c & 1) != 0) { float X = x + c * k, Y = y0 - l * k * sobe + (1 - sobe) * -k * 2; if (sobe <= 0) continue; boolean topo = l == 0 || (g[l + 2] >> w - 1 - c & 1) == 0; int h = (l * 7 + c * 13 + i * 5) % 5; cor(Mth.shade(topo ? 0x5DB03C : 0x8A5A34, 0.86f + h * 0.05f)); s.rect(X, Y, k, k); cor(Mth.shade(topo ? 0x7CD05A : 0xA06E44, 0.9f + h * 0.04f)); s.rect(X, Y + k * 0.8f, k, k * 0.2f); cor(Mth.shade(topo ? 0x3E7E2A : 0x5E3C22, 1)); s.rect(X + k * 0.85f, Y, k * 0.15f, k * 0.8f); } x += (w + 1) * k; }
        float p = Atlas.andamento; mostra += (Math.max(p, mostra) - mostra) * Math.min(1, dt * 6); float bw = L * 0.44f, bh = Math.max(6, A * 0.016f), bx = (L - bw) / 2, by = A * 0.30f; cor(0x232836); s.rect(bx - 2, by - 2, bw + 4, bh + 4); cor(0x0C0E14); s.rect(bx, by, bw, bh); cor(0x5DB03C); s.rect(bx, by, bw * mostra, bh); cor(0x9AE070); s.rect(bx, by + bh * 0.7f, bw * mostra, bh * 0.3f); texto(p >= 0.999f ? "afinando os sons" : "pintando o mundo", L / 2f, by - bh * 3.2f, Math.max(1.5f, A / 260f), 0x9AA4B8); s.end();
    }
    private void texto(String q, float cx, float y, float k, int c) { float w = 0; for (int i = 0; i < q.length(); i++) w += Fonte.largura(q.charAt(i)) + 1; float x = cx - w * k / 2; cor(c); for (int i = 0; i < q.length(); i++) { int[] g = Fonte.linhas(q.charAt(i)); int a = Fonte.largura(q.charAt(i)); for (int l = 0; l < Fonte.LIN; l++) for (int b = 0; b < a; b++) if ((g[l] >> a - 1 - b & 1) != 0) s.rect(x + b * k, y - l * k, k, k); x += (a + 1) * k; } }
    public void erro(Throwable e) { int L = Gdx.graphics.getBackBufferWidth(), A = Gdx.graphics.getBackBufferHeight(); Gdx.gl.glClearColor(0.25f, 0.05f, 0.06f, 1); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); s.getProjectionMatrix().setToOrtho2D(0, 0, L, A); s.updateMatrices(); s.begin(ShapeRenderer.ShapeType.Filled); float k = Math.max(1.5f, A / 300f); texto("O jogo não conseguiu abrir", L / 2f, A * 0.7f, k * 1.6f, 0xFFFFFF); String m = String.valueOf(e); for (int i = 0; i * 56 < m.length() && i < 8; i++) texto(m.substring(i * 56, Math.min(m.length(), i * 56 + 56)), L / 2f, A * 0.55f - i * k * 12, k, 0xFFD0D0); s.end(); }
    public void dispose() { s.dispose(); }
}
