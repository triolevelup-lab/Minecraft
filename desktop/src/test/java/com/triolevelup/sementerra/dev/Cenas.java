package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.server.ServerPlayer;
import com.triolevelup.sementerra.server.WorldS;
import com.triolevelup.sementerra.world.BlockEntity;

/** Montagens de máquinas para testes e fotos, construídas direto no servidor. */
public final class Cenas {
    final WorldS w; final int x, y, z; final Player p;
    Cenas(WorldS w, Player p, int x, int y, int z) { this.w = w; this.p = p; this.x = x; this.y = y; this.z = z; }

    /** Monta a cena em volta do jogador (a origem é o bloco em que ele está). */
    static void pedir(final GameServer s, Cliente c, final String nome) {
        s.tarefas.add(new Runnable() { @Override public void run() { for (ServerPlayer p : s.jogadores) { Cenas q = new Cenas((WorldS) p.w, p, 0, 180, 0); q.montar(nome); return; } } });
    }
    void b(int a, int h, int c, String k, int m) { Block q = k.equals("ar") ? Blocks.ALL[0] : Blocks.get(k); w.por(x + a, y + h, z + c, q, m); }
    void b(int a, int h, int c, String k) { b(a, h, c, k, 0); }
    void caixa(int a, int h, int c, int a2, int h2, int c2, String k) { for (int j = h; j <= h2; j++) for (int i = a; i <= a2; i++) for (int l = c; l <= c2; l++) b(i, j, l, k); }
    BlockEntity be(int a, int h, int c) { return w.be(x + a, y + h, z + c); }
    void usa(int a, int h, int c) { w.bloco(x + a, y + h, z + c).usar(w, x + a, y + h, z + c, w.meta(x + a, y + h, z + c), p, 1, 0.5f, 0.5f, 0.5f); }
    void poe(int a, int h, int c, String item, int n) { com.triolevelup.sementerra.auto.Rubrita.inserir(be(a, h, c), ItemStack.of(item, n), 1); }

    /** Direções: 2 norte(-z) 3 sul 4 oeste(-x) 5 leste. Eixos: 0=y 1=z 2=x. */
    void montar(String n) {
        if (n.equals("plataforma")) { caixa(-16, -1, -16, 16, -1, 16, "concreto_cinza_claro"); caixa(-16, 0, -16, 16, 12, 16, "ar"); return; }
        if (n.equals("eixos")) { // motor → eixo → caixa → rodas dentadas pequena e grande
            b(-6, 1, -6, "motor_criativo", 5); b(-5, 1, -6, "eixo", 2); b(-4, 1, -6, "medidor_rotacao", 2); b(-3, 1, -6, "caixa_engrenagens", 0); b(-2, 1, -6, "eixo", 2); b(-1, 1, -6, "roda_dentada", 2); b(-1, 2, -6, "roda_dentada", 2); b(-1, 3, -5, "roda_dentada_grande", 2); b(0, 3, -5, "eixo", 2); b(1, 3, -5, "caixa_marchas", 5); b(2, 3, -5, "roda_dentada", 2); b(-3, 1, -5, "eixo", 1); b(-3, 1, -4, "embreagem", 1); b(-3, 1, -3, "roda_dentada_grande", 1); b(-2, 2, -3, "roda_dentada", 1); b(-3, 1, -7, "transmissao_corrente", 1); b(-3, 2, -7, "transmissao_corrente", 1); b(-3, 3, -7, "transmissao_corrente", 1); b(-3, 3, -8, "eixo", 1); b(2, 0, -8, "manivela", 1); }
        if (n.equals("agua")) { // queda d'água ao lado das rodas
            for (int i = 0; i < 5; i++) { String[] r = {"roda_dagua", "roda_dagua_cobre", "roda_dagua_grande", "roda_magma", "roda_estelar"}; int X = -11 + i * 6, g = i == 2 || i == 4 ? 2 : 1; b(X, 3, -6, r[i], 1); b(X, 3, -5, "eixo", 1); b(X, 3, -4, "roda_dentada", 1); b(X, 4, -4, "roda_dentada", 1); if (i < 4) { b(X + g, 6, -6, i == 3 ? "lava" : "agua"); b(X + g + 1, 6, -6, "concreto_cinza_claro"); b(X + g, 6, -7, "concreto_cinza_claro"); b(X + g, 6, -5, "concreto_cinza_claro"); b(X + g - 1, 6, -6, "concreto_cinza_claro"); b(X + g, 7, -6, "vidro"); } } }
        if (n.equals("moinho")) { caixa(-1, 0, -9, 1, 9, -7, "carvalho_tabuas"); b(0, 8, -6, "rolamento_moinho", 3); b(0, 8, -7, "eixo", 1); b(0, 8, -8, "caixa_engrenagens", 2); b(0, 7, -8, "eixo", 0); for (int i = -7; i <= 7; i++) for (int d = 0; d < 2; d++) { int a = d == 0 ? i : 0, h = d == 0 ? 0 : i; if (i == 0 && d == 1) continue; b(a, 8 + h, -5, i == 0 ? "carvalho_tronco" : "carvalho_cerca", 0); if (i != 0) { int s = i > 0 ? 1 : -1; b(d == 0 ? a : s, 8 + (d == 0 ? -s : h), -5, (i & 1) == 0 ? "pano_branco" : "pano_vermelho", 3); if (Math.abs(i) > 2) b(d == 0 ? a : 2 * s, 8 + (d == 0 ? -2 * s : h), -5, (i & 1) == 0 ? "pano_vermelho" : "pano_branco", 3); } } usa(0, 8, -6); }
        if (n.equals("oficina")) { // fileira de máquinas num eixo só
            String[] m = {"prensa", "serra_mecanica", "triturador", "colheitadeira", "plantadeira"}; b(-7, 1, -6, "motor_criativo", 5); for (int i = 0; i < m.length; i++) { b(-6 + i * 2, 1, -6, m[i], 3); b(-5 + i * 2, 1, -6, "eixo", 2); } b(4, 1, -6, "caixa_engrenagens", 1); b(4, 2, -6, "eixo", 0); b(4, 3, -6, "moedor", 3); b(4, 0, -6, "misturador", 3); b(5, 1, -6, "ventilador", 5); b(5, 1, -7, "eixo", 1);
            poe(-6, 1, -6, "ferro_lingote", 8); poe(-4, 1, -6, "carvalho_tronco", 8); poe(-2, 1, -6, "ferro_bruto", 8); poe(4, 3, -6, "trigo", 12); }
        if (n.equals("esteira")) { // bau → braço → esteira com vento e água → bau
            b(-7, 1, -6, "motor_criativo", 5); b(-8, 0, -5, "bau", 3); poe(-8, 0, -5, "ferro_po", 20); poe(-8, 0, -5, "carvalho_tabuas", 20); b(-6, 1, -6, "caixa_engrenagens", 1); b(-6, 0, -6, "caixa_engrenagens", 2); b(-6, 1, -5, "braco_mecanico", 5); }
        if (n.equals("linha")) { b(-9, 0, -4, "motor_criativo", 3); b(-9, 0, -3, "eixo", 1); for (int i = 0; i < 9; i++) b(-9 + i, 0, -2, "esteira", 5); for (int i = 0; i < 4; i++) b(0, 0, -2 + i, "esteira", 3); b(0, 0, 2, "bau", 2); b(-1, 0, -2, "esteira", 5); for (int i = 0; i < 4; i++) w.soltar(ItemStack.of(new String[]{"ferro_lingote", "carvalho_tabuas", "maca", "diamante"}[i], 1 + i * 9), x - 9 + i * 1.3 + 0.5, y + 1.2, z - 1.5); b(-10, 0, -2, "bau", 5); b(0, 0, -4, "eixo", 1); b(1, 0, 0, "motor_criativo", 4); }
        if (n.equals("energia")) { // geradores → cabos → acumulador → máquinas
            b(-8, 0, -6, "gerador_carvao", 3); poe(-8, 0, -6, "carvao", 8); b(-6, 0, -6, "painel_solar"); b(-5, 0, -6, "painel_solar_avancado"); b(-3, 0, -6, "gerador_geotermico", 3); b(-3, 1, -6, "lava"); b(-3, 1, -7, "vidro"); b(-3, 1, -5, "vidro"); b(-4, 1, -6, "vidro"); b(-2, 1, -6, "vidro"); b(-3, 2, -6, "vidro"); b(-1, 0, -6, "reator_nuclear", 3); for (int i = 0; i < 4; i++) poe(-1, 0, -6, "barra_uranio", 1); ((com.triolevelup.sementerra.auto.Maq.MaqBE) be(-1, 0, -6)).enche(1, 16000, true); b(1, 0, -6, "coletor_raios"); caixa(3, 0, -7, 3, 5, -7, "bloco_bronze"); b(3, 6, -7, "turbina_eolica", 3); b(3, 5, -6, "cabo_ouro"); 
            for (int i = 0; i < 13; i++) b(-8 + i, 0, -5, "cabo_eletro"); b(5, 0, -5, "acumulador_cobre"); b(6, 0, -5, "acumulador_ouro"); b(7, 0, -5, "acumulador_eletro"); String[] q = {"forno_eletrico", "forno_inducao", "triturador_eletrico", "compressor", "serraria_eletrica", "misturador_eletrico", "centrifuga", "fundidora", "extrator", "montadora_auto", "rocheira"}; for (int i = 0; i < q.length; i++) { b(-8 + i, 0, -3, q[i], 3); b(-8 + i, 0, -4, "cabo_ouro"); } b(3, 0, -4, "cabo_eletro"); b(4, 0, -4, "cabo_cobre"); b(5, 0, -4, "cabo_cobre"); b(6, 0, -4, "cabo_cobre"); b(4, 0, -3, "carregador"); poe(4, 0, -3, "bateria", 1); b(5, 0, -3, "lampada_eletrica", 2); b(6, 0, -3, "torre_tesla"); b(7, 0, -4, "cabo_cobre"); b(8, 0, -4, "cerca_eletrica"); b(8, 0, -3, "cerca_eletrica"); b(8, 0, -2, "cerca_eletrica");
            poe(-8, 0, -3, "ferro_bruto", 16); poe(-7, 0, -3, "ferro_bruto", 16); poe(-6, 0, -3, "ferro_bruto", 16); poe(-5, 0, -3, "ferro_lingote", 16); poe(-4, 0, -3, "carvalho_tronco", 16); }
        if (n.equals("canos")) { // lago → bomba → caldeira → turbina e motor a vapor; óleo → refinaria → gerador
            caixa(-9, 0, -8, -7, 0, -6, "concreto_cinza_claro"); b(-8, 0, -7, "agua"); caixa(-9, 1, -8, -7, 1, -6, "ar"); caixa(-10, 1, -9, -6, 1, -5, "concreto_cinza_claro"); caixa(-9, 1, -8, -7, 1, -6, "agua"); b(-8, 2, -7, "bomba_eletrica", 1); b(-8, 2, -6, "acumulador_criativo"); for (int i = 0; i < 4; i++) b(-8 + i, 3, -7, "cano"); b(-4, 3, -7, "tanque"); b(-4, 2, -7, "tanque"); b(-4, 1, -7, "caldeira", 3); b(-4, 0, -7, "lava"); b(-5, 0, -7, "vidro"); b(-3, 0, -7, "vidro"); b(-4, 0, -6, "vidro"); b(-4, 0, -8, "vidro"); for (int i = 0; i < 4; i++) b(-3 + i, 1, -7, i == 1 ? "valvula" : "cano_aco"); b(1, 1, -7, "turbina_vapor", 3); b(0, 1, -6, "cano_aco"); b(0, 1, -5, "motor_vapor", 3); b(1, 1, -5, "eixo", 2); b(2, 1, -5, "roda_dentada_grande", 2); b(-1, 1, -5, "eixo", 2);
            b(4, 0, -7, "tanque_aco"); ((com.triolevelup.sementerra.auto.Maq.MaqBE) be(4, 0, -7)).enche(3, 100000, true); b(5, 0, -7, "bomba_eletrica", 5); b(5, 0, -8, "acumulador_criativo"); b(6, 0, -7, "refinaria", 3); b(6, 0, -8, "acumulador_criativo"); b(7, 0, -7, "cano"); b(8, 0, -7, "gerador_combustao", 3); b(7, 0, -6, "tanque"); b(9, 0, -7, "acumulador_cobre"); b(4, 1, -5, "biodigestor", 3); poe(4, 1, -5, "maca", 32); b(5, 1, -5, "cano"); b(6, 1, -5, "tanque"); for (int i = 0; i < 4; i++) { b(-8 + i, 0, -3, "tanque"); ((com.triolevelup.sementerra.auto.Maq.MaqBE) be(-8 + i, 0, -3)).enche(new int[]{1, 2, 4, 8}[i], 4000 * (i + 1), true); } b(-3, 0, -3, "aspersor"); ((com.triolevelup.sementerra.auto.Maq.MaqBE) be(-3, 0, -3)).enche(1, 4000, true); b(-1, 0, -3, "tanque"); b(0, 0, -3, "bomba_fluido", 5); b(0, 1, -3, "roda_dentada", 2); b(1, 1, -3, "motor_criativo", 4); b(1, 0, -3, "tanque"); ((com.triolevelup.sementerra.auto.Maq.MaqBE) be(-1, 0, -3)).enche(6, 16000, true); }
        if (n.equals("tubos")) { b(-6, 0, -6, "bau", 3); poe(-6, 0, -6, "ferro_lingote", 40); poe(-6, 0, -6, "carvalho_tabuas", 40); poe(-6, 0, -6, "maca", 40); poe(-6, 0, -6, "diamante", 40); b(-5, 0, -6, "tubo_extrator"); for (int i = 0; i < 9; i++) b(-4 + i, 0, -6, "tubo"); b(-4, 1, -6, "tubo"); b(-4, 2, -6, "tubo"); for (int i = 0; i < 4; i++) b(-3 + i, 2, -6, "tubo"); b(1, 2, -6, "tubo_filtro"); b(2, 2, -6, "bau", 3); ((com.triolevelup.sementerra.auto.Logistica.PontaBE) be(1, 2, -6)).poeFiltro("diamante"); b(5, 0, -6, "bau", 3); b(0, 0, -5, "tubo"); b(0, 0, -4, "tubo"); b(0, 0, -3, "terminal", 3); b(3, 0, -5, "tubo_coletor"); w.soltar(ItemStack.of("ouro_lingote", 5), x + 3.5, y + 0.5, z - 1.5); b(-2, 0, -5, "tubo"); b(-2, 0, -4, "bau_ferro", 3); }
        if (n.equals("campo")) { b(0, 0, -6, "campo_forca"); b(1, 0, -6, "acumulador_criativo"); b(4, 0, -6, "teleportador"); b(5, 0, -6, "acumulador_criativo"); b(-4, 4, -6, "perfuratriz"); b(-3, 4, -6, "acumulador_criativo"); caixa(-9, 0, -11, -1, 2, -2, "pedra"); b(7, 0, -6, "torre_tesla"); b(7, 0, -7, "acumulador_criativo"); b(9, 0, -6, "ima_industrial"); b(10, 0, -6, "controlador_clima"); b(11, 0, -6, "fazenda_auto"); }
    }
}
