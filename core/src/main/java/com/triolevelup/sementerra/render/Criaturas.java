package com.triolevelup.sementerra.render;

import static com.triolevelup.sementerra.model.Modelo.*;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.utils.LongMap;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.entity.*;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Tools;
import com.triolevelup.sementerra.model.Anima;
import com.triolevelup.sementerra.model.Armaduras;
import com.triolevelup.sementerra.model.Corpo;
import com.triolevelup.sementerra.model.Fabrica;
import com.triolevelup.sementerra.model.Modelo;
import com.triolevelup.sementerra.model.Peles;
import com.triolevelup.sementerra.tex.Sprites;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import java.util.ArrayList;

/** Desenha criaturas, jogadores e todas as outras entidades do mundo. */
public final class Criaturas {
    private final Cena cena; public final Itens3D itens = new Itens3D(); public final Texture pele; public final Coisas coisas = new Coisas(this);
    private final LongMap<Modelo> modelos = new LongMap<Modelo>(); private final Anima.Ficha fi = new Anima.Ficha(); private final float[] base = M.nova(), aux = M.nova(), aux2 = M.nova();
    /** O que cada entidade guarda entre os quadros. */
    static final class Estado { Modelo m; long chave = -1; float r, g, b, s; boolean luz; float prono, senta; }

    // coisas que usam outra textura ou precisam ser desenhadas depois
    static final class Peca3D { Itens3D.Malha m; final float[] t = new float[12]; float luz, claro; int alfa; }
    final ArrayList<Peca3D> fila = new ArrayList<Peca3D>(), livres = new ArrayList<Peca3D>(); private float[] vid = new float[32 * 400]; private int nVid;
    float corLuz; int tomR = -1; float tomK; boolean orto; float claroItem;

    Criaturas(Cena c) {
        cena = c; int[] p = Peles.pintar(); Pixmap x = new Pixmap(Peles.L, Peles.A, Pixmap.Format.RGBA8888); java.nio.IntBuffer ib = x.getPixels().order(java.nio.ByteOrder.BIG_ENDIAN).asIntBuffer(); for (int i = 0; i < p.length; i++) ib.put(i, p[i] << 8 | p[i] >>> 24); pele = new Texture(new PixmapTextureData(x, Pixmap.Format.RGBA8888, true, false)); pele.setFilter(Texture.TextureFilter.MipMapNearestLinear, Texture.TextureFilter.Nearest); x.dispose();
    }
    public void dispose() { pele.dispose(); }
    Cena cena() { return cena; }

    // ------------------------------------------------------------------ modelos
    public Modelo modelo(Mob m) { long k = m.dna != 0 ? m.dna ^ 0x5EEDL << 40 : m.corpo.visual != 0 ? Rng.mix(m.corpo.visual + m.esp.id * 7919L) : m.esp.id + 1; return guarda(k, m.corpo); }
    public Modelo pessoa(long visual) { long k = visual ^ 0x3L << 60; Modelo m = modelos.get(k); return m != null ? m : guarda(k, Fabrica.pessoa(visual)); }
    public Modelo guarda(long k, Corpo c) { Modelo m = modelos.get(k); if (m == null) { if (modelos.size > 500) modelos.clear(); m = Fabrica.de(c); modelos.put(k, m); } return m; }

    // ------------------------------------------------------------------ luz
    static float luz(int l) { return Lote.cor((l >> 8 & 15) * 17, (l >> 4 & 15) * 17, (l & 15) * 17, (l >> 12 & 15) * 17); }
    /** Luz do lugar, suavizada ao longo do tempo para não piscar ao trocar de bloco. */
    float luzDe(ClientWorld w, Entity e, double x, double y, double z, float dt) {
        Estado s = estado(e); int bx = Mth.floor(x), by = Mth.floor(y + e.alt * 0.6), bz = Mth.floor(z), l = w.luzCrua(bx, by, bz); if (Blocks.ALL[w.id(bx, by, bz)].opacidade >= 15) l = Math.max(l, w.luzCrua(bx, by + 1, bz)); float k = s.luz ? Math.min(1, dt * 7) : 1; s.luz = true; s.r += ((l >> 8 & 15) * 17 - s.r) * k; s.g += ((l >> 4 & 15) * 17 - s.g) * k; s.b += ((l & 15) * 17 - s.b) * k; s.s += ((l >> 12 & 15) * 17 - s.s) * k; return Lote.cor((int) s.r, (int) s.g, (int) s.b, (int) s.s);
    }
    static Estado estado(Entity e) { if (e.desenho instanceof Estado) return (Estado) e.desenho; Estado s = new Estado(); e.desenho = s; return s; }

    // ------------------------------------------------------------------ passe principal
    ClientWorld w; Eu eu; Cliente cli; float alfa, dt, t; Lote l;
    /** Desenha a parte opaca de tudo o que está visível. */
    void desenhar(Cliente c, float alfa, float dt) {
        cli = c; w = c.w; eu = c.eu; this.alfa = alfa; this.dt = dt; t = cena.tempo; l = cena.lote; nVid = 0; livres.addAll(fila); fila.clear(); tomR = -1; tomK = 0; claroItem = 0; orto = false; cena.comecar(cena.spPele, pele.getTextureObjectHandle(), eu);
        float alcance = cena.projetando ? 40 : Math.min(cena.dist * 16, 112); for (int i = 0; i < w.entidades.size(); i++) {
            Entity e = w.entidades.get(i); if (e == eu && cena.visao == 0 && !cena.projetando || e.morta) continue; double x = e.px + (e.x - e.px) * alfa, y = e.py + (e.y - e.py) * alfa, z = e.pz + (e.z - e.pz) * alfa; float dx = (float) (x - cena.cx), dy = (float) (y - cena.cy), dz = (float) (z - cena.cz), d2 = dx * dx + dz * dz; boolean gr = e instanceof Mob && ((Mob) e).ehChefe() || e instanceof RaioEnt || e instanceof Feitico; if (d2 > alcance * alcance * (gr ? 3 : 1)) continue; float rr = Math.max(1.2f, Math.max(e.larg * 1.6f, e.alt * 1.1f)); if (e instanceof RaioEnt || e instanceof Feitico) rr = 60; if (!cena.visivel(dx, dy + e.alt / 2, dz, rr)) continue; if (!gr && d2 > 1024 && e.larg < 0.4f && d2 > 2300) continue;
            corLuz = luzDe(w, e, x, y, z, dt); if (e instanceof Living) viva((Living) e, dx, dy, dz, (float) Math.sqrt(d2 + dy * dy)); else coisas.outra(e, dx, dy, dz, (float) Math.sqrt(d2 + dy * dy));
        }
        l.despejar(); cena.comecar(cena.spRecorteLote, cena.atlas.tex.getTextureObjectHandle(), eu); for (Peca3D p : fila) if (p.alfa >= 255) Itens3D.desenhar(l, p.m, p.t, p.luz, 0, p.claro, 255);
    }
    /** Parte transparente: gosmas, visores, espectros. */
    void vidros() {
        if (nVid > 0) { cena.comecar(cena.spPele, pele.getTextureObjectHandle(), eu); Gdx.gl20.glEnable(GL20.GL_BLEND); for (int i = 0; i < nVid; i += 32) { l.reservar(1); System.arraycopy(vid, i, l.v, l.n, 32); l.n += 32; } l.despejar(); }
        cena.comecar(cena.spTextura, cena.atlas.tex.getTextureObjectHandle(), eu); for (Peca3D p : fila) if (p.alfa < 255) Itens3D.desenhar(l, p.m, p.t, p.luz, 2, p.claro, p.alfa); else if (p.m.temVidro) Itens3D.desenhar(l, p.m, p.t, p.luz, 1, p.claro, 255); l.despejar();
    }
    /** Põe uma malha de item ou bloco na fila, copiando a matriz. */
    void item(Itens3D.Malha m, float[] t, int alfa) { Peca3D p = livres.isEmpty() ? new Peca3D() : livres.remove(livres.size() - 1); p.m = m; M.copia(t, p.t); p.luz = corLuz; p.claro = claroItem; p.alfa = alfa; fila.add(p); }

    // ------------------------------------------------------------------ criaturas e pessoas
    private void viva(Living v, float x, float y, float z, float dist) {
        Estado s = estado(v); boolean fant = v.tem(Fx.INVISIVEL); Player p = v instanceof Player ? (Player) v : null; Mob mb = v instanceof Mob ? (Mob) v : null; if (p != null && p.espectador() && (cena.projetando || !eu.espectador())) return; long ch = p != null ? p.visual : mb.corpo.hashCode(); if (s.m == null || s.chave != ch) { s.m = p != null ? pessoa(p.visual) : modelo(mb); s.chave = ch; } Modelo m = s.m; Corpo co = m.corpo; float cy = Mth.lerp(v.pCorpoYaw, v.corpoYaw, alfa), cab = Mth.wrap(v.pyaw + Mth.wrap(v.yaw - v.pyaw) * alfa - cy), pit = Mth.lerp(v.ppitch, v.pitch, alfa); if (v == eu) { cab = Mth.wrap(eu.yaw - cy); pit = eu.pitch; } if (v.montaria != null) { cy = v.montaria.pyaw + Mth.wrap(v.montaria.yaw - v.montaria.pyaw) * alfa; cab = Mth.clamp(Mth.wrap(v.yaw - cy), -85, 85); if (v.montaria instanceof Living) cy = Mth.lerp(((Living) v.montaria).pCorpoYaw, ((Living) v.montaria).corpoYaw, alfa); }
        double vx = v.x - v.px, vz = v.z - v.pz; Anima.Ficha f = fi; f.limpar(); f.t = t; f.fase = v.passoFase - v.passoAmp * (1 - alfa); f.amp = Mth.lerp(v.pPassoAmp, v.passoAmp, alfa); f.cabYaw = Mth.clamp(cab, -80, 80); f.cabPitch = Mth.clamp(pit, -88, 88); f.golpe = v.golpeando ? Mth.lerp(v.pGolpe, v.golpe, alfa) : 0; f.vy = (float) (v.y - v.py); f.vel = (float) Math.sqrt(vx * vx + vz * vz); f.ind = Mth.frac(v.eid * 0.61803f); f.agachado = v.agachado; f.montado = v.montaria != null; Block ag = w.bloco(Mth.floor(v.x), Mth.floor(v.y + v.alt * 0.5), Mth.floor(v.z)); f.nadando = ag.liquido || ag.submerso; f.noChao = f.montado || v.noChaoVisual() || v == eu && v.noChao; f.morto = v.vida <= 0;
        float esc, prono = 0; ItemStack md = null, me = null; if (p != null) {
            esc = 0.9375f; f.voando = p.voando; f.planando = p.planando; f.dormindo = p.dormindo > 0; f.bloqueia = p.bloqueando; md = p.naMao(); me = p.segunda.get(0); if (p.usando > 0 && md != null) { if (md.item instanceof Tools.Arco) { f.arco = true; f.arcoF = Math.min(1, (p.usando + alfa) / 20f); } else if (md.item.fome > 0 || md.item.sempreCome) f.comendo = true; } prono = f.planando ? 1 : f.nadando && v.correndo && !f.montado ? 1 : 0; f.nadando = f.nadando && prono > 0 || f.nadando && !f.noChao; f.esp = 0.5f;
        } else {
            esc = mb.escalaTotal() * (co.plano == Corpo.HUMANO ? 0.9375f : 1); f.esp = Mth.frac((mb.dna != 0 ? (mb.dna & 1023) : mb.esp.id) * 0.381966f); f.voando = mb.anda == Species.VOA; f.sentado = mb.sentado; f.est = mb.est; f.estT = (mb.estT + alfa) / 20f; f.raivoso = mb.raivoso; f.hostil = mb.indole == Species.HOSTIL; f.pasta = mb.indole == Species.PACIFICO && mb.anda == Species.CHAO && !mb.raivoso && (co.plano == Corpo.QUAD || co.plano == Corpo.AVE); f.bebe = mb.bebe > 0; f.inflar = mb.inflar; md = mb.itemNaMao(); if (md != null && md.item instanceof Tools.Arco && mb.raivoso) { f.arco = true; f.arcoF = 0.5f + 0.5f * Mth.sin(t * 3 + f.ind * 6); } if (co.plano == Corpo.PEIXE || co.plano == Corpo.POLVO) { if (!f.nadando && mb.anda != Species.NADA) f.nadando = true; }
        }
        f.dir = md != null; f.esq = me != null; if (f.dormindo) prono = 0; s.prono += (prono - s.prono) * Math.min(1, dt * 8); float morte = v.vida <= 0 ? Math.min(1, (v.tempoMorte + alfa) / 12f) : 0;

        M.mover(M.ident(base), x, y, z); M.escala(base, esc / 16f); if (f.dormindo) { M.ry(base, -v.yaw); M.mover(base, 0, 3, 14); M.rx(base, 90); } else M.ry(base, -cy); if (morte > 0) { float q = 1 - (1 - morte) * (1 - morte); if (co.plano == Corpo.GOSMA || co.plano == Corpo.REDEMOINHO || co.plano == Corpo.OLHO) M.escala(base, 1 + q * 0.4f, 1 - q * 0.85f, 1 + q * 0.4f); else { M.mover(base, 0, q * co.cl * 0.35f, 0); M.rz(base, q * 90); } }
        if (s.prono > 0.01f && !f.dormindo) { float h = 14; M.mover(base, 0, h * 0.7f, 0); M.rx(base, -s.prono * (90 + pit * (f.planando ? 1 : 0.6f))); M.mover(base, 0, -h * 0.9f, 0); }
        if (f.montado) M.mover(base, 0, co.plano == Corpo.HUMANO ? -10 : 0, 0);
        Anima.pose(m, f); m.matrizes(base);
        tomR = -1; tomK = 0; if (v.ferido > 0 || morte > 0) { tomR = 0xFF2A20; tomK = 0.42f; } else if (v.tem(Fx.GELO)) { tomR = 0x9AD8FF; tomK = 0.4f; } else if (v.tem(Fx.VENENO)) { tomR = 0x5AC83A; tomK = 0.25f; } if (f.inflar > 0.05f && Mth.sin(t * 24) > 0) { tomR = 0xFFFFFF; tomK = 0.55f; } float luzG = corLuz; if (v.tem(Fx.BRILHO)) corLuz = Lote.cor(255, 255, 255, 255);
        elmo = co.plano == Corpo.HUMANO && v.armadura[3] != null; if (!fant || eu.espectador()) corpo(m, dist, mb, 255); elmo = false; if (co.plano == Corpo.HUMANO) for (int i = 0; i < 4; i++) if (v.armadura[i] != null) armadura(m, v.armadura[i].item, dist);
        tomK = 0; if (md != null && m.maoD != null && !m.maoD.some) mao(m, m.maoD, md, 1, f); if (me != null && m.maoE != null && p != null) mao(m, m.maoE, me, -1, f);
        corLuz = luzG; if (v.fogo > 0 && !fant) coisas.chamas(x, y, z, v.larg * 1.3f, v.alt * 1.15f, v.eid); if (mb != null && mb.noLaco) coisas.laco(mb, x, y, z, m);
    }

    /** Desenha todas as caixas do modelo já posado. */
    /** De capacete: o penteado e o boné não atravessam o alto da cabeça. */
    private boolean elmo;
    public void corpo(Modelo m, float dist, Mob mb, int alfaG) {
        boolean longe = dist > 22, muito = dist > 46; int tinge = mb != null && mb.cor >= 0 && mb.cor < 16 ? Blocks.COR_RGB[mb.cor] : -1; boolean semLa = mb != null && mb.pelado > 0, sela = mb != null && mb.selado;
        for (Osso o : m.ossos) { if (o.some) continue; for (int i = 0; i < o.n(); i++) { Caixa k = o.caixa(i); int md = k.modo; if (longe && (md & DETALHE) != 0 || semLa && (md & LA) != 0 || !sela && (md & SELA) != 0 || elmo && (md & CABELO) != 0) continue; if (muito && k.x1 - k.x0 < 1.3f && k.y1 - k.y0 < 1.3f && k.z1 - k.z0 < 1.3f) continue; int a = k.corA, b = k.corB; if (tinge >= 0 && (md & TINGE) != 0) { a = tinge; b = Mth.shade(tinge, 0.85f); } caixa(o.m, k, a, b, (md & VIDRO) != 0 ? 150 : alfaG, (md & LUZ) != 0 ? 255 : (md & VEIO) != 0 ? 110 : 0); } }
    }
    public void armadura(Modelo m, Item it, float dist) {
        if (it.vestir < 0) return; Armaduras.Peca[] ps = Armaduras.de(it); for (Armaduras.Peca p : ps) for (Osso o : m.ossos) if (o.papel == p.papel && (p.lado == 0 || o.lado == p.lado) && !(o.papel == CAPA && o.i != 0) && !o.some) { if (dist > 30 && p.c.x1 - p.c.x0 < 1.4f && p.c.y1 - p.c.y0 < 1.4f) continue; caixa(o.m, p.c, p.c.corA, p.c.corB, (p.c.modo & VIDRO) != 0 ? 110 : 255, (p.c.modo & LUZ) != 0 ? 255 : 0); }
    }

    private final float[] cx = new float[24]; private static final int[] FX = {1, 0, 4, 5, 6, 7, 3, 2, 0, 1, 2, 3, 5, 4, 7, 6, 4, 0, 3, 7, 1, 5, 6, 2};
    /** Uma caixa: até três faces visíveis, com sombra pela direção. brilho 0..255 no canal alfa da segunda cor. */
    void caixa(float[] m, Caixa k, int ca, int cb, int alfa, int brilho) {
        float dx = k.x1 - k.x0, dy = k.y1 - k.y0, dz = k.z1 - k.z0, px = m[0] * k.x0 + m[1] * k.y0 + m[2] * k.z0 + m[3], py = m[4] * k.x0 + m[5] * k.y0 + m[6] * k.z0 + m[7], pz = m[8] * k.x0 + m[9] * k.y0 + m[10] * k.z0 + m[11];
        float ax = m[0] * dx, ay = m[4] * dx, az = m[8] * dx, bx = m[1] * dy, by = m[5] * dy, bz = m[9] * dy, ex = m[2] * dz, ey = m[6] * dz, ez = m[10] * dz; float[] c = cx;
        // cantos: 0 (0,0,0) 1 (1,0,0) 2 (1,1,0) 3 (0,1,0) e +4 com z
        c[0] = px; c[1] = py; c[2] = pz; c[3] = px + ax; c[4] = py + ay; c[5] = pz + az; c[6] = c[3] + bx; c[7] = c[4] + by; c[8] = c[5] + bz; c[9] = px + bx; c[10] = py + by; c[11] = pz + bz; for (int i = 0; i < 12; i += 3) { c[12 + i] = c[i] + ex; c[13 + i] = c[i + 1] + ey; c[14 + i] = c[i + 2] + ez; }
        float mx = Math.max(dx, dz), my = Math.max(dy, dz), kk = Math.max(mx, my) > 62 ? 62 / Math.max(mx, my) : 1, U = (k.pad % 8 * 64 + k.u) / 512f, V = (k.pad / 8 * 64 + k.v) / 256f, un = kk / 512f, vn = kk / 256f; if (kk != 1) { U = k.pad % 8 * 64 / 512f; V = k.pad / 8 * 64 / 256f; }
        if (tomK > 0) { ca = Mth.mix(ca, tomR, tomK); cb = Mth.mix(cb, tomR, tomK); }
        for (int d = 0; d < 6; d++) {
            int q = d >> 1; float s = (d & 1) == 0 ? -1 : 1, nx, ny, nz, w, h; int f = d * 4; if (q == 0) { nx = m[1] * s; ny = m[5] * s; nz = m[9] * s; w = dx; h = dz; } else if (q == 1) { nx = m[2] * s; ny = m[6] * s; nz = m[10] * s; w = dx; h = dy; } else { nx = m[0] * s; ny = m[4] * s; nz = m[8] * s; w = dz; h = dy; }
            int o0 = FX[f] * 3; if (cena.projetando ? nx * cena.sol.dir[0] + ny * cena.sol.dir[1] + nz * cena.sol.dir[2] <= 0 : orto ? nz <= 0 : nx * c[o0] + ny * c[o0 + 1] + nz * c[o0 + 2] >= 0) continue; if (w < 0.01f || h < 0.01f) continue;
            float so = brilho > 200 ? 1 : M.sombra(nx, ny, nz), a = Lote.cor(Mth.shade(ca, so), alfa), b = Lote.cor(Mth.shade(cb, so), brilho), u1 = U + w * un, v1 = V + h * vn; float[] v; int n; if (alfa < 250) { if (nVid + 32 > vid.length) vid = java.util.Arrays.copyOf(vid, vid.length * 2); v = vid; n = nVid; nVid += 32; } else { l.reservar(1); v = l.v; n = l.n; l.n += 32; }
            for (int i = 0; i < 4; i++, n += 8) { int o = FX[f + i] * 3; v[n] = c[o]; v[n + 1] = c[o + 1]; v[n + 2] = c[o + 2]; v[n + 3] = i == 0 || i == 3 ? U : u1; v[n + 4] = i < 2 ? v1 : V; v[n + 5] = a; v[n + 6] = b; v[n + 7] = corLuz; }
        }
    }

    // ------------------------------------------------------------------ itens na mão
    private void mao(Modelo m, Osso o, ItemStack st, int lado, Anima.Ficha f) { M.copia(o.m, aux); M.mover(aux, 0, -0.6f, 0); naMao(st, aux, lado, f.arco, f.bloqueia && lado < 0); }
    /** t: matriz da ponta do braço (pixels). Deixa o item na pose de quem segura. */
    void naMao(ItemStack st, float[] t, int lado, boolean arco, boolean escudo) {
        Item it = st.item; Itens3D.Malha ma = itens.de(st); boolean chato = Itens3D.chato(st); if (it instanceof com.triolevelup.sementerra.item.Item && it.energiaMax > 0 && it.vestir >= 0) return;
        if (it.escudo) { M.mover(t, lado * 1.6f, 2, -1.6f); M.ry(t, lado > 0 ? 90 : -90); M.escala(t, 13); M.escala(t, 1, 1, 1.6f); }
        else if (it instanceof Tools.Arco) { M.mover(t, 0, -0.4f, -0.6f); M.rx(t, arco ? -90 : -70); M.ry(t, 90); M.rz(t, 45 + (arco ? 90 : 90)); M.mover(t, 0, 0, 0); M.escala(t, 12.5f); M.rz(t, 0); }
        else if (chato && (it.empunha || it.ferramenta > 0)) { float k = it.ferramenta == com.triolevelup.sementerra.item.Tool.ESPADA ? 14.5f + it.alcance * 4 : it.empunha ? 14.5f : 13; M.mover(t, 0, -0.2f, 0.4f); M.rx(t, -82); M.ry(t, 90); M.rz(t, 45); M.escala(t, k); M.mover(t, 0.34f, 0.34f, 0); }
        else if (chato) { M.mover(t, 0, -0.4f, -2.6f); M.rx(t, -58); M.ry(t, 90); M.escala(t, 8.5f); }
        else { M.mover(t, lado * -0.2f, -0.8f, -3); M.rx(t, -8); M.ry(t, 45); M.escala(t, 6); }
        item(ma, t, 255);
    }

    // ------------------------------------------------------------------ vitrine nas telas
    /** Mostra uma criatura ou pessoa numa tela 2D: pés em (x, y) com y para cima; k = pixels da tela por pixel do modelo. Quem veste pode ser null. */
    public void mostrar(Modelo m, Anima.Ficha f, com.badlogic.gdx.math.Matrix4 tela, float x, float y, float k, float giro, float incl, Living veste, Mob mb) {
        l = cena.lote; livres.addAll(fila); fila.clear(); nVid = 0; orto = true; tomK = 0; claroItem = 0; corLuz = Lote.cor(0, 0, 0, 255); cena.solto(cena.spPele, pele.getTextureObjectHandle(), tela); M.mover(M.ident(base), x, y, 0); M.escala(base, k); M.rx(base, incl); M.ry(base, giro); Anima.pose(m, f); m.matrizes(base); elmo = veste != null && veste.armadura[3] != null; corpo(m, 0, mb, 255); elmo = false;
        if (veste != null) { for (int i = 0; i < 4; i++) if (veste.armadura[i] != null) armadura(m, veste.armadura[i].item, 0); ItemStack a = veste instanceof Player ? ((Player) veste).naMao() : null, b = veste instanceof Player ? ((Player) veste).segunda.get(0) : null; if (a != null && m.maoD != null) mao(m, m.maoD, a, 1, f); if (b != null && m.maoE != null) mao(m, m.maoE, b, -1, f); }
        else if (m.corpo.mao != null && m.maoD != null) mao(m, m.maoD, ItemStack.of(m.corpo.mao), 1, f);
        l.despejar(); if (nVid > 0) { Gdx.gl20.glEnable(GL20.GL_BLEND); Gdx.gl20.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); for (int i = 0; i < nVid; i += 32) { l.reservar(1); System.arraycopy(vid, i, l.v, l.n, 32); l.n += 32; } l.despejar(); Gdx.gl20.glDisable(GL20.GL_BLEND); }
        cena.solto(cena.spRecorteLote, cena.atlas.tex.getTextureObjectHandle(), tela); for (Peca3D p : fila) Itens3D.desenhar(l, p.m, p.t, p.luz, 2, 0, 255); l.despejar(); livres.addAll(fila); fila.clear(); orto = false;
    }
}
