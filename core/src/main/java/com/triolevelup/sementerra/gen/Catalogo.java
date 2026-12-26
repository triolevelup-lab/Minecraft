package com.triolevelup.sementerra.gen;

import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.Biome;
import java.util.ArrayList;
import java.util.List;

/** Lista de construções do jogo: vilas, superfície, subsolo, fortalezas de chefes e ruínas de cada dimensão. */
final class Catalogo {
    private Catalogo() {}
    static final List<Estruturas.Tipo> TODOS = new ArrayList<Estruturas.Tipo>();
    static void t(String k, String n, int dim, int espaco, int sep, int raio, int plano, Estruturas.Monta m, Estruturas.Vale v) { TODOS.add(new Estruturas.Tipo(k, n, dim, espaco, sep, raio, plano, m, v)); }

    /** Trabalho de uma peça em coordenadas locais. */
    interface Faz { void faz(Mestre m); }
    /** Peça com canto (X,Z), giro k, medidas locais w×d e faixa de altura. */
    static Estrutura.Peca pc(Estrutura e, Rng r, final int X, final int Y, final int Z, final int k, final int w, final int d, int baixo, int alto, final Faz f) {
        Estrutura.Peca p = new Estrutura.Peca() { @Override void fazer(Obra o, Rng q) { f.faz(new Mestre(o, X, Y, Z, k, w, d, q)); } }; boolean i = (k & 1) != 0;
        return e.add(p.caixa(X, Y - baixo, Z, X + (i ? d : w) - 1, Y + alto, Z + (i ? w : d) - 1), r);
    }
    /** Peça centrada na construção. */
    static Estrutura.Peca centro(Estrutura e, Rng r, int w, int d, int y, int baixo, int alto, Faz f) { int k = r.nextInt(4); boolean i = (k & 1) != 0; return pc(e, r, e.x - (i ? d : w) / 2, y, e.z - (i ? w : d) / 2, k, w, d, baixo, alto, f); }
    /** Lugar seco, sem rio nem grande desnível. */
    static boolean firme(Gerador g, int x, int z, Gerador.Col c, int raio, float desnivel) {
        if (c.alt < g.mar || c.rio > 0.3f) return false; Gerador.Col q = new Gerador.Col(); float mn = c.alt, mx = c.alt; for (int i = 0; i < 4; i++) { g.crua(x + (i < 2 ? raio : -raio), z + ((i & 1) == 0 ? raio : -raio), q); if (q.alt < g.mar - 1 || q.rio > 0.5f) return false; mn = Math.min(mn, q.alt); mx = Math.max(mx, q.alt); } return mx - mn < desnivel && !g.est.perto(x, z, raio + 6);
    }
    static boolean um(int b, int... l) { for (int i : l) if (i == b) return true; return false; }

    static {
        // só existe na semente "me surpreenda" (vem primeiro: todas as outras desviam dele)
        t("parque", "Parque Sementerra", 0, 1000, 0, 96, Parques.RAIO, Parques::monta, null);
        t("vila", "Vila", 0, 26, 9, 112, 94, Vilas::monta, Vilas::serve);
        // chefes da superfície (vêm antes: as outras construções desviam das que estão acima na lista)
        t("fortaleza_rei", "Fortaleza do Rei Caveira", 0, 58, 20, 40, 34, Reinos::rei, (g, x, z, c, r) -> !um(c.bioma, Biome.PICOS, Biome.VULCAO, Biome.MESA, Biome.COGUMELOS) && firme(g, x, z, c, 28, 26));
        t("templo_boitata", "Templo do Boitatá", 0, 54, 18, 40, 32, Reinos::boitata, (g, x, z, c, r) -> um(c.bioma, Biome.SELVA, Biome.CERRADO, Biome.CAATINGA, Biome.SAVANA, Biome.VULCAO, Biome.DESERTO, Biome.IPES, Biome.BAMBUZAL) && firme(g, x, z, c, 24, 30));
        t("covil_mapinguari", "Covil do Mapinguari", 0, 54, 18, 40, 28, Reinos::mapinguari, (g, x, z, c, r) -> um(c.bioma, Biome.SELVA, Biome.FLORESTA, Biome.FLORESTA_ESCURA, Biome.TAIGA, Biome.ARAUCARIAS, Biome.BETULAS, Biome.TAIGA_NEVADA) && firme(g, x, z, c, 22, 30));
        // superfície
        t("templo_deserto", "Pirâmide Esquecida", 0, 28, 8, 24, 15, Superficie::piramide, (g, x, z, c, r) -> um(c.bioma, Biome.DESERTO, Biome.MESA) && firme(g, x, z, c, 14, 16));
        t("templo_selva", "Templo da Selva", 0, 28, 8, 20, 12, Superficie::selva, (g, x, z, c, r) -> um(c.bioma, Biome.SELVA, Biome.BAMBUZAL) && firme(g, x, z, c, 12, 18));
        t("cabana_cuca", "Cabana da Cuca", 0, 30, 8, 14, 0, Superficie::cuca, (g, x, z, c, r) -> um(c.bioma, Biome.PANTANO, Biome.PANTANAL, Biome.MANGUE) && c.alt < 75 && !g.est.perto(x, z, 30));
        t("torre_mago", "Torre do Mago", 0, 36, 10, 14, 9, Superficie::mago, (g, x, z, c, r) -> um(c.bioma, Biome.PLANICIE, Biome.LAVANDA, Biome.CAMPINA, Biome.CEREJEIRAS, Biome.MONTANHA, Biome.BETULAS, Biome.TUNDRA) && firme(g, x, z, c, 9, 22));
        t("naufragio", "Navio Naufragado", 0, 22, 6, 20, 0, Superficie::navio, (g, x, z, c, r) -> c.alt < 66 && c.alt > 30 && um(c.bioma, Biome.OCEANO, Biome.OCEANO_FUNDO, Biome.RECIFE, Biome.OCEANO_GELADO));
        t("portal_ruina", "Portal em Ruínas", 0, 30, 8, 12, 6, Superficie::portal, (g, x, z, c, r) -> c.alt > 72 && c.alt < 118 && firme(g, x, z, c, 6, 14));
        t("moinho_abandonado", "Moinho Abandonado", 0, 34, 8, 16, 9, Superficie::moinho, (g, x, z, c, r) -> um(c.bioma, Biome.PLANICIE, Biome.FLORESTA, Biome.SAVANA, Biome.CERRADO, Biome.CAMPINA, Biome.IPES) && firme(g, x, z, c, 9, 12));
        t("circulo_pedras", "Círculo de Pedras", 0, 34, 8, 16, 13, Superficie::circulo, (g, x, z, c, r) -> um(c.bioma, Biome.PLANICIE, Biome.CAMPINA, Biome.TUNDRA, Biome.LAVANDA, Biome.BETULAS, Biome.ARAUCARIAS) && firme(g, x, z, c, 12, 12));
        t("saqueadores", "Posto dos Saqueadores", 0, 32, 9, 26, 20, Superficie::saqueadores, (g, x, z, c, r) -> um(c.bioma, Biome.PLANICIE, Biome.SAVANA, Biome.DESERTO, Biome.TAIGA, Biome.CERRADO, Biome.CAATINGA) && firme(g, x, z, c, 18, 14));
        t("iglu", "Iglu", 0, 22, 6, 8, 5, Superficie::iglu, (g, x, z, c, r) -> um(c.bioma, Biome.TUNDRA, Biome.TAIGA_NEVADA, Biome.PRAIA_NEVADA) && firme(g, x, z, c, 5, 8));
        t("dirigivel", "Dirigível Caído", 0, 46, 12, 26, 0, Superficie::dirigivel, (g, x, z, c, r) -> c.alt > 73 && firme(g, x, z, c, 14, 18));
        t("arvore_ancia", "Árvore Anciã", 0, 40, 10, 26, 12, Superficie::arvore, (g, x, z, c, r) -> um(c.bioma, Biome.FLORESTA, Biome.FLORESTA_ESCURA, Biome.SELVA, Biome.TAIGA, Biome.ARAUCARIAS) && firme(g, x, z, c, 9, 14));
        t("farol", "Farol", 0, 20, 5, 10, 6, Superficie::farol, (g, x, z, c, r) -> um(c.bioma, Biome.PRAIA, Biome.COSTA_ROCHOSA) && c.alt > 72.4f);
        t("ruina_castelo", "Forte em Ruínas", 0, 38, 10, 20, 15, Superficie::forte, (g, x, z, c, r) -> um(c.bioma, Biome.FLORESTA, Biome.FLORESTA_ESCURA, Biome.MONTANHA, Biome.TAIGA, Biome.BETULAS, Biome.PLANICIE) && firme(g, x, z, c, 14, 14));
        t("ofuro_capivara", "Ofurô das Capivaras", 0, 40, 10, 14, 9, Superficie::ofuro, (g, x, z, c, r) -> um(c.bioma, Biome.CEREJEIRAS, Biome.IPES, Biome.BAMBUZAL, Biome.CERRADO, Biome.PANTANAL, Biome.FLORESTA) && firme(g, x, z, c, 9, 12));
        // subsolo
        t("masmorra", "Masmorra", 0, 5, 1, 8, 0, Subsolo::masmorra, null);
        t("mina", "Mina Abandonada", 0, 20, 7, 70, 0, Subsolo::mina, null);
        t("geodo", "Geodo Gigante", 0, 11, 3, 12, 0, Subsolo::geodo, null);
        t("cripta", "Cripta dos Esquecidos", 0, 24, 8, 34, 0, Subsolo::cripta, (g, x, z, c, r) -> c.alt > 60);
        t("vila_goblin", "Toca dos Goblins", 0, 30, 10, 30, 0, Subsolo::goblins, (g, x, z, c, r) -> c.alt > 68);
        t("laboratorio", "Laboratório Perdido", 0, 32, 10, 28, 0, Subsolo::laboratorio, (g, x, z, c, r) -> c.alt > 66);
        t("ninho", "Ninho de Aranhas", 0, 17, 5, 14, 0, Subsolo::ninho, null);
        t("santuario", "Santuário Submerso", 0, 26, 8, 20, 0, Subsolo::santuario, (g, x, z, c, r) -> c.alt < 56 && um(c.bioma, Biome.OCEANO, Biome.OCEANO_FUNDO, Biome.RECIFE));
        t("forja_ana", "Forja Anã", 0, 34, 10, 30, 0, Subsolo::forja, (g, x, z, c, r) -> c.alt > 70);
        t("fossil", "Fóssil Gigante", 0, 16, 5, 20, 0, Subsolo::fossil, null);
        t("jardim_oculto", "Jardim Oculto", 0, 32, 10, 26, 0, Subsolo::jardim, (g, x, z, c, r) -> c.alt > 70);
        t("fortaleza_vazio", "Fortaleza do Vazio", 0, 62, 24, 74, 0, Subsolo::fortalezaVazio, (g, x, z, c, r) -> c.alt > 50);
        // outras dimensões
        t("fortaleza_abismo", "Fortaleza das Brasas", 1, 22, 7, 70, 0, Reinos::brasas, null); t("trono_abismo", "Trono do Senhor do Abismo", 1, 40, 14, 34, 0, Reinos::trono, null); t("bastiao", "Bastião dos Javardos", 1, 24, 8, 28, 0, Reinos::bastiao, null);
        t("arena_vazio", "Arena do Dragão", 2, 1000, 1, 70, 0, Reinos::arenaVazio, null); t("cidade_vazio", "Cidade Estelar", 2, 18, 5, 40, 0, Reinos::cidadeVazio, (g, x, z, c, r) -> (double) x * x + (double) z * z > 760.0 * 760 && topoIlha(g, x, z) > 40);
        t("palacio_prisma", "Palácio da Rainha Prismática", 3, 36, 12, 36, 27, Reinos::palacio, null); t("ruina_cristal", "Ruína de Cristal", 3, 15, 4, 14, 8, Reinos::ruinaCristal, (g, x, z, c, r) -> c.alt > g.mar);
        t("torre_relogio", "Torre do Relojoeiro", 4, 36, 12, 30, 22, Reinos::relogio, null); t("oficina_automatos", "Oficina dos Autômatos", 4, 16, 5, 16, 10, Reinos::oficina, (g, x, z, c, r) -> c.alt > g.mar);
        t("coracao_fungo", "Coração da Mãe-Fungo", 5, 34, 11, 38, 24, Reinos::coracao, null); t("vila_cogumelina", "Vila Cogumelina", 5, 17, 5, 26, 20, Reinos::cogumelinos, (g, x, z, c, r) -> c.alt > g.mar);
        t("castelo_sonho", "Castelo dos Pesadelos", 6, 34, 11, 38, 0, Reinos::sonho, null); t("casa_doce", "Casa de Doces", 6, 13, 4, 12, 0, Reinos::casaDoce, (g, x, z, c, r) -> topoIlha(g, x, z) > 60);
        t("arena_semente", "Arena Ancestral", -2, 30, 10, 34, 24, Reinos::arenaSemente, null); t("ruina_semente", "Ruína Alienígena", -2, 13, 4, 14, 7, Reinos::ruinaSemente, (g, x, z, c, r) -> g.ilhas ? topoIlha(g, x, z) > 30 : c.alt > g.mar);
    }
    /** Primeiro bloco sólido de cima para baixo no terreno cru (ilhas e salões). */
    static int topoIlha(Gerador g, int x, int z) { int y = g.bruto(x >> 4, z >> 4).alt[(z & 15) << 4 | x & 15]; return y; }
}
