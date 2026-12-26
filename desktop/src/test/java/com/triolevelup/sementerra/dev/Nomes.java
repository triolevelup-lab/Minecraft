package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Items;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Confere se os nomes entre aspas de um arquivo-fonte existem como bloco, item ou espécie. */
public final class Nomes {
    public static void main(String[] a) throws Exception {
        Items.init(); for (String f : a) {
            String s = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(f)), "UTF-8"); Matcher m = Pattern.compile("\"([a-z][a-z0-9_]{3,})\"").matcher(s); java.util.TreeSet<String> r = new java.util.TreeSet<String>(); while (m.find()) { String k = m.group(1); if (Blocks.achar(k) == null && !tem(k) && Species.achar(k) == null) { int n = 1; for (int i = 0; i < m.start(); i++) if (s.charAt(i) == '\n') n++; r.add(k + ":" + n); } } System.out.println(f.substring(f.lastIndexOf('/') + 1) + " " + r);
        }
    }
    private static boolean tem(String k) { try { return Items.get(k) != null; } catch (RuntimeException e) { return false; } }
}
