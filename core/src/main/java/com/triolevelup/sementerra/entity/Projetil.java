package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.World;

/** Tudo que voa e acerta: flechas, bolas de fogo, poções, lasers, pérolas. */
public final class Projetil extends Entity {
    public static final int FLECHA = 0, NEVE = 1, OVO = 2, PEROLA = 3, OLHO = 4, FACA = 5, POCAO = 6, ORBE = 7, GANCHO = 8, FOGO = 9, BOLA_FOGO = 10, LASER = 11, MISSIL = 12, CUSPE = 13, TEIA = 14, PEDRA = 15, ESPORO = 16, ENGRENAGEM = 17, CRISTAL = 18, TRIDENTE = 19, FOGUETE = 20;
    /** Formatos de fogos de artifício (ver item.Fogos). */
    public static final int FESTAS = 8; private static final int[] CORES = {0xFF5048, 0xFFB030, 0xFFF060, 0x70F060, 0x50E8E0, 0x5890FF, 0xB070FF, 0xFF70C0, 0xFFFFFF};
    public int qual, autorId = -1, elem, cor = 0xFFFFFF; public Living autor, alvo; public ItemStack st; public float dano = 2; public boolean critico, pegavel; public int empurra;
    public boolean preso; private int bX, bY, bZ, tPreso; /** Ticks até sumir (ou, num foguete, até estourar). */ public int vidaP = 600;

    public Projetil() { larg = alt = 0.25f; passo = 0; }
    public Projetil(Living a, int t, ItemStack s) {
        this(); autor = a; autorId = a.eid; qual = t; st = s; w = a.w; float g = a.larg * 0.5f + 0.1f; pos(a.x + Mth.sin(a.yaw * Mth.RAD) * g, a.y + a.olhos() - 0.12, a.z - Mth.cos(a.yaw * Mth.RAD) * g); tamanho();
        if (t == LASER || t == ORBE || t == FOGO) vidaP = 80; if (t == BOLA_FOGO) vidaP = 200; if (t == MISSIL) vidaP = 160; if (t == GANCHO) vidaP = 30; if (t == OLHO) vidaP = 70;
    }
    private void tamanho() { larg = alt = qual == BOLA_FOGO ? 0.9f : qual == PEDRA ? 0.8f : qual == ENGRENAGEM ? 0.7f : qual == ORBE || qual == FOGO || qual == MISSIL ? 0.4f : 0.25f; }
    @Override public int tipo() { return PROJETIL; }
    @Override public boolean clicavel() { return qual == BOLA_FOGO || qual == MISSIL || preso; }
    @Override public boolean persiste() { return preso && pegavel; }
    private boolean reto() { return qual == OLHO || qual == LASER || qual == ORBE || qual == FOGO || qual == BOLA_FOGO || qual == MISSIL || qual == GANCHO || qual == CRISTAL; }

    public void mirar(float yaw, float pitch, float vel, float impr) { float cp = Mth.cos(pitch * Mth.RAD); para(Mth.sin(yaw * Mth.RAD) * cp, -Mth.sin(pitch * Mth.RAD), -Mth.cos(yaw * Mth.RAD) * cp, vel, impr); }
    public void para(double dx, double dy, double dz, float vel, float impr) { double n = Math.sqrt(dx * dx + dy * dy + dz * dz); if (n < 1e-6) { n = 1; dy = 1; } double k = impr * 0.0075; vx = (dx / n + w.rng.gauss() * k) * vel; vy = (dy / n + w.rng.gauss() * k) * vel; vz = (dz / n + w.rng.gauss() * k) * vel; girar(); pyaw = yaw; ppitch = pitch; }
    private void girar() { double h = Math.sqrt(vx * vx + vz * vz); if (h + Math.abs(vy) < 1e-6) return; yaw = (float) Math.atan2(vx, -vz) * Mth.DEG; pitch = -(float) Math.atan2(vy, h) * Mth.DEG; }

    /** Solta um foguete que sobe e abre um desenho no céu. */
    public static Projetil foguete(World w, double x, double y, double z, int forma, com.triolevelup.sementerra.util.Rng r) {
        Projetil p = new Projetil(); p.w = w; p.qual = FOGUETE; p.elem = forma; p.cor = CORES[r.nextInt(CORES.length)]; p.vidaP = 22 + r.nextInt(12); p.pos(x, y, z); p.vx = r.gauss() * 0.012; p.vy = 0.35; p.vz = r.gauss() * 0.012; p.yaw = p.pyaw = 0; p.pitch = p.ppitch = -90; w.nascer(p); w.som(Som.FOGUETE, x, y, z, 1.2f, 0.9f + r.nextFloat() * 0.25f); return p;
    }
    private void subir() {
        vy = Math.min(1.25, vy + 0.07); vx *= 1.03; vz *= 1.03; double n = Math.sqrt(vx * vx + vy * vy + vz * vz); World.Raio q = w.raio(x, y, z, vx, vy, vz, n, false); if (q == null) { x += vx; y += vy; z += vz; girar(); } w.fx(Fxs.FAGULHA, x, y - 0.3, z, 3, 0.1f, 0.05f, 0xFFC860); if (q == null && --vidaP > 0 && y < 300) return;
        morta = true; w.fx(Fxs.FOGOS, x, y, z, 1, 1, 0, cor | elem << 24); w.som(Som.ESTOURO, x, y, z, 1.6f, 0.85f + w.rng.nextFloat() * 0.3f);
    }

    @Override public void tick() {
        super.tick(); if (qual == FOGUETE) { subir(); return; }
        if (preso) {
            if (w.id(bX, bY, bZ) == 0) { preso = false; vx = vz = 0; vy = -0.05; return; }
            if (++tPreso > 1200) { morta = true; return; }
            if (pegavel && tPreso > 5) for (Player p : w.jogadores()) if (!p.morta && !p.espectador() && p.dist2(x, y - 0.6, z) < 2.2 && st != null) { if (p.inv.add(st.copy()) == null) { w.evento(this, 21, p.eid); w.som(Som.POP, x, y, z, 0.3f, 1.6f); morta = true; } return; }
            return;
        }
        if (--vidaP <= 0) { acabou(); return; }
        if (qual == MISSIL && alvo != null && !alvo.morta) { double dx = alvo.x - x, dy = alvo.y + alvo.alt * 0.5 - y, dz = alvo.z - z, n = Math.max(0.1, Math.sqrt(dx * dx + dy * dy + dz * dz)), v = Math.min(0.55, Math.sqrt(vx * vx + vy * vy + vz * vz) + 0.01); vx += (dx / n * v - vx) * 0.12; vy += (dy / n * v - vy) * 0.12; vz += (dz / n * v - vz) * 0.12; }
        double v = Math.sqrt(vx * vx + vy * vy + vz * vz); if (v < 1e-5) v = 1e-5; double lim = v; World.Raio q = w.raio(x, y, z, vx, vy, vz, v, false); if (q != null && atravessa(w.bloco(q.x, q.y, q.z))) q = null; if (q != null) lim = q.dist;
        Entity m = null; double md = lim; double[] cx = new double[6]; double inc = larg * 0.5 + 0.1;
        for (Entity e : w.naCaixa(Math.min(x, x + vx) - 1, Math.min(y, y + vy) - 1, Math.min(z, z + vz) - 1, Math.max(x, x + vx) + 1, Math.max(y, y + vy) + 1, Math.max(z, z + vz) + 1, this)) {
            if (e == autor && idade < 6 || e == autor && qual != PEROLA || e instanceof ItemEnt || e instanceof XpEnt || e instanceof Projetil && ((Projetil) e).qual != MISSIL || e instanceof Feitico || e instanceof BoiaPesca || autor != null && e == autor.montaria || autor != null && autor.passageiros.contains(e)) continue;
            if (e instanceof Player && ((Player) e).espectador()) continue;
            if (autor instanceof Mob && e instanceof Mob && ((Mob) autor).alvo != e && ((Mob) e).indole == Species.HOSTIL && ((Mob) autor).indole == Species.HOSTIL) continue;
            if (e.porPartes()) { World.Raio c = autor != null && e == autor.montaria ? null : e.acerta(x, y, z, vx / v, vy / v, vz / v); if (c != null && c.dist <= md) { md = c.dist; m = e; } continue; } double r = e.larg / 2; cx[0] = -r - inc; cx[1] = -inc; cx[2] = -r - inc; cx[3] = r + inc; cx[4] = e.alt + inc; cx[5] = r + inc; World.Raio c = World.caixa(x, y, z, vx / v, vy / v, vz / v, cx, 0, e.x, e.y, e.z); if (c != null && c.dist <= md) { md = c.dist; m = e; }
        }
        if (m != null) { x += vx / v * md; y += vy / v * md; z += vz / v * md; acertou(m); if (morta) return; }
        else if (q != null) { x = q.px - vx / v * 0.05; y = q.py - vy / v * 0.05; z = q.pz - vz / v * 0.05; bateu(q); return; }
        else { x += vx; y += vy; z += vz; }
        Block b = w.bloco(bx(), by(), bz()); boolean ag = b.liquido || b.submerso; if (ag && !naAgua && qual != LASER) w.fx(Fxs.RESPINGO, x, y + 0.3, z, 6, 0.15f, 0.1f, 0); naAgua = ag;
        if (!reto()) { double k = ag ? 0.75 : 0.99; vx *= k; vy = vy * k - (qual == FLECHA || qual == FACA || qual == TRIDENTE ? 0.05 : qual == POCAO || qual == CUSPE || qual == PEDRA ? 0.045 : 0.03) * w.dim.gravidade; vz *= k; } if (qual == ESPORO) { vy *= 0.9; vx *= 0.97; vz *= 0.97; }
        if (qual == OLHO) vy *= 0.98; girar(); if (qual == FOGO && ag) { morta = true; w.fx(Fxs.VAPOR, x, y, z, 5, 0.2f, 0.02f, 0); }
        if (y < -40) morta = true; if (qual == ENGRENAGEM && vidaP % 6 == 0) w.som(Som.MAQUINA, x, y, z, 0.4f, 1.6f);
    }

    private boolean atravessa(Block b) { return b.key.equals("teia") && qual == TEIA || !b.solido && b.shape != com.triolevelup.sementerra.block.Shapes.PORTAL; }
    private void acabou() { if (qual == OLHO) { if (w.rng.nextInt(5) > 0) w.soltar(st == null ? ItemStack.of("olho_guia") : st, x, y, z); w.fx(Fxs.PORTAL, x, y, z, 16, 0.2f, 0.1f, 0); w.som(Som.VIDRO, x, y, z, 0.6f, 1.4f); } if (qual == MISSIL || qual == ORBE) w.fx(Fxs.FUMACA, x, y, z, 5, 0.2f, 0.02f, 0); morta = true; }

    private void acertou(Entity e) {
        switch (qual) {
            case FLECHA: case FACA: case TRIDENTE: {
                double v = Math.sqrt(vx * vx + vy * vy + vz * vz); float d = qual == FLECHA ? (float) Math.ceil(v * dano) : dano; if (critico) d += w.rng.nextInt((int) d / 2 + 2); String k = st == null ? "" : st.item.key;
                if (e instanceof Player && ((Player) e).bloqueando && Math.abs(Mth.wrap(e.yaw + 180 - yaw)) < 80) { w.som(Som.ESCUDO, x, y, z, 1, 1); ((Player) e).desgastar(((Player) e).segunda.get(0), 1 + (int) d / 3); vx *= -0.1; vy *= -0.1; vz *= -0.1; dano = 0; return; }
                if (e instanceof Mob && ((Mob) e).esp.key.equals("andarilho") && qual != TRIDENTE) { Poderes.teleportar((Mob) e, 14); return; }
                boolean ok = e.ferir(d, autor, "flecha"); if (!ok && dano > 0) { vx *= -0.1; vy *= -0.1; vz *= -0.1; return; }
                if (fogo > 0 || k.equals("flecha_fogo")) e.fogo = Math.max(e.fogo, 100); if (empurra > 0 && e instanceof Living) ((Living) e).empurrar(vx, vz, 0.4f * empurra);
                if (e instanceof Living) { Living l = (Living) e; if (k.equals("flecha_gelo")) l.efeito(Fx.GELO, 100, 0); else if (k.equals("flecha_veneno")) l.efeito(Fx.VENENO, 120, 0); else if (k.equals("flecha_raio")) { l.efeito(Fx.CHOQUE, 60, 1); w.fx(Fxs.RAIO, l.x, l.y + l.alt / 2, l.z, 10, 0.4f, 0.1f, 0); } else if (k.equals("flecha_lume")) l.efeito(Fx.BRILHO, 200, 0); }
                if (k.equals("flecha_explosiva")) w.explodir(autor, x, y, z, 2f, false); w.som(Som.FLECHA, x, y, z, 0.8f, 1.2f);
                if (qual == FACA && pegavel) w.soltar(st, x, y, z); if (autor instanceof Player && e != autor) w.som(Som.XP, autor.x, autor.y, autor.z, 0.25f, 0.6f); morta = true; return; }
            case NEVE: e.ferir(e instanceof Mob && ((Mob) e).esp.imuneFogo ? 4 : 0.01f, autor, "neve"); if (e instanceof Living) ((Living) e).empurrar(vx, vz, 0.3f); estilhaco(Fxs.NEVE); return;
            case OVO: e.ferir(0.01f, autor, "ovo"); chocar(); return;
            case PEROLA: chegar(); return;
            case POCAO: respingar(); return;
            case GANCHO: if (autor != null) { e.vx += (autor.x - e.x) * 0.16; e.vy += 0.35; e.vz += (autor.z - e.z) * 0.16; w.velocidadeMudou(e); } morta = true; return;
            case TEIA: e.ferir(Math.max(1, dano * 0.4f), autor, "magia"); if (e instanceof Living) ((Living) e).efeito(Fx.LENTIDAO, 100, 2); teia(); return;
            case CUSPE: e.ferir(dano, autor, "flecha"); if (e instanceof Living) ((Living) e).efeito(Fx.VENENO, 60, 0); estilhaco(Fxs.GOTA); return;
            case ESPORO: e.ferir(dano, autor, "magia"); if (e instanceof Living) ((Living) e).efeito(Fx.VENENO, 80, 0); estilhaco(Fxs.ESPORO); return;
            case OLHO: return;
            default: impacto(e); }
    }
    private void impacto(Entity e) {
        switch (qual) {
            case FOGO: if (e != null && e.ferir(dano, autor, "fogo")) e.fogo = Math.max(e.fogo, 100); w.fx(Fxs.CHAMA, x, y, z, 8, 0.2f, 0.05f, 0); break;
            case BOLA_FOGO: if (e != null) e.ferir(dano, autor, "flecha"); w.explodir(autor, x, y, z, Math.max(1.4f, larg * 1.9f), true); break;
            case LASER: if (e != null) e.ferir(dano, autor, "magia"); w.fx(Fxs.FAGULHA, x, y, z, 6, 0.1f, 0.1f, cor); break;
            case MISSIL: if (e != null && e.ferir(dano, autor, "magia") && e instanceof Living) ((Living) e).efeito(Fx.LEVITAR, 100, 0); w.fx(Fxs.EXPLOSAO, x, y, z, 4, 0.2f, 0.02f, 0); w.som(Som.EXPLOSAO, x, y, z, 0.4f, 1.8f); break;
            case PEDRA: if (e != null) e.ferir(dano, autor, "flecha"); w.fx(Fxs.BLOCO, x, y, z, 30, 0.5f, 0.15f, Blocks.PEDRA.id); w.som(Som.QUEBRA + com.triolevelup.sementerra.block.Mat.PEDRA, x, y, z, 1.4f, 0.6f); w.danoArea(autor, x, y, z, 2.6, dano * 0.6f, "criatura"); break;
            case ENGRENAGEM: if (e != null) e.ferir(dano, autor, "flecha"); w.fx(Fxs.FAGULHA, x, y, z, 14, 0.3f, 0.15f, 0xF0C060); w.som(Som.SERRA, x, y, z, 1, 0.8f); break;
            case CRISTAL: if (e != null) e.ferir(dano, autor, "flecha"); w.fx(Fxs.BRILHO, x, y, z, 10, 0.3f, 0.1f, cor); w.som(Som.VIDRO, x, y, z, 0.9f, 1.3f); break;
            case ORBE: orbe(e); break;
            default: }
        morta = true;
    }
    /** Feitiço de cajado: 0 fogo, 1 gelo, 2 raio, 9 estelar. */
    private void orbe(Entity e) {
        if (e != null) e.ferir(dano, autor, elem == 0 ? "fogo" : elem == 2 ? "raio" : "magia"); Living l = e instanceof Living ? (Living) e : null;
        if (elem == 0) { if (e != null) e.fogo = Math.max(e.fogo, 120); w.fx(Fxs.CHAMA, x, y, z, 18, 0.4f, 0.08f, 0); w.danoArea(autor, x, y, z, 2.2, dano * 0.5f, "fogo"); w.som(Som.FOGO, x, y, z, 1, 1); if (e == null) { int X = bx(), Y = by(), Z = bz(); if (w.id(X, Y, Z) == 0 && w.bloco(X, Y - 1, Z).solido) w.por(X, Y, Z, Blocks.FOGO, 0); } }
        else if (elem == 1) { if (l != null) l.efeito(Fx.GELO, 120, 0); w.fx(Fxs.NEVE, x, y, z, 20, 0.5f, 0.05f, 0); w.som(Som.GELO, x, y, z, 1, 1); for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) if (w.bloco(bx() + a, by() - 1, bz() + b) == Blocks.AGUA) w.por(bx() + a, by() - 1, bz() + b, Blocks.GELO, 0); }
        else if (elem == 2) { if (l != null) l.efeito(Fx.CHOQUE, 60, 1); w.fx(Fxs.RAIO, x, y, z, 14, 0.5f, 0.15f, 0); w.som(Som.CHOQUE, x, y, z, 1, 1); Living v = l; for (int i = 0; i < 3; i++) { Living o = null; for (Entity q : w.perto(x, y, z, 5, v)) if (q instanceof Mob && q != autor && !((Mob) q).manso) { o = (Living) q; break; } if (o == null) break; o.ferir(dano * 0.6f, autor, "raio"); w.fx(Fxs.RAIO, o.x, o.y + o.alt / 2, o.z, 8, 0.3f, 0.1f, 0); v = o; } }
        else { w.fx(Fxs.EXPLOSAO, x, y, z, 6, 0.6f, 0.05f, 0); w.fx(Fxs.MAGIA, x, y, z, 40, 0.8f, 0.2f, cor); w.danoArea(autor, x, y, z, 4, dano, "magia"); w.som(Som.EXPLOSAO, x, y, z, 1, 1.5f); }
    }

    private void bateu(World.Raio q) {
        switch (qual) {
            case FLECHA: case FACA: case TRIDENTE: {
                String k = st == null ? "" : st.item.key; Block b = w.bloco(q.x, q.y, q.z); if (k.equals("flecha_explosiva")) { w.explodir(autor, x, y, z, 2.2f, false); morta = true; return; } if (k.equals("flecha_fogo") || fogo > 0) { if (b.key.equals("tnt")) { b.explodido(w, q.x, q.y, q.z, 0); w.ar(q.x, q.y, q.z); morta = true; return; } }
                if (k.equals("flecha_lume")) { int X = q.x + Dir.X[q.face], Y = q.y + Dir.Y[q.face], Z = q.z + Dir.Z[q.face]; if (q.face != 0 && w.bloco(X, Y, Z).ar() && w.apoio(q.x, q.y, q.z, q.face)) { w.por(X, Y, Z, Blocks.get("tocha"), q.face); morta = true; return; } }
                if (k.equals("flecha_corda")) { int X = q.x + Dir.X[q.face], Y = q.y + Dir.Y[q.face], Z = q.z + Dir.Z[q.face]; Block e = Blocks.get("escada_mao"); if (q.face > 1) for (int i = 0; i < 12 && w.bloco(X, Y - i, Z).ar(); i++) w.por(X, Y - i, Z, e, q.face - 2); morta = true; w.som(Som.COLOCA + com.triolevelup.sementerra.block.Mat.MADEIRA, x, y, z, 1, 1); return; }
                if (b instanceof Alvo) ((Alvo) b).atingido(w, q.x, q.y, q.z, q, this);
                preso = true; bX = q.x; bY = q.y; bZ = q.z; vx = vy = vz = 0; critico = false; w.som(Som.FLECHA, x, y, z, 0.8f, 1.1f + w.rng.nextFloat() * 0.2f); w.evento(this, 30, 0); return; }
            case NEVE: estilhaco(Fxs.NEVE); return;
            case OVO: chocar(); return;
            case PEROLA: chegar(); return;
            case POCAO: respingar(); return;
            case GANCHO: if (autor != null) { double dx = q.px - autor.x, dy = q.py - autor.y, dz = q.pz - autor.z, n = Math.max(1, Math.sqrt(dx * dx + dy * dy + dz * dz)), f = Math.min(2.2, 0.35 + n * 0.11); autor.vx = dx / n * f; autor.vy = dy / n * f + 0.28; autor.vz = dz / n * f; autor.queda = 0; autor.efeito(Fx.PLUMA, 30, 0); w.velocidadeMudou(autor); w.som(Som.CHICOTE, autor.x, autor.y, autor.z, 0.8f, 1); } morta = true; return;
            case TEIA: teia(); return;
            case CUSPE: estilhaco(Fxs.GOTA); return;
            case ESPORO: w.nascer(Feitico.nuvem(autor, x, y, z, 2.2f, 80, Fx.VENENO, 0x7AF0A0)); morta = true; return;
            case OLHO: acabou(); return;
            case LASER: { Block b = w.bloco(q.x, q.y, q.z); if (b instanceof Alvo) ((Alvo) b).atingido(w, q.x, q.y, q.z, q, this); }
            default: impacto(null); }
    }
    /** Blocos que reagem a projéteis (alvo, sensores). */
    public interface Alvo { void atingido(World w, int x, int y, int z, World.Raio r, Projetil p); }

    private void estilhaco(int fx) { w.fx(fx, x, y, z, 10, 0.15f, 0.08f, 0); morta = true; }
    private void chocar() { estilhaco(Fxs.BRILHO); w.som(Som.QUEBRA + com.triolevelup.sementerra.block.Mat.VIDRO, x, y, z, 0.4f, 1.6f); if (w.rng.nextInt(8) == 0) { Mob m = Species.criar("galinha"); m.bebe = 24000; m.pos(x, y, z); w.nascer(m); } }
    private void chegar() { morta = true; w.fx(Fxs.PORTAL, x, y + 0.5, z, 32, 0.5f, 0.15f, 0); if (autor == null || autor.morta || autor.w != w) return; autor.desmontar(); double yy = y; for (int i = 0; i < 4 && !w.livre(x - 0.3, yy, z - 0.3, x + 0.3, yy + 1.7, z + 0.3); i++) yy += 0.5; w.teleportar(autor, x, yy, z); autor.queda = 0; if (!(autor instanceof Player && ((Player) autor).criativo())) autor.ferir(4, null, "queda"); w.som(Som.TELEPORTE, x, y, z, 1, 1); }
    private void respingar() { morta = true; int c = st == null || st.tag == null ? 0xE060C0 : Tools.corPocao(st.tag.i("p")); w.fx(Fxs.MAGIA, x, y + 0.2, z, 40, 1.4f, 0.12f, c); w.som(Som.VIDRO, x, y, z, 1, 1); if (st != null) for (Entity e : w.perto(x, y, z, 4, null)) if (e instanceof Living) { double d = Math.sqrt(e.dist2(x, y, z)); Tools.aplicar((Living) e, st, autor, (float) Math.max(0.25, 1 - d / 4.5)); } }
    private void teia() { morta = true; int X = bx(), Y = by(), Z = bz(); if (w.bloco(X, Y, Z).ar()) { w.por(X, Y, Z, Blocks.get("teia"), 0); w.agendar(X, Y, Z, 200); } }

    @Override public boolean ferir(float d, Entity a, String c) { // rebater bolas de fogo
        if ((qual == BOLA_FOGO || qual == ENGRENAGEM) && a instanceof Living && !c.equals("explosao")) { float cp = Mth.cos(a.pitch * Mth.RAD); double v = Math.max(1.1, Math.sqrt(vx * vx + vy * vy + vz * vz) * 1.3); vx = Mth.sin(a.yaw * Mth.RAD) * cp * v; vy = -Mth.sin(a.pitch * Mth.RAD) * v; vz = -Mth.cos(a.yaw * Mth.RAD) * cp * v; autor = (Living) a; vidaP = 200; dano *= 1.6f; w.som(Som.ESPADA, x, y, z, 1, 0.7f); return true; }
        if (qual == MISSIL) { w.fx(Fxs.CRITICO, x, y, z, 10, 0.2f, 0.1f, 0); morta = true; return true; } return false;
    }
    @Override public void salvar(Data d) { super.salvar(d); d.put("q", qual).put("preso", preso).put("bx", bX).put("by", bY).put("bz", bZ).put("dano", dano); if (st != null) d.put("st", st.salvar()); d.put("peg", pegavel); }
    @Override public void carregar(Data d) { super.carregar(d); qual = d.i("q"); preso = d.b("preso"); bX = d.i("bx"); bY = d.i("by"); bZ = d.i("bz"); dano = d.f("dano"); pegavel = d.b("peg"); if (d.data("st") != null) st = ItemStack.ler(d.data("st")); tamanho(); }
    @Override public void escreverNasce(Buf b) { b.b(qual).i(autorId).b(elem).i(cor).bool(preso).f((float) vx).f((float) vy).f((float) vz); ItemStack.write(b, st); }
    @Override public void lerNasce(Buf b) { qual = b.b(); autorId = b.i(); elem = b.b(); cor = b.i(); preso = b.bool(); vx = b.f(); vy = b.f(); vz = b.f(); st = ItemStack.read(b); tamanho(); }
    @Override public void evento(int cod, int dado) { if (cod == 30) { preso = true; vx = vy = vz = 0; } }
    /** No cliente a trajetória é simulada; correções do servidor chegam aos poucos. */
    @Override public void tickCliente() { super.tickCliente(); }
}
