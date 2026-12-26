package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Mth;

/** Efeito de área: nuvem, aviso de ataque no chão, onda de choque, raio de luz ou pilar de fogo. */
public final class Feitico extends Entity {
    public static final int NUVEM = 0, AVISO = 1, ONDA = 2, FEIXE = 3, PRESAS = 4;
    public int qual, dura = 60, cor = 0xFF4040, efeito = -1, autorId = -1; public float raio = 2, dano; public Living autor; public double tx, ty, tz; public String causa = "magia"; private final java.util.HashSet<Integer> pegos = new java.util.HashSet<Integer>();
    /** Ao terminar o aviso: 0 dano seco, 1 explosão, 2 raio do céu, 3 pilar de fogo, 4 espinhos. */
    public int fim;
    public Feitico() { larg = 0.5f; alt = 0.5f; semColisao = semGravidade = true; }
    @Override public int tipo() { return FEITICO; }
    @Override public boolean clicavel() { return false; }
    @Override public boolean persiste() { return false; }
    private static Feitico novo(int q, Living a, double x, double y, double z, float raio, int dura, int cor) { Feitico f = new Feitico(); f.qual = q; f.autor = a; f.autorId = a == null ? -1 : a.eid; f.pos(x, y, z); f.raio = raio; f.dura = dura; f.cor = cor; return f; }
    /** Nuvem que aplica um efeito em quem entra. */
    public static Feitico nuvem(Living a, double x, double y, double z, float raio, int dura, int efeito, int cor) { Feitico f = novo(NUVEM, a, x, y, z, raio, dura, cor); f.efeito = efeito; return f; }
    /** Círculo de aviso no chão; quando acaba o tempo, machuca quem estiver dentro. */
    public static Feitico aviso(Living a, double x, double y, double z, float raio, int dura, float dano, int fim, int cor) { Feitico f = novo(AVISO, a, x, y, z, raio, dura, cor); f.dano = dano; f.fim = fim; return f; }
    /** Onda que cresce rente ao chão: pule para escapar. */
    public static Feitico onda(Living a, double x, double y, double z, float raio, int dura, float dano, int cor) { Feitico f = novo(ONDA, a, x, y, z, raio, dura, cor); f.dano = dano; return f; }
    /** Feixe contínuo do autor até o ponto. */
    public static Feitico feixe(Living a, double x, double y, double z, double tx, double ty, double tz, int dura, float dano, int cor) { Feitico f = novo(FEIXE, a, x, y, z, 0.5f, dura, cor); f.tx = tx; f.ty = ty; f.tz = tz; f.dano = dano; return f; }
    /** Presas que sobem do chão. */
    public static Feitico presas(Living a, double x, double y, double z, int atraso, float dano) { Feitico f = novo(PRESAS, a, x, y, z, 0.8f, 22 + atraso, 0xE8E0D0); f.dano = dano; f.fim = atraso; return f; }

    private boolean amigo(Entity e) { return e == autor || !(e instanceof Living) || autor instanceof Mob && e instanceof Mob && ((Mob) autor).indole == Species.HOSTIL && ((Mob) e).indole == Species.HOSTIL && ((Mob) autor).alvo != e || autor instanceof Player && e instanceof Mob && ((Mob) e).manso; }
    @Override public void tick() {
        super.tick(); if (w == null) return;
        if (qual == NUVEM) { if (idade % 10 == 0) for (Entity e : w.perto(x, y, z, raio + 0.5, null)) if (!amigo(e)) { if (efeito >= 0) ((Living) e).efeito(efeito, 60, 0); if (dano > 0) e.ferir(dano, autor, causa); } }
        else if (qual == ONDA) { double r = raio * idade / dura; for (Entity e : w.perto(x, y, z, raio + 2, null)) if (!amigo(e) && !pegos.contains(e.eid) && Math.abs(e.y - y) < 0.7 && Math.abs(Math.sqrt(e.distH2(this)) - r) < 0.8) { pegos.add(e.eid); if (e.ferir(dano, autor, "criatura")) ((Living) e).empurrar(e.x - x, e.z - z, 0.9f); } }
        else if (qual == FEIXE) { if (idade > 6 && idade % 5 == 0) for (Entity e : w.naCaixa(Math.min(x, tx) - 1, Math.min(y, ty) - 1, Math.min(z, tz) - 1, Math.max(x, tx) + 1, Math.max(y, ty) + 1, Math.max(z, tz) + 1, null)) if (!amigo(e) && distSeg(e) < 0.9 + e.larg / 2) e.ferir(dano, autor, causa); }
        else if (qual == PRESAS) { if (idade == fim + 2) { w.som(Som.QUEBRA + com.triolevelup.sementerra.block.Mat.PEDRA, x, y, z, 0.8f, 1.2f); for (Entity e : w.naCaixa(x - 0.6, y - 0.3, z - 0.6, x + 0.6, y + 1.2, z + 0.6, null)) if (!amigo(e)) e.ferir(dano, autor, "magia"); } }
        if (idade >= dura) { if (qual == AVISO) estourar(); morta = true; }
    }
    private double distSeg(Entity e) { double ex = e.x - x, ey = e.y + e.alt / 2 - y, ez = e.z - z, dx = tx - x, dy = ty - y, dz = tz - z, n = dx * dx + dy * dy + dz * dz, t = n == 0 ? 0 : Mth.clamp((float) ((ex * dx + ey * dy + ez * dz) / n), 0, 1); ex -= dx * t; ey -= dy * t; ez -= dz * t; return Math.max(0, Math.sqrt(ex * ex + ey * ey * 0.5 + ez * ez)); }
    private void estourar() {
        if (fim == 1) { w.fx(Fxs.EXPLOSAO, x, y + 0.6, z, (int) (4 + raio * 3), raio * 0.5f, 0.05f, 0); w.som(Som.EXPLOSAO, x, y, z, 1.4f, 0.9f); }
        else if (fim == 2) { w.relampago(x, y, z, true); }
        else if (fim == 3) { for (int i = 0; i < 5; i++) w.fx(Fxs.CHAMA, x, y + i * 0.8, z, 12, raio * 0.4f, 0.08f, 0); w.som(Som.FOGO, x, y, z, 1.4f, 0.8f); }
        else if (fim == 4) { w.fx(Fxs.BRILHO, x, y + 0.6, z, 26, raio * 0.6f, 0.15f, cor); w.som(Som.VIDRO, x, y, z, 1.2f, 0.7f); }
        else w.fx(Fxs.ONDA, x, y + 0.1, z, 1, raio, 0, cor);
        for (Entity e : w.naCaixa(x - raio, y - 1, z - raio, x + raio, y + 3 + (fim == 2 ? 6 : 0), z + raio, null)) if (!amigo(e) && e.distH2(this) < raio * raio) { if (e.ferir(dano, autor, fim == 2 ? "raio" : fim == 3 ? "fogo" : "magia")) { ((Living) e).empurrar(e.x - x, e.z - z, 0.5f); if (fim == 3) e.fogo = Math.max(e.fogo, 80); } }
    }
    @Override public void escreverNasce(Buf b) { b.b(qual).s(dura).i(cor).f(raio).i(autorId).f((float) (tx - x)).f((float) (ty - y)).f((float) (tz - z)).b(fim); }
    @Override public void lerNasce(Buf b) { qual = b.b(); dura = b.s(); cor = b.i(); raio = b.f(); autorId = b.i(); tx = b.f(); ty = b.f(); tz = b.f(); fim = b.b(); }
}
