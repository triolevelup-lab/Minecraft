package com.triolevelup.sementerra;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.triolevelup.sementerra.audio.Audio;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.client.Controles;
import com.triolevelup.sementerra.client.Palco;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.ConnTcp;
import com.triolevelup.sementerra.net.Descoberta;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.render.Cena;
import com.triolevelup.sementerra.render.Gfx;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.server.Save;
import com.triolevelup.sementerra.ui.Abertura;
import com.triolevelup.sementerra.ui.Controle;
import com.triolevelup.sementerra.ui.Hud;
import com.triolevelup.sementerra.ui.Pincel;
import com.triolevelup.sementerra.ui.Tela;
import com.triolevelup.sementerra.ui.TelaMenu;
import com.triolevelup.sementerra.ui.Telas;
import com.triolevelup.sementerra.ui.Toque;
import com.triolevelup.sementerra.ui.Ui;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.io.File;
import java.util.ArrayList;

/** O jogo: laço principal, telas, mundo aberto e entrada. */
public class Jogo extends ApplicationAdapter implements Palco, InputProcessor {
    public static final String VERSAO = "1.1";
    public final Plataforma plat; public Opcoes op; public Cena cena; public Pincel p; public Ui ui; public Hud hud; public Toque toque; public Controle controle; public Audio audio; private Abertura abertura;
    /** Mundo aberto neste aparelho (null quando se joga no de outra pessoa). */
    public volatile GameServer srv; public Cliente cli; public boolean vitrine;
    private final ArrayList<Tela> telas = new ArrayList<Tela>(); private long antes; private double acum; private volatile boolean pintado; private volatile Throwable falha; private boolean pronto; public double relogio; public float dt; public boolean semTela; private boolean presa, pedeFoto; private int descartaMouse;

    public Jogo(Plataforma p) { plat = p; }

    // ------------------------------------------------------------------ começo
    @Override public void create() {
        op = Opcoes.abrir(plat.pasta(), plat.celular()); if (op.nick.isEmpty()) op.nick = apelido(plat.aparelho()); if (op.visual == 0) op.visual = com.triolevelup.sementerra.model.Fabrica.sortear(System.nanoTime()); Gfx.iniciar(); abertura = new Abertura(); antes = agora(); Gdx.input.setCatchKey(Input.Keys.BACK, true); Gdx.input.setInputProcessor(this);
        Thread t = new Thread(null, new Runnable() { @Override public void run() { try { Atlas.pintar(); com.triolevelup.sementerra.entity.Species.init(); com.triolevelup.sementerra.item.Recipes.init(); audio = new Audio(); audio.preparar(); } catch (Throwable e) { e.printStackTrace(); falha = e; } pintado = true; } }, "oficina", 4 << 20); t.setDaemon(true); t.start();
    }
    private static String apelido(String a) { a = a == null ? "" : a.replaceAll("[^\\p{L}0-9]", ""); if (a.length() > 12) a = a.substring(0, 12); return a.isEmpty() ? "Jogador" + (int) (System.nanoTime() / 1000 % 900 + 100) : a; }
    private void aprontar() {
        cena = new Cena(); p = new Pincel(cena); ui = new Ui(p); hud = new Hud(this); toque = new Toque(this); controle = new Controle(this); ui.semTeclado = !plat.celular(); ui.toque = plat.celular(); ui.clique = new Runnable() { @Override public void run() { som2D(Som.CLIQUE, 0.6f, 1); } }; ui.teclado = new Ui.Teclado() { @Override public void mostrar(boolean v, String t) { plat.teclado(v); } }; audio.ligar(this); cena.mapa.pasta = new File(plat.pasta(), "mapas"); aplicar(); abertura.dispose(); abertura = null; pronto = true; abrir(new Telas.Titulo()); if (op.telaCheia) telaCheia(true);
    }
    /** Passa as opções para quem desenha e toca. */
    public void aplicar() { if (cena == null) return; cena.campo = op.campo; cena.dist = distancia(); cena.alcance = Opcoes.ALCANCES[op.horizonte]; cena.sombras = op.sombras; cena.gama = op.brilho; cena.nuvens = op.nuvens; cena.vento = op.vento; cena.balanco = op.balanco; cena.particulas.limite = op.particulas == 0 ? 120 : op.particulas == 1 ? 700 : 2400; cena.raioChuva = op.particulas == 0 ? 5 : op.particulas == 1 ? 7 : 10; if (cli != null && !vitrine) cli.distancia(op.dist); if (!plat.celular()) { Gdx.graphics.setVSync(op.fps == 0); Gdx.graphics.setForegroundFPS(op.fps == 0 ? 0 : op.fps == 1 ? 60 : op.fps == 2 ? 120 : 0); } audio.volumes(op); }
    private int distancia() { return vitrine ? plat.celular() ? 5 : 7 : op.dist; }
    public void telaCheia(boolean v) { if (plat.celular()) return; op.telaCheia = v; if (v) Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode()); else Gdx.graphics.setWindowedMode(1280, 720); }

    // ------------------------------------------------------------------ telas
    public Tela tela() { return telas.isEmpty() ? null : telas.get(telas.size() - 1); }
    /** O dedo que abriu a tela ainda está encostado: ele não arrasta nem segura nada nela até soltar. */
    private boolean deFora;
    public void abrir(Tela t) { t.com(this); telas.add(t); soltarTudo(); deFora = true; t.abriu(); }
    public void fechar(Tela t) { if (telas.remove(t)) { t.fechou(); ui.foco(""); soltarTudo(); } }
    public void trocar(Tela t) { while (!telas.isEmpty()) { Tela q = telas.remove(telas.size() - 1); q.fechou(); } if (ui != null) ui.foco(""); if (t != null) abrir(t); else soltarTudo(); }
    private void soltarTudo() { if (cli != null) cli.eu.ct.soltar(); if (toque != null) toque.soltar(); descartaMouse = 2; }
    public boolean jogando() { return cli != null && !vitrine && cli.w != null; }

    // ------------------------------------------------------------------ mundos
    public File mundos() { File f = new File(plat.pasta(), "mundos"); f.mkdirs(); return f; }
    /** Abre um mundo guardado neste aparelho. */
    public void abrirMundo(File pasta, boolean rede) {
        largar(); srv = new GameServer(pasta); srv.dono = op.nick; srv.iniciar(); if (rede) abrirRede(); entrar(srv.ligarLocal()); trocar(new Telas.Carregando("Abrindo " + srv.nome));
    }
    public void entrar(Conn c) { vitrine = false; parado = congelado = false; cena.semMao = false; cena.visao = 0; cli = new Cliente(c, op.nick, op.visual, op.dist); cli.palco = this; hud.limpar(); aplicar(); }
    /** Liga num mundo da rede (em outra linha, para a tela não travar). */
    public void ligar(final String ip, final int porta) {
        largar(); final Telas.Carregando t = new Telas.Carregando("Conectando a " + ip); trocar(t); op.ultimoIp = ip + (porta == Descoberta.PORTA ? "" : ":" + porta); op.gravar();
        Thread h = new Thread("ligar") { @Override public void run() { try { final Conn c = ConnTcp.conectar(ip, porta, 6000); Gdx.app.postRunnable(new Runnable() { @Override public void run() { if (tela() == t) entrar(c); else c.fechar("cancelado"); } }); } catch (final Exception e) { Gdx.app.postRunnable(new Runnable() { @Override public void run() { if (tela() == t) { fundo(); trocar(new Telas.Titulo()); abrir(new Telas.Aviso("Não consegui conectar", "O mundo em " + ip + " não respondeu.\n\nConfira se os dois aparelhos estão na mesma rede Wi-Fi, se o mundo está aberto para a rede e se o firewall do computador libera o Java.")); } } }); } } }; h.setDaemon(true); h.start();
    }
    public String abrirRede() { if (srv == null) return "Só quem abriu o mundo pode compartilhar"; try { plat.ouvirRede(true); srv.abrirRede(op.nick); return null; } catch (Exception e) { return "Não deu para abrir: " + e.getMessage(); } }
    /** Sai do mundo atual (guardando em outra linha). */
    public void largar() {
        final GameServer s = srv; Cliente c = cli; srv = null; cli = null; if (cena != null) cena.sair(); if (audio != null) audio.calar(); if (c != null) c.sair(); if (s != null) { final boolean lixo = vitrine; Thread t = new Thread("guardar") { @Override public void run() { s.parar(); if (lixo) Save.apagar(s.save.pasta); } }; t.setDaemon(false); t.start(); if (!lixo) { salvando = t; } } vitrine = false;
    }
    private Thread salvando; public boolean salvando() { return salvando != null && salvando.isAlive(); }
    /** Mundo vivo atrás da tela de título. */
    public void fundo() {
        if (cli != null || !op.fundoVivo) return; try { File r = new File(plat.pasta(), "fundo"); Save.apagar(r); r.mkdirs(); vitrine = true; srv = new GameServer(GameServer.criar(r, "fundo", new Rng(System.nanoTime()).nextInt(1 << 30), 2, false, false, 1, true)); srv.descartavel = true; srv.hora = new Rng(System.nanoTime()).nextInt(4) == 0 ? 12100 : 2500; srv.iniciar(); cli = new Cliente(srv.ligarLocal(), "fundo", 1, 7); cli.palco = Palco.VAZIO; cena.semMao = true; cena.visao = 0; giroFundo = 0; aplicar(); } catch (Exception e) { vitrine = false; srv = null; cli = null; }
    }
    private float giroFundo; private double altFundo;
    private void girarFundo() { if (cli.w == null) return; com.triolevelup.sementerra.client.Eu e = cli.eu; e.yaw = e.pyaw = giroFundo += dt * 3.2f; e.pitch = e.ppitch = 9; if (cli.w.carregado(e.bx(), e.bz())) { int t = 72; for (int a = -40; a <= 40; a += 5) for (int b = -40; b <= 40; b += 5) { int h = cli.w.topo(e.bx() + a, e.bz() + b); if (a * a + b * b < 26 * 26) t = Math.max(t, h); else t = Math.max(t, h - 8); } double q = t + 5; if (altFundo == 0 || Math.abs(altFundo - q) > 60) altFundo = q; altFundo += (q - altFundo) * Math.min(1, dt); e.y = e.py = altFundo; e.vx = e.vy = e.vz = 0; } }

    // ------------------------------------------------------------------ laço
    /** Relógio do laço, em nanossegundos. Quem grava vídeo usa um relógio próprio, que só anda de quadro em quadro. */
    protected long agora() { return System.nanoTime(); }
    /** Voltou do segundo plano: confere se a placa de vídeo ainda guarda as nossas coisas. */
    private boolean confere;
    /** O celular tomou o contexto de vídeo de volta enquanto o jogo dormia. Refaz tudo que morava nele; mundo, telas e rede seguem como estavam. */
    private void refazerVideo() {
        Gdx.app.log("video", "contexto perdido, refazendo"); if (cena == null) { Gfx.iniciar(); return; } Cena v = cena; File pasta = v.mapa.pasta; v.mapa.fechar(); try { v.dispose(); } catch (RuntimeException e) { Gdx.app.error("video", String.valueOf(e)); }
        Gfx.iniciar(); com.triolevelup.sementerra.tex.Dyn.perdeu(); cena = new Cena(); cena.visao = v.visao; cena.tempo = v.tempo; cena.mapa.pasta = pasta; p.usar(cena); aplicar(); for (Tela t : telas) t.semVideo();
    }
    @Override public void render() {
        if (confere) { confere = false; if (Gfx.perdido()) refazerVideo(); }
        long ag = agora(); dt = Math.min(0.25f, (ag - antes) / 1e9f); antes = ag; relogio += dt; if (falha != null && !pronto) { abertura.erro(falha); return; } if (!pronto) { if (pintado) aprontar(); else abertura.desenhar(dt); return; }
        int L = Gdx.graphics.getBackBufferWidth(), A = Gdx.graphics.getBackBufferHeight(); if (L < 8 || A < 8) return; controle.ler(dt); Tela t = tela();
        if (cli != null) { if (!vitrine) controles(); acum += dt; int n = 0; while (acum >= 0.05 && n++ < 8) { acum -= 0.05; passo(); if (cli == null) break; } if (acum > 0.4) acum = 0; } else acum = 0; float alfa = congelado ? alfaParada : (alfaParada = Mth.clamp((float) (acum / 0.05), 0, 1));
        if (cli != null && vitrine) girarFundo(); if (cli != null && cli.w != null && !(t instanceof Telas.Carregando)) { cena.zoomAlvo = !vitrine && t == null && segurando(Opcoes.ZOOM) ? 0.28f : 1; cena.desenhar(cli, alfa, dt, L, A); if (srv != null && !vitrine) audio.ouvir(cli, dt); else audio.ouvir(vitrine ? null : cli, dt); } else { ceuVazio(L, A); if (cli != null && cli.w != null) { cena.preparando(cli, dt); } audio.ouvir(null, dt); }
        if (pedeFoto) { pedeFoto = false; foto(L, A); } aliviar(cli != null && cli.w != null && cena.pendentes() < 12 && (vitrine ? t instanceof Telas.Titulo : t == null));
        t = tela(); float e = escala(L, A, t); p.tempo = (float) (relogio % 3600); if (!escalaMouse) { ui.x = Gdx.input.getX() * (L / (float) Math.max(1, Gdx.graphics.getWidth())) / e; ui.y = Gdx.input.getY() * (A / (float) Math.max(1, Gdx.graphics.getHeight())) / e; } ui.tempo = p.tempo; ui.dt = dt; ui.agora = relogio; ui.rapido = false; boolean preso = ui.desce || Gdx.input.isButtonPressed(Input.Buttons.LEFT) || ui.toque && Gdx.input.isTouched(); if (!preso) deFora = false; ui.segura = preso && !deFora; ui.seguraD = Gdx.input.isButtonPressed(Input.Buttons.RIGHT); if (controle.usado && t != null) { controle.telas(ui, t, e, L, A, dt); if (tela() != t) { t = tela(); ui.desce = ui.solta = ui.segura = false; e = escala(L, A, t); } } else ui.controle = false; ui.dx = ui.x - ultX; ui.dy = ui.y - ultY; if (ui.desce) ui.dx = ui.dy = 0; ultX = ui.x; ultY = ui.y;
        p.comecar(L, A, e); boolean mira = t == null; if (jogando() && !(t instanceof Telas.Carregando)) { if (!semTela || t != null) { float eh = escala(L, A, null); if (eh != e) p.escala(eh); hud.desenhar(alfa, mira && !semTela); if (mira && ui.toque) toque.desenhar(p); if (mira && controle.usado && op.dicas) hud.botoes(p); if (eh != e) p.escala(e); } }
        if (t != null) { ui.comecar(); if (t.escurece() && (jogando() || vitrine) && !(t instanceof Telas.Titulo)) p.grad(0, 0, p.W, p.H, 0x080A10, jogando() ? 120 : 150, 0x080A10, jogando() ? 160 : 190); t.desenhar(ui); if (ui.dica != null) { ArrayList<String> q = new ArrayList<String>(); for (String s : ui.dica.split("\n")) q.add(s); ui.balao(q, ui.x, ui.y); } if (ui.controle) controle.ponteiro(p, ui); ui.terminar(); if (soltaDepois) { soltaDepois = false; ui.solta = true; } } else { ui.desce = ui.solta = ui.desceD = ui.desceM = soltaDepois = false; ui.roda = 0; ui.escrito.setLength(0); ui.teclas.clear(); }
        if (srv != null && srv.ultimoErro != null && op.coordenadas) p.texto("§c" + srv.ultimoErro.split("\n")[0], 2, p.H - 10, 0xFF8080); p.fim(); prender();
        if (cli != null && cli.fim != null) { String m = cli.fim; boolean v = vitrine; largar(); if (!v) { trocar(new Telas.Titulo()); fundo(); if (!m.equals("saiu")) abrir(new Telas.Aviso("Você saiu do mundo", m)); } }
    }
    private float ultX, ultY; private boolean escalaMouse;
    // ------------------------------------------------------------------ imagem leve o bastante para este aparelho
    private float alivioT, alivioEspera = 8; private int alivioN, lentas;
    /** Se a imagem ficar lenta por um bom tempo, baixa um degrau de qualidade e conta o que mudou. Quem mexe nessas opções à mão desliga o ajuste. */
    private void aliviar(boolean livre) {
        if (!op.automatico || !livre) { alivioT = alivioN = 0; if (cli == null || tela() instanceof Telas.Carregando) { alivioEspera = 8; lentas = 0; } return; } if (alivioEspera > 0) { alivioEspera -= dt; return; } alivioT += dt; alivioN++; if (alivioT < 3) return; float q = alivioN / alivioT; alivioT = alivioN = 0; lentas = q < 27 ? lentas + 1 : 0; if (lentas < 2) return; lentas = 0; alivioEspera = 6; String m;
        if (op.sombras > 0) m = "sombras do sol " + Opcoes.SOMBRAS[--op.sombras]; else if (op.horizonte > 1) m = "horizonte até " + Opcoes.HORIZONTES[--op.horizonte]; else if (op.dist > 6) { op.dist = Math.max(6, op.dist - 2); m = "distância de visão " + op.dist; } else if (op.horizonte > 0) { op.horizonte = 0; m = "horizonte desligado"; } else if (op.particulas > 0) { op.particulas--; m = "menos partículas"; } else if (op.dist > 4) m = "distância de visão " + --op.dist; else return;
        aplicar(); op.gravar(); aviso("§eImagem aliviada:§f " + m);
    }
    /** parado: pedi a pausa. congelado: o mundo parou mesmo (sozinho, sem rede); nada anda nem é interpolado até voltar. */
    private boolean parado, congelado; private float alfaParada;
    private void passo() { if (cli == null) return; Tela t = tela(); boolean q = !vitrine && srv != null && t != null && t.pausa(); if (q != parado) { parado = q; cli.pausar(q); } if (congelado = q && srv.pausado()) { cli.receber(); t.tick(); return; } cli.tick(); if (cli == null) return; cena.tick(cli, vitrine ? 14 : op.particulas == 0 ? 6 : op.particulas == 1 ? 16 : 32); if (!vitrine && cli.w != null) { hud.tick(); if (cli.eu.menu != null && !(t instanceof TelaMenu) && !(t instanceof Telas.Carregando)) abrirMenu(); if (cli.morto && !(t instanceof Telas.Morte) && !(t instanceof Telas.Pausa) && !(t instanceof Telas.Opcao)) trocar(new Telas.Morte()); } if (t != null) t.tick(); }
    private void abrirMenu() { while (tela() != null) fechar(tela()); abrir(TelaMenu.para(cli.eu.menu, cli.eu)); }
    private void ceuVazio(int L, int A) { GL20 g = Gdx.gl20; g.glViewport(0, 0, L, A); g.glClearColor(0.07f, 0.09f, 0.14f, 1); g.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT); }
    /** Quantos pixels da tela vale cada pixel da interface. */
    public float escala(int L, int A, Tela t) {
        float cheio = plat.celular() ? A / 190f : Math.min(L / 380f, A / 236f); int m = Math.max(1, (int) Math.floor(cheio)); if (op.escala > 0) m = Math.max(1, Math.min(op.escala, Math.max(1, Math.min(L / 316, A / 176)))); float e = m; if (t != null) { float k = Math.min(L / t.larguraMin(), A / t.alturaMin()); if (e > k) e = Math.max(0.5f, (float) Math.floor(k * 2) / 2); } return e;
    }

    // ------------------------------------------------------------------ controles
    public boolean segurando(int acao) { int k = op.tecla[acao]; return controle.segurando(acao) || k < 0 ? Gdx.input.isButtonPressed(k == -1 ? Input.Buttons.LEFT : k == -2 ? Input.Buttons.RIGHT : k == -3 ? Input.Buttons.MIDDLE : -k - 1) : k > 0 && Gdx.input.isKeyPressed(k); }
    private void controles() {
        Controles c = cli.eu.ct; if (tela() != null) { c.frente = c.lado = 0; c.pulo = c.agachar = c.correr = c.atacar = c.usar = false; return; } c.autoPulo = op.autoPulo; c.raioLivre = false; boolean tq = ui.toque && toque.usado;
        if (tq) { toque.aplicar(c, dt); if (plat.celular()) teclasNoCelular(c); } else { c.frente = (segurando(Opcoes.FRENTE) ? 1 : 0) - (segurando(Opcoes.TRAS) ? 1 : 0); c.lado = (segurando(Opcoes.DIR) ? 1 : 0) - (segurando(Opcoes.ESQ) ? 1 : 0); c.pulo = segurando(Opcoes.PULO); c.agachar = segurando(Opcoes.AGACHA); c.correr = segurando(Opcoes.CORRE); c.atacar = segurando(Opcoes.ATACA); c.usar = segurando(Opcoes.USA); }
        if (presa) { float s = 0.13f * op.sens * (cena.zoomAlvo < 1 ? 0.35f : 1); int dx = Gdx.input.getDeltaX(), dy = Gdx.input.getDeltaY(); if (descartaMouse > 0) descartaMouse--; else virar(dx * s, dy * s); } if (controle.usado) controle.jogar(c, dt);
    }
    /** Mostra ou esconde a seta do mouse. */
    public void ponteiro(boolean v) { if (!plat.celular()) Gdx.graphics.setSystemCursor(v ? com.badlogic.gdx.graphics.Cursor.SystemCursor.Arrow : com.badlogic.gdx.graphics.Cursor.SystemCursor.None); }
    /** Gira a cabeça. */
    public void virar(float dx, float dy) { com.triolevelup.sementerra.client.Eu e = cli.eu; if (e.dormindo > 0) return; e.yaw += dx; e.pyaw += dx; e.pitch = Mth.clamp(e.pitch + (op.inverter ? -dy : dy), -90, 90); e.ppitch = e.pitch; }
    /** Teclado físico ligado ao celular (ou emulador no computador) funciona junto com o toque. */
    private void teclasNoCelular(Controles c) { float f = (segurando(Opcoes.FRENTE) ? 1 : 0) - (segurando(Opcoes.TRAS) ? 1 : 0), l = (segurando(Opcoes.DIR) ? 1 : 0) - (segurando(Opcoes.ESQ) ? 1 : 0); if (f != 0 || l != 0) { c.frente = f; c.lado = l; } c.pulo |= segurando(Opcoes.PULO); c.agachar |= segurando(Opcoes.AGACHA); c.correr |= segurando(Opcoes.CORRE); }
    private void prender() { boolean v = !plat.celular() && jogando() && tela() == null && !(ui.toque && toque.usado); if (v != presa) { presa = v; Gdx.input.setCursorCatched(v); if (!v) Gdx.input.setCursorPosition(Gdx.graphics.getWidth() / 2, Gdx.graphics.getHeight() / 2); descartaMouse = 3; } }

    private void apertou(int k) {
        if (!jogando() || tela() != null) return; int[] t = op.tecla; if (k == t[Opcoes.ATACA]) { fazer(Opcoes.ATACA); return; } if (k == t[Opcoes.USA]) { fazer(Opcoes.USA); return; } if (k == t[Opcoes.PULO]) fazer(Opcoes.PULO); for (int a : ACOES) if (k == t[a]) { fazer(a); return; }
        if (k == Input.Keys.ENTER) fazer(Opcoes.FALA); else if (k >= Input.Keys.NUM_1 && k <= Input.Keys.NUM_9) cli.eu.trocarMao(k - Input.Keys.NUM_1); else if (k == Input.Keys.ESCAPE || k == Input.Keys.BACK || k == Input.Keys.P) pausar();
    }
    private static final int[] ACOES = {Opcoes.INVENTARIO, Opcoes.SOLTA, Opcoes.FALA, Opcoes.COMANDO, Opcoes.TROCA, Opcoes.PEGA, Opcoes.VISAO, Opcoes.MAPA, Opcoes.CONQUISTAS, Opcoes.BESTIARIO, Opcoes.SEM_TELA, Opcoes.FOTO, Opcoes.NUMEROS, Opcoes.RECEITAS};
    /** Faz uma ação do jogo, venha ela do teclado ou do controle. */
    public void fazer(int a) {
        switch (a) {
            case Opcoes.ATACA: cli.eu.ct.cliqueAtaque++; break; case Opcoes.USA: cli.eu.ct.cliqueUso++; break; case Opcoes.PULO: cli.eu.ct.cliquePulo++; break; case Opcoes.INVENTARIO: inventario(); break; case Opcoes.SOLTA: cli.largarItem(Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT)); break; case Opcoes.FALA: abrir(new Telas.Fala("")); break; case Opcoes.COMANDO: abrir(new Telas.Fala("/")); break; case Opcoes.TROCA: cli.trocarMaos(); break; case Opcoes.PEGA: pegar(); break;
            case Opcoes.VISAO: cena.visao = (cena.visao + 1) % 3; break; case Opcoes.MAPA: abrir(new Telas.Mapa()); break; case Opcoes.CONQUISTAS: abrir(new Telas.Conquista()); break; case Opcoes.BESTIARIO: abrir(new Telas.Bestiario()); break; case Opcoes.SEM_TELA: semTela = !semTela; break; case Opcoes.FOTO: pedeFoto = true; break; case Opcoes.NUMEROS: op.coordenadas = !op.coordenadas; break; case Opcoes.RECEITAS: if (cli.eu.naMao() != null) abrir(new Telas.Receitas(cli.eu.naMao().item)); break; default:
        }
    }
    public void pausar() { abrir(new Telas.Pausa()); }
    public void inventario() { if (cli.eu.espectador()) return; cli.abrirInventario(); }
    /** Pega na barra o mesmo bloco que está na mira. */
    public void pegar() {
        com.triolevelup.sementerra.world.World.Raio m = cli.eu.mira; if (m == null) return; ItemStack s = null; if (m.ent != null) { if (m.ent instanceof com.triolevelup.sementerra.entity.Mob) { com.triolevelup.sementerra.entity.Mob b = (com.triolevelup.sementerra.entity.Mob) m.ent; com.triolevelup.sementerra.item.Item i = com.triolevelup.sementerra.item.Items.achar(b.dna != 0 ? "ovo_dna" : "ovo_" + b.esp.key); if (i != null) { s = new ItemStack(i, 1); if (b.dna != 0) s.tag().put("dna", b.dna); } } } else { com.triolevelup.sementerra.item.Item i = cli.w.bloco(m.x, m.y, m.z).item; if (i != null) s = new ItemStack(i, 1); } if (s == null) return;
        for (int i = 0; i < 9; i++) if (cli.eu.inv.get(i) != null && cli.eu.inv.get(i).item == s.item) { cli.eu.trocarMao(i); return; } if (!cli.eu.criativo()) return; int v = cli.eu.mao; if (cli.eu.naMao() != null) for (int i = 0; i < 9; i++) if (cli.eu.inv.get(i) == null) { v = i; break; } cli.criar(v, s); cli.eu.trocarMao(v);
    }
    private void foto(int L, int A) { Pixmap m = Pixmap.createFromFrameBuffer(0, 0, L, A); java.nio.ByteBuffer b = m.getPixels(); for (int k = 3; k < L * A * 4; k += 4) b.put(k, (byte) 255); File d = new File(plat.pasta(), "fotos"); d.mkdirs(); final File f = new File(d, new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", java.util.Locale.ROOT).format(new java.util.Date()) + ".png"); try { PixmapIO.writePNG(new FileHandle(f), m, 6, true); aviso("Foto guardada em " + f.getPath()); } catch (RuntimeException e) { aviso("Não deu para guardar a foto"); } m.dispose(); }
    public void tirarFoto() { pedeFoto = true; }

    // ------------------------------------------------------------------ entrada
    private float pxy(int v, boolean y) { return v * (y ? Gdx.graphics.getBackBufferHeight() / (float) Math.max(1, Gdx.graphics.getHeight()) : Gdx.graphics.getBackBufferWidth() / (float) Math.max(1, Gdx.graphics.getWidth())); }
    @Override public boolean keyDown(int k) {
        if (!pronto) return false; if (k != Input.Keys.BACK) controle.largar(); if (k == Input.Keys.F11) { telaCheia(!op.telaCheia); op.gravar(); return true; } Tela t = tela(); if (t == null) { if (k != Input.Keys.BACK) toque.usado = toque.usado && plat.celular(); apertou(k); return true; } if (k == Input.Keys.V && (Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT))) { ui.escrito.append((char) 22); return true; }
        if (k == op.tecla[Opcoes.FOTO]) pedeFoto = true; if (t.tecla(k)) return true; if (k == Input.Keys.ESCAPE || k == Input.Keys.BACK) { if (!ui.foco().isEmpty() && k == Input.Keys.BACK) ui.foco(""); else t.voltar(); return true; } ui.teclas.add(k); return true;
    }
    @Override public boolean keyUp(int k) { return false; }
    @Override public boolean keyTyped(char c) { if (!pronto || tela() == null) return false; if (abriuAgora > 0 && relogio - abriuAgora < 0.05) return true; if (c == '\b' || c >= 32 && c != 127) { if (!(Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) && !Gdx.input.isKeyPressed(Input.Keys.ALT_RIGHT))) ui.escrito.append(c); } return true; }
    /** Evita que a tecla que abriu a conversa apareça escrita nela. */
    public double abriuAgora;
    @Override public boolean touchDown(int x, int y, int q, int b) {
        if (!pronto) return false; controle.largar(); float X = pxy(x, false), Y = pxy(y, true); if (tela() == null && ui.toque && jogando() && (b == Input.Buttons.LEFT || plat.celular())) { toque.usado = true; toque.desce(q, X / p.E, Y / p.E); return true; } if (tela() == null) { apertou(b == Input.Buttons.LEFT ? -1 : b == Input.Buttons.RIGHT ? -2 : b == Input.Buttons.MIDDLE ? -3 : -b - 1); return true; }
        if (q > 0) return true; if (b == Input.Buttons.LEFT) { ui.desce = true; deFora = false; ultX = ui.x = X / p.E; ultY = ui.y = Y / p.E; } else if (b == Input.Buttons.RIGHT) ui.desceD = true; else if (b == Input.Buttons.MIDDLE) ui.desceM = true; return true;
    }
    /** Toque tão rápido que apertou e soltou no mesmo quadro (aparelho lento): o soltar espera o quadro seguinte, senão o clique se perde. */
    private boolean soltaDepois;
    @Override public boolean touchUp(int x, int y, int q, int b) { if (!pronto) return false; toque.sobe(q, pxy(x, false) / p.E, pxy(y, true) / p.E); if (q == 0 && b == Input.Buttons.LEFT) { if (ui.desce) soltaDepois = true; else ui.solta = true; } return true; }
    @Override public boolean touchCancelled(int x, int y, int q, int b) { return touchUp(x, y, q, b); }
    @Override public boolean touchDragged(int x, int y, int q) { if (!pronto) return false; if (tela() == null) toque.move(q, pxy(x, false) / p.E, pxy(y, true) / p.E); return true; }
    @Override public boolean mouseMoved(int x, int y) { if (pronto && controle.usado && Math.abs(x - mouseX) + Math.abs(y - mouseY) > 4) controle.largar(); mouseX = x; mouseY = y; return false; } private int mouseX, mouseY;
    @Override public boolean scrolled(float a, float b) { if (!pronto) return false; controle.largar(); if (tela() != null) { ui.roda += b; return true; } if (jogando() && b != 0) cli.eu.trocarMao(cli.eu.mao + (b > 0 ? 1 : -1)); return true; }

    // ------------------------------------------------------------------ palco
    @Override public void som(int n, double x, double y, double z, float v, float t) { audio.tocar(n, x, y, z, v, t); }
    public void som2D(int n, float v, float t) { if (audio != null) audio.solto(n, v, t); }
    @Override public void fx(int t, double x, double y, double z, int n, float e, float v, int d) { cena.particulas.fx(t, x, y, z, n, e, v, d); }
    @Override public void aviso(String t) { hud.aviso(t); }
    @Override public void titulo(String a, String b) { hud.titulo(a, b); }
    @Override public void conquista(String k) { hud.conquista(k); som2D(Som.ACHOU, 0.8f, 1); }
    @Override public void tremor(float f) { cena.tremor = Math.max(cena.tremor, f); if (op.vibrar && f > 0.2f) plat.vibrar((int) (30 + f * 60)); }

    // ------------------------------------------------------------------ fim
    @Override public void resume() { confere = true; if (audio != null) audio.pausar(false); }
    @Override public void pause() { if (op != null) op.gravar(); if (audio != null && plat.celular()) audio.pausar(true); if (plat.celular() && jogando() && tela() == null) pausar(); if (plat.celular()) salvarJa(1500); }
    /** Guarda o mundo aberto sem sair dele. No celular o sistema pode encerrar o app em segundo plano a qualquer momento; no PC, ao desligar. */
    public void salvarJa(long ms) { GameServer s = srv; if (s != null && !vitrine) s.salvarJa(ms); Thread t = salvando; if (t != null) try { t.join(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }
    @Override public void dispose() { if (op != null) op.gravar(); if (cli != null || srv != null) largar(); Thread t = salvando; if (t != null) try { t.join(20000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } if (audio != null) audio.dispose(); }
}
