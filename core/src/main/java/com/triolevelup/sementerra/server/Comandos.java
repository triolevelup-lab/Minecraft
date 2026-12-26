package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Genome;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.entity.Species;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.Dimension;
import java.util.ArrayList;

/** Comandos digitados no bate-papo (/ajuda lista todos). */
public final class Comandos {
    private Comandos() {}
    public static final String[] AJUDA = {"/modo sobrevivencia|criativo|espectador", "/hora dia|noite|meiodia|número", "/clima sol|chuva|tempestade", "/ir x y z  ou  /ir jogador", "/dar item [quantidade]", "/bloco x y z nome", "/encher x y z x y z nome", "/criatura espécie|semente [quantidade]", "/parque  ou  /parque refazer", "/veiculo kart|carro|trator|tuneladora|barco|dirigivel|aviao|helicoptero", "/localizar construção", "/dimensao nome|número", "/dificuldade 0-3", "/regra itens|fogo|explosoes|pvp|monstros sim|nao", "/efeito nome segundos [nível]", "/xp quantidade", "/curar", "/limpar", "/matar", "/caos", "/semente", "/onde", "/jogadores"};

    static void executar(ServerPlayer p, String linha) {
        String[] a = linha.trim().split("\\s+"); String c = a[0].toLowerCase(); GameServer s = p.s; WorldS w = p.ws();
        if (c.equals("ajuda")) { for (String q : AJUDA) p.diz(q); return; } if (c.equals("semente") || c.equals("seed")) { p.diz("Semente do mundo: " + s.seed); return; } if (c.equals("onde")) { p.diz(w.dim.nome + "  " + p.bx() + " " + p.by() + " " + p.bz() + "  " + w.bioma(p.bx(), p.bz()).nome); return; }
        if (c.equals("jogadores")) { StringBuilder b = new StringBuilder(); for (ServerPlayer q : s.jogadores) b.append(b.length() > 0 ? ", " : "").append(q.nick); p.diz(s.jogadores.size() + " na partida: " + b); return; }
        if (!s.trapacas && !p.c.local()) { p.diz("Comandos estão desligados neste mundo"); return; } if (!s.trapacas) { p.diz("Este mundo foi criado sem comandos"); return; }
        try {
            if (c.equals("modo")) { int m = a[1].startsWith("c") || a[1].equals("1") ? 1 : a[1].startsWith("e") || a[1].equals("2") ? 2 : 0; p.modo = m; p.voando = m == 2; p.usando = 0; p.diz("Modo " + Player.MODOS[m]); }
            else if (c.equals("hora")) { String q = a[1]; long h = q.equals("dia") ? 1000 : q.equals("noite") ? 13500 : q.equals("meiodia") ? 6000 : q.equals("meianoite") ? 18000 : Long.parseLong(q); s.hora = s.hora / 24000 * 24000 + h % 24000; s.horaTodos(); }
            else if (c.equals("clima")) { s.clima(a[1].startsWith("t") ? 2 : a[1].startsWith("c") ? 1 : 0); }
            else if (c.equals("ir") || c.equals("tp")) { if (a.length == 2) { for (ServerPlayer q : s.jogadores) if (q.nick.equalsIgnoreCase(a[1])) { s.viagens.levar(p, q.w.dim.id, q.x, q.y, q.z); return; } p.diz("Ninguém com esse nome"); } else s.viagens.levar(p, w.dim.id, num(a[1], p.x), a.length > 3 ? num(a[2], p.y) : -1, num(a[a.length > 3 ? 3 : 2], p.z)); }
            else if (c.equals("dar")) { Item i = Items.achar(a[1]); if (i == null) { ArrayList<String> l = new ArrayList<String>(); for (Item q : Items.ALL) if (q.key.contains(a[1]) || q.nome.toLowerCase().contains(a[1].toLowerCase())) { l.add(q.key); if (l.size() > 12) break; } p.diz(l.isEmpty() ? "Item desconhecido" : "Você quis dizer: " + l); return; } int n = a.length > 2 ? Mth.clamp(Integer.parseInt(a[2]), 1, 999) : 1; while (n > 0) { int k = Math.min(n, i.pilha); p.dar(new ItemStack(i, k)); n -= k; } }
            else if (c.equals("criatura")) { int n = a.length > 2 ? Mth.clamp(Integer.parseInt(a[2]), 1, 40) : 1; for (int k = 0; k < n; k++) { Mob m; if (a[1].equals("semente")) m = Species.criarDna(w.rng.nextLong()); else if (a[1].startsWith("dna:")) m = Species.criarDna(Genome.deTexto(a[1].substring(4))); else { Species e = Species.achar(a[1]); if (e == null) { StringBuilder b = new StringBuilder(); int q = 0; for (Species z : Species.TODAS) if (z.key.contains(a[1]) && q++ < 12) b.append(z.key).append(' '); p.diz(b.length() == 0 ? "Espécie desconhecida" : "Você quis dizer: " + b); return; } m = new Mob(e); } float yw = p.yaw * Mth.RAD; m.pos(p.x + Mth.sin(yw) * 3 + w.rng.gauss() * 0.4 * (n - 1), p.y + 0.2, p.z - Mth.cos(yw) * 3 + w.rng.gauss() * 0.4 * (n - 1)); m.persistente = true; w.nascer(m); } }
            else if (c.equals("veiculo")) { String k = null; for (String[] q : com.triolevelup.sementerra.auto.Veiculos.MODELOS) if (q[0].startsWith(a[1].toLowerCase()) || q[0].contains(a[1].toLowerCase().replace("barco", "lancha"))) { k = q[0]; break; } if (k == null) { p.diz("Veículo desconhecido"); return; } int m = p.modo; p.modo = 1; String e = com.triolevelup.sementerra.auto.Veiculos.usarPlanta(w, p, k); p.modo = m; if (e != null) p.diz(e); }
            else if (c.equals("parque")) { if (s.parque == null) { p.diz("O Parque fica em outro mundo: abra-o na tela de título, em Visitar o Parque Sementerra, ou crie um mundo com a semente \"me surpreenda\""); return; } if (a.length > 1 && a[1].startsWith("r")) { if (w.dim.id != 0 || !Parque.perto(p)) { p.diz("Vá ao Parque primeiro: /parque"); return; } s.parque.refazer(w); p.diz("Reformando o Parque…"); return; } s.viagens.levar(p, 0, com.triolevelup.sementerra.gen.Parques.CX + 0.5, com.triolevelup.sementerra.gen.Parques.Y + 1, com.triolevelup.sementerra.gen.Parques.CZ + 62.5); }
            else if (c.equals("localizar")) { int[] q = w.localizar(a[1], p.bx(), p.bz()); if (q == null) { p.diz("Construções daqui: " + w.ger.est.chaves()); return; } p.diz(a[1] + " em " + q[0] + " " + q[2] + " " + q[1] + "  (a " + (int) Math.sqrt(Mth.sq((double) (q[0] - p.bx())) + Mth.sq((double) (q[1] - p.bz()))) + " blocos). Use /ir " + q[0] + " " + q[1]); }
            else if (c.equals("dimensao") || c.equals("dim")) { int d = -1; for (Dimension q : Dimension.FIXAS) if (q.key.startsWith(a[1].toLowerCase()) || (q.id + "").equals(a[1])) d = q.id; if (d < 0) d = Dimension.SEMENTE + Math.abs(Integer.parseInt(a[1])); int[] n = d == 0 ? new int[]{s.nx, 0, s.nz} : s.mundo(d).ger.nascimento(); s.viagens.levar(p, d, n[0] + 0.5, -1, n[2] + 0.5); }
            else if (c.equals("dificuldade")) { s.dificuldade = Mth.clamp(Integer.parseInt(a[1]), 0, 3); s.horaTodos(); s.falar("Dificuldade: " + new String[]{"Pacífico", "Fácil", "Normal", "Difícil"}[s.dificuldade]); }
            else if (c.equals("regra")) { boolean v = !a[2].startsWith("n"); if (a[1].startsWith("i")) s.manterItens = v; else if (a[1].startsWith("f")) s.fogoEspalha = v; else if (a[1].startsWith("e")) s.explosoesQuebram = v; else if (a[1].startsWith("p")) s.pvp = v; else if (a[1].startsWith("m")) s.monstros = v; else return; p.diz("Regra " + a[1] + ": " + (v ? "sim" : "não")); }
            else if (c.equals("efeito")) { for (int f = 0; f < Fx.N; f++) if (Fx.NOME[f].toLowerCase().replace(' ', '_').startsWith(a[1].toLowerCase())) { p.efeito(f, Integer.parseInt(a[2]) * 20, a.length > 3 ? Integer.parseInt(a[3]) - 1 : 0); return; } p.diz("Efeito desconhecido"); }
            else if (c.equals("xp")) p.ganharXp(Integer.parseInt(a[1])); else if (c.equals("curar")) { p.vida = p.vidaMax; p.fome = 20; p.sat = 10; p.fogo = 0; p.curarEfeitos(); }
            else if (c.equals("bloco") || c.equals("encher")) { boolean en = c.equals("encher"); int[] q = new int[6]; for (int i = 0; i < (en ? 6 : 3); i++) { String t = a[1 + i]; int base = i % 3 == 0 ? p.bx() : i % 3 == 1 ? p.by() : p.bz(); q[i] = t.startsWith("~") ? base + (t.length() > 1 ? Integer.parseInt(t.substring(1)) : 0) : Integer.parseInt(t); } if (!en) for (int i = 0; i < 3; i++) q[i + 3] = q[i]; int k = en ? 7 : 4, m = a.length > k + 1 ? Integer.parseInt(a[k + 1]) & 255 : 0; Block bl = a[k].equals("ar") ? Blocks.ALL[0] : Blocks.achar(a[k]); if (bl == null) { p.diz("Bloco desconhecido: " + a[k]); return; } long v = (Math.abs((long) q[3] - q[0]) + 1) * (Math.abs((long) q[4] - q[1]) + 1) * (Math.abs((long) q[5] - q[2]) + 1); if (v > 40000) { p.diz("Área grande demais (máximo 40000 blocos)"); return; } int n = 0; for (int y = Math.min(q[1], q[4]); y <= Math.max(q[1], q[4]); y++) for (int x = Math.min(q[0], q[3]); x <= Math.max(q[0], q[3]); x++) for (int z = Math.min(q[2], q[5]); z <= Math.max(q[2], q[5]); z++) if (w.por(x, y, z, bl, m)) n++; p.diz(n + (n == 1 ? " bloco mudado" : " blocos mudados")); }
            else if (c.equals("limpar")) { p.inv.limpar(); p.sujarTudo(); } else if (c.equals("matar")) { if (a.length > 1) { int n = 0; for (Entity e : new ArrayList<Entity>(w.entidades)) if (!(e instanceof Player) && p.dist2(e) < 10000) { e.morta = true; n++; } p.diz(n + " criaturas removidas"); } else { int m = p.modo; p.modo = 0; p.entrou = -1000; p.ferir(10000, null, "vazio"); if (p.vida > 0) p.modo = m; } }
            else if (c.equals("caos")) { s.caos = !s.caos; p.diz(s.caos ? "O Caos despertou" : "O Caos adormeceu"); } else if (c.equals("evento")) s.caosM.disparar(a.length > 1 ? Integer.parseInt(a[1]) : -1);
            else p.diz("Comando desconhecido. Tente /ajuda");
        } catch (RuntimeException e) { p.diz("Não entendi. Exemplo: " + exemplo(c)); }
    }
    private static String exemplo(String c) { for (String q : AJUDA) if (q.startsWith("/" + c)) return q; return "/ajuda"; }
    private static double num(String t, double base) { return t.startsWith("~") ? base + (t.length() > 1 ? Double.parseDouble(t.substring(1)) : 0) : Double.parseDouble(t); }
}
