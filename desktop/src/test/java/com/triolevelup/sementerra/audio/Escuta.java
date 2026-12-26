package com.triolevelup.sementerra.audio;

import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Items;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;

/** Mede todos os efeitos sonoros e instrumentos: silêncio, saturação, estalo no começo ou no fim e desvio. */
public final class Escuta {
    static int ruins; static double tempo;
    static synchronized void olha(String nome, short[] a, boolean volta, double ms) {
        tempo += ms; if (a == null || a.length < 40) { ruins++; System.out.println("  VAZIO " + nome); return; } double pico = 0, soma = 0, q = 0; int sat = 0; for (short s : a) { double v = s / 32768.0; pico = Math.max(pico, Math.abs(v)); soma += v; q += v * v; if (Math.abs(s) >= 32700) sat++; } double rms = Math.sqrt(q / a.length), dc = soma / a.length, fim = 0; for (int i = a.length - 12; i < a.length; i++) fim = Math.max(fim, Math.abs(a[i] / 32768.0));
        String p = ""; if (pico < 0.05) p += " QUASE MUDO"; if (sat > 24) p += " SATURADO(" + sat + ")"; if (Math.abs(dc) > 0.03) p += " DESVIO"; if (!volta && fim > 0.06) p += " ESTALO NO FIM(" + (int) (fim * 100) + "%)"; if (!volta && Math.abs(a[0] / 32768.0) > 0.12) p += " ESTALO NO COMEÇO"; if (volta && Math.abs(a[0] - a[a.length - 1]) > 9000) p += " EMENDA"; if (a.length > 44100 * 12) p += " LONGO";
        if (!p.isEmpty()) { ruins++; System.out.printf(Locale.ROOT, "  %-28s pico %.2f rms %.3f %.2fs%s%n", nome, pico, rms, a.length / 22050.0, p); }
    }
    public static void main(String[] z) throws Exception {
        Items.init(); Species.init(); ExecutorService e = Executors.newFixedThreadPool(4); final int[] n = new int[1]; Set<Integer> laco = new HashSet<Integer>(Arrays.asList(Som.CHUVA, Som.MAQUINA, Som.MOTOR, Som.VENTO, Som.FOGO)); List<Object[]> l = new ArrayList<Object[]>();
        for (int i = 0; i < 48; i++) l.add(new Object[]{(i < 16 ? "passo" : i < 32 ? "quebra" : "coloca") + i % 16, i}); for (Field f : Som.class.getFields()) { int v = f.getInt(null); if (v >= 48 && v < 1000) l.add(new Object[]{f.getName(), v}); } for (int i = 0; i < Species.TODAS.size(); i++) for (int k = 0; k < 3; k++) if (Sons.fazer(Som.VOZ + i * 3, 0).length > 1) l.add(new Object[]{Species.TODAS.get(i).nome + (k == 0 ? "" : k == 1 ? " dor" : " morte"), Som.VOZ + i * 3 + k});
        for (final Object[] o : l) for (int v = 0; v < 2; v++) { final int V = v; n[0]++; e.execute(new Runnable() { @Override public void run() { try { long t = System.nanoTime(); short[] a = Sons.fazer((Integer) o[1], V); olha(o[0] + "#" + V, a, laco.contains(o[1]), (System.nanoTime() - t) / 1e6); } catch (Throwable f) { synchronized (Escuta.class) { ruins++; System.out.println("  FALHOU " + o[0] + " " + f); } } } }); }
        for (int i = 0; i < 40; i++) { final int I = i; n[0]++; e.execute(new Runnable() { @Override public void run() { try { long t = System.nanoTime(); short[] a = Musica.instrumento(I); if (a != null) olha("instrumento" + I, a, Musica.segura(I), (System.nanoTime() - t) / 1e6); } catch (ArrayIndexOutOfBoundsException f) { /* acabou a lista */ } catch (Throwable f) { System.out.println("instrumento " + I + " " + f); } } }); }
        e.shutdown(); e.awaitTermination(100, TimeUnit.SECONDS); System.out.println(n[0] + " sons medidos, " + ruins + " com problema, " + (int) (tempo / n[0] * 10) / 10.0 + " ms cada");
    }
}
