package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.model.Fabrica;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.server.ServerPlayer;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/**
 * Amigos de verdade (cada um é um cliente completo ligado ao servidor) fazendo festa numa roda.
 * turma:x,y,z:raio:nome=armadura/arma,nome=armadura/arma…  Eles pulam, agacham e golpeiam no ritmo de 122 batidas por minuto, virados para onde olha manda.
 */
final class Turma {
    private final List<Cliente> cs = new ArrayList<Cliente>(); private final double cx, cy, cz, raio, ox, oz; private final Rng r = new Rng(3); private double prox = -1; private int n; private volatile boolean pronto; private final double[] fase; private final boolean[] foi;
    Turma(final GameServer s, String[] v) {
        double[] c = Gravador.nums(v[1]); cx = c[0]; cy = c[1]; cz = c[2]; raio = Double.parseDouble(v[2]); double[] o = Gravador.nums(v[4]); ox = o[0]; oz = o[1]; final String[] q = v[3].split(","); fase = new double[q.length]; foi = new boolean[q.length];
        for (int i = 0; i < q.length; i++) { cs.add(new Cliente(s.ligarLocal(), q[i].split("=")[0], Fabrica.sortear(77 + i * 31), 3)); fase[i] = r.nextFloat() * 0.12; }
        new Thread("turma") { @Override public void run() { try { for (int k = 0; k < 100 && !todos(s, q.length); k++) Thread.sleep(50); } catch (InterruptedException e) { return; } s.tarefas.add(new Runnable() { @Override public void run() {
            int i = 0; for (String t : q) { String[] a = t.split("=")[1].split("/"); for (ServerPlayer p : s.jogadores) if (p.nick.equals(t.split("=")[0])) { String[] pk = {"botas", "calca", "peitoral", "elmo"}; for (int k = 0; k < 4; k++) if (!a[0].isEmpty()) p.armadura[k] = ItemStack.of(pk[k] + "_" + a[0]); if (a.length > 1) { p.inv.set(0, ItemStack.of(a[1])); p.mao = 0; } } i++; } pronto = true;
        } }); } }.start();
    }
    private double lugar(int i, int m) { double g = Math.atan2(ox - cx, -(oz - cz)); return g + Math.PI + (i - (m - 1) / 2.0) * Math.min(2.3 / raio, Math.PI * 1.7 / m); }
    private static boolean todos(GameServer s, int n) { return s.jogadores.size() > n; }
    /** Chamado a cada quadro com o relógio do vídeo. */
    void quadro(double t) {
        if (prox < 0 || t - prox > 1) prox = t; while (t >= prox) {
            prox += 0.05; n++; int i = 0; for (Cliente c : cs) { c.tick(); if (c.w == null || !pronto) { i++; continue; } if (!foi[i]) { foi[i] = true; c.falar("/modo sobrevivencia"); double g = lugar(i, cs.size()); c.falar(String.format(java.util.Locale.ROOT, "/ir %.1f %.1f %.1f", cx + Math.sin(g) * raio, cy, cz - Math.cos(g) * raio)); } double b = (t + fase[i]) * 122 / 60, f = b - Math.floor(b); int q = (int) Math.floor(b) + i; c.eu.ct.pulo = f < 0.3 && q % 4 != 3; c.eu.ct.agachar = q % 4 == 3 && f < 0.5; if (q % 2 == 0 && f < 0.08) c.eu.ct.cliqueAtaque = 1;
                float yw = (float) Math.toDegrees(Math.atan2(ox - c.eu.x, -(oz - c.eu.z))); c.eu.yaw = yw + (float) Math.sin(b * 0.8 + i) * 14; c.eu.pitch = -6; i++; }
        }
    }
}
