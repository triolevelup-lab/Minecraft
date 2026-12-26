package com.triolevelup.sementerra.render;

import com.badlogic.gdx.math.Matrix4;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.model.Modelo;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;

/** A mão (e o que ela segura) em primeira pessoa. */
final class Mao {
    private final Cena c; private final float[] t = M.nova(), b = M.nova(); private final Matrix4 vp = new Matrix4(), tmp = new Matrix4(); private ItemStack atual, atualE; private float sobe = 1, sobeE = 1, atrasoX, atrasoY; private Item antes, antesE;
    Mao(Cena c) { this.c = c; }

    void desenhar(Eu eu, float alfa, float dt, float aspecto) {
        ItemStack s = eu.naMao(), e = eu.segunda.get(0); Item it = s == null ? null : s.item, ie = e == null ? null : e.item; if (it != antes) { sobe -= dt * 7; if (sobe <= 0) { antes = it; atual = s; } } else { atual = s; sobe = Math.min(1, sobe + dt * 6); } if (ie != antesE) { sobeE -= dt * 7; if (sobeE <= 0) { antesE = ie; atualE = e; } } else { atualE = e; sobeE = Math.min(1, sobeE + dt * 6); } sobe = Math.max(0, sobe); sobeE = Math.max(0, sobeE);
        atrasoX += (Mth.wrap(eu.yaw - eu.pyaw) * 0.12f - atrasoX) * Math.min(1, dt * 9); atrasoY += ((eu.pitch - eu.ppitch) * 0.12f - atrasoY) * Math.min(1, dt * 9);
        float bf = Mth.lerp(eu.pBalancoF, eu.balancoF, alfa), ba = Mth.lerp(eu.pBalanco, eu.balanco, alfa); vp.setToProjection(0.05f, 20, 70, aspecto); vp.mul(tmp.setToTranslation(Mth.sin(bf * Mth.PI) * ba * 0.35f - Mth.clamp(atrasoX, -3, 3) * 0.012f, -Math.abs(Mth.cos(bf * Mth.PI) * ba) * 0.55f + Mth.clamp(atrasoY, -3, 3) * 0.010f + Mth.sin(c.tempo * 1.4f) * 0.004f, 0)); vp.mul(tmp.setToRotation(0, 0, 1, Mth.sin(bf * Mth.PI) * ba * 3));
        Criaturas cr = c.criaturas; cr.corLuz = cr.luzDe(cr.w, eu, eu.x, eu.y, eu.z, dt); cr.fila.clear(); cr.tomK = 0; cr.orto = false; c.comecar(c.spPele, cr.pele.getTextureObjectHandle(), eu); c.lote.vp = vp; float g = eu.golpeando ? Mth.lerp(eu.pGolpe, eu.golpe, alfa) : 0;
        if (atual == null) braco(eu, 1, g, sobe); else segurar(eu, atual, 1, g, sobe, alfa); if (atualE != null) segurar(eu, atualE, -1, 0, sobeE, alfa); c.lote.despejar();
        c.comecar(c.spRecorteLote, c.atlas.tex.getTextureObjectHandle(), eu); c.lote.vp = vp; for (Criaturas.Peca3D p : cr.fila) Itens3D.desenhar(c.lote, p.m, p.t, p.luz, 0, 0, 255); c.lote.despejar(); boolean v = false; for (Criaturas.Peca3D p : cr.fila) v |= p.m.temVidro; if (v) { com.badlogic.gdx.Gdx.gl20.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND); c.comecar(c.spTextura, c.atlas.tex.getTextureObjectHandle(), eu); c.lote.vp = vp; for (Criaturas.Peca3D p : cr.fila) if (p.m.temVidro) Itens3D.desenhar(c.lote, p.m, p.t, p.luz, 1, 0, 255); c.lote.despejar(); } cr.livres.addAll(cr.fila); cr.fila.clear();
    }

    private void segurar(Eu eu, ItemStack s, int l, float g, float sobe, float alfa) {
        Item it = s.item; boolean chato = Itens3D.chato(s), uso = eu.usando > 0 && l > 0; float q = eu.usando + alfa; M.ident(t); float r = Mth.sqrt(g), s1 = Mth.sin(r * Mth.PI), desce = (1 - sobe) * -0.7f; if (it.energiaMax > 0 && it.vestir >= 0 && !chato) return;
        if (uso && (it.fome > 0 || it.sempreCome)) { float k = Math.min(1, q / 6), ba = Math.abs(Mth.cos(q / 4 * Mth.PI)) * 0.06f * k; M.mover(t, l * (0.56f - 0.46f * k), -0.52f + 0.20f * k + ba, -0.72f + 0.05f * k); M.ry(t, l * 40 * k); M.rx(t, 14 * k); }
        else if (uso && it instanceof Tools.Arco) { float k = Math.min(1, q / 20f); k = (k * k + k * 2) / 3; float tr = k > 0.1f ? Mth.sin((q - 2) * 1.3f) * (k - 0.1f) * 0.006f : 0; M.mover(t, l * (0.30f - k * 0.05f), -0.34f + tr, -0.62f - k * 0.02f); M.ry(t, l * 10); M.rz(t, l * -8); M.escala(t, 1, 1, 1 + k * 0.1f); }
        else if (it.escudo) { boolean bl = eu.bloqueando; M.mover(t, l * (bl ? 0.28f : 0.62f), (bl ? -0.36f : -0.62f) + desce, -0.72f); M.ry(t, l * (bl ? 8 : 38)); }
        else { M.mover(t, l * -0.4f * s1, 0.2f * Mth.sin(r * Mth.TAU), -0.2f * Mth.sin(g * Mth.PI)); M.mover(t, l * 0.56f, -0.52f + desce, -0.72f); float f = Mth.sin(g * g * Mth.PI); M.ry(t, l * (45 - f * 20)); M.rz(t, l * s1 * -20); M.rx(t, s1 * -80); M.ry(t, l * -45); }
        if (it.escudo) { M.escala(t, 0.95f); M.escala(t, 1, 1, 1.5f); } else if (it instanceof Tools.Arco) { M.mover(t, 0, 0.14f, -0.06f); M.ry(t, l * 62); M.rz(t, 45 + 90); M.escala(t, 0.78f); }
        else if (chato && (it.empunha || it.ferramenta > 0)) { M.mover(t, l * 0.02f, 0.05f, 0.05f); M.ry(t, l > 0 ? 82 : 98); M.rz(t, 14); float k = 0.74f + it.alcance * 0.10f; M.escala(t, k); M.mover(t, 0.12f, 0.24f, 0); }
        else if (chato) { M.mover(t, l * -0.06f, 0.15f, 0); M.ry(t, l > 0 ? 34 : 146); M.rz(t, 6); M.escala(t, 0.52f); }
        else { M.mover(t, 0, 0.13f, 0); M.ry(t, 45); M.escala(t, 0.44f); }
        c.criaturas.item(c.criaturas.itens.de(s), t, 255);
    }

    /** Braço vazio: usa o mesmo braço do corpo do jogador, com a manga da roupa e da armadura. */
    private void braco(Eu eu, int l, float g, float sobe) {
        Modelo m = c.criaturas.pessoa(eu.visual); float r = Mth.sqrt(g), s1 = Mth.sin(r * Mth.PI), f = Mth.sin(g * g * Mth.PI); M.ident(t); M.mover(t, l * -0.3f * s1, 0.4f * Mth.sin(r * Mth.TAU), -0.4f * Mth.sin(g * Mth.PI)); M.mover(t, l * 0.62f, -0.62f + (1 - sobe) * -0.6f, -0.78f); M.ry(t, l * (s1 * 60)); M.rz(t, l * f * -20); M.ry(t, 24 * l); M.rx(t, 118); M.rz(t, l * -14); M.escala(t, 1 / 16f); M.mover(t, 0, 5.5f, 0);
        for (Modelo.Osso o : m.ossos) if (o.lado == l && (o.papel == Modelo.BRACO || o.papel == Modelo.ANTEBRACO)) { M.copia(t, b); if (o.papel == Modelo.ANTEBRACO) M.mover(b, 0, o.y, 0); for (int i = 0; i < o.n(); i++) { Modelo.Caixa k = o.caixa(i); c.criaturas.caixa(b, k, k.corA, k.corB, 255, (k.modo & Modelo.LUZ) != 0 ? 255 : 0); } if (eu.armadura[2] != null && eu.armadura[2].item.vestir == 2) for (com.triolevelup.sementerra.model.Armaduras.Peca p : com.triolevelup.sementerra.model.Armaduras.de(eu.armadura[2].item)) if (p.papel == o.papel && p.lado == l) c.criaturas.caixa(b, p.c, p.c.corA, p.c.corB, 255, (p.c.modo & Modelo.LUZ) != 0 ? 255 : 0); }
    }
}
