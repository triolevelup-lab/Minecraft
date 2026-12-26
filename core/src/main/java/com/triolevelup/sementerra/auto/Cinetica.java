package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.server.WorldS;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;

/** Sistema 2: rotação — eixos, engrenagens, rodas d'água, moinhos e rolamentos. Cada rede tem velocidade (RPM) e força (geradores contra máquinas). */
public final class Cinetica {
    private Cinetica() {}
    static final float RMAX = 256;

    // ------------------------------------------------------------------ rede de eixos
    public static final class Rede implements WorldS.Sistema {
        final LinkedHashSet<Long> sujos = new LinkedHashSet<Long>();
        @Override public void tick(World w) { if (sujos.isEmpty()) return; ArrayList<Long> v = new ArrayList<Long>(sujos); sujos.clear(); HashSet<Long> f = new HashSet<Long>(); for (long k : v) { if (f.contains(k)) continue; MaqBE e = no(w, Mth.keyX(k), Mth.keyY(k), Mth.keyZ(k)); if (e != null) recalcular(w, e, f); } }
    }
    static void sujar(World w, int x, int y, int z) { if (w.cliente) return; Rede r = (Rede) w.sistemas.get("eixos"); if (r == null) w.sistemas.put("eixos", r = new Rede()); r.sujos.add(Mth.key(x, y, z)); }
    /** Uma peça saiu: tudo que podia estar ligado a ela recalcula. */
    static void sujarVolta(World w, int x, int y, int z) { for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) for (int c = -1; c <= 1; c++) if ((a | b | c) != 0 && y + b >= 0 && y + b < 256 && no(w, x + a, y + b, z + c) != null) sujar(w, x + a, y + b, z + c); }
    static MaqBE no(World w, int x, int y, int z) { BlockEntity e = w.be(x, y, z); return e instanceof MaqBE && e.bloco instanceof Peca ? (MaqBE) e : null; }

    private static int marca;
    private static boolean une(ArrayList<MaqBE> l, MaqBE b, float f, int mk) { if (b.marca == mk) return Math.abs(b.fator - f) > Math.abs(f) * 0.002f; b.marca = mk; b.fator = f; l.add(b); return false; }
    /** Percorre tudo que está ligado, acha a velocidade de cada peça e decide se a rede aguenta. */
    private static void recalcular(World w, MaqBE ini, HashSet<Long> feitos) {
        int mk = ++marca; ArrayList<MaqBE> l = new ArrayList<MaqBE>(); ini.fator = 1; ini.marca = mk; l.add(ini); boolean trava = false;
        for (int i = 0; i < l.size() && l.size() < 8000; i++) {
            MaqBE a = l.get(i); Peca p = (Peca) a.bloco; int m = a.meta(); feitos.add(Mth.key(a.x, a.y, a.z));
            for (int d = 0; d < 6; d++) {
                boolean ex = p.eixo(m, d) && p.passa(a, m, d), em = p.emenda(m, d); if (!ex && !em) continue; MaqBE b = no(w, a.x + Dir.X[d], a.y + Dir.Y[d], a.z + Dir.Z[d]); if (b == null) continue; Peca q = (Peca) b.bloco; int n = b.meta(), o = Dir.opp(d);
                if (ex && q.eixo(n, o) && q.passa(b, n, o)) trava |= une(l, b, a.fator * p.fator(a, m, d) / q.fator(b, n, o), mk); else if (em && q.getClass() == p.getClass() && q.emenda(n, o) && q.eixoDe(n) == p.eixoDe(m)) trava |= une(l, b, a.fator, mk);
            }
            int t = p.dente(m); if (t == 0) continue; int ax = p.eixoDe(m), u = ax == 0 ? 3 : 1, v = ax == 2 ? 3 : 5, k = ax == 0 ? 1 : ax == 1 ? 3 : 5;
            if (t == 1) for (int s = 0; s < 4; s++) { int d = s < 2 ? u ^ s : v ^ s - 2; MaqBE b = dente(w, a.x + Dir.X[d], a.y + Dir.Y[d], a.z + Dir.Z[d], ax, 1); if (b != null) trava |= une(l, b, -a.fator, mk); }
            for (int s = 0; s < 4; s++) { int d = u ^ s & 1, e = v ^ s >> 1; MaqBE b = dente(w, a.x + Dir.X[d] + Dir.X[e], a.y + Dir.Y[d] + Dir.Y[e], a.z + Dir.Z[d] + Dir.Z[e], ax, 3 - t); if (b != null) trava |= une(l, b, t == 1 ? -a.fator / 2 : -a.fator * 2, mk); }
            if (t == 2) for (int s = 0; s < 8; s++) { int sa = (s & 1) == 0 ? 1 : -1, se = (s & 2) == 0 ? 1 : -1, e = (s & 4) == 0 ? u : v; MaqBE b = dente(w, a.x + Dir.X[k] * sa + Dir.X[e] * se, a.y + Dir.Y[k] * sa + Dir.Y[e] * se, a.z + Dir.Z[k] * sa + Dir.Z[e] * se, Dir.axis(e), 2); if (b != null) trava |= une(l, b, a.fator * sa * se, mk); }
        }
        float base = 0, mx = 0, cap = 0, uso = 0; for (MaqBE a : l) { float g = a.gera(); if (g != 0) { float s = g / a.fator; if (Math.abs(s) > Math.abs(base) + 0.001f) base = s; } mx = Math.max(mx, Math.abs(a.fator)); }
        if (Math.abs(base) * mx > RMAX) base = Math.signum(base) * RMAX / mx;
        for (MaqBE a : l) { float g = a.gera(); if (g != 0) { float c = a.forca() * Math.abs(g); cap += g / a.fator * base >= 0 ? c : -c; } uso += a.carga() * Math.abs(base * a.fator); }
        cap = Math.max(0, cap); boolean sobre = base != 0 && (trava || uso > cap + 0.01f); for (MaqBE a : l) { float r = sobre || base == 0 ? 0 : base * a.fator; if (Math.abs(r) < 0.01f) r = 0;
            boolean novo = a.rpm != r || a.sobre != sobre, junto = novo || a.tens != uso || a.cap != cap; if (sobre && !a.sobre && (a.gera() != 0 || trava && l.size() < 40)) { w.fx(Fxs.FUMACA, a.x + 0.5, a.y + 0.7, a.z + 0.5, 8, 0.5f, 0.03f, 0); w.som(Som.FERRAMENTA_QUEBRA, a.x + 0.5, a.y + 0.5, a.z + 0.5, 0.5f, 0.6f); }
            a.rpm = r; a.tens = uso; a.cap = cap; a.sobre = sobre; if (novo) a.mudouRpm(); if (junto) a.sincronizar(); }
    }
    private static MaqBE dente(World w, int x, int y, int z, int ax, int t) { if (y < 0 || y > 255) return null; MaqBE b = no(w, x, y, z); if (b == null) return null; Peca q = (Peca) b.bloco; int n = b.meta(); return q.dente(n) == t && q.eixoDe(n) == ax ? b : null; }

    // ------------------------------------------------------------------ base dos blocos de eixo
    /** Bloco ligado à rede de eixos. */
    public abstract static class Peca extends Maq.Bloco implements Montagem.Movel {
        /** Força que a máquina exige por RPM. */
        public float peso;
        protected Peca(String k, String n, Maq.Nova f) { super(k, n, f); }
        public int eixoDe(int m) { return orient == O_EIXO ? m & 3 : Dir.axis(m & 7); }
        /** Tem ponta de eixo nesta face? */
        public boolean eixo(int m, int d) { return Dir.axis(d) == eixoDe(m); }
        public boolean passa(MaqBE e, int m, int d) { return true; }
        /** Velocidade nesta face em relação à da peça. */
        public float fator(MaqBE e, int m, int d) { return 1; }
        /** Coroa dentada: 0 nenhuma, 1 pequena, 2 grande. */
        public int dente(int m) { return 0; }
        /** Emenda com blocos iguais (esteiras, correntes). */
        public boolean emenda(int m, int d) { return false; }
        public Peca peso(float p) { peso = p; return this; }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) {}
        /** Pontas de eixo à mostra nas faces com eixo. */
        protected void pontas(Desenho d, int m, float rpm, MaqBE e) { for (int f = 0; f < 6; f++) if (eixo(m, f)) { Rodas.rumo(d, f, Rodas.ang(rpm * fator(e, m, f))); d.forma(Rodas.PONTA, this, 0); } }
    }
    /** Eixos e afins não precisam pensar a cada tick. */
    static class ParadoBE extends MaqBE { @Override public boolean ativa() { return false; } }

    /** Colisão e contorno sem malha: o desenho é todo feito por peças animadas. */
    static final class Vazio extends Shape {
        private final float[][] c; Vazio(float[]... c) { this.c = c; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {}
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { int f = b.orient == Block.O_EIXO ? (meta & 3) == 0 ? 1 : (meta & 3) == 1 ? 2 : 5 : b.orient == Block.O_NADA ? 2 : Math.min(5, meta & 7); for (float[] k : c) Shapes.add(o, f, k[0], k[1], k[2], k[3], k[4], k[5]); }
    }
    static int par(int ax, MaqBE e) { return e == null ? 0 : (ax == 0 ? e.x + e.z : ax == 1 ? e.x + e.y : e.y + e.z) & 1; }

    static final class Eixo extends Peca {
        final int t; final Rodas.Solido f;
        Eixo(String k, String n, int t) { super(k, n, null); this.t = t; f = t == 0 ? Rodas.EIXO : t == 1 ? Rodas.PEQUENA : Rodas.GRANDE; movel = f.para(t == 0 ? 1 : 2); forma(t == 0 ? new Shapes.EixoAnimado(2.2f, 8) : new Shapes.EixoAnimado(7.6f, 3.4f)).vazado(OPACO).orient(O_EIXO).d(1.2f, 4).f(Tool.MACHADO, 0).som(t == 0 ? Mat.METAL : Mat.MADEIRA); semTela(); }
        @Override public BlockEntity novaEntidade() { return new ParadoBE(); }
        @Override public int dente(int m) { return t; }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { int ax = m & 3; Rodas.eixo(d, ax, Rodas.ang(rpm) + (t == 1 ? par(ax, e) * 22.5f : t == 2 ? (1 - par(ax, e)) * 11.25f : 0)); d.forma(f, this, 0); }
    }

    /** Caixas que mudam a transmissão: 0 engrenagens (4 lados), 1 embreagem, 2 inversor, 3 corrente. */
    static final class Caixa extends Peca {
        final int t; Caixa(String k, String n, int t) { super(k, n, null); this.t = t; orient(O_EIXO); d(2.5f, 6); semTela(); }
        @Override public BlockEntity novaEntidade() { return new ParadoBE(); }
        @Override public int eixoDe(int m) { return m & 3; }
        @Override public boolean eixo(int m, int d) { return (Dir.axis(d) == (m & 3)) != (t == 0); }
        @Override public boolean passa(MaqBE e, int m, int d) { return t != 1 || (m & 8) == 0 || (d & 1) == 0; }
        @Override public float fator(MaqBE e, int m, int d) { return t == 0 ? ((d & 1) == 1 ? 1 : -1) * (Dir.axis(d) == ((m & 3) == 0 ? 1 : 0) ? 1 : -1) : t == 2 && (m & 8) != 0 && (d & 1) == 1 ? -1 : 1; }
        @Override public boolean emenda(int m, int d) { return t == 3 && Dir.axis(d) != (m & 3); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { vizinho(w, x, y, z, m); }
        @Override public void vizinho(World w, int x, int y, int z, int m) { if (t != 1 && t != 2) return; boolean s = w.sinalEm(x, y, z) > 0; if (s != ((m & 8) != 0)) { w.porMeta(x, y, z, m ^ 8); sujar(w, x, y, z); w.som(Som.ALAVANCA, x + 0.5, y + 0.5, z + 0.5, 0.4f, s ? 1.2f : 0.9f); } }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { pontas(d, m, rpm, e); if (t == 0) for (int s = 0; s < 2; s++) { float[] q = Rodas.rumo(d, (m & 3) * 2 + s, Rodas.ang(rpm)); M.mover(q, 0, 0.44f, 0); M.escala(q, 0.52f, 0.4f, 0.52f); d.forma(Rodas.COROA, this, 0); } }
    }

    /** Multiplica ou divide a velocidade entre a entrada (atrás) e a saída (frente). */
    static final float[] RAZAO = {0.25f, 0.5f, 1, 2, 4}; private static final String[] RAZAO_N = {"÷4", "÷2", "×1", "×2", "×4"};
    static final class MarchaBE extends MaqBE { int marcha = 3; @Override public boolean ativa() { return false; } @Override public Data sync() { return super.sync().put("g", marcha); } @Override public void lerSync(Data d) { super.lerSync(d); marcha = Mth.clamp(d.i("g", 3), 0, 4); } @Override public void salvar(Data d) { d.put("g", marcha); } @Override public void carregar(Data d) { marcha = Mth.clamp(d.i("g", 3), 0, 4); }
        @Override public boolean mao(Player p, int f) { if (!w.cliente) { marcha = (marcha + (p.agachado ? 4 : 1)) % 5; sujar(w, x, y, z); sincronizar(); marcar(); w.aviso(p, "Marcha da saída: " + RAZAO_N[marcha]); w.som(Som.ALAVANCA, x + 0.5, y + 0.5, z + 0.5, 0.6f, 0.8f + marcha * 0.12f); } return true; }
        @Override public String info() { return "§7saída §e" + RAZAO_N[marcha] + "§7  " + super.info(); } }
    static final class Marcha extends Peca {
        Marcha() { super("caixa_marchas", "Caixa de Marchas", MarchaBE::new); orient(O_FRENTE6); d(3, 6); }
        @Override public float fator(MaqBE e, int m, int d) { return d == (m & 7) ? RAZAO[e == null ? 3 : ((MarchaBE) e).marcha] : 1; }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { pontas(d, m, rpm, e); if (e == null) return; for (int i = 0; i < 4; i++) { int f = Dir.H[i]; if (Dir.axis(f) == Dir.axis(m & 7)) continue; float[] q = Rodas.rumo(d, f, Rodas.ang(rpm * fator(e, m, m & 7))); M.mover(q, 0, 0.44f, 0); M.escala(q, 0.5f, 0.4f, 0.5f); d.forma(Rodas.COROA, this, 0); } }
    }

    static final class Medidor extends Peca {
        Medidor() { super("medidor_rotacao", "Medidor de Rotação", null); orient(O_EIXO); d(2, 6); semTela(); }
        @Override public BlockEntity novaEntidade() { return new ParadoBE(); }
        @Override public int leitura(World w, int x, int y, int z, int m) { MaqBE e = no(w, x, y, z); return e == null ? 0 : e.rpm == 0 ? 0 : Mth.clamp(1 + (int) (Math.abs(e.rpm) / RMAX * 14.99f), 1, 15); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { pontas(d, m, rpm, e); float v = Math.min(1, Math.abs(rpm) / RMAX), t = e == null || e.cap <= 0 ? 0 : Math.min(1, e.tens / e.cap); for (int f = 0; f < 6; f++) if (Dir.axis(f) != (m & 3)) { boolean s = f < 2 || Dir.axis(f) == 1 && (m & 3) == 0; float[] q = Rodas.frente(d, f); M.rz(q, 125 - 250 * (s ? t : (float) Math.sqrt(v))); d.caixa(7.5f, 7.5f, -0.35f, 8.5f, 12.4f, 0.1f, s ? 0x3060D0 : 0xD03028, false); } }
    }

    // ------------------------------------------------------------------ geradores
    static final class ManivelaBE extends MaqBE {
        int t, lado = 1; @Override public float gera() { return t > 0 ? 32 * lado : 0; } @Override public float forca() { return 8; }
        @Override public void tick() { if (t > 0 && --t == 0) sujar(w, x, y, z); }
        @Override public boolean mao(Player p, int f) { if (w.cliente) return true; if (p.fome <= 0 && !p.criativo()) { w.aviso(p, "Você está com fome demais para girar a manivela"); return true; } boolean novo = t == 0 || lado != (p.agachado ? -1 : 1); lado = p.agachado ? -1 : 1; t = 14; p.cansar(0.08f); if (novo) sujar(w, x, y, z); w.som(Som.MAQUINA, x + 0.5, y + 0.5, z + 0.5, 0.25f, 1.4f); return true; }
    }
    static final class Manivela extends Peca {
        Manivela() { super("manivela", "Manivela", ManivelaBE::new); movel = Rodas.MANIVELA.para(2); orient(O_FRENTE6); forma(new Vazio(Shapes.cx(3, 3, 2, 13, 13, 16))).vazado(OPACO).d(1, 3).som(Mat.MADEIRA).f(Tool.MACHADO, 0); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return f; }
        @Override public boolean eixo(int m, int d) { return d == Dir.opp(m & 7); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { Rodas.rumo(d, m & 7, Rodas.ang(rpm)); d.forma(Rodas.MANIVELA, this, 0); }
    }

    /** Para onde o líquido corre nesta célula (0 se parado ou se não é este líquido). */
    static boolean fluxo(World w, int x, int y, int z, Block liq, float[] o) {
        o[0] = o[1] = o[2] = 0; Block b = w.bloco(x, y, z); if (b != liq && !(b.submerso && liq == Blocks.AGUA)) return false; int m = b == liq ? w.meta(x, y, z) & 15 : 0; if (m >= 8) { o[1] = -1; return true; }
        float fx = 0, fz = 0; for (int d = 2; d < 6; d++) { int X = x + Dir.X[d], Z = z + Dir.Z[d], q; Block v = w.bloco(X, y, Z); if (v == liq) { q = w.meta(X, y, Z) & 15; q = (q >= 8 ? 1 : q) - m; } else if (v.ar() && w.bloco(X, y - 1, Z) == liq && m > 0) q = 8 - m; else continue; fx += Dir.X[d] * q; fz += Dir.Z[d] * q; }
        float n = (float) Math.sqrt(fx * fx + fz * fz); if (n > 0.01f) { o[0] = fx / n; o[2] = fz / n; } return true;
    }
    static final class RodaBE extends MaqBE {
        private float g; private int vazia; private boolean molhada; private int fxT; private final float[] f = new float[3];
        @Override public float gera() { return g; } @Override public float forca() { return ((RodaLiq) bloco).forca; }
        @Override public void tick() {
            if ((w.tempo + x * 3 + z) % 10 != 0) return; RodaLiq r = (RodaLiq) bloco; int ax = meta() & 3; float t = 0; molhada = false; int R = r.grande ? 2 : 1;
            if (r.liq == 2) { boolean ceu = w.veCeu(x, y + R, z); t = w.dim.id == com.triolevelup.sementerra.world.Dimension.VAZIO || ceu && w.sol() < 0.35f ? 1 : 0; molhada = t != 0; }
            else { Block liq = r.liq == 0 ? Blocks.AGUA : Blocks.LAVA; for (int a = -R; a <= R; a++) for (int b = -R; b <= R; b++) { if ((a | b) == 0 || r.grande && Math.abs(a) + Math.abs(b) > 3) continue; if (r.grande && Math.abs(a) < 2 && Math.abs(b) < 2 && w.bloco(ax == 2 ? x : x + a, y + b, ax == 2 ? z + a : z).solido) { if (g != 0) { g = 0; sujar(w, x, y, z); } return; }
                if (!fluxo(w, ax == 2 ? x : x + a, y + b, ax == 2 ? z + a : z, liq, f)) continue; molhada = true; t += ax == 2 ? b * f[2] - a * f[1] : a * f[1] - b * f[0]; } }
            float n = Math.abs(t) < 0.5f ? 0 : Math.signum(t) * r.rpmB; if (n == 0 && g != 0 && ++vazia < 3) return; vazia = 0; if (n != g) { g = n; sujar(w, x, y, z); }
            if (rpm != 0 && molhada) { double q = R * 0.75; int s = w.rng.nextBoolean() ? 1 : -1; if (r.liq == 0) { w.fx(Fxs.RESPINGO, x + 0.5 + (ax == 2 ? 0 : s * q), y + 0.4 - q * 0.6, z + 0.5 + (ax == 2 ? s * q : 0), r.grande ? 5 : 3, 0.35f, 0.06f, 0); if (++fxT % 5 == 0) w.som(Som.NADAR, x + 0.5, y + 0.5, z + 0.5, 0.25f, 0.7f); } else w.fx(r.liq == 1 ? Fxs.CHAMA : Fxs.BRILHO, x + 0.5 + (ax == 2 ? 0 : s * q), y + 0.5, z + 0.5 + (ax == 2 ? s * q : 0), 2, 0.4f, 0.03f, 0); }
        }
        @Override public String info() { String s = super.info(); return g == 0 ? "§7" + (((RodaLiq) bloco).liq == 2 ? "gira à noite, a céu aberto, ou no Vazio" : ((RodaLiq) bloco).liq == 1 ? "precisa de lava correndo ao lado" : "precisa de água correndo ao lado") : s; }
        @Override public Data sync() { return super.sync().put("g", g); } @Override public void lerSync(Data d) { super.lerSync(d); g = d.f("g"); }
    }
    static final class RodaLiq extends Peca {
        final boolean grande; final int liq; final float rpmB, forca; final Rodas.Solido f;
        RodaLiq(String k, String n, boolean g, int liq, float rpm, float su) { super(k, n, RodaBE::new); grande = g; this.liq = liq; rpmB = rpm; forca = su / rpm; f = g ? Rodas.RODONA : Rodas.RODA; movel = f.para(2); orient(O_EIXO); forma(g ? new Shapes.EixoAnimado(8, 7) : new Shapes.EixoAnimado(8, 7)).vazado(OPACO).d(1.5f, 4).f(Tool.MACHADO, 0).som(liq == 0 && !k.endsWith("cobre") ? Mat.MADEIRA : Mat.METAL); semTela(); dica = Math.round(rpm) + " RPM, força " + Math.round(su); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return Dir.axis(f) != 0 ? Dir.axis(f) : p == null ? 1 : Dir.axis(Dir.fromYaw(p.yaw)); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { Rodas.eixo(d, m & 3, Rodas.ang(rpm)); d.forma(f, this, 0); }
    }

    /** Suporte giratório: 0 moinho de vento (gera), 1 rolamento (gira a construção com a força recebida). */
    static final class RolBE extends MaqBE {
        Montagem q; double ang; int panos; private boolean ligado;
        private boolean moinho() { return ((Rolamento) bloco).moinho; }
        @Override public float gera() { return moinho() && q != null ? Math.min(16, panos / 8) : 0; } @Override public float forca() { return 512; }
        @Override public float carga() { return moinho() ? 0 : 2 + (q == null ? 0 : q.massa * 0.12f); }
        @Override public boolean mao(Player p, int f) { if (w.cliente) return true; if (q != null) desmontar(); else { String r = montar(); if (r != null) w.aviso(p, r); } return true; }
        private String montar() {
            int f = meta() & 7, X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; if (!Montagem.serve(w, X, Y, Z)) return moinho() ? "Monte as pás na frente do rolamento: madeira no centro e panos de moinho em volta" : "Coloque a construção que vai girar na frente do rolamento";
            LinkedHashSet<Long> v = new LinkedHashSet<Long>(); ArrayDeque<int[]> fi = new ArrayDeque<int[]>(); fi.add(new int[]{X, Y, Z}); v.add(Mth.key(X, Y, Z)); int pn = 0, esp = moinho() ? 2 : 24; while (!fi.isEmpty()) { int[] c = fi.poll(); Block b = w.bloco(c[0], c[1], c[2]); if (pano(b)) pn++; for (int d = 0; d < 6; d++) { int a = c[0] + Dir.X[d], e = c[1] + Dir.Y[d], g = c[2] + Dir.Z[d], prof = (a - x) * Dir.X[f] + (e - y) * Dir.Y[f] + (g - z) * Dir.Z[f]; if (e < 1 || e > 254 || prof < 1 || prof > esp || Math.abs(a - x) > 24 || Math.abs(e - y) > 24 || Math.abs(g - z) > 24) continue; long k = Mth.key(a, e, g); if (v.contains(k) || !Montagem.serve(w, a, e, g) || Montagem.natural(w.bloco(a, e, g))) continue; if (v.size() >= Montagem.MAX) return "Grande demais: o limite é " + Montagem.MAX + " blocos"; v.add(k); fi.add(new int[]{a, e, g}); } }
            if (moinho() && pn < 8) return "Faltam panos: tem " + pn + ", precisa de pelo menos 8 (panos de moinho ou lã)"; q = Montagem.recolher(w, v, x, y, z); panos = pn; ang = 0; mudou(); w.som(Som.PISTAO, x + 0.5, y + 0.5, z + 0.5, 0.8f, 0.7f); return null;
        }
        private void mudou() { sujar(w, x, y, z); marcar(); sincronizar(); }
        void desmontar() { if (q == null) return; Montagem m = q; q = null; int k = 0; if (!moinho() && Dir.axis(meta() & 7) == 0) k = Math.round((float) -ang / 90) & 3; m.devolver(w, x, y, z, k); ang = 0; panos = 0; mudou(); w.som(Som.PISTAO_VOLTA, x + 0.5, y + 0.5, z + 0.5, 0.8f, 0.7f); }
        @Override public void sair(boolean quebrado) { if (quebrado && !w.cliente && q != null) { Montagem m = q; q = null; m.devolver(w, x, y, z, 0); } super.sair(quebrado); }
        @Override public void tick() {
            boolean s = w.sinalEm(x, y, z) > 0; if (s != ligado) { ligado = s; if (s && q == null) montar(); } if (q == null || rpm == 0) return; ang = (ang + rpm * 0.3) % 360; if (moinho()) { if (w.tempo % 40 == 0) w.som(Som.VENTO, x + 0.5, y + 0.5, z + 0.5, 0.2f, 0.8f); return; }
            if (w.tempo % 2 == 0) { int f = meta() & 7, ax = Dir.axis(f); double r = Math.toRadians(ang), s2 = Math.sin(r), c = Math.cos(r); for (Montagem.Peca p : q.l) { if (!(p.b instanceof Maquinas.Ferramenta)) continue; double a = p.x, b = p.y, e = p.z, t; if (ax == 0) { t = a * c + e * s2; e = e * c - a * s2; a = t; } else if (ax == 1) { t = a * c - b * s2; b = b * c + a * s2; a = t; } else { t = b * c - e * s2; e = e * c + b * s2; b = t; } int X = Mth.floor(x + 0.5 + a), Y = Mth.floor(y + 0.5 + b), Z = Mth.floor(z + 0.5 + e), h = X * 31 + Y * 17 + Z; if (h == p.g) continue; p.g = h; ((Maquinas.Ferramenta) p.b).agir(w, X, Y, Z, -1, 1, null); } }
        }
        @Override public void salvar(Data d) { if (q != null) d.put("q", q.salvar(false)).put("a", (float) ang).put("pn", panos); d.put("lg", ligado); }
        @Override public void carregar(Data d) { q = d.data("q") == null ? null : Montagem.ler(d.data("q")); ang = d.f("a"); panos = d.i("pn"); ligado = d.b("lg"); }
        private int qSync; private Montagem medida; private float raio;
        /** O que gira passa longe do centro: conta o tamanho todo para não sumir na beira da tela nem de longe. */
        @Override public float alcance() { if (q == null) return 4; if (medida != q) { medida = q; raio = 0; for (Montagem.Peca p : q.l) raio = Math.max(raio, Mth.sqrt(p.x * p.x + p.y * p.y + p.z * p.z)); } return raio + 3; }
        @Override public float longe() { return q == null ? 96 : 224; }
        @Override public Data sync() { Data d = super.sync().put("a", (float) ang).put("pn", panos); if (q != null) d.put("q", q.salvar(true)).put("h", System.identityHashCode(q)); return d; }
        @Override public void lerSync(Data d) { super.lerSync(d); panos = d.i("pn"); int h = d.i("h"); if (h != qSync) { qSync = h; q = h == 0 ? null : Montagem.ler(d.data("q")); } double a = d.f("a"); if (Math.abs(Mth.wrap((float) (a - ang))) > 12 || q == null) ang = a; }
        @Override public void animar(float dt) { if (q != null) ang = (ang + rpm * 6 * dt) % 360; }
        @Override public String info() { return moinho() ? q == null ? "§7toque para montar as pás" : "§e" + panos + "§7 panos  " + super.info() : (q == null ? "§7toque para prender a construção  " : "§e" + q.l.size() + "§7 blocos  ") + super.info(); }
    }
    static boolean pano(Block b) { return b.key.startsWith("pano_") || b.key.startsWith("la_"); }
    static final class Rolamento extends Peca {
        final boolean moinho; Rolamento(String k, String n, boolean m) { super(k, n, RolBE::new); moinho = m; orient(O_FRENTE6); d(2.5f, 6); movel = Rodas.PLATO.para(2); forma(new Shapes.Caixas(Shapes.cx(0, 0, 3.4f, 16, 16, 16))).vazado(OPACO); }
        @Override public boolean eixo(int m, int d) { return d == Dir.opp(m & 7); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float a, float b, float c, Player p) { return f; }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) {
            int f = m & 7; RolBE r = e instanceof RolBE ? (RolBE) e : null; float a = r == null ? 0 : (float) r.ang; Rodas.rumo(d, f, a); d.forma(Rodas.PLATO, this, 0); if (r == null || r.q == null) return; float[] q = d.matriz(); int ax = Dir.axis(f); if (ax == 0) M.ry(q, a); else if (ax == 1) M.rz(q, a); else M.rx(q, a); d.montagem(r.q, rpm);
        }
    }

    static final class MotorBE extends MaqBE {
        int alvo = 32; private int soma; MotorBE(int cap) { enMax = cap; }
        private boolean criativo() { return enMax == 0; }
        int uso() { return Math.max(4, Math.abs(alvo)); }
        @Override public float gera() { return criativo() || ligada() ? alvo : 0; } @Override public float forca() { return criativo() ? 2048 : 16; }
        @Override public void tick() { super.tick(); if (criativo()) return; boolean ok = alvo != 0 && w.sinalEm(x, y, z) == 0 && en >= uso(); if (ok) gasta(uso()); boolean a = ligada(); ligar(ok); if (a != ligada()) sujar(w, x, y, z); if (rpm != 0 && w.tempo % 40 == 0) w.som(Som.MOTOR, x + 0.5, y + 0.5, z + 0.5, 0.2f, 0.7f + Math.abs(alvo) / 256f); }
        @Override public Menu menu(Player p) { final Maq.Tela m = new Maq.Tela(p, this, 4) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = alvo; val[3] = uso(); } }; if (!criativo()) m.energia(10, 18, 0); m.roda(80, 22, 2); m.texto(30, 42, 116, "Velocidade: %d RPM", 2, -1); if (!criativo()) m.texto(30, 53, 116, "Gasta %d E por tick", 3, -1); m.botao(30, 65, 26, 1, -1, "-16").botao(58, 65, 26, 2, -1, "-1").botao(92, 65, 26, 3, -1, "+1").botao(120, 65, 26, 4, -1, "+16").mochila(); return m; }
        @Override public void acao(Player p, int a, int v, String t) { int n = Mth.clamp(alvo + (a == 1 ? -16 : a == 2 ? -1 : a == 3 ? 1 : a == 4 ? 16 : 0), -256, 256); if (n != alvo) { alvo = n; sujar(w, x, y, z); marcar(); } }
        @Override public void salvar(Data d) { super.salvar(d); d.put("al", alvo); } @Override public void carregar(Data d) { super.carregar(d); alvo = d.i("al", 32); }
    }
    static final class Motor extends Peca {
        final int cap; Motor(String k, String n, int cap) { super(k, n, null); this.cap = cap; orient(O_FRENTE6); d(3.5f, 8); movel = Rodas.MEIO.para(2); }
        @Override public BlockEntity novaEntidade() { return new MotorBE(cap); }
        @Override public boolean eixo(int m, int d) { return d == (m & 7); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { pontas(d, m, rpm, e); }
    }
    /** Transforma rotação em eletricidade. */
    static final class DinamoBE extends MaqBE {
        private float soma; DinamoBE() { enMax = 8000; } @Override public int papel() { return Maq.GERA; } @Override public int recebe(int q) { return 0; }
        @Override public void tick() { super.tick(); soma += Math.abs(rpm) * 0.75f; int q = (int) soma; soma -= q; en = Math.min(enMax, en + q); ligar(rpm != 0); if (en > 0) en -= Maq.empurra(w, this, Math.min(en, 512)); }
        @Override public String info() { return super.info() + (rpm == 0 ? "" : "  §a+" + Math.round(Math.abs(rpm) * 0.75f) + " E/t"); }
    }
    static final class Dinamo extends Peca {
        Dinamo() { super("dinamo", "Dínamo", DinamoBE::new); orient(O_FRENTE6); d(3.5f, 8); peso = 16; movel = Rodas.MEIO.para(2); semTela(); }
        @Override public boolean eixo(int m, int d) { return d == (m & 7); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { pontas(d, m, rpm, e); }
    }

    // ------------------------------------------------------------------ registro
    static void casco(Block b, String k, int c, String topo, String lado, String frente, int cor) { final String[] f = {topo, topo, frente, frente, lado, lado}; String[] nm = {topo, lado, frente}; int[] t = new int[3]; for (int i = 0; i < 3; i++) { final String q = nm[i]; t[i] = Maq.t(k + "_" + (i == 0 ? "t" : i == 1 ? "l" : "f"), cv -> Mach.face(cv, c, q, cor)); } if (b.orient == Block.O_EIXO) b.tex(t[0], t[0], t[1]); else b.tex(t[1], t[1], t[2], t[0], t[1]); }
    static void registrar() {
        Rodas.ladrilhos(); int md = Maq.t("cin_roda_m", c -> { Paint.tabuas(c, Pal.ramp(0x7A5230, 5, 0.25f)); }), mp = Maq.t("cin_roda_p", c -> Paint.tabuasV(c, Pal.ramp(0xB08550, 5, 0.25f))), fe = Maq.t("cin_ico", c -> { Paint.metal(c, Pal.ramp(0x9AA2AC, 5, 0.2f)); });
        Block b = Maq.r(new Eixo("eixo", "Eixo", 0)).tex(fe).dica("Leva rotação em linha reta"); b.fam("eixo"); Maq.r(new Eixo("roda_dentada", "Roda Dentada", 1)).tex(md).dica("Encaixa com outra ao lado: gira ao contrário"); Maq.r(new Eixo("roda_dentada_grande", "Roda Dentada Grande", 2)).tex(md).dica("Na diagonal de uma pequena: dobra a velocidade dela");
        casco(Maq.r(new Caixa("caixa_engrenagens", "Caixa de Engrenagens", 0)), "cx_eng", Mach.MADEIRA, "liso", "eixo", "liso", 0xD9A94A); Blocks.get("caixa_engrenagens").dica("Divide a rotação para os quatro lados"); casco(Maq.r(new Caixa("embreagem", "Embreagem", 1)), "embr", Mach.MADEIRA, "eixo", "medidor", "liso", 0xC03028); Blocks.get("embreagem").dica("Com sinal de rubrita, desliga a saída"); casco(Maq.r(new Caixa("inversor", "Inversor de Giro", 2)), "inver", Mach.MADEIRA, "eixo", "seta", "liso", 0x3A6AC8); Blocks.get("inversor").dica("Com sinal de rubrita, inverte o sentido");
        casco(Maq.r(new Caixa("transmissao_corrente", "Transmissão por Corrente", 3)), "corr", Mach.ACO, "eixo", "listras", "liso", 0x55585F); Blocks.get("transmissao_corrente").dica("Coloque várias lado a lado: todas giram juntas"); casco(Maq.r(new Marcha()), "marcha", Mach.LATAO, "eixo", "liso", "eixo", 0xD9A94A); Blocks.get("caixa_marchas").dica("Toque para trocar a marcha da saída: de ÷4 a ×4"); casco(Maq.r(new Medidor()), "medrot", Mach.LATAO, "eixo", "medidor", "liso", 0xFFFFFF); Blocks.get("medidor_rotacao").dica("Agulha vermelha: velocidade. Azul: força usada");
        Maq.r(new Manivela()).tex(md).dica("Segure o toque para girar: 32 RPM"); int cb = Maq.t("cin_roda_cb", c -> Paint.metal(c, Pal.ramp(0xC8734A, 5, 0.28f))), cp = Maq.t("cin_roda_cp", c -> Paint.metal(c, Pal.ramp(0xE09068, 5, 0.25f))), mg = Maq.t("cin_roda_mg", c -> Paint.obsidiana(c, Pal.ramp(0x3A2A34, 5, 0.3f), 0xFF7A2A)), mq = Maq.t("cin_roda_mq", c -> Paint.magma(c, Pal.ramp(0x4A2A2A, 5, 0.3f), Pal.ramp(0xFF8A2A, 5, 0.3f))), es = Maq.t("cin_roda_es", c -> Paint.metal(c, Pal.ramp(0x4A4AA0, 5, 0.35f))), ep = Maq.t("cin_roda_ep", c -> { Paint.metal(c, Pal.ramp(0x7A6AF0, 5, 0.35f)); for (int i = 0; i < 7; i++) c.set(c.r.nextInt(16), c.r.nextInt(16), 0xFFFFFFFF); });
        r2(new RodaLiq("roda_dagua", "Roda d'Água", false, 0, 8, 256), md, mp); r2(new RodaLiq("roda_dagua_grande", "Roda d'Água Grande", true, 0, 4, 512), md, mp); r2(new RodaLiq("roda_dagua_cobre", "Roda d'Água de Cobre", false, 0, 16, 768), cb, cp); r2(new RodaLiq("roda_magma", "Roda de Magma", false, 1, 16, 1536), mg, mq); r2(new RodaLiq("roda_estelar", "Roda Estelar", true, 2, 32, 4096), es, ep);
        casco(Maq.r(new Rolamento("rolamento_moinho", "Rolamento de Moinho", true)), "rolm", Mach.MADEIRA, "eixo", "liso", "alvo", 0xD9A94A); Blocks.get("rolamento_moinho").dica("Prenda madeira e 8+ panos na frente e toque: vento vira força"); casco(Maq.r(new Rolamento("rolamento", "Rolamento Mecânico", false)), "rolb", Mach.LATAO, "eixo", "liso", "alvo", 0xD9A94A); Blocks.get("rolamento").dica("Gira a construção presa na frente");
        casco(Maq.r(new Motor("motor_criativo", "Motor Criativo", 0)), "motc", Mach.ARCANO, "nucleo", "bobina", "eixo", 0xC060F0); Blocks.get("motor_criativo").dica("Força infinita (só no modo criativo)"); casco(Maq.r(new Motor("motor_eletrico", "Motor Elétrico", 24000)), "mote", Mach.ACO, "grade", "bobina", "eixo", 0xE0803A); Blocks.get("motor_eletrico").dica("Eletricidade vira rotação"); casco(Maq.r(new Dinamo()), "dina", Mach.COBRE, "bobina", "medidor", "eixo", 0xE0B040); Blocks.get("dinamo").dica("Rotação vira eletricidade: 0,75 E por RPM");
        int i = 0; for (String[] q : new String[][]{{"branco", "Branco", "EDE4CF"}, {"vermelho", "Vermelho", "C8453A"}, {"azul", "Azul", "4A78C8"}, {"amarelo", "Amarelo", "E8C040"}}) { final int cor = Integer.parseInt(q[2], 16); Block p = Maq.r(new Pano("pano_" + q[0], "Pano de Moinho " + q[1])); p.tex(Maq.t("pano_" + q[0], c -> { Paint.la(c, Pal.ramp(cor, 5, 0.16f)); c.frame(0, 0, 15, 15, 0xFF7A5230); c.line(0, 0, 15, 15, 0xFF8A6238); })); p.fam("pano"); }
    }
    private static void r2(RodaLiq b, int a, int p) { Maq.r(b).tex(a); b.tex[1] = p; }
    /** Vela de moinho: placa fina. */
    static final class Pano extends Block { Pano(String k, String n) { super(k, n); orient(O_FRENTE6); forma(new Shapes.Caixas(Shapes.cx(0, 0, 6.6f, 16, 16, 9.4f))).vazado(OPACO).d(0.5f, 1).som(Mat.LA).fogo().dica("Pá do moinho: a cada 8, +1 RPM"); } }
}
