package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.client.Mesher;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;

/** Todas as formas de bloco. Medidas em pixels (16 = um bloco); modelos são desenhados olhando para o norte e girados. */
public final class Shapes {
    private Shapes() {}

    /** MUNDO[f][local] = face no mundo quando o modelo está virado para f. */
    private static final int[][] MUNDO = new int[6][6], LOCAL = new int[6][6];
    /** Giro da textura por orientação e face local. */
    public static final int[][] GIRO = new int[6][6];

    static {
        for (int f = 2; f < 6; f++) { for (int d = 0; d < 6; d++) MUNDO[f][d] = Dir.rot(d, Dir.h(f)); GIRO[f][1] = Dir.h(f); GIRO[f][0] = (4 - Dir.h(f)) & 3; }
        MUNDO[1] = new int[]{2, 3, 1, 0, 4, 5}; GIRO[1] = new int[]{0, 0, 2, 2, 1, 3};
        MUNDO[0] = new int[]{3, 2, 0, 1, 4, 5}; GIRO[0] = new int[]{2, 2, 0, 0, 3, 1};
        for (int f = 0; f < 6; f++) for (int d = 0; d < 6; d++) LOCAL[f][MUNDO[f][d]] = d;
    }

    public static int mundo(int f, int local) { return MUNDO[f][local]; }
    public static int local(int f, int mundo) { return LOCAL[f > 5 ? 2 : f][mundo]; }

    /** Gira uma caixa em pixels para a orientação f e adiciona em unidades de bloco. */
    public static void add(BoxList o, int f, float x0, float y0, float z0, float x1, float y1, float z1) {
        float s = 1 / 16f;
        switch (f) {
            case 3: o.add((16 - x1) * s, y0 * s, (16 - z1) * s, (16 - x0) * s, y1 * s, (16 - z0) * s); break;
            case 5: o.add((16 - z1) * s, y0 * s, x0 * s, (16 - z0) * s, y1 * s, x1 * s); break;
            case 4: o.add(z0 * s, y0 * s, (16 - x1) * s, z1 * s, y1 * s, (16 - x0) * s); break;
            case 1: o.add(x0 * s, (16 - z1) * s, y0 * s, x1 * s, (16 - z0) * s, y1 * s); break;
            case 0: o.add(x0 * s, z0 * s, (16 - y1) * s, x1 * s, z1 * s, (16 - y0) * s); break;
            default: o.add(x0 * s, y0 * s, z0 * s, x1 * s, y1 * s, z1 * s);
        }
    }

    // ------------------------------------------------------------------ cubo
    public static final Shape CUBO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.cubo(b, x, y, z, Mesher.idx(x, y, z), meta); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0, 0, 0, 1, 1, 1); }
        @Override public boolean faceCheia(int meta, int d) { return true; }
    };

    /** Nada na malha (desenhado como peça animada); colisão pela caixa dada. */
    public static final class Animado extends Shape {
        private final float a, b, c, d, e, f;
        public Animado(float a, float b, float c, float d, float e, float f) { this.a = a; this.b = b; this.c = c; this.d = d; this.e = e; this.f = f; }
        @Override public void malha(Mesher m, Block bl, int x, int y, int z, int meta) {}
        @Override public void caixas(BlockView w, Block bl, int x, int y, int z, int meta, BoxList o) { add(o, 2, a, b, c, d, e, f); }
    }

    /** Eixo fino (0=y 1=z 2=x) desenhado como peça animada. */
    public static final class EixoAnimado extends Shape {
        private final float r, comp;
        public EixoAnimado(float raio, float comp) { r = raio; this.comp = comp; }
        @Override public void malha(Mesher m, Block bl, int x, int y, int z, int meta) {}
        @Override public void caixas(BlockView w, Block bl, int x, int y, int z, int meta, BoxList o) {
            int ax = meta & 3; float a = 8 - r, b = 8 + r, c = 8 - comp, d = 8 + comp;
            if (ax == 0) add(o, 2, a, c, a, b, d, b); else if (ax == 1) add(o, 2, a, a, c, b, b, d); else add(o, 2, c, a, a, d, b, b);
        }
    }

    // ------------------------------------------------------------------ plantas
    public static final Shape CRUZ = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta);
            long h = Mth.key(x * 31 + 7, y, z * 17 + 3) * 0x9E3779B97F4A7C15L;
            float ox = b.vento == Block.V_PLANTA ? ((h >>> 40 & 15) - 7.5f) * 0.32f : 0, oz = b.vento == Block.V_PLANTA ? ((h >>> 50 & 15) - 7.5f) * 0.32f : 0;
            int t = b.estagios != null ? b.estagios[Math.min(meta & 7, b.estagios.length - 1)] : b.tex[2];
            m.cruz(Block.RECORTE, x, y, z, t, m.tinta(b, x, z), 16, ox, oz, 7.2f);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0.15, 0, 0.15, 0.85, 0.8, 0.85); }
    };

    public static final Shape PLANTIO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta);
            int t = b.estagios[Math.min(meta & 7, b.estagios.length - 1)], c = m.tinta(b, x, z);
            for (int i = 0; i < 2; i++) {
                float p = 4 + i * 8;
                m.quad(Block.RECORTE, x, y, z, m.pontos(0, -1, p, 16, -1, p, 16, 15, p, 0, 15, p), 0, 0, 16, 16, t, c, 6, 2, true);
                m.quad(Block.RECORTE, x, y, z, m.pontos(p, -1, 0, p, -1, 16, p, 15, 16, p, 15, 0), 0, 0, 16, 16, t, c, 6, 2, true);
            }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0, 0, 0, 1, Math.max(0.15, (meta & 7) / 8.0), 1); }
    };

    /** Deitada no chão (vitória-régia, pétalas). */
    public static final Shape DEITADA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta);
            m.quad(Block.RECORTE, x, y, z, m.pontos(0, 0.4f, 16, 16, 0.4f, 16, 16, 0.4f, 0, 0, 0.4f, 0), 0, 0, 16, 16, b.tex[1], m.tinta(b, x, z), 1, 0, true);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0, 0, 0, 1, 0.06, 1); }
    };

    /** Encostada numa parede (escada de mão, cipó). meta = direção da normal. */
    public static final class Parede extends Shape {
        private final float esp; private final boolean vento;
        public Parede(float esp, boolean vento) { this.esp = esp; this.vento = vento; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta);
            int f = meta & 7, c = m.tinta(b, x, z), t = b.tex[2]; float e = 16 - 0.8f, k = 0.8f; float[] p;
            switch (f) {
                case 0: p = m.pontos(16, e, 16, 0, e, 16, 0, e, 0, 16, e, 0); break;
                case 1: p = m.pontos(0, k, 16, 16, k, 16, 16, k, 0, 0, k, 0); break;
                case 2: p = m.pontos(16, 0, e, 0, 0, e, 0, 16, e, 16, 16, e); break;
                case 3: p = m.pontos(0, 0, k, 16, 0, k, 16, 16, k, 0, 16, k); break;
                case 4: p = m.pontos(e, 0, 0, e, 0, 16, e, 16, 16, e, 16, 0); break;
                default: p = m.pontos(k, 0, 16, k, 0, 0, k, 16, 0, k, 16, 16);
            }
            m.quad(Block.RECORTE, x, y, z, p, 0, 0, 16, 16, t, c, f, 0, true);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, meta & 7, 0, 0, 16 - esp, 16, 16, 16); }
    }

    public static final Shape FOGO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int t = b.tex[2];
            m.cruz(Block.RECORTE, x, y, z, t, 0xFFFFFF, 18, 0, 0, 7.5f);
            for (int i = 0; i < 2; i++) { float p = 1 + i * 14, q = 4 + i * 8;
                m.quad(Block.RECORTE, x, y, z, m.pontos(0, 0, p, 16, 0, p, 16, 18, q, 0, 18, q), 0, 0, 16, 16, t, 0xFFFFFF, 6, 0, true);
                m.quad(Block.RECORTE, x, y, z, m.pontos(p, 0, 0, p, 0, 16, q, 18, 16, q, 18, 0), 0, 0, 16, 16, t, 0xFFFFFF, 6, 0, true); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0, 0, 0, 1, 0.9, 1); }
    };

    // ------------------------------------------------------------------ alturas
    /** Camadas empilháveis (neve): meta 0..7. */
    public static final Shape CAMADA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.luzDe(b, x, y, z, meta); m.caixa(b, x, y, z, 2, 0, 0, 0, 16, 2 * ((meta & 7) + 1), 16, b.tex, m.tinta(b, x, z), b.camada); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0, 0, 0, 1, (meta & 7) / 8.0 + 0.001, 1); }
        @Override public void contorno(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { o.add(0, 0, 0, 1, ((meta & 7) + 1) / 8.0, 1); }
        @Override public boolean faceCheia(int meta, int d) { return d == 0 || (meta & 7) == 7; }
    };

    /** Bloco com altura fixa em pixels (tapete, terra arada, caminho, placa solar). */
    public static final class Altura extends Shape {
        private final float h, r;
        public Altura(float h) { this(h, 0); }
        public Altura(float h, float recuo) { this.h = h; r = recuo; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.luzDe(b, x, y, z, meta); m.caixa(b, x, y, z, b.orient == Block.O_FRENTE4 ? meta & 7 : 2, r, 0, r, 16 - r, h, 16 - r, b.tex, m.tinta(b, x, z), b.camada); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, r, 0, r, 16 - r, h, 16 - r); }
        @Override public boolean faceCheia(int meta, int d) { return d == 0 && r == 0; }
    }

    public static final Shape LAJE = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            if ((meta & 3) == 2) { m.cubo(b, x, y, z, Mesher.idx(x, y, z), meta); return; }
            m.luzDe(b, x, y, z, meta); float y0 = (meta & 3) == 1 ? 8 : 0;
            m.caixa(b, x, y, z, 2, 0, y0, 0, 16, y0 + 8, 16, b.tex, m.tinta(b, x, z), b.camada);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { int k = meta & 3; o.add(0, k == 1 ? 0.5 : 0, 0, 1, k == 0 ? 0.5 : 1, 1); }
        @Override public boolean faceCheia(int meta, int d) { int k = meta & 3; return k == 2 || d == (k == 1 ? 1 : 0); }
    };

    // ------------------------------------------------------------------ escada: bits 0-1 frente (lado baixo), bit 2 invertida
    public static final Shape ESCADA = new Shape() {
        /** Máscara dos quatro quadrantes altos: 1=NO 2=NE 4=SE 8=SO. */
        private int quad(BlockView w, int x, int y, int z, int meta) {
            int alto = Dir.H[(meta & 3) + 2 & 3], q = metade(alto);
            Block f = Blocks.ALL[w.id(x + Dir.X[alto], y, z + Dir.Z[alto])];
            if (f.shape == this) { int mf = w.meta(x + Dir.X[alto], y, z + Dir.Z[alto]); if ((mf & 4) == (meta & 4) && ((mf ^ meta) & 1) == 1) return q & metade(Dir.H[(mf & 3) + 2 & 3]); }
            int baixo = Dir.opp(alto);
            Block t = Blocks.ALL[w.id(x + Dir.X[baixo], y, z + Dir.Z[baixo])];
            if (t.shape == this) { int mt = w.meta(x + Dir.X[baixo], y, z + Dir.Z[baixo]); if ((mt & 4) == (meta & 4) && ((mt ^ meta) & 1) == 1) return q | metade(Dir.H[(mt & 3) + 2 & 3]); }
            return q;
        }
        private int metade(int d) { return d == 2 ? 3 : d == 5 ? 6 : d == 3 ? 12 : 9; }

        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); boolean inv = (meta & 4) != 0; float a = inv ? 8 : 0, c = inv ? 0 : 8; int cor = m.tinta(b, x, z), q = quad(m, x, y, z, meta);
            m.caixa(b, x, y, z, 2, 0, a, 0, 16, a + 8, 16, b.tex, cor, b.camada);
            if (q == 3) m.caixa(b, x, y, z, 2, 0, c, 0, 16, c + 8, 8, b.tex, cor, b.camada);
            else if (q == 6) m.caixa(b, x, y, z, 2, 8, c, 0, 16, c + 8, 16, b.tex, cor, b.camada);
            else if (q == 12) m.caixa(b, x, y, z, 2, 0, c, 8, 16, c + 8, 16, b.tex, cor, b.camada);
            else if (q == 9) m.caixa(b, x, y, z, 2, 0, c, 0, 8, c + 8, 16, b.tex, cor, b.camada);
            else for (int i = 0; i < 4; i++) if ((q >> i & 1) != 0) { float qx = i == 1 || i == 2 ? 8 : 0, qz = i > 1 ? 8 : 0; m.caixa(b, x, y, z, 2, qx, c, qz, qx + 8, c + 8, qz + 8, b.tex, cor, b.camada); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) {
            boolean inv = (meta & 4) != 0; double a = inv ? 0.5 : 0, c = inv ? 0 : 0.5; int q = quad(w, x, y, z, meta);
            o.add(0, a, 0, 1, a + 0.5, 1);
            for (int i = 0; i < 4; i++) if ((q >> i & 1) != 0) { double qx = i == 1 || i == 2 ? 0.5 : 0, qz = i > 1 ? 0.5 : 0; o.add(qx, c, qz, qx + 0.5, c + 0.5, qz + 0.5); }
        }
        @Override public boolean faceCheia(int meta, int d) { return d == ((meta & 4) != 0 ? 1 : 0) || d == Dir.H[(meta & 3) + 2 & 3]; }
    };

    // ------------------------------------------------------------------ conectáveis
    /** Cerca, muro, painel de vidro, grade: poste central com braços para vizinhos compatíveis. */
    public static final class Conecta extends Shape {
        public static final int CERCA = 0, MURO = 1, PAINEL = 2;
        private final int tipo;
        public Conecta(int tipo) { this.tipo = tipo; }

        public boolean liga(BlockView w, int x, int y, int z, int d) {
            int id = w.id(x + Dir.X[d], y, z + Dir.Z[d]); Block b = Blocks.ALL[id];
            if (b.shape instanceof Conecta) return ((Conecta) b.shape).tipo == tipo || tipo == PAINEL || ((Conecta) b.shape).tipo == PAINEL;
            if (b.shape == PORTAO) return tipo != PAINEL && (Dir.axis(Dir.H[w.meta(x + Dir.X[d], y, z + Dir.Z[d]) & 3]) != Dir.axis(d));
            return b.cheio && b.solido && b.shape == CUBO && b.vento != Block.V_FOLHA;
        }

        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int c = m.tinta(b, x, z), cam = b.camada; int[] t = b.tex;
            boolean[] l = new boolean[4]; int n = 0; for (int i = 0; i < 4; i++) if (l[i] = fioLiga(m, x, y, z, Dir.H[i])) n++;
            if (tipo == CERCA) {
                m.caixa(b, x, y, z, 2, 6, 0, 6, 10, 16, 10, t, c, cam);
                for (int i = 0; i < 4; i++) if (l[i]) { m.caixa(b, x, y, z, Dir.H[i], 7, 12, 0, 9, 15, 6, t, c, cam); m.caixa(b, x, y, z, Dir.H[i], 7, 6, 0, 9, 9, 6, t, c, cam); }
            } else if (tipo == MURO) {
                boolean reto = b.estagios == null && n == 2 && ((l[0] && l[2]) || (l[1] && l[3])), alto = m.id(x, y + 1, z) != 0;
                if (!reto || alto) m.caixa(b, x, y, z, 2, 4, 0, 4, 12, 16, 12, t, c, cam);
                for (int i = 0; i < 4; i++) if (l[i]) m.caixa(b, x, y, z, Dir.H[i], 5, 0, 0, 11, alto && reto ? 16 : 13, reto && !alto ? 8 : 4, t, c, cam);
            } else {
                if (n == 0) { m.caixa(b, x, y, z, 2, 7, 0, 0, 9, 16, 16, t, c, cam); m.caixa(b, x, y, z, 2, 0, 0, 7, 16, 16, 9, t, c, cam); return; }
                m.caixa(b, x, y, z, 2, 7, 0, 7, 9, 16, 9, t, c, cam);
                for (int i = 0; i < 4; i++) if (l[i]) m.caixa(b, x, y, z, Dir.H[i], 7, 0, 0, 9, 16, 7, t, c, cam);
            }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { cx(w, x, y, z, o, tipo == PAINEL ? 16 : 24); }
        @Override public void contorno(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { cx(w, x, y, z, o, 16); }
        private void cx(BlockView w, int x, int y, int z, BoxList o, float h) {
            float a = tipo == CERCA ? 6 : tipo == MURO ? 4 : 7; int n = 0;
            for (int i = 0; i < 4; i++) if (liga(w, x, y, z, Dir.H[i])) { n++; add(o, Dir.H[i], a, 0, 0, 16 - a, h, 8); }
            if (n == 0 && tipo == PAINEL) { add(o, 2, 7, 0, 0, 9, h, 16); add(o, 2, 0, 0, 7, 16, h, 9); } else add(o, 2, a, 0, a, 16 - a, h, 16 - a);
        }
        @Override public boolean faceCheia(int meta, int d) { return tipo != PAINEL && d == 1; }
    }

    public static final Shape CERCA = new Conecta(Conecta.CERCA), MURO = new Conecta(Conecta.MURO), PAINEL = new Conecta(Conecta.PAINEL);

    /** Portão: bits 0-1 frente, bit 2 aberto. */
    public static final Shape PORTAO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = Dir.H[meta & 3], c = m.tinta(b, x, z); int[] t = b.tex;
            m.caixa(b, x, y, z, f, 0, 5, 7, 2, 16, 9, t, c, b.camada); m.caixa(b, x, y, z, f, 14, 5, 7, 16, 16, 9, t, c, b.camada);
            if ((meta & 4) == 0) {
                m.caixa(b, x, y, z, f, 2, 6, 7, 14, 9, 9, t, c, b.camada); m.caixa(b, x, y, z, f, 2, 12, 7, 14, 15, 9, t, c, b.camada); m.caixa(b, x, y, z, f, 6, 9, 7, 10, 12, 9, t, c, b.camada);
            } else for (int i = 0; i < 2; i++) { float a = i * 14; m.caixa(b, x, y, z, f, a, 6, 0, a + 2, 9, 7, t, c, b.camada); m.caixa(b, x, y, z, f, a, 12, 0, a + 2, 15, 7, t, c, b.camada); m.caixa(b, x, y, z, f, a, 9, 0, a + 2, 12, 2, t, c, b.camada); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { if ((meta & 4) == 0) add(o, Dir.H[meta & 3], 0, 0, 6, 16, 24, 10); }
        @Override public void contorno(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, Dir.H[meta & 3], 0, 0, 6, 16, 16, 10); }
    };

    /** Porta: bits 0-1 frente, bit 2 aberta, bit 3 metade de cima, bit 4 dobradiça à direita. tex[2]=baixo tex[3]=cima. */
    public static final Shape PORTA = new Shape() {
        private int dir(int meta) { int h = meta & 3; if ((meta & 4) != 0) h = (h + ((meta & 16) != 0 ? 3 : 1)) & 3; return Dir.H[h]; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = dir(meta), t = (meta & 8) != 0 ? b.tex[3] : b.tex[2]; boolean esp = ((meta & 16) != 0) ^ ((meta & 4) != 0);
            float[] uvA = esp ? new float[]{16, 0, 0, 16} : new float[]{0, 0, 16, 16}, uvB = esp ? new float[]{0, 0, 16, 16} : new float[]{16, 0, 0, 16};
            m.lado(b, x, y, z, f, 2, 0, 0, 13, 16, 16, 16, t, 0xFFFFFF, Block.RECORTE, uvA); m.lado(b, x, y, z, f, 3, 0, 0, 13, 16, 16, 16, t, 0xFFFFFF, Block.RECORTE, uvB);
            for (int d = 0; d < 6; d++) if (d != 2 && d != 3) m.lado(b, x, y, z, f, d, 0, 0, 13, 16, 16, 16, t, 0xFFFFFF, Block.RECORTE, d < 2 ? new float[]{0, 13, 16, 16} : new float[]{0, 0, 3, 16});
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, dir(meta), 0, 0, 13, 16, 16, 16); }
    };

    /** Alçapão: bits 0-1 frente, bit 2 aberto, bit 3 no teto. */
    public static final Shape ALCAPAO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = Dir.H[meta & 3];
            if ((meta & 4) != 0) m.caixa(b, x, y, z, f, 0, 0, 13, 16, 16, 16, b.tex, 0xFFFFFF, Block.RECORTE);
            else { float y0 = (meta & 8) != 0 ? 13 : 0; m.caixa(b, x, y, z, f, 0, y0, 0, 16, y0 + 3, 16, b.tex, 0xFFFFFF, Block.RECORTE); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { int f = Dir.H[meta & 3]; if ((meta & 4) != 0) add(o, f, 0, 0, 13, 16, 16, 16); else { float y0 = (meta & 8) != 0 ? 13 : 0; add(o, f, 0, y0, 0, 16, y0 + 3, 16); } }
    };

    // ------------------------------------------------------------------ luzes e enfeites
    /** Tocha: meta = normal do apoio (1 = chão, 2..5 = parede). */
    public static final Shape TOCHA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int t = (meta & 8) != 0 && b.estagios != null ? b.estagios[0] : b.tex[2], f = meta & 7;
            float[][] uv = {{7, 14, 9, 16}, {7, 6, 9, 8}, {7, 6, 9, 16}, {7, 6, 9, 16}, {7, 6, 9, 16}, {7, 6, 9, 16}};
            if (f < 2) { for (int d = 0; d < 6; d++) m.lado(b, x, y, z, 2, d, 7, 0, 7, 9, 10, 9, t, 0xFFFFFF, Block.RECORTE, uv[d]); return; }
            float dx = Dir.X[f], dz = Dir.Z[f], bx = 8 - dx * 7f, bz = 8 - dz * 7f, tx = bx + dx * 4f, tz = bz + dz * 4f, y0 = 3.5f, y1 = 13.2f;
            float[][] c = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
            int[] nor = {2, 5, 3, 4};
            for (int i = 0; i < 4; i++) {
                float[] a = c[(i + 1) & 3], e = c[i];
                m.quad(Block.RECORTE, x, y, z, m.pontos(bx + a[0], y0, bz + a[1], bx + e[0], y0, bz + e[1], tx + e[0], y1, tz + e[1], tx + a[0], y1, tz + a[1]), 7, 6, 9, 16, t, 0xFFFFFF, nor[i], 0, false);
            }
            m.quad(Block.RECORTE, x, y, z, m.pontos(tx - 1, y1, tz + 1, tx + 1, y1, tz + 1, tx + 1, y1, tz - 1, tx - 1, y1, tz - 1), 7, 6, 9, 8, t, 0xFFFFFF, 1, 0, false);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { int f = meta & 7; if (f < 2) add(o, 2, 6, 0, 6, 10, 10, 10); else add(o, f, 5.5f, 3, 11, 10.5f, 13, 16); }
    };

    public static final Shape LANTERNA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int t = b.tex[2]; boolean pend = meta == 1; float y0 = pend ? 2 : 0;
            float[] l = {2, 6, 8, 13}, tp = {1, 0, 7, 6}, t2 = {10, 6, 14, 8};
            for (int d = 0; d < 6; d++) { m.lado(b, x, y, z, 2, d, 5, y0, 5, 11, y0 + 7, 11, t, 0xFFFFFF, Block.RECORTE, d < 2 ? tp : l); m.lado(b, x, y, z, 2, d, 6, y0 + 7, 6, 10, y0 + 9, 10, t, 0xFFFFFF, Block.RECORTE, d < 2 ? tp : t2); }
            float top = pend ? 16 : 11;
            m.quad(Block.RECORTE, x, y, z, m.pontos(6.5f, y0 + 9, 8, 9.5f, y0 + 9, 8, 9.5f, top, 8, 6.5f, top, 8), 11, 0, 14, 5, t, 0xFFFFFF, 6, 0, true);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 5, meta == 1 ? 2 : 0, 5, 11, meta == 1 ? 11 : 9, 11); }
    };

    /** Velas: meta 0..3 = quantidade - 1. */
    public static final Shape VELA = new Shape() {
        private final float[][] P = {{8, 8, 7}, {5, 10, 5}, {11, 9, 6}, {8, 4, 4}};
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta);
            for (int i = 0; i <= (meta & 3); i++) { float[] p = P[i]; m.caixa(b, x, y, z, 2, p[0] - 1, 0, p[1] - 1, p[0] + 1, p[2], p[1] + 1, b.tex[2], 0xFFFFFF, Block.RECORTE);
                m.quad(Block.RECORTE, x, y, z, m.pontos(p[0] - 1.5f, p[2], p[1], p[0] + 1.5f, p[2], p[1], p[0] + 1.5f, p[2] + 4, p[1], p[0] - 1.5f, p[2] + 4, p[1]), 0, 0, 3, 4, b.tex[1], 0xFFFFFF, 6, 0, true); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 4, 0, 3, 12, 8, 11); }
    };

    // ------------------------------------------------------------------ móveis
    /** Baú: corpo fixo (a tampa é animada). */
    public static final Shape BAU = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.luzDe(b, x, y, z, meta); m.caixa(b, x, y, z, meta & 7, 1, 0, 1, 15, 10, 15, b.tex, 0xFFFFFF, b.camada); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 1, 0, 1, 15, 14, 15); }
    };

    /** Tampa do baú, virada para o norte, com a dobradiça atrás (y = 10/16). */
    public static final Shape TAMPA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.luzDe(b, x, y, z, meta); m.caixa(b, x, y, z, 2, 1, 10, 1, 15, 14.6f, 15, b.tex, 0xFFFFFF, b.camada); m.caixa(b, x, y, z, 2, 7, 8, 0, 9, 12, 1, b.tex, 0xFFFFFF, b.camada); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) {}
    };

    /** Cama: bits 0-1 direção da cabeceira, bit 2 = metade da cabeceira. */
    public static final Shape CAMA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = Dir.H[meta & 3]; boolean cab = (meta & 4) != 0; int col = b.tex[2], mad = b.tex[0], cob = b.tex[1], trav = b.tex[3];
            m.caixa(b, x, y, z, f, 0, 3, 0, 16, 6, 16, mad, 0xFFFFFF, 0);
            m.caixa(b, x, y, z, f, 0, 6, 0, 16, 9, 16, cab ? col : cob, 0xFFFFFF, 0);
            if (cab) { m.caixa(b, x, y, z, f, 2, 9, 1, 14, 10.5f, 7, trav, 0xFFFFFF, 0); m.caixa(b, x, y, z, f, 0, 9, 8, 16, 9.6f, 16, cob, 0xFFFFFF, 0); m.caixa(b, x, y, z, f, 0, 3, -1, 16, 13, 0.1f, mad, 0xFFFFFF, 0); }
            float pz = cab ? 0 : 13;
            m.caixa(b, x, y, z, f, 0, 0, pz, 3, 3, pz + 3, mad, 0xFFFFFF, 0); m.caixa(b, x, y, z, f, 13, 0, pz, 16, 3, pz + 3, mad, 0xFFFFFF, 0);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 0, 0, 0, 16, 9, 16); }
    };

    public static final Shape CACTO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int c = m.tinta(b, x, z);
            for (int d = 0; d < 6; d++) if (d > 1) m.lado(b, x, y, z, 2, d, 1, 0, 1, 15, 16, 15, b.tex[d], c, b.camada, null); else m.lado(b, x, y, z, 2, d, 1, 0, 1, 15, 16, 15, b.tex[d], c, b.camada, null);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 1, 0, 1, 15, 15.5f, 15); }
    };

    public static final Shape LIQUIDO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.liquido(b, x, y, z, meta); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) {}
    };

    // ------------------------------------------------------------------ sinal e trilhos
    /** O fio em (x,y,z) aponta para o lado d? */
    public static boolean fioLiga(BlockView w, int x, int y, int z, int d) {
        int X = x + Dir.X[d], Z = z + Dir.Z[d]; Block b = Blocks.ALL[w.id(X, y, Z)];
        if (b.familia.equals("fio") || Blocks.ligaFio(b, w.meta(X, y, Z), Dir.opp(d))) return true;
        if (!Blocks.ALL[w.id(x, y + 1, z)].conduz() && b.conduz() && Blocks.ALL[w.id(X, y + 1, Z)].familia.equals("fio")) return true;
        return !b.conduz() && Blocks.ALL[w.id(X, y - 1, Z)].familia.equals("fio");
    }

    /** Fio de rubrita: meta = força 0..15. tex[1]=cruz tex[2]=reto tex[0]=ponto. */
    public static final Shape FIO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int p = meta & 15; float k = p == 0 ? 0.3f : 0.45f + p / 15f * 0.55f;
            int cor = Mth.rgb(k, k * k * 0.12f, k * k * 0.1f); boolean[] l = new boolean[4]; int n = 0;
            for (int i = 0; i < 4; i++) if (l[i] = fioLiga(m, x, y, z, Dir.H[i])) n++;
            float h = 0.3f; float[] chao = m.pontos(0, h, 16, 16, h, 16, 16, h, 0, 0, h, 0);
            if (n == 0) m.quad(Block.RECORTE, x, y, z, chao, 0, 0, 16, 16, b.tex[0], cor, 6, 0, false);
            else {
                boolean ns = l[0] || l[2], lo = l[1] || l[3];
                if (ns && lo) m.quad(Block.RECORTE, x, y, z, chao, 0, 0, 16, 16, b.tex[0], cor, 6, 0, false);
                for (int i = 0; i < 4; i++) { boolean usa = l[i] || (n == 1 && l[(i + 2) & 3]); if (!usa) continue;
                    if (i == 0) m.quad(Block.RECORTE, x, y, z, m.pontos(0, h, 8, 16, h, 8, 16, h, 0, 0, h, 0), 0, 0, 16, 8, b.tex[2], cor, 6, 0, false);
                    else if (i == 2) m.quad(Block.RECORTE, x, y, z, m.pontos(0, h, 16, 16, h, 16, 16, h, 8, 0, h, 8), 0, 8, 16, 16, b.tex[2], cor, 6, 0, false);
                    else if (i == 1) m.quad(Block.RECORTE, x, y, z, m.pontos(16, h, 16, 16, h, 0, 8, h, 0, 8, h, 16), 0, 0, 16, 8, b.tex[2], cor, 6, 0, false);
                    else m.quad(Block.RECORTE, x, y, z, m.pontos(0, h, 0, 0, h, 16, 8, h, 16, 8, h, 0), 0, 0, 16, 8, b.tex[2], cor, 6, 0, false); }
            }
            if (!Blocks.ALL[m.id(x, y + 1, z)].conduz()) for (int i = 0; i < 4; i++) { int d = Dir.H[i];
                if (Blocks.ALL[m.id(x + Dir.X[d], y, z + Dir.Z[d])].conduz() && Blocks.ALL[m.id(x + Dir.X[d], y + 1, z + Dir.Z[d])].familia.equals("fio")) {
                    float e = 15.7f, q = 0.3f; float[] s = d == 2 ? m.pontos(0, 0, q, 16, 0, q, 16, 16, q, 0, 16, q) : d == 3 ? m.pontos(16, 0, e, 0, 0, e, 0, 16, e, 16, 16, e) : d == 4 ? m.pontos(q, 0, 16, q, 0, 0, q, 16, 0, q, 16, 16) : m.pontos(e, 0, 0, e, 0, 16, e, 16, 16, e, 16, 0);
                    m.quad(Block.RECORTE, x, y, z, s, 0, 0, 16, 16, b.tex[2], cor, 6, 0, false); } }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 1, 0, 1, 15, 1, 15); }
    };

    /** Trilho: 0 N-S, 1 L-O, 2 sobe L, 3 sobe O, 4 sobe N, 5 sobe S, 6 SE, 7 SO, 8 NO, 9 NE; bit 4 = ligado. */
    public static final Shape TRILHO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = meta & 15, t = f >= 6 ? b.tex[0] : (meta & 16) != 0 ? b.tex[3] : b.tex[2]; float h = 0.8f, a = h, bb = h, c = h, d = h; // SO SE NE NO
            if (f == 2) { bb = c = 16 + h; } else if (f == 3) { a = d = 16 + h; } else if (f == 4) { c = d = 16 + h; } else if (f == 5) { a = bb = 16 + h; }
            int g = f == 1 || f == 2 || f == 3 ? 1 : f == 7 ? 1 : f == 8 ? 2 : f == 9 ? 3 : 0;
            float[][] p = {{0, a, 16}, {16, bb, 16}, {16, c, 0}, {0, d, 0}}; float[] q = new float[12];
            for (int i = 0; i < 4; i++) System.arraycopy(p[(i + g) & 3], 0, q, i * 3, 3);
            m.quad(Block.RECORTE, x, y, z, q, 0, 0, 16, 16, t, 0xFFFFFF, 1, 0, true);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 0, 0, 0, 16, 2, 16); }
    };

    /** Botão: meta 0-2 = normal, bit 3 apertado. */
    public static final Shape BOTAO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.luzDe(b, x, y, z, meta); m.caixa(b, x, y, z, Math.min(5, meta & 7), 5, 6, 16 - ((meta & 8) != 0 ? 1 : 2), 11, 10, 16, b.tex, 0xFFFFFF, 0); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, Math.min(5, meta & 7), 5, 6, 14, 11, 10, 16); }
    };

    /** Alavanca: meta 0-2 = normal, bit 3 ligada. tex[0]=base tex[2]=haste. */
    public static final Shape ALAVANCA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = Math.min(5, meta & 7); boolean on = (meta & 8) != 0;
            m.caixa(b, x, y, z, f, 5, 4, 13, 11, 12, 16, b.tex[0], 0xFFFFFF, 0);
            for (int i = 0; i < 4; i++) { float yy = 8 + (on ? -1 : 1) * (i * 1.6f), zz = 13 - i * 2f; m.caixa(b, x, y, z, f, 7, yy - 1, zz - 2, 9, yy + 1, zz, b.tex[2], 0xFFFFFF, 0); }
            float yy = 8 + (on ? -1 : 1) * 6.2f; m.caixa(b, x, y, z, f, 6.5f, yy - 1.5f, 3, 9.5f, yy + 1.5f, 6, on ? b.tex[3] : b.tex[2], 0xFFFFFF, 0);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, Math.min(5, meta & 7), 5, 3, 6, 11, 13, 16); }
    };

    public static final Shape PLACA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) { m.luzDe(b, x, y, z, meta); m.caixa(b, x, y, z, 2, 1, 0, 1, 15, meta != 0 ? 0.5f : 1, 15, b.tex, 0xFFFFFF, 0); }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 1, 0, 1, 15, 1, 15); }
    };

    /** Componentes finos no chão (repetidor, comparador, portas lógicas): bits 0-1 direção da saída, bit 2 ligado, bits 3-5 ajuste. */
    public static final Shape CHAPA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = Dir.H[meta & 3]; boolean on = (meta & 4) != 0;
            int[] t = {b.tex[0], on ? b.tex[3] : b.tex[1], b.tex[0], b.tex[0], b.tex[0], b.tex[0]};
            m.caixa(b, x, y, z, f, 0, 0, 0, 16, 2, 16, t, 0xFFFFFF, 0);
            int pino = on ? b.tex[5] : b.tex[4], k = b.dano < 0 ? -b.dano : 0; // -dano guarda o desenho dos pinos
            if (k == 1) { pino(m, b, x, y, z, f, 8, 3, pino); pino(m, b, x, y, z, f, 8, 7 + (meta >> 3 & 3) * 2, pino); }
            else if (k == 2) { pino(m, b, x, y, z, f, 8, 3, (meta & 8) != 0 ? b.tex[5] : b.tex[4]); pino(m, b, x, y, z, f, 5, 12, pino); pino(m, b, x, y, z, f, 11, 12, pino); }
            else if (k == 3) { pino(m, b, x, y, z, f, 8, 4, pino); }
        }
        private void pino(Mesher m, Block b, int x, int y, int z, int f, float px, float pz, int t) {
            float[] l = {7, 6, 9, 11}, tp = {7, 6, 9, 8};
            for (int d = 1; d < 6; d++) m.lado(b, x, y, z, f, d, px - 1, 2, pz - 1, px + 1, 7, pz + 1, t, 0xFFFFFF, Block.RECORTE, d == 1 ? tp : l);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { add(o, 2, 0, 0, 0, 16, 2, 16); }
        @Override public boolean faceCheia(int meta, int d) { return d == 0; }
    };

    /** Pistão: bits 0-2 frente, bit 3 estendido. Estendido vira só a base. */
    public static final Shape PISTAO = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            if ((meta & 8) == 0) { m.cubo(b, x, y, z, Mesher.idx(x, y, z), meta); return; }
            m.luzDe(b, x, y, z, meta); int[] t = b.tex.clone(); t[2] = b.estagios[0];
            m.caixa(b, x, y, z, meta & 7, 0, 0, 4, 16, 16, 16, t, 0xFFFFFF, 0);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { if ((meta & 8) == 0) o.add(0, 0, 0, 1, 1, 1); else add(o, meta & 7, 0, 0, 4, 16, 16, 16); }
        @Override public boolean faceCheia(int meta, int d) { return (meta & 8) == 0 || d != (meta & 7); }
    };

    public static final Shape CABECA = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = meta & 7; int[] t = {b.tex[4], b.tex[4], (meta & 8) != 0 ? b.tex[3] : b.tex[2], b.tex[2], b.tex[4], b.tex[4]};
            m.caixa(b, x, y, z, f, 0, 0, 0, 16, 16, 4, t, 0xFFFFFF, 0); m.caixa(b, x, y, z, f, 6, 6, 4, 10, 10, 20, b.tex[0], 0xFFFFFF, 0);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { int f = meta & 7; add(o, f, 0, 0, 0, 16, 16, 4); add(o, f, 6, 6, 4, 10, 10, 16); }
    };

    // ------------------------------------------------------------------ canos e cabos
    /** Cano que se liga aos vizinhos aceitos pela família do bloco. raio em pixels. */
    public static final class Cano extends Shape {
        public final float r;
        public Cano(float r) { this.r = r; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int c = m.tinta(b, x, z); float a = 8 - r, e = 8 + r; int n = 0; boolean[] l = new boolean[6];
            for (int d = 0; d < 6; d++) if (l[d] = Blocks.conecta(m, b, x, y, z, d)) n++;
            boolean reto = n == 2 && ((l[0] && l[1]) || (l[2] && l[3]) || (l[4] && l[5]));
            if (!reto) m.caixa(b, x, y, z, 2, a - 0.5f, a - 0.5f, a - 0.5f, e + 0.5f, e + 0.5f, e + 0.5f, b.estagios != null ? b.estagios[(meta & 7) % b.estagios.length] : b.tex[1], c, b.camada);
            for (int d = 0; d < 6; d++) if (l[d]) {
                int[] t = {b.tex[2], b.tex[2], -1, -1, b.tex[2], b.tex[2]};
                m.caixa(b, x, y, z, d, a, a, 0, e, e, reto ? 8 : a, t, c, b.camada);
                if (Blocks.pontaMaquina(m, b, x, y, z, d)) m.caixa(b, x, y, z, d, a - 1, a - 1, 0, e + 1, e + 1, 3, b.tex[0], c, b.camada);
            }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) {
            float a = 8 - r, e = 8 + r; add(o, 2, a, a, a, e, e, e);
            for (int d = 0; d < 6; d++) if (Blocks.conecta(w, b, x, y, z, d)) add(o, d, a, a, 0, e, e, a);
        }
    }

    /** Portal fino: meta 1 = plano em x, 2 = plano em z, 0 = deitado. */
    public static final Shape PORTAL = new Shape() {
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta);
            if (meta == 0) m.caixa(b, x, y, z, 2, 0, 6, 0, 16, 12, 16, b.tex, 0xFFFFFF, b.camada); else if (meta == 1) m.caixa(b, x, y, z, 2, 0, 0, 6, 16, 16, 10, b.tex, 0xFFFFFF, b.camada); else m.caixa(b, x, y, z, 2, 6, 0, 0, 10, 16, 16, b.tex, 0xFFFFFF, b.camada);
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { if (meta == 0) add(o, 2, 0, 0, 0, 16, 12, 16); else if (meta == 1) add(o, 2, 0, 0, 6, 16, 16, 10); else add(o, 2, 6, 0, 0, 10, 16, 16); }
    };

    /** Modelo feito de várias caixas: {x0,y0,z0,x1,y1,z1, ladrilhoBase} — o último índice escolhe tex[] ou -1 = textura por face. */
    public static final class Caixas extends Shape {
        private final float[][] c; private final boolean base;
        public Caixas(float[]... caixas) { c = caixas; boolean q = false; for (float[] k : caixas) if (k[1] <= 0 && k[0] <= 1 && k[2] <= 1 && k[3] >= 15 && k[5] >= 15) q = true; base = q; }
        private int f(Block b, int meta) { return b.orient == Block.O_FRENTE4 || b.orient == Block.O_FRENTE6 || b.orient == Block.O_PAREDE ? Math.min(5, meta & 7) : 2; }
        @Override public void malha(Mesher m, Block b, int x, int y, int z, int meta) {
            m.luzDe(b, x, y, z, meta); int f = f(b, meta), cor = m.tinta(b, x, z);
            for (float[] k : c) { int t = k.length > 6 ? (int) k[6] : -1; if (t < 0) m.caixa(b, x, y, z, f, k[0], k[1], k[2], k[3], k[4], k[5], b.tex, cor, b.camada); else m.caixa(b, x, y, z, f, k[0], k[1], k[2], k[3], k[4], k[5], t >= 6 ? b.estagios[t - 6] : b.tex[t], cor, b.camada); }
        }
        @Override public void caixas(BlockView w, Block b, int x, int y, int z, int meta, BoxList o) { int f = f(b, meta); for (float[] k : c) add(o, f, k[0], k[1], k[2], k[3], Math.min(24, k[4]), k[5]); }
        @Override public boolean faceCheia(int meta, int d) { return d == 0 && base; }
    }

    public static float[] cx(float... v) { return v; }
}
