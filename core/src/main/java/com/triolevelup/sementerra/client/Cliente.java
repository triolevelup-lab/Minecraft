package com.triolevelup.sementerra.client;

import com.badlogic.gdx.utils.IntMap;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entidades;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.Menus;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.Msg;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;

/** Sessão de jogo deste aparelho: fala com o servidor e mantém o mundo visível. Não depende de placa de vídeo. */
public final class Cliente {
    public final Conn c; public final Eu eu; public ClientWorld w; public Palco palco = Palco.VAZIO;
    public final IntMap<Entity> ents = new IntMap<Entity>();
    public String mundo = ""; public long seed; public boolean hardcore, caos, comandos; public int dificuldade = 2, nx, ny, nz;
    public boolean entrou, morto, sonhando, noVeu; public String motivoMorte = ""; public String fim;
    /** Conversa: textos e quando chegaram. */
    public static final class Linha { public final String t; public final long quando = System.currentTimeMillis(); Linha(String t) { this.t = t; } }
    public final ArrayList<Linha> conversa = new ArrayList<Linha>();
    public static final class Colega { public String nick; public int eid, dim; }
    /** Item viajando dentro dos tubos. */
    public static final class Pacote {
        public ItemStack s; public int[] p; public long ini;
        /** Posição depois de d blocos de caminho; false = chegou. */
        public boolean em(float d, float[] o) { for (int i = 3; i < p.length; i += 3) { float c = Math.abs(p[i] - p[i - 3]) + Math.abs(p[i + 1] - p[i - 2]) + Math.abs(p[i + 2] - p[i - 1]); if (d <= c) { float t = c == 0 ? 0 : d / c; for (int k = 0; k < 3; k++) o[k] = p[i - 3 + k] + (p[i + k] - p[i - 3 + k]) * t; return true; } d -= c; } return false; }
    }
    public final ArrayList<Pacote> pacotes = new ArrayList<Pacote>();
    public final ArrayList<Colega> colegas = new ArrayList<Colega>();
    /** Rachaduras feitas por outros jogadores: eid -> {x, y, z, estágio}. */
    public final IntMap<int[]> rachas = new IntMap<int[]>();
    /** Véu do portal na tela, 0..1. */
    public float veu; public int ping; private long pingT; public float veuAnt;

    public Cliente(Conn c, String nick, long visual, int dist) { this.c = c; eu = new Eu(this); eu.nick = nick; eu.visual = visual; manda(Conn.msg(Msg.OLA).vi(Msg.VERSAO).str(nick).l(visual).b(dist)); }
    void manda(Buf b) { c.manda(b); }

    // ------------------------------------------------------------------ passo
    public void tick() {
        receber(); if (w == null) return; w.tempo++; w.hora++; veuAnt = veu; veu = Mth.clamp(veu + (noVeu ? 0.025f : -0.05f), 0, 1);
        w.listarVeiculos(); eu.tick(); eu.animar();
        for (int i = 0; i < w.entidades.size(); i++) { Entity e = w.entidades.get(i); if (e == eu) continue; e.tickCliente(); if (e instanceof Living) { Living l = (Living) e; l.animar(); passos(l); } if (e.morta) { tirar(e); i--; } }
        for (int i = 0; i < w.entidades.size(); i++) { Entity e = w.entidades.get(i); if (!e.passageiros.isEmpty()) e.posicionarPassageiros(); }
        if (eu.montaria instanceof com.triolevelup.sementerra.entity.Veiculo) { float g = Mth.wrap(eu.montaria.yaw - eu.montaria.pyaw); eu.yaw += g; eu.giroMont = g; } passos(eu); if (w.tempo % 60 == 0) { pingT = System.nanoTime(); manda(Conn.msg(Msg.PING).l(pingT)); }
    }

    /** Som dos passos de quem anda por perto. */
    private void passos(Living l) {
        if (!l.noChaoVisual() || l.passoAmp < 0.12f || l.montaria != null || l.agachado) return; float ritmo = l instanceof Player ? 2.4f : 2.2f + l.alt * 0.8f; if ((int) (l.passoFase / ritmo) == (int) ((l.passoFase - l.passoAmp) / ritmo)) return; if (l != eu && l.dist2(eu) > 400) return;
        Block b = w.bloco(l.bx(), Mth.floor(l.y - 0.2), l.bz()); if (b.ar() || b.liquido) return; Block a = w.bloco(l.bx(), l.by(), l.bz()); if (a == Blocks.NEVE_CAMADA) b = a; palco.som(Som.PASSO + b.som, l.x, l.y, l.z, l == eu ? 0.18f : Math.min(0.5f, 0.1f + l.larg * 0.15f), 0.9f + w.rng.nextFloat() * 0.2f);
    }

    // ------------------------------------------------------------------ mensagens
    /** Uma mensagem que não deu para entender nunca derruba o jogo. */
    public int tropecos;
    public void receber() {
        Object o; int n = 0, col = 0; while (n++ < 3000 && (o = c.recebe()) != null) { if (o instanceof Chunk) { if (w != null) w.instalar((Chunk) o); if (++col >= 14) break; } else try { mensagem((Buf) o); } catch (RuntimeException e) { if (tropecos++ < 8) e.printStackTrace(); } }
        if (!c.aberta() && !c.pendente() && fim == null) fim = c.motivo.isEmpty() ? "Ligação encerrada" : c.motivo;
    }

    private void mensagem(Buf b) {
        int t = b.b();
        switch (t) {
            case Msg.BEMVINDO: { eu.eid = b.vi(); seed = b.l(); mundo = b.str(); eu.nick = b.str(); eu.modo = b.b(); int f = b.b(); hardcore = (f & 1) != 0; caos = (f & 2) != 0; comandos = (f & 4) != 0; dificuldade = b.b(); nx = b.i(); ny = b.i(); nz = b.i(); int n = b.vi(); for (int i = 0; i < n; i++) eu.feitos.add(b.str()); n = b.vi(); for (int i = 0; i < n; i++) eu.bestiario.add(b.str()); entrou = true; return; }
            case Msg.DIMENSAO: { Dimension d = Dimension.get(b.i()); w = new ClientWorld(d, seed, this); ents.clear(); rachas.clear(); eu.montaria = null; eu.passageiros.clear(); eu.w = w; eu.morta = false; w.entidades.add(eu); ents.put(eu.eid, eu); int id = b.vi(); eu.impor(id, b.d(), b.d(), b.d(), b.f(), b.f()); if (d.id != 0) palco.titulo(d.nome, d.descricao); return; }
            case Msg.LARGA: { int x = b.i(), z = b.i(); if (w != null) w.largar(x, z); return; }
            case Msg.BLOCO: { int n = b.us(); for (int i = 0; i < n; i++) { int x = b.i(), y = b.ub(), z = b.i(), id = b.us(), m = b.ub(); if (w.id(x, y, z) != id || w.meta(x, y, z) != m) w.por(x, y, z, id, m, false); } return; }
            case Msg.BE: { int x = b.i(), y = b.ub(), z = b.i(); Data d = Data.read(b); BlockEntity e = w.be(x, y, z); if (e != null) e.lerSync(d); return; }
            case Msg.NASCE: { int eid = b.vi(), tp = b.b(); double x = b.d(), y = b.d(), z = b.d(); float yw = b.f(), pt = b.f(); Entity e = Entidades.daRede(tp, b); if (e == null) return; Entity v = ents.get(eid); if (v != null && v != eu) tirar(v); e.eid = eid; e.w = w; e.pos(x, y, z); e.yaw = e.pyaw = e.ayaw = yw; e.pitch = e.ppitch = e.apitch = pt; if (e instanceof Living) { ((Living) e).corpoYaw = ((Living) e).pCorpoYaw = yw; } w.entidades.add(e); ents.put(eid, e); estado(e, b); return; }
            case Msg.MOVE: { int n = b.vi(); for (int i = 0; i < n; i++) { int id = b.vi(); double x = b.i() / 512.0, y = b.i() / 512.0, z = b.i() / 512.0; float yw = b.b() * 360 / 256f, pt = b.b() * 360 / 256f; Entity e = ents.get(id); if (e == null || e == eu) continue; if (e.montaria != null) { e.yaw += Mth.wrap(yw - e.yaw); e.pitch = pt; continue; } e.alvoRede(x, y, z, yw, pt); if (e == eu.montaria) e.passosInterp = 2; } return; }
            case Msg.ESTADO: { Entity e = ents.get(b.vi()); if (e != null) estado(e, b); return; }
            case Msg.SOME: { int n = b.vi(); for (int i = 0; i < n; i++) { int id = b.vi(); Entity e = ents.get(id); if (e == null || e == eu) continue; if (e instanceof Living && ((Living) e).vida <= 0 && ((Living) e).tempoMorte < 20) { ents.remove(id); w.entidades.remove(e); } else tirar(e); rachas.remove(id); } return; }
            case Msg.EVENTO: { int id = b.vi(), cod = b.b(), dado = b.i(); if (id == 0) { if (cod == 100) palco.titulo(b.str(), b.str()); return; } Entity e = ents.get(id); if (e != null) evento(e, cod, dado); return; }
            case Msg.SOM: palco.som(b.us(), b.f(), b.f(), b.f(), b.f(), b.f()); return;
            case Msg.FX: palco.fx(b.b(), b.f(), b.f(), b.f(), b.us(), b.f(), b.f(), b.i()); return;
            case Msg.HORA: { long a = b.l(), h = b.l(); float ch = b.f(), tr = b.f(); dificuldade = b.b(); if (w != null) { w.tempo = a; w.hora = h; w.chuva = ch; w.trovao = tr; } return; }
            case Msg.STATUS: { float v = eu.vida; eu.vida = b.f(); eu.vidaMax = b.f(); eu.absorcao = b.f(); eu.fome = b.b(); eu.sat = b.f(); eu.ar = b.s(); eu.xpNivel = b.vi(); eu.xp = b.f(); eu.mana = b.f(); eu.manaMax = b.f(); int m = b.b(), f = b.b(), mao = b.b(); if (m != eu.modo) { eu.modo = m; if (m == Player.SOBREVIVENCIA) eu.voando = false; } eu.dormindo = (f & 1) != 0 ? Math.max(1, eu.dormindo) : 0; noVeu = (f & 2) != 0; eu.fogo = (f & 4) != 0 ? 40 : 0; sonhando = (f & 16) != 0; if (eu.vida > 0 && v <= 0) morto = false; return; }
            case Msg.INV: { int i = b.b(); ItemStack q = ItemStack.read(b); if (i < 36) eu.inv.it[i] = q; else if (i < 40) eu.armadura[i - 36] = q; else if (i == 40) eu.segunda.it[0] = q; else eu.cursor = q; return; }
            case Msg.MENU: { int id = b.vi(), k = b.b(); Menu m = null; if (k == 0) { BlockEntity e = w.be(b.i(), b.ub(), b.i()); if (e != null) m = e.menu(eu); if (m != null) m.be = e; } else { Data d = Data.read(b); m = Menus.deRede(eu, d); if (m != null) m.rede = d; } if (m == null) { manda(Conn.msg(Msg.FECHA)); return; } m.id = id; eu.menu = m; return; }
            case Msg.SLOT: { int id = b.vi(), s = b.s(); ItemStack q = ItemStack.read(b); if (eu.menu != null && eu.menu.id == id && s < eu.menu.slots.size()) { com.triolevelup.sementerra.menu.Slot l = eu.menu.slots.get(s); if (l.i < l.inv.it.length) l.inv.it[l.i] = q; } return; }
            case Msg.VALOR: { int id = b.vi(), n = b.vi(); int[] v = new int[n]; for (int i = 0; i < n; i++) v[i] = b.i(); if (eu.menu != null && eu.menu.id == id) eu.menu.val = v; return; }
            case Msg.FECHOU: { int id = b.vi(); if (eu.menu != null && eu.menu.id == id) { eu.menu = null; eu.cursor = null; } return; }
            case Msg.AVISO: palco.aviso(b.str()); return; case Msg.FALA: { String q = b.str(); conversa.add(new Linha(q)); while (conversa.size() > 120) conversa.remove(0); return; }
            case Msg.VELOCIDADE: eu.vx = b.f(); eu.vy = b.f(); eu.vz = b.f(); if (eu.vy > 0) eu.noChao = false; return;
            case Msg.TELEPORTE: { int id = b.vi(); eu.impor(id, b.d(), b.d(), b.d(), b.f(), b.f()); return; }
            case Msg.MONTA: { int id = b.vi(); Entity m = id == 0 ? null : ents.get(id); if (eu.montaria != null && eu.montaria != m) eu.desmontar(); if (m != null && eu.montaria != m) { eu.montar(m); if (m.porPartes()) { eu.yaw = eu.pyaw = Mth.wrap(m.yaw); eu.pitch = eu.ppitch = 6; } } return; }
            case Msg.MORTE: motivoMorte = b.str(); morto = true; eu.vida = 0; eu.menu = null; eu.cursor = null; eu.usando = 0; return;
            case Msg.RACHA: { int id = b.vi(), x = b.i(), y = b.ub(), z = b.i(), e = b.b(); if (e < 0) rachas.remove(id); else rachas.put(id, new int[]{x, y, z, e}); return; }
            case Msg.CONQUISTA: { String k = b.str(); eu.feitos.add(k); palco.conquista(k); return; } case Msg.BICHO: eu.bestiario.add(b.str()); return;
            case Msg.TCHAU: fim = b.str(); return; case Msg.PONG: ping = (int) ((System.nanoTime() - b.l()) / 1000000); return;
            case Msg.EFEITOS: { java.util.Arrays.fill(eu.efT, 0); int n = b.b(); for (int i = 0; i < n; i++) { int f = b.b(); eu.efT[f] = b.vi(); eu.efN[f] = (byte) b.b(); } return; }
            case Msg.TREMOR: palco.tremor(b.f()); return; case Msg.CAOS: b.b(); palco.titulo(b.str(), b.str()); return;
            case Msg.PACOTE: { Pacote q = new Pacote(); q.s = ItemStack.read(b); int n = b.vi(); q.p = new int[n * 3]; for (int i = 0; i < n; i++) { q.p[i * 3] = b.i(); q.p[i * 3 + 1] = b.ub(); q.p[i * 3 + 2] = b.i(); } q.ini = System.nanoTime(); synchronized (pacotes) { if (pacotes.size() > 120) pacotes.remove(0); pacotes.add(q); } return; }
            case Msg.JOGADORES: { colegas.clear(); int n = b.vi(); for (int i = 0; i < n; i++) { Colega q = new Colega(); q.nick = b.str(); q.eid = b.vi(); q.dim = b.i(); colegas.add(q); } return; }
            default:
        }
    }

    private void estado(Entity e, Buf b) {
        int m = b.vi(); if (e != eu) { if (m == 0) { if (e.montaria != null) { e.montaria.passageiros.remove(e); e.montaria = null; } } else { Entity q = ents.get(m); if (q != null && e.montaria != q) { if (e.montaria != null) e.montaria.passageiros.remove(e); e.montaria = q; q.passageiros.add(e); } } }
        if (e == eu) return; boolean viva = e instanceof Living && ((Living) e).vida > 0; e.lerEstado(b); if (e instanceof Living && viva && ((Living) e).vida <= 0) ((Living) e).tempoMorte = 0;
    }
    private void evento(Entity e, int cod, int dado) { if (e == eu) { if (cod == 1) { eu.ferido = 10; palco.tremor(0.25f + dado * 0.03f); } else if (cod == 3) eu.tempoMorte = 0; else if (cod == 40) eu.foguete = dado; return; } e.evento(cod, dado); }
    private void tirar(Entity e) { for (Entity p : new ArrayList<Entity>(e.passageiros)) { p.montaria = null; } e.passageiros.clear(); if (e.montaria != null) { e.montaria.passageiros.remove(e); e.montaria = null; } e.morta = true; ents.remove(e.eid); w.entidades.remove(e); }

    // ------------------------------------------------------------------ ações da tela
    public void clique(int slot, int botao, int modo) { if (eu.menu != null) manda(Conn.msg(Msg.CLIQUE).vi(eu.menu.id).s(slot).b(botao).b(modo)); }
    public void acao(int a, int v, String t) { if (eu.menu != null) manda(Conn.msg(Msg.ACAO).vi(eu.menu.id).vi(a).i(v).str(t == null ? "" : t)); }
    public void craftar(int receita, int qtd) { manda(Conn.msg(Msg.CRAFTA).vi(receita).vi(qtd)); }
    public void fecharMenu() { if (eu.menu == null) return; eu.menu = null; eu.cursor = null; manda(Conn.msg(Msg.FECHA)); }
    public void abrirInventario() { manda(Conn.msg(Msg.INVENTARIO)); }
    /** Sai da cama antes de amanhecer. */
    void levantar() { manda(Conn.msg(Msg.ENTRADA).f(0).f(0).b(2).f(eu.yaw).f(eu.pitch)); }
    public void falar(String t) { manda(Conn.msg(Msg.CHAT).str(t)); }
    public void renascer() { manda(Conn.msg(Msg.RENASCE)); }
    public void desmontar() { manda(Conn.msg(Msg.DESMONTA)); }
    public void largarItem(boolean tudo) { if (eu.naMao() == null) return; manda(Conn.msg(Msg.SOLTA).bool(tudo)); eu.golpear(); }
    public void criar(int slot, ItemStack s) { Buf b = Conn.msg(Msg.CRIA).s(slot); ItemStack.write(b, s); manda(b); if (slot == -1) eu.cursor = s; else if (slot >= 0 && slot < 36) eu.inv.it[slot] = s; }
    public void trocarMaos() { manda(Conn.msg(Msg.TROCA_MAO)); }
    public void distancia(int d) { manda(Conn.msg(Msg.DISTANCIA).b(d)); }
    public void pausar(boolean v) { manda(Conn.msg(Msg.PAUSA).bool(v)); }
    public void sair() { c.fechar("saiu"); }
    /** Fração do terreno em volta que já chegou (0..1), para a tela de espera. */
    public float carregado(int r) { if (w == null) return 0; int cx = eu.bx() >> 4, cz = eu.bz() >> 4, n = 0, t = 0; for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) { if (a * a + b * b > (r + 0.7f) * (r + 0.7f)) continue; t++; if (w.chunk(cx + a, cz + b) != null) n++; } return n / (float) t; }
}
