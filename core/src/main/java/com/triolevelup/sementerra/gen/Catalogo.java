package com.triolevelup.sementerra.gen;

import java.util.ArrayList;
import java.util.List;

/** Lista de construções do jogo. */
final class Catalogo {
    private Catalogo() {}
    static final List<Estruturas.Tipo> TODOS = new ArrayList<Estruturas.Tipo>();
    static void t(String k, String n, int dim, int espaco, int sep, int raio, int plano, Estruturas.Monta m, Estruturas.Vale v) { TODOS.add(new Estruturas.Tipo(k, n, dim, espaco, sep, raio, plano, m, v)); }
    static { t("vila", "Vila", 0, 26, 9, 112, 94, Vilas::monta, Vilas::serve); }
}
