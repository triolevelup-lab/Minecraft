package com.triolevelup.sementerra.render;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Shape;
import com.triolevelup.sementerra.client.ClientWorld;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.model.Anima;
import com.triolevelup.sementerra.model.Modelo;
import com.triolevelup.sementerra.tex.Sprites;
import com.triolevelup.sementerra.util.M;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Chunk;
import com.triolevelup.sementerra.world.Desenho;

/** Desenha as partes móveis dos blocos: tampas, engrenagens, hélices, esteiras com itens, feixes de luz. */
final class Moveis implements Desenho {
    private final Cena c; private final Criaturas cr; private final float[] m = M.nova(), a = M.nova(); private float x, y, z, dist; private final Anima.Ficha f = new Anima.Ficha();
    Moveis(Cena c) { this.c = c; cr = c.criaturas; }

    void desenhar(ClientWorld w, float dt) {
        int R = Math.min(c.dist, c.projetando ? 3 : 14), X = Mth.floor(c.cx) >> 4, Z = Mth.floor(c.cz) >> 4; for (int cx = X - R; cx <= X + R; cx++) for (int cz = Z - R; cz <= Z + R; cz++) {
            Chunk ch = w.chunk(cx, cz); if (ch == null || ch.bes.size == 0) continue; if (!c.visivel((float) (cx * 16 + 8 - c.cx), 0, (float) (cz * 16 + 8 - c.cz), 130)) continue; boolean perto = Math.abs(cx - X) <= 6 && Math.abs(cz - Z) <= 6; for (BlockEntity b : ch.bes.values()) { if (!perto && b.longe() <= 96) continue; if (!c.projetando) b.animar(dt); if (!b.desenha()) continue; x = (float) (b.x + 0.5 - c.cx); y = (float) (b.y + 0.5 - c.cy); z = (float) (b.z + 0.5 - c.cz); float d2 = x * x + y * y + z * z; if (d2 > 96 * 96 && d2 > Mth.sq(b.longe()) || !c.visivel(x, y, z, b.alcance())) continue; dist = Mth.sqrt(d2); cr.corLuz = Criaturas.luz(luzPerto(w, b.x, b.y, b.z)); b.desenhar(this); }
        }
    }
    private final float[] pc = new float[3];
    /** Itens viajando dentro dos tubos. */
    void pacotes(ClientWorld w, com.triolevelup.sementerra.client.Cliente k) {
        long t = System.nanoTime(); synchronized (k.pacotes) { for (java.util.Iterator<com.triolevelup.sementerra.client.Cliente.Pacote> i = k.pacotes.iterator(); i.hasNext(); ) { com.triolevelup.sementerra.client.Cliente.Pacote q = i.next(); if (!q.em((t - q.ini) / 1e9f * 7, pc)) { i.remove(); continue; } x = (float) (pc[0] + 0.5 - c.cx); y = (float) (pc[1] + 0.5 - c.cy); z = (float) (pc[2] + 0.5 - c.cz); dist = Mth.sqrt(x * x + y * y + z * z); if (dist > 40 || !c.visivel(x, y, z, 1)) continue; cr.corLuz = Criaturas.luz(luzPerto(w, Mth.floor(pc[0] + 0.5), Mth.floor(pc[1] + 0.5), Mth.floor(pc[2] + 0.5))); M.mover(M.ident(m), x, y, z); M.ry(m, c.tempo * 90); M.escala(m, q.s.item.bloco != null ? 0.24f : 0.34f); cr.item(cr.itens.de(q.s), m, 255); } }
    }
    /** Maior luz em volta (o próprio bloco costuma ser escuro por dentro). */
    static int luzPerto(ClientWorld w, int x, int y, int z) { int l = w.luzCrua(x, y, z), r = l >> 8 & 15, g = l >> 4 & 15, b = l & 15, s = l >> 12 & 15; for (int d = 0; d < 6; d++) { int q = w.luzCrua(x + com.triolevelup.sementerra.util.Dir.X[d], y + com.triolevelup.sementerra.util.Dir.Y[d], z + com.triolevelup.sementerra.util.Dir.Z[d]); r = Math.max(r, q >> 8 & 15); g = Math.max(g, q >> 4 & 15); b = Math.max(b, q & 15); s = Math.max(s, q >> 12 & 15); } return s << 12 | r << 8 | g << 4 | b; }

    /** Matriz de partida quando se desenha dentro de uma montagem (null = bloco comum). */
    private float[] base;
    @Override public float[] matriz() { return base != null ? M.copia(base, m) : M.mover(M.ident(m), x, y, z); }
    @Override public void montagem(com.triolevelup.sementerra.auto.Montagem q, float rpm) {
        if (q.malha == null) q.malha = cr.itens.montagem(q); cr.item((Itens3D.Malha) q.malha, m, 255); float[] g = M.copia(m, new float[12]), ant = base; for (com.triolevelup.sementerra.auto.Montagem.Peca p : q.moveis()) { base = M.mover(M.copia(g, new float[12]), p.x, p.y, p.z); if (p.vira != 0) M.ry(base, -p.vira); ((com.triolevelup.sementerra.auto.Montagem.Movel) p.b).girar(this, p.meta, p.b instanceof com.triolevelup.sementerra.auto.Montagem.Solto ? p.g : rpm, null); } base = ant;
    }
    /** Montagem fora da grade (veículos): x, y, z relativos à câmera. */
    void solta(com.triolevelup.sementerra.auto.Montagem q, float[] t, float rpm, float X, float Y, float Z) { x = X; y = Y; z = Z; dist = 0; M.copia(t, m); montagem(q, rpm); }
    @Override public void forma(Shape s, Block b, int meta) { cr.item(cr.itens.movel(s, b, meta, 0), m, 255); }
    @Override public void item(ItemStack s) { cr.item(cr.itens.de(s), m, 255); }
    @Override public void caixa(float x0, float y0, float z0, float x1, float y1, float z1, int cor, boolean luz) { M.copia(m, a); M.mover(a, -0.5f, -0.5f, -0.5f); M.escala(a, 1 / 16f); cr.coisas.s(a, (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, x1 - x0, y1 - y0, z1 - z0, cor, luz); }
    @Override public void cheio(int tile, float x0, float y0, float z0, float x1, float y1, float z1, int cor, int alfa, boolean luz) { cr.coisas.cheio(m, tile, x0 / 16 - 0.5f, y0 / 16 - 0.5f, z0 / 16 - 0.5f, x1 / 16 - 0.5f, y1 / 16 - 0.5f, z1 / 16 - 0.5f, cor, alfa, luz); }
    @Override public void feixe(float x0, float y0, float z0, float x1, float y1, float z1, float r, int cor) { cr.coisas.fita(x + x0, y + y0, z + z0, x + x1, y + y1, z + z1, r * 3.4f, Sprites.LUZ, cor, 110, true); cr.coisas.fita(x + x0, y + y0, z + z0, x + x1, y + y1, z + z1, r, Sprites.BRANCO, Mth.mix(cor, 0xFFFFFF, 0.45f), 255, true); }
    private final com.badlogic.gdx.utils.LongMap<com.triolevelup.sementerra.model.Corpo> corpos = new com.badlogic.gdx.utils.LongMap<com.triolevelup.sementerra.model.Corpo>();
    @Override public boolean criatura(String e, long dna, float alt) {
        if (dist > Math.max(26, alt * 30)) return false; com.triolevelup.sementerra.model.Corpo b; long id; boolean voa;
        if (dna != 0) { b = corpos.get(dna); if (b == null) { if (corpos.size > 200) corpos.clear(); corpos.put(dna, b = Genome.corpo(dna)); } id = dna ^ 0x5EEDL << 40; voa = Genome.anda(dna) == Species.VOA; }
        else { Species s = Species.achar(e); if (s == null) return false; b = s.corpo; id = s.id + 1; voa = s.anda == Species.VOA; }
        Modelo q = cr.guarda(id, b); float[] w = q.medidas(); f.limpar(); f.t = c.tempo; f.voando = voa; f.ind = 0.3f; Anima.pose(q, f); float r = Mth.sqrt(Mth.sq(w[3] - w[0]) + Mth.sq(w[5] - w[2])) / 2; M.escala(m, Math.min(alt / (w[4] - w[1]), alt * 0.85f / r)); M.mover(m, -(w[0] + w[3]) / 2, -w[1], -(w[2] + w[5]) / 2); q.matrizes(m); cr.corpo(q, dist, null, 255); return true;
    }
    @Override public void item(ItemStack s, int alfa) { cr.item(cr.itens.de(s), m, alfa); }
    @Override public void texto(com.triolevelup.sementerra.world.Escrita e) {
        if (dist > (e.fundo ? 96 : 44) || c.projetando || m[2] * m[3] + m[6] * m[7] + m[10] * m[11] <= 0) return; if (e.malha == null) e.malha = Itens3D.letras(e); Itens3D.Malha q = (Itens3D.Malha) e.malha; if (q.q > 0) cr.item(q, m, 255);
    }
    @Override public void encarar() { M.ry(m, (float) (Math.atan2(m[3], m[11]) / Mth.RAD)); }
    @Override public void acender() { cr.corLuz = Lote.cor(255, 255, 255, 255); }
    private Modelo manequim; private static final int CABECA = com.triolevelup.sementerra.model.Modelo.CABECA, BRACO = com.triolevelup.sementerra.model.Modelo.BRACO, ANTEBRACO = com.triolevelup.sementerra.model.Modelo.ANTEBRACO, PERNA = com.triolevelup.sementerra.model.Modelo.PERNA, CANELA = com.triolevelup.sementerra.model.Modelo.CANELA;
    @Override public void manequim(com.triolevelup.sementerra.item.Inv v, float[] p) {
        if (dist > 64) return; if (manequim == null) manequim = com.triolevelup.sementerra.model.Fabrica.manequim(); f.limpar(); f.t = 0; f.ind = 0; Anima.pose(manequim, f);
        for (Modelo.Osso o : manequim.ossos) { int d = o.lado > 0 ? 0 : 1; if (o.papel == CABECA) { o.ax = p[0]; o.ay = p[1]; } else if (o.papel == BRACO) { o.ax = p[2 + d * 3]; o.ay = 0; o.az = o.lado * p[3 + d * 3]; } else if (o.papel == ANTEBRACO) o.ax = p[4 + d * 3]; else if (o.papel == PERNA) { o.ax = p[8 + d * 2]; o.az = 0; } else if (o.papel == CANELA) o.ax = p[9 + d * 2]; }
        M.escala(m, 0.9375f / 16); manequim.matrizes(m); cr.corpo(manequim, dist, null, 255); for (int i = 0; i < 4; i++) if (v.get(i) != null) cr.armadura(manequim, v.get(i).item, dist); if (v.get(4) != null) cr.mao(manequim, manequim.maoD, v.get(4), 1, f); if (v.get(5) != null) cr.mao(manequim, manequim.maoE, v.get(5), -1, f);
    }
    @Override public float tempo() { return c.tempo; }
    @Override public float alfa() { return cr.alfa; }
}
