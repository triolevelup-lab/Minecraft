package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Maq.MaqBE;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Robo;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.tex.Mach;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Desenho;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Robótica: estação que recarrega e comanda robôs, docas com drones de carga e torretas. */
public final class Robotica {
    private Robotica() {}
    /** Monstro visível mais próximo de um ponto. */
    /** O tiro nasce já fora do bloco de quem atira: apontando para baixo, ele batia na própria torreta. */
    static void atira(Projetil p, double X, double Y, double Z, double ax, double ay, double az, float v) { double n = Math.max(0.1, Math.sqrt(ax * ax + ay * ay + az * az)), k = ay >= 0 ? 0.56 : Math.min(n * 0.7, 0.56 * n / Math.max(0.1, Math.max(Math.abs(ax), Math.abs(az)))); p.pos(X + ax / n * k, Y + ay / n * k, Z + az / n * k); p.para(ax, ay, az, v, 1); }
    /** O monstro mais perto que dá para acertar. O que está bem debaixo não dá: o bloco que segura a torreta fica na frente. */
    static Mob alvo(World w, double X, double Y, double Z, double r) { Mob m = null; double dm = r * r; for (Entity e : w.perto(X, Y, Z, r, null)) if (e instanceof Mob && !((Mob) e).manso && ((Mob) e).vida > 0 && (((Mob) e).indole == Species.HOSTIL || ((Mob) e).alvo instanceof Player)) { double d = e.dist2(X, Y, Z); if (d < dm && Y - e.y - e.alt * 0.6 <= 2 * Math.max(Math.abs(e.x - X), Math.abs(e.z - Z)) && w.visivel(X, Y, Z, e.x, e.y + e.alt * 0.6, e.z)) { dm = d; m = (Mob) e; } } return m; }

    // ------------------------------------------------------------------ estação
    static final class EstacaoBE extends MaqBE {
        private int quantos, media; EstacaoBE() { enMax = 200000; }
        @Override public void tick() {
            super.tick(); if (w.tempo % 10 != Math.floorMod(x + z, 10)) return; int n = 0, s = 0; boolean carregou = false; for (Entity e : w.perto(x + 0.5, y + 0.5, z + 0.5, 48, null)) { if (!(e instanceof Robo)) continue; Robo r = (Robo) e; n++; s += r.energia * 100 / Robo.EMAX; if (r.dist2(x + 0.5, y + 0.5, z + 0.5) < 144 && r.energia < Robo.EMAX - 200 && en >= 400) { en -= 400; r.energia = Math.min(Robo.EMAX, r.energia + 800); carregou = true; w.fx(Fxs.RAIO, r.x, r.y + r.alt, r.z, 2, 0.2f, 0.03f, 0); } } quantos = n; media = n == 0 ? 0 : s / n; ligar(carregou);
        }
        @Override public void acao(Player p, int a, int v, String t) {
            int n = 0; for (Entity e : w.perto(x + 0.5, y + 0.5, z + 0.5, a == 1 ? 160 : 48, null)) { if (!(e instanceof Robo) || ((Robo) e).dono() != p) continue; Robo r = (Robo) e; if (a == 1) { float g = n * 0.9f; w.fx(Fxs.PORTAL, r.x, r.y + 0.6, r.z, 12, 0.3f, 0.1f, 0); w.teleportar(r, x + 0.5 + Mth.cos(g) * 1.8, y + 0.1, z + 0.5 + Mth.sin(g) * 1.8); } else { r.ligado = a == 2; } n++; }
            w.aviso(p, n == 0 ? "§eNenhum robô seu por perto" : a == 1 ? "§a" + n + " robô(s) chamado(s)" : a == 2 ? "§a" + n + " robô(s) ligado(s)" : "§e" + n + " robô(s) desligado(s)"); w.som(Som.ROBO, x + 0.5, y + 1, z + 0.5, 0.8f, 1.2f);
        }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 4) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = quantos; val[3] = media; } }; m.energia(20, 18, 0).texto(42, 17, 120, "Robôs por perto: %d", 2, -1).texto(42, 28, 120, "Bateria média: %d%", 3, -1).botao(42, 40, 120, 1, -1, "Chamar meus robôs").botao(42, 56, 58, 2, -1, "Ligar").botao(104, 56, 58, 3, -1, "Desligar").mochila(); return m; }
        @Override public String info() { return "§fRobôs: " + quantos + "  " + super.info(); } @Override public Data sync() { return super.sync().put("q", quantos); } @Override public void lerSync(Data d) { super.lerSync(d); quantos = d.i("q"); }
    }

    // ------------------------------------------------------------------ docas e drones
    static final class DocaBE extends MaqBE {
        String canal = "1"; boolean recebe; private int dx, dy, dz, dur, passo = -1, vez; private ItemStack carga; private boolean voltando; private float t = -1; private int tDur; private ItemStack tItem; private boolean tVolta; private float hel;
        DocaBE() { enMax = 40000; inv = new Inv(9); }
        @SuppressWarnings("unchecked") private List<DocaBE> todas() { List<DocaBE> l = (List<DocaBE>) w.sistemas.get("docas"); if (l == null) w.sistemas.put("docas", l = new ArrayList<DocaBE>()); return l; }
        @Override public void iniciar() { if (!w.cliente && !todas().contains(this)) todas().add(this); } @Override public void sair(boolean q) { if (!w.cliente) { todas().remove(this); } }
        @Override public void derramar() { super.derramar(); if (carga != null) { w.soltar(carga, x + 0.5, y + 0.8, z + 0.5); carga = null; } }
        @Override public String textoCampo() { return canal; } @Override public float alcance() { return t >= 0 ? 400 : 5; }
        private DocaBE destino() { ItemStack a = null; for (int i = 0; i < 9 && a == null; i++) a = inv.get(i); if (a == null) return null; a = a.copy(1); List<DocaBE> l = todas(); int n = l.size(); for (int i = 0; i < n; i++) { DocaBE d = l.get((i + vez) % n); if (d != this && d.recebe && d.canal.equals(canal) && d.inv.cabe(a)) { vez = (i + vez + 1) % n; return d; } } return null; }
        @Override public void tick() {
            super.tick();
            if (passo >= 0) { if (++passo < dur) { if (w.tempo % 12 == 0) w.som(Som.ROBO, x + 0.5 + dx * (double) passo / dur, y + 4, z + 0.5 + dz * (double) passo / dur, 0.12f, 1.9f); return; } passo = -1; if (!voltando) { BlockEntity b = w.be(x + dx, y + dy, z + dz); if (b instanceof DocaBE && carga != null) { carga = b.inv().add(carga); b.marcar(); w.som(Som.POP, b.x + 0.5, b.y + 1, b.z + 0.5, 0.6f, 0.9f); w.fx(Fxs.FUMACA, b.x + 0.5, b.y + 1, b.z + 0.5, 4, 0.3f, 0.02f, 0); } voltando = true; passo = 0; sincronizar(); marcar(); } else { voltando = false; if (carga != null) { carga = inv.add(carga); if (carga != null) { w.soltar(carga, x + 0.5, y + 1, z + 0.5); carga = null; } } marcar(); sincronizar(); } return; }
            if (recebe || w.tempo % 20 != Math.floorMod(x + z, 20) || w.sinalEm(x, y, z) > 0 || inv.vazio()) return; DocaBE d = destino(); if (d == null) return; double q = Math.sqrt((d.x - x) * (d.x - x) + (d.z - z) * (d.z - z)) + Math.abs(d.y - y); int custo = 200 + (int) (q * 10); if (en < custo) return; en -= custo; for (int i = 0; i < 9; i++) if (inv.get(i) != null) { carga = inv.get(i); inv.set(i, null); break; } dx = d.x - x; dy = d.y - y; dz = d.z - z; dur = 30 + (int) (q / 0.55); passo = 0; voltando = false; w.som(Som.ROBO, x + 0.5, y + 1, z + 0.5, 0.7f, 1.3f); sincronizar(); marcar();
        }
        @Override public Data sync() { Data d = super.sync().put("cn", canal).put("re", recebe); if (passo >= 0) { d.put("dx", dx).put("dy", dy).put("dz", dz).put("du", dur).put("ps", passo).put("vo", voltando); if (carga != null) d.put("it", carga.item.key); } return d; }
        @Override public void lerSync(Data d) { super.lerSync(d); canal = d.s("cn", "1"); recebe = d.b("re"); if (!d.has("du")) { t = -1; return; } dx = d.i("dx"); dy = d.i("dy"); dz = d.i("dz"); tDur = d.i("du"); boolean v = d.b("vo"); if (t < 0 || v != tVolta) t = d.i("ps"); tVolta = v; String k = d.s("it"); tItem = Items.achar(k) == null ? null : ItemStack.of(k); }
        @Override public void animar(float dt) { hel += dt * (t >= 0 ? 1900 : 0); if (t >= 0) t = Math.min(tDur, t + dt * 20); }
        @Override public boolean desenha() { return true; }
        @Override public void desenhar(Desenho d) {
            if (recebe) return; float[] m = d.matriz(); float X = 0, Y = -0.18f, Z = 0, g = 0; if (t >= 0) { float k = Mth.clamp(t / tDur, 0, 1); if (tVolta) k = 1 - k; float a = Mth.clamp(k * 8, 0, 1), b = Mth.clamp((1 - k) * 8, 0, 1), s = Mth.clamp((k - 0.1f) / 0.8f, 0, 1); s = s * s * (3 - 2 * s); X = dx * s; Z = dz * s; Y += Math.min(a, b) * (4 + Math.max(0, dy)) * 1f + (s > 0.5f ? dy * (1 - b) : 0) + Mth.sin(d.tempo() * 4) * 0.05f; g = (float) Math.atan2(dx, -dz) * Mth.DEG + (tVolta ? 180 : 0); }
            M.mover(m, X, Y, Z); M.ry(m, -g); if (t >= 0) M.rx(m, -9); d.caixa(-3, 0, -4, 3, 2.6f, 4, 0x3A4450, false); d.caixa(-2, 2.6f, -2.6f, 2, 3.4f, 2.6f, 0xE0A030, false); d.caixa(-1.6f, 0.8f, -4.4f, 1.6f, 1.9f, -4, 0x60F0C0, true); float[] base = M.copia(m, new float[12]); for (int i = 0; i < 4; i++) { float a = (i & 1) == 0 ? -5 : 5, b = (i & 2) == 0 ? -5 : 5; d.caixa(Math.min(0, a), 1.6f, b - 0.5f, Math.max(0, a), 2.4f, b + 0.5f, 0x8A949E, false); System.arraycopy(base, 0, m, 0, base.length); M.mover(m, a / 16, 2.7f / 16, b / 16); M.ry(m, hel + i * 40); d.caixa(-3.4f, 0, -0.4f, 3.4f, 0.3f, 0.4f, 0xD8DEE6, false); System.arraycopy(base, 0, m, 0, base.length); }
            if (t >= 0 && !tVolta && tItem != null) { M.mover(m, 0, -0.24f, 0); M.escala(m, 0.4f); d.item(tItem); }
        }
        @Override public String info() { return "§b" + (recebe ? "recebe" : "envia") + " §fcanal " + canal + "  " + super.info(); }
        @Override public void acao(Player p, int a, int v, String s) { if (a == 1) recebe = !recebe; else if (s != null) canal = s.trim().isEmpty() ? "1" : s.trim().length() > 16 ? s.trim().substring(0, 16) : s.trim(); sincronizar(); marcar(); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 3) { @Override public void tick() { val[0] = en; val[1] = enMax; val[2] = recebe ? 1 : 0; } }; m.energia(154, 18, 0).quadro(inv, 0, 3, 3, 8, 18).botao(68, 18, 80, 1, 2, "Doca envia", "Doca recebe").texto(68, 36, 80, "Canal", -1, -1).campo(68, 46, 80, 2).texto(68, 62, 84, "Voa até a doca do mesmo canal", -1, -1).mochila(); return m; }
        @Override public void salvar(Data d) { super.salvar(d); d.put("cn", canal).put("re", recebe); if (carga != null) d.put("cg", carga.salvar()); } @Override public void carregar(Data d) { super.carregar(d); canal = d.s("cn", "1"); recebe = d.b("re"); if (d.has("cg")) { carga = ItemStack.ler(d.data("cg")); if (carga != null) carga = inv.add(carga); } }
    }

    // ------------------------------------------------------------------ torreta
    static final class TorretaBE extends MaqBE {
        private float yaw, pit, vYaw, vPit, coice; TorretaBE() { enMax = 20000; inv = new Inv(9) { @Override public boolean aceita(int i, ItemStack s) { return s.item.key.startsWith("flecha"); } }; }
        @Override public void tick() {
            super.tick(); if (w.tempo % 5 != 0) return; int q = -1; for (int i = 0; i < 9 && q < 0; i++) if (inv.get(i) != null) q = i; boolean on = q >= 0 && en >= 80 && w.sinalEm(x, y, z) == 0; ligar(on); if (!on) return; double X = x + 0.5, Y = y + 1.05, Z = z + 0.5; Mob m = alvo(w, X, Y, Z, 20); if (m == null) return; double t = Math.sqrt(m.dist2(X, Y, Z)) / 2.4, ax = m.x + m.vx * t - X, ay = m.y + m.alt * 0.6 - Y + t * t * 0.02, az = m.z + m.vz * t - Z; float ny = (float) Math.atan2(ax, -az) * Mth.DEG, np = -(float) Math.atan2(ay, Math.sqrt(ax * ax + az * az)) * Mth.DEG; boolean mira = Math.abs(Mth.wrap(ny - yaw)) < 25; yaw = ny; pit = np; sincronizar(); if (!mira || w.tempo % 10 != 0) return;
            ItemStack f = inv.get(q); en -= 80; Projetil p = new Projetil(); p.qual = Projetil.FLECHA; p.st = f.copy(1); p.w = w; p.dano = 3.2f; p.pegavel = false; atira(p, X, Y, Z, ax, ay, az, 2.4f); w.nascer(p); f.n--; inv.set(q, f); w.som(Som.ARCO, X, Y, Z, 0.8f, 1.4f);
        }
        @Override public Data sync() { return super.sync().put("yw", yaw).put("pt", pit).put("t", (int) (w.tempo % 100000)); } @Override public void lerSync(Data d) { super.lerSync(d); yaw = d.f("yw"); pit = d.f("pt"); }
        @Override public void animar(float dt) { float k = Math.min(1, dt * 12); vYaw += Mth.wrap(yaw - vYaw) * k; vPit += (pit - vPit) * k; } @Override public boolean desenha() { return true; }
        @Override public void desenhar(Desenho d) { float[] m = d.matriz(); M.mover(m, 0, 0.5f, 0); M.ry(m, -vYaw); M.rx(m, -vPit); d.caixa(-3.5f, -2.5f, -3, 3.5f, 3, 5, 0x6F8FA8, false); d.caixa(-1, -1, -11, 1, 1, -3, 0x3A4048, false); d.caixa(-1.6f, -1.6f, -11.6f, 1.6f, 1.6f, -10, 0x9AA4AE, false); d.caixa(-4.5f, -1.5f, -1, -3.5f, 1.5f, 3, 0x3A4048, false); d.caixa(3.5f, -1.5f, -1, 4.5f, 1.5f, 3, 0x3A4048, false); d.caixa(-1, 1.2f, -3.3f, 1, 2.2f, -3, ligada() ? 0xFF4030 : 0x502020, ligada()); }
        @Override public Menu menu(Player p) { Maq.Tela m = new Maq.Tela(p, this, 2) { @Override public void tick() { val[0] = en; val[1] = enMax; } }; m.energia(20, 18, 0).quadro(inv, 0, 3, 3, 62, 18).texto(120, 22, 52, "Ponha flechas. Alcance: 20 blocos", -1, -1).mochila(); return m; }
    }

    // ------------------------------------------------------------------ registro
    static void registrar() {
        Maq.Bloco b = Maq.r(new Maq.Bloco("estacao_robo", "Estação de Robôs", EstacaoBE::new)); b.orient(Block.O_FRENTE4); Eletrica.face(b, Mach.ROBO, "antena", "listras", "rosto", "rosto", 0x60F0C0, 0xFFE060); b.brilha(4, 9, 7).dica("Recarrega robôs a 12 blocos, chama e desliga todos de uma vez");
        b = Maq.r(new Maq.Bloco("doca_drone", "Doca de Drone", DocaBE::new)); b.forma(new Shapes.Altura(5)).vazado(Block.OPACO); Eletrica.face(b, Mach.ROBO, "alvo", "listras", "listras", null, 0xF0B030, 0); b.dica("Um drone leva os itens até a outra doca do mesmo canal, voando");
        b = Maq.r(new Maq.Bloco("torreta", "Torreta", TorretaBE::new)); b.forma(new Shapes.Caixas(Shapes.cx(2, 0, 2, 14, 4, 14), Shapes.cx(5, 4, 5, 11, 12, 11))).vazado(Block.OPACO); Eletrica.face(b, Mach.ROBO, "alvo", "listras", "listras", null, 0xF05040, 0); b.dica("Atira flechas sozinha. Precisa de energia e munição");
    }
}
