package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.block.Stations;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Projetil;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.entity.TntEnt;
import com.triolevelup.sementerra.gen.Arvores;
import com.triolevelup.sementerra.gen.Obra;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Loot;
import com.triolevelup.sementerra.net.Conn;
import com.triolevelup.sementerra.net.Msg;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.BlockEntity;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;

/** Modo Caos: a cada minuto ou dois o mundo inventa um acontecimento. A ordem nasce da semente do mundo. */
final class Caos {
    static final String[][] EVENTOS = {{"Chuva de Galinhas", "Abra o guarda-chuva"}, {"Meteoros!", "Procure um teto"}, {"Gravidade de Lua", "Pule bem alto"}, {"Pés de Vento", "Todo mundo muito rápido"}, {"Presentes do Céu", "Olhe em volta"}, {"Apagaram a Luz", "Anoiteceu de repente"}, {"Tempestade Elétrica", "Não fique parado"}, {"Horda", "Eles estão vindo"}, {"Troca-Troca", "Onde eu estou?"},
            {"O Chão é Lava", "Suba em alguma coisa!"}, {"Banquete", "Barriga cheia para todos"}, {"Criatura Colossal", "Algo enorme acordou"}, {"Mochila Maluca", "Quem mexeu aqui?"}, {"Festa das Cores", "O chão virou arco-íris"}, {"Jardim Instantâneo", "A natureza tem pressa"}, {"Congelou!", "Que frio repentino"}, {"Ninguém me Vê", "Todos invisíveis"}, {"Chuva de Sabedoria", "Experiência caindo do céu"}, {"Fogos de Artifício", "Corra das caixas vermelhas"},
            {"Porta Errada", "Uma passagem para outro mundo se abriu"}, {"Flutuando", "Segure-se"}, {"Veia Secreta", "As pedras ganharam minério"}, {"Novo Amigo", "Uma criatura única quer te seguir"}, {"Paz das Capivaras", "Relaxe"}, {"Pele de Pedra", "Quase invencível por um tempo"}};
    private final GameServer s; private int n, espera = 900, atual = -1, resta; private final Rng r;
    Caos(GameServer s) { this.s = s; r = new Rng(s.seed, 0xCA05, s.tempo / 2400); }

    void tick() {
        if (resta > 0) { resta--; durante(); } if (!s.caos || s.jogadores.isEmpty()) return;
        if (--espera == 100) for (ServerPlayer p : s.jogadores) { p.msg("O Caos se agita..."); p.somSo(Som.SINO, 0.8f, 0.5f); } if (espera <= 0) disparar(-1);
    }

    void disparar(int k) {
        espera = 1500 + r.nextInt(1500); n++; atual = k >= 0 ? k % EVENTOS.length : r.nextInt(EVENTOS.length); resta = 0; for (ServerPlayer p : s.jogadores) { p.manda(Conn.msg(Msg.CAOS).b(atual).str(EVENTOS[atual][0]).str(EVENTOS[atual][1])); p.somSo(Som.PORTAL, 1, 1.4f); }
        for (ServerPlayer p : new ArrayList<ServerPlayer>(s.jogadores)) if (p.vida > 0 && !p.espectador()) comecar(p);
        switch (atual) { case 1: resta = 400; break; case 5: s.hora = s.hora / 24000 * 24000 + 14000; s.horaTodos(); break; case 6: resta = 400; s.clima(2); break; case 9: resta = 500; break; case 17: resta = 120; break; case 0: resta = 80; break; case 18: resta = 120; break; default: }
        if (atual == 8) { if (s.jogadores.size() > 1) { double[][] l = new double[s.jogadores.size()][]; int[] d = new int[l.length]; for (int i = 0; i < l.length; i++) { ServerPlayer p = s.jogadores.get(i); l[i] = new double[]{p.x, p.y, p.z}; d[i] = p.w.dim.id; } for (int i = 0; i < l.length; i++) { int j = (i + 1) % l.length; s.viagens.levar(s.jogadores.get(i), d[j], l[j][0], l[j][1], l[j][2]); } } else for (ServerPlayer p : s.jogadores) { float a = r.nextFloat() * Mth.TAU; s.viagens.levar(p, p.w.dim.id, p.x + Mth.cos(a) * 60, -1, p.z + Mth.sin(a) * 60); } }
    }

    private Mob cria(ServerPlayer p, Mob m, double d) { WorldS w = p.ws(); for (int i = 0; i < 12; i++) { float a = r.nextFloat() * Mth.TAU; double X = p.x + Mth.cos(a) * d, Z = p.z + Mth.sin(a) * d; double[] q = s.lugarSeguro(w, Mth.floor(X), Mth.floor(p.y), Mth.floor(Z)); if (Math.abs(q[1] - p.y) > 14) continue; m.pos(q[0], q[1], q[2]); m.w = w; w.nascer(m); w.fx(Fxs.PORTAL, m.x, m.y + 1, m.z, 20, 0.6f, 0.1f, 0); return m; } return null; }

    private void comecar(ServerPlayer p) {
        WorldS w = p.ws(); int x = p.bx(), y = p.by(), z = p.bz();
        switch (atual) {
            case 2: p.efeito(Fx.SALTO, 900, 4); p.efeito(Fx.PLUMA, 1000, 0); break; case 3: p.efeito(Fx.VELOCIDADE, 900, 4); p.efeito(Fx.PRESSA, 900, 3); break;
            case 4: for (int i = 0; i < 10; i++) w.soltar(Loot.sortear("tesouro", w.rng), p.x + w.rng.gauss() * 5, p.y + 9, p.z + w.rng.gauss() * 5); break;
            case 7: { String[] h = w.dim.id == 0 ? new String[]{"zumbi", "esqueleto", "goblin", "aranha"} : new String[]{"esqueleto", "zumbi"}; String e = r.pick(h); for (int i = 0; i < 8; i++) { Species q = Species.achar(e); if (q != null) { Mob m = cria(p, new Mob(q), 12 + r.nextInt(6)); if (m != null) m.alvo = p; } } break; }
            case 10: p.fome = 20; p.sat = 20; p.efeito(Fx.REGENERACAO, 300, 1); p.dar(ItemStack.of("pao", 6)); break;
            case 11: { Mob m = cria(p, Species.criarDna(Genome.nativa(s.seed, w.dim.id, w.biomaId(x, z), n, 2)), 24); if (m != null) { s.falar("Uma " + m.nome() + " colossal acordou!"); w.som(Som.RUGIDO, m.x, m.y, m.z, 6, 0.6f); } break; }
            case 12: { for (int i = 35; i > 0; i--) { int j = r.nextInt(i + 1); ItemStack q = p.inv.it[i]; p.inv.it[i] = p.inv.it[j]; p.inv.it[j] = q; } break; }
            case 13: for (int a = -6; a <= 6; a++) for (int b = -6; b <= 6; b++) if (a * a + b * b <= 40) for (int q = y + 3; q > y - 5; q--) { Block k = w.bloco(x + a, q - 1, z + b); if (k.solido && k.cheio && k.dureza >= 0 && w.be(x + a, q - 1, z + b) == null && k.dureza < 3) { w.por(x + a, q - 1, z + b, Blocks.get("la_" + Blocks.COR[Math.floorMod(a + b + n, 16)]), 0); break; } } break;
            case 14: { Obra o = new Obra.Mundo(w); for (int i = 0; i < 9; i++) { int X = x + r.range(-10, 10), Z = z + r.range(-10, 10), t = w.topo(X, Z); if (Math.abs(X - x) + Math.abs(Z - z) < 3 || t < 2 || Math.abs(t - y) > 8 || !w.bloco(X, t - 1, Z).cheio) continue; Arvores.gerar(o, X, t, Z, r.pick(Blocks.MADEIRAS).key, r); } for (int i = 0; i < 90; i++) { int X = x + r.range(-9, 9), Z = z + r.range(-9, 9), t = w.topo(X, Z); w.bloco(X, t - 1, Z).adubar(w, X, t - 1, Z, w.meta(X, t - 1, Z), w.rng); } break; }
            case 15: p.efeito(Fx.GELO, 160, 0); for (int a = -9; a <= 9; a++) for (int b = -9; b <= 9; b++) for (int q = -4; q <= 4; q++) { int X = x + a, Y = y + q, Z = z + b; if (w.bloco(X, Y, Z) == Blocks.AGUA && w.meta(X, Y, Z) == 0) w.por(X, Y, Z, Blocks.GELO, 0); else if (w.id(X, Y, Z) == 0 && Blocks.NEVE_CAMADA.podeFicar(w, X, Y, Z, 0)) w.por(X, Y, Z, Blocks.NEVE_CAMADA, 0); } break;
            case 16: p.efeito(Fx.INVISIVEL, 900, 0); for (Entity e : w.perto(p.x, p.y, p.z, 40, p)) if (e instanceof Mob) ((Mob) e).efeito(Fx.INVISIVEL, 900, 0); break;
            case 19: { int[] q = null; for (int i = 0; i < 20 && q == null; i++) { float a = r.nextFloat() * Mth.TAU; int X = x + (int) (Mth.cos(a) * 5), Z = z + (int) (Mth.sin(a) * 5); for (int Y = y + 3; Y > y - 4; Y--) if (w.bloco(X, Y - 1, Z).solido && w.id(X, Y, Z) == 0 && w.id(X, Y + 1, Z) == 0 && w.id(X, Y + 2, Z) == 0) { q = new int[]{X, Y, Z}; break; } } if (q == null) break; int d = Dimension.SEMENTE + r.nextInt(1000000); Block pt = Blocks.get("portal_semente"); for (int j = 0; j < 3; j++) { w.por(q[0], q[1] + j, q[2], pt.id, 1, false); BlockEntity b = w.be(q[0], q[1] + j, q[2]); if (b instanceof Stations.PortalBE) ((Stations.PortalBE) b).alvo = d; } p.msg("Uma passagem para " + Dimension.get(d).nome + " se abriu perto de você"); break; }
            case 20: p.efeito(Fx.LEVITAR, 70, 1); p.efeito(Fx.PLUMA, 400, 0); break;
            case 21: { String[] m = {"carvao", "cobre", "ferro", "ouro", "rubrita", "diamante", "esmeralda", "prata", "estanho"}; for (int i = 0; i < 500; i++) { int X = x + r.range(-9, 9), Y = y + r.range(-9, 5), Z = z + r.range(-9, 9); if (w.bloco(X, Y, Z) == Blocks.PEDRA) w.por(X, Y, Z, Blocks.get("minerio_" + r.pick(m)), 0); } break; }
            case 22: { Mob m = Species.criarDna(Genome.nativa(r.nextLong(), 0, 0, 0, 0)); m.manso = true; m.dono = p.nick; m.persistente = true; m = cria(p, m, 3); if (m != null) p.msg(m.nome() + " agora é seu amigo"); break; }
            case 23: for (int i = 0; i < 10; i++) cria(p, Species.criar("capivara"), 5 + r.nextInt(5)); for (Entity e : w.perto(p.x, p.y, p.z, 50, p)) if (e instanceof Mob) ((Mob) e).acalmar(); break;
            case 24: p.efeito(Fx.RESISTENCIA, 900, 3); p.efeito(Fx.FORCA, 900, 1); break;
            default:
        }
    }

    private void durante() {
        for (ServerPlayer p : s.jogadores) {
            if (p.vida <= 0 || p.espectador()) continue; WorldS w = p.ws(); double X = p.x + r.gauss() * 9, Z = p.z + r.gauss() * 9;
            if (atual == 0 && resta % 5 == 0) { Mob m = Species.criar("galinha"); m.pos(X, p.y + 14, Z); w.nascer(m); }
            else if (atual == 1 && resta % 14 == 0) { Projetil q = new Projetil(p, Projetil.BOLA_FOGO, null); q.autor = null; q.autorId = -1; X = p.x + r.gauss() * 16; Z = p.z + r.gauss() * 16; q.pos(X + 12, p.y + 45, Z); q.para(-0.3, -1, 0, 1.1f, 2); w.nascer(q); }
            else if (atual == 6 && resta % 16 == 0) { int A = Mth.floor(p.x + r.gauss() * 12), B = Mth.floor(p.z + r.gauss() * 12); w.relampago(A + 0.5, Math.max(1, w.topo(A, B)), B + 0.5, false); }
            else if (atual == 17 && resta % 3 == 0) { com.triolevelup.sementerra.entity.XpEnt e = new com.triolevelup.sementerra.entity.XpEnt(3 + r.nextInt(6)); e.pos(X, p.y + 12, Z); w.nascer(e); }
            else if (atual == 18 && resta % 15 == 0) { TntEnt t = new TntEnt(); t.id = Blocks.id("tnt"); t.pavio = 60 + r.nextInt(30); t.forca = 3; t.pos(X, p.y + 8, Z); w.nascer(t); }
            else if (atual == 18 && resta % 8 == 4) { X = p.x + r.gauss() * 16; Z = p.z + r.gauss() * 16; Projetil.foguete(w, X, Math.max(p.y, w.topo(Mth.floor(X), Mth.floor(Z))) + 1, Z, r.nextInt(Projetil.FESTAS), r); }
            else if (atual == 9 && resta < 400 && resta % 10 == 0 && p.noChao) { Block b = w.bloco(p.bx(), Mth.floor(p.y - 0.2), p.bz()); if (b.key.equals("grama") || b.key.equals("terra") || b.key.equals("areia") || b.key.equals("pedra") || b.key.equals("caminho") || b.key.equals("podzol") || b.key.equals("neve") || b.key.startsWith("areia") || b.key.startsWith("grama")) { p.ferir(2, null, "lava"); p.fogo = Math.max(p.fogo, 20); w.fx(Fxs.CHAMA, p.x, p.y + 0.1, p.z, 10, 0.4f, 0.05f, 0); } }
        }
    }
}
