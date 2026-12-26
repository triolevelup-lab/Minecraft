package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Stations;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entidades;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Passagem entre dimensões: espera o destino carregar, acha ou constrói o portal do outro lado e só então move o viajante. */
public final class Viagens {
    private final GameServer s; private final ArrayList<Viagem> l = new ArrayList<Viagem>();
    /** Tempo dentro do véu, por entidade: {ticks, último tick, espera depois de chegar}. */
    private final Map<Integer, long[]> veu = new HashMap<Integer, long[]>();
    Viagens(GameServer s) { this.s = s; }

    private static final class Viagem { Entity e; WorldS de, para; int x, y, z, tipo; double ex, ey, ez; boolean exato; long inicio; }
    /** Tipos de chegada: portal, plataforma do Vazio, topo do lugar, posição exata. */
    private static final int PORTAL = 0, VAZIO = 1, TOPO = 3, EXATO = 4;

    void tocou(WorldS w, Entity e, int dim, int x, int y, int z) {
        if (e.montaria != null || !e.passageiros.isEmpty() || viajando(e)) return; long[] t = veu.get(e.eid); if (t == null) veu.put(e.eid, t = new long[3]); if (t[1] == s.tempo) return; boolean seguido = s.tempo - t[1] <= 3; if (!seguido) t[0] = 0; t[1] = s.tempo;
        if (t[2] > 0) { if (seguido || s.tempo < t[2]) { t[2] = s.tempo + 30; return; } t[2] = 0; }
        t[0]++; boolean j = e instanceof ServerPlayer; if (j && t[0] == 1) { ((ServerPlayer) e).somSo(Som.PORTAL, 0.8f, 0.7f); ((ServerPlayer) e).noVeu = 70; } int falta = j ? ((Player) e).criativo() ? 8 : 60 : 10; if (t[0] < falta) return; t[0] = 0;
        int destino = w.dim.id == dim ? 0 : dim; iniciar(w, e, destino, x, y, z);
    }
    boolean viajando(Entity e) { for (Viagem v : l) if (v.e == e) return true; return false; }

    private void iniciar(WorldS w, Entity e, int dim, int x, int y, int z) {
        Viagem v = nova(w, e, dim); double k = w.dim.id == 0 && dim == 1 ? 1 / 8.0 : w.dim.id == 1 && dim == 0 ? 8 : 1; v.x = Mth.floor(x * k); v.z = Mth.floor(z * k); v.y = y;
        if (dim == 2) { v.tipo = VAZIO; v.x = 82; v.z = 0; } else if (w.dim.id == 2) { if (e instanceof ServerPlayer) { int[] c = s.nascimento((ServerPlayer) e); levar(e, c[3], c[0] + 0.5, c[1], c[2] + 0.5); return; } else { v.tipo = TOPO; v.x = s.nx; v.z = s.nz; } }
        l.add(v);
    }
    private Viagem nova(WorldS w, Entity e, int dim) { Viagem v = new Viagem(); v.e = e; v.de = w; v.para = s.mundo(dim); v.inicio = s.tempo; if (e instanceof ServerPlayer) { ((ServerPlayer) e).fechar(); ((ServerPlayer) e).noVeu = 200; } return v; }

    /** Leva direto a uma posição (comandos, renascer, sonho). y < 0 = procurar o chão. */
    void levar(Entity e, int dim, double x, double y, double z) {
        for (int i = 0; i < l.size(); i++) if (l.get(i).e == e) l.remove(i--); if (e.montaria != null) e.desmontar(); Viagem v = nova((WorldS) e.w, e, dim); v.tipo = y < 0 ? TOPO : EXATO; v.x = Mth.floor(x); v.y = Mth.floor(y); v.z = Mth.floor(z); v.ex = x; v.ey = y; v.ez = z; l.add(v);
    }
    /** Colunas que não podem ser descarregadas agora. */
    boolean usa(WorldS w, int cx, int cz) { for (Viagem v : l) if (v.para == w && Math.abs((v.x >> 4) - cx) <= 3 && Math.abs((v.z >> 4) - cz) <= 3) return true; return false; }

    void tick() {
        for (int i = 0; i < l.size(); i++) {
            Viagem v = l.get(i); if (v.e.morta && !(v.e instanceof ServerPlayer) || v.e instanceof ServerPlayer && !s.jogadores.contains(v.e)) { l.remove(i--); continue; } int r = v.tipo == PORTAL ? 2 : 1; boolean ok = true; for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) if (v.para.chunk((v.x >> 4) + a, (v.z >> 4) + b) == null) { v.para.pedir((v.x >> 4) + a, (v.z >> 4) + b); ok = false; } if (!ok) { v.para.receberProntos(); continue; } l.remove(i--);
            try { chegar(v); } catch (RuntimeException f) { s.erro("viagem", f); }
        }
        if (s.tempo % 1200 == 0) for (java.util.Iterator<long[]> it = veu.values().iterator(); it.hasNext(); ) if (s.tempo - it.next()[1] > 1200) it.remove();
    }

    private void chegar(Viagem v) {
        double x = v.x + 0.5, y = v.y, z = v.z + 0.5; WorldS w = v.para;
        if (v.tipo == EXATO) { x = v.ex; y = v.ey; z = v.ez; } else if (v.tipo == TOPO) { double[] p = s.lugarSeguro(w, v.x, -1, v.z); x = p[0]; y = p[1]; z = p[2]; }
        else if (v.tipo == VAZIO) { int t = 250; while (t > 5 && w.bloco(82, t - 1, 0) != Blocks.OBSIDIANA) t--; if (t <= 5) t = Math.max(20, w.topo(82, 0)); y = t; }
        else { double[] p = portal(w, v.de.dim.id, v.x, v.y, v.z); x = p[0]; y = p[1]; z = p[2]; }
        mover(v.e, w, x, y, z); long[] t = veu.get(v.e.eid); if (t == null) veu.put(v.e.eid, t = new long[3]); t[1] = s.tempo; t[2] = s.tempo + 40;
    }
    private void mover(Entity e, WorldS w, double x, double y, double z) {
        if (e instanceof ServerPlayer) { ((ServerPlayer) e).entrarEm(w, x, y, z); ((ServerPlayer) e).noVeu = Math.min(((ServerPlayer) e).noVeu, 6); return; } if (w == e.w) { w.teleportar(e, x, y, z); return; }
        Entity n = Entidades.deDados(Entidades.paraDados(e)); e.morta = true; if (n == null) return; n.pos(x, y, z); w.nascer(n);
    }

    // ------------------------------------------------------------------ portais
    /** Véu e moldura do portal que liga a superfície à dimensão dada. */
    private static String[] tipo(int d) { switch (d) { case 1: return new String[]{"portal_abismo", "obsidiana"}; case 3: return new String[]{"portal_crisalia", "bloco_ametista"}; case 4: return new String[]{"portal_engrenaria", "bloco_latao"}; case 5: return new String[]{"portal_micelia", "chapeu_vermelho"}; default: return new String[]{"portal_semente", "prismita_tijolos"}; } }

    private double[] portal(WorldS w, int de, int x, int y, int z) {
        int liga = w.dim.id == 0 ? de : w.dim.id; String[] t = tipo(liga); Block veu = Blocks.get(t[0]), q = Blocks.get(t[1]); int bx = 0, by = -1, bz = 0; double m = 1e18;
        for (int cx = (x >> 4) - 2; cx <= (x >> 4) + 2; cx++) for (int cz = (z >> 4) - 2; cz <= (z >> 4) + 2; cz++) { com.triolevelup.sementerra.world.Chunk c = w.chunk(cx, cz); if (c == null) continue; for (int k = 0; k < 16; k++) { com.triolevelup.sementerra.world.Section g = c.sec[k]; if (g == null || g.cheios == 0) continue; for (int i = 0; i < 4096; i++) if (g.id[i] == veu.id) { int X = (cx << 4) + (i & 15), Y = (k << 4) + (i >> 8), Z = (cz << 4) + (i >> 4 & 15); if (veu.key.equals("portal_semente")) { BlockEntity b = w.be(X, Y, Z); if (!(b instanceof Stations.PortalBE) || w.dim.id == 0 && ((Stations.PortalBE) b).alvo != liga) continue; } double d = Mth.sq((double) (X - x)) + Mth.sq((double) (Z - z)) + Mth.sq((double) (Y - y)) * 0.3; if (d < m) { m = d; bx = X; by = Y; bz = Z; } } } }
        if (by >= 0) { while (w.id(bx, by - 1, bz) == veu.id) by--; return new double[]{bx + 0.5, by, bz + 0.5}; }
        // constrói um novo num lugar aberto (ou abre espaço)
        int[] p = lugar(w, x, y, z); x = p[0]; y = p[1]; z = p[2];
        for (int i = -2; i <= 2; i++) for (int k = -1; k <= 1; k++) { for (int j = 0; j <= 4; j++) if (w.id(x + i, y + j, z + k) != 0) w.por(x + i, y + j, z + k, 0, 0, false); if (!w.bloco(x + i, y - 1, z + k).solido) w.por(x + i, y - 1, z + k, q, 0); }
        for (int i = -1; i <= 2; i++) for (int j = -1; j <= 3; j++) if (i == -1 || i == 2 || j == -1 || j == 3) w.por(x + i, y + j, z, q.id, 0, false);
        for (int i = 0; i <= 1; i++) for (int j = 0; j <= 2; j++) { w.por(x + i, y + j, z, veu.id, 1, false); BlockEntity b = w.be(x + i, y + j, z); if (b instanceof Stations.PortalBE) { ((Stations.PortalBE) b).alvo = liga; b.marcar(); } }
        w.fx(Fxs.PORTAL, x + 1, y + 1, z + 0.5, 40, 1, 0.1f, 0); return new double[]{x + 0.5, y, z + 0.5};
    }
    private int[] lugar(WorldS w, int x, int y, int z) {
        int alto = w.dim.temCeu ? 200 : 118; int[] m = null; double md = 1e18;
        for (int r = 0; r <= 18; r++) for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b += Math.abs(a) == r ? 1 : Math.max(1, 2 * r)) {
            int X = x + a, Z = z + b, topo = w.dim.temCeu ? w.topo(X, Z) : alto; for (int Y = topo; Y > 6; Y--) { if (w.dim.temCeu && Y < topo - 1) break; Block f = w.bloco(X, Y - 1, Z); if (!f.solido || !f.cheio) continue; boolean ok = true; for (int i = -1; i <= 2 && ok; i++) for (int j = 0; j < 4 && ok; j++) { Block q = w.bloco(X + i, Y + j, Z); ok = !q.solido && !q.liquido; } for (int i = -1; i <= 2 && ok; i++) ok = w.bloco(X + i, Y - 1, Z).solido; if (!ok) continue; double d = a * a + b * b + Mth.sq((double) (Y - y)) * 0.1; if (d < md) { md = d; m = new int[]{X, Y, Z}; } }
        }
        return m != null ? m : new int[]{x, Mth.clamp(y, w.dim.temCeu ? 74 : 40, alto - 10), z};
    }
}
