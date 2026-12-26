package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.Input;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.ui.Tela;
import com.triolevelup.sementerra.ui.Telas;
import com.triolevelup.sementerra.util.Rng;
import java.util.HashSet;
import java.util.Set;

/**
 * Jogador bagunceiro: pega cada item do jogo, usa no chão, no ar e nos bichos, bate, joga fora, mexe em toda tela que abrir
 * e diz qual item quebrou alguma coisa. Tudo no jogo de verdade, pelo teclado e pelo mouse, com a tela desenhando.
 */
final class Bagunca {
    private final Filma j; private final int fim, passo; private final Rng r; private int dados = -1, n, f = -1, telas, mortes, parado, casa; private final Set<String> vistos = new HashSet<String>();
    Bagunca(Filma j, int ini, int fim, int passo, long semente) { this.j = j; n = ini; this.fim = Math.min(fim, Items.ALL.size()); this.passo = passo; r = new Rng(semente); casa = ini; j.semToque(); }

    private Item item() { return Items.ALL.get(n); }
    private void diz(String s) { j.cli.falar(s); }
    private void tecla(int k) { j.keyDown(k); j.keyUp(k); }
    private void clique(int b, boolean baixo) { if (baixo) j.touchDown(j.meioX(), j.meioY(), 0, b); else j.touchUp(j.meioX(), j.meioY(), 0, b); }

    /** Um quadro (um tick) de bagunça. Verdadeiro quando acabou a lista. */
    boolean quadro() {
        for (String e : j.srv.erros().keySet()) if (vistos.add(e)) System.out.println("QUEBROU no servidor com " + (n < fim ? item().key : "fim") + ": " + e);
        Tela t = j.tela(); if (t instanceof Telas.Carregando || j.cli == null || j.cli.w == null) { if (++parado > 1200) { System.out.println("PAROU carregando com " + item().key); System.exit(4); } return false; } parado = 0;
        if (t instanceof Telas.Morte) { if (++mortes % 6 == 0) { tecla(Input.Keys.ENTER); j.clicaEm("Renascer"); } else if (mortes % 6 == 3) j.solta(); return false; }
        if (n >= fim) { if (t != null) { tecla(Input.Keys.ESCAPE); return false; } System.out.println("bagunça: " + telas + " telas mexidas, " + mortes / 6 + " mortes, erros " + vistos.size()); return true; }
        f++; if (f == 0) comeca();
        else if (f == 3 || f == 7) clique(1, true); else if (f == 4 || f == 8) clique(1, false);
        else if (f >= 9 && f < 14) { if (t != null) mexe(t); }
        else if (f == 14 || f == 15 || f == 16) { j.solta(); if (j.tela() != null) tecla(Input.Keys.ESCAPE); }
        else if (f == 17) { mira(); } else if (f == 18) { if (t == null) clique(1, true); } else if (f == 24) clique(1, false);
        else if (f == 25) { if (t == null) clique(0, true); } else if (f == 26) clique(0, false);
        else if (f == 27) { if (t != null) tecla(Input.Keys.ESCAPE); else tecla(Input.Keys.Q); } else if (f == 29) { if (t != null) tecla(Input.Keys.ESCAPE); f = -1; n += passo; }
        return false;
    }
    private void comeca() {
        int k = n / passo; if (k % 100 == 0) System.out.println("item " + n + " " + item().key); if (k % 12 == 0 || j.cli.eu.y < 40) { if (j.cli.w.dim.id != 0) diz("/dim 0"); casa++; diz("/ir " + (casa % 40) * 24 + " " + casa / 40 * 24); diz("/matar x"); }
        tecla(Input.Keys.NUM_1); diz("/limpar"); diz("/curar"); diz("/dar " + item().key + " " + Math.min(16, item().pilha)); if (k % 2 == 0) diz("/criatura " + Species.TODAS.get(r.nextInt(Species.TODAS.size())).key + " 1"); if (k % 7 == 3) diz("/criatura semente 1"); if (k % 3 == 0) tecla(Input.Keys.F5);
        j.cli.eu.yaw = j.cli.eu.pyaw = r.nextInt(360); j.cli.eu.pitch = j.cli.eu.ppitch = 48 + r.nextInt(30);
    }
    /** Clica à toa no meio da tela aberta: casas, botões, abas e resultados. */
    private void mexe(Tela t) {
        if (f == 9) telas++; if (t instanceof Telas.Pausa) { tecla(Input.Keys.ESCAPE); return; } if (f % 2 == 1) { double x = 0.5 + (r.nextFloat() - 0.5) * 0.55, y = 0.5 + (r.nextFloat() - 0.5) * 0.75; j.aperta((int) (x * j.largura()), (int) (y * j.altura())); } else j.solta();
    }
    private void mira() {
        com.triolevelup.sementerra.entity.Player e = j.cli.eu; Mob m = null; double md = 36; for (Entity x : j.cli.w.entidades) if (x instanceof Mob && !x.morta && x.dist2(e) < md) { md = x.dist2(e); m = (Mob) x; }
        if (m == null) { e.pitch = e.ppitch = -20; return; } double dx = m.x - e.x, dz = m.z - e.z, dy = m.y + m.alt * 0.5 - e.y - e.olhos(); e.yaw = e.pyaw = (float) Math.toDegrees(Math.atan2(dx, -dz)); e.pitch = e.ppitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    }

    // ------------------------------------------------------------------ telas
    private java.util.List<String> maqs; private boolean shift; private int cliques, voltas; private final java.util.TreeSet<String> comTela = new java.util.TreeSet<String>();
    /** Usa, como quem clica com o botão direito, o bloco que Cenas.abrir pôs ao lado do jogador. */
    private void usa(final String k) {
        j.srv.tarefas.add(new Runnable() { @Override public void run() { for (com.triolevelup.sementerra.server.ServerPlayer p : j.srv.jogadores) { int x = p.bx() + 2, y = (int) Math.floor(p.y), z = p.bz(); com.triolevelup.sementerra.block.Block b = p.w.bloco(x, y, z); com.triolevelup.sementerra.world.BlockEntity e = p.w.be(x, y, z);
            if (e instanceof com.triolevelup.sementerra.auto.Maq.MaqBE) ((com.triolevelup.sementerra.auto.Maq.MaqBE) e).en = ((com.triolevelup.sementerra.auto.Maq.MaqBE) e).enMax * 2 / 3; if (b.key.equals(k)) try { b.usar(p.w, x, y, z, p.w.meta(x, y, z), p, 1, 0.5f, 0.5f, 0.5f); } catch (RuntimeException x2) { System.out.println("QUEBROU ao usar " + k); x2.printStackTrace(System.out); } } } });
    }
    /** Só telas: usa cada bloco com a mochila cheia de coisas ao acaso; se abrir tela, clica, arrasta, joga, digita e rola a roda umas 90 vezes. */
    boolean quadroTelas() {
        if (maqs == null) { maqs = new java.util.ArrayList<String>(); for (com.triolevelup.sementerra.block.Block b : com.triolevelup.sementerra.block.Blocks.ALL) if (b != null && b.id != 0) maqs.add(b.key); } for (String e : j.srv.erros().keySet()) if (vistos.add(e)) System.out.println("QUEBROU no servidor com a tela de " + (n < maqs.size() ? maqs.get(n) : "fim") + ": " + e);
        Tela t = j.tela(); if (n >= Math.min(fim, maqs.size())) { System.out.println("bagunça: " + maqs.size() + " blocos, " + telas + " telas mexidas, erros " + vistos.size() + "; abriram: " + comTela); return true; }
        f++; String k = maqs.get(n); if (f == 0) { cliques = voltas = 0; if (n / passo % 100 == 0) System.out.println("bloco " + n + " " + k); if (telas != dados || n / passo % 40 == 0) { dados = telas; diz("/limpar"); diz("/curar"); for (int i = 0; i < 14; i++) { Item q = Items.ALL.get(r.nextInt(Items.ALL.size())); diz("/dar " + q.key + " " + (1 + r.nextInt(q.pilha))); } for (String q : new String[]{"carvao 30", "ferro_lingote 30", "maca 5", "balde_agua 1", "rubrita 20"}) diz("/dar " + q); } Cenas.abrir(j.srv, k, 0, 0); }
        else if (f == 3) usa(k); else if (f == 7) { if (t != null) { if (voltas++ == 0) { telas++; comTela.add(k); } f = 12; } else if (voltas == 0) f = 78; else if (voltas++ > 12) f = 73; else f = 2; }
        else if (f > 12 && f < 74) {
            if (++cliques > 90) f = 73; else f = 13; if (t == null) { f = cliques > 90 ? 73 : 2; return false; } float x = 0.5f + (r.nextFloat() - 0.5f) * 0.62f, y = 0.5f + (r.nextFloat() - 0.5f) * 0.92f; int X = (int) (x * j.largura()), Y = (int) (y * j.altura()); j.rato(X, Y);
            switch (r.nextInt(12)) {
                case 0: case 1: case 2: case 3: j.aperta(X, Y); if (r.nextInt(3) > 0) j.solta(); break;
                case 4: case 5: j.touchDown(X, Y, 0, 1); j.touchUp(X, Y, 0, 1); break;
                case 6: tecla(Input.Keys.NUM_1 + r.nextInt(9)); break;
                case 7: shift = !shift; if (shift) j.keyDown(Input.Keys.SHIFT_LEFT); else j.keyUp(Input.Keys.SHIFT_LEFT); break;
                case 8: tecla(Input.Keys.Q); break;
                case 9: j.scrolled(0, r.nextInt(5) - 2); break;
                case 10: j.keyTyped((char) ('a' + r.nextInt(26))); if (r.nextInt(4) == 0) tecla(Input.Keys.BACKSPACE); break;
                default: j.touchDragged(X, Y, 0); j.solta(); }
        } else if (f == 74) { j.solta(); if (shift) { shift = false; j.keyUp(Input.Keys.SHIFT_LEFT); } } else if (f == 75 || f == 77) { if (j.tela() != null) tecla(Input.Keys.ESCAPE); } else if (f == 80) { if (j.tela() != null) { tecla(Input.Keys.ESCAPE); f--; } else { f = -1; n += passo; } }
        return false;
    }
}
