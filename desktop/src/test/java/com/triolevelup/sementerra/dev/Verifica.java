package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.*;
import com.triolevelup.sementerra.menu.Trocas;
import com.triolevelup.sementerra.tex.Tiles;
import java.util.*;

/** Confere o conteúdo do jogo sem abrir janela: contagens, chaves inválidas, itens impossíveis de obter. */
public final class Verifica {
    public static void main(String[] a) {
        long t = System.currentTimeMillis(); if (a.length > 0) Recipes.erros = new ArrayList<String>(); Items.init(); if (Recipes.erros != null) System.out.println("chaves de receita (" + Recipes.erros.size() + "): " + new TreeSet<String>(Recipes.erros)); System.out.println("início: " + (System.currentTimeMillis() - t) + " ms");
        System.out.println("blocos " + Blocks.total + " itens " + Items.ALL.size() + " espadas " + Swords.TODAS.size() + " armaduras " + Armor.TODAS.size() + " receitas " + Recipes.ALL.size() + " ladrilhos " + Tiles.count() + " especies " + Species.TODAS.size());
        System.out.println("ladrilhos sem pintor: " + Tiles.semPintor()); System.out.println("loot inválido: " + Loot.conferir()); System.out.println("trocas inválidas: " + Trocas.conferir());
        List<String> ruim = new ArrayList<String>();
        for (Species s : Species.TODAS) { for (int i = 0; i < s.solta.length; i++) if (s.solta[i] instanceof String && Items.achar((String) s.solta[i]) == null) ruim.add(s.key + " solta " + s.solta[i]); if (s.come != null) for (String c : s.come) if (Items.achar(c) == null) ruim.add(s.key + " come " + c); if (s.corpo.mao != null && !s.corpo.mao.isEmpty() && Items.achar(s.corpo.mao) == null) ruim.add(s.key + " mao " + s.corpo.mao); }
        for (int i = 1; i < Blocks.total; i++) { Block b = Blocks.ALL[i]; if (b.solta != null && !b.solta.isEmpty() && Items.achar(b.solta) == null) ruim.add("bloco " + b.key + " solta " + b.solta); }
        for (com.triolevelup.sementerra.server.Conquistas.C c : com.triolevelup.sementerra.server.Conquistas.TODAS.values()) if (Items.achar(c.icone) == null) ruim.add("conquista " + c.nome + " usa " + c.icone);
        System.out.println("chaves inválidas: " + ruim);
        // itens que não têm receita nem outra fonte
        Set<Item> tem = new HashSet<Item>(); for (int i = 1; i < Blocks.total; i++) { Block b = Blocks.ALL[i]; if (b.solta != null) { if (!b.solta.isEmpty()) tem.add(Items.get(b.solta)); } }
        for (Species s : Species.TODAS) for (Object o : s.solta) if (o instanceof String && Items.achar((String) o) != null) tem.add(Items.get((String) o));
        for (Recipe r : Recipes.ALL) { tem.add(r.sai.item); if (r.extra != null) tem.add(r.extra.item); }
        StringBuilder sb = new StringBuilder(); int n = 0; for (Item i : Items.ALL) if (!tem.contains(i)) { sb.append(i.key).append(' '); n++; } System.out.println("sem receita/fonte direta (" + n + "): " + sb);
        Set<String> kb = new HashSet<String>(); for (Recipe r : Recipes.ALL) kb.add(r.est); System.out.println("estações: " + kb);
        // receitas de grade repetidas
        Map<String, Recipe> vis = new HashMap<String, Recipe>(); StringBuilder rp = new StringBuilder(); for (Recipe r : Recipes.ALL) { if (!r.est.equals("mao") && !r.est.equals("bancada")) continue; StringBuilder k = new StringBuilder(); if (r.cel != null) { k.append(r.w).append('x').append(r.h); for (Ingred g : r.cel) k.append('|').append(g == null ? "" : g.key); } else { List<String> l = new ArrayList<String>(); for (Ingred g : r.in) l.add(g.key + " " + g.n); Collections.sort(l); k.append(l); } Recipe o = vis.put(k.toString(), r); if (o != null) rp.append(o.sai.item.key).append('=').append(r.sai.item.key).append(' '); } System.out.println("grades repetidas: " + rp);
    }
}
