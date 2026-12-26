package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.Peca;
import com.triolevelup.sementerra.ui.Fonte;
import java.util.ArrayList;
import java.util.List;

/** Confere se nada se atropela na tela de um menu: textos quebrados em linhas, botões, espaços e bordas. */
final class Cabe {
    private static final class R { String n; int x0, y0, x1, y1; boolean txt; R(String n, int x, int y, int w, int h, boolean t) { this.n = n; x0 = x; y0 = y; x1 = x + w; y1 = y + h; txt = t; } boolean bate(R o) { return x0 < o.x1 && o.x0 < x1 && y0 < o.y1 && o.y0 < y1; } @Override public String toString() { return n + "[" + x0 + "," + y0 + " a " + x1 + "," + y1 + "]"; } }
    static { Fonte.init(); }
    static List<String> confere(Menu m) {
        List<R> l = new ArrayList<R>(); List<String> e = new ArrayList<String>(); l.add(new R("título", 8, 6, Math.min(m.larg - 30, Fonte.larg(m.titulo)), 8, true)); l.add(new R("fechar", m.larg - 17, 3, 14, 14, false));
        for (int i = 0; i < m.slots.size(); i++) l.add(new R("espaço " + i, m.slots.get(i).x - 1, m.slots.get(i).y - 1, 18, 18, false));
        for (Peca q : m.pecas) {
            if (q.tipo != Peca.TEXTO) { l.add(new R(q.tipo == Peca.BOTAO ? "botão" : "peça " + q.tipo, q.x, q.y, q.w, q.h, false)); if (q.tipo == Peca.BOTAO) for (String t : q.opcoes != null ? q.opcoes : new String[]{q.texto}) if (Fonte.larg(t) > q.w - 4) e.add("botão corta \"" + t + "\" (" + Fonte.larg(t) + " em " + q.w + ")"); continue; }
            int w = 0, h = 0; String pior = ""; for (String t : q.opcoes != null ? q.opcoes : new String[]{q.texto.replace("%d%", "100%").replace("%d", q.texto.startsWith("Blocos") || q.texto.startsWith("Rodas") || q.texto.startsWith("Assentos") || q.texto.startsWith("Motores") ? "420" : q.texto.startsWith("%d/") ? "12" : "4096").replace("%m", q.texto.startsWith("%d/") ? "34" : "420")}) { List<String> ls = Fonte.quebra(t, Math.max(30, q.w)); if (ls.size() * Fonte.ENTRE - 3 > h) { h = ls.size() * Fonte.ENTRE - 3; pior = t; } for (String s : ls) w = Math.max(w, Fonte.larg(s)); } if (h > 0) l.add(new R("\"" + pior + "\"", q.x, q.y, w, h, true));
        }
        for (int i = 0; i < l.size(); i++) { R a = l.get(i); if (a.x0 < 3 || a.x1 > m.larg - 3 || a.y0 < 3 || a.y1 > m.alt - 3) e.add(a + " sai do painel " + m.larg + "x" + m.alt); String b = ""; int n = 0; for (int k = 0; k < l.size(); k++) if (k != i && a.bate(l.get(k)) && (a.txt && !l.get(k).txt || a.txt == l.get(k).txt && k > i)) { if (n++ < 2) b += " " + l.get(k); } if (n > 0) e.add(a + " em cima de " + n + ":" + b); }
        return e;
    }
}
