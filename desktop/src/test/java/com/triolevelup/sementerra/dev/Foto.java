package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.render.Cena;
import com.triolevelup.sementerra.render.Gfx;
import com.triolevelup.sementerra.server.GameServer;
import java.io.File;

/** Tira fotos do mundo com o desenho de verdade. Roteiro: cmd:/texto | t:passos | ir:x:y:z | fogos:x:y:z:passo | olha:yaw:pitch | carrega[:raio] | visao:n | foto:arquivo.png */
public final class Foto extends ApplicationAdapter {
    static String[] a; static int L = 1280, A = 720; GameServer s; Cliente c; Cena cena; int i = 3; long prox; int espera; long t0 = System.nanoTime(); int quadros;

    public static void main(String[] q) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); a = q; Lwjgl3ApplicationConfiguration k = new Lwjgl3ApplicationConfiguration(); k.setWindowedMode(L, A); k.useVsync(false); k.setForegroundFPS(0); k.disableAudio(true); k.setTitle("foto"); new Lwjgl3Application(new Foto(), k);
    }
    @Override public void create() {
        try { new Thread() { @Override public void run() { Atlas.pintar(); } }.start(); File raiz = new File(a[0]); long seed = Long.parseLong(a[1]); int dist = Integer.parseInt(a[2]); File f = GameServer.criar(raiz, "foto" + seed + "_" + System.nanoTime() % 100000, seed, 1, false, false, 2, true); s = new GameServer(f); s.iniciar(); c = new Cliente(s.ligarLocal(), "Ana", 11, dist); Gfx.iniciar(); cena = new Cena(); cena.dist = dist; cena.naEspera = true; c.palco = new com.triolevelup.sementerra.client.Palco() { @Override public void som(int n, double x, double y, double z, float vol, float tom) {} @Override public void aviso(String t) { System.out.println("aviso: " + t); } @Override public void titulo(String a, String b) {} @Override public void conquista(String k) { System.out.println("conquista: " + k); } @Override public void fx(int t, double x, double y, double z, int n, float e, float v, int d) { cena.particulas.fx(t, x, y, z, n, e, v, d); } @Override public void tremor(float f) { cena.tremor = Math.max(cena.tremor, f); } }; prox = System.nanoTime(); System.out.println("aberto em " + (System.nanoTime() - t0) / 1000000 + " ms"); } catch (Exception e) { e.printStackTrace(); System.exit(1); }
    }
    boolean pronto(int r) { return c.w != null && c.carregado(r) >= 1 && cena.pendentes() == 0; }
    int parado;
    @Override public void render() {
        try {
            long ag = System.nanoTime(); int n = 0; while (ag >= prox && n++ < 6) { c.tick(); cena.tick(c, 24); prox += 50000000L; if (espera > 0) espera--; } if (ag > prox + 300000000L) prox = ag; if (c.w == null) return; if (System.nanoTime() - t0 > 85000000000L) { System.out.println("tempo esgotado em " + a[i]); System.exit(1); }
            if (espera > 0) { Thread.sleep(5); return; } if (i >= a.length) { s.parar(); System.exit(0); } String p = a[i]; String[] q = p.split(":");
            if (p.startsWith("cmd:")) { c.falar(p.substring(4)); espera = 3; i++; } else if (q[0].equals("t")) { espera = Integer.parseInt(q[1]); i++; } else if (q[0].equals("ir")) { c.falar("/ir " + q[1] + " " + q[2] + " " + q[3]); espera = 6; i++; }
            else if (q[0].equals("fogos")) { final double X = Double.parseDouble(q[1]), Y = Double.parseDouble(q[2]), Z = Double.parseDouble(q[3]), D = Double.parseDouble(q[4]); s.tarefas.add(() -> { com.triolevelup.sementerra.util.Rng r = new com.triolevelup.sementerra.util.Rng(5); com.triolevelup.sementerra.world.World w = s.jogadores.get(0).w; for (int k = 0; k < 8; k++) com.triolevelup.sementerra.entity.Projetil.foguete(w, X + (k % 4 - 1.5) * D, Y + (k / 4) * D * 0.8, Z, k, r).vidaP = 24; }); i++; }
            else if (q[0].equals("cena")) { Cenas.pedir(s, c, q[1]); espera = 12; i++; } else if (q[0].equals("olha")) { c.eu.yaw = c.eu.pyaw = Float.parseFloat(q[1]); c.eu.pitch = c.eu.ppitch = Float.parseFloat(q[2]); i++; } else if (q[0].equals("mao")) { c.eu.trocarMao(Integer.parseInt(q[1])); espera = 8; i++; } else if (q[0].equals("usa")) { c.eu.ct.usar = !q[1].equals("0"); if (c.eu.ct.usar) c.eu.ct.cliqueUso++; espera = 2; i++; } else if (q[0].equals("ataca")) { c.eu.ct.atacar = !q[1].equals("0"); if (c.eu.ct.atacar) c.eu.ct.cliqueAtaque++; espera = 2; i++; } else if (q[0].equals("anda")) { c.eu.ct.frente = Float.parseFloat(q[1]); c.eu.ct.lado = q.length > 2 ? Float.parseFloat(q[2]) : 0; i++; } else if (q[0].equals("golpe")) { c.eu.golpear(); i++; } else if (q[0].equals("visao")) { cena.visao = Integer.parseInt(q[1]); i++; }
            else if (q[0].equals("carrega")) { cena.naEspera = true; int r = q.length > 1 ? Integer.parseInt(q[1]) : (int) (cena.dist * 0.66f); Gdx.gl.glClear(16384); long t = System.nanoTime(); cena.desenhar(c, 0, 0.016f, 64, 36); if (pronto(r)) { if (++parado > 4) { System.out.println("carregado em " + (System.nanoTime() - t0) / 1000000 + " ms"); parado = 0; i++; } } else parado = 0; Thread.sleep(8); }
            else if (q[0].equals("foto")) { cena.naEspera = false; for (int k = 0; k < 14; k++) cena.desenhar(c, 1, 0.05f, 64, 36); cena.desenhar(c, 1, 0.001f, L, A); long t = System.nanoTime(); cena.desenhar(c, 1, 0.001f, L, A); Gdx.gl.glFinish(); long d = System.nanoTime() - t; Pixmap m = Pixmap.createFromFrameBuffer(0, 0, L, A); { java.nio.ByteBuffer bb = m.getPixels(); for (int k = 3; k < L * A * 4; k += 4) bb.put(k, (byte) 255); } PixmapIO.writePNG(new FileHandle(new File(q[1])), m, 6, true); m.dispose(); System.out.println(q[1] + ": seções " + cena.secoes() + ", desenhos " + Gfx.desenhos + ", triângulos " + Gfx.triangulos + ", " + d / 1000000 + " ms; em " + (int) c.eu.x + " " + (int) c.eu.y + " " + (int) c.eu.z + " " + c.w.bioma(c.eu.bx(), c.eu.bz()).nome); if (!s.erros().isEmpty()) System.out.println("erros do servidor: " + s.erros()); i++; }
            else { System.out.println("? " + p); i++; }
        } catch (Exception e) { e.printStackTrace(); System.exit(1); }
    }
}
