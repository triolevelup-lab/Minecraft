package com.triolevelup.sementerra.net;

import com.triolevelup.sementerra.util.Buf;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Encontra mundos abertos na mesma rede Wi-Fi. Três caminhos ao mesmo tempo, porque cada roteador bloqueia um diferente:
 * broadcast, multicast e pergunta direta a cada endereço da rede (/24).
 */
public final class Descoberta {
    private Descoberta() {}
    public static final int PORTA = 47777, PORTA_AVISO = 47778;
    private static final String GRUPO = "239.77.77.77";
    private static final int MAGIA = 0x53454D45; // "SEME"

    /** Um mundo visto na rede. */
    public static final class Mundo { public String ip, nome, dono, modo; public int porta, jogadores, versao; public long visto; public String id; }
    public interface Info { void preencher(Mundo m); }

    // ------------------------------------------------------------------ endereços deste aparelho
    public static List<InterfaceAddress> enderecos() {
        List<InterfaceAddress> l = new ArrayList<InterfaceAddress>();
        try { for (Enumeration<NetworkInterface> e = NetworkInterface.getNetworkInterfaces(); e != null && e.hasMoreElements(); ) { NetworkInterface n = e.nextElement(); if (!n.isUp() || n.isLoopback()) continue; for (InterfaceAddress a : n.getInterfaceAddresses()) if (a != null && a.getAddress() instanceof Inet4Address) l.add(a); } } catch (Exception e) { /* sem rede */ }
        return l;
    }
    /** IP mais provável do Wi-Fi (para mostrar na tela), ou null. */
    public static String meuIp() {
        String m = null; for (InterfaceAddress a : enderecos()) { String s = a.getAddress().getHostAddress(); if (a.getAddress().isSiteLocalAddress() && (m == null || s.startsWith("192.168."))) m = s; else if (m == null) m = s; } return m;
    }

    private static byte[] pacote(int tipo, Mundo m) { Buf b = new Buf(128).i(MAGIA).b(tipo); if (m != null) b.vi(m.versao).str(m.nome).str(m.dono).str(m.modo).vi(m.porta).vi(m.jogadores).str(m.id); return b.array(); }
    private static Mundo ler(DatagramPacket p) {
        try { Buf b = new Buf(java.util.Arrays.copyOf(p.getData(), p.getLength())); if (b.i() != MAGIA || b.b() != 2) return null; Mundo m = new Mundo(); m.versao = b.vi(); m.nome = b.str(); m.dono = b.str(); m.modo = b.str(); m.porta = b.vi(); m.jogadores = b.vi(); m.id = b.str(); m.ip = p.getAddress().getHostAddress(); m.visto = System.currentTimeMillis(); return m; } catch (RuntimeException e) { return null; }
    }
    private static void envia(DatagramSocket s, byte[] a, InetAddress d, int porta) { try { s.send(new DatagramPacket(a, a.length, d, porta)); } catch (Exception e) { /* rede sem rota: tenta os outros caminhos */ } }
    private static void espalha(DatagramSocket s, byte[] a, int porta) {
        try { envia(s, a, InetAddress.getByName("255.255.255.255"), porta); envia(s, a, InetAddress.getByName(GRUPO), porta); envia(s, a, InetAddress.getByName("127.0.0.1"), porta); } catch (Exception e) { /* sem rede */ }
        for (InterfaceAddress i : enderecos()) if (i.getBroadcast() != null) envia(s, a, i.getBroadcast(), porta);
    }

    // ------------------------------------------------------------------ anfitrião
    /** Responde a quem procura e se anuncia a cada segundo e meio. */
    public static final class Anuncio {
        private volatile boolean vivo = true; private DatagramSocket s; private final Info info;
        public Anuncio(Info info) {
            this.info = info; Thread t = new Thread(new Runnable() { public void run() { roda(); } }, "lan-anuncio"); t.setDaemon(true); t.start();
        }
        private Mundo mundo() { Mundo m = new Mundo(); m.versao = Msg.VERSAO; m.nome = m.dono = m.modo = m.id = ""; info.preencher(m); return m; }
        private void roda() {
            try {
                MulticastSocket ms = new MulticastSocket(null); ms.setReuseAddress(true); ms.bind(new InetSocketAddress(PORTA)); s = ms; try { ms.joinGroup(InetAddress.getByName(GRUPO)); } catch (Exception e) { /* sem multicast */ }
                s.setBroadcast(true); s.setSoTimeout(500);
            } catch (Exception e) { try { s = new DatagramSocket(); s.setBroadcast(true); s.setSoTimeout(500); } catch (Exception f) { return; } }
            long prox = 0; byte[] a = new byte[512];
            while (vivo) {
                long t = System.currentTimeMillis(); if (t >= prox) { prox = t + 1500; espalha(s, pacote(2, mundo()), PORTA_AVISO); }
                try { DatagramPacket p = new DatagramPacket(a, a.length); s.receive(p); Buf b = new Buf(a, p.getLength()); if (p.getLength() >= 5 && b.i() == MAGIA && b.b() == 1) envia(s, pacote(2, mundo()), p.getAddress(), p.getPort()); } catch (Exception e) { /* tempo esgotado: volta a anunciar */ }
            }
            s.close();
        }
        public void parar() { vivo = false; }
    }

    // ------------------------------------------------------------------ quem procura
    public static final class Busca {
        private volatile boolean vivo = true; private final Map<String, Mundo> achados = new LinkedHashMap<String, Mundo>();
        public Busca() { linha("lan-pergunta", true); linha("lan-escuta", false); }
        private void linha(String n, final boolean pergunta) { Thread t = new Thread(new Runnable() { public void run() { if (pergunta) pergunta(); else escuta(); } }, n); t.setDaemon(true); t.start(); }
        private void guarda(Mundo m) { if (m == null) return; synchronized (achados) { String k = m.id; Mundo v = achados.get(k); if (v != null && (v.ip.startsWith("127.") ? false : m.ip.startsWith("127."))) { v.visto = m.visto; v.jogadores = m.jogadores; return; } achados.put(k, m); } }
        private void pergunta() {
            DatagramSocket s; try { s = new DatagramSocket(); s.setBroadcast(true); s.setSoTimeout(60); } catch (Exception e) { return; }
            byte[] q = pacote(1, null), a = new byte[512]; long prox = 0; int volta = 0;
            while (vivo) {
                long t = System.currentTimeMillis();
                if (t >= prox) {
                    prox = t + 1500; espalha(s, q, PORTA);
                    if (volta++ % 3 == 0) for (InterfaceAddress i : enderecos()) { byte[] ip = i.getAddress().getAddress(); for (int k = 1; k < 255 && vivo; k++) { byte[] d = ip.clone(); d[3] = (byte) k; try { envia(s, q, InetAddress.getByAddress(d), PORTA); } catch (Exception e) { break; } if (k % 32 == 0) recebe(s, a); } }
                }
                recebe(s, a);
            }
            s.close();
        }
        private void recebe(DatagramSocket s, byte[] a) { try { while (true) { DatagramPacket p = new DatagramPacket(a, a.length); s.receive(p); guarda(ler(p)); } } catch (Exception e) { /* nada agora */ } }
        private void escuta() {
            try {
                MulticastSocket ms = new MulticastSocket(null); ms.setReuseAddress(true); ms.bind(new InetSocketAddress(PORTA_AVISO)); try { ms.joinGroup(InetAddress.getByName(GRUPO)); } catch (Exception e) { /* sem multicast */ } ms.setSoTimeout(500); byte[] a = new byte[512];
                while (vivo) try { DatagramPacket p = new DatagramPacket(a, a.length); ms.receive(p); guarda(ler(p)); } catch (java.net.SocketTimeoutException e) { /* segue ouvindo */ }
                ms.close();
            } catch (Exception e) { /* porta ocupada: a pergunta direta resolve */ }
        }
        /** Mundos vistos nos últimos segundos. */
        public List<Mundo> lista() { List<Mundo> l = new ArrayList<Mundo>(); long t = System.currentTimeMillis(); synchronized (achados) { for (Mundo m : achados.values()) if (t - m.visto < 7000) l.add(m); } return l; }
        public void parar() { vivo = false; }
    }
}
