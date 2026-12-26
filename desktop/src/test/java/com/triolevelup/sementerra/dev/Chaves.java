package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.*;
import com.triolevelup.sementerra.item.*;

/** Chaves de blocos (b) ou itens (i) resumidas: famílias de cor e de madeira aparecem uma vez só. */
public final class Chaves {
    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); Items.init(); java.util.LinkedHashMap<String, Integer> l = new java.util.LinkedHashMap<String, Integer>(); java.util.List<String> k = new java.util.ArrayList<String>();
        if (a[0].equals("b")) { for (Block b : Blocks.ALL) if (b != null) k.add(b.key); } else for (Item i : Items.ALL) if (i.bloco == null) k.add(i.key);
        for (String s : k) { for (String c : Blocks.COR) if (s.endsWith("_" + c)) { s = s.substring(0, s.length() - c.length()) + "<cor>"; break; } for (Blocks.Madeira m : Blocks.MADEIRAS) if (s.startsWith(m.key + "_")) { s = "<mad>" + s.substring(m.key.length()); break; } s = s.replaceAll("_(laje|escada|muro|parede)$", "#"); Integer n = l.get(s); l.put(s, n == null ? 1 : n + 1); }
        StringBuilder o = new StringBuilder(); for (java.util.Map.Entry<String, Integer> e : l.entrySet()) if (a.length < 2 || e.getKey().matches(a[1])) o.append(e.getKey()).append(e.getValue() > 1 ? "·" + e.getValue() : "").append(' '); System.out.println(o);
    }
}
