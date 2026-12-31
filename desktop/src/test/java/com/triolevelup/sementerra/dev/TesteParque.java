package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.auto.Maq;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.entity.Carrinho;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Robo;
import com.triolevelup.sementerra.entity.Veiculo;
import com.triolevelup.sementerra.gen.Parques;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.server.Canteiro;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.server.ServerPlayer;
import com.triolevelup.sementerra.server.WorldS;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.world.BlockEntity;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;

/** O Parque de verdade: abre o mundo pronto, corre o tempo e confere pavilhão por pavilhão. */
public final class TesteParque {
    static GameServer s; static Cliente c; static WorldS w; static ServerPlayer p; static int ok, falhas;
    static void certo(String n, boolean v, Object e) { if (v) ok++; else falhas++; System.out.println((v ? "  ok    " : "  FALHA ") + n + "  [" + e + "]"); }
    interface Passo { void faz() throws Exception; }
    static void la(final Passo q) throws Exception { final CountDownLatch l = new CountDownLatch(1); final Throwable[] t = new Throwable[1]; s.tarefas.add(() -> { try { q.faz(); } catch (Throwable e) { t[0] = e; } l.countDown(); }); while (l.getCount() > 0) { c.tick(); Thread.sleep(1); } if (t[0] != null) { t[0].printStackTrace(System.out); certo("sem exceção", false, t[0]); } }
    static void corre(int n) throws Exception { s.turbo = n; while (s.turbo > 0) { c.tick(); Thread.sleep(1); } }
    static Canteiro ala(int i) { return new Canteiro(w, null, Parques.ox(i), Parques.Y + 1, Parques.oz(i)); }
    static int conta(BlockEntity e, String k) { if (e == null || e.inv() == null) return -1; Inv i = e.inv(); int n = 0; for (int j = 0; j < i.size(); j++) if (i.get(j) != null && (k == null || i.get(j).item.key.equals(k))) n += i.get(j).n; return n; }
    static int me(Canteiro q, int a, int h, int d) { return w.meta(q.x + a, q.y + h, q.z + d); }
    static int soma(Class<?> k) { int n = 0; for (Entity e : w.entidades) if (k.isInstance(e) && !e.morta) n++; return n; }
    static void abre(File f) throws Exception {
        s = new GameServer(f); s.iniciar(); c = new Cliente(s.ligarLocal(), "Ana", 11, 9); long t0 = System.currentTimeMillis(); while (c.w == null) { c.tick(); Thread.sleep(5); } for (int i = 0; i < 30; i++) { c.tick(); Thread.sleep(10); }
        p = s.jogadores.get(0); w = (WorldS) p.w; System.out.println("aberto em " + (System.currentTimeMillis() - t0) + " ms");
    }
    static void vai(final double x, final double y, final double z) throws Exception {
        la(() -> { p.modo = 3; p.voando = true; p.pos(x, y, z); }); long t0 = System.currentTimeMillis(); final boolean[] pr = {false}; while (!pr[0] && System.currentTimeMillis() - t0 < 30000) { la(() -> { pr[0] = true; for (int a = -6; a <= 6; a++) for (int b = -6; b <= 6; b++) if (!w.completa((Parques.CX >> 4) + a, (Parques.CZ >> 4) + b)) pr[0] = false; }); Thread.sleep(15); }
        System.out.println("parque carregado: " + pr[0] + " em " + (System.currentTimeMillis() - t0) + " ms");
    }

    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); File raiz = new File(a[0]); raiz.mkdirs(); String partes = a.length > 1 ? a[1] : "maquinas trem refaz"; for (File f : raiz.listFiles()) if (f.isDirectory()) com.triolevelup.sementerra.server.Save.apagar(f);
        File f = GameServer.parque(raiz); certo("abrir de novo usa o mesmo mundo", GameServer.parque(raiz).equals(f), f.getName()); abre(f); certo("nasce em frente ao portão", Math.abs(p.x - Parques.CX) < 6 && Math.abs(p.z - Parques.CZ - 62) < 7 && p.y >= Parques.Y + 1 && p.y < Parques.Y + 3, (int) p.x + " " + (int) p.y + " " + (int) p.z); certo("modo criativo", p.criativo(), p.modo);
        vai(Parques.CX + 0.5, Parques.Y + 30, Parques.CZ + 0.5); s.manual = true; corre(120); final StringBuilder falta = new StringBuilder(); for (int i = 0; i < Parques.ALAS; i++) if (!s.parque.montado(i)) falta.append(Parques.nome(i)).append(' '); certo("15 pavilhões montados em 6 s", falta.length() == 0, falta);
        if (partes.contains("maquinas")) maquinas(); if (partes.contains("trem")) trem(); if (partes.contains("refaz")) refaz(f);
        String er = String.valueOf(s.erros()); certo("servidor sem erros", er.equals("{}"), er); s.manual = false; s.parar(); System.out.println(ok + " certos, " + falhas + " falhas"); System.exit(falhas > 0 ? 1 : 0);
    }

    static void maquinas() throws Exception {
        corre(700); System.out.println("— água e vento"); la(() -> { Canteiro q = ala(3); int[] x = {-6, -2, 3, 8, 12}; for (int i = 0; i < 5; i++) { float r = q.maq(x[i], 3, -6).rpm; certo("roda " + q.bl(x[i], 3, -6).key + (i == 4 ? " espera a noite" : " gira"), i == 4 ? r == 0 : Math.abs(r) > 0, r + " rpm"); if (i < 4) certo("lâmpada dela acesa", (me(q, x[i], 0, -4) & 8) != 0, me(q, x[i], 0, -4)); } certo("moinho gira a mó", Math.abs(q.maq(-11, 1, -9).rpm) > 0, q.maq(-11, 1, -9).info()); certo("e faz farinha", conta(q.be(-11, 1, -9), "farinha") > 0, conta(q.be(-11, 1, -9), "farinha")); });
        System.out.println("— engrenagens"); final int[] fz = {0, 0, 0}; /* a cada 48 a caixa é esvaziada: vale o maior de vários instantes */ for (int i = 0; i < 12; i++) { corre(10); la(() -> { Canteiro q = ala(4); fz[0] = Math.max(fz[0], conta(q.be(2, 1, -6), "ferro_placa")); fz[1] = Math.max(fz[1], conta(q.be(4, 1, -6), "carvalho_tabuas")); fz[2] = Math.max(fz[2], conta(q.be(6, 1, -6), "ferro_po")); }); } la(() -> { Canteiro q = ala(4); certo("prensa faz placas", fz[0] > 0, fz[0]); certo("serra faz tábuas", fz[1] > 0, fz[1]); certo("triturador faz pó", fz[2] > 0, fz[2]); int n = 0; for (int k = -13; k <= -4; k++) n += Math.max(0, conta(q.be(k, 0, -2), null)) + Math.max(0, conta(q.be(k + 1, 0, 1), null)); certo("itens rodando na esteira", n >= 3, n); certo("plantadeira plantou", q.bl(10, 1, -5).key.startsWith("cultivo") || q.bl(10, 1, -4).key.startsWith("cultivo") || q.bl(10, 1, -3).key.startsWith("cultivo"), q.bl(10, 1, -4).key); });
        System.out.println("— rubrita"); la(() -> rubrita()); final int[] antes = {0}; la(() -> { Canteiro q = ala(5); antes[0] = me(q, 4, 0, -8); certo("passagem começa fechada", q.bl(10, 0, -12).key.equals("concreto_vermelho") && q.bl(11, 1, -12).key.equals("concreto_vermelho"), q.bl(10, 0, -12).key + " " + q.bl(11, 1, -12).key); q.usa(13, 1, -7); }); corre(45); la(() -> { Canteiro q = ala(5); certo("contador andou", me(q, 4, 0, -8) != antes[0], antes[0] + " -> " + me(q, 4, 0, -8)); certo("a alavanca abre a passagem", q.bl(10, 0, -12).ar() && q.bl(11, 1, -12).ar(), q.bl(10, 0, -12).key); q.usa(13, 1, -7); }); corre(20); la(() -> { Canteiro q = ala(5); certo("e fecha de novo", !q.bl(10, 0, -12).ar() && !q.bl(11, 0, -12).ar(), q.bl(10, 0, -12).key); });
        musica();
        System.out.println("— eletricidade"); la(() -> { Canteiro q = ala(6); int n = 0; for (int h = 0; h < 4; h++) n += me(q, -12, h, -6) >> 3 & 1; int m = 0; for (int k = 9; k <= 12; k++) m += me(q, k, 0, -5) >> 3 & 1; certo("letreiros acesos", n == 4 && m == 4, n + " + " + m + " " + q.be(9, 0, -5).info()); certo("forno elétrico derrete ferro", conta(q.be(-8, 0, -3), "ferro_lingote") > 0, conta(q.be(-8, 0, -3), "ferro_lingote")); certo("bateria carregando", ((Maq.MaqBE) q.be(4, 0, -3)).en > 0 || conta(q.be(4, 0, -3), "bateria") > 0, q.be(4, 0, -3).info()); certo("reator frio e ligado", q.bl(-1, 0, -6).key.equals("reator_nuclear") && q.maq(-1, 0, -6).fq > 2000, q.be(-1, 0, -6).info()); certo("turbina no vento", q.maq(3, 6, -7) != null, q.be(3, 6, -7).info()); });
        System.out.println("— vapor e fluidos"); la(() -> { Canteiro q = ala(7); certo("caldeira com vapor", q.maq(-4, 1, -7).fq > 0 || q.maq(1, 1, -7).fq > 0, q.be(-4, 1, -7).info() + " | " + q.be(1, 1, -7).info()); certo("lâmpada da turbina", (me(q, 2, 0, -7) & 8) != 0, q.be(2, 0, -7).info()); certo("motor a vapor gira", Math.abs(q.maq(0, 1, -5).rpm) > 0, q.be(0, 1, -5).info()); certo("refinaria trabalha", q.maq(6, 0, -7).fq > 0 || q.maq(8, 0, -7).fq > 0, q.be(6, 0, -7).info() + " | " + q.be(8, 0, -7).info()); certo("biodigestor enche o tanque", q.maq(6, 1, -5).fq > 0 || q.maq(4, 1, -5).fq > 0, q.be(6, 1, -5).info()); });
        System.out.println("— tubos"); final int[] vi = new int[4]; final int[] erra = {0}; final String[] g = {"ferro_lingote", "carvalho_tabuas", "maca", "diamante"}; for (int k = 0; k < 24; k++) { corre(16); la(() -> { Canteiro q = ala(8); for (int i = 0; i < 4; i++) { int n = conta(q.be(-6 + i * 5, 1, -6), g[i]); vi[i] = Math.max(vi[i], n); if (conta(q.be(-6 + i * 5, 1, -6), null) != n) erra[0]++; } }); } la(() -> { Canteiro q = ala(8); certo("filtros separam tudo", erra[0] == 0 && vi[0] > 20 && vi[1] > 20 && vi[2] > 20 && vi[3] > 20, vi[0] + " " + vi[1] + " " + vi[2] + " " + vi[3] + ", no baú errado " + erra[0]); w.soltar(new ItemStack(com.triolevelup.sementerra.item.Items.get("coco"), 3), q.x - 4 + 0.5, q.y + 1.2, q.z - 0.5); }); corre(60); la(() -> certo("coletor engole o que cai", conta(ala(8).be(-1, 0, -1), "coco") == 3, conta(ala(8).be(-1, 0, -1), "coco")));
        System.out.println("— magia, lasers, robôs"); la(() -> { Canteiro q = ala(9); certo("piscina com mana", q.maq(0, 0, -6).en > 20000, q.be(0, 0, -6).info()); q = ala(10); StringBuilder b = new StringBuilder(); int n = 0; for (int[] k : new int[][]{{-3, -9}, {-3, -6}, {12, -8}, {12, -5}, {12, 1}, {6, -7}}) { int v = w.sinalEm(q.x + k[0] + (k[0] == 6 ? 1 : 1), q.y, q.z + k[1]); String t = q.be(k[0], 0, k[1]) == null ? "?" : q.be(k[0], 0, k[1]).info(); b.append(k[0]).append(',').append(k[1]).append('=').append(v).append(' ').append(t).append("; "); if (v > 0) n++; } certo("receptores recebem luz", n >= 5, b); q = ala(11); certo("três robôs", soma(Robo.class) == 3, soma(Robo.class)); });
        final int[] fo = {0, 0, 0, 0, 0, 0, 0}; for (int i = 0; i < 700; i++) { corre(1); fo[4]++; la(() -> { Canteiro q = ala(11); int fl = conta(q.be(4, 3, -9), "flecha"); if (fl < fo[3]) fo[0]++; fo[3] = fl; fo[6] = Math.max(fo[6], conta(q.be(-6, 4, -9), "maca")); for (Entity e : w.entidades) if (e instanceof Mob && !e.morta && ((Mob) e).vida > 0 && ((Mob) e).esp.key.equals("mumia") && e.y > q.y - 5 && Math.hypot(e.x - Parques.CX, e.z - Parques.CZ) < 90) { fo[1]++; fo[4] = 0; if (e.y > q.y - 0.9 || e.x < q.x + 5 || e.x > q.x + 10 || e.z < q.z - 8 || e.z > q.z - 3) fo[2]++; } fo[5] = Math.max(fo[5], fo[4]); }); }
        la(() -> { Canteiro q = ala(11); certo("drone leva caixas", fo[6] > 0, fo[6]); certo("torreta acerta a múmia do fosso", fo[0] >= 3 && fo[1] < 500, fo[0] + " tiros"); certo("sempre volta uma múmia", fo[1] > 0 && fo[5] < 300, fo[1] + " de 700 ticks com múmia, no máximo " + fo[5] + " seguidos sem"); certo("ninguém escapa do fosso", fo[2] == 0, fo[2] + " ticks fora"); certo("oito veículos nas vagas", soma(Veiculo.class) == 8, soma(Veiculo.class)); for (Entity e : w.entidades) if (e instanceof Veiculo) { e.morta = true; break; } }); corre(230); la(() -> certo("vaga vazia ganha outro", soma(Veiculo.class) == 8, soma(Veiculo.class)));
        System.out.println("— noite"); c.falar("/hora 15000"); corre(4); final int[] fg = {0}; for (int i = 0; i < 24; i++) { corre(8); la(() -> { for (Entity e : w.entidades) if (e instanceof Projetil && ((Projetil) e).qual == Projetil.FOGUETE) fg[0]++; }); } la(() -> { certo("fogos à noite", fg[0] > 4, fg[0]); certo("roda estelar gira à noite", Math.abs(ala(3).maq(12, 3, -6).rpm) > 0, ala(3).maq(12, 3, -6).rpm); int h = 0; for (Entity e : w.entidades) if (e instanceof Mob && ((Mob) e).esp.indole == com.triolevelup.sementerra.entity.Species.HOSTIL && !((Mob) e).esp.key.equals("mumia") && e.y > Parques.Y - 2 && Math.hypot(e.x - Parques.CX, e.z - Parques.CZ) < 90) h++; certo("nenhum monstro solto", h == 0, h); });
    }
    static void rubrita() throws Exception {
        Canteiro q = ala(5); String[] n = {"E", "OU", "OU-exclusivo", "NÃO-E"}; boolean[][] v = {{false, false, false, true}, {false, true, true, true}, {false, true, true, false}, {true, true, true, false}};
        for (int i = 0; i < 4; i++) { int a = -12 + i * 4; StringBuilder b = new StringBuilder(); boolean bom = true; for (int k = 0; k < 4; k++) { liga(q, a - 1, (k & 1) != 0); liga(q, a + 1, (k & 2) != 0); for (int t = 0; t < 8; t++) s.passo(); boolean l = q.bl(a, 1, -9).key.contains("lampada") && w.luzBloco(q.x + a, q.y + 1, q.z - 8) >= 12; b.append(l ? '1' : '0'); if (l != v[i][k]) bom = false; } certo("porta " + n[i], bom, b); liga(q, a - 1, false); liga(q, a + 1, false); }
    }
    private static void liga(Canteiro q, int a, boolean v) { if ((me(q, a, 0, -8) & 8) != 0 != v) q.usa(a, 0, -8); }
    /** Aperta o botão e marca em que tick cada nota toca. */
    static void musica() throws Exception {
        final Canteiro q = ala(5); final List<int[]> notas = new ArrayList<int[]>(); la(() -> { for (int c0 : new int[]{-5, -2, 0}) for (int k = 0; k < 27; k++) { int a = c0 == -2 ? 13 - k : -13 + k; if (q.bl(a, -1, c0).key.equals("bloco_nota")) notas.add(new int[]{a, c0, -1, me(q, a, -1, c0) & 31}); } certo("30 notas no chão", notas.size() == 30, notas.size()); q.usa(-13, 0, -5); });
        for (int t = 1; t <= 300; t++) { final int T = t; la(() -> { s.passo(); for (int[] n : notas) if (n[2] < 0 && (me(q, n[0], -1, n[1]) & 32) != 0) n[2] = T; }); }
        int[] dur = {4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 6, 2, 8, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 6, 2, 8}; StringBuilder b = new StringBuilder(); boolean bom = notas.size() == 30; for (int i = 0; i < notas.size(); i++) { b.append(notas.get(i)[2]).append(' '); if (i > 0 && notas.get(i)[2] - notas.get(i - 1)[2] != dur[i - 1] * 2) bom = false; } certo("Ode à Alegria no tempo certo", bom, b);
    }

    static void trem() throws Exception {
        System.out.println("— trem"); final int X = Parques.CX, Y = Parques.Y + 1 + Parques.EST_H, Z = Parques.CZ + Parques.EST_V; final Carrinho[] k = new Carrinho[1]; corre(80); la(() -> { for (Entity e : w.entidades) if (e instanceof Carrinho) k[0] = (Carrinho) e; certo("um carrinho espera na estação", soma(Carrinho.class) == 1 && Math.abs(k[0].x - X - 0.5) < 1.6, k[0] == null ? "nenhum" : k[0].x + " " + k[0].z); if (k[0] != null) { p.modo = 1; p.voando = false; p.montar(k[0]); } });
        final int[] r = {0, 0, 999, 0}; final double[] mx = {0}; for (int t = 1; t < 1500 && r[1] == 0; t++) { final int T = t; la(() -> { s.passo(); Carrinho q = k[0]; if (r[0] == 0 && q.x < X - 3) r[0] = T; if (q.y > mx[0]) mx[0] = q.y; if (r[0] > 0 && T > r[0] + 100 && Math.abs(q.x - X - 0.5) < 1.6 && Math.abs(q.z - Z - 0.5) < 1) r[1] = T; if (p.montaria != q) r[3]++; }); }
        la(() -> { certo("parte sozinho", r[0] > 0 && r[0] < 120, r[0]); certo("dá a volta inteira", r[1] > 0, (r[1] - r[0]) / 20f + " s"); certo("sobe a ladeira", mx[0] > Y + 8, mx[0] - Y); certo("ninguém cai do carrinho", r[3] == 0, r[3]); }); corre(60); la(() -> { certo("para na estação", Math.abs(k[0].x - X - 0.5) < 1.6 && Math.hypot(k[0].vx, k[0].vz) < 0.05, k[0].x + " " + k[0].z); p.desmontar(); p.modo = 3; p.voando = true; p.pos(X + 0.5, Y + 20, Parques.CZ); }); corre(40); la(() -> certo("sobra um carrinho só", soma(Carrinho.class) == 1, soma(Carrinho.class)));
    }

    /** Parte fixa dos pavilhões (paredes e piso), sem as plantas. */
    static int[] parede() { int[] r = new int[Parques.ALAS * 29 * 11]; int k = 0; for (int i = 0; i < Parques.ALAS; i++) { Canteiro q = ala(i); for (int a = -14; a <= 14; a++) { for (int y = 0; y <= 6; y++) r[k++] = i == 5 && a > 6 || i == 2 ? 0 : w.id(q.x + a, q.y + y, q.z - 12); for (int c0 = 3; c0 <= 6; c0++) r[k++] = w.id(q.x + a, q.y - 1, q.z + c0); } } return r; }
    static int difere(int[] a, int[] b) { int n = 0; for (int i = 0; i < a.length; i++) if (a[i] != b[i]) n++; return n; }
    static TreeMap<String, Integer> censo() { TreeMap<String, Integer> m = new TreeMap<String, Integer>(); for (Entity e : w.entidades) if (e instanceof Mob && !e.morta && ((Mob) e).persistente && !((Mob) e).esp.key.equals("mumia") && Math.hypot(e.x - Parques.CX, e.z - Parques.CZ) < 86) m.merge(((Mob) e).esp.key, 1, Integer::sum); return m; }
    static void refaz(File f) throws Exception {
        System.out.println("— refazer e guardar"); final int[][] h = {null}; final TreeMap<?, ?>[] z = {null, null}; la(() -> { h[0] = parede(); z[0] = censo(); com.triolevelup.sementerra.util.Rng r = new com.triolevelup.sementerra.util.Rng(4); for (int i = 0; i < Parques.ALAS; i++) { Canteiro q = ala(i); for (int n = 0; n < 900; n++) w.por(q.x + r.range(-14, 14), q.y + r.range(-1, 6), q.z + r.range(-12, 6), 0, 0, false); } certo("estragou bastante", difere(parede(), h[0]) > 300, difere(parede(), h[0]) + " blocos"); }); c.falar("/parque refazer");
        corre(260); la(() -> { certo("paredes e pisos de volta", difere(parede(), h[0]) == 0, difere(parede(), h[0]) + " diferentes"); boolean m = true; for (int i = 0; i < Parques.ALAS; i++) m &= s.parque.montado(i); certo("máquinas remontadas", m && !s.parque.refazendo(), m); certo("bichos e robôs sem repetir", soma(Robo.class) == 3 && censo().equals(z[0]), z[0] + " -> " + censo() + ", robôs " + soma(Robo.class)); }); corre(300); la(() -> { certo("roda d'água voltou a girar", Math.abs(ala(3).maq(-6, 3, -6).rpm) > 0, ala(3).maq(-6, 3, -6).rpm); z[1] = censo(); });
        final int v = soma(Veiculo.class); s.manual = false; String er = String.valueOf(s.erros()); certo("servidor sem erros antes de fechar", er.equals("{}"), er); s.parar(); abre(f); vai(Parques.CX + 0.5, Parques.Y + 30, Parques.CZ + 0.5); s.manual = true; corre(120); la(() -> { boolean m = true; for (int i = 0; i < Parques.ALAS; i++) m &= s.parque.montado(i); certo("reabrir lembra o que está montado", m, m); certo("nada em dobro ao reabrir", soma(Robo.class) == 3 && soma(Veiculo.class) == v && soma(Carrinho.class) <= 1 && censo().equals(z[1]), soma(Robo.class) + " robôs, " + soma(Veiculo.class) + "/" + v + " veículos, " + z[1] + " -> " + censo()); });
    }
}
