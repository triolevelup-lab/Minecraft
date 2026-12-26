package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.net.ConnTcp;
import com.triolevelup.sementerra.net.Descoberta;
import com.triolevelup.sementerra.net.Msg;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/** Porta aberta para a rede local: aceita jogadores e anuncia o mundo. */
final class Rede {
    final int porta; private final ServerSocket ss; private final Descoberta.Anuncio anuncio; private volatile boolean viva = true;

    Rede(final GameServer s) throws IOException {
        ServerSocket q = null; IOException ult = null; for (int k = 0; k < 20 && q == null; k++) try { q = new ServerSocket(); q.setReuseAddress(true); q.bind(new InetSocketAddress(Descoberta.PORTA + k)); } catch (IOException e) { ult = e; q = null; }
        if (q == null) { q = new ServerSocket(0); if (q.getLocalPort() <= 0) throw ult; } ss = q; porta = ss.getLocalPort(); final String id = Long.toHexString(System.nanoTime() ^ s.seed);
        Thread t = new Thread(new Runnable() { @Override public void run() { while (viva) try { Socket c = ss.accept(); s.chegou(new ConnTcp(c)); } catch (IOException e) { if (viva) try { Thread.sleep(200); } catch (InterruptedException f) { return; } } } }, "lan-porta"); t.setDaemon(true); t.start();
        anuncio = new Descoberta.Anuncio(new Descoberta.Info() { @Override public void preencher(Descoberta.Mundo m) { m.nome = s.nome; m.dono = s.dono; m.modo = s.nomeModo(); m.porta = porta; m.jogadores = s.quantos; m.versao = Msg.VERSAO; m.id = id; } });
    }
    void fechar() { viva = false; anuncio.parar(); try { ss.close(); } catch (IOException e) { /* já fechada */ } }
}
