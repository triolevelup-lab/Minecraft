package com.triolevelup.sementerra.net;

import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.world.Chunk;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Ligação pela rede local: quadros [tamanho com bit de compressão][bytes], uma thread lendo e outra escrevendo. */
public final class ConnTcp extends Conn {
    private static final int COMP = 1 << 30, MAX = 48 << 20;
    private final Socket s;
    private final LinkedBlockingQueue<Object> sai = new LinkedBlockingQueue<Object>();
    private final AtomicInteger pend = new AtomicInteger();

    public ConnTcp(Socket s) throws IOException {
        this.s = s; s.setTcpNoDelay(true); s.setSoTimeout(30000); s.setSendBufferSize(1 << 18);
        final DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream(), 1 << 16)); final DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream(), 1 << 16));
        linha("rede-le", new Runnable() { public void run() { ler(in); } }); linha("rede-escreve", new Runnable() { public void run() { escrever(out); } });
    }

    public static ConnTcp conectar(String ip, int porta, int ms) throws IOException { Socket s = new Socket(); s.connect(new InetSocketAddress(ip, porta), ms); return new ConnTcp(s); }

    private static void linha(String n, Runnable r) { Thread t = new Thread(r, n); t.setDaemon(true); t.start(); }

    private void ler(DataInputStream in) {
        try {
            while (aberta) {
                int n = in.readInt(); boolean c = (n & COMP) != 0; n &= ~COMP; if (n < 0 || n > MAX) throw new IOException("quadro inválido");
                byte[] a = new byte[n]; in.readFully(a); if (c) a = CodChunk.expandir(a, 0, n);
                Buf b = new Buf(a); if (a.length > 0 && a[0] == Msg.CHUNK) { b.pos = 1; entregar(CodChunk.ler(b)); } else entregar(b);
            }
        } catch (Exception e) { fechar(e instanceof java.net.SocketTimeoutException ? "A conexão ficou muda por tempo demais" : "A conexão caiu"); }
    }

    private void escrever(DataOutputStream out) {
        try {
            while (aberta || !sai.isEmpty()) {
                Object o = sai.poll(1, TimeUnit.SECONDS); if (o == null) { out.flush(); continue; }
                Buf b; if (o instanceof Chunk) { b = new Buf(1 << 17); b.b(Msg.CHUNK); CodChunk.escrever((Chunk) o, b); } else b = (Buf) o;
                if (b.len > 700) { byte[] z = CodChunk.comprimir(b.a, b.len, 1); out.writeInt(z.length | COMP); out.write(z); } else { out.writeInt(b.len); out.write(b.a, 0, b.len); }
                pend.decrementAndGet(); if (sai.isEmpty()) out.flush();
            }
        } catch (Exception e) { fechar("A conexão caiu"); }
        try { out.flush(); s.close(); } catch (IOException e) { /* já fechado */ }
    }

    @Override public void manda(Object o) { if (!aberta) return; pend.incrementAndGet(); sai.add(o); }
    @Override public int fila() { return pend.get(); }
    @Override public void fechar(String m) { boolean era = aberta; super.fechar(m); if (era) linha("rede-fecha", new Runnable() { public void run() { try { Thread.sleep(400); s.close(); } catch (Exception e) { /* fim */ } } }); }
    public String endereco() { return s.getInetAddress().getHostAddress(); }
}
