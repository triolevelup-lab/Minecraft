package com.triolevelup.sementerra.render;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.*;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.model.Corpo;
import com.triolevelup.sementerra.model.Fabrica;
import com.triolevelup.sementerra.model.Modelo;
import com.triolevelup.sementerra.tex.Sprites;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;

/** Tudo o que não é criatura: itens no chão, projéteis, blocos caindo, barcos, carrinhos, raios, feitiços, sombras e laços. */
final class Coisas {
    private final Criaturas c; private final float[] t = M.nova(), u = M.nova(); Coisas(Criaturas c) { this.c = c; }
    /** Retângulos com textura do atlas desenhados depois do que é opaco. */
    private float[] q = new float[32 * 300]; private int nq;

    private void quad(float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int tile, float u0, float v0, float u1, float v1, int cor, int alfa, boolean aceso) {
        if (nq + 32 > q.length) q = java.util.Arrays.copyOf(q, q.length * 2); float U = tile % Tiles.SIDE / 64f, V = tile / Tiles.SIDE / 64f, k = 1 / 1024f, a = Lote.cor(cor, alfa), b = Lote.cor(0, aceso ? 255 : 0), l = c.corLuz; int n = nq; float[] v = q; float e = 0.02f; u0 += e; v0 += e; u1 -= e; v1 -= e;
        v[n] = x0; v[n + 1] = y0; v[n + 2] = z0; v[n + 3] = U + u0 * k; v[n + 4] = V + v1 * k; v[n + 5] = a; v[n + 6] = b; v[n + 7] = l; n += 8; v[n] = x1; v[n + 1] = y1; v[n + 2] = z1; v[n + 3] = U + u1 * k; v[n + 4] = V + v1 * k; v[n + 5] = a; v[n + 6] = b; v[n + 7] = l; n += 8;
        v[n] = x2; v[n + 1] = y2; v[n + 2] = z2; v[n + 3] = U + u1 * k; v[n + 4] = V + v0 * k; v[n + 5] = a; v[n + 6] = b; v[n + 7] = l; n += 8; v[n] = x3; v[n + 1] = y3; v[n + 2] = z3; v[n + 3] = U + u0 * k; v[n + 4] = V + v0 * k; v[n + 5] = a; v[n + 6] = b; v[n + 7] = l; nq += 32;
    }
    /** Figura sempre virada para a câmera. */
    void figura(float x, float y, float z, float r, float giro, int tile, int cor, int alfa, boolean aceso) {
        Cena ce = c.cena(); float cg = Mth.cos(giro) * r, sg = Mth.sin(giro) * r, ax = ce.dirX[0] * cg + ce.cimaX[0] * sg, ay = ce.dirX[1] * cg + ce.cimaX[1] * sg, az = ce.dirX[2] * cg + ce.cimaX[2] * sg, bx = ce.cimaX[0] * cg - ce.dirX[0] * sg, by = ce.cimaX[1] * cg - ce.dirX[1] * sg, bz = ce.cimaX[2] * cg - ce.dirX[2] * sg;
        quad(x - ax - bx, y - ay - by, z - az - bz, x + ax - bx, y + ay - by, z + az - bz, x + ax + bx, y + ay + by, z + az + bz, x - ax + bx, y - ay + by, z - az + bz, tile, 0, 0, 16, 16, cor, alfa, aceso);
    }
    /** Fita entre dois pontos, virada para a câmera. */
    void fita(float x0, float y0, float z0, float x1, float y1, float z1, float r, int tile, int cor, int alfa, boolean aceso) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, mx = (x0 + x1) / 2, my = (y0 + y1) / 2, mz = (z0 + z1) / 2, px = dy * mz - dz * my, py = dz * mx - dx * mz, pz = dx * my - dy * mx, n = Mth.sqrt(px * px + py * py + pz * pz); if (n < 1e-6f) return; n = r / n; px *= n; py *= n; pz *= n;
        quad(x0 - px, y0 - py, z0 - pz, x0 + px, y0 + py, z0 + pz, x1 + px, y1 + py, z1 + pz, x1 - px, y1 - py, z1 - pz, tile, 0, 0, 16, 16, cor, alfa, aceso);
    }
    /** Caixa com um ladrilho em todas as faces (líquidos dentro de tanques e canos). */
    void cheio(float[] m, int tile, float x0, float y0, float z0, float x1, float y1, float z1, int cor, int alfa, boolean luz) {
        float[][] k = {{x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0}, {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}, {x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0}, {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, {x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1}}; float[] p = new float[12]; float lx = Math.min(1, x1 - x0) * 16, ly = Math.min(1, y1 - y0) * 16, lz = Math.min(1, z1 - z0) * 16;
        for (int f = 0; f < 6; f++) { for (int i = 0; i < 4; i++) { float x = k[f][i * 3], y = k[f][i * 3 + 1], z = k[f][i * 3 + 2]; p[i * 3] = m[0] * x + m[1] * y + m[2] * z + m[3]; p[i * 3 + 1] = m[4] * x + m[5] * y + m[6] * z + m[7]; p[i * 3 + 2] = m[8] * x + m[9] * y + m[10] * z + m[11]; } float s = luz ? 1 : f == 0 ? 0.6f : f == 1 ? 1 : f < 4 ? 0.86f : 0.74f; quad(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8], p[9], p[10], p[11], tile, 0, 0, f > 3 ? lz : lx, f < 2 ? lz : ly, Mth.shade(cor, s), alfa, luz); }
    }
    void esquecer() { nq = 0; }
    void despejar(Lote l) { for (int i = 0; i < nq; i += 32) { l.reservar(1); System.arraycopy(q, i, l.v, l.n, 32); l.n += 32; } nq = 0; }

    // ------------------------------------------------------------------ sombra redonda no chão
    void sombra(double x, double y, double z, float r, float forca) {
        World w = c.w; int x0 = Mth.floor(x - r), x1 = Mth.floor(x + r), z0 = Mth.floor(z - r), z1 = Mth.floor(z + r), y1 = Mth.floor(y + 0.3); if (x1 - x0 > 6 || z1 - z0 > 6) return; Cena ce = c.cena(); float g = c.corLuz;
        for (int bx = x0; bx <= x1; bx++) for (int bz = z0; bz <= z1; bz++) for (int by = y1; by >= y1 - 4; by--) {
            Block b = w.bloco(bx, by, bz); if (!b.solido) continue; double alt = topoDe(b, w, bx, by, bz); if (alt < 0) break; double ty = by + alt; if (ty > y + 0.35) continue; float k = forca * (float) Math.max(0, 1 - (y - ty) / 3.5); if (k <= 0.02f) break;
            float X0 = (float) Math.max(bx, x - r), X1 = (float) Math.min(bx + 1.0, x + r), Z0 = (float) Math.max(bz, z - r), Z1 = (float) Math.min(bz + 1.0, z + r); double xx0 = Math.max(bx, x - r), xx1 = Math.min(bx + 1.0, x + r), zz0 = Math.max(bz, z - r), zz1 = Math.min(bz + 1.0, z + r); float yy = (float) (ty - ce.cy) + 0.012f, u0 = (float) ((xx0 - x) / r * 8 + 8), u1 = (float) ((xx1 - x) / r * 8 + 8), v0 = (float) ((zz0 - z) / r * 8 + 8), v1 = (float) ((zz1 - z) / r * 8 + 8), ax = (float) (xx0 - ce.cx), bbx = (float) (xx1 - ce.cx), az = (float) (zz0 - ce.cz), bbz = (float) (zz1 - ce.cz);
            quad(ax, yy, bbz, bbx, yy, bbz, bbx, yy, az, ax, yy, az, Sprites.SOMBRA, u0, v0, u1, v1, 0xFFFFFF, (int) (255 * k), false); break;
        } c.corLuz = g;
    }
    private final com.triolevelup.sementerra.util.BoxList bl = new com.triolevelup.sementerra.util.BoxList();
    private double topoDe(Block b, World w, int x, int y, int z) { if (b.cheio) return 1; bl.clear(); b.caixas(w, x, y, z, w.meta(x, y, z), bl); double m = -1; for (int i = 0; i < bl.n; i++) m = Math.max(m, bl.v[i * 6 + 4]); return Math.min(1, m); }

    // ------------------------------------------------------------------ fogo e laço
    void chamas(float x, float y, float z, float l, float a, int id) {
        Cena ce = c.cena(); float cl = c.corLuz; int n = Math.max(1, Math.round(a / l * 1.4f)); float ex = ce.dirX[0] * l / 2, ez = ce.dirX[2] * l / 2, e = Mth.sqrt(ex * ex + ez * ez); if (e < 1e-4f) return; ex *= l / 2 / e; ez *= l / 2 / e; int f = Blocks.FOGO.tex[2]; for (int i = 0; i < n; i++) { float k = 1 - i * 0.13f, h = a / n * 1.5f, b = y + i * a / n * 0.92f - 0.1f, o = 0.03f * i + l * 0.32f, fx = -ce.dirX[2] * o * 0, sg = (i & 1) == 0 ? 1 : -1; float px = x - x / Math.max(0.5f, Mth.sqrt(x * x + z * z)) * o, pz = z - z / Math.max(0.5f, Mth.sqrt(x * x + z * z)) * o; quad(px - ex * k * sg, b, pz - ez * k * sg, px + ex * k * sg, b, pz + ez * k * sg, px + ex * k * sg, b + h, pz + ez * k * sg, px - ex * k * sg, b + h, pz - ez * k * sg, f, 0, 0, 16, 16, 0xFFFFFF, 230, true); } c.corLuz = cl;
    }
    void laco(Mob m, float x, float y, float z, Modelo mo) {
        Entity d = c.cli.ents.get(m.lacoId); if (d == null) return; float a = c.alfa, dx = (float) (d.px + (d.x - d.px) * a - c.cena().cx), dy = (float) (d.py + (d.y - d.py) * a - c.cena().cy) + d.alt * 0.55f, dz = (float) (d.pz + (d.z - d.pz) * a - c.cena().cz); if (d == c.eu && c.cena().visao == 0) { dx = c.cena().dirX[0] * 0.35f; dy = -0.45f; dz = c.cena().dirX[2] * 0.35f; } float y0 = y + m.alt * 0.75f, ant0 = x, ant1 = y0, ant2 = z; for (int i = 1; i <= 12; i++) { float k = i / 12f, nx = Mth.lerp(x, dx, k), ny = Mth.lerp(y0, dy, k) - Mth.sin(k * Mth.PI) * 0.35f, nz = Mth.lerp(z, dz, k); fita(ant0, ant1, ant2, nx, ny, nz, 0.03f, Sprites.BRANCO, (i & 1) == 0 ? 0x8A5A2E : 0x6A4422, 255, false); ant0 = nx; ant1 = ny; ant2 = nz; }
    }

    // ------------------------------------------------------------------ outras entidades
    void outra(Entity e, float x, float y, float z, float dist) {
        float a = c.alfa, tm = c.t + e.eid * 1.7f; switch (e.tipo()) {
            case Entity.ITEM: { ItemStack st = ((ItemEnt) e).st; if (st == null) return; Itens3D.Malha m = c.itens.de(st); boolean chato = Itens3D.chato(st); int n = st.n > 32 ? 4 : st.n > 16 ? 3 : st.n > 1 ? 2 : 1; float ob = 0.16f + Mth.sin(tm * 2.2f) * 0.06f; Rng r = new Rng(st.item.id + e.eid); for (int i = 0; i < n; i++) { M.mover(M.ident(t), x, y + ob + (chato ? 0.16f : 0.08f), z); M.ry(t, tm * 60 % 360); if (i > 0) M.mover(t, chato ? 0.02f * i : (r.nextFloat() - 0.5f) * 0.18f, chato ? 0 : (r.nextFloat() - 0.5f) * 0.12f, chato ? -0.05f * i : (r.nextFloat() - 0.5f) * 0.18f); M.escala(t, chato ? 0.46f : 0.27f); c.item(m, t, 255); } if (st.item.raridade >= 3) { int cor = st.item.raridade == 3 ? 0xB06AF0 : 0xFFB83A; figura(x, y + ob + 0.2f, z, 0.42f + Mth.sin(tm * 3) * 0.05f, 0, Sprites.LUZ, cor, 110, true); } sombra(e.x, e.y, e.z, 0.22f, 0.8f); return; }
            case Entity.XP: { int v = ((XpEnt) e).valor; float r = v > 60 ? 0.22f : v > 15 ? 0.17f : v > 4 ? 0.13f : 0.1f; int cor = Mth.hsv(0.22f + 0.1f * Mth.sin(tm * 6), 0.75f, 1); figura(x, y + 0.18f + Mth.sin(tm * 3) * 0.04f, z, r * 2, 0, Sprites.LUZ, cor, 200, true); figura(x, y + 0.18f + Mth.sin(tm * 3) * 0.04f, z, r, tm, Sprites.BRILHO, Mth.mix(cor, 0xFFFFFF, 0.5f), 255, true); return; }
            case Entity.PROJETIL: projetil((Projetil) e, x, y, z, tm); return;
            case Entity.BLOCO: { BlocoCaindo b = (BlocoCaindo) e; M.mover(M.ident(t), x, y + 0.5f, z); c.item(c.itens.bloco(Blocks.ALL[b.id], b.meta, false), t, 255); return; }
            case Entity.TNT: { TntEnt b = (TntEnt) e; float p = b.pavio - a, k = p < 10 ? 1 + (1 - p / 10) * (1 - p / 10) * 0.3f : 1; M.mover(M.ident(t), x, y + 0.5f, z); M.escala(t, k); c.claroItem = (int) (p / 5) % 2 == 0 ? 0.6f : 0; c.item(c.itens.bloco(Blocks.ALL[b.id], 0, false), t, 255); c.claroItem = 0; return; }
            case Entity.BOIA: { M.mover(M.ident(t), x, y + 0.1f, z); M.escala(t, 1 / 16f); s(t, 0, 0.8f, 0, 2.6f, 1.6f, 2.6f, 0xE03028, false); s(t, 0, -0.8f, 0, 2.4f, 1.6f, 2.4f, 0xF4F2EA, false); s(t, 0, 2, 0, 0.5f, 1.4f, 0.5f, 0x2A2C34, false); Entity d = c.cli.ents.get(((BoiaPesca) e).donoId); if (d != null) { float[] m = ponta(d); float ax = x, ay = y + 0.2f, az = z; for (int i = 1; i <= 10; i++) { float k = i / 10f, nx = Mth.lerp(x, m[0], k), ny = Mth.lerp(y + 0.2f, m[1], k * k * 0.5f + k * 0.5f), nz = Mth.lerp(z, m[2], k); fita(ax, ay, az, nx, ny, nz, 0.008f, Sprites.BRANCO, 0x20242C, 220, false); ax = nx; ay = ny; az = nz; } } return; }
            case Entity.RAIO: raio((RaioEnt) e, x, y, z); return;
            case Entity.BARCO: barco((Barco) e, x, y, z); return;
            case Entity.VEICULO: veiculo((com.triolevelup.sementerra.entity.Veiculo) e, x, y, z); return;
            case Entity.CARRINHO: carrinho((Carrinho) e, x, y, z); return;
            case Entity.FEITICO: feitico((Feitico) e, x, y, z); return;
            default: if (e instanceof Desenhavel) ((Desenhavel) e).desenhar(c, x, y, z, a);
        }
    }
    /** Entidades que sabem se desenhar (veículos montados pelo jogador). */
    interface Desenhavel { void desenhar(Criaturas c, float x, float y, float z, float alfa); }

    private final Modelo.Caixa cx = new Modelo.Caixa();
    /** Caixa lisa centrada no ponto. */
    void s(float[] m, float x, float y, float z, float l, float a, float p, int cor, boolean luz) { b(m, x, y, z, l, a, p, cor, cor, Corpo.SOLIDO, luz); }
    void b(float[] m, float x, float y, float z, float l, float a, float p, int cor, int corB, int pad, boolean luz) { cx.x0 = x - l / 2; cx.x1 = x + l / 2; cx.y0 = y - a / 2; cx.y1 = y + a / 2; cx.z0 = z - p / 2; cx.z1 = z + p / 2; cx.pad = pad; cx.u = 3; cx.v = 5; c.caixa(m, cx, cor, corB, 255, luz ? 255 : 0); }

    /** Ponta da vara ou da mão de quem segura. */
    private final float[] pt = new float[3];
    private float[] ponta(Entity d) { float a = c.alfa; Cena ce = c.cena(); if (d == c.eu && ce.visao == 0) { float f = 0.9f, r = 0.42f, s = 0.05f; pt[0] = -ce.trasX[0] * f + ce.dirX[0] * r + ce.cimaX[0] * s; pt[1] = -ce.trasX[1] * f + ce.dirX[1] * r + ce.cimaX[1] * s; pt[2] = -ce.trasX[2] * f + ce.dirX[2] * r + ce.cimaX[2] * s; return pt; } float yw = d.yaw * Mth.RAD; pt[0] = (float) (d.px + (d.x - d.px) * a - ce.cx) + Mth.sin(yw) * 0.9f + Mth.cos(yw) * 0.35f; pt[1] = (float) (d.py + (d.y - d.py) * a - ce.cy) + d.alt * 0.95f; pt[2] = (float) (d.pz + (d.z - d.pz) * a - ce.cz) - Mth.cos(yw) * 0.9f + Mth.sin(yw) * 0.35f; return pt; }

    private void projetil(Projetil p, float x, float y, float z, float tm) {
        float a = c.alfa, yw = p.pyaw + Mth.wrap(p.yaw - p.pyaw) * a, pt = Mth.lerp(p.ppitch, p.pitch, a); int q = p.qual; int[] EL = {0xFFFFFF, 0xFF7A20, 0x8AE0FF, 0x7AD84A, 0xFFF06A, 0xC07AFF, 0x3AC8D0, 0xFFE8A0}; int cor = p.cor != 0xFFFFFF && p.cor != 0 ? p.cor : EL[Math.floorMod(p.elem, EL.length)];
        switch (q) {
            case Projetil.FLECHA: case Projetil.FACA: case Projetil.TRIDENTE: { M.mover(M.ident(t), x, y + 0.12f, z); M.ry(t, -yw); M.rx(t, -pt); if (q == Projetil.FACA && !p.preso) M.rx(t, -tm * 900 % 360); M.ry(t, 90); M.rz(t, 45); float k = q == Projetil.TRIDENTE ? 1.2f : 0.62f; M.escala(t, k); ItemStack st = p.st != null ? p.st : ItemStack.of("flecha"); Itens3D.Malha m = c.itens.de(st); if (q == Projetil.FLECHA) { M.mover(t, -0.25f, -0.25f, 0); c.item(m, t, 255); M.mover(t, 0.25f, 0.25f, 0); M.rz(t, -45); M.rx(t, 90); M.rz(t, 45); M.mover(t, -0.25f, -0.25f, 0); } c.item(m, t, 255); return; }
            case Projetil.NEVE: case Projetil.OVO: case Projetil.PEROLA: case Projetil.OLHO: case Projetil.POCAO: { if (p.st == null) { figura(x, y + 0.12f, z, 0.16f, tm, Sprites.NEVE, 0xFFFFFF, 255, false); return; } M.mover(M.ident(t), x, y + 0.14f, z); M.ry(t, tm * 340 % 360); M.rx(t, tm * 210 % 360); M.escala(t, 0.42f); c.item(c.itens.de(p.st), t, 255); return; }
            case Projetil.ORBE: case Projetil.CUSPE: case Projetil.ESPORO: figura(x, y + 0.12f, z, 0.42f + Mth.sin(tm * 20) * 0.05f, 0, Sprites.LUZ, cor, 230, true); figura(x, y + 0.12f, z, 0.17f, tm * 5, q == Projetil.ORBE ? Sprites.MAGIA : Sprites.ESPORO, Mth.mix(cor, 0xFFFFFF, 0.6f), 255, true); return;
            case Projetil.FOGO: case Projetil.BOLA_FOGO: { float r = q == Projetil.BOLA_FOGO ? 0.6f : 0.26f; cor = p.elem == 0 ? 0xFF8A2A : cor; figura(x, y + r * 0.6f, z, r * 2.1f, 0, Sprites.LUZ, cor, 220, true); figura(x, y + r * 0.6f, z, r, tm * 4, Sprites.EXPLOSAO, Mth.mix(cor, 0xFFF0B0, 0.35f), 255, true); figura(x, y + r * 0.6f, z, r * 0.6f, -tm * 6, Sprites.CHAMA, 0xFFFFFF, 255, true); return; }
            case Projetil.LASER: { M.mover(M.ident(t), x, y + 0.12f, z); M.ry(t, -yw); M.rx(t, -pt); M.escala(t, 1 / 16f); s(t, 0, 0, 0, 0.9f, 0.9f, 20, Mth.mix(cor, 0xFFFFFF, 0.55f), true); figura(x, y + 0.12f, z, 0.3f, 0, Sprites.LUZ, cor, 160, true); return; }
            case Projetil.MISSIL: { M.mover(M.ident(t), x, y + 0.15f, z); M.ry(t, -yw); M.rx(t, -pt); M.rz(t, tm * 300 % 360); M.escala(t, 1 / 16f); s(t, 0, 0, 0, 3, 3, 9, 0x8A929E, false); s(t, 0, 0, -5.4f, 2, 2, 2.4f, 0xD03028, false); s(t, 0, 0, 4, 7, 0.6f, 2, 0x4A505A, false); s(t, 0, 0, 4, 0.6f, 7, 2, 0x4A505A, false); s(t, 0, 0, 5.2f, 1.8f, 1.8f, 1.6f, 0xFFB040, true); return; }
            case Projetil.FOGUETE: { M.mover(M.ident(t), x, y + 0.12f, z); M.escala(t, 1 / 16f); s(t, 0, 2, 0, 3, 7, 3, Mth.mix(cor, 0xB03028, 0.35f), false); s(t, 0, 6.5f, 0, 2, 2.2f, 2, 0xF8E0A0, false); s(t, 1.6f, -2, 0, 0.6f, 8, 0.6f, 0xC8A878, false); figura(x, y - 0.1f, z, 0.45f, tm * 7, Sprites.CHAMA, 0xFFFFFF, 255, true); figura(x, y - 0.1f, z, 1.1f, 0, Sprites.LUZ, 0xFFB050, 190, true); return; }
            case Projetil.TEIA: figura(x, y + 0.12f, z, 0.34f, tm * 6, Blocks.get("teia").tex[2], 0xFFFFFF, 255, false); return;
            case Projetil.PEDRA: { M.mover(M.ident(t), x, y + 0.3f, z); M.ry(t, tm * 200 % 360); M.rx(t, tm * 260 % 360); M.escala(t, 0.55f); c.item(c.itens.bloco(p.st != null && p.st.item.bloco != null ? p.st.item.bloco : Blocks.get("pedregulho"), 0, true), t, 255); return; }
            case Projetil.ENGRENAGEM: { M.mover(M.ident(t), x, y + 0.2f, z); M.ry(t, -yw); M.rx(t, 48); M.rz(t, tm * 720 % 360); M.escala(t, 0.8f); c.item(c.itens.de(p.st != null ? p.st : ItemStack.of("engrenagem_latao")), t, 255); return; }
            case Projetil.CRISTAL: { M.mover(M.ident(t), x, y + 0.12f, z); M.ry(t, -yw); M.rx(t, -pt); M.rz(t, tm * 400 % 360); M.escala(t, 1 / 16f); s(t, 0, 0, 0, 2.2f, 2.2f, 6, cor, true); s(t, 0, 0, -4, 1.2f, 1.2f, 3, Mth.mix(cor, 0xFFFFFF, 0.6f), true); return; }
            case Projetil.GANCHO: { M.mover(M.ident(t), x, y + 0.12f, z); M.ry(t, -yw); M.rx(t, -pt); M.escala(t, 1 / 16f); s(t, 0, 0, 0, 1, 1, 6, 0xA8ACB4, false); s(t, 0, 0, -3.4f, 4.4f, 0.9f, 0.9f, 0xC8CCD4, false); s(t, 0, 0, -3.4f, 0.9f, 4.4f, 0.9f, 0xC8CCD4, false); Entity d = c.cli.ents.get(p.autorId); if (d != null) { float[] m = ponta(d); fita(x, y + 0.12f, z, m[0], m[1] - 0.3f, m[2], 0.03f, Sprites.BRANCO, 0x8A8E96, 255, false); } return; }
            default: figura(x, y + 0.12f, z, 0.2f, tm, Sprites.MAGIA, cor, 255, true);
        }
    }

    private void raio(RaioEnt e, float x, float y, float z) {
        Rng r = new Rng(e.semente * 31L + e.idade / 2); if (e.idade > 7) return; c.cena().relampago = Math.max(c.cena().relampago, 0.9f); for (int k = 0; k < 3; k++) { float px = x, py = y, pz = z, qx = 0, qz = 0; float rr = k == 0 ? 0.09f : 0.045f; int n = k == 0 ? 14 : 8; for (int i = 0; i < n; i++) { qx += (r.nextFloat() - 0.5f) * 3.2f; qz += (r.nextFloat() - 0.5f) * 3.2f; float nx = x + qx, ny = y + (i + 1) * 5, nz = z + qz; fita(px, py, pz, nx, ny, nz, rr * 5, Sprites.LUZ, 0x9AC0FF, 120, true); fita(px, py, pz, nx, ny, nz, rr, Sprites.BRANCO, 0xF4F8FF, 255, true); px = nx; py = ny; pz = nz; } }
    }

    private void feitico(Feitico f, float x, float y, float z) {
        float vida = f.idade + c.alfa, k = Mth.clamp(vida / Math.max(1, f.dura), 0, 1); switch (f.qual) {
            case Feitico.NUVEM: { float r = f.raio * (1 - k * 0.3f); int n = Math.min(26, (int) (r * r * 3) + 4); for (int i = 0; i < n; i++) { float g = i * 2.39996f + c.t * 0.5f, q = Mth.sqrt((i + 0.5f) / n) * r; figura(x + Mth.cos(g) * q, y + 0.35f + Mth.sin(c.t * 1.7f + i) * 0.15f, z + Mth.sin(g) * q, 0.55f + 0.2f * Mth.sin(i * 1.3f + c.t), i + c.t * 0.4f, Sprites.FUMACA, f.cor, (int) (105 * (1 - k * 0.6f)), false); } return; }
            case Feitico.AVISO: { disco(x, y + 0.04f, z, f.raio, f.cor, 70); disco(x, y + 0.05f, z, f.raio * k, f.cor, 130); anel(x, y + 0.06f, z, f.raio, 0.12f, 0.02f, f.cor, 255); return; }
            case Feitico.ONDA: anel(x, y + 0.1f, z, f.raio * k, 0.5f, 0.7f * (1 - k) + 0.15f, f.cor, (int) (230 * (1 - k * 0.7f))); return;
            case Feitico.FEIXE: { float dx = (float) (f.tx - f.x), dy = (float) (f.ty - f.y), dz = (float) (f.tz - f.z), g = 0.16f + 0.05f * Mth.sin(c.t * 40), fd = Math.min(1, (f.dura - vida) / 6f); if (fd <= 0) return; fita(x, y, z, x + dx, y + dy, z + dz, g * 3.2f * fd, Sprites.LUZ, f.cor, 130, true); fita(x, y, z, x + dx, y + dy, z + dz, g * fd, Sprites.BRANCO, f.cor, 220, true); fita(x, y, z, x + dx, y + dy, z + dz, g * 0.45f * fd, Sprites.BRANCO, 0xFFFFFF, 255, true); figura(x + dx, y + dy, z + dz, 0.7f, c.t * 9, Sprites.EXPLOSAO, f.cor, 220, true); return; }
            default: { float q = vida - f.fim; if (q < 0) { disco(x, y + 0.03f, z, 0.6f, 0x3A2A2A, 110); return; } float s = q < 4 ? q / 4 : q > 16 ? Math.max(0, 1 - (q - 16) / 6) : 1, ab = q < 8 ? 1 - q / 8 : 0; M.mover(M.ident(t), x, y - 0.9f + s * 0.9f, z); M.ry(t, f.eid * 57 % 360); M.escala(t, 1 / 16f); for (int i = -1; i <= 1; i += 2) { M.copia(t, u); M.mover(u, 0, 0, i * 4); M.rx(u, i * -58 * ab); for (int d = -1; d <= 1; d++) { b(u, d * 3.2f, 5, 0, 2.2f, 10, 2, 0xE8E0D0, 0xB8AC90, Corpo.OSSO, false); b(u, d * 3.2f, 11.4f, i * -0.6f, 1.1f, 3, 1, 0xF8F4E8, 0xD8CCB0, Corpo.OSSO, false); } b(u, 0, 1, 0, 10, 3, 3.4f, 0xC8BCA0, 0x8A7E62, Corpo.OSSO, false); } }
        }
    }
    private void disco(float x, float y, float z, float r, int cor, int alfa) { int n = 20; for (int i = 0; i < n; i++) { float a = i * Mth.TAU / n, b = (i + 1) * Mth.TAU / n; quad(x, y, z, x, y, z, x + Mth.cos(a) * r, y, z + Mth.sin(a) * r, x + Mth.cos(b) * r, y, z + Mth.sin(b) * r, Sprites.BRANCO, 4, 4, 8, 8, cor, alfa, true); } }
    private void anel(float x, float y, float z, float r, float larg, float alt, int cor, int alfa) { int n = 28; for (int i = 0; i < n; i++) { float a = i * Mth.TAU / n, b = (i + 1) * Mth.TAU / n, r0 = Math.max(0, r - larg), ca = Mth.cos(a), sa = Mth.sin(a), cb = Mth.cos(b), sb = Mth.sin(b); quad(x + ca * r0, y, z + sa * r0, x + cb * r0, y, z + sb * r0, x + cb * r, y + alt, z + sb * r, x + ca * r, y + alt, z + sa * r, Sprites.BRANCO, 4, 4, 8, 8, cor, alfa, true); if (alt > 0.1f) quad(x + ca * r, y + alt, z + sa * r, x + cb * r, y + alt, z + sb * r, x + cb * (r + larg * 0.4f), y, z + sb * (r + larg * 0.4f), x + ca * (r + larg * 0.4f), y, z + sa * (r + larg * 0.4f), Sprites.BRANCO, 4, 4, 8, 8, Mth.mix(cor, 0xFFFFFF, 0.4f), alfa, true); } }

    // ------------------------------------------------------------------ veículos construídos
    /** Construção que anda: malha única, rodas que giram e viram, hélices e inclinação da carroceria. */
    private void veiculo(com.triolevelup.sementerra.entity.Veiculo v, float x, float y, float z) {
        float a = c.alfa, yw = v.pyaw + Mth.wrap(v.yaw - v.pyaw) * a, in = Mth.lerp(v.pIncl, v.incl, a), ro = Mth.lerp(v.pRol, v.rol, a), ds = Mth.lerp(v.pDesn, v.desn, a), rod = Mth.lerp(v.pRodado, v.rodado, a), vi = Mth.lerp(v.pVira, v.vira, a) * 28, he = Mth.lerp(v.pHelice, v.helice, a);
        for (com.triolevelup.sementerra.auto.Montagem.Peca p : v.rodas) { p.g = -rod / ((com.triolevelup.sementerra.auto.Veiculos.Roda) p.b).raio * Mth.DEG; p.vira = p.z < v.meioZ - 0.01f ? vi : 0; } for (com.triolevelup.sementerra.auto.Montagem.Peca p : v.helices) p.g = he;
        M.mover(M.ident(t), x, y + v.base + ds, z); M.ry(t, -yw); M.rx(t, in); M.rz(t, ro); c.cena().moveis.solta(v.q, t, v.ligado && v.comPiloto ? 96 : 0, x, y + v.base + ds, z);
    }

    // ------------------------------------------------------------------ barcos e carrinhos
    private void barco(Barco b, float x, float y, float z) {
        float yw = b.pyaw + Mth.wrap(b.yaw - b.pyaw) * c.alfa, bal = b.balanco > 0 ? Mth.sin(c.t * 24) * b.balanco * 0.9f : 0; M.mover(M.ident(t), x, y + Mth.sin(c.t * 1.6f + b.eid) * 0.025f, z); M.ry(t, -yw); M.rz(t, bal + Mth.sin(c.t * 1.1f + b.eid) * 1.6f); M.rx(t, Mth.sin(c.t * 1.3f) * 1.2f); M.escala(t, 1 / 16f); int m1 = 0x8A5A32, m2 = 0x6A4224, md = Corpo.MADEIRA;
        if (b.modelo == 0) {
            b(t, 0, 1.2f, 0, 12, 1.4f, 26, m1, m2, md, false); for (int q = -1; q <= 1; q += 2) { b(t, q * 6.8f, 4.4f, 0, 1.6f, 6, 25, m1, m2, md, false); b(t, q * 6.8f, 7.7f, 0, 2.1f, 0.9f, 25.4f, m2, m1, md, false); b(t, 0, 4.4f, q * 13.2f, 10, 6, 1.8f, m1, m2, md, false); b(t, 0, 5.4f, q * 15, 5, 5.6f, 2.4f, m2, m1, md, false); } b(t, 0, 5, 3.5f, 12, 1, 3.4f, m2, m1, md, false); b(t, 0, 5, -6, 12, 1, 3, m2, m1, md, false);
            for (int q = -1; q <= 1; q += 2) { M.copia(t, u); M.mover(u, q * 7.4f, 8.2f, -1); float r = b.remo * 1.6f + (q > 0 ? 0 : 0.4f); M.ry(u, Mth.cos(r) * 32); M.rz(u, q * (-24 + Mth.sin(r) * 14)); b(u, q * 8, 0, 0, 20, 1, 1, 0xB08850, 0x8A6438, md, false); b(u, q * 18.5f, 0, 0, 5, 0.7f, 3.6f, 0xC89A5A, 0x9A7040, md, false); }
        } else if (b.modelo == 1) {
            for (int i = 0; i < 6; i++) b(t, -8.4f + i * 3.4f, 1.6f, (i & 1) - 0.5f, 3.2f, 3.2f, 30, Mth.shade(0xA8804A, 0.92f + (i % 3) * 0.06f), 0x7A5830, md, false); for (int q = -1; q <= 1; q += 2) b(t, 0, 3.7f, q * 10, 21, 1.2f, 2, 0xC8A060, 0x8A6A3A, md, false); b(t, 0, 20, -1, 1.6f, 36, 1.6f, m2, m1, md, false); b(t, 0, 33.4f, -2, 20, 1.2f, 1.2f, m2, m1, md, false); b(t, 0, 11, -2, 20, 1.2f, 1.2f, m2, m1, md, false);
            for (int i = 0; i < 6; i++) { float s = Mth.sin(c.t * 2.2f + i * 0.7f) * 0.7f - 2.4f * Mth.sin((i + 0.5f) / 6 * Mth.PI); b(t, 0, 13.4f + i * 3.55f, -2.4f + s, 18, 3.7f, 0.6f, i % 2 == 0 ? 0xF4EAD0 : 0xE86A3A, 0xD8CCA8, Corpo.TECIDO, false); } s(t, 0, 38.6f, 1.6f + Mth.sin(c.t * 7) * 0.4f, 0.4f, 2.4f, 4.4f, 0x3AA84A, false);
        } else {
            int me = Corpo.METAL; b(t, 0, 1.4f, 0, 14, 2.4f, 28, 0xE8ECF0, 0x8A929E, me, false); for (int q = -1; q <= 1; q += 2) { b(t, q * 7.6f, 5, 1, 1.8f, 6, 28, 0xE8ECF0, 0x8A929E, me, false); s(t, q * 8.6f, 5.4f, 1, 0.4f, 1.6f, 27, 0xD03028, false); } b(t, 0, 5, 14.6f, 14, 6, 1.8f, 0xD8DCE2, 0x8A929E, me, false); b(t, 0, 5.4f, -14.4f, 11, 5.6f, 3, 0xE8ECF0, 0x8A929E, me, false); b(t, 0, 5.8f, -17, 6, 4.8f, 3, 0xE8ECF0, 0x8A929E, me, false); b(t, 0, 8.4f, -8.6f, 12, 1.2f, 4, 0x6A4224, 0x8A5A32, md, false); cx.modo = 0; M.copia(t, u); M.mover(u, 0, 9, -8.4f); M.rx(u, -24); vidro(u, 0, 3, 0, 11, 6, 0.4f, 0x9AD8F0); b(t, 0, 5.6f, 3.5f, 11, 1.8f, 4, 0x2A3A5A, 0x1A2434, Corpo.TECIDO, false); b(t, 0, 5.6f, -5, 11, 1.8f, 3.6f, 0x2A3A5A, 0x1A2434, Corpo.TECIDO, false);
            b(t, 0, 7.6f, 17.4f, 5, 7, 4.6f, 0x3A4048, 0xD03028, me, false); b(t, 0, 0, 17.8f, 1.6f, 9, 1.8f, 0x8A929E, 0x4A505A, me, false); M.copia(t, u); M.mover(u, 0, -3, 19.6f); M.rz(u, b.remo * 400 % 360); s(u, 0, 0, 0, 6, 1.2f, 0.6f, 0xC8A050, false); s(u, 0, 0, 0, 1.2f, 6, 0.6f, 0xC8A050, false);
        }
    }
    void vidro(float[] m, float x, float y, float z, float l, float a, float p, int cor) { cx.x0 = x - l / 2; cx.x1 = x + l / 2; cx.y0 = y - a / 2; cx.y1 = y + a / 2; cx.z0 = z - p / 2; cx.z1 = z + p / 2; cx.pad = Corpo.SOLIDO; cx.u = cx.v = 3; c.caixa(m, cx, cor, cor, 110, 0); }

    private void carrinho(Carrinho b, float x, float y, float z) {
        float yw = b.pyaw + Mth.wrap(b.yaw - b.pyaw) * c.alfa, pi = Mth.lerp(b.ppitch, b.pitch, c.alfa), bal = b.balanco > 0 ? Mth.sin(c.t * 24) * b.balanco * 0.9f : 0; M.mover(M.ident(t), x, y + 0.05f, z); M.ry(t, -yw); M.rx(t, -pi); M.rz(t, bal); M.escala(t, 1 / 16f); int me = Corpo.METAL, f1 = 0x7A828E, f2 = 0x4A505A; float roda = (float) (b.x + b.z) * 170 % 360;
        for (int q = -1; q <= 1; q += 2) for (int k = -1; k <= 1; k += 2) { M.copia(t, u); M.mover(u, q * 6.2f, 2, k * 5.4f); M.rx(u, roda); s(u, 0, 0, 0, 1.2f, 3.8f, 1.6f, 0x3A3E46, false); s(u, 0, 0, 0, 1.2f, 1.6f, 3.8f, 0x3A3E46, false); s(u, q * 0.3f, 0, 0, 1.2f, 1.8f, 1.8f, 0x9AA2AE, false); }
        if (b.modelo == 2) {
            b(t, 0, 4, 0, 11, 1.6f, 17, f2, f1, me, false); b(t, 0, 8.4f, -2.8f, 8, 7.6f, 10.6f, 0x2E6A4A, 0x1E4A34, me, false); s(t, 0, 8.4f, -6.4f, 8.4f, 8, 1, 0xE8B840, false); s(t, 0, 8.4f, -0.4f, 8.4f, 8, 1, 0xE8B840, false); s(t, 0, 8.6f, -8.4f, 3.4f, 3.4f, 0.8f, 0xFFF0A0, b.comb > 0); b(t, 0, 14.6f, -5.6f, 2.8f, 6, 2.8f, 0x2A2C34, 0x4A505A, me, false); s(t, 0, 17.8f, -5.6f, 4, 1.4f, 4, 0x3A3E46, false); s(t, 0, 13.2f, -1.4f, 2.4f, 2, 2.4f, 0xE8B840, false); b(t, 0, 10, 5.6f, 10.4f, 11, 6, 0xB8302A, 0x7A1E1E, me, false); b(t, 0, 16.4f, 5.4f, 12, 1.2f, 8, f2, f1, me, false); for (int q = -1; q <= 1; q += 2) s(t, q * 5.3f, 12, 5.4f, 0.3f, 3.6f, 3.4f, 0xFFE8A0, true); b(t, 0, 3.2f, -9.4f, 10, 3, 2, 0xC8A050, 0x8A6A30, me, false);
        } else {
            b(t, 0, 4, 0, 13, 1.4f, 17, f2, f1, me, false); for (int q = -1; q <= 1; q += 2) { b(t, q * 6.8f, 8.4f, 0, 1.4f, 8.6f, 17.4f, f1, f2, me, false); b(t, 0, 8.4f, q * 8.2f, 13, 8.6f, 1.4f, f1, f2, me, false); s(t, q * 6.8f, 12.8f, 0, 2, 0.9f, 18, 0x9AA2AE, false); s(t, 0, 12.8f, q * 8.2f, 14, 0.9f, 2, 0x9AA2AE, false); }
            if (b.modelo == 1) { b(t, 0, 9.4f, 0, 11.4f, 9, 14, 0xA8763E, 0x7A5228, Corpo.MADEIRA, false); b(t, 0, 15.4f, 0, 11.8f, 3.4f, 14.4f, 0xB8864A, 0x7A5228, Corpo.MADEIRA, false); s(t, 0, 14, -7.4f, 2, 3, 0.8f, 0xD8DCE2, false); }
        }
    }
}
