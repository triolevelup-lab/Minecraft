package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;
import java.util.List;

/** Encantamentos. */
public final class Enc {
    public final String key, nome; public final int max; private final String alvo;
    private Enc(String k, String n, int max, String alvo) { key = k; nome = n; this.max = max; this.alvo = alvo; }

    public static final Enc[] TODOS = {
            new Enc("afiacao", "Afiação", 5, "e"), new Enc("exorcismo", "Exorcismo", 5, "e"), new Enc("aspecto_fogo", "Aspecto Flamejante", 2, "e"), new Enc("repulsao", "Repulsão", 2, "e"), new Enc("saque", "Saque", 3, "e"), new Enc("vampirismo", "Vampirismo", 3, "e"), new Enc("varredura", "Varredura", 3, "e"), new Enc("relampago", "Relâmpago", 2, "e"), new Enc("congelar", "Toque de Gelo", 2, "e"),
            new Enc("eficiencia", "Eficiência", 5, "f"), new Enc("fortuna", "Fortuna", 3, "f"), new Enc("seda", "Toque de Seda", 1, "f"), new Enc("fundir", "Fundição Automática", 1, "f"), new Enc("veia", "Minerar Veia", 3, "f"),
            new Enc("protecao", "Proteção", 4, "a"), new Enc("antifogo", "Proteção contra Fogo", 4, "a"), new Enc("antiexplosao", "Proteção contra Explosões", 4, "a"), new Enc("antiflecha", "Proteção contra Projéteis", 4, "a"), new Enc("pluma", "Peso-Pena", 4, "b"), new Enc("nado", "Passos Profundos", 3, "b"), new Enc("aquatico", "Afinidade Aquática", 1, "c"), new Enc("respiracao", "Respiração", 3, "c"), new Enc("espinhos", "Espinhos", 3, "a"), new Enc("ligeiro", "Ligeirinho", 3, "b"),
            new Enc("poder", "Poder", 5, "r"), new Enc("impacto", "Impacto", 2, "r"), new Enc("chama", "Chama", 1, "r"), new Enc("infinito", "Infinidade", 1, "r"), new Enc("multiplo", "Tiro Múltiplo", 2, "r"),
            new Enc("isca", "Isca", 3, "p"), new Enc("sorte_mar", "Sorte do Mar", 3, "p"), new Enc("durabilidade", "Inquebrável", 3, "*"), new Enc("remendo", "Remendo", 1, "*")};

    public static Enc get(String k) { for (Enc e : TODOS) if (e.key.equals(k)) return e; return null; }

    public boolean serve(Item i) {
        if (i.key.equals("livro")) return true;
        if (i.durabilidade <= 0 && !(i instanceof Swords.Semente)) return false;
        boolean esp = i.ferramenta == Tool.ESPADA, fer = i.ferramenta > 0 && !esp && i.ferramenta != Tool.TESOURA, arc = i.key.startsWith("arco") || i.key.startsWith("besta");
        switch (alvo.charAt(0)) { case 'e': return esp || i.ferramenta == Tool.MACHADO; case 'f': return fer; case 'a': return i.vestir >= 0 && i.protecao > 0; case 'b': return i.vestir == 0; case 'c': return i.vestir == 3; case 'r': return arc; case 'p': return i.key.startsWith("vara_pesca"); default: return true; }
    }

    /** Sorteia encantamentos compatíveis para um nível de poder (1..30+). */
    public static List<Object[]> sortear(Item i, int poder, Rng r) {
        List<Enc> l = new ArrayList<Enc>(); for (Enc e : TODOS) if (e.serve(i)) l.add(e);
        List<Object[]> o = new ArrayList<Object[]>(); int q = 1 + (r.nextInt(50) < poder ? 1 : 0) + (r.nextInt(80) < poder ? 1 : 0);
        while (q-- > 0 && !l.isEmpty()) { Enc e = l.remove(r.nextInt(l.size())); int n = Math.max(1, Math.min(e.max, Math.round(e.max * (poder / 30f) * r.range(0.55f, 1.15f)))); if (e.key.equals("fortuna")) removerK(l, "seda"); if (e.key.equals("seda")) removerK(l, "fortuna"); o.add(new Object[]{e, n}); }
        return o;
    }
    private static void removerK(List<Enc> l, String k) { for (int i = 0; i < l.size(); i++) if (l.get(i).key.equals(k)) l.remove(i--); }
    public static String romano(int n) { String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"}; return n > 0 && n < r.length ? r[n] : "" + n; }
}
