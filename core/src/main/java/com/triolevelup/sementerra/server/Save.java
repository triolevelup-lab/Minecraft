package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.net.CodChunk;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Section;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * Pasta de um mundo: mundo.dat, jogadores/*.dat e dimN/rX.Z/cX.Z.dat (só colunas alteradas).
 * Tudo é comprimido e trocado de uma vez (arquivo temporário + renomear), então uma queda de energia não estraga o mundo.
 */
public final class Save {
    public final File pasta;
    private final ExecutorService disco = Executors.newSingleThreadExecutor(new ThreadFactory() { @Override public Thread newThread(Runnable r) { Thread t = new Thread(r, "disco"); t.setDaemon(true); return t; } });
    /** O que ainda não chegou ao disco (para ler de volta sem esperar). */
    private final ConcurrentHashMap<String, byte[]> pendente = new ConcurrentHashMap<String, byte[]>();
    public volatile String erro;

    public Save(File pasta) { this.pasta = pasta; pasta.mkdirs(); }

    // ------------------------------------------------------------------ arquivos
    private void gravar(final String nome, final byte[] cru) {
        pendente.put(nome, cru);
        disco.execute(new Runnable() { @Override public void run() {
            byte[] a = pendente.get(nome); if (a != cru) return; // já existe versão mais nova na fila
            try { escrever(new File(pasta, nome), CodChunk.comprimir(a, a.length, 4)); } catch (IOException e) { erro = "Não foi possível salvar: " + e.getMessage(); }
            pendente.remove(nome, cru);
        } });
    }
    private static void escrever(File f, byte[] a) throws IOException {
        f.getParentFile().mkdirs(); File t = new File(f.getPath() + ".tmp"); FileOutputStream o = new FileOutputStream(t); try { o.write(a); o.getFD().sync(); } finally { o.close(); }
        if (!t.renameTo(f)) { f.delete(); if (!t.renameTo(f)) throw new IOException(f.getName()); }
    }
    private byte[] ler(String nome) {
        byte[] p = pendente.get(nome); if (p != null) return p; return lerArquivo(new File(pasta, nome));
    }
    private static byte[] lerArquivo(File f) {
        if (!f.isFile()) { f = new File(f.getPath() + ".tmp"); if (!f.isFile()) return null; } // desligou bem na troca: o novo já estava inteiro
        try { FileInputStream i = new FileInputStream(f); try { byte[] a = new byte[(int) f.length()]; int n = 0; while (n < a.length) { int k = i.read(a, n, a.length - n); if (k < 0) break; n += k; } return CodChunk.expandir(a, 0, n); } finally { i.close(); } } catch (IOException e) { return null; }
    }
    /** Roda r quando tudo o que já foi pedido estiver no disco. */
    void depois(Runnable r) { try { disco.execute(r); } catch (java.util.concurrent.RejectedExecutionException e) { r.run(); } }
    /** Espera tudo chegar ao disco. */
    public void fechar() { disco.shutdown(); try { disco.awaitTermination(60, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }

    // ------------------------------------------------------------------ dados gerais
    public Data lerDados(String nome) { byte[] a = ler(nome); return a == null ? null : lerSeguro(a); }
    private static Data lerSeguro(byte[] a) { try { return Data.read(new Buf(a)); } catch (RuntimeException e) { return null; } }
    public void gravarDados(String nome, Data d) { Buf b = new Buf(1024); d.write(b); gravar(nome, b.array()); }
    /** Ficha de um mundo salvo (para a lista de mundos), sem abri-lo. */
    public static Data ficha(File pasta) { byte[] a = lerArquivo(new File(pasta, "mundo.dat")); return a == null ? null : lerSeguro(a); }
    public static void gravarFicha(File pasta, Data d) throws IOException { Buf b = new Buf(1024); d.write(b); escrever(new File(pasta, "mundo.dat"), CodChunk.comprimir(b.a, b.len, 4)); }
    /** Nome de arquivo seguro para um apelido. */
    public static String limpo(String s) { StringBuilder b = new StringBuilder(); for (char c : s.toLowerCase().toCharArray()) b.append(c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '-' ? "" + c : "_" + Integer.toHexString(c)); return b.length() == 0 ? "_" : b.toString(); }

    // ------------------------------------------------------------------ chunks
    private static String arq(int dim, int cx, int cz) { return "dim" + dim + "/r" + (cx >> 5) + "." + (cz >> 5) + "/c" + cx + "." + cz + ".dat"; }

    public void gravarChunk(int dim, Chunk c, List<Data> bes, List<Data> ents, List<Data> agenda) {
        Buf b = new Buf(1 << 16); int m = 0; for (int i = 0; i < 16; i++) if (c.sec[i] != null && c.sec[i].cheios > 0) m |= 1 << i;
        short[] mapa = new short[Blocks.MAX]; java.util.Arrays.fill(mapa, (short) -1); ArrayList<String> pal = new ArrayList<String>();
        for (int s = 0; s < 16; s++) if ((m & 1 << s) != 0) for (short id : c.sec[s].id) if (mapa[id] < 0) { mapa[id] = (short) pal.size(); pal.add(Blocks.ALL[id].key); }
        b.b(1).s(m).bool(c.povoado).bytes(c.bioma, 0, 256).vi(pal.size()); for (String k : pal) b.str(k);
        byte[] t = new byte[4096];
        for (int s = 0; s < 16; s++) if ((m & 1 << s) != 0) { Section q = c.sec[s]; for (int i = 0; i < 4096; i++) t[i] = (byte) mapa[q.id[i]]; b.bytes(t, 0, 4096); if (pal.size() > 256) { for (int i = 0; i < 4096; i++) t[i] = (byte) (mapa[q.id[i]] >> 8); b.bytes(t, 0, 4096); } b.bytes(q.meta, 0, 4096); }
        lista(b, bes); lista(b, ents); lista(b, agenda); gravar(arq(dim, c.cx, c.cz), b.array());
    }
    private static void lista(Buf b, List<Data> l) { b.vi(l.size()); for (Data d : l) d.write(b); }
    private static List<Data> lista(Buf b) { int n = b.vi(); List<Data> l = new ArrayList<Data>(n); for (int i = 0; i < n; i++) l.add(Data.read(b)); return l; }

    /** Coluna salva (sem luz) ou null se nunca foi alterada. */
    public Chunk lerChunk(int dim, int cx, int cz, boolean ceu) {
        byte[] a = ler(arq(dim, cx, cz)); if (a == null) return null;
        try {
            Buf b = new Buf(a); b.b(); int m = b.us(); Chunk c = new Chunk(cx, cz); c.ceuPadrao = ceu; c.povoado = b.bool(); System.arraycopy(a, b.pos, c.bioma, 0, 256); b.pos += 256;
            int n = b.vi(); short[] mapa = new short[n]; for (int i = 0; i < n; i++) { Block q = Blocks.achar(b.str()); mapa[i] = (short) (q == null ? 0 : q.id); }
            for (int s = 0; s < 16; s++) if ((m & 1 << s) != 0) { Section q = c.novaSecao(s); int p = b.pos; for (int i = 0; i < 4096; i++) q.id[i] = mapa[a[p + i] & 255 | (n > 256 ? (a[p + 4096 + i] & 255) << 8 : 0)]; b.pos += n > 256 ? 8192 : 4096; System.arraycopy(a, b.pos, q.meta, 0, 4096); b.pos += 4096; q.recontar(); }
            c.beDados = lista(b); c.nascer = lista(b); c.agenda = lista(b); c.modificado = false; c.recalcTopos(); return c;
        } catch (RuntimeException e) { return null; }
    }

    /** Apaga uma pasta de mundo inteira. */
    public static void apagar(File f) { File[] l = f.listFiles(); if (l != null) for (File q : l) apagar(q); f.delete(); }
}
