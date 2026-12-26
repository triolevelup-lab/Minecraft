package com.triolevelup.sementerra.tex;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ladrilhos criados durante o jogo (espadas-semente, carnes, ovos de DNA): ocupam as duas últimas linhas do atlas. */
public final class Dyn {
    private Dyn() {}
    public static final int INI = Tiles.MAX - 128, N = 128;
    private static final LinkedHashMap<String, Integer> MAPA = new LinkedHashMap<String, Integer>(160, 0.75f, true);
    /** Pinturas esperando para subir à placa de vídeo: {índice, tela}. */
    public static final List<Object[]> PENDENTES = new ArrayList<Object[]>();
    private static int prox;

    public static synchronized int tile(String chave, Painter p) {
        Integer i = MAPA.get(chave);
        if (i != null) return i;
        int k;
        if (prox < N) k = INI + prox++; else { Map.Entry<String, Integer> v = MAPA.entrySet().iterator().next(); k = v.getValue(); MAPA.remove(v.getKey()); }
        Canvas c = new Canvas(com.triolevelup.sementerra.util.Rng.hash(chave)); p.paint(c);
        PENDENTES.add(new Object[]{k, c}); MAPA.put(chave, k);
        return k;
    }
    public static synchronized List<Object[]> pegar() { if (PENDENTES.isEmpty()) return null; List<Object[]> l = new ArrayList<Object[]>(PENDENTES); PENDENTES.clear(); return l; }
    /** Depois de perder o contexto de vídeo: tudo precisa subir de novo. */
    public static synchronized void perdeu() { MAPA.clear(); PENDENTES.clear(); prox = 0; }
}
