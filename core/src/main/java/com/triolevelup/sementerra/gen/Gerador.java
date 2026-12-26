package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Noise;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Cria o terreno de uma dimensão. Tudo é função pura de (seed, posição): qualquer chunk pode ser refeito em qualquer ordem. */
public final class Gerador {
    /** Primeiro y sem água acima do nível do mar. */
    public static final int MAR = 72;
    public final Dimension dim; public final long seed;
    /** Tipos de relevo: 0 superfície, 1 abismo, 2 vazio, 3 crisália, 4 engrenária, 5 micélia, 6 oníria, 10+ semente. */
    final int tipo; final boolean ilhas, teto; final int mar; final int liq, rocha;
    final Noise nCont, nEros, nCris, nTemp, nUmid, nVar, nEsp, nRio, nMorro, nDet, a3, b3, c3, d3, nCav;
    public final Estruturas est;
    private final Decor decor;
    private final int[] faixas = new int[64];

    public Gerador(Dimension dim, long seed) {
        this.dim = dim; this.seed = seed; long s = Rng.hash(seed, dim.id * 7919L + 13);
        nCont = new Noise(s + 1); nEros = new Noise(s + 2); nCris = new Noise(s + 3); nTemp = new Noise(s + 4); nUmid = new Noise(s + 5); nVar = new Noise(s + 6); nEsp = new Noise(s + 7); nRio = new Noise(s + 8); nMorro = new Noise(s + 9); nDet = new Noise(s + 10); a3 = new Noise(s + 11); b3 = new Noise(s + 12); c3 = new Noise(s + 13); d3 = new Noise(s + 14); nCav = new Noise(s + 15);
        tipo = dim.id < Dimension.SEMENTE ? dim.id : 10 + dim.relevo; ilhas = tipo == 2 || tipo == 6 || tipo == 11; teto = tipo == 1 || tipo == 15;
        mar = tipo == 0 ? MAR : tipo == 1 ? 32 : tipo == 3 ? 66 : tipo == 4 ? 60 : tipo == 5 ? 68 : tipo == 15 ? 34 : ilhas ? 0 : 64;
        liq = Blocks.id(tipo == 1 ? "lava" : tipo >= 10 ? dim.liquido : "agua"); String[] pr = {"pedra", "rocha_ignea", "pedra_vazia", "cristalito", "latonita", "micelita", "sonholita"}; rocha = Blocks.id(tipo < 10 ? pr[tipo] : dim.pedra);
        Rng r = new Rng(s, 77); String[] tc = {"terracota", "terracota_laranja", "terracota_vermelho", "terracota_amarelo", "terracota_branco", "terracota_marrom", "terracota", "terracota_laranja"}; int k = 0; while (k < 64) { int id = Blocks.id(tc[r.nextInt(tc.length)]), n = 1 + r.nextInt(3); while (n-- > 0 && k < 64) faixas[k++] = id; }
        est = new Estruturas(this); decor = new Decor(this);
    }

    // ------------------------------------------------------------------ colunas
    /** Ficha de uma coluna do mapa. */
    public static final class Col { public float alt, amp, rio, tempe, umid; public int bioma; public float mesa; /** Terreno maciço logo abaixo (sem cavernas rasas nem ravinas). */ boolean firme; }

    private static final float[] CX = {-1.2f, -0.62f, -0.44f, -0.24f, -0.13f, -0.05f, 0.06f, 0.35f, 0.7f, 1.3f}, CY = {30, 37, 50, 60, 68.5f, 72.6f, 75.5f, 81, 87, 92};
    private static float curva(float v) { if (v <= CX[0]) return CY[0]; for (int i = 1; i < CX.length; i++) if (v < CX[i]) return Mth.lerp(CY[i - 1], CY[i], (v - CX[i - 1]) / (CX[i] - CX[i - 1])); return CY[CY.length - 1]; }

    /** Altura e bioma sem considerar construções. */
    void crua(int x, int z, Col o) {
        o.amp = 0; o.rio = 0; o.mesa = 0; o.tempe = o.umid = 0.5f;
        if (tipo == 0) { superficie(x, z, o); return; }
        float a = nTemp.get(x / 260.0, z / 260.0) + nDet.get(x / 40.0, z / 40.0) * 0.08f, b = nUmid.get(x / 260.0, z / 260.0) + nDet.get(x / 40.0 + 50, z / 40.0) * 0.08f, m;
        int q = (a > 0 ? 1 : 0) + (b > 0 ? 2 : 0);
        switch (tipo) {
            case 1: o.alt = 60; o.bioma = a > 0.16f ? 41 : a < -0.16f ? 42 : b > 0.1f ? 43 : b < -0.2f ? 44 : 40; return;
            case 2: { double d = Math.sqrt((double) x * x + (double) z * z); o.bioma = d < 420 ? 50 : a > 0.1f ? 52 : a < -0.18f ? 53 : 51; o.alt = 64; return; }
            case 3: m = nCris.ridge(x / 260.0, z / 260.0, 3); o.alt = 72 + nMorro.fbm(x / 170.0, z / 170.0, 3) * 26 + m * m * m * 52 + nDet.get(x / 26.0, z / 26.0) * 1.6f; o.amp = 3 + m * 9; o.bioma = 60 + q; return;
            case 4: { float h = nMorro.fbm(x / 210.0, z / 210.0, 3) * 46 + 10; float p = q == 3 ? 7 : 5, f = h / p, i = Mth.floor(f); h = (i + Mth.smooth(0.72f, 1f, f - i)) * p; float cn = Math.abs(nRio.get(x / 230.0, z / 230.0)); o.alt = 70 + h - Mth.smooth(0.07f, 0.03f, cn) * Math.min(34, h + 16); o.bioma = 70 + q; o.amp = 0; return; }
            case 5: o.alt = 74 + nMorro.fbm(x / 140.0, z / 140.0, 4) * 32 + nDet.get(x / 22.0, z / 22.0) * 1.5f; o.amp = 6 * Mth.smooth(-0.1f, 0.5f, nEros.get(x / 180.0, z / 180.0)); o.bioma = 80 + q; if (q == 2) o.alt = Mth.lerp(o.alt, 67.5f + nDet.get(x / 14.0, z / 14.0) * 2.2f, Mth.smooth(0, 0.2f, Math.min(b, -a))); return;
            case 6: o.alt = 80; o.bioma = 90 + q; return;
            case 10: o.alt = 74 + nMorro.fbm(x / 190.0, z / 190.0, 4) * 44; o.amp = 5; break;
            case 12: m = nMorro.get(x / 46.0, z / 46.0) + nDet.get(x / 17.0, z / 17.0) * 0.25f; o.alt = 63 + nEros.fbm(x / 160.0, z / 160.0, 2) * 12 + Mth.smooth(0.2f, 0.34f, m) * (52 + nCris.get(x / 60.0, z / 60.0) * 34); o.amp = 4; break;
            case 13: { float h = nMorro.fbm(x / 230.0, z / 230.0, 3) * 70 + 14, f = h / 9, i = Mth.floor(f); o.alt = 66 + (i + Mth.smooth(0.6f, 1, f - i)) * 9; break; }
            case 14: m = Math.abs(nRio.fbm(x / 260.0, z / 260.0, 2)); o.alt = 104 + nMorro.fbm(x / 170.0, z / 170.0, 3) * 24 - Mth.smooth(0.13f, 0.04f, m) * 52; o.amp = 6; break;
            case 16: m = nCris.get(x / 38.0, z / 38.0); o.alt = 60 + nMorro.fbm(x / 130.0, z / 130.0, 3) * 30 + (m > 0.52f ? (m - 0.52f) * 330 : 0); break;
            default: o.alt = 70;
        }
        float c = nTemp.get(x / 300.0, z / 300.0); o.bioma = 200 + (c > 0.24f ? 4 : q);
    }

    private void superficie(int x, int z, Col o) {
        float c = nCont.fbm(x / 1250.0, z / 1250.0, 4) * 1.75f + 0.2f, e = nEros.fbm(x / 820.0, z / 820.0, 3) * 1.7f, t = Mth.clamp(0.52f + nTemp.fbm(x / 980.0, z / 980.0, 3) * 1.25f, 0, 1), u = Mth.clamp(0.5f + nUmid.fbm(x / 760.0, z / 760.0, 3) * 1.25f, 0, 1);
        float v = nVar.get(x / 380.0, z / 380.0), s = nEsp.get(x / 640.0, z / 640.0), dt = nDet.get(x / 24.0, z / 24.0), mo = nMorro.fbm(x / 150.0, z / 150.0, 3);
        t += dt * 0.012f; u += dt * 0.012f; v += dt * 0.03f; float dentro = Mth.smooth(-0.1f, 0.12f, c);
        float h = curva(c), m = Mth.smooth(0.04f, 0.4f, c) * Mth.smooth(-0.02f, -0.5f, e), cr = 1 - Math.min(1, Math.abs(nCris.fbm(x / 430.0, z / 430.0, 4)) * 2.6f);
        float ondula = dentro * (1 - m) * (4 + 13 * Mth.smooth(-0.3f, 0.45f, e * -1 + 0.2f)); h += mo * ondula + dt * (0.8f + dentro * 0.7f);
        h += m * (16 + cr * cr * 104 + mo * 22);
        // terras alagadas ficam rentes à água
        float alag = Mth.smooth(0.7f, 0.82f, u) * Mth.smooth(0.42f, 0.52f, t) * (1 - m) * dentro * Mth.smooth(-0.05f, 0.08f, v); h = Mth.lerp(h, MAR - 0.7f + dt * 1.7f + mo * 1.2f, alag * 0.96f);
        // mesas em degraus
        float me = Mth.smooth(0.72f, 0.8f, t) * Mth.smooth(0.27f, 0.2f, u) * Mth.smooth(0.02f, 0.14f, v) * dentro; if (me > 0) { float p = nCris.fbm(x / 130.0 + 90, z / 130.0, 3) * 74 + 12 * mo, f = Math.max(0, p) / 13, i = Mth.floor(f), alto = MAR + 6 + (i + Mth.smooth(0.55f, 0.95f, f - i)) * 13; h = Mth.lerp(h, alto, me); }
        // vulcões: terra negra com cones
        float vu = Mth.smooth(0.46f, 0.54f, s) * dentro * Mth.smooth(0.4f, 0.5f, t); if (vu > 0) { float cone = Math.max(0, nCris.get(x / 105.0 + 400, z / 105.0) - 0.05f) * 1.7f, alto = MAR + 9 + mo * 9 + cone * 82; if (cone > 0.72f) alto -= (cone - 0.72f) * 270; h = Mth.lerp(h, alto, vu); }
        // ilhas de cogumelos no meio do mar
        float co = Mth.smooth(-0.42f, -0.56f, c) * Mth.smooth(0.3f, 0.44f, s); if (co > 0) h = Mth.lerp(h, MAR + 4 + mo * 14, co);
        // rios
        float rv = Math.abs(nRio.fbm(x / 640.0, z / 640.0, 2)), lar = 0.013f + Math.max(0, h - 80) * 0.0001f, ri = Mth.smooth(lar + 0.045f, lar, rv) * Mth.smooth(-0.13f, 0.0f, c) * (1 - vu) * (1 - me * 0.9f); if (ri > 0 && h > 65.5f) h = Mth.lerp(h, 65.5f + dt * 1.2f, ri * ri * (3 - 2 * ri));
        o.alt = h; o.rio = ri; o.tempe = t; o.umid = u; o.amp = m * 13 * Mth.smooth(0.9f, 0.5f, ri) + (m < 0.1f && v > 0.35f && dentro > 0.9f ? (v - 0.35f) * 26 : 0) * (1 - alag) * (1 - ri); o.mesa = me;
        o.bioma = bioma(h, c, e, t, u, v, s, m, ri, me, vu, co, alag);
    }

    private static int bioma(float h, float c, float e, float t, float u, float v, float s, float m, float ri, float me, float vu, float co, float alag) {
        if (co > 0.35f && h > 70) return Biome.COGUMELOS;
        if (h < 70.6f && ri < 0.5f && alag < 0.4f || h < 66 && ri < 0.3f) { if (t < 0.2f) return Biome.OCEANO_GELADO; if (h < 47) return Biome.OCEANO_FUNDO; return t > 0.6f && h > 54 ? Biome.RECIFE : Biome.OCEANO; }
        if (ri > 0.72f && h < 72.5f && alag < 0.5f) return t < 0.2f ? Biome.RIO_GELADO : Biome.RIO;
        if (h < 75f && c < 0.015f && ri < 0.6f) { if (t > 0.6f && u > 0.7f) return Biome.MANGUE; if (e < -0.35f) return Biome.COSTA_ROCHOSA; return t < 0.2f ? Biome.PRAIA_NEVADA : Biome.PRAIA; }
        if (vu > 0.5f) return Biome.VULCAO; if (me > 0.5f) return Biome.MESA;
        if (m > 0.25f && h > 116) return t < 0.62f || h > 150 ? Biome.PICOS : Biome.MONTANHA; if (m > 0.35f && h > 96) return v > 0.12f && t > 0.2f ? Biome.CAMPINA : Biome.MONTANHA;
        if (t < 0.2f) return u < 0.42f ? Biome.TUNDRA : Biome.TAIGA_NEVADA;
        if (t < 0.38f) { if (u < 0.3f) return v > 0 ? Biome.CAMPINA : Biome.PLANICIE; if (u < 0.5f) return v > 0 ? Biome.ARAUCARIAS : Biome.TAIGA; return v > 0.2f ? Biome.ARAUCARIAS : Biome.TAIGA; }
        if (t < 0.58f) { if (u < 0.32f) return v > 0.08f ? Biome.LAVANDA : Biome.PLANICIE; if (u < 0.48f) return v > 0.22f ? Biome.CEREJEIRAS : v < -0.18f ? Biome.BETULAS : Biome.PLANICIE; if (u < 0.66f) return v > 0.16f ? Biome.CEREJEIRAS : v < -0.2f ? Biome.BETULAS : Biome.FLORESTA; return alag > 0.4f ? Biome.PANTANO : v < -0.1f ? Biome.FLORESTA_ESCURA : Biome.FLORESTA; }
        if (t < 0.74f) { if (u < 0.3f) return v > 0 ? Biome.CAATINGA : Biome.SAVANA; if (u < 0.46f) return v > 0.05f ? Biome.CERRADO : Biome.PLANICIE; if (u < 0.66f) return v > 0 ? Biome.IPES : Biome.FLORESTA; return alag > 0.4f ? Biome.PANTANAL : v < -0.14f ? Biome.SELVA : Biome.IPES; }
        if (u < 0.3f) return Biome.DESERTO; if (u < 0.44f) return v > 0 ? Biome.CAATINGA : Biome.SAVANA; if (u < 0.6f) return v > 0 ? Biome.CERRADO : Biome.SAVANA; return alag > 0.4f ? Biome.PANTANAL : v > -0.16f ? Biome.SELVA : Biome.BAMBUZAL;
    }

    /** Altura final (com o terreno acomodado em volta das vilas). */
    public int altura(int x, int z) { Col c = new Col(); crua(x, z, c); est.acomodar(x, z, c); return Mth.floor(c.alt); }
    public int biomaEm(int x, int z) { Col c = new Col(); crua(x, z, c); return c.bioma; }
    /** Bioma pronto para uso, inclusive os de dimensões-semente. */
    public Biome biomaDe(int id) { return id >= 200 && dim.biomas != null ? dim.biomas[Math.min(4, id - 200)] : Biome.ALL[id]; }

    // ------------------------------------------------------------------ etapa 1: terreno cru
    private final LinkedHashMap<Long, Bruto> cache = new LinkedHashMap<Long, Bruto>(256, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<Long, Bruto> e) { return size() > guardados; } };
    /** Quantos chunks crus ficam na memória. */
    int guardados = 220;
    Bruto bruto(int cx, int cz) {
        long k = Mth.chunkKey(cx, cz); synchronized (cache) { Bruto b = cache.get(k); if (b != null) return b; }
        Bruto b = new Bruto(cx, cz); if (ilhas) ilhas(b); else if (teto) caverna(b); else relevo(b); topos(b); minerios(b); synchronized (cache) { cache.put(k, b); } return b;
    }
    int idCru(int x, int y, int z) { return bruto(x >> 4, z >> 4).id(x, y, z); }

    private static final int NX = 5;
    /** Amostra um ruído 3D numa grade 4×4×4 (barato) para ser interpolado depois. */
    private static void grade(float[] g, Noise n, int bx, int bz, int ny, double ex, double ey, int oit) { for (int i = 0, z = 0; z < NX; z++) for (int x = 0; x < NX; x++) for (int y = 0; y < ny; y++) g[i++] = oit == 1 ? n.get((bx + x * 4) / ex, y * 4 / ey, (bz + z * 4) / ex) : n.fbm((bx + x * 4) / ex, y * 4 / ey, (bz + z * 4) / ex, oit); }
    /** Coluna interpolada: preenche v[y] para y em 0..(ny-1)*4. */
    private static void coluna(float[] g, int ny, int lx, int lz, float[] v) {
        int gx = lx >> 2, gz = lz >> 2; float fx = (lx & 3) / 4f, fz = (lz & 3) / 4f; int a = (gz * NX + gx) * ny, b = a + ny, c = a + NX * ny, d = c + ny; float ant = 0;
        for (int y = 0; y < ny; y++) { float p = g[a + y] + (g[b + y] - g[a + y]) * fx, q = g[c + y] + (g[d + y] - g[c + y]) * fx, w = p + (q - p) * fz; if (y > 0) { int k = (y - 1) * 4; float s = (w - ant) / 4; v[k] = ant; v[k + 1] = ant + s; v[k + 2] = ant + s * 2; v[k + 3] = ant + s * 3; } ant = w; } v[(ny - 1) * 4] = ant;
    }

    private void relevo(Bruto b) {
        int bx = b.cx << 4, bz = b.cz << 4; Col[] cs = new Col[256]; float mx = 0, ampM = 0; List<Estruturas.Plano> pl = est.planos(b.cx, b.cz);
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) { Col c = new Col(); crua(bx + x, bz + z, c); if (!pl.isEmpty()) est.acomodar(pl, bx + x, bz + z, c); cs[z << 4 | x] = c; b.bioma[z << 4 | x] = (byte) c.bioma; mx = Math.max(mx, c.alt + c.amp); ampM = Math.max(ampM, c.amp); }
        int topo = Math.min(250, Math.max(mar, Mth.ceil(mx) + 2)), ny = (topo >> 2) + 2; float[] gA = new float[25 * ny], gB = new float[25 * ny], gC = new float[25 * ny], gD = ampM > 0.01f ? new float[25 * ny] : null; int nv = (ny - 1) * 4 + 1; float[] A = new float[nv], B = new float[nv], C = new float[nv], D = new float[nv];
        grade(gA, a3, bx, bz, ny, 92, 46, 2); grade(gB, b3, bx, bz, ny, 74, 44, 1); grade(gC, c3, bx, bz, ny, 74, 44, 1); if (gD != null) grade(gD, d3, bx, bz, ny, 34, 26, 2);
        int ped = rocha, fundo = tipo == 0 ? Blocks.ARDOSIA.id : rocha, lava = tipo == 0 || tipo == 4 || tipo >= 10 ? Blocks.LAVA.id : liq, ba = Blocks.ROCHA_MAE.id; Rng rb = new Rng(seed, b.cx, b.cz, 5);
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            Col c = cs[z << 4 | x]; int X = bx + x, Z = bz + z, al = Mth.floor(c.alt), lim = Math.min(nv - 1, Mth.ceil(c.alt + c.amp)); coluna(gA, ny, x, z, A); coluna(gB, ny, x, z, B); coluna(gC, ny, x, z, C); if (gD != null) coluna(gD, ny, x, z, D);
            Biome bi = biomaDe(c.bioma); boolean molhado = c.alt < mar + 5 || c.firme; int tetoCav = molhado ? al - 8 : 300; int trans = 22 + (int) (nDet.get(X / 30.0, Z / 30.0) * 7); float rav = tipo == 0 && !molhado ? Math.abs(nCav.get(X / 170.0, Z / 170.0)) : 1; boolean ravina = rav < 0.012f && nCav.get(X / 300.0 + 77, Z / 300.0) > 0.22f; int pisoRav = ravina ? (int) (26 + rav / 0.012f * 22) : 0;
            int prof = -1, camada = 3 + (rb.nextInt(3) == 0 ? 1 : 0) + (int) Math.max(0, nDet.get(X / 12.0, Z / 12.0) * 2); boolean ceu = true;
            for (int y = Math.max(lim, mar - 1); y >= 0; y--) {
                float d = c.alt - y + (gD != null && c.amp > 0 ? D[Math.min(y, nv - 1)] * c.amp * 1.6f : 0); boolean sol = y <= lim && d > 0;
                if (sol && y < tetoCav && y > 0) { // cavernas
                    float raso = Mth.smooth(al - 26, al, y), q = A[y]; float ch = 0.33f + raso * 0.3f - Mth.smooth(70, 14, y) * 0.07f; if (q > ch) sol = false; else { float w = 0.0072f - raso * 0.0042f; if (B[y] * B[y] + C[y] * C[y] < w) sol = false; } if (ravina && y > pisoRav && y < al + 3) sol = false;
                }
                if (y == 0 || y < 4 && rb.nextInt(y + 1) == 0) { b.set(x, y, z, ba); prof = 9; continue; }
                if (!sol) { if (prof < 0 && ceu && y < mar && d <= 0) b.set(x, y, z, liq); else if (y <= 9) b.set(x, y, z, lava); if (prof >= 0 && ceu) { ceu = d > -1 && y > al - 14; if (ceu) prof = -1; } continue; }
                int id = y < trans ? fundo : ped;
                if (ceu || prof >= 0 && prof < camada) { if (prof < 0) prof = 0; else prof++; if (prof <= camada) id = superficieDe(bi, c, prof, y, y < mar - 1 || prof == 0 && y == mar - 1 && b.id(x, y + 1, z) == liq, X, Z, id); else if (c.mesa > 0.5f && y > 62) id = faixas[y + (int) (nDet.get(X / 60.0, Z / 60.0) * 3) & 63]; if (prof > camada) ceu = false; }
                else if (c.mesa > 0.5f && y > 62) id = faixas[y + (int) (nDet.get(X / 60.0, Z / 60.0) * 3) & 63];
                b.set(x, y, z, id);
            }
        }
        if (tipo == 0) cavernasVivas(b, cs);
    }

    private final int ID_ARENITO = Blocks.id("arenito"), ID_ARENITO_V = Blocks.id("arenito_vermelho"), ID_BASALTO = Blocks.id("basalto"), ID_CASC = Blocks.CASCALHO.id;
    int superficieDe(Biome bi, Col c, int prof, int y, boolean sub, int X, int Z, int pedra) {
        if (sub) return prof == 0 || prof < 3 ? (bi.fundo.id == Blocks.GRAMA.id ? Blocks.TERRA.id : prof == 0 && nDet.get(X / 18.0, Z / 18.0) > 0.45f && tipo == 0 ? Blocks.ARGILA.id : bi.fundo.id) : pedra;
        if (tipo == 0) {
            if (c.alt > 128 && bi.id != Biome.PICOS && bi.id != Biome.MESA && nDet.get(X / 9.0, Z / 9.0) > -0.1f) return pedra; if (bi.id == Biome.PICOS) return prof < 3 ? (nDet.get(X / 13.0, Z / 13.0) > 0.42f ? pedra : Blocks.NEVE.id) : pedra;
            if (bi.id == Biome.MONTANHA && nMorro.get(X / 34.0, Z / 34.0) > 0.22f) return nDet.get(X / 11.0, Z / 11.0) > 0.35f ? ID_CASC : pedra; if (bi.id == Biome.COSTA_ROCHOSA) return nDet.get(X / 12.0, Z / 12.0) > 0.3f ? ID_CASC : pedra;
            if (bi.id == Biome.VULCAO && nDet.get(X / 15.0, Z / 15.0) > 0.2f) return ID_BASALTO; if (bi.id == Biome.DESERTO && prof > 3) return ID_ARENITO; if ((bi.id == Biome.PRAIA) && prof > 2) return ID_ARENITO;
            if (bi.id == Biome.MESA) return prof == 0 && y < 84 ? bi.topo.id : prof == 0 && nDet.get(X / 14.0, Z / 14.0) > 0.25f ? Blocks.id("terra_grossa") : faixas[y + (int) (nDet.get(X / 60.0, Z / 60.0) * 3) & 63];
            if ((bi.id == Biome.TAIGA || bi.id == Biome.ARAUCARIAS || bi.id == Biome.BAMBUZAL) && prof == 0 && nMorro.get(X / 26.0, Z / 26.0) > 0.28f) return Blocks.PODZOL.id;
        }
        return prof == 0 ? bi.topo.id : bi.meio.id;
    }

    // cavernas com vida própria: musgo, espeleotemas, gelo, cristais e lume
    private void cavernasVivas(Bruto b, Col[] cs) {
        int bx = b.cx << 4, bz = b.cz << 4; float q = nCav.get((bx + 8) / 210.0, (bz + 8) / 210.0), s = nCav.get((bx + 8) / 210.0 + 300, (bz + 8) / 210.0); int bioma = q > 0.3f ? 1 : q < -0.34f ? 2 : s > 0.36f ? 3 : s < -0.36f ? 4 : cs[136].tempe < 0.2f ? 5 : 0; if (bioma == 0) return;
        Rng r = new Rng(seed, b.cx, b.cz, 91); int musgo = Blocks.MUSGO.id, tap = Blocks.id("tapete_musgo"), cal = Blocks.id("calcita"), trav = Blocks.id("travertino"), gc = Blocks.id("gelo_compacto"), cip = Blocks.id("cipo_lume"), lum = Blocks.id("relva_micelia"), cg = Blocks.id("cogulume_ciano"), cg2 = Blocks.id("cogulume_magenta"), sam = Blocks.id("samambaia"), bro = Blocks.id(new String[]{"broto_azul", "broto_violeta", "broto_rosa", "broto_verde"}[r.nextInt(4)]), cri = Blocks.id(new String[]{"cristal_azul", "cristal_violeta", "cristal_rosa", "cristal_verde"}[r.nextInt(4)]), mur = Blocks.id("calcita_muro"), esp = Blocks.id("esporoduto");
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            int lim = Math.min(66, (int) cs[z << 4 | x].alt - 8); for (int y = 11; y < lim; y++) {
                int id = b.id(x, y, z); if (id != 0) continue; int em = b.id(x, y - 1, z), ac = b.id(x, y + 1, z); boolean chao = em == Blocks.PEDRA.id || em == Blocks.ARDOSIA.id, tt = ac == Blocks.PEDRA.id || ac == Blocks.ARDOSIA.id; if (!chao && !tt) continue;
                switch (bioma) {
                    case 1: if (chao && r.nextInt(5) > 0) { b.set(x, y - 1, z, musgo); int k = r.nextInt(16); if (k < 4) b.set(x, y, z, tap); else if (k < 6) b.set(x, y, z, sam); } if (tt) { if (r.nextInt(4) > 0) b.set(x, y + 1, z, musgo); if (r.nextInt(9) == 0) { int n = 1 + r.nextInt(5); for (int i = 0; i < n && b.id(x, y - i, z) == 0; i++) b.set(x, y - i, z, cip); } } break;
                    case 2: if (chao) { b.set(x, y - 1, z, r.nextInt(3) == 0 ? trav : cal); if (r.nextInt(12) == 0) { int n = 1 + r.nextInt(4); for (int i = 0; i < n && b.id(x, y + i, z) == 0; i++) b.set(x, y + i, z, mur); } } if (tt) { b.set(x, y + 1, z, cal); if (r.nextInt(9) == 0) { int n = 1 + r.nextInt(6); for (int i = 0; i < n && b.id(x, y - i, z) == 0; i++) b.set(x, y - i, z, mur); } } break;
                    case 3: if (chao) { if (r.nextInt(3) > 0) b.set(x, y - 1, z, cal); int k = r.nextInt(26); if (k == 0) { b.set(x, y - 1, z, cri); b.set(x, y, z, bro); } else if (k < 3) b.set(x, y, z, bro); } if (tt && r.nextInt(18) == 0) { b.set(x, y + 1, z, cri); } break;
                    case 4: if (chao) { if (r.nextInt(6) > 0) b.set(x, y - 1, z, lum); int k = r.nextInt(34); if (k == 0) b.set(x, y, z, cg); else if (k == 1) b.set(x, y, z, cg2); else if (k == 2) b.set(x, y, z, esp); } if (tt && r.nextInt(14) == 0) { int n = 1 + r.nextInt(4); for (int i = 0; i < n && b.id(x, y - i, z) == 0; i++) b.set(x, y - i, z, cip); } break;
                    default: if (chao) b.set(x, y - 1, z, r.nextInt(4) == 0 ? Blocks.id("gelo_azul") : gc); if (tt && r.nextInt(3) > 0) b.set(x, y + 1, z, gc);
                }
            }
        }
    }

    /** Dimensões fechadas: salões entre chão e teto. */
    private void caverna(Bruto b) {
        int bx = b.cx << 4, bz = b.cz << 4, H = tipo == 1 ? 128 : 144, ny = H / 4 + 1; float[] g = new float[25 * ny], g2 = new float[25 * ny], V = new float[H + 1], W = new float[H + 1]; grade(g, a3, bx, bz, ny, 88, 38, 3); grade(g2, b3, bx, bz, ny, 36, 24, 1); int ba = Blocks.ROCHA_MAE.id; Rng r = new Rng(seed, b.cx, b.cz, 6); Col c = new Col();
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            int X = bx + x, Z = bz + z; crua(X, Z, c); b.bioma[z << 4 | x] = (byte) c.bioma; Biome bi = biomaDe(c.bioma); coluna(g, ny, x, z, V); coluna(g2, ny, x, z, W); float pil = nCris.get(X / 60.0, Z / 60.0); int prof = -1;
            for (int y = H - 1; y >= 0; y--) {
                if (y == 0 || y == H - 1 || y < 4 && r.nextInt(y + 1) == 0 || y > H - 5 && r.nextInt(H - y) == 0) { b.set(x, y, z, ba); prof = 9; continue; }
                float borda = Mth.smooth(14, 2, y) + Mth.smooth(H - 26, H - 6, y) * 1.1f, meio = Mth.smooth(mar - 6, mar + 6, y) * 0.12f, d = V[y] * 1.25f + W[y] * 0.2f + borda - 0.02f - meio + (pil > 0.5f ? (pil - 0.5f) * 1.4f : 0) + (y < mar ? 0.08f : 0);
                if (d < 0) { if (y < mar) b.set(x, y, z, liq); prof = -1; continue; } prof++; int id = rocha; boolean ar = prof < 3 && b.id(x, y + 1 + prof, z) == 0; if (prof == 0 && y >= mar - 1) id = ar ? bi.topo.id : rocha; else if (prof < 3 && y >= mar - 2) id = bi.meio.id; else if (prof == 0) id = y > mar - 5 ? Blocks.id("magma") : rocha; if (id == Blocks.id("magma") && r.nextInt(3) > 0) id = rocha; b.set(x, y, z, id);
            }
        }
    }

    /** Ilhas soltas no ar. */
    private void ilhas(Bruto b) {
        int bx = b.cx << 4, bz = b.cz << 4; Col c = new Col(); int nuv = tipo == 6 ? Blocks.id("nuvem") : 0; int[] fx = new int[8];
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            int X = bx + x, Z = bz + z; crua(X, Z, c); b.bioma[z << 4 | x] = (byte) c.bioma; Biome bi = biomaDe(c.bioma); ilha(X, Z, fx); for (int y = fx[6]; y <= fx[7]; y++) b.set(x, y, z, nuv); for (int k = 0; k < 3; k++) if (fx[k * 2 + 1] >= fx[k * 2]) coluna(b, x, z, fx[k * 2], fx[k * 2 + 1], bi, k);
        }
    }
    /** Faixas ocupadas numa coluna das dimensões de ilhas: três andares de ilha e o mar de nuvens, cada um com {base, topo} (vazio = topo menor que a base). */
    void ilha(int X, int Z, int[] fx) {
        boolean on = tipo == 6, vz = tipo == 2; for (int k = 0; k < 4; k++) { fx[k * 2] = 0; fx[k * 2 + 1] = -1; } double dist = Math.sqrt((double) X * X + (double) Z * Z); float det = nDet.get(X / 20.0, Z / 20.0), det2 = nDet.get(X / 8.0, Z / 8.0);
        if (vz && dist < 420) { float q = 1 - (float) dist / (104 + nMorro.get(X / 40.0, Z / 40.0) * 18); if (q > 0) { fx[0] = 40 - (int) (Mth.sqrt(q) * 34 + det * 5); fx[1] = 60 + (int) (Math.min(1, q * 3) * 3 + det); } return; }
        if (on) { float cam = nEros.fbm(X / 70.0, Z / 70.0, 3); if (cam > -0.22f) { fx[6] = 28 - (int) (Math.max(0, cam) * 8); fx[7] = 34 + (int) (cam * 13); } }
        for (int k = 0; k < 3; k++) {
            Noise n = k == 0 ? nCont : k == 1 ? nEros : nEsp; double es = vz ? k == 0 ? 120 : 64 : k == 0 ? 150 : 80; float m = n.fbm(X / es + k * 97, Z / es, 3) * 1.5f - (vz ? k == 0 ? 0.12f : 0.34f : k == 0 ? -0.06f : 0.34f); if (vz) m = Math.min(m, (float) (dist - 560) / 200); if (m <= 0) continue; m = Math.min(1, m * 1.7f);
            int base = (vz ? BASE_VAZIO : BASE_SONHO)[k] + (int) (nMorro.get(X / 240.0 + k * 9, Z / 240.0) * 10); fx[k * 2 + 1] = base + (int) (m * (k == 0 ? 13 : 7) + nMorro.fbm(X / 60.0, Z / 60.0, 2) * 7 * m + det * 1.2f); fx[k * 2] = base - 2 - (int) (Mth.sqrt(m) * m * (k == 0 ? 46 : 26) * (1 + det2 * 0.35f) + det * 3);
        }
    }
    private static final int[] BASE_VAZIO = {62, 98, 38}, BASE_SONHO = {78, 128, 52};
    private void coluna(Bruto b, int x, int z, int y0, int y1, Biome bi, int k) { for (int y = Math.max(1, y0); y <= y1 && y < 250; y++) b.set(x, y, z, y == y1 ? bi.topo.id : y > y1 - 4 ? bi.meio.id : rocha); }

    private void topos(Bruto b) { for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) { int y = teto ? 90 : 255; for (; y >= 0; y--) { short[] s = b.sec[y >> 4]; if (s == null) { y &= ~15; continue; } int id = s[(y & 15) << 8 | z << 4 | x]; if (id != 0 && Blocks.ALL[id].solido) break; } b.alt[z << 4 | x] = (short) y; } }

    // ------------------------------------------------------------------ minérios e bolsões
    private void minerios(Bruto b) {
        Rng r = new Rng(seed, b.cx, b.cz, 1717); int pe = Blocks.PEDRA.id, ar = Blocks.ARDOSIA.id;
        if (tipo == 0) { String[] bol = {"granito", "diorito", "andesito", "tufo", "calcario", "gnaisse", "xisto", "marmore", "terra", "cascalho", "quartzito", "argila"}; int q = b.cx * 31 + b.cz; for (int i = 0; i < 9; i++) { String k = bol[i < 5 ? r.nextInt(6) : r.nextInt(bol.length)]; veio(b, r, Blocks.id(k), 26 + r.nextInt(30), 6, k.equals("xisto") || k.equals("gnaisse") ? 40 : 110, pe, k.equals("tufo") ? ar : pe); } if (r.nextInt(9) == 0) veio(b, r, Blocks.id("lunarito"), 24, 4, 30, ar, ar); if (r.nextInt(14) == 0) veio(b, r, Blocks.id("jade"), 14, 8, 50, pe, ar); }
        if (tipo == 1) for (int i = 0; i < 5; i++) veio(b, r, i < 2 ? Blocks.id("rocha_negra") : i == 2 ? Blocks.id("basalto") : i == 3 ? Blocks.id("magma") : ID_CASC, 30, 8, 116, rocha, rocha);
        for (Blocks.Minerio m : Blocks.MINERIOS) {
            int host = Blocks.id(m.host); boolean aqui = tipo >= 10 ? m.host.equals("pedra") : m.host.equals("pedra") ? tipo == 0 : host == rocha || Blocks.ALL[host].key.equals("rocha_ignea") && tipo == 1; if (!aqui) continue; int id = Blocks.id("minerio_" + m.key), fu = Blocks.achar("minerio_fundo_" + m.key) != null ? Blocks.id("minerio_fundo_" + m.key) : id; float n = m.veios; if (tipo >= 10) { long h = Rng.hash(dim.numero, m.key.hashCode()) & 7; if (h > 3) continue; n = h == 0 ? n * 2.5f + 1 : n; host = rocha; }
            int q = (int) n + (r.nextFloat() < n - (int) n ? 1 : 0); for (int i = 0; i < q; i++) { int y = (m.yMin + r.nextInt(Math.max(1, m.yMax - m.yMin)) + m.yMin + r.nextInt(Math.max(1, m.yMax - m.yMin))) / 2; veioEm(b, r, id, fu, m.tam, r.nextInt(16), y, r.nextInt(16), tipo == 0 ? pe : host, tipo == 0 ? ar : host); }
        }
    }
    private static void veio(Bruto b, Rng r, int id, int tam, int y0, int y1, int h1, int h2) { veioEm(b, r, id, id, tam, r.nextInt(16), y0 + r.nextInt(y1 - y0), r.nextInt(16), h1, h2); }
    private static void veioEm(Bruto b, Rng r, int id, int fundo, int tam, int x, int y, int z, int h1, int h2) {
        if (tam <= 6) { for (int i = 0; i < tam; i++) { troca(b, x, y, z, id, fundo, h1, h2); int d = r.nextInt(6); x += com.triolevelup.sementerra.util.Dir.X[d]; y += com.triolevelup.sementerra.util.Dir.Y[d]; z += com.triolevelup.sementerra.util.Dir.Z[d]; } return; }
        float a = r.nextFloat() * Mth.PI, l = tam / 9f, x0 = x - Mth.cos(a) * l, x1 = x + Mth.cos(a) * l, z0 = z - Mth.sin(a) * l, z1 = z + Mth.sin(a) * l, y0 = y + r.range(-2, 2), y1 = y + r.range(-2, 2); int n = Math.max(4, tam / 2);
        for (int i = 0; i <= n; i++) { float t = i / (float) n, cx = Mth.lerp(x0, x1, t), cy = Mth.lerp(y0, y1, t), cz = Mth.lerp(z0, z1, t), ra = (Mth.sin(t * Mth.PI) + 1) * tam / 30f + 0.45f; int R = Mth.ceil(ra); for (int dy = -R; dy <= R; dy++) for (int dz = -R; dz <= R; dz++) for (int dx = -R; dx <= R; dx++) { float X = Math.round(cx) + dx - cx, Y = Math.round(cy) + dy - cy, Z = Math.round(cz) + dz - cz; if (X * X + Y * Y + Z * Z <= ra * ra) troca(b, Math.round(cx) + dx, Math.round(cy) + dy, Math.round(cz) + dz, id, fundo, h1, h2); } }
    }
    private static void troca(Bruto b, int x, int y, int z, int id, int fundo, int h1, int h2) { if (x < 0 || z < 0 || x > 15 || z > 15 || y < 1 || y > 250) return; int v = b.id(x, y, z); if (v == h1) b.set(x, y, z, id); else if (v == h2) b.set(x, y, z, fundo); }

    // ------------------------------------------------------------------ etapa 2: chunk pronto
    /** Obra limitada ao chunk em construção; fora dele enxerga só o terreno cru. */
    private final class NoChunk extends Obra {
        final Chunk c; NoChunk(Chunk c) { this.c = c; }
        boolean fora(int x, int z) { return x >> 4 != c.cx || z >> 4 != c.cz; }
        @Override public int id(int x, int y, int z) { return fora(x, z) ? idCru(x, y, z) : c.id(x, y, z); }
        @Override public int meta(int x, int y, int z) { return fora(x, z) ? 0 : c.meta(x, y, z); }
        @Override public void set(int x, int y, int z, int id, int meta) { if (!fora(x, z)) c.set(x, y, z, id, meta); }
        @Override public boolean toca(int x0, int z0, int x1, int z1) { return x1 >= c.cx << 4 && x0 <= (c.cx << 4) + 15 && z1 >= c.cz << 4 && z0 <= (c.cz << 4) + 15; }
        @Override public void dados(int x, int y, int z, Data d) { if (fora(x, z)) return; d.put("x", x).put("y", y).put("z", z); for (int i = c.beDados.size() - 1; i >= 0; i--) { Data o = c.beDados.get(i); if (o.i("x") == x && o.i("y") == y && o.i("z") == z) c.beDados.remove(i); } c.beDados.add(d); }
        @Override public void nascer(String e, double x, double y, double z, Data d) { if (fora(Mth.floor(x), Mth.floor(z))) return; if (d == null) d = new Data(); d.put("esp", e).put("x", x).put("y", y).put("z", z); if (!d.has("vida") ) { com.triolevelup.sementerra.entity.Species s = com.triolevelup.sementerra.entity.Species.achar(e); if (s != null) d.put("vida", (float) s.vida).put("vmax", (float) s.vida); } c.nascer.add(d); }
    }

    public Chunk gerar(int cx, int cz) {
        Chunk c = new Chunk(cx, cz); c.ceuPadrao = dim.temCeu; Bruto b = bruto(cx, cz); System.arraycopy(b.bioma, 0, c.bioma, 0, 256);
        for (int s = 0; s < 16; s++) if (b.sec[s] != null) { com.triolevelup.sementerra.world.Section n = c.novaSecao(s); System.arraycopy(b.sec[s], 0, n.id, 0, 4096); n.recontar(); }
        NoChunk o = new NoChunk(c); List<Estrutura> es = est.noChunk(cx, cz); for (Estrutura e : es) if (e.antes) e.fazer(o, this);
        for (int dz = -1; dz <= 1; dz++) for (int dx = -1; dx <= 1; dx++) decor.grandes(o, bruto(cx + dx, cz + dz), new Rng(seed, cx + dx, cz + dz, 2024));
        for (Estrutura e : es) if (!e.antes) e.fazer(o, this);
        decor.pequenos(o, c, b, new Rng(seed, cx, cz, 4048), es); c.recalcTopos(); if (tipo == 0 || tipo >= 10) frio(c); return c;
    }

    /** Neve no chão e gelo na água dos biomas frios. */
    private void frio(Chunk c) {
        int nv = Blocks.NEVE_CAMADA.id; for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            Biome b = biomaDe(c.bioma[z << 4 | x] & 255); int y = c.topo[z << 4 | x]; if (y <= 0 || y > 250) continue; int X = (c.cx << 4) + x, Z = (c.cz << 4) + z; boolean fr = b.chuva == Biome.NEVE || tipo == 0 && y > 132 + nDet.get(X / 16.0, Z / 16.0) * 9; if (!fr) continue;
            Block e = Blocks.ALL[c.id(x, y - 1, z)]; if (e == Blocks.AGUA && c.meta(x, y - 1, z) == 0) { if (b.id != Biome.OCEANO_GELADO || nDet.get(X / 14.0, Z / 14.0) > -0.25f) c.set(x, y - 1, z, Blocks.GELO.id, 0); continue; } if (e.liquido || c.id(x, y, z) != 0 && !Blocks.ALL[c.id(x, y, z)].substituivel) continue; if (e.cheio && e.solido || e.vento == Block.V_FOLHA) { c.set(x, y, z, nv, 0); c.topo[z << 4 | x] = (short) (e.vento == Block.V_FOLHA ? y : y); }
        }
    }

    /** Ponto de nascimento: terra firme perto da origem, de preferência perto de uma vila. */
    public int[] nascimento() {
        if (tipo == 2) return new int[]{0, topoLivre(0, 0), 0}; if (tipo != 0) { for (int r = 0; r < 60; r++) for (int k = 0; k < 8; k++) { int x = (int) (Mth.cos(k * 0.785f) * r * 9), z = (int) (Mth.sin(k * 0.785f) * r * 9), y = topoLivre(x, z); if (y > mar && y > 5) return new int[]{x, y, z}; } return new int[]{0, 80, 0}; }
        if (seed == Parques.SEMENTE) return Parques.entrada(); int[] v = est.localizar("vila", 0, 0); if (v != null && Math.abs(v[0]) < 1600 && Math.abs(v[1]) < 1600) for (int k = 0; k < 24; k++) { float a = k * 2.4f, d = 74 + k * 5; int x = v[0] + (int) (Mth.cos(a) * d), z = v[1] + (int) (Mth.sin(a) * d); Col c = new Col(); crua(x, z, c); int y = topoLivre(x, z); if (c.alt > MAR + 1 && c.rio < 0.2f && y >= c.alt - 2 && y < 110) return new int[]{x, y, z}; }
        for (int r = 0; r < 200; r++) for (int k = 0; k < 8; k++) { int x = (int) (Mth.cos(k * 0.785f) * r * 24), z = (int) (Mth.sin(k * 0.785f) * r * 24); Col c = new Col(); crua(x, z, c); if (c.alt > MAR + 1 && c.alt < 100 && c.rio < 0.2f) return new int[]{x, topoLivre(x, z), z}; } return new int[]{0, 100, 0};
    }
    /** Terra firme mais próxima de um lugar escolhido no mapa da semente. */
    public int[] nascerPerto(int x, int z) {
        Col c = new Col(); for (int r = 0; r < 48; r++) for (int k = 0; k < (r == 0 ? 1 : 12); k++) { float a = k * 0.5236f + r; int X = x + (int) (Mth.cos(a) * r * 8), Z = z + (int) (Mth.sin(a) * r * 8); crua(X, Z, c); if (c.alt <= MAR + 1 || c.rio >= 0.2f) continue; int y = topoLivre(X, Z); if (y >= c.alt - 3 && y > MAR) return new int[]{X, y, Z}; } return new int[]{x, Math.max(MAR + 1, topoLivre(x, z)), z};
    }
    /** y do primeiro espaço livre sobre o chão cru. */
    public int topoLivre(int x, int z) {
        if (teto) { Bruto b = bruto(x >> 4, z >> 4); for (int y = 100; y > mar; y--) if (b.id(x, y, z) == 0 && b.id(x, y + 1, z) == 0 && Blocks.ALL[b.id(x, y - 1, z)].solido) return y; return -1; }
        return bruto(x >> 4, z >> 4).alt(x, z) + 1;
    }
}
