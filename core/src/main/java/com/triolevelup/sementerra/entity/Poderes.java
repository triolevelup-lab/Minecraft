package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;

/** Habilidades especiais das criaturas. Cada método roda uma vez por tick no servidor. */
public final class Poderes {
    private Poderes() {}
    private static boolean perto(Mob m, Entity a, double d) { return a != null && m.dist2(a) < d * d; }
    private static void preparar(Mob m, int est, int t, int rec) { m.est = est; m.estT = t; m.rec = rec; }

    /** Teleporta para um lugar livre a até r blocos. */
    public static boolean teleportar(Mob m, double r) { return teleportar(m, m.x, m.y, m.z, r); }
    public static boolean teleportar(Mob m, double cx, double cy, double cz, double r) {
        World w = m.w;
        for (int i = 0; i < 24; i++) { double X = cx + (w.rng.nextDouble() - 0.5) * 2 * r, Z = cz + (w.rng.nextDouble() - 0.5) * 2 * r; int Y = Mth.floor(cy) + w.rng.range(-4, 6), bx = Mth.floor(X), bz = Mth.floor(Z); if (!w.carregado(bx, bz)) continue;
            while (Y > 2 && !w.bloco(bx, Y - 1, bz).solido && Y > cy - 12) Y--; if (!w.bloco(bx, Y - 1, bz).solido || w.bloco(bx, Y, bz).liquido) continue; double h = m.larg / 2; if (!w.livre(X - h, Y, Z - h, X + h, Y + m.alt, Z + h)) continue;
            w.fx(Fxs.PORTAL, m.x, m.y + m.alt / 2, m.z, 24, m.larg * 0.6f, 0.1f, 0); w.som(Som.TELEPORTE, m.x, m.y, m.z, 0.8f, 1); w.teleportar(m, X, Y, Z); m.queda = 0; w.fx(Fxs.PORTAL, X, Y + m.alt / 2, Z, 24, m.larg * 0.6f, 0.1f, 0); w.som(Som.TELEPORTE, X, Y, Z, 0.8f, 1.1f); return true; }
        return false;
    }
    private static void invocar(Mob m, String k, int n, int vida) { for (int i = 0; i < n; i++) { Mob q = Species.criar(k); q.pos(m.x + m.w.rng.gauss() * 2, m.y + 0.5, m.z + m.w.rng.gauss() * 2); q.vidaCurta = vida; q.alvo = m.alvo; q.raiva = 600; m.w.nascer(q); m.w.fx(Fxs.FUMACA, q.x, q.y + 0.6, q.z, 10, 0.4f, 0.03f, 0); } }

    // ------------------------------------------------------------------ comuns
    public static void bote(Mob m, Living a) {
        if (a == null || m.rec > 0 || !m.noChao || m.est != 0) return; double d = m.dist2(a); if (d < 6 || d > 60 || m.w.rng.nextInt(6) != 0) return;
        double n = Math.max(0.5, Math.sqrt(m.distH2(a))), f = Math.min(0.95, 0.25 + n * 0.09); m.vx = (a.x - m.x) / n * f; m.vz = (a.z - m.z) / n * f; m.vy = 0.42; m.noChao = false; m.rec = 50 + m.w.rng.nextInt(40); m.golpear();
    }
    public static void investida(Mob m, Living a) {
        if (m.est == 1) { if (m.estT == 1 && a != null) { double n = Math.max(0.5, Math.sqrt(m.distH2(a))); m.dirX = (a.x - m.x) / n; m.dirZ = (a.z - m.z) / n; preparar(m, 2, 24, 120); } else if (m.estT % 4 == 0) m.w.fx(Fxs.POEIRA, m.x, m.y + 0.1, m.z, 4, m.larg * 0.5f, 0.05f, 0); return; }
        if (m.est == 2) { double v = Math.max(0.42, m.vel / 20 * 2.6); m.vx = m.dirX * v; m.vz = m.dirZ * v; if (m.colH && m.noChao) { m.estT = 1; m.efeito(Fx.ATORDOADO, 30, 0); m.w.som(Som.EXPLOSAO, m.x, m.y, m.z, 0.4f, 1.6f); return; }
            for (Entity e : m.w.naCaixa(m.x - m.larg / 2 - 0.4, m.y, m.z - m.larg / 2 - 0.4, m.x + m.larg / 2 + 0.4, m.y + m.alt, m.z + m.larg / 2 + 0.4, m)) if (e == m.alvo || e instanceof Player && ((Player) e).modo == 0) if (e.ferir(m.dano * 1.5f, m, "criatura")) { ((Living) e).empurrar(m.dirX, m.dirZ, 1.1f); m.w.velocidadeMudou(e); m.estT = Math.min(m.estT, 4); }
            return; }
        if (a != null && m.rec == 0 && m.est == 0 && m.noChao && m.dist2(a) > 12 && m.dist2(a) < 180 && Math.abs(a.y - m.y) < 2.5) preparar(m, 1, 22, 120);
    }
    public static void veneno(Mob m, Living a) { if (m.mordeu && a != null) a.efeito(Fx.VENENO, 100, 0); bote(m, a); }
    public static void fogo(Mob m, Living a) { if (m.mordeu && a != null) a.fogo = Math.max(a.fogo, 100); bote(m, a); }
    public static void fome(Mob m, Living a) { if (m.mordeu && a != null) a.efeito(Fx.FOME, 240, 0); }
    public static void definhar(Mob m, Living a) { if (m.mordeu && a != null) a.efeito(Fx.DEFINHAR, 200, 0); }
    public static void espinhos(Mob m, Living a) { if (m.invuln == 19 && m.ultimoAgressor != null && perto(m, m.ultimoAgressor, 3.4)) m.ultimoAgressor.ferir(2, m, "espinhos"); }
    public static void botar(Mob m, Living a) { por(m, "ovo"); }
    public static void botarEngrenagem(Mob m, Living a) { por(m, "engrenagem_ferro"); }
    private static void por(Mob m, String k) { if (m.bebe > 0) return; if (m.cont == 0) { m.cont = 1; m.rec = 3000 + m.w.rng.nextInt(6000); return; } if (m.rec == 0) { m.rec = 6000 + m.w.rng.nextInt(6000); m.w.soltar(ItemStack.of(k), m.x, m.y + 0.2, m.z); m.w.som(Som.POP, m.x, m.y, m.z, 0.8f, 1.2f); } }

    /** Vira bola e fica protegido. */
    public static void enrolar(Mob m, Living a) {
        if (m.est == 4) { m.vx *= 0.9; m.vz *= 0.9; return; } Player p = m.idade % 5 == 0 ? m.w.jogadorPerto(m.x, m.y, m.z, 4) : null; if (m.manso && m.invuln < 15) return;
        if (m.rec == 0 && (m.invuln > 15 || p != null && p.correndo && !p.criativo())) { preparar(m, 4, 70, 120); m.w.som(Som.CLIQUE, m.x, m.y, m.z, 0.6f, 0.6f); }
    }
    public static void roubar(Mob m, Living a) {
        if (m.manso || m.rec > 0 || m.idade % 10 != 0) return; Player p = m.w.jogadorPerto(m.x, m.y, m.z, 2.2); if (p == null || p.criativo()) return; ItemStack s = p.naMao(); if (s == null || s.item.fome <= 0 || s.item.key.equals(m.esp.doma)) return;
        ItemStack r = s.copy(1); p.gastarMao(s); m.extra.put("roubo", r.salvar()); m.rec = 1200; m.fugirDe(p); m.panico(160); m.w.som(Som.POP, m.x, m.y, m.z, 0.8f, 0.8f); m.w.aviso(p, m.nome() + " roubou seu lanche!");
    }
    public static void ladrao(Mob m, Living a) {
        if (m.mordeu && a instanceof Player && m.w.rng.nextInt(3) == 0) { Player p = (Player) a; for (int i = 0; i < 36; i++) { ItemStack s = p.inv.get(i); if (s != null && s.item.key.equals("moeda")) { int q = Math.min(s.n, 1 + m.w.rng.nextInt(4)); s.n -= q; p.inv.set(i, s); m.extra.put("roubo", ItemStack.of("moeda", q + m.extra.i("rq")).salvar()).put("rq", q + m.extra.i("rq")); m.w.aviso(p, "O goblin levou " + q + " moeda(s)!"); m.panico(100); m.alvo = null; m.fugirDe(p); break; } } }
        if (m.vida < m.vidaMax * 0.3f && a != null && m.idade % 20 == 0) { m.panico(60); m.fugirDe(a); m.alvo = null; }
    }
    /** Peixes que caçam quem está na água. */
    public static void cardume(Mob m, Living a) {
        if (a != null && !a.naAgua) { m.alvo = null; m.raiva = 0; return; } if (a != null || m.idade % 20 != 0 || !m.naAgua) return; Player p = m.w.jogadorPerto(m.x, m.y, m.z, 12);
        if (p != null && p.naAgua && m.valeAlvo(p) && (m.esp.key.equals("tubarao") ? m.w.rng.nextInt(4) == 0 : p.vida < p.vidaMax * 0.7f)) { m.alvo = p; m.raiva = 240; }
    }
    public static void boto(Mob m, Living a) { if (m.idade % 40 != 0) return; Player p = m.w.jogadorPerto(m.x, m.y, m.z, 9); if (p != null && p.naAgua && a == null) { p.efeito(Fx.VELOCIDADE, 100, 1); p.efeito(Fx.RESPIRAR, 100, 0); m.w.fx(Fxs.BOLHA, p.x, p.y + 1, p.z, 8, 0.5f, 0.05f, 0); } }
    public static void apertar(Mob m, Living a) { if (a == null || !perto(m, a, 2.6)) return; a.efeito(Fx.LENTIDAO, 20, 3); if (m.idade % 15 == 0) a.ferir(2, m, "criatura"); }
    public static void lingua(Mob m, Living a) {
        if (a != null && m.rec == 0 && perto(m, a, 7) && !perto(m, a, 2)) { double n = Math.sqrt(m.dist2(a)); a.vx += (m.x - a.x) / n * 0.7; a.vy += 0.25; a.vz += (m.z - a.z) / n * 0.7; m.w.velocidadeMudou(a); a.ferir(2, m, "criatura"); m.w.evento(m, 12, a.eid); m.w.som(Som.CHICOTE, m.x, m.y, m.z, 0.8f, 1.3f); m.rec = 60; return; }
        if (m.rec == 0 && m.idade % 40 == 0) for (Entity e : m.w.perto(m.x, m.y, m.z, 5, m)) if (e instanceof Mob && ("vagalume borboleta abelha".contains(((Mob) e).esp.key))) { m.w.evento(m, 12, e.eid); e.morrer(); m.w.som(Som.CHICOTE, m.x, m.y, m.z, 0.6f, 1.5f); if (m.w.rng.nextBoolean()) m.w.soltar(ItemStack.of(m.w.rng.nextInt(3) == 0 ? "tinta_lume" : "gosma"), m.x, m.y + 0.3, m.z); m.rec = 400; break; }
    }
    public static void fedor(Mob m, Living a) { if (m.invuln == 19 && m.rec == 0) { m.w.nascer(Feitico.nuvem(m, m.x, m.y + 0.4, m.z, 3, 100, Fx.FRAQUEZA, 0xA0B040)); if (m.ultimoAgressor != null) m.ultimoAgressor.efeito(Fx.CEGUEIRA, 80, 0); m.w.som(Som.VAPOR, m.x, m.y, m.z, 0.8f, 1.6f); m.rec = 200; m.panico(120); } }

    // ------------------------------------------------------------------ folclore
    public static void saci(Mob m, Living a) {
        if (m.est == 2) { Player p = m.w.jogadorPerto(m.x, m.y, m.z, 14); if (p != null) { double t = m.idade * 0.45; m.vx = (p.x + Math.cos(t) * 2.2 - m.x) * 0.35; m.vz = (p.z + Math.sin(t) * 2.2 - m.z) * 0.35; } m.w.fx(Fxs.POEIRA, m.x, m.y + m.w.rng.nextFloat() * 1.6, m.z, 3, 0.5f, 0.12f, 0); if (m.idade % 8 == 0) m.w.som(Som.VENTO, m.x, m.y, m.z, 0.6f, 1.5f);
            if (m.estT == 1 && p != null && !p.criativo() && m.dist2(p) < 36) { int i = m.w.rng.nextInt(9), j = 9 + m.w.rng.nextInt(27); ItemStack s = p.inv.get(i), o = p.inv.get(j); p.inv.set(i, o); p.inv.set(j, s); m.w.aviso(p, "O Saci embaralhou suas coisas!"); m.w.som(Som.VOZ + m.esp.id * 3, m.x, m.y, m.z, 1.2f, 1.5f); teleportar(m, 16); } return; }
        if (m.invuln == 19 && m.w.rng.nextInt(2) == 0) { teleportar(m, 10); return; }
        if (m.rec == 0 && m.est == 0 && m.idade % 20 == 0) { Player p = m.w.jogadorPerto(m.x, m.y, m.z, 9); if (p != null && !p.criativo() && m.w.rng.nextInt(4) == 0) preparar(m, 2, 70, 900); }
    }
    public static void curupira(Mob m, Living a) {
        if (a != null && m.rec == 0) { invocar(m, "queixada", 2, 700); m.w.som(Som.CHICOTE, m.x, m.y, m.z, 1.4f, 0.6f); m.rec = 500; for (Entity e : m.w.perto(m.x, m.y, m.z, 16, m)) if (e instanceof Mob && ((Mob) e).indole == Species.NEUTRO && !((Mob) e).manso && ((Mob) e).dano > 0) { ((Mob) e).alvo = a; ((Mob) e).raiva = 400; } }
        if (m.idade % 100 == 0) for (Entity e : m.w.perto(m.x, m.y, m.z, 10, m)) if (e instanceof Mob && ((Mob) e).indole != Species.HOSTIL && ((Mob) e).vida < ((Mob) e).vidaMax) { ((Mob) e).curar(4); m.w.fx(Fxs.FELIZ, e.x, e.y + e.alt, e.z, 5, 0.3f, 0.02f, 0); }
        bote(m, a);
    }
    public static void iara(Mob m, Living a) {
        if (m.est == 3) { if (m.idade % 6 == 0) { m.w.fx(Fxs.NOTA, m.x, m.y + m.alt, m.z, 1, 0.5f, 0.05f, m.w.rng.nextInt(24)); if (m.idade % 12 == 0) m.w.som(Som.NOTA, m.x, m.y, m.z, 1.2f, (float) Math.pow(2, m.w.rng.pick(new int[]{0, 3, 5, 7, 10, 12}) / 12.0)); } for (Player p : m.w.jogadores()) if (p.w == m.w && !p.criativo() && !p.espectador() && perto(m, p, 16)) { double n = Math.max(1, Math.sqrt(m.dist2(p))); p.vx += (m.x - p.x) / n * 0.045; p.vz += (m.z - p.z) / n * 0.045; p.efeito(Fx.LENTIDAO, 10, 1); if (m.idade % 4 == 0) m.w.velocidadeMudou(p); } return; }
        if (m.rec == 0 && m.idade % 20 == 0) { Player p = m.w.jogadorPerto(m.x, m.y, m.z, 14); if (p != null && !p.criativo()) { preparar(m, 3, 100, 600); m.w.aviso(p, "Você ouve um canto hipnotizante..."); } }
    }
    public static void mula(Mob m, Living a) {
        if (m.idade % 3 == 0) m.w.fx(Fxs.CHAMA, m.x + Mth.sin(m.yaw * Mth.RAD) * 0.9, m.y + m.alt * 0.95, m.z - Mth.cos(m.yaw * Mth.RAD) * 0.9, 3, 0.2f, 0.05f, 0);
        if (m.est == 3) { if (a != null && m.estT % 5 == 0) { m.atirar(Projetil.FOGO); } return; } if (m.noChao && a != null && m.idade % 9 == 0 && m.w.rng.nextInt(3) == 0) fogoNoChao(m);
        if (a != null && m.rec == 0 && m.est == 0 && m.dist2(a) < 140 && m.w.rng.nextInt(20) == 0) { if (m.w.rng.nextBoolean()) preparar(m, 3, 26, 130); else preparar(m, 1, 22, 120); return; } if (m.est != 0) investida(m, a);
    }
    private static void fogoNoChao(Mob m) { int X = m.bx(), Y = m.by(), Z = m.bz(); if (m.w.id(X, Y, Z) == 0 && m.w.bloco(X, Y - 1, Z).solido) { m.w.por(X, Y, Z, Blocks.FOGO, 0); m.w.agendar(X, Y, Z, 30); } }
    public static void caipora(Mob m, Living a) { if (a != null && m.montaria == null && m.rec == 0) { invocar(m, "queixada", 1, 900); m.rec = 600; } bote(m, a); }

    // ------------------------------------------------------------------ monstros
    public static void pavio(Mob m, Living a) {
        if (m.idade % 10 == 0) for (Entity e : m.w.perto(m.x, m.y, m.z, 6, m)) if (e instanceof Mob && ((Mob) e).esp.key.equals("gato")) { m.alvo = null; m.panico(30); m.fugirDe(e); return; }
        boolean acende = a != null && m.dist2(a) < (m.inflar > 0 ? 36 : 9) && m.w.visivel(m.x, m.y + m.olhos(), m.z, a.x, a.y + 1, a.z);
        if (acende) { if (m.inflar <= 0) m.w.som(Som.TNT, m.x, m.y, m.z, 1, 1.2f); m.inflar += 1 / 30f; m.est = 1; m.estT = 3; if (m.inflar >= 1) { m.w.explodir(m, m.x, m.y + 0.6, m.z, 3, false); m.morrer(); } } else if (m.inflar > 0) m.inflar = Math.max(0, m.inflar - 1 / 30f);
    }
    public static void andarilho(Mob m, Living a) {
        if (m.idade % 4 == 0) m.w.fx(Fxs.PORTAL, m.x, m.y + m.w.rng.nextFloat() * m.alt, m.z, 1, 0.5f, 0.05f, 0);
        if (m.naAgua || m.w.chove(m.bx(), Mth.floor(m.y + m.alt), m.bz())) { if (m.idade % 10 == 0) { m.ferir(1, null, "magia"); teleportar(m, 18); } return; }
        if (a == null && m.idade % 4 == 0) for (Player p : m.w.jogadores()) if (m.valeAlvo(p) && m.dist2(p) < 1200) { double dx = m.x - p.x, dy = m.y + m.olhos() - (p.y + p.olhos()), dz = m.z - p.z, n = Math.sqrt(dx * dx + dy * dy + dz * dz); double[] d = com.triolevelup.sementerra.item.Tools.dirDe(p); if ((dx * d[0] + dy * d[1] + dz * d[2]) / n > 1 - 0.03 / Math.max(1, n * 0.6) && m.w.visivel(p.x, p.y + p.olhos(), p.z, m.x, m.y + m.olhos(), m.z)) { m.alvo = p; m.raiva = 700; m.w.som(Som.VOZ + m.esp.id * 3 + 1, m.x, m.y, m.z, 1.5f, 0.6f); break; } }
        if (a != null && m.rec == 0 && m.dist2(a) > 90) { if (teleportar(m, a.x, a.y, a.z, 5)) m.rec = 60; } else if (m.invuln == 19 && m.w.rng.nextInt(3) == 0) teleportar(m, 10); else if (a == null && m.w.dia() && m.w.dim.id == 0 && m.w.rng.nextInt(600) == 0) teleportar(m, 24);
    }
    public static void dividir(Mob m, Living a) { if (m.variante == 0) m.tamGosma(1 << m.w.rng.nextInt(3)); }
    public static void bruxa(Mob m, Living a) { if (m.vida < m.vidaMax * 0.5f && m.rec == 0) { m.curar(8); m.efeito(Fx.RESISTENCIA, 100, 0); m.w.som(Som.BEBER, m.x, m.y + 1, m.z, 1, 1); m.w.fx(Fxs.MAGIA, m.x, m.y + 1, m.z, 14, 0.4f, 0.05f, 0xE060C0); m.rec = 160; } }
    public static void atravessar(Mob m, Living a) { m.semColisao = true; if (m.idade % 6 == 0) m.w.fx(Fxs.ALMA, m.x, m.y + 0.6, m.z, 1, 0.3f, 0.02f, 0); }
    public static void curandeiro(Mob m, Living a) { if (m.rec > 0) return; for (Entity e : m.w.perto(m.x, m.y, m.z, 10, m)) if (e instanceof Mob && ((Mob) e).esp.key.startsWith("goblin") && ((Mob) e).vida < ((Mob) e).vidaMax) { ((Mob) e).curar(6); m.w.fx(Fxs.FELIZ, e.x, e.y + 1, e.z, 8, 0.3f, 0.03f, 0); m.golpear(); m.rec = 80; } }
    public static void invocador(Mob m, Living a) {
        if (m.est == 3) { m.w.fx(Fxs.MAGIA, m.x, m.y + m.alt, m.z, 2, 0.4f, 0.05f, m.cont == 0 ? 0xE8E0D0 : 0xB060F0); if (m.estT == 1 && a != null) { if (m.cont == 0) { double n = Math.max(1, Math.sqrt(m.distH2(a))); for (int i = 1; i < 12; i++) presa(m, m.x + (a.x - m.x) / n * i * 1.2, m.z + (a.z - m.z) / n * i * 1.2, i * 2, 6); } else invocar(m, "fantasma", 3, 500); } return; }
        if (a != null && m.rec == 0 && m.dist2(a) < 256) { m.cont = m.w.rng.nextInt(2); preparar(m, 3, 32, 130); m.w.som(Som.FEITICO, m.x, m.y, m.z, 1.2f, m.cont == 0 ? 0.7f : 1.2f); }
    }
    static void presa(Mob m, double x, double z, int atraso, float dano) { int Y = Mth.floor(m.y) + 2, bx = Mth.floor(x), bz = Mth.floor(z); for (int i = 0; i < 6; i++, Y--) if (m.w.bloco(bx, Y - 1, bz).solido && !m.w.bloco(bx, Y, bz).solido) { m.w.nascer(Feitico.presas(m, x, Y, z, atraso, dano)); return; } }
    public static void pisao(Mob m, Living a) {
        if (m.est == 1) { if (m.estT == 1) { m.golpear(); m.w.nascer(Feitico.onda(m, m.x, m.y, m.z, 7, 16, m.dano * 0.6f, 0xC8B090)); m.w.som(Som.EXPLOSAO, m.x, m.y, m.z, 1, 0.7f); m.w.fx(Fxs.BLOCO, m.x, m.y + 0.1, m.z, 30, 1.2f, 0.12f, m.w.id(m.bx(), m.by() - 1, m.bz())); } return; }
        if (a != null && m.rec == 0 && m.est == 0 && m.noChao && perto(m, a, 5.5)) preparar(m, 1, 20, 130);
    }
    public static void verme(Mob m, Living a) {
        if (m.est == 4) { if (a == null) return; if (m.idade % 3 == 0) m.w.fx(Fxs.BLOCO, Mth.lerp((float) m.x, (float) a.x, 1 - m.estT / 44f), a.y + 0.1, Mth.lerp((float) m.z, (float) a.z, 1 - m.estT / 44f), 8, 0.5f, 0.1f, Blocks.AREIA.id); if (m.estT == 30) { m.dirX = a.x; m.dirY = a.y; m.dirZ = a.z; m.w.nascer(Feitico.aviso(m, a.x, a.y + 0.05, a.z, 2.4f, 28, m.dano * 1.2f, 0, 0xE0B060)); } if (m.estT == 2) { m.w.teleportar(m, m.dirX, m.dirY, m.dirZ); m.vy = 0.55; m.noChao = false; m.w.fx(Fxs.BLOCO, m.x, m.y + 0.2, m.z, 50, 1f, 0.25f, Blocks.AREIA.id); m.w.som(Som.RUGIDO, m.x, m.y, m.z, 1.2f, 1.2f); } return; }
        if (a != null && m.rec == 0 && m.noChao && m.dist2(a) > 40 && m.w.bloco(m.bx(), m.by() - 1, m.bz()).som == com.triolevelup.sementerra.block.Mat.AREIA) { preparar(m, 4, 44, 160); m.w.som(Som.QUEBRA + com.triolevelup.sementerra.block.Mat.AREIA, m.x, m.y, m.z, 1.5f, 0.6f); }
    }
    public static void choque(Mob m, Living a) { if (m.mordeu && a != null) a.efeito(Fx.CHOQUE, 40, 0); if (a != null && m.rec == 0 && perto(m, a, 4.5)) { m.w.fx(Fxs.RAIO, m.x, m.y + 0.6, m.z, 24, 1.6f, 0.1f, 0); m.w.som(Som.CHOQUE, m.x, m.y, m.z, 1, 1); a.ferir(m.dano, m, "raio"); m.rec = 120; } bote(m, a); }
    public static void esporos(Mob m, Living a) { if (m.mordeu && a != null) a.efeito(Fx.VENENO, 60, 0); if (a != null && m.rec == 0 && perto(m, a, 5)) { m.w.nascer(Feitico.nuvem(m, m.x, m.y + 0.6, m.z, 2.6f, 70, Fx.VENENO, 0x7AF0A0)); m.rec = 220; } }

    // ------------------------------------------------------------------ dimensões
    public static void brasas(Mob m, Living a) {
        if (m.idade % 5 == 0) m.w.fx(Fxs.FUMACA, m.x, m.y + 0.5, m.z, 1, 0.4f, 0.02f, 0);
        if (m.est == 3) { if (a != null && m.estT % 6 == 0) m.atirar(Projetil.FOGO); m.w.fx(Fxs.CHAMA, m.x, m.y + 0.6, m.z, 2, 0.5f, 0.05f, 0); return; } if (a != null && m.rec == 0 && m.dist2(a) < 300) { preparar(m, 3, 26, 110); m.recTiro = 60; }
    }
    public static void rastroFogo(Mob m, Living a) { if (m.mordeu && a != null) a.fogo = Math.max(a.fogo, 80); if (a != null && m.noChao && m.idade % 14 == 0 && m.w.rng.nextInt(3) == 0) fogoNoChao(m); }
    public static void andaLava(Mob m, Living a) { World w = m.w; int X = m.bx(), Z = m.bz(); if (w.bloco(X, Mth.floor(m.y + 0.35), Z) == Blocks.LAVA) m.vy = Math.max(m.vy, 0.16); else if (w.bloco(X, Mth.floor(m.y - 0.12), Z) == Blocks.LAVA) { if (m.vy < 0) m.vy = 0; m.noChao = true; m.naLava = false; } }
    public static void fada(Mob m, Living a) { if (m.idade % 4 == 0) m.w.fx(Fxs.BRILHO, m.x, m.y + 0.2, m.z, 1, 0.2f, 0.02f, 0xFFE0F8); if (m.idade % 100 == 0) { Player p = m.w.jogadorPerto(m.x, m.y, m.z, 7); if (p != null && p.vida < p.vidaMax) { p.efeito(Fx.REGENERACAO, 100, m.manso ? 1 : 0); m.w.fx(Fxs.CORACAO, p.x, p.y + 1.8, p.z, 4, 0.4f, 0.03f, 0); } } }
    public static void sumir(Mob m, Living a) { if (a != null && m.dist2(a) > 20) { if (m.idade % 10 == 0) m.efeito(Fx.INVISIVEL, 14, 0); } if (m.invuln == 19 && m.w.rng.nextInt(3) == 0) teleportar(m, 7); }
    public static void arcoIris(Mob m, Living a) { if (Math.abs(m.vx) + Math.abs(m.vz) > 0.12 && m.idade % 2 == 0) m.w.fx(Fxs.BRILHO, m.x, m.y + 0.4, m.z, 1, 0.3f, 0.02f, Mth.hsv(m.idade * 0.03f % 1, 0.6f, 1)); Player p = m.cavaleiro(); if (p != null && m.idade % 60 == 0) p.efeito(Fx.REGENERACAO, 70, 0); }
    public static void medo(Mob m, Living a) { if (m.idade % 4 == 0) m.w.fx(Fxs.FUMACA, m.x, m.y + 0.8, m.z, 1, 0.5f, 0.02f, 1); if (a != null && m.rec == 0 && m.dist2(a) < 120) { a.efeito(Fx.CEGUEIRA, 60, 0); float r = a.yaw * Mth.RAD; teleportar(m, a.x - Mth.sin(r) * 3, a.y, a.z + Mth.cos(r) * 3, 1.5); m.rec = 220; } bote(m, a); }

    // ------------------------------------------------------------------ criaturas-semente
    /** O gene de poder da criatura procedural. */
    public static void gene(Mob m, Living a) {
        if (m.ehChefe()) { Chefes.semente(m, a); return; } int g = Genome.poder(m.dna);
        switch (g) {
            case 1: bote(m, a); break;
            case 2: investida(m, a); break;
            case 3: veneno(m, a); break;
            case 4: if (m.mordeu && a != null) a.fogo = Math.max(a.fogo, 80); if (a != null && m.recTiro == 0 && m.dist2(a) > 9 && m.dist2(a) < 200) { m.atirar(Projetil.FOGO); m.recTiro = 70; } break;
            case 5: if (m.mordeu && a != null) a.efeito(Fx.GELO, 80, 0); if (a != null && m.recTiro == 0 && m.dist2(a) > 9 && m.dist2(a) < 200) { m.atirar(Projetil.CRISTAL); m.recTiro = 70; } break;
            case 6: if (m.invuln == 19 || a != null && m.rec == 0 && m.dist2(a) > 60) { if (a != null && m.invuln != 19) teleportar(m, a.x, a.y, a.z, 4); else teleportar(m, 9); m.rec = 100; } break;
            case 7: if (m.idade % 80 == 0) { m.curar(1); if (m.manso) { Player p = m.w.jogadorPerto(m.x, m.y, m.z, 6); if (p != null && p.vida < p.vidaMax) { p.efeito(Fx.REGENERACAO, 90, 0); m.w.fx(Fxs.CORACAO, m.x, m.y + m.alt, m.z, 2, 0.3f, 0.03f, 0); } } } break;
            default: }
    }
}
