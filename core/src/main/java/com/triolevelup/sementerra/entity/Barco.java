package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;

/** Canoa, jangada e lancha. */
public final class Barco extends Entity {
    public static final String[] ITEM_DE = {"barco", "jangada", "lancha"}, NOMES = {"Canoa", "Jangada a Vela", "Lancha a Motor"};
    public int modelo, comb; public float remo, balanco; private float giro, danoT; private int perdoa;
    public Barco() { larg = 1.4f; alt = 0.56f; passo = 0.25f; }
    @Override public int tipo() { return BARCO; }
    @Override public String nome() { return NOMES[modelo]; }
    private int lugares() { return modelo == 1 ? 4 : 2; }
    public Living piloto() { for (Entity e : passageiros) if (e instanceof Player) return (Living) e; return null; }

    /** Altura da superfície da água sob o barco (ou -1). */
    private double superficie() { int X = bx(), Z = bz(); for (int Y = Mth.floor(y) + 1; Y >= Mth.floor(y - 0.4); Y--) { Block b = w.bloco(X, Y, Z); if (b.liquido || b.submerso) { Block c = w.bloco(X, Y + 1, Z); if (c.liquido || c.submerso) return Y + 1.4; int m = b.submerso ? 0 : w.meta(X, Y, Z); return Y + (m == 0 || m >= 8 ? 0.9 : (8 - m) / 9.0); } } return -1; }

    @Override public void tick() {
        super.tick(); if (danoT > 0) danoT -= 0.05f; if (perdoa > 0) perdoa--; Living p = piloto(); double s = superficie(); boolean agua = s >= 0; float f = 0, l = 0; if (p != null) { f = p.andaF; l = p.andaL; }
        boolean motor = modelo == 2 && comb > 0; float forca = modelo == 0 ? 0.042f : modelo == 1 ? 0.036f : motor ? 0.095f : 0.02f; if (!agua) forca *= noChao ? 0.12f : 0;
        if (motor && f != 0) { comb--; if (idade % 6 == 0) w.som(Som.MOTOR, x, y, z, 0.7f, 1f + (float) Math.sqrt(vx * vx + vz * vz) * 0.6f); if (idade % 3 == 0) w.fx(Fxs.FUMACA, x - Mth.sin(yaw * Mth.RAD) * 0.9, y + 0.5, z + Mth.cos(yaw * Mth.RAD) * 0.9, 1, 0.1f, 0.03f, 0); }
        giro = giro * 0.85f + l * (modelo == 2 ? 1.0f : 0.8f) * (agua || noChao ? 1 : 0.3f); yaw += giro; for (Entity e : passageiros) if (e != p) e.yaw += giro;
        float a = yaw * Mth.RAD; double q = f > 0 ? forca : f < 0 ? -forca * 0.4 : l != 0 ? forca * 0.15 : modelo == 1 && p != null ? 0.006 + w.chuva * 0.02 : 0; vx += Mth.sin(a) * q; vz -= Mth.cos(a) * q; remo += (float) q * 6;
        if (agua) { double alvo = s - 0.18; vy += (alvo - y) * 0.09; vy *= 0.72; queda = 0; } else vy -= 0.04 * w.dim.gravidade;
        mover(vx, vy, vz); double k = agua ? modelo == 2 ? 0.945 : 0.91 : noChao ? w.bloco(bx(), Mth.floor(y - 0.2), bz()).atrito > 0.9f ? 0.985 : 0.6 : 0.98; vx *= k; vz *= k;
        if (agua && vx * vx + vz * vz > 0.03 && idade % 2 == 0) { w.fx(Fxs.RESPINGO, x - Mth.sin(a) * 0.8, s + 0.05, z + Mth.cos(a) * 0.8, 2, 0.3f, 0.06f, 0); if (idade % 10 == 0) w.som(Som.NADAR, x, y, z, 0.4f, 1.1f); }
        if (idade % 10 == 0 && passageiros.size() < lugares() && passageiros.size() > 0) for (Entity e : w.naCaixa(x - 0.9, y - 0.2, z - 0.9, x + 0.9, y + 0.8, z + 0.9, this)) if (e instanceof Mob && e.montaria == null && e.larg < 1 && !((Mob) e).ehChefe() && ((Mob) e).anda == Species.CHAO && passageiros.size() < lugares()) e.montar(this);
        for (Entity e : w.perto(x, y, z, 1.2, this)) if (e instanceof Barco) { double dx = x - e.x, dz = z - e.z, n = Math.max(0.2, Math.sqrt(dx * dx + dz * dz)); vx += dx / n * 0.03; vz += dz / n * 0.03; }
        posicionarPassageiros();
    }
    @Override public void posicionarPassageiros() { float a = yaw * Mth.RAD; int n = passageiros.size(); for (int i = 0; i < n; i++) { Entity e = passageiros.get(i); double d = n == 1 ? 0 : modelo == 1 ? (i < 2 ? 0.4 : -0.5) : i == 0 ? 0.35 : -0.55, t = modelo == 1 && n > 1 ? (i % 2 == 0 ? -0.35 : 0.35) : 0; e.x = x + Mth.sin(a) * d + Mth.cos(a) * t; e.y = y + assento(i); e.z = z - Mth.cos(a) * d + Mth.sin(a) * t; e.vx = e.vy = e.vz = 0; e.queda = 0; } }
    @Override public double assento(int i) { return modelo == 1 ? 0.25 : 0.05; }
    @Override public boolean interagir(Player p) {
        ItemStack s = p.naMao(); if (modelo == 2 && s != null && s.item.combustivel > 0 && comb < 20000) { comb += s.item.combustivel * 2; p.gastarMao(s); w.som(Som.FORNALHA, x, y, z, 0.8f, 1); w.aviso(p, "Combustível: " + comb / 20 + " s"); return true; }
        if (passageiros.size() >= lugares() || p.agachado) return false; p.montar(this); w.montou(p); if (modelo == 2 && comb <= 0) w.aviso(p, "Sem combustível: use carvão na lancha"); return true;
    }
    @Override public boolean ferir(float d, Entity a, String c) { if (morta || c.equals("queda")) return false; danoT += d; w.evento(this, 1, 0); w.som(Som.QUEBRA + com.triolevelup.sementerra.block.Mat.MADEIRA, x, y, z, 0.7f, 1); if (danoT > 5 || a instanceof Player && ((Player) a).criativo()) { if (!(a instanceof Player && ((Player) a).criativo())) w.soltar(ItemStack.of(ITEM_DE[modelo]), x, y + 0.3, z); morrer(); } return true; }
    @Override public void salvar(Data d) { super.salvar(d); d.put("mod", modelo).put("comb", comb); }
    @Override public void carregar(Data d) { super.carregar(d); modelo = d.i("mod"); comb = d.i("comb"); }
    @Override public void escreverNasce(Buf b) { b.b(modelo); }
    @Override public void lerNasce(Buf b) { modelo = b.b(); }
    @Override public void tickCliente() { super.tickCliente(); double v = Math.sqrt((x - px) * (x - px) + (z - pz) * (z - pz)); remo += (float) v * 1.4f; if (balanco > 0) balanco--; }
    @Override public void evento(int c, int d) { if (c == 1) balanco = 10; }
}
