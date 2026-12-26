package com.triolevelup.sementerra.server;

import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.LongArray;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.BlocoCaindo;
import com.triolevelup.sementerra.entity.Entidades;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.RaioEnt;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.entity.XpEnt;
import com.triolevelup.sementerra.gen.Gerador;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.net.CodChunk;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.Msg;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Dimension;
import com.triolevelup.sementerra.world.Light;
import com.triolevelup.sementerra.world.Section;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Uma dimensão viva no servidor: carrega e salva colunas, roda os ticks e conta aos jogadores o que mudou. */
public final class WorldS extends World {
    public final GameServer s; public final Gerador ger;
    public final ArrayList<ServerPlayer> jogs = new ArrayList<ServerPlayer>();
    private final Spawner spawner = new Spawner(this);
    /** Blocos que criam entidade de bloco. */
    private static boolean[] comBE;

    public WorldS(GameServer s, Dimension d) {
        super(d, s.seed, false); this.s = s; ger = new Gerador(d, s.seed);
        if (comBE == null) { boolean[] c = new boolean[Blocks.MAX]; for (int i = 1; i < Blocks.total; i++) c[i] = Blocks.ALL[i].novaEntidade() != null; comBE = c; }
    }
    @Override public List<ServerPlayer> jogadores() { return jogs; }

    // ------------------------------------------------------------------ carregar e descarregar colunas
    private final HashSet<Long> pedidos = new HashSet<Long>();
    private final ConcurrentLinkedQueue<Object> prontos = new ConcurrentLinkedQueue<Object>();
    public int naFila() { return pedidos.size(); }

    /** Pede uma coluna às threads de geração (nada acontece se já existe ou já foi pedida). */
    public void pedir(final int cx, final int cz) {
        final long k = Mth.chunkKey(cx, cz); if (chunks.containsKey(k) || !pedidos.add(k)) return;
        s.fabrica.execute(new Runnable() { @Override public void run() { try { prontos.add(montar(cx, cz)); } catch (Throwable e) { s.erro("gerar coluna " + cx + "," + cz, e); prontos.add(k); } s.acordar(); } });
    }
    private Chunk montar(int cx, int cz) {
        Chunk c = s.save.lerChunk(dim.id, cx, cz, dim.temCeu); boolean novo = c == null; if (novo) { c = ger.gerar(cx, cz); if (!c.nascer.isEmpty()) c.modificado = true; } Light.inicial(c, dim.temCeu); c.recalcTopos(); return c;
    }
    /** Carrega na hora, sem esperar as threads (usado só em emergências). */
    public Chunk agora(int cx, int cz) { Chunk c = chunk(cx, cz); if (c == null) { c = montar(cx, cz); instalar(c); } return c; }

    void receberProntos() { Object o; int n = 0; while (n++ < 24 && (o = prontos.poll()) != null) { if (o instanceof Long) { pedidos.remove(o); continue; } instalar((Chunk) o); } }

    private boolean carregando;
    private void instalar(Chunk c) {
        long k = Mth.chunkKey(c.cx, c.cz); pedidos.remove(k); if (chunks.containsKey(k)) return; chunks.put(k, c); c.visto = tempo; esquecerCache(); carregando = true; int bx = c.cx << 4, bz = c.cz << 4;
        IntMap<Data> dados = new IntMap<Data>(); for (Data d : c.beDados) dados.put(Chunk.beKey(d.i("x"), d.i("y"), d.i("z")), d);
        boolean tubos = false; for (int q = 0; q < 16; q++) { Section t = c.sec[q]; if (t == null || t.cheios == 0) continue; for (int i = 0; i < 4096; i++) { int id = t.id[i]; if (id == 0 || !comBE[id]) { if (id != 0 && !tubos && com.triolevelup.sementerra.auto.Maq.tubo(id)) tubos = true; continue; } int x = bx + (i & 15), y = (q << 4) + (i >> 8), z = bz + (i >> 4 & 15); BlockEntity e = Blocks.ALL[id].novaEntidade(); porBE(e, x, y, z, Blocks.ALL[id]); Data d = dados.get(Chunk.beKey(x, y, z)); if (d != null) try { e.carregar(d); } catch (RuntimeException f) { s.erro("carregar " + e.bloco.key, f); } } }
        carregando = false; if (tubos || c.bes.size > 0) com.triolevelup.sementerra.auto.Maq.carregou(this); for (BlockEntity e : c.bes.values()) try { e.iniciar(); } catch (RuntimeException f) { s.erro("iniciar " + e.bloco.key, f); }
        c.beDados.clear(); luz.costurar(c);
        for (Data d : c.nascer) { Entity e = null; try { e = Entidades.deDados(d); } catch (RuntimeException f) { s.erro("criatura salva", f); } if (e != null) nascer(e); } c.nascer.clear();
        for (Data d : c.agenda) agendar(d.i("x"), d.i("y"), d.i("z"), Math.max(1, d.i("t"))); c.agenda.clear();
        if (!c.povoado) { c.povoado = true; spawner.povoar(c); }
    }

    /** Tem os oito vizinhos? (a luz dela já não muda mais por causa deles) */
    public boolean completa(int cx, int cz) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (chunk(cx + a, cz + b) == null) return false; return true; }

    private void descarregarLonge() {
        ArrayList<Chunk> fora = null;
        for (Chunk c : chunks.values()) {
            boolean usa = false; for (ServerPlayer p : jogs) if (Math.max(Math.abs((p.bx() >> 4) - c.cx), Math.abs((p.bz() >> 4) - c.cz)) <= p.dist + 2) { usa = true; break; } if (!usa) usa = s.viagens.usa(this, c.cx, c.cz);
            if (usa) c.visto = tempo; else if (tempo - c.visto > 200) { if (fora == null) fora = new ArrayList<Chunk>(); fora.add(c); }
        }
        if (fora != null) for (int i = 0; i < fora.size() && i < 40; i++) descarregar(fora.get(i));
    }
    private void descarregar(Chunk c) {
        guardar(c, true); for (BlockEntity b : c.bes.values()) { b.sair(false); b.removida = true; saiuBE(b); } chunks.remove(Mth.chunkKey(c.cx, c.cz)); esquecerCache();
        for (int i = 0; i < entidades.size(); i++) { Entity e = entidades.get(i); if (!(e instanceof Player) && e.bx() >> 4 == c.cx && e.bz() >> 4 == c.cz) { e.morta = true; somem.add(e.eid); entidades.remove(i--); rastros.remove(e.eid); } }
        for (Iterator<Ag> it = agenda.iterator(); it.hasNext(); ) { Ag a = it.next(); if (a.x >> 4 == c.cx && a.z >> 4 == c.cz) { it.remove(); naAgenda.remove(a); } }
    }

    /** Grava a coluna se ela difere do que o gerador faria. */
    void guardar(Chunk c, boolean saindo) { if (s.descartavel) return;
        List<Data> ents = new ArrayList<Data>(); for (Entity e : entidades) if (!(e instanceof Player) && !e.morta && e.persiste() && e.bx() >> 4 == c.cx && e.bz() >> 4 == c.cz && !(e.montaria instanceof Player)) try { ents.add(Entidades.paraDados(e)); } catch (RuntimeException f) { s.erro("salvar criatura", f); }
        if (!c.modificado && ents.isEmpty()) return;
        List<Data> bes = new ArrayList<Data>(); for (BlockEntity b : c.bes.values()) { Data d = new Data(); try { b.salvar(d); } catch (RuntimeException f) { s.erro("salvar " + b.bloco.key, f); } if (!d.m.isEmpty()) bes.add(d.put("x", b.x).put("y", b.y).put("z", b.z)); }
        List<Data> ag = new ArrayList<Data>(); for (Ag a : agenda) if (a.x >> 4 == c.cx && a.z >> 4 == c.cz) ag.add(new Data().put("x", a.x).put("y", a.y).put("z", a.z).put("t", (int) Math.max(1, a.quando - tempo)));
        s.save.gravarChunk(dim.id, c, bes, ents, ag); c.modificado = false; c.salvoCom = ents.size();
    }
    /** Salva até n colunas alteradas; devolve quantas ainda faltam. */
    int salvarAlguns(int n) { int f = 0; for (Chunk c : chunks.values()) if (c.modificado) { if (n-- > 0) guardar(c, false); else f++; } return f; }
    void salvarTudo() { HashSet<Long> com = new HashSet<Long>(); for (Entity e : entidades) if (!(e instanceof Player) && e.persiste()) com.add(Mth.chunkKey(e.bx() >> 4, e.bz() >> 4)); for (Chunk c : chunks.values()) if (c.modificado || com.contains(Mth.chunkKey(c.cx, c.cz)) || c.salvoCom > 0) { c.modificado = true; guardar(c, false); } }

    // ------------------------------------------------------------------ agenda de ticks
    private static final class Ag implements Comparable<Ag> {
        final int x, y, z, id; long quando, ordem; Ag(int x, int y, int z, int id) { this.x = x; this.y = y; this.z = z; this.id = id; }
        @Override public int compareTo(Ag o) { return quando != o.quando ? quando < o.quando ? -1 : 1 : ordem < o.ordem ? -1 : ordem > o.ordem ? 1 : 0; }
        @Override public int hashCode() { return (x * 31 + z) * 31 + y * 7 + id * 131; }
        @Override public boolean equals(Object o) { Ag a = (Ag) o; return a.x == x && a.y == y && a.z == z && a.id == id; }
    }
    private final PriorityQueue<Ag> agenda = new PriorityQueue<Ag>(); private final HashSet<Ag> naAgenda = new HashSet<Ag>(); private long ordem;
    @Override public void agendar(int x, int y, int z, int t) { int id = id(x, y, z); if (id == 0) return; Ag a = new Ag(x, y, z, id); if (!naAgenda.add(a)) return; a.quando = tempo + Math.max(1, t); a.ordem = ordem++; agenda.add(a); }

    private void tickAgenda() {
        int n = 0; while (n++ < 6000 && !agenda.isEmpty() && agenda.peek().quando <= tempo) { Ag a = agenda.poll(); naAgenda.remove(a); if (id(a.x, a.y, a.z) == a.id) try { Blocks.ALL[a.id].tick(this, a.x, a.y, a.z, meta(a.x, a.y, a.z), rng); } catch (RuntimeException e) { s.erro("tick de " + Blocks.ALL[a.id].key, e); } }
    }

    // ------------------------------------------------------------------ o tick
    private final ArrayList<BlockEntity> ativos = new ArrayList<BlockEntity>(); private int rotas;
    @Override public boolean orcamentoRota() { return rotas-- > 0; }

    public void tick() {
        rotas = 14; listarVeiculos(); receberProntos(); tickAgenda(); sorteios();
        for (int i = 0; i < ativos.size(); i++) { BlockEntity b = ativos.get(i); if (b.removida) { int u = ativos.size() - 1; ativos.set(i--, ativos.get(u)); ativos.remove(u); continue; } try { b.tick(); } catch (RuntimeException e) { s.erro("máquina " + b.bloco.key, e); } }
        for (Object o : new ArrayList<Object>(sistemas.values())) if (o instanceof Sistema) try { ((Sistema) o).tick(this); } catch (RuntimeException e) { s.erro("sistema", e); }
        explosoes(); entidades(); spawner.tick(); if (tempo % 20 == 0) descarregarLonge();
    }
    /** Rede de automação que precisa de um passo por tick (guardada em World.sistemas). */
    public interface Sistema { void tick(World w); }

    private void entidades() {
        for (int i = 0; i < entidades.size(); i++) {
            Entity e = entidades.get(i); if (e.morta) continue; if (!(e instanceof Player) && !carregado(e.bx(), e.bz())) continue;
            try { e.tick(); } catch (RuntimeException f) { s.erro("criatura " + e.nome(), f); if (!(e instanceof Player)) e.morta = true; }
            if (e.y < -70 && !(e instanceof Player)) e.morta = true;
        }
        empurrarJuntos();
        for (int i = 0; i < entidades.size(); i++) { Entity e = entidades.get(i); if (e.morta && !(e instanceof Player)) { for (Entity q : new ArrayList<Entity>(e.passageiros)) q.desmontar(); if (e.montaria != null) e.desmontar(); entidades.remove(i--); rastros.remove(e.eid); somem.add(e.eid); if (e.persiste()) marcar(e.bx(), e.bz()); } }
    }
    /** Criaturas não ocupam o mesmo lugar. */
    private void empurrarJuntos() {
        int n = entidades.size(); for (int i = 0; i < n; i++) { Entity a = entidades.get(i); if ((a.eid + tempo & 1) != 0 || !(a instanceof Mob) || a.montaria != null || a.semColisao) continue; for (int j = 0; j < n; j++) { Entity b = entidades.get(j); if (a == b || !(b instanceof Living) || b.montaria != null || b instanceof Player && ((Player) b).espectador()) continue; double dx = b.x - a.x, dz = b.z - a.z, r = (a.larg + b.larg) * 0.5; if (Math.abs(dx) >= r || Math.abs(dz) >= r || b.y >= a.y + a.alt || a.y >= b.y + b.alt) continue; double d = Math.max(0.05, Math.sqrt(dx * dx + dz * dz)); double f = 0.05 * Math.min(1, (r - d) / r + 0.3); if (!(b instanceof Mob) || !((Mob) a).ehChefe()) { a.vx -= dx / d * f; a.vz -= dz / d * f; } if (b instanceof Mob && !((Mob) b).ehChefe()) { b.vx += dx / d * f; b.vz += dz / d * f; } } }
    }

    private void sorteios() {
        if (jogs.isEmpty()) return; boolean neva = chuva > 0.2f;
        for (Chunk c : chunks.values()) {
            boolean perto = false; for (ServerPlayer p : jogs) if (Math.max(Math.abs((p.bx() >> 4) - c.cx), Math.abs((p.bz() >> 4) - c.cz)) <= 8) { perto = true; break; } if (!perto) continue; int bx = c.cx << 4, bz = c.cz << 4;
            for (int q = 0; q < 16; q++) { Section t = c.sec[q]; if (t == null || t.sorteados == 0) continue; for (int k = 0; k < 3; k++) { int i = rng.nextInt(4096), id = t.id[i]; if (id != 0 && Blocks.ALL[id].sorteado) try { Blocks.ALL[id].sorteio(this, bx + (i & 15), (q << 4) + (i >> 8), bz + (i >> 4 & 15), t.meta[i] & 255, rng); } catch (RuntimeException e) { s.erro("sorteio de " + Blocks.ALL[id].key, e); } } }
            if (dim.id == 0 && rng.nextInt(24) == 0) clima(c, bx + rng.nextInt(16), bz + rng.nextInt(16), neva);
            if (trovao > 0.6f && rng.nextInt(60000) == 0) { int x = bx + rng.nextInt(16), z = bz + rng.nextInt(16); if (bioma(x, z).chuva == Biome.CHUVA) relampago(x + 0.5, topo(x, z), z + 0.5, false); }
        }
    }
    private void clima(Chunk c, int x, int z, boolean neva) {
        if (bioma(x, z).chuva != Biome.NEVE) return; int y = topo(x, z); if (y <= 1 || y > 254) return; Block b = bloco(x, y - 1, z);
        if (b == Blocks.AGUA && meta(x, y - 1, z) == 0 && luzBloco(x, y, z) < 10) { for (int d = 2; d < 6; d++) if (bloco(x + com.triolevelup.sementerra.util.Dir.X[d], y - 1, z + com.triolevelup.sementerra.util.Dir.Z[d]) != Blocks.AGUA) { por(x, y - 1, z, Blocks.GELO, 0); break; } }
        else if (neva && id(x, y, z) == 0 && luzBloco(x, y, z) < 10 && Blocks.NEVE_CAMADA.podeFicar(this, x, y, z, 0)) por(x, y, z, Blocks.NEVE_CAMADA, 0);
    }

    // ------------------------------------------------------------------ ganchos do mundo
    private final LongArray mudou = new LongArray(); private final HashSet<Long> mudouJa = new HashSet<Long>(); private final LinkedHashSet<BlockEntity> beMudou = new LinkedHashSet<BlockEntity>(); private final ArrayList<Integer> somem = new ArrayList<Integer>();
    static long pk(int x, int y, int z) { return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | y & 255; }
    @Override protected void mudouBloco(int x, int y, int z, int id, int meta) { long k = pk(x, y, z); if (mudouJa.add(k)) mudou.add(k); }
    @Override protected void entrouBE(BlockEntity b) { if (b.ativa()) ativos.add(b); if (!carregando) { b.iniciar(); beMudou.add(b); } }
    @Override protected void saiuBE(BlockEntity b) { beMudou.remove(b); }
    @Override public void syncBE(BlockEntity b) { if (!b.removida) beMudou.add(b); }

    @Override public void quebrar(int x, int y, int z, boolean solta) {
        Block b = bloco(x, y, z); if (b.ar()) return; int m = meta(x, y, z); BlockEntity e = be(x, y, z); List<ItemStack> l = new ArrayList<ItemStack>(); if (solta) b.drops(this, x, y, z, m, null, rng, l); if (e != null) e.derramar();
        fx(Fxs.BLOCO, x + 0.5, y + 0.5, z + 0.5, 20, 0.5f, 0.08f, b.id | m << 16); som(Som.QUEBRA + b.som, x + 0.5, y + 0.5, z + 0.5, 0.9f, 0.8f + rng.nextFloat() * 0.2f); por(x, y, z, 0, 0, true); for (ItemStack q : l) soltar(q, x + 0.5, y + 0.35, z + 0.5);
    }
    @Override public void cair(int x, int y, int z) {
        Block a = bloco(x, y - 1, z); if (y <= 0 || !(a.ar() || a.substituivel || a.liquido || a == Blocks.FOGO)) return; int id = id(x, y, z), m = meta(x, y, z); if (id == 0) return; por(x, y, z, 0, 0, true); BlocoCaindo e = new BlocoCaindo(id, m); e.pos(x + 0.5, y, z + 0.5); nascer(e);
    }
    @Override public void soltar(ItemStack q, double x, double y, double z) { if (q == null || q.n <= 0) return; ItemEnt e = new ItemEnt(q.copy()); e.pos(x, y, z); e.vx = rng.gauss() * 0.05; e.vy = 0.18; e.vz = rng.gauss() * 0.05; nascer(e); }
    @Override public void nascer(Entity e) { e.w = this; e.morta = false; if (e instanceof com.triolevelup.sementerra.entity.Mob && !e.semColisao && carregado(e.bx(), e.bz())) assentar(e, 5); if (e.eid == 0) e.eid = s.novoEid(); entidades.add(e); }
    @Override public void xp(double x, double y, double z, int q) { while (q > 0) { int n = q > 40 ? 20 + rng.nextInt(20) : q > 8 ? 3 + rng.nextInt(5) : Math.min(q, 1 + rng.nextInt(3)); q -= n; XpEnt e = new XpEnt(n); e.pos(x, y, z); e.vx = rng.gauss() * 0.08; e.vy = 0.2; e.vz = rng.gauss() * 0.08; nascer(e); } }
    @Override public void teleportar(Entity e, double x, double y, double z) { fx(Fxs.PORTAL, e.x, e.y + e.alt / 2, e.z, 16, 0.5f, 0.1f, 0); if (e instanceof ServerPlayer) ((ServerPlayer) e).irPara(x, y, z); else { e.pos(x, y, z); e.vx = e.vy = e.vz = 0; e.queda = 0; } som(Som.TELEPORTE, x, y + 1, z, 0.8f, 1); }
    @Override public void velocidadeMudou(Entity e) { if (e instanceof ServerPlayer) ((ServerPlayer) e).velMudou = true; }
    @Override public float dificuldade() { return new float[]{0.5f, 0.65f, 1f, 1.5f}[s.dificuldade]; }
    @Override public void atravessar(Entity e, int d, int x, int y, int z) { s.viagens.tocou(this, e, d, x, y, z); }
    @Override public void criaturaMorreu(Mob m, Player p) { if (p instanceof ServerPlayer) ((ServerPlayer) p).matou(m); if (m.ehChefe()) s.chefeCaiu(this, m, p); }
    @Override public void montou(Player p) { if (p instanceof ServerPlayer) ((ServerPlayer) p).avisarMontaria(); }
    @Override public int[] localizar(String e, int x, int z) { return ger.est.localizar(e, x, z); }

    @Override public void pacote(ItemStack q, int[] v) { Buf b = null; for (ServerPlayer p : jogs) { if (p.dist2(v[0], v[1], v[2]) > 2300 && p.dist2(v[v.length - 3], v[v.length - 2], v[v.length - 1]) > 2300) continue; if (b == null) { b = Conn.msg(Msg.PACOTE); ItemStack.write(b, q); b.vi(v.length / 3); for (int i = 0; i < v.length; i += 3) b.i(v[i]).b(v[i + 1]).i(v[i + 2]); } p.c.manda(b); } }
    @Override public void clima(int c) { s.clima(c); }
    @Override public void teleportador(BlockEntity b, String canal) { Data v = null; for (Data d : s.teles) if (d.i("d") == dim.id && d.i("x") == b.x && d.i("y") == b.y && d.i("z") == b.z) v = d; if (canal == null) { if (v != null) s.teles.remove(v); return; } if (v == null) s.teles.add(v = new Data().put("d", dim.id).put("x", b.x).put("y", b.y).put("z", b.z)); v.put("c", canal); }
    @Override public boolean viajarTele(Player p, BlockEntity de, String canal) {
        int n = s.teles.size(), ini = -1; for (int i = 0; i < n; i++) { Data d = s.teles.get(i); if (d.i("d") == dim.id && d.i("x") == de.x && d.i("y") == de.y && d.i("z") == de.z) ini = i; } for (int k = 1; k <= n; k++) { Data d = s.teles.get((ini + k) % n); if ((ini + k) % n == ini || !d.s("c").equals(canal)) continue; int X = d.i("x"), Y = d.i("y"), Z = d.i("z"); fx(Fxs.PORTAL, p.x, p.y + 1, p.z, 40, 0.5f, 0.3f, 0); som(Som.TELEPORTE, p.x, p.y, p.z, 1, 1); p.teleChegou = Mth.key(X, Y, Z); ServerPlayer q = (ServerPlayer) p; WorldS m = s.mundo(d.i("d")); q.entrarEm(m, X + 0.5, Y + 0.3, Z + 0.5); m.som(Som.TELEPORTE, X + 0.5, Y + 0.5, Z + 0.5, 1, 1.2f); m.fx(Fxs.PORTAL, X + 0.5, Y + 1, Z + 0.5, 40, 0.5f, 0.3f, 0); return true; } return false;
    }

    @Override public void relampago(double x, double y, double z, boolean soVisual) {
        RaioEnt r = new RaioEnt(); r.pos(x, y, z); nascer(r); som(Som.TROVAO, x, y, z, 6, 0.8f + rng.nextFloat() * 0.3f); if (soVisual) return; int X = Mth.floor(x), Y = Mth.floor(y), Z = Mth.floor(z);
        if (s.fogoEspalha && id(X, Y, Z) == 0 && bloco(X, Y - 1, Z).solido) { por(X, Y, Z, Blocks.FOGO, 0); Blocks.FOGO.colocado(this, X, Y, Z, 0, null, null); }
        for (Entity e : perto(x, y + 1, z, 4, r)) { e.fogo = Math.max(e.fogo, 100); if (e instanceof Mob && ((Mob) e).esp.key.equals("pavio")) ((Mob) e).variante = 1; if (e instanceof Mob && ((Mob) e).esp.key.equals("porco") && ((Mob) e).apelido.isEmpty()) { Mob m = Species.criar("javardo"); m.pos(e.x, e.y, e.z); e.morta = true; nascer(m); } else e.ferir(5, null, "raio"); }
    }

    // ------------------------------------------------------------------ explosões
    private final ArrayList<Explosao> grandes = new ArrayList<Explosao>();
    @Override public void explodir(Entity autor, double x, double y, double z, float forca, boolean fogo) { Explosao e = new Explosao(this, autor, x, y, z, forca, fogo); if (!e.comecar()) grandes.add(e); }
    private void explosoes() { for (int i = 0; i < grandes.size(); i++) if (grandes.get(i).passo()) grandes.remove(i--); }

    // ------------------------------------------------------------------ recados aos jogadores
    /** Quem não precisa ouvir (já ouviu na hora, por previsão). */
    ServerPlayer semSom;
    @Override public void som(int n, double x, double y, double z, float vol, float tom) { double r = 20 * Math.max(1, vol) + 12; Buf b = null; for (ServerPlayer p : jogs) { if (p == semSom || p.dist2(x, y, z) > r * r) continue; if (b == null) b = Conn.msg(Msg.SOM).s(n).f((float) x).f((float) y).f((float) z).f(vol).f(tom); p.c.manda(b); } }
    @Override public void fx(int t, double x, double y, double z, int n, float esp, float vel, int dado) { Buf b = null; for (ServerPlayer p : jogs) { if (p == semSom && t == Fxs.BLOCO || p.dist2(x, y, z) > (t == Fxs.EXPLOSAO ? 26000 : t == Fxs.FOGOS ? 60000 : 5200)) continue; if (b == null) b = Conn.msg(Msg.FX).b(t).f((float) x).f((float) y).f((float) z).s(n).f(esp).f(vel).i(dado); p.c.manda(b); } }
    @Override public void aviso(Player p, String t) { Buf b = Conn.msg(Msg.AVISO).str(t); if (p == null) { for (ServerPlayer q : jogs) q.c.manda(b); } else if (p instanceof ServerPlayer) ((ServerPlayer) p).c.manda(b); }
    @Override public void evento(Entity e, int cod, int dado) { Buf b = Conn.msg(Msg.EVENTO).vi(e.eid).b(cod).i(dado); for (ServerPlayer p : jogs) if (p == e || p.segue.containsKey(e.eid)) p.c.manda(b); }

    /** Último retrato de cada entidade enviado à rede. */
    static final class Rastro { byte[] est = {}; int verE, verP = 1; double x = 1e9, y, z; float yaw, pitch; }
    final IntMap<Rastro> rastros = new IntMap<Rastro>();

    static double alcance(Entity e) { switch (e.tipo()) { case Entity.ITEM: return 48; case Entity.XP: return 32; case Entity.JOGADOR: return 260; case Entity.RAIO: return 300; case Entity.MOB: return ((Mob) e).ehChefe() ? 140 : 76; case Entity.PROJETIL: return 90; default: return 110; } }

    /** Envia tudo o que mudou neste tick. */
    void contar() {
        if (jogs.isEmpty()) { mudou.clear(); mudouJa.clear(); beMudou.clear(); somem.clear(); return; }
        if (mudou.size > 0) {
            for (ServerPlayer p : jogs) { Buf b = null; int n = 0; for (int i = 0; i < mudou.size; i++) { long k = mudou.get(i); int x = (int) (k >> 38), z = (int) (k << 26 >> 38), y = (int) (k & 255); if (!p.enviados.containsKey(Mth.chunkKey(x >> 4, z >> 4))) continue; if (b == null) b = new Buf(mudou.size * 12 + 16).b(Msg.BLOCO).s(0); b.i(x).b(y).i(z).s(id(x, y, z)).b(meta(x, y, z)); if (++n == 60000) break; } if (b != null) { b.a[1] = (byte) (n >> 8); b.a[2] = (byte) n; p.c.manda(b); } }
            mudou.clear(); mudouJa.clear();
        }
        if (!beMudou.isEmpty()) { for (BlockEntity e : beMudou) { if (e.removida) continue; Data d = e.sync(); if (d == null) continue; Buf b = Conn.msg(Msg.BE).i(e.x).b(e.y).i(e.z); d.write(b); long k = Mth.chunkKey(e.x >> 4, e.z >> 4); for (ServerPlayer p : jogs) if (p.enviados.containsKey(k)) p.c.manda(b); } beMudou.clear(); }
        for (int i = 0; i < entidades.size(); i++) { Entity e = entidades.get(i); Rastro r = rastros.get(e.eid); boolean lento = e instanceof Mob && (tempo + e.eid & 1) != 0; if (r == null) rastros.put(e.eid, r = new Rastro()); else if (lento) continue; retratar(e, r); }
        for (ServerPlayer p : jogs) p.verEntidades(this, somem); somem.clear();
    }
    private void retratar(Entity e, Rastro r) {
        if (Math.abs(e.x - r.x) + Math.abs(e.y - r.y) + Math.abs(e.z - r.z) > 0.002 || Math.abs(e.yaw - r.yaw) > 0.7f || Math.abs(e.pitch - r.pitch) > 0.7f) { r.x = e.x; r.y = e.y; r.z = e.z; r.yaw = e.yaw; r.pitch = e.pitch; r.verP++; }
        Buf b = new Buf(48); b.vi(e.montaria == null ? 0 : e.montaria.eid); e.escreverEstado(b); if (!igual(b, r.est)) { r.est = b.array(); r.verE++; }
    }
    private static boolean igual(Buf b, byte[] v) { if (b.len != v.length) return false; for (int i = 0; i < v.length; i++) if (b.a[i] != v[i]) return false; return true; }

    /** Cópia de uma coluna para mandar a um jogador. */
    Chunk paraEnvio(Chunk c) { Chunk n = CodChunk.copia(c); for (BlockEntity e : c.bes.values()) { Data d = e.sync(), q = new Data().put("x", e.x).put("y", e.y).put("z", e.z); if (d != null) q.put("s", d); n.beDados.add(q); } return n; }
}
