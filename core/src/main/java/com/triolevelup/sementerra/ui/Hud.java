package com.triolevelup.sementerra.ui;

import com.triolevelup.sementerra.Jogo;
import com.triolevelup.sementerra.Opcoes;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Enc;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.render.Gfx;
import com.triolevelup.sementerra.server.Conquistas;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Tudo que aparece por cima do mundo: vida, barra, avisos, chefes, mapa e nomes. */
public final class Hud {
    private final Jogo j; private String aviso = ""; private double avisoAte; private String tGrande = "", tPequeno = ""; private double tIni = -99; private Item ultimo; private int ultimaMao = -1; private double nomeAte; private final ArrayList<String> conq = new ArrayList<String>(); private double conqIni; private float vida = 20, tremeVida; private float vidaAnt = 20; private int tick; private final ArrayList<Mob> chefes = new ArrayList<Mob>(); private final float[] pt = new float[3];
    public Hud(Jogo j) { this.j = j; }
    public void limpar() { aviso = ""; avisoAte = 0; tIni = -99; conq.clear(); ultimo = null; vida = vidaAnt = 20; chefes.clear(); }
    public void aviso(String t) { aviso = t; avisoAte = j.relogio + 1.6 + t.length() * 0.055; }
    public void titulo(String a, String b) { tGrande = a; tPequeno = b == null ? "" : b; tIni = j.relogio; }
    public void conquista(String k) { if (conq.isEmpty()) conqIni = j.relogio; conq.add(k); }

    public void tick() {
        tick++; Eu eu = j.cli.eu; if (eu.vida < vidaAnt - 0.01f) tremeVida = 1; vidaAnt = eu.vida; tremeVida *= 0.85f; vida += (eu.vida - vida) * 0.35f; Item i = eu.itemMao(); if (i != ultimo || eu.mao != ultimaMao) { ultimo = i; ultimaMao = eu.mao; if (i != null) nomeAte = j.relogio + 2; }
        if (tick % 10 == 0) { chefes.clear(); for (Entity e : j.cli.w.entidades) if (e instanceof Mob && !e.morta && ((Mob) e).ehChefe() && ((Mob) e).vida > 0 && e.dist2(eu) < 64 * 64 && chefes.size() < 3) chefes.add((Mob) e); }
        if (!conq.isEmpty() && j.relogio - conqIni > 5) { conq.remove(0); conqIni = j.relogio; } j.cena.mapa.alt = eu.by();
    }

    public void desenhar(float alfa, boolean mira) {
        Pincel p = j.p; Cliente c = j.cli; Eu eu = c.eu; float W = p.W, H = p.H; boolean jog = !eu.espectador(), sobrev = jog && !eu.criativo();
        bordas(p, c, eu, alfa); nomes(p, c, alfa); if (mira) { if (!j.ui.toque || j.op.toqueMira || !j.toque.usado) mira(p, eu, W, H); }
        if (jog) { barra(p, eu, W, H); if (sobrev) estado(p, eu, W, H); } chefes(p, W); avisos(p, eu, W, H, sobrev); if (!(j.tela() instanceof Telas.Fala)) conversa(p, c, H, sobrev); if (eu.montaria instanceof com.triolevelup.sementerra.entity.Veiculo) painel(p, (com.triolevelup.sementerra.entity.Veiculo) eu.montaria, W); if (j.op.dicas && mira) alvo(p, c, eu, W); float ty = canto(p, c, eu, W); efeitos(p, eu, W, ty); titulos(p, W, H); conquistas(p, W); if (j.op.coordenadas) numeros(p, c, eu); if (mira && j.segurando(Opcoes.JOGADORES)) colegas(p, c, W);
    }

    /** Com o controle na mão: o que cada gatilho faz agora. */
    public void botoes(Pincel p) {
        Eu eu = j.cli.eu; float y = p.H - 15; if (eu.dormindo > 0) { Controle.dicas(p, 6, y, false, Controle.B, "Levantar"); return; } if (eu.montaria != null) { boolean v = eu.montaria instanceof com.triolevelup.sementerra.entity.Veiculo && ((com.triolevelup.sementerra.entity.Veiculo) eu.montaria).piloto() == eu; if (!v) Controle.dicas(p, 6, y, false, Controle.B, "Descer"); else if (((com.triolevelup.sementerra.entity.Veiculo) eu.montaria).voa()) Controle.dicas(p, 6, y, false, Controle.RT, "Frente", Controle.A, "Subir", Controle.B, "Baixar", Controle.R3, "Sair"); else Controle.dicas(p, 6, y, false, Controle.RT, "Acelerar", Controle.LT, "Ré", Controle.B, "Sair"); return; }
        World.Raio m = eu.mira; ItemStack s = eu.naMao(); String a = m == null ? null : m.ent != null ? "Atacar" : "Quebrar", u = m != null && m.ent != null ? m.ent instanceof com.triolevelup.sementerra.entity.Veiculo ? "Entrar" : m.ent instanceof Mob ? ((Mob) m.ent).indole == Species.NPC ? "Conversar" : s != null ? "Usar" : null : "Usar" : m != null && j.cli.w.bloco(m.x, m.y, m.z).interativo() && !eu.agachado ? "Abrir" : s == null ? null : s.item.bloco != null ? m != null ? "Colocar" : null : s.item.fome > 0 ? "Comer" : s.item.aoSoltar ? "Puxar" : s.item.escudo ? "Defender" : "Usar";
        if (a != null && u != null) Controle.dicas(p, 6, y, false, Controle.RT, a, Controle.LT, u); else if (a != null) Controle.dicas(p, 6, y, false, Controle.RT, a); else if (u != null) Controle.dicas(p, 6, y, false, Controle.LT, u); else Controle.dicas(p, 6, y, false, Controle.Y, "Mochila");
    }

    // ------------------------------------------------------------------ bordas da tela
    private void moldura(Pincel p, int cor, float f) { if (f <= 0.01f) return; int a = (int) (Mth.clamp(f, 0, 1) * 255); float W = p.W, H = p.H, h = H * 0.32f; p.grad(0, 0, W, h, cor, a, cor, 0); p.grad(0, H - h, W, h, cor, 0, cor, a); for (int i = 0; i < 10; i++) { float w = W * 0.022f; int q = (int) (a * (1 - i / 10f) * 0.75f); p.ret(i * w, 0, w, H, cor, q); p.ret(W - (i + 1) * w, 0, w, H, cor, q); } }
    private void bordas(Pincel p, Cliente c, Eu eu, float alfa) {
        if (eu.ferido > 0) moldura(p, 0xC01010, (eu.ferido - alfa) / 10f * 0.42f); if (!eu.criativo() && eu.vida > 0 && eu.vida <= 6) moldura(p, 0x900008, (0.22f + 0.12f * Mth.sin((float) j.relogio * 5)) * (7 - eu.vida) / 6); if (eu.tem(Fx.GELO)) moldura(p, 0xC8E8FF, 0.45f); if (eu.fogo > 0) moldura(p, 0xFF8010, 0.35f + 0.08f * Mth.sin((float) j.relogio * 13)); if (eu.tem(Fx.VENENO)) moldura(p, 0x409020, 0.18f);
        float v = Mth.lerp(c.veuAnt, c.veu, alfa); if (v > 0) { p.ret(0, 0, p.W, p.H, 0x5A20A8, (int) (v * 190)); for (int i = 0; i < 26; i++) { float a = i * 2.39996f + (float) j.relogio * (1.2f + v * 2), r = (i + Mth.frac((float) j.relogio * 0.7f)) / 26f * p.W * 0.6f; float t = 3 + r * 0.05f; p.ret(p.W / 2 + Mth.cos(a) * r - t / 2, p.H / 2 + Mth.sin(a) * r * 0.7f - t / 2, t, t, i % 2 == 0 ? 0xC080FF : 0x8040E0, (int) (v * 170)); } }
        if (eu.dormindo > 0) { p.ret(0, 0, p.W, p.H, c.sonhando ? 0x2A1048 : 0x04040C, Math.min(225, eu.dormindo * 3)); if (eu.dormindo > 8 && !j.ui.toque && !j.controle.usado) p.centro("§e" + com.triolevelup.sementerra.Opcoes.nomeTecla(j.op.tecla[com.triolevelup.sementerra.Opcoes.AGACHA]) + "§f para levantar", p.W / 2, p.H - 54, 0xFFFFFF); }
    }

    /** Nomes e corações sobre jogadores, bichos batizados e chefes. */
    private void nomes(Pincel p, Cliente c, float alfa) {
        if (c.w == null) return; for (int i = 0; i < c.w.entidades.size(); i++) { Entity e = c.w.entidades.get(i); if (e == c.eu || !(e instanceof Living) || e.morta) continue; String n = null; float dist = 40; if (e instanceof Player) { if (((Player) e).espectador() || ((Living) e).tem(Fx.INVISIVEL)) continue; n = ((Player) e).nick; dist = ((Player) e).agachado ? 14 : 64; } else if (e instanceof Mob) { Mob m = (Mob) e; if (m.apelido != null && !m.apelido.isEmpty()) { n = m.apelido; dist = 24; } } if (n == null) continue; double x = e.px + (e.x - e.px) * alfa, y = e.py + (e.y - e.py) * alfa + e.alt + 0.45, z = e.pz + (e.z - e.pz) * alfa; float d = (float) Math.sqrt(e.dist2(c.eu)); if (d > dist || j.cena.projetar(x, y, z, (int) (p.W * p.E), (int) (p.H * p.E), pt) == null) continue; float k = Mth.clamp(9f / Math.max(4, d), 0.5f, 1.6f), X = pt[0] / p.E, Y = pt[1] / p.E, w = Fonte.larg(n) * k; p.ret(X - w / 2 - 2 * k, Y - 5 * k, w + 4 * k, 11 * k, 0x000000, 90); p.centro(n, X, Y - 3 * k, e instanceof Player ? 0xFFFFFF : 0xFFE68A, 255, k); }
    }

    // ------------------------------------------------------------------ centro
    private void mira(Pincel p, Eu eu, float W, float H) {
        float x = Math.round(W / 2 * p.E) / p.E, y = Math.round(H / 2 * p.E) / p.E; if (j.cena.visao != 2) { p.ret(x - 5, y - 1, 10, 2, 0x000000, 90); p.ret(x - 1, y - 5, 2, 10, 0x000000, 90); p.ret(x - 4.5f, y - 0.5f, 9, 1, 0xFFFFFF, 230); p.ret(x - 0.5f, y - 4.5f, 1, 9, 0xFFFFFF, 230); }
        float g = eu.carga(); if (g < 0.98f && !eu.espectador()) { p.ret(x - 8, y + 9, 16, 3, 0x000000, 130); p.ret(x - 7, y + 10, 14 * g, 1, 0xFFFFFF, 230); } if (eu.usando > 0 && eu.naMao() != null) { Item i = eu.naMao().item; if (i.duracao > 0) { float f = Math.min(1, eu.usando / (float) (i.aoSoltar ? 20 : i.duracao)); p.ret(x - 11, y + 14, 22, 3, 0x000000, 130); p.ret(x - 10, y + 15, 20 * f, 1, f >= 1 ? 0x8AE060 : 0xFFE070, 255); } }
    }
    private void barra(Pincel p, Eu eu, float W, float H) {
        float x = (int) (W / 2) - 91, y = H - 22; p.ret(x - 1, y - 1, 184, 23, Pincel.BORDA, 200); for (int i = 0; i < 9; i++) { p.ret(x + i * 20 + 1, y + 0, 20, 20, i % 2 == 0 ? 0x2A3040 : 0x262B3A, 190); p.moldura(x + i * 20 + 1, y, 20, 20, 0x4A5468, 160); }
        float s = x + eu.mao * 20; p.moldura(s - 1, y - 2, 24, 24, 0xFFFFFF, 255); p.moldura(s, y - 1, 22, 22, 0xC8D0E0, 255); for (int i = 0; i < 9; i++) p.pilha(eu.inv.get(i), x + i * 20 + 3, y + 2); ItemStack q = eu.segunda.get(0); if (q != null) { float ox = x - 28; p.ret(ox, y - 1, 22, 22, Pincel.BORDA, 200); p.ret(ox + 1, y, 20, 20, 0x2A3040, 190); p.moldura(ox + 1, y, 20, 20, 0x4A5468, 160); p.pilha(q, ox + 3, y + 2); }
    }

    /** Vida, comida, armadura, ar, mana e experiência. */
    private void estado(Pincel p, Eu eu, float W, float H) {
        float x = (int) (W / 2) - 91, y = H - 28; p.ret(x, y, 182, 4, 0x000000, 190); p.ret(x + 1, y + 1, 180, 2, 0x26402A); p.ret(x + 1, y + 1, 180 * Mth.clamp(eu.xp, 0, 1), 2, 0x8AF040); if (eu.xpNivel > 0) { String n = "" + eu.xpNivel; float w = Fonte.larg(n); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (a != 0 || b != 0) p.seco(n, x + 91 - w / 2 + a, y - 7 + b, 0x101810); p.seco(n, x + 91 - w / 2, y - 7, 0x9AF050); }
        y -= 11; int cor = eu.tem(Fx.VENENO) ? 0x8AB030 : eu.tem(Fx.DEFINHAR) ? 0x4A4048 : eu.tem(Fx.GELO) ? 0x8AC8F0 : 0xE8303C; int n = Math.min(20, (int) Math.ceil(eu.vidaMax / 2)); int ord = tick / 3 % 26; for (int i = 0; i < n; i++) { float cx = x + i % 10 * 8, cy = y - i / 10 * 9; if (eu.vida <= 4 && !j.ui.toque) cy += Mth.sin(tick * 1.3f + i * 2) > 0.3f ? 1 : 0; if (eu.tem(Fx.REGENERACAO) && ord == i) cy -= 2; if (tremeVida > 0.3f && (tick & 1) == 0) cy -= 1; p.parte(Icones.CORA_FUNDO, 0, 0, 9, 9, cx, cy, 9, 9, tremeVida > 0.5f ? 0xFFFFFF : 0xE0E0E0, 255); float v = eu.vida - i * 2; if (v >= 1.5f) p.parte(Icones.CORA, 0, 0, 9, 9, cx, cy, 9, 9, cor, 255); else if (v > 0) p.parte(Icones.CORA_MEIO, 0, 0, 9, 9, cx, cy, 9, 9, cor, 255); }
        float ya = y - (n - 1) / 10 * 9 - 9; if (eu.absorcao > 0) { for (int i = 0; i < Math.min(10, Math.ceil(eu.absorcao / 2)); i++) { p.parte(Icones.CORA_FUNDO, 0, 0, 9, 9, x + i * 8, ya, 9, 9, 0xFFFFFF, 255); p.parte(eu.absorcao - i * 2 >= 1.5f ? Icones.CORA : Icones.CORA_MEIO, 0, 0, 9, 9, x + i * 8, ya, 9, 9, 0xF0C030, 255); } ya -= 9; }
        int prot = 0; for (ItemStack a : eu.armadura) if (a != null) prot += a.item.protecao; if (prot > 0) for (int i = 0; i < 10; i++) { float cx = x + i * 8; p.parte(Icones.ESCUDO_FUNDO, 0, 0, 9, 9, cx, ya, 9, 9, 0xFFFFFF, 255); if (prot > i * 2) p.parte(prot >= i * 2 + 2 ? Icones.ESCUDO : Icones.ESCUDO_MEIO, 0, 0, 9, 9, cx, ya, 9, 9, prot > 20 + i * 2 ? 0x8AE0FF : 0xD8DEE8, 255); }
        float xd = x + 182 - 9, yd = y; if (eu.montaria instanceof Living && ((Living) eu.montaria).vidaMax > 0) { Living m = (Living) eu.montaria; int k = Math.min(20, (int) Math.ceil(m.vidaMax / 2)); for (int i = 0; i < k; i++) { float cx = xd - i % 10 * 8, cy = yd - i / 10 * 9; p.parte(Icones.CORA_FUNDO, 0, 0, 9, 9, cx, cy, 9, 9, 0xFFFFFF, 255); if (m.vida > i * 2) p.parte(m.vida >= i * 2 + 1.5f ? Icones.CORA : Icones.CORA_MEIO, 0, 0, 9, 9, cx, cy, 9, 9, 0xE07A30, 255); } yd -= (k - 1) / 10 * 9 + 9; }
        else { int cf = eu.tem(Fx.FOME) ? 0x9AB060 : 0xFFFFFF; for (int i = 0; i < 10; i++) { float cx = xd - i * 8, cy = yd + (eu.sat <= 0 && (tick + i * 7) % 40 < 2 ? 1 : 0); p.parte(Icones.COXA_FUNDO, 0, 0, 9, 9, cx, cy, 9, 9, 0xFFFFFF, 255); int f = eu.fome - i * 2; if (f >= 1) p.parte(f >= 2 ? Icones.COXA : Icones.COXA_MEIO, 0, 0, 9, 9, cx, cy, 9, 9, cf, 255); } yd -= 9; }
        if (eu.ar < 300) { int b = (int) Math.ceil(eu.ar * 10 / 300f); for (int i = 0; i < 10; i++) if (i < b) p.parte(Icones.BOLHA, 0, 0, 9, 9, xd - i * 8, yd, 9, 9, 0xFFFFFF, 255); else if (i == b && eu.ar % 30 > 22) p.parte(Icones.ESTOURO, 0, 0, 9, 9, xd - i * 8, yd, 9, 9, 0xFFFFFF, 255); yd -= 9; }
        ItemStack q = eu.naMao(); if (eu.mana < eu.manaMax - 0.5f || q != null && q.item.custoMana > 0) { p.ret(x + 101, yd + 2, 81, 5, 0x000000, 190); p.ret(x + 102, yd + 3, 79, 3, 0x241A44); p.ret(x + 102 + 79 * (1 - Mth.clamp(eu.mana / Math.max(1, eu.manaMax), 0, 1)), yd + 3, 79 * Mth.clamp(eu.mana / Math.max(1, eu.manaMax), 0, 1), 3, 0x8A60FF); p.parte(Icones.ESTRELA_FUNDO, 0, 0, 9, 9, x + 92, yd, 9, 9, 0xFFFFFF, 255); p.parte(Icones.ESTRELA, 0, 0, 9, 9, x + 92, yd, 9, 9, 0xFFFFFF, 255); }
    }

    private void avisos(Pincel p, Eu eu, float W, float H, boolean sobrev) {
        float y = H - (sobrev ? 62 : 40); if (j.relogio < nomeAte && eu.naMao() != null && !eu.espectador()) { int a = (int) (Mth.clamp((float) (nomeAte - j.relogio) * 3, 0, 1) * 255); p.centro(eu.naMao().nome(), W / 2, y, raro(eu.naMao().item.raridade), a, 1); } if (j.relogio < avisoAte) { int a = (int) (Mth.clamp((float) (avisoAte - j.relogio) * 3, 0, 1) * 255); List<String> l = Fonte.quebra(aviso, (int) Math.min(W - 30, 280)); for (int i = 0; i < l.size(); i++) { float yy = y - 14 - (l.size() - 1 - i) * 11, w = Fonte.larg(l.get(i)); p.ret(W / 2 - w / 2 - 4, yy - 2, w + 8, 11, 0x000000, a * 90 / 255); p.centro(l.get(i), W / 2, yy, 0xFFF2C0, a, 1); } }
    }
    private void conversa(Pincel p, Cliente c, float H, boolean sobrev) {
        long t = System.currentTimeMillis(); float y = H - (j.ui.toque ? H * 0.56f : sobrev ? 64 : 44), larg = Math.min(p.W * 0.46f, 230); int n = 0; for (int i = c.conversa.size() - 1; i >= 0 && n < 8; i--) { Cliente.Linha l = c.conversa.get(i); float idade = (t - l.quando) / 1000f; if (idade > 9) break; int a = (int) (Mth.clamp((9 - idade) * 1.4f, 0, 1) * 255); List<String> q = Fonte.quebra(l.t, (int) larg); for (int k = q.size() - 1; k >= 0 && n < 8; k--, n++) { p.ret(2, y - 2, larg + 6, 11, 0x000000, a * 100 / 255); p.texto(q.get(k), 5, y, 0xFFFFFF, a, 1, true); y -= 11; } }
    }

    // ------------------------------------------------------------------ alto da tela
    private void chefes(Pincel p, float W) { float y = 12; for (Mob m : chefes) { if (m.morta || m.vida <= 0) continue; float w = Math.min(200, W * 0.5f), x = W / 2 - w / 2, f = Mth.clamp(m.vida / Math.max(1, m.vidaMax), 0, 1); p.centro(m.nome(), W / 2, y - 9, 0xFFD8E8); p.ret(x - 1, y, w + 2, 7, 0x000000, 210); p.ret(x, y + 1, w, 5, 0x3A1020); p.ret(x, y + 1, w * f, 5, 0xD83A6A); p.ret(x, y + 1, w * f, 1, 0xFF8AB0); for (int i = 1; i < 10; i++) p.ret(x + w * i / 10, y + 1, 1, 5, 0x000000, 80); y += 20; } alvoY = y > 12 ? y - 6 : 3; }
    private float alvoY;
    /** Velocidade, reservas e altura do veículo. */
    private void painel(Pincel p, com.triolevelup.sementerra.entity.Veiculo v, float W) {
        boolean co = v.combMax > 0, en = v.enMax > 0; String n = v.nome() + "  §f" + Math.round(Math.abs(v.velMedia) * 72) + " km/h" + (v.voa() ? "  §7" + Math.max(0, Math.round((float) v.y - v.w.topo(v.bx(), v.bz()))) + " m" : ""); float w = Math.max(110, Fonte.larg(n) + 8), x = (int) (W / 2 - w / 2), y = alvoY, h = 13 + (co ? 7 : 0) + (en ? 7 : 0); p.ret(x - 1, y - 1, w + 2, h + 2, Pincel.BORDA, 210); p.ret(x, y, w, h, 0x1C2230, 210); p.texto(n, x + 4, y + 3, 0x8AE0A0); y += 13;
        if (co) { medidor(p, x + 4, y, w - 8, v.pComb, v.pComb < 12 && tick / 5 % 2 == 0 ? 0xFF4030 : 0xF09030); y += 7; } if (en) medidor(p, x + 4, y, w - 8, v.pEn, v.pEn < 12 && tick / 5 % 2 == 0 ? 0xFF4030 : 0x50C8F0); alvoY += h + 6;
    }
    private void medidor(Pincel p, float x, float y, float w, int v, int cor) { p.ret(x, y, w, 4, 0x000000, 200); p.ret(x + 1, y + 1, (w - 2) * Mth.clamp(v / 100f, 0, 1), 2, cor); }
    /** O que está na mira: nome do bloco ou da criatura, com vida. */
    private void alvo(Pincel p, Cliente c, Eu eu, float W) {
        World.Raio m = eu.mira; if (m == null || eu.dormindo > 0) return; String n, sub = ""; ItemStack ic = null; float f = -1; int cor = 0xFFFFFF, corSub = 0xFF9A7A;
        if (m.ent != null) { if (!(m.ent instanceof Living)) return; Living l = (Living) m.ent; if (l.tem(Fx.INVISIVEL)) return; n = l.nome(); f = Mth.clamp(l.vida / Math.max(1, l.vidaMax), 0, 1); if (l instanceof Mob) { Mob b = (Mob) l; if (b.ehChefe()) return; cor = b.indole == Species.HOSTIL ? 0xFF9A8A : b.indole == Species.NPC ? 0xFFE68A : 0xC8F0B0; sub = b.manso ? "amigo" : b.dna != 0 ? "criatura desta semente" : ""; } }
        else { Block b = c.w.bloco(m.x, m.y, m.z); if (b.ar()) return; n = b.nome; if (b.item != null) ic = new ItemStack(b.item, 1); if (!Player.podeColher(b, eu.naMao())) { sub = "precisa de " + Tool.NOME[b.ferramenta].toLowerCase() + (b.nivel > 1 ? " melhor" : ""); } else { com.triolevelup.sementerra.world.BlockEntity e = c.w.be(m.x, m.y, m.z); String i = e == null ? b instanceof com.triolevelup.sementerra.block.Nature.Cultivo ? c.w.meta(m.x, m.y, m.z) >= 4 ? "§apronto para colher" : "crescendo: " + c.w.meta(m.x, m.y, m.z) * 25 + "%" : null : e.info(); if (i != null) { sub = i; corSub = 0xB8C0D0; } } }
        float w = Math.max(Fonte.larg(n), Fonte.larg(sub)) + (ic != null ? 20 : 0), h = (sub.isEmpty() && f < 0 ? 9 : 19); if (ic != null) h = Math.max(h, 16); float x = (int) (W / 2 - w / 2), y = alvoY; p.ret(x - 4, y, w + 8, h + 5, 0x10131C, 170); p.moldura(x - 4, y, w + 8, h + 5, 0x4A5468, 150); float tx = x; if (ic != null) { p.item(ic, x - 1, y + 2, 16, 255); tx += 20; } p.texto(n, tx, y + (ic != null && sub.isEmpty() ? 7 : 3), cor); if (f >= 0) { p.ret(tx, y + 14, Math.max(60, w), 4, 0x000000, 200); p.ret(tx + 1, y + 15, (Math.max(60, w) - 2) * f, 2, Mth.hsv(f * 0.33f, 0.8f, 0.95f)); if (!sub.isEmpty()) p.texto(sub, tx, y + 20, 0x9AA4B8, 200, 1, true); } else if (!sub.isEmpty()) p.texto(sub, tx, y + 13, corSub);
    }
    /** Lado do mapinha do canto (tocar nele abre o mapa inteiro). */
    static float ladoMapa(float H) { return Math.min(62, H * 0.27f); }
    /** Mapa pequeno e hora. Devolve o y livre abaixo. */
    private float canto(Pincel p, Cliente c, Eu eu, float W) {
        if (!j.op.minimapa) return 4; float t = ladoMapa(p.H), x = W - t - 5, y = 5; p.ret(x - 2, y - 2, t + 4, t + 4, Pincel.BORDA, 220); p.ret(x - 1, y - 1, t + 2, t + 2, 0x4A5468, 255); p.ret(x, y, t, t, 0x14171F); float esc = 1; mapa(p, eu, x, y, t, t, eu.x, eu.z, esc); for (Entity e : c.w.entidades) if (e instanceof Player && e != eu) ponto(p, x, y, t, eu, e, 0x60D0FF, esc); else if (e instanceof Mob && ((Mob) e).indole == Species.HOSTIL && e.dist2(eu) < 900) ponto(p, x, y, t, eu, e, 0xFF5040, esc); else if (e instanceof Mob && ((Mob) e).indole == Species.NPC) ponto(p, x, y, t, eu, e, 0xFFE060, esc); seta(p, x + t / 2, y + t / 2, eu.yaw, 3.6f); p.centro("N", x + t / 2, y + 1, 0xFFFFFF, 220, 1); y += t + 5; long h = (c.w.hora + 6000) % 24000; String s = c.w.dim.horaFixa >= 0 ? c.w.dim.nome : String.format(java.util.Locale.ROOT, "%02d:%02d", h / 1000, h % 1000 * 60 / 1000); p.direita(s, W - 5, y, 0xD0D8E8); return y + 13;
    }
    private void ponto(Pincel p, float x, float y, float t, Eu eu, Entity e, int cor, float esc) { float dx = (float) (e.x - eu.x) * esc, dz = (float) (e.z - eu.z) * esc; if (Math.abs(dx) > t / 2 - 1 || Math.abs(dz) > t / 2 - 1) return; p.ret(x + t / 2 + dx - 1.5f, y + t / 2 + dz - 1.5f, 3, 3, 0x000000, 200); p.ret(x + t / 2 + dx - 1, y + t / 2 + dz - 1, 2, 2, cor); }
    static void seta(Pincel p, float x, float y, float yaw, float r) { float s = Mth.sin(yaw * Mth.RAD), c = -Mth.cos(yaw * Mth.RAD); for (int k = 0; k < 2; k++) { float q = k == 0 ? r + 1 : r; int cor = k == 0 ? 0x000000 : 0xFFFFFF; p.linha(x + s * q, y + c * q, x - s * q * 0.8f + c * q * 0.8f, y - c * q * 0.8f - s * q * 0.8f, k == 0 ? 2.6f : 1.3f, cor, 255); p.linha(x + s * q, y + c * q, x - s * q * 0.8f - c * q * 0.8f, y - c * q * 0.8f + s * q * 0.8f, k == 0 ? 2.6f : 1.3f, cor, 255); } }
    /** Desenha o mapa explorado numa janela, centrado em (mx, mz), com esc pixels por bloco. */
    void mapa(Pincel p, Eu eu, float x, float y, float w, float h, double mx, double mz, float esc) { p.recorte(x, y, w, h); int r0 = Mth.floor((mx - w / 2 / esc) / 128), r1 = Mth.floor((mx + w / 2 / esc) / 128), s0 = Mth.floor((mz - h / 2 / esc) / 128), s1 = Mth.floor((mz + h / 2 / esc) / 128); for (int a = s0; a <= s1; a++) for (int b = r0; b <= r1; b++) p.imagem(j.cena.mapa.textura(b, a), (float) (x + w / 2 + (b * 128 - mx) * esc), (float) (y + h / 2 + (a * 128 - mz) * esc), 128 * esc, 128 * esc, 0, 0, 1, 1, 0xFFFFFF, 255); p.semRecorte(); }

    private void efeitos(Pincel p, Eu eu, float W, float y) { int n = 0; for (int f = 0; f < Fx.N; f++) { if (eu.efT[f] <= 0) continue; if (++n > (j.ui.toque ? 5 : 9)) break; String t = Fx.NOME[f] + (eu.efN[f] > 0 ? " " + Enc.romano(eu.efN[f] + 1) : ""), q = eu.efT[f] > 36000 ? "sempre" : eu.efT[f] / 1200 + ":" + (eu.efT[f] / 20 % 60 < 10 ? "0" : "") + eu.efT[f] / 20 % 60; float w = Math.max(Fonte.larg(t), Fonte.larg(q)) + 14; p.ret(W - w - 5, y, w + 2, 20, 0x10131C, 150); p.ret(W - w - 5, y, 2, 20, Fx.COR[f]); if (eu.efT[f] > 200 || tick / 5 % 2 == 0) p.ret(W - w - 1, y + 7, 6, 6, Fx.COR[f]); p.texto(t, W - w + 8, y + 2, Fx.ruim(f) ? 0xFF9A8A : 0xE8F0FF); p.texto(q, W - w + 8, y + 11, 0x9AA4B8); y += 22; } }
    private void titulos(Pincel p, float W, float H) { float t = (float) (j.relogio - tIni); if (t < 0 || t > 4.2f) return; float a = Mth.clamp(t * 3, 0, 1) * Mth.clamp((4.2f - t) * 1.6f, 0, 1); float e = Math.min(3, (W - 30) / Math.max(1, Fonte.larg(tGrande))); p.centro(tGrande, W / 2, H * 0.26f, 0xFFFFFF, (int) (a * 255), e); if (!tPequeno.isEmpty()) { List<String> l = Fonte.quebra(tPequeno, (int) Math.min(W - 40, 260)); for (int i = 0; i < l.size(); i++) p.centro(l.get(i), W / 2, H * 0.26f + e * 10 + 4 + i * 11, 0xD8E0F0, (int) (a * 255), 1); } }
    private void conquistas(Pincel p, float W) { if (conq.isEmpty()) return; Conquistas.C c = Conquistas.get(conq.get(0)); if (c == null) return; float t = (float) (j.relogio - conqIni), w = Math.max(120, Fonte.larg(c.nome) + 34), k = Mth.clamp(t * 3, 0, 1) * Mth.clamp((5 - t) * 3, 0, 1); k = k * k * (3 - 2 * k); float x = W - w * k - 4 * k + 6 * (1 - k), y = 4; p.painel(x, y, w, 27, 0x2A3448, 250); Item i = Items.achar(c.icone); if (i != null) p.item(new ItemStack(i, 1), x + 6, y + 5, 16, 255); p.texto("Conquista!", x + 27, y + 5, 0xFFE65A); p.texto(c.nome, x + 27, y + 15, 0xFFFFFF); }
    private void colegas(Pincel p, Cliente c, float W) { float w = 150, x = W / 2 - w / 2, y = 24; p.painel(x, y, w, 16 + c.colegas.size() * 12); p.centro(c.mundo, W / 2, y + 4, 0xFFE65A); for (int i = 0; i < c.colegas.size(); i++) { Cliente.Colega q = c.colegas.get(i); p.texto(q.nick, x + 6, y + 16 + i * 12, q.eid == c.eu.eid ? 0xC8F0B0 : 0xFFFFFF); p.direita(com.triolevelup.sementerra.world.Dimension.get(q.dim).nome, x + w - 6, y + 16 + i * 12, 0x9AA4B8); } }
    private void numeros(Pincel p, Cliente c, Eu eu) {
        ArrayList<String> l = new ArrayList<String>(); l.add("Sementerra " + Jogo.VERSAO + "  " + com.badlogic.gdx.Gdx.graphics.getFramesPerSecond() + " qps  " + c.ping + " ms"); l.add(String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f", eu.x, eu.y, eu.z) + "  " + new String[]{"norte", "leste", "sul", "oeste"}[Math.floorMod(Math.round(eu.yaw / 90), 4)]); l.add(c.w.dim.nome + " · " + c.w.bioma(eu.bx(), eu.bz()).nome + " · luz " + c.w.ceu(eu.bx(), eu.by(), eu.bz()) + "/" + c.w.luzBloco(eu.bx(), eu.by(), eu.bz())); l.add("seções " + j.cena.secoes() + " · desenhos " + Gfx.desenhos + " · " + Gfx.triangulos / 1000 + " mil triângulos"); l.add(j.cena.longe()); l.add(j.cena.sombra()); l.add("seres " + c.w.entidades.size() + " · semente " + c.seed); if (j.srv != null) l.add("servidor " + j.srv.resumo()); Runtime r = Runtime.getRuntime(); l.add("memória " + (r.totalMemory() - r.freeMemory() >> 20) + " de " + (r.maxMemory() >> 20) + " MB");
        for (int i = 0; i < l.size(); i++) { p.ret(2, 2 + i * 11, Fonte.larg(l.get(i)) + 5, 11, 0x000000, 110); p.texto(l.get(i), 4, 4 + i * 11, 0xE8F0FF); }
    }
    public static int raro(int r) { return r <= 0 ? 0xFFFFFF : r == 1 ? 0x8AE06A : r == 2 ? 0x6AB8FF : r == 3 ? 0xD08AFF : r == 4 ? 0xFFB040 : 0xFF6A8A; }
}
