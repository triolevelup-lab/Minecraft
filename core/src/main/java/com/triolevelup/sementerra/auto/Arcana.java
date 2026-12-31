package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Nature;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.server.WorldS;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.tex.Paint;
import com.triolevelup.sementerra.tex.Pal;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Noise;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Mana: cristais juntam, condutores levam pelo ar, piscinas guardam e transformam, totens gastam. */
public final class Arcana {
    private Arcana() {}
    static final Rodas.Solido GEMA = new Rodas.Solido(Rodas.cx(45, 6.4f, 2, 6.4f, 9.6f, 14, 9.6f, 1), Rodas.cx(0, 6, 4.5f, 6, 10, 11.5f, 10, 1), Rodas.cx(45, 5.4f, 6.4f, 5.4f, 10.6f, 9.6f, 10.6f, 1));

    // ------------------------------------------------------------------ rede sem fio
    /** Um nó da rede de mana (usa os campos de energia, mas não aceita cabo). */
    static abstract class ManaBE extends MaqBE {
        int[] lig = new int[0]; private final int papelMana; ManaBE(int papel, int max) { papelMana = papel; enMax = max; }
        @Override public int papel() { return -1 - papelMana; } int alcanceMana() { return 0; }
        @Override public void iniciar() { if (!w.cliente) rede(w).entra(this); } @Override public void sair(boolean q) { if (!w.cliente) rede(w).sai(this); }
        @Override public String info() { return "§9" + Maq.curto(en) + "§7/" + Maq.curto(enMax) + " mana"; }
        @Override public Data sync() { Data d = super.sync(); if (lig.length > 0) d.put("lg", lig); return d; } @Override public void lerSync(Data d) { super.lerSync(d); lig = d.has("lg") ? d.ints("lg") : new int[0]; }
        @Override public boolean desenha() { return lig.length > 0; } @Override public float alcance() { return lig.length > 0 ? 22 : 4; }
        @Override public void desenhar(Desenho d) { fios(d); }
        /** Fios de luz com pulsos correndo até os vizinhos da rede. */
        void fios(Desenho d) {
            for (int i = 0; i + 2 < lig.length; i += 3) { float X = lig[i], Y = lig[i + 1], Z = lig[i + 2], n = Mth.sqrt(X * X + Y * Y + Z * Z); d.feixe(0, 0.2f, 0, X, Y + 0.2f, Z, 0.012f, 0x4A60E0); int q = Math.max(1, (int) (n / 3)); for (int k = 0; k < q; k++) { float t = (d.tempo() * 0.5f + k) / q % 1, u = Math.min(1, t + 0.28f / n); d.feixe(X * t, Y * t + 0.2f, Z * t, X * u, Y * u + 0.2f, Z * u, 0.035f, 0x90B0FF); } }
        }
    }
    static final class Fluxo implements WorldS.Sistema {
        private final ArrayList<ManaBE> l = new ArrayList<ManaBE>(); private final ArrayList<ArrayList<ManaBE>> g = new ArrayList<ArrayList<ManaBE>>(); private boolean sujo;
        void entra(ManaBE b) { if (!l.contains(b)) l.add(b); sujo = true; } void sai(ManaBE b) { l.remove(b); sujo = true; }
        private static float perto(ManaBE a, ManaBE b) { boolean p = a instanceof CondutorBE, q = b instanceof CondutorBE; float max = p && q ? 20 : p || q ? 12 : 4.6f, d = Mth.sqrt((a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z)); return d <= max ? d : -1; }
        /** Junta quem se alcança, ligando sempre o par mais próximo (árvore mínima). */
        private void montar() {
            sujo = false; g.clear(); int n = l.size(); boolean[] v = new boolean[n]; float[] m = new float[n]; int[] pai = new int[n]; ArrayList<ArrayList<Integer>> li = new ArrayList<ArrayList<Integer>>(); for (int i = 0; i < n; i++) li.add(new ArrayList<Integer>());
            for (int i = 0; i < n; i++) { if (v[i]) continue; ArrayList<ManaBE> c = new ArrayList<ManaBE>(); java.util.Arrays.fill(m, 1e9f); int a = i; pai[i] = -1; while (a >= 0) { v[a] = true; c.add(l.get(a)); if (pai[a] >= 0) { ManaBE p = l.get(pai[a]), f = l.get(a); ArrayList<Integer> o = li.get(pai[a]); o.add(f.x - p.x); o.add(f.y - p.y); o.add(f.z - p.z); } int prox = -1; for (int j = 0; j < n; j++) { if (v[j]) continue; float d = perto(l.get(a), l.get(j)); if (d >= 0 && d < m[j]) { m[j] = d; pai[j] = a; } if (m[j] < 1e8f && (prox < 0 || m[j] < m[prox])) prox = j; } a = prox; } g.add(c); }
            for (int i = 0; i < n; i++) { ManaBE b = l.get(i); int[] q = new int[li.get(i).size()]; for (int k = 0; k < q.length; k++) q[k] = li.get(i).get(k); if (!java.util.Arrays.equals(q, b.lig)) { b.lig = q; b.sincronizar(); } }
        }
        private static int vaga(List<ManaBE> c, int papel) { int t = 0; for (ManaBE b : c) if (b.papelMana == papel) t += b.enMax - b.en; return t; }
        private static int tira(List<ManaBE> c, int papel, int q) { int foi = 0; for (ManaBE b : c) { if (b.papelMana != papel || foi >= q) continue; int k = Math.min(b.en, q - foi); b.en -= k; foi += k; } return foi; }
        private static void dar(List<ManaBE> c, int papel, int q) { int n = 0; for (ManaBE b : c) if (b.papelMana == papel && b.en < b.enMax) n++; for (int passe = 0; passe < 2; passe++) for (ManaBE b : c) if (b.papelMana == papel && b.en < b.enMax && q > 0) { int k = Math.min(passe == 0 ? Math.max(1, q / Math.max(1, n)) : q, Math.min(q, b.enMax - b.en)); b.en += k; q -= k; if (passe == 0) n--; } }
        @Override public void tick(World w) { if (l.isEmpty()) return; if (sujo && w.tempo % 5 == 0) montar(); if (w.tempo % 10 != 0) return; for (ArrayList<ManaBE> c : g) { if (c.size() < 2) continue; int f = Math.min(4000, vaga(c, Maq.GASTA)); if (f > 0) { int foi = tira(c, Maq.GERA, f); foi += tira(c, Maq.GUARDA, f - foi); dar(c, Maq.GASTA, foi); } f = Math.min(4000, vaga(c, Maq.GUARDA)); if (f > 0) dar(c, Maq.GUARDA, tira(c, Maq.GERA, f)); } }
    }
    static Fluxo rede(World w) { Fluxo f = (Fluxo) w.sistemas.get("mana"); if (f == null) w.sistemas.put("mana", f = new Fluxo()); return f; }

    // ------------------------------------------------------------------ linhas de ley
    /** Força da linha de ley neste lugar (0..1): rios invisíveis de mana que cada seed desenha de um jeito. */
    public static float ley(World w, int x, int z) { Noise n = (Noise) w.sistemas.get("ley"); if (n == null) w.sistemas.put("ley", n = new Noise(w.seed * 31 + 0x1E7L + w.dim.id)); return Mth.clamp((n.ridge(x / 170.0, z / 170.0, 1) - 0.72f) / 0.26f, 0, 1); }

    static final class CristalBE extends ManaBE {
        int prod, flores, linha; CristalBE() { super(Maq.GERA, 4000); }
        @Override public void iniciar() { super.iniciar(); }
        private void medir() { flores = 0; for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) for (int c = -1; c <= 1; c++) if (y + c > 0 && y + c < 256 && w.bloco(x + a, y + c, z + b).familia.equals("flor")) flores++; linha = Math.round(ley(w, x, z) * 100); int p = 4 + Math.min(16, flores) + linha / 3; if (w.dim.temCeu && !w.dia() && w.veCeu(x, y + 1, z)) p = p * 3 / 2; if (p != prod) { prod = p; sincronizar(); } }
        @Override public void tick() { super.tick(); if (w.tempo % 20 != Math.floorMod(x + z, 20)) return; if (prod == 0 || w.tempo % 100 < 20) medir(); en = Math.min(enMax, en + prod); if (w.rng.nextInt(3) == 0) w.fx(Fxs.MAGIA, x + 0.5, y + 0.9, z + 0.5, 2, 0.3f, 0.03f, 0x90A0FF); }
        @Override public String info() { return "§9+" + prod + " mana/s §7flores " + Math.min(16, flores) + "/16  linha de ley " + linha + "%"; }
        @Override public Data sync() { return super.sync().put("p", prod).put("fl", flores).put("li", linha); } @Override public void lerSync(Data d) { super.lerSync(d); prod = d.i("p"); flores = d.i("fl"); linha = d.i("li"); }
        @Override public boolean desenha() { return true; }
        @Override public void desenhar(Desenho d) { float[] m = d.matriz(); fios(d); M.mover(m, 0, 0.26f + 0.05f * Mth.sin(d.tempo() * 1.6f + x), 0); M.ry(m, d.tempo() * 40 + z * 30); float k = 0.95f; M.escala(m, k); d.forma(GEMA, bloco, 0); }
    }
    static final class CondutorBE extends ManaBE {
        CondutorBE() { super(3, 0); } @Override public void tick() {} @Override public boolean ativa() { return false; } @Override public String info() { return "§7leva mana a 12 blocos (20 entre condutores)"; }
        @Override public boolean desenha() { return true; } @Override public void desenhar(Desenho d) { float[] m = d.matriz(); fios(d); M.mover(m, 0, 0.2f, 0); M.ry(m, d.tempo() * 70); M.rz(m, 24); M.escala(m, 0.45f); d.forma(GEMA, bloco, 0); }
    }

    // ------------------------------------------------------------------ piscina
    static final class PiscinaBE extends ManaBE {
        PiscinaBE() { super(Maq.GUARDA, 100000); }
        @Override public void tick() {
            super.tick(); if (w.tempo % 5 != 0) return; Player p = w.jogadorPerto(x + 0.5, y + 0.5, z + 0.5, 4); if (p != null && p.mana < p.manaMax && en >= 40) { p.mana = Math.min(p.manaMax, p.mana + 1); en -= 40; if (w.tempo % 10 == 0) w.fx(Fxs.MAGIA, p.x, p.y + 1, p.z, 3, 0.4f, 0.05f, 0x80A0FF); }
            for (Entity e : w.naCaixa(x, y + 0.1, z, x + 1, y + 1.3, z + 1, null)) { if (!(e instanceof ItemEnt)) continue; ItemEnt i = (ItemEnt) e; if (i.pronto) continue; for (Recipe r : Recipes.de("piscina_mana")) { if (!r.in[0].serve(i.st) || i.st.n < r.in[0].n || en < r.tempo) continue; i.st.n -= r.in[0].n; en -= r.tempo; w.evento(i, 20, i.st.n); if (i.st.n <= 0) i.morta = true; ItemEnt o = new ItemEnt(r.sai.copy()); o.pronto = true; o.espera = 20; o.pos(x + 0.5, y + 1.1, z + 0.5); float a = w.rng.nextFloat() * Mth.TAU; o.vx = Mth.cos(a) * 0.09; o.vz = Mth.sin(a) * 0.09; o.vy = 0.28; w.nascer(o); w.som(Som.ENCANTAR, x + 0.5, y + 0.6, z + 0.5, 0.7f, 1.4f); w.fx(Fxs.MAGIA, x + 0.5, y + 0.8, z + 0.5, 18, 0.35f, 0.12f, 0xA0B0FF); sincronizar(); return; } }
        }
        @Override public boolean desenha() { return true; }
        @Override public void desenhar(Desenho d) { float t = en / (float) enMax, h = 3 + 5.4f * t; d.matriz(); if (en > 0) d.cheio(bloco.estagios[0], 1.5f, 3, 1.5f, 14.5f, h, 14.5f, 0xFFFFFF, 235, true); fios(d); }
    }

    // ------------------------------------------------------------------ totens
    static final int CURA = 0, CRESCE = 1, PROTEGE = 2, VOO = 3, CHUVA = 4, SORTE = 5, TEMPO = 6;
    private static final int[] RAIO = {12, 8, 24, 24, 12, 20, 2}, CUSTO = {10, 14, 8, 24, 8, 16, 60}, CORT = {0xF06AB0, 0x50D060, 0x60B0F0, 0xF0F0FF, 0x3A78F0, 0xF0D040, 0xB070FF};
    static final class TotemBE extends ManaBE {
        final int t; boolean anel; private final ArrayList<BlockEntity> maqs = new ArrayList<BlockEntity>(); TotemBE(int t) { super(Maq.GASTA, 1200); this.t = t; }
        @Override public boolean mao(Player p, int f) { anel = !anel; sincronizar(); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.5f, 1.4f); return true; }
        @Override public void tick() {
            super.tick(); boolean on = en >= CUSTO[t] && w.sinalEm(x, y, z) == 0; ligar(on); if (!on) return; double X = x + 0.5, Y = y + 0.5, Z = z + 0.5; int r = RAIO[t];
            if (t == TEMPO) { if (w.tempo % 40 == 0) { maqs.clear(); for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) for (int c = -r; c <= r; c++) { BlockEntity e = y + b < 0 || y + b > 255 ? null : w.be(x + a, y + b, z + c); if (e != null && e.ativa() && !(e instanceof ManaBE)) maqs.add(e); } } for (BlockEntity e : maqs) if (w.be(e.x, e.y, e.z) == e) e.tick(); for (int i = 0; i < 2; i++) { int a = x + w.rng.range(-r, r), b = y + w.rng.range(-r, r), c = z + w.rng.range(-r, r); if (b > 0 && b < 255) { Block q = w.bloco(a, b, c); if (q.sorteado) q.sorteio(w, a, b, c, w.meta(a, b, c), w.rng); } } if (w.tempo % 6 == 0) w.fx(Fxs.MAGIA, X, Y + 0.6, Z, 2, 1.5f, 0.02f, CORT[t]); }
            if (w.tempo % 20 != Math.floorMod(x * 7 + z, 20)) return; boolean usou = t == TEMPO || t == PROTEGE;
            if (t == CURA || t == PROTEGE || t == VOO || t == SORTE) for (Entity e : w.perto(X, Y, Z, r, null)) { if (e instanceof Player) { Player p = (Player) e; if (p.espectador()) continue; if (t == CURA) { if (p.vida < p.vidaMax) { p.efeito(Fx.REGENERACAO, 60, 1); usou = true; } } else if (t == VOO) { p.efeito(Fx.VOO, 60, 0); usou = true; } else if (t == SORTE) { p.efeito(Fx.SORTE, 60, 1); usou = true; } else p.efeito(Fx.RESISTENCIA, 60, 0); } else if (t == CURA && e instanceof Mob && ((Mob) e).indole != Species.HOSTIL && ((Mob) e).vida < ((Mob) e).vidaMax) { ((Mob) e).curar(2); usou = true; } }
            else if (t == CRESCE) { usou = true; for (int i = 0; i < 14; i++) { int a = x + w.rng.range(-r, r), c = z + w.rng.range(-r, r); for (int b = Math.min(254, y + 4); b > Math.max(1, y - 5); b--) { Block q = w.bloco(a, b, c); if (!(q instanceof Nature.Cultivo) && !(q instanceof Nature.Muda)) continue; if (q.adubar(w, a, b, c, w.meta(a, b, c), w.rng)) w.fx(Fxs.FELIZ, a + 0.5, b + 0.4, c + 0.5, 4, 0.4f, 0.02f, 0); break; } } for (Entity e : w.perto(X, Y, Z, r, null)) if (e instanceof Mob && ((Mob) e).bebe > 1) ((Mob) e).bebe = Math.max(1, ((Mob) e).bebe - 60); }
            else if (t == CHUVA) { usou = true; for (int i = 0; i < 40; i++) { int a = x + w.rng.range(-r, r), c = z + w.rng.range(-r, r); for (int b = Math.min(254, y + 3); b > Math.max(1, y - 5); b--) { Block q = w.bloco(a, b, c); if (q.ar()) continue; if (q == Blocks.FOGO) { w.por(a, b, c, 0, 0, true); w.som(Som.GELO, a, b, c, 0.5f, 1.5f); } if (q instanceof Nature.Cultivo) continue; if (q == Blocks.TERRA_ARADA && w.meta(a, b, c) != 7) w.porMeta(a, b, c, 7); break; } if (i % 3 == 0) w.fx(Fxs.GOTA, a + 0.5, y + 5, c + 0.5, 1, 0.5f, 0.02f, 0); } for (Entity e : w.perto(X, Y, Z, r, null)) e.fogo = 0; }
            if (usou) en -= CUSTO[t]; w.fx(Fxs.MAGIA, X, Y + 0.7, Z, 3, 0.3f, 0.04f, CORT[t]);
        }
        @Override public String info() { return super.info() + (ligada() ? "  §agasta " + CUSTO[t] + "/s" : en < CUSTO[t] ? "  §csem mana" : "  §edesligado"); }
        @Override public Data sync() { return super.sync().put("an", anel); } @Override public void lerSync(Data d) { super.lerSync(d); anel = d.b("an"); }
        @Override public void salvar(Data d) { super.salvar(d); if (anel) d.put("an", true); } @Override public void carregar(Data d) { super.carregar(d); anel = d.b("an"); }
        @Override public boolean desenha() { return true; } @Override public float alcance() { return anel ? RAIO[t] + 2 : super.alcance(); }
        @Override public void desenhar(Desenho d) {
            float[] m = d.matriz(); fios(d); if (anel) { float r = RAIO[t] + 0.5f; int n = Math.max(16, RAIO[t] * 3); for (int i = 0; i < n; i++) { float a = Mth.TAU * i / n + d.tempo() * 0.05f, b = a + Mth.TAU / n * 0.7f; d.feixe(Mth.cos(a) * r, -0.4f, Mth.sin(a) * r, Mth.cos(b) * r, -0.4f, Mth.sin(b) * r, 0.03f, CORT[t]); } }
            if (!ligada()) return; M.mover(m, 0, 0.78f + 0.04f * Mth.sin(d.tempo() * 2 + z), 0); M.ry(m, d.tempo() * 60); M.escala(m, 0.42f); d.forma(GEMA, bloco, 0);
        }
    }
    /** Há um totem de proteção ligado cobrindo este lugar? (monstros não nascem) */
    public static boolean protegido(World w, int x, int y, int z) { Fluxo f = (Fluxo) w.sistemas.get("mana"); if (f == null) return false; for (ManaBE b : f.l) if (b instanceof TotemBE && ((TotemBE) b).t == PROTEGE && b.ligada() && Math.abs(b.x - x) <= 40 && Math.abs(b.z - z) <= 40 && Math.abs(b.y - y) <= 40) return true; return false; }

    // ------------------------------------------------------------------ pedestal e torre
    static final class PedestalBE extends ManaBE {
        PedestalBE() { super(Maq.GASTA, 2000); inv = new Inv(1) { @Override public int limite() { return 1; } }; inv.mudou = () -> { if (w != null && !w.cliente) sincronizar(); }; }
        @Override public boolean mao(Player p, int f) { ItemStack m = p.naMao(), e = inv.get(0); if (e == null) { if (m == null) return true; inv.set(0, m.copy(1)); if (!p.criativo()) { m.n--; p.inv.set(p.mao, m); } } else { inv.set(0, null); p.dar(e); } w.som(Som.POP, x + 0.5, y + 1, z + 0.5, 0.5f, 1.2f); sincronizar(); marcar(); return true; }
        @Override public void tick() { super.tick(); if (w.tempo % 5 != 0 || en < 12) return; ItemStack s = inv.get(0); if (s == null || s.gasto <= 0) return; s.gasto--; en -= 12; if (w.tempo % 15 == 0) w.fx(Fxs.MAGIA, x + 0.5, y + 1.3, z + 0.5, 2, 0.25f, 0.03f, 0x90FFB0); if (s.gasto == 0) { w.som(Som.ENCANTAR, x + 0.5, y + 1, z + 0.5, 0.6f, 1.6f); sincronizar(); } marcar(); }
        @Override public String info() { ItemStack s = inv.get(0); return s == null ? "§7vazio" : "§f" + s.nome() + (s.gasto > 0 ? " §9consertando… §7faltam " + s.gasto : ""); }
        @Override public Data sync() { Data d = super.sync(); inv.salvar(d, "i"); return d; } @Override public void lerSync(Data d) { super.lerSync(d); inv.ler(d, "i"); }
        @Override public boolean desenha() { return true; } @Override public void desenhar(Desenho d) { float[] m = d.matriz(); fios(d); ItemStack s = inv.get(0); if (s == null) return; M.mover(m, 0, 0.84f + 0.04f * Mth.sin(d.tempo() * 2), 0); M.ry(m, d.tempo() * 45); M.escala(m, 0.62f); d.item(s); }
    }
    static final class TorreBE extends ManaBE {
        TorreBE() { super(Maq.GASTA, 3000); }
        @Override public void tick() { super.tick(); boolean on = en >= 60 && w.sinalEm(x, y, z) == 0; ligar(on); if (!on || w.tempo % 16 != 0) return; double X = x + 0.5, Y = y + 1.7, Z = z + 0.5; Mob m = Robotica.alvo(w, X, Y, Z, 22); if (m == null) return; en -= 60; Projetil p = new Projetil(); p.qual = Projetil.ORBE; p.elem = w.rng.nextInt(3); p.cor = p.elem == 0 ? 0xFF8030 : p.elem == 1 ? 0x90E0FF : 0xFFF060; p.dano = 7; p.w = w; double t = Math.sqrt(m.dist2(X, Y, Z)) / 1.3; Robotica.atira(p, X, Y, Z, m.x + m.vx * t - X, m.y + m.alt * 0.6 - Y, m.z + m.vz * t - Z, 1.3f); w.nascer(p); w.som(Som.FEITICO, X, Y, Z, 0.6f, 1.3f); }
        @Override public boolean desenha() { return true; } @Override public void desenhar(Desenho d) { float[] m = d.matriz(); fios(d); M.mover(m, 0, 1.2f + 0.04f * Mth.sin(d.tempo() * 2), 0); M.ry(m, d.tempo() * (ligada() ? 160 : 20)); M.escala(m, 0.7f); d.forma(GEMA, bloco, 0); }
    }

    // ------------------------------------------------------------------ registro
    private static Maq.Bloco m(String k, String n, Maq.Nova f) { return Maq.r(new Maq.Bloco(k, n, f)); }
    private static int gema(String k, final int cor) { return Maq.t("gema_" + k, c -> { int[] p = Pal.ramp(cor, 5, 0.35f); Paint.cristal(c, p, 255); }); }
    static void registrar() {
        final int bs = Maq.t("arc_b", c -> Mach.casco(c, Mach.ARCANO)), g0 = gema("azul", 0x7A8CFF);
        Maq.Bloco b = m("cristal_mana", "Cristal de Mana", CristalBE::new); b.semTela(); b.forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 3, 14, 0), Shapes.cx(4, 3, 4, 12, 5, 12, 0))).vazado(Block.OPACO); b.tex(bs); b.tex[1] = g0; b.luz(4, 5, 12); b.dica("Junta mana. Flores em volta, a noite e as linhas de ley aceleram");
        b = m("condutor_mana", "Condutor de Mana", CondutorBE::new); b.semTela(); b.forma(new Shapes.Caixas(Shapes.cx(5, 0, 5, 11, 2, 11, 0), Shapes.cx(7, 2, 7, 9, 7, 9, 0))).vazado(Block.OPACO); b.tex(bs); b.tex[1] = gema("claro", 0xA0C8FF); b.luz(3, 4, 8); b.dica("Liga tudo de mana a até 12 blocos, sem fio");
        b = m("piscina_mana", "Piscina de Mana", PiscinaBE::new); b.semTela(); b.forma(new Shapes.Caixas(Shapes.cx(0, 0, 0, 16, 3, 16, 0), Shapes.cx(0, 3, 0, 16, 9, 1.5f, 0), Shapes.cx(0, 3, 14.5f, 16, 9, 16, 0), Shapes.cx(0, 3, 1.5f, 1.5f, 9, 14.5f, 0), Shapes.cx(14.5f, 3, 1.5f, 16, 9, 14.5f, 0))).vazado(Block.OPACO); { int tp = Maq.t("arc_p", c -> { Mach.casco(c, Mach.PEDRA); for (int i = 1; i < 15; i += 3) { c.set(i, 8, 0xFF8C9CFF); c.set(i + 1, 9, 0xFF6A7AF0); } }); b.tex(tp); } b.estagios = new int[]{Maq.t("mana_liq", c -> { Paint.la(c, Pal.ramp(0x5A78F8, 5, 0.3f)); for (int i = 0; i < 12; i++) c.set(c.r.nextInt(16), c.r.nextInt(16), 0xFFD8E4FF); })}; b.luz(4, 6, 12); b.dica("Guarda 100 mil. Jogue itens dentro para transformar");
        String[] k = {"cura", "crescimento", "protecao", "voo", "chuva", "sorte", "tempo"}, n = {"da Cura", "do Crescimento", "da Proteção", "do Voo", "da Chuva", "da Sorte", "do Tempo"}, di = {"Cura quem estiver a 12 blocos", "Faz plantas e filhotes crescerem", "Monstros não nascem a 40 blocos e você resiste mais", "Voe na sobrevivência a até 24 blocos: pule duas vezes", "Rega a terra e apaga o fogo", "Sorte II para mineração e pesca", "Máquinas e plantas encostadas andam em dobro"};
        for (int i = 0; i < k.length; i++) { final int t = i, cr = CORT[i]; b = m("totem_" + k[i], "Totem " + n[i], () -> new TotemBE(t)); b.forma(new Shapes.Caixas(Shapes.cx(3, 0, 3, 13, 2, 13, 0), Shapes.cx(4, 2, 4, 12, 14, 12, 2), Shapes.cx(3, 14, 3, 13, 16, 13, 0))).vazado(Block.OPACO); int ro = Maq.t("tot_" + k[i], c -> { Mach.face(c, Mach.ARCANO, "runa", cr); }); b.tex(bs); b.tex[1] = gema("t" + i, cr); b.tex[2] = ro; b.brilha((cr >> 20 & 15) * 2 / 3, (cr >> 12 & 15) * 2 / 3, (cr >> 4 & 15) * 2 / 3); b.dica(di[i] + ". " + CUSTO[i] + " mana/s"); }
        b = m("pedestal", "Pedestal", PedestalBE::new); b.forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 3, 14), Shapes.cx(4, 3, 4, 12, 10, 12), Shapes.cx(2, 10, 2, 14, 13, 14))).vazado(Block.OPACO); { int t = Maq.t("ped", c -> { Mach.casco(c, Mach.PEDRA); }), l = Maq.t("ped_l", c -> { Mach.casco(c, Mach.PEDRA); for (int x = 4; x < 12; x += 3) c.line(x, 3, x, 12, 0xFF7C7C84); }); b.tex(t, t, l); } b.dica("Expõe um item. Com mana, conserta ferramentas e armaduras");
        b = m("torre_arcana", "Torre Arcana", TorreBE::new); b.semTela(); b.forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 4, 14, 0), Shapes.cx(5, 4, 5, 11, 18, 11, 2), Shapes.cx(3, 18, 3, 13, 21, 13, 0))).vazado(Block.OPACO); b.tex(bs); b.tex[1] = gema("torre", 0xFF70C0); b.tex[2] = Maq.t("torre_l", c -> Mach.face(c, Mach.ARCANO, "runa", 0xFF70C0)); b.brilha(10, 4, 8); b.dica("Atira fogo, gelo e raio em monstros a 22 blocos");
    }
}
