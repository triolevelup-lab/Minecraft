package com.triolevelup.sementerra.tex;

import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.HashMap;

/** Registro de ladrilhos do atlas. Cada nome recebe um índice; a pintura só acontece quando o cliente monta o atlas. */
public final class Tiles {
    private Tiles() {}
    /** Ladrilhos por lado do atlas (64×64 de 16 px = 1024×1024). */
    public static final int SIDE = 64, MAX = SIDE * SIDE;
    private static final HashMap<String, Integer> INDEX = new HashMap<String, Integer>();
    private static final ArrayList<String> NAMES = new ArrayList<String>();
    private static final ArrayList<Painter> PAINT = new ArrayList<Painter>();

    static { def("faltando", new Painter() { public void paint(Canvas c) {
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) c.set(x, y, ((x >> 3) + (y >> 3) & 1) == 0 ? 0xFFFF00FF : 0xFF000000);
    } }); }

    /** Define (ou devolve, se já existir) o ladrilho com esse nome. */
    public static int def(String nome, Painter p) {
        Integer i = INDEX.get(nome);
        if (i != null) { if (PAINT.get(i) == null) PAINT.set(i, p); return i; }
        int n = NAMES.size();
        if (n >= MAX) throw new IllegalStateException("atlas cheio");
        INDEX.put(nome, n); NAMES.add(nome); PAINT.add(p);
        return n;
    }

    /** Índice de um ladrilho; reserva o nome se ainda não foi pintado por ninguém. */
    public static int get(String nome) { return def(nome, null); }
    public static boolean has(String nome) { return INDEX.containsKey(nome); }
    public static int count() { return NAMES.size(); }
    public static String name(int i) { return NAMES.get(i); }

    /** Lista os nomes usados mas nunca pintados (deve ser vazia; os testes conferem). */
    public static ArrayList<String> semPintor() {
        ArrayList<String> o = new ArrayList<String>();
        for (int i = 0; i < NAMES.size(); i++) if (PAINT.get(i) == null) o.add(NAMES.get(i));
        return o;
    }

    public static Canvas paint(int i) {
        Canvas c = new Canvas(Rng.hash(NAMES.get(i)));
        Painter p = PAINT.get(i);
        if (p == null) p = PAINT.get(0);
        p.paint(c);
        return c;
    }
}
