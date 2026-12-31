package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.auto.Logistica;
import com.triolevelup.sementerra.auto.Maq;
import com.triolevelup.sementerra.auto.Montagem;
import com.triolevelup.sementerra.auto.Veiculos;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Carrinho;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Robo;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.entity.Veiculo;
import com.triolevelup.sementerra.gen.Estrutura;
import com.triolevelup.sementerra.gen.Obra;
import com.triolevelup.sementerra.gen.Parques;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import java.util.ArrayList;
import java.util.List;

/**
 * O zelador do Parque Sementerra: monta as máquinas de cada pavilhão quando o lugar carrega, repõe o que elas gastam,
 * põe veículos novos nas vagas vazias, conduz o trem e solta fogos à noite. A parte fixa (chão, muros, placas) está em gen.Parques.
 */
public final class Parque {
    private final GameServer s; /** Um bit por pavilhão já montado. */ private int feito; private int vez; private final Rng r = new Rng(Parques.SEMENTE);
    Parque(GameServer s, int feito) { this.s = s; this.feito = feito; }
    int feito() { return feito; }
    public boolean montado(int i) { return (feito >> i & 1) != 0; }

    private final java.util.HashSet<String> vistos = new java.util.HashSet<String>();

    /** Quem chega de mãos vazias ganha a chave de regular máquinas, asas e foguetes. */
    private static void kit(ServerPlayer p) { for (int i = 0; i < p.inv.size(); i++) if (p.inv.get(i) != null) return; String[] k = {"chave", "asas_estelares", "foguete_capivara", "foguete_arco_iris", "foguete_saturno", "foguete_coracao", "gancho", "camera"}; int n = 0; for (String q : k) if (com.triolevelup.sementerra.item.Items.achar(q) != null) p.inv.set(n++, ItemStack.of(q, q.startsWith("foguete") ? 32 : 1)); }

    private static boolean carregou(WorldS w, int x0, int z0, int x1, int z1) { for (int a = x0 >> 4; a <= x1 >> 4; a++) for (int b = z0 >> 4; b <= z1 >> 4; b++) if (!w.completa(a, b)) return false; return true; }
    static boolean perto(Player p) { return p.w != null && p.w.dim.id == 0 && Mth.sq(p.x - Parques.CX) + Mth.sq(p.z - Parques.CZ) < Mth.sq(Parques.RAIO + 45.0); }
    private Canteiro ala(WorldS w, int i) { return new Canteiro(w, null, Parques.ox(i), Parques.Y + 1, Parques.oz(i)); }

    void tick() {
        WorldS w = s.mundos.get(0); if (w == null || w.jogs.isEmpty()) return; boolean gente = false; for (ServerPlayer p : w.jogs) if (perto(p)) { gente = true; if (p.idade > 40 && vistos.add(p.nick)) { kit(p); p.diz("§aBem-vindo ao Parque Sementerra! §fTudo aqui funciona de verdade: mexa, dirija e quebre à vontade."); p.diz("§b/parque§f volta ao portão e §b/parque refazer§f conserta tudo. À noite tem fogos: na sua barra há asas e foguetes para entrar na festa."); } } if (!gente) { espera = 0; return; } long t = s.tempo;
        if (t % 3 == 0 && feito != (1 << Parques.ALAS) - 1) for (int k = 0; k < Parques.ALAS; k++) { int i = vez++ % Parques.ALAS; if (montado(i)) continue; int x = Parques.ox(i), z = Parques.oz(i); if (!carregou(w, x - 19, z - 17, x + 19, z + 9)) continue; montar(w, i); feito |= 1 << i; s.salvarInfo(); break; }
        if (t % 20 == 5) for (int i = 0; i < Parques.ALAS; i++) if (montado(i) && (t / 20 + i) % 4 == 0 && carregou(w, Parques.ox(i) - 14, Parques.oz(i) - 12, Parques.ox(i) + 14, Parques.oz(i) + 6)) repor(ala(w, i), i);
        if (t % 2 == 0) reforma(w); if (t >= vagas) vagas = t + (frota(w) ? 8 : 200); trem(w); if (t % 10 == 0) fogos(w); if (t % 12 == 0 && montado(11)) isca(w);
    }
    /** A múmia do fosso anda até o visitante, mesmo no criativo (em que monstro não persegue ninguém), e para na bolha do campo de força. De tempos em tempos vai a um ponto que a torreta enxerga: o pilar dela esconde um canto. */
    private void isca(WorldS w) { Canteiro q = ala(w, 11); if (carregou(w, q.x + 4, q.z - 9, q.x + 11, q.z - 2)) for (Entity e : w.naCaixa(q.x + 4, q.y - 4, q.z - 9, q.x + 11, q.y + 1, q.z - 2, null)) if (e instanceof Mob && !e.morta && ((Mob) e).esp.key.equals("mumia")) { com.triolevelup.sementerra.entity.Player p = w.jogadorPerto(e.x, e.y, e.z, 18); if (p == null || s.tempo % 180 < 72) ((Mob) e).destino(q.x + 6, q.y - 3, q.z - 3.5); else ((Mob) e).destino(p.x, p.y, p.z); } }

    // ------------------------------------------------------------------ montagem
    private void montar(WorldS w, int i) {
        Canteiro q = ala(w, i); try { switch (i) { case 1: praca(q); break; case 3: agua(q); break; case 4: engrenagens(q); break; case 5: rubrita(q); break; case 6: eletrica(q); break; case 7: vapor(q); break; case 8: tubos(q); break; case 9: magia(q); break; case 10: lasers(q); break; case 11: robos(q); break; default: } } catch (RuntimeException e) { s.erro("Parque: " + Parques.nome(i), e); }
    }
    private static void rpm(Canteiro q, int a, int h, int c, int v) { BlockEntity e = q.be(a, h, c); if (e == null) return; e.carregar(new Data().put("al", v - 1)); e.acao(null, 3, 0, null); }

    /** O símbolo do jogo, um cubo com um broto, girando no meio da praça. */
    private static void praca(Canteiro q) {
        q.b(0, 0, -4, "motor_criativo", 1); q.b(0, 1, -4, "rolamento", 1); q.b(0, 2, -4, "quartzo_pilar"); String[] joia = {"bloco_diamante", "bloco_ouro", "bloco_esmeralda", "bloco_rubi", "lampada_amarelo"};
        for (int a = -3; a <= 3; a++) for (int h = 3; h <= 9; h++) for (int c = -3; c <= 3; c++) { if (Math.abs(a) < 3 && h > 3 && h < 9 && Math.abs(c) < 3) continue; int n = (int) (Rng.hash(a * 31 + h * 7 + c * 131, 5) & 1023); boolean verde = h == 9 || h == 8 && n % 3 > 0 || h == 7 && n % 5 == 0; q.b(a, h, c - 4, verde ? n % 4 == 0 ? "concreto_verde" : "concreto_lima" : n % 23 == 0 ? joia[n % 5] : n % 4 == 0 ? "terracota_marrom" : n % 4 == 1 ? "concreto_marrom" : "terracota_laranja"); }
        q.caixa(0, 10, -4, 0, 12, -4, "concreto_verde"); for (int k = -1; k <= 1; k += 2) { q.b(k, 12, -4, "concreto_lima"); q.b(k, 13, -4, "concreto_lima"); q.b(2 * k, 13, -4, "concreto_lima"); q.b(2 * k, 13, -3, "concreto_lima"); q.b(2 * k, 13, -5, "concreto_lima"); q.b(3 * k, 13, -4, "la_lima"); q.b(3 * k, 14, -4, "la_lima"); q.b(2 * k, 14, -4, "la_lima"); }
        rpm(q, 0, 0, -4, 3); if (q.maq(0, 1, -4) != null) q.maq(0, 1, -4).mao(null, 1); for (int[] f : new int[][]{{-3, -7}, {3, -7}, {-3, -1}, {3, -1}}) q.b(f[0], 0, f[1], "lanterna");
    }
    private static final int[] RODA = {-6, -2, 3, 8, 12};
    private static void agua(Canteiro q) {
        String[] k = {"roda_dagua", "roda_dagua_cobre", "roda_dagua_grande", "roda_magma", "roda_estelar"}; for (int i = 0; i < 5; i++) {
            int a = RODA[i], g = i == 2 || i == 4 ? 2 : 1; q.b(a, 3, -6, k[i], 1); q.b(a, 3, -5, "eixo", 1); q.b(a, 3, -4, "dinamo", 2); q.b(a, 2, -4, "cabo_cobre"); q.b(a, 1, -4, "cabo_cobre"); q.b(a, 0, -4, "lampada_eletrica", 2); if (i == 4) continue;
            for (int c = -8; c <= -5; c++) if (c != -6) q.b(a + g, 6, c, "calcario_tijolos"); q.b(a + g + 1, 6, -6, "calcario_tijolos"); q.b(a + g - 1, 6, -6, "calcario_tijolos"); q.b(a + g, 7, -6, "vidro"); q.b(a + g, 6, -6, i == 3 ? "lava" : "agua");
        }
        // moinho: o eixo desce pela torre e entra por baixo da pedra de moer
        int T = -11; q.b(T, 14, -9, "rolamento_moinho", 3); q.b(T, 14, -10, "eixo", 1); q.b(T, 14, -11, "caixa_engrenagens", 2); for (int h = 1; h < 14; h++) q.b(T, h, -11, "eixo", 0); q.b(T, 0, -11, "caixa_engrenagens", 2); q.b(T, 0, -10, "eixo", 1); q.b(T, 0, -9, "caixa_engrenagens", 2); q.b(T, 1, -9, "moedor", 3); q.poe(T, 1, -9, "trigo", 48);
        for (int i = -7; i <= 7; i++) for (int d = 0; d < 2; d++) { int a = d == 0 ? i : 0, h = d == 0 ? 0 : i; if (i == 0 && d == 1) continue; q.b(T + a, 14 + h, -8, i == 0 ? "carvalho_descascado" : "carvalho_cerca", 0); if (i != 0) { int n = i > 0 ? 1 : -1; q.b(T + (d == 0 ? a : n), 14 + (d == 0 ? -n : h), -8, (i & 1) == 0 ? "pano_branco" : "pano_vermelho", 3); if (Math.abs(i) > 2) q.b(T + (d == 0 ? a : 2 * n), 14 + (d == 0 ? -2 * n : h), -8, (i & 1) == 0 ? "pano_vermelho" : "pano_branco", 3); } }
        q.maq(T, 14, -9).mao(null, 1);
    }
    private static void engrenagens(Canteiro q) {
        int A = -7; q.b(A - 6, 1, -6, "motor_criativo", 5); q.b(A - 5, 1, -6, "eixo", 2); q.b(A - 4, 1, -6, "medidor_rotacao", 2); q.b(A - 3, 1, -6, "caixa_engrenagens", 0); q.b(A - 2, 1, -6, "eixo", 2); q.b(A - 1, 1, -6, "roda_dentada", 2); q.b(A - 1, 2, -6, "roda_dentada", 2); q.b(A - 1, 3, -5, "roda_dentada_grande", 2); q.b(A, 3, -5, "eixo", 2); q.b(A + 1, 3, -5, "caixa_marchas", 5); q.b(A + 2, 3, -5, "roda_dentada", 2);
        q.b(A - 3, 1, -5, "eixo", 1); q.b(A - 3, 1, -4, "embreagem", 1); q.b(A - 3, 1, -3, "roda_dentada_grande", 1); q.b(A - 2, 2, -3, "roda_dentada", 1); q.b(A - 3, 1, -7, "transmissao_corrente", 1); q.b(A - 3, 2, -7, "transmissao_corrente", 1); q.b(A - 3, 3, -7, "transmissao_corrente", 1); q.b(A - 3, 3, -8, "eixo", 1);
        // oficina: cinco máquinas num eixo só
        A = 8; String[] m = {"prensa", "serra_mecanica", "triturador", "colheitadeira", "plantadeira"}; q.b(A - 7, 1, -6, "motor_criativo", 5); for (int i = 0; i < m.length; i++) { q.b(A - 6 + i * 2, 1, -6, m[i], 3); q.b(A - 5 + i * 2, 1, -6, "eixo", 2); } q.b(A + 4, 1, -6, "caixa_engrenagens", 1); q.b(A + 4, 2, -6, "eixo", 0); q.b(A + 4, 3, -6, "moedor", 3); q.b(A + 4, 0, -6, "misturador", 3); q.b(A + 5, 1, -6, "ventilador", 5); q.b(A + 5, 1, -7, "eixo", 1);
        // canteiro da colheitadeira e da plantadeira
        for (int c = -5; c <= -1; c++) for (int a = 7; a <= 11; a++) q.b(a, 0, c, a == 7 || a == 11 || c == -1 ? "carvalho_descascado" : a == 9 ? "agua" : "terra_arada", a == 8 || a == 10 ? 7 : 0); for (int c = -5; c <= -2; c++) q.b(8, 1, c, "cultivo_trigo", 4 - (c + 5)); q.poe(10, 1, -6, "sementes_trigo", 32);
        // circuito fechado de esteiras
        for (int a = -13; a <= -4; a++) q.b(a, 0, -2, "esteira", 5); for (int c = -2; c <= 0; c++) q.b(-3, 0, c, "esteira", 3); for (int a = -3; a >= -12; a--) q.b(a, 0, 1, "esteira", 4); for (int c = 1; c >= -1; c--) q.b(-13, 0, c, "esteira", 2); q.b(-8, 0, -3, "motor_criativo", 3); q.b(-2, 0, -1, "motor_criativo", 4); q.b(-8, 0, 2, "motor_criativo", 2); q.b(-14, 0, 0, "motor_criativo", 5);
        // manivela que sopra quem fica em cima
        q.b(0, 0, -2, "caixa_engrenagens", 2); q.b(0, 1, -2, "ventilador", 1); q.b(0, 0, -1, "manivela", 3);
    }
    private static final String[] VOLTAS = {"maca", "ferro_lingote", "diamante", "carvalho_tabuas", "girassol", "ouro_lingote", "coco", "esmeralda"};

    /** Nota da escala de dó: 0 = dó. */
    private static int grau(int g) { return new int[]{5, 7, 9, 10, 12, 14, 16, 17}[g]; }
    private static void rubrita(Canteiro q) {
        String[] pt = {"porta_e", "porta_ou", "porta_xou", "porta_nao_e"}; for (int i = 0; i < 4; i++) { int a = -12 + i * 4; q.b(a, 0, -9, "bloco_ferro"); q.b(a, 1, -9, "lampada_rubrita"); q.b(a, 0, -8, pt[i], 0); q.b(a - 1, 0, -8, "alavanca", 1); q.b(a + 1, 0, -8, "alavanca", 1); }
        q.b(3, 0, -8, "relogio_rubrita", 1 | 3 << 3); q.b(4, 0, -8, "contador", 1); q.b(5, 0, -8, "mostrador"); q.b(7, 0, -9, "bloco_ouro"); q.b(7, 1, -9, "lampada_rubrita"); q.b(7, 0, -8, "sorteador", 0); q.b(7, 0, -7, "botao_pedra", 1);
        // passagem: pistões grudentos nos dois lados do vão, com receptores sem fio no próprio muro
        for (int h = 0; h < 2; h++) { q.b(7, h, -12, "receptor", 9 << 1); q.b(14, h, -12, "receptor", 9 << 1); q.b(8, h, -12, "pistao_grudento", 5); q.b(13, h, -12, "pistao_grudento", 4); q.b(9, h, -12, "ar"); q.b(12, h, -12, "ar"); q.b(9, h, -12, "concreto_vermelho"); q.b(12, h, -12, "concreto_vermelho"); q.b(10, h, -12, "ar"); q.b(11, h, -12, "ar"); for (int c = -13; c <= -11; c += 2) { q.b(8, h, c, "concreto_vermelho"); q.b(9, h, c, "concreto_vermelho"); q.b(12, h, c, "concreto_vermelho"); q.b(13, h, c, "concreto_vermelho"); } }
        q.b(13, 0, -7, "transmissor", 9 << 1); q.b(13, 1, -7, "alavanca", 1); q.usa(13, 1, -7);
        // piano no chão (longe um passo da caixa de música, para um não tocar o outro)
        for (int i = 0; i < 8; i++) { int a = -13 + i; q.b(a, -2, 2, "carvalho_tabuas"); q.b(a, -1, 2, "bloco_nota", grau(i)); q.b(a, 0, 2, i % 2 == 0 ? "betula_placa" : "carvalho_escuro_placa"); }
        musica(q);
    }
    /** Ode à Alegria (Beethoven) numa fila de repetidores sob o piso de vidro: cada nota espera a duração da anterior. */
    static final int[][] ODE = {{2, 4}, {2, 4}, {3, 4}, {4, 4}, {4, 4}, {3, 4}, {2, 4}, {1, 4}, {0, 4}, {0, 4}, {1, 4}, {2, 4}, {2, 6}, {1, 2}, {1, 8}, {2, 4}, {2, 4}, {3, 4}, {4, 4}, {4, 4}, {3, 4}, {2, 4}, {1, 4}, {0, 4}, {0, 4}, {1, 4}, {2, 4}, {1, 6}, {0, 2}, {0, 8}};
    private static void musica(Canteiro q) {
        int a = -13, c = -5, d = 1; q.caixa(-13, -3, -5, 13, -3, 1, "pedra"); q.b(a, -2, c, "fio_rubrita"); q.b(a, -1, c, "bloco_ouro"); q.b(a, 0, c, "carvalho_botao", 1); int espera = 4;
        for (int i = 0; i < ODE.length; i++) {
            int n = espera > 4 ? 2 : 1, dir = d > 0 ? 1 : 3, dx = d, dz = 0; if (a + d * (n + 1) > 13 || a + d * (n + 1) < -13) { dir = 2; dx = 0; dz = 1; d = -d; }
            int resta = espera; for (int k = 0; k < n; k++) { a += dx; c += dz; int t = Math.min(4, n == 2 && k == 0 ? resta - 1 : resta); resta -= t; q.b(a, -2, c, "repetidor", dir | t - 1 << 3); q.b(a, -1, c, "vidro"); } a += dx; c += dz; q.b(a, -2, c, "bloco_ouro"); q.b(a, -1, c, "bloco_nota", grau(ODE[i][0])); espera = ODE[i][1];
        }
    }
    private static void eletrica(Canteiro q) {
        q.b(-8, 0, -6, "gerador_carvao", 3); q.poe(-8, 0, -6, "carvao", 16); q.b(-6, 0, -6, "painel_solar"); q.b(-5, 0, -6, "painel_solar_avancado"); q.b(-3, 0, -6, "gerador_geotermico", 3); q.b(-3, 1, -7, "vidro"); q.b(-3, 1, -5, "vidro"); q.b(-4, 1, -6, "vidro"); q.b(-2, 1, -6, "vidro"); q.b(-3, 1, -6, "lava"); q.b(-3, 2, -6, "vidro"); q.b(-1, 0, -6, "reator_nuclear", 3); q.poe(-1, 0, -6, "barra_uranio", 1); q.maq(-1, 0, -6).enche(1, 16000, true); q.b(1, 0, -6, "coletor_raios"); q.caixa(3, 0, -7, 3, 5, -7, "bloco_bronze"); q.b(3, 6, -7, "turbina_eolica", 3); for (int h = 5; h >= 0; h--) q.b(3, h, -6, "cabo_ouro");
        for (int i = 0; i < 13; i++) q.b(-8 + i, 0, -5, "cabo_eletro"); q.b(5, 0, -5, "acumulador_cobre"); q.b(6, 0, -5, "acumulador_ouro"); q.b(7, 0, -5, "acumulador_eletro"); for (int a = 5; a <= 7; a++) q.maq(a, 0, -5).en = q.maq(a, 0, -5).enMax / 2; for (int i = 0; i < FORNO.length; i++) { q.b(-8 + i, 0, -3, FORNO[i], 3); q.b(-8 + i, 0, -4, "cabo_ouro"); } q.b(3, 0, -4, "cabo_eletro"); for (int a = 4; a <= 7; a++) q.b(a, 0, -4, "cabo_cobre"); q.b(4, 0, -3, "carregador"); q.poe(4, 0, -3, "bateria", 1); q.b(5, 0, -3, "lampada_eletrica", 2); q.b(6, 0, -3, "torre_tesla"); q.b(8, 0, -4, "cerca_eletrica"); q.b(8, 0, -3, "cerca_eletrica"); q.b(8, 0, -2, "cerca_eletrica");
        // letreiro de lâmpadas elétricas na parede, ligado na mesma rede
        for (int a = -13; a <= -10; a++) q.b(a, 0, -5, "cabo_eletro"); q.b(-9, 0, -5, "cabo_eletro"); for (int h = 0; h < 4; h++) { q.b(-13, h, -6, "cabo_cobre"); q.b(-12, h, -6, "lampada_eletrica", 2); } q.b(8, 0, -5, "cabo_cobre"); for (int a = 8; a <= 12; a++) { q.b(a, 0, -6, "cabo_cobre"); if (a > 8) q.b(a, 0, -5, "lampada_eletrica", 2); }
    }
    private static final String[] FORNO = {"forno_eletrico", "forno_inducao", "triturador_eletrico", "compressor", "serraria_eletrica", "misturador_eletrico", "centrifuga", "fundidora", "extrator", "montadora_auto", "rocheira"};
    private static void vapor(Canteiro q) {
        q.caixa(-9, 0, -8, -7, 0, -6, "concreto_cinza_claro"); q.b(-8, 0, -7, "agua"); q.caixa(-10, 1, -9, -6, 1, -5, "concreto_cinza_claro"); q.caixa(-9, 1, -8, -7, 1, -6, "agua"); q.b(-8, 2, -7, "bomba_eletrica", 1); q.b(-8, 2, -6, "acumulador_criativo"); for (int i = 0; i < 4; i++) q.b(-8 + i, 3, -7, "cano"); q.b(-4, 3, -7, "tanque"); q.b(-4, 2, -7, "tanque"); q.b(-4, 1, -7, "caldeira", 3); q.b(-5, 0, -7, "vidro"); q.b(-3, 0, -7, "vidro"); q.b(-4, 0, -6, "vidro"); q.b(-4, 0, -8, "vidro"); q.b(-4, 0, -7, "lava"); for (int i = 0; i < 4; i++) q.b(-3 + i, 1, -7, i == 1 ? "valvula" : "cano_aco"); q.b(1, 1, -7, "turbina_vapor", 3); q.b(1, 0, -7, "cabo_cobre"); q.b(2, 0, -7, "lampada_eletrica", 2); q.b(0, 1, -6, "cano_aco"); q.b(0, 1, -5, "motor_vapor", 3); q.b(1, 1, -5, "eixo", 2); q.b(2, 1, -5, "roda_dentada_grande", 2); q.b(-1, 1, -5, "eixo", 2); q.b(-2, 1, -5, "roda_dentada_grande", 2);
        q.b(4, 0, -7, "tanque_aco"); q.maq(4, 0, -7).enche(3, 100000, true); q.b(5, 0, -7, "bomba_eletrica", 5); q.b(5, 0, -8, "acumulador_criativo"); q.b(6, 0, -7, "refinaria", 3); q.b(6, 0, -8, "acumulador_criativo"); q.b(7, 0, -7, "cano"); q.b(8, 0, -7, "gerador_combustao", 3); q.b(7, 0, -6, "tanque"); q.b(9, 0, -7, "acumulador_cobre"); q.b(4, 1, -5, "biodigestor", 3); q.b(4, 0, -5, "concreto_cinza_claro"); q.b(6, 0, -5, "concreto_cinza_claro"); q.poe(4, 1, -5, "maca", 32); q.b(5, 1, -5, "cano"); q.b(6, 1, -5, "tanque");
        int[] f = {1, 2, 4, 8}; for (int i = 0; i < 4; i++) { q.b(-13 + i, 0, -5, "tanque"); q.maq(-13 + i, 0, -5).enche(f[i], 4000 * (i + 1), true); } q.b(-3, 0, -2, "aspersor"); q.maq(-3, 0, -2).enche(1, 4000, true); q.b(-1, 0, -3, "tanque"); q.maq(-1, 0, -3).enche(6, 16000, true); q.b(0, 0, -3, "bomba_fluido", 5); q.b(0, 1, -3, "roda_dentada", 2); q.b(1, 1, -3, "motor_criativo", 4); q.b(1, 0, -3, "tanque"); for (int h = 0; h < 5; h++) { q.b(12, h, -7, "tanque"); q.maq(12, h, -7).enche(new int[]{1, 6, 3, 2, 8}[h], 16000, true); }
    }
    private static final String[] CARGA = {"ferro_lingote", "carvalho_tabuas", "maca", "diamante"};
    private static void tubos(Canteiro q) {
        q.b(-11, 1, -8, "bau", 3); for (String k : CARGA) q.poe(-11, 1, -8, k, 24); q.b(-10, 1, -8, "tubo_extrator"); for (int a = -9; a <= 10; a++) q.b(a, 1, -8, "tubo"); for (int i = 0; i < 4; i++) { int a = -6 + i * 5; q.b(a, 1, -7, "tubo_filtro"); ((Logistica.PontaBE) q.be(a, 1, -7)).poeFiltro(CARGA[i]); q.b(a, 1, -6, "bau_ferro", 3); q.b(a, 0, -6, "tubo_extrator"); } q.b(11, 1, -8, "terminal", 3);
        for (int a = 9; a >= -11; a--) q.b(a, 0, -5, "tubo"); for (int c = -6; c >= -8; c--) q.b(-11, 0, c, "tubo"); q.b(-4, 0, -1, "tubo_coletor"); q.b(-3, 0, -1, "tubo"); q.b(-2, 0, -1, "tubo"); q.b(-1, 0, -1, "bau", 3);
    }
    private static void magia(Canteiro q) {
        for (int i = 0; i < 5; i++) for (int j = 0; j < 4; j++) if ((i + j) % 2 == 0) { q.b(-8 + i, -1, -8 + j, "grama"); q.b(-8 + i, 0, -8 + j, i % 3 == 0 ? "cravo" : i % 3 == 1 ? "miosotis" : "alho_roxo"); } q.b(-6, 0, -6, "ar"); q.b(-6, 0, -6, "cristal_mana"); q.b(-4, 0, -5, "cristal_mana"); q.b(-3, 0, -7, "condutor_mana"); q.b(0, 0, -6, "piscina_mana"); q.maq(0, 0, -6).en = 80000; q.b(4, 0, -7, "condutor_mana");
        String[] t = {"cura", "crescimento", "protecao", "voo", "chuva", "sorte", "tempo"}; for (int i = 0; i < 7; i++) q.b(-6 + i * 2, 0, -3, "totem_" + t[i]); q.b(2, 0, -5, "pedestal"); ItemStack e = ItemStack.of("espada_diamante"); e.gasto = 300; q.maq(2, 0, -5).inv.set(0, e); q.b(7, 0, -6, "torre_arcana");
        for (int[] c : new int[][]{{-12, -9}, {-10, -10}, {-11, -7}}) { q.b(c[0], 0, c[1], "bloco_ametista"); q.b(c[0], 1, c[1], "cristal_mana"); }
    }
    private static void lasers(Canteiro q) {
        for (int i = 0; i < 7; i++) { q.b(-8, 0, -9 + i, "emissor_laser", 5); q.b(-9, 0, -9 + i, "acumulador_criativo"); q.cor(-8, 0, -9 + i, i + 1); } q.b(-3, 0, -9, "receptor_laser", 4); q.b(-2, 0, -9, "lampada_rubrita"); q.b(-3, 0, -6, "receptor_laser", 4); q.b(-3, 1, -6, "lampada_eletrica"); q.b(-2, 0, -6, "acumulador_cobre"); q.b(-4, 0, -8, "vidro_verde"); for (int i = 0; i < 3; i++) q.b(3 + i, 0, -3, i == 0 ? "vidro" : "pedra");
        for (int c : new int[]{-8, -5, 1}) { q.b(12, 0, c, "receptor_laser", 4); q.b(13, 0, c, "lampada_rubrita"); } q.b(0, 0, -3, "prisma_bloco"); q.b(0, 0, -7, "espelho", 0); q.b(0, 0, 1, "espelho", 1); q.b(6, 0, -7, "receptor_laser", 4); q.b(5, -1, -4, "acumulador_criativo"); q.b(5, 0, -4, "emissor_laser", 1); q.cor(5, 0, -4, 4); q.b(5, 4, -4, "divisor_feixe", 2); q.b(8, 4, -4, "filtro_cor", 4); q.b(9, 4, -4, "lente_corte"); q.b(11, 4, -4, "espelho", 2); for (int a = 5; a <= 11; a += 6) { q.b(a, 7, -4, "receptor_laser", 0); q.b(a, 8, -4, "lampada_rubrita"); }
    }
    private static void robos(Canteiro q) {
        q.b(-10, 0, -7, "doca_drone"); q.b(-10, 0, -8, "acumulador_criativo"); q.poe(-10, 0, -7, "bau", 12); q.poe(-10, 0, -7, "maca", 30); q.caixa(-7, 0, -10, -5, 3, -8, "bloco_aco"); q.b(-6, 4, -9, "doca_drone"); q.be(-6, 4, -9).acao(null, 1, 0, null); q.b(-3, 0, -7, "estacao_robo", 3); q.b(-3, 0, -8, "acumulador_criativo");
        // fosso dos zumbis: a torreta atira de cima
        q.caixa(4, -1, -9, 10, -1, -3, "concreto_amarelo"); q.caixa(5, -4, -8, 9, -4, -4, "pedra_tijolos"); q.caixa(5, -3, -8, 9, 0, -4, "ar"); for (int h = -3; h <= -2; h++) for (int a = 4; a <= 10; a++) for (int c = -9; c <= -3; c++) if (a == 4 || a == 10 || c == -9 || c == -3) q.b(a, h, c, "pedra_tijolos"); q.b(7, -4, -6, "lampada_vermelho");
        q.caixa(4, 0, -9, 4, 1, -9, "bloco_aco"); q.b(4, 2, -9, "acumulador_criativo"); q.b(4, 3, -9, "torreta"); q.poe(4, 3, -9, "flecha", 64); // na quina da borda: só o canto ao pé do pilar fica escondido
        q.b(12, 0, -8, "campo_forca"); q.b(12, 0, -9, "acumulador_criativo"); for (int i = 0; i < 5 && q.maq(12, 0, -8).alcance() > 7; i++) q.be(12, 0, -8).acao(null, 1, 0, null); /* bolha de 4: para no meio do fosso e barra a múmia */ q.b(12, 0, -1, "controlador_clima"); q.b(-13, 0, -2, "teleportador"); q.b(-13, 0, -3, "acumulador_criativo");
        for (int i = 0; i < 3; i++) { Robo b = new Robo(); b.pos(q.x - 3.5 + i * 2, q.y, q.z - 3.5); q.w.nascer(b); }
    }

    // ------------------------------------------------------------------ reposição
    private static int conta(Inv v, String item) { int n = 0; for (int i = 0; i < v.size(); i++) { ItemStack k = v.get(i); if (k != null && k.item.key.equals(item)) n += k.n; } return n; }
    /** Completa um insumo e joga fora o excesso de produtos (só se a máquina esperada ainda estiver lá). */
    private static void rep(Canteiro q, int a, int h, int c, String bloco, String item, int n) {
        if (!q.bl(a, h, c).key.equals(bloco)) return; BlockEntity e = q.be(a, h, c); Inv v = e == null ? null : e.inv(); if (v == null) return; int t = conta(v, item); if (t < n / 2) q.poe(a, h, c, item, n - t); boolean cheio = false; for (int i = 0; i < v.size(); i++) { ItemStack k = v.get(i); if (k != null && !k.item.key.equals(item) && k.n >= Math.min(48, k.max())) cheio = true; } if (cheio) { for (int i = 0; i < v.size(); i++) if (v.get(i) != null && !v.get(i).item.key.equals(item)) v.set(i, null); e.marcar(); }
    }
    private static void liquido(Canteiro q, int a, int h, int c, String bloco, int tipo, int n) { if (q.bl(a, h, c).key.equals(bloco)) { Maq.MaqBE e = q.maq(a, h, c); if (e != null && e.fq < n / 2 && (e.fq == 0 || e.ft == tipo)) e.enche(tipo, n - e.fq, true); } }
    private static void esvazia(Canteiro q, int a, int h, int c, String bloco) { if (q.bl(a, h, c).key.equals(bloco)) { Maq.MaqBE e = q.maq(a, h, c); if (e != null && e.fq > e.fMax * 0.9f) e.tira(e.fq); } }
    private static void passagem(Canteiro q, int a, int h, int c, boolean aberta) { BlockEntity e = q.be(a, h, c); if (e instanceof Logistica.PontaBE && q.bl(a, h, c).key.equals("tubo_extrator")) ((Logistica.PontaBE) e).soFiltro(aberta ? null : "ovo_dna"); }
    private void repor(Canteiro q, int i) {
        switch (i) {
            case 3: rep(q, -11, 1, -9, "moedor", "trigo", 48); break;
            case 4: rep(q, 2, 1, -6, "prensa", "ferro_lingote", 32); rep(q, 4, 1, -6, "serra_mecanica", "carvalho_tronco", 32); rep(q, 6, 1, -6, "triturador", "ferro_bruto", 32); rep(q, 12, 3, -6, "moedor", "trigo", 32); rep(q, 10, 1, -6, "plantadeira", "sementes_trigo", 32); boolean pl = q.bl(10, 1, -6).key.equals("plantadeira");
                for (int c = -5; c <= -2; c++) { Block b = q.bl(8, 1, c); if (b.key.equals("cultivo_trigo")) b.adubar(q.w, q.x + 8, q.y + 1, q.z + c, q.w.meta(q.x + 8, q.y + 1, q.z + c), r); if (pl && q.bl(10, 1, c).key.equals("cultivo_trigo") && s.tempo % 400 < 80) { q.b(10, 1, c, "ar"); q.b(10, 0, c, "terra"); } }
                { int n = 0; for (Entity e : q.w.naCaixa(q.x + 6, q.y, q.z - 6, q.x + 13, q.y + 3, q.z + 1, null)) if (e instanceof ItemEnt && ++n > 3) e.morta = true; } if (q.bl(-13, 0, -2).key.equals("esteira") && q.bl(-3, 0, 1).key.equals("esteira")) { int n = 0, vaz = -1; for (int k = 0; k < 26; k++) { int[] p = anel(k); BlockEntity e = q.be(p[0], 0, p[1]); if (e == null || e.inv() == null) continue; boolean tem = false; for (int j = 0; j < e.inv().size(); j++) if (e.inv().get(j) != null) { tem = true; n++; } if (!tem && k % 3 == 0) vaz = k; } if (n < 8 && vaz >= 0) { int[] p = anel(vaz); q.poe(p[0], 0, p[1], VOLTAS[(n + (int) (s.tempo / 20)) % VOLTAS.length], 1); } } break;
            case 6: rep(q, -8, 0, -6, "gerador_carvao", "carvao", 16); rep(q, -1, 0, -6, "reator_nuclear", "barra_uranio", 2); liquido(q, -1, 0, -6, "reator_nuclear", 1, 16000); String[] in = {"ferro_bruto", "cobre_bruto", "ouro_bruto", "ferro_lingote", "carvalho_tronco"}; for (int k = 0; k < in.length; k++) rep(q, -8 + k, 0, -3, FORNO[k], in[k], 24); rep(q, 2, 0, -3, "rocheira", "ar", 0); break;
            case 7: liquido(q, 4, 0, -7, "tanque_aco", 3, 100000); rep(q, 4, 1, -5, "biodigestor", "maca", 32); liquido(q, -3, 0, -2, "aspersor", 1, 4000); { Maq.MaqBE cheio = q.maq(1, 0, -3), vazio = q.maq(-1, 0, -3); if (cheio != null && vazio != null && cheio.fq > 15000) { cheio.tira(16000); vazio.enche(6, 16000, true); } } esvazia(q, 7, 0, -6, "tanque"); esvazia(q, 6, 1, -5, "tanque"); break;
            case 8: { int n = 0; boolean ok = true; for (int k = 0; k < 5; k++) { BlockEntity e = k == 4 ? q.be(-11, 1, -8) : q.be(-6 + k * 5, 1, -6); if (e == null || e.inv() == null) ok = false; else for (String c : CARGA) n += conta(e.inv(), c); } if (ok && n < 40) for (String c : CARGA) q.poe(-11, 1, -8, c, 12);
                // ida (separa), descanso e volta: os extratores se revezam para a central nunca parar
                int f = (int) (s.tempo / 80 & 3); passagem(q, -10, 1, -8, f < 2); for (int k = 0; k < 4; k++) passagem(q, -6 + k * 5, 0, -6, f == 3); break; }
            case 9: if (q.bl(0, 0, -6).key.equals("piscina_mana")) { Maq.MaqBE e = q.maq(0, 0, -6); if (e != null && e.en < 60000) e.en = 80000; } if (q.bl(2, 0, -5).key.equals("pedestal")) { BlockEntity e = q.be(2, 0, -5); Inv v = e == null ? null : e.inv(); if (v != null && v.get(0) != null && v.get(0).item.key.equals("espada_diamante") && v.get(0).gasto < 20) v.get(0).gasto = 300; } break;
            case 11: rep(q, 4, 3, -9, "torreta", "flecha", 64); { BlockEntity a = q.be(-10, 0, -7), b = q.be(-6, 4, -9); if (a != null && b != null && a.inv() != null && b.inv() != null && conta(a.inv(), "maca") == 0 && s.tempo % 400 < 90) { b.inv().limpar(); b.marcar(); q.poe(-10, 0, -7, "maca", 30); q.poe(-10, 0, -7, "bau", 12); } }
                if (s.dificuldade > 0 && s.tempo % 160 < 80 && q.bl(7, -4, -6).key.equals("lampada_vermelho")) { boolean ha = false; for (Entity e : q.w.naCaixa(q.x + 4, q.y - 4, q.z - 9, q.x + 11, q.y + 1, q.z - 2, null)) if (e instanceof Mob && !e.morta) ha = true; if (!ha) { Mob m = new Mob(Species.get("mumia")); m.pos(q.x + 7.5, q.y - 3, q.z - 5.5); m.persistente = true; q.w.nascer(m); q.w.fx(Fxs.PORTAL, m.x, m.y + 1, m.z, 24, 0.5f, 0.1f, 0); } } break;
            default: }
    }
    /** As 26 posições do circuito de esteiras, em ordem. */
    private static int[] anel(int k) { if (k < 10) return new int[]{-13 + k, -2}; k -= 10; if (k < 3) return new int[]{-3, -2 + k}; k -= 3; if (k < 10) return new int[]{-3 - k, 1}; return new int[]{-13, 1 - (k - 10)}; }

    // ------------------------------------------------------------------ veículos
    /** {modelo, x, h, z a partir do centro, rumo}. Vaga vazia ganha um novo. */
    private static final Object[][] VAGAS = {{"kart", -48, 0, 35, 180}, {"carro", -43, 0, 35, 180}, {"trator", -37, 0, 35, 180}, {"tuneladora", -31, 0, 35, 180}, {"helicoptero", -25, 0, 34, 180}, {"lancha_grande", 42, 0, 34, 90}, {"aviao", -18, 0, 64, 270}, {"dirigivel", 24, 0, 67, 180}};
    private long vagas;
    private boolean frota(WorldS w) {
        int total = 0; for (Entity e : w.entidades) if (e instanceof Veiculo) total++; if (total > 18) return false;
        for (Object[] v : VAGAS) { int x = Parques.CX + (Integer) v[1], y = Parques.Y + 1 + (Integer) v[2], z = Parques.CZ + (Integer) v[3]; if (!carregou(w, x - 9, z - 9, x + 9, z + 9)) continue; boolean tem = false; for (Entity e : w.naCaixa(x - 6, y - 3, z - 6, x + 7, y + 8, z + 7, null)) if ((e instanceof Veiculo || e instanceof Player && !((Player) e).espectador()) && Math.abs(e.x - x - 0.5) < 2.6 && Math.abs(e.z - z - 0.5) < 4) tem = true; if (tem) continue; Veiculos.criar(w, (String) v[0], x + 0.5, y, z + 0.5, (Integer) v[4]); w.fx(Fxs.BRILHO, x + 0.5, y + 1, z + 0.5, 20, 1.5f, 0.05f, 0); return true; }
        return false;
    }

    // ------------------------------------------------------------------ trem
    private int espera, vazio, parte, ultimo = -1; private boolean voltou;
    private void trem(WorldS w) {
        int x = Parques.CX, y = Parques.Y + 1 + Parques.EST_H, z = Parques.CZ + Parques.EST_V; if (!carregou(w, x - 18, z - 2, x + 18, z + 2) || !w.bloco(x, y, z).key.equals("trilho_eletrico")) return;
        if (parte > 0 && --parte == 0) w.por(x, y - 1, z, Blocks.get("quartzo_polida"), 0); Carrinho aqui = null; ArrayList<Carrinho> perto = null;
        for (Entity e : w.naCaixa(x - 2, y - 0.5, z - 0.5, x + 18, y + 1.5, z + 1.5, null)) { if (!(e instanceof Carrinho) || e.morta) continue; Carrinho c = (Carrinho) e; if (Math.abs(c.x - x - 0.5) < 1.7) { if (aqui == null || aqui.passageiros.isEmpty()) { if (aqui != null) { if (perto == null) perto = new ArrayList<Carrinho>(); perto.add(aqui); } aqui = c; continue; } } if (perto == null) perto = new ArrayList<Carrinho>(); perto.add(c); if (!c.passageiros.isEmpty() && parte == 0) ultimo = c.eid; }
        // quem espera vazio sai da frente de quem está chegando
        if (perto != null && aqui != null && parte == 0) for (Carrinho c : perto) { if (c.passageiros.isEmpty()) sumir(w, c); else if (aqui.passageiros.isEmpty()) { sumir(w, aqui); aqui = null; break; } }
        if (aqui == null) { espera = 0; if (perto == null && ++vazio > 50) { vazio = 0; Carrinho c = new Carrinho(); c.pos(x + 0.5, y + 0.1, z + 0.5); c.vx = -0.001; w.nascer(c); } return; } vazio = 0; if (parte > 0) return;
        if (aqui.passageiros.isEmpty()) { espera = 0; voltou = false; return; } Entity g = aqui.passageiros.get(0); if (espera++ == 0) { voltou = ultimo == aqui.eid; if (g instanceof Player) w.aviso((Player) g, voltou ? "Fim da volta! Agache para descer ou fique para mais uma" : "O trem do Parque já vai partir. Segure-se!"); if (!voltou) w.som(Som.SINO, x + 0.5, y + 1, z + 0.5, 1, 1.2f); }
        if (espera < (voltou ? 160 : 45)) return; espera = 0; ultimo = -1; parte = 50; w.por(x, y - 1, z, Blocks.get("bloco_rubrita"), 0); aqui.empurrar(-1, 0, 0.35); w.som(Som.VAPOR, x + 0.5, y + 1, z + 0.5, 1, 0.9f);
    }
    private static void sumir(WorldS w, Carrinho c) { w.fx(Fxs.FUMACA, c.x, c.y + 0.4, c.z, 8, 0.3f, 0.02f, 0); c.morta = true; }

    // ------------------------------------------------------------------ fogos
    private long proximo;
    /** À noite, uma queima de fogos atrás do parque e dos lados. */
    private void fogos(WorldS w) {
        long h = s.hora % 24000; if (h < 13200 || h > 22000 || s.climaAgora() > 0) return; if (s.tempo < proximo) return; int n = r.nextInt(5) == 0 ? 3 : 1; for (int i = 0; i < n; i++) { double a = r.nextFloat() * Math.PI * 2, d = 46 + r.nextInt(30), x = Parques.CX + Math.sin(a) * d, z = Parques.CZ - Math.cos(a) * d; if (!w.carregado(Mth.floor(x), Mth.floor(z))) continue; Projetil.foguete(w, x, w.topo(Mth.floor(x), Mth.floor(z)) + 0.5, z, r.nextInt(Projetil.FESTAS), r); } proximo = s.tempo + r.range(14, 46);
    }

    // ------------------------------------------------------------------ refazer
    private List<Estrutura.Peca> obras; private int obra;
    /** Volta tudo ao que era, peça por peça: chão, muros, placas, bichos e máquinas. */
    void refazer(WorldS w) { obras = Parques.pecas(w.ger); obra = 0; }
    public boolean refazendo() { return obras != null; }
    private void reforma(final WorldS w) {
        if (obras == null) return; if (obra >= obras.size()) { obras = null; s.falar("O Parque está novinho em folha"); return; } final Estrutura.Peca p = obras.get(obra); if (!carregou(w, p.x0, p.z0, p.x1, p.z1)) { obra++; return; } final int i = obra - 2;
        if (i >= 0 && i < Parques.ALAS) for (Entity e : w.naCaixa(p.x0, p.y0, p.z0, p.x1 + 1, p.y1 + 1, p.z1 + 1, null)) if (e instanceof ItemEnt || e instanceof Robo) e.morta = true;
        // de baixo para cima, sem avisar vizinhos: nada cai nem escorre no meio da obra
        Obra o = new Obra() {
            @Override public int id(int x, int y, int z) { return w.id(x, y, z); } @Override public int meta(int x, int y, int z) { return w.meta(x, y, z); }
            @Override public void set(int x, int y, int z, int id, int meta) { if (w.id(x, y, z) != id || w.meta(x, y, z) != meta) w.por(x, y, z, id, meta, false); }
            @Override public void dados(int x, int y, int z, Data d) { BlockEntity b = w.be(x, y, z); if (b != null) { b.carregar(d); b.sincronizar(); b.marcar(); } }
            @Override public void nascer(String k, double x, double y, double z, Data ex) { for (Entity e : w.naCaixa(x - 14, y - 6, z - 14, x + 14, y + 8, z + 14, null)) if (e instanceof Mob && ((Mob) e).esp.key.equals(k)) return; Species q = Species.achar(k); Data d = ex.put("esp", k).put("x", x).put("y", y).put("z", z); if (q != null && !d.has("vida")) d.put("vida", (float) q.vida).put("vmax", (float) q.vida); Entity e = com.triolevelup.sementerra.entity.Entidades.deDados(d); if (e != null) w.nascer(e); }
        }; try { Parques.fazer(p, o); } catch (RuntimeException e) { s.erro("refazer o Parque", e); } for (Entity e : w.naCaixa(p.x0 - 1, p.y0 - 1, p.z0 - 1, p.x1 + 2, p.y1 + 2, p.z1 + 2, null)) if (e instanceof Living && e.montaria == null) desemparedar(w, e); if (i >= 0 && i < Parques.ALAS) feito &= ~(1 << i); obra++;
    }
    /** Quem ficou com uma parede ou um piso no lugar do corpo sobe até o primeiro vão, em vez de sufocar. */
    private static void desemparedar(WorldS w, Entity e) { double y = e.y; w.assentar(e, 14); if (e.y != y && e instanceof ServerPlayer) ((ServerPlayer) e).irPara(e.x, e.y, e.z); }
    static { if (Montagem.MAX < 260) throw new IllegalStateException("cubo da praça não cabe"); }
}
