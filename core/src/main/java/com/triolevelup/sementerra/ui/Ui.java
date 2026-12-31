package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.Input;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.List;

/** Interface imediata: cada tela chama os botões a cada quadro e pergunta se foram apertados. Serve igual para mouse e dedo. */
public final class Ui {
    public final Pincel p;
    /** Ponteiro em pixels de interface. */
    public float x, y, dx, dy; public boolean desce, solta, segura, desceD, seguraD, desceM; public float roda; public boolean toque; /** Ponteiro movido pelo controle; "rapido" = mover o item de uma vez (Shift); "ajuste" = passo numa barra. */ public boolean controle, rapido; public int ajuste; public float tempo, dt; public double agora;
    public final StringBuilder escrito = new StringBuilder(); public final List<Integer> teclas = new ArrayList<Integer>();
    private String ativo = "", foco = ""; private boolean consumiu; float inX, inY; private boolean arrastou, rolouLista; private float puxaX, puxaY, antX, antY; private float cx0 = -1e6f, cy0 = -1e6f, cx1 = 1e6f, cy1 = 1e6f; public String dica; public Runnable clique = new Runnable() { @Override public void run() {} };
    /** Teclado do celular. */
    public interface Teclado { void mostrar(boolean v, String texto); } public Teclado teclado;

    public Ui(Pincel p) { this.p = p; }
    public void comecar() { if (registro != null) registro.clear(); List<float[]> v = antes; antes = novos; novos = v; novos.clear(); v = areasAntes; areasAntes = areas; areas = v; areas.clear(); dentroDe = -1; if (tecladoAberto()) teclar(); consumiu = false; dica = null; if (desce) { ima(); inX = x; inY = y; arrastou = rolouLista = false; focoNovo = null; } if (segura && (Math.abs(x - inX) > 5 || Math.abs(y - inY) > 5)) arrastou = true; dx = desce ? 0 : x - antX; dy = desce ? 0 : y - antY; antX = x; antY = y; }
    /** Põe o ponteiro num lugar, já com o puxão do toque atual. */
    public void aponta(float px, float py) { x = px + puxaX; y = py + puxaY; } void semPuxao() { puxaX = puxaY = 0; }
    /** Esquece o botão apertado (a tela mudou ou o toque foi cancelado). */
    public void largar() { ativo = ""; arrastou = rolouLista = false; semPuxao(); }
    /** Dedo é gordo: tocar ao lado de um botão, até 8 pontos da borda, vale como tocar nele. */
    private void ima() {
        if (!toque || controle || alvoEm(x, y) != null) return; float[] m = null; float md = 8.01f; for (float[] q : antes) { float ex = Math.max(0, Math.max(q[0] - x, x - q[0] - q[2])), ey = Math.max(0, Math.max(q[1] - y, y - q[1] - q[3])), d = Mth.sqrt(ex * ex + ey * ey); if (d < md) { md = d; m = q; } }
        if (m != null) { puxaX = Mth.clamp(x, m[0] + 1, m[0] + m[2] - 1) - x; puxaY = Mth.clamp(y, m[1] + 1, m[1] + m[3] - 1) - y; x += puxaX; y += puxaY; }
    }
    public void terminar() { if (tecladoAberto()) tecladoNaTela(); ajuste = 0; if (desce && focoNovo == null && !foco.isEmpty()) { if (toque) semFoco = true; else foco(""); } if (!segura && !desce) { ativo = ""; if (semFoco && focoNovo == null && !rolouLista && Math.hypot(x - inX, y - inY) < 14) foco(""); semFoco = false; } desce = solta = desceD = desceM = false; roda = 0; escrito.setLength(0); teclas.clear(); dx = dy = 0; }
    /** O teclado do celular só se recolhe quando o dedo sai: recolher antes mexe na tela e o botão foge de baixo dele. Rolar uma lista não recolhe nada. */
    private boolean semFoco; private String focoNovo;
    public void foco(String id) { if (!foco.equals(id)) { foco = id; cursor = 999; if (teclado != null) teclado.mostrar(!id.isEmpty(), ""); } focoNovo = id; }
    public String foco() { return foco; } /** Há um campo de texto recebendo letras? */ boolean digitando() { return !foco.isEmpty(); }
    public boolean dentro(float a, float b, float w, float h) { return x >= a && y >= b && x < a + w && y < b + h && x >= cx0 && y >= cy0 && x < cx1 && y < cy1; }
    /** Passando por cima (no toque, só com o dedo na tela). */
    public boolean sobre(float a, float b, float w, float h) { return (!toque || segura || solta) && dentro(a, b, w, h); }
    /** O dedo escorrega ao soltar: um pouco para fora da borda ainda vale. */
    private boolean perto(float a, float b, float w, float h) { return x >= a - 9 && y >= b - 9 && x < a + w + 9 && y < b + h + 9; }
    /** Apertou e soltou no mesmo lugar, sem rolar a lista. */
    public boolean clicou(String id, float a, float b, float w, float h) { if (registro != null) anota("$" + id, a, b, w, h); alvo(a, b, w, h, 0); if (consumiu) return false; if (desce && dentro(a, b, w, h)) { ativo = id; consumiu = true; return false; } if (solta && ativo.equals(id) && (toque ? perto(a, b, w, h) : dentro(a, b, w, h)) && !(rolouLista && rolando)) { consumiu = true; ativo = ""; cliques++; ultimo = id; return true; } return false; }
    /** Algum botão já ficou com o toque deste quadro? */
    boolean consumiu() { return consumiu; }
    public boolean ativo(String id) { return ativo.equals(id) && segura; }
    public boolean tecla(int k) { return teclas.contains(k); }
    boolean rolando;

    /** Para os testes automáticos: onde ficou cada botão do último quadro ({nome, x, y do meio, largura, altura, à vista?}), quantos cliques valeram e qual foi o último. */
    public List<Object[]> registro; public int cliques; public String ultimo = ""; void anota(String t, float a, float b, float w, float h) { if (registro != null) registro.add(new Object[]{t, a + w / 2, b + h / 2, w, h, a >= cx0 && b >= cy0 && a + w <= cx1 && b + h <= cy1}); }

    // ------------------------------------------------------------------ alvos do controle
    private List<float[]> novos = new ArrayList<float[]>(), antes = new ArrayList<float[]>(), areas = new ArrayList<float[]>(), areasAntes = new ArrayList<float[]>(); private int dentroDe = -1;
    /** Marca um lugar clicável: {x, y, largura, altura visíveis, topo, pé, área rolável, tipo (1 = barra)}. */
    public void alvo(float a, float b, float w, float h, int tipo) { if (!controle && !toque) return; float x0 = Math.max(a, cx0), y0 = Math.max(b, cy0), x1 = Math.min(a + w, cx1), y1 = Math.min(b + h, cy1); if (x1 - x0 >= 3 && y1 - y0 >= 3) novos.add(new float[]{x0, y0, x1 - x0, y1 - y0, b, b + h, dentroDe, tipo}); }
    public void semAlvos() { antes.clear(); novos.clear(); areas.clear(); areasAntes.clear(); } boolean temAlvos() { return !antes.isEmpty(); } List<float[]> alvos() { return antes; }
    float[] alvoEm(float px, float py) { for (int i = antes.size() - 1; i >= 0; i--) { float[] q = antes.get(i); if (px >= q[0] && py >= q[1] && px < q[0] + q[2] && py < q[1] + q[3]) return q; } return null; }
    /** O alvo mais próximo do ponto (até "max" pontos de distância; 0 = só se estiver encostado). */
    float[] alvoPerto(float px, float py, float max) { float[] m = null; float md = max + 7; for (float[] q : antes) { float dx = Math.max(0, Math.max(q[0] - px, px - q[0] - q[2])), dy = Math.max(0, Math.max(q[1] - py, py - q[1] - q[3])), d = Mth.sqrt(dx * dx + dy * dy) + (Math.abs(q[0] + q[2] / 2 - px) + Math.abs(q[1] + q[3] / 2 - py)) * 0.02f; if (d < md) { md = d; m = q; } } return m; }
    /** Onde o ponteiro começa num menu: o primeiro botão largo. */
    float[] alvoInicial() { for (float[] q : antes) if (q[2] > 40) return q; return null; }
    int areaEm(float px, float py) { for (int i = areasAntes.size() - 1; i >= 0; i--) { float[] q = areasAntes.get(i); if (px >= q[0] && py >= q[1] && px < q[0] + q[2] && py < q[1] + q[3]) return i; } return -1; }
    boolean rola(int area, int d) { return area < areasAntes.size() && areasAntes.get(area)[d < 0 ? 4 : 5] > 0; }
    /** Quanto falta rolar para o alvo aparecer inteiro. */
    float sobra(float[] q) { if (q[6] >= areasAntes.size()) return 0; float[] a = areasAntes.get((int) q[6]); return q[4] < a[1] + 2 ? Math.max(-a[4], q[4] - a[1] - 2) : q[5] > a[1] + a[3] - 2 ? Math.min(a[5], q[5] - a[1] - a[3] + 2) : 0; }

    // ------------------------------------------------------------------ teclado na tela (controle sem teclado de verdade)
    private static final String[] FILA = {"1234567890-", "qwertyuiopç", "asdfghjkl~/", "zxcvbnm,.:_"}; private boolean maiusc; private float campoY; public boolean semTeclado;
    public boolean tecladoAberto() { return controle && semTeclado && !foco.isEmpty(); } void maiuscula() { maiusc = !maiusc; }
    private float tcX() { return (int) (p.W / 2) - 104; } private float tcY() { return campoY > p.H * 0.45f ? 4 : p.H - 104; }
    private void teclar() {
        if (!desce) return; float x0 = tcX() + 5, y0 = tcY() + 5; desce = solta = false; for (int l = 0; l < 4; l++) for (int c = 0; c < 11; c++) if (dentro(x0 + c * 18, y0 + l * 18, 17, 17)) { char k = FILA[l].charAt(c); escrito.append(maiusc ? Character.toUpperCase(k) : k); clique.run(); return; }
        float y = y0 + 73; if (dentro(x0, y, 40, 17)) maiusc = !maiusc; else if (dentro(x0 + 41, y, 74, 17)) escrito.append(' '); else if (dentro(x0 + 116, y, 40, 17)) escrito.append('\b'); else if (dentro(x0 + 157, y, 40, 17)) teclas.add(Input.Keys.ENTER); else return; clique.run();
    }
    private void tecladoNaTela() {
        float x0 = tcX() + 5, y0 = tcY() + 5; novos.clear(); p.painel(x0 - 5, y0 - 5, 208, 100); for (int l = 0; l < 4; l++) for (int c = 0; c < 11; c++) { char k = FILA[l].charAt(c); tecla(String.valueOf(maiusc ? Character.toUpperCase(k) : k), x0 + c * 18, y0 + l * 18, 17); } float y = y0 + 73; tecla("", x0, y, 40); tecla("", x0 + 41, y, 74); tecla("", x0 + 116, y, 40); tecla("", x0 + 157, y, 40); com(Controle.LB, maiusc ? "§aAB" : "ab", x0 + 4, y); com(Controle.Y, "espaço", x0 + 56, y); com(Controle.X, "tira", x0 + 120, y); com(Controle.INICIO, "§apôr", x0 + 162, y);
    }
    private void com(int g, String t, float a, float b) { float w = Controle.glifo(p, g, a, b + 3, 255, false); p.texto(t, a + w + 3, b + 5, 0xFFFFFF); }
    private void tecla(String t, float a, float b, float w) { boolean s = dentro(a, b, w, 17); caixaBotao(a, b, w, 17, s ? 0x54648A : 0x3A4660, s && segura); p.centro(t, a + w / 2, b + 5, s ? 0xFFFFC0 : 0xFFFFFF); alvo(a, b, w, 17, 0); }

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
        String id = "s" + t; alvo(a, b, w, h, 1); if (ajuste != 0 && dentro(a, b, w, h)) { v = Mth.clamp(v + ajuste * (max - min) / 20, min, max); ajuste = 0; clique.run(); } if (desce && !consumiu && dentro(a, b, w, h)) { ativo = id; consumiu = true; clique.run(); } boolean at = ativo(id); if (at) v = Mth.clamp((x - a - 4) / (w - 8), 0, 1) * (max - min) + min; float f = Mth.clamp((v - min) / (max - min), 0, 1); boolean s = sobre(a, b, w, h) || at;
        p.ret(a, b, w, h, Pincel.BORDA); p.ret(a + 1, b + 1, w - 2, h - 2, 0x1C212D); p.ret(a + 1, b + 1, 3 + (w - 8) * f, h - 2, s ? 0x3E6A3A : 0x33502F); caixaBotao(a + (w - 8) * f, b, 8, h, s ? 0x7CC85A : 0x5A6A8A, false); p.centro(t + ": §e" + valor, a + w / 2, b + h / 2 - 3.5f, 0xFFFFFF); return v;
    }

    // ------------------------------------------------------------------ texto
    private int cursor; private double piscou;
    public String campo(String id, String v, String vazio, float a, float b, float w, float h, int max) {
        anota("@" + id, a, b, w, h); alvo(a, b, w, h, 0); if (foco.equals(id)) campoY = b; boolean f = foco.equals(id); if (desce && dentro(a, b, w, h)) { /* mesmo já escolhido: o botão de voltar do aparelho recolhe o teclado sem avisar */ if (teclado != null) { foco = id; focoNovo = id; teclado.mostrar(true, v); } foco(id); f = true; cursor = v.length(); piscou = agora; consumiu = true; }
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
        r.total = total; r.altura = h; float max = Math.max(0, total - h); boolean em = dentro(a, b, w, h); if (em && roda != 0) { r.vel = 0; r.pos += roda * 24; } if (desce && em) { r.meu = true; r.vel = 0; } if (!segura) r.meu = false; if (r.meu && arrastou) { if (max > 0 && Math.abs(y - inY) > (toque ? 8 : 5)) rolouLista = true; r.pos -= dy; r.vel = r.vel * 0.6f - dy / Math.max(dt, 0.004f) * 0.4f; } else { r.pos += r.vel * dt; r.vel *= Math.max(0, 1 - dt * 5); if (Math.abs(r.vel) < 4) r.vel = 0; } r.pos = Mth.clamp(r.pos, 0, max); rolando = true;
        if (max > 0) { anota("%", a, b, w, h); float bh = Math.max(12, h * h / total), by = b + (h - bh) * r.pos / max; p.ret(a + w - 3, b, 2, h, 0x0E1118, 180); p.ret(a + w - 3, by, 2, bh, 0x8A96B0); } p.recorte(a, b, w, h); cx0 = a; cy0 = b; cx1 = a + w; cy1 = b + h; dentroDe = areas.size(); areas.add(new float[]{a, b, w, h, r.pos, max - r.pos}); return b - Math.round(r.pos * p.E) / p.E;
    }
    public void rolou() { p.semRecorte(); dentroDe = -1; cx0 = cy0 = -1e6f; cx1 = cy1 = 1e6f; }
    /** Limpa a marca de "arrastando lista" depois que a tela terminou os cliques dela. */
    public void fimRolagem() { rolando = false; }
    public boolean arrastando() { return arrastou && segura; }

    /** Caixa de dica perto do ponteiro. */
    public void balao(List<String> t, float px, float py) {
        if (t.isEmpty()) return; float w = 0; for (String s : t) w = Math.max(w, Fonte.larg(s)); float h = t.size() * Fonte.ENTRE - 2 + (t.size() > 1 ? 2 : 0), X = px + 10, Y = py - 12; if (X + w + 5 > p.W) X = px - w - 10; if (X < 5) X = Mth.clamp(X, 5, Math.max(5, p.W - w - 5)); Y = Mth.clamp(Y, 5, Math.max(5, p.H - h - 5));
        p.ret(X - 4, Y - 4, w + 8, h + 8, 0x10131C, 244); p.moldura(X - 3, Y - 3, w + 6, h + 6, 0x5A4A9A, 230); for (int i = 0; i < t.size(); i++) p.texto(t.get(i), X, Y + i * Fonte.ENTRE + (i > 0 ? 2 : 0), 0xFFFFFF);
    }
}
