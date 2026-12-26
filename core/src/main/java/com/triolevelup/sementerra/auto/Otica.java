package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Nature;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.Arrays;

/** Luz: raios de sete cores que viram em espelhos, se abrem em prismas e fazem coisas diferentes conforme a cor. */
public final class Otica {
    private Otica() {}
    /** Cor = soma de bits: 1 vermelho, 2 verde, 4 azul. */
    static final int[] COR = {0, 0xFF3A30, 0x40F050, 0xF8E040, 0x3A78FF, 0xF050F0, 0x40F0F0, 0xFFFFFF};
    static final String[] NOME = {"apagado", "vermelho: queima", "verde: faz crescer", "amarelo: assa itens", "azul: leva energia", "magenta: levita", "ciano: puxa", "branco: corta blocos"};
    private static final int[] CUSTO = {0, 20, 20, 30, 20, 30, 30, 60};
    private static final int ALC = 64;

    // ------------------------------------------------------------------ peças ópticas
    /** Um raio andando: a peça decide por onde ele sai. */
    static final class Tracado { final ArrayList<int[]> pil = new ArrayList<int[]>(); int x, y, z, resta; void sai(int d, int c, int p) { if (d >= 0 && c != 0 && p >= 8 && resta > 0 && pil.size() < 40) pil.add(new int[]{x, y, z, d, c, p, resta}); } }
    static final int ESPELHO = 0, DIVISOR = 1, PRISMA = 2, FILTRO = 3, LENTE = 4;
    /** REFLETE[orientação][direção de entrada] = direção de saída (-1 = raio paralelo ao espelho). */
    static final int[][] REFLETE = {{-1, -1, 5, 4, 3, 2}, {-1, -1, 4, 5, 2, 3}, {4, 5, -1, -1, 0, 1}, {5, 4, -1, -1, 1, 0}, {2, 3, 0, 1, -1, -1}, {3, 2, 1, 0, -1, -1}};
    static final class Peca extends Block {
        final int tipo; Peca(String k, String n, int tipo) { super(k, n); this.tipo = tipo; d(1.5f, 4).f(Tool0(), 0).som(Mat.VIDRO).fam("optica"); forma(new Moldura(tipo)).vazado(tipo == DIVISOR || tipo == PRISMA || tipo == FILTRO ? TRANSLUCIDO : RECORTE).opac(0); aba(Blocks.A_MAQUINA); }
        private static int Tool0() { return com.triolevelup.sementerra.item.Tool.PICARETA; }
        @Override public boolean interativo() { return tipo == ESPELHO || tipo == DIVISOR || tipo == FILTRO; }
        @Override public int metaVitrine() { return tipo == FILTRO ? 1 : 0; }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float hx, float hy, float hz, Player p) { if (tipo == FILTRO) return 1; if (tipo != ESPELHO && tipo != DIVISOR) return 0; float g = ((p.yaw % 180) + 180) % 180; return g < 90 ? 0 : 1; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float a, float b, float c) { if (!interativo()) return false; if (!w.cliente) { int n = tipo == FILTRO ? m % 7 + 1 : p.agachado ? (m + 5) % 6 : (m + 1) % 6; w.porMeta(x, y, z, n); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1.2f + n * 0.06f); if (tipo == FILTRO) w.aviso(p, "Deixa passar: " + NOME[n]); } return true; }
        void luz(int m, int d, int c, int p, Tracado t) {
            switch (tipo) {
                case ESPELHO: t.sai(REFLETE[m % 6][d], c, p); break;
                case DIVISOR: t.sai(d, c, p / 2); t.sai(REFLETE[m % 6][d], c, p / 2); break;
                case PRISMA: { int e = d < 2 ? 4 : Dir.rot(d, 3), r = Dir.opp(e); if (Integer.bitCount(c) > 1) { t.sai(d, c & 2, p); t.sai(e, c & 1, p); t.sai(r, c & 4, p); } else { t.sai(d, c, p / 3); t.sai(e, c, p / 3); t.sai(r, c, p / 3); } break; }
                case FILTRO: t.sai(d, c & m, p); break;
                default: t.sai(d, c, Math.min(800, p * 2));
            }
        }
    }
    /** Cubo de arestas finas com a peça óptica dentro. */
    static final class Moldura extends Shape {
        private final int tipo; Moldura(int t) { tipo = t; }
        private static final float[][] AR = {{0, 0, 0, 16, 1, 1}, {0, 15, 0, 16, 16, 1}, {0, 0, 15, 16, 1, 16}, {0, 15, 15, 16, 16, 16}, {0, 0, 1, 1, 1, 15}, {15, 0, 1, 16, 1, 15}, {0, 15, 1, 1, 16, 15}, {15, 15, 1, 16, 16, 15}, {0, 1, 0, 1, 15, 1}, {15, 1, 0, 16, 15, 1}, {0, 1, 15, 1, 15, 16}, {15, 1, 15, 16, 15, 16}};
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); for (float[] a : AR) m.caixa(b, x, y, z, 2, a[0], a[1], a[2], a[3], a[4], a[5], b.tex[0], 0xFFFFFF, Block.OPACO); int t = b.tex[1];
            if (tipo == ESPELHO || tipo == DIVISOR) { float[] p; float a = 1, c = 15; switch (meta % 6) { case 0: p = m.pontos(c, a, a, a, a, c, a, c, c, c, c, a); break; case 1: p = m.pontos(a, a, a, c, a, c, c, c, c, a, c, a); break; case 2: p = m.pontos(a, a, a, a, a, c, c, c, c, c, c, a); break; case 3: p = m.pontos(c, a, a, c, a, c, a, c, c, a, c, a); break; case 4: p = m.pontos(a, a, a, c, a, a, c, c, c, a, c, c); break; default: p = m.pontos(a, a, c, c, a, c, c, c, a, a, c, a); } m.quad(b.camada, x, y, z, p, 0, 0, 16, 16, t, 0xFFFFFF, 6, 0, true); }
            else if (tipo == PRISMA) { float r = 6.5f; for (int i = 0; i < 8; i++) { float X = (i & 1) == 0 ? 8 - r : 8 + r, Y = (i & 2) == 0 ? 8 - r : 8 + r, Z = (i & 4) == 0 ? 8 - r : 8 + r; m.quad(b.camada, x, y, z, m.pontos(X, 8, 8, 8, 8, Z, 8, Y, 8, 8, Y, 8), 0, 0, 16, 16, t, i % 3 == 0 ? 0xFFD8D8 : i % 3 == 1 ? 0xD8FFD8 : 0xD8D8FF, (i & 2) == 0 ? 0 : 1, 0, true); } }
            else if (tipo == FILTRO) m.caixa(b, x, y, z, 2, 3, 3, 3, 13, 13, 13, t, COR[meta & 7], b.camada);
            else { m.caixa(b, x, y, z, 2, 4, 4, 4, 12, 12, 12, t, 0xFFFFFF, Block.OPACO); m.caixa(b, x, y, z, 2, 6, 1, 6, 10, 15, 10, b.tex[0], 0xFFFFFF, Block.OPACO); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { Shapes.add(o, 2, 0, 0, 0, 16, 16, 16); }
    }

    /** O que sobra da cor ao atravessar um bloco comum; -1 = parou. */
    private static int atravessa(Block b, int c) {
        if (b.ar() || b.liquido || !b.solido) return c; if (!b.familia.equals("vidro") && !b.key.startsWith("vidro")) return -1; if (!b.key.startsWith("vidro_")) return c; String q = b.key.substring(6); int f = 7; for (int i = 0; i < 16; i++) if (Blocks.COR[i].equals(q)) f = new int[]{7, 3, 5, 6, 3, 2, 5, 7, 7, 6, 5, 4, 1, 2, 1, 0}[i]; c &= f; return c == 0 ? -1 : c;
    }

    // ------------------------------------------------------------------ emissor
    static final class EmissorBE extends MaqBE {
        int cor = 1; /** x0,y0,z0,x1,y1,z1 (1/16 de bloco, a partir do centro), cor, potência. */ int[] segs = new int[0]; private final ArrayList<int[]> fins = new ArrayList<int[]>(), recs = new ArrayList<int[]>(), verdes = new ArrayList<int[]>(); private float corte; private long alvoCorte = -1;
        EmissorBE() { enMax = 40000; }
        @Override public float alcance() { return segs.length > 0 ? 260 : 4; }
        private void tracar() {
            fins.clear(); recs.clear(); verdes.clear(); ArrayList<int[]> o = new ArrayList<int[]>(); Tracado t = new Tracado(); t.x = x; t.y = y; t.z = z; t.resta = ALC; t.sai(meta() & 7, cor, 100); int fr = meta() & 7; boolean pri = true;
            while (!t.pil.isEmpty() && o.size() < 60) {
                int[] r = t.pil.remove(t.pil.size() - 1); int X = r[0], Y = r[1], Z = r[2], d = r[3], c = r[4], p = r[5], n = r[6]; int[] ini = {(X - x) * 16 + (pri ? Dir.X[fr] * 7 : 0), (Y - y) * 16 + (pri ? Dir.Y[fr] * 7 : 0), (Z - z) * 16 + (pri ? Dir.Z[fr] * 7 : 0)}; pri = false; boolean acabou = false;
                while (!acabou) {
                    int ant = c; X += Dir.X[d]; Y += Dir.Y[d]; Z += Dir.Z[d]; n--; int ex = 0; if (n < 0 || Y < 0 || Y > 255 || !w.carregado(X, Z)) { acabou = true; X -= Dir.X[d]; Y -= Dir.Y[d]; Z -= Dir.Z[d]; ex = 8; }
                    else { Block b = w.bloco(X, Y, Z); if (b instanceof Peca) { acabou = true; t.x = X; t.y = Y; t.z = Z; t.resta = n; ((Peca) b).luz(w.meta(X, Y, Z), d, c, p, t); } else if (w.be(X, Y, Z) instanceof ReceptorBE) { acabou = true; ex = -8; recs.add(new int[]{X, Y, Z, c, p}); } else { int q = atravessa(b, c); if (q < 0) { acabou = true; ex = -8; fins.add(new int[]{X, Y, Z, c, p}); } else { if (q == 2 && !b.ar() && (b instanceof Nature.Cultivo || b instanceof Nature.Muda)) verdes.add(new int[]{X, Y, Z, p}); c = q; } } }
                    if (acabou || c != ant) { int fx = (X - x) * 16 + Dir.X[d] * ex, fy = (Y - y) * 16 + Dir.Y[d] * ex, fz = (Z - z) * 16 + Dir.Z[d] * ex; o.add(new int[]{ini[0], ini[1], ini[2], fx, fy, fz, ant, p}); ini = new int[]{fx, fy, fz}; }
                }
            }
            int[] q = new int[o.size() * 8]; for (int i = 0; i < o.size(); i++) System.arraycopy(o.get(i), 0, q, i * 8, 8); if (!Arrays.equals(q, segs)) { segs = q; sincronizar(); }
        }
        @Override public void tick() {
            super.tick(); boolean on = en >= CUSTO[cor] && w.sinalEm(x, y, z) == 0; ligar(on); if (!on) { if (segs.length > 0) { segs = new int[0]; sincronizar(); } return; } en -= CUSTO[cor]; if ((w.tempo + x + z) % 5 == 0) { tracar(); agir(); } if (w.tempo % 90 == 0) w.som(Som.LASER, x + 0.5, y + 0.5, z + 0.5, 0.18f, 0.5f + cor * 0.08f);
        }
        private void agir() {
            for (int[] r : recs) { BlockEntity b = w.be(r[0], r[1], r[2]); if (!(b instanceof ReceptorBE)) continue; ReceptorBE q = (ReceptorBE) b; q.recebeu(r[3], r[4]); if (r[3] == 4) { int k = Math.min(Math.min(en, 20 * r[4]), q.enMax - q.en); if (k > 0) { en -= k; q.en += k * 9 / 10; } } }
            for (int i = 0; i < segs.length; i += 8) {
                int c = segs[i + 6]; float p = segs[i + 7] / 100f; if (c == 4 || c == 0) continue; double[] a = new double[6]; for (int k = 0; k < 3; k++) { double o = k == 0 ? x + 0.5 : k == 1 ? y + 0.5 : z + 0.5, u = o + segs[i + k] / 16.0, v = o + segs[i + 3 + k] / 16.0; a[k] = Math.min(u, v) - 0.12; a[k + 3] = Math.max(u, v) + 0.12; } double dx = segs[i + 3] - segs[i], dy = segs[i + 4] - segs[i + 1], dz = segs[i + 5] - segs[i + 2], n = Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)); dx /= n; dy /= n; dz /= n;
                for (Entity e : w.naCaixa(a[0] - 0.35, a[1] - 0.4, a[2] - 0.35, a[3] + 0.35, a[4], a[5] + 0.35, null)) {
                    if (e instanceof Player && ((Player) e).espectador() || !(e instanceof ItemEnt) && (e.y + e.alt < a[1] || e.x + e.larg / 2 < a[0] || e.x - e.larg / 2 > a[3] || e.z + e.larg / 2 < a[2] || e.z - e.larg / 2 > a[5])) continue; Living l = e instanceof Living ? (Living) e : null;
                    if (c == 1 && l != null) { if (l.ferir(2 + 2 * p, null, "fogo")) l.fogo = Math.max(l.fogo, 40); } else if (c == 7 && l != null) l.ferir(3 + 3 * p, null, "magia"); else if (c == 2 && l != null) { if (w.tempo % 20 < 5) l.curar(1); if (l instanceof Mob && ((Mob) l).bebe > 1) ((Mob) l).bebe = Math.max(1, ((Mob) l).bebe - 20); }
                    else if (c == 5 && l != null) l.efeito(Fx.LEVITAR, 12, 1); else if (c == 6) { double f = 0.22; e.vx = -dx * f; e.vy = -dy * f + (dy == 0 ? 0.03 : 0); e.vz = -dz * f; w.velocidadeMudou(e); e.queda = 0; }
                    else if (c == 3 && e instanceof ItemEnt && !((ItemEnt) e).pronto) { ItemEnt t = (ItemEnt) e; Recipe r = Recipes.processo("fornalha", t.st.item); if (r == null) continue; int q = Math.min(t.st.n, (int) Math.ceil(p * 2)); ItemEnt o = new ItemEnt(r.sai.copy(r.sai.n * q)); o.pronto = true; o.pos(t.x, t.y, t.z); o.vy = 0.12; w.nascer(o); t.st.n -= q; w.evento(t, 20, t.st.n); if (t.st.n <= 0) t.morta = true; w.fx(Fxs.CHAMA, t.x, t.y + 0.2, t.z, 4, 0.1f, 0.03f, 0); w.som(Som.FOGO, t.x, t.y, t.z, 0.3f, 1.5f); }
                }
            }
            for (int[] v : verdes) if (w.rng.nextInt(24) < v[3] / 50 + 1) { Block b = w.bloco(v[0], v[1], v[2]); if (b.adubar(w, v[0], v[1], v[2], w.meta(v[0], v[1], v[2]), w.rng)) w.fx(Fxs.FELIZ, v[0] + 0.5, v[1] + 0.4, v[2] + 0.5, 3, 0.4f, 0.02f, 0); }
            for (int[] f : fins) { int X = f[0], Y = f[1], Z = f[2]; if (w.tempo % 10 < 5) w.fx(f[3] == 7 ? Fxs.FAGULHA : Fxs.LASER, X + 0.5, Y + 0.5, Z + 0.5, f[3] == 7 ? 6 : 1, 0.55f, 0.08f, COR[f[3]]); if (f[3] == 1 && w.rng.nextInt(12) == 0) { Block b = w.bloco(X, Y, Z); if (b.inflamavel && Y < 254 && w.bloco(X, Y + 1, Z).ar()) w.por(X, Y + 1, Z, Blocks.FOGO, 0); } if (f[3] != 7) continue; Block b = w.bloco(X, Y, Z); if (b.dureza < 0 || w.be(X, Y, Z) != null) continue; long k = Mth.key(X, Y, Z); if (k != alvoCorte) { alvoCorte = k; corte = 0; } corte += f[4] / 100f * 5 / (12 + b.dureza * 14); if (corte >= 1) { corte = 0; alvoCorte = -1; Maquinas.minerar(w, X, Y, Z, null); } break; }
        }
        @Override public Data sync() { Data d = super.sync().put("co", cor); if (segs.length > 0) d.put("sg", segs); return d; } @Override public void lerSync(Data d) { super.lerSync(d); cor = d.i("co", 1); segs = d.has("sg") ? d.ints("sg") : new int[0]; }
        @Override public boolean desenha() { return segs.length > 0; }
        @Override public void desenhar(Desenho d) { float q = 1 + 0.16f * Mth.sin(d.tempo() * 24); for (int i = 0; i + 7 < segs.length; i += 8) d.feixe(segs[i] / 16f, segs[i + 1] / 16f, segs[i + 2] / 16f, segs[i + 3] / 16f, segs[i + 4] / 16f, segs[i + 5] / 16f, (0.022f + 0.016f * Mth.sqrt(segs[i + 7] / 100f)) * q, COR[segs[i + 6] & 7]); }
        @Override public String info() { return "§f" + NOME[cor] + "  " + super.info(); }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 1) cor = cor % 7 + 1; else if (a == 2) cor = (cor + 5) % 7 + 1; sincronizar(); marcar(); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 4) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = cor - 1; val[3] = CUSTO[cor]; } }; String[] o = new String[7]; for (int i = 0; i < 7; i++) o[i] = NOME[i + 1].substring(0, 1).toUpperCase() + NOME[i + 1].substring(1); m.energia(20, 18, 0).botao(40, 20, 14, 2, -1, "<").botao(56, 20, 98, 1, 2, o).botao(156, 20, 14, 1, -1, ">").texto(42, 42, 120, "Gasta %d E por tick", 3, -1).texto(42, 54, 124, "Alcance de 64 blocos. Sinal de rubrita desliga", -1, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("co", cor); } @Override public void carregar(Data d) { super.carregar(d); cor = Mth.clamp(d.i("co", 1), 1, 7); }
    }

    // ------------------------------------------------------------------ receptor
    static final class ReceptorBE extends MaqBE {
        int cor, pot; private long ate; ReceptorBE() { enMax = 20000; } @Override public int papel() { return Maq.GERA; }
        void recebeu(int c, int p) { ate = w.tempo + 9; if (c != cor || p != pot) { cor = c; pot = p; sincronizar(); w.avisarVizinhos(x, y, z); } if (!ligada()) { w.porMetaAviso(x, y, z, meta() | 8); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.6f); } }
        @Override public void tick() { super.tick(); if (en > 0) en -= Maq.empurra(w, this, Math.min(en, 512)); if (ligada() && w.tempo > ate) { cor = pot = 0; w.porMetaAviso(x, y, z, meta() & 7); sincronizar(); } }
        @Override public String info() { return (cor == 0 ? "§7sem luz" : "§f" + NOME[cor] + " §7força " + pot + "%") + (en > 0 ? "  " + super.info() : ""); }
        @Override public Data sync() { return super.sync().put("co", cor).put("po", pot); } @Override public void lerSync(Data d) { super.lerSync(d); cor = d.i("co"); pot = d.i("po"); } @Override public int medida() { return cor * 2; }
    }
    static final class Receptor extends Maq.Bloco {
        Receptor() { super("receptor_laser", "Receptor de Laser", ReceptorBE::new); semTela(); }
        @Override public int sinal(World w, int x, int y, int z, int m, int lado) { return (m & 8) != 0 ? 15 : 0; } @Override public boolean ligaFio(World w, int x, int y, int z, int m, int lado) { return true; }
    }

    // ------------------------------------------------------------------ registro
    static void registrar() {
        Maq.Bloco b = Maq.r(new Maq.Bloco("emissor_laser", "Emissor de Laser", EmissorBE::new)); b.orient(Block.O_FRENTE6); Eletrica.face(b, Mach.OPTICO, "led", "listras", "lente", "lente", 0x5A6470, 0xFF6050); b.brilha(8, 4, 4).dica("Sete cores, sete efeitos. Mire com espelhos");
        final int fr = Maq.t("ot_mold", c -> Paint.metal(c, Pal.ramp(0xD8DCE4, 5, 0.16f)));
        Peca p = Maq.r(new Peca("espelho", "Espelho Óptico", ESPELHO)); p.tex(fr); p.tex[1] = Maq.t("ot_esp", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, Maq.a(Mth.mix(0xA8C8E0, 0xF4FAFF, ((x + y) % 11 < 3 ? 0.9f : 0.35f)))); c.frame(0, 0, 15, 15, 0xFF8A98A8); }); p.dica("Desvia lasers em 90°. Clique para girar, agachado gira ao contrário");
        p = Maq.r(new Peca("divisor_feixe", "Divisor de Feixe", DIVISOR)); p.tex(fr); p.tex[1] = Maq.t("ot_div", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, (x + y) % 11 < 3 ? 0xA0F4FAFF : 0x5AA8C8E0); c.frame(0, 0, 15, 15, 0xFF8A98A8); }); p.dica("Metade do raio segue, metade vira");
        p = Maq.r(new Peca("prisma_bloco", "Prisma", PRISMA)); p.tex(fr); p.tex[1] = Maq.t("ot_pri", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, (x * 2 + y) % 13 < 3 ? 0xD0FFFFFF : 0x90D8E8F8); }); p.dica("Abre o branco em vermelho, verde e azul; ou divide uma cor em três");
        p = Maq.r(new Peca("filtro_cor", "Filtro de Cor", FILTRO)); p.tex(fr); p.tex[1] = Maq.t("ot_fil", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, x + y < 10 ? 0xB0FFFFFF : 0x88F0F0F0); c.frame(0, 0, 15, 15, 0xF0FFFFFF); }); p.dica("Só deixa passar uma cor. Clique para mudar");
        p = Maq.r(new Peca("lente_corte", "Lente de Foco", LENTE)); p.tex(fr); p.tex[1] = Maq.t("ot_len", c -> { c.fill(0xFFC8D0DA); c.disc(7.5f, 7.5f, 6.5f, 0xFF6A7A8C); c.disc(7.5f, 7.5f, 5.4f, 0xFF9AD8F8); c.disc(6, 6, 2, 0xFFF4FCFF); }); p.dica("Dobra a força do raio que passa por ela");
        b = Maq.r(new Receptor()); b.orient(Block.O_FRENTE6); Eletrica.face(b, Mach.OPTICO, "liso", "listras", "alvo", "alvo", 0x4A5058, 0x60FFB0); b.brilha(3, 8, 5).dica("Emite rubrita com qualquer luz; com azul, recebe energia sem fio");
    }
}
