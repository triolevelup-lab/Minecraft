package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.Inv;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.menu.MenuRobo;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.world.BlockEntity;
import java.util.ArrayList;
import java.util.List;

/** Robô programável: executa até 8 cartões em sequência, em volta da base onde foi colocado. */
public final class Robo extends Mob {
    public static final String[] TAREFAS = {"-", "Esperar", "Seguir dono", "Minerar poço", "Cortar árvores", "Cultivar", "Coletar itens", "Guardar no baú", "Patrulhar", "Recarregar", "Pescar", "Cuidar de animais"};
    public static final int NADA = 0, ESPERAR = 1, SEGUIR = 2, MINERAR = 3, CORTAR = 4, CULTIVAR = 5, COLETAR = 6, GUARDAR = 7, PATRULHAR = 8, RECARREGAR = 9, PESCAR = 10, CUIDAR = 11, CARTOES = 8, EMAX = 24000;
    public final int[] prog = new int[CARTOES]; public int passoP, energia = EMAX, tPasso; public boolean ligado; public final Inv inv = new Inv(18); private int tx, ty = -1, tz, quebra; private float dan; private int procura, poco;
    public Robo() { super(Species.get("robo")); persistente = true; prog[0] = SEGUIR; }
    @Override public int tipo() { return ROBO; }
    @Override public boolean persiste() { return true; }
    @Override public void tick() { if (casaY < 0) { casaX = bx(); casaY = by(); casaZ = bz(); } super.tick(); if (vida <= 0) return; if (idade % 20 == 0) { if (w.sol() > 0.5f && w.veCeu(bx(), Mth.floor(y + alt), bz())) energia = Math.min(EMAX, energia + 14); for (int d = 0; d < 6; d++) { String k = w.bloco(bx() + Dir.X[d], by() + Dir.Y[d], bz() + Dir.Z[d]).key; if (k.equals("carregador")) energia = Math.min(EMAX, energia + 800); } extra.put("prof", ligado && energia > 0 ? TAREFAS[prog[passoP]] : "Desligado"); } }

    @Override protected void pensar() {
        velMult = 1; andaF = andaL = 0; if (!ligado || energia <= 0) { if (idade % 60 == 0 && energia <= 0) w.fx(Fxs.FUMACA, x, y + alt, z, 2, 0.1f, 0.02f, 0); andarComo(); return; } energia--; tPasso++;
        int t = prog[passoP]; boolean fim = fazer(t); if (energia < 1500 && t != RECARREGAR) for (int i = 0; i < CARTOES; i++) if (prog[i] == RECARREGAR) { ir(i); break; }
        if (fim) proximo(); irAoDestino(); andarComo();
    }
    private void ir(int i) { passoP = i; tPasso = 0; ty = -1; quebra = 0; dan = 0; alvo = null; temDest = false; }
    private void proximo() { for (int k = 1; k <= CARTOES; k++) { int i = (passoP + k) % CARTOES; if (prog[i] != NADA) { ir(i); return; } } ligado = false; }

    /** Executa um pouco da tarefa; true = terminou. */
    private boolean fazer(int t) {
        switch (t) {
            case NADA: return true;
            case ESPERAR: return tPasso > 200;
            case SEGUIR: { Player d = dono(); if (d == null) return true; if (dist2(d) > 12) { velMult = dist2(d) > 80 ? 1.7f : 1.2f; destino(d.x, d.y, d.z); } else temDest = false; if (dist2(d) > 900) w.teleportar(this, d.x, d.y, d.z); defender(); return !so(SEGUIR) && tPasso > 1200; }
            case MINERAR: return trabalhar(t, 3) || cheio();
            case CORTAR: return trabalhar(t, 10) || cheio();
            case CULTIVAR: return trabalhar(t, 7) || cheio();
            case COLETAR: { if (idade % 10 == 0) { Entity m = null; double md = 144; for (Entity e : w.perto(x, y, z, 12, this)) if (e instanceof ItemEnt && inv.cabe(((ItemEnt) e).st, 0, 18) && dist2(e) < md) { md = dist2(e); m = e; } if (m == null) return tPasso > 40; destino(m.x, m.y, m.z); } apanhar(); return cheio() || tPasso > 900; }
            case GUARDAR: { int[] b = bau(); if (b == null) return true; if (dist2(b[0] + 0.5, b[1], b[2] + 0.5) > 6) { destino(b[0] + 0.5, b[1], b[2] + 0.5); return tPasso > 600; } BlockEntity e = w.be(b[0], b[1], b[2]); if (e == null || e.inv() == null) return true; for (int i = 0; i < 18; i++) { ItemStack s = inv.get(i); if (s == null || reserva(s, i)) continue; inv.set(i, e.inv().add(s)); } e.marcar(); w.som(Som.BAU_FECHA, x, y, z, 0.5f, 1.2f); golpear(); return true; }
            case PATRULHAR: defender(); if (alvo == null && !temDest) { if (idade % 60 == 0) { float a = w.rng.nextFloat() * Mth.TAU; destino(casaX + 0.5 + Mth.cos(a) * 9, casaY, casaZ + 0.5 + Mth.sin(a) * 9); } } return !so(PATRULHAR) && tPasso > 1200;
            case RECARREGAR: if (dist2(casaX + 0.5, casaY, casaZ + 0.5) > 3) destino(casaX + 0.5, casaY, casaZ + 0.5); energia += 6; return energia >= EMAX || tPasso > 6000;
            case PESCAR: if (tPasso % 260 == 259) { boolean ag = false; for (int a = -3; a <= 3 && !ag; a++) for (int b = -3; b <= 3 && !ag; b++) for (int c = -2; c <= 0; c++) if (w.bloco(bx() + a, by() + c, bz() + b) == Blocks.AGUA) { ag = true; w.fx(Fxs.RESPINGO, bx() + a + 0.5, by() + c + 1, bz() + b + 0.5, 12, 0.3f, 0.1f, 0); break; } if (!ag) return true; inv.add(com.triolevelup.sementerra.item.Loot.pesca(w, bx(), bz(), w.rng, 0)); w.som(Som.PESCA, x, y, z, 0.7f, 1); golpear(); } return cheio() || !so(PESCAR) && tPasso > 2600;
            case CUIDAR: { if (idade % 40 != 0) return tPasso > 1200; for (Entity e : w.perto(x, y, z, 10, this)) if (e instanceof Mob) { Mob m = (Mob) e; if (m.pelado <= 0 && m.esp.tosquia) { m.tosquiar(); golpear(); w.som(Som.CLIQUE, x, y, z, 0.8f, 1.4f); return false; } if (m.bebe <= 0 && m.amor <= 0 && m.esperaAmor <= 0 && m.esp.come.length > 0) for (int i = 0; i < 18; i++) { ItemStack s = inv.get(i); if (s == null) continue; for (String c : m.esp.come) if (c.equals(s.item.key)) { s.n--; inv.set(i, s); m.amor = 600; w.fx(Fxs.CORACAO, m.x, m.y + m.alt, m.z, 4, 0.4f, 0.03f, 0); golpear(); return false; } } } return tPasso > 400; }
            default: return true;
        }
    }
    private boolean so(int t) { for (int q : prog) if (q != NADA && q != t) return false; return true; }
    private boolean cheio() { for (int i = 0; i < 18; i++) if (inv.get(i) == null) return false; return true; }
    /** Mantém sementes e mudas para replantar. */
    private boolean reserva(ItemStack s, int i) { for (int q : prog) { if (q == CULTIVAR && s.n <= 16 && Blocks.achar("cultivo_" + cultivoDe(s.item.key)) != null) return true; if (q == CORTAR && s.item.key.endsWith("_muda") && s.n <= 8) return true; } return false; }
    private static String cultivoDe(String k) { return k.equals("sementes_trigo") ? "trigo" : k; }
    private void defender() { if (alvo != null) { if (!valeAlvo(alvo) || dist2(alvo) > 400) { alvo = null; return; } olhar(alvo, 20); velMult = 1.5f; destino(alvo.x, alvo.y, alvo.z); if (dist2(alvo) < 5) morder(); } else if (idade % 15 == 0) for (Entity e : w.perto(x, y, z, 12, this)) if (e instanceof Mob && ((Mob) e).indole == Species.HOSTIL && !((Mob) e).esp.key.equals("pavio")) { alvo = (Living) e; break; } }
    private void apanhar() { for (Entity e : w.perto(x, y + 0.3, z, 1.6, this)) if (e instanceof ItemEnt) { ItemEnt i = (ItemEnt) e; ItemStack r = inv.add(i.st); if (r == null) { i.morta = true; w.evento(i, 21, eid); w.som(Som.POP, x, y, z, 0.3f, 1.3f); } else i.st = r; } }
    private int[] bau() { int[] m = null; double md = 1e9; for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) for (int c = -2; c <= 3; c++) { BlockEntity e = w.be(casaX + a, casaY + c, casaZ + b); if (e == null || e.inv() == null || e.inv().size() < 18) continue; double d = a * a + b * b + c * c; if (d < md) { md = d; m = new int[]{casaX + a, casaY + c, casaZ + b}; } } return m; }

    /** Procura um bloco-alvo, anda até ele e quebra (ou colhe). */
    private boolean trabalhar(int t, int r) {
        if (idade % 10 == 0) apanhar();
        if (ty < 0) { if (procura > 0) { procura--; return false; } procura = 20; return !achar(t, r); }
        if (!serve(t, tx, ty, tz)) { ty = -1; procura = 0; quebra = 0; dan = 0; return false; }
        double d = dist2(tx + 0.5, ty + 0.5 - alt / 2, tz + 0.5); if (d > 14 && !(t == MINERAR && Math.abs(tx - bx()) < 4 && Math.abs(tz - bz()) < 4 && d < 400)) { destino(tx + 0.5, t == CORTAR ? by() : ty, tz + 0.5); if (++quebra > 260) { ty = -1; quebra = 0; return false; } return false; }
        temDest = false; olhar(tx + 0.5, ty + 0.5, tz + 0.5, 25); Block b = w.bloco(tx, ty, tz); dan += 0.9f / Math.max(0.3f, b.dureza) / 12f; if (idade % 8 == 0) { golpear(); w.som(Som.PASSO + b.som, tx + 0.5, ty + 0.5, tz + 0.5, 0.6f, 0.8f); w.fx(Fxs.BLOCO, tx + 0.5, ty + 0.5, tz + 0.5, 3, 0.3f, 0.05f, b.id); }
        if (dan >= 1) { int m = w.meta(tx, ty, tz); List<ItemStack> l = new ArrayList<ItemStack>(); b.drops(w, tx, ty, tz, m, ItemStack.of("picareta_diamante"), w.rng, l); energia -= 20;
            if (t == CULTIVAR) { String c = b.key.substring(8); w.por(tx, ty, tz, b, 0); boolean tirou = false; for (ItemStack s : l) if (!tirou && cultivoDe(s.item.key).equals(c)) { s.n--; tirou = true; } } else w.quebrar(tx, ty, tz, false);
            for (ItemStack s : l) if (s.n > 0) { ItemStack q = inv.add(s); if (q != null) w.soltar(q, x, y + 0.5, z); }
            if (t == CORTAR && w.bloco(tx, ty - 1, tz).som == com.triolevelup.sementerra.block.Mat.TERRA || t == CORTAR && w.bloco(tx, ty - 1, tz).som == com.triolevelup.sementerra.block.Mat.GRAMA) for (int i = 0; i < 18; i++) { ItemStack s = inv.get(i); if (s != null && s.item.key.equals(b.key.replace("_tronco", "_muda"))) { s.n--; inv.set(i, s); w.por(tx, ty, tz, Blocks.get(s.item.key), 0); break; } }
            ty = -1; dan = 0; quebra = 0; procura = 2; }
        return false;
    }
    private boolean serve(int t, int X, int Y, int Z) { Block b = w.bloco(X, Y, Z); if (t == CORTAR) return b.key.endsWith("_tronco"); if (t == CULTIVAR) return b.key.startsWith("cultivo_") && (w.meta(X, Y, Z) & 7) == 7; return b.solido && b.dureza >= 0 && b.dureza < 60 && w.be(X, Y, Z) == null; }
    private boolean achar(int t, int r) {
        if (t == MINERAR) { for (; poco < 200; poco++) { int Y = casaY - 1 - poco; if (Y < 2) break; for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) { if (a == -r && b == -r + (poco & 3)) continue; if (serve(t, casaX + 4 + a, Y, casaZ + b)) { tx = casaX + 4 + a; ty = Y; tz = casaZ + b; return true; } } } return false; }
        double md = 1e9; boolean ok = false; int al = t == CORTAR ? 14 : 2; for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b++) for (int c = -2; c <= al; c++) if (serve(t, casaX + a, casaY + c, casaZ + b)) { double d = dist2(casaX + a + 0.5, casaY + c, casaZ + b + 0.5); if (d < md) { md = d; tx = casaX + a; ty = casaY + c; tz = casaZ + b; ok = true; } } return ok;
    }

    @Override public boolean interagir(Player p) {
        ItemStack s = p.naMao(); if (s != null && s.item.key.equals("chave") && p.agachado) { recolher(p); return true; } if (!dono.isEmpty() && !p.nick.equals(dono) && !p.criativo()) { w.aviso(p, "Este robô pertence a " + dono); return true; }
        MenuRobo m = new MenuRobo(p, inv, this); m.rede = new Data().put("t", "robo"); m.tick(); p.abrir(m); w.som(Som.ROBO, x, y, z, 0.8f, 1); return true;
    }
    private void recolher(Player p) { ItemStack s = ItemStack.of("robo_item"); Data d = new Data(); gravarTag(d); s.tag = d; p.dar(s); for (int i = 0; i < 18; i++) if (inv.get(i) != null) { p.dar(inv.get(i)); inv.set(i, null); } w.som(Som.CLIQUE, x, y, z, 1, 0.8f); morrer(); }
    private void gravarTag(Data d) { byte[] b = new byte[CARTOES]; for (int i = 0; i < CARTOES; i++) b[i] = (byte) prog[i]; d.put("prog", b).put("en", energia); if (!apelido.isEmpty()) d.put("nome", apelido); }
    public void lerTag(Data d) { byte[] b = d.bytes("prog"); if (b != null) for (int i = 0; i < CARTOES && i < b.length; i++) prog[i] = b[i]; energia = d.i("en", EMAX); apelido = d.s("nome"); }
    public void botao(int a, int v) { if (a >= 0 && a < CARTOES) { prog[a] = (prog[a] + (v < 0 ? TAREFAS.length - 1 : 1)) % TAREFAS.length; } else if (a == 20) { ligado = !ligado; if (ligado) { passoP = CARTOES - 1; poco = 0; proximo(); } } else if (a == 21) { casaX = bx(); casaY = by(); casaZ = bz(); poco = 0; } w.som(Som.CLIQUE, x, y, z, 0.5f, 1.3f); }
    @Override protected void morreu(Entity a, String c) { super.morreu(a, c); for (int i = 0; i < 18; i++) if (inv.get(i) != null) w.soltar(inv.get(i), x, y + 0.5, z); ItemStack s = ItemStack.of("robo_item"); Data d = new Data(); gravarTag(d); s.tag = d; w.soltar(s, x, y + 0.5, z); }
    @Override public void salvar(Data d) { super.salvar(d); gravarTag(d); d.put("lig", ligado).put("pp", passoP).put("poco", poco); inv.salvar(d, "inv"); }
    @Override public void carregar(Data d) { super.carregar(d); lerTag(d); ligado = d.b("lig"); passoP = Math.max(0, Math.min(CARTOES - 1, d.i("pp"))); poco = d.i("poco"); inv.ler(d, "inv"); }
}
