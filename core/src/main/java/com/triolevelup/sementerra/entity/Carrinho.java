package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Shapes;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.MenuBau;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;

/** Carrinho de mina: anda pelos trilhos bloco a bloco. */
public final class Carrinho extends Entity {
    public static final String[] ITEM_DE = {"carrinho", "carrinho_bau", "carrinho_motor"}, NOMES = {"Carrinho de Mina", "Carrinho com Baú", "Locomotiva a Carvão"};
    public int modelo, comb; public Inv bau; private float danoT;
    /** Saídas de cada forma de trilho: {dx,dz,sobe} das duas pontas. */
    static final int[][][] SAIDA = {{{0, -1, 0}, {0, 1, 0}}, {{-1, 0, 0}, {1, 0, 0}}, {{-1, 0, 0}, {1, 0, 1}}, {{1, 0, 0}, {-1, 0, 1}}, {{0, 1, 0}, {0, -1, 1}}, {{0, -1, 0}, {0, 1, 1}}, {{0, 1, 0}, {1, 0, 0}}, {{0, 1, 0}, {-1, 0, 0}}, {{0, -1, 0}, {-1, 0, 0}}, {{0, -1, 0}, {1, 0, 0}}};
    public static int[][] saida(int f) { return SAIDA[f]; }
    private boolean noTrilho; private int tX, tY, tZ, de; private double s = 0.5, v;
    public Carrinho() { larg = 0.98f; alt = 0.7f; passo = 0; }
    @Override public int tipo() { return CARRINHO; }
    @Override public String nome() { return NOMES[modelo]; }
    private Inv bau() { if (bau == null) bau = new Inv(27); return bau; }
    private int trilho(int X, int Y, int Z) { return w.bloco(X, Y, Z).shape == Shapes.TRILHO ? w.meta(X, Y, Z) & 15 : -1; }
    public double veloc() { return noTrilho ? v : Math.sqrt(vx * vx + vz * vz); }

    /** Empurrão na direção dada (mundo). */
    public void empurrar(double dx, double dz, double q) {
        if (!noTrilho) { vx += dx * q; vz += dz * q; return; } int f = trilho(tX, tY, tZ); if (f < 0) return; int[] a = SAIDA[f][de], b = SAIDA[f][1 - de]; double fx = b[0] - a[0], fz = b[1] - a[1], n = Math.sqrt(fx * fx + fz * fz), c = (fx * dx + fz * dz) / n; if (c < 0) { if (v < -c * q) { de = 1 - de; s = 1 - s; v = Math.min(0.7, -c * q - v); } else v += c * q; } else v = Math.min(0.7, v + c * q);
    }

    @Override public void tick() {
        super.tick(); if (danoT > 0) danoT -= 0.05f; int f = -1;
        if (noTrilho) { f = trilho(tX, tY, tZ); if (f < 0) soltar(); } if (!noTrilho) { int X = bx(), Y = Mth.floor(y + 0.05), Z = bz(); f = trilho(X, Y, Z); if (f < 0) f = trilho(X, --Y, Z); if (f >= 0) { noTrilho = true; tX = X; tY = Y; tZ = Z; int[] a = SAIDA[f][0], b = SAIDA[f][1]; de = vx * (b[0] - a[0]) + vz * (b[1] - a[1]) >= 0 ? 0 : 1; double fx = x - X - 0.5, fz = z - Z - 0.5, t = (fx * a[0] + fz * a[1]); s = Mth.clamp((float) (0.5 - (de == 0 ? t : -t)), 0.02f, 0.98f); v = Math.min(0.6, Math.sqrt(vx * vx + vz * vz)); } }
        if (!noTrilho) { fisicaSimples(0.04, 0.95); posicionarPassageiros(); empurraOutros(); return; }
        Player p = null; for (Entity e : passageiros) if (e instanceof Player) p = (Player) e; if (p != null && p.andaF > 0 && v < 0.12) { float a = p.yaw * Mth.RAD; empurrar(Mth.sin(a), -Mth.cos(a), 0.02); }
        Block b = w.bloco(tX, tY, tZ); int m = w.meta(tX, tY, tZ); boolean on = (m & 16) != 0, freio = false;
        if (b.key.equals("trilho_eletrico")) { if (on) { if (v > 0.01) v = Math.min(0.68, v + 0.06); else { for (int k = 0; k < 2; k++) { int[] o = SAIDA[f][k]; if (w.bloco(tX + o[0], tY, tZ + o[1]).conduz()) { de = k; v = 0.05; } } } } else { v *= 0.5; if (v < 0.03) { v = 0; freio = true; } } }
        else if (b.key.equals("trilho_ativador") && on) { for (Entity e : new java.util.ArrayList<Entity>(passageiros)) e.desmontar(); }
        if (modelo == 2 && comb > 0) { if (--comb == 0) w.evento(this, 6, 0); v = Math.min(0.42, v + 0.02); if (idade % 5 == 0) w.fx(Fxs.FUMACA, x, y + 1.2, z, 2, 0.1f, 0.05f, 0); if (idade % 20 == 0) w.som(Som.VAPOR, x, y, z, 0.5f, 1.2f); }
        int[] sa = SAIDA[f][1 - de], en = SAIDA[f][de]; if (freio) v = 0; else if (sa[2] == 1) v -= 0.0085; else if (en[2] == 1) v += 0.0085; if (v < 0) { de = 1 - de; s = 1 - s; v = -v; }
        v *= p != null || modelo == 2 && comb > 0 || !passageiros.isEmpty() ? 0.997 : 0.985; if (v < 0.002 && sa[2] == 0 && en[2] == 0) v = 0; v = Math.min(v, 0.72);
        double resta = v; for (int volta = 0; volta < 4 && resta > 0; volta++) {
            double comp = f >= 6 ? 0.78 : SAIDA[f][1 - de][2] + SAIDA[f][de][2] > 0 ? 1.41 : 1, da = resta / comp; if (s + da < 1) { s += da; break; } resta -= (1 - s) * comp; int[] q = SAIDA[f][1 - de]; int nX = tX + q[0], nZ = tZ + q[1], nY = tY + q[2], g = trilho(nX, nY, nZ);
            if (g < 0) { g = trilho(nX, nY - 1, nZ); if (g >= 0) nY--; }
            if (g < 0) { if (w.bloco(nX, nY, nZ).solido) { s = 1; de = 1 - de; s = 0; v = 0; colidiu(nX, nY, nZ); break; } vx = q[0] * v; vz = q[1] * v; vy = q[2] * v; noTrilho = false; x = tX + 0.5 + q[0] * 0.6; z = tZ + 0.5 + q[1] * 0.6; y = tY + q[2] + 0.05; return; }
            int e = -1; for (int k = 0; k < 2; k++) if (SAIDA[g][k][0] == -q[0] && SAIDA[g][k][1] == -q[1]) e = k; if (e < 0) { de = 1 - de; s = 0; v *= 0.3; break; }
            tX = nX; tY = nY; tZ = nZ; f = g; de = e; s = 0; if (w.bloco(tX, tY, tZ).key.equals("trilho_detector")) w.agendar(tX, tY, tZ, 1);
        }
        lugar(f); if (v > 0.05 && idade % 8 == 0) w.som(Som.MAQUINA, x, y, z, (float) Math.min(0.6, v), 0.7f + (float) v); queda = 0; posicionarPassageiros(); empurraOutros();
        if (bloco(tX, tY, tZ).equals("trilho_detector") && idade % 5 == 0) w.agendar(tX, tY, tZ, 1);
    }
    private String bloco(int X, int Y, int Z) { return w.bloco(X, Y, Z).key; }
    private void colidiu(int X, int Y, int Z) {}
    private void soltar() { noTrilho = false; double r = yaw * Mth.RAD; vx = Math.sin(r) * v; vz = -Math.cos(r) * v; vy = 0; }
    private void lugar(int f) {
        int[] a = SAIDA[f][de], b = SAIDA[f][1 - de]; double ax = a[0] * 0.5, az = a[1] * 0.5, bx = b[0] * 0.5, bz = b[1] * 0.5, X, Z, Y = a[2] * (1 - s) + b[2] * s, dx, dz;
        if (f >= 6) { double u = 1 - s; X = ax * u * u + bx * s * s; Z = az * u * u + bz * s * s; dx = -ax * u + bx * s; dz = -az * u + bz * s; } else { X = ax + (bx - ax) * s; Z = az + (bz - az) * s; dx = bx - ax; dz = bz - az; }
        x = tX + 0.5 + X; z = tZ + 0.5 + Z; y = tY + 0.0625 + Y; float ny = (float) Math.atan2(dx, -dz) * Mth.DEG; if (v > 0.001 || idade < 3) yaw = ny; pitch = (b[2] - a[2]) * -45; vx = dx; vz = dz; double n = Math.sqrt(vx * vx + vz * vz); if (n > 0) { vx = vx / n * v; vz = vz / n * v; } vy = 0;
    }
    private void empurraOutros() {
        for (Entity e : w.naCaixa(x - 0.7, y - 0.1, z - 0.7, x + 0.7, y + 0.8, z + 0.7, this)) { if (e.montaria == this || passageiros.contains(e) || e instanceof ItemEnt || e instanceof XpEnt || e instanceof Player && ((Player) e).espectador()) continue; double dx = e.x - x, dz = e.z - z, n = Math.sqrt(dx * dx + dz * dz); if (n < 0.05) continue; dx /= n; dz /= n;
            if (e instanceof Carrinho) { Carrinho c = (Carrinho) e; double q = Math.max(0, vx * dx + vz * dz); if (q > c.vx * dx + c.vz * dz) { c.empurrar(dx, dz, q * 0.55 + 0.01); v *= modelo == 2 ? 0.97 : 0.6; } }
            else if (e instanceof Living) { if (veloc() > 0.35) e.ferir(3, null, "criatura"); if (e instanceof Mob && passageiros.isEmpty() && modelo == 0 && veloc() > 0.1 && e.larg < 1 && e.montaria == null && !((Mob) e).ehChefe()) { e.montar(this); continue; } empurrar(-dx, -dz, 0.022); } }
    }
    @Override public double assento(int i) { return 0.1; }
    @Override public boolean interagir(final Player p) {
        ItemStack st = p.naMao(); if (modelo == 2) { if (st != null && st.item.combustivel > 0) { comb += Math.min(32000, st.item.combustivel * 3); w.evento(this, 6, 1); p.gastarMao(st); w.som(Som.FORNALHA, x, y, z, 0.8f, 1); if (v < 0.05) { float a = p.yaw * Mth.RAD; empurrar(Mth.sin(a), -Mth.cos(a), 0.1); } return true; } float a = p.yaw * Mth.RAD; empurrar(Mth.sin(a), -Mth.cos(a), 0.2); return true; }
        if (modelo == 1) { com.triolevelup.sementerra.menu.Menus.bau(p, bau(), "Carrinho com Baú", 9, 3, this); w.som(Som.BAU_ABRE, x, y, z, 0.6f, 1); return true; } if (!passageiros.isEmpty() || p.agachado) return false; p.montar(this); w.montou(p); return true;
    }
    @Override public boolean ferir(float d, Entity a, String c) { if (morta) return false; danoT += d; w.evento(this, 1, 0); boolean cr = a instanceof Player && ((Player) a).criativo(); if (danoT > 5 || cr) { if (!cr) { w.soltar(ItemStack.of(ITEM_DE[modelo]), x, y + 0.3, z); } if (bau != null) for (ItemStack q : bau.it) if (q != null) w.soltar(q, x, y + 0.4, z); morrer(); } return true; }
    @Override public void salvar(Data d) { super.salvar(d); d.put("mod", modelo).put("comb", comb).put("v", (float) v); if (bau != null) bau.salvar(d, "bau"); }
    @Override public void carregar(Data d) { super.carregar(d); modelo = d.i("mod"); comb = d.i("comb"); if (modelo == 1) bau().ler(d, "bau"); }
    @Override public void escreverNasce(Buf b) { b.b(modelo).bool(comb > 0); }
    @Override public void lerNasce(Buf b) { modelo = b.b(); comb = b.bool() ? 1 : 0; }
    public float balanco; @Override public void tickCliente() { super.tickCliente(); if (balanco > 0) balanco--; }
    @Override public void evento(int c, int d) { if (c == 1) balanco = 10; else if (c == 6) comb = d; }
}
