package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Matrix4;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.model.Anima;
import com.triolevelup.sementerra.model.Modelo;
import com.triolevelup.sementerra.render.Cena;
import com.triolevelup.sementerra.render.Itens3D;
import com.triolevelup.sementerra.render.Lote;
import com.triolevelup.sementerra.tex.Sprites;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Mth;
import java.util.List;

/** Desenha a interface: retângulos, texto, itens e criaturas, tudo em pixels grandes. Origem no canto de cima, y para baixo. */
public final class Pincel {
    public Cena cena; private Lote l; private final Matrix4 m = new Matrix4(), cima = new Matrix4(); private float z; private int telaL, telaA;
    /** Tamanho da tela em pixels de interface e quantos pixels reais vale cada um. */
    public float W, H, E; public float tempo; private static final float ACESO = Lote.cor(0, 255), LUZ = Lote.cor(0, 0, 0, 255); private static final float K = 1 / 1024f;
    public static final int FUNDO = 0x232836, BORDA = 0x0C0E14, CLARO = 0x4C5670, ESCURO = 0x161A24, SLOT = 0x151923, VERDE = 0x5DB03C, TXT = 0xE8ECF4, SUAVE = 0x9AA4B8;

    public Pincel(Cena c) { usar(c); }
    /** Troca a cena que empresta texturas e sombreadores (vídeo refeito). */
    public void usar(Cena c) { cena = c; l = c.lote(); }

    public void comecar(int larg, int alt, float esc) {
        telaL = larg; telaA = alt; escala(esc); GL20 gl = Gdx.gl20; gl.glViewport(0, 0, larg, alt); gl.glDisable(GL20.GL_SCISSOR_TEST); gl.glDepthMask(true); gl.glClear(GL20.GL_DEPTH_BUFFER_BIT); gl.glEnable(GL20.GL_DEPTH_TEST); gl.glDepthFunc(GL20.GL_LEQUAL); gl.glDisable(GL20.GL_CULL_FACE); gl.glEnable(GL20.GL_BLEND); gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); z = -3900; ligar();
    }
    public void escala(float esc) { if (l.n > 0) l.despejar(); E = esc; W = telaL / esc; H = telaA / esc; m.setToOrtho(0, W, H, 0, -4000, 4000); cima.setToOrtho(0, W, 0, H, -4000, 4000); }
    private void ligar() { cena.solto2D(m); }
    public void fim() { l.despejar(); GL20 gl = Gdx.gl20; gl.glDisable(GL20.GL_SCISSOR_TEST); gl.glDisable(GL20.GL_BLEND); gl.glDisable(GL20.GL_DEPTH_TEST); }
    /** Aproxima as próximas camadas (itens 3D ocupam profundidade). */
    private void sobe(float d) { z += d; if (z > 3800) { l.despejar(); Gdx.gl20.glClear(GL20.GL_DEPTH_BUFFER_BIT); z = -3900; } }

    // ------------------------------------------------------------------ básico
    private void quad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, float c0, float c1) { l.reservar(1); l.vert(x0, y1, z, u0, v1, c1, ACESO, LUZ); l.vert(x1, y1, z, u1, v1, c1, ACESO, LUZ); l.vert(x1, y0, z, u1, v0, c0, ACESO, LUZ); l.vert(x0, y0, z, u0, v0, c0, ACESO, LUZ); }
    private static float bu() { return (Sprites.BRANCO % Tiles.SIDE * 16 + 8) * K; } private static float bv() { return (Sprites.BRANCO / Tiles.SIDE * 16 + 8) * K; }
    public void ret(float x, float y, float w, float h, int rgb, int a) { if (w <= 0 || h <= 0) return; float c = Lote.cor(rgb, a), u = bu(), v = bv(); quad(x, y, x + w, y + h, u, v, u, v, c, c); }
    public void ret(float x, float y, float w, float h, int rgb) { ret(x, y, w, h, rgb, 255); }
    public void grad(float x, float y, float w, float h, int rgb0, int a0, int rgb1, int a1) { float u = bu(), v = bv(); quad(x, y, x + w, y + h, u, v, u, v, Lote.cor(rgb0, a0), Lote.cor(rgb1, a1)); }
    public void linha(float x0, float y0, float x1, float y1, float esp, int rgb, int a) { float dx = x1 - x0, dy = y1 - y0, n = Mth.sqrt(dx * dx + dy * dy); if (n < 0.01f) return; float nx = -dy / n * esp / 2, ny = dx / n * esp / 2, c = Lote.cor(rgb, a), u = bu(), v = bv(); l.reservar(1); l.vert(x0 + nx, y0 + ny, z, u, v, c, ACESO, LUZ); l.vert(x1 + nx, y1 + ny, z, u, v, c, ACESO, LUZ); l.vert(x1 - nx, y1 - ny, z, u, v, c, ACESO, LUZ); l.vert(x0 - nx, y0 - ny, z, u, v, c, ACESO, LUZ); }
    public void moldura(float x, float y, float w, float h, int rgb, int a) { ret(x, y, w, 1, rgb, a); ret(x, y + h - 1, w, 1, rgb, a); ret(x, y + 1, 1, h - 2, rgb, a); ret(x + w - 1, y + 1, 1, h - 2, rgb, a); }
    /** Ladrilho inteiro. */
    public void tile(int t, float x, float y, float w, float h, int rgb, int a) { parte(t, 0, 0, 16, 16, x, y, w, h, rgb, a); }
    public void tile(int t, float x, float y) { parte(t, 0, 0, 16, 16, x, y, 16, 16, 0xFFFFFF, 255); }
    /** Recorte de um ladrilho (em pixels dele). */
    public void parte(int t, float u0, float v0, float u1, float v1, float x, float y, float w, float h, int rgb, int a) { if (t < 0) return; float U = t % Tiles.SIDE * 16, V = t / Tiles.SIDE * 16, c = Lote.cor(rgb, a), du = u1 > u0 ? 0.01f : -0.01f, dv = v1 > v0 ? 0.01f : -0.01f; /* um fio para dentro: na borda exata viria o ladrilho vizinho */ quad(x, y, x + w, y + h, (U + u0 + du) * K, (V + v0 + dv) * K, (U + u1 - du) * K, (V + v1 - dv) * K, c, c); }
    /** Disco (para os controles de toque). */
    public void disco(float cx, float cy, float r, int rgb, int a) { int n = Math.max(10, (int) (r * E / 6)); if (n > 48) n = 48; float u = bu(), v = bv(), c = Lote.cor(rgb, a); for (int i = 0; i < n; i += 2) { float a0 = i * Mth.TAU / n, a1 = (i + 1) * Mth.TAU / n, a2 = (i + 2) * Mth.TAU / n; l.reservar(1); l.vert(cx, cy, z, u, v, c, ACESO, LUZ); l.vert(cx + Mth.cos(a0) * r, cy + Mth.sin(a0) * r, z, u, v, c, ACESO, LUZ); l.vert(cx + Mth.cos(a1) * r, cy + Mth.sin(a1) * r, z, u, v, c, ACESO, LUZ); l.vert(cx + Mth.cos(a2) * r, cy + Mth.sin(a2) * r, z, u, v, c, ACESO, LUZ); } }
    public void anel(float cx, float cy, float r, float esp, int rgb, int a) { int n = Math.min(48, Math.max(12, (int) (r * E / 6))); float px = cx + r, py = cy; for (int i = 1; i <= n; i++) { float q = i * Mth.TAU / n, x = cx + Mth.cos(q) * r, y = cy + Mth.sin(q) * r; linha(px, py, x, y, esp, rgb, a); px = x; py = y; } }

    // ------------------------------------------------------------------ texto
    /** Escreve e devolve a largura. y = topo das maiúsculas. */
    public float texto(String s, float x, float y, int rgb, int a, float e, boolean sombra) {
        if (s == null || a < 4) return 0; if (sombra) corrido(s, x + e, y + e, rgb, a, e, true); return corrido(s, x, y, rgb, a, e, false);
    }
    private float corrido(String s, float x, float y, int rgb, int a, float e, boolean sombra) {
        float ini = x, c = Lote.cor(sombra ? Mth.shade(rgb, 0.22f) : rgb, a); y -= 3 * e; for (int i = 0; i < s.length(); i++) { char q = s.charAt(i); if (q == '§' && i + 1 < s.length()) { int k = Character.digit(s.charAt(++i), 16); int n = k < 0 ? rgb : Fonte.COR[k]; c = Lote.cor(sombra ? Mth.shade(n, 0.22f) : n, a); continue; } Fonte.G g = Fonte.de(q); if (g.tile > 0) { float U = (g.tile % Tiles.SIDE * 16 + 1) * K, V = (g.tile / Tiles.SIDE * 16 + 2) * K; quad(x, y, x + g.w * e, y + Fonte.LIN * e, U, V, U + g.w * K, V + Fonte.LIN * K, c, c); } x += (g.w + 1) * e; } return x - ini;
    }
    public float texto(String s, float x, float y, int rgb) { return texto(s, x, y, rgb, 255, 1, true); }
    public float seco(String s, float x, float y, int rgb) { return texto(s, x, y, rgb, 255, 1, false); }
    public void centro(String s, float x, float y, int rgb) { texto(s, (int) (x - Fonte.larg(s) / 2f), y, rgb, 255, 1, true); }
    public void centro(String s, float x, float y, int rgb, int a, float e) { texto(s, x - Fonte.larg(s) * e / 2f, y, rgb, a, e, true); }
    public void direita(String s, float x, float y, int rgb) { texto(s, x - Fonte.larg(s), y, rgb, 255, 1, true); }
    /** Parágrafo; devolve a altura usada. */
    public float paragrafo(String s, float x, float y, float larg, int rgb) { List<String> q = Fonte.quebra(s, (int) larg); for (int i = 0; i < q.size(); i++) texto(q.get(i), x, y + i * Fonte.ENTRE, rgb); return q.size() * Fonte.ENTRE; }

    // ------------------------------------------------------------------ caixas
    public void painel(float x, float y, float w, float h) { painel(x, y, w, h, FUNDO, 248); }
    public void painel(float x, float y, float w, float h, int cor, int a) {
        ret(x + 1, y - 1, w - 2, 1, BORDA, a); ret(x + 1, y + h, w - 2, 1, BORDA, a); ret(x - 1, y + 1, 1, h - 2, BORDA, a); ret(x + w, y + 1, 1, h - 2, BORDA, a); ret(x, y, 1, 1, BORDA, a); ret(x + w - 1, y, 1, 1, BORDA, a); ret(x, y + h - 1, 1, 1, BORDA, a); ret(x + w - 1, y + h - 1, 1, 1, BORDA, a);
        ret(x + 1, y, w - 2, 1, Mth.mix(cor, 0xFFFFFF, 0.26f), a); ret(x, y + 1, 1, h - 2, Mth.mix(cor, 0xFFFFFF, 0.18f), a); ret(x + 1, y + h - 1, w - 2, 1, Mth.shade(cor, 0.55f), a); ret(x + w - 1, y + 1, 1, h - 2, Mth.shade(cor, 0.62f), a); grad(x + 1, y + 1, w - 2, h - 2, Mth.mix(cor, 0xFFFFFF, 0.035f), a, Mth.shade(cor, 0.90f), a);
    }
    public void slot(float x, float y, float w, float h) { ret(x, y, w, h, SLOT); ret(x, y, w - 1, 1, 0x0A0C12); ret(x, y + 1, 1, h - 2, 0x0A0C12); ret(x + 1, y + h - 1, w - 1, 1, 0x3C4559); ret(x + w - 1, y + 1, 1, h - 2, 0x343C4E); }
    public void slot(float x, float y) { slot(x - 1, y - 1, 18, 18); }

    /** Pedaço de uma textura solta (mapas e fotos), com cor. */
    public void imagem(int tex, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int rgb, int a) { if (tex == 0) return; l.despejar(); cena.solto2D(m, tex); float c = Lote.cor(rgb, a); quad(x, y, x + w, y + h, u0, v0, u1, v1, c, c); l.despejar(); ligar(); }

    /** Só desenha dentro deste retângulo. */
    public void recorte(float x, float y, float w, float h) { l.despejar(); Gdx.gl20.glEnable(GL20.GL_SCISSOR_TEST); int x0 = Math.round(x * E), y0 = Math.round(y * E), x1 = Math.round((x + w) * E), y1 = Math.round((y + h) * E); Gdx.gl20.glScissor(Math.max(0, x0), Math.max(0, telaA - y1), Math.max(0, x1 - Math.max(0, x0)), Math.max(0, y1 - y0)); }
    public void semRecorte() { l.despejar(); Gdx.gl20.glDisable(GL20.GL_SCISSOR_TEST); }

    // ------------------------------------------------------------------ itens
    // giro de vitrine: 30° de cima, face da frente à esquerda
    private static final float CX = Mth.cos(30 * Mth.RAD), SX = Mth.sin(30 * Mth.RAD), CY = Mth.cos(-45 * Mth.RAD + Mth.PI), SY = Mth.sin(-45 * Mth.RAD + Mth.PI); private static final float[] CLAR = {0.5f, 1, 0.94f, 0.94f, 0.70f, 0.70f, 1};
    /** Ícone de um item num quadrado de lado t. */
    public void item(ItemStack s, float x, float y, float t, int alfa) {
        if (s == null) return; Itens3D i3 = cena.criaturas.itens; Itens3D.Malha q = i3.de(s); boolean mag = s.tag != null && s.tag.data("enc") != null || s.item.key.equals("livro_encantado"); float br = mag ? 0.24f + 0.16f * Mth.sin(tempo * 3 + x * 0.05f + y * 0.03f) : 0;
        if (Itens3D.chato(s)) { int tile = s.item.icone(s) >= 0 ? s.item.icone(s) : Itens3D.tilePlano(s.item.bloco), c = s.item.icone(s) >= 0 ? 0xFFFFFF : Itens3D.tintaDe(s.item.bloco); tile(tile, x, y, t, t, c, alfa); if (mag) brilho(tile, x, y, t, alfa); return; }
        sobe(t); float k = t * 0.625f, cx = x + t / 2, cy = y + t / 2; for (int f = 0; f < q.q; f++) { l.reservar(1); int o = f * 20, n = q.n[f]; float c = Lote.cor(Mth.mix(Mth.shade(q.cor[f], q.luz[f] ? 1 : CLAR[n]), 0xB070FF, br), alfa); for (int j = 0; j < 4; j++) { float X = q.v[o + j * 5], Y = q.v[o + j * 5 + 1], Z = q.v[o + j * 5 + 2], x1 = X * CY + Z * SY, z1 = -X * SY + Z * CY; l.vert(cx + x1 * k, cy - (Y * CX - z1 * SX) * k, z + (Y * SX + z1 * CX) * k, q.v[o + j * 5 + 3], q.v[o + j * 5 + 4], c, ACESO, LUZ); } } sobe(t);
    }
    private void brilho(int tile, float x, float y, float t, int alfa) { float f = Mth.frac(tempo * 0.45f + x * 0.011f) * 26 - 5; int[] p = com.triolevelup.sementerra.render.Atlas.pixels(tile); float k = t / 16; for (int a = 0; a < 16; a++) for (int b = 0; b < 16; b++) { if (p[a * 16 + b] >>> 24 < 128) continue; float d = Math.abs((a + b) * 0.5f + 1 - f); if (d < 2.6f) ret(x + b * k, y + a * k, k, k, 0xC890FF, (int) (alfa * 0.42f * (1 - d / 2.6f))); } }
    /** Ícone com quantidade e barras de desgaste e energia. */
    public void pilha(ItemStack s, float x, float y) { pilha(s, x, y, null); }
    public void pilha(ItemStack s, float x, float y, String qtd) {
        if (s == null) return; item(s, x, y, 16, 255); Item i = s.item; int d = i.durabilidade(s); float yb = y + 13; if (i.energiaMax > 0) { float f = Mth.clamp(Item.energia(s) / (float) i.energiaMax, 0, 1); ret(x + 1, yb, 14, 2, 0x000000); ret(x + 1, yb, Math.round(14 * f), 1, 0x40C8F8); yb -= 2; }
        if (d > 0 && s.gasto > 0) { float f = Mth.clamp(1 - s.gasto / (float) d, 0, 1); ret(x + 1, yb, 14, 2, 0x000000); ret(x + 1, yb, Math.max(1, Math.round(14 * f)), 1, Mth.hsv(f * 0.33f, 0.9f, 1)); }
        String t = qtd != null ? qtd : s.n > 9999 ? s.n / 1000 + "k" : s.n > 1 ? s.n + "" : null; if (t != null) texto(t, x + 17 - Fonte.larg(t), y + 9, s.n == 0 ? 0xFF6A5A : 0xFFFFFF);
    }

    // ------------------------------------------------------------------ criaturas
    /** Criatura ou pessoa com os pés em (x, y); k = pixels de interface por pixel do modelo. */
    public void modelo(Modelo q, Anima.Ficha f, float x, float y, float k, float giro, float incl, Living veste, Mob mb) { sobe(600); l.despejar(); GL20 gl = Gdx.gl20; gl.glDisable(GL20.GL_BLEND); cima.val[14] += 0; Matrix4 t = new Matrix4(cima).translate(0, 0, z); cena.criaturas.mostrar(q, f, t, x, H - y, k, giro, incl, veste, mb); gl.glEnable(GL20.GL_BLEND); gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); gl.glDisable(GL20.GL_CULL_FACE); ligar(); sobe(600); }
}
