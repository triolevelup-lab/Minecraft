package com.triolevelup.sementerra.ui;

import java.util.ArrayDeque;

/**
 * Fila dos toques e cliques numa tela aberta. O celular avisa "desceu", "andou" e "soltou" a qualquer momento, até no meio de um quadro.
 * Aqui os avisos esperam a vez, cada um com o seu lugar, e a tela lê um passo por quadro, na ordem. Assim nenhum clique se perde,
 * por mais rápido que seja o dedo ou mais pesado que esteja o quadro. Nunca pergunte ao aparelho "o dedo está na tela?":
 * a resposta muda antes de o aviso chegar, e o botão acende sem funcionar.
 */
public final class Dedos {
    private static final int DESCE = 0, ANDA = 1, SOBE = 2, DESISTE = 3;
    private final ArrayDeque<float[]> fila = new ArrayDeque<float[]>(); private int dedo = -1; private float ux, uy; private double desde;
    /** Último lugar lido pela tela, em pixels; "aperta" = o dedo (ou o botão do mouse) está encostado; "mudou" = desceu ou soltou neste quadro. */
    public float x, y; public boolean aperta, mudou;

    /** Um dedo encostou, na hora "t" (segundos). Se outro já mandava, o novo assume: o botão que o primeiro apertava funciona ali mesmo, a não ser que ele só estivesse descansando na tela. */
    public void desce(int q, float px, float py, double t) { if (dedo >= 0) poe(dedo == q || t - desde > 0.45 ? DESISTE : SOBE, ux, uy); dedo = q; desde = t; ux = px; uy = py; poe(DESCE, px, py); }
    public void anda(int q, float px, float py) { if (q != dedo) return; ux = px; uy = py; float[] u = fila.peekLast(); if (u != null && u[0] == ANDA) { u[1] = px; u[2] = py; } else poe(ANDA, px, py); }
    /** Quem já estava encostado antes de a tela abrir não manda nela, então soltar também não conta. */
    public void sobe(int q, float px, float py) { if (q == dedo) { dedo = -1; poe(SOBE, px, py); } }
    /** O sistema tomou o toque para si (gesto do aparelho, tela de avisos): não é um clique. */
    public void desiste() { if (dedo >= 0) { dedo = -1; poe(DESISTE, ux, uy); } }
    /** A tela mudou: o que foi pedido à anterior não vale para esta. */
    public void limpar() { fila.clear(); dedo = -1; aperta = mudou = false; }
    private void poe(int t, float px, float py) { fila.add(new float[]{t, px, py}); }

    /** Lê os avisos de um quadro: anda quanto for preciso, mas desce ou solta uma vez só. */
    public void quadro(Ui u) {
        mudou = false; while (!mudou && !fila.isEmpty()) {
            float[] e = fila.poll(); int t = (int) e[0]; x = e[1]; y = e[2]; if (t == ANDA) continue;
            mudou = true; if (t == DESCE) { aperta = true; u.desce = true; u.semPuxao(); } else { if (t == SOBE && aperta) u.solta = true; else u.largar(); aperta = false; }
        }
    }
}
