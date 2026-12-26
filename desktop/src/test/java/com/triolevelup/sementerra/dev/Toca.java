package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.Opcoes;
import com.triolevelup.sementerra.audio.Audio;
import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Música do jogo num arquivo .s16 (32 kHz, dois canais): Toca estilo semente segundos arquivo. Com "motivos de ate", mostra a melodia de várias sementes. */
public final class Toca {
    public static void main(String[] a) throws Exception {
        Class<?> m = Class.forName("com.triolevelup.sementerra.audio.Musica"); Method compor = m.getDeclaredMethod("compor", int.class, long.class); compor.setAccessible(true); int est = Integer.parseInt(a[0]);
        if (a[1].equals("motivos")) { for (long s = Long.parseLong(a[2]); s <= Long.parseLong(a[3]); s++) System.out.println(s + ": " + motivo(compor.invoke(null, est, s))); return; }
        Audio au = new Audio(); au.preparar(); Opcoes o = Opcoes.class.getDeclaredConstructor().newInstance(); o.musica = 1; o.geral = 1; au.volumes(o); Method pede = Audio.class.getDeclaredMethod("compor", int.class, long.class, boolean.class), bloco = Audio.class.getDeclaredMethod("bloco"); pede.setAccessible(true); bloco.setAccessible(true); Field mu = Audio.class.getDeclaredField("musica"); mu.setAccessible(true); pede.invoke(au, est, Long.parseLong(a[1]), false); while (mu.get(au) == null) Thread.sleep(20);
        long total = (long) (Double.parseDouble(a[2]) * 32000); OutputStream s = new BufferedOutputStream(new FileOutputStream(a[3])); for (long n = 0; n < total; ) { short[] b = (short[]) bloco.invoke(au); for (short v : b) { s.write(v); s.write(v >> 8); } n += b.length / 2; } s.close(); System.exit(0);
    }
    private static final String[] NOTA = {"do", "do#", "ré", "ré#", "mi", "fá", "fá#", "sol", "sol#", "lá", "lá#", "si"};
    private static String motivo(Object p) throws Exception {
        Field f = p.getClass().getDeclaredField("n"); f.setAccessible(true); StringBuilder b = new StringBuilder(); Object[] n = (Object[]) f.get(p); double comp = 240 / 122.0 * 32000; int ult = -1; for (Object q : n) { Class<?> c = q.getClass(); int inst = campo(c, q, "inst").intValue(), t = campo(c, q, "t").intValue(); if (inst != 4 && inst != 7) continue; float v = campo(c, q, "vol").floatValue(); if (inst == 7 && v < 0.25f) continue; int k = (int) ((t + 600) / comp); if (k >= 12) break; if (k != ult) { b.append(k % 4 == 0 ? "\n   " : " | "); ult = k; } int midi = (int) Math.round(Math.log(campo(c, q, "passo").floatValue()) / Math.log(2) * 12) + (inst == 4 ? 72 : 64); b.append(Math.round((t - k * comp) / (comp / 16))).append(NOTA[midi % 12]).append(midi / 12 - 1).append(' '); } return b.toString();
    }
    private static Number campo(Class<?> c, Object o, String n) throws Exception { Field f = c.getDeclaredField(n); f.setAccessible(true); Object v = f.get(o); return (Number) v; }
}
