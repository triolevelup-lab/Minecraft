package com.triolevelup.sementerra.dev;

import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Cliente;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.ItemEnt;
import com.triolevelup.sementerra.entity.Mob;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.item.Recipe;
import com.triolevelup.sementerra.item.Recipes;
import com.triolevelup.sementerra.net.ConnTcp;
import com.triolevelup.sementerra.net.Descoberta;
import com.triolevelup.sementerra.server.GameServer;
import com.triolevelup.sementerra.util.Mth;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** Partida de verdade sem tela: servidor + jogadores-robôs que usam o mesmo cliente do jogo. */
public final class Teste {
    static final List<Cliente> cs = new ArrayList<Cliente>(); static GameServer s; static int falhas, ok;

    static void passos(int n) throws Exception { for (int i = 0; i < n; i++) { long t = System.nanoTime(); for (Cliente c : cs) c.tick(); long r = 50 - (System.nanoTime() - t) / 1000000; if (r > 0) Thread.sleep(r); } }
    static boolean espera(String q, int max, Cond c) throws Exception { for (int i = 0; i < max; i++) { if (c.v()) { certo(q, true, i + " passos"); return true; } passos(1); } certo(q, false, "tempo esgotado"); if (falhas > 6 || q.startsWith("mundo local") || q.startsWith("colunas em")) { System.out.println("parei; erros: " + s.erros()); System.exit(1); } return false; }
    interface Cond { boolean v(); }
    static void certo(String q, boolean v, Object extra) { if (v) ok++; else falhas++; System.out.println((v ? "  ok    " : "  FALHA ") + q + "  [" + extra + "]"); }
    static void olhar(Cliente c, double x, double y, double z) { double dx = x - c.eu.x, dy = y - c.eu.y - c.eu.olhos(), dz = z - c.eu.z; c.eu.yaw = (float) Math.atan2(dx, -dz) * Mth.DEG; c.eu.pitch = (float) -Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.DEG; }
    static int conta(Cliente c, String k) { int n = 0; for (int i = 0; i < 36; i++) { ItemStack q = c.eu.inv.get(i); if (q != null && q.item.key.equals(k)) n += q.n; } return n; }
    static int slot(Cliente c, String k) { for (int i = 0; i < 36; i++) { ItemStack q = c.eu.inv.get(i); if (q != null && q.item.key.equals(k)) return i; } return -1; }

    public static void main(String[] a) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8")); File raiz = new File(a[0]); long seed = a.length > 1 ? Long.parseLong(a[1]) : 2024; String partes = a.length > 2 ? a[2] : "base rede dims noite"; File f = GameServer.criar(raiz, "Teste " + seed + " " + partes, seed, 0, false, false, 2, true); long t0 = System.nanoTime();
        s = new GameServer(f); s.iniciar(); final Cliente c = new Cliente(s.ligarLocal(), "Ana", 11, 6); cs.add(c);
        System.out.println("— entrar"); espera("mundo local recebido", 200, () -> c.w != null); espera("colunas em volta", 600, () -> c.carregado(4) >= 1); System.out.println("    " + (System.nanoTime() - t0) / 1000000 + " ms até carregar; passo do servidor " + s.ms + " ms");
        passos(20); final Block chao = c.w.bloco(c.eu.bx(), Mth.floor(c.eu.y - 0.2), c.eu.bz()); certo("de pé no chão", c.eu.noChao && chao.solido, chao.key + " y=" + c.eu.y);
        if (partes.contains("base")) base(c); if (partes.contains("rede")) rede(c); if (partes.contains("dims")) dims(c); if (partes.contains("noite")) noite(c); salvar(c, f);
    }
    static int mx, my, mz = Integer.MAX_VALUE;

    static void base(final Cliente c) throws Exception { int m;
        System.out.println("— andar"); double x0 = c.eu.x, z0 = c.eu.z; c.eu.ct.frente = 1; c.eu.ct.autoPulo = true; passos(40); c.eu.ct.frente = 0; double d = Math.hypot(c.eu.x - x0, c.eu.z - z0); certo("andou", d > 1, d); passos(5); Player sp = s.jogadores.get(0); certo("servidor concorda com a posição", Math.hypot(sp.x - c.eu.x, sp.z - c.eu.z) < 0.3, sp.x + " " + c.eu.x);

        System.out.println("— cavar e colocar"); c.falar("/hora dia"); c.falar("/dar pa_ferro"); c.falar("/dar picareta_ferro"); c.falar("/dar terra 10"); passos(6); certo("itens recebidos", conta(c, "terra") == 10, conta(c, "terra")); 
        final int bx = c.eu.bx() + 1, bz = c.eu.bz(); final int by = c.w.topo(bx, bz) - 1; olhar(c, bx + 0.5, by + 0.9, bz + 0.5); passos(2); final int id0 = c.w.id(bx, by, bz); System.out.println("    mira " + (c.eu.mira == null ? "nada" : c.eu.mira.x + " " + c.eu.mira.y + " " + c.eu.mira.z + " " + c.w.bloco(c.eu.mira.x, c.eu.mira.y, c.eu.mira.z).key) + " alvo " + bx + " " + by + " " + bz + " " + Blocks.ALL[id0].key);
        mx = c.eu.mira.x; my = c.eu.mira.y; mz = c.eu.mira.z; m = slot(c, c.w.bloco(mx, my, mz).ferramenta == com.triolevelup.sementerra.item.Tool.PICARETA ? "picareta_ferro" : "pa_ferro"); c.eu.trocarMao(m); passos(2); c.eu.ct.cliqueAtaque = 1; c.eu.ct.atacar = true; for (int i = 0; i < 60 && c.w.id(mx, my, mz) != 0; i++) passos(1); c.eu.ct.atacar = false; passos(4); certo("bloco quebrado nos dois lados", c.w.id(mx, my, mz) == 0 && s.mundo(0).id(mx, my, mz) == 0, c.w.id(mx, my, mz) + " / " + s.mundo(0).id(mx, my, mz)); passos(30); int terras = conta(c, "terra"); System.out.println("    terra no inventário: " + terras);
        m = slot(c, "terra"); if (m >= 0 && m < 9) c.eu.trocarMao(m); passos(2); olhar(c, mx + 0.5, my, mz + 0.5); passos(1); int antes = conta(c, "terra"); if (c.eu.mira != null) System.out.println("    mira para colocar: " + c.eu.mira.x + " " + c.eu.mira.y + " " + c.eu.mira.z + " face " + c.eu.mira.face); c.eu.ct.cliqueUso = 1; passos(1); certo("previsão imediata ao colocar", c.w.id(mx, my, mz) == Blocks.TERRA.id, c.w.bloco(mx, my, mz).key); passos(5); certo("colocado no servidor", s.mundo(0).id(mx, my, mz) == Blocks.TERRA.id, s.mundo(0).bloco(mx, my, mz).key); certo("gastou um", conta(c, "terra") == antes - 1, conta(c, "terra"));

        System.out.println("— telas e receitas"); c.falar("/dar carvalho_tronco 8"); passos(4); c.abrirInventario(); espera("inventário aberto", 20, () -> c.eu.menu != null); int rid = -1, rb = -1; for (Recipe r : Recipes.ALL) { if (r.sai.item.key.equals("carvalho_tabuas") && r.est.equals("mao")) rid = r.id; if (r.sai.item.key.equals("bancada") && (r.est.equals("mao"))) rb = r.id; } certo("receitas existem", rid >= 0 && rb >= 0, rid + " " + rb); c.craftar(rid, 2); passos(4); certo("fez tábuas pela lista", conta(c, "carvalho_tabuas") == 8, conta(c, "carvalho_tabuas")); c.craftar(rb, 0); passos(4); ItemStack g = null; for (com.triolevelup.sementerra.menu.Slot q : c.eu.menu.slots) if (q.saida) g = q.get(); certo("grade preenchida mostra a bancada", g != null && g.item.key.equals("bancada"), g); int si = -1; for (int i = 0; i < c.eu.menu.slots.size(); i++) if (c.eu.menu.slots.get(i).saida) si = i; c.clique(si, 0, 1); passos(3); certo("shift+clique pega o resultado", conta(c, "bancada") == 1, conta(c, "bancada")); c.fecharMenu(); passos(3);

        System.out.println("— combate"); c.falar("/dar espada_ferro"); passos(4); m = slot(c, "espada_ferro"); if (m < 9) c.eu.trocarMao(m); c.eu.yaw = 0; c.eu.pitch = 0; passos(2); c.falar("/criatura porco"); passos(5); Mob porco = null; for (Entity e : c.w.entidades) if (e instanceof Mob && ((Mob) e).esp.key.equals("porco") && e.dist2(c.eu) < 60) porco = (Mob) e; certo("criatura apareceu", porco != null, porco == null ? "-" : porco.vida); if (porco != null) { float v0 = porco.vida; for (int i = 0; i < 200 && !porco.morta && porco.vida > 0; i++) { olhar(c, porco.x, porco.y + porco.alt * 0.5, porco.z); double dd = Math.sqrt(porco.dist2(c.eu)); c.eu.ct.frente = dd > 2.5 ? 1 : 0; if (i % 14 == 0) c.eu.ct.cliqueAtaque = 1; passos(1); } c.eu.ct.frente = 0; certo("derrotou", porco.vida <= 0, v0 + " -> " + porco.vida); passos(12); for (int i = 0; i < 160; i++) { ItemEnt al = null; for (Entity e : c.w.entidades) if (e instanceof ItemEnt && e.dist2(c.eu) < 80 && (al == null || e.dist2(c.eu) < al.dist2(c.eu))) al = (ItemEnt) e; if (al == null) break; olhar(c, al.x, al.y + 0.3, al.z); c.eu.ct.frente = 1; c.eu.ct.pulo = al.y > c.eu.y + 0.4; passos(1); } c.eu.ct.frente = 0; c.eu.ct.pulo = false; passos(20); int dif = 0; for (int xx = -40; xx < 40; xx++) for (int zz = -40; zz < 40; zz++) for (int yy = 40; yy < 120; yy++) if (c.w.id(c.eu.bx() + xx, yy, c.eu.bz() + zz) != s.mundo(0).id(c.eu.bx() + xx, yy, c.eu.bz() + zz) && c.w.carregado(c.eu.bx() + xx, c.eu.bz() + zz)) if (dif++ < 6) System.out.println("    difere " + (c.eu.bx() + xx) + " " + yy + " " + (c.eu.bz() + zz) + " cliente " + c.w.bloco(c.eu.bx() + xx, yy, c.eu.bz() + zz).key + " servidor " + s.mundo(0).bloco(c.eu.bx() + xx, yy, c.eu.bz() + zz).key); certo("mundos iguais", dif == 0, dif + " blocos diferentes"); certo("pegou a carne", conta(c, "carne_porco") > 0, conta(c, "carne_porco")); certo("ganhou experiência", c.eu.xp > 0 || c.eu.xpNivel > 0, c.eu.xp + " nível " + c.eu.xpNivel); }
    }
    static void rede(final Cliente c) throws Exception {
        System.out.println("— rede (TCP)"); final int porta = s.abrirRede("Ana"); Descoberta.Busca b = new Descoberta.Busca(); final Cliente e2; { ConnTcp t = ConnTcp.conectar("127.0.0.1", porta, 3000); e2 = new Cliente(t, "Bia", 22, 5); } cs.add(e2); espera("segundo jogador entrou por TCP", 200, () -> e2.w != null); espera("colunas pela rede", 600, () -> e2.carregado(3) >= 1); espera("um vê o outro", 60, () -> { boolean v = false, u = false; for (Entity q : c.w.entidades) if (q instanceof Player && ((Player) q).nick.equals("Bia")) v = true; for (Entity q : e2.w.entidades) if (q instanceof Player && ((Player) q).nick.equals("Ana")) u = true; return v && u; }); final Descoberta.Busca bb = b; espera("mundo descoberto na rede", 100, () -> !bb.lista().isEmpty()); if (!b.lista().isEmpty()) { Descoberta.Mundo q = b.lista().get(0); System.out.println("    " + q.nome + " de " + q.dono + " em " + q.ip + ":" + q.porta + " (" + q.jogadores + " jogadores, " + q.modo + ")"); } b.parar();
        // blocos iguais nos dois
        int dif = 0, tot = 0; for (int x = -20; x <= 20; x++) for (int z = -20; z <= 20; z++) for (int y = 40; y < 110; y++) { int X = c.eu.bx() + x, Z = c.eu.bz() + z; if (!e2.w.carregado(X, Z) || !c.w.carregado(X, Z)) continue; tot++; if (c.w.id(X, y, Z) != e2.w.id(X, y, Z) || c.w.luzCrua(X, y, Z) != e2.w.luzCrua(X, y, Z)) dif++; } certo("blocos e luz iguais nos dois aparelhos", dif == 0, dif + " de " + tot);
        c.falar("oi, Bia!"); espera("conversa chega", 20, () -> { for (Cliente.Linha l : e2.conversa) if (l.t.contains("oi, Bia!")) return true; return false; });

        e2.sair(); cs.remove(e2); passos(5);
    }
    static void dims(final Cliente c) throws Exception {
        System.out.println("— dimensões"); for (int dim : new int[]{1, 2, 3, 4, 5, 6, 107}) { final int dd = dim > 6 ? 100 + dim : dim; if (c.eu.vida <= 0) { c.renascer(); passos(10); } c.falar("/modo criativo"); c.falar("/dimensao " + dim); boolean foi = espera("viagem para " + com.triolevelup.sementerra.world.Dimension.get(dd).nome, 900, () -> c.w.dim.id == dd && c.carregado(2) >= 1); passos(30); System.out.println("    y=" + (int) c.eu.y + " chão=" + c.w.bloco(c.eu.bx(), Mth.floor(c.eu.y - 0.2), c.eu.bz()).key + " " + c.w.bioma(c.eu.bx(), c.eu.bz()).nome + " criaturas=" + c.w.entidades.size() + "  passo " + Math.round(s.ms * 10) / 10f + " ms"); } c.falar("/dimensao 0"); espera("volta para casa", 900, () -> c.w.dim.id == 0 && c.carregado(2) >= 1); c.falar("/modo sobrevivencia"); passos(10);

    }
    static void noite(final Cliente c) throws Exception {
        System.out.println("— noite e monstros"); c.falar("/hora noite"); passos(200); c.falar("/curar"); c.falar("/criatura zumbi 2"); final float vv = c.eu.vida; espera("zumbi machuca", 200, () -> c.eu.vida < vv); c.falar("/criatura esqueleto 2"); passos(100); System.out.println("    vida depois: " + c.eu.vida + " morto=" + c.morto + " " + c.motivoMorte); c.falar("/criatura pavio"); passos(100); System.out.println("    vida depois do pavio: " + c.eu.vida + " morto=" + c.morto + " " + c.motivoMorte); if (c.morto) { c.renascer(); passos(40); certo("renasceu", c.eu.vida > 0, c.eu.vida + " y=" + c.eu.y); } c.falar("/modo criativo"); passos(3); int hs = 0; for (Entity q : s.mundo(0).entidades) if (q instanceof Mob && ((Mob) q).indole == com.triolevelup.sementerra.entity.Species.HOSTIL) hs++; System.out.println("    hostis: " + hs + "  entidades " + s.mundo(0).entidades.size() + "  vida " + c.eu.vida + "  passo " + s.ms + " ms  " + s.resumo());

    }
    static void salvar(final Cliente c, File f) throws Exception {
        System.out.println("— salvar e reabrir"); final int px = c.eu.bx(), py = c.eu.by(), pz = c.eu.bz(); int pt = conta(c, "bancada"); passos(2); s.parar(); certo("servidor terminou", s.terminou, s.terminou); cs.clear(); final GameServer s2 = new GameServer(f); s = s2; s2.iniciar(); final Cliente c2 = new Cliente(s2.ligarLocal(), "Ana", 11, 5); cs.add(c2); espera("reabriu", 600, () -> c2.w != null && c2.carregado(3) >= 1); passos(5); certo("mesma posição", Math.abs(c2.eu.bx() - px) <= 1 && Math.abs(c2.eu.bz() - pz) <= 1, c2.eu.bx() + " " + px + " / " + c2.eu.bz() + " " + pz); certo("inventário guardado", conta(c2, "bancada") == pt, conta(c2, "bancada")); if (mz != Integer.MAX_VALUE) certo("bloco colocado continua lá", (s2.mundo(0).agora(mx >> 4, mz >> 4).id(mx, my, mz) == Blocks.TERRA.id || s2.mundo(0).bloco(mx, my, mz).key.equals("grama")), Blocks.ALL[s2.mundo(0).id(mx, my, mz)].key);
        s2.parar(); System.out.println("\n" + ok + " certos, " + falhas + " falhas; erros do servidor: " + s2.erros()); System.exit(falhas > 0 ? 1 : 0);
    }
}
