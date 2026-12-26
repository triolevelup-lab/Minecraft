package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.Msg;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Dimension;
import com.triolevelup.sementerra.world.World;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.locks.LockSupport;

/** O jogo de verdade: roda a 20 passos por segundo numa thread própria, tanto sozinho quanto para a sala toda. */
public final class GameServer implements Runnable {
    public final Save save; public String nome = "Mundo", dono = "Jogador"; public long seed; public int modo, dificuldade = 2;
    public boolean hardcore, caos, trapacas = true, manterItens, fogoEspalha = true, explosoesQuebram = true, pvp = true, monstros = true;
    public long tempo, hora = 1000; int nx, ny, nz; float chuva, trovao; private int clima, tClima = 12000;
    /** Estatísticas do mundo. */
    public long quebras, colocados, mortes;
    final LinkedHashMap<Integer, WorldS> mundos = new LinkedHashMap<Integer, WorldS>();
    /** Trabalhos de outras threads para rodar no próximo tick. */
    public final java.util.concurrent.ConcurrentLinkedQueue<Runnable> tarefas = new java.util.concurrent.ConcurrentLinkedQueue<Runnable>();
    /** Teleportadores do mundo: d (dimensão), x, y, z, c (canal). */
    final ArrayList<Data> teles = new ArrayList<Data>();
    public final ArrayList<ServerPlayer> jogadores = new ArrayList<ServerPlayer>(); volatile int quantos;
    final Viagens viagens = new Viagens(this); Caos caosM; private Rede rede;
    final ExecutorService fabrica;
    private final ConcurrentLinkedQueue<Conn> novos = new ConcurrentLinkedQueue<Conn>(); private final ArrayList<Conn> mudos = new ArrayList<Conn>(); private final Map<Conn, Long> desde = new HashMap<Conn, Long>();
    private volatile boolean rodando = true, pausado; private volatile Thread th; private int eid = 1; private Data info;
    /** Tempo médio de um passo, em milissegundos. */
    /** Mundo de enfeite (fundo do título): nada vai para o disco. */
    public volatile boolean descartavel;
    public volatile float ms; public volatile boolean pronto, terminou;

    /** Abre (ou começa) o mundo guardado na pasta. */
    public GameServer(File pasta) {
        com.triolevelup.sementerra.item.Items.init();
        save = new Save(pasta); info = save.lerDados("mundo.dat"); if (info == null) info = new Data();
        nome = info.s("nome", pasta.getName()); seed = info.l("seed", Rng.hash(System.nanoTime(), 7)); modo = info.i("modo"); hardcore = info.b("hardcore"); caos = info.b("caos"); dificuldade = info.i("dif", 2); trapacas = info.i("cmd", 1) != 0; tempo = info.l("tempo"); hora = info.l("hora", 1000); clima = info.i("clima"); tClima = info.i("tClima", 12000 + new Rng(seed).nextInt(12000));
        teles.addAll(info.list("teles")); manterItens = info.b("rItens"); fogoEspalha = info.i("rFogo", 1) != 0; explosoesQuebram = info.i("rExp", 1) != 0; pvp = info.i("rPvp", 1) != 0; monstros = info.i("rMon", 1) != 0; quebras = info.l("eQ"); colocados = info.l("eC"); mortes = info.l("eM"); chuva = clima > 0 ? 1 : 0; trovao = clima > 1 ? 1 : 0; caosM = new Caos(this);
        int n = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 2)); fabrica = Executors.newFixedThreadPool(n, new ThreadFactory() { @Override public Thread newThread(Runnable r) { Thread t = new Thread(null, r, "gerador", 1 << 20); t.setDaemon(true); t.setPriority(Thread.NORM_PRIORITY - 1); return t; } });
    }

    /** Cria a pasta de um mundo novo e devolve-a. */
    public static File criar(File raiz, String nome, long seed, int modo, boolean hardcore, boolean caos, int dif, boolean cmd) throws IOException { return criar(raiz, nome, seed, modo, hardcore, caos, dif, cmd, null); }
    /** "lugar" = {x, z} onde nascer (o jogo procura a terra firme mais próxima), ou null para o lugar de sempre. */
    public static File criar(File raiz, String nome, long seed, int modo, boolean hardcore, boolean caos, int dif, boolean cmd, int[] lugar) throws IOException {
        String base = Save.limpo(nome.trim().isEmpty() ? "mundo" : nome.trim()); File f = new File(raiz, base); for (int k = 2; f.exists(); k++) f = new File(raiz, base + "-" + k); if (!f.mkdirs()) throw new IOException("Não foi possível criar a pasta do mundo");
        Data d = new Data(); if (lugar != null) d.put("lx", lugar[0]).put("lz", lugar[1]);
        Save.gravarFicha(f, d.put("nome", nome.trim().isEmpty() ? "Mundo" : nome.trim()).put("seed", seed).put("modo", modo).put("hardcore", hardcore).put("caos", caos).put("dif", dif).put("cmd", cmd).put("criado", System.currentTimeMillis()).put("jogado", System.currentTimeMillis())); return f;
    }

    /** O mundo pronto do Parque: criativo, sem monstros soltos, fogo e explosões não estragam nada. Devolve o que já existe ou cria um. */
    public static File parque(File raiz) throws IOException {
        File[] l = raiz.listFiles(); if (l != null) for (File f : l) { Data d = Save.ficha(f); if (d != null && d.b("oParque")) return f; }
        File f = criar(raiz, "Parque Sementerra", com.triolevelup.sementerra.gen.Parques.SEMENTE, Player.CRIATIVO, false, false, 1, true); Data d = Save.ficha(f); Save.gravarFicha(f, d.put("oParque", true).put("rMon", 0).put("rFogo", 0).put("rExp", 0).put("rItens", true).put("hora", 1500L).put("tClima", 200000)); return f;
    }
    public void iniciar() { Thread t = new Thread(null, this, "servidor", 4 << 20); t.setDaemon(true); th = t; t.start(); }
    /** Passos a dar sem esperar o relógio (testes). */
    public volatile int turbo; /** Com true, o tempo só passa quando se pede com turbo. */ public volatile boolean manual;
    void acordar() { Thread t = th; if (t != null) LockSupport.unpark(t); }
    /** Pede para salvar e parar; espera até tudo estar no disco. */
    public void parar() { rodando = false; acordar(); Thread t = th; if (t != null && t != Thread.currentThread()) try { t.join(60000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }

    // ------------------------------------------------------------------ ligações
    /** Liga o jogador deste aparelho. */
    public Conn ligarLocal() { Conn[] p = Conn.par(); chegou(p[1]); return p[0]; }
    void chegou(Conn c) { c.acorda = new Runnable() { @Override public void run() { acordar(); } }; novos.add(c); acordar(); }
    /** Abre para a rede Wi-Fi; devolve a porta. */
    public synchronized int abrirRede(String dono) throws IOException { this.dono = dono; if (rede == null) rede = new Rede(this); return rede.porta; }
    public synchronized void fecharRede() { if (rede != null) { rede.fechar(); rede = null; } }
    public synchronized int porta() { return rede == null ? 0 : rede.porta; }
    public String nomeModo() { return hardcore ? "Hardcore" : caos ? "Caos" : Player.MODOS[Math.max(0, Math.min(2, modo))]; }
    void pausar(ServerPlayer p, boolean v) { pausado = v && jogadores.size() == 1 && p.c.local() && porta() == 0; if (pausado) { salvarJogador(p); salvarInfo(); } }
    public boolean pausado() { return pausado; }

    // ------------------------------------------------------------------ laço
    @Override public void run() {
        th = Thread.currentThread();
        try { comecar(); } catch (Throwable e) { erro("abrir o mundo", e); }
        pronto = true; long prox = System.nanoTime(); int salvo = 0;
        while (rodando) {
            receber(); for (Runnable r; (r = tarefas.poll()) != null; ) try { r.run(); } catch (Throwable e) { erro("tarefa", e); } long t = System.nanoTime(); if (turbo > 0) { turbo--; prox = t; } else if (manual || t < prox) { LockSupport.parkNanos(manual ? 500000L : Math.min(prox - t, 20000000L)); continue; }
            if (!pausado || jogadores.size() != 1) try { tick(); } catch (Throwable e) { erro("tick", e); } else if (salvo++ % 200 == 199) for (WorldS w : mundos.values()) w.salvarAlguns(20);
            float d = (System.nanoTime() - t) / 1e6f; ms += (d - ms) * 0.05f; prox += 50000000L; if (System.nanoTime() - prox > 1000000000L) prox = System.nanoTime();
        }
        fecharRede(); for (ServerPlayer p : new ArrayList<ServerPlayer>(jogadores)) { p.manda(Conn.msg(Msg.TCHAU).str("O anfitrião fechou o mundo")); salvarJogador(p); } if (!descartavel) { for (WorldS w : mundos.values()) w.salvarTudo(); salvarInfo(); } for (ServerPlayer p : jogadores) p.c.fechar("O anfitrião fechou o mundo"); fabrica.shutdownNow(); save.fechar(); terminou = true;
    }
    /** O zelador do Parque Sementerra (só no mundo daquela semente). */
    public Parque parque; int climaAgora() { return clima; }
    private void comecar() { WorldS w = mundo(0); if (seed == com.triolevelup.sementerra.gen.Parques.SEMENTE) parque = new Parque(this, info.i("parque")); if (!info.has("nx")) { int[] n = info.has("lx") ? w.ger.nascerPerto(info.i("lx"), info.i("lz")) : w.ger.nascimento(); nx = n[0]; ny = n[1]; nz = n[2]; info.put("nx", nx).put("ny", ny).put("nz", nz); } else { nx = info.i("nx"); ny = info.i("ny"); nz = info.i("nz"); } }

    public WorldS mundo(int dim) { WorldS w = mundos.get(dim); if (w == null) { w = new WorldS(this, Dimension.get(dim)); w.tempo = tempo; w.hora = hora; mundos.put(dim, w); } return w; }
    int novoEid() { return eid++; }

    private void receber() {
        Conn c; while ((c = novos.poll()) != null) { mudos.add(c); desde.put(c, System.currentTimeMillis()); }
        for (int i = 0; i < mudos.size(); i++) { c = mudos.get(i); Object o = c.recebe(); if (o instanceof Buf) { mudos.remove(i--); desde.remove(c); try { entrar(c, (Buf) o); } catch (RuntimeException e) { erro("entrada de jogador", e); c.fechar("Falha ao entrar"); } } else if (!c.aberta() || System.currentTimeMillis() - desde.get(c) > 15000) { mudos.remove(i--); desde.remove(c); c.fechar("Sem resposta"); } }
        for (int i = 0; i < jogadores.size(); i++) { ServerPlayer p = jogadores.get(i); Object o; int n = 0; while (n++ < 400 && (o = p.c.recebe()) != null) if (o instanceof Buf) try { p.mensagem((Buf) o); } catch (RuntimeException e) { erro("mensagem", e); } if (!p.c.aberta() && !p.c.pendente()) { sair(p); i--; } }
    }

    private void entrar(Conn c, Buf b) {
        if (b.b() != Msg.OLA) { c.fechar("Protocolo desconhecido"); return; } int v = b.vi(); if (v != Msg.VERSAO) { c.manda(Conn.msg(Msg.TCHAU).str("Versões diferentes do jogo: atualize os dois aparelhos")); c.fechar("Versão diferente"); return; }
        String nick = b.str().replaceAll("[<>\\s]", "").trim(); if (nick.isEmpty()) nick = "Jogador"; if (nick.length() > 16) nick = nick.substring(0, 16); String base = nick; for (int k = 2; ocupado(nick); k++) nick = base + k;
        ServerPlayer p = new ServerPlayer(this, c); p.nick = nick; p.eid = novoEid(); long vis = b.l(); p.dist = Math.max(2, Math.min(24, b.b())); Data d = save.lerDados("jogadores/" + Save.limpo(nick) + ".dat"); int dim = 0; double[] pos = null;
        if (d != null) { p.carregar(d); dim = d.i("dim"); pos = new double[]{p.x, p.y, p.z}; } else { p.modo = modo; if (modo != Player.CRIATIVO) p.dar(com.triolevelup.sementerra.item.ItemStack.of("pao", 3)); } p.visual = vis; if (hardcore && p.vida <= 0) p.modo = Player.ESPECTADOR; if (p.modo == Player.ESPECTADOR) p.voando = true;
        jogadores.add(p); quantos = jogadores.size(); p.entrou = tempo;
        Buf o = Conn.msg(Msg.BEMVINDO).vi(p.eid).l(seed).str(nome).str(nick).b(p.modo).b((hardcore ? 1 : 0) | (caos ? 2 : 0) | (trapacas ? 4 : 0)).b(dificuldade).i(nx).i(ny).i(nz).vi(p.feitos.size()); for (String q : p.feitos) o.str(q); o.vi(p.bestiario.size()); for (String q : p.bestiario) o.str(q); c.manda(o);
        WorldS w = mundo(dim); if (pos == null) { double[] q = {nx + 0.5, ny, nz + 0.5}; for (int a = -1; a <= 1; a++) for (int e = -1; e <= 1; e++) w.agora((nx >> 4) + a, (nz >> 4) + e); pos = lugarSeguro(w, nx, -1, nz); if (pos == null) pos = q; } else if (p.vida <= 0) p.vida = p.vidaMax;
        p.entrarEm(w, pos[0], pos[1], pos[2]); p.devolverSoltos(); falar(nick + " entrou no mundo"); pausado = false; listaJogadores();
    }
    private boolean ocupado(String n) { for (ServerPlayer p : jogadores) if (p.nick.equalsIgnoreCase(n)) return true; return false; }
    private void sair(ServerPlayer p) { p.fechar(); if (p.montaria != null) p.desmontar(); salvarJogador(p); jogadores.remove(p); quantos = jogadores.size(); if (p.w != null) { p.ws().jogs.remove(p); p.w.entidades.remove(p); p.ws().rastros.remove(p.eid); for (ServerPlayer q : p.ws().jogs) if (q.segue.remove(p.eid) != null) q.manda(Conn.msg(Msg.SOME).vi(1).vi(p.eid)); } falar(p.nick + " saiu do mundo"); listaJogadores(); }
    void listaJogadores() { Buf b = Conn.msg(Msg.JOGADORES).vi(jogadores.size()); for (ServerPlayer p : jogadores) b.str(p.nick).vi(p.eid).i(p.w == null ? 0 : p.w.dim.id); todos(b); }
    void todos(Buf b) { for (ServerPlayer p : jogadores) p.manda(b); }
    public void falar(String t) { todos(Conn.msg(Msg.FALA).str(t)); }
    void horaTodos() { for (WorldS w : mundos.values()) { w.hora = hora; w.chuva = w.dim.id == 0 ? chuva : 0; w.trovao = w.dim.id == 0 ? trovao : 0; } for (ServerPlayer p : jogadores) p.horaPara(); }

    // ------------------------------------------------------------------ um passo
    /** Um tique já, na linha do mundo (as provas usam para contar o tempo exato). */ public void passo() { tick(); }
    private void tick() {
        tempo++; hora++; clima();
        for (WorldS w : new ArrayList<WorldS>(mundos.values())) { w.tempo = tempo; w.hora = hora; w.chuva = w.dim.id == 0 ? chuva : 0; w.trovao = w.dim.id == 0 ? trovao : 0; w.tick(); }
        viagens.tick(); caosM.tick(); dormir(); if (parque != null) parque.tick(); for (ServerPlayer p : jogadores) p.tickColunas(); for (WorldS w : mundos.values()) w.contar(); for (int i = 0; i < jogadores.size(); i++) jogadores.get(i).sincronizar();
        if (tempo % 20 == 0) for (ServerPlayer p : jogadores) p.horaPara();
        if (tempo % 40 == 0) for (WorldS w : mundos.values()) if (tempo / 40 % 15 == Math.abs(w.dim.id) % 15) w.salvarAlguns(400); if (tempo % 200 == 0) for (ServerPlayer p : jogadores) salvarJogador(p); if (tempo % 1200 == 0) { salvarInfo(); if (save.erro != null) { falar(save.erro); save.erro = null; } }
        if (tempo % 600 == 0) for (java.util.Iterator<WorldS> it = mundos.values().iterator(); it.hasNext(); ) { WorldS w = it.next(); if (w.dim.id >= Dimension.SEMENTE && w.jogs.isEmpty() && w.chunks.size == 0) it.remove(); }
    }
    private void clima() {
        if (--tClima <= 0) { clima = clima > 0 ? 0 : new Rng(seed, tempo).nextInt(3) == 0 ? 2 : 1; tClima = clima > 0 ? 6000 + (int) (tempo % 6000) : 12000 + (int) (tempo % 24000); } chuva += Math.max(-0.01f, Math.min(0.01f, (clima > 0 ? 1 : 0) - chuva)); trovao += Math.max(-0.01f, Math.min(0.01f, (clima > 1 ? 1 : 0) - trovao));
    }
    void clima(int c) { clima = c; tClima = c > 0 ? 6000 : 14000; }
    private void dormir() {
        int n = 0, d = 0; for (ServerPlayer p : jogadores) { if (p.espectador() || p.w == null || p.w.dim.id != 0) continue; n++; if (p.dormindo > 80) d++; } if (n == 0 || d * 2 < n) return;
        hora = (hora / 24000 + 1) * 24000 + 200; clima(0); for (ServerPlayer p : jogadores) if (p.dormindo > 0) { p.dormindo = 0; p.curar(4); } horaTodos(); falar("Bom dia! O sol nasceu");
    }

    // ------------------------------------------------------------------ lugares
    /** Onde o jogador renasce: {x, y ou -1, z, dimensão}. */
    int[] nascimento(ServerPlayer p) {
        if (p.leNasceY >= 0) { WorldS w = mundos.get(p.leNasceDim); boolean sumiu = w != null && w.carregado(p.leNasceX, p.leNasceZ) && !w.bloco(p.leNasceX, p.leNasceY, p.leNasceZ).familia.equals("cama"); if (!sumiu) return new int[]{p.leNasceX, p.leNasceY + 1, p.leNasceZ, p.leNasceDim}; p.leNasceY = -1; p.msg("Sua cama foi destruída"); }
        return new int[]{nx, -1, nz, 0};
    }
    private static boolean livre(World w, int x, int y, int z) { Block a = w.bloco(x, y, z), b = w.bloco(x, y + 1, z); return !a.solido && !b.solido && a != Blocks.LAVA && b != Blocks.LAVA && !b.liquido; }
    /** Já tem jogador bem ali? Assim quem chega nasce ao lado, e não dentro do amigo. */
    private boolean gente(World w, double x, double y, double z) { for (ServerPlayer p : jogadores) if (p.w == w && p.vida > 0 && !p.espectador() && Math.abs(p.x - x) < 1.6 && Math.abs(p.z - z) < 1.6 && Math.abs(p.y - y) < 3) return true; return false; }
    /** Um ponto seguro perto do pedido (y < 0 = na superfície). */
    double[] lugarSeguro(WorldS w, int x, int y, int z) {
        if (y >= 0) for (int k = 0; k < 6; k++) if (livre(w, x, y + k, z) && w.bloco(x, y + k - 1, z).solido) return new double[]{x + 0.5, y + k, z + 0.5};
        for (int r = 0; r <= 14; r++) for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b += Math.abs(a) == r ? 1 : Math.max(1, 2 * r)) {
            int X = x + a, Z = z + b; if (!w.carregado(X, Z)) continue;
            if (w.dim.temCeu) { int t = w.topo(X, Z); if (t <= 0 || t > 250) continue; Block f = w.bloco(X, t - 1, Z); if (f.liquido || f.dano > 0 || !f.solido || f.vento == Block.V_FOLHA && r < 10 || !livre(w, X, t, Z) || r < 10 && gente(w, X + 0.5, t, Z + 0.5)) continue; return new double[]{X + 0.5, t, Z + 0.5}; }
            for (int Y = 112; Y > 8; Y--) if (livre(w, X, Y, Z) && w.bloco(X, Y - 1, Z).solido && w.bloco(X, Y - 1, Z).cheio && w.bloco(X, Y - 1, Z) != Blocks.ROCHA_MAE) return new double[]{X + 0.5, Y, Z + 0.5};
        }
        int t = Math.max(w.dim.temCeu ? 74 : 44, y); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) { w.por(x + a, t - 1, z + b, Blocks.id(w.dim.pedra), 0); for (int k = 0; k < 3; k++) if (w.id(x + a, t + k, z + b) != 0) w.por(x + a, t + k, z + b, 0, 0); } return new double[]{x + 0.5, t, z + 0.5};
    }
    void chefeCaiu(WorldS w, Mob m, Player p) { falar(m.nome() + (p == null ? " foi derrotado!" : " foi derrotado por " + p.nome() + "!")); }

    // ------------------------------------------------------------------ salvar
    /** Salva tudo agora, sem fechar o mundo, e espera até ms (o app foi para o segundo plano ou o sistema está desligando). */
    public void salvarJa(long ms) {
        if (descartavel || terminou || !rodando) return; final java.util.concurrent.CountDownLatch l = new java.util.concurrent.CountDownLatch(1);
        tarefas.add(new Runnable() { @Override public void run() { try { for (ServerPlayer p : jogadores) salvarJogador(p); for (WorldS w : mundos.values()) w.salvarTudo(); salvarInfo(); } finally { save.depois(new Runnable() { @Override public void run() { l.countDown(); } }); } } });
        try { l.await(ms, java.util.concurrent.TimeUnit.MILLISECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
    private void salvarJogador(ServerPlayer p) { if (p.w == null || descartavel) return; Data d = new Data(); p.salvar(d); if (p.vida <= 0) { int[] n = nascimento(p); d.put("vida", p.vidaMax).put("fome", 20).put("dim", n[3]).put("x", n[0] + 0.5).put("y", (double) (n[1] < 0 ? ny : n[1])).put("z", n[2] + 0.5); if (hardcore) d.put("modo", Player.ESPECTADOR); } save.gravarDados("jogadores/" + Save.limpo(p.nick) + ".dat", d); }
    void salvarInfo() {
        if (parque != null) info.put("parque", parque.feito()); info.put("nome", nome).put("seed", seed).put("modo", modo).put("hardcore", hardcore).put("caos", caos).put("dif", dificuldade).put("cmd", trapacas).put("tempo", tempo).put("hora", hora).put("clima", clima).put("tClima", tClima).put("rItens", manterItens).put("rFogo", fogoEspalha).put("rExp", explosoesQuebram).put("rPvp", pvp).put("rMon", monstros).put("eQ", quebras).put("eC", colocados).put("eM", mortes).put("jogado", System.currentTimeMillis()).put("teles", new ArrayList<Data>(teles)); save.gravarDados("mundo.dat", info);
    }

    // ------------------------------------------------------------------ problemas
    private final Map<String, Integer> erros = new HashMap<String, Integer>();
    /** Registra uma falha sem derrubar o jogo. */
    void erro(String onde, Throwable e) {
        synchronized (erros) { String k = onde + e.getClass().getName() + (e.getStackTrace().length > 0 ? e.getStackTrace()[0].toString() : ""); Integer n = erros.get(k); erros.put(k, n == null ? 1 : n + 1); if (n != null) return; }
        StringWriter t = new StringWriter(); e.printStackTrace(new PrintWriter(t)); System.err.println("[servidor] " + onde + ": " + t); ultimoErro = onde + ": " + t;
    }
    public volatile String ultimoErro;
    public Map<String, Integer> erros() { synchronized (erros) { return new HashMap<String, Integer>(erros); } }
    /** Colunas carregadas e entidades vivas (para a tela de depuração). */
    public String resumo() { int c = 0, e = 0; for (WorldS w : new ArrayList<WorldS>(mundos.values())) { c += w.chunks.size; e += w.entidades.size(); } return c + " colunas, " + e + " entidades, " + Math.round(ms * 10) / 10f + " ms"; }
    List<WorldS> todosMundos() { return new ArrayList<WorldS>(mundos.values()); }
}
