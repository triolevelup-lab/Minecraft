package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.BlockView;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Mat;
import com.triolevelup.sementerra.block.Nature;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;

/** Canos, tanques, bombas e vapor. */
public final class Tubulacao {
    private Tubulacao() {}

    // ------------------------------------------------------------------ canos
    static final class Valvula extends Maq.Tubo {
        Valvula() { super("valvula", "Válvula", Maq.FLUIDO, 1000, 3.4f); }
        @Override public boolean interativo() { return true; }
        @Override public boolean usar(World w, int x, int y, int z, int m, Player p, int f, float a, float b, float c) { if (!w.cliente) { w.porMeta(x, y, z, m ^ 1); Maq.mexeu(w, Maq.FLUIDO, x, y, z); w.som(Som.ALAVANCA, x + 0.5, y + 0.5, z + 0.5, 0.6f, (m & 1) == 0 ? 0.7f : 1.1f); w.aviso(p, (m & 1) == 0 ? "§cVálvula fechada" : "§aVálvula aberta"); } return true; }
        @Override public boolean passa(World w, int x, int y, int z) { return (w.meta(x, y, z) & 1) == 0 && w.sinalEm(x, y, z) == 0; }
    }

    // ------------------------------------------------------------------ tanques
    static final class TanqueBE extends MaqBE {
        TanqueBE(int cap) { fMax = cap; }
        private boolean junta(int dy) { if (y + dy < 0 || y + dy > 255) return false; BlockEntity b = w.be(x, y + dy, z); return b instanceof TanqueBE && ((TanqueBE) b).fq > 0 && ((TanqueBE) b).ft == ft; }
        @Override public void tick() { super.tick(); if (fq <= 0 || (w.tempo + x + z & 1) != 0) return; BlockEntity b = y > 0 ? w.be(x, y - 1, z) : null; if (b instanceof TanqueBE) { int k = ((TanqueBE) b).enche(ft, Math.min(fq, 2000), true); if (k > 0) tira(k); } else { int k = Maq.empurraF(w, this, ft, Math.min(fq, 400), 0); if (k > 0) tira(k); } if (w.tempo % 100 == 0) marcar(); }
        @Override public boolean desenha() { return fq > 0; }
        @Override public void desenhar(Desenho d) { float a = junta(-1) ? 0 : 0.6f, h = junta(1) ? 16 : 0.6f + 14.8f * fq / fMax; if (ft == Fluidos.VAPOR) { a = 0.6f; h = 15.4f; } d.matriz(); d.cheio(Fluidos.ladrilho(ft), 1, a, 1, 15, h, 15, Fluidos.cor(ft), ft == Fluidos.VAPOR ? 40 + 120 * fq / fMax : ft == Fluidos.AGUA ? 190 : 255, ft == Fluidos.LAVA); }
    }
    static final class Tanque extends Maq.Bloco {
        final int cap; Tanque(String k, String n, int cap) { super(k, n, null); this.cap = cap; semTela(); d(1.2f, 4).som(Mat.VIDRO).vazado(RECORTE); }
        @Override public BlockEntity novaEntidade() { return new TanqueBE(cap); } @Override public boolean interativo() { return true; }
        @Override public void drops(World w, int x, int y, int z, int m, ItemStack f, Rng r, List<ItemStack> o) { ItemStack s = ItemStack.of(key); BlockEntity e = w.be(x, y, z); if (e instanceof TanqueBE && ((TanqueBE) e).fq > 0) s.tag().put("fq", ((TanqueBE) e).fq).put("ft", ((TanqueBE) e).ft); o.add(s); }
        @Override public void colocado(World w, int x, int y, int z, int m, Player p, ItemStack s) { super.colocado(w, x, y, z, m, p, s); BlockEntity e = w.be(x, y, z); if (s != null && s.tag != null && e instanceof TanqueBE) { ((TanqueBE) e).fq = s.tag.i("fq"); ((TanqueBE) e).ft = s.tag.i("ft"); e.sincronizar(); } }
    }
    /** Máquina com dois líquidos: um que entra (ft/fq) e outro que sai (gt/gq). */
    abstract static class DuploBE extends MaqBE {
        int gt, gq, gMax; private int gSync; DuploBE(int a, int b) { fMax = a; gMax = b; }
        protected void faz(int tipo, int q) { gt = tipo; gq = Math.min(gMax, gq + q); }
        protected void solta() { if (gq > 0) { int k = Maq.empurraF(w, this, gt, Math.min(gq, 400), -1); gq -= k; } if (Math.abs(gq - gSync) * 30 > gMax && w.tempo % 10 == 0) sincronizar(); }
        @Override public int saiTipo() { return gq > 0 ? gt : 0; } @Override public int saiQtd() { return gq; } @Override public void tira(int q) { gq = Math.max(0, gq - q); }
        protected void bebe(int q) { fq = Math.max(0, fq - q); if (fq == 0) ft = 0; }
        @Override public Data sync() { gSync = gq; Data d = super.sync(); if (gq > 0) d.put("gq", gq).put("gt", gt); return d; } @Override public void lerSync(Data d) { super.lerSync(d); gq = d.i("gq"); gt = d.i("gt"); }
        @Override public void salvar(Data d) { super.salvar(d); if (gq > 0) d.put("gq", gq).put("gt", gt); } @Override public void carregar(Data d) { super.carregar(d); gq = d.i("gq"); gt = d.i("gt"); }
        @Override public String info() { return super.info() + "  §f" + (gq == 0 ? "vazio" : Fluidos.nome(gt) + " " + Maq.curto(gq)) + "§7/" + Maq.curto(gMax) + " mB"; }
    }

    // ------------------------------------------------------------------ bombas
    /** Suga do mundo ou de um tanque (atrás ou embaixo) e empurra pela frente. */
    static final class BombaBE extends MaqBE {
        private int esp, buf, bufT; BombaBE(boolean eletrica) { enMax = eletrica ? 10000 : 0; fMax = 4000; }
        @Override public int enche(int t, int q, boolean f) { return 0; }
        private float ritmo() { return enMax > 0 ? w.sinalEm(x, y, z) == 0 && en >= 20 ? 1.6f : 0 : Math.abs(rpm) / 32f; }
        @Override public void tick() {
            super.tick(); int f = meta() & 7; float v = ritmo(); if (enMax > 0) ligar(v > 0); if (v > 0) { if (enMax > 0) en -= 20; int q = Math.max(4, Math.round(v * 50)); if (fq < fMax) { if (!suga(Dir.opp(f), q)) if (Dir.opp(f) != 0) suga(0, q); } if (w.tempo % 40 == 0) w.som(Som.MOTOR, x + 0.5, y + 0.5, z + 0.5, 0.25f, 1.3f); }
            if (fq > 0) { int k = Maq.empurraF(w, this, ft, Math.min(fq, Math.max(40, Math.round(v * 100))), f); if (k > 0) tira(k); }
        }
        private boolean suga(int d, int q) {
            int X = x + Dir.X[d], Y = y + Dir.Y[d], Z = z + Dir.Z[d]; if (Y < 0 || Y > 255) return false; Block b = w.bloco(X, Y, Z); if (b.liquido) { int t = Fluidos.de(b); if (t == 0 || fq > 0 && ft != t) return false; int fontes = 0; if (t == Fluidos.AGUA) for (int k = 2; k < 6; k++) if (w.bloco(X + Dir.X[k], Y, Z + Dir.Z[k]) == b && w.meta(X + Dir.X[k], Y, Z + Dir.Z[k]) == 0) fontes++; if (fontes >= 2 || t == Fluidos.AGUA && w.meta(X, Y, Z) == 0 && w.bioma(X, Z).key.contains("oceano")) { por(t, q); return true; } esp -= q; if (esp > 0) return true; if (fq + 1000 > fMax) { esp = 0; return true; } long s = fonte(X, Y, Z, b); if (s == 0) { esp = 200; return false; } w.por(Mth.keyX(s), Mth.keyY(s), Mth.keyZ(s), 0, 0, true); por(t, 1000); esp = 1000; return true; }
            BlockEntity e = w.be(X, Y, Z); if (!(e instanceof Maq.Tanque) || e instanceof BombaBE) return false; Maq.Tanque t = (Maq.Tanque) e; int tp = t.saiTipo(); if (tp == 0 || fq > 0 && ft != tp) return false; int k = Math.min(Math.min(q * 4, t.saiQtd()), fMax - fq); if (k <= 0) return false; t.tira(k); por(tp, k); return true;
        }
        private void por(int t, int q) { ft = t; fq = Math.min(fMax, fq + q); }
        /** Fonte mais distante do mesmo líquido (esvazia o lago pelas beiradas). */
        private long fonte(int X, int Y, int Z, Block b) { ArrayDeque<Long> q = new ArrayDeque<Long>(); HashSet<Long> v = new HashSet<Long>(); long s = Mth.key(X, Y, Z), r = 0; q.add(s); v.add(s); while (!q.isEmpty() && v.size() < 1500) { long k = q.poll(); int a = Mth.keyX(k), c = Mth.keyY(k), e = Mth.keyZ(k); if ((w.meta(a, c, e) & 15) == 0) r = k; for (int d = 0; d < 6; d++) { int nx = a + Dir.X[d], ny = c + Dir.Y[d], nz = e + Dir.Z[d]; if (ny < 0 || ny > 255 || Math.abs(nx - X) > 24 || Math.abs(nz - Z) > 24 || w.bloco(nx, ny, nz) != b) continue; long n = Mth.key(nx, ny, nz); if (v.add(n)) q.add(n); } } return r; }
    }
    static final class BombaMec extends Cinetica.Peca {
        BombaMec() { super("bomba_fluido", "Bomba Mecânica", () -> new BombaBE(false)); orient(O_FRENTE6); d(2, 6); peso = 4; semTela(); movel = Rodas.COROA.para(2); forma(new Shapes.Caixas(Shapes.cx(5, 5, 0, 11, 11, 16), Shapes.cx(4, 4, 0, 12, 12, 2.5f, 0), Shapes.cx(4, 4, 13.5f, 12, 12, 16, 0))).vazado(OPACO); }
        @Override public boolean eixo(int m, int d) { return false; } @Override public int eixoDe(int m) { return Dir.axis(m & 7); } @Override public int dente(int m) { return 1; }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { int ax = eixoDe(m); Rodas.eixo(d, ax, Rodas.ang(rpm) + Cinetica.par(ax, e) * 22.5f); d.forma(Rodas.COROA, this, 0); }
    }

    // ------------------------------------------------------------------ vapor
    static int calorDe(World w, int x, int y, int z) { if (y < 0) return 0; Block b = w.bloco(x, y, z); return b == Blocks.LAVA ? 2 : b == Blocks.FOGO || b.key.startsWith("magma") || b.key.startsWith("fogueira") ? 1 : 0; }
    static final class CaldeiraBE extends DuploBE {
        int queima, queimaMax = 1; float calor; private int cSync; CaldeiraBE() { super(8000, 8000); inv = new Inv(1) { @Override public boolean aceita(int i, ItemStack s) { return s.item.combustivel > 0; } @Override public boolean extrai(int i) { return it[0] != null && it[0].item.combustivel <= 0; } }; }
        @Override protected boolean aceitaF(int f) { return f == Fluidos.AGUA; }
        @Override public void tick() {
            super.tick(); int c = calorDe(w, x, y - 1, z); if (queima <= 0 && c < 2 && fq > 0 && gq < gMax) { ItemStack s = inv.get(0); if (s != null && s.item.combustivel > 0) { queima = queimaMax = Math.max(5, s.item.combustivel / 2); String dv = s.item.devolve; s.n--; inv.set(0, s.n > 0 ? s : dv != null ? ItemStack.of(dv) : null); } }
            float alvo = queima > 0 ? 100 : c == 2 ? 100 : c * 55; if (queima > 0) queima--; calor += alvo > calor ? 0.25f : -0.15f; calor = Mth.clamp(calor, 0, 100); if (calor > 25 && fq > 0 && gq < gMax) { int q = Math.round(calor * 0.4f); faz(Fluidos.VAPOR, q); if (w.rng.nextInt(10) < q % 10 || q >= 10) bebe(Math.max(1, q / 10)); } ligar(queima > 0 || c > 0 && calor > 25); solta();
            if (gq >= gMax && calor > 60 && w.tempo % 14 == 0) { w.fx(Fxs.VAPOR, x + 0.5, y + 1.1, z + 0.5, 4, 0.2f, 0.12f, 0); w.som(Som.VAPOR, x + 0.5, y + 1, z + 0.5, 0.35f, 1); } if ((int) calor / 10 != cSync) { cSync = (int) calor / 10; sincronizar(); }
        }
        @Override public Data sync() { return super.sync().put("ca", calor); } @Override public void lerSync(Data d) { super.lerSync(d); calor = d.f("ca"); }
        @Override public String info() { return "§6" + (int) calor + "°  " + super.info(); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 8) { @Override public void tick() { val[0] = fq; val[1] = ft; val[2] = gq; val[3] = gt; val[4] = queima; val[5] = queimaMax; val[6] = (int) calor; val[7] = 100; } }; m.tanque(20, 18, 0, fMax).tanque(138, 18, 2, gMax).s(0, 80, 50).fogo(81, 33, 4).barra(48, 20, 80, 8, 6, 0xF08020, "Calor").texto(100, 40, 36, "%d °C", 6, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("q", queima).put("qm", queimaMax).put("ca", calor); } @Override public void carregar(Data d) { super.carregar(d); queima = d.i("q"); queimaMax = Math.max(1, d.i("qm", 1)); calor = d.f("ca"); }
    }
    static final class TurbinaBE extends Eletrica.GeraBE {
        TurbinaBE() { super(60000); fMax = 16000; } @Override protected boolean aceitaF(int f) { return f == Fluidos.VAPOR; } private float rs;
        @Override public void tick() { super.tick(); int k = cheio() ? 0 : Math.min(fq, 100); if (k > 0) tira(k); produz(k * 4); ligar(k > 0); float r = k * 1.6f; if (Math.abs(r - rs) > 12 || r == 0 != (rs == 0)) { rs = rpm = r; sincronizar(); } if (k > 0 && w.tempo % 20 == 0) { w.fx(Fxs.VAPOR, x + 0.5, y + 1, z + 0.5, 1, 0.2f, 0.05f, 0); if (w.tempo % 60 == 0) w.som(Som.VAPOR, x + 0.5, y + 0.5, z + 0.5, 0.3f, 1.4f); } }
        @Override public Menu menu(Player p) { return null; }
    }
    static final class Turbina extends Maq.Bloco implements Montagem.Movel {
        Turbina() { super("turbina_vapor", "Turbina a Vapor", TurbinaBE::new); orient(O_FRENTE4); semTela(); movel = Rodas.HELICES.para(2); forma(new Shapes.Caixas(Shapes.cx(0, 13.6f, 0, 16, 16, 16), Shapes.cx(0, 0, 0, 16, 2.4f, 16), Shapes.cx(0, 2.4f, 0, 2.4f, 13.6f, 16), Shapes.cx(13.6f, 2.4f, 0, 16, 13.6f, 16), Shapes.cx(2.4f, 2.4f, 10, 13.6f, 13.6f, 16))).vazado(OPACO); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { Rodas.rumo(d, m & 7, Rodas.ang(rpm)); d.forma(Rodas.HELICES, this, 0); }
    }
    static final class MotorVaporBE extends MaqBE {
        private int nivel; private float resto; MotorVaporBE() { fMax = 16000; } @Override protected boolean aceitaF(int f) { return f == Fluidos.VAPOR; }
        @Override public float gera() { return nivel * 16; } @Override public float forca() { return 128; }
        @Override public void tick() { super.tick(); float p = fq / (float) fMax; int n = w.sinalEm(x, y, z) > 0 ? 0 : p > 0.75f ? 4 : p > 0.5f ? 3 : p > 0.25f ? 2 : p > 0.02f ? 1 : 0; if (n < nivel && n > 0 && p > nivel * 0.25f - 0.32f) n = nivel; if (n != nivel && w.tempo % 10 == 0) { nivel = n; Cinetica.sujar(w, x, y, z); sincronizar(); marcar(); } if (nivel > 0) { resto += nivel * 8; int k = (int) resto; resto -= k; tira(k); if (w.tempo % (40 / nivel) == 0) { w.fx(Fxs.VAPOR, x + 0.5, y + 1.05, z + 0.5, 3, 0.1f, 0.09f, 0); w.som(Som.VAPOR, x + 0.5, y + 0.5, z + 0.5, 0.3f, 0.8f + nivel * 0.12f); } } ligar(nivel > 0); }
        @Override public Data sync() { return super.sync().put("nv", nivel); } @Override public void lerSync(Data d) { super.lerSync(d); nivel = d.i("nv"); } @Override public void salvar(Data d) { super.salvar(d); d.put("nv", nivel); } @Override public void carregar(Data d) { super.carregar(d); nivel = d.i("nv"); }
    }
    static final class MotorVapor extends Cinetica.Peca {
        MotorVapor() { super("motor_vapor", "Motor a Vapor", MotorVaporBE::new); orient(O_FRENTE4); d(3.5f, 8); semTela(); movel = Rodas.VOLANTE; forma(new Shapes.Caixas(Shapes.cx(1, 0, 1, 15, 5, 15), Shapes.cx(3, 5, 9, 13, 14, 15), Shapes.cx(6, 14, 10, 10, 16, 14, 0), Shapes.cx(2, 5, 6, 4, 10, 9, 0), Shapes.cx(12, 5, 6, 14, 10, 9, 0))).vazado(OPACO); }
        @Override public int eixoDe(int m) { return 3 - Dir.axis(m & 7); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) {
            int f = m & 7, ax = eixoDe(m); pontas(d, m, rpm, e); float a = Rodas.ang(rpm); { float[] g = d.matriz(); M.mover(g, Dir.X[f] * 0.18f, 0, Dir.Z[f] * 0.18f); if (ax == 1) M.rx(g, 90); else M.rz(g, -90); M.ry(g, a); M.escala(g, 0.62f, 0.5f, 0.62f); d.forma(Rodas.VOLANTE, this, 0); }
            float s = rpm == 0 ? 0 : Mth.sin(a * Mth.RAD) * 0.14f; float[] g = Rodas.frente(d, f); M.mover(g, 0, 0.1f, -0.1f + s); d.caixa(6.5f, 6.5f, 2, 9.5f, 9.5f, 10, 0xC8CDD4, false);
        }
    }

    // ------------------------------------------------------------------ refinaria e biodigestor
    static final class RefinariaBE extends DuploBE {
        private int soma; RefinariaBE() { super(8000, 8000); enMax = 20000; inv = new Inv(3) { @Override public boolean aceita(int i, ItemStack s) { return false; } }; } @Override protected boolean aceitaF(int f) { return f == Fluidos.OLEO; }
        @Override public void tick() { super.tick(); boolean on = fq >= 5 && en >= 40 && gq + 4 <= gMax; if (on) { en -= 40; bebe(5); faz(Fluidos.COMBUSTIVEL, 4); soma += 5; if (soma >= 500) { soma = 0; int k = w.rng.nextInt(10); inv.produz(ItemStack.of(k < 5 ? "plastico" : k < 8 ? "asfalto" : "coque", k < 5 ? 2 : 1), 0, 3); marcar(); } if (w.tempo % 16 == 0) w.fx(Fxs.CHAMA, x + 0.5, y + 1.1, z + 0.5, 1, 0.05f, 0.05f, 0); if (w.tempo % 40 == 0) w.som(Som.MAQUINA, x + 0.5, y + 0.5, z + 0.5, 0.4f, 0.7f); } ligar(on); solta(); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 6) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = fq; val[3] = ft; val[4] = gq; val[5] = gt; } }; m.energia(8, 18, 0).tanque(28, 18, 2, fMax).tanque(76, 18, 4, gMax).sai(0, 110, 34).sai(1, 128, 34).sai(2, 146, 34).texto(110, 20, 58, "Sobras", -1, -1).texto(8, 73, 160, "Rende plástico, asfalto e coque", -1, -1).mochila(); return m; }
    }
    static boolean organico(ItemStack s) { if (s == null) return false; Item i = s.item; Block b = i.bloco; return i.fome > 0 || b != null && (b.som == Mat.GRAMA || b.som == Mat.FOLHA) || i.key.contains("semente") || i.key.equals("carne_podre") || i.key.equals("trigo") || i.key.equals("farinha_osso"); }
    static final class BioBE extends DuploBE {
        BioBE() { super(0, 8000); gt = Fluidos.COMBUSTIVEL; inv = new Inv(3) { @Override public boolean aceita(int i, ItemStack s) { return i < 2 && organico(s); } @Override public boolean extrai(int i) { return i == 2; } }; } @Override public boolean temTanque() { return true; }
        @Override public void tick() { super.tick(); int k = inv.get(0) != null ? 0 : inv.get(1) != null ? 1 : -1; boolean on = k >= 0 && gq + 60 <= gMax; if (on && ++prog >= 40) { prog = 0; ItemStack s = inv.get(k); int r = 40 + Math.min(80, s.item.fome * 10); s.n--; inv.set(k, s); faz(Fluidos.COMBUSTIVEL, r); if (w.rng.nextInt(6) == 0) inv.produz(ItemStack.of("farinha_osso"), 2, 3); w.fx(Fxs.BOLHA, x + 0.5, y + 1, z + 0.5, 4, 0.3f, 0.03f, 0); w.som(Som.NADAR, x + 0.5, y + 0.5, z + 0.5, 0.25f, 0.6f); } ligar(on); solta(); }
        @Override public String info() { return "§fCombustível " + Maq.curto(gq) + "§7/" + Maq.curto(gMax) + " mB"; }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 4) { @Override public void tick() { val[0] = (int) prog; val[1] = 40; val[2] = gq; val[3] = gt; } }; m.s(0, 30, 28).s(1, 30, 46).seta(56, 37, 0).tanque(90, 18, 2, gMax).sai(2, 120, 37).texto(8, 73, 160, "Plantas viram combustível", -1, -1).mochila(); return m; }
    }

    // ------------------------------------------------------------------ água no campo, leite, despejo
    /** Rega um quadrado de 11 por 11. Passa por todas as colunas em ordem embaralhada: nenhuma fica seca nem pegando fogo por azar. */
    static final class AspersorBE extends MaqBE {
        private int volta;
        AspersorBE() { fMax = 4000; } @Override protected boolean aceitaF(int f) { return f == Fluidos.AGUA; }
        @Override public void tick() {
            super.tick(); boolean on = fq >= 4 && w.sinalEm(x, y, z) == 0; if (on != (rpm != 0)) { rpm = on ? 40 : 0; sincronizar(); } if (!on || w.tempo % 5 != 0) return; tira(4); w.fx(Fxs.RESPINGO, x + 0.5, y + 1, z + 0.5, 10, 1.6f, 0.16f, 0); if (w.tempo % 40 == 0) w.som(Som.NADAR, x + 0.5, y + 0.8, z + 0.5, 0.2f, 1.6f);
            for (int i = 0; i < 5; i++) { int k = volta * 37 % 121, X = x + k % 11 - 5, Z = z + k / 11 - 5; volta = (volta + 1) % 121; for (int Y = Math.min(254, y + 2); Y > Math.max(1, y - 5); Y--) { Block b = w.bloco(X, Y, Z); if (b.ar()) continue; if (b == Blocks.FOGO) { w.por(X, Y, Z, 0, 0, true); w.som(Som.GELO, X, Y, Z, 0.5f, 1.5f); } else if (b instanceof Nature.Cultivo && w.rng.nextInt(5) == 0) b.adubar(w, X, Y, Z, w.meta(X, Y, Z), w.rng); Block a = w.bloco(X, Y - (b == Blocks.TERRA_ARADA ? 0 : 1), Z); if (a == Blocks.TERRA_ARADA) w.porMeta(X, Y - (b == a ? 0 : 1), Z, 7); break; } }
            for (Entity e : w.perto(x + 0.5, y, z + 0.5, 5, null)) e.fogo = 0;
        }
    }
    static final class Aspersor extends Maq.Bloco implements Montagem.Movel {
        Aspersor() { super("aspersor", "Aspersor", AspersorBE::new); semTela(); d(1.5f, 4); forma(new Shapes.Caixas(Shapes.cx(4, 0, 4, 12, 3, 12), Shapes.cx(6.5f, 3, 6.5f, 9.5f, 11, 9.5f))).vazado(OPACO); }
        @Override public void girar(Desenho d, int m, float rpm, MaqBE e) { float[] g = d.matriz(); M.ry(g, Rodas.ang(rpm)); d.caixa(1, 10.5f, 7, 15, 12.5f, 9, 0xC8734A, false); d.caixa(0.5f, 11.5f, 6.5f, 2.5f, 14, 9.5f, 0xA85A34, false); d.caixa(13.5f, 11.5f, 6.5f, 15.5f, 14, 9.5f, 0xA85A34, false); }
    }
    static final class OrdenhaBE extends MaqBE {
        OrdenhaBE() { enMax = 8000; fMax = 8000; } @Override public int enche(int t, int q, boolean f) { return 0; }
        @Override public void tick() { super.tick(); boolean on = en >= 10 && fq + 1000 <= fMax; if (on) { en -= 5; if (w.tempo % 120 == 0) for (Entity e : w.perto(x + 0.5, y + 0.5, z + 0.5, 6, null)) if (e instanceof Mob && ((Mob) e).esp != null && ((Mob) e).esp.key.equals("vaca") && ((Mob) e).bebe <= 0 && fq + 250 <= fMax) { ft = Fluidos.LEITE; fq += 250; w.fx(Fxs.CORACAO, e.x, e.y + e.alt, e.z, 1, 0.2f, 0.02f, 0); w.som(Som.BALDE, e.x, e.y, e.z, 0.4f, 1.3f); } } ligar(on); if (fq > 0) { int k = Maq.empurraF(w, this, ft, Math.min(fq, 200), -1); if (k > 0) tira(k); } }
    }
    static final class DespejaBE extends MaqBE {
        DespejaBE() { fMax = 4000; }
        @Override public void tick() { super.tick(); if (fq < 1000 || w.tempo % 10 != 0 || w.sinalEm(x, y, z) > 0) return; int f = meta() & 7, X = x + Dir.X[f], Y = y + Dir.Y[f], Z = z + Dir.Z[f]; Block l = Fluidos.bloco(ft); if (l == null || Y < 0 || Y > 255) return; Block b = w.bloco(X, Y, Z); if (b == l && w.meta(X, Y, Z) == 0 || !(b.ar() || b.substituivel || b == l)) return; w.por(X, Y, Z, l, 0); tira(1000); w.som(Som.BALDE, X + 0.5, Y + 0.5, Z + 0.5, 0.7f, 0.8f); }
    }

    // ------------------------------------------------------------------ registro
    private static Maq.Bloco m(String k, String n, Maq.Nova f) { return Maq.r(new Maq.Bloco(k, n, f)); }
    static void registrar() {
        int cb = Maq.t("cano_cobre", c -> { Paint.metal(c, Pal.ramp(0xC8734A, 5, 0.25f)); c.line(0, 0, 15, 0, 0xFF8A4A2A); c.line(0, 15, 15, 15, 0xFF8A4A2A); }), cf = Maq.t("cano_flange", c -> { Paint.metal(c, Pal.ramp(0xE09060, 5, 0.2f)); c.frame(0, 0, 15, 15, 0xFF8A4A2A); }), ac = Maq.t("cano_aco", c -> { Paint.metal(c, Pal.ramp(0xA8B0BA, 5, 0.2f)); c.line(0, 0, 15, 0, 0xFF5A6068); c.line(0, 15, 15, 15, 0xFF5A6068); }), af = Maq.t("cano_aco_f", c -> { Paint.metal(c, Pal.ramp(0xD0D6DE, 5, 0.15f)); c.frame(0, 0, 15, 15, 0xFF5A6068); });
        Maq.Tubo t = Maq.r(new Maq.Tubo("cano", "Cano de Cobre", Maq.FLUIDO, 200, 3)); t.tex(cb); t.tex[0] = cf; t.dica("Leva líquidos e vapor: 200 mB por tick"); t = Maq.r(new Maq.Tubo("cano_aco", "Cano de Aço", Maq.FLUIDO, 1000, 3.5f)); t.tex(ac); t.tex[0] = af; t.dica("1000 mB por tick");
        t = Maq.r(new Valvula()); t.tex(cb); t.tex[0] = cf; int va = Maq.t("valv_a", c -> { Paint.metal(c, Pal.ramp(0xC8734A, 5, 0.2f)); c.disc(7.5f, 7.5f, 6, 0xFF2E8A40); c.disc(7.5f, 7.5f, 3, 0xFF60E070); }), vf = Maq.t("valv_f", c -> { Paint.metal(c, Pal.ramp(0xC8734A, 5, 0.2f)); c.disc(7.5f, 7.5f, 6, 0xFF8A2A22); c.disc(7.5f, 7.5f, 3, 0xFFF05040); }); t.tex[1] = va; t.estagios = new int[]{va, vf}; t.dica("Use para abrir e fechar; sinal de rubrita fecha");
        for (int i = 0; i < 2; i++) { final int cor = i == 0 ? 0xC8734A : 0xA8B0BA; Tanque q = Maq.r(new Tanque(i == 0 ? "tanque" : "tanque_aco", i == 0 ? "Tanque" : "Tanque de Aço", i == 0 ? 16000 : 128000)); int lado = Maq.t("tq_l" + i, c -> { c.fill(0); int[] p = Pal.ramp(cor, 5, 0.2f); for (int k = 0; k < 16; k++) { c.set(k, 0, Maq.a(p[3])); c.set(k, 15, Maq.a(p[1])); c.set(0, k, Maq.a(p[3])); c.set(15, k, Maq.a(p[1])); } for (int k = 3; k < 13; k += 3) { c.set(1, k, Maq.a(p[2])); c.set(2, k, Maq.a(p[1])); } c.set(12, 2, 0x60FFFFFF); c.set(13, 3, 0x60FFFFFF); }), tp = Maq.t("tq_t" + i, c -> { Mach.casco(c, cor == 0xC8734A ? Mach.COBRE : Mach.ACO); c.disc(7.5f, 7.5f, 4, 0xFF2A2C34); c.disc(7.5f, 7.5f, 2.8f, 0xFF4A4E58); }); q.tex(tp, tp, lado); q.dica((i == 0 ? "16" : "128") + " baldes; empilhe para juntar. Escorre pelo fundo"); }
        Maq.Bloco b = m("bomba_eletrica", "Bomba Elétrica", () -> new BombaBE(true)); b.orient(Block.O_FRENTE6); b.semTela(); Eletrica.face(b, Mach.ACO, "bobina", "gota", "furo", null, 0x3F76E4, 0); b.dica("Suga atrás (ou embaixo) e empurra pela frente. 20 E/t");
        BombaMec bm = Maq.r(new BombaMec()); bm.tex(cb); bm.tex[0] = cf; bm.dica("Bombeia com rotação: encoste uma roda dentada");
        b = m("caldeira", "Caldeira", CaldeiraBE::new); b.orient(Block.O_FRENTE4); Eletrica.face(b, Mach.COBRE, "furo", "medidor", "forno", "forno_on", 0xC03028, 0xFF9A2E).brilha(12, 7, 3); b.dica("Água + calor (combustível dentro ou lava embaixo) = vapor");
        Turbina tb = Maq.r(new Turbina()); Cinetica.casco(tb, "turbv", Mach.ACO, "grade", "medidor", "grade", 0x40B0E0); tb.dica("Vapor vira até 400 E/t");
        MotorVapor mv = Maq.r(new MotorVapor()); Cinetica.casco(mv, "motv", Mach.LATAO, "liso", "eixo", "liso", 0xC03028); mv.tex[0] = cb; mv.dica("Vapor vira rotação: 16 a 64 RPM conforme a pressão");
        b = m("refinaria", "Refinaria", RefinariaBE::new); b.orient(Block.O_FRENTE4); Eletrica.face(b, Mach.ACO, "furo", "listras", "janela", "janela", 0x2A2A30, 0xE0A030).brilha(5, 4, 1); b.dica("Óleo vira combustível. 40 E/t");
        b = m("biodigestor", "Biodigestor", BioBE::new); b.orient(Block.O_FRENTE4); Eletrica.face(b, Mach.MADEIRA, "furo", "liso", "janela", "janela", 0x4A6A2A, 0x80C040); b.dica("Folhas, sementes e comida viram combustível");
        Aspersor as = Maq.r(new Aspersor()); as.tex(cb); as.dica("Rega e faz crescer 11 x 11; apaga incêndios. Precisa de água encanada");
        b = m("ordenhadeira", "Ordenhadeira", OrdenhaBE::new); b.semTela(); Eletrica.face(b, Mach.OPTICO, "furo", "janela", "janela", null, 0xF4F0E4, 0); b.dica("Tira leite das vacas a até 6 blocos. 5 E/t");
        b = m("despejador", "Despejador", DespejaBE::new); b.orient(Block.O_FRENTE6); b.semTela(); Eletrica.face(b, Mach.COBRE, "gota", "gota", "furo", null, 0x3F76E4, 0); b.dica("Despeja líquido encanado no mundo. Sinal segura");
    }
}
