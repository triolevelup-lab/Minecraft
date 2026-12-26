package com.triolevelup.sementerra.dev;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Matrix4;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Armor;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.model.Anima;
import com.triolevelup.sementerra.model.Fabrica;
import com.triolevelup.sementerra.model.Modelo;
import com.triolevelup.sementerra.render.Atlas;
import com.triolevelup.sementerra.render.Cena;
import com.triolevelup.sementerra.render.Gfx;
import com.triolevelup.sementerra.util.Rng;

/** Folha de contato das criaturas: Bichos saida.png [especies|dna|gente|armas|chave|lista:a,b,dna5] inicio qtd colunas celula pose giro. A pose "anima:N" grava N quadros de um passo completo (saida_00.png…). */
public final class Bichos {
    public static void main(final String[] a) {
        final String saida = a[0], tipo = a[1]; final int ini = Integer.parseInt(a[2]), qtd = Integer.parseInt(a[3]), col = Integer.parseInt(a[4]), cel = Integer.parseInt(a[5]); final String pose = a.length > 6 ? a[6] : "parado"; final float giro = a.length > 7 ? Float.parseFloat(a[7]) : 145; final int lin = (qtd + col - 1) / col;
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration(); c.setWindowedMode(col * cel, lin * cel); c.setInitialVisible(true); new Lwjgl3Application(new ApplicationAdapter() {
            @Override public void create() {
                Species.init(); Atlas.pintar(); Gfx.iniciar(); Cena ce = new Cena(); int W = col * cel, H = lin * cel; GL20 gl = Gdx.gl20; gl.glViewport(0, 0, W, H); gl.glClearColor(0.52f, 0.66f, 0.78f, 1); gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT); gl.glEnable(GL20.GL_DEPTH_TEST); gl.glDepthFunc(GL20.GL_LEQUAL); Matrix4 m = new Matrix4().setToOrtho(0, W, 0, H, -4000, 4000); StringBuilder nomes = new StringBuilder();
                final String[] lista = tipo.startsWith("lista:") ? tipo.substring(6).split(",") : null; int quadros = pose.startsWith("anima:") ? Integer.parseInt(pose.substring(6)) : 1;
                for (int qd = 0; qd < quadros; qd++) { float an = qd / (float) quadros; gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
                for (int i = 0; i < qtd; i++) {
                    int k = ini + i; Modelo mo; Anima.Ficha f = new Anima.Ficha(); f.limpar(); f.t = 1.7f; f.ind = 0.3f; f.esp = 0.4f; Mob mb = null; com.triolevelup.sementerra.entity.Player veste = null; String nome; float larg, alt;
                    boolean dn = tipo.equals("dna") || lista != null && lista[i].startsWith("dna"); if (dn) { long d = Rng.mix((lista != null ? Integer.parseInt(lista[i].substring(3)) : k) * 7919L + 5); mb = Species.criarDna(d); mo = ce.criaturas.modelo(mb); nome = Genome.nome(d); larg = mb.larg; alt = mb.alt; }
                    else if (tipo.equals("gente")) { mo = Fabrica.de(Fabrica.pessoa(Fabrica.sortear(k * 31L + 7))); nome = "pessoa" + k; larg = 0.8f; alt = 1.9f; }
                    else if (tipo.equals("armas")) { mo = Fabrica.de(Fabrica.pessoa(Fabrica.sortear(9 + k))); final Armor ar = Armor.TODAS.get(k % Armor.TODAS.size()); nome = ar.key; larg = 1; alt = 2.1f; veste = new com.triolevelup.sementerra.entity.Player() {}; for (int q = 0; q < 4; q++) veste.armadura[q] = new ItemStack(ar.pecas[q], 1); veste.inv.set(0, new ItemStack(com.triolevelup.sementerra.item.Swords.TODAS.get(k * 3 % com.triolevelup.sementerra.item.Swords.TODAS.size()), 1)); }
                    else { Species s = tipo.equals("especies") ? Species.TODAS.get(k % Species.TODAS.size()) : Species.get(lista != null ? lista[i] : tipo); mb = new Mob(s); mo = ce.criaturas.modelo(mb); nome = s.key; larg = s.larg; alt = s.alt; f.voando = s.anda == Species.VOA; f.nadando = s.anda == Species.NADA; f.noChao = !f.voando; f.hostil = s.indole == Species.HOSTIL; f.pasta = s.indole == 0; }
                    if (tipo.length() > 3 && qtd > 1 && !tipo.equals("especies") && !tipo.equals("gente") && !tipo.equals("armas") && lista == null) { f.t = i * 0.13f; f.fase = i * 1.1f; }
                    if (quadros > 1) { f.t = 1.7f + i * 0.37f + an * 2; f.fase = i * 0.9f + an * com.triolevelup.sementerra.util.Mth.TAU * (mb != null && (mb.alt > 2 || mb.larg > 1.6f) ? 1 : 2); f.amp = 0.75f; f.vel = 0.15f; if (mb != null) { Species z = mb.esp; f.voando = z.anda == Species.VOA; f.nadando = z.anda == Species.NADA; f.noChao = !f.voando; } }
                    if (pose.equals("anda")) { f.amp = 0.9f; f.fase = 2.2f + i * 0.9f; f.vel = 0.15f; } else if (pose.equals("ataca")) { f.golpe = 0.4f; f.raivoso = true; f.est = 2; f.estT = 0.4f; } else if (pose.equals("senta")) f.sentado = true; else if (pose.equals("chao")) { f.voando = false; f.noChao = true; } else if (pose.equals("prepara")) { f.est = 1; f.estT = 0.5f; f.raivoso = true; } else if (pose.equals("magia")) { f.est = 3; f.estT = 0.5f; } else if (pose.equals("arco")) { f.arco = true; f.arcoF = 0.8f; }
                    float esc = mb != null ? mb.corpo.escala * (mo.corpo.plano == 10 ? 0.9375f : 1) : 0.9375f, tam = Math.max(alt * 1.35f, Math.max(larg * 1.5f, 0.3f)); if (mo.corpo.plano == 9 || mo.corpo.plano == 4) tam = Math.max(tam, (mo.corpo.cc + mo.corpo.ct + mo.corpo.nc) / 16 * esc * 1.0f); float px = cel * 0.70f / tam / 16 * esc; int cx = i % col, cy = lin - 1 - i / col; ce.criaturas.mostrar(mo, f, m, cx * cel + cel / 2f, cy * cel + cel * 0.16f, px, giro, 14, veste, mb); nomes.append(k).append(' ').append(nome).append(i % col == col - 1 ? "\n" : "  ");
                }
                Pixmap p = Pixmap.createFromFrameBuffer(0, 0, W, H); java.nio.ByteBuffer b = p.getPixels(); for (int q = 3; q < b.capacity(); q += 4) b.put(q, (byte) 255); PixmapIO.writePNG(Gdx.files.absolute(quadros > 1 ? saida.replace(".png", String.format("_%02d.png", qd)) : saida), p, 1, true); p.dispose(); if (qd == 0) System.out.println(nomes); } System.out.flush(); Runtime.getRuntime().halt(0);
            }
        }, c);
    }
}
