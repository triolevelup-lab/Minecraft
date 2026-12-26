package com.triolevelup.sementerra.block;

import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.gen.Arvores;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.util.Dir;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.World;
import java.util.List;

/** Blocos com comportamento natural: crescem, derretem, escorrem, queimam, caem. */
public final class Nature {
    private Nature() {}

    /** Solo onde plantas comuns podem ficar. */
    public static boolean solo(Block b) { return b instanceof Grama || b.familia.equals("solo") || b == Blocks.TERRA_ARADA; }
    static boolean areia(Block b) { return b.familia.equals("areia") || b.key.startsWith("terracota") || b.key.equals("areia_cristal"); }

    // ------------------------------------------------------------------ árvores
    /** meta bit 0 = colocada por jogador (não cai). */
    public static final class Folhas extends Block {
        public final String madeira;
        public Folhas(String k, String n, String m) { super(k, n); madeira = m; sorteado = true; inflamavel = true; }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float hx, float hy, float hz, Player p) { return 1; }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) {
            if ((meta & 1) != 0) return;
            for (int dy = -5; dy <= 5; dy++) for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) <= 7 && (Blocks.ALL[w.id(x + dx, y + dy, z + dz)].key.endsWith("_tronco") || Blocks.ALL[w.id(x + dx, y + dy, z + dz)].key.startsWith("pe_"))) return;
            w.quebrar(x, y, z, true);
        }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) {
            if (r.chance(0.06f)) o.add(ItemStack.of(madeira + "_muda"));
            if (r.chance(0.03f)) o.add(ItemStack.of("graveto", r.range(1, 2)));
            String fr = Arvores.fruta(madeira); if (fr != null && r.chance(0.04f)) o.add(ItemStack.of(fr));
        }
        @Override public void tocar(World w, int x, int y, int z, int meta, Entity e) {}
    }

    public static final class Muda extends Block {
        public final String madeira;
        public Muda(String k, String n, String m) { super(k, n); madeira = m; sorteado = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); return solo(b) || areia(b); }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (w.luzTotal(x, y + 1, z) >= 8 && r.nextInt(6) == 0) crescer(w, x, y, z, meta, r); }
        private void crescer(World w, int x, int y, int z, int meta, Rng r) { if (meta == 0) w.porMeta(x, y, z, 1); else Arvores.crescer(w, x, y, z, madeira, r); }
        @Override public boolean adubar(World w, int x, int y, int z, int meta, Rng r) { if (r.chance(0.5f)) crescer(w, x, y, z, meta, r); return true; }
    }

    // ------------------------------------------------------------------ solos
    public static final class Grama extends Block {
        public final int base;
        public Grama(String k, String n, int base) { super(k, n); this.base = base; sorteado = true; }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) {
            Block c = w.bloco(x, y + 1, z);
            if (c.opacidade >= 15 || c.liquido) { if (y < 255) w.por(x, y, z, base, 0); return; }
            if (w.luzTotal(x, y + 1, z) < 7 && w.dim.id == 0) return;
            for (int i = 0; i < 3; i++) { int X = x + r.nextInt(3) - 1, Y = y + r.nextInt(5) - 3, Z = z + r.nextInt(3) - 1; if (w.id(X, Y, Z) == base) { Block a = w.bloco(X, Y + 1, Z); if (a.opacidade < 15 && !a.liquido) w.por(X, Y, Z, id, 0); } }
        }
        @Override public boolean adubar(World w, int x, int y, int z, int meta, Rng r) {
            if (w.id(x, y + 1, z) != 0) return false;
            String[] fl = {"papoula", "dente_de_leao", "margarida", "miosotis", "violeta", "cravo"};
            for (int i = 0; i < 24; i++) { int X = x + r.range(-3, 3), Z = z + r.range(-3, 3), Y = y + r.range(-1, 1); if (w.bloco(X, Y, Z) instanceof Grama && w.id(X, Y + 1, Z) == 0) w.por(X, Y + 1, Z, Blocks.id(this == Blocks.GRAMA ? r.chance(0.12f) ? r.pick(fl) : "capim" : planta(r)), 0); }
            return true;
        }
        private String planta(Rng r) {
            if (key.equals("nilio_carmesim")) return r.chance(0.2f) ? "fungo_carmesim" : "raizes_carmesim"; if (key.equals("nilio_espectral")) return r.chance(0.2f) ? "fungo_espectral" : "raizes_espectrais";
            if (key.equals("grama_estelar")) return r.chance(0.2f) ? "flor_estelar" : "capim_estelar"; if (key.equals("grama_cristal")) return r.chance(0.15f) ? "flor_prisma" : "capim_cristal"; if (key.equals("grama_cobre")) return r.chance(0.2f) ? "flor_engrenagem" : "capim_cobre";
            if (key.equals("relva_micelia")) return r.chance(0.2f) ? "cogulume_ciano" : "capim_esporo"; if (key.equals("relva_onirica")) return r.chance(0.2f) ? "pirulito" : "capim_algodao"; if (key.equals("micelio")) return r.nextBoolean() ? "cogumelo_marrom" : "cogumelo_vermelho"; return "samambaia";
        }
    }

    public static final class TerraArada extends Block {
        public TerraArada(String k, String n) { super(k, n); sorteado = true; }
        @Override public int face(int meta, int d) { return d == 1 && meta > 0 ? estagios[1] : tex[d]; }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) {
            if (agua(w, x, y, z) || w.chove(x, y + 1, z)) { if (meta != 7) w.porMeta(x, y, z, 7); }
            else if (meta > 0) w.porMeta(x, y, z, meta - 1); else if (!(w.bloco(x, y + 1, z) instanceof Cultivo)) w.por(x, y, z, Blocks.TERRA, 0);
        }
        static boolean agua(World w, int x, int y, int z) { for (int dy = 0; dy <= 1; dy++) for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) if (w.bloco(x + dx, y + dy, z + dz).liq() == Blocks.AGUA) return true; return false; }
        @Override public void vizinho(World w, int x, int y, int z, int meta) { Block c = w.bloco(x, y + 1, z); if (c.cheio && c.solido && c.opaco) w.por(x, y, z, Blocks.TERRA, 0); }
        @Override public void pisar(World w, int x, int y, int z, int meta, Entity e) { if (!w.cliente && e.queda > 0.9 && e instanceof Living && w.rng.chance(0.5f)) w.por(x, y, z, Blocks.TERRA, 0); }
    }

    public static final class Cascalho extends Block {
        public Cascalho(String k, String n) { super(k, n); }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) { o.add(ItemStack.of(r.chance(0.12f + (f == null ? 0 : f.enc("fortuna") * 0.12f)) ? "silex" : "cascalho")); }
    }

    public static final class PoConcreto extends Block {
        private final String conc;
        public PoConcreto(String k, String n, String c) { super(k, n); conc = c; gravidade = true; }
        private boolean molha(World w, int x, int y, int z) { for (int d = 1; d < 6; d++) if (w.bloco(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]).liq() == Blocks.AGUA) { w.por(x, y, z, Blocks.id(conc), 0); return true; } return false; }
        @Override public void vizinho(World w, int x, int y, int z, int meta) { if (!molha(w, x, y, z)) super.vizinho(w, x, y, z, meta); }
        @Override public void colocado(World w, int x, int y, int z, int meta, Player p, ItemStack st) { if (!w.cliente && !molha(w, x, y, z)) w.agendar(x, y, z, 2); }
    }

    public static final class Minerio extends Block {
        public final Blocks.Minerio m;
        public Minerio(String k, String n, Blocks.Minerio m) { super(k, n); this.m = m; }
    }

    public static final class CamadaNeve extends Block {
        public CamadaNeve(String k, String n) { super(k, n); sorteado = true; substituivel = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); return b.solido && (b.cheio || b.shape.faceCheia(w.meta(x, y - 1, z), 1)) || b instanceof Folhas; }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (w.luzBloco(x, y, z) > 11 || (w.bioma(x, z).temperatura > 0.8f && w.dia())) w.ar(x, y, z); }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) { o.add(ItemStack.of("bola_neve", (meta & 7) + 1)); }
    }

    public static final class Gelo extends Block {
        public Gelo(String k, String n) { super(k, n); sorteado = true; }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (w.luzBloco(x, y + 1, z) > 11) w.por(x, y, z, Blocks.AGUA, 0); }
    }

    public static final class Magma extends Block {
        public Magma(String k, String n) { super(k, n); }
        @Override public void pisar(World w, int x, int y, int z, int meta, Entity e) { if (!w.cliente && e instanceof Living && !((Living) e).agachado) e.ferir(1, null, "fogo"); }
    }

    public static final class Teia extends Block {
        public Teia(String k, String n) { super(k, n); }
        @Override public void tocar(World w, int x, int y, int z, int meta, Entity e) { if (!(e instanceof com.triolevelup.sementerra.entity.Mob) || !((com.triolevelup.sementerra.entity.Mob) e).esp.aranha) e.naTeia = true; }
        /** Só a teia atirada por uma aranha tem hora marcada: desfaz-se sozinha. As das cavernas ficam. */
        @Override public void tick(World w, int x, int y, int z, int meta, Rng r) { w.quebrar(x, y, z, false); }
    }

    // ------------------------------------------------------------------ plantas
    public static class Planta extends Block {
        public Planta(String k, String n) { super(k, n); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) {
            Block b = w.bloco(x, y - 1, z);
            if (familia.equals("cogumelo") || key.startsWith("cogulume") || key.startsWith("fungo_")) return b.solido && b.cheio;
            if (key.startsWith("broto_") || key.equals("arbusto_morto") || key.equals("capim_seco") || key.equals("mola") || key.equals("estrela_caida")) return b.solido && b.cheio;
            return solo(b) || areia(b) || (shape == Shapes.DEITADA && b.solido && b.cheio);
        }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) {
            if (familia.equals("capim")) { if (f != null && f.item.ferramenta == com.triolevelup.sementerra.item.Tool.TESOURA) o.add(new ItemStack(item, 1)); else if (solta != null) super.drops(w, x, y, z, meta, f, r, o); else if (r.chance(0.14f)) o.add(ItemStack.of(r.chance(0.6f) ? "sementes_trigo" : SEMENTES[r.nextInt(SEMENTES.length)])); return; }
            super.drops(w, x, y, z, meta, f, r, o);
        }
        @Override public boolean adubar(World w, int x, int y, int z, int meta, Rng r) {
            if (familia.equals("flor")) { w.soltar(new ItemStack(item, 1), x + 0.5, y + 0.5, z + 0.5); return true; }
            if (key.equals("cogumelo_marrom") || key.equals("cogumelo_vermelho")) { if (r.chance(0.4f)) Arvores.cogumelao(new com.triolevelup.sementerra.gen.Obra.Mundo(w), x, y, z, key.equals("cogumelo_vermelho"), r); return true; }
            return false;
        }
    }
    static final String[] SEMENTES = {"cenoura", "batata", "beterraba", "milho", "arroz", "feijao", "mandioca", "tomate", "soja", "cafe", "algodao", "morango", "pimenta", "abacaxi", "amendoim", "guarana", "uva"};

    public static final class Alga extends Block {
        public Alga(String k, String n) { super(k, n); submerso = true; sorteado = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); return (b.solido && b.cheio) || (b == this && key.equals("alga_gigante")); }
        @Override public int aoColocar(World w, int x, int y, int z, int f, float hx, float hy, float hz, Player p) { return w.bloco(x, y, z).liq() == Blocks.AGUA ? 0 : -1; }
        @Override public void removido(World w, int x, int y, int z, int meta) { if (w.id(x, y, z) == 0) w.por(x, y, z, Blocks.AGUA, 0); }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (key.equals("alga_gigante") && r.nextInt(5) == 0 && w.id(x, y + 1, z) == Blocks.AGUA.id && w.bloco(x, y + 2, z).liq() == Blocks.AGUA) w.por(x, y + 1, z, this, 0); }
    }

    /** Cacto, mandacaru, cana e bambu: empilham até max. */
    public static final class Empilha extends Block {
        private final int max; private final boolean cacto;
        public Empilha(String k, String n, int max, boolean cacto) { super(k, n); this.max = max; this.cacto = cacto; sorteado = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) {
            Block b = w.bloco(x, y - 1, z); if (b == this) return true;
            if (cacto) return areia(b) || (key.equals("mandacaru") && solo(b));
            if (!solo(b) && !areia(b)) return false;
            if (key.equals("bambu")) return true;
            for (int i = 2; i < 6; i++) if (w.bloco(x + Dir.X[i], y - 1, z + Dir.Z[i]).liq() == Blocks.AGUA) return true;
            return false;
        }
        @Override public void vizinho(World w, int x, int y, int z, int meta) {
            if (cacto) for (int i = 2; i < 6; i++) if (w.bloco(x + Dir.X[i], y, z + Dir.Z[i]).solido) { w.quebrar(x, y, z, true); return; }
            super.vizinho(w, x, y, z, meta);
        }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (r.nextInt(4) == 0) cresce(w, x, y, z); }
        private boolean cresce(World w, int x, int y, int z) { if (w.id(x, y + 1, z) != 0) return false; int h = 1; while (w.bloco(x, y - h, z) == this) h++; if (h >= max) return false; w.por(x, y + 1, z, this, 0); return true; }
        @Override public boolean adubar(World w, int x, int y, int z, int meta, Rng r) { int t = y; while (w.bloco(x, t + 1, z) == this) t++; return !cacto && cresce(w, x, t, z); }
    }

    public static final class Cipo extends Block {
        public Cipo(String k, String n) { super(k, n); sorteado = true; escalavel = true; inflamavel = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { int d = Dir.opp(meta & 7); Block b = w.bloco(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]); if (b.solido && b.cheio) return true; Block c = w.bloco(x, y + 1, z); return c == this || (c instanceof Folhas); }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (r.nextInt(6) == 0 && w.id(x, y - 1, z) == 0 && w.id(x, y - 2, z) == 0) w.por(x, y - 1, z, this, meta); }
    }

    public static final class Vitoria extends Block {
        public Vitoria(String k, String n) { super(k, n); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); return b.liq() == Blocks.AGUA || b == Blocks.SEIVA || b == Blocks.GELO; }
    }

    public static final class Coluna extends Block {
        public Coluna(String k, String n) { super(k, n); sorteado = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); if (b == this || b.key.equals("pedra_vazia") || b.key.equals("grama_estelar")) return true; for (int d = 2; d < 6; d++) if (w.bloco(x + Dir.X[d], y, z + Dir.Z[d]) == this) { Block c = w.bloco(x + Dir.X[d], y - 1, z + Dir.Z[d]); if (c == this || c.key.equals("pedra_vazia") || c.key.equals("grama_estelar")) return true; } return false; }
    }

    /** Plantação: meta 0..4 (4 = madura). */
    public static final class Cultivo extends Block {
        public final String colhe, semente;
        public Cultivo(String k, String n, String c, String s) { super(k, n); colhe = c; semente = s; sorteado = true; }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); return b == Blocks.TERRA_ARADA || (key.equals("cultivo_solanita") && b.key.equals("areia_almas")) || (key.equals("cultivo_bagalume") && b.key.equals("relva_micelia")); }
        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) { if (meta < 4 && w.luzTotal(x, y + 1, z) >= 8) { int m = w.meta(x, y - 1, z); if (r.nextInt(m > 0 ? 5 : 11) == 0) w.porMeta(x, y, z, meta + 1); } }
        @Override public boolean adubar(World w, int x, int y, int z, int meta, Rng r) { if (meta >= 4) return false; w.porMeta(x, y, z, Math.min(4, meta + r.range(1, 2))); return true; }
        @Override public void drops(World w, int x, int y, int z, int meta, ItemStack f, Rng r, List<ItemStack> o) {
            boolean igual = colhe.equals(semente); int q = meta < 4 ? igual ? 1 : 0 : r.range(igual ? 2 : 1, igual ? 4 : 2); if (meta >= 4 && f != null) q += r.nextInt(f.enc("fortuna") + 1);
            if (q > 0) o.add(ItemStack.of(colhe, q)); if (!igual) o.add(ItemStack.of(semente, meta < 4 ? 1 : r.range(1, 3)));
        }
        /** Colheita rápida: clique direito colhe e replanta. */
        @Override public boolean usar(World w, int x, int y, int z, int meta, Player p, int face, float hx, float hy, float hz) {
            if (meta < 4) return false;
            java.util.ArrayList<ItemStack> l = new java.util.ArrayList<ItemStack>(); drops(w, x, y, z, meta, p.naMao(), w.rng, l); boolean tirou = false;
            for (ItemStack s : l) { if (!tirou && s.item.key.equals(semente)) { s.n--; tirou = true; } if (s.n > 0) w.soltar(s, x + 0.5, y + 0.3, z + 0.5); }
            w.porMeta(x, y, z, 0); w.som(Som.QUEBRA + Mat.GRAMA, x + 0.5, y, z + 0.5, 0.8f, 1.1f); return true;
        }
        @Override public boolean interativo() { return true; }
    }

    // ------------------------------------------------------------------ líquidos
    /** meta 0 = fonte, 1..7 = correnteza, 8 = queda. */
    public static final class Liquido extends Block {
        public final int ticks, queda;
        public Liquido(String k, String n, int ticks, int queda) { super(k, n); this.ticks = ticks; this.queda = queda; liquido = true; substituivel = true; cheio = false; solido = false; }
        private int ticks(World w) { return this == Blocks.LAVA && w.dim.id == 1 ? 10 : ticks; }
        private int queda(World w) { return this == Blocks.LAVA && w.dim.id == 1 ? 1 : queda; }
        @Override public void colocado(World w, int x, int y, int z, int meta, Player p, ItemStack st) { w.agendar(x, y, z, ticks(w)); }
        @Override public void vizinho(World w, int x, int y, int z, int meta) { if (!reage(w, x, y, z, meta)) w.agendar(x, y, z, ticks(w)); }

        /** Lava encostando na água vira pedra. */
        private boolean reage(World w, int x, int y, int z, int meta) {
            if (this != Blocks.LAVA) return false;
            for (int d = 1; d < 6; d++) if (w.bloco(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]).liq() == Blocks.AGUA) {
                w.por(x, y, z, meta == 0 ? Blocks.OBSIDIANA : Blocks.PEDREGULHO, 0); w.som(Som.GELO, x + 0.5, y + 0.5, z + 0.5, 0.6f, 1.6f); w.fx(Fxs.VAPOR, x + 0.5, y + 1, z + 0.5, 6, 0.4f, 0.03f, 0); return true;
            }
            return false;
        }

        private boolean entra(World w, int x, int y, int z) { if (y < 0 || !w.carregado(x, z)) return false; Block b = w.bloco(x, y, z); return b != this && !b.submerso && (b.ar() || (b.liquido ? b == Blocks.AGUA && this == Blocks.LAVA : !b.solido && b.shape != Shapes.PORTAL && !b.familia.equals("maquina") && b.shape != Shapes.PORTA)); }

        private void invade(World w, int x, int y, int z, int meta) {
            Block b = w.bloco(x, y, z);
            if (this == Blocks.LAVA && b == Blocks.AGUA) { w.por(x, y, z, Blocks.PEDRA, 0); return; }
            if (!b.ar() && !b.liquido) w.quebrar(x, y, z, true);
            w.por(x, y, z, this, meta); w.agendar(x, y, z, ticks(w));
        }

        @Override public void tick(World w, int x, int y, int z, int meta, Rng r) {
            int q = queda(w);
            if (meta != 0) {
                int novo = 99, fontes = 0;
                if (w.bloco(x, y + 1, z).liq() == this) novo = 8;
                else for (int d = 2; d < 6; d++) { Block v = w.bloco(x + Dir.X[d], y, z + Dir.Z[d]); if (v.liq() != this) continue; int m = v == this ? w.meta(x + Dir.X[d], y, z + Dir.Z[d]) : 0; if (m == 0) fontes++; novo = Math.min(novo, (m >= 8 ? 0 : m) + q); }
                if (fontes >= 2 && (this == Blocks.AGUA || this == Blocks.SEIVA)) { Block b = w.bloco(x, y - 1, z); if (b.solido || (b.liq() == this && w.meta(x, y - 1, z) == 0)) novo = 0; }
                if (novo > 8 || (novo != 8 && novo > 7)) { w.ar(x, y, z); return; }
                if (novo != meta) { w.porMetaAviso(x, y, z, novo); meta = novo; if (novo != 0) w.agendar(x, y, z, ticks(w)); }
            }
            if (entra(w, x, y - 1, z)) { invade(w, x, y - 1, z, 8); return; }
            Block baixo = w.bloco(x, y - 1, z);
            if (baixo.liq() == this && meta != 0) return;
            int n = (meta >= 8 ? 0 : meta) + q; if (n > 7) return;
            int melhor = 99; int[] ds = new int[6];
            for (int d = 2; d < 6; d++) { ds[d] = 99; int X = x + Dir.X[d], Z = z + Dir.Z[d]; if (!entra(w, X, y, Z)) continue; ds[d] = entra(w, X, y - 1, Z) ? 0 : buraco(w, X, y, Z, 1, Dir.opp(d)); melhor = Math.min(melhor, ds[d]); }
            for (int d = 2; d < 6; d++) if (ds[d] != 99 && ds[d] <= melhor || (ds[d] == 98 && melhor == 98)) invade(w, x + Dir.X[d], y, z + Dir.Z[d], n);
        }

        /** Distância até o buraco mais próximo (até 4), para a água procurar a descida. */
        private int buraco(World w, int x, int y, int z, int p, int de) {
            if (p > (this == Blocks.LAVA ? 2 : 4)) return 98;
            int m = 98;
            for (int d = 2; d < 6; d++) { if (d == de) continue; int X = x + Dir.X[d], Z = z + Dir.Z[d]; Block b = w.bloco(X, y, Z); if (!entra(w, X, y, Z) && b != this) continue; if (entra(w, X, y - 1, Z)) return p; m = Math.min(m, buraco(w, X, y, Z, p + 1, Dir.opp(d))); }
            return m;
        }

        @Override public void sorteio(World w, int x, int y, int z, int meta, Rng r) {
            if (this == Blocks.LAVA) { // incêndios
                int X = x + r.range(-1, 1), Y = y + 1 + r.nextInt(2), Z = z + r.range(-1, 1);
                if (w.id(X, Y, Z) == 0) for (int d = 0; d < 6; d++) if (w.bloco(X + Dir.X[d], Y + Dir.Y[d], Z + Dir.Z[d]).inflamavel) { w.por(X, Y, Z, Blocks.FOGO, 0); break; }
            } else if (this == Blocks.AGUA && meta == 0 && w.id(x, y + 1, z) == 0 && w.bioma(x, z).temperatura < 0.15f && w.luzBloco(x, y, z) < 10 && w.veCeu(x, y + 1, z)) { boolean borda = false; for (int d = 2; d < 6; d++) if (w.bloco(x + Dir.X[d], y, z + Dir.Z[d]) != this) borda = true; if (borda) w.por(x, y, z, Blocks.GELO, 0); }
        }
        @Override public void tocar(World w, int x, int y, int z, int meta, Entity e) {}
    }

    // ------------------------------------------------------------------ fogo
    public static final class Fogo extends Block {
        public Fogo(String k, String n) { super(k, n); }
        @Override public boolean podeFicar(World w, int x, int y, int z, int meta) { Block b = w.bloco(x, y - 1, z); if (b.solido && b.cheio) return true; for (int d = 0; d < 6; d++) if (w.bloco(x + Dir.X[d], y + Dir.Y[d], z + Dir.Z[d]).inflamavel) return true; return false; }
        @Override public void colocado(World w, int x, int y, int z, int meta, Player p, ItemStack st) { if (!w.cliente && Stations.acenderPortal(w, x, y, z)) return; w.agendar(x, y, z, 20 + w.rng.nextInt(20)); }
        private boolean eterno(Block b) { return b == Blocks.ALL[Blocks.id("rocha_ignea")] || b.key.equals("magma") || b.key.equals("areia_almas"); }
        @Override public void tick(World w, int x, int y, int z, int meta, Rng r) {
            if (!podeFicar(w, x, y, z, meta) || (w.chove(x, y, z) && r.chance(0.6f))) { w.ar(x, y, z); return; }
            boolean et = eterno(w.bloco(x, y - 1, z)); int comb = 0;
            for (int d = 0; d < 6; d++) {
                int X = x + Dir.X[d], Y = y + Dir.Y[d], Z = z + Dir.Z[d]; Block b = w.bloco(X, Y, Z);
                if (!b.inflamavel) continue; comb++;
                if (b.key.equals("tnt")) { b.explodido(w, X, Y, Z, 0); w.ar(X, Y, Z); continue; }
                if (r.nextInt(b instanceof Folhas || b.familia.equals("la") ? 6 : 16) == 0) { if (r.nextInt(3) == 0) w.ar(X, Y, Z); else w.por(X, Y, Z, this, 0); }
            }
            if (!et && meta >= 6 && (comb == 0 || r.nextInt(4) == 0)) { w.ar(x, y, z); return; }
            if (!et && meta < 15) w.porMeta(x, y, z, Math.min(15, meta + r.nextInt(3)));
            if (comb > 0) for (int i = 0; i < 3; i++) { int X = x + r.range(-1, 1), Y = y + r.range(-1, 3), Z = z + r.range(-1, 1); if (w.id(X, Y, Z) == 0 && r.nextInt(5) == 0) for (int d = 0; d < 6; d++) if (w.bloco(X + Dir.X[d], Y + Dir.Y[d], Z + Dir.Z[d]).inflamavel) { w.por(X, Y, Z, this, Math.min(15, meta + 2)); w.agendar(X, Y, Z, 25 + r.nextInt(20)); break; } }
            w.agendar(x, y, z, 25 + r.nextInt(20));
        }
        @Override public void vizinho(World w, int x, int y, int z, int meta) { if (!podeFicar(w, x, y, z, meta)) w.ar(x, y, z); }
        @Override public void tocar(World w, int x, int y, int z, int meta, Entity e) { if (w.cliente) return; e.fogo = Math.max(e.fogo, 100); e.ferir(1, null, "fogo"); }
    }
}
