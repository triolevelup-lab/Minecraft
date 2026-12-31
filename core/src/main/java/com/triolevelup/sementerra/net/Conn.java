package com.triolevelup.sementerra.net;

import com.triolevelup.sementerra.util.Buf;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Ligação entre um cliente e o servidor. Mensagens são {@link Buf}; colunas de blocos viajam como objetos já copiados. */
public abstract class Conn {
    private final ConcurrentLinkedQueue<Object> chegou = new ConcurrentLinkedQueue<Object>();
    protected volatile boolean aberta = true;
    public volatile String motivo = "";
    /** Avisado, em qualquer thread, quando chega algo. */
    public volatile Runnable acorda;

    public abstract void manda(Object o);
    /** Próxima mensagem (Buf ou Chunk) ou null. */
    public Object recebe() { return chegou.poll(); }
    protected void entregar(Object o) { if (o instanceof Buf) ((Buf) o).hora = System.nanoTime(); chegou.add(o); Runnable r = acorda; if (r != null) r.run(); }
    public boolean aberta() { return aberta; }
    /** Ainda há mensagens esperando leitura? */
    public boolean pendente() { return !chegou.isEmpty(); }
    public void fechar(String m) { if (!aberta) return; aberta = false; if (motivo.isEmpty()) motivo = m == null ? "" : m; Runnable r = acorda; if (r != null) r.run(); }
    /** Quantidade aproximada de dados ainda não enviados (para não afogar redes lentas). */
    public int fila() { return 0; }
    public boolean local() { return false; }

    /** Começa uma mensagem do tipo dado. */
    public static Buf msg(int tipo) { return new Buf(32).b(tipo); }

    // ------------------------------------------------------------------ mesmo aparelho
    /** Par de ligações em memória: [0] fica com o cliente, [1] com o servidor. */
    public static Conn[] par() { Local a = new Local(), b = new Local(); a.outro = b; b.outro = a; return new Conn[]{a, b}; }

    private static final class Local extends Conn {
        Local outro;
        @Override public void manda(Object o) { if (!aberta) return; if (o instanceof Buf) { Buf b = (Buf) o; o = new Buf(b.a, b.len); } outro.entregar(o); }
        @Override public void fechar(String m) { super.fechar(m); if (outro.aberta) { outro.motivo = motivo; outro.fechar(m); } }
        @Override public boolean local() { return true; }
    }
}
