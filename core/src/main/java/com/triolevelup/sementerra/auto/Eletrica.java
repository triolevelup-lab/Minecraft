package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.auto.Maquinas.Bordo;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Nature;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.Peca;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.List;

/** Eletricidade: geradores, cabos, acumuladores e as máquinas que gastam energia (E por tick). */
public final class Eletrica {
    private Eletrica() {}

    // ------------------------------------------------------------------ geradores
    abstract static class GeraBE extends MaqBE {
        /** E por tick neste momento. */
        int agora; private int agSync; GeraBE(int cap) { enMax = cap; }
        @Override public int papel() { return Maq.GERA; } @Override public int recebe(int q) { return 0; }
        protected boolean cheio() { return en >= enMax; }
        protected void produz(int q) { if (q > 0) en = Math.min(enMax, en + q); if (en > 0) en -= Maq.empurra(w, this, Math.min(en, Math.max(q * 4, 80))); if (q != agora) agora = q; if (agora != agSync && (w.tempo + x + z) % 10 == 0) sincronizar(); if (q > 0 && w.tempo % 100 == 0) marcar(); }
        @Override public Data sync() { agSync = agora; Data d = super.sync(); if (agora != 0) d.put("g", agora); return d; } @Override public void lerSync(Data d) { super.lerSync(d); agora = d.i("g"); }
        @Override public String info() { return (agora > 0 ? "§a+" + agora + " E/t§7  " : "§7parado  ") + super.info(); }
        @Override public int medida() { return Math.min(15, (int) (en * 15L / enMax)); }
    }
    static final class CarvaoBE extends GeraBE {
        int queima, queimaMax = 1; CarvaoBE() { super(20000); inv = new Inv(1) { @Override public boolean aceita(int i, ItemStack s) { return s.item.combustivel > 0; } @Override public boolean extrai(int i) { return it[0] != null && it[0].item.combustivel <= 0; } }; }
        @Override public void tick() {
            super.tick(); if (queima <= 0 && !cheio()) { ItemStack c = inv.get(0); if (c != null && c.item.combustivel > 0) { queima = queimaMax = Math.max(5, c.item.combustivel / 4); String dv = c.item.devolve; c.n--; inv.set(0, c.n > 0 ? c : dv != null ? ItemStack.of(dv) : null); } } boolean on = queima > 0; if (on) queima--; ligar(on); produz(on ? 40 : 0);
            if (on && w.tempo % 12 == 0) { w.fx(Fxs.FUMACA, x + 0.5, y + 1.05, z + 0.5, 1, 0.15f, 0.03f, 0); if (w.tempo % 48 == 0) w.som(Som.FORNALHA, x + 0.5, y + 0.5, z + 0.5, 0.5f, 0.8f); }
        }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 5) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = queima; val[3] = queimaMax; val[4] = agora; } }; m.energia(150, 18, 0).s(0, 80, 46).fogo(81, 28, 2).texto(100, 50, 48, "%d E/t", 4, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("q", queima).put("qm", queimaMax); } @Override public void carregar(Data d) { super.carregar(d); queima = d.i("q"); queimaMax = Math.max(1, d.i("qm", 1)); }
    }
    /** Queima líquidos: combustível refinado, óleo, seiva; ou aproveita o calor da lava. */
    static final class LiquidoBE extends GeraBE {
        final boolean geo; private float resto; LiquidoBE(boolean g) { super(g ? 40000 : 80000); geo = g; fMax = 8000; }
        private static int rende(int f) { return f == Fluidos.COMBUSTIVEL ? 200 : f == Fluidos.OLEO ? 60 : f == Fluidos.SEIVA ? 30 : 0; }
        @Override protected boolean aceitaF(int f) { return geo ? f == Fluidos.LAVA : rende(f) > 0; }
        @Override public void tick() {
            super.tick(); int pot = 0; if (fq > 0 && !cheio()) { int k = geo ? 60 : rende(ft); pot = geo ? 60 : Math.round(k * 0.8f); resto -= pot; while (resto < 0 && fq > 0) { tira(1); resto += k; } } if (geo) { if (w.tempo % 20 == 0) perto = quentes(); if (!cheio()) pot += perto * 5; } ligar(pot > 0); produz(pot);
            if (pot > 0 && !geo) { if (w.tempo % 8 == 0) w.fx(Fxs.FUMACA, x + 0.5, y + 1.1, z + 0.5, 1, 0.1f, 0.06f, 0); if (w.tempo % 24 == 0) w.som(Som.MOTOR, x + 0.5, y + 0.5, z + 0.5, 0.45f, 0.8f); } else if (pot > 0 && w.tempo % 40 == 0) w.fx(Fxs.CHAMA, x + 0.5, y + 1.05, z + 0.5, 1, 0.2f, 0.02f, 0);
        }
        private int perto; private int quentes() { int n = 0; for (int d = 0; d < 6; d++) { int Y = y + Dir.Y[d]; if (Y < 0 || Y > 255) continue; Block b = w.bloco(x + Dir.X[d], Y, z + Dir.Z[d]); if (b == Blocks.LAVA) n += 2; else if (b.key.equals("magma") || b.key.startsWith("magma")) n++; } return n; }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 5) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = fq; val[3] = ft; val[4] = agora; } }; m.energia(150, 18, 0).tanque(20, 18, 2, fMax).texto(48, 22, 96, geo ? "Lava no tanque, ou lava e magma encostados" : "Combustível rende 200 E por mB; óleo 60; seiva 30", -1, -1).texto(48, 60, 90, "%d E/t", 4, -1).mochila(); return m; }
    }
    static final class SolarBE extends GeraBE {
        final int pot; private int q; SolarBE(int p) { super(p * 200); pot = p; }
        @Override public void tick() { super.tick(); if ((w.tempo + x * 3 + z) % 20 == 0 || q < 0) { float s = w.sol(); q = s < 0.15f || !w.veCeu(x, y + 1, z) ? 0 : Math.round(pot * s); } produz(cheio() ? 0 : q); }
    }
    static final class EolicaBE extends GeraBE {
        private float livre = 1, rSync; EolicaBE() { super(20000); }
        @Override public float alcance() { return 5; }
        @Override public void tick() {
            super.tick(); if ((w.tempo + x + z * 3) % 40 == 0 || rpm == 0 && livre == 1) { int f = meta() & 7, n = 0; int sx = Dir.X[f] == 0 ? 1 : 0, sz = 1 - sx; for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (!w.bloco(x + Dir.X[f] + sx * a, Mth.clamp(y + b, 0, 255), z + Dir.Z[f] + sz * a).solido) n++; livre = Math.max(0, (n - 4) / 5f); if (!w.dim.temCeu) livre *= 0.4f; }
            float alt = Mth.clamp((y - 58) / 90f, 0.08f, 1), v = (0.75f + 0.25f * Mth.sin(w.tempo / 900f + x * 0.01f)) * (1 + w.chuva * 0.4f + w.trovao * 0.6f); int pot = cheio() ? 0 : Math.round(70 * alt * v * livre); produz(pot); float r = Math.round(alt * v * livre * 40); if (Math.abs(r - rSync) >= 3 || r == 0 != (rSync == 0)) { rSync = rpm = r; sincronizar(); } if (pot > 20 && w.tempo % 60 == 0) w.som(Som.VENTO, x + 0.5, y + 0.5, z + 0.5, 0.3f, 0.8f);
        }
    }
    static final class Eolica extends Maq.Bloco implements Montagem.Movel {
        Eolica() { super("turbina_eolica", "Turbina Eólica", EolicaBE::new); orient(O_FRENTE4); semTela(); movel = Rodas.TURBINA.para(2); forma(new Shapes.Caixas(Shapes.cx(4, 4, 3, 12, 12, 16), Shapes.cx(6, 0, 6, 10, 4, 10))).vazado(OPACO); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { Rodas.rumo(d, m & 7, Rodas.ang(rpm)); d.forma(Rodas.TURBINA, this, 0); }
    }
    /** Reator: muita energia, mas esquenta. Sem água, derrete. */
    static final class ReatorBE extends GeraBE {
        float calor, vida = 1; private int calSync; ReatorBE() { super(4000000); fMax = 16000; inv = new Inv(4) { @Override public boolean aceita(int i, ItemStack s) { return s.item.key.equals("barra_uranio") && it[i] == null; } @Override public int limite() { return 1; } @Override public boolean extrai(int i) { return false; } }; }
        @Override protected boolean aceitaF(int f) { return f == Fluidos.AGUA; }
        int barras() { int n = 0; for (int i = 0; i < 4; i++) if (inv.get(i) != null) n++; return n; }
        @Override public void tick() {
            super.tick(); int n = barras(); boolean on = n > 0 && !cheio() && w.sinalEm(x, y, z) == 0; int pot = 0; if (on) { pot = Math.round(260 * n * (1 + 0.15f * (n - 1))); calor += n * 0.55f; vida -= n / 144000f; if (vida <= 0) { vida = 1; for (int i = 3; i >= 0; i--) if (inv.get(i) != null) { inv.set(i, null); break; } } }
            calor -= 0.12f + calor * 0.0002f; for (int k = 0; k < 4 && fq > 0 && calor > 40; k++) { tira(1); calor -= 0.7f; } calor = Math.max(0, calor); ligar(on); produz(pot);
            if (on && w.tempo % 30 == 0) w.som(Som.MAQUINA, x + 0.5, y + 0.5, z + 0.5, 0.6f, 0.5f + calor / 1000); if (calor > 200 && w.tempo % 6 == 0 && fq > 0) w.fx(Fxs.VAPOR, x + 0.5, y + 1.1, z + 0.5, 2, 0.3f, 0.06f, 0);
            if (calor > 650) { if (w.tempo % 20 == 0) { w.som(Som.SINO, x + 0.5, y + 0.5, z + 0.5, 2, 0.6f); w.fx(Fxs.FUMACA, x + 0.5, y + 1, z + 0.5, 10, 0.6f, 0.08f, 0); for (Entity e : w.perto(x + 0.5, y + 0.5, z + 0.5, 6, null)) if (e instanceof Living) ((Living) e).efeito(Fx.VENENO, 100, 0); } }
            if (calor >= 1000) { World q = w; double X = x + 0.5, Y = y + 0.5, Z = z + 0.5; for (int i = 0; i < 4; i++) inv.it[i] = null; q.por(x, y, z, 0, 0, true); q.explodir(null, X, Y, Z, 5 + n * 2, true); for (Entity e : q.perto(X, Y, Z, 18, null)) if (e instanceof Living) ((Living) e).efeito(Fx.DEFINHAR, 400, 1); return; }
            if (Math.abs(calor - calSync) > 25) { calSync = (int) calor; sincronizar(); }
        }
        @Override public Data sync() { return super.sync().put("ca", calor); } @Override public void lerSync(Data d) { super.lerSync(d); calor = d.f("ca"); }
        @Override public String info() { return super.info() + (calor > 650 ? "  §cCALOR " : "  §6calor ") + (int) (calor / 10) + "%"; }
        @Override public int medida() { return Math.min(15, (int) (calor / 1000 * 15)); }
        @Override public void salvar(Data d) { super.salvar(d); d.put("ca", calor).put("vi", vida); } @Override public void carregar(Data d) { super.carregar(d); calor = d.f("ca"); vida = d.f("vi", 1); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 9) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = fq; val[3] = ft; val[4] = agora; val[5] = (int) calor; val[6] = 1000; val[7] = (int) (vida * 100); val[8] = calor > 650 ? 2 : barras() == 0 ? 0 : w.sinalEm(x, y, z) > 0 ? 3 : 1; } }; m.energia(154, 18, 0).tanque(10, 18, 2, fMax); m.quadro(inv, 0, 2, 2, 46, 24); m.barra(88, 18, 12, 52, 5, 0xF08020, "Calor"); m.texto(103, 22, 50, "%d E/t", 4, -1).texto(103, 36, 50, "Barra", -1, -1).texto(103, 47, 50, "%d%", 7, -1); m.diz(46, 73, 122, 8, "Sem combustível", "§aFuncionando", "§cSUPERAQUECENDO!", "§ePausado por sinal"); m.mochila(); return m; }
    }
    static final class RaiosBE extends GeraBE {
        RaiosBE() { super(1000000); }
        @Override public void tick() { super.tick(); produz(0); if (w.trovao > 0.3f && w.rng.nextInt(900) == 0 && w.veCeu(x, y + 1, z)) { w.relampago(x + 0.5, y + 1.6, z + 0.5, true); en = Math.min(enMax, en + 400000); agora = 0; w.fx(Fxs.RAIO, x + 0.5, y + 1, z + 0.5, 30, 0.8f, 0.2f, 0); sincronizar(); } }
        @Override public String info() { return "§7Espera um raio numa tempestade  " + super.info().replace("§7parado  ", ""); }
    }

    // ------------------------------------------------------------------ acumuladores e lâmpada
    static final class AcumBE extends MaqBE {
        final int taxa; final boolean inf; AcumBE(int cap, int t, boolean i) { enMax = cap; taxa = t; inf = i; }
        @Override public int papel() { return Maq.GUARDA; } @Override public int recebe(int q) { return inf ? 0 : super.recebe(Math.min(q, taxa)); } @Override public void tick() { super.tick(); if (inf) en = enMax; if (en > 0) { int k = Maq.empurra(w, this, Math.min(en, taxa)); if (!inf) en -= k; } if (w.tempo % 10 == 0) { int n = Math.min(8, (int) (en * 8L / enMax + (en > 0 ? 0.99 : 0))); if (n != meta()) w.porMeta(x, y, z, n); } if (w.tempo % 100 == 0) marcar(); }
        @Override public Menu menu(Player p) { return null; }
    }
    static final class Acum extends Maq.Bloco {
        final int cap, taxa; Acum(String k, String n, int cap, int taxa, int casco, int cor) { super(k, n, null); this.cap = cap; this.taxa = taxa; semTela(); int[] g = new int[9]; for (int i = 0; i < 9; i++) { final int q = i; g[i] = Maq.t("ac_" + k + i, c -> { Mach.face(c, casco, "liso", cor); c.rect(5, 2, 10, 13, 0xFF15171E); for (int j = 0; j < 8; j++) { int y = 12 - j - j / 4 * 0; boolean on = j < q; c.rect(6, y - (j > 0 ? 0 : 0), 9, y, on ? Maq.a(Mth.mix(cor, j % 2 == 0 ? 0xFFFFFF : cor, 0.35f)) : 0xFF23262F); } }); } estagios = g; int t = Maq.t("ac_" + k + "_t", c -> Mach.face(c, casco, "raio", cor)); tex(g[0]); tex[0] = tex[1] = t; }
        @Override public BlockEntity novaEntidade() { return new AcumBE(cap, taxa, key.equals("acumulador_criativo")); }
        @Override public int face(int m, int d) { return d < 2 ? tex[d] : estagios[Math.min(8, m & 15)]; } @Override public int giro(int m, int d) { return 0; } @Override public int luz(int m) { return (m & 15) > 0 ? 2 << 8 | 2 << 4 | 3 : 0; }
        // a carga vai junto com o bloco quebrado
        @Override public void drops(World w, int x, int y, int z, int m, ItemStack f, com.triolevelup.sementerra.util.Rng r, List<ItemStack> o) { ItemStack s = ItemStack.of(key); BlockEntity e = w.be(x, y, z); if (e instanceof AcumBE && ((AcumBE) e).en > 0 && !((AcumBE) e).inf) s.tag().put("carga", ((AcumBE) e).en); o.add(s); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { super.colocado(w, x, y, z, m, p, s); BlockEntity e = w.be(x, y, z); if (s != null && s.tag != null && e instanceof AcumBE) { ((AcumBE) e).en = Math.min(cap, s.tag.i("carga")); e.sincronizar(); } }
    }
    static void chapa(com.triolevelup.sementerra.tex.Canvas c, int rgb) { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, Maq.a(Mth.shade(rgb, 0.94f + 0.12f * c.r.nextFloat()))); }
    static final int[] CORES = {0xFFF6E0, 0xFF5040, 0xFFA030, 0xFFF050, 0x50F060, 0x40D8F0, 0x5070FF, 0xE060F0};
    static final class LampBE extends MaqBE { LampBE() { enMax = 200; } @Override public void tick() { boolean on = en > 0 && w.sinalEm(x, y, z) == 0; if (on) en--; int m = meta(); if (on != ((m & 8) != 0) && w.tempo % 4 == 0) w.porMeta(x, y, z, m & 7 | (on ? 8 : 0)); } @Override public String info() { return ligada() ? "§7use para mudar a cor" : "§7sem energia"; }
        @Override public boolean mao(Player p, int f) { if (p.naMao() != null && p.naMao().item.bloco != null && !p.agachado) return false; int m = meta(); w.porMeta(x, y, z, m & 8 | (m + 1 & 7)); w.som(Som.ALAVANCA, x + 0.5, y + 0.5, z + 0.5, 0.4f, 1.4f); return true; } }
    static final class Lamp extends Maq.Bloco {
        Lamp() { super("lampada_eletrica", "Lâmpada Elétrica", LampBE::new); d(0.6f, 2).som(Mat.VIDRO); semTela(); int[] on = new int[8]; for (int i = 0; i < 8; i++) { final int c0 = CORES[i]; on[i] = Maq.t("lampe_" + i, c -> { chapa(c, c0); c.frame(0, 0, 15, 15, 0xFF8A9098); c.rect(4, 4, 11, 11, Maq.a(Mth.mix(c0, 0xFFFFFF, 0.5f))); }); } estagios = on; int[] of = new int[8]; for (int i = 0; i < 8; i++) { final int c0 = CORES[i]; of[i] = Maq.t("lampd_" + i, c -> { chapa(c, Mth.shade(c0, 0.42f)); c.frame(0, 0, 15, 15, 0xFF6A7078); c.rect(4, 4, 11, 11, Maq.a(Mth.shade(c0, 0.52f))); }); } apagada = of; tex(of[0]); }
        final int[] apagada; @Override public int face(int m, int d) { return ((m & 8) != 0 ? estagios : apagada)[m & 7]; } @Override public int giro(int m, int d) { return 0; } @Override public int metaVitrine() { return 8; }
        @Override public int luz(int m) { if ((m & 8) == 0) return 0; int c = CORES[m & 7]; return Math.round((c >> 16 & 255) / 17f) << 8 | Math.round((c >> 8 & 255) / 17f) << 4 | Math.round((c & 255) / 17f); }
    }

    // ------------------------------------------------------------------ carregador
    static final class CarregaBE extends MaqBE {
        CarregaBE() { enMax = 50000; inv = new Inv(4) { @Override public boolean aceita(int i, ItemStack s) { return s.item.energiaMax > 0 && it[i] == null; } @Override public boolean extrai(int i) { return it[i] != null && Item.energia(it[i]) >= it[i].item.energiaMax; } }; }
        private String vistoS = ""; private ItemStack visto;
        @Override public void tick() { super.tick(); boolean on = false; for (int i = 0; i < 4 && en > 0; i++) { ItemStack s = inv.get(i); if (s == null) continue; int f = s.item.energiaMax - Item.energia(s); if (f <= 0) continue; int k = Math.min(Math.min(f, 250), en); s.tag().put("en", Item.energia(s) + k); en -= k; on = true; } if (on) { if (w.tempo % 10 == 0) { inv.mudar(); marcar(); w.fx(Fxs.FAGULHA, x + 0.5, y + 1.1, z + 0.5, 2, 0.25f, 0.05f, 0); } } ligar(on); if (w.tempo % 10 == 0) { String k = ""; for (int i = 0; i < 4 && k.isEmpty(); i++) if (inv.get(i) != null) k = inv.get(i).item.key; if (!k.equals(vistoS)) { vistoS = k; sincronizar(); } } }
        @Override public Data sync() { Data d = super.sync(); if (!vistoS.isEmpty()) d.put("v", vistoS); return d; } @Override public void lerSync(Data d) { super.lerSync(d); String k = d.s("v"); visto = k.isEmpty() || com.triolevelup.sementerra.item.Items.achar(k) == null ? null : ItemStack.of(k); }
        @Override public boolean desenha() { return visto != null; } @Override public void desenhar(Desenho d) { float[] m = d.matriz(); M.mover(m, 0, 0.62f + 0.04f * Mth.sin(d.tempo() * 2), 0); M.ry(m, d.tempo() * 50); M.escala(m, 0.5f); d.item(visto); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 2) { @Override public void tick() { val[0] = en; val[1] = enMax; } }; m.energia(20, 18, 0).quadro(inv, 0, 4, 1, 53, 24).texto(53, 47, 116, "Baterias, mochila a jato, ferramentas elétricas", -1, -1).mochila(); return m; }
    }

    // ------------------------------------------------------------------ perfuratriz a laser
    static class Interno implements Bordo {
        final MaqBE e; final Maquinas.Vizinhos v; Interno(MaqBE e) { this.e = e; v = new Maquinas.Vizinhos(e, -1); }
        @Override public ItemStack guarda(ItemStack s) { s = v.guarda(s); return s == null ? null : e.inv.produz(s, 0, e.inv.size()); } @Override public ItemStack semente() { return v.semente(); }
        /** Passa o que está guardado para os baús encostados. */
        void descarrega() { for (int i = 0; i < e.inv.size(); i++) { ItemStack s = e.inv.get(i); if (s == null) continue; ItemStack r = v.guarda(s); if (r != s || r != null && r.n == 0) e.inv.set(i, r); else e.inv.set(i, r); if (r != null) return; } }
        boolean cheio() { for (int i = 0; i < e.inv.size(); i++) if (e.inv.get(i) == null) return false; return true; }
    }
    static final class PerfBE extends MaqBE {
        private static final int[] LADO = {3, 5, 9, 15}; int i, py = -1, tam = 2, est; float dano; int tx, ty = -1, tz; private long ultSync; private final Interno bd;
        PerfBE() { enMax = 100000; inv = new Inv(9) { @Override public boolean aceita(int i, ItemStack s) { return false; } }; bd = new Interno(this); }
        @Override public float alcance() { return ty >= 0 ? 260 : 4; }
        private boolean pula(int X, int Y, int Z) { Block b = w.bloco(X, Y, Z); if (b.ar() || b.dureza < 0 || w.be(X, Y, Z) != null) return true; if (b.liquido) { w.por(X, Y, Z, 0, 0, false); return true; } return false; }
        @Override public void tick() {
            super.tick(); if (w.tempo % 8 == 0) bd.descarrega(); if (py < 0) py = y - 1; int n = LADO[tam], r = n / 2; est = w.sinalEm(x, y, z) > 0 ? 3 : py < 1 ? 4 : bd.cheio() ? 2 : en < 60 ? 1 : 0; if (est != 0) { ligar(false); if (ty >= 0) { ty = -1; sincronizar(); } return; }
            for (int k = 0; k < 120; k++) { if (i >= n * n) { i = 0; if (--py < 1) return; } if (!pula(x - r + i % n, py, z - r + i / n)) break; i++; dano = 0; if (k == 119) return; } int X = x - r + i % n, Z = z - r + i / n; Block b = w.bloco(X, py, Z); if (X != tx || Z != tz || py != ty) { tx = X; ty = py; tz = Z; if (w.tempo - ultSync >= 3) { ultSync = w.tempo; sincronizar(); } }
            en -= 60; ligar(true); dano += 1 / (3 + b.dureza * 3); if (w.tempo % 5 == 0) w.fx(Fxs.FAGULHA, X + 0.5, py + 1, Z + 0.5, 3, 0.3f, 0.06f, 0); if (w.tempo % 26 == 0) w.som(Som.LASER, x + 0.5, y, z + 0.5, 0.5f, 0.6f); if (dano >= 1) { dano = 0; Maquinas.minerar(w, X, py, Z, bd); i++; }
        }
        @Override public Data sync() { Data d = super.sync(); if (ty >= 0) d.put("tx", tx).put("ty", ty).put("tz", tz); d.put("ta", tam); return d; } @Override public void lerSync(Data d) { super.lerSync(d); tx = d.i("tx"); ty = d.i("ty", -1); tz = d.i("tz"); tam = d.i("ta"); }
        @Override public boolean desenha() { return ty >= 0; } @Override public void desenhar(Desenho d) { float X = tx - x, Y = ty + 0.5f - y, Z = tz - z, q = 0.04f + 0.015f * Mth.sin(d.tempo() * 30); d.feixe(0, -0.5f, 0, X, Y, Z, q, 0xFF5A30); int n = LADO[tam]; float r = n / 2f, h = -0.45f; d.feixe(-r, h, -r, r, h, -r, 0.015f, 0xF0C040); d.feixe(-r, h, r, r, h, r, 0.015f, 0xF0C040); d.feixe(-r, h, -r, -r, h, r, 0.015f, 0xF0C040); d.feixe(r, h, -r, r, h, r, 0.015f, 0xF0C040); }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 1) { tam = (tam + 1) % 4; i = 0; py = y - 1; dano = 0; sincronizar(); } }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 5) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = tam; val[3] = est; val[4] = py; } }; m.energia(154, 18, 0).quadro(inv, 0, 3, 3, 8, 18).botao(68, 18, 80, 1, 2, "Área: 3 x 3", "Área: 5 x 5", "Área: 9 x 9", "Área: 15 x 15").texto(68, 38, 80, "Altura: %d", 4, -1).diz(68, 52, 84, 3, "§aCavando", "Sem energia", "Sem lugar: encoste um baú", "Pausada por sinal", "Chegou ao fundo").mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("i", i).put("py", py).put("ta", tam); } @Override public void carregar(Data d) { super.carregar(d); i = d.i("i"); py = d.i("py", -1); tam = Mth.clamp(d.i("ta", 2), 0, 3); }
    }

    // ------------------------------------------------------------------ fazenda automática
    static final class FazBE extends MaqBE {
        private int c, est, colhidas; private final Bordo bd = new Interno(this) { @Override public ItemStack semente() { ItemStack s = Maquinas.tirarSemente(inv); return s != null ? s : super.semente(); } };
        FazBE() { enMax = 20000; inv = new Inv(9); }
        @Override public void tick() {
            super.tick(); est = w.sinalEm(x, y, z) > 0 ? 2 : en < 150 ? 1 : 0; if (est != 0) { ligar(false); return; } if (w.tempo % 4 != 0) return; en -= 8; ligar(true); c = (c + 1) % 81; int X = x - 4 + c % 9, Z = z - 4 + c / 9; if (X == x && Z == z) return;
            for (int k = 1; k >= -2; k--) { int Y = y + k; if (Y < 1 || Y > 254) continue; if (Maquinas.colher(w, X, Y, Z, bd)) { colhidas++; en -= 120; efeito(X, Y, Z); return; } Block a = w.bloco(X, Y, Z), b = w.bloco(X, Y - 1, Z); if (b == Blocks.TERRA_ARADA && a.ar()) { if (Maquinas.plantar(w, X, Y, Z, bd)) { en -= 60; efeito(X, Y, Z); } return; } if (a instanceof Nature.Cultivo) { if (w.rng.nextInt(12) == 0 && a.adubar(w, X, Y, Z, w.meta(X, Y, Z), w.rng)) { en -= 40; w.fx(Fxs.FELIZ, X + 0.5, Y + 0.4, Z + 0.5, 3, 0.4f, 0.02f, 0); } return; } }
        }
        private void efeito(int X, int Y, int Z) { w.fx(Fxs.FELIZ, X + 0.5, Y + 0.5, Z + 0.5, 4, 0.4f, 0.02f, 0); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 4) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = est; val[3] = colhidas; } }; m.energia(154, 18, 0).quadro(inv, 0, 3, 3, 8, 18).texto(68, 18, 84, "Colhe, replanta e aduba 9 x 9", -1, -1).diz(68, 44, 84, 2, "§aTrabalhando", "Sem energia", "Pausada").texto(68, 60, 84, "Colheitas: %d", 3, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("co", colhidas); } @Override public void carregar(Data d) { super.carregar(d); colhidas = d.i("co"); }
    }

    // ------------------------------------------------------------------ teleportador
    static final class TeleBE extends MaqBE {
        String canal = "1"; int carga; private Player quem; TeleBE() { enMax = 40000; }
        @Override public String textoCampo() { return canal; }
        @Override public void iniciar() { if (!w.cliente) w.teleportador(this, canal); } @Override public void sair(boolean q) { if (!w.cliente && q) w.teleportador(this, null); }
        void subiu(Player p) { if (p.agachado || p.teleChegou == Mth.key(x, y, z)) return; if (quem != p) { quem = p; carga = 0; } visto = w.tempo; }
        private long visto; private boolean saiu = true;
        @Override public void tick() {
            super.tick(); boolean em = quem != null && w.tempo - visto < 3 && !quem.morta; if (!em) { quem = null; carga = 0; saiu = true; ligar(false); return; } if (!saiu || p0 > w.tempo) return; if (en < 3000) { if (w.tempo % 40 == 0) w.aviso(quem, "§cO teleportador precisa de 3000 E"); return; } ligar(true); carga++; if (carga % 4 == 0) w.fx(Fxs.PORTAL, x + 0.5, y + 0.4, z + 0.5, 4, 0.5f, 0.12f, 0); if (carga == 5) w.som(Som.PORTAL, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1.5f);
            if (carga >= 30) { carga = 0; saiu = false; Player p = quem; quem = null; if (w.viajarTele(p, this, canal)) { en -= 3000; marcar(); } else w.aviso(p, "§eNenhum outro teleportador no canal \"" + canal + "\""); }
        }
        long p0;
        @Override public Data sync() { return super.sync().put("cn", canal); } @Override public void lerSync(Data d) { super.lerSync(d); canal = d.s("cn", "1"); }
        @Override public String info() { return "§dcanal " + canal + "  " + super.info(); }
        @Override public void acao(Player p, int a, int v, String t) { if (t != null) { canal = t.trim().isEmpty() ? "1" : t.trim().length() > 16 ? t.trim().substring(0, 16) : t.trim(); w.teleportador(this, canal); sincronizar(); marcar(); } }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 2) { @Override public void tick() { val[0] = en; val[1] = enMax; } }; m.energia(20, 18, 0).texto(44, 19, 110, "Nome do canal", -1, -1).campo(44, 30, 122, 1).texto(44, 49, 124, "Fique em cima por 1,5 s. O mesmo canal liga até dimensões diferentes", -1, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("cn", canal); } @Override public void carregar(Data d) { super.carregar(d); canal = d.s("cn", "1"); }
    }
    static final class Tele extends Maq.Bloco {
        Tele() { super("teleportador", "Teleportador", TeleBE::new); forma(new Shapes.Altura(4)).vazado(OPACO); brilha(9, 5, 14); }
        @Override public void pisar(World w, int x, int y, int z, int m, Entity e) { if (w.cliente || !(e instanceof Player)) return; BlockEntity q = w.be(x, y, z); if (q instanceof TeleBE) ((TeleBE) q).subiu((Player) e); }
    }

    // ------------------------------------------------------------------ defesa
    static final class TeslaBE extends MaqBE {
        float ax, ay, az; int quando; private long fim; private float mostra; TeslaBE() { enMax = 40000; }
        @Override public float alcance() { return 14; }
        @Override public void tick() {
            super.tick(); if (quando != 0 && w.tempo > fim) { quando = 0; sincronizar(); } if (w.tempo % 12 != 0) return; boolean pronta = en >= 500 && w.sinalEm(x, y, z) == 0; ligar(pronta); if (!pronta) return; Mob m = null; double dm = 13 * 13; for (Entity e : w.perto(x + 0.5, y + 1.6, z + 0.5, 13, null)) if (e instanceof Mob && !((Mob) e).manso && (((Mob) e).indole == Species.HOSTIL || ((Mob) e).alvo instanceof Player)) { double d = e.dist2(x + 0.5, y + 1.6, z + 0.5); if (d < dm && w.visivel(x + 0.5, y + 1.9, z + 0.5, e.x, e.y + e.alt * 0.6, e.z)) { dm = d; m = (Mob) e; } }
            if (m == null) return; en -= 500; ax = (float) (m.x - x - 0.5); ay = (float) (m.y + m.alt * 0.6 - y - 0.5); az = (float) (m.z - z - 0.5); quando = 1; fim = w.tempo + 4; m.ferir(7, null, "raio"); m.efeito(Fx.CHOQUE, 30, 0); w.som(Som.CHOQUE, x + 0.5, y + 1.6, z + 0.5, 0.9f, 1); w.fx(Fxs.RAIO, m.x, m.y + m.alt / 2, m.z, 10, 0.4f, 0.1f, 0); sincronizar();
        }
        @Override public Data sync() { Data d = super.sync(); if (quando != 0) d.put("ax", ax).put("ay", ay).put("az", az).put("q", 1); return d; } @Override public void lerSync(Data d) { super.lerSync(d); if (d.i("q") != 0) { ax = d.f("ax"); ay = d.f("ay"); az = d.f("az"); mostra = 0.3f; } }
        @Override public void animar(float dt) { if (mostra > 0) mostra -= dt; } @Override public boolean desenha() { return mostra > 0 || ligada(); }
        @Override public void desenhar(Desenho d) { com.triolevelup.sementerra.util.Rng r = new com.triolevelup.sementerra.util.Rng((long) (d.tempo() * 24) * 7919 + x * 31L + z); if (mostra > 0) raio(d, r, 0, 1.4f, 0, ax, ay, az, 9, 0.35f); else if (r.nextInt(3) == 0) { float a = r.nextFloat() * Mth.TAU; raio(d, r, 0, 1.45f, 0, Mth.cos(a) * 0.55f, 0.9f + r.nextFloat() * 0.7f, Mth.sin(a) * 0.55f, 4, 0.12f); } }
    }
    static void raio(Desenho d, com.triolevelup.sementerra.util.Rng r, float x0, float y0, float z0, float x1, float y1, float z1, int n, float torto) { float a = x0, b = y0, c = z0; for (int i = 1; i <= n; i++) { float t = i / (float) n, k = i == n ? 0 : torto; float X = x0 + (x1 - x0) * t + (r.nextFloat() - 0.5f) * 2 * k, Y = y0 + (y1 - y0) * t + (r.nextFloat() - 0.5f) * 2 * k, Z = z0 + (z1 - z0) * t + (r.nextFloat() - 0.5f) * 2 * k; d.feixe(a, b, c, X, Y, Z, 0.025f, 0x9AD8FF); a = X; b = Y; c = Z; } }
    static final class CercaBE extends MaqBE {
        CercaBE() { enMax = 600; } @Override public void tick() { if ((w.tempo + x + z) % 8 != 0 || en < 40) return; for (int d = 2; d < 6; d++) { BlockEntity v = w.be(x + Dir.X[d], y, z + Dir.Z[d]); if (v instanceof CercaBE && ((CercaBE) v).en + 30 < en) { int k = (en - ((CercaBE) v).en) / 3; en -= k; ((CercaBE) v).en += k; } } BlockEntity c = y < 255 ? w.be(x, y + 1, z) : null; if (c instanceof CercaBE && ((CercaBE) c).en + 30 < en) { int k = (en - ((CercaBE) c).en) / 3; en -= k; ((CercaBE) c).en += k; } if (w.rng.nextInt(60) == 0) w.fx(Fxs.RAIO, x + 0.5, y + 0.9, z + 0.5, 1, 0.3f, 0.02f, 0); }
        @Override public String info() { return en >= 100 ? "§eeletrificada" : "§7sem energia"; } @Override protected boolean mostraDados() { return true; }
    }
    static final class Cerca extends Maq.Bloco {
        Cerca() { super("cerca_eletrica", "Cerca Elétrica", CercaBE::new); semTela(); forma(Shapes.CERCA).opac(0); fam("cerca_eletrica"); }
        @Override public void tocar(World w, int x, int y, int z, int m, Entity e) { if (w.cliente || !(e instanceof Living)) return; BlockEntity b = w.be(x, y, z); if (!(b instanceof CercaBE) || ((CercaBE) b).en < 100) return; if (e.ferir(4, null, "raio")) { ((CercaBE) b).en -= 100; ((Living) e).empurrar((float) (e.x - x - 0.5), (float) (e.z - z - 0.5), 0.6f); w.som(Som.CHOQUE, x + 0.5, y + 0.5, z + 0.5, 0.7f, 1.3f); w.fx(Fxs.RAIO, e.x, e.y + 0.6, e.z, 8, 0.4f, 0.1f, 0); } }
    }
    static final class CampoBE extends MaqBE {
        int raio = 6; CampoBE() { enMax = 100000; } @Override public float alcance() { return raio + 3; }
        @Override public void tick() {
            super.tick(); boolean on = en >= 40 && w.sinalEm(x, y, z) == 0; ligar(on); if (!on || !ligada()) return; en -= 8 + raio * 4; double X = x + 0.5, Y = y + 0.5, Z = z + 0.5, r = raio + 0.5; for (Entity e : w.naCaixa(X - r - 1, Y - r - 1, Z - r - 1, X + r + 1, Y + r + 1, Z + r + 1, null)) {
                if (e instanceof Projetil && !((Projetil) e).preso && ((Projetil) e).autor instanceof Mob && !((Mob) ((Projetil) e).autor).manso) { e.morta = true; w.fx(Fxs.RAIO, e.x, e.y, e.z, 6, 0.2f, 0.05f, 0); continue; } if (!(e instanceof Mob) || ((Mob) e).manso || ((Mob) e).indole != Species.HOSTIL) continue; double a = e.x - X, c = e.z - Z, k = Math.max(0.2, Math.sqrt(a * a + c * c)); e.vx += a / k * 0.35; e.vz += c / k * 0.35; if (w.tempo % 10 == 0) { e.ferir(1, null, "raio"); w.fx(Fxs.RAIO, e.x, e.y + 0.5, e.z, 4, 0.3f, 0.05f, 0); }
            } if (w.tempo % 80 == 0) w.som(Som.MAQUINA, X, Y, Z, 0.4f, 1.6f);
        }
        @Override public boolean desenha() { return ligada(); }
        @Override public void desenhar(Desenho d) { float r = (raio + 0.5f) * 16, p = 0.5f + 0.5f * Mth.sin(d.tempo() * 2); d.matriz(); d.cheio(Maq.t("campo", null), 8 - r, 8 - r, 8 - r, 8 + r, 8 + r, 8 + r, 0x60B8FF, 26 + (int) (p * 22), true); float q = r / 16; int c = 0x58B0F0; for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2) { d.feixe(-q, i * q, j * q, q, i * q, j * q, 0.012f, c); d.feixe(i * q, -q, j * q, i * q, q, j * q, 0.012f, c); d.feixe(i * q, j * q, -q, i * q, j * q, q, 0.012f, c); } }
        @Override public Data sync() { return super.sync().put("ra", raio); } @Override public void lerSync(Data d) { super.lerSync(d); raio = d.i("ra", 6); }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 1) { raio = raio >= 12 ? 4 : raio + 2; sincronizar(); marcar(); } }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 4) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = (raio - 4) / 2; val[3] = 8 + raio * 4; } }; m.energia(20, 18, 0).botao(48, 20, 110, 1, 2, "Raio: 4 blocos", "Raio: 6 blocos", "Raio: 8 blocos", "Raio: 10 blocos", "Raio: 12 blocos").texto(48, 40, 110, "Gasta %d E por tick", 3, -1).texto(48, 52, 116, "Empurra monstros e apaga projéteis", -1, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("ra", raio); } @Override public void carregar(Data d) { super.carregar(d); raio = Mth.clamp(d.i("ra", 6), 4, 12); }
    }

    // ------------------------------------------------------------------ utilidades
    static final class ClimaBE extends MaqBE {
        ClimaBE() { enMax = 300000; }
        @Override public void acao(Player p, int a, int v, String t) { if (a < 1 || a > 3) return; if (!w.dim.temCeu) { w.aviso(p, "§cAqui não há céu"); return; } if (en < 200000) { w.aviso(p, "§cPrecisa de 200000 E"); return; } en -= 200000; w.clima(a - 1); w.som(Som.TROVAO, x + 0.5, y + 1, z + 0.5, 1, 1.4f); w.fx(Fxs.MAGIA, x + 0.5, y + 1.5, z + 0.5, 60, 0.5f, 0.4f, 0x80D0FF); w.aviso(p, "§aO céu responde à máquina…"); sincronizar(); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 2) { @Override public void tick() { val[0] = en; val[1] = enMax; } }; m.energia(20, 18, 0).botao(48, 18, 100, 1, -1, "Abrir o sol").botao(48, 34, 100, 2, -1, "Fazer chover").botao(48, 50, 100, 3, -1, "Chamar tempestade").texto(48, 68, 110, "200 mil E por mudança", -1, -1).mochila(); return m; }
    }
    static final class RochaBE extends MaqBE {
        static final String[] QUE = {"pedregulho", "cascalho", "areia", "terra", "obsidiana"}; static final int[] CUSTO = {10, 14, 18, 24, 120}; int q; private final Interno bd;
        RochaBE() { enMax = 10000; inv = new Inv(3) { @Override public boolean aceita(int i, ItemStack s) { return false; } }; bd = new Interno(this); }
        @Override public void tick() { super.tick(); if (w.tempo % 8 == 0) bd.descarrega(); boolean on = en >= CUSTO[q] && !(bd.cheio() && (inv.get(2) == null || !inv.get(2).item.key.equals(QUE[q]) || inv.get(2).n >= 64)) && w.sinalEm(x, y, z) == 0; ligar(on); if (!on) return; en -= CUSTO[q]; if (++prog >= 20) { prog = 0; ItemStack s = bd.guarda(ItemStack.of(QUE[q])); w.som(Som.GELO, x + 0.5, y + 0.5, z + 0.5, 0.25f, 0.7f); w.fx(Fxs.VAPOR, x + 0.5, y + 1.05, z + 0.5, 2, 0.2f, 0.03f, 0); } }
        @Override public void acao(Player p, int a, int v, String t) { if (a == 1) { q = (q + 1) % QUE.length; prog = 0; marcar(); } }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 6) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = (int) prog; val[3] = 20; val[4] = q; val[5] = CUSTO[q]; } }; m.energia(20, 18, 0).botao(42, 20, 84, 1, 4, "Pedregulho", "Cascalho", "Areia", "Terra", "Obsidiana").seta(130, 19, 2).quadro(inv, 0, 3, 1, 62, 44).texto(42, 66, 110, "Gasta %d E por tick", 5, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("qq", q); } @Override public void carregar(Data d) { super.carregar(d); q = Mth.clamp(d.i("qq"), 0, QUE.length - 1); }
    }
    static final class ImaBE extends MaqBE {
        private final Interno bd; ImaBE() { enMax = 10000; inv = new Inv(9); bd = new Interno(this); }
        @Override public void tick() { super.tick(); if (w.tempo % 8 == 0) bd.descarrega(); boolean on = en >= 6 && w.sinalEm(x, y, z) == 0; ligar(on); if (!on) return; en -= 6; double X = x + 0.5, Y = y + 0.5, Z = z + 0.5; for (Entity e : w.perto(X, Y, Z, 8, null)) if (e instanceof ItemEnt) { double a = X - e.x, b = Y - e.y, c = Z - e.z, k = Math.sqrt(a * a + b * b + c * c); if (k < 1.25) { ItemEnt i = (ItemEnt) e; ItemStack r = bd.guarda(i.st); if (r == null) { i.morta = true; w.som(Som.POP, X, Y, Z, 0.2f, 1.4f); } else i.st = r; } else { e.vx += a / k * 0.09; e.vy += b / k * 0.09 + 0.03; e.vz += c / k * 0.09; } } }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 2) { @Override public void tick() { val[0] = en; val[1] = enMax; } }; m.energia(20, 18, 0).quadro(inv, 0, 3, 3, 62, 18).texto(120, 24, 52, "Puxa itens a 8 blocos", -1, -1).mochila(); return m; }
    }

    // ------------------------------------------------------------------ registro
    private static Maq.Bloco m(String k, String n, Maq.Nova f) { return Maq.r(new Maq.Bloco(k, n, f)); }
    /** Carcaça com frente que muda quando a máquina liga. */
    static Maq.Bloco face(Maq.Bloco b, int casco, String topo, String lado, String frente, String ligada, int cor, int corOn) { Cinetica.casco(b, "el_" + b.key, casco, topo, lado, frente, cor); if (ligada != null) b.on(Maq.t("el_" + b.key + "_on", c -> Mach.face(c, casco, ligada, corOn))); return b; }
    private static void proc(String k, String n, String est, int entra, float vel, int uso, int casco, String topo, String frente, String on, int cor, int corOn, String dica) { Maq.Proc b = Maq.r(new Maq.Proc(k, n, est, entra, vel, uso, false)); face(b, casco, topo, "liso", frente, on, cor, corOn); b.brilha(corOn >> 20 & 15, corOn >> 12 & 15, corOn >> 4 & 15); b.dica(dica + ". Gasta " + uso + " E/t"); }
    static void registrar() {
        Maq.t("campo", c -> { for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, 0xFFFFFFFF); });
        Maq.Bloco b = m("gerador_carvao", "Gerador a Carvão", CarvaoBE::new); b.orient(Block.O_FRENTE4); face(b, Mach.ACO, "grade", "bobina", "forno", "forno_on", 0xC8734A, 0xFF9A2E).brilha(12, 8, 4); b.dica("40 E/t com qualquer combustível");
        b = m("gerador_combustao", "Gerador a Combustão", () -> new LiquidoBE(false)); b.orient(Block.O_FRENTE4); face(b, Mach.ACO, "grade", "listras", "ventoinha", "ventoinha", 0xE0A030, 0xFFD060).brilha(4, 3, 1); b.dica("Combustível: 160 E/t. Óleo: 48 E/t. Aceita balde e cano");
        b = m("gerador_geotermico", "Gerador Geotérmico", () -> new LiquidoBE(true)); b.orient(Block.O_FRENTE4); face(b, Mach.IGNEO, "grade", "bobina", "janela", "janela", 0x6A3020, 0xFF7A20).brilha(11, 6, 2); b.dica("60 E/t bebendo lava; +10 por lava encostada");
        for (int i = 0; i < 2; i++) { final int pot = i == 0 ? 10 : 48; Maq.Bloco s = m(i == 0 ? "painel_solar" : "painel_solar_avancado", i == 0 ? "Painel Solar" : "Painel Solar Avançado", () -> new SolarBE(pot)); s.forma(new Shapes.Altura(4)).vazado(Block.OPACO); s.semTela(); final int cs = i == 0 ? Mach.ACO : Mach.OPTICO; int tt = i == 0 ? Maq.t("solar_t", c -> Mach.face(c, cs, "solar", 0)) : Maq.t("solar2_t", c -> { Mach.face(c, cs, "solar", 0); for (int y = 1; y < 15; y++) for (int x = 1; x < 15; x++) { int q = c.get(x, y); c.set(x, y, Maq.a(Mth.mix(q & 0xFFFFFF, 0x8A3AE0, 0.35f))); } }), tl = Maq.t("solar_l" + i, c -> Mach.casco(c, cs)); s.tex(tt, tl, tl); s.dica(pot + " E/t sob o sol do meio-dia"); }
        b = Maq.r(new Eolica()); { int tl = Maq.t("eol_l", c -> Paint.metal(c, Pal.ramp(0xE8ECF0, 5, 0.12f))); b.tex(tl); b.dica("Quanto mais alto e tempestuoso, mais energia (até 100 E/t). Deixe espaço para as pás"); }
        b = m("reator_nuclear", "Reator Nuclear", ReatorBE::new); b.orient(Block.O_FRENTE4); face(b, Mach.ESCURO, "nucleo", "listras", "nucleo", "nucleo", 0x3A6A30, 0x60FF50).brilha(6, 15, 6); b.d(8, 60).dica("Até 1500 E/t. Precisa de água: a 100% de calor, explode!");
        b = m("coletor_raios", "Coletor de Raios", RaiosBE::new); b.semTela(); face(b, Mach.COBRE, "antena", "bobina", "raio", null, 0xFFE060, 0); b.dica("Atrai raios em tempestades: 400 mil E cada");
        Maq.Tubo t = Maq.r(new Maq.Tubo("cabo_cobre", "Cabo de Cobre", Maq.ENERGIA, 128, 2)); t.tex(Maq.t("cabo_c", c -> { Paint.la(c, Pal.ramp(0x2A2A30, 5, 0.2f)); c.rect(0, 7, 15, 8, 0xFFD8844A); })); t.dica("Até 128 E/t"); t = Maq.r(new Maq.Tubo("cabo_ouro", "Cabo de Ouro", Maq.ENERGIA, 512, 2.5f)); t.tex(Maq.t("cabo_o", c -> { Paint.la(c, Pal.ramp(0x4A2A2A, 5, 0.2f)); c.rect(0, 7, 15, 8, 0xFFF8D040); })); t.dica("Até 512 E/t"); t = Maq.r(new Maq.Tubo("cabo_eletro", "Cabo de Eletro", Maq.ENERGIA, 4096, 3)); t.tex(Maq.t("cabo_e", c -> { Paint.la(c, Pal.ramp(0x2A3A5A, 5, 0.2f)); c.rect(0, 6, 15, 9, 0xFF80E8FF); })); t.dica("Até 4096 E/t");
        Maq.r(new Acum("acumulador_cobre", "Acumulador de Cobre", 100000, 200, Mach.COBRE, 0xF07040)).dica("Guarda 100 mil E e não perde a carga ao ser quebrado"); Maq.r(new Acum("acumulador_ouro", "Acumulador de Ouro", 600000, 800, Mach.LATAO, 0xF0C030)).dica("Guarda 600 mil E"); Maq.r(new Acum("acumulador_eletro", "Acumulador de Eletro", 4000000, 4096, Mach.ACO, 0x50D8F8)).dica("Guarda 4 milhões de E"); Maq.r(new Acum("acumulador_criativo", "Acumulador Infinito", 10000000, 1000000, Mach.ARCANO, 0xE070FF)).dica("Energia sem fim (só no modo criativo)");
        Maq.r(new Lamp()).dica("1 E/t. Use para mudar a cor; sinal de rubrita apaga");
        proc("forno_eletrico", "Forno Elétrico", "fornalha", 1, 2, 16, Mach.ACO, "grade", "forno", "forno_on", 0xC8734A, 0xFFA040, "Funde e assa duas vezes mais rápido"); proc("forno_inducao", "Forno de Indução", "fornalha", 1, 6, 80, Mach.ESCURO, "bobina", "janela", "janela", 0x804020, 0xFF7030, "Seis vezes mais rápido"); proc("triturador_eletrico", "Triturador Elétrico", "moedor", 1, 2.5f, 24, Mach.ACO, "boca", "engrenagem", "engrenagem", 0x9AA2AC, 0xE8D060, "Minério vira dois pós"); proc("compressor", "Compressor", "prensa", 1, 2.5f, 24, Mach.ACO, "liso", "medidor", "medidor", 0xC03028, 0x40C060, "Prensa placas"); proc("serraria_eletrica", "Serraria Elétrica", "serra", 1, 3, 20, Mach.LATAO, "grade", "serra", "serra", 0xC8CDD4, 0xFFFFFF, "Mais tábuas por tronco"); proc("misturador_eletrico", "Misturador Elétrico", "misturador", 4, 2.5f, 24, Mach.COBRE, "furo", "ventoinha", "ventoinha", 0xD8DCE0, 0xFFE080, "Ligas e massas"); proc("centrifuga", "Centrífuga", "centrifuga", 1, 1, 40, Mach.OPTICO, "ventoinha", "janela", "janela", 0x4A78C8, 0x60E0FF, "Separa pós, favos e urânio"); proc("fundidora", "Fundidora de Arco", "fundidora", 3, 1.5f, 60, Mach.ESCURO, "bobina", "forno", "forno_on", 0x4A78C8, 0x80D0FF, "Ligas avançadas, com mais rendimento"); proc("extrator", "Extrator", "extrator", 1, 1.5f, 20, Mach.LATAO, "gota", "furo", "furo", 0x5AA03A, 0x80F060, "Tira corantes, látex e óleos"); proc("montadora_auto", "Montadora Automática", "montadora", 6, 1.5f, 48, Mach.ROBO, "hexa", "tela", "tela", 0x4AC0F0, 0x60FFB0, "Fabrica sozinha as receitas da montadora");
        b = m("carregador", "Carregador", CarregaBE::new); b.forma(new Shapes.Altura(13)).vazado(Block.OPACO); face(b, Mach.ACO, "raio", "bobina", "led", null, 0x50E070, 0); b.dica("Carrega baterias e ferramentas elétricas");
        b = m("perfuratriz", "Perfuratriz a Laser", PerfBE::new); face(b, Mach.LATAO, "engrenagem", "listras", "broca", null, 0xE8B030, 0); b.tex[0] = Maq.t("el_perf_b", c -> Mach.face(c, Mach.LATAO, "lente", 0xFF5030)); b.brilha(8, 3, 1).d(5, 20).dica("Cava tudo abaixo até a rocha-mãe. 60 E/t. Encoste baús");
        b = m("fazenda_auto", "Fazenda Automática", FazBE::new); face(b, Mach.ROBO, "tela", "janela", "janela", null, 0x60C040, 0); b.dica("Cuida sozinha de 9 x 9 de plantação");
        b = Maq.r(new Tele()); { int tt = Maq.t("tele_t", c -> { Mach.casco(c, Mach.ESCURO); c.disc(7.5f, 7.5f, 6, 0xFF5A2A9A); c.disc(7.5f, 7.5f, 4.2f, 0xFFB070FF); c.disc(7.5f, 7.5f, 2, 0xFFF4E8FF); }), tl = Maq.t("tele_l", c -> Mach.face(c, Mach.ESCURO, "led", 0xB070FF)); b.tex(tt, tl, tl); b.dica("Dois no mesmo canal se ligam, até entre dimensões"); }
        b = m("torre_tesla", "Torre Tesla", TeslaBE::new); b.semTela().brilha(4, 6, 10); b.forma(new Shapes.Caixas(Shapes.cx(1, 0, 1, 15, 4, 15), Shapes.cx(6, 4, 6, 10, 22, 10, 4), Shapes.cx(4.5f, 8, 4.5f, 11.5f, 10, 11.5f, 4), Shapes.cx(4.5f, 13, 4.5f, 11.5f, 15, 11.5f, 4), Shapes.cx(4, 22, 4, 12, 30, 12, 1))).vazado(Block.OPACO); { int ba = Maq.t("tes_b", c -> Mach.face(c, Mach.ACO, "listras", 0xE0B030)), bo = Maq.t("tes_c", c -> Mach.face(c, Mach.COBRE, "bobina", 0xE08040)), es = Maq.t("tes_e", c -> { Paint.metal(c, Pal.ramp(0xD8E4F0, 5, 0.15f)); }); b.tex(ba); b.tex[1] = es; b.tex[4] = bo; b.dica("Raios em monstros a até 13 blocos: 500 E cada"); }
        b = Maq.r(new Cerca()); { int cz = Maq.t("cerca_el", c -> { Paint.metal(c, Pal.ramp(0x8A9098, 5, 0.2f)); for (int y = 1; y < 16; y += 4) c.line(0, y, 15, y, 0xFFF0D040); }); b.tex(cz); b.dica("Dá choque em quem encosta. Passa energia para a cerca ao lado"); }
        b = m("campo_forca", "Gerador de Campo de Força", CampoBE::new); face(b, Mach.ACO, "nucleo", "hexa", "hexa", null, 0x60B8FF, 0); b.brilha(5, 9, 15).dica("Uma bolha que monstros não atravessam");
        b = m("controlador_clima", "Controlador do Clima", ClimaBE::new); face(b, Mach.OPTICO, "antena", "tela", "tela", null, 0x60C0F0, 0); b.dica("Sol, chuva ou tempestade por 200 mil E");
        b = m("rocheira", "Rocheira", RochaBE::new); b.orient(Block.O_FRENTE4); face(b, Mach.PEDRA, "furo", "liso", "janela", "janela", 0x3F76E4, 0xFF8030).brilha(5, 3, 1); b.dica("Fabrica pedregulho, areia, terra… para sempre");
        b = m("ima_industrial", "Ímã Industrial", ImaBE::new); face(b, Mach.ACO, "alvo", "bobina", "bobina", null, 0xD03030, 0); b.dica("Puxa itens caídos e guarda nos baús encostados");
    }
}
