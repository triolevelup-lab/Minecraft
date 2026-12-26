package com.triolevelup.sementerra.world;

import com.badlogic.gdx.utils.LongMap;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/** Base comum aos mundos do servidor e do cliente: blocos, luz, colisão e consultas. */
public abstract class World implements BlockView {
    public final Dimension dim;
    public final long seed;
    public final boolean cliente;
    /** Ticks desde a criação e hora do dia (0..24000; 6000 = meio-dia). */
    public long tempo, hora = 1000;
    /** 0..1 intensidade de chuva e tempestade. */
    public float chuva, trovao;
    public final Rng rng = new Rng(System.nanoTime());
    public final LongMap<Chunk> chunks = new LongMap<Chunk>();
    public final ArrayList<Entity> entidades = new ArrayList<Entity>();
    public final Light luz = new Light(this);
    /** Dados dos sistemas de automação (redes, canais), por nome. */
    public final java.util.HashMap<String, Object> sistemas = new java.util.HashMap<String, Object>();

    protected World(Dimension dim, long seed, boolean cliente) { this.dim = dim; this.seed = seed; this.cliente = cliente; }

    // ------------------------------------------------------------------ blocos
    private Chunk ultimo;

    public Chunk chunk(int cx, int cz) {
        Chunk u = ultimo;
        if (u != null && u.cx == cx && u.cz == cz) return u;
        u = chunks.get(Mth.chunkKey(cx, cz));
        if (u != null) ultimo = u;
        return u;
    }
    protected void esquecerCache() { ultimo = null; }
    public Chunk chunkEm(int x, int z) { return chunk(x >> 4, z >> 4); }
    public boolean carregado(int x, int z) { return chunk(x >> 4, z >> 4) != null; }

    @Override public int id(int x, int y, int z) { Chunk c = chunk(x >> 4, z >> 4); return c == null ? 0 : c.id(x, y, z); }
    @Override public int meta(int x, int y, int z) { Chunk c = chunk(x >> 4, z >> 4); return c == null ? 0 : c.meta(x, y, z); }
    public Block bloco(int x, int y, int z) { return Blocks.ALL[id(x, y, z)]; }
    public BlockEntity be(int x, int y, int z) { Chunk c = chunk(x >> 4, z >> 4); return c == null || y < 0 || y > 255 ? null : c.bes.get(Chunk.beKey(x, y, z)); }

    /** Troca o bloco, recalcula a luz, avisa vizinhos e clientes. */
    public boolean por(int x, int y, int z, int id, int meta) { return por(x, y, z, id, meta, true); }
    public boolean por(int x, int y, int z, Block b, int meta) { return por(x, y, z, b.id, meta, true); }
    public boolean ar(int x, int y, int z) { return por(x, y, z, 0, 0, true); }

    public boolean por(int x, int y, int z, int id, int meta, boolean avisar) {
        if (y < 0 || y >= Chunk.H) return false;
        Chunk c = chunk(x >> 4, z >> 4);
        if (c == null) return false;
        int vid = c.id(x, y, z), vm = c.meta(x, y, z);
        if (vid == id && vm == meta) return false;
        Block velho = Blocks.ALL[vid], novo = Blocks.ALL[id];
        if (vid != id) {
            BlockEntity be = c.bes.remove(Chunk.beKey(x, y, z));
            if (be != null) { be.removida = true; be.sair(true); saiuBE(be); }
        }
        c.set(x, y, z, id, meta);
        c.modificado = true;
        if (vid != id) { int t = c.topo[(z & 15) << 4 | (x & 15)]; if (y >= t - 1) c.recalcTopo(x & 15, z & 15); }
        if (velho.opacidade != novo.opacidade || velho.luz(vm) != novo.luz(meta)) luz.mudou(x, y, z, novo, meta);
        if (vid != id) {
            if (!cliente) velho.removido(this, x, y, z, vm);
            BlockEntity n = novo.novaEntidade();
            if (n != null && c.id(x, y, z) == id) porBE(n, x, y, z, novo);
        }
        mudouBloco(x, y, z, id, meta);
        if (avisar && !cliente) avisarVizinhos(x, y, z);
        return true;
    }

    public void porBE(BlockEntity n, int x, int y, int z, Block b) {
        Chunk c = chunk(x >> 4, z >> 4);
        n.w = this; n.x = x; n.y = y; n.z = z; n.bloco = b;
        c.bes.put(Chunk.beKey(x, y, z), n);
        entrouBE(n);
    }

    public void porMeta(int x, int y, int z, int meta) { por(x, y, z, id(x, y, z), meta, false); }
    public void porMetaAviso(int x, int y, int z, int meta) { por(x, y, z, id(x, y, z), meta, true); }

    public void avisarVizinhos(int x, int y, int z) {
        for (int d = 0; d < 6; d++) avisar(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]);
    }

    public void avisar(int x, int y, int z) {
        int id = id(x, y, z);
        if (id != 0) Blocks.ALL[id].vizinho(this, x, y, z, meta(x, y, z));
    }

    /** Há apoio firme na face d do bloco? */
    public boolean apoio(int x, int y, int z, int d) { int id = id(x, y, z); return id != 0 && Blocks.ALL[id].solido && Blocks.ALL[id].shape.faceCheia(meta(x, y, z), d) && Blocks.ALL[id].vento != Block.V_FOLHA; }

    // ganchos das subclasses
    protected void mudouBloco(int x, int y, int z, int id, int meta) {}
    protected void entrouBE(BlockEntity b) {}
    protected void saiuBE(BlockEntity b) {}
    public void luzMudou(int cx, int sy, int cz) {}
    public void syncBE(BlockEntity b) {}
    public void marcar(int x, int z) { Chunk c = chunk(x >> 4, z >> 4); if (c != null) c.modificado = true; }
    public void agendar(int x, int y, int z, int ticks) {}
    /** Quebra o bloco com partículas e som; solta = deixa cair os itens. */
    public void quebrar(int x, int y, int z, boolean solta) {}
    public void cair(int x, int y, int z) {}
    public void soltar(ItemStack s, double x, double y, double z) {}
    public void som(int som, double x, double y, double z, float vol, float tom) {}
    public void fx(int tipo, double x, double y, double z, int n, float espalha, float veloc, int dado) {}
    public void nascer(Entity e) {}
    /** Evento visual de uma entidade (1 ferido, 2 golpe, 3 morreu, 10+ específicos). */
    public void evento(Entity e, int cod, int dado) {}
    /** Mensagem curta na tela de um jogador (null = todos). */
    public void aviso(Player p, String texto) {}
    /** Mostra um item viajando por dentro dos tubos (só visual). pts = x,y,z de cada esquina. */
    public void pacote(ItemStack s, int[] pts) {}
    /** Registra (ou esquece, com canal null) um teleportador. */
    public void teleportador(BlockEntity b, String canal) {}
    /** Leva o jogador ao próximo teleportador do canal; false = não há outro. */
    public boolean viajarTele(Player p, BlockEntity de, String canal) { return false; }
    /** Muda o tempo: 0 sol, 1 chuva, 2 tempestade. */
    public void clima(int c) {}
    public void explodir(Entity autor, double x, double y, double z, float forca, boolean fogo) {}
    public void xp(double x, double y, double z, int q) {}
    public void relampago(double x, double y, double z, boolean soVisual) {}
    public void teleportar(Entity e, double x, double y, double z) { e.pos(x, y, z); }
    /** Avisa o cliente dono que a velocidade foi mudada pelo servidor. */
    public void velocidadeMudou(Entity e) {}
    /** Multiplicador de dano dos monstros. */
    public float dificuldade() { return 1; }
    /** Limita quantas buscas de caminho acontecem por tick. */
    public boolean orcamentoRota() { return true; }
    /** Entidade dentro de um véu de portal que leva à dimensão dada. */
    public void atravessar(Entity e, int dim, int x, int y, int z) {}
    public void criaturaMorreu(com.triolevelup.sementerra.entity.Mob m, Player p) {}
    public void montou(Player p) {}
    /** Procura a estrutura mais próxima do tipo dado: {x, z} ou null. */
    public int[] localizar(String estrutura, int x, int z) { return null; }
    public abstract List<? extends Player> jogadores();

    // ------------------------------------------------------------------ luz
    /** Luz crua: céu<<12 | r<<8 | g<<4 | b. */
    public int luzCrua(int x, int y, int z) {
        if (y >= Chunk.H) return dim.temCeu ? 0xF000 : 0;
        if (y < 0) return 0;
        Chunk c = chunk(x >> 4, z >> 4);
        if (c == null) return dim.temCeu ? 0xF000 : 0;
        Section s = c.sec[y >> 4];
        return s == null ? (dim.temCeu ? 0xF000 : 0) : s.luz[(y & 15) << 8 | (z & 15) << 4 | (x & 15)] & 0xFFFF;
    }
    public int ceu(int x, int y, int z) { return luzCrua(x, y, z) >> 12; }
    public int luzBloco(int x, int y, int z) { int l = luzCrua(x, y, z); return Math.max(l >> 8 & 15, Math.max(l >> 4 & 15, l & 15)); }
    /** Fração da luz do sol agora (0..1). */
    public float sol() {
        if (!dim.temCeu) return 0;
        if (dim.horaFixa >= 0) return dim.brilhoCeu;
        float a = Mth.cos((hora % 24000 - 6000) / 24000f * Mth.TAU) * 2f + 0.5f;
        return Mth.clamp(a, 0.08f, 1f) * (1 - chuva * 0.35f) * (1 - trovao * 0.35f);
    }
    /** Luz efetiva 0..15 (céu já com a hora do dia). */
    public int luzTotal(int x, int y, int z) { int l = luzCrua(x, y, z); return Math.max((int) ((l >> 12) * sol()), Math.max(l >> 8 & 15, Math.max(l >> 4 & 15, l & 15))); }
    public boolean dia() { return dim.temCeu && (dim.horaFixa >= 0 ? dim.brilhoCeu > 0.5f : hora % 24000 < 12600 || hora % 24000 > 23400); }
    public boolean veCeu(int x, int y, int z) { Chunk c = chunk(x >> 4, z >> 4); return dim.temCeu && c != null && y >= c.topo[(z & 15) << 4 | (x & 15)]; }
    public int topo(int x, int z) { Chunk c = chunk(x >> 4, z >> 4); return c == null ? 0 : c.topo[(z & 15) << 4 | (x & 15)]; }
    public int biomaId(int x, int z) { Chunk c = chunk(x >> 4, z >> 4); return c == null ? 0 : c.bioma[(z & 15) << 4 | (x & 15)] & 255; }
    public Biome bioma(int x, int z) { return biomaDe(biomaId(x, z)); }
    public Biome biomaDe(int id) { if (id >= 200 && dim.biomas != null) return dim.biomas[Math.min(4, id - 200)]; Biome b = Biome.ALL[id]; return b == null ? Biome.ALL[0] : b; }
    public boolean chove(int x, int y, int z) { return chuva > 0.2f && veCeu(x, y, z) && bioma(x, z).chuva == Biome.CHUVA; }

    // ------------------------------------------------------------------ colisão
    private final BoxList tmp = new BoxList();
    /** Veículos deste mundo (refeita a cada tick): também são sólidos. */
    public final List<com.triolevelup.sementerra.entity.Veiculo> veiculos = new ArrayList<com.triolevelup.sementerra.entity.Veiculo>(); public com.triolevelup.sementerra.entity.Veiculo ignora;
    public void listarVeiculos() { veiculos.clear(); for (int i = 0; i < entidades.size(); i++) { Entity e = entidades.get(i); if (e.tipo() == Entity.VEICULO && !e.morta) veiculos.add((com.triolevelup.sementerra.entity.Veiculo) e); } }

    /** Junta as caixas sólidas que tocam a região. */
    public void colisoes(double x0, double y0, double z0, double x1, double y1, double z1, BoxList out) {
        int ax = Mth.floor(x0), ay = Math.max(0, Mth.floor(y0) - 1), az = Mth.floor(z0), bx = Mth.floor(x1), by = Math.min(255, Mth.floor(y1)), bz = Mth.floor(z1);
        for (int x = ax; x <= bx; x++) for (int z = az; z <= bz; z++) {
            Chunk c = chunk(x >> 4, z >> 4);
            if (c == null) { out.add(x, y0 - 4, z, x + 1, y1 + 4, z + 1); continue; }
            for (int y = ay; y <= by; y++) {
                int id = c.id(x, y, z);
                if (id == 0) continue;
                Block b = Blocks.ALL[id];
                if (!b.solido) continue;
                if (b.cheio) { out.add(x, y, z, x + 1, y + 1, z + 1); continue; }
                tmp.clear();
                b.caixas(this, x, y, z, c.meta(x, y, z), tmp);
                for (int i = 0; i < tmp.n; i++) { double[] v = tmp.v; int k = i * 6; out.add(v[k] + x, v[k + 1] + y, v[k + 2] + z, v[k + 3] + x, v[k + 4] + y, v[k + 5] + z); }
            }
        }
        for (int i = 0; i < veiculos.size(); i++) { com.triolevelup.sementerra.entity.Veiculo v = veiculos.get(i); if (v != ignora && !v.morta) v.caixas(x0, y0, z0, x1, y1, z1, out); }
    }

    /** O ponto está dentro de um bloco cheio? */
    public boolean preso(double x, double y, double z) { int Y = Mth.floor(y); if (Y < 0 || Y > 255) return false; Block b = Blocks.ALL[id(Mth.floor(x), Y, Mth.floor(z))]; return b.solido && b.cheio && !b.liquido; }
    /** Sobe a entidade até caber (no máximo n blocos); não mexe se já cabe ou se não há lugar. */
    public void assentar(Entity e, int n) { double r = e.larg / 2 - 0.01; for (int k = 0; k <= n; k++) { double Y = k == 0 ? e.y : Mth.floor(e.y) + k; if (livre(e.x - r, Y + 0.001, e.z - r, e.x + r, Y + e.alt, e.z + r)) { if (k > 0) e.pos(e.x, Y, e.z); return; } } }
    public boolean livre(double x0, double y0, double z0, double x1, double y1, double z1) {
        BoxList l = new BoxList(); colisoes(x0, y0, z0, x1, y1, z1, l);
        for (int i = 0; i < l.n; i++) { double[] v = l.v; int k = i * 6; if (v[k] < x1 && v[k + 3] > x0 && v[k + 1] < y1 && v[k + 4] > y0 && v[k + 2] < z1 && v[k + 5] > z0) return false; }
        return true;
    }

    /** Resultado de um raio lançado no mundo. */
    public static final class Raio {
        public int x, y, z, face; public double px, py, pz, dist; public Entity ent;
    }

    /** Caminha pelos blocos na direção dada e devolve o primeiro atingido, ou null. */
    public Raio raio(double ox, double oy, double oz, double dx, double dy, double dz, double max, boolean liquidos) {
        double n = Math.sqrt(dx * dx + dy * dy + dz * dz); if (n < 1e-9) return null; dx /= n; dy /= n; dz /= n;
        int x = Mth.floor(ox), y = Mth.floor(oy), z = Mth.floor(oz), sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double tdx = dx == 0 ? 1e30 : Math.abs(1 / dx), tdy = dy == 0 ? 1e30 : Math.abs(1 / dy), tdz = dz == 0 ? 1e30 : Math.abs(1 / dz);
        double tx = dx == 0 ? 1e30 : (dx > 0 ? x + 1 - ox : ox - x) * tdx, ty = dy == 0 ? 1e30 : (dy > 0 ? y + 1 - oy : oy - y) * tdy, tz = dz == 0 ? 1e30 : (dz > 0 ? z + 1 - oz : oz - z) * tdz, t = 0;
        BoxList bl = new BoxList();
        for (int it = 0; it < 512 && t <= max; it++) {
            int id = id(x, y, z);
            if (id != 0) {
                Block b = Blocks.ALL[id];
                if (b.liquido ? liquidos && (meta(x, y, z) & 15) == 0 : true) {
                    bl.clear();
                    if (b.liquido) bl.add(0, 0, 0, 1, 0.9, 1); else b.contorno(this, x, y, z, meta(x, y, z), bl);
                    Raio m = null;
                    for (int i = 0; i < bl.n; i++) { Raio r = caixa(ox, oy, oz, dx, dy, dz, bl.v, i * 6, x, y, z); if (r != null && r.dist <= max && (m == null || r.dist < m.dist)) m = r; }
                    if (m != null) { m.x = x; m.y = y; m.z = z; return m; }
                }
            }
            if (tx < ty && tx < tz) { x += sx; t = tx; tx += tdx; } else if (ty < tz) { y += sy; t = ty; ty += tdy; } else { z += sz; t = tz; tz += tdz; }
        }
        return null;
    }

    /** Interseção de raio com caixa (coordenadas da caixa + deslocamento). */
    public static Raio caixa(double ox, double oy, double oz, double dx, double dy, double dz, double[] v, int k, double bx, double by, double bz) {
        double t0 = 0, t1 = 1e30; int face = -1;
        for (int a = 0; a < 3; a++) {
            double o = a == 0 ? ox - bx : a == 1 ? oy - by : oz - bz, d = a == 0 ? dx : a == 1 ? dy : dz, lo = v[k + a], hi = v[k + 3 + a];
            if (Math.abs(d) < 1e-12) { if (o < lo || o > hi) return null; continue; }
            double a0 = (lo - o) / d, a1 = (hi - o) / d; int f = a == 0 ? (d > 0 ? 4 : 5) : a == 1 ? (d > 0 ? 0 : 1) : (d > 0 ? 2 : 3);
            if (a0 > a1) { double q = a0; a0 = a1; a1 = q; }
            if (a0 > t0) { t0 = a0; face = f; }
            t1 = Math.min(t1, a1);
            if (t0 > t1) return null;
        }
        Raio r = new Raio(); r.dist = t0; r.face = face < 0 ? 1 : face; r.px = ox + dx * t0; r.py = oy + dy * t0; r.pz = oz + dz * t0;
        return r;
    }

    public boolean visivel(double ax, double ay, double az, double bx, double by, double bz) {
        double dx = bx - ax, dy = by - ay, dz = bz - az, d = Math.sqrt(dx * dx + dy * dy + dz * dz), px = ax, py = ay, pz = az; int n = (int) (d * 2) + 1;
        for (int i = 1; i < n; i++) { double t = i / (double) n; Block b = bloco(Mth.floor(ax + dx * t), Mth.floor(ay + dy * t), Mth.floor(az + dz * t)); if (b.opaco && b.cheio) return false; }
        return true;
    }

    // ------------------------------------------------------------------ entidades
    public List<Entity> perto(double x, double y, double z, double raio, Entity menos) {
        List<Entity> o = new ArrayList<Entity>(); double r2 = raio * raio;
        for (int i = 0; i < entidades.size(); i++) { Entity e = entidades.get(i); if (e != menos && !e.morta && e.dist2(x, y + 0, z) <= r2) o.add(e); }
        return o;
    }

    public List<Entity> naCaixa(double x0, double y0, double z0, double x1, double y1, double z1, Entity menos) {
        List<Entity> o = new ArrayList<Entity>();
        for (int i = 0; i < entidades.size(); i++) { Entity e = entidades.get(i); if (e != menos && !e.morta && e.x + e.larg / 2 > x0 && e.x - e.larg / 2 < x1 && e.y + e.alt > y0 && e.y < y1 && e.z + e.larg / 2 > z0 && e.z - e.larg / 2 < z1) o.add(e); }
        return o;
    }

    public Player jogadorPerto(double x, double y, double z, double raio) {
        Player m = null; double d = raio * raio;
        for (Player p : jogadores()) { if (p.morta || p.espectador()) continue; double q = p.dist2(x, y, z); if (q < d) { d = q; m = p; } }
        return m;
    }

    // ------------------------------------------------------------------ sinal de rubrita
    /** Sinal que chega em (x,y,z) vindo do vizinho na direção d. */
    public int sinalDe(int x, int y, int z, int d) {
        int nx = x + Dir.X[d], ny = y + Dir.Y[d], nz = z + Dir.Z[d], id = id(nx, ny, nz);
        if (id == 0) return 0;
        Block b = Blocks.ALL[id]; int m = meta(nx, ny, nz), s = b.sinal(this, nx, ny, nz, m, Dir.opp(d));
        if (s < 15 && b.conduz()) s = Math.max(s, forteEm(nx, ny, nz));
        return s;
    }

    /** Maior sinal forte aplicado sobre um bloco opaco. */
    public int forteEm(int x, int y, int z) {
        int s = 0;
        for (int d = 0; d < 6 && s < 15; d++) { int nx = x + Dir.X[d], ny = y + Dir.Y[d], nz = z + Dir.Z[d], id = id(nx, ny, nz); if (id != 0) s = Math.max(s, Blocks.ALL[id].sinalForte(this, nx, ny, nz, meta(nx, ny, nz), Dir.opp(d))); }
        return s;
    }

    public int sinalEm(int x, int y, int z) { int s = 0; for (int d = 0; d < 6 && s < 15; d++) s = Math.max(s, sinalDe(x, y, z, d)); return s; }
    public boolean ligado(int x, int y, int z) { return sinalEm(x, y, z) > 0; }

    /** Dano em área simples (sem quebrar blocos). */
    public void danoArea(Living autor, double x, double y, double z, double raio, float dano, String causa) {
        for (Entity e : perto(x, y, z, raio, autor)) if (e instanceof Living) { double q = 1 - Math.sqrt(e.dist2(x, y, z)) / raio; e.ferir((float) (dano * (0.35 + 0.65 * q)), autor, causa); }
    }
}
