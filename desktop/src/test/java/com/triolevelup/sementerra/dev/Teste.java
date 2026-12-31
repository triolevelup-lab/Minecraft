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
import com.triolevelup.sementerra.server.WorldS;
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
        if (partes.contains("base")) { base(c); queda(c, f); } if (partes.contains("rede")) rede(c); if (partes.contains("dims")) dims(c); if (partes.contains("noite")) noite(c); salvar(c, f);
    }
    static int mx, my, mz = Integer.MAX_VALUE;

    /** Blocos em volta que o jogador vê de um jeito e o servidor de outro. Um aviso ainda a caminho conta: por isso quem chama confere de novo depois. */
    static int diferencas(Cliente c, boolean diz) {
        int dif = 0; WorldS w = s.mundo(0); for (int x = c.eu.bx() - 40; x < c.eu.bx() + 40; x++) for (int z = c.eu.bz() - 40; z < c.eu.bz() + 40; z++) if (c.w.carregado(x, z)) for (int y = 40; y < 120; y++) if (c.w.id(x, y, z) != w.id(x, y, z) && dif++ < 6 && diz) System.out.println("    difere " + x + " " + y + " " + z + " cliente " + c.w.bloco(x, y, z).key + " servidor " + w.bloco(x, y, z).key); return dif;
    }
    /** Itens soltos no chão em volta: ao tapar o buraco, a terra que caiu nele pula para a mochila, e isso não é ganhar terra. */
    static int caidos(Cliente c, String k) { int n = 0; for (Entity e : c.w.entidades) if (e instanceof ItemEnt && ((ItemEnt) e).st != null && ((ItemEnt) e).st.item.key.equals(k)) n += ((ItemEnt) e).st.n; return n; }
    /** Uma direção sem árvore nem parede pelos próximos blocos, para a luta não acontecer através de um tronco. */
    static float ladoLivre(Cliente c) {
        float melhor = 0; double longe = -1; for (int k = 0; k < 16; k++) { double g = k * Math.PI / 8, d = 12; for (double h = 0.3; h < 1.7; h += 0.6) for (double q = -0.35; q < 0.4; q += 0.35) { com.triolevelup.sementerra.world.World.Raio r = c.w.raio(c.eu.x + Math.cos(g) * q, c.eu.y + h, c.eu.z + Math.sin(g) * q, Math.sin(g), 0, -Math.cos(g), 12, false); if (r != null) d = Math.min(d, r.dist); } if (d > longe + 0.5) { longe = d; melhor = k * 22.5f; } } return melhor;
    }
    static void base(final Cliente c) throws Exception { int m;
        System.out.println("— andar"); double x0 = c.eu.x, z0 = c.eu.z; c.eu.ct.frente = 1; c.eu.ct.autoPulo = true; passos(40); c.eu.ct.frente = 0; double d = Math.hypot(c.eu.x - x0, c.eu.z - z0); certo("andou", d > 1, d); passos(5); Player sp = s.jogadores.get(0); certo("servidor concorda com a posição", Math.hypot(sp.x - c.eu.x, sp.z - c.eu.z) < 0.3, sp.x + " " + c.eu.x);
        passos(6); double y0 = c.eu.y, alto = 0; c.eu.ct.pulo = false; c.eu.ct.cliquePulo = 1; for (int i = 0; i < 14; i++) { passos(1); alto = Math.max(alto, c.eu.y - y0); } certo("toque rápido no botão já pula", alto > 0.9 && Math.abs(c.eu.y - y0) < 0.6, alto);

        System.out.println("— cavar e colocar"); c.falar("/hora dia"); c.falar("/dar pa_ferro"); c.falar("/dar picareta_ferro"); c.falar("/dar terra 10"); passos(6); certo("itens recebidos", conta(c, "terra") == 10, conta(c, "terra")); 
        final int bx = c.eu.bx() + 1, bz = c.eu.bz(); final int by = c.w.topo(bx, bz) - 1; olhar(c, bx + 0.5, by + 0.9, bz + 0.5); passos(2); final int id0 = c.w.id(bx, by, bz); System.out.println("    mira " + (c.eu.mira == null ? "nada" : c.eu.mira.x + " " + c.eu.mira.y + " " + c.eu.mira.z + " " + c.w.bloco(c.eu.mira.x, c.eu.mira.y, c.eu.mira.z).key) + " alvo " + bx + " " + by + " " + bz + " " + Blocks.ALL[id0].key);
        mx = c.eu.mira.x; my = c.eu.mira.y; mz = c.eu.mira.z; m = slot(c, c.w.bloco(mx, my, mz).ferramenta == com.triolevelup.sementerra.item.Tool.PICARETA ? "picareta_ferro" : "pa_ferro"); c.eu.trocarMao(m); passos(2); c.eu.ct.cliqueAtaque = 1; c.eu.ct.atacar = true; for (int i = 0; i < 60 && c.w.id(mx, my, mz) != 0; i++) passos(1); c.eu.ct.atacar = false; passos(4); certo("bloco quebrado nos dois lados", c.w.id(mx, my, mz) == 0 && s.mundo(0).id(mx, my, mz) == 0, c.w.id(mx, my, mz) + " / " + s.mundo(0).id(mx, my, mz)); passos(30); int terras = conta(c, "terra"); System.out.println("    terra no inventário: " + terras);
        m = slot(c, "terra"); if (m >= 0 && m < 9) c.eu.trocarMao(m); passos(2); olhar(c, mx + 0.5, my, mz + 0.5); passos(1); int antes = conta(c, "terra") + caidos(c, "terra"); if (c.eu.mira != null) System.out.println("    mira para colocar: " + c.eu.mira.x + " " + c.eu.mira.y + " " + c.eu.mira.z + " face " + c.eu.mira.face); c.eu.ct.cliqueUso = 1; passos(1); certo("previsão imediata ao colocar", c.w.id(mx, my, mz) == Blocks.TERRA.id, c.w.bloco(mx, my, mz).key); passos(5); certo("colocado no servidor", s.mundo(0).id(mx, my, mz) == Blocks.TERRA.id, s.mundo(0).bloco(mx, my, mz).key); certo("gastou um", conta(c, "terra") + caidos(c, "terra") == antes - 1, antes + " -> " + conta(c, "terra") + " + " + caidos(c, "terra") + " no chão");

        System.out.println("— telas e receitas"); c.falar("/dar carvalho_tronco 8"); passos(4); c.abrirInventario(); espera("inventário aberto", 20, () -> c.eu.menu != null); int rid = -1, rb = -1; for (Recipe r : Recipes.ALL) { if (r.sai.item.key.equals("carvalho_tabuas") && r.est.equals("mao")) rid = r.id; if (r.sai.item.key.equals("bancada") && (r.est.equals("mao"))) rb = r.id; } certo("receitas existem", rid >= 0 && rb >= 0, rid + " " + rb); c.craftar(rid, 2); passos(4); certo("fez tábuas pela lista", conta(c, "carvalho_tabuas") == 8, conta(c, "carvalho_tabuas")); c.craftar(rb, 0); passos(4); ItemStack g = null; for (com.triolevelup.sementerra.menu.Slot q : c.eu.menu.slots) if (q.saida) g = q.get(); certo("grade preenchida mostra a bancada", g != null && g.item.key.equals("bancada"), g); int si = -1; for (int i = 0; i < c.eu.menu.slots.size(); i++) if (c.eu.menu.slots.get(i).saida) si = i; c.clique(si, 0, 1); passos(3); certo("shift+clique pega o resultado", conta(c, "bancada") == 1, conta(c, "bancada")); com.triolevelup.sementerra.item.Inv gr = ((com.triolevelup.sementerra.menu.MenuInv) c.eu.menu).grade; Recipe rr = Recipes.ALL.get(rb); c.craftar(rb, 0); passos(4); certo("material na grade ainda conta", rr.quantas(c.eu.inv) == 0 && rr.quantas(c.eu.inv, gr) == 1, rr.quantas(c.eu.inv) + " " + rr.quantas(c.eu.inv, gr)); c.craftar(rb, 1); passos(4); certo("Fazer usa o que está na grade", conta(c, "bancada") == 2 && gr.get(0) == null && conta(c, "carvalho_tabuas") == 0, conta(c, "bancada") + " " + gr.get(0) + " " + conta(c, "carvalho_tabuas")); c.fecharMenu(); passos(3);

        System.out.println("— combate"); c.falar("/dar espada_ferro"); passos(4); m = slot(c, "espada_ferro"); if (m < 9) c.eu.trocarMao(m); c.eu.yaw = ladoLivre(c); c.eu.pitch = 0; passos(2); c.falar("/criatura porco"); passos(5); Mob porco = null; for (Entity e : c.w.entidades) if (e instanceof Mob && ((Mob) e).esp.key.equals("porco") && e.dist2(c.eu) < 60) porco = (Mob) e; certo("criatura apareceu", porco != null, porco == null ? "-" : porco.vida); if (porco != null) { float v0 = porco.vida; for (int i = 0; i < 600 && !porco.morta && porco.vida > 0; i++) { /* ferido, ele foge: é preciso correr atrás */ olhar(c, porco.x, porco.y + porco.alt * 0.5, porco.z); double dd = Math.sqrt(porco.dist2(c.eu)); c.eu.ct.frente = dd > 2.5 ? 1 : 0; c.eu.ct.correr = dd > 3.5; boolean tapado = c.eu.mira != null && c.eu.mira.ent == null && c.eu.mira.dist < dd - 1; c.eu.ct.lado = tapado ? i / 40 % 2 == 0 ? 1 : -1 : 0; /* contorna troncos */ if (i % 14 == 0) c.eu.ct.cliqueAtaque = 1; passos(1); } c.eu.ct.frente = 0; c.eu.ct.correr = false; c.eu.ct.lado = 0; certo("derrotou", porco.vida <= 0, v0 + " -> " + porco.vida); passos(12); for (int i = 0; i < 160; i++) { ItemEnt al = null; for (Entity e : c.w.entidades) if (e instanceof ItemEnt && e.dist2(c.eu) < 80 && (al == null || e.dist2(c.eu) < al.dist2(c.eu))) al = (ItemEnt) e; if (al == null) break; olhar(c, al.x, al.y + 0.3, al.z); c.eu.ct.frente = 1; c.eu.ct.pulo = al.y > c.eu.y + 0.4; passos(1); } c.eu.ct.frente = 0; c.eu.ct.pulo = false; passos(20); int dif = diferencas(c, false); for (int i = 0; i < 3 && dif > 0; i++) { passos(8); dif = diferencas(c, i == 2); } certo("mundos iguais", dif == 0, dif + " blocos diferentes"); certo("pegou a carne", conta(c, "carne_porco") > 0, conta(c, "carne_porco")); certo("ganhou experiência", c.eu.xp > 0 || c.eu.xpNivel > 0, c.eu.xp + " nível " + c.eu.xpNivel); }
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
    /** Deitar, desistir e levantar: numa partida em rede, quem deita sozinho não pode ficar preso na cama até amanhecer. */
    static void cama(final Cliente c) throws Exception {
        c.falar("/curar"); passos(4); if (c.morto) { c.renascer(); passos(20); } final int[] onde = {c.eu.bx(), c.eu.by(), c.eu.bz()}; s.tarefas.add(new Runnable() { @Override public void run() { com.triolevelup.sementerra.server.ServerPlayer p = s.jogadores.get(0); for (Entity e : new ArrayList<Entity>(p.w.entidades)) if (e instanceof Mob) e.morta = true; p.deitar(onde[0], onde[1], onde[2], false); } });
        espera("deitou", 20, () -> c.eu.dormindo > 0); passos(12); c.eu.ct.cliquePulo = 1; espera("levantou quando quis", 10, () -> c.eu.dormindo == 0); certo("e ainda é noite", !s.mundo(0).dia(), s.mundo(0).hora);
    }
    static void noite(final Cliente c) throws Exception {
        System.out.println("— noite e monstros"); c.falar("/hora noite"); passos(200); c.falar("/curar"); c.falar("/criatura zumbi 2"); final float vv = c.eu.vida; espera("zumbi machuca", 200, () -> c.eu.vida < vv); c.falar("/criatura esqueleto 2"); passos(100); System.out.println("    vida depois: " + c.eu.vida + " morto=" + c.morto + " " + c.motivoMorte); c.falar("/criatura pavio"); passos(100); System.out.println("    vida depois do pavio: " + c.eu.vida + " morto=" + c.morto + " " + c.motivoMorte); if (c.morto) { c.renascer(); passos(40); certo("renasceu", c.eu.vida > 0, c.eu.vida + " y=" + c.eu.y); } c.falar("/modo criativo"); passos(3); int hs = 0; for (Entity q : s.mundo(0).entidades) if (q instanceof Mob && ((Mob) q).indole == com.triolevelup.sementerra.entity.Species.HOSTIL) hs++; System.out.println("    hostis: " + hs + "  entidades " + s.mundo(0).entidades.size() + "  vida " + c.eu.vida + "  passo " + s.ms + " ms  " + s.resumo());

        cama(c);
    }
    static void copiar(File a, File b) throws Exception { if (a.isDirectory()) { b.mkdirs(); for (File q : a.listFiles()) copiar(q, new File(b, q.getName())); return; } java.io.FileInputStream i = new java.io.FileInputStream(a); java.io.FileOutputStream o = new java.io.FileOutputStream(b); try { byte[] m = new byte[65536]; for (int n; (n = i.read(m)) > 0; ) o.write(m, 0, n); } finally { i.close(); o.close(); } }
    /** O sistema mata o jogo com material na grade e um item preso ao cursor: nada pode sumir. */
    static void queda(final Cliente c, File f) throws Exception {
        System.out.println("— queda de energia com a tela aberta"); c.falar("/dar carvalho_tabuas 9"); c.falar("/dar diamante 3"); passos(6); final int tab = conta(c, "carvalho_tabuas"), dia = conta(c, "diamante"); c.abrirInventario(); espera("mochila aberta", 20, () -> c.eu.menu != null); int rb = -1; for (Recipe r : Recipes.ALL) if (r.sai.item.key.equals("bancada") && r.est.equals("mao")) rb = r.id;
        c.craftar(rb, 0); passos(4); int sd = -1; for (int i = 0; i < c.eu.menu.slots.size(); i++) { ItemStack q = c.eu.menu.slots.get(i).get(); if (q != null && q.item.key.equals("diamante")) sd = i; } c.clique(sd, 0, 0); passos(4); certo("material fora da mochila", conta(c, "carvalho_tabuas") == tab - 4 && conta(c, "diamante") == 0 && dia > 0, conta(c, "carvalho_tabuas") + " de " + tab + ", " + conta(c, "diamante") + " de " + dia);
        s.salvarJa(20000); File g = new File(f.getParentFile(), f.getName() + " queda"); copiar(f, g); GameServer velho = s; List<Cliente> eles = new ArrayList<Cliente>(cs); cs.clear(); s = new GameServer(g); s.iniciar(); final Cliente d = new Cliente(s.ligarLocal(), "Ana", 11, 5); cs.add(d); espera("reabriu depois da queda", 600, () -> d.w != null && d.carregado(2) >= 1); passos(6);
        certo("nada se perdeu", conta(d, "carvalho_tabuas") == tab && conta(d, "diamante") == dia, conta(d, "carvalho_tabuas") + " de " + tab + ", " + conta(d, "diamante") + " de " + dia); s.parar(); s = velho; cs.clear(); cs.addAll(eles); c.fecharMenu(); passos(3); certo("ao fechar, tudo volta à mochila", conta(c, "carvalho_tabuas") == tab && conta(c, "diamante") == dia, conta(c, "carvalho_tabuas") + " " + conta(c, "diamante"));
    }
    static void salvar(final Cliente c, File f) throws Exception {
        System.out.println("— salvar e reabrir"); final int px = c.eu.bx(), py = c.eu.by(), pz = c.eu.bz(); int pt = conta(c, "bancada"); passos(2); s.parar(); certo("servidor terminou", s.terminou, s.terminou); cs.clear(); final GameServer s2 = new GameServer(f); s = s2; s2.iniciar(); final Cliente c2 = new Cliente(s2.ligarLocal(), "Ana", 11, 5); cs.add(c2); espera("reabriu", 600, () -> c2.w != null && c2.carregado(3) >= 1); passos(5); certo("mesma posição", Math.abs(c2.eu.bx() - px) <= 1 && Math.abs(c2.eu.bz() - pz) <= 1, c2.eu.bx() + " " + px + " / " + c2.eu.bz() + " " + pz); certo("inventário guardado", conta(c2, "bancada") == pt, conta(c2, "bancada")); if (mz != Integer.MAX_VALUE) certo("bloco colocado continua lá", (s2.mundo(0).agora(mx >> 4, mz >> 4).id(mx, my, mz) == Blocks.TERRA.id || s2.mundo(0).bloco(mx, my, mz).key.equals("grama")), Blocks.ALL[s2.mundo(0).id(mx, my, mz)].key);
        s2.parar(); System.out.println("\n" + ok + " certos, " + falhas + " falhas; erros do servidor: " + s2.erros()); System.exit(falhas > 0 ? 1 : 0);
    }
}
