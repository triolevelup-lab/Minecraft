package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.Plataforma;
import com.triolevelup.sementerra.ui.Telas;
import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * Joga sozinho seguindo um roteiro e fotografa as telas. Uso: Filma LxA pc|celular pasta passos...
 * Vídeo: grava:arq.mp4:quadros começa a gravar com um relógio que só anda de quadro em quadro; corta espera completar os quadros. Câmeras: cam, camS, orbita e segue (veja Gravador), livre desliga.
 * titulo | mundo | espera:s | clica:texto | relampago:texto (aperta e solta no mesmo quadro) | toca:x:y | arrasta:x0:y0:x1:y1 | tecla:E | segura:W:s | olha:dx:dy | digita:texto | cmd:/... | foto:arq | lista | minimiza (vai para o segundo plano e volta) | fim
 */
public final class Filma extends Jogo {
    static String[] a; static int L, A; int i = 3; double fimPasso = -1; long t0 = System.nanoTime(); final HashSet<Integer> teclas = new HashSet<Integer>(); int mx = 100, my = 100, ddx, ddy; boolean botao; int fase; double passoIni, esperaTela; long med0, medN, medD, medT;
    Filma(Plataforma p) { super(p); }
    public static void main(String[] q) throws Exception {
        a = q; L = Integer.parseInt(q[0].split("x")[0]); A = Integer.parseInt(q[0].split("x")[1]); final boolean cel = q[1].equals("celular"); final File f = new File(q[2]); f.mkdirs();
        Plataforma p = new Plataforma() { public File pasta() { return f; } public String controle(float[] e, boolean[] b) { return lerPad(e, b); } public boolean celular() { return cel; } public void ouvirRede(boolean v) {} public void teclado(boolean v) {} public void vibrar(int ms) {} public String aparelho() { return System.getProperty("nome", "Tester"); } };
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration(); c.setTitle("filma"); c.setWindowedMode(L, A); c.setBackBufferConfig(8, 8, 8, 8, 24, 0, Integer.getInteger("msaa", 0)); c.useVsync(false); c.setForegroundFPS(0); if (System.getProperty("som") == null) c.disableAudio(true); new Lwjgl3Application(new Filma(p), c); System.exit(0);
    }
    @Override public void create() {
        final Input real = Gdx.input; Gdx.input = (Input) Proxy.newProxyInstance(Filma.class.getClassLoader(), new Class<?>[]{Input.class}, new InvocationHandler() { @Override public Object invoke(Object o, Method m, Object[] v) throws Throwable {
            String n = m.getName(); if (n.equals("getX")) return mx; if (n.equals("getY")) return my; if (n.equals("getDeltaX")) { int d = ddx; ddx = 0; return d; } if (n.equals("getDeltaY")) { int d = ddy; ddy = 0; return d; } if (n.equals("isTouched")) return botao; if (n.equals("isButtonPressed")) return botao && (Integer) v[0] == 0; if (n.equals("isKeyPressed")) return teclas.contains((Integer) v[0]); if (n.startsWith("setCursor")) return null; try { return m.invoke(real, v); } catch (InvocationTargetException e) { throw e.getCause(); } } });
        super.create(); op.sombras = Integer.getInteger("sombras", 0); op.automatico = Boolean.getBoolean("alivio"); aplicar();
    }
    /** Conta quem está por perto e para onde vai. */
    private void perto(double raio) {
        com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(0); StringBuilder b = new StringBuilder("perto de " + p.bx() + " " + p.by() + " " + p.bz() + " hora " + p.w.hora + ":"); for (com.triolevelup.sementerra.entity.Entity e : new ArrayList<com.triolevelup.sementerra.entity.Entity>(p.w.entidades)) { if (!(e instanceof com.triolevelup.sementerra.entity.Mob) || e.dist2(p) > raio * raio) continue; com.triolevelup.sementerra.entity.Mob m = (com.triolevelup.sementerra.entity.Mob) e; String d = ""; try { double[] v = new double[3]; for (int i = 0; i < 3; i++) { java.lang.reflect.Field f = com.triolevelup.sementerra.entity.Mob.class.getDeclaredField("dest" + "XYZ".charAt(i)); f.setAccessible(true); v[i] = f.getDouble(m); } java.lang.reflect.Field f = com.triolevelup.sementerra.entity.Mob.class.getDeclaredField("temDest"); f.setAccessible(true); if (f.getBoolean(m)) d = String.format(java.util.Locale.ROOT, " vai a %.1f %.1f %.1f", v[0], v[1], v[2]); } catch (ReflectiveOperationException x) { d = " ?"; }
            b.append(String.format(java.util.Locale.ROOT, "%n  %s%s a %.1f (%.1f %.1f %.1f) casa %d %d %d r%d%s", m.esp.key, m.dna != 0 ? "*" : "", Math.sqrt(e.dist2(p)), e.x, e.y, e.z, m.casaX, m.casaY, m.casaZ, m.raioCasa, d)); }
        System.out.println(b);
    }
    static int tecla(String s) { return s.equals("ESC") ? Input.Keys.ESCAPE : s.equals("ENTER") ? Input.Keys.ENTER : Input.Keys.valueOf(s); }
    void aperta(int x, int y) { mx = x; my = y; botao = true; touchDown(x, y, 0, 0); } void solta() { botao = false; touchUp(mx, my, 0, 0); }
    // ------------------------------------------------------------------ briga de verdade: mira no inimigo mais perto, chega junto e golpeia
    private double golpe = -1, olhou;
    private boolean luta(String quem, double t) {
        com.triolevelup.sementerra.entity.Player e = cli.eu; com.triolevelup.sementerra.entity.Mob m = null; double md = 900; for (com.triolevelup.sementerra.entity.Entity x : cli.w.entidades) { if (!(x instanceof com.triolevelup.sementerra.entity.Mob) || x.morta) continue; com.triolevelup.sementerra.entity.Mob b = (com.triolevelup.sementerra.entity.Mob) x; if (b.vida <= 0 || (quem.isEmpty() ? b.indole != com.triolevelup.sementerra.entity.Species.HOSTIL : !b.esp.key.equals(quem))) continue; double d = b.dist2(e); if (d < md) { md = d; m = b; } }
        double dt = Math.max(0, Math.min(0.1, t - olhou)); olhou = t; if (golpe >= 0 && t - golpe > 0.12 && botao) solta(); if (m == null) { if (teclas.remove(Input.Keys.W)) keyUp(Input.Keys.W); return false; }
        double dx = m.x - e.x, dz = m.z - e.z, h = Math.sqrt(dx * dx + dz * dz), dy = m.y + m.alt * 0.55 - e.y - e.olhos(); float Y = (float) Math.toDegrees(Math.atan2(dx, -dz)), P = (float) -Math.toDegrees(Math.atan2(dy, h)); float k = (float) (1 - Math.exp(-dt * 10)); float dY = com.triolevelup.sementerra.util.Mth.wrap(Y - e.yaw); e.yaw += dY * k; e.pitch += (P - e.pitch) * k;
        double perto = h - m.larg / 2; if (perto > 2.3) { if (teclas.add(Input.Keys.W)) keyDown(Input.Keys.W); } else if (teclas.remove(Input.Keys.W)) keyUp(Input.Keys.W); if (perto < 3.4 && Math.abs(dY) < 14 && t - golpe > 0.62) { golpe = t; aperta(L / 2, A / 2); } return false;
    }
    // ------------------------------------------------------------------ jogador bagunceiro
    private Bagunca bag; int meioX() { return L / 2; } int meioY() { return A / 2; } int largura() { return L; } int altura() { return A; } void semToque() { solta(); } void rato(int x, int y) { mx = x; my = y; }
    void clicaEm(String nome) { if (ui.registro != null) for (Object[] z : ui.registro) if (((String) z[0]).replaceAll("§.", "").startsWith(nome)) { aperta((int) ((Float) z[1] * p.E), (int) ((Float) z[2] * p.E)); return; } }
    static boolean pad; static final float[] padE = new float[6]; static final boolean[] padB = new boolean[16]; private static final String[] NB = {"A", "B", "X", "Y", "LB", "RB", "VOLTA", "INICIO", "L3", "R3", "CIMA", "DIR", "BAIXO", "ESQ", "LT", "RT"};
    static int botao(String s) { for (int i = 0; i < NB.length; i++) if (NB[i].equals(s)) return i; throw new IllegalArgumentException(s); }
    static String lerPad(float[] e, boolean[] b) { if (!pad) return null; System.arraycopy(padE, 0, e, 0, 6); System.arraycopy(padB, 0, b, 0, 14); if (padB[14]) e[4] = 1; if (padB[15]) e[5] = 1; return "Controle de teste"; }
    // ------------------------------------------------------------------ vídeo
    Par par; Turma turma; Gravador rec; private long falso = -1, desvio; static final int FPS = Integer.getInteger("fps", 30);
    @Override protected long agora() { return falso >= 0 ? falso : System.nanoTime() + desvio; }
    private void comecar(String arq, int n) { try { rec = new Gravador(arq, L, A, FPS, n); } catch (java.io.IOException e) { throw new IllegalStateException(e); } falso = System.nanoTime() + desvio; if (srv != null) srv.manual = true; op.musica = 0; audio.volumes(op); audio.pausar(true); try { Thread.sleep(80); } catch (InterruptedException e) { return; } }
    private void parar() { rec.fim(a[i]); rec = null; desvio = falso - System.nanoTime(); falso = -1; if (srv != null) srv.manual = false; audio.pausar(false); }
    /** Dedo de gente (veja Dedao): o relógio e o servidor andam quanto ele mandar. */
    private Dedao dedao; private long sobra;
    void proximo() { i++; fase = 0; passoIni = relogio; }
    @Override public void render() {
        if (dedao != null) { long n = (long) (dedao.quadroMs() * 1e6); falso += n; sobra += n; if (srv != null) while (sobra >= 50000000L) { sobra -= 50000000L; srv.turbo++; } dedao.avisar(); } boolean gravando = rec != null && !rec.cheio(); if (rec != null) { falso += 1000000000L / FPS; rec.antes(srv); } if (gravando && par != null) par.antes(); if (turma != null) turma.quadro(agora() / 1e9); super.render(); if (gravando) { rec.quadro(audio, cena); if (par != null) par.depois(); } if (ui != null && ui.registro == null) ui.registro = new ArrayList<Object[]>(); if ((System.nanoTime() - t0) / 1e9 > Double.parseDouble(System.getProperty("limite", "110"))) { System.out.println("tempo esgotado em " + a[i]); System.exit(2); } if (i >= a.length) { Gdx.app.exit(); return; }
        Dedao.cobertos(this);
        for (int de = -1; i < a.length && i != de && (de < 0 || a[de].matches("(grava|cam|camS|orbita|segue|livre|campo|visao):?.*")); ) { de = i; executa(); }
    }
    /** Um passo do roteiro. */
    private void executa() {
        String s = a[i]; String[] q = s.split(":", 2), v = s.split(":"); String arg = q.length > 1 ? q[1] : ""; double t = relogio - passoIni; fase++;
        if (q[0].equals("titulo")) { if (tela() instanceof Telas.Titulo && (!arg.isEmpty() || cli == null || cli.w != null && cli.carregado(4) >= 1 && cena.pendentes() < 5) && (t > 1.5 || !arg.isEmpty())) { System.out.println("titulo em " + (System.nanoTime() - t0) / 1000000 + " ms"); proximo(); } }
        else if (q[0].equals("perde")) { com.badlogic.gdx.graphics.GL20 g = Gdx.gl20; for (int k = 1; k < 6000; k++) { g.glDeleteTexture(k); g.glDeleteBuffer(k); g.glDeleteFramebuffer(k); g.glDeleteRenderbuffer(k); } g.glUseProgram(0); for (int k = 1; k < 400; k++) if (g.glIsProgram(k)) g.glDeleteProgram(k); com.badlogic.gdx.graphics.glutils.ShaderProgram.invalidateAllShaderPrograms(Gdx.app); if (!arg.equals("cru")) { pause(); resume(); } System.out.println("contexto de vídeo apagado"); proximo(); }
        else if (q[0].equals("mundo")) { if (jogando() && !(tela() instanceof Telas.Carregando)) { System.out.println("mundo em " + (System.nanoTime() - t0) / 1000000 + " ms"); proximo(); } }
        else if (q[0].equals("novo")) { op.visto = true; op.fundoVivo = false; int m = Integer.parseInt(v[1]); try { abrirMundo(com.triolevelup.sementerra.server.GameServer.criar(mundos(), System.getProperty("mundo", "Teste").replace('_', ' '), Long.parseLong(v[2]), m == 1 ? 1 : m == 3 ? 2 : 0, m == 2, m == 4, 2, true), v.length > 3); } catch (Exception e) { e.printStackTrace(); System.exit(1); } proximo(); }
        else if (q[0].equals("pronto")) { cena.naEspera = true; if (cli != null && cli.w != null && cli.carregado(Integer.parseInt(arg)) >= 1 && cena.pendentes() < 3 && t > 0.6) { cena.naEspera = false; if (System.getProperty("tempos") != null) System.out.printf("pronto em %.1f s%n", t); proximo(); } }
        else if (q[0].equals("espera")) { if (t >= Double.parseDouble(arg)) proximo(); }
        else if (q[0].equals("clica") || q[0].equals("relampago")) { if (fase == 1) { Object[] o = null; for (Object[] z : ui.registro) if (((String) z[0]).replaceAll("§.", "").startsWith(arg)) { o = z; break; } if (o == null) { System.out.println("não achei " + arg); lista(); System.exit(3); } aperta((int) ((Float) o[1] * p.E), (int) ((Float) o[2] * p.E)); if (q[0].equals("relampago")) solta(); } else if (fase == 4 && botao) solta(); else if (fase == 7) proximo(); }
        else if (q[0].equals("toca")) { if (fase == 1) aperta((int) (Double.parseDouble(v[1]) * L), (int) (Double.parseDouble(v[2]) * A)); else if (fase == (v.length > 3 ? Integer.parseInt(v[3]) : 4)) solta(); else if (!botao && fase > 6) proximo(); }
        else if (q[0].equals("mouse")) { mx = (int) (Double.parseDouble(v[1]) * L); my = (int) (Double.parseDouble(v[2]) * A); proximo(); }
        else if (q[0].equals("arrasta")) { double f = Math.min(1, fase / 12.0); int X = (int) ((Double.parseDouble(v[1]) + (Double.parseDouble(v[3]) - Double.parseDouble(v[1])) * f) * L), Y = (int) ((Double.parseDouble(v[2]) + (Double.parseDouble(v[4]) - Double.parseDouble(v[2])) * f) * A); if (fase == 1) aperta(X, Y); else { mx = X; my = Y; touchDragged(X, Y, 0); } if (fase == 12 && v.length < 6) solta(); if (fase > 15) proximo(); }
        else if (q[0].equals("gente")) { int n = 0; if (cli != null && cli.w != null) for (com.triolevelup.sementerra.entity.Entity e : cli.w.entidades) if (e instanceof com.triolevelup.sementerra.entity.Player) n++; if (n >= Integer.parseInt(arg)) { System.out.println("gente em " + (System.nanoTime() - t0) / 1000000 + " ms"); proximo(); } }
        else if (q[0].equals("visto")) { op.visto = true; op.fundoVivo = false; proximo(); }
        else if (q[0].equals("solta")) { solta(); proximo(); }
        else if (q[0].equals("perto")) { perto(Double.parseDouble(q[1])); proximo(); }
        else if (q[0].equals("dorme")) { srv.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(0); for (com.triolevelup.sementerra.entity.Entity e : new ArrayList<com.triolevelup.sementerra.entity.Entity>(p.w.entidades)) if (e instanceof com.triolevelup.sementerra.entity.Mob) e.morta = true; p.deitar(p.bx(), p.by(), p.bz(), false); } }); proximo(); }
        else if (q[0].equals("tecla")) { keyDown(tecla(arg)); keyUp(tecla(arg)); proximo(); }
        else if (q[0].equals("segura")) { boolean fim = t >= Double.parseDouble(v[2]); for (String n : v[1].split("\\+")) { int k = tecla(n); if (fase == 1) { teclas.add(k); keyDown(k); } if (fim) { teclas.remove(k); keyUp(k); } } if (fim) proximo(); }
        else if (q[0].equals("bate")) { if (fase == 1) aperta(L / 2, A / 2); if (t >= Double.parseDouble(arg)) { solta(); proximo(); } }
        else if (q[0].equals("usa")) { touchDown(L / 2, A / 2, 0, 1); touchUp(L / 2, A / 2, 0, 1); proximo(); }
        else if (q[0].equals("cena")) { Cenas.pedir(srv, cli, arg); proximo(); }
        else if (q[0].equals("abre")) { if (fase == 1) { Cenas.abrir(srv, v[1], v.length > 2 ? Integer.parseInt(v[2]) : 0, 0); esperaTela = 0; } if (t > 0.4 && esperaTela == 0) { esperaTela = 1; Cenas.abrir(srv, v[1], 0, 1); } if (t > 0.9) proximo(); }
        else if (q[0].equals("telas")) { // telas:pasta:parte:de — abre a tela de cada máquina e fotografa só o painel
            java.util.List<String> l = Cenas.comTela(); if (v.length > 4) l.retainAll(java.util.Arrays.asList(v[4].split(","))); int parte = Integer.parseInt(v[2]), de = Integer.parseInt(v[3]), k = (fase - 1) / 30, f = (fase - 1) % 30; int n = parte + k * de; if (n >= l.size()) { proximo(); return; } if (f == 0) { Cenas.abrir(srv, l.get(n), 0, 0); esperaTela = t; } else if (f == 3 && t - esperaTela < 0.3) fase--; else if (f == 4) Cenas.abrir(srv, l.get(n), 0, 1);
            else if (f == 5) esperaTela = t; else if (f == 6 && tela() == null && t - esperaTela < 3) fase--; else if (f == 7) esperaTela = t; else if (f == 8 && t - esperaTela < 0.15) fase--; else if (f == 20) { int W = (int) (320 * p.E), H = (int) (200 * p.E); W = Math.min(W, L); H = Math.min(H, A); Pixmap m = Pixmap.createFromFrameBuffer((L - W) / 2, (A - H) / 2, W, H); java.nio.ByteBuffer b = m.getPixels(); for (int z = 3; z < W * H * 4; z += 4) b.put(z, (byte) 255); PixmapIO.writePNG(new FileHandle(new File(v[1], l.get(n) + ".png")), m, 6, true); m.dispose(); if (tela() == null) System.out.println("sem tela: " + l.get(n)); }
            else if (f == 22 && tela() != null) { keyDown(Input.Keys.ESCAPE); keyUp(Input.Keys.ESCAPE); } }
        else if (q[0].equals("olha")) { cli.eu.yaw = cli.eu.pyaw = Float.parseFloat(v[1]); cli.eu.pitch = cli.eu.ppitch = Float.parseFloat(v[2]); proximo(); }
        else if (q[0].equals("digita")) { for (char c : arg.toCharArray()) keyTyped(c); proximo(); }
        else if (q[0].equals("cmd")) { cli.falar(arg); proximo(); }
        else if (q[0].equals("minimiza")) { long a = System.nanoTime(); pause(); System.out.println("foi para o segundo plano e guardou em " + (System.nanoTime() - a) / 1000000 + " ms"); resume(); proximo(); }
        else if (q[0].equals("horizonte")) { op.horizonte = Integer.parseInt(arg); aplicar(); proximo(); }
        else if (q[0].equals("sombras")) { op.sombras = Integer.parseInt(arg); aplicar(); proximo(); }
        else if (q[0].equals("dist")) { op.dist = Integer.parseInt(arg); aplicar(); proximo(); }
        else if (q[0].equals("medir")) { if (fase == 1) { med0 = System.nanoTime(); medN = 0; medD = medT = 0; } medN++; medD += com.triolevelup.sementerra.render.Gfx.desenhos; medT += com.triolevelup.sementerra.render.Gfx.triangulos; if (t >= Double.parseDouble(arg)) { System.gc(); Runtime r = Runtime.getRuntime(); System.out.printf(java.util.Locale.ROOT, "%.1f qps, %d desenhos, %d mil triangulos, %s, memoria %d MB%n", medN * 1e9 / (System.nanoTime() - med0), medD / medN, medT / medN / 1000, cena.longe(), r.totalMemory() - r.freeMemory() >> 20); proximo(); } }
        else if (q[0].equals("pad")) { if (fase == 1) { pad = true; padB[botao(v[1])] = true; } if (t >= (v.length > 2 ? Double.parseDouble(v[2]) : 0.08) && fase > 2) { padB[botao(v[1])] = false; if (fase > 5) proximo(); } }
        else if (q[0].equals("eixo")) { if (fase == 1) { pad = true; for (int k = 0; k < 6; k++) padE[k] = v.length > k + 2 ? Float.parseFloat(v[k + 2]) : 0; } if (t >= Double.parseDouble(v[1])) { java.util.Arrays.fill(padE, 0); proximo(); } }
        else if (q[0].equals("veste")) { final String[] z = v; srv.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(z.length > 3 ? Integer.parseInt(z[3]) : 0); String[] pk = {"botas", "calca", "peitoral", "elmo"}; for (int k = 0; k < 4; k++) p.armadura[k] = z[1].isEmpty() ? null : com.triolevelup.sementerra.item.ItemStack.of(pk[k] + "_" + z[1]); if (z.length > 2) { p.inv.set(0, z[2].isEmpty() ? null : com.triolevelup.sementerra.item.ItemStack.of(z[2])); p.mao = 0; } } }); proximo(); }
        else if (q[0].equals("dirige")) { final String[] z = v; srv.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(0); double[] c = Gravador.nums(z[2]); com.triolevelup.sementerra.auto.Veiculos.criar(p.w, z[1], c[0], c[1], c[2], Float.parseFloat(z[3])); } }); proximo(); }
        else if (q[0].equals("monta")) { srv.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(0); com.triolevelup.sementerra.entity.Entity m = null; for (com.triolevelup.sementerra.entity.Entity x : p.w.entidades) if ((x instanceof com.triolevelup.sementerra.entity.Veiculo || x instanceof com.triolevelup.sementerra.entity.Carrinho) && !x.morta && (m == null || x.dist2(p) < m.dist2(p))) m = x; if (m != null) m.interagir(p); } }); proximo(); }
        else if (q[0].equals("voa")) { final double alt = Double.parseDouble(v[1]); final float vel = Float.parseFloat(v[2]); srv.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.entity.Entity m = srv.jogadores.get(0).montaria; if (m instanceof com.triolevelup.sementerra.entity.Veiculo) { m.pos(m.x, alt, m.z); ((com.triolevelup.sementerra.entity.Veiculo) m).vel = vel; ((com.triolevelup.sementerra.entity.Veiculo) m).voando = true; m.vy = 0.1; } } }); proximo(); }
        else if (q[0].equals("bagunca")) { if (fase == 1) bag = new Bagunca(this, Integer.parseInt(v[1]), Integer.parseInt(v[2]), Integer.parseInt(v[3]), Long.parseLong(v[4])); if (v.length > 5 ? bag.quadroTelas() : bag.quadro()) { if (rec != null) parar(); proximo(); } }
        else if (q[0].equals("dedao")) { if (fase == 1) { falso = System.nanoTime() + desvio; if (srv != null) srv.manual = true; dedao = new Dedao(this, Integer.parseInt(v[1]), Long.parseLong(v[2])); } else if (dedao.quadro()) { dedao = null; desvio = falso - System.nanoTime(); falso = -1; if (srv != null) srv.manual = false; proximo(); } }
        else if (q[0].equals("projeteis")) { final int elem = Integer.parseInt(arg); srv.tarefas.add(new Runnable() { @Override public void run() { // um de cada tipo, sem item dentro, numa grade à frente do jogador
            com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(0); double g = Math.toRadians(p.yaw), fx = Math.sin(g), fz = -Math.cos(g); for (int k = 0; k <= com.triolevelup.sementerra.entity.Projetil.FOGUETE; k++) { com.triolevelup.sementerra.entity.Projetil j = new com.triolevelup.sementerra.entity.Projetil(); j.w = p.w; j.qual = k; j.elem = elem; j.vidaP = 200; double d = (k % 7 - 3) * 1.3; j.pos(p.x + fx * 6 - fz * d, p.y + 0.5 + k / 7 * 1.1, p.z + fz * 6 + fx * d); j.vy = 0.12; p.w.nascer(j); } } }); proximo(); }
        else if (q[0].equals("fogos")) { Gravador.fogos(srv, v); proximo(); }
        else if (q[0].equals("par")) { par = new Par(v); proximo(); }
        else if (q[0].equals("carona")) { srv.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.server.ServerPlayer p = srv.jogadores.get(0); if (p.montaria != null) for (com.triolevelup.sementerra.server.ServerPlayer o : srv.jogadores) if (o != p) p.montaria.interagir(o); } }); proximo(); }
        else if (q[0].equals("turma")) { turma = new Turma(srv, v); proximo(); }
        else if (q[0].equals("desfile")) { Desfile.pedir(srv, v); proximo(); }
        else if (q[0].equals("luta")) { if (luta(v.length > 2 ? v[2] : "", t) || t >= Double.parseDouble(v[1])) { solta(); if (teclas.remove(Input.Keys.W)) keyUp(Input.Keys.W); golpe = -1; proximo(); } }
        else if (q[0].equals("visao")) { cena.visao = Integer.parseInt(arg); proximo(); }
        else if (q[0].equals("grava")) { if (fase == 1) comecar(v[1], Math.max(1, (int) Math.round(Integer.parseInt(v[2]) * FPS / 30.0))); proximo(); }
        else if (q[0].equals("corta")) { if (rec.cheio()) { parar(); proximo(); } }
        else if (q[0].equals("cam") || q[0].equals("camS")) { cena.guia = Gravador.trilho(() -> relogio, v); proximo(); }
        else if (q[0].equals("orbita")) { cena.guia = Gravador.orbita(() -> relogio, v); proximo(); }
        else if (q[0].equals("segue")) { cena.guia = Gravador.segue(() -> relogio, v); proximo(); }
        else if (q[0].equals("livre")) { cena.guia = null; proximo(); }
        else if (q[0].equals("campo")) { cena.campo = Float.parseFloat(arg); proximo(); }
        else if (q[0].equals("horizonteok")) { cena.naEspera = true; if (!cena.longe().contains("faltam") && t > 0.5 || !arg.isEmpty() && t > Double.parseDouble(arg)) { cena.naEspera = false; if (System.getProperty("tempos") != null) System.out.printf("horizonte em %.1f s%n", t); proximo(); } }
        else if (q[0].equals("lista")) { lista(); proximo(); }
        else if (q[0].equals("diz")) { System.out.println("tela=" + (tela() == null ? "nenhuma" : tela().getClass().getSimpleName()) + (cli != null && cli.w != null ? " pos=" + cli.eu.x + "," + cli.eu.y + "," + cli.eu.z + " vida=" + cli.eu.vida + " mao=" + (cli.eu.naMao() == null ? "-" : cli.eu.naMao().nome()) : "") + " qps=" + Gdx.graphics.getFramesPerSecond() + " E=" + p.E); proximo(); }
        else if (q[0].equals("foto")) { Pixmap m = Pixmap.createFromFrameBuffer(0, 0, L, A); java.nio.ByteBuffer b = m.getPixels(); for (int k = 3; k < L * A * 4; k += 4) b.put(k, (byte) 255); PixmapIO.writePNG(new FileHandle(new File(arg)), m, 6, true); m.dispose(); System.out.println("foto " + arg); proximo(); }
        else { System.out.println("? " + s); proximo(); }
    }
    void lista() { StringBuilder b = new StringBuilder(); for (Object[] z : ui.registro) b.append(z[0]).append(" | "); System.out.println(b); }
}
