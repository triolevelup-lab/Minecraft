package com.triolevelup.sementerra.auto;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.world.World;

/** Ponto de entrada dos sistemas de automação. */
public final class AutoBlocks {
    private AutoBlocks() {}
    public static void registrar() { Rubrita.registrar(); Cinetica.registrar(); Maquinas.registrar(); Eletrica.registrar(); Tubulacao.registrar(); Logistica.registrar(); Arcana.registrar(); Otica.registrar(); Robotica.registrar(); Veiculos.registrar(); Maq.portas(); }
    public static void receitas() { ReceitasAuto.todas(); }
    /** Chave inglesa: gira a máquina; agachado, recolhe. */
    public static boolean chave(World w, Player p, int x, int y, int z, int f) {
        Block b = w.bloco(x, y, z); int m = w.meta(x, y, z); if (b.aba != Blocks.A_RUBRITA && b.aba != Blocks.A_MAQUINA) return false;
        if (p.agachado) { w.quebrar(x, y, z, true); w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.6f, 0.8f); return true; }
        if (b.key.equals("chassi")) { if (!w.cliente) { String e = Veiculos.montar(w, p, x, y, z); if (e != null) { w.aviso(p, e); w.som(Som.ERRO, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1); } } return true; }
        if (b.orient == Block.O_FRENTE6) { int k = m & 7; for (int i = 0; i < 6; i++) { k = (k + 1) % 6; break; } w.porMetaAviso(x, y, z, m & ~7 | k); }
        else if (b.orient == Block.O_FRENTE4) { int[] g = {0, 0, 5, 4, 2, 3}; w.porMetaAviso(x, y, z, m & ~7 | g[Math.max(2, Math.min(5, m & 7))]); }
        else if (b.orient == Block.O_EIXO) w.porMetaAviso(x, y, z, m & ~3 | (b.key.startsWith("roda_") && !b.key.startsWith("roda_dentada") && !b.key.startsWith("roda_de_") ? (m & 3) == 1 ? 2 : 1 : ((m & 3) + 1) % 3));
        else if (b.shape == com.triolevelup.sementerra.block.Shapes.CHAPA) w.porMetaAviso(x, y, z, m & ~3 | (m + 1 & 3));
        else return false;
        if (b instanceof Cinetica.Peca) { Cinetica.sujar(w, x, y, z); Cinetica.sujarVolta(w, x, y, z); }
        w.som(Som.CLIQUE, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1.2f); return true;
    }
}
