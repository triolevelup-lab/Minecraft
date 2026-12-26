package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Build;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.entity.TntEnt;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.tex.Painter;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/** Sistema 1: sinais de rubrita — fios, tochas, repetidores, portas lógicas, pistões, sensores, trilhos. */
public final class Rubrita {
    private Rubrita() {}
    /** Verdadeiro enquanto a força dos fios é recalculada: fios não contam como fonte. */
    private static boolean calado;

    /** Avisa os vizinhos e, através de blocos opacos, os vizinhos deles. */
    public static void avisarLonge(World w, int x, int y, int z) {
        HashSet<Long> v = new HashSet<Long>(); juntar(w, x, y, z, v); v.remove(Mth.key(x, y, z)); for (long k : v) w.avisar(Mth.keyX(k), Mth.keyY(k), Mth.keyZ(k));
    }
    private static void juntar(World w, int x, int y, int z, HashSet<Long> v) {
        for (int d = 0; d < 6; d++) { int X = x + Dir.X[d], Y = y + Dir.Y[d], Z = z + Dir.Z[d]; if (Y < 0 || Y > 255) continue; v.add(Mth.key(X, Y, Z)); if (w.bloco(X, Y, Z).conduz()) for (int e = 0; e < 6; e++) if (Y + Dir.Y[e] >= 0 && Y + Dir.Y[e] < 256) v.add(Mth.key(X + Dir.X[e], Y + Dir.Y[e], Z + Dir.Z[e])); }
    }

    // ------------------------------------------------------------------ fio
    public static final class Fio extends Block {
        Fio() { super("fio_rubrita", "Fio de Rubrita"); forma(Shapes.FIO).vazado(RECORTE).semColisao().d(0).fam("fio").som(Mat.AREIA); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return w.apoio(x, y - 1, z, 1) || w.bloco(x, y - 1, z).cheio && w.bloco(x, y - 1, z).solido; }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack st) { recalc(w, x, y, z); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (!podeFicar(w, x, y, z, m)) w.quebrar(x, y, z, true); else recalc(w, x, y, z); }
        @Override public void removido(World w, int x, int y, int z, int m) { for (int i = 0; i < 4; i++) { int X = x + Dir.X[Dir.H[i]], Z = z + Dir.Z[Dir.H[i]]; for (int j = -1; j <= 1; j++) if (w.bloco(X, y + j, Z) == this) recalc(w, X, y + j, Z); } if (m > 0) avisarLonge(w, x, y, z); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) {
            if (calado || m == 0 || lado == 1) return 0; if (lado == 0) return m;
            int n = 0; boolean alvo = false, oposto = false; for (int i = 0; i < 4; i++) { int d = Dir.H[i]; if (Shapes.fioLiga(w, x, y, z, d)) { n++; if (d == lado) alvo = true; if (d == Dir.opp(lado)) oposto = true; } }
            return n == 0 || alvo || n == 1 && oposto ? m : 0;
        }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return sinal(w, x, y, z, m, lado); }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
    }

    /** Recalcula toda a rede de fios ligada a este ponto. */
    static void recalc(World w, int x, int y, int z) {
        Block fio = Blocks.get("fio_rubrita"); if (w.bloco(x, y, z) != fio) return;
        ArrayList<int[]> nos = new ArrayList<int[]>(); HashMap<Long, Integer> onde = new HashMap<Long, Integer>(); ArrayList<int[]> viz = new ArrayList<int[]>();
        nos.add(new int[]{x, y, z, w.meta(x, y, z) & 15, 0}); onde.put(Mth.key(x, y, z), 0);
        for (int i = 0; i < nos.size() && nos.size() < 2048; i++) {
            int[] n = nos.get(i); int[] l = new int[4]; boolean cima = !w.bloco(n[0], n[1] + 1, n[2]).conduz();
            for (int k = 0; k < 4; k++) { l[k] = -1; int d = Dir.H[k], X = n[0] + Dir.X[d], Z = n[2] + Dir.Z[d], Y = n[1]; Block b = w.bloco(X, Y, Z); if (b != fio) { if (cima && b.conduz() && w.bloco(X, Y + 1, Z) == fio) Y++; else if (!b.conduz() && w.bloco(X, Y - 1, Z) == fio) Y--; else continue; }
                long c = Mth.key(X, Y, Z); Integer j = onde.get(c); if (j == null) { j = nos.size(); onde.put(c, j); nos.add(new int[]{X, Y, Z, w.meta(X, Y, Z) & 15, 0}); } l[k] = j; }
            viz.add(l);
        }
        @SuppressWarnings("unchecked") ArrayList<Integer>[] b = new ArrayList[16]; for (int i = 0; i < 16; i++) b[i] = new ArrayList<Integer>();
        calado = true;
        for (int i = 0; i < nos.size(); i++) { int[] n = nos.get(i); int s = 0; for (int d = 0; d < 6 && s < 15; d++) s = Math.max(s, w.sinalDe(n[0], n[1], n[2], d)); n[4] = s; b[Math.min(15, s)].add(i); }
        calado = false;
        for (int p = 15; p > 1; p--) for (int q = 0; q < b[p].size(); q++) { int i = b[p].get(q); if (nos.get(i)[4] != p || i >= viz.size()) continue; for (int j : viz.get(i)) if (j >= 0 && nos.get(j)[4] < p - 1) { nos.get(j)[4] = p - 1; b[p - 1].add(j); } }
        HashSet<Long> av = new HashSet<Long>();
        for (int[] n : nos) if (n[3] != n[4]) w.porMeta(n[0], n[1], n[2], n[4]);
        for (int[] n : nos) if (n[3] != n[4]) juntar(w, n[0], n[1], n[2], av);
        for (long k : av) if (w.bloco(Mth.keyX(k), Mth.keyY(k), Mth.keyZ(k)) != fio) w.avisar(Mth.keyX(k), Mth.keyY(k), Mth.keyZ(k));
    }

    // ------------------------------------------------------------------ fontes
    public static final class Fonte extends Block {
        public Fonte(String k, String n) { super(k, n); luz(3, 0, 0); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return 15; }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
        @Override public boolean conduz() { return false; }
    }
    static final class TochaR extends Build.Tocha {
        TochaR() { super("tocha_rubrita", "Tocha de Rubrita", true); }
        @Override public int luz(int m) { return (m & 8) != 0 ? 0 : 7 << 8 | 2 << 4 | 1; }
        private int apoio(int m) { return Dir.opp(Math.max(1, m & 7)); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 || lado == apoio(m) ? 0 : 15; }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return (m & 8) == 0 && lado == 1 ? 15 : 0; }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (!podeFicar(w, x, y, z, m)) { w.quebrar(x, y, z, true); return; } if (w.sinalDe(x, y, z, apoio(m)) > 0 == ((m & 8) == 0)) w.agendar(x, y, z, 2); }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { boolean des = w.sinalDe(x, y, z, apoio(m)) > 0; if (des != ((m & 8) != 0)) { w.porMeta(x, y, z, m ^ 8); avisarLonge(w, x, y, z); } }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { avisarLonge(w, x, y, z); vizinho(w, x, y, z, m); }
        @Override public void removido(World w, int x, int y, int z, int m) { avisarLonge(w, x, y, z); }
    }
    public static final class Botao extends Block {
        final int t;
        public Botao(String k, String n, int ticks) { super(k, n); t = ticks; forma(Shapes.BOTAO).vazado(OPACO).semColisao().orient(O_PAREDE); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return super.podeFicar(w, x, y, z, m & 7); }
        @Override public int face(int m, int d) { return super.face(m & 7, d); }
        @Override public boolean interativo() { return true; }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 ? 15 : 0; }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 && lado == Dir.opp(m & 7) ? 15 : 0; }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { if ((m & 8) != 0) return true; w.porMeta(x, y, z, m | 8); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1.2f); avisarLonge(w, x, y, z); w.agendar(x, y, z, t); return true; }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if ((m & 8) == 0) return; w.porMeta(x, y, z, m & 7); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.4f, 0.9f); avisarLonge(w, x, y, z); }
        @Override public void removido(World w, int x, int y, int z, int m) { if ((m & 8) != 0) avisarLonge(w, x, y, z); }
    }
    static final class Alavanca extends Block {
        Alavanca() { super("alavanca", "Alavanca"); forma(Shapes.ALAVANCA).vazado(OPACO).semColisao().orient(O_PAREDE); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return super.podeFicar(w, x, y, z, m & 7); }
        @Override public boolean interativo() { return true; }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 ? 15 : 0; }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 && lado == Dir.opp(m & 7) ? 15 : 0; }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { w.porMeta(x, y, z, m ^ 8); w.som(Som.ALAVANCA, x + 0.5, y + 0.5, z + 0.5, 0.6f, (m & 8) != 0 ? 0.9f : 1.1f); avisarLonge(w, x, y, z); return true; }
        @Override public void removido(World w, int x, int y, int z, int m) { if ((m & 8) != 0) avisarLonge(w, x, y, z); }
    }
    /** Placa de pressão. tipo 0 = tudo, 1 = só criaturas, 2 = conta (1 cada), 3 = conta (10 cada). */
    public static final class Placa extends Block {
        final int tipo;
        public Placa(String k, String n, int tipo) { super(k, n); this.tipo = tipo; forma(Shapes.PLACA).vazado(OPACO).semColisao(); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return w.bloco(x, y - 1, z).solido; }
        private int conta(World w, int x, int y, int z) { int n = 0; for (Entity e : w.naCaixa(x + 0.1, y, z + 0.1, x + 0.9, y + 0.3, z + 0.9, null)) { if (e instanceof Projetil || e instanceof Player && ((Player) e).espectador() || tipo == 1 && !(e instanceof Living)) continue; n += e instanceof ItemEnt ? ((ItemEnt) e).st.n : 1; } return n == 0 ? 0 : tipo < 2 ? 15 : tipo == 2 ? Math.min(15, n) : Math.min(15, (n + 9) / 10); }
        @Override public void tocar(World w, int x, int y, int z, int m, Entity e) { if (!w.cliente && m == 0) { int s = conta(w, x, y, z); if (s > 0) { w.porMeta(x, y, z, s); w.som(Som.CLIQUE, x + 0.5, y, z + 0.5, 0.4f, 0.8f); avisarLonge(w, x, y, z); w.agendar(x, y, z, 10); } } }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if (m == 0) return; int s = conta(w, x, y, z); if (s != m) { w.porMeta(x, y, z, s); avisarLonge(w, x, y, z); if (s == 0) w.som(Som.CLIQUE, x + 0.5, y, z + 0.5, 0.3f, 0.6f); } if (s > 0) w.agendar(x, y, z, 10); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return m; }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return lado == 0 ? m : 0; }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
        @Override public void removido(World w, int x, int y, int z, int m) { if (m != 0) avisarLonge(w, x, y, z); }
    }

    // ------------------------------------------------------------------ componentes de chão
    /** Base: bits 0-1 direção da saída, bit 2 ligado. */
    abstract static class Chapa extends Block {
        Chapa(String k, String n, int pinos) { super(k, n); forma(Shapes.CHAPA).vazado(OPACO).d(0).som(Mat.PEDRA); dano = -pinos; }
        static int saida(int m) { return Dir.H[m & 3]; }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return podeFicar(w, x, y, z, 0) ? p == null ? 0 : Dir.h(Dir.fromYaw(p.yaw)) : -1; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return w.bloco(x, y - 1, z).solido; }
        @Override public void tocar(World w, int x, int y, int z, int m, Entity e) {}
        @Override public boolean interativo() { return true; }
        @Override public int luz(int m) { return (m & 4) != 0 ? 3 << 8 : 0; }
        int forca(World w, int x, int y, int z, int m) { return (m & 4) != 0 ? 15 : 0; }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return lado == saida(m) ? forca(w, x, y, z, m) : 0; }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return sinal(w, x, y, z, m, lado); }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return lado > 1; }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { avisarLonge(w, x, y, z); w.avisar(x, y, z); }
        @Override public void removido(World w, int x, int y, int z, int m) { avisarLonge(w, x, y, z); }
        static int lado(int m, int q) { return Dir.H[(m + q) & 3]; }
        static boolean de(World w, int x, int y, int z, int d) { return w.sinalDe(x, y, z, d) > 0; }
        static void mudar(World w, int x, int y, int z, int m) { w.porMeta(x, y, z, m); avisarLonge(w, x, y, z); }
        /** Sinal lateral: só vale o de componentes e fios. */
        static int lateral(World w, int x, int y, int z, int d) { int X = x + Dir.X[d], Y = y, Z = z + Dir.Z[d]; Block b = w.bloco(X, Y, Z); return b instanceof Fio || b instanceof Chapa || b instanceof Fonte ? b instanceof Fio ? w.meta(X, Y, Z) & 15 : b.sinal(w, X, Y, Z, w.meta(X, Y, Z), Dir.opp(d)) : 0; }
    }
    /** Bits 3-4 atraso. */
    static final class Repetidor extends Chapa {
        Repetidor() { super("repetidor", "Repetidor de Rubrita", 1); }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return Dir.axis(lado) == Dir.axis(saida(m)); }
        private boolean travado(World w, int x, int y, int z, int m) { for (int q = 1; q < 4; q += 2) { int d = lado(m, q), X = x + Dir.X[d], Z = z + Dir.Z[d]; Block b = w.bloco(X, y, Z); if (b instanceof Repetidor || b instanceof Comparador) if (b.sinal(w, X, y, Z, w.meta(X, y, Z), Dir.opp(d)) > 0) return true; } return false; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (!podeFicar(w, x, y, z, m)) { w.quebrar(x, y, z, true); return; } if (!travado(w, x, y, z, m) && de(w, x, y, z, lado(m, 2)) != ((m & 4) != 0)) w.agendar(x, y, z, 2 + (m >> 3 & 3) * 2); }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if (travado(w, x, y, z, m)) return; boolean e = de(w, x, y, z, lado(m, 2)), on = (m & 4) != 0; if (on && !e) mudar(w, x, y, z, m & ~4); else if (!on) { mudar(w, x, y, z, m | 4); if (!e) w.agendar(x, y, z, 2 + (m >> 3 & 3) * 2); } }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { w.porMeta(x, y, z, m & 7 | ((m >> 3) + 1 & 3) << 3); w.som(Som.CLIQUE, x, y, z, 0.3f, 1 + (m >> 3) * 0.1f); return true; }
    }
    /** Bit 3 subtrai; bits 4-7 força da saída. */
    static final class Comparador extends Chapa {
        Comparador() { super("comparador", "Comparador de Rubrita", 2); }
        @Override int forca(World w, int x, int y, int z, int m) { return m >> 4 & 15; }
        @Override public BlockEntity novaEntidade() { return new ComparadorBE(); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { w.porMeta(x, y, z, m ^ 8); w.som(Som.CLIQUE, x, y, z, 0.3f, (m & 8) != 0 ? 1 : 1.2f); return true; }
        int calc(World w, int x, int y, int z, int m) {
            int d = lado(m, 2), X = x + Dir.X[d], Z = z + Dir.Z[d], e = w.sinalDe(x, y, z, d); Block b = w.bloco(X, y, Z); int l = b.leitura(w, X, y, Z, w.meta(X, y, Z)); if (l < 0 && b.conduz() && e < 15) { int X2 = X + Dir.X[d], Z2 = Z + Dir.Z[d]; l = w.bloco(X2, y, Z2).leitura(w, X2, y, Z2, w.meta(X2, y, Z2)); } if (l >= 0) e = l;
            int s = Math.max(lateral(w, x, y, z, lado(m, 1)), lateral(w, x, y, z, lado(m, 3))); return (m & 8) != 0 ? Math.max(0, e - s) : e >= s ? e : 0;
        }
    }
    static final class ComparadorBE extends BlockEntity {
        @Override public boolean ativa() { return true; }
        @Override public void tick() { if ((w.tempo + x + z & 1) != 0) return; int m = meta(); int s = ((Comparador) bloco).calc(w, x, y, z, m), n = m & 11 | (s > 0 ? 4 : 0) | s << 4; if (n != m) Chapa.mudar(w, x, y, z, n); }
    }
    /** Portas lógicas e temporizadores. */
    static final class Porta extends Chapa {
        static final int NAO = 0, E = 1, OU = 2, XOU = 3, NE = 4, NOU = 5, TRAVA = 6, ALTERNA = 7, PULSO = 8, RELOGIO = 9, CONTADOR = 10, SORTE = 11;
        static final int[] PER = {4, 8, 10, 20, 40, 60, 100, 200}; final int op;
        Porta(String k, String n, int op) { super(k, n, 3); this.op = op; }
        @Override int forca(World w, int x, int y, int z, int m) { return op == CONTADOR ? m >> 4 & 15 : super.forca(w, x, y, z, m); }
        @Override public boolean interativo() { return op == RELOGIO; }
        @Override public void vizinho(World w, int x, int y, int z, int m) {
            if (!podeFicar(w, x, y, z, m)) { w.quebrar(x, y, z, true); return; } boolean a = de(w, x, y, z, lado(m, 3)), b = de(w, x, y, z, lado(m, 1)), t = de(w, x, y, z, lado(m, 2)), on = (m & 4) != 0, q = on, sobe = t && (m & 8) == 0;
            if (op >= ALTERNA && op != RELOGIO && t != ((m & 8) != 0)) { m = m & ~8 | (t ? 8 : 0); w.porMeta(x, y, z, m); }
            switch (op) { case NAO: q = !t; break; case E: q = a && b; break; case OU: q = a || b || t; break; case XOU: q = a ^ b; break; case NE: q = !(a && b); break; case NOU: q = !(a || b || t); break; case TRAVA: if (a && !b) q = true; else if (b && !a) q = false; break;
                case ALTERNA: if (sobe) q = !on; break; case PULSO: if (sobe && !on) q = true; break; case SORTE: if (sobe) q = w.rng.nextBoolean(); break; case RELOGIO: if (!t) w.agendar(x, y, z, PER[m >> 3 & 7] / 2); return;
                case CONTADOR: { int c = m >> 4 & 15; if (a || b) c = 0; else if (sobe) c = c + 1 & 15; if (c != (m >> 4 & 15)) mudar(w, x, y, z, m & 11 | c << 4 | (c > 0 ? 4 : 0)); return; } default: }
            if (q != on) w.agendar(x, y, z, op == PULSO ? 1 : 2);
        }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { super.colocado(w, x, y, z, m, p, s); vizinho(w, x, y, z, m); }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) {
            boolean a = de(w, x, y, z, lado(m, 3)), b = de(w, x, y, z, lado(m, 1)), t = de(w, x, y, z, lado(m, 2)), on = (m & 4) != 0, q = on;
            switch (op) { case NAO: q = !t; break; case E: q = a && b; break; case OU: q = a || b || t; break; case XOU: q = a ^ b; break; case NE: q = !(a && b); break; case NOU: q = !(a || b || t); break; case TRAVA: if (a != b) q = a; break; case ALTERNA: case SORTE: q = !on; break;
                case PULSO: q = !on; if (q) w.agendar(x, y, z, 4); break; case RELOGIO: if (t) { if (on) mudar(w, x, y, z, m & ~4); return; } q = !on; w.agendar(x, y, z, PER[m >> 3 & 7] / 2); break; default: return; }
            if (q != on) mudar(w, x, y, z, m ^ 4);
        }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { if (op != RELOGIO) return false; int k = (m >> 3) + 1 & 7; w.porMeta(x, y, z, m & 7 | k << 3); p.msg("Ciclo de " + PER[k] / 20f + " s"); w.agendar(x, y, z, 2); return true; }
    }

    // ------------------------------------------------------------------ pistões
    /** Bits 0-2 frente, 3 estendido. */
    static final class Pistao extends Block {
        final boolean cola;
        Pistao(String k, String n, boolean c) { super(k, n); cola = c; forma(Shapes.PISTAO).vazado(OPACO).orient(O_FRENTE6).d(1.5f).f(Tool.PICARETA, 0); opacidade = 15; }
        @Override public int face(int m, int d) { return super.face(m & 7, d); } @Override public int giro(int m, int d) { return super.giro(m & 7, d); }
        @Override public boolean conduz() { return false; }
        private boolean ligado(World w, int x, int y, int z, int f) { for (int d = 0; d < 6; d++) if (d != f && w.sinalDe(x, y, z, d) > 0) return true; return false; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (ligado(w, x, y, z, m & 7) != ((m & 8) != 0)) w.agendar(x, y, z, 1); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { vizinho(w, x, y, z, m); }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) {
            int f = m & 7, X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; boolean l = ligado(w, x, y, z, f), e = (m & 8) != 0; Block cab = Blocks.get("cabeca_pistao");
            if (l && !e) { if (!mover(w, X, Y, Z, f, x, y, z)) return; w.porMeta(x, y, z, m | 8); w.por(X, Y, Z, cab.id, f | (cola ? 8 : 0), false); w.som(Som.PISTAO, x + 0.5, y + 0.5, z + 0.5, 0.5f, 0.9f + r.nextFloat() * 0.2f); avisarLonge(w, x, y, z); avisarLonge(w, X, Y, Z); }
            else if (!l && e) { w.porMeta(x, y, z, f); if (w.bloco(X, Y, Z) == cab) w.por(X, Y, Z, 0, 0, false); if (cola) { int a = X + Dir.X[f], b = Y + Dir.Y[f], c = Z + Dir.Z[f]; Block k = w.bloco(a, b, c); if (!k.ar() && !k.liquido && !k.substituivel && !k.planta) mover(w, a, b, c, Dir.opp(f), x, y, z); } w.som(Som.PISTAO_VOLTA, x + 0.5, y + 0.5, z + 0.5, 0.5f, 0.9f + r.nextFloat() * 0.2f); avisarLonge(w, x, y, z); avisarLonge(w, X, Y, Z); }
        }
        @Override public void removido(World w, int x, int y, int z, int m) { int f = m & 7; if ((m & 8) != 0 && w.bloco(x + Dir.X[f], y + Dir.Y[f], z + Dir.Z[f]).key.equals("cabeca_pistao")) w.ar(x + Dir.X[f], y + Dir.Y[f], z + Dir.Z[f]); }
        @Override public boolean empurravel() { return true; }
    }
    static final class Cabeca extends Block {
        Cabeca() { super("cabeca_pistao", "Cabeça de Pistão"); forma(Shapes.CABECA).vazado(OPACO).d(1.5f).fam("oculto").solta(""); }
        @Override public void removido(World w, int x, int y, int z, int m) { int f = Dir.opp(m & 7), X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; if (w.bloco(X, Y, Z) instanceof Pistao && (w.meta(X, Y, Z) & 8) != 0 && (w.meta(X, Y, Z) & 7) == (m & 7)) w.quebrar(X, Y, Z, true); }
        @Override public boolean empurravel() { return false; }
    }
    private static boolean gruda(Block b) { return b.key.equals("bloco_gosma") || b.key.equals("bloco_mel"); }
    private static boolean fragil(Block b) { return b.ar() || b.liquido || b.substituivel || b.planta || !b.solido && b.dureza >= 0 && b.dureza <= 0.5f; }
    /** Move o bloco em (x,y,z) — e tudo que ele empurra ou gruda — uma casa na direção d. */
    public static boolean mover(World w, int x, int y, int z, int d, int bx, int by, int bz) {
        if (fragil(w.bloco(x, y, z))) { if (!w.bloco(x, y, z).ar() && !w.bloco(x, y, z).liquido) w.quebrar(x, y, z, true); empurrarSeres(w, x, y, z, d); return true; }
        ArrayList<int[]> l = new ArrayList<int[]>(); HashSet<Long> v = new HashSet<Long>(); l.add(new int[]{x, y, z}); v.add(Mth.key(x, y, z)); ArrayList<int[]> quebra = new ArrayList<int[]>();
        for (int i = 0; i < l.size(); i++) {
            int[] p = l.get(i); Block b = w.bloco(p[0], p[1], p[2]); if (l.size() > 16 || !b.empurravel() || w.be(p[0], p[1], p[2]) != null || b instanceof Pistao && (w.meta(p[0], p[1], p[2]) & 8) != 0 || b == Blocks.OBSIDIANA) return false;
            int X = p[0] + Dir.X[d], Y = p[1] + Dir.Y[d], Z = p[2] + Dir.Z[d]; if (Y < 1 || Y > 254 || !w.carregado(X, Z)) return false; if (X == bx && Y == by && Z == bz) return false; Block f = w.bloco(X, Y, Z);
            if (!v.contains(Mth.key(X, Y, Z))) { if (fragil(f)) { if (!f.ar()) quebra.add(new int[]{X, Y, Z}); } else { v.add(Mth.key(X, Y, Z)); l.add(new int[]{X, Y, Z}); } }
            if (gruda(b)) for (int e = 0; e < 6; e++) { if (e == d) continue; X = p[0] + Dir.X[e]; Y = p[1] + Dir.Y[e]; Z = p[2] + Dir.Z[e]; if (X == bx && Y == by && Z == bz || v.contains(Mth.key(X, Y, Z))) continue; Block g = w.bloco(X, Y, Z); if (fragil(g) || gruda(g) && g != b || !g.empurravel() || w.be(X, Y, Z) != null || g instanceof Cabeca || g instanceof Pistao && (w.meta(X, Y, Z) & 8) != 0) continue; v.add(Mth.key(X, Y, Z)); l.add(new int[]{X, Y, Z}); }
        }
        for (int[] q : quebra) if (!w.bloco(q[0], q[1], q[2]).liquido) w.quebrar(q[0], q[1], q[2], true);
        final int D = d; java.util.Collections.sort(l, (a, b) -> (b[0] * Dir.X[D] + b[1] * Dir.Y[D] + b[2] * Dir.Z[D]) - (a[0] * Dir.X[D] + a[1] * Dir.Y[D] + a[2] * Dir.Z[D]));
        for (int[] p : l) empurrarSeres(w, p[0] + Dir.X[d], p[1] + Dir.Y[d], p[2] + Dir.Z[d], d);
        int[][] est = new int[l.size()][]; for (int i = 0; i < est.length; i++) { int[] p = l.get(i); est[i] = new int[]{w.id(p[0], p[1], p[2]), w.meta(p[0], p[1], p[2])}; }
        for (int i = 0; i < est.length; i++) { int[] p = l.get(i); w.por(p[0] + Dir.X[d], p[1] + Dir.Y[d], p[2] + Dir.Z[d], est[i][0], est[i][1], false); boolean fica = false; for (int[] q : l) if (q[0] + Dir.X[d] == p[0] && q[1] + Dir.Y[d] == p[1] && q[2] + Dir.Z[d] == p[2]) fica = true; if (!fica) w.por(p[0], p[1], p[2], 0, 0, false); }
        for (int[] p : l) { w.avisarVizinhos(p[0], p[1], p[2]); w.avisar(p[0] + Dir.X[d], p[1] + Dir.Y[d], p[2] + Dir.Z[d]); avisarLonge(w, p[0] + Dir.X[d], p[1] + Dir.Y[d], p[2] + Dir.Z[d]); }
        return true;
    }
    private static void empurrarSeres(World w, int x, int y, int z, int d) { for (Entity e : w.naCaixa(x + 0.01, y + 0.01, z + 0.01, x + 0.99, y + 0.99, z + 0.99, null)) { if (e instanceof Player && ((Player) e).espectador()) continue; double q = d == 0 ? e.y + e.alt - y : d == 1 ? y + 1 - e.y : d == 2 ? e.z + e.larg / 2 - z : d == 3 ? z + 1 - e.z + e.larg / 2 : d == 4 ? e.x + e.larg / 2 - x : x + 1 - e.x + e.larg / 2; w.teleportar(e, e.x + Dir.X[d] * q, e.y + Dir.Y[d] * q, e.z + Dir.Z[d] * q); if (d == 1) e.vy = Math.max(e.vy, 0.3); } }

    // ------------------------------------------------------------------ observador, lâmpada, explosivos
    /** Bits 0-2 para onde olha, 3 pulso. */
    static final class Observador extends Block {
        Observador() { super("observador", "Observador"); orient(O_FRENTE6).d(3).f(Tool.PICARETA, 1); }
        @Override public int face(int m, int d) { return super.face(m & 7, d); } @Override public int giro(int m, int d) { return super.giro(m & 7, d); }
        @Override public BlockEntity novaEntidade() { return new ObservadorBE(); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 && lado == Dir.opp(m & 7) ? 15 : 0; }
        @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return sinal(w, x, y, z, m, lado); }
        @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return lado == Dir.opp(m & 7); }
        @Override public boolean conduz() { return false; }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return p == null ? 2 : Dir.fromLook(p.yaw, p.pitch); }
    }
    static final class ObservadorBE extends BlockEntity {
        int visto = -1, t;
        @Override public boolean ativa() { return true; }
        @Override public void tick() { int m = meta(), f = m & 7, X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; if (!w.carregado(X, Z)) return; int v = w.id(X, Y, Z) | w.meta(X, Y, Z) << 16; if (t > 0 && --t == 0) { w.porMeta(x, y, z, m & 7); avisarLonge(w, x, y, z); return; } if (visto == -1) { visto = v; return; } if (v != visto) { visto = v; if (t == 0) { t = 3; w.porMeta(x, y, z, m | 8); avisarLonge(w, x, y, z); } } }
        @Override public void salvar(Data d) { d.put("v", visto); } @Override public void carregar(Data d) { visto = d.i("v", -1); if ((meta() & 8) != 0) t = 2; }
    }
    static final class Lampada extends Block {
        Lampada() { super("lampada_rubrita", "Lâmpada de Rubrita"); d(0.4f).som(Mat.VIDRO); }
        @Override public int luz(int m) { return m != 0 ? 15 << 8 | 12 << 4 | 7 : 0; } @Override public int face(int m, int d) { return m != 0 ? estagios[0] : tex[0]; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { boolean l = w.ligado(x, y, z); if (l && m == 0) w.porMeta(x, y, z, 1); else if (!l && m != 0) w.agendar(x, y, z, 4); }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if (m != 0 && !w.ligado(x, y, z)) w.porMeta(x, y, z, 0); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { vizinho(w, x, y, z, m); }
    }
    static final class Tnt extends Block {
        final float forca;
        Tnt(String k, String n, float f) { super(k, n); forca = f; d(0).som(Mat.GRAMA); inflamavel = true; }
        /** meta 1 = detonado por outra explosão (pavio curto). */
        @Override public void explodido(World w, int x, int y, int z, int m) { if (w.cliente) return; TntEnt t = new TntEnt(); t.id = id; t.forca = forca; t.pavio = m == 1 ? 10 + w.rng.nextInt(20) : forca > 9 ? 160 : 80; t.pos(x + 0.5, y, z + 0.5); t.vy = 0.16; w.nascer(t); w.som(Som.TNT, x + 0.5, y + 0.5, z + 0.5, 1, 1); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (w.ligado(x, y, z)) { w.ar(x, y, z); explodido(w, x, y, z, 0); } }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { vizinho(w, x, y, z, m); }
    }

    // ------------------------------------------------------------------ ejetor, liberador, funil
    /** Bits 0-2 frente, 3 energizado. */
    static final class Ejetor extends Block {
        final boolean atira;
        Ejetor(String k, String n, boolean a) { super(k, n); atira = a; orient(O_FRENTE6).d(3.5f).f(Tool.PICARETA, 1); }
        @Override public int face(int m, int d) { return super.face(m & 7, d); } @Override public int giro(int m, int d) { return super.giro(m & 7, d); }
        @Override public BlockEntity novaEntidade() { return new CaixaBE(9, 3, 3); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { return abrir(w, x, y, z, p); }
        @Override public int leitura(World w, int x, int y, int z, int m) { BlockEntity e = w.be(x, y, z); return e == null ? 0 : e.inv().cheio(); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { boolean l = w.ligado(x, y, z); if (l != ((m & 8) != 0)) { w.porMeta(x, y, z, m & 7 | (l ? 8 : 0)); if (l) w.agendar(x, y, z, 4); } }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) {
            BlockEntity e = w.be(x, y, z); if (e == null) return; Inv v = e.inv(); int n = 0, k = -1; for (int i = 0; i < 9; i++) if (v.get(i) != null && r.nextInt(++n) == 0) k = i; if (k < 0) { w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1.2f); return; }
            int f = m & 7; ItemStack s = v.get(k); if (!atira) { BlockEntity a = w.be(x + Dir.X[f], y + Dir.Y[f], z + Dir.Z[f]); if (a != null && a.inv() != null) { ItemStack um = s.copy(1); if (inserir(a, um, Dir.opp(f)) == null) { s.n--; v.set(k, s); } return; } }
            w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1); if (!atira || !disparar(w, x, y, z, f, v, k)) { ItemStack um = s.tirar(1); v.set(k, s); cuspir(w, x, y, z, f, um); } e.marcar();
        }
    }
    static void cuspir(World w, int x, int y, int z, int f, ItemStack s) { ItemEnt i = new ItemEnt(s); i.pos(x + 0.5 + Dir.X[f] * 0.75, y + 0.4 + Dir.Y[f] * 0.75, z + 0.5 + Dir.Z[f] * 0.75); i.vx = Dir.X[f] * 0.25 + w.rng.gauss() * 0.02; i.vy = 0.12 + Dir.Y[f] * 0.2; i.vz = Dir.Z[f] * 0.25 + w.rng.gauss() * 0.02; w.nascer(i); w.fx(Fxs.FUMACA, x + 0.5 + Dir.X[f] * 0.6, y + 0.5 + Dir.Y[f] * 0.6, z + 0.5 + Dir.Z[f] * 0.6, 4, 0.1f, 0.03f, 0); }
    /** Usa o item como um jogador usaria; false = só cospe. */
    private static boolean disparar(World w, int x, int y, int z, int f, Inv v, int k) {
        ItemStack s = v.get(k); String q = s.item.key; int X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; Block b = w.bloco(X, Y, Z); int t = q.startsWith("flecha") ? Projetil.FLECHA : q.equals("bola_neve") ? Projetil.NEVE : q.equals("ovo") ? Projetil.OVO : q.equals("pocao_arremesso") ? Projetil.POCAO : q.equals("carga_fogo") ? Projetil.FOGO : -1;
        if (t >= 0) { Projetil p = new Projetil(); p.qual = t; p.st = s.copy(1); p.w = w; p.dano = 2; p.pegavel = t == Projetil.FLECHA; p.pos(x + 0.5 + Dir.X[f] * 0.8, y + 0.5 + Dir.Y[f] * 0.8, z + 0.5 + Dir.Z[f] * 0.8); p.para(Dir.X[f], Dir.Y[f] + 0.1, Dir.Z[f], 1.2f, 4); w.nascer(p); w.som(Som.ARCO, x + 0.5, y + 0.5, z + 0.5, 0.8f, 1.2f); s.n--; v.set(k, s); return true; }
        if (q.startsWith("foguete_") && com.triolevelup.sementerra.item.Fogos.forma(q) >= 0) { Projetil.foguete(w, X + 0.5, Y + 0.3, Z + 0.5, com.triolevelup.sementerra.item.Fogos.forma(q), w.rng); s.n--; v.set(k, s); return true; }
        if (q.equals("tnt") || q.startsWith("tnt_")) { if (!b.ar()) return false; Blocks.get(q).explodido(w, X, Y, Z, 0); s.n--; v.set(k, s); return true; }
        if (q.equals("balde") && b.liquido && (w.meta(X, Y, Z) & 15) == 0) { ItemStack c = ItemStack.of("balde_" + b.key); w.ar(X, Y, Z); if (s.n == 1) v.set(k, c); else { s.n--; v.set(k, s); ItemStack r = v.add(c); if (r != null) cuspir(w, x, y, z, f, r); } return true; }
        if (q.startsWith("balde_") && Blocks.achar(q.substring(6)) != null && (b.ar() || b.substituivel)) { w.por(X, Y, Z, Blocks.get(q.substring(6)), 0); w.agendar(X, Y, Z, 5); v.set(k, ItemStack.of("balde")); return true; }
        if (q.equals("farinha_osso")) { if (b.adubar(w, X, Y, Z, w.meta(X, Y, Z), w.rng)) { s.n--; v.set(k, s); w.fx(Fxs.FELIZ, X + 0.5, Y + 0.5, Z + 0.5, 8, 0.4f, 0.02f, 0); } return true; }
        if (q.equals("isqueiro")) { if (b.ar()) { w.por(X, Y, Z, Blocks.FOGO, 0); Blocks.FOGO.colocado(w, X, Y, Z, 0, null, s); } else if (b instanceof Tnt) { w.ar(X, Y, Z); b.explodido(w, X, Y, Z, 0); } if (s.gastar(1)) v.set(k, null); return true; }
        if (q.startsWith("ovo_") && Species.achar(q.substring(4)) != null) { Mob m = Species.criar(q.substring(4)); m.pos(X + 0.5, Y, Z + 0.5); w.nascer(m); s.n--; v.set(k, s); return true; }
        if (s.item.vestir >= 0) for (Entity e : w.naCaixa(X, Y, Z, X + 1, Y + 1, Z + 1, null)) if (e instanceof Player) { Player p = (Player) e; int a = s.item.vestir; if (a < 4 && p.armadura[a] == null) { p.armadura[a] = s.copy(1); s.n--; v.set(k, s); return true; } }
        return false;
    }
    static boolean abrir(World w, int x, int y, int z, Player p) { BlockEntity e = w.be(x, y, z); if (e == null) return false; Menu q = e.menu(p); if (q == null) return false; q.be = e; q.tick(); p.abrir(q); return true; }
    /** Guarda no inventário da máquina respeitando o lado; devolve a sobra. */
    public static ItemStack inserir(BlockEntity a, ItemStack s, int lado) { Inv i = a.inv(); if (i == null || s == null) return s; int[] fx = a.faixa(lado); ItemStack r = fx == null ? i.add(s) : i.add(s, fx[0], fx[1]); a.marcar(); return r; }
    /** Retira até n unidades de algum item permitido. */
    public static ItemStack extrair(BlockEntity a, int n) { Inv i = a.inv(); if (i == null) return null; for (int k = 0; k < i.size(); k++) { ItemStack s = i.get(k); if (s != null && i.extrai(k)) { ItemStack r = s.tirar(Math.min(n, s.n)); i.set(k, s); a.marcar(); return r; } } return null; }

    /** Caixa simples com menu em grade. */
    public static class CaixaBE extends BlockEntity {
        public final Inv inv; final int c, l;
        public CaixaBE(int n, int c, int l) { inv = new Inv(n); this.c = c; this.l = l; }
        @Override public Inv inv() { return inv; }
        @Override public Menu menu(Player p) { Menu m = new Menu(p) { { grade(inv, 0, c, l, 88 - c * 9 + 1, l == 1 ? 35 : 17); jogador(8, 84); } }; m.titulo = bloco.nome; return m; }
        @Override public void salvar(Data d) { inv.salvar(d, "i"); } @Override public void carregar(Data d) { inv.ler(d, "i"); }
    }
    /** Bits 0-2 saída (nunca para cima), 3 travado por sinal. */
    static final class Funil extends Block {
        Funil() { super("funil", "Funil"); d(3).f(Tool.PICARETA, 1).som(Mat.METAL); orient(O_NADA); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { int d = Dir.opp(f); return d == 1 ? 0 : d; }
        @Override public BlockEntity novaEntidade() { return new FunilBE(); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { return abrir(w, x, y, z, p); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { boolean l = w.ligado(x, y, z); if (l != ((m & 8) != 0)) w.porMeta(x, y, z, m & 7 | (l ? 8 : 0)); }
        @Override public int leitura(World w, int x, int y, int z, int m) { BlockEntity e = w.be(x, y, z); return e == null ? 0 : e.inv().cheio(); }
    }
    static final class FunilBE extends CaixaBE {
        int t; FunilBE() { super(5, 5, 1); }
        @Override public boolean ativa() { return true; }
        @Override public void tick() {
            if (--t > 0) return; t = 8; int m = meta(); if ((m & 8) != 0) return; int f = m & 7; boolean fez = false; BlockEntity a = w.be(x + Dir.X[f], y + Dir.Y[f], z + Dir.Z[f]);
            if (a != null && a.inv() != null) for (int i = 0; i < 5; i++) { ItemStack s = inv.get(i); if (s == null) continue; if (inserir(a, s.copy(1), Dir.opp(f)) == null) { s.n--; inv.set(i, s); fez = true; break; } }
            BlockEntity c = w.be(x, y + 1, z);
            if (c != null && c.inv() != null) { Inv ci = c.inv(); for (int i = 0; i < ci.size(); i++) { ItemStack s = ci.get(i); if (s == null || !ci.extrai(i)) continue; if (inv.add(s.copy(1)) == null) { s.n--; ci.set(i, s); c.marcar(); fez = true; break; } } }
            else for (Entity e : w.naCaixa(x, y + 0.6, z, x + 1, y + 2, z + 1, null)) if (e instanceof ItemEnt && !e.morta) { ItemEnt i = (ItemEnt) e; int n = i.st.n; ItemStack r = inv.add(i.st); if (r == null) i.morta = true; else { i.st = r; w.evento(i, 20, r.n); } if (r == null || r.n < n) { fez = true; break; } }
            if (fez) marcar(); else t = 4;
        }
        @Override public void salvar(Data d) { super.salvar(d); d.put("t", t); }
    }

    // ------------------------------------------------------------------ sensores e aparelhos
    /** Sensor de luz: bits 0-3 força, 4 invertido. */
    static final class SensorLuz extends Block {
        SensorLuz() { super("sensor_luz", "Sensor de Luz"); forma(new Shapes.Altura(6)).vazado(OPACO).d(0.2f).f(Tool.MACHADO, 0).som(Mat.MADEIRA); }
        @Override public int face(int m, int d) { return d == 1 && (m & 16) != 0 ? estagios[0] : tex[d]; }
        @Override public BlockEntity novaEntidade() { return new SondaBE(); } @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { w.porMeta(x, y, z, m ^ 16); return true; }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return m & 15; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
    }
    /** Sensor de movimento: bit 0 ativo, bits 1-3 filtro. */
    static final class SensorMov extends Block {
        static final String[] F = {"Tudo", "Jogadores", "Criaturas", "Monstros", "Itens"};
        SensorMov() { super("sensor_movimento", "Sensor de Movimento"); d(1.5f).f(Tool.PICARETA, 0); }
        @Override public BlockEntity novaEntidade() { return new SondaBE(); } @Override public boolean interativo() { return true; }
        @Override public int face(int m, int d) { return d > 1 && (m & 1) != 0 ? estagios[0] : tex[d]; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { int k = ((m >> 1) + 1) % 5; w.porMeta(x, y, z, m & 1 | k << 1); p.msg("Detecta: " + F[k]); return true; }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return (m & 1) * 15; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; } @Override public boolean conduz() { return false; }
    }
    /** Sensor de clima: 0 limpo, 7 chuva, 15 tempestade. */
    static final class SensorClima extends Block {
        SensorClima() { super("sensor_clima", "Sensor de Clima"); forma(new Shapes.Altura(6)).vazado(OPACO).d(0.2f).f(Tool.PICARETA, 0).som(Mat.METAL); }
        @Override public BlockEntity novaEntidade() { return new SondaBE(); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return m & 15; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
    }
    static final class SondaBE extends BlockEntity {
        @Override public boolean ativa() { return true; }
        @Override public void tick() {
            if ((w.tempo + x * 3 + z) % 10 != 0) return; int m = meta(), n = m;
            if (bloco instanceof SensorLuz) { int l = Math.max((int) (w.ceu(x, y + 1, z) * w.sol()), 0); if (w.sol() <= 0.1f) l = 0; if ((m & 16) != 0) l = 15 - l; n = m & 16 | l; }
            else if (bloco instanceof SensorClima) n = w.trovao > 0.5f ? 15 : w.chuva > 0.2f ? 7 : 0;
            else { int k = m >> 1 & 7; boolean a = false; for (Entity e : w.perto(x + 0.5, y + 0.5, z + 0.5, 8, null)) { if (e instanceof Player ? k < 2 && !((Player) e).espectador() : e instanceof Mob ? k == 0 || k == 2 || k == 3 && ((Mob) e).indole == Species.HOSTIL : e instanceof ItemEnt && (k == 0 || k == 4)) { a = true; break; } } n = m & ~1 | (a ? 1 : 0); }
            if (n != m) { w.porMeta(x, y, z, n); avisarLonge(w, x, y, z); }
        }
    }
    /** Alvo: flechas geram sinal conforme a pontaria. */
    static final class Alvo extends Block implements Projetil.Alvo {
        Alvo() { super("alvo", "Alvo"); d(0.5f).f(Tool.ENXADA, 0).som(Mat.GRAMA); }
        @Override public void atingido(World w, int x, int y, int z, World.Raio r, Projetil p) { double a = r.px - x - 0.5, b = r.py - y - 0.5, c = r.pz - z - 0.5, d = r.face < 2 ? Math.max(Math.abs(a), Math.abs(c)) : r.face < 4 ? Math.max(Math.abs(a), Math.abs(b)) : Math.max(Math.abs(b), Math.abs(c)); int s = Mth.clamp((int) Math.round(15 * (1 - d * 2)) + 1, 1, 15); w.porMeta(x, y, z, s); avisarLonge(w, x, y, z); w.agendar(x, y, z, 20); if (s == 15 && p.autor instanceof Player) { ((Player) p.autor).msg("Na mosca!"); w.som(Som.LEVELUP, x, y, z, 0.5f, 1.5f); } }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if (m != 0) { w.porMeta(x, y, z, 0); avisarLonge(w, x, y, z); } }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return m; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
    }
    /** Bits 0-4 altura da nota, 5 energizado. O instrumento depende do bloco de baixo. */
    static final class Nota extends Block {
        Nota() { super("bloco_nota", "Bloco Musical"); d(0.8f).f(Tool.MACHADO, 0).som(Mat.MADEIRA); } @Override public boolean interativo() { return true; }
        void tocar(World w, int x, int y, int z, int m) { if (!w.bloco(x, y + 1, z).ar() && w.bloco(x, y + 1, z).solido) return; int n = m & 31; Block b = w.bloco(x, y - 1, z); int i = b.som == Mat.MADEIRA ? 1 : b.som == Mat.VIDRO || b.som == Mat.CRISTAL ? 2 : b.som == Mat.METAL ? 3 : b.som == Mat.AREIA || b.som == Mat.CASCALHO ? 4 : b.som == Mat.LA ? 5 : b.som == Mat.PEDRA ? 6 : 0; w.som(Som.NOTA, x + 0.5, y + 0.5, z + 0.5, 2 + i, (float) Math.pow(2, (n - 12) / 12.0)); w.fx(Fxs.NOTA, x + 0.5, y + 1.2, z + 0.5, 1, 0.05f, 0.05f, n); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { int n = ((m & 31) + 1) % 25; w.porMeta(x, y, z, m & 32 | n); tocar(w, x, y, z, n); return true; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { boolean l = w.ligado(x, y, z); if (l != ((m & 32) != 0)) { w.porMeta(x, y, z, m & 31 | (l ? 32 : 0)); if (l) tocar(w, x, y, z, m); } }
    }
    /** Transmissor (bit 0 ligado, bits 1-4 canal) e receptor sem fio. */
    static final class SemFio extends Block {
        final boolean tx;
        SemFio(String k, String n, boolean t) { super(k, n); tx = t; d(2).f(Tool.PICARETA, 0).som(Mat.METAL); } @Override public boolean interativo() { return true; } @Override public boolean conduz() { return false; }
        @Override public int face(int m, int d) { return d > 1 && (m & 1) != 0 ? estagios[0] : tex[d]; }
        @Override public BlockEntity novaEntidade() { return new SemFioBE(); }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float hx, float hy, float hz) { if (p.naMao() != null && p.naMao().item.key.equals("controle")) return false; int c = (m >> 1) + 1 & 15; w.porMeta(x, y, z, m & 1 | c << 1); p.msg("Canal " + (c + 1)); propagar(w); return true; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (!tx) return; boolean l = w.ligado(x, y, z); if (l != ((m & 1) != 0)) { w.porMeta(x, y, z, m & ~1 | (l ? 1 : 0)); propagar(w); } }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return tx ? 0 : (m & 1) * 15; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
        @Override public void removido(World w, int x, int y, int z, int m) { if ((m & 1) != 0) avisarLonge(w, x, y, z); }
        @SuppressWarnings("unchecked") static List<SemFioBE> lista(World w) { List<SemFioBE> l = (List<SemFioBE>) w.sistemas.get("semfio"); if (l == null) w.sistemas.put("semfio", l = new ArrayList<SemFioBE>()); return l; }
        static void propagar(World w) { boolean[] on = new boolean[16], tem = new boolean[16]; List<SemFioBE> l = new ArrayList<SemFioBE>(lista(w)); for (SemFioBE e : l) if (((SemFio) e.bloco).tx) { int m = e.meta(); tem[m >> 1 & 15] = true; on[m >> 1 & 15] |= (m & 1) != 0; } for (SemFioBE e : l) if (!((SemFio) e.bloco).tx) { int m = e.meta(), c = m >> 1 & 15; if (tem[c] && on[c] != ((m & 1) != 0)) { w.porMeta(e.x, e.y, e.z, m & ~1 | (on[c] ? 1 : 0)); avisarLonge(w, e.x, e.y, e.z); } } }
    }
    static final class SemFioBE extends BlockEntity { @Override public void iniciar() { if (!w.cliente) SemFio.lista(w).add(this); } @Override public void sair(boolean q) { if (!w.cliente) { SemFio.lista(w).remove(this); if (q && ((SemFio) bloco).tx) SemFio.propagar(w); } } }
    /** Mostra a força do sinal (0 a 15) em um visor. */
    static final class Mostrador extends Block {
        Mostrador() { super("mostrador", "Mostrador Digital"); d(1).f(Tool.PICARETA, 0).som(Mat.METAL); orient(O_NADA); }
        @Override public int face(int m, int d) { return d > 1 ? estagios[m & 15] : tex[d]; } @Override public int luz(int m) { return m > 0 ? 4 << 8 | 1 << 4 : 0; } @Override public boolean conduz() { return false; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { int s = w.sinalEm(x, y, z); if (s != m) w.porMeta(x, y, z, s); } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
    }
    static final class Sirene extends Block {
        Sirene() { super("sirene", "Sirene"); d(1).f(Tool.PICARETA, 0).som(Mat.METAL); } @Override public int luz(int m) { return m != 0 ? 14 << 8 | 3 << 4 | 1 : 0; } @Override public int face(int m, int d) { return d > 1 && m != 0 ? estagios[0] : tex[d]; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { boolean l = w.ligado(x, y, z); if (l != (m != 0)) { w.porMeta(x, y, z, l ? 1 : 0); if (l) w.agendar(x, y, z, 1); } }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if (m == 0) return; w.som(Som.SINO, x + 0.5, y + 0.5, z + 0.5, 2, w.tempo / 10 % 2 == 0 ? 1.8f : 1.4f); w.agendar(x, y, z, 10); }
    }

    // ------------------------------------------------------------------ trilhos
    /** tipo 0 comum, 1 elétrico, 2 detector, 3 ativador. */
    static final class Trilho extends Block {
        final int tipo;
        Trilho(String k, String n, int t) { super(k, n); tipo = t; forma(Shapes.TRILHO).vazado(RECORTE).semColisao().d(0.7f).f(Tool.PICARETA, 0).som(Mat.METAL); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int m) { return w.apoio(x, y - 1, z, 1); }
        private static int[][] pontas(int f) { return com.triolevelup.sementerra.entity.Carrinho.saida(Math.min(9, f & 15)); }
        private static boolean eh(World w, int x, int y, int z) { return w.bloco(x, y, z) instanceof Trilho; }
        /** Altura do trilho vizinho na direção d (ou -99). */
        private static int alt(World w, int x, int y, int z, int d) { int X = x + Dir.X[d], Z = z + Dir.Z[d]; return eh(w, X, y, Z) ? y : eh(w, X, y + 1, Z) ? y + 1 : eh(w, X, y - 1, Z) ? y - 1 : -99; }
        private static boolean aponta(World w, int x, int y, int z, int tx, int tz) { for (int[] p : pontas(w.meta(x, y, z))) if (x + p[0] == tx && z + p[1] == tz) return true; return false; }
        private static int ligacoes(World w, int x, int y, int z, int menosX, int menosZ) { int n = 0; for (int i = 0; i < 4; i++) { int d = Dir.H[i], X = x + Dir.X[d], Z = z + Dir.Z[d]; if (X == menosX && Z == menosZ) continue; int a = alt(w, x, y, z, d); if (a > -99 && aponta(w, x, y, z, X, Z) && aponta(w, X, a, Z, x, z)) n++; } return n; }
        private int forma(World w, int x, int y, int z, boolean[] l, int padrao) {
            boolean n = l[0], e = l[1], s = l[2], o = l[3]; int f = padrao; if (tipo == 0) { if (s && e && !n && !o) return 6; if (s && o && !n && !e) return 7; if (n && o && !s && !e) return 8; if (n && e && !s && !o) return 9; if ((n || s) && (e || o)) { if (s && e) return 6; if (s && o) return 7; if (n && o) return 8; return 9; } }
            if (n || s) f = 0; else if (e || o) f = 1; if (f == 0) { if (n && alt(w, x, y, z, 2) == y + 1) f = 4; else if (s && alt(w, x, y, z, 3) == y + 1) f = 5; } else if (f == 1) { if (e && alt(w, x, y, z, 5) == y + 1) f = 2; else if (o && alt(w, x, y, z, 4) == y + 1) f = 3; } return f;
        }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return podeFicar(w, x, y, z, 0) ? p == null ? 0 : Dir.axis(Dir.fromYaw(p.yaw)) == 2 ? 1 : 0 : -1; }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack st) {
            boolean[] l = new boolean[4]; int n = 0; for (int i = 0; i < 4; i++) { int d = Dir.H[i], a = alt(w, x, y, z, d); if (a > -99 && (aponta(w, x + Dir.X[d], a, z + Dir.Z[d], x, z) || ligacoes(w, x + Dir.X[d], a, z + Dir.Z[d], x, z) < 2)) { l[i] = true; n++; } } if (n > 0) w.porMeta(x, y, z, forma(w, x, y, z, l, m & 15));
            for (int i = 0; i < 4; i++) if (l[i]) { int d = Dir.H[i], a = alt(w, x, y, z, d), X = x + Dir.X[d], Z = z + Dir.Z[d]; if (a == -99 || !aponta(w, x, y, z, X, Z)) continue; Trilho t = (Trilho) w.bloco(X, a, Z); boolean[] q = new boolean[4]; for (int k = 0; k < 4; k++) { int e = Dir.H[k], b = alt(w, X, a, Z, e); if (b > -99 && (X + Dir.X[e] == x && Z + Dir.Z[e] == z || aponta(w, X, a, Z, X + Dir.X[e], Z + Dir.Z[e]) && aponta(w, X + Dir.X[e], b, Z + Dir.Z[e], X, Z))) q[k] = true; } int v = w.meta(X, a, Z); w.porMeta(X, a, Z, v & 16 | t.forma(w, X, a, Z, q, v & 15)); }
            w.avisar(x, y, z);
        }
        private boolean energia(World w, int x, int y, int z, int prof, int vemX, int vemZ) { if (w.ligado(x, y, z)) return true; if (prof >= 8) return false; for (int[] p : pontas(w.meta(x, y, z))) { int X = x + p[0], Z = z + p[1]; if (X == vemX && Z == vemZ) continue; int Y = w.bloco(X, y + p[2], Z) == this ? y + p[2] : w.bloco(X, y + p[2] - 1, Z) == this ? y + p[2] - 1 : -99; if (Y > -99 && aponta(w, X, Y, Z, x, z) && energia(w, X, Y, Z, prof + 1, x, z)) return true; } return false; }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (!podeFicar(w, x, y, z, m)) { w.quebrar(x, y, z, true); return; } if (tipo == 1 || tipo == 3) { boolean e = energia(w, x, y, z, 0, 1 << 30, 0); if (e != ((m & 16) != 0)) { w.porMeta(x, y, z, m & 15 | (e ? 16 : 0)); for (int[] p : pontas(m)) for (int j = -1; j <= 1; j++) if (w.bloco(x + p[0], y + p[2] + j, z + p[1]) == this) w.avisar(x + p[0], y + p[2] + j, z + p[1]); } } }
        @Override public void tick(World w, int x, int y, int z, int m, Rng r) { if (tipo != 2) return; boolean a = false; for (Entity e : w.naCaixa(x, y, z, x + 1, y + 1, z + 1, null)) if (e.tipo() == Entity.CARRINHO) a = true; if (a != ((m & 16) != 0)) { w.porMeta(x, y, z, m & 15 | (a ? 16 : 0)); avisarLonge(w, x, y, z); } if (a) w.agendar(x, y, z, 8); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return tipo == 2 && (m & 16) != 0 ? 15 : 0; } @Override public int sinalForte(World w, int x, int y, int z, int m, int lado) { return lado == 0 ? sinal(w, x, y, z, m, lado) : 0; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return tipo != 0; }
    }

    // ------------------------------------------------------------------ registro
    static int t(String n, Painter p) { return Tiles.def(n, p); }
    static <T extends Block> T r(T b) { b.aba(Blocks.A_RUBRITA); return Blocks.reg(b); }
    private static int a(int c) { return 0xFF000000 | c; }
    private static void chapa(Block b, final int desenho) {
        final int[] pd = Pal.ramp(0xA8A8AC, 5, 0.12f); int lado = t("chapa_lado", c -> Paint.polido2(c, pd)); int[] v = new int[2];
        for (int on = 0; on < 2; on++) { final boolean q = on == 1; v[on] = t(b.key + (q ? "_on" : "_off"), c -> { Paint.polido2(c, pd); int k = a(q ? 0xFF3A2A : 0x6A1418), h = a(q ? 0xFFB0A0 : 0x8A2A2A); glifo(c, desenho, k, h); }); }
        b.tex(lado); b.tex[1] = v[0]; b.tex[3] = v[1]; b.tex[4] = t("pino_off", c -> pino(c, false)); b.tex[5] = t("pino_on", c -> pino(c, true)); r(b);
    }
    private static void pino(com.triolevelup.sementerra.tex.Canvas c, boolean on) { c.fill(0); for (int y = 6; y < 16; y++) { c.set(7, y, 0xFF8A6438); c.set(8, y, 0xFF6A4A28); } for (int y = 6; y < 8; y++) { c.set(7, y, a(on ? 0xFF6A50 : 0x7A1A1A)); c.set(8, y, a(on ? 0xFF3A24 : 0x5A1012)); } }
    /** Desenhos no topo das chapas; a saída fica no lado de cima da textura. */
    private static void glifo(com.triolevelup.sementerra.tex.Canvas c, int g, int k, int h) {
        switch (g) {
            case 0: c.line(7, 2, 7, 14, k); c.line(8, 2, 8, 14, k); for (int i = 0; i < 3; i++) { c.set(6 - i, 2 + i, k); c.set(9 + i, 2 + i, k); } break;
            case 1: c.rect(4, 11, 6, 13, k); c.rect(9, 11, 11, 13, k); c.line(5, 11, 7, 4, k); c.line(10, 11, 8, 4, k); c.rect(6, 2, 9, 4, h); break;
            case 2: for (int i = 0; i < 7; i++) c.line(7 - i / 2 - 1, 5 + i, 8 + i / 2 + 1, 5 + i, k); c.disc(7.5f, 3, 1.3f, h); break; // não
            case 3: c.rect(3, 7, 12, 12, k); c.disc(7.5f, 7, 4.4f, k); c.rect(7, 1, 8, 3, h); break; // e
            case 4: for (int i = 0; i < 9; i++) { int l = Math.min(5, i); c.line(7 - l, 3 + i, 8 + l, 3 + i, k); } c.rect(6, 11, 9, 12, 0); for (int x = 6; x < 10; x++) { c.set(x, 11, a(0xA8A8AC)); c.set(x, 12, a(0xA8A8AC)); } c.rect(7, 1, 8, 2, h); break; // ou
            case 5: glifo(c, 4, k, h); c.line(3, 14, 12, 14, k); break; // xou
            case 6: glifo(c, 3, k, h); c.disc(7.5f, 2, 1.5f, h); break; case 7: glifo(c, 4, k, h); c.disc(7.5f, 1.8f, 1.5f, h); break;
            case 8: c.frame(3, 4, 12, 11, k); c.line(5, 6, 5, 9, h); c.line(10, 6, 10, 9, h); c.line(6, 7, 9, 7, k); c.line(6, 8, 9, 8, k); break; // trava
            case 9: c.disc(7.5f, 7.5f, 5, k); c.rect(5, 6, 10, 9, h); c.rect(5, 6, 7, 9, k); break; // alterna
            case 10: c.line(2, 11, 5, 11, k); c.line(5, 4, 5, 11, k); c.line(5, 4, 9, 4, k); c.line(9, 4, 9, 11, k); c.line(9, 11, 13, 11, k); break; // pulso
            case 11: c.disc(7.5f, 7.5f, 5.6f, k); c.disc(7.5f, 7.5f, 4.3f, a(0xE8E4D8)); c.line(7, 7, 7, 4, k); c.line(7, 7, 10, 9, h); break; // relógio
            case 12: for (int i = 0; i < 4; i++) c.line(4 + i * 2, 5, 4 + i * 2, 11, k); c.line(3, 10, 11, 6, h); break; // contador
            default: c.frame(3, 3, 12, 12, k); c.rect(5, 5, 6, 6, h); c.rect(9, 9, 10, 10, h); c.rect(7, 7, 8, 8, k); c.rect(9, 5, 10, 6, k); c.rect(5, 9, 6, 10, k); // sorte
        }
    }

    static void registrar() {
        final int[] ro = Pal.ramp(0x85868A, 6, 0.2f), md = Pal.ramp(0xB08A54, 5, 0.2f);
        Fio fi = new Fio(); fi.tex(t("fio_reto", c -> { for (int y = 0; y < 16; y++) for (int x = 6; x < 10; x++) if (x > 6 && x < 9 || c.r.chance(0.35f)) { int k = 190 + c.r.nextInt(66); c.set(x, y, 0xFF000000 | k << 16 | k << 8 | k); } })); fi.tex[0] = t("fio_ponto", c -> { for (int y = 4; y < 12; y++) for (int x = 4; x < 12; x++) if (Mth.sq(x - 7.5f) + Mth.sq(y - 7.5f) < 13 + c.r.nextInt(5)) { int k = 190 + c.r.nextInt(66); c.set(x, y, 0xFF000000 | k << 16 | k << 8 | k); } }); Blocks.reg(fi);
        TochaR to = new TochaR(); to.tex(t("tocha_rubrita", c -> { for (int y = 8; y < 16; y++) { c.set(7, y, 0xFF8A6438); c.set(8, y, 0xFF6A4A28); } c.set(7, 6, 0xFFFFC0A8); c.set(8, 6, 0xFFFF8A70); c.set(7, 7, 0xFFFF4A30); c.set(8, 7, 0xFFE02818); c.set(6, 6, 0xFFE02818); c.set(9, 6, 0xFFE02818); c.set(6, 7, 0xFFC01810); c.set(9, 7, 0xFFC01810); })).forma(Shapes.TOCHA).vazado(Block.RECORTE).semColisao().d(0).som(Mat.MADEIRA).luz(7, 2, 1); to.estagios = new int[]{t("tocha_rubrita_off", c -> { for (int y = 8; y < 16; y++) { c.set(7, y, 0xFF8A6438); c.set(8, y, 0xFF6A4A28); } for (int x = 6; x < 10; x++) for (int y = 6; y < 8; y++) c.set(x, y, 0xFF5A1816); })}; r(to);
        chapa(new Repetidor(), 0); chapa(new Comparador(), 1);
        Object[][] pl = {{"porta_nao", "Porta NÃO", 0, 2}, {"porta_e", "Porta E", 1, 3}, {"porta_ou", "Porta OU", 2, 4}, {"porta_xou", "Porta OU-Exclusivo", 3, 5}, {"porta_nao_e", "Porta NÃO-E", 4, 6}, {"porta_nao_ou", "Porta NÃO-OU", 5, 7}, {"trava_sr", "Trava Liga/Desliga", 6, 8}, {"alternador_sinal", "Alternador de Sinal", 7, 9}, {"pulsador", "Pulsador", 8, 10}, {"relogio_rubrita", "Relógio de Rubrita", 9, 11}, {"contador", "Contador", 10, 12}, {"sorteador", "Sorteador", 11, 13}};
        String[] dc = {"Inverte o sinal de trás", "Liga se os dois lados estiverem ligados", "Liga se qualquer lado estiver ligado", "Liga se só um lado estiver ligado", "Desliga só se os dois lados estiverem ligados", "Liga se nada estiver ligado", "Esquerda liga, direita desliga", "Cada pulso troca o estado", "Transforma sinal longo em pulso curto", "Pisca sozinho; toque para mudar o ritmo", "Conta pulsos de 0 a 15; os lados zeram", "Cada pulso sorteia ligado ou desligado"};
        for (int i = 0; i < pl.length; i++) { Porta p = new Porta((String) pl[i][0], (String) pl[i][1], (Integer) pl[i][2]); p.dica(dc[i]); chapa(p, (Integer) pl[i][3]); }
        r(new Alavanca()).tex(t("pedregulho", null)).d(0.5f).som(Mat.MADEIRA); Block al = Blocks.get("alavanca"); al.tex[2] = t("carvalho_tabuas", null); al.tex[3] = t("alavanca_on", c -> c.fill(0xFFE03A28));
        r(new Botao("botao_pedra", "Botão de Pedra", 20)).tex(t("pedra", null)).d(0.5f); r(new Placa("placa_pedra", "Placa de Pressão de Pedra", 1)).tex(t("pedra", null)).d(0.5f).f(Tool.PICARETA, 0).dica("Só criaturas e jogadores"); r(new Placa("placa_ouro", "Placa de Pressão de Ouro", 2)).tex(t("bloco_ouro", null)).d(0.5f).f(Tool.PICARETA, 0).som(Mat.METAL).dica("Sinal cresce com cada item"); r(new Placa("placa_ferro", "Placa de Pressão de Ferro", 3)).tex(t("bloco_ferro", null)).d(0.5f).f(Tool.PICARETA, 0).som(Mat.METAL).dica("Sinal cresce a cada 10 itens");
        Lampada la = r(new Lampada()); la.tex(t("lampada_r_off", c -> Paint.lampada(c, 0xE8A050, false))); la.estagios = new int[]{t("lampada_r_on", c -> Paint.lampada(c, 0xFFD070, true))};
        // pistões
        Painter lado = c -> { Paint.pedra(c, ro); c.rect(0, 0, 15, 3, 0xFFB08A54); for (int x = 0; x < 16; x++) { c.set(x, 0, a(Mth.shade(0xB08A54, 1.15f))); c.set(x, 3, a(Mth.shade(0xB08A54, 0.7f))); } c.frame(1, 6, 14, 14, 0xFF6A6C72); };
        for (int i = 0; i < 2; i++) { final boolean g = i == 1; Pistao p = new Pistao(g ? "pistao_grudento" : "pistao", g ? "Pistão Grudento" : "Pistão", g); int fr = t(g ? "pistao_face_g" : "pistao_face", c -> { Paint.tabuas(c, md); c.frame(0, 0, 15, 15, 0xFF8A6438); if (g) { c.disc(7.5f, 7.5f, 5, 0xFF6AB850); c.disc(6, 6, 2, 0xFF9AE07A); } }), tr = t("pistao_tras", c -> { Paint.pedra(c, ro); c.frame(1, 1, 14, 14, 0xFF6A6C72); c.rect(6, 6, 9, 9, 0xFF4A4C52); });
            // frente local = norte; lados com a madeira para a frente
            p.tex[2] = fr; p.tex[3] = tr; p.tex[0] = p.tex[1] = t("pistao_lado", lado); p.tex[4] = t("pistao_lado_e", c -> { lado.paint(c); girar(c, 3); }); p.tex[5] = t("pistao_lado_d", c -> { lado.paint(c); girar(c, 1); }); p.estagios = new int[]{t("pistao_dentro", c -> { Paint.pedra(c, ro); c.rect(5, 5, 10, 10, 0xFF3A3C42); })}; r(p); }
        Cabeca cb = new Cabeca(); cb.tex[0] = t("pistao_haste", c -> { c.fill(0xFFB0B6C0); for (int x = 0; x < 16; x += 4) c.line(x, 0, x, 15, 0xFF8A9098); }); cb.tex[1] = cb.tex[4] = cb.tex[5] = t("pistao_borda", c -> Paint.tabuas(c, md)); cb.tex[2] = t("pistao_face", null); cb.tex[3] = t("pistao_face_g", null); Blocks.reg(cb);
        // aparelhos em cubo
        Observador ob = new Observador(); ob.tex(t("obs_lado", c -> { Mach.casco(c, Mach.PEDRA); c.line(7, 2, 7, 13, 0xFF8A1E1E); c.line(8, 2, 8, 13, 0xFF6A1414); })); ob.tex[2] = t("obs_frente", c -> { Mach.face(c, Mach.PEDRA, "liso", 0); c.rect(3, 4, 5, 6, 0xFF2A2A2E); c.rect(10, 4, 12, 6, 0xFF2A2A2E); c.set(4, 5, 0xFFE8E8E8); c.set(11, 5, 0xFFE8E8E8); c.rect(5, 10, 10, 11, 0xFF2A2A2E); }); ob.tex[3] = t("obs_tras", c -> { Mach.casco(c, Mach.PEDRA); c.disc(7.5f, 7.5f, 3, 0xFF8A1E1E); c.disc(7.5f, 7.5f, 1.4f, 0xFFE04030); }); r(ob).dica("Pulsa quando o bloco à frente muda");
        for (int i = 0; i < 2; i++) { final String g = i == 0 ? "boca" : "bico"; Ejetor e = new Ejetor(i == 0 ? "ejetor" : "liberador", i == 0 ? "Ejetor" : "Liberador", i == 0); e.tex(t("ejetor_lado", c -> Mach.face(c, Mach.PEDRA, "liso", 0))); e.tex[2] = t("ejetor_" + g, c -> Mach.face(c, Mach.PEDRA, g, 0xE04030)); r(e).dica(i == 0 ? "Atira flechas, água, fogo..." : "Solta ou guarda itens à frente"); }
        Funil fu = new Funil(); fu.tex(t("funil_topo", c -> { Paint.metal(c, Pal.ramp(0x54575F, 5, 0.22f)); c.rect(3, 3, 12, 12, 0xFF1E1F24); }), t("funil_lado", c -> Paint.metal(c, Pal.ramp(0x54575F, 5, 0.22f))), t("funil_lado", null)).forma(new Shapes.Caixas(Shapes.cx(0, 10, 0, 16, 11, 16, 1), Shapes.cx(0, 11, 0, 2, 16, 16, 2), Shapes.cx(14, 11, 0, 16, 16, 16, 2), Shapes.cx(2, 11, 0, 14, 16, 2, 2), Shapes.cx(2, 11, 14, 14, 16, 16, 2), Shapes.cx(4, 4, 4, 12, 10, 12, 2), Shapes.cx(6, 0, 6, 10, 4, 10, 2))).opac(0); r(fu).dica("Suga itens de cima e empurra para onde aponta");
        String[] tk = {"tnt", "tnt_grande", "tnt_nuclear"}, tn = {"TNT", "TNT Reforçada", "Bomba Nuclear"}; float[] tf = {4, 8, 22}; final int[] tc = {0xD83A2A, 0x3A3E48, 0xE8C020};
        for (int i = 0; i < 3; i++) { final int q = i; r(new Tnt(tk[i], tn[i], tf[i])).tex(t(tk[i] + "_topo", c -> { c.fill(a(Mth.shade(tc[q], 0.6f))); for (int x = 1; x < 16; x += 5) for (int y = 1; y < 16; y += 5) { c.rect(x, y, x + 3, y + 3, a(tc[q])); c.rect(x + 1, y + 1, x + 2, y + 2, 0xFFE8E0D0); } }), t(tk[i] + "_topo", null), t(tk[i] + "_lado", c -> { for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) c.set(x, y, a(Mth.shade(tc[q], (x & 3) == 3 ? 0.65f : (x & 3) == 0 ? 1.15f : 1))); if (q == 2) { c.disc(7.5f, 7.5f, 5, 0xFF1E1E1E); for (int s = 0; s < 3; s++) for (float r = 1.5f; r < 4.6f; r += 0.4f) for (float v = -0.45f; v < 0.5f; v += 0.1f) { float an = s * 2.0944f - 1.57f + v; c.set(Math.round(7.5f + Mth.cos(an) * r), Math.round(7.5f + Mth.sin(an) * r), 0xFFF0D020); } c.disc(7.5f, 7.5f, 1, 0xFF1E1E1E); } else { c.rect(0, 5, 15, 10, 0xFFF0ECE0); c.line(2, 6, 4, 6, 0xFF2A2A2A); c.line(3, 6, 3, 9, 0xFF2A2A2A); c.line(6, 6, 6, 9, 0xFF2A2A2A); c.line(6, 6, 9, 9, 0xFF2A2A2A); c.line(9, 6, 9, 9, 0xFF2A2A2A); c.line(11, 6, 13, 6, 0xFF2A2A2A); c.line(12, 6, 12, 9, 0xFF2A2A2A); } })); }
        Blocks.get("tnt_nuclear").dica("Fique a mais de 40 blocos!");
        SensorLuz sl = new SensorLuz(); sl.tex(t("sensor_luz", c -> Mach.face(c, Mach.MADEIRA, "solar", 0x3A6AC0)), t("carvalho_tabuas", null), t("sensor_lado", c -> { Paint.tabuas(c, md); c.rect(0, 10, 15, 10, 0xFFE8E0D0); })); sl.estagios = new int[]{t("sensor_luz_inv", c -> Mach.face(c, Mach.MADEIRA, "solar", 0x8A5AC0))}; r(sl).dica("Sinal conforme a luz do dia; toque para inverter");
        SensorMov sm = new SensorMov(); sm.tex(t("sensor_mov_topo", c -> Mach.face(c, Mach.ACO, "antena", 0xE04030)), t("sensor_mov_base", c -> Mach.face(c, Mach.ACO, "liso", 0)), t("sensor_mov", c -> Mach.face(c, Mach.ACO, "olho", 0x7A2020))); sm.estagios = new int[]{t("sensor_mov_on", c -> Mach.face(c, Mach.ACO, "olho", 0xFF4030))}; r(sm).dica("Detecta quem chega a 8 blocos");
        r(new SensorClima()).tex(t("sensor_clima", c -> Mach.face(c, Mach.COBRE, "gota", 0x4A9AE0)), t("sensor_clima_lado", c -> Mach.face(c, Mach.COBRE, "liso", 0)), t("sensor_clima_lado", null)).dica("Sinal quando chove ou troveja");
        r(new Alvo()).tex(t("alvo_bloco", c -> Mach.face(c, Mach.MADEIRA, "alvo", 0xD8302A))); r(new Nota()).tex(t("bloco_nota", c -> Mach.face(c, Mach.MADEIRA, "nota", 0x3A1E10))).dica("Toque para mudar a nota; o bloco de baixo muda o instrumento");
        for (int i = 0; i < 2; i++) { final int cor = i == 0 ? 0xE05A2A : 0x2A9AE0; String k = i == 0 ? "transmissor" : "receptor"; SemFio s = new SemFio(k, i == 0 ? "Transmissor Sem Fio" : "Receptor Sem Fio", i == 0); s.tex(t(k + "_topo", c -> Mach.face(c, Mach.ACO, "hexa", cor)), t("sensor_mov_base", null), t(k, c -> Mach.face(c, Mach.ACO, "antena", Mth.shade(cor, 0.6f)))); s.estagios = new int[]{t(k + "_on", c -> Mach.face(c, Mach.ACO, "antena", cor))}; r(s).dica("Toque para escolher o canal (1 a 16)"); }
        Mostrador ms = new Mostrador(); ms.tex(t("sensor_mov_base", null)); ms.estagios = new int[16]; for (int i = 0; i < 16; i++) { final int n = i; ms.estagios[i] = t("mostrador_" + i, c -> digito(c, n)); } r(ms).dica("Mostra a força do sinal");
        Sirene sr = new Sirene(); sr.tex(t("sirene_topo", c -> Mach.face(c, Mach.ACO, "grade", 0)), t("sensor_mov_base", null), t("sirene", c -> Mach.face(c, Mach.ACO, "listras", 0))); sr.estagios = new int[]{t("sirene_on", c -> { Mach.face(c, Mach.ACO, "listras", 0); c.disc(7.5f, 5.5f, 3, 0xFFFF4030); c.disc(7, 5, 1, 0xFFFFE0D8); })}; r(sr);
        // portas de ferro e trilhos
        Block pf = new Build.Porta("porta_ferro", "Porta de Ferro", true); pf.tex(t("porta_ferro_b", c -> Paint.porta(c, Pal.ramp(0xC8CCD4, 5, 0.14f), false, 0, 0x8A8F98))); pf.tex[3] = t("porta_ferro_c", c -> Paint.porta(c, Pal.ramp(0xC8CCD4, 5, 0.14f), true, 0, 0x8A8F98)); r(pf).forma(Shapes.PORTA).vazado(Block.RECORTE).d(5).f(Tool.PICARETA, 1).som(Mat.METAL).dica("Só abre com sinal");
        r(new Build.Alcapao("alcapao_ferro", "Alçapão de Ferro", true)).tex(t("alcapao_ferro", c -> Paint.alcapao(c, Pal.ramp(0xC8CCD4, 5, 0.14f), 0, 0x8A8F98))).forma(Shapes.ALCAPAO).vazado(Block.RECORTE).d(5).f(Tool.PICARETA, 1).som(Mat.METAL).dica("Só abre com sinal");
        String[] rk = {"trilho", "trilho_eletrico", "trilho_detector", "trilho_ativador"}, rn = {"Trilho", "Trilho Impulsor", "Trilho Detector", "Trilho Ativador"}; final int[][] rc = {{0xB8BEC8, 0xB8BEC8}, {0xE8B030, 0xFFE060}, {0xB8BEC8, 0xB8BEC8}, {0xB8BEC8, 0xB8BEC8}};
        for (int i = 0; i < 4; i++) { final int q = i; Trilho tr = new Trilho(rk[i], rn[i], i); int off = t(rk[i], c -> trilho(c, rc[q][0], q, false)), on = t(rk[i] + "_on", c -> trilho(c, rc[q][1], q, true)); tr.tex(off); tr.tex[3] = on; tr.tex[0] = i == 0 ? t("trilho_curva", c -> { for (int k = 0; k < 4; k++) { float an = 0.2f + k * 0.4f; for (float r = 3; r < 14.5f; r += 0.5f) { int x = Math.round(15.5f - Mth.sin(an) * r), y = Math.round(15.5f - Mth.cos(an) * r); c.set(x, y, 0xFF8A6438); c.set(x, y + 1, 0xFF6A4A28); } } for (float an = 0; an < 1.58f; an += 0.03f) for (int s = 0; s < 2; s++) { float r = s == 0 ? 3.5f : 12.5f; c.set(Math.round(15.5f - Mth.sin(an) * r), Math.round(15.5f - Mth.cos(an) * r), 0xFFB8BEC8); c.set(Math.round(15.5f - Mth.sin(an) * (r + 0.9f)), Math.round(15.5f - Mth.cos(an) * (r + 0.9f)), 0xFF7A808A); } }) : off; r(tr); }
        Blocks.get("trilho_eletrico").dica("Com sinal acelera; sem sinal freia"); Blocks.get("trilho_detector").dica("Dá sinal quando um carrinho passa"); Blocks.get("trilho_ativador").dica("Com sinal, faz o passageiro descer");
    }
    static void girar(com.triolevelup.sementerra.tex.Canvas c, int k) { for (; k > 0; k--) { int[] q = c.p.clone(); for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.p[x * 16 + 15 - y] = q[y * 16 + x]; } }
    private static void trilho(com.triolevelup.sementerra.tex.Canvas c, int metal, int tipo, boolean on) { for (int y = 1; y < 16; y += 4) { c.rect(1, y, 14, y, 0xFF8A6438); c.rect(1, y + 1, 14, y + 1, 0xFF6A4A28); } for (int y = 0; y < 16; y++) { c.set(3, y, a(metal)); c.set(4, y, a(Mth.shade(metal, 0.65f))); c.set(12, y, a(metal)); c.set(11, y, a(Mth.shade(metal, 0.65f))); if (tipo == 1 || tipo == 3) { c.set(7, y, a(on ? 0xFF4030 : 0x5A1414)); c.set(8, y, a(on ? 0xE02818 : 0x4A0E0E)); } } if (tipo == 2) { c.rect(5, 5, 10, 10, 0xFF8A8C92); c.frame(5, 5, 10, 10, 0xFF5A5C62); c.rect(7, 7, 8, 8, a(on ? 0xFF4030 : 0x7A1818)); } }
    private static final int[] SEG = {0x3F, 0x06, 0x5B, 0x4F, 0x66, 0x6D, 0x7D, 0x07, 0x7F, 0x6F};
    private static void digito(com.triolevelup.sementerra.tex.Canvas c, int n) { Mach.casco(c, Mach.ACO); c.rect(2, 3, 13, 12, 0xFF16181E); if (n > 9) { seg(c, 1, 2); seg(c, n - 10, 8); } else seg(c, n, 5); }
    private static void seg(com.triolevelup.sementerra.tex.Canvas c, int n, int x) { int s = SEG[n], k = 0xFFFF5A3A, o = 0xFF2A1A1A; c.line(x + 1, 4, x + 3, 4, (s & 1) != 0 ? k : o); c.line(x + 4, 5, x + 4, 6, (s & 2) != 0 ? k : o); c.line(x + 4, 8, x + 4, 10, (s & 4) != 0 ? k : o); c.line(x + 1, 11, x + 3, 11, (s & 8) != 0 ? k : o); c.line(x, 8, x, 10, (s & 16) != 0 ? k : o); c.line(x, 5, x, 6, (s & 32) != 0 ? k : o); c.line(x + 1, 7, x + 3, 7, (s & 64) != 0 ? k : o); }
}
