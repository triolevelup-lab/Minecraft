package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;

/** Cria entidades a partir do tipo: vindas da rede ou de um arquivo de mundo. */
public final class Entidades {
    private Entidades() {}

    private static Entity vazia(int tipo) {
        switch (tipo) {
            case Entity.JOGADOR: return new Player();
            case Entity.ITEM: return new ItemEnt();
            case Entity.PROJETIL: return new Projetil();
            case Entity.BLOCO: return new BlocoCaindo();
            case Entity.TNT: return new TntEnt();
            case Entity.XP: return new XpEnt();
            case Entity.BARCO: return new Barco();
            case Entity.VEICULO: return new Veiculo();
            case Entity.CARRINHO: return new Carrinho();
            case Entity.ROBO: return new Robo();
            case Entity.RAIO: return new RaioEnt();
            case Entity.BOIA: return new BoiaPesca();
            case Entity.FEITICO: return new Feitico();
            case Entity.ASSENTO: return new Lugar();
            default: return null;
        }
    }

    /** O assento visto pelo cliente (invisível). */
    public static final class Lugar extends Entity { public Lugar() { larg = 0.2f; alt = 0.1f; } @Override public int tipo() { return ASSENTO; } @Override public boolean clicavel() { return false; } @Override public double assento(int i) { return 0.32; } }

    public static Entity daRede(int tipo, Buf b) {
        if (tipo == Entity.MOB) return Mob.daRede(b);
        Entity e = vazia(tipo); if (e != null) e.lerNasce(b); return e;
    }

    /** "k" guarda o tipo (ausente = criatura). */
    public static Entity deDados(Data d) {
        int t = d.i("k", Entity.MOB); if (t == Entity.MOB) return Mob.deDados(d);
        Entity e = vazia(t); if (e != null) { e.carregar(d); if (e.morta) return null; } return e;
    }
    public static Data paraDados(Entity e) { Data d = new Data(); d.put("k", e.tipo()); e.salvar(d); return d; }
}
