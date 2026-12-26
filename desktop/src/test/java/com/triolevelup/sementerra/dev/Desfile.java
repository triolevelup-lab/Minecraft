package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.server.ServerPlayer;
import com.triolevelup.sementerra.server.WorldS;
import com.triolevelup.sementerra.util.Mth;
import java.util.ArrayList;
import java.util.List;

/**
 * Criaturas andando em formação, para filmar. desfile:bicho,bicho…:x,y,z:yaw:velocidade:por fileira:folga
 * Um número a mais no fim escolhe quem a câmera acompanha com segue:…:ator (contando de zero).
 * "semente" sorteia uma criatura e um número é o DNA dela. Quem voa vai um pouco acima do chão. Velocidade 0 deixa todo mundo parado no lugar.
 */
final class Desfile {
    private Desfile() {}
    /** Número da criatura que serve de guia para a câmera. */
    static volatile int ator = -1;
    static void pedir(final GameServer s, final String[] v) {
        s.tarefas.add(new Runnable() { @Override public void run() {
            ServerPlayer p = s.jogadores.get(0); WorldS w = (WorldS) p.w; String[] nomes = v[1].split(","); double[] c = Gravador.nums(v[2]); float yaw = Float.parseFloat(v[3]); double vel = Double.parseDouble(v[4]) / 20, folga = Double.parseDouble(v[6]); int col = Integer.parseInt(v[5]);
            final int guia = v.length > 7 ? Integer.parseInt(v[7]) : 0; int n = 0; double fundo = 0; for (int i = 0; i < nomes.length; i += col) {
                List<Ator> fila = new ArrayList<Ator>(); double larg = -folga, prof = 0; for (int k = i; k < i + col && k < nomes.length; k++) { Ator a = Ator.de(nomes[k], w); fila.add(a); larg += tam(a) + folga; prof = Math.max(prof, tam(a) * 1.35); }
                double l = -larg / 2 + (i / col % 2 == 1 ? 0.8 : 0); fundo += prof / 2; for (Ator a : fila) { a.lado = l + tam(a) / 2; l += tam(a) + folga; a.atras = fundo; a.cx = c[0]; a.cy = c[1]; a.cz = c[2]; a.rumo = yaw; a.vel = vel; a.y = c[1]; a.lugar(); a.px = a.x; a.py = a.y; a.pz = a.z; a.persistente = true; w.nascer(a); if (n++ == guia) ator = a.eid; } fundo += prof / 2 + folga;
            }
        } });
    }
    private static double tam(Mob m) { return Math.max(0.9, m.larg * 1.15); }

    static final class Ator extends Mob {
        double lado, atras, cx, cy, cz, vel, andou; float rumo;
        Ator(Species e) { super(e); }
        static Ator de(String n, WorldS w) { Ator a; if (n.equals("semente") || n.matches("-?[0-9]+")) { a = new Ator(Species.SEMENTE_); a.comDna(n.equals("semente") ? w.rng.nextLong() : Long.parseLong(n)); } else { Species e = Species.achar(n); if (e == null) throw new IllegalArgumentException("bicho " + n); a = new Ator(e); } return a; }
        void lugar() {
            double g = rumo * Mth.RAD, fx = Math.sin(g), fz = -Math.cos(g), d = andou - atras, X = cx + fx * d - fz * lado, Z = cz + fz * d + fx * lado; double alvo = chao(X, Z, y); if (anda == Species.VOA) alvo += 0.9 + 0.25 * Math.sin((idade + eid * 7) * 0.16);
            pos(X, vel == 0 || Math.abs(alvo - y) > 3 ? alvo : y + (alvo - y) * 0.35, Z); yaw = corpoYaw = rumo; pitch = 0; vx = vy = vz = 0; noChao = true;
        }
        private double chao(double X, double Z, double perto) { if (w == null) return perto; int bx = Mth.floor(X), bz = Mth.floor(Z), t = Mth.floor(anda == Species.VOA ? cy : perto) + 2; for (int k = t; k > t - 9; k--) { Block b = w.bloco(bx, k, bz); if (b.solido) return k + 1; } return perto; }
        @Override public void tick() { idade++; px = x; py = y; pz = z; pyaw = yaw; ppitch = pitch; pCorpoYaw = corpoYaw; andou += vel; lugar(); }
    }
}
