package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.BoxList;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.World;
import java.util.List;

/** Um tipo de bloco. Os campos descrevem aparência e física; os métodos podem ser trocados por subclasses. */
public class Block {
    // camadas de desenho
    public static final int OPACO = 0, RECORTE = 1, TRANSLUCIDO = 2;
    // tingimento
    public static final int T_NADA = -1, T_GRAMA = -2, T_FOLHA = -3, T_AGUA = -4;
    // orientação ao colocar
    public static final int O_NADA = 0, O_EIXO = 1, O_FRENTE6 = 2, O_FRENTE4 = 3, O_PAREDE = 4;
    // balanço no vento
    public static final int V_NADA = 0, V_FOLHA = 1, V_PLANTA = 2, V_AGUA = 3;

    public int id;
    public final String key;
    public String nome;
    /** Tempo base para quebrar; -1 = inquebrável. */
    public float dureza = 1f, resistencia = 1f;
    /** Ferramenta certa (Tool.*) e nível mínimo para soltar item. */
    public int ferramenta, nivel;
    public Shape shape = Shapes.CUBO;
    public final int[] tex = new int[6];
    /** Ladrilhos por estágio (plantações e afins). */
    public int[] estagios;
    public int lr, lg, lb;
    public int opacidade = 15;
    /** Cubo cheio que esconde a face do vizinho. */
    public boolean opaco = true;
    public boolean solido = true, cheio = true, substituivel, liquido, escalavel, sorteado, atravessaLuz, gravidade, inflamavel, planta;
    public int tinta = T_NADA, camada = OPACO, orient = O_NADA, vento = V_NADA;
    public int som = Mat.PEDRA;
    /** Quanto a textura pode variar de bloco para bloco: 0 nada, 1 espelha, 2 gira livremente. */
    public int varia;
    public float atrito = 0.6f, velocidade = 1f, salto = 1f;
    public Item item;
    /** Item solto ao quebrar (null = o próprio bloco). */
    public String solta;
    public int soltaMin = 1, soltaMax = 1, xpMin, xpMax;
    /** Aparece no inventário criativo nesta aba. */
    public int aba = -1;
    public String familia = "";
    /** Combustível em ticks de fornalha. */
    public int combustivel;
    public int dano;
    public String dica;

    /** Peça animada (tampa, engrenagem...) desenhada à parte da malha do mundo; null = nada se move. */
    public Shape movel;
    /** Estado mais bonito para mostrar o bloco como item. */
    public int metaVitrine() { return shape == Shapes.ESCADA ? 0 : shape == Shapes.PORTAO ? 0 : shape == Shapes.BOTAO || shape == Shapes.ALAVANCA || orient == O_PAREDE ? 1 : orient == O_FRENTE6 || orient == O_FRENTE4 ? 2 : shape == Shapes.BAU ? 2 : 0; }

    public Block(String key, String nome) { this.key = key; this.nome = nome; }

    // ------------------------------------------------------------ construção encadeada
    public Block d(float dureza, float resist) { this.dureza = dureza; this.resistencia = resist; return this; }
    public Block d(float v) { return d(v, v); }
    public Block f(int ferramenta, int nivel) { this.ferramenta = ferramenta; this.nivel = nivel; return this; }
    public Block tex(int t) { java.util.Arrays.fill(tex, t); return this; }
    /** topo, base, lados */
    public Block tex(int topo, int base, int lado) { tex[0] = base; tex[1] = topo; tex[2] = tex[3] = tex[4] = tex[5] = lado; return this; }
    /** topo, base, frente(norte), trás, lados */
    public Block tex(int topo, int base, int frente, int tras, int lado) { tex[0] = base; tex[1] = topo; tex[2] = frente; tex[3] = tras; tex[4] = tex[5] = lado; return this; }
    public Block luz(int r, int g, int b) { lr = r; lg = g; lb = b; return this; }
    public Block som(int s) { som = s; return this; }
    public Block forma(Shape s) { shape = s; if (s != Shapes.CUBO) { opaco = false; cheio = false; } return this; }
    /** Não bloqueia luz nem esconde vizinhos. */
    public Block vazado(int camada) { this.camada = camada; opaco = false; opacidade = 0; return this; }
    public Block opac(int o) { opacidade = o; return this; }
    public Block semColisao() { solido = false; cheio = false; return this; }
    public Block orient(int o) { orient = o; return this; }
    public Block tinta(int t) { tinta = t; return this; }
    public Block vento(int v) { vento = v; return this; }
    public Block aba(int a) { aba = a; return this; }
    public Block solta(String k) { solta = k; return this; }
    public Block solta(String k, int mi, int ma) { solta = k; soltaMin = mi; soltaMax = ma; return this; }
    public Block xp(int a, int b) { xpMin = a; xpMax = b; return this; }
    public Block fogo() { inflamavel = true; return this; }
    public Block comb(int t) { combustivel = t; return this; }
    public Block fam(String f) { familia = f; return this; }
    public Block dica(String d) { dica = d; return this; }

    public boolean emite() { return (lr | lg | lb) != 0; }
    /** Luz emitida empacotada r<<8|g<<4|b, podendo depender do estado. */
    public int luz(int meta) { return lr << 8 | lg << 4 | lb; }
    public boolean ar() { return id == 0; }

    // ------------------------------------------------------------ aparência
    /** Ladrilho da face d (0..5) para este estado. */
    public int face(int meta, int d) {
        switch (orient) {
            case O_EIXO: {
                int ax = meta & 3;
                if (ax == 0) return tex[d];
                return Dir.axis(d) == (ax == 1 ? 1 : 2) ? tex[1] : tex[2];
            }
            case O_FRENTE4: return d < 2 ? tex[d] : tex[Dir.rot(d, 4 - Dir.h(meta & 7))];
            case O_FRENTE6: return tex[Shapes.local(meta & 7, d)];
            default: return tex[d];
        }
    }

    /** Quartos de volta da textura na face d. */
    public int giro(int meta, int d) {
        if (orient == O_EIXO) { int ax = meta & 3; if (ax == 1) return d == 4 || d == 5 ? 1 : 0; if (ax == 2) return d < 4 ? 1 : 0; }
        if (orient == O_FRENTE4 && d < 2) return d == 1 ? Dir.h(meta & 7) : (4 - Dir.h(meta & 7)) & 3;
        if (orient == O_FRENTE6) return Shapes.GIRO[meta & 7][Shapes.local(meta & 7, d)];
        return 0;
    }

    // ------------------------------------------------------------ física
    /** Caixas de colisão em coordenadas locais 0..1. */
    public void caixas(BlockView w, int x, int y, int z, int meta, BoxList out) { if (solido) shape.caixas(w, this, x, y, z, meta, out); }

    /** Caixa de seleção (o contorno que aparece ao mirar). */
    public void contorno(BlockView w, int x, int y, int z, int meta, BoxList out) { shape.contorno(w, this, x, y, z, meta, out); }

    // ------------------------------------------------------------ comportamento
    /** Estado ao ser colocado, ou -1 se não puder. */
    public int aoColocar(World w, int x, int y, int z, int face, float hx, float hy, float hz, Player p) {
        switch (orient) {
            case O_EIXO: return Dir.axis(face);
            case O_FRENTE6: return p == null ? 2 : Dir.opp(Dir.fromLook(p.yaw, p.pitch));
            case O_FRENTE4: return p == null ? 2 : Dir.opp(Dir.fromYaw(p.yaw));
            case O_PAREDE: return face;
            default: return 0;
        }
    }

    public boolean podeFicar(World w, int x, int y, int z, int meta) {
        if (orient == O_PAREDE) { int d = Dir.opp(meta & 7); return w.apoio(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d], meta & 7); }
        return true;
    }

    public void colocado(World w, int x, int y, int z, int meta, Player p, ItemStack st) {}
    public void removido(World w, int x, int y, int z, int meta) {}

    /** Um vizinho mudou. Por padrão, cai se perdeu o apoio. */
    public void vizinho(World w, int x, int y, int z, int meta) {
        if (gravidade) w.agendar(x, y, z, 2);
        else if (!podeFicar(w, x, y, z, meta)) w.quebrar(x, y, z, true);
    }

    public void tick(World w, int x, int y, int z, int meta, Rng r) {
        if (gravidade && y > 0) w.cair(x, y, z);
    }
    public void sorteio(World w, int x, int y, int z, int meta, Rng r) {}
    /** Clique direito (só no servidor). Devolve true se fez algo. */
    public boolean usar(World w, int x, int y, int z, int meta, Player p, int face, float hx, float hy, float hz) { return false; }
    /** O cliente deve tratar o clique como interação (não colocar bloco). */
    public boolean interativo() { return false; }
    public void pisar(World w, int x, int y, int z, int meta, Entity e) {}
    public void tocar(World w, int x, int y, int z, int meta, Entity e) { if (dano > 0 && w.tempo % 10 == 0) e.ferir(dano, null, "espinho"); }

    public void drops(World w, int x, int y, int z, int meta, ItemStack ferr, Rng r, List<ItemStack> out) {
        if (solta != null) {
            if (solta.isEmpty()) return;
            int n = r.range(soltaMin, soltaMax);
            if (n > 0) out.add(ItemStack.of(solta, n));
        } else if (item != null) out.add(new ItemStack(item, 1));
    }

    public BlockEntity novaEntidade() { return null; }

    // ------------------------------------------------------------ sinal de rubrita
    /** Força fraca emitida para o vizinho na direção lado. */
    public int sinal(World w, int x, int y, int z, int meta, int lado) { return 0; }
    /** Força forte (atravessa um bloco opaco). */
    public int sinalForte(World w, int x, int y, int z, int meta, int lado) { return 0; }
    public boolean ligaFio(World w, int x, int y, int z, int meta, int lado) { return false; }
    /** Leitura do comparador (0..15) ou -1. */
    public int leitura(World w, int x, int y, int z, int meta) { return -1; }
    public boolean conduz() { return opaco && cheio; }

    /** Farinha de osso: devolve true se fez efeito. */
    public boolean adubar(World w, int x, int y, int z, int meta, Rng r) { return false; }
    /** Planta que vive dentro d'água (a célula conta como água). */
    public boolean submerso;
    /** Líquido desta célula, se houver. */
    public Block liq() { return liquido ? this : submerso ? Blocks.AGUA : null; }
    /** Muda de estado por conta própria quando explode, etc. */
    public void explodido(World w, int x, int y, int z, int meta) {}
    public Block sorteia() { sorteado = true; return this; }
    public Block escala() { escalavel = true; return this; }
    public Block vel(float v) { velocidade = v; return this; }
    public Block salto(float v) { salto = v; return this; }
    /** Peso para contrapções e blocos móveis: pode ser empurrado por pistões? */
    public boolean empurravel() { return dureza >= 0 && dureza < 40; }

    @Override public String toString() { return key; }
}
