package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.world.World;
import java.util.List;

/** Um tipo de item. Subclasses e campos definem uso, combate, comida, armadura etc. */
public class Item {
    public int id;
    public final String key;
    public String nome;
    public int icone = 0;
    public int pilha = 64;
    public Block bloco;
    public int aba = -1;
    // ferramenta
    public int ferramenta, nivel, durabilidade;
    public float eficiencia = 1f;
    // combate
    public float dano = 1f, cadencia = 4f, alcance = 0f, empurrao = 0f;
    public Efeito efeito;
    // comida
    public int fome; public float saciedade; public boolean sempreCome, bebida; public String devolve;
    // armadura
    public int vestir = -1, protecao; public float tenacidade; public Armor armadura;
    public int combustivel;
    /** 0 comum, 1 incomum, 2 raro, 3 épico, 4 lendário. */
    public int raridade;
    public String dica;
    /** Desenhado como espada/ferramenta (inclinado na mão). */
    public boolean empunha;
    /** Cores para itens tingidos na hora (ovos, carnes por semente). */
    public int cor1 = -1, cor2 = -1;
    public int cura; // encantabilidade
    /** Material que conserta na bigorna (item ou #grupo). */
    public String reparo;
    /** Efeito permanente enquanto vestido (-1 = nenhum). */
    public int efVeste = -1, efVesteN;

    public Item(String key, String nome) { this.key = key; this.nome = nome; }

    /** Ações definidas por função (sem precisar de subclasse). */
    public interface Acao { boolean faz(World w, Player p, ItemStack st); }
    public interface AcaoBloco { boolean faz(World w, Player p, ItemStack st, int x, int y, int z, int face); }
    public interface AcaoAlvo { boolean faz(World w, Player p, ItemStack st, Living alvo); }
    public Acao noAr; public AcaoBloco noBloco; public AcaoAlvo naCriatura;
    /** Ticks segurando para usar (0 = instantâneo). Arcos e afins disparam ao soltar. */
    public int duracao; public boolean aoSoltar, escudo;
    /** Capacidade elétrica guardada no item (0 = nenhuma) e mana gasta por uso. */
    public int energiaMax, custoMana;
    public Item uso(Acao a) { noAr = a; return this; }
    public Item usoBloco(AcaoBloco a) { noBloco = a; return this; }
    public Item usoAlvo(AcaoAlvo a) { naCriatura = a; return this; }
    /** Soltou o botão depois de t ticks (arcos). */
    public void soltou(World w, Player p, ItemStack st, int t) {}
    public static int energia(ItemStack s) { return s.tag == null ? 0 : s.tag.i("en"); }
    public static boolean gastaEnergia(ItemStack s, int q) { int e = energia(s); if (e < q) return false; s.tag().put("en", e - q); return true; }

    /** Efeito especial ao acertar alguém. */
    public interface Efeito { void acerta(World w, Living alvo, Living autor, ItemStack st, float dano); }

    public Item aba(int a) { aba = a; return this; }
    public Item pilha(int n) { pilha = n; return this; }
    public Item icone(int t) { icone = t; return this; }
    public Item dica(String d) { dica = d; return this; }
    public Item raro(int r) { raridade = r; return this; }
    public Item comb(int t) { combustivel = t; return this; }
    public Item comida(int fome, float sac) { this.fome = fome; saciedade = sac; duracao = 32; return this; }

    /** Clique direito no ar. Devolve true se usou. */
    public boolean usar(World w, Player p, ItemStack st) { return noAr != null && noAr.faz(w, p, st); }
    /** Clique direito num bloco. */
    public boolean usarEm(World w, Player p, ItemStack st, int x, int y, int z, int face, float hx, float hy, float hz) { return noBloco != null && noBloco.faz(w, p, st, x, y, z, face); }
    /** Clique direito numa criatura. */
    public boolean usarNela(World w, Player p, ItemStack st, Living alvo) { return naCriatura != null && naCriatura.faz(w, p, st, alvo); }
    /** Efeito extra depois de comer/beber. */
    public void consumido(World w, Player p, ItemStack st) {}

    public boolean comivel(ItemStack st) { return fome > 0 || sempreCome; }
    public String nome(ItemStack st) { return st.tag != null && st.tag.has("nome") ? st.tag.s("nome") : nome; }
    public int durabilidade(ItemStack st) { return durabilidade; }
    public float dano(ItemStack st) { return dano; }
    public void descrever(ItemStack st, List<String> out) { if (dica != null) out.add(dica); }
    public int icone(ItemStack st) { return icone; }

    @Override public String toString() { return key; }
}
