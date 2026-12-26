package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.util.Mth;

/** Lutas dos chefes: cada um tem um repertório de golpes anunciados, e acelera quando perde metade da vida. */
public final class Chefes {
    private Chefes() {}
    private interface Golpe { void faz(Mob m, Living a); }

    /** Escolhe um golpe, avisa (pose de conjurar) e executa ao fim do preparo. */
    private static void ciclo(Mob m, Living a, int recarga, int preparo, Golpe... g) {
        int f = m.vida < m.vidaMax * 0.5f ? 1 : 0; if (f != m.fase) { m.fase = f; if (f == 1) { m.w.som(Som.RUGIDO, m.x, m.y, m.z, 3, 0.6f); m.w.fx(Fxs.EXPLOSAO, m.x, m.y + m.alt / 2, m.z, 12, m.larg, 0.1f, 0); m.efeito(Fx.VELOCIDADE, 20000, 0); empurraTodos(m, 8, 1.3f); } }
        if (m.est == 3) { if (m.estT % 3 == 0) m.w.fx(Fxs.MAGIA, m.x, m.y + m.alt * 0.8, m.z, 3, m.larg * 0.6f, 0.08f, m.corpo.corB); if (m.estT == 1 && a != null) { m.golpear(); g[m.cont % g.length].faz(m, a); } return; }
        if (a == null || m.rec > 0 || m.est != 0) return; int n = m.w.rng.nextInt(g.length); if (n == m.cont) n = (n + 1) % g.length; m.cont = n; m.est = 3; m.estT = f == 1 ? preparo * 2 / 3 : preparo; m.rec = f == 1 ? recarga * 2 / 3 : recarga; if (m.w.rng.nextInt(3) == 0) m.w.som(Som.VOZ + m.esp.id * 3, m.x, m.y + m.alt / 2, m.z, 2.4f, 0.8f);
    }
    private static void empurraTodos(Mob m, double r, float f) { for (Entity e : m.w.perto(m.x, m.y, m.z, r, m)) if (e instanceof Living) { ((Living) e).empurrar(e.x - m.x, e.z - m.z, f); m.w.velocidadeMudou(e); } }
    private static double chao(Mob m, double x, double y, double z) { int bx = Mth.floor(x), bz = Mth.floor(z), Y = Mth.floor(y) + 3; for (int i = 0; i < 24; i++, Y--) { if (m.w.bloco(bx, Y - 1, bz).solido && !m.w.bloco(bx, Y, bz).solido) return Y; } return y; }
    /** Círculos de aviso caindo em volta do alvo. */
    private static void chuva(Mob m, Living a, int n, double esp, float raio, float dano, int fim, int cor) { for (int i = 0; i < n; i++) { double X = a.x + (i == 0 ? a.vx * 8 : m.w.rng.gauss() * esp), Z = a.z + (i == 0 ? a.vz * 8 : m.w.rng.gauss() * esp); m.w.nascer(Feitico.aviso(m, X, chao(m, X, a.y, Z) + 0.05, Z, raio, 26 + i * 3, dano, fim, cor)); } }
    private static void leque(Mob m, Living a, int tipo, int n, float abre, float vel, float dano, int cor) {
        double dx = a.x - m.x, dz = a.z - m.z, h = Math.max(0.5, Math.sqrt(dx * dx + dz * dz)), dy = a.y + a.alt * 0.5 - (m.y + m.olhos()) + (tipo == Projetil.PEDRA ? h * 0.25 : tipo == Projetil.POCAO ? h * 0.2 : 0); float base = (float) Math.atan2(dx, -dz) * Mth.DEG, pt = -(float) Math.atan2(dy, h) * Mth.DEG;
        for (int i = 0; i < n; i++) { Projetil q = new Projetil(m, tipo, tipo == Projetil.POCAO ? Tools.pocao(m.w.rng.pick(new int[]{10, 11, 12, 13, 19}), 0, true) : null); q.dano = dano; q.cor = cor; if (tipo == Projetil.MISSIL) q.alvo = a; q.mirar(base + (n == 1 ? 0 : (i - (n - 1) / 2f) * abre), pt, vel, 1); m.w.nascer(q); }
        m.w.som(tipo == Projetil.LASER ? Som.LASER : tipo == Projetil.PEDRA ? Som.ARCO : Som.FEITICO, m.x, m.y + m.alt / 2, m.z, 2, 0.7f);
    }
    private static void anel(Mob m, int tipo, int n, float vel, float dano, int cor) { float g = m.w.rng.nextFloat() * 30; for (int i = 0; i < n; i++) { Projetil q = new Projetil(m, tipo, null); q.y = q.py = m.y + Math.min(1.1, m.alt * 0.4); q.dano = dano; q.cor = cor; q.mirar(g + i * 360f / n, 0, vel, 0); m.w.nascer(q); } m.w.som(Som.FEITICO, m.x, m.y, m.z, 2, 0.6f); }
    private static void onda(Mob m, float raio, float dano, int cor) { m.w.nascer(Feitico.onda(m, m.x, chao(m, m.x, m.y, m.z), m.z, raio, (int) (raio * 2), dano, cor)); m.w.som(Som.EXPLOSAO, m.x, m.y, m.z, 1.6f, 0.6f); m.w.fx(Fxs.BLOCO, m.x, m.y + 0.2, m.z, 40, m.larg, 0.2f, m.w.id(m.bx(), m.by() - 1, m.bz())); }
    private static void invocar(Mob m, String k, int n) { int ja = 0; for (Entity e : m.w.perto(m.x, m.y, m.z, 40, m)) if (e instanceof Mob && ((Mob) e).esp.key.equals(k)) ja++; for (int i = ja; i < Math.max(ja, Math.min(ja + n, 8)); i++) { Mob q = Species.criar(k); float a = m.w.rng.nextFloat() * Mth.TAU; double X = m.x + Mth.cos(a) * (m.larg + 2), Z = m.z + Mth.sin(a) * (m.larg + 2); q.pos(X, chao(m, X, m.y, Z) + 0.1, Z); q.vidaCurta = 1200; q.alvo = m.alvo; q.raiva = 1200; q.persistente = true; m.w.nascer(q); m.w.fx(Fxs.PORTAL, X, q.y + 0.8, Z, 20, 0.4f, 0.08f, 0); } m.w.som(Som.PORTAL, m.x, m.y, m.z, 1.4f, 1.3f); }
    private static void salto(Mob m, Living a) { double n = Math.max(1, Math.sqrt(m.distH2(a))), f = Math.min(1.3, n * 0.075); m.vx = (a.x - m.x) / n * f; m.vz = (a.z - m.z) / n * f; m.vy = 0.95; m.noChao = false; m.extra.put("salto", true); m.w.som(Som.RUGIDO, m.x, m.y, m.z, 2, 0.8f); }
    private static void pousou(Mob m, float raio, float dano, int cor) { if (m.extra.b("salto") && m.noChao) { m.extra.put("salto", false); onda(m, raio, dano, cor); } }
    private static void arremete(Mob m, Living a) { double dx = a.x - m.x, dy = a.y + a.alt / 2 - m.y - m.alt / 3, dz = a.z - m.z, n = Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)); m.dirX = dx / n; m.dirY = dy / n; m.dirZ = dz / n; m.est = 2; m.estT = (int) Math.min(34, n * 1.4 + 8); m.w.som(Som.RUGIDO, m.x, m.y, m.z, 2, 1.1f); }
    private static boolean arremetendo(Mob m, double v) {
        if (m.est != 2) return false; m.vx = m.dirX * v; m.vy = m.anda == Species.VOA ? m.dirY * v : m.vy; m.vz = m.dirZ * v; m.yaw = (float) Math.atan2(m.dirX, -m.dirZ) * Mth.DEG;
        for (Entity e : m.w.naCaixa(m.x - m.larg / 2 - 0.5, m.y - 0.3, m.z - m.larg / 2 - 0.5, m.x + m.larg / 2 + 0.5, m.y + m.alt + 0.3, m.z + m.larg / 2 + 0.5, m)) if (e instanceof Player && ((Player) e).modo == 0 || e == m.alvo) if (e.ferir(m.dano * 1.25f, m, "criatura")) { ((Living) e).empurrar(m.dirX, m.dirZ, 1.2f); m.w.velocidadeMudou(e); } return true;
    }

    // ------------------------------------------------------------------ superfície
    public static void reiCaveira(Mob m, Living a) {
        pousou(m, 9, 8, 0x60FFB0); if (m.idade % 5 == 0) m.w.fx(Fxs.ALMA, m.x, m.y + m.alt * 0.9, m.z, 1, 0.6f, 0.03f, 0);
        ciclo(m, a, 90, 26, (q, t) -> onda(q, 10, 9, 0x60FFB0), (q, t) -> { double n = Math.max(1, Math.sqrt(q.distH2(t))); for (int k = -1; k <= 1; k++) for (int i = 2; i < 14; i++) { double an = Math.atan2(t.z - q.z, t.x - q.x) + k * 0.35; Poderes.presa(q, q.x + Math.cos(an) * i * 1.2, q.z + Math.sin(an) * i * 1.2, i * 2, 8); } }, (q, t) -> invocar(q, q.fase == 0 ? "esqueleto" : "cavaleiro_negro", q.fase == 0 ? 3 : 2), Chefes::salto, (q, t) -> leque(q, t, Projetil.MISSIL, 3, 40, 0.4f, 7, 0x60FFB0));
    }
    public static void boitata(Mob m, Living a) {
        if (m.idade % 2 == 0) m.w.fx(Fxs.CHAMA, m.x, m.y + 0.6, m.z, 2, 0.6f, 0.04f, 0); if (m.idade % 20 == 0 && m.naAgua) m.ferir(4, null, "magia"); if (arremetendo(m, 0.95)) { m.w.fx(Fxs.CHAMA, m.x, m.y + 0.5, m.z, 6, 0.9f, 0.06f, 0); return; }
        if (a != null && m.est == 0) { double t = m.idade * 0.045, r = 9; m.destino(a.x + Math.cos(t) * r, a.y + 3 + Math.sin(t * 2.3) * 2, a.z + Math.sin(t) * r); m.voarLivre = true; }
        ciclo(m, a, 75, 20, Chefes::arremete, (q, t) -> leque(q, t, Projetil.FOGO, 7, 9, 1.1f, 7, 0xFF8A20), (q, t) -> chuva(q, t, 8, 5, 2, 9, 3, 0xFF7A20), (q, t) -> anel(q, Projetil.FOGO, 16, 0.6f, 7, 0xFFB040), Chefes::arremete);
    }
    public static void mapinguari(Mob m, Living a) {
        pousou(m, 11, 10, 0xB08050);
        ciclo(m, a, 85, 26, (q, t) -> onda(q, 12, 11, 0xB08050), (q, t) -> leque(q, t, Projetil.PEDRA, q.fase == 0 ? 1 : 3, 14, 1.1f, 13, 0x808080), Chefes::salto, (q, t) -> { q.w.nascer(Feitico.nuvem(q, q.x, q.y + 0.5, q.z, 7, 120, Fx.VENENO, 0x9AB040)); q.w.som(Som.VAPOR, q.x, q.y, q.z, 2, 0.5f); }, (q, t) -> { q.w.som(Som.RUGIDO, q.x, q.y, q.z, 3, 0.5f); for (Entity e : q.w.perto(q.x, q.y, q.z, 16, q)) if (e instanceof Player) { ((Player) e).efeito(Fx.LENTIDAO, 80, 2); ((Player) e).efeito(Fx.FRAQUEZA, 120, 0); } });
    }
    public static void cuca(Mob m, Living a) {
        if (m.invuln == 19 && m.w.rng.nextInt(4) == 0) Poderes.teleportar(m, 9);
        ciclo(m, a, 80, 24, (q, t) -> leque(q, t, Projetil.POCAO, 3, 16, 0.8f, 0, 0), (q, t) -> invocar(q, q.w.rng.nextBoolean() ? "jacare" : "jararaca", 2), (q, t) -> { q.curar(16); q.w.fx(Fxs.CORACAO, q.x, q.y + q.alt, q.z, 12, 0.8f, 0.05f, 0); Poderes.teleportar(q, 10); }, (q, t) -> { t.efeito(Fx.CEGUEIRA, 80, 0); t.efeito(Fx.LENTIDAO, 80, 1); q.w.fx(Fxs.MAGIA, t.x, t.y + 1, t.z, 30, 0.6f, 0.08f, 0x9A40D0); }, (q, t) -> chuva(q, t, 5, 4, 2, 7, 1, 0x9A40D0));
    }

    // ------------------------------------------------------------------ dimensões
    public static void senhorAbismo(Mob m, Living a) {
        pousou(m, 13, 13, 0xFF7A20); if (m.idade % 4 == 0) m.w.fx(Fxs.CHAMA, m.x, m.y + m.alt * 0.5, m.z, 2, m.larg * 0.6f, 0.05f, 0);
        ciclo(m, a, 80, 24, (q, t) -> leque(q, t, Projetil.BOLA_FOGO, 3, 14, 0.8f, 12, 0xFF7A20), (q, t) -> chuva(q, t, q.fase == 0 ? 9 : 15, 6, 2.2f, 12, 3, 0xFF5A10), (q, t) -> onda(q, 14, 13, 0xFF7A20), (q, t) -> invocar(q, q.fase == 0 ? "diabrete" : "lobo_brasa", 3), Chefes::salto, (q, t) -> anel(q, Projetil.FOGO, 20, 0.7f, 9, 0xFF9A30));
    }
    public static void dragao(Mob m, Living a) {
        m.voarLivre = true; if (m.casaY < 0) { m.casaX = m.bx(); m.casaY = m.by(); m.casaZ = m.bz(); } double cx = m.casaX + 0.5, cz = m.casaZ + 0.5; int f = m.vida < m.vidaMax * 0.5f ? 1 : 0; m.fase = f;
        // cristais nos pilares curam o dragão
        if (m.idade % 20 == 0) { String[] c = m.extra.s("cristais").split(";"); int vivos = 0; for (String s : c) { String[] p = s.split(","); if (p.length < 3) continue; int X = Integer.parseInt(p[0]), Y = Integer.parseInt(p[1]), Z = Integer.parseInt(p[2]); if (!m.w.carregado(X, Z) || m.w.bloco(X, Y, Z).key.equals("cristal_vigia")) { vivos++; if (m.vida < m.vidaMax && m.w.carregado(X, Z)) m.w.fx(Fxs.BRILHO, X + 0.5, Y + 0.5, Z + 0.5, 4, 0.5f, 0.1f, 0xFF80FF); } } if (vivos > 0) m.curar(1.5f * vivos); }
        if (m.est == 2) { arremetendo(m, 1.25); if (m.estT == 1) m.cont = 0; return; }
        if (m.est == 3) { // pousado, soprando
            if (a != null && m.estT % 6 == 0 && m.estT > 6) { double n = Math.max(1, Math.sqrt(m.distH2(a))), k = Math.min(n, 5 + m.w.rng.nextFloat() * 9); double X = m.x + (a.x - m.x) / n * k + m.w.rng.gauss(), Z = m.z + (a.z - m.z) / n * k + m.w.rng.gauss(); Feitico q = Feitico.nuvem(m, X, chao(m, X, a.y, Z), Z, 2.4f, 80, Fx.DEFINHAR, 0xC050FF); q.dano = 3; m.w.nascer(q); m.w.som(Som.FOGO, m.x, m.y, m.z, 2, 0.6f); } m.vx *= 0.8; m.vz *= 0.8; m.vy = -0.12; return; }
        if (m.rec == 0 && a != null) { int g = m.w.rng.nextInt(5); m.rec = f == 1 ? 70 : 110; if (g == 0) { m.extra.put("pouso", 200); } else if (g <= 2) arremete(m, a); else if (g == 3) leque(m, a, Projetil.BOLA_FOGO, f == 1 ? 3 : 1, 10, 0.9f, 12, 0xC050FF); else leque(m, a, Projetil.MISSIL, 4, 25, 0.5f, 7, 0xE080FF); return; }
        int ps = m.extra.i("pouso"); if (ps > 0) { m.extra.put("pouso", ps - 1); m.destino(cx, m.casaY + 1, cz); if (m.distH2(cx, cz) < 30 && m.y < m.casaY + 4) { m.extra.put("pouso", 0); m.est = 3; m.estT = 110; m.rec = 40; } return; }
        double t = m.idade * 0.018 + m.eid; m.destino(cx + Math.cos(t) * 34, m.casaY + 22 + Math.sin(t * 1.7) * 6, cz + Math.sin(t) * 34);
    }
    public static void rainha(Mob m, Living a) {
        if (m.idade % 3 == 0) m.w.fx(Fxs.BRILHO, m.x, m.y + m.alt / 2, m.z, 1, m.larg * 0.6f, 0.03f, Mth.hsv(m.idade * 0.01f % 1, 0.5f, 1)); if (m.invuln == 19 && m.w.rng.nextInt(8) == 0) Poderes.teleportar(m, 12);
        if (a != null && m.est == 0) { double t = m.idade * 0.03; m.destino(a.x + Math.cos(t) * 8, a.y + 4, a.z + Math.sin(t) * 8); m.voarLivre = true; }
        ciclo(m, a, 75, 22, (q, t) -> anel(q, Projetil.CRISTAL, q.fase == 0 ? 16 : 26, 0.8f, 9, 0xF0A0FF), (q, t) -> leque(q, t, Projetil.LASER, 7, 7, 2f, 7, 0x80F0FF), (q, t) -> chuva(q, t, 10, 5, 2, 11, 4, 0xF0C0FF), (q, t) -> invocar(q, "aranha_prisma", 2), (q, t) -> feixe(q, t, 0xFFB0FF, 7), (q, t) -> leque(q, t, Projetil.CRISTAL, 9, 6, 1.3f, 8, 0xFFE080));
    }
    private static void feixe(Mob m, Living t, int cor, float dano) { double dx = t.x - m.x, dy = t.y + 0.9 - m.y - m.olhos(), dz = t.z - m.z, n = Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)); for (int k = -1; k <= 1; k++) { double c = Math.cos(k * 0.3), s = Math.sin(k * 0.3), X = dx * c - dz * s, Z = dx * s + dz * c; m.w.nascer(Feitico.feixe(m, m.x, m.y + m.olhos(), m.z, m.x + X / n * 26, m.y + m.olhos() + dy / n * 26, m.z + Z / n * 26, 34, dano, cor)); } m.w.som(Som.LASER, m.x, m.y, m.z, 2, 0.5f); }
    public static void relojoeiro(Mob m, Living a) {
        pousou(m, 12, 12, 0xF0C060); if (m.idade % 12 == 0) m.w.som(Som.CLIQUE, m.x, m.y + 2, m.z, 0.6f, m.idade % 24 == 0 ? 0.7f : 0.9f);
        ciclo(m, a, 80, 24, (q, t) -> leque(q, t, Projetil.ENGRENAGEM, q.fase == 0 ? 3 : 5, 12, 0.8f, 11, 0xF0C060), (q, t) -> { for (Entity e : q.w.perto(q.x, q.y, q.z, 26, q)) if (e instanceof Player) { ((Player) e).efeito(Fx.LENTIDAO, 90, 3); ((Player) e).efeito(Fx.FADIGA, 160, 1); } q.w.som(Som.SINO, q.x, q.y, q.z, 3, 0.5f); q.w.aviso(null, "O tempo desacelera..."); q.rec = 16; }, (q, t) -> { onda(q, 14, 11, 0xF0C060); q.w.nascer(Feitico.onda(q, q.x, q.y, q.z, 14, 44, 11, 0x80FFF0)); }, (q, t) -> invocar(q, q.fase == 0 ? "drone" : "sentinela", 3), (q, t) -> feixe(q, t, 0x80FFF0, 8), (q, t) -> chuva(q, t, 9, 5, 2, 12, 2, 0x80FFF0), Chefes::salto);
    }
    public static void maeFungo(Mob m, Living a) {
        if (m.idade % 6 == 0) m.w.fx(Fxs.ESPORO, m.x, m.y + m.alt, m.z, 3, m.larg, 0.03f, 0);
        ciclo(m, a, 80, 24, (q, t) -> anel(q, Projetil.ESPORO, 14, 0.7f, 6, 0x7AF0A0), (q, t) -> { for (int i = 0; i < 5; i++) { double X = t.x + q.w.rng.gauss() * 5, Z = t.z + q.w.rng.gauss() * 5; q.w.nascer(Feitico.nuvem(q, X, chao(q, X, t.y, Z), Z, 2.8f, 140, Fx.VENENO, 0x7AF0A0)); } }, (q, t) -> invocar(q, "zumbi_fungo", 3), (q, t) -> { for (int k = 0; k < 3; k++) for (int i = 0; i < 12 + k * 6; i++) { double an = i * Mth.TAU / (12 + k * 6), r = 3.5 + k * 2.4; Poderes.presa(q, q.x + Math.cos(an) * r, q.z + Math.sin(an) * r, 6 + k * 8, 9); } }, (q, t) -> { q.curar(q.fase == 0 ? 14 : 22); q.w.fx(Fxs.FELIZ, q.x, q.y + 2, q.z, 30, 1.5f, 0.05f, 0); }, (q, t) -> chuva(q, t, 8, 5, 2.2f, 10, 4, 0xE04AC8));
    }
    public static void reiPesadelo(Mob m, Living a) {
        if (m.idade % 3 == 0) m.w.fx(Fxs.FUMACA, m.x, m.y + m.alt / 2, m.z, 1, m.larg * 0.6f, 0.03f, 1); if (arremetendo(m, 0.9)) return; if (m.invuln == 19 && m.w.rng.nextInt(6) == 0) Poderes.teleportar(m, 12);
        if (a != null && m.est == 0) { double t = m.idade * 0.035; m.destino(a.x + Math.cos(t) * 7, a.y + 3 + Math.sin(t * 3), a.z + Math.sin(t) * 7); m.voarLivre = true; }
        ciclo(m, a, 75, 22, (q, t) -> leque(q, t, Projetil.MISSIL, 5, 30, 0.45f, 8, 0xFF4AA0), (q, t) -> { t.efeito(Fx.CEGUEIRA, 90, 0); Poderes.teleportar(q, t.x, t.y, t.z, 5); }, (q, t) -> invocar(q, "pesadelo", 2), (q, t) -> { t.efeito(Fx.LEVITAR, 50, 2); q.w.nascer(Feitico.aviso(q, t.x, chao(q, t.x, t.y, t.z) + 0.05, t.z, 4, 50, 12, 1, 0xFF4AA0)); }, Chefes::arremete, (q, t) -> chuva(q, t, 9, 5, 2, 11, 1, 0xFF4AA0));
    }

    /** Chefe procedural: o repertório sai dos bits do DNA. */
    public static void semente(Mob m, Living a) {
        final int cor = m.corpo.corB; pousou(m, 11, m.dano, cor); if (arremetendo(m, 0.85)) return; long d = m.dna; int g = Genome.poder(d); if (m.mordeu && a != null) { if (g == 3) a.efeito(Fx.VENENO, 100, 0); if (g == 4) a.fogo = 100; if (g == 5) a.efeito(Fx.GELO, 80, 0); }
        Golpe[] t = {(q, z) -> onda(q, 11, q.dano, cor), (q, z) -> chuva(q, z, 8, 5, 2, q.dano, 1, cor), Chefes::arremete, (q, z) -> anel(q, Projetil.CRISTAL, 16, 0.8f, q.dano * 0.8f, cor), (q, z) -> leque(q, z, Projetil.FOGO, 7, 9, 1.1f, q.dano * 0.8f, cor), (q, z) -> leque(q, z, Projetil.MISSIL, 4, 28, 0.45f, q.dano * 0.7f, cor), (q, z) -> leque(q, z, Projetil.PEDRA, 3, 12, 1.1f, q.dano, cor), (q, z) -> feixe(q, z, cor, q.dano * 0.6f), (q, z) -> Poderes.teleportar(q, z.x, z.y, z.z, 4), (q, z) -> { q.curar(20); q.w.fx(Fxs.CORACAO, q.x, q.y + q.alt, q.z, 14, 1, 0.05f, 0); }, (q, z) -> chuva(q, z, 8, 5, 2, q.dano, 3, cor), (q, z) -> q.w.nascer(Feitico.nuvem(q, z.x, z.y, z.z, 5, 120, Fx.VENENO, cor)), Chefes::salto,
                (q, z) -> { for (int i = 0; i < 2; i++) { Mob f = Species.criarDna(Genome.comGene(q.dna, Genome.TAM, 2)); f.pos(q.x + q.w.rng.gauss() * 3, q.y + 0.5, q.z + q.w.rng.gauss() * 3); f.vidaCurta = 900; f.alvo = z; f.raiva = 900; q.w.nascer(f); } }};
        int b = (int) (d >>> 13 & 0xFFFF); ciclo(m, a, 80, 24, t[b % 14], t[(b / 14 + 1 + b) % 14], t[(b / 196 * 3 + 5 + b) % 14], t[(b % 14 + 7) % 14]);
    }
}
