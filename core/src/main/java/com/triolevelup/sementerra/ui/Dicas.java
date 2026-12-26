package com.triolevelup.sementerra.ui;

import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.item.Enc;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.Tool;
import com.triolevelup.sementerra.util.Data;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/** Textos das caixas de dica dos itens. */
public final class Dicas {
    private Dicas() {}
    private static final String[] RARO = {"", "§aIncomum", "§9Raro", "§5Épico", "§6Lendário", "§cMítico"}, VESTE = {"nos pés", "nas pernas", "no peito", "na cabeça"};
    private static String n(float f) { return f == (int) f ? "" + (int) f : String.format(java.util.Locale.ROOT, "%.1f", f).replace('.', ','); }

    public static List<String> de(ItemStack s, boolean tecnico) {
        List<String> o = new ArrayList<String>(); Item i = s.item; String cor = i.raridade <= 0 ? "" : i.raridade == 1 ? "§a" : i.raridade == 2 ? "§9" : i.raridade == 3 ? "§5" : i.raridade == 4 ? "§6" : "§c"; o.add(cor + s.nome()); if (i.raridade > 0 && i.raridade < RARO.length) o.add(RARO[i.raridade]);
        List<String> d = new ArrayList<String>(); i.descrever(s, d); for (String t : d) for (String q : Fonte.quebra(t, 190)) o.add("§7" + q); Data e = s.tag == null ? null : s.tag.data("enc"); if (e != null) for (String k : e.m.keySet()) { Enc c = Enc.get(k); if (c != null) o.add("§d" + c.nome + " " + Enc.romano(e.i(k))); }
        if (i.ferramenta > 0 && i.ferramenta != Tool.ESPADA) o.add("§7" + Tool.NOME[i.ferramenta] + " §8· §7velocidade §f" + n(i.eficiencia)); float dano = i.dano(s); if (dano > 1.01f) o.add("§7Dano §c" + n(dano) + "  §7Golpes por segundo §e" + n(i.cadencia)); if (i.alcance > 0) o.add("§7Alcance §b+" + n(i.alcance)); if (i.empurrao > 0) o.add("§7Empurrão §e+" + n(i.empurrao));
        if (i.vestir >= 0) { if (i.protecao > 0) o.add("§7Proteção §9" + i.protecao + (i.tenacidade > 0 ? "  §7Tenacidade §9" + n(i.tenacidade) : "")); o.add("§8Veste " + VESTE[Math.min(3, i.vestir)]); if (i.efVeste >= 0) o.add("§aVestido: " + Fx.NOME[i.efVeste] + (i.efVesteN > 0 ? " " + Enc.romano(i.efVesteN + 1) : "")); }
        if (i.fome > 0) o.add("§7Alimenta §6" + n(i.fome / 2f) + (i.fome == 2 ? " coxa" : " coxas")); if (i.energiaMax > 0) o.add("§7Energia §b" + Item.energia(s) + " / " + i.energiaMax); if (i.custoMana > 0) o.add("§7Gasta §5" + i.custoMana + " de mana"); int du = i.durabilidade(s); if (du > 0) o.add("§8Durabilidade " + (du - s.gasto) + " / " + du); if (i.combustivel > 0) o.add("§8Queima por " + n(i.combustivel / 20f) + " s"); if (tecnico) o.add("§8" + i.key + " #" + i.id); return o;
    }
    /** Sem acentos e minúsculo, para as buscas. */
    public static String simples(String s) { return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT); }
    private static String[] nomes; public static synchronized String busca(Item i) { if (nomes == null || nomes.length < Items.ALL.size()) nomes = new String[Items.ALL.size()]; if (nomes[i.id] == null) nomes[i.id] = simples(i.nome) + " " + i.key; return nomes[i.id]; }
    public static boolean acha(Item i, String[] t) { String n = busca(i); for (String q : t) if (!n.contains(q)) return false; return true; }
}
