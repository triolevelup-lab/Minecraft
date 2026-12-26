package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;

/** Jogador: base comum entre o servidor (ServerPlayer), o próprio jogador (Eu) e os outros jogadores vistos na tela. */
public class Player extends Living {
    public static final int SOBREVIVENCIA = 0, CRIATIVO = 1, ESPECTADOR = 2;
    public static final String[] MODOS = {"Sobrevivência", "Criativo", "Espectador"};

    public String nick = "Jogador";
    /** Aparência: semente que define pele, cabelo e roupas. */
    public long visual = 1;
    /** 0-8 barra, 9-35 mochila. */
    public final Inv inv = new Inv(36);
    public final Inv segunda = new Inv(1);
    public final Inv vestes = new Inv(4) {
        @Override public ItemStack get(int i) { return armadura[i]; }
        @Override public void set(int i, ItemStack s) { armadura[i] = s != null && s.n <= 0 ? null : s; if (mudou != null) mudou.run(); }
        @Override public boolean aceita(int i, ItemStack s) { return s.item.vestir == i; }
        @Override public int limite() { return 1; }
    };
    /** Conteúdo do Baú Pessoal. */
    public final Inv cofre = new Inv(27);
    public long sementeEnc = System.nanoTime();
    public ItemStack cursor;
    public int mao;
    public int fome = 20; public float sat = 5, exaustao; protected int tickFome;
    public int xpNivel, xpTotal; public float xp;
    public int modo;
    public boolean voando, planando;
    /** Item em uso contínuo (comer, arco, escudo). */
    public int usando; public boolean bloqueando;
    public int recarga = 100, dormindo;
    /** Teleportador em que acabou de chegar (só volta a funcionar depois de sair de cima). */
    public long teleChegou;
    /** Mana para magias (0..manaMax). */
    public float mana = 20, manaMax = 20, energiaMochila;
    public int leNasceX, leNasceY = -1, leNasceZ, leNasceDim;
    public Menu menu;
    /** Conquistas alcançadas e criaturas registradas no bestiário (chave ou "dna:número"). */
    public final java.util.LinkedHashSet<String> feitos = new java.util.LinkedHashSet<String>(), bestiario = new java.util.LinkedHashSet<String>();
    public BoiaPesca boia;
    /** Última criatura que este jogador acertou (cães e outros companheiros ajudam). */
    public Living ultimoGolpeado;
    // capa animada
    public float voo;

    public Player() { larg = 0.6f; alt = 1.8f; velocidade = 0.1f; }
    @Override public int tipo() { return JOGADOR; }
    @Override public String nome() { return nick; }
    @Override public float olhos() { return agachado ? 1.4f : dormindo > 0 ? 0.3f : 1.62f; }
    public boolean criativo() { return modo == CRIATIVO; }
    public boolean espectador() { return modo == ESPECTADOR; }
    public ItemStack naMao() { return inv.get(mao); }
    public Item itemMao() { ItemStack s = naMao(); return s == null ? null : s.item; }

    @Override protected boolean seguraBorda() { return agachado && !voando && montaria == null; }
    @Override public void tick() { super.tick(); }

    // ------------------------------------------------------------------ mineração
    /** Fração do bloco quebrada por tick com o que está na mão. */
    public float quebra(Block b) {
        if (b.dureza < 0) return criativo() ? 1 : 0;
        if (criativo() || b.dureza == 0) return 1;
        ItemStack st = naMao(); float v = 1; boolean serve = Tool.serve(st == null ? 0 : st.item.ferramenta, b.ferramenta);
        if (st != null && serve && b.ferramenta != 0) { v = st.item.eficiencia; int e = st.enc("eficiencia"); if (e > 0) v += e * e + 1; }
        if (st != null && st.item.ferramenta == Tool.ESPADA && (b.key.equals("teia") || b.shape == com.triolevelup.sementerra.block.Shapes.CRUZ)) v = 15;
        if (tem(Fx.PRESSA)) v *= 1 + 0.2f * nivel(Fx.PRESSA);
        if (tem(Fx.FADIGA)) v *= (float) Math.pow(0.3, nivel(Fx.FADIGA));
        if (liquido != null && naAgua && encArmadura("aquatico") == 0) v /= 5;
        if (!noChao && !voando) v /= 5;
        return v / b.dureza / (podeColher(b, st) ? 30f : 100f);
    }

    public static boolean podeColher(Block b, ItemStack st) { return b.nivel <= 0 || st != null && Tool.serve(st.item.ferramenta, b.ferramenta) && st.item.nivel >= b.nivel; }
    public float alcance() { ItemStack s = naMao(); return (criativo() ? 6f : 4.8f) + (s == null ? 0 : Math.max(0, s.item.alcance)); }
    public float alcanceGolpe() { ItemStack s = naMao(); return 3.2f + (criativo() ? 1.5f : 0) + (s == null ? 0 : s.item.alcance); }
    /** Força do próximo golpe conforme a recarga (0.2..1). */
    public float carga() { ItemStack s = naMao(); float cad = s == null ? 4f : s.item.cadencia; float t = Mth.clamp((recarga + 0.5f) * cad / 20f, 0, 1); return 0.2f + t * t * 0.8f; }

    // ------------------------------------------------------------------ fome e experiência
    public void cansar(float q) { if (modo == SOBREVIVENCIA) exaustao = Math.min(40, exaustao + q); }
    public void comer(int f, float s) { fome = Math.min(20, fome + f); sat = Math.min(fome, sat + s); }
    public int xpProximo() { return xpNivel >= 30 ? 112 + (xpNivel - 30) * 9 : xpNivel >= 15 ? 37 + (xpNivel - 15) * 5 : 7 + xpNivel * 2; }
    public void ganharXp(int q) { xpTotal += q; xp += q / (float) xpProximo(); while (xp >= 1) { xp = (xp - 1) * xpProximo(); xpNivel++; xp /= xpProximo(); subiuNivel(); } }
    /** Efeitos das peças vestidas (gorro do saci, coroa...). Chamado no servidor. */
    protected void efeitosVestidos() { if (idade % 40 == 0) for (ItemStack s : armadura) if (s != null && s.item.efVeste >= 0) efeito(s.item.efVeste, 90, s.item.efVesteN); }
    protected void subiuNivel() {}
    public boolean gastarNiveis(int n) { if (criativo()) return true; if (xpNivel < n) return false; xpNivel -= n; return true; }

    /** Coloca no inventário; o que não couber cai no chão. */
    public void dar(ItemStack s) { ItemStack r = inv.add(s); if (r != null && w != null) w.soltar(r, x, y + 1, z); }
    /** Consome uma unidade do item na mão (menos no criativo). */
    public void gastarMao(ItemStack st) { if (criativo()) return; st.n--; if (st.n <= 0 && naMao() == st) inv.set(mao, null); }
    /** Desgasta a ferramenta na mão. */
    public void desgastar(ItemStack st, int q) {
        if (criativo() || st == null || st.item.durabilidade <= 0) return;
        int d = st.enc("durabilidade"); for (int i = 0; i < q; i++) if (d > 0 && w.rng.nextInt(d + 1) > 0) continue; else if (st.gastar(1)) { quebrouItem(st); return; }
    }
    protected void quebrouItem(ItemStack st) { for (int i = 0; i < 4; i++) if (armadura[i] == st) armadura[i] = null; if (naMao() == st) inv.set(mao, null); if (segunda.get(0) == st) segunda.set(0, null); }

    public void sentar(double X, double Y, double Z) {}
    public void abrir(Menu m) {}
    public void fechar() {}
    /** Deita na cama (servidor decide se pode dormir). */
    public void deitar(int x, int y, int z, boolean sonho) {}
    /** Conquista alcançada. */
    public void feito(String k) {}
    /** Peça do veículo em que o jogador clicou. */
    public int pecaAlvo;
    /** Colocou um bloco (servidor). */
    public void colocou(Block b, int x, int y, int z) {}
    public void msg(String t) {}

    @Override public double assento(int i) { return alt; }
    @Override protected boolean respiraAgua() { return modo != SOBREVIVENCIA; }

    // ------------------------------------------------------------------ dados
    @Override public void salvar(Data d) {
        super.salvar(d); inv.salvar(d, "inv"); segunda.salvar(d, "seg"); cofre.salvar(d, "cofre"); d.put("semEnc", sementeEnc);
        d.put("mao", mao).put("fome", fome).put("sat", sat).put("exa", exaustao).put("xpN", xpNivel).put("xpT", xpTotal).put("xp", xp).put("modo", modo).put("voa", voando).put("mana", mana).put("manaMax", manaMax)
                .put("nx", leNasceX).put("ny", leNasceY).put("nz", leNasceZ).put("nd", leNasceDim).put("visual", visual).put("feitos", junta(feitos)).put("vistos", junta(bestiario));
    }
    private static String junta(java.util.Collection<String> c) { StringBuilder b = new StringBuilder(); for (String s : c) { if (b.length() > 0) b.append(' '); b.append(s); } return b.toString(); }
    @Override public void carregar(Data d) {
        super.carregar(d); inv.ler(d, "inv"); segunda.ler(d, "seg"); cofre.ler(d, "cofre"); sementeEnc = d.l("semEnc", sementeEnc);
        mao = d.i("mao"); fome = d.i("fome", 20); sat = d.f("sat", 5); exaustao = d.f("exa"); xpNivel = d.i("xpN"); xpTotal = d.i("xpT"); xp = d.f("xp"); modo = d.i("modo"); voando = d.b("voa"); mana = d.f("mana", 20); manaMax = d.f("manaMax", 20);
        leNasceX = d.i("nx"); leNasceY = d.i("ny", -1); leNasceZ = d.i("nz"); leNasceDim = d.i("nd"); visual = d.l("visual", 1);
        for (String q : d.s("feitos").split(" ")) if (!q.isEmpty()) feitos.add(q); for (String q : d.s("vistos").split(" ")) if (!q.isEmpty()) bestiario.add(q);
    }
    @Override public void escreverNasce(Buf b) { b.str(nick).l(visual); }
    @Override public void lerNasce(Buf b) { nick = b.str(); visual = b.l(); }
    @Override public void escreverEstado(Buf b) {
        super.escreverEstado(b); ItemStack s = naMao(), o = segunda.get(0);
        ItemStack.write(b, s == null ? null : visivel(s)); ItemStack.write(b, o == null ? null : visivel(o));
        b.b((bloqueando ? 1 : 0) | (usando > 0 ? 2 : 0) | (voando ? 4 : 0) | (dormindo > 0 ? 8 : 0) | (espectador() ? 16 : 0) | (montaria != null ? 32 : 0) | (planando ? 64 : 0));
    }
    /** Só o que muda a aparência (para não reenviar a cada desgaste). */
    private static ItemStack visivel(ItemStack s) { ItemStack v = new ItemStack(s.item, 1); if (s.tag != null) v.tag = s.tag; return v; }
    @Override public void lerEstado(Buf b) {
        super.lerEstado(b); inv.it[mao] = ItemStack.read(b); segunda.it[0] = ItemStack.read(b);
        int f = b.b(); bloqueando = (f & 1) != 0; usando = (f & 2) != 0 ? usando + 1 : 0; voando = (f & 4) != 0; planando = (f & 64) != 0; dormindo = (f & 8) != 0 ? 10 : 0; if ((f & 16) != 0) modo = ESPECTADOR; else if (modo == ESPECTADOR) modo = SOBREVIVENCIA;
    }
}
