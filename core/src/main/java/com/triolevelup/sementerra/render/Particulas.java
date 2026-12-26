package com.triolevelup.sementerra.render;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.tex.Sprites;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;

/** Partículas do cliente: simuladas a 20 passos por segundo e desenhadas viradas para a câmera. */
public final class Particulas {
    private static final int MAX = 3200; public int n; public int limite = MAX; private final Rng r = new Rng(77);
    private final double[] x = new double[MAX], y = new double[MAX], z = new double[MAX], px = new double[MAX], py = new double[MAX], pz = new double[MAX]; private final float[] vx = new float[MAX], vy = new float[MAX], vz = new float[MAX], tam = new float[MAX], grav = new float[MAX], atr = new float[MAX], gira = new float[MAX], vg = new float[MAX], u = new float[MAX], v = new float[MAX], lu = new float[MAX];
    private final int[] vida = new int[MAX], total = new int[MAX], tile = new int[MAX], cor = new int[MAX]; private final byte[] modo = new byte[MAX];
    /** Modos: 1 acesa, 2 recorte de textura, 4 cresce, 8 sem colisão, 16 some aos poucos, 32 raio reto, 64 número, 128 encolhe. */
    private static final int ACESA = 1, PEDACO = 2, CRESCE = 4, LIVRE = 8, SOME = 16, /** Não encolhe com a distância. */ LONGE = 32, NUMERO = 64, ENCOLHE = 128;
    public ClientWorld w;

    private int nova(double X, double Y, double Z, double VX, double VY, double VZ, int t, int c, float s, int dura, float g, float a, int m) {
        if (n >= Math.min(MAX, limite)) { if (n == 0) return 0; int k = r.nextInt(n); copiar(--n, k); } int i = n++; x[i] = px[i] = X; y[i] = py[i] = Y; z[i] = pz[i] = Z; vx[i] = (float) VX; vy[i] = (float) VY; vz[i] = (float) VZ; tile[i] = t; cor[i] = c; tam[i] = s; vida[i] = total[i] = Math.max(1, dura); grav[i] = g; atr[i] = a; modo[i] = (byte) m; gira[i] = 0; vg[i] = 0; u[i] = v[i] = 0; lu[i] = (m & ACESA) != 0 ? 0 : luz(X, Y, Z); return i;
    }
    private void copiar(int a, int b) { x[b] = x[a]; y[b] = y[a]; z[b] = z[a]; px[b] = px[a]; py[b] = py[a]; pz[b] = pz[a]; vx[b] = vx[a]; vy[b] = vy[a]; vz[b] = vz[a]; tam[b] = tam[a]; grav[b] = grav[a]; atr[b] = atr[a]; gira[b] = gira[a]; vg[b] = vg[a]; u[b] = u[a]; v[b] = v[a]; lu[b] = lu[a]; vida[b] = vida[a]; total[b] = total[a]; tile[b] = tile[a]; cor[b] = cor[a]; modo[b] = modo[a]; }
    private float luz(double X, double Y, double Z) { return w == null ? Lote.cor(0, 0, 0, 255) : Criaturas.luz(w.luzCrua(Mth.floor(X), Mth.floor(Y), Mth.floor(Z))); }
    private double g() { return (r.nextFloat() - r.nextFloat()); }

    /** Pedido de efeito (do servidor ou do próprio cliente). */
    public void fx(int t, double X, double Y, double Z, int q, float e, float vel, int d) {
        if (w == null) return; int c = d & 0xFFFFFF; if (n > limite * 3 / 4) q = Math.max(1, q / 3);
        switch (t) {
            case Fxs.LASER: case Fxs.RAIO: if (q == 1 && (e != 0 || vel != 0 || d != 0) && t == Fxs.RAIO) { arco(X, Y, Z, X + e, Y + vel, Z + Float.intBitsToFloat(d), 0xBFE0FF); return; } if (t == Fxs.LASER) { arco(X, Y, Z, X + e, Y + vel, Z, 0xFF6040); return; } for (int i = 0; i < q; i++) { int k = nova(X + g() * e, Y + g() * e, Z + g() * e, g() * vel, g() * vel, g() * vel, Sprites.BRILHO, 0xBFE4FF, 0.07f + r.nextFloat() * 0.09f, 6 + r.nextInt(8), 0, 0.92f, ACESA | LIVRE); vg[k] = 1; } return;
            case Fxs.NUMERO: { int k = nova(X + g() * 0.3, Y, Z + g() * 0.3, g() * 0.03, 0.14, g() * 0.03, Sprites.DIGITOS, (d & 1 << 30) != 0 ? 0xFFC830 : 0xFFFFFF, (d & 1 << 30) != 0 ? 0.24f : 0.17f, 22, 0.012f, 0.95f, ACESA | LIVRE | NUMERO); u[k] = (d & ~(1 << 30)) / 10f; return; }
            case Fxs.ONDA: { int m = (int) (10 + e * 9); for (int i = 0; i < m; i++) { float a = i * Mth.TAU / m; double vv = 0.10 + e * 0.055; nova(X + Mth.cos(a) * 0.3, Y, Z + Mth.sin(a) * 0.3, Mth.cos(a) * vv, 0.01, Mth.sin(a) * vv, Sprites.MAGIA, c == 0 ? 0xFFFFFF : c, 0.13f, 13, 0, 0.9f, ACESA | LIVRE | SOME); } return; }
            case Fxs.FOGOS: fogos(X, Y, Z, d >>> 24 & 15, c); return;
            default:
        }
        for (int i = 0; i < q; i++) {
            double ax = X + g() * e, ay = Y + g() * e, az = Z + g() * e, bx = g() * vel, by = g() * vel, bz = g() * vel; int k; switch (t) {
                case Fxs.BLOCO: { int id = d & 0xFFFF; if (id <= 0 || id >= Blocks.total) return; Block b = Blocks.ALL[id]; int tl = b.face(d >> 16 & 255, r.nextInt(6)); int co = Itens3D.tinta(b); if (b.tinta == Block.T_GRAMA && r.nextFloat() < 0.6f && b.tex[0] != b.tex[1]) { tl = b.tex[0]; co = 0xFFFFFF; } k = nova(ax, ay, az, bx * 1.3, by + 0.08 + vel * 0.6, bz * 1.3, tl, co, 0.055f + r.nextFloat() * 0.06f, 12 + r.nextInt(22), 0.045f, 0.97f, PEDACO); u[k] = r.nextInt(13); v[k] = r.nextInt(13); break; }
                case Fxs.ITEM: { if (d < 0 || d >= Items.ALL.size()) return; Item it = Items.ALL.get(d); int ic = it.icone; if (ic < 0) ic = it.bloco == null ? 0 : it.bloco.tex[2]; k = nova(ax, ay, az, bx, by + 0.08, bz, ic, 0xFFFFFF, 0.05f + r.nextFloat() * 0.05f, 10 + r.nextInt(14), 0.045f, 0.97f, PEDACO); u[k] = 3 + r.nextInt(8); v[k] = 3 + r.nextInt(8); break; }
                case Fxs.FUMACA: { int gr = 60 + r.nextInt(70); k = nova(ax, ay, az, bx, by + 0.035, bz, Sprites.FUMACA, d > 0xFF ? c : gr << 16 | gr << 8 | gr, 0.10f + r.nextFloat() * 0.12f, 18 + r.nextInt(22), -0.0025f, 0.94f, LIVRE | CRESCE | SOME); gira[k] = r.nextFloat() * 6; vg[k] = (r.nextFloat() - 0.5f) * 0.1f; break; }
                case Fxs.VAPOR: k = nova(ax, ay, az, bx, by + 0.05, bz, Sprites.FUMACA, 0xF4F6F8, 0.12f + r.nextFloat() * 0.14f, 16 + r.nextInt(18), -0.003f, 0.93f, LIVRE | CRESCE | SOME); gira[k] = r.nextFloat() * 6; vg[k] = (r.nextFloat() - 0.5f) * 0.12f; break;
                case Fxs.POEIRA: k = nova(ax, ay, az, bx, by + 0.02, bz, Sprites.FUMACA, d == 0 ? 0xC8BCA4 : c, 0.09f + r.nextFloat() * 0.12f, 12 + r.nextInt(18), 0.001f, 0.9f, CRESCE | SOME); gira[k] = r.nextFloat() * 6; break;
                case Fxs.CHAMA: nova(ax, ay, az, bx, by + 0.015, bz, Sprites.CHAMA, 0xFFFFFF, 0.08f + r.nextFloat() * 0.06f, 12 + r.nextInt(16), -0.001f, 0.94f, ACESA | LIVRE | ENCOLHE); break;
                case Fxs.FAGULHA: nova(ax, ay, az, bx * 1.4, by * 1.4 + 0.05, bz * 1.4, Sprites.FAGULHA, d == 0 ? 0xFFD070 : c, 0.045f + r.nextFloat() * 0.04f, 10 + r.nextInt(16), 0.035f, 0.97f, ACESA | ENCOLHE); break;
                case Fxs.CORACAO: nova(ax, ay, az, bx, 0.05, bz, Sprites.CORACAO, 0xFFFFFF, 0.14f + r.nextFloat() * 0.05f, 18 + r.nextInt(8), -0.001f, 0.88f, ACESA | LIVRE); break;
                case Fxs.CRITICO: k = nova(ax, ay, az, bx * 2, by * 2 + 0.06, bz * 2, Sprites.CRITICO, 0xFFFFFF, 0.08f + r.nextFloat() * 0.05f, 10 + r.nextInt(8), 0.02f, 0.86f, ACESA | LIVRE); vg[k] = 0.2f; break;
                case Fxs.BOLHA: nova(ax, ay, az, bx * 0.4, 0.05 + r.nextFloat() * 0.04, bz * 0.4, Sprites.BOLHA, 0xFFFFFF, 0.04f + r.nextFloat() * 0.05f, 14 + r.nextInt(20), -0.002f, 0.92f, LIVRE); break;
                case Fxs.RESPINGO: nova(ax, ay, az, bx, by + 0.12 + r.nextFloat() * 0.08, bz, Sprites.RESPINGO, d == 0 ? 0xFFFFFF : c, 0.045f + r.nextFloat() * 0.04f, 10 + r.nextInt(12), 0.05f, 0.97f, 0); break;
                case Fxs.GOTA: nova(ax, ay, az, 0, 0, 0, Sprites.GOTA, d == 0 ? 0x5A9AF0 : c, 0.05f, 40, 0.03f, 0.98f, 0); break;
                case Fxs.PORTAL: { int pc = Mth.hsv(0.76f + r.nextFloat() * 0.08f, 0.7f, 0.5f + r.nextFloat() * 0.5f); nova(ax, ay, az, bx * 1.6, by * 1.6, bz * 1.6, Sprites.BRANCO, d == 0 ? pc : c, 0.03f + r.nextFloat() * 0.05f, 16 + r.nextInt(24), 0, 0.94f, ACESA | LIVRE | ENCOLHE); break; }
                case Fxs.MAGIA: k = nova(ax, ay, az, bx, by + 0.02, bz, Sprites.MAGIA, d == 0 ? 0xC080FF : c, 0.08f + r.nextFloat() * 0.07f, 14 + r.nextInt(18), -0.001f, 0.93f, ACESA | LIVRE | ENCOLHE); vg[k] = 0.06f; break;
                case Fxs.BRILHO: k = nova(ax, ay, az, bx * 0.5, by * 0.5 + 0.005, bz * 0.5, Sprites.BRILHO, d == 0 ? 0xFFFFFF : c, 0.07f + r.nextFloat() * 0.09f, 12 + r.nextInt(16), 0, 0.92f, ACESA | LIVRE | ENCOLHE); vg[k] = 0.04f; break;
                case Fxs.EXPLOSAO: k = nova(ax, ay, az, bx, by, bz, Sprites.EXPLOSAO, 0xFFFFFF, 0.5f + r.nextFloat() * 0.9f + e * 0.12f, 7 + r.nextInt(8), 0, 0.9f, ACESA | LIVRE | CRESCE | SOME); gira[k] = r.nextFloat() * 6; break;
                case Fxs.NOTA: nova(ax, ay, az, 0, 0.05, 0, Sprites.NOTA, Mth.hsv(0.33f - d / 24f, 0.8f, 1), 0.14f, 16, 0, 0.8f, ACESA | LIVRE); break;
                case Fxs.NEVE: nova(ax, ay, az, bx, by, bz, Sprites.NEVE, 0xFFFFFF, 0.035f + r.nextFloat() * 0.035f, 20 + r.nextInt(30), 0.006f, 0.95f, 0); break;
                case Fxs.ALMA: nova(ax, ay, az, bx, 0.04 + by, bz, Sprites.ALMA, 0xFFFFFF, 0.13f + r.nextFloat() * 0.06f, 22 + r.nextInt(18), -0.001f, 0.96f, ACESA | LIVRE | SOME); break;
                case Fxs.ESPORO: nova(ax, ay, az, bx * 0.5, by * 0.5, bz * 0.5, Sprites.ESPORO, d == 0 ? 0x8AFFC8 : c, 0.03f + r.nextFloat() * 0.03f, 50 + r.nextInt(70), -0.0002f, 0.985f, ACESA | LIVRE | SOME); break;
                case Fxs.SANGUE: nova(ax, ay, az, bx, by + 0.05, bz, Sprites.BRANCO, d == 0 ? 0xA01820 : c, 0.03f + r.nextFloat() * 0.04f, 14 + r.nextInt(14), 0.045f, 0.97f, 0); break;
                case Fxs.FELIZ: nova(ax, ay, az, bx * 0.3, 0.02, bz * 0.3, Sprites.FELIZ, 0xFFFFFF, 0.09f + r.nextFloat() * 0.05f, 14 + r.nextInt(12), -0.0005f, 0.94f, ACESA | LIVRE); break;
                case Fxs.BRAVO: nova(ax, ay, az, bx * 0.3, 0.03, bz * 0.3, Sprites.BRAVO, 0xFFFFFF, 0.16f, 16, 0, 0.9f, ACESA | LIVRE); break;
                case Fxs.FOLHA: k = nova(ax, ay, az, g() * 0.02, -0.01, g() * 0.02, Sprites.FOLHA, d == 0 ? 0x6AAA3A : c, 0.06f + r.nextFloat() * 0.04f, 70 + r.nextInt(50), 0.0022f, 0.97f, 0); vg[k] = (r.nextFloat() - 0.5f) * 0.2f; break;
                default: nova(ax, ay, az, bx, by, bz, Sprites.FAGULHA, 0xFFFFFF, 0.06f, 14, 0.01f, 0.95f, ACESA);
            }
        }
    }
    /** Onde está a câmera: os desenhos dos fogos abrem de frente para quem olha. */
    private double olhoX, olhoZ;
    private static final String[][] FIGURA = {{"...oo..........", "..mmmmm.........", ".mmemmmmmmmmm...", "nmmmmmmmmmmmmmm.", "nmmmmmmmmmmmmmmm", ".mmmmmmmmmmmmmmm", "....mmmmmmmmmmmm", "....mmmmmmmmmmm.", "....mm.mm..mm.mm", "....mm.mm..mm.mm", "aaaaaaaaaaaaaaaa"},
            {".gg.......gg.", "gggg.....gggg", "ggggg...ggggg", ".gggggvggggg.", "...gggvggg...", "......v......", "......v......", "..vvvvvvvvv..", "..vgvvgvvgv..", "..tvttvtttv..", "..ttttttttt..", "..ttottttot..", "..ttttttttt.."}};
    private static int tinta(char k) { switch (k) { case 'm': return 0xE09A50; case 'o': return 0xC87838; case 'e': return 0x70E0FF; case 'n': return 0xFFB070; case 'a': return 0x50A8FF; case 'g': return 0x80F050; case 'v': return 0x40C848; default: return 0xD89050; } }
    /** Uma faísca que para a (dx, dy, dz) blocos do centro. */
    private void faisca(double X, double Y, double Z, double dx, double dy, double dz, int cor, float s, int dura) { nova(X, Y, Z, dx * 0.14, dy * 0.14, dz * 0.14, Sprites.BRILHO, cor, s * 1.9f, dura * 5 / 4 + r.nextInt(12), 0.0035f, 0.9f, ACESA | LIVRE | SOME | LONGE); }
    private void esfera(double X, double Y, double Z, int m, double raio, int cor, boolean hue) { for (int i = 0; i < m; i++) { double h = 1 - 2 * (i + 0.5) / m, q = Math.sqrt(1 - h * h), a = i * 2.399963, k = raio * (0.94 + r.nextFloat() * 0.1); faisca(X, Y, Z, Math.cos(a) * q * k, h * k, Math.sin(a) * q * k, hue ? Mth.hsv((float) (0.5 + h * 0.46), 0.75f, 1) : cor, 0.24f, 34); } }
    /** Abre um dos desenhos de fogos de artifício. */
    private void fogos(double X, double Y, double Z, int f, int c) {
        double dx = X - olhoX, dz = Z - olhoZ, n0 = Math.max(0.01, Math.sqrt(dx * dx + dz * dz)), rx = -dz / n0, rz = dx / n0; int claro = Mth.mix(c, 0xFFFFFF, 0.6f), m = limite < MAX / 2 ? 2 : 1; nova(X, Y, Z, 0, 0, 0, Sprites.LUZ, claro, 9, 7, 0, 1, ACESA | LIVRE | SOME | LONGE);
        switch (f) {
            case 1: for (int i = 0; i < 100; i += m) { double t = i / 10.0, k = t - Math.floor(t), a0 = Math.floor(t) * Math.PI / 5, a1 = a0 + Math.PI / 5, r0 = (int) t % 2 == 0 ? 7.4 : 3, r1 = 10.4 - r0, u = Math.sin(a0) * r0 * (1 - k) + Math.sin(a1) * r1 * k, v = Math.cos(a0) * r0 * (1 - k) + Math.cos(a1) * r1 * k; faisca(X, Y, Z, rx * u, v, rz * u, c, 0.27f, 38); if (i % 2 == 0) faisca(X, Y, Z, rx * u * 0.5, v * 0.5, rz * u * 0.5, claro, 0.2f, 32); } break;
            case 2: esfera(X, Y, Z, 64 / m, 3.4, c, false); for (int i = 0; i < 90; i += m) { double a = i * Math.PI / 45, u = Math.cos(a) * 7.6, w = Math.sin(a) * 7.6; faisca(X, Y, Z, rx * u + dx / n0 * w, u * 0.34 + w * 0.16, rz * u + dz / n0 * w, 0xFFD070, 0.22f, 40); } break;
            case 3: for (int i = 0; i < 90; i += m) { double t = i * Math.PI / 45, s = Math.sin(t), u = 16 * s * s * s * 0.42, v = (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t)) * 0.42; faisca(X, Y, Z, rx * u, v, rz * u, 0xFF4878, 0.28f, 42); if (i % 2 == 0) faisca(X, Y, Z, rx * u * 0.55, v * 0.55, rz * u * 0.55, 0xFFA0C0, 0.22f, 36); } break;
            case 4: for (int i = 0; i < 110; i += m) { double a = r.nextFloat() * Math.PI * 2, h = r.nextFloat(), q = Math.sqrt(1 - h * h) * 0.46, k = 0.75 + r.nextFloat() * 0.4; nova(X, Y, Z, Math.cos(a) * q * k, h * 0.5 * k, Math.sin(a) * q * k, Sprites.BRILHO, i % 5 == 0 ? 0xFFF0C0 : 0xFFB84A, 0.27f, 60 + r.nextInt(40), 0.0075f, 0.955f, ACESA | LIVRE | SOME | LONGE); } break;
            case 5: case 7: { String[] g = FIGURA[f == 5 ? 0 : 1]; for (int j = 0; j < g.length; j++) for (int i = 0; i < g[j].length(); i++) { char k = g[j].charAt(i); if (k == '.' || m > 1 && (i + j & 1) == 0) continue; double u = (i - g[j].length() / 2.0 + 0.5) * 0.92, v = (g.length / 2.0 - j - 0.5) * 0.92; faisca(X, Y, Z, rx * u, v, rz * u, tinta(k), 0.29f, 46); } break; }
            case 6: esfera(X, Y, Z, 170 / m, 7.6, 0, true); break;
            default: esfera(X, Y, Z, 130 / m, 7.4, c, false); esfera(X, Y, Z, 40 / m, 3.6, Mth.hsv(r.nextFloat(), 0.6f, 1), false);
        }
    }
    /** Descarga elétrica entre dois pontos. */
    public void arco(double x0, double y0, double z0, double x1, double y1, double z1, int c) {
        double d = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0)); int m = Mth.clamp((int) (d * 9), 6, 160); double jx = 0, jy = 0, jz = 0; for (int i = 0; i <= m; i++) { double k = i / (double) m; if (i % 5 == 0) { jx += g() * 0.22; jy += g() * 0.22; jz += g() * 0.22; } double q = Math.sin(k * Math.PI); nova(Mth.lerp(x0, x1, k) + jx * q, Mth.lerp(y0, y1, k) + jy * q, Mth.lerp(z0, z1, k) + jz * q, 0, 0, 0, Sprites.BRANCO, i % 3 == 0 ? 0xFFFFFF : c, 0.045f, 5 + r.nextInt(4), 0, 1, ACESA | LIVRE | ENCOLHE); }
    }

    public void tick() {
        for (int i = 0; i < n; i++) {
            if (--vida[i] <= 0) { copiar(--n, i); i--; continue; } px[i] = x[i]; py[i] = y[i]; pz[i] = z[i]; vy[i] -= grav[i]; double ax = x[i] + vx[i], ay = y[i] + vy[i], az = z[i] + vz[i]; gira[i] += vg[i];
            if ((modo[i] & LIVRE) == 0) { if (solido(x[i], ay, z[i])) { vy[i] = 0; ay = y[i]; vx[i] *= 0.6f; vz[i] *= 0.6f; vg[i] = 0; } if (solido(ax, ay, z[i])) { vx[i] = 0; ax = x[i]; } if (solido(ax, ay, az)) { vz[i] = 0; az = z[i]; } if (tile[i] == Sprites.FOLHA && vy[i] != 0) { vx[i] += Mth.sin(vida[i] * 0.15f + i) * 0.002f; vz[i] += Mth.cos(vida[i] * 0.13f + i) * 0.002f; } }
            x[i] = ax; y[i] = ay; z[i] = az; vx[i] *= atr[i]; vy[i] *= atr[i]; vz[i] *= atr[i]; if ((modo[i] & ACESA) == 0 && (vida[i] & 3) == 0) lu[i] = luz(ax, ay, az);
        }
    }
    private boolean solido(double X, double Y, double Z) { Block b = w.bloco(Mth.floor(X), Mth.floor(Y), Mth.floor(Z)); return b.cheio && b.solido || b.solido && Y - Math.floor(Y) < 0.45 && b.shape != com.triolevelup.sementerra.block.Shapes.CRUZ; }

    /** Há fogos no céu? Eles vão numa passada só deles, sem névoa e somando luz. */ boolean longe;
    void desenhar(Cena c, Lote l, float a, boolean fogos) {
        if (!fogos) longe = false; olhoX = c.cx; olhoZ = c.cz; float[] D = c.dirX, C = c.cimaX; float k1 = 1 / 1024f, aceso = Lote.cor(0, 255), normal = Lote.cor(0, 0); for (int i = 0; i < n; i++) {
            if ((modo[i] & LONGE) != 0 != fogos) { longe |= !fogos; continue; }
            float X = (float) (px[i] + (x[i] - px[i]) * a - c.cx), Y = (float) (py[i] + (y[i] - py[i]) * a - c.cy), Z = (float) (pz[i] + (z[i] - pz[i]) * a - c.cz); if (X * -c.trasX[0] + Y * -c.trasX[1] + Z * -c.trasX[2] < 0.05f) continue; int m = modo[i] & 255; float q = (vida[i] - a) / total[i], s = tam[i]; if ((m & CRESCE) != 0) s *= 1 + (1 - q) * 1.4f; if ((m & LONGE) != 0) s *= Math.max(1, Mth.sqrt(X * X + Y * Y + Z * Z) / 38); if ((m & ENCOLHE) != 0) s *= Mth.clamp(q * 1.6f, 0, 1); int al = (m & SOME) != 0 ? (int) (Mth.clamp(q * 1.5f, 0, 1) * 235) : 255; float b = (m & ACESA) != 0 ? aceso : normal;
            if ((m & NUMERO) != 0) { numero(c, l, X, Y, Z, s, u[i], cor[i], q > 0.3f ? 255 : (int) (q / 0.3f * 255)); continue; }
            float gx = D[0] * s, gy = D[1] * s, gz = D[2] * s, hx = C[0] * s, hy = C[1] * s, hz = C[2] * s; if (gira[i] != 0) { float cg = Mth.cos(gira[i]), sg = Mth.sin(gira[i]), ex = gx * cg + hx * sg, ey = gy * cg + hy * sg, ez = gz * cg + hz * sg; hx = hx * cg - gx * sg; hy = hy * cg - gy * sg; hz = hz * cg - gz * sg; gx = ex; gy = ey; gz = ez; }
            float U = tile[i] % Tiles.SIDE / 64f, V = tile[i] / Tiles.SIDE / 64f, u0 = U, v0 = V, u1 = U + 16 * k1, v1 = V + 16 * k1; if ((m & PEDACO) != 0) { u0 = U + u[i] * k1; v0 = V + v[i] * k1; u1 = u0 + 3 * k1; v1 = v0 + 3 * k1; } float ca = Lote.cor(cor[i], al); l.reservar(1); l.vert(X - gx - hx, Y - gy - hy, Z - gz - hz, u0, v1, ca, b, lu[i]); l.vert(X + gx - hx, Y + gy - hy, Z + gz - hz, u1, v1, ca, b, lu[i]); l.vert(X + gx + hx, Y + gy + hy, Z + gz + hz, u1, v0, ca, b, lu[i]); l.vert(X - gx + hx, Y - gy + hy, Z - gz + hz, u0, v0, ca, b, lu[i]);
        }
    }
    /** Número de dano flutuando, com sombra. */
    private void numero(Cena c, Lote l, float X, float Y, float Z, float s, float valor, int cor, int al) {
        String t = Math.abs(valor - Math.round(valor)) < 0.05f ? String.valueOf(Math.round(valor)) : String.valueOf(Math.round(valor * 10) / 10f); float[] D = c.dirX, C = c.cimaX; float larg = t.length() * 4 * s / 5, k = 1 / 1024f, U = Sprites.DIGITOS % Tiles.SIDE / 64f, V = Sprites.DIGITOS / Tiles.SIDE / 64f, b = Lote.cor(0, 255); for (int p = 0; p < 2; p++) { float o = p == 0 ? s / 5 : 0, ca = Lote.cor(p == 0 ? Mth.shade(cor, 0.2f) : cor, al), tr = p == 0 ? 0.004f : 0; float dx = -larg / 2 + o; for (int i = 0; i < t.length(); i++) { char h = t.charAt(i); float w = 3 * s / 5, hh = s, y0 = -o; float u0, v0, u1, v1; if (h == '.') { u0 = U; v0 = V; u1 = U + k; v1 = V + k; w = s / 5; hh = s / 5; } else { int d = h - '0'; u0 = U + d % 5 * 3 * k; v0 = V + d / 5 * 6 * k; u1 = u0 + 3 * k; v1 = v0 + 5 * k; } l.reservar(1); float bx = X + c.trasX[0] * -tr, by = Y + c.trasX[1] * -tr, bz = Z + c.trasX[2] * -tr; l.vert(bx + D[0] * dx + C[0] * y0, by + D[1] * dx + C[1] * y0, bz + D[2] * dx + C[2] * y0, u0, v1, ca, b, 0); l.vert(bx + D[0] * (dx + w) + C[0] * y0, by + D[1] * (dx + w) + C[1] * y0, bz + D[2] * (dx + w) + C[2] * y0, u1, v1, ca, b, 0); l.vert(bx + D[0] * (dx + w) + C[0] * (y0 + hh), by + D[1] * (dx + w) + C[1] * (y0 + hh), bz + D[2] * (dx + w) + C[2] * (y0 + hh), u1, v0, ca, b, 0); l.vert(bx + D[0] * dx + C[0] * (y0 + hh), by + D[1] * dx + C[1] * (y0 + hh), bz + D[2] * dx + C[2] * (y0 + hh), u0, v0, ca, b, 0); dx += w + s / 5; } }
    }
    public void limpar() { n = 0; }
}
