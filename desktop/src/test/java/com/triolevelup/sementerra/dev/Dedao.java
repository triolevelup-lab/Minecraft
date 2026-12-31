package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.Input;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.ui.Tela;
import com.triolevelup.sementerra.ui.Telas;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Dedo de gente nas telas de verdade: abre cada uma, toca em botões, casas e listas (fora do meio, escorregando, rápido ou devagar)
 * e confere se cada toque virou exatamente um clique no botão certo. O tempo é de mentira: os quadros demoram de 9 a 70 ms, ao acaso.
 */
final class Dedao {
    private final Filma j; private final Random r; private final int total; private int feitos, certos, naTela, limite, espera, prox, pegas, pegaram; private double hora, fim = -1; private String alvo, tela = "", trilha = ""; private int antes; private ItemStack cursorAntes, itemDaCasa; private boolean casa;
    private final ArrayDeque<double[]> avisos = new ArrayDeque<double[]>(); private final Map<String, int[]> porTela = new TreeMap<String, int[]>(); private final TreeSet<String> botoes = new TreeSet<String>(); private final List<String> maqs = Cenas.comTela(); private String abrindo; private final long ate = System.nanoTime() + Long.getLong("dedao", 40) * 1000000000L;
    Dedao(Filma j, int total, long semente) { this.j = j; this.total = total; r = new Random(semente); java.util.Collections.shuffle(maqs, r); }

    /** Botões cobertos: quem se desenha antes fica com o toque, então o que aparece por cima dele não funciona. Vale para qualquer tela aberta por um roteiro. */
    private static final TreeSet<String> cobertos = new TreeSet<String>(); private static int ultimos;
    static void cobertos(Filma j) {
        Tela t = j.tela(); if (t == null || j.ui.registro == null) return; List<Object[]> l = new ArrayList<Object[]>(); int h = t.hashCode(); for (Object[] q : j.ui.registro) { String s = (String) q[0]; if ((s.startsWith("$") || s.startsWith("=")) && (Boolean) q[5]) { l.add(q); h = h * 31 + s.hashCode() + Math.round((Float) q[1] * 7 + (Float) q[2] * 13); } } if (h == ultimos) return; ultimos = h;
        for (int b = 1; b < l.size(); b++) for (int a = 0; a < b; a++) { Object[] A = l.get(a), B = l.get(b); if (A[0].equals(B[0])) continue; float lx = Math.min((Float) A[1] + (Float) A[3] / 2, (Float) B[1] + (Float) B[3] / 2) - Math.max((Float) A[1] - (Float) A[3] / 2, (Float) B[1] - (Float) B[3] / 2), ly = Math.min((Float) A[2] + (Float) A[4] / 2, (Float) B[2] + (Float) B[4] / 2) - Math.max((Float) A[2] - (Float) A[4] / 2, (Float) B[2] - (Float) B[4] / 2); if (lx <= 0.6f || ly <= 0.6f) continue; int parte = Math.round(lx * ly * 100 / ((Float) B[3] * (Float) B[4])); if (parte < 4) continue;
            String s = t.getClass().getSimpleName() + ": " + nome2(B) + " coberto por " + nome2(A); if (cobertos.add(s)) System.out.println("COBERTO " + s + " em " + parte + "% (" + Math.round(j.p.W) + "x" + Math.round(j.p.H) + ")"); }
    }
    private static String nome2(Object[] q) { return ((String) q[0]).replaceAll("^(.[a-z]+|=)\\d.*", "$1#"); }
    /** Quanto dura o próximo quadro, em ms. */
    double quadroMs() { double d = 9 + r.nextDouble() * (r.nextInt(8) == 0 ? 61 : 26); hora += d; return d; }
    private void tecla(int k) { j.keyDown(k); j.keyUp(k); }
    /** Entrega ao jogo os avisos que já chegaram; roda antes de cada quadro. */
    void avisar() { while (!avisos.isEmpty() && avisos.peek()[0] <= hora) { double[] a = avisos.poll(); int x = (int) Math.round(a[2]), y = (int) Math.round(a[3]); int q = a.length > 4 ? (int) a[4] : 0; if (q == 0) j.rato(x, y); if (a[1] == 0) j.touchDown(x, y, q, 0); else if (a[1] == 1) j.touchDragged(x, y, q); else j.touchUp(x, y, q, 0); } }
    private static float gira(Random r, float m) { return (float) Math.max(-m, Math.min(m, r.nextGaussian() * m * 0.55)); }

    /** Um passo depois de cada quadro. Verdadeiro quando acabou. */
    boolean quadro() {
        Tela t = j.tela(); if (feitos >= total || System.nanoTime() > ate) { conta(); return true; } if (t instanceof Telas.Carregando) return false; if (fim >= 0) { if (hora < fim) return false; conferir(t); return false; } if (espera > 0) { espera--; return false; }
        if (t instanceof Telas.Morte) { j.clicaEm("Renascer"); j.solta(); espera = 6; return false; }
        if (t == null) { if (j.cli == null) return false; if (abrindo == null && r.nextInt(5) < 2) jogo(); else abrir(); return false; }
        if (naTela++ > limite) { trilha = ""; espera = 2; if (t instanceof Telas.Titulo) { naTela = 0; limite = 3 + r.nextInt(12); } else tecla(Input.Keys.ESCAPE); return false; }
        if (r.nextInt(7) == 0 && lista(t)) return false; if (j.cli != null && r.nextInt(3) == 0 && casas(t)) return false; List<Object[]> l = new ArrayList<Object[]>(); for (Object[] q : j.ui.registro) if (((String) q[0]).startsWith("$") && (Boolean) q[5] && pode((String) q[0])) l.add(q); if (l.isEmpty()) { naTela = 99; return false; }
        Object[] q = l.get(r.nextInt(l.size())); for (int i = 0; i < 6 && botoes.contains(nome(t, (String) q[0])); i++) q = l.get(r.nextInt(l.size())); alvo = ((String) q[0]).substring(1); casa = false; tocar(q, t); return false;
    }
    /** Botões que saem do jogo ou do mundo, ou que demoram porque carregam um mundo inteiro. */
    private static boolean pode(String s) { return !s.matches("\\$b(Sair|sair|sai|jogar|criar|parque|entra|conecta|sim|apa|rede|wifi|Tirar foto|Abrir para a rede Wi-Fi|sempre|Tela cheia.*|Tamanho da interface)|\\$m\\d+|\\$cmd\\d+"); }
    private String nome(Tela t, String id) { return (t == null ? "jogo" : t.getClass().getSimpleName()) + " " + id.replaceAll("^(\\$?[a-z]+)\\d.*", "$1"); }
    private void tocar(Object[] q, Tela t) {
        float E = j.p.E, w = (Float) q[3], h = (Float) q[4], x = (Float) q[1] + gira(r, w / 2 - 0.6f), y = (Float) q[2] + gira(r, h / 2 - 0.6f), m = t == null ? 4.6f : 5.5f, fx = x + gira(r, m), fy = y + gira(r, m); double d = 35 + Math.abs(r.nextGaussian()) * 70, h0 = hora + r.nextDouble() * 60; if (d > 380) d = 380; avisos.add(new double[]{h0, 0, x * E, y * E}); for (double k = 8; k < d; k += 8) avisos.add(new double[]{h0 + k, 1, (x + (fx - x) * k / d) * E, (y + (fy - y) * k / d) * E}); avisos.add(new double[]{h0 + d, 2, fx * E, fy * E}); fim = h0 + d + 90; antes = j.ui.cliques; tela = t == null ? "(jogando)" : t.getClass().getSimpleName(); botoes.add(nome(t, (String) q[0]));
    }
    /** Arrasta uma lista que rola: não pode clicar em nada. */
    private boolean lista(Tela t) {
        List<Object[]> l = new ArrayList<Object[]>(); for (Object[] q : j.ui.registro) if (q[0].equals("%")) l.add(q); if (l.isEmpty()) return false; Object[] q = l.get(r.nextInt(l.size())); float E = j.p.E, w = (Float) q[3], h = (Float) q[4], x = (Float) q[1] + (r.nextFloat() - 0.5f) * w * 0.8f, y = (Float) q[2] + (r.nextFloat() - 0.5f) * h * 0.8f, d = (r.nextBoolean() ? 1 : -1) * (14 + r.nextFloat() * 60), dx = gira(r, 6); double h0 = hora + r.nextDouble() * 40, dura = 90 + r.nextDouble() * 400;
        avisos.add(new double[]{h0, 0, x * E, y * E}); for (double k = 8; k < dura; k += 8) avisos.add(new double[]{h0 + k, 1, (x + dx * k / dura) * E, (y + d * k / dura) * E}); avisos.add(new double[]{h0 + dura, 2, (x + dx) * E, (y + d) * E}); fim = h0 + dura + 90; antes = j.ui.cliques; tela = t.getClass().getSimpleName(); alvo = "lista"; casa = false; rolou = true; desliza = 45; return true;
    }
    private boolean rolou; private int arrastos, desliza;
    /** Botões do jogo, sem tela aberta, e toques no chão. */
    private void jogo() {
        j.op.canhoto = false; if (r.nextInt(6) == 0) { polegares(); return; }
        float W = j.p.W, H = j.p.H, hx = (int) (W / 2) - 91; int k = r.nextInt(14); hud = k < 9 ? "barra" + k : k == 9 ? "pausa" : k == 10 ? "fala" : k == 11 ? "camera" : k == 12 ? "mochila" : "chao"; float x = k < 9 ? hx + 11 + k * 20 : k == 9 ? 15 : k == 10 ? 39 : k == 11 ? 63 : k == 12 ? hx + 196.5f : W * 0.55f, y = k < 9 ? H - 12 : k < 12 ? 15 : k == 12 ? H - 12.5f : H * 0.5f, m = k < 9 ? 18 : k < 13 ? 19 : 60; naTela = 0; limite = r.nextInt(3); espera = 2; alvo = "hud " + hud; casa = false; toques0 = j.toque.toques; visao0 = j.cena.visao; tocar(new Object[]{"$" + hud, x, y, m, m}, null); if (k == 13 && avisos.peekLast()[0] - avisos.peek()[0] > 270) { avisos.clear(); fim = -1; hud = null; } else fim += 220;
    }
    /** Um polegar gira a câmera sem parar; o outro dá três toques no chão. Ou os dois se alternam, um encostando antes de o outro sair. */
    private void polegares() {
        float E = j.p.E, W = j.p.W, H = j.p.H; naTela = 0; limite = 0; espera = 2; alvo = "hud polegares"; tela = "(jogando)"; casa = false; hud = "polegares"; toques0 = j.toque.toques; double h0 = hora + 20; List<double[]> l = new ArrayList<double[]>(); boolean gira = r.nextBoolean();
        if (gira) { l.add(new double[]{h0, 0, W * 0.7f * E, H * 0.45f * E, 0}); for (int k = 1; k < 100; k++) l.add(new double[]{h0 + k * 9, 1, (W * 0.7f + 40 * Math.sin(k * 0.09)) * E, (H * 0.45f + 14 * Math.sin(k * 0.05)) * E, 0}); l.add(new double[]{h0 + 900, 2, W * 0.7f * E, H * 0.45f * E, 0}); }
        for (int k = 0; k < 3; k++) { double a = h0 + (gira ? 260 + k * 210 : k * 130), d = gira ? 60 + r.nextInt(90) : 150; float x = (W * (0.52f + 0.1f * r.nextFloat()) + k * 6) * E, y = H * (0.35f + 0.2f * r.nextFloat()) * E; int q = gira ? 1 : k % 2; l.add(new double[]{a, 0, x, y, q}); l.add(new double[]{a + d / 2, 1, x + 2 * E, y, q}); l.add(new double[]{a + d, 2, x + 2 * E, y + E, q}); }
        java.util.Collections.sort(l, new java.util.Comparator<double[]>() { @Override public int compare(double[] a, double[] b) { return Double.compare(a[0], b[0]); } }); avisos.addAll(l); fim = l.get(l.size() - 1)[0] + 120; antes = j.ui.cliques; botoes.add("jogo dois polegares");
    }
    private String hud; private int toques0, visao0;
    private boolean feito(Tela t) {
        if (hud.startsWith("barra")) return j.cli.eu.mao == hud.charAt(5) - '0' && t == null; if (hud.equals("pausa")) return t instanceof Telas.Pausa; if (hud.equals("fala")) return t instanceof Telas.Fala; if (hud.equals("camera")) return j.cena.visao == (visao0 + 1) % 3; if (hud.equals("mochila")) return t != null; int n = j.toque.toques - toques0; if (hud.equals("polegares")) return n == 3 || t != null && n > 0; /* o item da mão pode abrir uma tela */ return n == 1;
    }
    /** Pega ou larga uma pilha da mochila. */
    private boolean casas(Tela t) {
        if (!(t instanceof com.triolevelup.sementerra.ui.TelaMenu)) return false; Menu m = j.cli.eu.menu; if (m == null || m.iniJog < 0) return false; List<Object[]> l = new ArrayList<Object[]>(); for (Object[] q : j.ui.registro) if (((String) q[0]).startsWith("=")) { int i = Integer.parseInt(((String) q[0]).substring(1)); if (i >= m.iniJog && i < m.iniJog + 36 && (m.slots.get(i).get() != null) == (j.cli.eu.cursor == null)) l.add(q); }
        if (l.isEmpty()) return false; Object[] q = l.get(r.nextInt(l.size())); alvo = (String) q[0]; casa = true; cursorAntes = j.cli.eu.cursor; itemDaCasa = m.slots.get(Integer.parseInt(alvo.substring(1))).get(); tocar(q, t); fim += 170; return true;
    }
    private void conferir(Tela t) {
        fim = -1; if (++feitos % 100 == 0) System.out.println(feitos + " toques, " + certos + " certos"); int[] c = porTela.get(tela); if (c == null) porTela.put(tela, c = new int[2]); c[1]++; boolean ok; if (rolou) { rolou = false; arrastos++; ok = j.ui.cliques == antes && t != null && t.getClass().getSimpleName().equals(tela); } else if (hud != null) { ok = feito(t); hud = null; } else if (casa) { pegas++; ItemStack a = j.cli.eu.cursor; ok = cursorAntes == null ? a != null && itemDaCasa != null && a.item == itemDaCasa.item : a == null; if (ok) pegaram++; } else ok = j.ui.cliques - antes == 1 && (alvo.equals(j.ui.ultimo) || alvo.equals("titulo") && j.ui.ultimo.equals("ivolta")); if (ok) { certos++; c[0]++; } else System.out.println("PERDEU em " + tela + ": " + alvo + " (cliques " + (j.ui.cliques - antes) + ", último " + j.ui.ultimo + ", toques " + (j.toque == null ? 0 : j.toque.toques - toques0) + ", agora em " + (t == null ? null : t.getClass().getSimpleName()) + ", cursor " + (j.cli == null ? null : j.cli.eu.cursor) + ", veio de" + trilha + ")"); trilha += " " + tela + ":" + alvo; if (trilha.length() > 160) trilha = trilha.substring(trilha.length() - 160); espera = r.nextInt(4) + desliza; desliza = 0;
        if (!j.ui.foco().isEmpty() && r.nextInt(3) == 0) j.ui.foco("");
    }
    private void abrir() {
        naTela = 0; limite = 4 + r.nextInt(9); espera = 6; if (abrindo != null) { Cenas.abrir(j.srv, abrindo, 0, 1); abrindo = null; espera = 12; return; }
        switch (r.nextInt(9)) {
            case 0: j.inventario(); break; case 1: j.pausar(); break; case 2: j.abrir(new Telas.Mapa()); break; case 3: j.abrir(new Telas.Bestiario()); break; case 4: j.abrir(new Telas.Receitas(Items.ALL.get(r.nextInt(Items.ALL.size())))); break;
            case 5: j.cli.falar("/modo " + (r.nextInt(3) == 0 ? "sobrevivencia" : "criativo")); j.cli.falar("/limpar"); for (int i = 0; i < 9; i++) { Item q = Items.ALL.get(r.nextInt(Items.ALL.size())); j.cli.falar("/dar " + q.key + " " + (1 + r.nextInt(q.pilha))); } for (String q : new String[]{"carvalho_tora 40", "ferro_lingote 40", "pedregulho 40", "graveto 30"}) j.cli.falar("/dar " + q); espera = 14; break;
            default: abrindo = maqs.get(prox++ % maqs.size()); Cenas.abrir(j.srv, abrindo, 0, 0); espera = 10;
        }
    }
    private void conta() { System.out.println("toques " + feitos + ", funcionaram " + certos + ", perdidos " + (feitos - certos) + " | " + porTela.size() + " telas, " + botoes.size() + " botões diferentes, " + prox + " máquinas, mochila " + pegaram + " de " + pegas + ", " + arrastos + " listas arrastadas"); StringBuilder s = new StringBuilder(); for (Map.Entry<String, int[]> e : porTela.entrySet()) s.append(e.getKey()).append(' ').append(e.getValue()[0]).append('/').append(e.getValue()[1]).append("  "); System.out.println(s); }
}
