package com.triolevelup.sementerra.world;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.util.Data;

/** Dados e lógica extras de um bloco (baús, máquinas, engrenagens...). A mesma classe existe no servidor e no cliente. */
public abstract class BlockEntity {
    public World w;
    public int x, y, z;
    public Block bloco;
    public boolean removida;

    /** Lógica do servidor, a cada tick. */
    public void tick() {}
    /** Precisa de tick no servidor? */
    public boolean ativa() { return false; }
    /** Animação no cliente, uma vez por quadro. */
    public void animar(float dt) {}
    /** Desenha as peças que se mexem (só no cliente, a cada quadro). */
    public void desenhar(Desenho d) {}
    /** Texto atual do campo de escrever do menu (null = vazio). */
    public String textoCampo() { return null; }
    /** O mesmo, para telas com mais de um campo: a é a ação do campo. */
    public String textoCampo(int a) { return textoCampo(); }
    /** Linha extra mostrada ao mirar o bloco (null = nada). */
    public String info() { return null; }
    /** Tem algo para desenhar? */
    public boolean desenha() { return false; }
    /** Raio (blocos) do que é desenhado em volta: feixes e pás compridas passam do próprio bloco. */
    public float alcance() { return 4; } /** Até que distância vale desenhar (pás de moinho e outras coisas grandes aparecem de longe). */ public float longe() { return 96; }
    public void salvar(Data d) {}
    public void carregar(Data d) {}
    /** Dados enviados aos clientes (null = nada). */
    public Data sync() { return null; }
    public void lerSync(Data d) {}
    /** Inventário acessível por funis e tubos (null = não tem). */
    public Inv inv() { return null; }
    /** Espaços {de, até} onde se pode inserir itens vindos do lado dado (null = todos). */
    public int[] faixa(int lado) { return null; }
    /** Itens soltos quando o bloco quebra. */
    public void derramar() { Inv i = inv(); if (i != null) for (int k = 0; k < i.size(); k++) if (i.get(k) != null) w.soltar(i.get(k), x + 0.5, y + 0.5, z + 0.5); }
    /** Tela desta máquina (igual nos dois lados) ou null. */
    public com.triolevelup.sementerra.menu.Menu menu(com.triolevelup.sementerra.entity.Player p) { return null; }
    /** Entrou no mundo (depois de carregar). */
    public void iniciar() {}
    /** Saiu do mundo (quebrado ou descarregado). */
    public void sair(boolean quebrado) {}
    /** Botão ou controle apertado na tela da máquina. */
    public void acao(com.triolevelup.sementerra.entity.Player p, int acao, int valor, String texto) {}

    public int meta() { return w.meta(x, y, z); }
    /** O chunk precisa ser salvo. */
    public void marcar() { if (w != null) w.marcar(x, z); }
    public void sincronizar() { if (w != null) w.syncBE(this); }
}
