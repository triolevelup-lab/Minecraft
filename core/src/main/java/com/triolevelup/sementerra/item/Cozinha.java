package com.triolevelup.sementerra.item;

import static com.triolevelup.sementerra.item.Recipes.e;
import static com.triolevelup.sementerra.item.Recipes.g;
import static com.triolevelup.sementerra.item.Recipes.p;
import static com.triolevelup.sementerra.item.Recipes.x;

/** Receitas de comida: ingredientes na mão ou no moedor, pratos no fogão. */
final class Cozinha {
    private Cozinha() {}
    static void receitas() {
        for (String[] q : Items.CARNES) p("fornalha", q[0], q[0] + "_assado", 160, 0.35f); for (String[] q : Items.PEIXES) p("fornalha", q[0], q[0] + "_assado", 160, 0.35f);
        p("fornalha", "carne_semente", "carne_semente_assada", 160, 0.35f); p("fornalha", "batata", "batata_assada", 160, 0.35f); p("fornalha", "milho", "pipoca", 120, 0.1f); p("fornalha", "carne_podre", "couro", 300, 0.1f); p("fornalha", "massa", "pao", 160, 0.2f); p("fornalha", "alga", "alga_seca", 120, 0.1f);
        // moagem (moedor rende o dobro)
        x("farinha 2", "trigo 2"); p("moedor", "trigo", "farinha 3", 60, 0); x("fuba", "milho 2"); p("moedor", "milho", "fuba 2", 60, 0); x("polvilho", "mandioca"); p("moedor", "mandioca", "polvilho 3", 60, 0); x("acucar", "cana"); p("moedor", "cana", "acucar 3", 60, 0); p("moedor", "sal", "sal", 60, 0);
        x("massa 2", "farinha 3", "frasco_agua"); x("massa", "farinha 2", "ovo"); g("pao", "TTT", "T=trigo"); x("manteiga", "leite_frasco 2"); x("creme 2", "leite_frasco 2", "acucar"); p("prensa", "leite_frasco", "queijo", 120, 0.1f); e("fogao", "queijo 2", "leite_frasco 2", "sal"); x("leite_frasco 3", "balde_leite", "frasco 3"); x("mel_frasco", "favo 2", "frasco"); x("azeite", "coco 2", "frasco"); p("prensa", "soja", "azeite", 100, 0);
        g("maca_dourada", "OOO|OMO|OOO", "O=ouro_lingote", "M=maca");
        // fogão
        String[][] f = {
            {"pao_de_queijo 3", "polvilho 2", "queijo", "ovo"}, {"tapioca 2", "polvilho 2", "queijo"}, {"cuscuz", "fuba 2", "manteiga", "tigela"}, {"pamonha 2", "milho 3", "leite_frasco"}, {"farofa", "mandioca 2", "manteiga", "tigela"}, {"polenta 2", "fuba 2", "manteiga"},
            {"feijoada", "feijao 3", "carne_porco 2", "arroz", "tigela"}, {"moqueca", "#peixe_cru 2", "azeite", "tomate", "coco", "tigela"}, {"acaraje 2", "feijao 2", "azeite", "pimenta"}, {"vatapa", "pao", "amendoim 2", "azeite", "tigela"}, {"churrasco 2", "carne_boi 2", "graveto", "sal"}, {"acai", "acai_fruta 4", "banana", "acucar", "tigela"},
            {"coxinha 3", "frango", "massa", "batata"}, {"pastel 2", "massa", "carne_boi", "queijo"}, {"brigadeiro 4", "cacau 2", "leite_frasco", "acucar"}, {"quindim 2", "coco", "ovo 2", "acucar 2"}, {"rapadura 2", "cana 4"}, {"bolo_cenoura 3", "cenoura 2", "farinha 2", "ovo", "acucar", "cacau"}, {"bolo_fuba 3", "fuba 2", "ovo", "acucar", "leite_frasco"},
            {"pudim 2", "ovo 2", "leite_frasco 2", "acucar 2"}, {"canjica", "milho 2", "leite_frasco", "acucar", "tigela"}, {"sorvete 2", "creme", "#frutas", "bola_neve 2"}, {"chocolate_barra 2", "cacau 3", "acucar", "manteiga"}, {"biscoitos 6", "farinha 2", "cacau", "acucar"}, {"torta_maca 2", "maca 2", "massa", "acucar"},
            {"sopa_cogumelo", "#cogumelos 2", "creme", "tigela"}, {"ensopado", "carne_boi", "batata", "cenoura", "tigela"}, {"caldo_piranha", "piranha 2", "pimenta", "tigela"}, {"salada", "tomate", "beterraba", "cenoura", "tigela"}, {"omelete", "ovo 2", "queijo"}, {"sushi 3", "arroz 2", "#peixe_cru", "alga"}, {"pizza 2", "massa 2", "tomate 2", "queijo"}, {"hamburguer", "pao", "carne_boi", "tomate", "queijo"},
            {"agua_coco", "coco", "frasco"}, {"caldo_cana", "cana 3", "frasco"}, {"refri_guarana 2", "guarana 3", "acucar", "frasco 2"}, {"cafe_xicara", "cafe 2", "frasco_agua"}, {"suco_uva", "uva 3", "frasco"}, {"suco_laranja", "laranja 2", "frasco"}, {"vitamina", "banana 2", "leite_frasco"}, {"chimarrao", "folha_erva", "frasco_agua"}};
        for (String[] q : f) { String[] in = new String[q.length - 1]; System.arraycopy(q, 1, in, 0, in.length); boolean ok = true; for (String s : in) { String k = s.split(" ")[0]; if (!k.startsWith("#") && Items.achar(k) == null) { ok = false; System.err.println("receita sem ingrediente: " + q[0] + " <- " + k); } } if (ok) e("fogao", q[0], in); }
    }
}
