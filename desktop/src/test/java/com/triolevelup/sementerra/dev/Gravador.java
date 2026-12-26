package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.triolevelup.sementerra.audio.Audio;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.render.Cena;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Grava o jogo quadro a quadro. O relógio só anda depois que o quadro foi guardado, então imagem e som saem lisos mesmo que
 * cada quadro demore. A imagem vai para o ffmpeg e o som, já misturado pelo jogo, para um arquivo .s16 (32 kHz, dois canais).
 */
final class Gravador {
    final int L, A, fps, total; int n; private final Process ff; private final Thread escreve; private volatile IOException falha; private final BlockingQueue<ByteBuffer> livres = new ArrayBlockingQueue<ByteBuffer>(3), cheios = new ArrayBlockingQueue<ByteBuffer>(3); private static final ByteBuffer FIM = ByteBuffer.allocate(0);
    private final OutputStream som; private final byte[] bs = new byte[2048]; private long amostras; private double soma; private final long ini = System.nanoTime();

    Gravador(String arq, int L, int A, int fps, int total) throws IOException {
        this.L = L; this.A = A; this.fps = fps; this.total = total; new File(arq).getAbsoluteFile().getParentFile().mkdirs();
        ff = new ProcessBuilder("ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgba", "-s", L + "x" + A, "-r", "" + fps, "-i", "-", "-vf", "vflip", "-c:v", "libx264", "-preset", "veryfast", "-crf", System.getProperty("crf", "14"), "-pix_fmt", "yuv420p", arq).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.INHERIT).start();
        for (int i = 0; i < 3; i++) livres.add(ByteBuffer.allocateDirect(L * A * 4).order(ByteOrder.nativeOrder())); final OutputStream o = ff.getOutputStream();
        escreve = new Thread("grava") { @Override public void run() { try { byte[] b = new byte[L * A * 4]; for (ByteBuffer q; (q = cheios.take()) != FIM; ) { q.rewind(); q.get(b); o.write(b); livres.add(q); } o.close(); } catch (IOException e) { falha = e; } catch (InterruptedException e) { return; } } }; escreve.start(); som = new BufferedOutputStream(new FileOutputStream(arq.replaceAll("\\.[a-z0-9]+$", "") + ".s16"), 1 << 16);
    }
    boolean cheio() { return n >= total; }

    /** O que acontece com hora marcada durante a gravação (contada em passos do mundo). */
    abstract static class Evento implements Runnable { final int em; Evento(double seg) { em = passos + 1 + (int) Math.round(seg * 20); agenda.add(this); } }
    private static int passos; private static final List<Evento> agenda = new java.util.concurrent.CopyOnWriteArrayList<Evento>();
    /** fogos:início,fim:x,y,z:largura:quantos — foguetes espalhados no tempo e no espaço, passando por todas as formas. */
    static void fogos(final GameServer s, String[] v) {
        double[] T = par(v[1]); final double[] c = nums(v[2]); double larg = Double.parseDouble(v[3]); int n = Integer.parseInt(v[4]); final com.triolevelup.sementerra.util.Rng r = new com.triolevelup.sementerra.util.Rng(11); double ant = 0;
        for (int i = 0; i < n; i++) { double q; do q = (r.nextFloat() - 0.5) * larg; while (Math.abs(q - ant) < larg * 0.22); ant = q; final double X = c[0] + q, Z = c[2] + (r.nextFloat() - 0.5) * larg * 0.3; final int forma = i % 8, sobe = 20 + r.nextInt(12); new Evento(T[0] + (T[1] - T[0]) * (n < 2 ? 0 : i / (double) (n - 1))) { @Override public void run() { com.triolevelup.sementerra.entity.Projetil.foguete(s.jogadores.get(0).w, X, c[1], Z, forma, r).vidaP = sobe; } }; }
    }

    /** Um passo do mundo, esperando terminar: o tempo do servidor fica preso ao do vídeo. */
    static void passo(final GameServer s) {
        final CountDownLatch f = new CountDownLatch(1); s.tarefas.add(new Runnable() { @Override public void run() { try { passos++; for (int i = agenda.size() - 1; i >= 0; i--) if (agenda.get(i).em <= passos) agenda.remove(i).run(); s.passo(); } finally { f.countDown(); } } }); try { if (!f.await(20, TimeUnit.SECONDS)) throw new IllegalStateException("o servidor não respondeu"); } catch (InterruptedException e) { throw new IllegalStateException(e); }
    }
    void antes(GameServer s) { soma += 1.0 / fps; while (soma >= 0.05 - 1e-9) { soma -= 0.05; if (s != null) passo(s); } }

    void quadro(Audio a, Cena c) {
        try {
            if (falha != null) throw falha; ByteBuffer b = livres.poll(30, TimeUnit.SECONDS); if (b == null) throw new IOException("ffmpeg parado"); b.rewind(); Gdx.gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1); Gdx.gl.glReadPixels(0, 0, L, A, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, b); cheios.put(b); n++; if (c.guia != null) ouvido(a, c);
            while (amostras < n * 32000L / fps) { short[] s = (short[]) BLOCO.invoke(a); for (int i = 0; i < s.length; i++) { bs[i * 2] = (byte) s[i]; bs[i * 2 + 1] = (byte) (s[i] >> 8); } som.write(bs, 0, s.length * 2); amostras += s.length / 2; }
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    void fim(String nome) { try { cheios.put(FIM); escreve.join(60000); ff.waitFor(); som.close(); System.out.printf(java.util.Locale.ROOT, "gravado %s: %d quadros em %.1f s%n", nome, n, (System.nanoTime() - ini) / 1e9); } catch (Exception e) { throw new IllegalStateException(e); } }

    // ------------------------------------------------------------------ ouvido na câmera
    private static final Method BLOCO, POSICIONA; private static final Field LX, LY, LZ, LYAW, VOZES, MUNDO;
    static { try { BLOCO = Audio.class.getDeclaredMethod("bloco"); BLOCO.setAccessible(true); LX = campo("lx"); LY = campo("ly"); LZ = campo("lz"); LYAW = campo("lyaw"); VOZES = campo("vozes"); Class<?> v = Class.forName("com.triolevelup.sementerra.audio.Audio$Voz"); POSICIONA = Audio.class.getDeclaredMethod("posiciona", v); POSICIONA.setAccessible(true); MUNDO = v.getDeclaredField("mundo"); MUNDO.setAccessible(true); } catch (Exception e) { throw new ExceptionInInitializerError(e); } }
    private static Field campo(String n) throws NoSuchFieldException { Field f = Audio.class.getDeclaredField(n); f.setAccessible(true); return f; }
    private static void ouvido(Audio a, Cena c) throws Exception { LX.setDouble(a, c.cx); LY.setDouble(a, c.cy); LZ.setDouble(a, c.cz); LYAW.setFloat(a, c.yaw * Mth.RAD); List<?> l = (List<?>) VOZES.get(a); synchronized (l) { for (Object v : l) if (MUNDO.getBoolean(v)) POSICIONA.invoke(a, v); } }

    // ------------------------------------------------------------------ câmeras
    interface Tempo { double agora(); }
    static double[] nums(String s) { String[] q = s.split(","); double[] r = new double[q.length]; for (int i = 0; i < r.length; i++) r[i] = Double.parseDouble(q[i]); return r; }
    private static double[] par(String s) { double[] q = nums(s); return q.length > 1 ? q : new double[]{q[0], q[0]}; }
    /** cam:segundos:x,y,z,yaw,pitch:x,y,z,yaw,pitch… — passa pelos pontos numa curva suave. Com camS, começa e termina devagar. */
    static Cena.Guia trilho(final Tempo r, String[] v) {
        final double t0 = r.agora(), T = Double.parseDouble(v[1]); final boolean suave = v[0].endsWith("S"); final double[][] p = new double[v.length - 2][]; for (int i = 0; i < p.length; i++) p[i] = nums(v[i + 2]);
        return new Cena.Guia() { @Override public void em(Cliente c, float alfa, double[] o) {
            double s = Math.max(0, Math.min(1, (r.agora() - t0) / T)); if (suave) s = s * s * (3 - 2 * s); int m = p.length - 1; if (m == 0) { System.arraycopy(p[0], 0, o, 0, 5); return; } double q = s * m; int k = Math.min(m - 1, (int) q); double u = q - k; double[] a = p[Math.max(0, k - 1)], b = p[k], d = p[k + 1], e = p[Math.min(m, k + 2)];
            for (int i = 0; i < 5; i++) { double A = k == 0 ? 2 * b[i] - d[i] : a[i], E = k == m - 1 ? 2 * d[i] - b[i] : e[i]; o[i] = 0.5 * (2 * b[i] + (d[i] - A) * u + (2 * A - 5 * b[i] + 4 * d[i] - E) * u * u + (3 * b[i] - A - 3 * d[i] + E) * u * u * u); }
        } };
    }
    /** orbita:segundos:x,y,z:raio0,raio1:ang0,ang1:alt0,alt1 — gira em volta de um lugar, olhando para ele. */
    static Cena.Guia orbita(final Tempo r, String[] v) {
        final double t0 = r.agora(), T = Double.parseDouble(v[1]); final double[] c = nums(v[2]), R = par(v[3]), G = par(v[4]), H = par(v[5]);
        return new Cena.Guia() { @Override public void em(Cliente k, float alfa, double[] o) { double s = Math.max(0, Math.min(1, (r.agora() - t0) / T)); mira(o, c[0], c[1], c[2], R[0] + (R[1] - R[0]) * s, G[0] + (G[1] - G[0]) * s, H[0] + (H[1] - H[0]) * s); } };
    }
    private static void mira(double[] o, double x, double y, double z, double raio, double ang, double alt) { double g = Math.toRadians(ang), X = -Math.sin(g) * raio, Z = Math.cos(g) * raio; o[0] = x + X; o[1] = y + alt; o[2] = z + Z; o[3] = ang; o[4] = Math.toDegrees(Math.atan2(alt, raio)); }
    /** segue:segundos:raio0,raio1:ang0,ang1:alt0,alt1:altura da mira:quem — anda junto com alguém (eu, chefe, jogador:Nome ou bicho:nome). Ângulo 0 é atrás; com quem começando por @, o ângulo não gira junto. */
    static Cena.Guia segue(final Tempo r, String[] v) {
        final double t0 = r.agora(), T = Double.parseDouble(v[1]); final double[] R = par(v[2]), G = par(v[3]), H = par(v[4]); final double dy = v.length > 5 ? Double.parseDouble(v[5]) : 1.2; String q = v.length > 6 ? v[6] : "eu"; final boolean fixo = q.startsWith("@"); final String quem = fixo ? q.substring(1) : q, nome = v.length > 7 ? v[7] : "";
        return new Cena.Guia() { double gy = Double.NaN, ut = t0, X, Y = Double.NaN, Z; Entity alvo; @Override public void em(Cliente c, float alfa, double[] o) {
            double ag = r.agora(), s = Math.max(0, Math.min(1, (ag - t0) / T)), d = Math.max(0, Math.min(0.2, ag - ut)); ut = ag; if (alvo == null || alvo.morta) { Entity a = acha(c, quem, nome); if (a != null) alvo = a; } if (alvo == null) return; Entity e = alvo == c.eu && c.eu.montaria != null ? c.eu.montaria : alvo;
            double x = e.px + (e.x - e.px) * alfa, y = e.py + (e.y - e.py) * alfa, z = e.pz + (e.z - e.pz) * alfa, yw = e.pyaw + Mth.wrap(e.yaw - e.pyaw) * alfa, k = 1 - Math.exp(-d * 9); if (Double.isNaN(gy)) { gy = yw; Y = y; } gy += Mth.wrap((float) (yw - gy)) * (1 - Math.exp(-d * 4)); Y += (y - Y) * k; X = x; Z = z;
            double raio = R[0] + (R[1] - R[0]) * s, ang = G[0] + (G[1] - G[0]) * s + (fixo ? 0 : gy), alt = H[0] + (H[1] - H[0]) * s; mira(o, X, Y + dy, Z, raio, ang, alt); double ax = o[0] - X, ay = o[1] - Y - dy, az = o[2] - Z, D = Math.sqrt(ax * ax + ay * ay + az * az); World.Raio q = c.w.raio(X, Y + dy, Z, ax / D, ay / D, az / D, D, false); if (q != null && c.w.bloco(q.x, q.y, q.z).solido && q.dist < D) { double f = Math.max(0.3, (q.dist - 0.3) / D); o[0] = X + ax * f; o[1] = Y + dy + ay * f; o[2] = Z + az * f; }
        } };
    }
    private static Entity acha(Cliente c, String quem, String nome) {
        if (quem.equals("eu")) return c.eu; if (quem.equals("ator")) { for (Entity e : c.w.entidades) if (e.eid == Desfile.ator) return e; return null; } Entity m = null; double md = 1e18; for (Entity e : c.w.entidades) { if (quem.equals("chefe") ? !(e instanceof Mob && ((Mob) e).ehChefe()) : quem.equals("jogador") ? !(e instanceof Player && e != c.eu && ((Player) e).nick.equals(nome)) : !(e instanceof Mob && ((Mob) e).esp.key.equals(nome))) continue; double d = e.dist2(c.eu); if (d < md) { md = d; m = e; } } return m;
    }
}
