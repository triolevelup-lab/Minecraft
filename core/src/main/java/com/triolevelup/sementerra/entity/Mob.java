package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.block.Block;
import com.triolevelup.sementerra.block.Blocks;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.item.Items;
import com.triolevelup.sementerra.model.Corpo;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.List;

/** Uma criatura viva: animal, monstro, morador ou chefe. O comportamento é guiado pela espécie (ou pelo DNA). */
public class Mob extends Living {
    public Species esp; public long dna; public Corpo corpo;
    // ficha (vem da espécie ou do DNA)
    public int indole, anda; public float dano, vel;
    public String dono = "", apelido = ""; public boolean manso, sentado, selado, persistente, criado; public Player lacoDe;
    public int bebe, amor, esperaAmor, vidaCurta, cor = -1, pelado, variante;
    public Living alvo; public int raiva;
    /** Estado especial mostrado na animação (0 normal, 1 preparando, 2 atacando, 3 conjurando, 4 escondido) e seu tempo. */
    public int est, estT; public int rec, recTiro, recGolpe, fase; public float inflar;
    /** Dados livres (moradores: profissão e ofertas; chefes: casa). */
    public Data extra = new Data();
    private int[] rota; private int iRota, recRota, parado, espera; private double destX, destY, destZ; protected boolean temDest; protected float velMult = 1; private int panico; private Living par;
    public int casaX, casaY = -1, casaZ, raioCasa;
    /** Direção guardada por investidas, contador livre dos poderes e aviso de que acabou de morder. */
    public double dirX, dirY, dirZ; public int cont; public boolean mordeu, voarLivre;
    public Entity ultimoAlvoDono;

    public Mob(Species s) { esp = s; corpo = s.corpo; indole = s.indole; anda = s.anda; dano = s.dano; vel = s.vel; vidaMax = vida = s.vida; larg = s.larg; alt = s.alt; passo = larg > 1.2f ? 1.05f : 0.6f; aplicarVel(); variante = 0; }
    /** Vira uma criatura-semente. */
    public void comDna(long d) {
        dna = d; corpo = Genome.corpo(d); indole = new int[]{Species.PACIFICO, Species.PACIFICO, Species.NEUTRO, Species.HOSTIL}[Genome.indole(d)]; anda = Genome.anda(d); dano = Genome.dano(d); vel = Genome.vel(d); vidaMax = vida = Genome.vida(d);
        if (ehChefe()) { vidaMax = vida = 220 + vida * 2; dano *= 1.8f; } tamanho();
    }
    private void tamanho() { float k = bebe > 0 ? 0.5f : 1; float q = dna != 0 ? 1 : esp.poder != null && esp.anda == Species.SALTA && tamGosma() > 0 ? tamGosma() / 2f : 1; larg = Mth.clamp(corpo.larg() * k * q, 0.25f, 8f); alt = Mth.clamp(corpo.alt() * k * q, 0.25f, 10f); passo = larg > 1.2f ? 1.05f : 0.6f; aplicarVel(); }
    private void aplicarVel() { velocidade = vel / 43.17f; }
    /** Gosmas guardam o tamanho (4, 2, 1) em variante. */
    public int tamGosma() { return esp.corpo.plano == Corpo.GOSMA && dna == 0 ? variante : 0; }
    public void tamGosma(int t) { variante = t; vidaMax = vida = t * t * 2; tamanho(); }
    public boolean ehChefe() { return esp.chefe || dna != 0 && corpo.escala > 2.5f; }
    public float escalaTotal() { return corpo.escala * (bebe > 0 ? 0.5f : 1) * (tamGosma() > 0 ? tamGosma() / 2f : 1); }

    @Override public int tipo() { return MOB; }
    @Override public String nome() { return !apelido.isEmpty() ? apelido : dna != 0 ? Genome.nome(dna) : esp.nome; }
    @Override public float olhos() { return alt * 0.85f; }
    @Override protected boolean imuneFogo() { return esp.imuneFogo || dna != 0 && Genome.poder(dna) == 4; }
    @Override protected boolean respiraAgua() { return esp.respira || esp.mortoVivo || dna != 0 && anda == Species.NADA || esp.voz == Species.METAL; }
    @Override protected boolean nadador() { return anda == Species.NADA || anda == Species.ANFIBIO; }
    @Override protected float resistEmpurrao() { return esp.semRepulsao || ehChefe() ? 1 : Math.min(0.7f, larg * 0.2f); }
    @Override protected boolean imune(int f) { return ehChefe() && Fx.ruim(f) || esp.mortoVivo && (f == Fx.VENENO || f == Fx.REGENERACAO) || esp.voz == Species.METAL && f == Fx.VENENO; }
    @Override protected float forcaPulo() { return anda == Species.SALTA ? 0.42f : 0.42f + Math.max(0, passo - 0.6f) * 0.1f; }
    @Override protected int somDor() { return voz(1); }
    @Override protected int somMorte() { return voz(2); }
    private int voz(int q) { return dna != 0 ? Som.VOZ_DNA + q + (int) ((dna >>> 20 & 0xFF) << 2) : esp.voz == Species.MUDO ? q == 2 ? Som.MORTE : Som.DOR : Som.VOZ + esp.id * 3 + q; }
    @Override protected float tomVoz() { return (bebe > 0 ? 1.6f : 1f) * (0.92f + w.rng.nextFloat() * 0.16f); }

    // ------------------------------------------------------------------ tick
    @Override public void tick() {
        super.tick(); if (vida <= 0) { vy -= 0.06; mover(vx *= 0.8, vy, vz *= 0.8); if (++tempoMorte >= (ehChefe() ? 80 : 20)) { w.fx(Fxs.FUMACA, x, y + alt / 2, z, (int) (10 + larg * 14), larg * 0.6f, 0.04f, 0); morrer(); } return; }
        tickVida(); if (vida <= 0) return;
        if (vidaCurta > 0 && --vidaCurta == 0) { w.fx(Fxs.ALMA, x, y + 0.5, z, 16, 0.4f, 0.04f, 0); morrer(); return; }
        if (bebe > 0 && --bebe == 0) tamanho(); if (amor > 0) amor--; if (esperaAmor > 0) esperaAmor--; if (raiva > 0) raiva--; if (rec > 0) rec--; if (recTiro > 0) recTiro--; if (recGolpe > 0) recGolpe--; if (panico > 0) panico--; if (estT > 0 && --estT == 0) est = 0; if (pelado > 0) pelado--;
        if (esp.queimaSol && idade % 20 == 0 && w.dia() && w.dim.id == 0 && w.veCeu(bx(), Mth.floor(y + alt), bz()) && !naAgua && w.chuva < 0.2f && armadura[3] == null) fogo = 160;
        if (w.rng.nextInt(ehChefe() ? 200 : 420) == 0) w.som(voz(0), x, y + alt * 0.8, z, ehChefe() ? 2.5f : 0.9f, tomVoz());
        if (montaria != null) { andaF = andaL = 0; return; }
        Player cav = cavaleiro();
        if (cav != null) guiado(cav); else if (!sentado) pensar(); else { andaF = andaL = 0; pulo = naAgua; andarComo(); }
        posicionarPassageiros(); laco();
        if (ehChefe() && idade % 40 == 0 && vida < vidaMax && w.jogadorPerto(x, y, z, 60) == null) curar(8);
    }

    private void laco() { if (lacoDe == null) return; if (lacoDe.morta || lacoDe.w != w) { lacoDe = null; return; } double d = Math.sqrt(dist2(lacoDe)); if (d > 14) { lacoDe = null; w.soltar(ItemStack.of("laco"), x, y + 0.5, z); } else if (d > 5) { vx += (lacoDe.x - x) / d * 0.06 * (d - 5); vz += (lacoDe.z - z) / d * 0.06 * (d - 5); if (lacoDe.y - y > 1) vy += 0.05; queda = 0; } }

    public Player cavaleiro() { for (Entity e : passageiros) if (e instanceof Player) return (Player) e; return null; }
    /** Movimento comandado pelo jogador montado. */
    private void guiado(Player p) {
        yaw = p.yaw; pitch = p.pitch * 0.5f; andaF = p.andaF > 0 ? 1 : p.andaF < 0 ? -0.35f : 0; andaL = p.andaL * 0.4f; float mult = (selado || dna != 0 ? 2.4f : 1.5f) * (p.correndo ? 1.35f : 1); velocidade = vel * mult / 43.17f; correndo = andaF > 0;
        if (anda == Species.VOA) { double s = vel * mult / 20 * andaF; double[] d = {Mth.sin(yaw * Mth.RAD) * Mth.cos(p.pitch * Mth.RAD), -Mth.sin(p.pitch * Mth.RAD) + (p.pulo ? 0.5 : 0), -Mth.cos(yaw * Mth.RAD) * Mth.cos(p.pitch * Mth.RAD)}; vx += (d[0] * s - vx) * 0.12; vy += ((andaF != 0 ? d[1] * s : 0) + (p.pulo ? 0.2 : p.agachado ? -0.2 : 0) - vy) * 0.12; vz += (d[2] * s - vz) * 0.12; queda = 0; mover(vx, vy, vz); }
        else if (anda == Species.NADA) { double s = vel * mult / 20 * andaF; vx += (Mth.sin(yaw * Mth.RAD) * s - vx) * 0.1; vz += (-Mth.cos(yaw * Mth.RAD) * s - vz) * 0.1; vy += (naAgua ? -Mth.sin(p.pitch * Mth.RAD) * s + 0.01 : -0.06) * 0.3; if (!naAgua) vy -= 0.05; mover(vx, vy, vz); }
        else { if (p.pulo && noChao) { vy = 0.62 / Math.sqrt(w.dim.gravidade < 1 ? 1 : w.dim.gravidade); noChao = false; } pulo = naAgua; if (esp.poder != null && esp.key.equals("andador_lava")) esp.poder.tick(this, null); andar(); }
        if (!manso && w.rng.nextInt(80) == 0) { p.desmontar(); evServidor(5, 0); }
        aplicarVel();
    }

    // ------------------------------------------------------------------ inteligência
    protected void pensar() {
        velMult = 1; if (est == 4) { andaF = andaL = 0; andarComo(); if (esp.poder != null) esp.poder.tick(this, alvo); return; }
        escolherAlvo();
        voarLivre = false; if (esp.poder != null) esp.poder.tick(this, alvo); else if (dna != 0) Poderes.gene(this, alvo);
        mordeu = false; if (morta || vida <= 0) return;
        if (est == 2) { andaF = andaL = 0; if (anda == Species.VOA) { queda = 0; mover(vx, vy, vz); } else andarComo(); return; }
        if (tem(Fx.ATORDOADO)) { andaF = andaL = 0; andarComo(); return; }
        if (est == 1 || est == 3) { olhar(alvo, 12); andaF = andaL = 0; andarComo(); return; }
        boolean fugindo = false;
        if (panico > 0 && indole != Species.HOSTIL && alvo == null) { velMult = 1.9f; if (!temDest || chegou(1.5)) fugirDe(ultimoAgressor); fugindo = true; }
        else if (esp.arisco && !manso && alvo == null && idade % 10 == 0) { Player p = w.jogadorPerto(x, y, z, 7); if (p != null && !p.agachado && !p.criativo() && tentacao(p) == null) { fugirDe(p); panico = 40; } }
        if (!fugindo) {
            if (voarLivre) { olhar(alvo, 14); if (alvo != null && dano > 0 && distH2(alvo) < Mth.sq(larg * 0.6f + 1.2f) && Math.abs(alvo.y - y) < alt + 1) morder(); }
            else if (alvo != null) perseguir();
            else if (seguirDono() || namorar() || seguirIsca() || seguirMae() || voltarCasa()) { }
            else vagar();
        }
        irAoDestino(); andarComo();
    }

    public boolean valeAlvo(Living a) { return a != null && !a.morta && a.vida > 0 && a.w == w && a != this && !(a instanceof Player && ((Player) a).modo != Player.SOBREVIVENCIA) && !(a instanceof Mob && ((Mob) a).esp.key.equals("capivara")); }

    /** O jogador mais perto que vale atacar: monstro não persegue quem está no criativo. */
    private Player presa(double raio) { Player m = null; double d = raio * raio; for (Player p : w.jogadores()) { double q = p.dist2(x, y, z); if (q < d && valeAlvo(p)) { d = q; m = p; } } return m; }
    private void escolherAlvo() {
        if (alvo != null && (!valeAlvo(alvo) || dist2(alvo) > Mth.sq(raioVisao() * 1.7f) || indole == Species.NEUTRO && raiva == 0 && !manso)) alvo = null;
        if (manso) { if (alvo == null && idade % 10 == 0 && !dono.isEmpty()) { Player d = dono(); if (d != null && dist2(d) < 400) { Living q = d.ultimoAgressor != null ? d.ultimoAgressor : d.ultimoGolpeado; if (q != null && valeAlvo(q) && dano > 0 && !(q instanceof Mob && dono.equals(((Mob) q).dono)) && !(q instanceof Player && ((Player) q).nick.equals(dono))) { alvo = q; raiva = 200; } } } return; }
        if (ultimoAgressor != null && tempoAgressor > 95 && valeAlvo(ultimoAgressor) && dano > 0 && indole != Species.PACIFICO && !(ultimoAgressor instanceof Mob && ((Mob) ultimoAgressor).esp == esp && esp != Species.SEMENTE_)) { alvo = ultimoAgressor; raiva = 400; if (esp.bando || indole == Species.NPC) for (Entity e : w.perto(x, y, z, 14, this)) if (e instanceof Mob && (((Mob) e).esp == esp || indole == Species.NPC && ((Mob) e).indole == Species.NPC) && ((Mob) e).dano > 0 && ((Mob) e).alvo == null && !((Mob) e).manso) { ((Mob) e).alvo = ultimoAgressor; ((Mob) e).raiva = 300; } }
        if (alvo != null || (idade + eid) % 12 != 0) return;
        if (indole == Species.HOSTIL && !(esp.aranha && w.dia() && w.veCeu(bx(), by() + 1, bz()) && w.dim.id == 0)) { Player p = presa(raioVisao()); if (p != null && !(p.tem(Fx.INVISIVEL) && dist2(p) > 9) && (ehChefe() || dist2(p) < 16 || w.visivel(x, y + olhos(), z, p.x, p.y + p.olhos(), p.z))) { alvo = p; return; } if (idade % 36 == 0) for (Entity e : w.perto(x, y, z, 12, this)) if (e instanceof Mob && ((Mob) e).indole == Species.NPC && valeAlvo((Living) e)) { alvo = (Living) e; return; } }
        else if (indole == Species.NPC && dano > 0) { for (Entity e : w.perto(x, y, z, 16, this)) if (e instanceof Mob && ((Mob) e).indole == Species.HOSTIL && !((Mob) e).esp.key.equals("pavio") && valeAlvo((Living) e)) { alvo = (Living) e; return; } }
    }
    public float raioVisao() { return ehChefe() ? 48 : esp.raio; }
    public Player dono() { for (Player p : w.jogadores()) if (p.nick.equals(dono)) return p; return null; }

    private void perseguir() {
        double d2 = dist2(alvo); boolean ve = d2 < 9 || w.visivel(x, y + olhos(), z, alvo.x, alvo.y + alvo.olhos() * 0.8, alvo.z);
        olhar(alvo, 20); velMult = 1.35f; int tiro = esp.atira;
        if (tiro >= 0 && ve && d2 < esp.raio * esp.raio) {
            if (recTiro <= 0) { atirar(tiro); recTiro = esp.cadTiro + w.rng.nextInt(12); golpear(); }
            if (d2 < 25 && anda != Species.VOA) fugirDe(alvo); else if (d2 < esp.raio * esp.raio * 0.5) { if (idade % 30 == 0) { float a = (float) Math.atan2(z - alvo.z, x - alvo.x) + (eid % 2 == 0 ? 0.5f : -0.5f); double r = Math.sqrt(d2); destino(alvo.x + Math.cos(a) * r, y + (anda == Species.VOA ? alvo.y + 3 - y : 0), alvo.z + Math.sin(a) * r); } } else destino(alvo.x, alvo.y, alvo.z);
            if (dano > 0 && d2 < Mth.sq(larg * 0.6f + 1.4f)) morder(); return;
        }
        destino(alvo.x, alvo.y + (anda == Species.VOA ? alvo.alt * 0.4 : 0), alvo.z);
        double al = larg * 0.75 + alvo.larg * 0.5 + 0.85 + (corpo.escala > 1.4f ? 0.6 : 0); double dy = alvo.y - y; if (dano > 0 && dx2(alvo) < al * al && dy < alt + 0.6 && dy > -alvo.alt - 0.6 && (ve || d2 < 4)) morder();
    }
    private double dx2(Entity a) { return distH2(a); }
    /** Golpe corpo a corpo. */
    public boolean morder() {
        if (recGolpe > 0 || alvo == null) return false; recGolpe = 20; golpear(); float d = dano * w.dificuldade(); if (tem(Fx.FORCA)) d += 3 * nivel(Fx.FORCA); if (tem(Fx.FRAQUEZA)) d -= 3; ItemStack a = itemNaMao(); if (a != null) d += a.item.dano(a) * 0.35f;
        if (d <= 0) return false; boolean ok = alvo.ferir(d, this, "criatura"); mordeu |= ok; if (ok && ehChefe()) alvo.empurrar(alvo.x - x, alvo.z - z, 0.9f); if (ok && tem(Fx.VAMPIRO)) curar(d * 0.3f); return ok;
    }
    public ItemStack itemNaMao() { return corpo.mao == null || Items.achar(corpo.mao) == null ? null : ItemStack.of(corpo.mao); }

    public void atirar(int t) {
        if (alvo == null) return; Projetil q = new Projetil(this, t, t == Projetil.FLECHA ? ItemStack.of(esp.key.equals("esqueleto_gelado") ? "flecha_gelo" : "flecha") : t == Projetil.FACA ? ItemStack.of("faca_arremesso") : t == Projetil.POCAO ? com.triolevelup.sementerra.item.Tools.pocao(w.rng.pick(new int[]{10, 11, 12, 13}), 0, true) : null);
        double dx = alvo.x - x, dz = alvo.z - z, h = Math.sqrt(dx * dx + dz * dz), arco = t == Projetil.FLECHA || t == Projetil.FACA ? h * 0.2 : t == Projetil.POCAO || t == Projetil.CUSPE ? h * 0.28 : 0, dy = alvo.y + alvo.alt * 0.55 - (y + olhos()) + arco; q.dano = t == Projetil.FLECHA ? 1.6f + dano * 0.3f : Math.max(3, dano); q.elem = esp.key.equals("goblin_xama") ? 0 : q.elem; q.para(dx, dy, dz, t == Projetil.POCAO ? 0.75f : t == Projetil.BOLA_FOGO ? 0.7f : t == Projetil.MISSIL ? 0.4f : t == Projetil.LASER ? 2.2f : t == Projetil.FOGO ? 1f : 1.6f, 4); if (t == Projetil.MISSIL) q.alvo = alvo; w.nascer(q);
        w.som(t == Projetil.FLECHA || t == Projetil.FACA ? Som.ARCO : t == Projetil.LASER ? Som.LASER : Som.FEITICO, x, y + olhos(), z, 1, 0.9f + w.rng.nextFloat() * 0.2f);
    }

    public void olhar(Entity a, float passoG) { if (a != null) olhar(a.x, a.y + a.olhos(), a.z, passoG); }
    public void olhar(double X, double Y, double Z, float passoG) { double dx = X - x, dz = Z - z, dy = Y - (y + olhos()); yaw = Mth.approachAngle(yaw, (float) Math.atan2(dx, -dz) * Mth.DEG, passoG); pitch = Mth.approachAngle(pitch, -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.DEG, passoG); }

    // ------------------------------------------------------------------ rotinas
    private boolean seguirDono() {
        if (!manso || dono.isEmpty() || sentado) return false; Player d = dono(); if (d == null || d.espectador()) return false; double q = dist2(d); if (q < 16) return false;
        if (q > 600) { for (int i = 0; i < 10; i++) { double X = d.x + w.rng.range(-3, 3), Z = d.z + w.rng.range(-3, 3); if (w.livre(X - larg / 2, d.y, Z - larg / 2, X + larg / 2, d.y + alt, Z + larg / 2) && (anda == Species.VOA || w.bloco(Mth.floor(X), Mth.floor(d.y) - 1, Mth.floor(Z)).solido)) { w.teleportar(this, X, d.y, Z); break; } } return true; }
        velMult = q > 64 ? 1.6f : 1.1f; destino(d.x, d.y + (anda == Species.VOA ? 1.5 : 0), d.z); return true;
    }
    private boolean namorar() {
        if (amor <= 0) return false; if (par == null || par.morta || ((Mob) par).amor <= 0) { par = null; for (Entity e : w.perto(x, y, z, 9, this)) if (e instanceof Mob && ((Mob) e).esp == esp && ((Mob) e).amor > 0 && (dna == 0 || Genome.anda(dna) == Genome.anda(((Mob) e).dna))) { par = (Living) e; break; } if (idade % 12 == 0) w.fx(Fxs.CORACAO, x, y + alt, z, 1, 0.3f, 0.02f, 0); }
        if (par == null) return false; destino(par.x, par.y, par.z); olhar(par, 10); if (dist2(par) < Mth.sq(larg + 1.2f) && eid < par.eid) { Mob o = (Mob) par; Mob f = dna != 0 ? Species.criarDna(Genome.cruzar(dna, o.dna, w.rng, 0.08f)) : new Mob(esp); f.bebe = 24000; f.tamanho(); f.pos(x, y, z); f.persistente = true; f.cor = cor >= 0 && w.rng.nextBoolean() ? cor : o.cor; f.manso = manso && o.manso; f.dono = dono; w.nascer(f); amor = o.amor = 0; esperaAmor = o.esperaAmor = 6000; w.xp(x, y + 0.5, z, 1 + w.rng.nextInt(6)); w.fx(Fxs.CORACAO, x, y + alt, z, 8, 0.6f, 0.04f, 0); } return true;
    }
    private String tentacao(Player p) { ItemStack s = p.naMao(); if (s == null) return null; if (dna != 0) return s.item.fome > 0 ? s.item.key : null; for (String c : esp.come) if (c.equals(s.item.key)) return c; return null; }
    private boolean seguirIsca() { if (indole == Species.HOSTIL || idade % 5 != 0 && espera <= 0) return false; Player p = w.jogadorPerto(x, y, z, 9); if (p == null || tentacao(p) == null) return false; olhar(p, 10); if (dist2(p) > 6 + larg * larg) { velMult = 1.15f; destino(p.x, p.y, p.z); } else temDest = false; espera = 5; return true; }
    private boolean seguirMae() { if (bebe <= 0 || idade % 20 != 0) return false; for (Entity e : w.perto(x, y, z, 10, this)) if (e instanceof Mob && ((Mob) e).esp == esp && ((Mob) e).bebe <= 0) { if (dist2(e) > 9) { velMult = 1.2f; destino(e.x, e.y, e.z); return true; } return false; } return false; }
    private boolean voltarCasa() { if (casaY < 0 || raioCasa <= 0) return false; if (distH(casaX + 0.5, casaZ + 0.5) < raioCasa * raioCasa) { if (esp == Species.ALDEAO && !w.dia() && idade % 60 == 0) { destino(casaX + 0.5, casaY, casaZ + 0.5); return true; } return false; } destino(casaX + 0.5, casaY, casaZ + 0.5); return true; }
    private double distH(double X, double Z) { double a = x - X, b = z - Z; return a * a + b * b; }

    protected void vagar() {
        if (temDest) { if (chegou(1.2) || ++parado > 160) { temDest = false; parado = 0; espera = 30 + w.rng.nextInt(anda == Species.CHAO ? 140 : 30); } return; }
        if (--espera > 0) { if (idade % 40 == eid % 40) { Player p = w.jogadorPerto(x, y, z, 7); if (p != null && w.rng.nextInt(3) == 0) { olhX = p.x; olhY = p.y + 1.6; olhZ = p.z; olhT = 40; } else if (w.rng.nextInt(3) == 0) { float a = w.rng.nextFloat() * Mth.TAU; olhX = x + Math.cos(a) * 5; olhY = y + olhos() + w.rng.gauss(); olhZ = z + Math.sin(a) * 5; olhT = 30; } } if (olhT > 0) { olhT--; olhar(olhX, olhY, olhZ, 6); } return; }
        for (int i = 0; i < 8; i++) {
            double r = 4 + w.rng.nextFloat() * (anda == Species.VOA ? 14 : 8), a = w.rng.nextFloat() * Mth.TAU; int X = Mth.floor(x + Math.cos(a) * r), Z = Mth.floor(z + Math.sin(a) * r), Y = by(); if (!w.carregado(X, Z)) continue;
            if (anda == Species.VOA) { Y += w.rng.range(-4, 5); int t = w.topo(X, Z); if (Y > t + 14) Y = t + 6; if (Y < t && w.veCeu(bx(), by(), bz())) Y = t + 2 + w.rng.nextInt(5); if (w.bloco(X, Y, Z).solido || w.bloco(X, Y, Z).liquido && !esp.respira) continue; destino(X + 0.5, Y, Z + 0.5); return; }
            if (anda == Species.NADA) { Y += w.rng.range(-3, 3); if (!w.bloco(X, Y, Z).liquido) continue; destino(X + 0.5, Y, Z + 0.5); return; }
            for (int d = 3; d >= -4; d--) { int p = Rota.pisavel(w, X, Y + d, Z, Math.max(1, Mth.ceil(alt - 0.2)), this); if (p == 1 || p == 2 && anda == Species.ANFIBIO) { destino(X + 0.5, Y + d, Z + 0.5); return; } }
        }
        espera = 20;
    }
    private double olhX, olhY, olhZ; private int olhT;
    public void destino(double X, double Y, double Z) { destX = X; destY = Y; destZ = Z; temDest = true; }
    protected boolean chegou(double r) { double dy = Math.abs(destY - y); return distH(destX, destZ) < r * r && dy < 2.5; }
    public void panico(int t) { panico = t; alvo = null; }
    public double distH2(double X, double Z) { return distH(X, Z); }
    public void fugirDe(Entity e) { double dx, dz; if (e == null) { float a = w.rng.nextFloat() * Mth.TAU; dx = Math.cos(a); dz = Math.sin(a); } else { dx = x - e.x; dz = z - e.z; double d = Math.max(0.1, Math.sqrt(dx * dx + dz * dz)); dx /= d; dz /= d; double j = w.rng.gauss() * 0.7; double t = dx; dx = dx - dz * j; dz = dz + t * j; } destino(x + dx * 8, y + (anda == Species.VOA ? 3 : 0), z + dz * 8); rota = null; }

    protected void irAoDestino() {
        andaF = andaL = 0; pulo = false; if (!temDest) return; double tx = destX, ty = destY, tz = destZ;
        if (anda == Species.VOA || anda == Species.NADA && naAgua || nadador() && naAgua) return;
        if (anda != Species.SALTA && (distH(tx, tz) > 6 || Math.abs(ty - y) > 1.1) && larg < 2.2f) {
            if (--recRota <= 0) { recRota = 15 + w.rng.nextInt(15); rota = w.orcamentoRota() ? Rota.achar(w, this, Mth.floor(tx), Mth.floor(ty + 0.2), Mth.floor(tz), alvo != null ? 420 : 180) : null; iRota = 0; }
            if (rota != null) { while (iRota * 3 + 2 < rota.length && distH(rota[iRota * 3] + 0.5, rota[iRota * 3 + 2] + 0.5) < Math.max(0.16, larg * larg * 0.2) && Math.abs(rota[iRota * 3 + 1] - y) < 1.2) iRota++; if (iRota * 3 + 2 < rota.length) { tx = rota[iRota * 3] + 0.5; ty = rota[iRota * 3 + 1]; tz = rota[iRota * 3 + 2] + 0.5; } else rota = null; }
        } else rota = null;
        double dx = tx - x, dz = tz - z, d = Math.sqrt(dx * dx + dz * dz); if (d < 0.12) return;
        float alvoY = (float) Math.atan2(dx, -dz) * Mth.DEG; if (alvo == null || d > 1.2) yaw = Mth.approachAngle(yaw, alvoY, 18); if (alvo == null) pitch *= 0.8f;
        float dif = Mth.wrap(alvoY - yaw) * Mth.RAD; andaF = Mth.cos(dif); andaL = Mth.sin(dif); if (andaF < 0 && alvo == null) andaF = 0;
        if (noChao && (colH || ty > y + 0.7 && d < 1.4 + larg * 0.5)) { Block b = w.bloco(bx(), by(), bz()); if (!b.solido) pulo = true; }
    }

    /** Aplica o movimento conforme o modo da criatura. */
    protected void andarComo() {
        velocidade = vel / 43.17f * velMult; float mv = multVelocidade();
        if (anda == Species.VOA) {
            double s = vel / 20 * velMult * mv, tx = 0, ty = 0, tz = 0; if (temDest) { double dx = destX - x, dy = destY - y, dz = destZ - z, d = Math.sqrt(dx * dx + dy * dy + dz * dz); if (d > 0.4) { tx = dx / d * s; ty = dy / d * s; tz = dz / d * s; if (alvo == null) olhar(destX, destY, destZ, 9); } else temDest = false; }
            vx += (tx - vx) * 0.11; vy += (ty - vy + (ehChefe() ? 0 : Math.sin(idade * 0.17 + eid) * 0.012)) * 0.11; vz += (tz - vz) * 0.11; if (colH) vy += 0.06; if (naAgua && !esp.respira) vy += 0.08; queda = 0; mover(vx, vy, vz); if (esp.voz != Species.MUDO && idade % 40 == 0 && corpo.asa > 0 && corpo.escala > 1.4f) w.som(Som.ASA, x, y, z, 1.4f, 0.7f); return;
        }
        if (anda == Species.NADA || nadador() && naAgua) {
            if (!naAgua) { if (anda == Species.NADA) { vy -= 0.06; if (noChao && idade % 12 == 0) { vy = 0.32; vx += w.rng.gauss() * 0.12; vz += w.rng.gauss() * 0.12; if (idade % 24 == 0) ferir(1, null, "afogamento"); } mover(vx, vy, vz); vx *= 0.86; vz *= 0.86; return; } }
            else { double s = vel / 20 * velMult * mv, tx = 0, ty = 0, tz = 0; if (temDest) { double dx = destX - x, dy = destY - y, dz = destZ - z, d = Math.sqrt(dx * dx + dy * dy + dz * dz); if (d > 0.5) { tx = dx / d * s; ty = dy / d * s; tz = dz / d * s; if (alvo == null) olhar(destX, destY, destZ, 9); } else temDest = false; }
                boolean fora = !w.bloco(bx(), Mth.floor(y + alt * 0.7 + Math.max(0, ty) + 0.3), bz()).liquido; if (fora && ty > 0 && anda == Species.NADA && alvo == null) ty = -0.01; vx += (tx - vx) * 0.12; vy += (ty - vy) * 0.12; vz += (tz - vz) * 0.12; if (colH && anda == Species.ANFIBIO) vy = 0.22; mover(vx, vy, vz); return; }
        }
        if (anda == Species.SALTA) {
            float f = andaF, l = andaL; andaF = andaL = 0;
            if (noChao) { if (++parado > (alvo != null ? 8 : 18) + (int) (corpo.escala * 4) && (f != 0 || l != 0)) { parado = 0; double s = vel / 20 * velMult * mv * 1.6; vy = 0.42 / Math.max(0.6, Math.sqrt(w.dim.gravidade)) * (corpo.plano == Corpo.GOSMA ? 1 : 0.8); float a = yaw * Mth.RAD; vx = (Mth.sin(a) * f + Mth.cos(a) * l) * s; vz = (-Mth.cos(a) * f + Mth.sin(a) * l) * s; noChao = false; evServidor(4, 0); if (corpo.plano == Corpo.GOSMA) w.som(Som.PASSO + com.triolevelup.sementerra.block.Mat.GOSMA, x, y, z, 0.6f, tomVoz()); } else { vx *= 0.5; vz *= 0.5; } vy -= 0.08; mover(vx, vy, vz); }
            else if (naAgua) { pulo = true; andaF = f; andaL = l; andar(); } else { vy -= 0.08 * w.dim.gravidade; mover(vx, vy, vz); vy *= 0.98; } return;
        }
        if (naAgua || naLava) pulo = true; if (pulo && noChao && !naAgua) { pular(); }
        if (esp.aranha && colH && (alvo != null || temDest)) vy = 0.2;
        andar();
    }

    // ------------------------------------------------------------------ dano e morte
    @Override public boolean ferir(float d, Entity autor, String causa) {
        if (est == 4 && !causa.equals("vazio") && !causa.equals("magia")) { w.som(Som.ESCUDO, x, y, z, 0.6f, 1.3f); return false; }
        if (causa.equals("queda") && (anda == Species.VOA || anda == Species.SALTA || esp.aranha)) return false; if (esp.voz == Species.METAL && causa.equals("raio")) { curar(d); return false; }
        if (autor instanceof Player && manso && ((Player) autor).nick.equals(dono) && !causa.equals("magia") && ((Player) autor).agachado) return false;
        boolean ok = super.ferir(d, autor, causa); if (!ok) return false; sentado = false; temDest = false; rota = null; if (indole == Species.PACIFICO || dano <= 0 || bebe > 0) panico = 100; if (autor instanceof Player) ((Player) autor).ultimoGolpeado = this; if (indole == Species.NEUTRO && autor instanceof Living && valeAlvo((Living) autor)) { alvo = (Living) autor; raiva = 400; } return true;
    }

    @Override protected void morreu(Entity autor, String causa) {
        super.morreu(autor, causa); tempoMorte = 0; Player p = autor instanceof Player ? (Player) autor : ultimoJogador; w.criaturaMorreu(this, p);
        for (int i = 0; i < 4; i++) if (armadura[i] != null && w.rng.chance(0.09f)) w.soltar(armadura[i], x, y + alt / 2, z);
        if (bebe > 0) return; int saq = p == null || p.naMao() == null ? 0 : p.naMao().enc("saque"); boolean assa = fogo > 0; Rng r = w.rng; List<ItemStack> l = new ArrayList<ItemStack>();
        if (tamGosma() > 1) { dividir(); return; }
        if (dna != 0) { ItemStack c = ItemStack.of(assa ? "carne_semente_assada" : "carne_semente", 1 + r.nextInt(2 + saq) + (int) corpo.escala); c.tag().put("dna", dna); l.add(c); if (r.chance(0.25f + saq * 0.1f) || ehChefe()) l.add(ItemStack.of("essencia", ehChefe() ? 6 : 1)); if (corpo.dorso == 2) l.add(ItemStack.of("casco", 1)); if (corpo.pad == Corpo.PELO || corpo.pad == Corpo.ROSETAS) l.add(ItemStack.of("couro", r.nextInt(3))); if (corpo.pad == Corpo.PENAS || corpo.asa == 1) l.add(ItemStack.of("pena", r.nextInt(3))); if (ehChefe()) { l.add(com.triolevelup.sementerra.item.Swords.semente(dna)); l.add(ItemStack.of("semente_primordial")); l.add(ItemStack.of("diamante", 3 + r.nextInt(4))); } }
        Object[] s = esp.solta; for (int i = 0; i + 3 < s.length; i += 4) { float ch = ((Number) s[i + 3]).floatValue(); if (!r.chance(Math.min(1, ch + saq * (ch < 0.2f ? 0.02f : 0.08f)))) continue; int n = r.range((Integer) s[i + 1], (Integer) s[i + 2] + (((Integer) s[i + 2]) > 1 ? saq : 0)); if (n <= 0) continue; String k = (String) s[i]; if (k.equals("la_branco")) { if (pelado > 0) continue; if (cor >= 0) k = "la_" + Blocks.COR[cor]; } if (assa && Items.achar(k + "_assado") != null) k += "_assado"; Item it = Items.achar(k); if (it == null) throw new IllegalStateException("item de " + esp.key + ": " + k); l.add(new ItemStack(it, n)); }
        if (extra.data("roubo") != null) { ItemStack rb = ItemStack.ler(extra.data("roubo")); if (rb != null) l.add(rb); }
        if (selado) l.add(ItemStack.of("sela")); if (extra.has("bau")) { l.add(ItemStack.of("bau")); }
        for (ItemStack q : l) if (q.n > 0) w.soltar(q, x, y + alt * 0.4, z);
        if (p != null) w.xp(x, y + alt / 2, z, esp.xp + (dna != 0 ? 2 : 0) + (ehChefe() && dna != 0 ? 200 : 0));
    }
    private void dividir() { int t = tamGosma() / 2, n = 2 + w.rng.nextInt(3); for (int i = 0; i < n; i++) { Mob m = new Mob(esp); m.tamGosma(t); m.pos(x + w.rng.gauss() * larg * 0.4, y + 0.3, z + w.rng.gauss() * larg * 0.4); m.persistente = persistente; w.nascer(m); } }

    // ------------------------------------------------------------------ interação
    @Override public boolean interagir(Player p) {
        ItemStack st = p.naMao(); String k = st == null ? "" : st.item.key;
        if (st != null && st.item.usarNela(w, p, st, this)) return true;
        if (indole == Species.NPC && (esp == Species.ALDEAO || esp.key.equals("mercador"))) { com.triolevelup.sementerra.menu.Trocas.abrir(this, p); return true; }
        if (esp.key.equals("golem_ferro") && k.equals("ferro_lingote") && vida < vidaMax) { curar(25); p.gastarMao(st); w.som(Som.BIGORNA, x, y, z, 0.6f, 1.5f); return true; }
        if (esp.key.equals("javardo") && k.equals("ouro_lingote")) { p.gastarMao(st); ItemStack t = com.triolevelup.sementerra.item.Loot.sortear("escambo", w.rng); w.soltar(t, x, y + 1, z); golpear(); return true; }
        if (esp.key.equals("vaca") && k.equals("balde") && bebe <= 0) { p.gastarMao(st); p.dar(ItemStack.of("balde_leite")); w.som(Som.BALDE, x, y, z, 0.7f, 1.2f); return true; }
        boolean gosta = st != null && tentacao(p) != null;
        if (!manso && gosta && (esp.doma != null && esp.doma.equals(k) || dna != 0 && indole != Species.HOSTIL && st.item.fome > 0)) { p.gastarMao(st); w.som(Som.COMER, x, y, z, 0.6f, 1.2f); if (w.rng.nextInt(3) == 0) { manso = true; dono = p.nick; persistente = true; alvo = null; raiva = 0; if (dna == 0 && vidaMax < 20) { vidaMax = 20; vida = 20; } w.fx(Fxs.CORACAO, x, y + alt, z, 8, 0.5f, 0.03f, 0); w.aviso(p, nome() + " agora confia em você"); p.feito("domou"); } else w.fx(Fxs.FUMACA, x, y + alt, z, 5, 0.4f, 0.02f, 0); return true; }
        if (gosta && vida < vidaMax && manso) { curar(Math.max(3, st.item.fome)); p.gastarMao(st); w.fx(Fxs.CORACAO, x, y + alt, z, 3, 0.4f, 0.03f, 0); return true; }
        if (gosta && bebe <= 0 && amor <= 0 && esperaAmor <= 0 && indole != Species.HOSTIL) { amor = 600; p.gastarMao(st); w.fx(Fxs.CORACAO, x, y + alt, z, 5, 0.4f, 0.03f, 0); w.som(Som.COMER, x, y, z, 0.6f, 1.1f); return true; }
        if (gosta && bebe > 0) { bebe = Math.max(1, bebe - 2400); p.gastarMao(st); w.fx(Fxs.FELIZ, x, y + alt, z, 5, 0.4f, 0.03f, 0); return true; }
        if (podeMontar() && bebe <= 0 && passageiros.isEmpty() && !p.agachado && (manso || esp.montavel && indole != Species.HOSTIL)) { p.montar(this); sentado = false; w.montou(p); return true; }
        if (manso && p.nick.equals(dono)) { sentado = !sentado; temDest = false; w.aviso(p, nome() + (sentado ? " vai esperar aqui" : " vai seguir você")); return true; }
        return false;
    }
    public boolean podeMontar() { return esp.montavel || dna != 0 && larg >= 0.85f && corpo.plano != Corpo.GOSMA && corpo.plano != Corpo.POLVO; }
    public boolean selar() { if (!podeMontar() || selado || bebe > 0 || !manso) return false; selado = true; w.som(Som.CLIQUE, x, y, z, 1, 0.8f); return true; }
    public void acalmar() { alvo = null; raiva = 0; ultimoAgressor = null; panico = 0; }
    public boolean tingir(int c) { if (!esp.tosquia || cor == c) return false; cor = c; return true; }
    public boolean tosquiar() { if (!esp.tosquia || pelado > 0 || bebe > 0) return false; pelado = 6000; w.soltar(ItemStack.of(esp.key.equals("ovelha_nuvem") ? "nuvem" : "la_" + Blocks.COR[Math.max(0, cor)], 1 + w.rng.nextInt(3)), x, y + alt * 0.7, z); return true; }
    @Override public double assento(int i) { return alt * (corpo.plano == Corpo.QUAD ? (corpo.pc + corpo.ca) / 16f * corpo.escala / alt : 0.85) - 0.12; }

    // ------------------------------------------------------------------ dados
    @Override public boolean persiste() { return !esp.oculta || dna != 0 ? vidaCurta <= 0 : vidaCurta <= 0 && !esp.key.equals("espirito_lobo"); }
    @Override public void salvar(Data d) { super.salvar(d); d.put("esp", esp.key).put("dna", dna).put("dono", dono).put("ap", apelido).put("manso", manso).put("sent", sentado).put("sela", selado).put("pers", persistente).put("bebe", bebe).put("eam", esperaAmor).put("cor", cor).put("pel", pelado).put("var", variante).put("vmax", vidaMax).put("cx", casaX).put("cy", casaY).put("cz", casaZ).put("cr", raioCasa).put("vis", corpo.visual).put("ex", extra); }
    @Override public void carregar(Data d) {
        super.carregar(d); if (d.l("dna") != 0) comDna(d.l("dna")); dono = d.s("dono"); apelido = d.s("ap"); manso = d.b("manso"); sentado = d.b("sent"); selado = d.b("sela"); persistente = d.b("pers"); bebe = d.i("bebe"); esperaAmor = d.i("eam"); cor = d.i("cor", -1); pelado = d.i("pel"); variante = d.i("var"); vidaMax = d.f("vmax", vidaMax); vida = d.f("vida", vidaMax); casaX = d.i("cx"); casaY = d.i("cy", -1); casaZ = d.i("cz"); raioCasa = d.i("cr"); if (d.data("ex") != null) extra = d.data("ex"); if (d.l("vis") != 0) visual(d.l("vis")); tamanho();
    }
    /** Aparência própria (moradores): cópia do corpo com semente visual. */
    public void visual(long v) { corpo = corpo.copia(); corpo.visual = v; }
    public static Mob deDados(Data d) { Species s = Species.achar(d.s("esp")); if (s == null) return null; Mob m = new Mob(s); m.carregar(d); return m; }
    @Override public void escreverNasce(Buf b) { b.vi(esp.id).l(dna).l(corpo.visual); }
    public static Mob daRede(Buf b) { Mob m = new Mob(Species.TODAS.get(b.vi())); long d = b.l(), v = b.l(); if (d != 0) m.comDna(d); if (v != 0) m.visual(v); return m; }
    @Override public void escreverEstado(Buf b) { super.escreverEstado(b); b.b((bebe > 0 ? 1 : 0) | (manso ? 2 : 0) | (sentado ? 4 : 0) | (selado ? 8 : 0) | (pelado > 0 ? 16 : 0) | (alvo != null ? 32 : 0) | (amor > 0 ? 64 : 0) | (lacoDe != null ? 128 : 0)).b(cor).b(est).vi(variante).b((int) (inflar * 20)).str(apelido); if (lacoDe != null) b.i(lacoDe.eid); b.str(extra.s("prof")); }
    public boolean raivoso, noLaco, amando; public int lacoId; public String prof = "";
    @Override public void lerEstado(Buf b) { super.lerEstado(b); int f = b.ub(); int bb = bebe; bebe = (f & 1) != 0 ? 100 : 0; manso = (f & 2) != 0; sentado = (f & 4) != 0; selado = (f & 8) != 0; pelado = (f & 16) != 0 ? 100 : 0; raivoso = (f & 32) != 0; amando = (f & 64) != 0; noLaco = (f & 128) != 0; cor = b.b(); int e = b.b(); if (e != est) estT = 0; est = e; int v = b.vi(); boolean mudou = v != variante || bb > 0 != bebe > 0; variante = v; inflar = b.b() / 20f; apelido = b.str(); if (noLaco) lacoId = b.i(); prof = b.str(); if (mudou) tamanho(); }
    @Override public void animar() { super.animar(); estT++; }
}
