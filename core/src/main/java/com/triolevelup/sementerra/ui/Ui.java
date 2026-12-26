package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.Input;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.List;

/** Interface imediata: cada tela chama os botões a cada quadro e pergunta se foram apertados. Serve igual para mouse e dedo. */
public final class Ui {
    public final Pincel p;
    /** Ponteiro em pixels de interface. */
    public float x, y, dx, dy; public boolean desce, solta, segura, desceD, seguraD, desceM; public float roda; public boolean toque; public float tempo, dt; public double agora;
    public final StringBuilder escrito = new StringBuilder(); public final List<Integer> teclas = new ArrayList<Integer>();
    private String ativo = "", foco = ""; private boolean consumiu; float inX, inY; private boolean arrastou; private float cx0 = -1e6f, cy0 = -1e6f, cx1 = 1e6f, cy1 = 1e6f; public String dica; public Runnable clique = new Runnable() { @Override public void run() {} };
    /** Teclado do celular. */
    public interface Teclado { void mostrar(boolean v, String texto); } public Teclado teclado;

    public Ui(Pincel p) { this.p = p; }
    public void comecar() { if (registro != null) registro.clear(); consumiu = false; dica = null; if (desce) { inX = x; inY = y; arrastou = false; focoNovo = null; } if (segura && (Math.abs(x - inX) > 5 || Math.abs(y - inY) > 5)) arrastou = true; }
    public void terminar() { if (desce && focoNovo == null && !foco.isEmpty()) foco(""); if (!segura && !desce) ativo = ""; desce = solta = desceD = desceM = false; roda = 0; escrito.setLength(0); teclas.clear(); dx = dy = 0; }
    private String focoNovo;
    public void foco(String id) { if (!foco.equals(id)) { foco = id; cursor = 999; if (teclado != null) teclado.mostrar(!id.isEmpty(), ""); } focoNovo = id; }
    public String foco() { return foco; }
    public boolean dentro(float a, float b, float w, float h) { return x >= a && y >= b && x < a + w && y < b + h && x >= cx0 && y >= cy0 && x < cx1 && y < cy1; }
    /** Passando por cima (no toque, só com o dedo na tela). */
    public boolean sobre(float a, float b, float w, float h) { return (!toque || segura || solta) && dentro(a, b, w, h); }
    /** Apertou e soltou no mesmo lugar, sem arrastar. */
    public boolean clicou(String id, float a, float b, float w, float h) { if (registro != null) anota("$" + id, a, b, w, h); if (consumiu) return false; if (desce && dentro(a, b, w, h)) { ativo = id; consumiu = true; return false; } if (solta && ativo.equals(id) && dentro(a, b, w, h) && !(arrastou && rolando)) { consumiu = true; ativo = ""; return true; } return false; }
    public boolean ativo(String id) { return ativo.equals(id) && segura; }
    public boolean tecla(int k) { return teclas.contains(k); }
    boolean rolando;

    /** Para os testes automáticos: onde ficou cada botão do último quadro ({nome, x, y}). */
    public List<Object[]> registro; private void anota(String t, float a, float b, float w, float h) { if (registro != null) registro.add(new Object[]{t, a + w / 2, b + h / 2}); }

    // ------------------------------------------------------------------ botões
    public boolean botao(String t, float a, float b, float w, float h) { return botao(t, t, a, b, w, h, 0x3A4660, true); }
    public boolean botaoVerde(String t, float a, float b, float w, float h) { return botao(t, t, a, b, w, h, 0x3F8F34, true); }
    public boolean botao(String id, String t, float a, float b, float w, float h, int cor, boolean ligado) {
        anota(t, a, b, w, h); boolean s = ligado && sobre(a, b, w, h), f = ativo("b" + id) && s; caixaBotao(a, b, w, h, ligado ? s ? Mth.mix(cor, 0xFFFFFF, 0.16f) : cor : 0x2A2F3C, f); String q = Fonte.corta(t, (int) w - 4); p.centro(q, a + w / 2, b + h / 2 - 3.5f + (f ? 1 : 0), ligado ? s ? 0xFFFFC0 : 0xFFFFFF : 0x70788A); if (ligado && clicou("b" + id, a, b, w, h)) { clique.run(); return true; } return false;
    }
    public void caixaBotao(float a, float b, float w, float h, int cor, boolean fundo) {
        p.ret(a + 1, b, w - 2, h, Pincel.BORDA); p.ret(a, b + 1, w, h - 2, Pincel.BORDA); if (fundo) { p.grad(a + 1, b + 1, w - 2, h - 2, Mth.shade(cor, 0.62f), 255, Mth.shade(cor, 0.85f), 255); return; }
        p.grad(a + 1, b + 1, w - 2, h - 2, Mth.mix(cor, 0xFFFFFF, 0.08f), 255, Mth.shade(cor, 0.82f), 255); p.ret(a + 1, b + 1, w - 2, 1, Mth.mix(cor, 0xFFFFFF, 0.34f)); p.ret(a + 1, b + 2, 1, h - 4, Mth.mix(cor, 0xFFFFFF, 0.18f)); p.ret(a + 1, b + h - 3, w - 2, 2, Mth.shade(cor, 0.58f)); p.ret(a + w - 2, b + 2, 1, h - 5, Mth.shade(cor, 0.7f));
    }
    /** Botão com ícone de 16×16. */
    public boolean icone(String id, int tile, float a, float b, float t, String dica, boolean aceso) { anota("#" + id, a, b, t, t); boolean s = sobre(a, b, t, t), f = ativo("i" + id) && s; caixaBotao(a, b, t, t, aceso ? 0x3F8F34 : s ? 0x54648A : 0x3A4660, f); p.tile(tile, a + (t - 16) / 2, b + (t - 16) / 2 + (f ? 1 : 0)); if (s && dica != null) this.dica = dica; if (clicou("i" + id, a, b, t, t)) { clique.run(); return true; } return false; }
    /** Chave liga/desliga. */
    public boolean chave(String t, boolean v, float a, float b, float w, float h) { return botao(t, t + ": " + (v ? "§asim" : "§7não"), a, b, w, h, 0x3A4660, true) != v; }
    public int opcao(String t, String[] o, int v, float a, float b, float w, float h) { return botao(t, t + ": §e" + o[Mth.clamp(v, 0, o.length - 1)], a, b, w, h, 0x3A4660, true) ? (v + 1) % o.length : v; }
    /** Barra deslizante. */
    public float barra(String t, String valor, float v, float min, float max, float a, float b, float w, float h) {
        String id = "s" + t; if (desce && !consumiu && dentro(a, b, w, h)) { ativo = id; consumiu = true; clique.run(); } boolean at = ativo(id); if (at) v = Mth.clamp((x - a - 4) / (w - 8), 0, 1) * (max - min) + min; float f = Mth.clamp((v - min) / (max - min), 0, 1); boolean s = sobre(a, b, w, h) || at;
        p.ret(a, b, w, h, Pincel.BORDA); p.ret(a + 1, b + 1, w - 2, h - 2, 0x1C212D); p.ret(a + 1, b + 1, 3 + (w - 8) * f, h - 2, s ? 0x3E6A3A : 0x33502F); caixaBotao(a + (w - 8) * f, b, 8, h, s ? 0x7CC85A : 0x5A6A8A, false); p.centro(t + ": §e" + valor, a + w / 2, b + h / 2 - 3.5f, 0xFFFFFF); return v;
    }

    // ------------------------------------------------------------------ texto
    private int cursor; private double piscou;
    public String campo(String id, String v, String vazio, float a, float b, float w, float h, int max) {
        anota("@" + id, a, b, w, h); boolean f = foco.equals(id); if (desce && dentro(a, b, w, h)) { if (!f && teclado != null) { foco = id; focoNovo = id; teclado.mostrar(true, v); } foco(id); f = true; cursor = v.length(); piscou = agora; consumiu = true; }
        if (f) {
            cursor = Mth.clamp(cursor, 0, v.length()); for (int k : teclas) { if (k == Input.Keys.LEFT) cursor = Math.max(0, cursor - 1); else if (k == Input.Keys.RIGHT) cursor = Math.min(v.length(), cursor + 1); else if (k == Input.Keys.HOME) cursor = 0; else if (k == Input.Keys.END) cursor = v.length(); else if (k == Input.Keys.FORWARD_DEL && cursor < v.length()) v = v.substring(0, cursor) + v.substring(cursor + 1); piscou = agora; }
            for (int i = 0; i < escrito.length(); i++) { char c = escrito.charAt(i); if (c == '\b') { if (cursor > 0) { v = v.substring(0, cursor - 1) + v.substring(cursor); cursor--; } } else if (c == 22) { String q = com.badlogic.gdx.Gdx.app.getClipboard().getContents(); if (q != null) { q = q.replaceAll("[\\p{Cntrl}§]", ""); q = q.substring(0, Math.min(q.length(), max - v.length())); v = v.substring(0, cursor) + q + v.substring(cursor); cursor += q.length(); } } else if (c >= 32 && c != 127 && c != '§' && v.length() < max) { v = v.substring(0, cursor) + c + v.substring(cursor); cursor++; } piscou = agora; } escrito.setLength(0);
        }
        p.ret(a, b, w, h, f ? 0x7CC85A : 0x4C5670); p.ret(a + 1, b + 1, w - 2, h - 2, 0x0E1118); int ini = 0; while (Fonte.larg(v.substring(ini, f ? cursor : v.length())) > w - 10 && ini < v.length()) ini++; String m = v.substring(ini); while (Fonte.larg(m) > w - 7 && !m.isEmpty()) m = m.substring(0, m.length() - 1); float ty = b + h / 2 - 3.5f;
        if (v.isEmpty() && !f) p.texto(Fonte.corta(vazio, (int) w - 8), a + 4, ty, 0x6A7488); else p.texto(m, a + 4, ty, 0xFFFFFF); if (f && (agora - piscou) % 1 < 0.55) p.ret(a + 4 + (cursor > ini ? Fonte.larg(v.substring(ini, cursor)) + 1 : 0), ty - 2, 1, 11, 0xFFFFFF); return v;
    }

    // ------------------------------------------------------------------ listas que rolam
    public static final class Rolo { public float pos, vel, total; float altura; private boolean meu; public void topo() { pos = vel = 0; } }
    /** Abre uma área rolável; devolve o deslocamento (some ao y do conteúdo). Feche com rolou(). */
    public float rolar(Rolo r, float a, float b, float w, float h, float total) {
        r.total = total; r.altura = h; float max = Math.max(0, total - h); boolean em = dentro(a, b, w, h); if (em && roda != 0) { r.vel = 0; r.pos += roda * 24; } if (desce && em) { r.meu = true; r.vel = 0; } if (!segura) r.meu = false; if (r.meu && arrastou) { r.pos -= dy; r.vel = r.vel * 0.6f - dy / Math.max(dt, 0.004f) * 0.4f; } else { r.pos += r.vel * dt; r.vel *= Math.max(0, 1 - dt * 5); if (Math.abs(r.vel) < 4) r.vel = 0; } r.pos = Mth.clamp(r.pos, 0, max); rolando = true;
        if (max > 0) { float bh = Math.max(12, h * h / total), by = b + (h - bh) * r.pos / max; p.ret(a + w - 3, b, 2, h, 0x0E1118, 180); p.ret(a + w - 3, by, 2, bh, 0x8A96B0); } p.recorte(a, b, w, h); cx0 = a; cy0 = b; cx1 = a + w; cy1 = b + h; return b - Math.round(r.pos * p.E) / p.E;
    }
    public void rolou() { p.semRecorte(); cx0 = cy0 = -1e6f; cx1 = cy1 = 1e6f; }
    /** Limpa a marca de "arrastando lista" depois que a tela terminou os cliques dela. */
    public void fimRolagem() { rolando = false; }
    public boolean arrastando() { return arrastou && segura; }

    /** Caixa de dica perto do ponteiro. */
    public void balao(List<String> t, float px, float py) {
        if (t.isEmpty()) return; float w = 0; for (String s : t) w = Math.max(w, Fonte.larg(s)); float h = t.size() * Fonte.ENTRE - 2 + (t.size() > 1 ? 2 : 0), X = px + 10, Y = py - 12; if (X + w + 5 > p.W) X = px - w - 10; if (X < 5) X = Mth.clamp(X, 5, Math.max(5, p.W - w - 5)); Y = Mth.clamp(Y, 5, Math.max(5, p.H - h - 5));
        p.ret(X - 4, Y - 4, w + 8, h + 8, 0x10131C, 244); p.moldura(X - 3, Y - 3, w + 6, h + 6, 0x5A4A9A, 230); for (int i = 0; i < t.size(); i++) p.texto(t.get(i), X, Y + i * Fonte.ENTRE + (i > 0 ? 2 : 0), 0xFFFFFF);
    }
}
