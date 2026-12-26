package com.triolevelup.sementerra.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.AudioDevice;
import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.Opcoes;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Chunk;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;

/** Mesa de som: mistura efeitos em 3D, ambiente, eco e música numa linha própria. Funciona igual no PC e no celular. */
public final class Audio {
    private static final int SR = Synth.SR, B = 512; private static final int EFEITO = 0, BICHO = 1, AMBIENTE = 2, MUSICA = 3;
    private static final class Voz { short[] a; double p, passo; float e, d, ae, ad, lp = 1, z, vol, raio, eco, abafa = 1; boolean volta, mundo, fora; double x, y, z0; int grupo, atraso, dura = -1, solta; }
    private final ArrayList<Voz> vozes = new ArrayList<Voz>(); private final float[] seco = new float[B * 2], manda = new float[B]; private final short[] saida = new short[B * 2]; private final float[] vg = {1, 1, 1, 1}; private float geral = 1; private volatile boolean vivo = true, pausado; private AudioDevice dev; private final Rng r = new Rng(System.nanoTime());
    // ouvinte
    private double lx, ly, lz; private float lyaw; private boolean tem; private volatile float molhado = 0.04f, salaT = 0.6f, agua; private Jogo j;

    // ------------------------------------------------------------------ oficina: sintetiza sob demanda
    private static final class Pedido { int n; double x, y, z; float v, t; boolean mundo; long q; }
    private final LinkedHashMap<Integer, short[]> cache = new LinkedHashMap<Integer, short[]>(256, 0.75f, true) { private static final long serialVersionUID = 1; @Override protected boolean removeEldestEntry(Map.Entry<Integer, short[]> m) { return size() > 520; } };
    private final LinkedBlockingQueue<Object> fila = new LinkedBlockingQueue<Object>(); private final java.util.HashSet<Integer> pedidos = new java.util.HashSet<Integer>(); private final short[][] inst = new short[Musica.INST][];
    private static int variacoes(int n) { return n < 48 ? 4 : n >= Som.VOZ_DNA ? 2 : n >= Som.VOZ ? (n - Som.VOZ) % 3 == 0 ? 3 : 2 : n == Som.XP || n == Som.CAVERNA ? 4 : n == Som.ESPADA || n == Som.POP || n == Som.DOR || n == Som.EXPLOSAO || n == Som.ESTOURO || n == Som.TROVAO || n == Som.MAQUINA || n == Som.COMER || n == Som.AGUA || n == Som.NADAR || n == Som.VENTO || n == Som.ROBO ? 3 : 1; }
    /** Começa a preparar os sons mais comuns em segundo plano. */
    public void preparar() {
        Thread t = new Thread(null, new Runnable() { @Override public void run() { while (vivo) try { Object o = fila.take(); if (o instanceof Runnable) ((Runnable) o).run(); else { int k = (Integer) o; short[] a = Sons.fazer(k >> 3, k & 7); synchronized (cache) { cache.put(k, a); } } } catch (InterruptedException e) { return; } catch (Throwable e) { System.err.println("som: " + e); } } }, "sons", 1 << 20); t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
        int[] c = {Som.CLIQUE, Som.POP, Som.DOR, Som.ESPADA, Som.COMER, Som.PORTA_ABRE, Som.PORTA_FECHA, Som.BAU_ABRE, Som.BAU_FECHA, Som.XP, Som.AGUA, Som.CRITICO, Som.ARCO, Som.FLECHA}; for (int n : c) pede(n * 8); for (int m : new int[]{Mat.GRAMA, Mat.TERRA, Mat.PEDRA, Mat.MADEIRA, Mat.FOLHA, Mat.AREIA}) for (int v = 0; v < 4; v++) { pede((Som.PASSO + m) * 8 + v); pede((Som.QUEBRA + m) * 8 + v); pede((Som.COLOCA + m) * 8 + v); }
    }
    private void pede(int k) { synchronized (pedidos) { if (!pedidos.add(k)) return; } fila.add(k); }
    private short[] pega(int n) { int v = r.nextInt(variacoes(n)), k = n * 8 + v; synchronized (cache) { short[] a = cache.get(k); if (a != null) return a; for (int i = 0; i < variacoes(n); i++) if ((a = cache.get(n * 8 + i)) != null) { synchronized (pedidos) { pedidos.remove(k); } pede(k); return a; } } synchronized (pedidos) { pedidos.remove(k); } pede(k); return null; }

    // ------------------------------------------------------------------ ligar e desligar
    public void ligar(Jogo j) {
        this.j = j; try { dev = Gdx.audio.newAudioDevice(SR, false); } catch (Throwable e) { System.err.println("Sem placa de som: " + e); dev = null; return; }
        Thread t = new Thread("mistura") { @Override public void run() { int falsas = 0; while (vivo) { if (pausado) { try { sleep(40); } catch (InterruptedException e) { return; } continue; } try { mistura(); long a = System.nanoTime(); dev.writeSamples(saida, 0, B * 2); if (System.nanoTime() - a < 300000) falsas++; else falsas = 0; if (falsas > 60) sleep(B * 1000 / SR); } catch (InterruptedException e) { return; } catch (Throwable e) { System.err.println("mistura: " + e); try { sleep(200); } catch (InterruptedException q) { return; } } } } }; t.setDaemon(true); t.setPriority(Thread.MAX_PRIORITY); t.start();
    }
    public void volumes(Opcoes o) { geral = o.geral * o.geral; vg[EFEITO] = o.efeitos; vg[BICHO] = o.bichos; vg[AMBIENTE] = o.ambiente; vg[MUSICA] = o.musica * 0.8f; }
    public void pausar(boolean v) { pausado = v; }
    public void dispose() { vivo = false; if (dev != null) try { Thread.sleep(60); dev.dispose(); } catch (Exception e) { dev = null; } }

    // ------------------------------------------------------------------ tocar
    private static float alcance(int n, float v) { return 16 * Math.max(1, v) * (n == Som.TROVAO ? 6 : n == Som.ESTOURO ? 4 : n == Som.EXPLOSAO || n == Som.SINO || n == Som.RUGIDO ? 1.6f : 1); }
    /** Som num lugar do mundo. */
    public void tocar(int n, double x, double y, double z, float v, float t) { if (n == Som.NOTA && v >= 2) { n = Sons.NOTA_I + Math.min(7, Math.round(v) - 2); v = 2; } double dx = x - lx, dy = y - ly, dz = z - lz; float al = alcance(n, v); if (!tem || dx * dx + dy * dy + dz * dz > al * al) return; lanca(n, x, y, z, v, t, true); }
    /** Som da interface, sem lugar. */
    public void solto(int n, float v, float t) { lanca(n, 0, 0, 0, v, t, false); }
    private void lanca(final int n, final double x, final double y, final double z, final float v, final float t, final boolean mundo) {
        short[] a = pega(n); if (a == null) { final long q = System.nanoTime(); fila.add(new Runnable() { @Override public void run() { if (System.nanoTime() - q > 350000000L) return; short[] b = pega(n); if (b != null) comeca(b, n, x, y, z, v, t, mundo); } }); return; } comeca(a, n, x, y, z, v, t, mundo);
    }
    private void comeca(short[] a, int n, double x, double y, double z, float v, float t, boolean mundo) {
        Voz q = new Voz(); q.a = a; q.passo = Mth.clamp(t * (n < 48 ? 0.95f + r.nextFloat() * 0.1f : 1), 0.2f, 4); q.vol = Math.min(v, 1.25f); q.raio = alcance(n, v); q.mundo = mundo; q.x = x; q.y = y; q.z0 = z; q.grupo = n >= Som.VOZ ? BICHO : n == Som.CAVERNA || n == Som.CHUVA ? AMBIENTE : EFEITO; q.eco = mundo ? 1 : 0; if (mundo) { q.abafa = paredes(x, y, z); posiciona(q); q.e = q.ae; q.d = q.ad; } else q.e = q.d = q.ae = q.ad = v; soma(q);
    }
    private void soma(Voz q) { synchronized (vozes) { if (vozes.size() > 46) { int p = -1; float m = 9; for (int i = 0; i < vozes.size(); i++) { Voz o = vozes.get(i); if (!o.volta && o.grupo != MUSICA && o.e + o.d < m) { m = o.e + o.d; p = i; } } if (p >= 0) vozes.remove(p); } vozes.add(q); } }
    /** Quantas paredes há no caminho: abafa e diminui. */
    private float paredes(double x, double y, double z) { ClientWorld w = mundoAtual; if (w == null) return 1; double dx = lx - x, dy = ly - y, dz = lz - z, d = Math.sqrt(dx * dx + dy * dy + dz * dz); if (d < 1.5 || d > 40) return 1; int n = 0, k = (int) Math.min(26, d); for (int i = 1; i < k; i++) { double q = i / (double) k; Block b = w.bloco(Mth.floor(x + dx * q), Mth.floor(y + dy * q), Mth.floor(z + dz * q)); if (b.opaco && ++n >= 5) break; } return 1f / (1 + n * 0.75f); }
    private void posiciona(Voz q) { double dx = q.x - lx, dy = q.y - ly, dz = q.z0 - lz; float d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), g = Mth.clamp(1 - d / q.raio, 0, 1); g = g * g * (0.35f + 0.65f * g) * q.vol * (0.45f + 0.55f * q.abafa); float s = Mth.sin(lyaw), c = Mth.cos(lyaw), pan = d < 0.01f ? 0 : (float) (dx * c + dz * s) / d * Math.min(1, d / 2.5f), frente = d < 0.01f ? 1 : (float) (dx * s - dz * c) / d; float a = (pan * 0.82f + 1) * Mth.PI / 4; q.ae = Mth.cos(a) * 1.3f * g; q.ad = Mth.sin(a) * 1.3f * g; q.lp = Mth.clamp((1 - d / 70) * q.abafa * (frente < 0 ? 0.78f + 0.22f * (1 + frente) : 1), 0.05f, 1); }

    // ------------------------------------------------------------------ mistura (linha própria)
    private final float[][] pente = {new float[1187], new float[1433], new float[1601], new float[1867], new float[1249], new float[1481]}; private final int[] pi = new int[6]; private final float[] pf = new float[6]; private final float[][] passa = {new float[347], new float[113]}; private final int[] qi = new int[2]; private float gE, gD, hE, hD; private float mAgua, mMol;
    /** Volume de fábrica; o limitador logo depois abaixa sozinho quando muita coisa toca junto. */
    private static final float FORCA = 2.5f; private float nivel;
    private void mistura() {
        java.util.Arrays.fill(seco, 0); java.util.Arrays.fill(manda, 0); tocarMusica(); synchronized (vozes) { for (int i = vozes.size() - 1; i >= 0; i--) if (!voz(vozes.get(i))) vozes.remove(i); }
        float T = salaT, alvoM = molhado; for (int i = 0; i < B; i++) {
            mMol += (alvoM - mMol) * 0.0004f; mAgua += (agua - mAgua) * 0.0008f; float in = manda[i] * 0.32f, e = 0, d = 0; for (int k = 0; k < 6; k++) { float[] b = pente[k]; float y = b[pi[k]]; pf[k] += (y - pf[k]) * 0.42f; b[pi[k]] = in + pf[k] * ganho[k]; if (++pi[k] == b.length) pi[k] = 0; if ((k & 1) == 0) e += y; else d += y; } for (int k = 0; k < 2; k++) { float[] b = passa[k]; float y = b[qi[k]], x = k == 0 ? e : d; b[qi[k]] = x + y * 0.5f; float o = y - x * 0.5f; if (k == 0) e = o; else d = o; if (++qi[k] == b.length) qi[k] = 0; }
            float l = (seco[i * 2] + e * mMol) * geral * FORCA, s = (seco[i * 2 + 1] + d * mMol) * geral * FORCA; if (mAgua > 0.01f) { float c = 1 - mAgua * 0.93f; gE += (l - gE) * c; gD += (s - gD) * c; hE += (gE - hE) * c; hD += (gD - hD) * c; l = hE; s = hD; } else { gE = hE = l; gD = hD = s; } float pico = Math.max(Math.abs(l), Math.abs(s)); nivel = pico > nivel ? nivel + (pico - nivel) * 0.2f : nivel * 0.99994f; if (nivel > 0.8f) { l *= 0.8f / nivel; s *= 0.8f / nivel; } saida[i * 2] = corta(l); saida[i * 2 + 1] = corta(s);
        } for (int k = 0; k < 6; k++) ganho[k] = (float) Math.pow(0.001, pente[k].length / (T * SR));
    }
    private final float[] ganho = {0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f};
    private static short corta(float x) { x *= 0.9f; float a = Math.abs(x); if (a > 0.7f) x = Math.signum(x) * (0.7f + 0.3f * (float) Math.tanh((a - 0.7f) / 0.3f)); return (short) (x * 32700); }
    private boolean voz(Voz q) {
        float g = vg[q.grupo] / 32768f, e = q.e, d = q.d, de = (q.ae - e) / B, dd = (q.ad - d) / B; short[] a = q.a; int n = a.length - 1, i0 = 0; if (q.atraso > 0) { if (q.atraso >= B) { q.atraso -= B; return true; } i0 = q.atraso; q.atraso = 0; } float eco = q.eco; boolean cheio = q.lp > 0.96f; for (int i = i0; i < B; i++) {
            int k = (int) q.p; if (k >= n) { if (q.volta) { q.p -= n; k = (int) q.p; } else return false; } float f = (float) (q.p - k), s = a[k] + (a[k + 1] - a[k]) * f; q.p += q.passo; if (!cheio) { q.z += (s - q.z) * q.lp; s = q.z; } s *= g; if (q.dura >= 0) { if (q.dura > 0) q.dura--; else { if (++q.solta >= SOLTA) return false; s *= 1 - q.solta / (float) SOLTA; } } e += de; d += dd; seco[i * 2] += s * e; seco[i * 2 + 1] += s * d; if (eco > 0) manda[i] += s * (e + d) * 0.7f * eco;
        } q.e = e; q.d = d; return !(q.fora && e + d < 0.0005f);
    }
    private static final int SOLTA = (int) (SR * 0.35);

    // ------------------------------------------------------------------ música
    private static final class Toca { Musica.Peca p; int i; long t; float vol = 1, alvo = 1; boolean fim; }
    private volatile Toca musica, disco; private volatile boolean compondo; private double espera = 1.5; private int humorAtual = -1; private float dE = 1, dD = 1; private double relogio;
    private void tocarMusica() { Toca a = musica, b = disco; if (a != null) avanca(a, false); if (b != null) avanca(b, true); }
    private void avanca(Toca t, boolean pos) {
        if (t.fim) return; t.vol += (t.alvo - t.vol) * 0.025f; if (t.alvo == 0 && t.vol < 0.004f) { t.fim = true; return; } Musica.Peca p = t.p; while (t.i < p.n.length && p.n[t.i].t < t.t + B) { Musica.Nota n = p.n[t.i++]; short[] a = inst[n.inst]; if (a == null) continue; Voz q = new Voz(); q.a = a; q.passo = n.passo; q.grupo = MUSICA; q.atraso = (int) Math.max(0, n.t - t.t); float c = (n.pan + 1) * Mth.PI / 4, v = n.vol * t.vol; q.e = q.ae = Mth.cos(c) * v * (pos ? dE : 1); q.d = q.ad = Mth.sin(c) * v * (pos ? dD : 1); q.eco = pos ? 0.3f : 0; if (Musica.segura(n.inst)) q.dura = n.dur; synchronized (vozes) { if (vozes.size() < 96) vozes.add(q); } } t.t += B; if (t.t > p.fim) t.fim = true;
    }
    private void compor(final int estilo, final long seed, final boolean paraDisco) {
        compondo = true; fila.add(new Runnable() { @Override public void run() { try { Musica.Peca p = Musica.compor(estilo, seed); for (int i = 0; i < Musica.INST; i++) if (p.usa[i] && inst[i] == null) inst[i] = Musica.instrumento(i); Toca t = new Toca(); t.p = p; if (paraDisco) disco = t; else { musica = t; } } finally { compondo = false; } } });
    }
    private int humor(Cliente c) {
        if (c == null || c.w == null) return Musica.TITULO; Eu eu = c.eu; for (Entity e : c.w.entidades) if (e instanceof Mob && !e.morta && ((Mob) e).ehChefe() && ((Mob) e).vida > 0 && e.dist2(eu) < 44 * 44 && ((Mob) e).indole == Species.HOSTIL) return Musica.CHEFE; int d = c.w.dim.ambiente(); if (d > 0) return Musica.ABISMO + d - 1; if (c.w.dim.id >= 100) return Musica.SEMENTE; if (c.w.dim.temCeu && c.w.ceu(eu.bx(), eu.by() + 1, eu.bz()) < 3 && eu.y < 60) return Musica.CAVERNA; if (eu.criativo()) return Musica.CRIATIVO; long h = c.w.hora % 24000; return h > 13000 && h < 23000 ? Musica.NOITE : c.w.chuva > 0.4f ? Musica.CHUVA : Musica.DIA;
    }
    private void cuidarMusica(Cliente c, float dt) {
        int h = humor(c); Toca m = musica; boolean troca = (h == Musica.CHEFE) != (humorAtual == Musica.CHEFE) || (h == Musica.TITULO) != (humorAtual == Musica.TITULO); if (humorAtual < 0) troca = false; if (m != null && !m.fim) { if (troca && m.p.estilo != h) { m.alvo = 0; espera = h == Musica.CHEFE ? 0.4 : h == Musica.TITULO ? 1 : 14; } else if (disco != null) m.alvo = 0; else if (m.alvo == 0 && !troca && m.vol > 0.3f) m.alvo = 1; } else if (!compondo && disco == null) { espera -= dt; if (troca) espera = Math.min(espera, h == Musica.CHEFE ? 0.4 : h == Musica.TITULO ? 1 : 14); if (espera <= 0 && vg[MUSICA] > 0) { compor(h, h == Musica.SEMENTE && c != null && c.w != null ? c.w.dim.id * 7919L + c.seed + r.nextInt(3) : r.nextLong(), false); espera = h == Musica.CHEFE ? 0.6 : h == Musica.TITULO ? 6 : h == Musica.CRIATIVO ? 25 + r.nextInt(50) : 45 + r.nextInt(120); } } humorAtual = h;
    }
    private double prox; private long discoOnde; private int discoN = -1;
    /** Procura vitrolas ligadas por perto. */
    private void vitrolas(Cliente c) {
        double m = 52 * 52; com.triolevelup.sementerra.block.Stations.VitrolaBE v = null; int cx = Mth.floor(lx) >> 4, cz = Mth.floor(lz) >> 4; for (int a = -3; a <= 3; a++) for (int b = -3; b <= 3; b++) { Chunk q = c.w.chunk(cx + a, cz + b); if (q == null || q.bes.size == 0) continue; for (BlockEntity e : q.bes.values()) if (e instanceof com.triolevelup.sementerra.block.Stations.VitrolaBE && ((com.triolevelup.sementerra.block.Stations.VitrolaBE) e).disco >= 0) { double dx = e.x + 0.5 - lx, dy = e.y + 0.5 - ly, dz = e.z + 0.5 - lz, d = dx * dx + dy * dy + dz * dz; if (d < m) { m = d; v = (com.triolevelup.sementerra.block.Stations.VitrolaBE) e; } } }
        if (v == null) { if (disco != null) { disco.alvo = 0; if (disco.fim) disco = null; } discoN = -1; return; } long onde = (long) v.x << 32 ^ (long) v.z << 8 ^ v.y; if (v.disco != discoN || onde != discoOnde) { discoN = v.disco; discoOnde = onde; if (!compondo) compor(Musica.DISCO + v.disco, v.disco == 11 ? c.seed : 1000 + v.disco, true); else discoN = -1; } else if (disco != null && disco.fim && !compondo) compor(Musica.DISCO + v.disco, v.disco == 11 ? c.seed : 1000 + v.disco, true); float d = (float) Math.sqrt(m), g = Mth.clamp(1.15f - d / 48, 0, 1); g *= g; float pan = (float) ((v.x + 0.5 - lx) * Mth.cos(lyaw) + (v.z + 0.5 - lz) * Mth.sin(lyaw)) / Math.max(1, d) * Math.min(1, d / 5); dE = g * (1 - Math.max(0, pan) * 0.7f) * 1.2f; dD = g * (1 + Math.min(0, pan) * 0.7f) * 1.2f; synchronized (vozes) { if (disco != null) for (Voz q : vozes) if (q.grupo == MUSICA && q.eco > 0) { float s = q.ae + q.ad; if (s > 0) { q.ae = Math.min(q.ae, dE); q.ad = Math.min(q.ad, dD); } } }
    }

    // ------------------------------------------------------------------ ambiente
    private static final int[] LACOS = {Sons.L_CHUVA, Sons.L_VENTO, Sons.L_CAVERNA, Sons.L_AGUA, Sons.L_LAVA, Sons.L_FOGO, Sons.L_NOITE, Sons.L_SUBMERSO, Sons.L_VAZIO}; private final Voz[] laco = new Voz[LACOS.length]; private final float[] alvo = new float[LACOS.length]; private final double[][] onde = new double[LACOS.length][]; private double proxAmb, proxAve = 6, proxCav = 40; private volatile ClientWorld mundoAtual;
    private void manter() {
        for (int i = 0; i < LACOS.length; i++) { Voz q = laco[i]; float a = alvo[i]; if (q == null) { if (a < 0.01f) continue; short[] s = pega(LACOS[i]); if (s == null) continue; q = new Voz(); q.a = s; q.passo = 1; q.volta = true; q.grupo = AMBIENTE; q.p = r.nextInt(s.length / 2); laco[i] = q; synchronized (vozes) { vozes.add(q); } } double[] o = onde[i]; if (o != null) { q.mundo = true; q.x = o[0]; q.y = o[1]; q.z0 = o[2]; q.vol = a; q.raio = 14; } else { q.mundo = false; q.ae += (a - q.ae) * 0.05f; q.ad = q.ae; } if (a < 0.01f && q.e + q.d < 0.004f) { q.fora = true; q.ae = q.ad = 0; laco[i] = null; } }
    }
    private void ambiente(Cliente c, float dt) {
        ClientWorld w = c.w; Eu eu = c.eu; int x = eu.bx(), y = Mth.floor(eu.y + eu.olhos()), z = eu.bz(); float ceu = w.ceu(x, y, z) / 15f; int dim = w.dim.ambiente(); boolean fund = w.bloco(x, y, z).liquido; agua = fund ? 1 : 0; long h = w.hora % 24000; boolean noite = h > 13000 && h < 23000, sup = w.dim.temClima(); com.triolevelup.sementerra.world.Biome b = w.bioma(x, z);
        float chove = sup && b.chuva == com.triolevelup.sementerra.world.Biome.CHUVA ? w.chuva : 0; alvo[0] = fund ? 0 : chove * (0.16f + 0.42f * ceu); alvo[1] = fund ? 0 : w.dim.temCeu && dim == 0 ? ceu * (Mth.clamp((float) (eu.y - 88) / 90, 0, 1) * 0.55f + w.trovao * 0.3f + (b.chuva == com.triolevelup.sementerra.world.Biome.NEVE ? 0.12f + w.chuva * 0.3f : 0.03f)) : dim == 4 ? 0.12f : 0; alvo[2] = fund ? 0 : dim == 0 ? w.dim.temCeu && ceu < 0.15f && eu.y < 64 ? 0.4f : 0 : dim == 1 ? 0.42f : dim == 5 ? 0.24f : 0; alvo[6] = !fund && sup && noite && chove < 0.2f && b.temperatura > 0.3f && b.umidade > 0.25f ? ceu * 0.13f : 0; alvo[7] = fund ? 0.6f : 0; alvo[8] = fund ? 0 : dim == 2 ? 0.4f : dim == 3 || dim == 6 ? 0.2f : dim >= 7 ? 0.22f : 0;
        if (relogio > proxAmb) { proxAmb = relogio + 0.4; procura(w, eu, 3); procura(w, eu, 4); procura(w, eu, 5); sala(w, x, y, z); synchronized (vozes) { for (Voz q : vozes) if (q.mundo && !q.volta) q.abafa = q.abafa * 0.5f + paredes(q.x, q.y, q.z0) * 0.5f; } }
        if (sup && !noite && !fund && ceu > 0.5f && chove < 0.2f && b.umidade > 0.3f && relogio > proxAve) { proxAve = relogio + 3 + r.nextFloat() * 14; float a = r.nextFloat() * Mth.TAU, d = 9 + r.nextFloat() * 14; int s = r.nextInt(5); lancaAve(lx + Mth.cos(a) * d, ly + 5 + r.nextFloat() * 8, lz + Mth.sin(a) * d, s); } if (alvo[2] > 0.1f && relogio > proxCav) { proxCav = relogio + 50 + r.nextFloat() * 140; float a = r.nextFloat() * Mth.TAU; tocar(Som.CAVERNA, lx + Mth.cos(a) * 8, ly, lz + Mth.sin(a) * 8, 1, 0.9f + r.nextFloat() * 0.2f); }
    }
    private void lancaAve(double x, double y, double z, int s) { short[] a = pega(AVES[s]); if (a == null) return; Voz q = new Voz(); q.a = a; q.passo = 0.85f + r.nextFloat() * 0.4f; q.vol = 0.42f; q.raio = 32; q.mundo = true; q.x = x; q.y = y; q.z0 = z; q.grupo = AMBIENTE; q.eco = 1; posiciona(q); q.e = q.ae; q.d = q.ad; soma(q); }
    private static final int[] AVES = {ave(9), ave(10), ave(12), ave(14), ave(7)}; private static int ave(int g) { return Som.VOZ_DNA + ((Species.PIO | g << 4) << 2); }
    /** Acha a fonte mais próxima de água corrente (3), lava (4) ou fogo (5) sorteando blocos. */
    private void procura(ClientWorld w, Eu eu, int q) {
        double[] o = onde[q]; int bx = eu.bx(), by = eu.by() + 1, bz = eu.bz(); double m = 1e9; double[] a = null; if (o != null && serve(w, Mth.floor(o[0]), Mth.floor(o[1]), Mth.floor(o[2]), q)) { a = o; m = (o[0] - lx) * (o[0] - lx) + (o[1] - ly) * (o[1] - ly) + (o[2] - lz) * (o[2] - lz); if (m > 200) { a = null; m = 1e9; } } for (int i = 0; i < 90; i++) { int x = bx + r.nextInt(19) - 9, y = by + r.nextInt(13) - 6, z = bz + r.nextInt(19) - 9; if (!serve(w, x, y, z, q)) continue; double d = (x + 0.5 - lx) * (x + 0.5 - lx) + (y + 0.5 - ly) * (y + 0.5 - ly) + (z + 0.5 - lz) * (z + 0.5 - lz); if (d < m) { m = d; a = new double[]{x + 0.5, y + 0.5, z + 0.5}; } } if (a != null) onde[q] = a; alvo[q] = a == null ? 0 : q == 3 ? 0.5f : q == 4 ? 0.75f : 0.8f;
    }
    private static boolean serve(ClientWorld w, int x, int y, int z, int q) { Block b = w.bloco(x, y, z); return q == 3 ? b == Blocks.AGUA && w.meta(x, y, z) != 0 : q == 4 ? b == Blocks.LAVA && w.id(x, y + 1, z) == 0 : b.key.equals("fogo") || b.key.startsWith("fogueira") && w.meta(x, y, z) != 0; }
    /** Mede o lugar com alguns raios: corredor, salão ou céu aberto mudam o eco. */
    private void sala(ClientWorld w, int x, int y, int z) { int[][] d = {{0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}}; float s = 0; int teto = 0, bate = 0; for (int i = 0; i < d.length; i++) { int k = 1; while (k < 26 && !w.bloco(x + d[i][0] * k, y + d[i][1] * k, z + d[i][2] * k).opaco) k++; s += k; if (k < 26) { bate++; if (d[i][1] > 0) teto++; } } s /= d.length; float f = teto / 5f * bate / 9f; salaT = 0.35f + Math.min(2.6f, s * 0.17f) * f; molhado = 0.03f + f * Mth.clamp(0.10f + s * 0.035f, 0, 0.5f); }

    /** Chamado a cada quadro: posição do ouvinte, ambiente e música. */
    public void ouvir(Cliente c, float dt) {
        relogio += dt; if (c != null && c.w != null) { Eu eu = c.eu; lx = eu.x; ly = eu.y + eu.olhos(); lz = eu.z; lyaw = eu.yaw * Mth.RAD; tem = true; mundoAtual = c.w; ambiente(c, dt); if (relogio > prox) { prox = relogio + 0.3; vitrolas(c); } } else { if (tem) calarMundo(); tem = false; mundoAtual = null; java.util.Arrays.fill(alvo, 0); agua = 0; molhado = 0.03f; if (disco != null) { disco.alvo = 0; if (disco.fim) disco = null; } } manter(); synchronized (vozes) { for (Voz q : vozes) if (q.mundo) posiciona(q); } cuidarMusica(c, dt);
    }
    private void calarMundo() { synchronized (vozes) { for (Voz q : vozes) if (q.mundo) { q.mundo = false; q.ae = q.ad = 0; q.fora = true; } } for (int i = 0; i < laco.length; i++) { onde[i] = null; if (laco[i] != null) { laco[i].fora = true; laco[i].ae = laco[i].ad = 0; laco[i] = null; } } }
    public void calar() { calarMundo(); tem = false; mundoAtual = null; if (disco != null) disco.alvo = 0; }

    /** Para testes: mistura sem placa de som. */
    short[] bloco() { mistura(); return saida; }
}
