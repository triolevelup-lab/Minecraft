package com.triolevelup.sementerra.server;

import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.LongMap;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Colocar;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.MenuInv;
import com.triolevelup.sementerra.menu.Slot;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.Msg;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Um jogador conectado: interpreta o que ele manda, roda suas regras (fome, uso de itens, mineração) e mantém o cliente dele em dia. */
public final class ServerPlayer extends Player {
    public final GameServer s; public final Conn c; public int dist = 8;
    /** Velocidade mudada pelo servidor (empurrão, explosão): o cliente precisa saber. */
    public boolean velMudou;
    /** Ticks restantes do efeito visual de portal. */
    int noVeu;
    final LongMap<Boolean> enviados = new LongMap<Boolean>(); final IntMap<int[]> segue = new IntMap<int[]>();
    /** Contadores das conquistas. */
    int quebrou, colocou; final java.util.HashSet<String> chefes = new java.util.HashSet<String>(), espadas = new java.util.HashSet<String>(), biomas = new java.util.HashSet<String>();
    private int tp, idMenu; private boolean fxMudou = true, novoNoMundo = true; long entrou;

    public ServerPlayer(GameServer s, Conn c) { this.s = s; this.c = c; passo = 0; }
    public WorldS ws() { return (WorldS) w; }
    void manda(Buf b) { c.manda(b); }

    // ------------------------------------------------------------------ mundo e posição
    void entrarEm(WorldS n, double X, double Y, double Z) {
        if (n == w && !novoNoMundo) { irPara(X, Y, Z); return; }
        if (w != null) { WorldS v = ws(); v.jogs.remove(this); v.entidades.remove(this); for (ServerPlayer p : v.jogs) if (p.segue.remove(eid) != null) p.manda(Conn.msg(Msg.SOME).vi(1).vi(eid)); v.rastros.remove(eid); }
        if (montaria != null) desmontar(); novoNoMundo = false; enviados.clear(); segue.clear(); w = n; pos(X, Y, Z); vx = vy = vz = 0; queda = 0; n.jogs.add(this); n.entidades.add(this); tp++; iEsp = 0; ultEst = "";
        manda(Conn.msg(Msg.DIMENSAO).i(n.dim.id).vi(tp).d(X).d(Y).d(Z).f(yaw).f(pitch)); n.receberProntos(); horaPara(); feitoDim(n.dim.id); s.listaJogadores();
    }
    void irPara(double X, double Y, double Z) { pos(X, Y, Z); vx = vy = vz = 0; queda = 0; tp++; manda(Conn.msg(Msg.TELEPORTE).vi(tp).d(X).d(Y).d(Z).f(yaw).f(pitch)); }
    void horaPara() { manda(Conn.msg(Msg.HORA).l(w.tempo).l(w.hora).f(w.chuva).f(w.trovao).b(s.dificuldade)); }

    @Override public void desmontar() { if (montaria == null) return; super.desmontar(); andaF = andaL = 0; pulo = false; if (w != null && !novoNoMundo) { avisarMontaria(); irPara(x, y, z); } }
    @Override public void montar(Entity m) { super.montar(m); avisarMontaria(); }
    void avisarMontaria() { manda(Conn.msg(Msg.MONTA).vi(montaria == null ? 0 : montaria.eid)); }

    // ------------------------------------------------------------------ colunas
    private static int[][] espiral(int r) { ArrayList<int[]> l = new ArrayList<int[]>(); for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if (a * a + b * b <= (r + 0.7) * (r + 0.7)) l.add(new int[]{a, b, a * a + b * b}); java.util.Collections.sort(l, new java.util.Comparator<int[]>() { @Override public int compare(int[] p, int[] q) { return p[2] - q[2]; } }); return l.toArray(new int[0][]); }
    private int[][] esp; private int espR = -1, iEsp, espCx, espCz;

    void tickColunas() {
        WorldS w = ws(); int cx = bx() >> 4, cz = bz() >> 4; if (espR != dist) { esp = espiral(dist); espR = dist; iEsp = 0; }
        if (cx != espCx || cz != espCz) {
            espCx = cx; espCz = cz; iEsp = 0; List<Long> fora = null; for (LongMap.Entry<Boolean> e : enviados.entries()) { int X = Mth.keyCx(e.key), Z = Mth.keyCz(e.key); if (Math.max(Math.abs(X - cx), Math.abs(Z - cz)) > dist + 1) { if (fora == null) fora = new ArrayList<Long>(); fora.add(e.key); } }
            if (fora != null) for (long k : fora) { enviados.remove(k); manda(Conn.msg(Msg.LARGA).i(Mth.keyCx(k)).i(Mth.keyCz(k))); }
        }
        int cota = c.local() ? 10 : c.fila() > 60 ? 0 : 5, pede = 40 - w.naFila(); boolean falta = false; int ini = iEsp;
        for (int i = ini; i < esp.length; i++) {
            int X = cx + esp[i][0], Z = cz + esp[i][1]; long k = Mth.chunkKey(X, Z); if (enviados.containsKey(k)) { if (!falta) iEsp = i + 1; continue; } falta = true;
            if (w.completa(X, Z)) { if (cota-- <= 0) break; enviados.put(k, Boolean.TRUE); c.manda(w.paraEnvio(w.chunk(X, Z))); }
            else if (pede > 0) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (w.chunk(X + a, Z + b) == null) { w.pedir(X + a, Z + b); pede--; } }
            else if (cota <= 0) break;
        }
    }

    // ------------------------------------------------------------------ entidades vistas
    void verEntidades(WorldS w, List<Integer> somem) {
        Buf so = null; int ns = 0; for (int id : somem) if (segue.remove(id) != null) { if (so == null) so = new Buf(64); so.vi(id); ns++; }
        Buf mv = null; int nm = 0;
        for (int i = 0; i < w.entidades.size(); i++) {
            Entity e = w.entidades.get(i); if (e == this) continue; WorldS.Rastro q = w.rastros.get(e.eid); if (q == null) continue; int[] t = segue.get(e.eid); double r = WorldS.alcance(e) + (t != null ? 8 : 0), dx = e.x - x, dz = e.z - z;
            boolean ve = dx * dx + dz * dz < r * r && enviados.containsKey(Mth.chunkKey(e.bx() >> 4, e.bz() >> 4)) && !(e instanceof Player && ((Player) e).espectador() && !espectador());
            if (ve && t == null) { segue.put(e.eid, new int[]{q.verE, q.verP}); Buf b = Conn.msg(Msg.NASCE).vi(e.eid).b(e.tipo()).d(e.x).d(e.y).d(e.z).f(e.yaw).f(e.pitch); e.escreverNasce(b); b.bytes(q.est, 0, q.est.length); manda(b); }
            else if (!ve && t != null) { segue.remove(e.eid); if (so == null) so = new Buf(64); so.vi(e.eid); ns++; }
            else if (ve) {
                if (t[0] != q.verE) { t[0] = q.verE; manda(Conn.msg(Msg.ESTADO).vi(e.eid).bytes(q.est, 0, q.est.length)); }
                if (t[1] != q.verP) { t[1] = q.verP; if (mv == null) mv = new Buf(512); mv.vi(e.eid).i((int) Math.round(q.x * 512)).i((int) Math.round(q.y * 512)).i((int) Math.round(q.z * 512)).b((int) (q.yaw * 256 / 360)).b((int) (q.pitch * 256 / 360)); nm++; }
            }
        }
        if (ns > 0) manda(Conn.msg(Msg.SOME).vi(ns).bytes(so.a, 0, so.len)); if (nm > 0) manda(Conn.msg(Msg.MOVE).vi(nm).bytes(mv.a, 0, mv.len));
    }

    // ------------------------------------------------------------------ mensagens do cliente
    void mensagem(Buf b) {
        int t = b.b(); if (vida <= 0 && t != Msg.RENASCE && t != Msg.CHAT && t != Msg.PING && t != Msg.DISTANCIA && t != Msg.PAUSA) return; horaMsg = b.hora; if (usando > 0 && passos(usoHora, horaMsg) > usando) tickUso(horaMsg);
        switch (t) {
            case Msg.POS: {
                int id = b.vi(); double X = b.d(), Y = b.d(), Z = b.d(); float yw = b.f(), pt = b.f(); int f = b.ub(); if (id != tp) return; yaw = yw; pitch = Mth.clamp(pt, -90, 90); agachado = (f & 2) != 0; correndo = (f & 4) != 0; voando = (f & 8) != 0 && (modo != SOBREVIVENCIA || tem(Fx.VOO)); if ((f & 8) != 0 && !voando) efeito(Fx.PLUMA, 120, 0); planando = (f & 16) != 0 && armadura[2] != null; if (planando && idade % 20 == 0) desgastar(armadura[2], 1); jato = (f & 32) != 0 && armadura[2] != null && (criativo() || Item.gastaEnergia(armadura[2], 40)) ? 4 : 0; if (montaria != null || Double.isNaN(X + Y + Z)) return;
                double dy = Y - y, q = dist2(X, Y, Z); if (q > 400) { irPara(x, y, z); return; } vx = X - x; vy = dy; vz = Z - z; double h = Math.sqrt(vx * vx + vz * vz); if (h > 0.01) { if (naAgua) cansar((float) h * 0.01f); else if (correndo) cansar((float) h * 0.1f); }
                x = X; y = Y; z = Z; if ((f & 1) != 0) { if (dy < 0) queda -= dy; if (queda > 0 && !voando) caiu(queda, w.bloco(bx(), Mth.floor(y - 0.2), bz())); queda = 0; noChao = true; } else { if (dy < 0 && !voando) queda -= dy; else if (dy > 0.0001) { if (noChao && dy > 0.1) cansar(correndo ? 0.2f : 0.05f); queda = 0; } noChao = false; } if (voando || naAgua || jato > 0 || planando && dy > -0.6) queda = 0; return;
            }
            case Msg.ENTRADA: andaF = Mth.clamp(b.f(), -1, 1); andaL = Mth.clamp(b.f(), -1, 1); { int f = b.b(); pulo = (f & 1) != 0; agachado = (f & 2) != 0; correndo = (f & 4) != 0; } yaw = b.f(); pitch = b.f(); if (agachado && dormindo > 0) { agachado = false; dormindo = 0; } return;
            case Msg.CAVA: cavar(b.b(), b.i(), b.ub(), b.i(), b.b()); return;
            case Msg.USA: usarBloco(b.i(), b.ub(), b.i(), b.b(), b.ub() / 255f, b.ub() / 255f, b.ub() / 255f); return;
            case Msg.USA_AR: yaw = b.f(); pitch = b.f(); usarAr(); return;
            case Msg.PARA: parar(true); return;
            case Msg.GOLPE: { recarga = Math.max(recarga, Math.min(200, passos(recHora, horaMsg))); recHora = horaMsg; Entity e = alvo(b.vi(), alcanceGolpe() + 1.6f); golpear(); if (espectador()) return; if (e == null) { recarga = 0; return; } dormindo = 0; Combate.golpe(this, e); return; }
            case Msg.INTERAGE: { Entity e = alvo(b.vi(), alcance() + 1.6f); pecaAlvo = b.vi(); if (e == null || espectador()) return; if (e instanceof Mob) registrar((Mob) e); if (e.interagir(this)) golpear(); else usarAr(); return; }
            case Msg.MAO: { int m = b.b(); if (m >= 0 && m < 9 && m != mao) { mao = m; usando = 0; bloqueando = false; recarga = 0; recHora = horaMsg; } return; }
            case Msg.CLIQUE: { int id = b.vi(), sl = b.s(), bt = b.b(), md = b.b(); if (menu == null || menu.id != id) return; if (md == Menu.BARRA && (bt < 0 || bt > 8 && bt != 40)) return; try { menu.clique(sl, bt, md); } catch (RuntimeException e) { s.erro("clique", e); } sincronizar(); return; }
            case Msg.FECHA: if (menu != null) fechar(); return;
            case Msg.ACAO: { int id = b.vi(), a = b.vi(), v = b.i(); String q = b.str(); if (menu != null && menu.id == id) try { menu.acao(a, v, q); } catch (RuntimeException e) { s.erro("ação", e); } return; }
            case Msg.CRAFTA: craftar(b.vi(), b.vi()); sincronizar(); return;
            case Msg.CHAT: { String q = b.str(); if (q.length() > 240) q = q.substring(0, 240); if (q.startsWith("/")) Comandos.executar(this, q.substring(1)); else if (!q.trim().isEmpty()) s.falar("<" + nick + "> " + q); return; }
            case Msg.CRIA: { int i = b.s(); ItemStack q = ItemStack.read(b); if (!criativo()) { sujarTudo(); return; } if (i == -1) cursor = q; else if (i == -2) { if (q != null) jogar(q); } else if (i < 36) inv.set(i, q); else if (i < 40) armadura[i - 36] = q; else if (i == 40) segunda.set(0, q); marcaInv(i, q); return; }
            case Msg.INVENTARIO: { MenuInv m = new MenuInv(this, 2, null); m.rede = new Data().put("t", "inv"); abrir(m); sincronizar(); return; }
            case Msg.SOLTA: { boolean tudo = b.bool(); ItemStack q = naMao(); if (q == null || espectador()) return; ItemStack f = q.tirar(tudo ? q.n : 1); inv.set(mao, q); jogar(f); usando = 0; return; }
            case Msg.RENASCE: if (vida <= 0) renascer(); return;
            case Msg.DISTANCIA: dist = Mth.clamp(b.b(), 2, 24); return;
            case Msg.DESMONTA: if (montaria != null) desmontar(); return;
            case Msg.TROCA_MAO: { ItemStack q = naMao(); inv.set(mao, segunda.get(0)); segunda.set(0, q); usando = 0; bloqueando = false; return; }
            case Msg.PING: manda(Conn.msg(Msg.PONG).l(b.l())); return;
            case Msg.PAUSA: { boolean v = b.bool(); if (v) parou = horaMsg; else if (parou != 0) { long q = horaMsg - parou; usoHora += q; cHora += q; recHora += q; parou = 0; } s.pausar(this, v); return; }
            case Msg.ESPIA: return;
            default:
        }
    }
    private int jato;
    @Override protected void caiu(double d, Block chao) { if (armadura[0] != null && armadura[0].item.key.equals("botas_mola")) { if (d > 3) { desgastar(armadura[0], 1); w.som(Som.POP, x, y, z, 0.6f, 0.6f); } return; } super.caiu(d, chao); }
    private Entity alvo(int id, float alc) { if (id == 0) return null; for (Entity e : w.entidades) if (e.eid == id && !e.morta) { double r = e.larg / 2, X = Mth.clamp(x, e.x - r, e.x + r), Y = Mth.clamp(y + olhos(), e.y, e.y + e.alt), Z = Mth.clamp(z, e.z - r, e.z + r), ey = y + olhos(); double d = Mth.sq(X - x) + Mth.sq(Y - ey) + Mth.sq(Z - z); return e == this || d > alc * alc ? null : e; } return null; }
    /** Arremessa um item para a frente. */
    void jogar(ItemStack q) { com.triolevelup.sementerra.entity.ItemEnt e = new com.triolevelup.sementerra.entity.ItemEnt(q); e.pos(x, y + olhos() - 0.3, z); float cp = Mth.cos(pitch * Mth.RAD); e.vx = Mth.sin(yaw * Mth.RAD) * cp * 0.3; e.vy = -Mth.sin(pitch * Mth.RAD) * 0.3 + 0.1; e.vz = -Mth.cos(yaw * Mth.RAD) * cp * 0.3; e.espera = 40; w.nascer(e); }

    // ------------------------------------------------------------------ minerar
    private int cX, cY, cZ, cFace; private long cIni; private boolean cavando;
    /** Cavar, comer e recarregar o golpe contam pelo relógio, pela hora em que a mensagem chegou. Se o servidor atrasar (mundo nascendo num aparelho lento), o que o jogador viu acontecer continua valendo. */
    private long horaMsg, cHora, usoHora, recHora, parou;
    private static int passos(long de, long ate) { return (int) Math.min(100000, (ate - de) / 50000000L); }
    private boolean longe(int X, int Y, int Z) { return dist2(X + 0.5, Y + 0.5 - olhos(), Z + 0.5) > Mth.sq(alcance() + 2.2); }
    private void cavar(int a, int X, int Y, int Z, int face) {
        if (a == 2) { if (cavando) racha(-1); cavando = false; return; } if (espectador() || longe(X, Y, Z) || !w.carregado(X, Z)) { desfazer(X, Y, Z); return; } Block b = w.bloco(X, Y, Z); if (b.ar()) return;
        if (a == 0) { cX = X; cY = Y; cZ = Z; cFace = face; cIni = s.tempo; cHora = horaMsg; cavando = true; golpear(); if (criativo() || quebra(b) >= 1) terminar(face); }
        else if (a == 1) { if (criativo() || X == cX && Y == cY && Z == cZ && cavando && (Math.max(s.tempo - cIni, passos(cHora, horaMsg)) + 3) * quebraMax(b) >= 0.68f) { cX = X; cY = Y; cZ = Z; terminar(face); } else desfazer(X, Y, Z); }
    }
    /** Velocidade de quebra ignorando estar no ar ou na água (o cliente mede melhor que o servidor). */
    private float quebraMax(Block b) { boolean ch = noChao; noChao = true; Block l = liquido; float q = quebra(b); noChao = ch; return q; }
    private void racha(int e) { Buf b = Conn.msg(Msg.RACHA).vi(eid).i(cX).b(cY).i(cZ).b(e); for (ServerPlayer p : ws().jogs) if (p != this && p.segue.containsKey(eid)) p.manda(b); }
    /** O cliente previu algo que não vale: manda de volta como está. */
    private void desfazer(int X, int Y, int Z) { Buf b = Conn.msg(Msg.BLOCO).s(7); reenvia(b, X, Y, Z); for (int d = 0; d < 6; d++) reenvia(b, X + Dir.X[d], Y + Dir.Y[d], Z + Dir.Z[d]); manda(b); BlockEntity e = w.be(X, Y, Z); if (e != null) { Data d = e.sync(); if (d != null) { Buf q = Conn.msg(Msg.BE).i(X).b(Y).i(Z); d.write(q); manda(q); } } sujarTudo(); }
    private void reenvia(Buf b, int X, int Y, int Z) { Y = Mth.clamp(Y, 0, 255); b.i(X).b(Y).i(Z).s(w.id(X, Y, Z)).b(w.meta(X, Y, Z)); }

    private void terminar(int face) {
        cavando = false; racha(-1); int X = cX, Y = cY, Z = cZ; ItemStack st = naMao(); Block b = w.bloco(X, Y, Z); if (!quebraUm(X, Y, Z, st)) { desfazer(X, Y, Z); return; }
        if (st == null || modo == ESPECTADOR || agachado) return; int t = st.item.ferramenta;
        if (t == Tool.MARTELO && Tool.serve(t, b.ferramenta) && b.ferramenta != 0) { int ax = Dir.axis(face); for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { if (i == 0 && j == 0 || naMao() != st) continue; int A = X + (ax == 2 ? 0 : i), B = Y + (ax == 0 ? 0 : j), C = Z + (ax == 0 ? j : ax == 2 ? i : 0); Block q = w.bloco(A, B, C); if (!q.ar() && Tool.serve(t, q.ferramenta) && q.ferramenta != 0 && q.dureza >= 0 && q.dureza <= b.dureza * 1.6f + 0.5f && w.be(A, B, C) == null) quebraUm(A, B, C, st); } }
        else if (t == Tool.FOICE && (b.planta || b.familia.equals("cultivo") || b.vento != 0)) { int r = 1 + st.item.nivel / 2; for (int i = -r; i <= r; i++) for (int j = -r; j <= r; j++) for (int k = -1; k <= 1; k++) { if (naMao() != st) return; Block q = w.bloco(X + i, Y + k, Z + j); if (q.vento != 0 && (q.planta || q.familia.equals("cultivo") && w.meta(X + i, Y + k, Z + j) >= 4)) quebraUm(X + i, Y + k, Z + j, st); } }
        int v = st.enc("veia"); if (v > 0 && (b.familia.startsWith("minerio") || b.key.startsWith("minerio") || b.key.endsWith("_tronco"))) { int max = v * 10; ArrayList<int[]> f = new ArrayList<int[]>(); f.add(new int[]{X, Y, Z}); for (int i = 0; i < f.size() && max > 0; i++) { int[] o = f.get(i); for (int k = 0; k < 27 && max > 0; k++) { int A = o[0] + k % 3 - 1, B = o[1] + k / 9 - 1, C = o[2] + k / 3 % 3 - 1; if (w.bloco(A, B, C) != b || naMao() != st) continue; if (quebraUm(A, B, C, st)) { f.add(new int[]{A, B, C}); max--; } } } }
    }

    /** Quebra um bloco com as regras da ferramenta. */
    boolean quebraUm(int X, int Y, int Z, ItemStack st) {
        WorldS w = ws(); Block b = w.bloco(X, Y, Z); int m = w.meta(X, Y, Z); if (b.ar() || b.liquido || b.dureza < 0 && !criativo()) return false; BlockEntity be = w.be(X, Y, Z); boolean colhe = modo == SOBREVIVENCIA && podeColher(b, st), seda = false; List<ItemStack> l = new ArrayList<ItemStack>();
        if (colhe) { seda = st != null && st.enc("seda") > 0 && b.item != null && (b.cheio || b.familia.equals("folhas") || b.key.contains("vidro") || b.key.contains("gelo") || b.key.contains("painel") || b.key.equals("teia")); if (seda) l.add(new ItemStack(b.item, 1)); else b.drops(w, X, Y, Z, m, st, w.rng, l); if (st != null && st.enc("fundir") > 0) for (int i = 0; i < l.size(); i++) { Recipe r = Recipes.processo("fornalha", l.get(i)); if (r != null) { ItemStack q = r.sai.copy(); q.n *= l.get(i).n; l.set(i, q); w.fx(Fxs.CHAMA, X + 0.5, Y + 0.5, Z + 0.5, 4, 0.3f, 0.02f, 0); } } }
        w.semSom = X == cX && Y == cY && Z == cZ ? this : null; w.fx(Fxs.BLOCO, X + 0.5, Y + 0.5, Z + 0.5, 20, 0.5f, 0.08f, b.id | m << 16); w.som(Som.QUEBRA + b.som, X + 0.5, Y + 0.5, Z + 0.5, 0.9f, 0.8f + w.rng.nextFloat() * 0.2f); w.semSom = null; if (be != null) be.derramar();
        w.por(X, Y, Z, 0, 0, true); for (ItemStack q : l) w.soltar(q, X + 0.5, Y + 0.35, Z + 0.5); if (colhe && !seda && b.xpMax > 0) w.xp(X + 0.5, Y + 0.5, Z + 0.5, w.rng.range(b.xpMin, b.xpMax));
        if (modo == SOBREVIVENCIA) { if (st != null && st.item.ferramenta > 0 && b.dureza > 0) desgastar(st, st.item.ferramenta == Tool.ESPADA ? 2 : 1); cansar(0.005f); }
        if (b.key.endsWith("_tronco")) for (Entity e : w.perto(X, Y, Z, 24, this)) if (e instanceof Mob && ((Mob) e).esp.key.equals("curupira") && modo == SOBREVIVENCIA) { ((Mob) e).alvo = this; ((Mob) e).raiva = 600; }
        s.quebras++; Conquistas.quebrou(this, b); return true;
    }

    // ------------------------------------------------------------------ usar
    private void usarBloco(int X, int Y, int Z, int face, float hx, float hy, float hz) {
        if (longe(X, Y, Z) || !w.carregado(X, Z) || face < 0 || face > 5) { desfazer(X, Y, Z); return; } WorldS w = ws(); Block b = w.bloco(X, Y, Z); ItemStack st = naMao(); boolean ok = false;
        try {
            if (espectador()) { BlockEntity e = w.be(X, Y, Z); if (e != null && e.inv() != null) b.usar(w, X, Y, Z, w.meta(X, Y, Z), this, face, hx, hy, hz); return; }
            if (!agachado || st == null) ok = b.usar(w, X, Y, Z, w.meta(X, Y, Z), this, face, hx, hy, hz);
            if (!ok && st != null) ok = st.item.usarEm(w, this, st, X, Y, Z, face, hx, hy, hz);
            if (!ok && st != null && st.item.bloco != null) { w.semSom = this; ok = Colocar.por(w, this, st, X, Y, Z, face, hx, hy, hz); w.semSom = null; if (ok) gastarMao(st); else { int[] a = Colocar.alvo(w, st.item.bloco, X, Y, Z, face); desfazer(a[0], a[1], a[2]); } if (ok) { golpear(); return; } }
            else if (!ok && segunda.get(0) != null && segunda.get(0).item.bloco != null && (st == null || st.item.bloco == null && st.item.duracao == 0)) { ItemStack o = segunda.get(0); ok = Colocar.por(w, this, o, X, Y, Z, face, hx, hy, hz); if (ok && !criativo()) { o.n--; segunda.set(0, o); } }
        } catch (RuntimeException e) { s.erro("usar " + b.key + " com " + (st == null ? "mão" : st.item.key), e); w.semSom = null; }
        if (ok) golpear(); else if (st != null || segunda.get(0) != null) usarAr();
    }
    @Override public void colocou(Block b, int X, int Y, int Z) { cansar(0.002f); s.colocados++; Conquistas.colocou(this, b); }

    private void usarAr() {
        ItemStack st = naMao(), o = segunda.get(0); if (espectador()) return;
        if (st != null) {
            Item i = st.item;
            if (i.comivel(st) && i.duracao > 0) { if (fome < 20 || i.sempreCome || criativo()) { usando = 1; usoHora = horaMsg; return; } }
            else if (i.duracao > 0) { if (i.escudo || i.usar(w, this, st)) { usando = 1; usoHora = horaMsg; bloqueando = i.escudo; return; } }
            else if (i.vestir >= 0 && i.vestir < 4) { ItemStack v = armadura[i.vestir]; armadura[i.vestir] = st.copy(1); st.n--; inv.set(mao, st.n <= 0 ? v : st); if (st.n > 0 && v != null) dar(v); w.som(Som.CLIQUE, x, y + 1, z, 0.8f, 1.2f); return; }
            else try { if (i.usar(w, this, st)) { golpear(); if (recarga > 10) { recarga = 10; recHora = horaMsg - 500000000L; } return; } } catch (RuntimeException e) { s.erro("usar " + i.key, e); }
        }
        if (o != null && o.item.escudo) { usando = 1; usoHora = horaMsg; bloqueando = true; } else if (o != null && o.item.vestir < 0 && o.item.comivel(o) && o.item.duracao > 0 && (fome < 20 || o.item.sempreCome)) { usando = 1; usoHora = horaMsg; comeSegunda = true; }
    }
    private boolean comeSegunda;
    private void parar(boolean solta) { if (usando > 0 && solta) { ItemStack st = naMao(); if (st != null && st.item.aoSoltar && !st.item.comivel(st)) try { st.item.soltou(w, this, st, usando); } catch (RuntimeException e) { s.erro("soltar " + st.item.key, e); } } usando = 0; bloqueando = false; comeSegunda = false; }
    private void tickUso(long agora) {
        if (usando <= 0) return; usando = Math.max(usando, passos(usoHora, agora) - 1); ItemStack st = comeSegunda ? segunda.get(0) : naMao(); if (bloqueando) { usando++; return; } if (st == null) { parar(false); return; } usando++; Item i = st.item; if (!i.comivel(st)) { if (i.duracao > 0 && !i.aoSoltar && usando >= i.duracao) parar(true); return; }
        if (usando % 4 == 0 && usando > 6) { w.som(i.bebida ? Som.BEBER : Som.COMER, x, y + olhos(), z, 0.5f, 0.9f + w.rng.nextFloat() * 0.2f); if (!i.bebida) w.fx(Fxs.ITEM, x + Mth.sin(yaw * Mth.RAD) * 0.4, y + olhos() - 0.15, z - Mth.cos(yaw * Mth.RAD) * 0.4, 3, 0.1f, 0.05f, i.id); }
        if (usando < i.duracao) return; comer(i.fome, i.saciedade); i.consumido(w, this, st); if (i.key.equals("balde_leite")) curarEfeitos(); Conquistas.comeu(this, i); ItemStack v = i.devolve == null || criativo() ? null : ItemStack.of(i.devolve); if (!criativo()) { st.n--; if (comeSegunda) segunda.set(0, st); else inv.set(mao, st); if (v != null) { if (st.n <= 0 && !comeSegunda) inv.set(mao, v); else dar(v); } } w.som(Som.POP, x, y + 1.4, z, 0.4f, 0.7f); usando = 0; comeSegunda = false;
    }

    private void craftar(int id, int q) {
        if (menu == null || menu.estacao == null || id < 0 || id >= Recipes.ALL.size()) return; Recipe r = Recipes.ALL.get(id); if (!(r.est.equals(menu.estacao) || r.est.equals("mao") && menu.estacao.equals("bancada"))) return;
        if (menu instanceof MenuInv) { if (q <= 0) { ((MenuInv) menu).preencher(r); return; } ((MenuInv) menu).devolver(); }
        int feitos = 0; for (int i = 0; i < Math.min(64, Math.max(1, q)); i++) { List<ItemStack> dv = new ArrayList<ItemStack>(); if (!criativo() && !r.pagar(inv, dv)) break; for (ItemStack d : dv) dar(d); ItemStack o = r.sai.copy(); dar(o); if (r.extra != null && w.rng.chance(r.chance)) dar(r.extra.copy()); feitos++; if (criativo()) break; }
        if (feitos > 0) { w.som(menu.estacao.equals("forja") || menu.estacao.equals("ferreiro") ? Som.BIGORNA : menu.estacao.equals("altar") ? Som.ENCANTAR : Som.CLIQUE, x, y + 1, z, 0.5f, 1.2f); if (r.xp > 0) w.xp(x, y + 0.5, z, Math.max(1, (int) (r.xp * feitos))); } else somSo(Som.ERRO, 0.5f, 1);
    }

    // ------------------------------------------------------------------ regras a cada tick
    @Override public void tick() {
        super.tick(); if (vida <= 0) { tempoMorte++; return; } if (semSaida()) return;
        if (montaria == null) { boolean f = !espectador(); if (f) { double ox = vx, oz = vz; tocarBlocos(); vx = ox; vz = oz; } else naAgua = naLava = false; if (noChao && f) { int Y = Mth.floor(y - 0.2), id = w.id(bx(), Y, bz()); if (id != 0) { double vv = vy; Blocks.ALL[id].pisar(w, bx(), Y, bz(), w.meta(bx(), Y, bz()), this); if (vy != vv) velMudou = true; } } } else if (agachado && !(montaria instanceof com.triolevelup.sementerra.entity.Veiculo)) desmontar();
        if (modo == SOBREVIVENCIA) { tickVida(); fomeTick(); efeitosVestidos(); } else { tickEfeitos(); if (invuln > 0) invuln--; fogo = 0; ar = 300; fome = 20; if (y < -60) ferir(1000, null, "vazio"); }
        if (vida <= 0) return; if (teleChegou != 0 && idade % 4 == 0 && w.carregado(bx(), bz()) && Mth.key(bx(), Mth.floor(y), bz()) != teleChegou) teleChegou = 0; if (recarga < 200) recarga++; if (mana < manaMax && idade % 10 == 0) mana = Math.min(manaMax, mana + 0.25f + manaMax * 0.004f); tickUso(System.nanoTime()); if (noVeu > 0) noVeu--;
        if (cavando && idade % 4 == 0) { Block b = w.bloco(cX, cY, cZ); if (b.ar()) cavando = false; else racha(Mth.clamp((int) ((s.tempo - cIni) * quebraMax(b) * 10), 0, 9)); }
        if (dormindo > 0) { dormindo++; if (sonhando && dormindo > 70) { dormindo = 0; int[] n = s.mundo(6).ger.nascimento(); s.viagens.levar(this, 6, n[0] + 0.5, -1, n[2] + 0.5); } else if (w.dia() && !sonhando && w.trovao < 0.5f) dormindo = 0; }
        if (menu != null) { if (!menu.valido()) fechar(); else try { menu.tick(); } catch (RuntimeException e) { s.erro("tela", e); fechar(); } } if (idade % 40 == eid % 40) lugar(); if (idade % 200 == 0 && !(w.dim.id == 0) && !naAgua) Conquistas.andou(this);
        if (boia != null && (boia.morta || boia.w != w)) boia = null;
    }
    /** Cair de Oníria é acordar. */
    private boolean semSaida() { if (w.dim.id == 6 && y < -12) { msg("Você acordou de sobressalto"); acordar(); return true; } return false; }
    private void fomeTick() {
        if (tem(Fx.FOME)) cansar(0.005f * nivel(Fx.FOME)); if (tem(Fx.SACIEDADE)) comer(1, 1); if (s.dificuldade == 0) { if (idade % 20 == 0) { curar(1); if (fome < 20) fome++; } return; }
        if (exaustao >= 4) { exaustao -= 4; if (sat > 0) sat = Math.max(0, sat - 1); else fome = Math.max(0, fome - 1); }
        tickFome++; if (fome >= 20 && sat > 0 && vida < vidaMax) { if (tickFome >= 12) { tickFome = 0; float q = Math.min(sat, 6); curar(q / 6); cansar(q); } } else if (fome >= 17 && vida < vidaMax) { if (tickFome >= 80) { tickFome = 0; curar(1); cansar(5); } } else if (fome <= 0) { if (tickFome >= 80) { tickFome = 0; if (vida > (s.dificuldade == 1 ? 10 : s.dificuldade == 2 ? 1 : 0)) ferir(1, null, "fome"); } } else tickFome = 0;
    }

    private static String junta(java.util.Collection<String> c) { StringBuilder b = new StringBuilder(); for (String q : c) b.append(q).append(' '); return b.toString(); }
    private static void separa(String t, java.util.Collection<String> c) { for (String q : t.split(" ")) if (!q.isEmpty()) c.add(q); }
    @Override public void salvar(Data d) { super.salvar(d); d.put("dim", w == null ? 0 : w.dim.id).put("cq", quebrou).put("cc", colocou).put("chefes", junta(chefes)).put("espadas", junta(espadas)).put("biomas", junta(biomas)); ArrayList<Data> l = new ArrayList<Data>(voltam.size()); for (ItemStack q : voltam) l.add(q.salvar()); if (cursor != null) l.add(cursor.salvar()); if (menu != null) for (Inv i : menu.soltos()) for (ItemStack q : i.it) if (q != null) l.add(q.salvar()); if (!l.isEmpty()) d.put("soltos", l); }
    @Override public void carregar(Data d) { super.carregar(d); quebrou = d.i("cq"); colocou = d.i("cc"); separa(d.s("chefes"), chefes); separa(d.s("espadas"), espadas); separa(d.s("biomas"), biomas); for (Data x : d.list("soltos")) { ItemStack q = ItemStack.ler(x); if (q != null) voltam.add(q); } if (d.data("cur") != null) { ItemStack q = ItemStack.ler(d.data("cur")); if (q != null) voltam.add(q); } }
    /** O que estava na mão ou na grade quando o jogo foi salvo: volta para a mochila assim que o jogador entra no mundo. */
    private final ArrayList<ItemStack> voltam = new ArrayList<ItemStack>();
    void devolverSoltos() { for (ItemStack q : voltam) dar(q); voltam.clear(); }

    private String ultEst = "";
    /** Avisa o nome da construção em que o jogador entrou. */
    private void lugar() { if (biomas.add(w.bioma(bx(), bz()).key)) { if (biomas.size() >= 10) feito("biomas10"); if (biomas.size() >= 25) feito("biomas25"); } com.triolevelup.sementerra.gen.Estrutura e = ws().ger.est.em(bx(), by(), bz()); String n = e == null ? "" : !e.nome.isEmpty() ? e.nome : e.tipo.nome(); if (n.equals(ultEst)) return; ultEst = n; if (e == null) return; manda(Conn.msg(Msg.EVENTO).vi(0).b(100).i(0).str(n).str(!e.nome.isEmpty() ? e.tipo.nome() : "")); Conquistas.entrou(this, e.tipo.key()); }

    // ------------------------------------------------------------------ dano, morte e volta
    @Override public boolean ferir(float d, Entity autor, String causa) {
        if (modo != SOBREVIVENCIA && !(causa.equals("vazio") && d > 500) || entrou > s.tempo - 60 && !causa.equals("vazio")) return false; /* 3 s de proteção ao entrar e ao renascer */ if (autor instanceof ServerPlayer && autor != this && !s.pvp) return false; if (s.dificuldade == 0 && autor instanceof Mob) return false;
        if (bloqueando && autor != null && usando > 4 && (causa.equals("criatura") || causa.equals("jogador") || causa.equals("flecha") || causa.equals("explosao") || causa.equals("projetil"))) { double dx = autor.x - x, dz = autor.z - z, n = Math.max(0.01, Math.sqrt(dx * dx + dz * dz)); if ((dx * Mth.sin(yaw * Mth.RAD) - dz * Mth.cos(yaw * Mth.RAD)) / n > 0.1) { w.som(Som.ESCUDO, x, y + 1, z, 1, 0.9f + w.rng.nextFloat() * 0.2f); ItemStack e = naMao() != null && naMao().item.escudo ? naMao() : segunda.get(0); if (e != null) desgastar(e, 1 + (int) (d / 3)); if (autor instanceof Living && dist2(autor) < 16) ((Living) autor).empurrar(dx, dz, 0.35f); return false; } }
        boolean ok = super.ferir(d, autor, causa); if (ok) { velMudou = true; dormindo = 0; cansar(0.1f); if (autor instanceof Mob) registrar((Mob) autor); } return ok;
    }
    @Override protected void gastarArmadura(float d, String causa) { if (causa.equals("fome") || causa.equals("afogamento") || causa.equals("magia") || causa.equals("vazio") || causa.equals("definhar")) return; int q = Math.max(1, (int) (d / 4)); for (int i = 0; i < 4; i++) if (armadura[i] != null) desgastar(armadura[i], q); }
    @Override protected void quebrouItem(ItemStack st) { super.quebrouItem(st); w.som(Som.FERRAMENTA_QUEBRA, x, y + 1, z, 0.8f, 1); w.fx(Fxs.ITEM, x, y + 1.2, z, 10, 0.2f, 0.1f, st.item.id); }
    @Override protected float resistEmpurrao() { float k = 0; for (ItemStack q : armadura) if (q != null) k += q.item.tenacidade * 0.02f; return Math.min(0.6f, k); }
    @Override protected void efeitosMudaram() { fxMudou = true; }
    @Override protected void subiuNivel() { if (xpNivel % 5 == 0) somSo(Som.NIVEL, 0.7f, 1); if (xpNivel >= 30) feito("nivel30"); }

    @Override protected void morreu(Entity autor, String causa) {
        for (int k = -2; k < 36; k++) { ItemStack q = k == -2 ? naMao() : k == -1 ? segunda.get(0) : inv.get(k); if (q == null || !q.item.key.equals("totem")) continue; q.n--; if (k == -1) segunda.set(0, q); else inv.set(k < 0 ? mao : k, q); vida = 1; curarEfeitos(); efeito(Fx.REGENERACAO, 900, 1); efeito(Fx.ABSORCAO, 100, 1); efeito(Fx.ANTIFOGO, 800, 0); w.fx(Fxs.FELIZ, x, y + 1, z, 60, 0.6f, 0.3f, 0); w.som(Som.CURA, x, y, z, 1.5f, 0.8f); feito("totem"); return; }
        if (w.dim.id == 6) { msg("Era só um sonho ruim..."); vida = vidaMax; acordar(); return; }
        super.morreu(autor, causa); fechar(); parar(false); if (montaria != null) desmontar(); tempoMorte = 0; String t = nick + " " + fim(autor, causa); s.falar(t);
        if (!s.manterItens && modo == SOBREVIVENCIA) { for (int i = 0; i < 36; i++) { largar(inv.get(i)); inv.it[i] = null; } for (int i = 0; i < 4; i++) { largar(armadura[i]); armadura[i] = null; } largar(segunda.get(0)); segunda.it[0] = null; w.xp(x, y + 0.5, z, Math.min(100, xpNivel * 7)); xpNivel = 0; xp = 0; }
        manda(Conn.msg(Msg.MORTE).str(t).bool(s.hardcore).i(bx()).i(by()).i(bz()));
    }
    private void largar(ItemStack q) { if (q == null) return; com.triolevelup.sementerra.entity.ItemEnt e = new com.triolevelup.sementerra.entity.ItemEnt(q); e.pos(x, y + 0.8, z); float a = w.rng.nextFloat() * Mth.TAU, v = w.rng.nextFloat() * 0.3f; e.vx = Mth.cos(a) * v; e.vy = 0.2; e.vz = Mth.sin(a) * v; e.espera = 20; w.nascer(e); }
    private String fim(Entity a, String c) {
        String q = a == null ? null : a instanceof Player ? a.nome() : a.nome(); if (c.equals("queda")) return "caiu de um lugar muito alto"; if (c.equals("afogamento")) return "esqueceu de respirar"; if (c.equals("lava")) return "tentou nadar na lava"; if (c.equals("fogo")) return "virou churrasco"; if (c.equals("vazio")) return "caiu no vazio"; if (c.equals("fome")) return "morreu de fome"; if (c.equals("sufocar")) return "sufocou dentro de uma parede"; if (c.equals("raio")) return q == null ? "levou um choque daqueles" : "foi eletrocutado por " + q; if (c.equals("gelo")) return "congelou"; if (c.equals("espinho") || c.equals("espinhos")) return "abraçou um cacto"; if (c.equals("explosao")) return q == null || a == this ? "foi pelos ares" : "foi explodido por " + q; if (c.equals("definhar")) return "definhou"; if (c.equals("atropelado")) return q == null || a == this ? "esqueceu de olhar para os dois lados" : "foi atropelado por " + q; if (c.equals("maquina")) return "chegou perto demais da máquina"; if (c.equals("flecha")) return q == null ? "virou peneira" : "foi flechado por " + q; if (c.equals("magia")) return q == null ? "foi vencido por magia" : "foi enfeitiçado por " + q; return q == null ? "morreu" : "foi derrotado por " + q;
    }
    void renascer() {
        vida = vidaMax; fome = 20; sat = 5; exaustao = 0; ar = 300; fogo = 0; tempoMorte = 0; curarEfeitos(); invuln = 0; if (s.hardcore) modo = ESPECTADOR; ir(s.nascimento(this)); novoNoMundoSe();
    }
    private void novoNoMundoSe() { sujarTudo(); entrou = s.tempo; }
    private void ir(int[] n) { s.viagens.levar(this, n[3], n[0] + 0.5, n[1], n[2] + 0.5); }
    void acordar() { queda = 0; ir(s.nascimento(this)); }

    private boolean sonhando;
    @Override public void deitar(int X, int Y, int Z, boolean sonho) {
        if (w.dim.id == 6) { msg("Você fecha os olhos no sonho... e acorda"); acordar(); return; } if (w.dim.id == 1) { w.ar(X, Y, Z); w.explodir(null, X + 0.5, Y + 0.5, Z + 0.5, 5, true); return; }
        leNasceX = X; leNasceY = Y; leNasceZ = Z; leNasceDim = w.dim.id; if (!sonho) { if (w.dia() && w.trovao < 0.5f) { msg("Ponto de renascimento marcado. Só dá para dormir à noite"); return; } for (Entity e : w.perto(X + 0.5, Y, Z + 0.5, 8, this)) if (e instanceof Mob && ((Mob) e).indole == Species.HOSTIL && s.dificuldade > 0) { msg("Há monstros por perto; você não consegue descansar"); return; } }
        if (montaria != null) desmontar(); sonhando = sonho; dormindo = 1; irPara(X + 0.5, Y + 0.57, Z + 0.5); feito("dormiu");
    }
    @Override public void sentar(double X, double Y, double Z) { for (Entity e : w.perto(X, Y, Z, 0.4, this)) if (e instanceof Assento) return; Assento a = new Assento(); a.pos(X, Y, Z); w.nascer(a); montar(a); }

    // ------------------------------------------------------------------ telas
    @Override public void abrir(Menu m) {
        if (menu != null) fechar(); menu = m; m.id = ++idMenu; m.tick(); Buf b = Conn.msg(Msg.MENU).vi(m.id); if (m.rede == null && m.be != null) { b.b(0).i(m.be.x).b(m.be.y).i(m.be.z); } else { b.b(1); (m.rede == null ? new Data() : m.rede).write(b); }
        manda(b); vistaMenu = new ItemStack[m.slots.size()]; vistaVal = new int[0]; tudoMenu = true; Conquistas.abriu(this, m);
    }
    @Override public void fechar() { if (menu == null) return; Menu m = menu; menu = null; try { m.fechou(); } catch (RuntimeException e) { s.erro("fechar tela", e); } if (cursor != null) { ItemStack q = cursor; cursor = null; dar(q); } manda(Conn.msg(Msg.FECHOU).vi(m.id)); }
    @Override public void msg(String t) { manda(Conn.msg(Msg.AVISO).str(t)); }
    void diz(String t) { manda(Conn.msg(Msg.FALA).str(t)); }
    void somSo(int n, float vol, float tom) { manda(Conn.msg(Msg.SOM).s(n).f((float) x).f((float) (y + 1)).f((float) z).f(vol).f(tom)); }

    private ItemStack[] vistaMenu; private int[] vistaVal = {}; private boolean tudoMenu;
    private final ItemStack[] vistaInv = new ItemStack[42]; private boolean tudoInv = true;
    private ItemStack meu(int i) { return i < 36 ? inv.get(i) : i < 40 ? armadura[i - 36] : i == 40 ? segunda.get(0) : cursor; }
    void sujarTudo() { tudoInv = true; }
    private void marcaInv(int i, ItemStack q) { if (i >= 0 && i < 41) vistaInv[i] = q == null ? null : q.copy(); else if (i == -1) vistaInv[41] = q == null ? null : q.copy(); }
    static boolean mesma(ItemStack a, ItemStack b) { return a == b || a != null && b != null && a.item == b.item && a.n == b.n && a.gasto == b.gasto && (a.tag == null || a.tag.m.isEmpty() ? b.tag == null || b.tag.m.isEmpty() : b.tag != null && a.tag.equals(b.tag)); }

    /** Manda o que mudou no inventário, na tela aberta e nos medidores. */
    void sincronizar() {
        for (int i = 0; i < 42; i++) { ItemStack q = meu(i); if (q != null && q.n <= 0) { q = null; if (i < 36) inv.it[i] = null; } if (!tudoInv && mesma(q, vistaInv[i])) continue; if (q != null && (vistaInv[i] == null || vistaInv[i].item != q.item)) Conquistas.obteve(this, q); vistaInv[i] = q == null ? null : q.copy(); Buf b = Conn.msg(Msg.INV).b(i); ItemStack.write(b, q); manda(b); } tudoInv = false;
        if (menu != null) {
            for (int i = 0; i < menu.slots.size() && i < vistaMenu.length; i++) { Slot l = menu.slots.get(i); if (l.inv == inv || l.inv == vestes || l.inv == segunda) continue; ItemStack q = l.get(); if (!tudoMenu && mesma(q, vistaMenu[i])) continue; vistaMenu[i] = q == null ? null : q.copy(); Buf b = Conn.msg(Msg.SLOT).vi(menu.id).s(i); ItemStack.write(b, q); manda(b); }
            int[] v = menu.val; if (vistaVal.length != v.length || !java.util.Arrays.equals(v, vistaVal)) { Buf b = Conn.msg(Msg.VALOR).vi(menu.id).vi(v.length); for (int q : v) b.i(q); manda(b); vistaVal = v.clone(); } tudoMenu = false;
        }
        Buf b = Conn.msg(Msg.STATUS).f(vida).f(vidaMax).f(absorcao).b(fome).f(sat).s(ar).vi(xpNivel).f(xp).f((int) (mana * 4) / 4f).f(manaMax).b(modo).b((dormindo > 0 ? 1 : 0) | (noVeu > 0 ? 2 : 0) | (fogo > 0 ? 4 : 0) | (sonhando ? 16 : 0)).b(mao); byte[] a = b.array(); if (!java.util.Arrays.equals(a, ultStatus)) { ultStatus = a; manda(b); }
        if (fxMudou) { fxMudou = false; int n = 0; for (int f = 0; f < Fx.N; f++) if (efT[f] > 0) n++; b = Conn.msg(Msg.EFEITOS).b(n); for (int f = 0; f < Fx.N; f++) if (efT[f] > 0) b.b(f).vi(efT[f]).b(efN[f]); manda(b); }
        if (velMudou) { velMudou = false; if (montaria == null) manda(Conn.msg(Msg.VELOCIDADE).f((float) vx).f((float) vy).f((float) vz)); }
    }
    private byte[] ultStatus = {};

    // ------------------------------------------------------------------ registros
    /** Anota a criatura no bestiário. */
    void registrar(Mob m) { String k = m.dna != 0 ? "dna:" + Long.toHexString(m.dna) : m.esp.key; if (m.dna != 0 && bestiario.size() > 600) return; if (bestiario.add(k)) { manda(Conn.msg(Msg.BICHO).str(k)); if (bestiario.size() >= 25) feito("bestiario25"); if (bestiario.size() >= 100) feito("bestiario100"); } }
    void matou(Mob m) { registrar(m); s.mortes++; Conquistas.matou(this, m); }
    @Override public void feito(String k) { Conquistas.C q = Conquistas.get(k); if (q == null || !feitos.add(k)) return; manda(Conn.msg(Msg.CONQUISTA).str(k)); s.falar(nick + " conquistou: " + q.nome); }
    private void feitoDim(int d) { if (d != 0) feito(d >= 100 ? "semente" : "dim" + d); }
}
