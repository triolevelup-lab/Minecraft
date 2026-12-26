package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.Swords;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.render.Cena;
import com.triolevelup.sementerra.render.Gfx;
import com.triolevelup.sementerra.ui.Fonte;
import com.triolevelup.sementerra.ui.Pincel;
import com.triolevelup.sementerra.util.Mth;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Ilha de edição do trailer: corta no ritmo da música as tomadas feitas pelo Gravador e escreve os letreiros com o mesmo
 * desenhista 2D do jogo. Tudo é medido em compassos (122 batidas por minuto, 4 por compasso).
 * Uso: Ilha pasta-das-tomadas trilha.s16 saida.mp4|folha.jpg [compasso inicial] [compasso final] [um quadro a cada]
 */
public final class Ilha extends ApplicationAdapter {
    static final int L = 1920, A = 1080, FPS = 30, HZ = 32000; static final double BARRA = 4 * 60 / 122.0, FIM = 41.6; static File pasta, reserva; static String[] arg;
    static int quadro(double barra) { return (int) Math.round(barra * BARRA * FPS); }

    // ------------------------------------------------------------------ tomadas
    /** Um arquivo gravado, tocado quadro a quadro a partir do compasso b0. */
    static final class Tomada {
        final String nome; final double b0, b1; final int f0, f1, pula; final float ganho; int w, h, tex; double fps; private Process p; private DataInputStream in; private byte[] b; private ByteBuffer buf; private int lido = -1; private boolean acabou;
        Tomada(String nome, double b0, double b1, int pula, float ganho) { this.nome = nome; this.b0 = b0; this.b1 = b1; f0 = quadro(b0); f1 = quadro(b1); this.pula = pula; this.ganho = ganho; }
        File arq(String fim) { File f = new File(pasta, nome + fim); return f.exists() ? f : new File(reserva, nome + fim); }
        private void abrir() throws IOException {
            Process q = new ProcessBuilder("ffprobe", "-v", "error", "-select_streams", "v", "-show_entries", "stream=width,height,r_frame_rate", "-of", "csv=p=0", arq(".mp4").getPath()).start(); String[] d = new BufferedReader(new InputStreamReader(q.getInputStream())).readLine().split(","); w = Integer.parseInt(d[0]); h = Integer.parseInt(d[1]); String[] r = d[2].split("/"); fps = Double.parseDouble(r[0]) / Double.parseDouble(r[1]);
            p = new ProcessBuilder("ffmpeg", "-v", "quiet", "-i", arq(".mp4").getPath(), "-f", "rawvideo", "-pix_fmt", "rgba", "-").redirectError(ProcessBuilder.Redirect.INHERIT).start(); in = new DataInputStream(p.getInputStream()); b = new byte[w * h * 4]; buf = ByteBuffer.allocateDirect(b.length).order(ByteOrder.nativeOrder());
            GL20 gl = Gdx.gl20; tex = gl.glGenTexture(); gl.glBindTexture(GL20.GL_TEXTURE_2D, tex); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MIN_FILTER, GL20.GL_LINEAR); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_MAG_FILTER, GL20.GL_LINEAR); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_S, GL20.GL_CLAMP_TO_EDGE); gl.glTexParameteri(GL20.GL_TEXTURE_2D, GL20.GL_TEXTURE_WRAP_T, GL20.GL_CLAMP_TO_EDGE);
            gl.glTexImage2D(GL20.GL_TEXTURE_2D, 0, GL20.GL_RGBA, w, h, 0, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, null);
        }
        /** Deixa na textura a imagem do quadro n do vídeo final. */
        int em(int n) {
            try {
                if (p == null) abrir(); int alvo = (int) Math.floor((Math.max(0, n - f0) + pula) * fps / FPS + 1e-6); boolean novo = false; while (lido < alvo && !acabou) try { in.readFully(b); lido++; novo = true; } catch (EOFException e) { acabou = true; }
                if (novo) { buf.clear(); buf.put(b); buf.flip(); Gdx.gl20.glBindTexture(GL20.GL_TEXTURE_2D, tex); Gdx.gl20.glPixelStorei(GL20.GL_UNPACK_ALIGNMENT, 1); Gdx.gl20.glTexSubImage2D(GL20.GL_TEXTURE_2D, 0, 0, 0, w, h, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, buf); }
            } catch (IOException e) { throw new IllegalStateException(nome, e); } return tex;
        }
        void fechar() { if (p != null && tex != 0) { p.destroy(); Gdx.gl20.glDeleteTexture(tex); tex = 0; b = null; buf = null; } }
    }
    private static final List<Tomada> T = new ArrayList<Tomada>();
    private static Tomada toma(String nome, double b0, double b1, int pula, float ganho) { Tomada t = new Tomada(nome, b0, b1, pula, ganho); T.add(t); return t; }

    // ------------------------------------------------------------------ roteiro
    private Tomada m0, m1a, m1b, m2a, m2b;
    /** Texto grande de um bloco do vídeo. */
    private static final Object[][] TITULOS = {
        {4.0, 8.0, "35 BIOMAS", "e mais 25 nas outras dimensões", 0x8FE05A}, {8.0, 10.0, "VILAS DE 6 POVOS", "em 6 tamanhos: de acampamento a metrópole", 0xFFC857},
        {10.0, 11.25, "154 CRIATURAS", "todas animadas", 0x7FD8FF}, {11.25, 12.0, "E INFINITAS", "inventadas pela semente", 0xFF9AE0}, {12.0, 14.0, "10 CHEFES", "do folclore ao vazio", 0xFF7A4A}, {14.0, 16.0, "101 ESPADAS", "32 armaduras e 33 encantamentos", 0xFFE066},
        {16.0, 20.0, "8 AUTOMAÇÕES", "que trabalham juntas", 0xFFD24A}, {20.0, 23.0, "6 DIMENSÕES", "cada uma com seus bichos e blocos", 0xC79BFF}, {23.0, 24.0, "E UMA POR SEMENTE", "infinitas para descobrir", 0x7CFFD8}, {24.0, 28.0, "VOCÊ CONSTRÓI", "bloco por bloco, e sai dirigindo", 0xFFA64A},
        {28.0, 29.0, "MESMO WI-FI", "o mundo aparece sozinho na lista", 0x7FD8FF}, {29.0, 31.0, "PC E CELULAR JUNTOS", "o mesmo mundo, na mesma hora", 0x7FD8FF}, {31.0, 32.0, "CHAME A TURMA", "sem internet e sem cadastro", 0xFFC857}, {33.0, 34.0, "PARQUE SEMENTERRA", "um mundo pronto, com tudo funcionando", 0x8FE05A}};
    /** Etiqueta de cada tomada. */
    private static final Object[][] NOMES = {
        {4.0, 4.5, "Bosque de Ipês"}, {4.5, 5.0, "Recife de Corais"}, {5.0, 5.5, "Vale Vulcânico"}, {5.5, 6.0, "Campos de Lavanda"}, {6.0, 6.5, "Pantanal"}, {6.5, 7.0, "Mesa"}, {7.0, 7.5, "Picos Nevados"}, {7.5, 8.0, "Selva"},
        {12.0, 13.0, "Boitatá"}, {13.0, 14.0, "Dragão do Vazio"},
        {16.0, 16.5, "Rubrita"}, {16.5, 17.0, "Água e vento"}, {17.0, 17.5, "Eletricidade"}, {17.5, 18.0, "Vapor e fluidos"}, {18.0, 18.5, "Tubos"}, {18.5, 19.0, "Magia"}, {19.0, 19.5, "Lasers"}, {19.5, 20.0, "Robôs"},
        {20.0, 20.5, "Abismo Ígneo"}, {20.5, 21.0, "Vazio Estelar"}, {21.0, 21.5, "Crisália"}, {21.5, 22.0, "Micélia"}, {22.0, 22.5, "Engrenária"}, {22.5, 23.0, "Oníria"}, {23.0, 23.5, "#4242"}, {23.5, 24.0, "#90210"},
        {24.0, 25.0, "Carro"}, {25.0, 25.5, "Lancha"}, {25.5, 26.5, "Avião"}, {26.5, 27.5, "Dirigível"}, {27.5, 28.0, "Trem"}};
    private static final double[] CLAROES = {1, 4, 8, 10, 12, 14, 16, 24, 28, 31, 32, 34, 36};
    private void roteiro() {
        toma("a1", 1, 4, 0, 0.5f); for (int i = 0; i < 8; i++) toma("b" + (i + 1), 4 + i * 0.5, 4.5 + i * 0.5, 0, 0.5f); for (int i = 0; i < 4; i++) toma("c" + (i + 1), 8 + i * 0.5, 8.5 + i * 0.5, 0, 0.5f);
        toma("d1", 10, 10.5, 0, 0.8f); toma("d3", 10.5, 11.25, 4, 0.6f); toma("d4", 11.25, 12, 4, 0.6f); toma("f1", 12, 13, 28, 1); toma("f3", 13, 14, 0, 1); toma("f2", 14, 15, 2, 1.2f); toma("j3", 15, 16, 0, 0.5f);
        for (int i = 0; i < 8; i++) toma("g" + (i + 1), 16 + i * 0.5, 16.5 + i * 0.5, 0, 0.9f); for (int i = 0; i < 8; i++) toma("h" + (i + 1), 20 + i * 0.5, 20.5 + i * 0.5, 0, 0.7f);
        toma("k1", 24, 25, 0, 0.9f); toma("k4", 25, 25.5, 0, 0.9f); toma("k3", 25.5, 26.5, 0, 0.9f); toma("k2", 26.5, 27.5, 0, 0.9f); toma("k5", 27.5, 28, 20, 0.9f);
        m0 = toma("m0", 28, 29, 0, 1); m1a = toma("m1a", 29, 30, 0, 1); m1b = toma("m1b", 29, 30, 0, 0); m2a = toma("m2a", 30, 31, 30, 1); m2b = toma("m2b", 30, 31, 30, 0); toma("m3", 31, 32, 8, 1); toma("a2", 32, 34, 0, 0.6f); toma("a3", 34, FIM, 34, 1);
    }

    // ------------------------------------------------------------------ montagem
    private Pincel p; private Method logo; private int n, n0, n1, passo; private OutputStream saida; private Process ff; private ByteBuffer px; private byte[] linha;
    private static float sai(double x) { float q = (float) Mth.clamp(x, 0, 1); q = 1 - q; return 1 - q * q * q; }
    private static int alfa(double x) { return (int) (255 * Mth.clamp(x, 0, 1)); }

    @Override public void create() {
        try {
            Items.init(); Species.init(); Atlas.pintar(); Gfx.iniciar(); p = new Pincel(new Cena()); logo = Class.forName("com.triolevelup.sementerra.ui.Telas").getDeclaredMethod("logo", Pincel.class, float.class, float.class, float.class, double.class); logo.setAccessible(true); roteiro();
            double b0 = arg.length > 3 ? Double.parseDouble(arg[3]) : 0, b1 = arg.length > 4 ? Double.parseDouble(arg[4]) : FIM; passo = arg.length > 5 ? Integer.parseInt(arg[5]) : 1; n0 = n = quadro(b0); n1 = quadro(b1); List<String> c = new ArrayList<String>(java.util.Arrays.asList("ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgba", "-s", L + "x" + A, "-r", "" + FPS, "-i", "-"));
            if (arg[2].endsWith(".jpg")) { int q = (n1 - n0 + passo - 1) / passo, col = Integer.getInteger("col", 4); c.addAll(java.util.Arrays.asList("-vf", "vflip,scale=" + Integer.getInteger("larg", 480) + ":-1,tile=" + col + "x" + (q + col - 1) / col + ":padding=4", "-frames:v", "1", "-q:v", "3", arg[2])); }
            else { File m = new File(arg[2] + ".s16"); mistura(m); c.addAll(java.util.Arrays.asList("-ss", "" + n0 / (double) FPS, "-f", "s16le", "-ar", "" + HZ, "-ac", "2", "-i", m.getPath(), "-vf", "vflip", "-c:v", "libx264", "-preset", "veryfast", "-crf", System.getProperty("crf", "12"), "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "256k", "-shortest", arg[2])); }
            ff = new ProcessBuilder(c).redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.INHERIT).start(); saida = ff.getOutputStream(); px = ByteBuffer.allocateDirect(L * A * 4).order(ByteOrder.nativeOrder()); linha = new byte[L * A * 4];
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    /** Música na frente, sons do próprio jogo por baixo, cada tomada nivelada para se ouvir. */
    private static void mistura(File f) throws IOException {
        byte[] m = Files.readAllBytes(new File(arg[1]).toPath()); int tot = Math.max(m.length / 4, (int) (quadro(FIM) / (double) FPS * HZ)); float[] s = new float[tot * 2]; float vm = Float.parseFloat(System.getProperty("musica", "0.72")), alvo = Float.parseFloat(System.getProperty("efeitos", "1900")); for (int i = 0; i + 1 < m.length; i += 2) s[i / 2] = (short) (m[i] & 255 | m[i + 1] << 8) * vm;
        for (Tomada t : T) { File g = t.arq(".s16"); if (t.ganho <= 0 || !g.exists()) continue; byte[] b = Files.readAllBytes(g.toPath()); int d = (int) ((long) t.pula * HZ / FPS), o = (int) ((long) t.f0 * HZ / FPS), q = Math.min(b.length / 4 - d, (int) ((long) (t.f1 - t.f0) * HZ / FPS)), r = HZ / 25; double en = 0; for (int i = d * 4; i + 1 < (d + q) * 4; i += 2) { double v = (short) (b[i] & 255 | b[i + 1] << 8); en += v * v; } float ve = (float) Math.min(9, alvo * t.ganho / Math.max(20, Math.sqrt(en / Math.max(1, q * 2)))); for (int i = 0; i < q && o + i < tot; i++) { float e = ve * Math.min(1, Math.min(i / (float) r, (q - i) / (float) r)); for (int k = 0; k < 2; k++) { int j = (d + i) * 4 + k * 2; s[(o + i) * 2 + k] += (float) (13000 * Math.tanh((short) (b[j] & 255 | b[j + 1] << 8) * e / 13000)); } } }
        byte[] o = new byte[tot * 4]; double pico = 0; int fim = tot - HZ * 2; for (int i = 0; i < s.length; i++) { double v = s[i] / 32768.0, ab = Math.abs(v); pico = Math.max(pico, ab); if (ab > 0.8) v = Math.signum(v) * (0.8 + 0.2 * Math.tanh((ab - 0.8) / 0.2)); if (i / 2 > fim) v *= (tot - i / 2) / (double) (HZ * 2); int q = (int) (v * 32000); o[i * 2] = (byte) q; o[i * 2 + 1] = (byte) (q >> 8); }
        FileOutputStream w = new FileOutputStream(f); w.write(o); w.close(); System.out.println("som: " + tot / HZ + " s, pico " + Math.round(pico * 100) / 100.0);
    }

    @Override public void render() {
        try {
            if (n >= n1) { saida.close(); ff.waitFor(); System.out.println("pronto: " + (n1 - n0) / passo + " quadros"); Gdx.app.exit(); n = Integer.MIN_VALUE; return; } if (n < 0) return;
            double b = (n + 0.5) / FPS / BARRA; GL20 gl = Gdx.gl20; gl.glViewport(0, 0, L, A); gl.glClearColor(0, 0, 0, 1); gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT); p.tempo = n / (float) FPS; p.comecar(L, A, 3); fundo(b); letras(b); p.fim();
            px.clear(); gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, 1); gl.glReadPixels(0, 0, L, A, GL20.GL_RGBA, GL20.GL_UNSIGNED_BYTE, px); px.rewind(); px.get(linha); saida.write(linha); for (Tomada t : T) if (n > t.f1 + 6) t.fechar(); n += passo;
        } catch (Exception e) { e.printStackTrace(); Gdx.app.exit(); n = Integer.MIN_VALUE; }
    }

    private void cheia(Tomada t, float zoom, int rgb, int a) { int x = t.em(n); float m = (1 - 1 / zoom) / 2; p.imagem(x, 0, 0, p.W, p.H, m, m, 1 - m, 1 - m, rgb, a); }
    private void fundo(double b) {
        for (Tomada t : T) { if (n < t.f0 || n >= t.f1 || t == m0 || t == m1a || t == m1b || t == m2a || t == m2b) continue; double d = (n - t.f0) / (double) FPS; cheia(t, 1 + 0.05f * (float) Math.exp(-9 * d), 0xFFFFFF, 255); }
        if (b >= 20 && b < 24) for (Tomada t : T) { int d = n - t.f1; if (t.b0 >= 20 && t.b1 < 24 && d >= 0 && d < 4) cheia(t, 1, 0xFFFFFF, 204 - d * 51); }
        if (b >= 28 && b < 29) lista(b); else if (b >= 29 && b < 31) duas(b < 30 ? m1a : m2a, b < 30 ? m1b : m2b, b < 30 ? b - 29 : 1);
    }

    // ------------------------------------------------------------------ aparelhos
    private void redondo(float x, float y, float w, float h, float r, int rgb, int a) { p.ret(x + r, y, w - r * 2, h, rgb, a); p.ret(x, y + r, r, h - r * 2, rgb, a); p.ret(x + w - r, y + r, r, h - r * 2, rgb, a); if (a < 255) return; p.disco(x + r, y + r, r, rgb, a); p.disco(x + w - r, y + r, r, rgb, a); p.disco(x + r, y + h - r, r, rgb, a); p.disco(x + w - r, y + h - r, r, rgb, a); }
    private void fone(Tomada t, float x, float y, float w) { float h = w * 9 / 20, o = 7; redondo(x - o + 3, y - 5 + 5, w + o * 2, h + 10, 11, 0x05070B, 255); redondo(x - o - 1, y - 6, w + o * 2 + 2, h + 12, 12, 0x8A93A8, 255); redondo(x - o, y - 5, w + o * 2, h + 10, 11, 0x14171F, 255); p.imagem(t.em(n), x, y, w, h, 0, 0, 1, 1, 0xFFFFFF, 255); p.disco(x + 5, y + h / 2, 2.2f, 0x06080C, 255); }
    private void monitor(Tomada t, float x, float y, float w) { float h = w * 9 / 16; p.ret(x + w / 2 - 22, y + h, 44, 22, 0x2A303D); p.ret(x + w / 2 - 56, y + h + 20, 112, 6, 0x3A4254); p.ret(x - 6, y - 6, w + 12, h + 14, 0x8A93A8); p.ret(x - 5, y - 5, w + 10, h + 12, 0x14171F); p.imagem(t.em(n), x, y, w, h, 0, 0, 1, 1, 0xFFFFFF, 255); }
    private void duas(Tomada pc, Tomada cel, double e) {
        float k = sai(e * 5); cheia(pc, 1.5f, 0x4A5268, 255); p.grad(0, 0, p.W, p.H, 0x0A1430, 120, 0x0A1430, 190); monitor(pc, 24 - (1 - k) * 420, 92, 372); fone(cel, 284 + (1 - k) * 420, 188, 332);
    }
    private void lista(double b) {
        double t = (b - 28) * BARRA; p.grad(0, 0, p.W, p.H, 0x16284A, 255, 0x0B1020, 255); for (int i = 0; i < 26; i++) { float x = (i * 97 + (float) (t * 14)) % (p.W + 40) - 20, y = (i * 61) % p.H; p.ret(x, y, 14, 14, 0x4A7AC0, 26); } float w = 520, x = (p.W - w) / 2, y = 88 + (1 - sai(t * 4)) * 260; fone(m0, x, y, w);
        double d = t - 1.05; if (d > -0.35 && d < 0.5) { float cx = x + w * 0.5f, cy = y + w * 9 / 20 * 0.185f; float r = d < 0 ? 15 + (float) -d * 34 : 13; p.disco(cx, cy, r * 0.62f, 0xFFFFFF, alfa(0.55 - Math.max(0, d) * 1.1)); if (d > 0) p.anel(cx, cy, 8 + (float) d * 80, 3, 0xFFFFFF, alfa(0.9 - d * 1.9)); }
    }

    // ------------------------------------------------------------------ letreiros
    /** Letras que caem uma a uma, com sombra. */
    private void cai(String s, float x, float y, float e, int rgb, double t, int a, double cada) { for (int i = 0; i < s.length(); i++) { String c = s.substring(i, i + 1); double q = (t - i * cada) * 6; if (q > 0) { float k = sai(q); p.texto(c, x + e * 0.6f, y + e * 0.9f - (1 - k) * 14, 0x000000, (int) (a * k * 0.55f), e, false); p.texto(c, x, y - (1 - k) * 14, rgb, (int) (a * k), e, true); } x += (Fonte.larg(c) + 1) * e; } }
    private static float larg(String s, float e) { return Fonte.larg(s) * e; }
    private static double some(double b, double fim) { return Mth.clamp((fim - b) * BARRA * 7, 0, 1); }

    private void letras(double b) throws Exception {
        double s = b * BARRA; if (b < 1.02) abertura(s);
        if (b >= 1 && b < 4) { double t = (b - 1) * BARRA, q = some(b, 3.7); int a = alfa(q); if (a > 8) { p.grad(0, 0, p.W, 200, 0x050A14, (int) (a * 0.62f), 0x050A14, 0); marca(p.W / 2, 34f - (float) (1 - q) * 160, 9f, t); if (t > 1.1) { String u = "um mundo de blocos inteiro feito em Java"; p.centro(u, p.W / 2, 120 - (float) (1 - q) * 160, 0xFFFFFF, (int) (a * Mth.clamp((t - 1.1) * 4, 0, 1)), 2); } }
            String[] c = {"1549 blocos", "2480 itens", "2680 receitas"}; for (int i = 0; i < 3; i++) { double k = (b - 2.5 - i * 0.25) * BARRA; if (k > 0) placa(c[i], 40 + i * 192, p.H - 50, k, some(b, 3.95), 0x8FE05A, 2); } }
        if (b >= 15 && b < 16) arsenal((b - 15) * BARRA);
        for (Object[] o : TITULOS) { double b0 = (Double) o[0], b1 = (Double) o[1]; if (b < b0 || b >= b1) continue; int a = alfa(some(b, b1)); double t = (b - b0) * BARRA; String g = (String) o[2]; float e = larg(g, 4) < 560 ? 4 : 3; p.grad(0, 0, p.W, 96, 0x040810, (int) (a * 0.6f), 0x040810, 0); cai(g, 26, 24, e, (Integer) o[4], t, a, 0.02); p.texto((String) o[3], 27, 24 + e * 9 + 5, 0xFFFFFF, (int) (a * Mth.clamp((t - 0.25) * 5, 0, 1)), 2, true); }
        for (Object[] o : NOMES) { double b0 = (Double) o[0], b1 = (Double) o[1]; if (b >= b0 && b < b1) placa(nome((String) o[2]), 26, p.H - 52, (b - b0) * BARRA, 1, cor(b), 3); }
        if (b >= 29 && b < 31) { double t = (b - 29) * BARRA - 0.3; if (t > 0) { etiqueta("COMPUTADOR", 90, 318, t); etiqueta("CELULAR", 560, 162, t); } }
        if (b >= 32 && b < 33) { double t = (b - 32) * BARRA; String f = "me surpreenda"; int k = Math.max(0, Math.min(f.length(), (int) ((t - 0.35) * 15))); int a = alfa(some(b, 33)); float w = 470, x = (p.W - w) / 2, y = 150 - (1 - sai(t * 5)) * 40; p.ret(x - 2, y - 2, w + 4, 64, 0x0C0E14, a); p.ret(x, y, w, 60, 0x232836, (int) (a * 0.96f)); p.texto("Semente do mundo", x + 14, y + 11, 0x9AA4B8, a, 5 / 3f, true); p.ret(x + 12, y + 28, w - 24, 25, 0x151923, a); p.texto(f.substring(0, k) + (n / 8 % 2 == 0 ? "_" : ""), x + 19, y + 34, 0xFFFFFF, a, 2, true); }
        if (b >= 35.95) fecho((b - 36) * BARRA); for (double c : CLAROES) { double d = (b - c) * BARRA; if (d >= 0 && d < 0.4) p.ret(0, 0, p.W, p.H, 0xFFFFFF, alfa(0.75 * Math.exp(-11 * d))); } if (b > 40.6) p.ret(0, 0, p.W, p.H, 0x000000, alfa((b - 40.6) * BARRA / 1.6));
    }
    private static String nome(String s) { if (s.charAt(0) != '#') return s; return com.triolevelup.sementerra.world.Dimension.get(com.triolevelup.sementerra.world.Dimension.SEMENTE + Integer.parseInt(s.substring(1))).nome + ", semente " + s.substring(1); }
    private static int cor(double b) { for (Object[] o : TITULOS) if (b >= (Double) o[0] && b < (Double) o[1]) return (Integer) o[4]; return 0xFFFFFF; }
    private void placa(String s, float x, float y, double t, double some, int rgb, float e) { float k = sai(t * 7), w = larg(s, e) + 22, h = e * 7 + 13; x -= (1 - k) * 60; int a = alfa(k * some); p.ret(x + 2, y + 2, w, h, 0x000000, a / 3); p.ret(x, y, w, h, 0x10131C, (int) (a * 0.86f)); p.ret(x, y, 5, h, rgb, a); p.texto(s, x + 14, y + 7, 0xFFFFFF, a, e, true); }
    private void etiqueta(String s, float x, float y, double t) { int a = alfa(t * 5); float w = larg(s, 4 / 3f) + 12; p.ret(x - w / 2, y, w, 15, 0x10131C, a); p.centro(s, x, y + 3.4f, 0x7FD8FF, a, 4 / 3f); }

    /** O logotipo do jogo com um contorno escuro, para aparecer sobre qualquer paisagem. */
    private void marca(float cx, float y, float k, double t) throws Exception {
        String s = "SEMENTERRA"; int w = 0; for (int i = 0; i < s.length(); i++) w += Fonte.largura(s.charAt(i)) + 1; float x = cx - (w - 1) * k / 2;
        for (int i = 0; i < s.length(); i++) { int lg = Fonte.largura(s.charAt(i)); float cai = (float) Math.max(0, 1 - (t * 1.6 - i * 0.09)); cai = -cai * cai * 60; if (t * 1.6 > i * 0.09 + 1) cai = Mth.sin((float) t * 1.7f + i * 0.6f) * k * 0.10f; for (int u = 0; u < 4; u++) for (int v = 0; v < 4; v++) p.texto(s.substring(i, i + 1), x - 2 + u * (k * 0.3f + 4) / 3, y + cai - 2 + v * (k * 0.42f + 4) / 3, 0x0A0D06, 255, k, false); x += (lg + 1) * k; }
        logo.invoke(null, p, cx, y, k, t);
    }
    private void abertura(double s) { double t = s - 0.12; String f = "Toda semente guarda um mundo"; float e = 3, x = (p.W - larg(f, e)) / 2; int a = 255; cai(f, x, p.H / 2 - 12, e, 0xE8FFD8, t, a, 0.036); double q = Mth.clamp((s - 1.25) * 2.2, 0, 1); if (q > 0) p.ret(x, p.H / 2 + 20, larg(f, e) * sai(q), 3, 0x8FE05A, a); }
    private void arsenal(double t) {
        double q = Mth.clamp((t - 0.15) * 4, 0, 1); p.ret(0, 0, p.W, p.H, 0x070A12, alfa(q * 0.62)); List<Item> l = new ArrayList<Item>(Swords.TODAS); int col = 17, lin = (l.size() + col - 1) / col; float c = 34, x0 = (p.W - col * c) / 2, y0 = 98 + (240 - lin * c) / 2; for (int i = 0; i < l.size(); i++) { int cx = i % col, cy = i / col; double d = t - 0.2 - (cx + cy * 1.6) * 0.028; if (d <= 0) continue; float k = sai(d * 6), g = 32 * (1 + 0.5f * (1 - k)) + 2.2f * Math.max(0, (float) Math.sin(t * 6 - (cx + cy) * 0.45)); float X = x0 + cx * c + 17, Y = y0 + cy * c + 17 - (1 - k) * 30; p.tile(l.get(i).icone, X - g / 2 + 1.4f, Y - g / 2 + 1.8f, g, g, 0x000000, (int) (130 * k)); p.tile(l.get(i).icone, X - g / 2, Y - g / 2, g, g, 0xFFFFFF, (int) (255 * k)); }
    }
    private void fecho(double t) throws Exception {
        if (t < 0) return; p.grad(0, 0, p.W, p.H, 0x050A14, alfa(Math.min(0.42, t * 1.5)), 0x050A14, alfa(Math.min(0.6, t * 1.5))); cortejo(t); marca(p.W / 2, 44f, 9f, t); String[] f = {"Android e PC, no mesmo Wi-Fi", "Sobrevivência, Criativo, Caos e Hardcore", "Gravado dentro do jogo. A música também é dele."}; int[] cor = {0xFFFFFF, 0x9CF06A, 0xC8D4EC}; float[] e = {3, 2, 5 / 3f}, y = {130, 164, 186}; for (int i = 0; i < f.length; i++) { double d = t - 1.2 - i * 0.98; if (d > 0) p.centro(f[i], p.W / 2, y[i] + (1 - sai(d * 4)) * 12, cor[i], alfa(d * 4), e[i]); }
    }
    /** Quem passa andando no fim: bichos do jogo e outros que só existem por causa de um número. */
    private static final String[] CORTEJO = {"capivara", "arara", "onca", "tamandua", "lobo_guara", "tatu", "unicornio"}; private static final long[] DNAS = {2356064425258417221L, 3306906422018949273L, 7761568686074522602L, 6013930923205721641L, 4888754783560498592L, 7750843388603982575L, 7156954537061977051L, 2297105310323561332L, 478261842605716053L, 1446698121926109755L, 3429188471858335990L, 8009995536676743330L, 3511871918638589352L, 940547825265273192L, 2299669992623165253L, 3764529034759477922L, 3591925236477891909L, 4102885086885666379L, 1219706648875981926L, 8968228559750713648L, 2892923245492692829L, 1834430237612665842L, 8080770855644859542L, 5771342378263006276L, 8901443055097266726L, 3826838986391220618L, 2433235716978554980L};
    private final com.triolevelup.sementerra.model.Anima.Ficha anda = new com.triolevelup.sementerra.model.Anima.Ficha();
    private void cortejo(double t) {
        float pisa = 16, y = p.H - pisa + (1 - sai(t * 2.5)) * 40, ve = 58, desl = (float) (t * ve); com.triolevelup.sementerra.block.Block g = com.triolevelup.sementerra.block.Blocks.GRAMA; int fr = com.triolevelup.sementerra.block.Blocks.franja[g.id]; for (float x = -(desl % 20); x < p.W; x += 20) { p.tile(g.tex[2], x, y, 20, 20, 0xFFFFFF, 255); if (fr > 0) p.tile(fr, x, y, 20, 20, 0x7CC85A, 255); }
        int q = CORTEJO.length + DNAS.length; for (int i = 0; i < q; i++) { float x = p.W + 40 + i * 70 - (float) t * 118; if (x < -70 || x > p.W + 70) continue; com.triolevelup.sementerra.model.Corpo c; long k; int d = i / 2; if (i % 2 == 0 && d < CORTEJO.length) { Species s = null; for (Species o : Species.TODAS) if (o.key.equals(CORTEJO[d])) s = o; if (s == null) continue; c = s.corpo; k = s.id + 1; } else { long v = DNAS[Math.min(DNAS.length - 1, i < CORTEJO.length * 2 ? d : i - CORTEJO.length)]; c = com.triolevelup.sementerra.entity.Genome.corpo(v); k = v ^ 0x5EEDL << 40; }
            com.triolevelup.sementerra.model.Modelo m = p.cena.criaturas.guarda(k, c); anda.limpar(); anda.t = (float) t + i; anda.fase = (float) (t * 9 + i * 1.7); anda.amp = 0.7f; anda.noChao = true; anda.ind = i * 0.37f % 1; p.modelo(m, anda, x, y + 1, Math.min(1.7f, Math.min(64f / m.largura(), 76f / m.altura())), 90, 4, null, null); }
    }

    public static void main(String[] a) {
        arg = a; pasta = new File(a[0]); reserva = new File(pasta.getParentFile(), "pre"); Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration(); c.setTitle("ilha"); c.setWindowedMode(L, A); c.useVsync(false); c.setForegroundFPS(0); c.disableAudio(true); new Lwjgl3Application(new Ilha(), c); System.exit(0);
    }
}
