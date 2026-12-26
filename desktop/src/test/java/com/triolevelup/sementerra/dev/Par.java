package com.triolevelup.sementerra.dev;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Duas gravações no mesmo compasso, para mostrar dois aparelhos no mesmo mundo. Quem tem o servidor anda primeiro e avisa; o outro
 * espera o aviso, desenha o quadro dele e responde. Passos: par:porta (anfitrião) e par:endereço:porta (convidado).
 */
final class Par {
    final boolean dono; private final DataInputStream in; private final DataOutputStream out;
    Par(String[] v) {
        try {
            dono = v.length == 2; Socket s = null; if (dono) { ServerSocket q = new ServerSocket(Integer.parseInt(v[1])); q.setSoTimeout(90000); s = q.accept(); q.close(); }
            else for (int i = 0; s == null; i++) try { s = new Socket(v[1], Integer.parseInt(v[2])); } catch (IOException e) { if (i > 300) throw e; Thread.sleep(200); }
            s.setTcpNoDelay(true); s.setSoTimeout(90000); in = new DataInputStream(s.getInputStream()); out = new DataOutputStream(s.getOutputStream());
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    /** Antes de desenhar: o mundo já andou, e as notícias dele têm um instante para atravessar a rede. */
    void antes() { try { if (dono) out.write(1); else { in.readByte(); Thread.sleep(25); } } catch (Exception e) { throw new IllegalStateException(e); } }
    void depois() { try { if (dono) in.readByte(); else out.write(1); } catch (IOException e) { throw new IllegalStateException(e); } }
}
