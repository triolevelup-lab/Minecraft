package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.auto.Maq;
import com.triolevelup.sementerra.auto.Rubrita;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.world.BlockEntity;

/** Ajudante para montar máquinas prontas no mundo vivo, em coordenadas relativas a um ponto (a = leste, h = altura, c = sul). Direções: 2 norte, 3 sul, 4 oeste, 5 leste. */
public class Canteiro {
    public final WorldS w; public final int x, y, z; /** Quem "aperta" os botões; pode ser null. */ public final Player p;
    public Canteiro(WorldS w, Player p, int x, int y, int z) { this.w = w; this.p = p; this.x = x; this.y = y; this.z = z; }

    public void b(int a, int h, int c, String k, int m) { Block q = k.equals("ar") ? Blocks.ALL[0] : Blocks.get(k); w.por(x + a, y + h, z + c, q, m); if (q.liquido) w.agendar(x + a, y + h, z + c, 5); }
    public void b(int a, int h, int c, String k) { b(a, h, c, k, 0); }
    public void caixa(int a, int h, int c, int a2, int h2, int c2, String k) { for (int j = h; j <= h2; j++) for (int i = a; i <= a2; i++) for (int l = c; l <= c2; l++) b(i, j, l, k); }
    public Block bl(int a, int h, int c) { return w.bloco(x + a, y + h, z + c); }
    public BlockEntity be(int a, int h, int c) { return w.be(x + a, y + h, z + c); }
    public Maq.MaqBE maq(int a, int h, int c) { BlockEntity e = be(a, h, c); return e instanceof Maq.MaqBE ? (Maq.MaqBE) e : null; }
    /** Escolhe a cor (1 a 7) de um emissor de laser. */
    public void cor(int a, int h, int c, int cor) { for (int i = 1; i < cor; i++) be(a, h, c).acao(null, 1, 0, null); }
    public void usa(int a, int h, int c) { w.bloco(x + a, y + h, z + c).usar(w, x + a, y + h, z + c, w.meta(x + a, y + h, z + c), p, 1, 0.5f, 0.5f, 0.5f); }
    public void poe(int a, int h, int c, String item, int n) { Rubrita.inserir(be(a, h, c), ItemStack.of(item, n), 1); }
    public void escreve(int a, int h, int c, int cor, boolean luz, String[] l) { Data d = new Data(); for (int i = 0; i < l.length; i++) d.put("l" + i, l[i]); if (cor >= 0) d.put("cor", cor); if (luz) d.put("luz", 1); be(a, h, c).carregar(d); be(a, h, c).sincronizar(); }
}
