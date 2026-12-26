package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Quadros;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;

/** Mestre de obras: escreve em coordenadas locais (frente da construção = sul, z = d-1) e gira tudo para o lado certo. */
final class Mestre {
    static final int N = 2, S = 3, O = 4, L = 5;
    final Obra o; final int X, Y, Z, k, w, d; final Rng r;
    /** (X,Y,Z) = canto de menor x/z já girado; w×d = medidas locais. */
    Mestre(Obra o, int X, int Y, int Z, int k, int w, int d, Rng r) { this.o = o; this.X = X; this.Y = Y; this.Z = Z; this.k = k & 3; this.w = w; this.d = d; this.r = r; }

    int wx(int x, int z) { switch (k) { case 1: return X + d - 1 - z; case 2: return X + w - 1 - x; case 3: return X + z; default: return X + x; } }
    int wz(int x, int z) { switch (k) { case 1: return Z + x; case 2: return Z + d - 1 - z; case 3: return Z + w - 1 - x; default: return Z + z; } }
    static Block b(String k) { return Blocks.get(k); }

    void p(int x, int y, int z, Block b, int m) { o.set(wx(x, z), Y + y, wz(x, z), b.id, Giro.meta(b, m, k)); }
    void p(int x, int y, int z, Block b) { p(x, y, z, b, 0); }
    void p(int x, int y, int z, String k) { p(x, y, z, b(k), 0); }
    void p(int x, int y, int z, String k, int m) { p(x, y, z, b(k), m); }
    Block em(int x, int y, int z) { return o.bloco(wx(x, z), Y + y, wz(x, z)); }
    void ar(int x0, int y0, int z0, int x1, int y1, int z1) { cx(x0, y0, z0, x1, y1, z1, Blocks.AR, 0); }
    void cx(int x0, int y0, int z0, int x1, int y1, int z1, Block b, int m) { for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) p(x, y, z, b, m); }
    void cx(int x0, int y0, int z0, int x1, int y1, int z1, Block b) { cx(x0, y0, z0, x1, y1, z1, b, 0); }
    void cx(int x0, int y0, int z0, int x1, int y1, int z1, String b) { cx(x0, y0, z0, x1, y1, z1, b(b), 0); }
    /** Mistura de blocos (muros velhos). */
    void mx(int x0, int y0, int z0, int x1, int y1, int z1, Block... b) { for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) p(x, y, z, b[r.nextInt(b.length)], 0); }
    void paredes(int x0, int y0, int z0, int x1, int y1, int z1, Block b) { cx(x0, y0, z0, x1, y1, z0, b); cx(x0, y0, z1, x1, y1, z1, b); cx(x0, y0, z0 + 1, x0, y1, z1 - 1, b); cx(x1, y0, z0 + 1, x1, y1, z1 - 1, b); }
    void mparedes(int x0, int y0, int z0, int x1, int y1, int z1, Block... b) { mx(x0, y0, z0, x1, y1, z0, b); mx(x0, y0, z1, x1, y1, z1, b); mx(x0, y0, z0 + 1, x0, y1, z1 - 1, b); mx(x1, y0, z0 + 1, x1, y1, z1 - 1, b); }
    void quinas(int x0, int y0, int z0, int x1, int y1, int z1, Block b) { for (int y = y0; y <= y1; y++) { p(x0, y, z0, b); p(x1, y, z0, b); p(x0, y, z1, b); p(x1, y, z1, b); } }
    /** Fundação: desce até encontrar chão firme. */
    void base(int x0, int z0, int x1, int z1, int y, Block b) { for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) for (int q = y; q > y - 14; q--) { Block e = em(x, q, z); if (q < y && e.solido && e.cheio && e.vento == 0) break; p(x, q, z, b); } }
    /** Estacas só nos cantos e a cada 3 blocos. */
    void estacas(int x0, int z0, int x1, int z1, int y, Block b) { for (int z = z0; z <= z1; z++) for (int x = x0; x <= x1; x++) if ((x == x0 || x == x1 || (x - x0) % 4 == 0) && (z == z0 || z == z1 || (z - z0) % 4 == 0)) for (int q = y; q > y - 16; q--) { Block e = em(x, q, z); if (q < y && e.solido && e.cheio && e.vento == 0) break; p(x, q, z, b); } }

    /** Telhado de duas águas; cumeeira no eixo x (eixoX) ou z. As empenas são fechadas com parede. */
    void telhado(int x0, int z0, int x1, int z1, int y, boolean eixoX, Block esc, Block cheio, Block parede, boolean ingreme) {
        int a0 = eixoX ? z0 : x0, a1 = eixoX ? z1 : x1, l0 = eixoX ? x0 : z0, l1 = eixoX ? x1 : z1, passo = ingreme ? 2 : 1; int n = (a1 - a0) / 2;
        for (int i = 0; i <= n; i++) { int p = a0 + i, q = a1 - i, yy = y + i * passo; for (int l = l0; l <= l1; l++) { if (p == q) { tel(l, yy, p, eixoX, ingreme ? cheio : Blocks.get(lajeDe(cheio, esc)), 0); if (ingreme) tel(l, yy + 1, p, eixoX, Blocks.get(lajeDe(cheio, esc)), 0); } else { tel(l, yy, p, eixoX, esc, eixoX ? 0 : 3); tel(l, yy, q, eixoX, esc, eixoX ? 2 : 1); if (ingreme) { tel(l, yy + 1, p, eixoX, cheio, 0); tel(l, yy + 1, q, eixoX, cheio, 0); } } } if (parede != null) for (int s = p + 1; s < q; s++) for (int h = 0; h < passo; h++) { tel(l0 + 1, yy + h, s, eixoX, parede, 0); tel(l1 - 1, yy + h, s, eixoX, parede, 0); } }
    }
    private static String lajeDe(Block cheio, Block esc) { String k = esc.key.replace("_escada", "_laje"); return Blocks.achar(k) != null ? k : cheio.key; }
    private void tel(int l, int y, int a, boolean eixoX, Block b, int m) { if (eixoX) p(l, y, a, b, m); else p(a, y, l, b, m); }
    /** Telhado em pirâmide. */
    void piramide(int x0, int z0, int x1, int z1, int y, Block esc, Block cheio) { for (int i = 0; x0 + i <= x1 - i && z0 + i <= z1 - i; i++) { int a = x0 + i, b = x1 - i, c = z0 + i, e = z1 - i; if (a == b || c == e) { cx(a, y + i, c, b, y + i, e, cheio); break; } for (int x = a; x <= b; x++) { p(x, y + i, c, esc, 0); p(x, y + i, e, esc, 2); } for (int z = c; z <= e; z++) { p(a, y + i, z, esc, 3); p(b, y + i, z, esc, 1); } } }

    void porta(int x, int y, int z, int dir, Block b) { int h = Dir.h(dir); p(x, y, z, b, h); p(x, y + 1, z, b, h | 8); }
    void tocha(int x, int y, int z, int dir) { p(x, y, z, "tocha", dir); }
    void bau(int x, int y, int z, int dir, String saque) { p(x, y, z, "bau", dir); o.dados(wx(x, z), Y + y, wz(x, z), new Data().put("saque", saque).put("sem", r.nextLong())); }
    /** Placa com texto. modo: 0 em pé, 8 na parede, 16 pendurada; dir = para onde o texto olha; cor = corante ou -1. */
    void placa(int x, int y, int z, int dir, int modo, String madeira, int cor, String... l) { p(x, y, z, madeira + "_tabuleta", dir | modo); Data q = new Data(); for (int i = 0; i < l.length && i < 4; i++) if (!l[i].isEmpty()) q.put("l" + i, l[i]); if (cor >= 0) q.put("cor", cor); dados(x, y, z, q); }
    void dados(int x, int y, int z, Data q) { o.dados(wx(x, z), Y + y, wz(x, z), q); }
    void moldura(int x, int y, int z, int dir, String bloco, ItemStack s) { p(x, y, z, bloco, dir); Inv i = new Inv(1); i.set(0, s); Data q = new Data(); i.salvar(q, "i"); dados(x, y, z, q); }
    /** Suporte de armadura vestido. veste: botas, calça, peito, capacete, mão direita, mão esquerda (null = nada). */
    void suporte(int x, int y, int z, int dir, int pose, ItemStack... veste) { p(x, y, z, "suporte_armadura", dir); p(x, y + 1, z, "suporte_armadura", dir | 8); Inv i = new Inv(6); for (int j = 0; j < veste.length && j < 6; j++) i.set(j, veste[j]); Data q = new Data(); i.salvar(q, "i"); if (pose != 0) q.put("p", pose); dados(x, y, z, q); }
    /** Pendura uma obra; (x, y, z) = canto de cima à esquerda de quem olha. */
    void quadro(int x, int y, int z, int dir, Quadros.Obra b) { int e = Quadros.direita(dir); for (int l = 0; l < b.h; l++) for (int c = 0; c < b.w; c++) p(x + Dir.X[e] * c, y - l, z + Dir.Z[e] * c, b, dir | c << 3 | l << 5); }
    /** Uma obra ao acaso que caiba em lw × lh. */
    void quadro(int x, int y, int z, int dir, int lw, int lh) { int t = Quadros.TODAS.size(), i = r.nextInt(t); for (int n = 0; n < t; n++) { Quadros.Obra b = Quadros.TODAS.get((i + n) % t); if (b.w <= lw && b.h <= lh && (n > t / 2 || b.w * b.h * 2 >= lw * lh)) { quadro(x, y, z, dir, b); return; } } }
    void gerador(int x, int y, int z, String esp) { p(x, y, z, "spawner"); o.dados(wx(x, z), Y + y, wz(x, z), new Data().put("e", esp).put("t", 60)); }
    /** Cama com a cabeceira em (x,z) e os pés para o lado dado. */
    void cama(int x, int y, int z, int pes, String cor) { int h = Dir.h(Dir.opp(pes)); p(x, y, z, "cama_" + cor, h | 4); p(x + Dir.X[pes], y, z + Dir.Z[pes], "cama_" + cor, h); }
    void mob(String e, int x, int y, int z, Data d) { o.nascer(e, wx(x, z) + 0.5, Y + y, wz(x, z) + 0.5, d); }
    /** Criatura que nunca some (chefes, guardas, animais de curral). */
    void fixo(String e, int x, int y, int z, int raio) { mob(e, x, y, z, new Data().put("pers", true).put("cx", wx(x, z)).put("cy", Y + y).put("cz", wz(x, z)).put("cr", raio)); }
    void morador(String prof, int x, int y, int z, int raio) { Data ex = new Data().put("prof", prof).put("sem", r.nextLong()).put("nv", 1); mob("aldeao", x, y, z, new Data().put("pers", true).put("cx", wx(x, z)).put("cy", Y + y).put("cz", wz(x, z)).put("cr", raio).put("vis", r.nextLong() | 1).put("ex", ex)); }
    /** Disco ou anel horizontal. */
    void disco(float cx, float cz, int y, float ra, float ri, Block b) { for (int x = Mth.floor(cx - ra); x <= cx + ra + 1; x++) for (int z = Mth.floor(cz - ra); z <= cz + ra + 1; z++) { float q = Mth.sq(x - cx) + Mth.sq(z - cz); if (q <= ra * ra + 0.3f && q > ri * ri + (ri > 0 ? 0.3f : -1)) p(x, y, z, b); } }
    void discom(float cx, float cz, int y, float ra, float ri, Block... b) { for (int x = Mth.floor(cx - ra); x <= cx + ra + 1; x++) for (int z = Mth.floor(cz - ra); z <= cz + ra + 1; z++) { float q = Mth.sq(x - cx) + Mth.sq(z - cz); if (q <= ra * ra + 0.3f && q > ri * ri + (ri > 0 ? 0.3f : -1)) p(x, y, z, b[r.nextInt(b.length)]); } }
    void esfera(float cx, float cy, float cz, float ra, float ri, Block... b) { int R = Mth.ceil(ra); for (int y = -R; y <= R; y++) for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { float q = x * x + y * y + z * z; if (q <= ra * ra && q >= ri * ri) p(Math.round(cx) + x, Math.round(cy) + y, Math.round(cz) + z, b[b.length == 1 ? 0 : r.nextInt(b.length)]); } }
    void linha(float x0, float y0, float z0, float x1, float y1, float z1, Block b, int m) { float n = Math.max(1, Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0)))); for (int i = 0; i <= n; i++) { float t = i / n; p(Math.round(Mth.lerp(x0, x1, t)), Math.round(Mth.lerp(y0, y1, t)), Math.round(Mth.lerp(z0, z1, t)), b, m); } }
    /** Escada em caracol simples em volta de um poço 3×3 centrado em (cx,cz). */
    void caracol(int cx, int cz, int y0, int y1, Block deg, Block eixo) { int[] ax = {0, 1, 1, 1, 0, -1, -1, -1}, az = {-1, -1, 0, 1, 1, 1, 0, -1}; for (int y = y0; y <= y1; y++) { p(cx, y, cz, eixo); int i = (y - y0) & 7; for (int j = 0; j < 8; j++) if (j != i) p(cx + ax[j], y, cz + az[j], Blocks.AR); p(cx + ax[i], y, cz + az[i], deg); } }
}
