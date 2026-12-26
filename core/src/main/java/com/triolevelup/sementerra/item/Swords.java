package com.triolevelup.sementerra.item;

import com.triolevelup.sementerra.audio.Som;
import com.triolevelup.sementerra.client.Fxs;
import com.triolevelup.sementerra.entity.Entity;
import com.triolevelup.sementerra.entity.Fx;
import com.triolevelup.sementerra.entity.Living;
import com.triolevelup.sementerra.entity.Player;
import com.triolevelup.sementerra.tex.Blade;
import com.triolevelup.sementerra.tex.Blade.Forma;
import com.triolevelup.sementerra.tex.Canvas;
import com.triolevelup.sementerra.tex.Dyn;
import com.triolevelup.sementerra.tex.Tiles;
import com.triolevelup.sementerra.util.Mth;
import com.triolevelup.sementerra.util.Rng;
import com.triolevelup.sementerra.world.World;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/** Todas as espadas: por material, por estilo, lendárias e as Espadas-Semente (infinitas). */
public final class Swords {
    private Swords() {}
    public static final List<Item> TODAS = new ArrayList<Item>();
    public static final List<Item> LENDARIAS = new ArrayList<Item>();
    static final HashMap<String, Forma> FORMA = new HashMap<String, Forma>();
    private static final String[] FK = {"espada", "adaga", "katana", "rapieira", "sabre", "cimitarra", "gladio", "montante", "claymore", "bastarda", "falcata", "florete", "kukri", "facao", "gancho", "flamejante", "khopesh", "falchion", "jian", "nodachi", "estoque", "tridente", "foice_guerra", "machado_duplo", "lanca", "serrote", "folha", "cutelo", "wakizashi", "sai"};
    private static final Forma[] FF = {
            new Forma(4.3f, 14.2f, 1.25f, 0, 2.6f, 0, 0, 0), new Forma(4.2f, 10.2f, 1.05f, 0, 1.6f, 0, 0, 0), new Forma(4.0f, 14.8f, 0.85f, 0.42f, 1.2f, 0, 0, 0), new Forma(4.6f, 14.8f, 0.5f, 0, 2.2f, 0, 0, 5), new Forma(4.2f, 14.2f, 0.95f, 0.5f, 1.8f, 0, 0, 5), new Forma(4.2f, 14, 1.15f, 0.72f, 2f, 0, 0, 0),
            new Forma(4.2f, 11.8f, 1.5f, 0, 1.9f, 0, 0, 0), new Forma(4.6f, 14.8f, 2f, 0, 3.4f, 0, 0, 0), new Forma(4.8f, 14.8f, 1.7f, 0, 4f, 0, 0, 0), new Forma(4.6f, 14.8f, 1.4f, 0, 3.1f, 0, 0, 0), new Forma(4.1f, 13, 1.45f, -0.45f, 1.6f, 2, 0, 0), new Forma(4.6f, 14.8f, 0.42f, 0, 1.8f, 0, 0, 5),
            new Forma(3.8f, 11.6f, 1.35f, -0.62f, 0.9f, 2, 0, 0), new Forma(3.8f, 13.6f, 1.3f, 0, 0.8f, 2, 0, 0), new Forma(4.2f, 13.4f, 0.95f, 0, 2f, 3, 0, 1), new Forma(4.6f, 14.8f, 1.35f, 0, 3f, 0, 2, 0), new Forma(4.1f, 13, 1.2f, 0.9f, 1.5f, 2, 0, 0), new Forma(4.2f, 13.6f, 1.6f, 0.2f, 2.2f, 2, 0, 0),
            new Forma(4.4f, 14.6f, 1.02f, 0, 1.7f, 1, 0, 0), new Forma(3.4f, 14.9f, 0.95f, 0.35f, 1.4f, 0, 0, 0), new Forma(4.6f, 14.9f, 0.7f, 0, 2.6f, 1, 0, 0), new Forma(10.6f, 14.8f, 0.6f, 0, 0.8f, 0, 0, 2), new Forma(11.8f, 12.4f, 0.4f, 0, 0.5f, 0, 0, 3), new Forma(11.4f, 13.4f, 0.5f, 0, 0.6f, 0, 0, 4),
            new Forma(9.6f, 14.9f, 1.6f, 0, 1f, 5, 0, 0), new Forma(4.4f, 14, 1.3f, 0, 2f, 3, 1, 0), new Forma(4.2f, 14, 1.4f, 0, 1.4f, 4, 0, 0), new Forma(4f, 11.8f, 2.1f, 0, 0.8f, 3, 0, 0), new Forma(4.1f, 12.2f, 0.85f, 0.35f, 1.2f, 0, 0, 0), new Forma(4.6f, 12.4f, 0.4f, 0, 0.8f, 0, 0, 6)};
    /** Dano, cadência e alcance relativos de cada forma. */
    private static final float[][] FS = {{1, 1.6f, 0}, {0.62f, 2.8f, -0.4f}, {1.02f, 1.9f, 0.3f}, {0.8f, 2.2f, 0.4f}, {0.94f, 1.8f, 0.2f}, {1.06f, 1.6f, 0.1f}, {0.86f, 2f, -0.2f}, {1.5f, 1f, 0.7f}, {1.42f, 1.1f, 0.6f}, {1.2f, 1.35f, 0.4f}, {1.08f, 1.5f, 0}, {0.74f, 2.6f, 0.4f}, {0.84f, 2.2f, -0.2f}, {0.96f, 1.8f, 0}, {1f, 1.6f, 0.3f}, {1.22f, 1.3f, 0.4f}, {1.12f, 1.5f, 0}, {1.14f, 1.4f, 0}, {0.98f, 1.8f, 0.2f}, {1.3f, 1.2f, 0.9f}, {0.92f, 1.9f, 0.5f}, {1.16f, 1.2f, 1f}, {1.28f, 1.1f, 0.8f}, {1.65f, 0.85f, 0.1f}, {1.05f, 1.3f, 1.3f}, {1.1f, 1.4f, 0}, {1.04f, 1.6f, 0}, {1.18f, 1.3f, -0.2f}, {0.78f, 2.4f, -0.1f}, {0.7f, 2.7f, -0.3f}};
    static { for (int i = 0; i < FK.length; i++) FORMA.put(FK[i], FF[i]); }
    private static int fi(String k) { for (int i = 0; i < FK.length; i++) if (FK[i].equals(k)) return i; throw new IllegalArgumentException(k); }

    private static Item e(String key, String nome, final String forma, float dano, int dur, final int lam, final int gua, final int cabo, final int gema, final int brilho, int raro) {
        int f = fi(forma); Item it = Items.reg(new Item(key, nome)); final Forma q = FF[f];
        it.aba = 8; it.pilha = 1; it.ferramenta = Tool.ESPADA; it.eficiencia = 1.5f; it.empunha = true; it.durabilidade = dur; it.raridade = raro; it.dano = Math.round(dano * FS[f][0] * 10) / 10f; it.cadencia = FS[f][1]; it.alcance = FS[f][2]; it.cura = 10 + raro * 4;
        it.icone = Tiles.def("i_" + key, c -> Blade.espada(c, q, lam, gua, cabo, gema, brilho)); TODAS.add(it); return it;
    }

    /** Materiais de espada: chave, nome, dano, durabilidade, lâmina, guarda, cabo, ingrediente, raridade. */
    public static final Object[][] MATERIAIS = {
            {"madeira", "de Madeira", 4f, 60, 0xA07A4A, 0x7A5830, 0x6A4A28, "#tabuas", 0}, {"pedra", "de Pedra", 5f, 132, 0x9A9A9E, 0x6A6A6E, 0x6A4A28, "#pedregulho", 0}, {"silex", "de Sílex", 5.4f, 110, 0x4A4A52, 0x8A6438, 0x6A4A28, "silex", 0}, {"osso", "de Osso", 5.5f, 160, 0xE4DCC0, 0xB0A684, 0x5A3A24, "osso", 0},
            {"cobre", "de Cobre", 5.6f, 190, 0xDE7E52, 0x8A4A30, 0x6A4A28, "cobre_lingote", 0}, {"ouro", "de Ouro", 4.2f, 33, 0xFBD24A, 0xD89A20, 0x6A2A1A, "ouro_lingote", 0}, {"bronze", "de Bronze", 6f, 320, 0xD2914A, 0x7A4A1E, 0x4A2E1A, "bronze_lingote", 0}, {"ferro", "de Ferro", 6.1f, 250, 0xDCE0E6, 0x8A9098, 0x6A4A28, "ferro_lingote", 0},
            {"prata", "de Prata", 6.3f, 200, 0xE4EEF8, 0x7A8AB8, 0x2E3A5A, "prata_lingote", 1}, {"latao", "de Latão", 5.8f, 280, 0xE2B450, 0x8A6420, 0x5A3218, "latao_lingote", 0}, {"obsidiana", "de Obsidiana", 7.4f, 150, 0x3A2E50, 0x8A6AC0, 0x1A1424, "obsidiana", 1}, {"aco", "de Aço", 6.8f, 640, 0xA8B0BC, 0x4A505C, 0x2E2A2A, "aco_lingote", 1},
            {"ametista", "de Ametista", 6.6f, 420, 0xA45CE2, 0xD8C0F0, 0x3A2450, "ametista", 1}, {"topazio", "de Topázio", 6.9f, 460, 0xF6A426, 0xFFE0A0, 0x6A3A14, "topazio", 1}, {"diamante", "de Diamante", 7.1f, 1561, 0x5CE6E2, 0x2A8A98, 0x6A4A28, "diamante", 1}, {"esmeralda", "de Esmeralda", 7.2f, 1100, 0x2ED46E, 0xE8C84A, 0x1A4A2A, "esmeralda", 1},
            {"safira", "de Safira", 7.3f, 1400, 0x2F62EA, 0xC8D8F0, 0x1A2A5A, "safira", 1}, {"rubi", "de Rubi", 7.7f, 1300, 0xE22E50, 0xF0C060, 0x4A1420, "rubi", 1}, {"jade", "de Jade", 7f, 900, 0x4FAE7C, 0xE8D8A0, 0x1E4A34, "jade", 1}, {"platina", "de Platina", 7.9f, 1800, 0xA6D8DE, 0x5A7A88, 0x2A3A44, "platina_lingote", 2},
            {"titanio", "de Titânio", 8.1f, 2200, 0x8E98AE, 0x3A4258, 0x20242E, "titanio_lingote", 2}, {"cobalto", "de Cobalto", 8.3f, 1500, 0x2B58CE, 0xE0E8F8, 0x16244A, "cobalto_lingote", 2}, {"uranio", "de Urânio", 8f, 700, 0x74E44E, 0x3A4A2A, 0x20281A, "uranio_lingote", 2}, {"ignio", "de Ígnio", 8.6f, 1200, 0xFF8026, 0x5A1E10, 0x2A1210, "ignio_lingote", 2},
            {"mithril", "de Mithril", 9.2f, 2000, 0x86E2FC, 0xF0F4FA, 0x4A6A8A, "mithril_lingote", 2}, {"adamante", "de Adamante", 10.4f, 3200, 0xC63E6A, 0x4A1A2A, 0x1E1014, "adamante_lingote", 3}, {"abissalita", "de Abissalita", 10f, 2600, 0x5A4450, 0xF07A2A, 0x201418, "abissalita_lingote", 3}, {"vazium", "de Vázium", 10.2f, 2400, 0x9A5AF0, 0x2A1A44, 0x140E20, "vazium_lingote", 3},
            {"prisma", "de Prisma", 9.6f, 1900, 0xF4C8FF, 0x7AE0F0, 0x6A5A8A, "prisma", 3}, {"luminita", "de Luminita", 8.8f, 1000, 0xFFF2A6, 0xD8A83E, 0x6A5020, "luminita", 2}, {"cronita", "de Cronita", 9.8f, 2800, 0x5ED2C2, 0xD8A83E, 0x2A4A48, "cronita_lingote", 3}, {"esporita", "de Esporita", 9.1f, 1700, 0x7EFFB2, 0x5A2A8A, 0x2A1A3A, "esporita", 3},
            {"onirita", "de Onirita", 9.3f, 1600, 0xFF9EE2, 0xFFF4B0, 0x8A6AB0, "onirita", 3}, {"estelar", "Estelar", 13f, 5000, 0xC8D4FF, 0xFFE48A, 0x2A2E5A, "estelar_lingote", 4}};

    /** Estilos: chave, nome, forma, dano base, durabilidade, cores, material de fabricação. */
    public static final Object[][] ESTILOS = {
            {"adaga", "Adaga", "adaga", 6.4f, 380, 0xD8DCE4, 0x8A6438, 0x4A2E1A, "aco_lingote"}, {"katana", "Katana", "katana", 7.6f, 900, 0xE8ECF4, 0xD8A83E, 0x2A2A34, "aco_lingote"}, {"wakizashi", "Wakizashi", "wakizashi", 7.4f, 760, 0xE0E4EE, 0xB03A2E, 0x1E1E28, "aco_lingote"}, {"rapieira", "Rapieira", "rapieira", 7.8f, 700, 0xE4E8F0, 0xE8C050, 0x5A2A1A, "prata_lingote"},
            {"sabre", "Sabre", "sabre", 7.3f, 820, 0xC8D0DC, 0xE8C050, 0x3A2418, "aco_lingote"}, {"cimitarra", "Cimitarra", "cimitarra", 7.2f, 740, 0xE0D8C0, 0xE8B030, 0x7A2A1A, "bronze_lingote"}, {"gladio", "Gládio", "gladio", 7f, 680, 0xD0C8B8, 0xC89038, 0xE0D0A8, "bronze_lingote"}, {"montante", "Montante", "montante", 7.5f, 1200, 0xB8C0CC, 0x4A505C, 0x5A2E1E, "aco_lingote"},
            {"claymore", "Claymore", "claymore", 7.7f, 1250, 0xC4CCD8, 0x3A5A3A, 0x2E3A24, "aco_lingote"}, {"bastarda", "Espada Bastarda", "bastarda", 7.4f, 1100, 0xC0C6D0, 0x7A5A2A, 0x3A2A1A, "aco_lingote"}, {"falcata", "Falcata", "falcata", 7.1f, 720, 0xB8BCC4, 0xA87038, 0x6A4424, "ferro_lingote"}, {"florete", "Florete", "florete", 8f, 640, 0xF0F4FA, 0xC0C8D4, 0x2A2A3A, "platina_lingote"},
            {"kukri", "Kukri", "kukri", 7.6f, 780, 0xC8CCD4, 0x6A4424, 0x4A2E18, "aco_lingote"}, {"peixeira", "Peixeira", "facao", 6.9f, 620, 0xD8DCE0, 0x5A3A1E, 0x8A5A2E, "ferro_lingote"}, {"facao", "Facão de Mato", "falchion", 6.7f, 700, 0xB0B6BC, 0x2A2A2A, 0x1E1E1E, "ferro_lingote"}, {"espada_gancho", "Espada-Gancho", "gancho", 7.2f, 800, 0xC0C8D4, 0x8A2A2A, 0x5A1A1A, "aco_lingote"},
            {"flamberge", "Flamberge", "flamejante", 7.6f, 1000, 0xD0B8A8, 0xC05A20, 0x4A2014, "aco_lingote"}, {"khopesh", "Khopesh", "khopesh", 7.4f, 840, 0xE0C060, 0x2A6AA0, 0x1A3A5A, "ouro_lingote"}, {"falchion", "Falchion", "falchion", 7.3f, 860, 0xB4BCC8, 0x8A6A3A, 0x3A2A1E, "ferro_lingote"}, {"jian", "Jian", "jian", 7.5f, 900, 0xDCE8E8, 0x4FAE7C, 0x8A1E1E, "prata_lingote"},
            {"nodachi", "Nodachi", "nodachi", 7.7f, 1050, 0xE4E8F2, 0x8A2AA0, 0x2A1A3A, "aco_lingote"}, {"estoque", "Estoque", "estoque", 7.5f, 880, 0xC8CED8, 0x6A7080, 0x4A3A2A, "aco_lingote"}, {"tridente", "Tridente", "tridente", 7.8f, 960, 0x4AB0B8, 0x2A7A88, 0x3A6A78, "cobre_lingote"}, {"foice_guerra", "Foice de Guerra", "foice_guerra", 7.9f, 940, 0xA0A8B4, 0x4A3A2A, 0x3A2A1A, "aco_lingote"},
            {"machado_duplo", "Labrys", "machado_duplo", 7.6f, 1150, 0xB8BEC8, 0x8A6438, 0x5A3A1E, "ferro_lingote"}, {"lanca", "Lança", "lanca", 7.2f, 700, 0xD0D6DE, 0x8A6438, 0x7A5830, "ferro_lingote"}, {"serrote", "Espada-Serra", "serrote", 7.7f, 820, 0xC8C4B8, 0x7A3A1E, 0x4A2418, "ferro_lingote"}, {"folha_elfica", "Folha Élfica", "folha", 7.9f, 930, 0xB8E8C8, 0xE8D070, 0x3A6A3A, "mithril_lingote"},
            {"cutelo", "Cutelo", "cutelo", 7.1f, 640, 0xC8CCD0, 0x6A4424, 0x4A2E18, "ferro_lingote"}, {"sai", "Sai", "sai", 7.8f, 720, 0xD8DEE8, 0xA8B0BC, 0x8A1E2A, "aco_lingote"}, {"macuahuitl", "Macuahuitl", "serrote", 7.5f, 420, 0x3A2E50, 0x9A6A38, 0x6A4424, "obsidiana"}, {"zweihander", "Zweihänder", "montante", 8f, 1400, 0xD0D8E4, 0xC8A040, 0x3A3A4A, "titanio_lingote"}};

    private static Item l(String key, String nome, String forma, float dano, int dur, int lam, int gua, int cabo, int gema, int bri, String dica, Item.Efeito ef) { Item i = e(key, nome, forma, dano, dur, lam, gua, cabo, gema, bri, 4); i.efeito = ef; i.dica = dica; i.cura = 25; LENDARIAS.add(i); return i; }

    static void init() {
        for (Object[] m : MATERIAIS) { Item i = e("espada_" + m[0], "Espada " + m[1], "espada", (Float) m[2], (Integer) m[3], (Integer) m[4], (Integer) m[5], (Integer) m[6], -1, m[0].equals("estelar") ? 0xFFFFFF : -1, (Integer) m[8]); i.reparo = (String) m[7]; if (m[0].equals("madeira")) i.combustivel = 200; }
        Items.get("espada_ignio").efeito = queima(4); Items.get("espada_ignio").dica = "Incendeia o alvo";
        Items.get("espada_prata").efeito = (w, a, p, s, d) -> { if (mortoVivo(a)) a.ferir(4, null, "magia"); }; Items.get("espada_prata").dica = "Forte contra mortos-vivos";
        Items.get("espada_uranio").efeito = (w, a, p, s, d) -> a.efeito(Fx.DEFINHAR, 80, 0); Items.get("espada_uranio").dica = "Radiação: o alvo definha";
        Items.get("espada_esporita").efeito = (w, a, p, s, d) -> a.efeito(Fx.VENENO, 100, 1); Items.get("espada_esporita").dica = "Envenena o alvo";
        Items.get("espada_vazium").efeito = (w, a, p, s, d) -> { if (w.rng.chance(0.25f)) teleporta(w, a, 6); }; Items.get("espada_vazium").dica = "Às vezes teleporta o alvo";
        Items.get("espada_luminita").efeito = (w, a, p, s, d) -> a.efeito(Fx.BRILHO, 200, 0); Items.get("espada_luminita").dica = "O alvo fica brilhando";
        Items.get("espada_cronita").efeito = (w, a, p, s, d) -> a.efeito(Fx.LENTIDAO, 80, 2); Items.get("espada_cronita").dica = "Desacelera o tempo do alvo";
        Items.get("espada_estelar").efeito = (w, a, p, s, d) -> { w.danoArea(p, a.x, a.y + 1, a.z, 3, d * 0.4f, "magia"); w.fx(Fxs.BRILHO, a.x, a.y + 1, a.z, 20, 1, 0.1f, 0xFFF0B0); }; Items.get("espada_estelar").dica = "Explode em luz estelar";
        for (Object[] m : ESTILOS) e((String) m[0], (String) m[1], (String) m[2], (Float) m[3], (Integer) m[4], (Integer) m[5], (Integer) m[6], (Integer) m[7], -1, -1, 1).reparo = (String) m[8];
        Items.get("sabre").efeito = (w, a, p, s, d) -> { if (p.montaria != null) a.ferir(d * 0.5f, null, "magia"); }; Items.get("sabre").dica = "Mais forte quando montado";
        Items.get("adaga").efeito = costas(2.2f); Items.get("adaga").dica = "Golpe pelas costas causa dano extra"; Items.get("flamberge").efeito = (w, a, p, s, d) -> a.efeito(Fx.DEFINHAR, 60, 0);

        // lendárias: vêm de chefes, tesouros e do Altar de Infusão
        l("excalibur", "Excalibur", "bastarda", 12, 4000, 0xF0F4FF, 0xF0C840, 0x2A4AA0, 0x4AA0FF, 0xFFFFFF, "Luz sagrada fere todos os monstros em volta", (w, a, p, s, d) -> w.danoArea(p, a.x, a.y, a.z, 3.5, 4, "magia"));
        l("durandal", "Durandal", "espada", 12.5f, 9999, 0xE8E0D0, 0xD8A030, 0x7A1E1E, 0xE03030, -1, "Praticamente indestrutível", null);
        l("cola_brada", "Tizona", "espada", 11.8f, 3000, 0xE0E6F0, 0xC8A040, 0x3A1A10, 0xF08030, 0xFFB050, "Queima inimigos com chama eterna", queima(10));
        l("espada_boitata", "Presa do Boitatá", "flamejante", 11.4f, 2600, 0xFF9A2E, 0x2A8A3A, 0x1E4A24, 0xFFF08A, 0xFFF0A0, "Serpente de fogo: incêndio em área", (w, a, p, s, d) -> { for (Entity o : w.perto(a.x, a.y, a.z, 4, p)) o.fogo = Math.max(o.fogo, 120); w.fx(Fxs.CHAMA, a.x, a.y + 1, a.z, 30, 1.4f, 0.06f, 0); });
        l("lamina_saci", "Redemoinho do Saci", "cimitarra", 9.8f, 2200, 0xE84A3A, 0x2A2A2A, 0x5A1A14, 0xFFFFFF, -1, "Lança o alvo para o alto num redemoinho", (w, a, p, s, d) -> { a.vy = 0.95; w.fx(Fxs.POEIRA, a.x, a.y, a.z, 30, 0.8f, 0.12f, 0xD8C8A0); w.som(Som.VENTO, a.x, a.y, a.z, 1, 1.4f); });
        l("espinho_curupira", "Espinho do Curupira", "folha", 10.6f, 2400, 0x5AC83A, 0xE86A1A, 0x6A3A1A, 0xFFD040, -1, "Raízes prendem o alvo", (w, a, p, s, d) -> { a.efeito(Fx.LENTIDAO, 100, 5); a.efeito(Fx.VENENO, 60, 0); });
        l("canto_iara", "Canto da Iara", "tridente", 11, 2500, 0x3AC8D8, 0xF0E0A0, 0x1A5A7A, 0xFF8AC0, 0xA0F8FF, "Dobra de força na água; atordoa", (w, a, p, s, d) -> { if (p.naAgua || w.chuva > 0.3f) a.ferir(d, null, "magia"); if (w.rng.chance(0.2f)) a.efeito(Fx.ATORDOADO, 30, 0); });
        l("garra_mapinguari", "Garra do Mapinguari", "falcata", 13.5f, 2600, 0x8A3A2A, 0x3A2414, 0x2A1A10, 0xFFE070, -1, "Força bruta: arremessa longe", (w, a, p, s, d) -> a.empurrar(a.x - p.x, a.z - p.z, 1.6f));
        l("lua_lobisomem", "Lua do Lobisomem", "sabre", 10.8f, 2300, 0xC8D0E8, 0x4A4A5A, 0x2A2A34, 0xF0F0C0, 0xF8F8E0, "À noite rouba vida e fica mais forte", (w, a, p, s, d) -> { if (!w.dia()) { a.ferir(d * 0.45f, null, "magia"); p.curar(d * 0.2f); } });
        l("cuca_vem", "Pesadelo da Cuca", "foice_guerra", 11.2f, 2200, 0x4A8A3A, 0xE8C84A, 0x3A1E4A, 0xD040E0, 0xC0FF60, "Magia: cega, enfraquece e envenena", (w, a, p, s, d) -> { a.efeito(Fx.CEGUEIRA, 80, 0); a.efeito(Fx.FRAQUEZA, 120, 1); a.efeito(Fx.VENENO, 80, 1); });
        l("caveira_rei", "Regente dos Ossos", "claymore", 12.4f, 2800, 0xE8E0C8, 0x3A3440, 0x1A1620, 0x60F0A0, 0x80FFC0, "Alvos vencidos viram ossos; dano a vivos", (w, a, p, s, d) -> { a.efeito(Fx.DEFINHAR, 100, 1); if (a.vida <= 0) w.soltar(ItemStack.of("osso", 3), a.x, a.y, a.z); });
        l("vampira", "Sede Rubra", "rapieira", 10.2f, 2000, 0xB01030, 0x2A0A10, 0x1A060A, 0xFF4060, 0xFF8090, "Cura metade do dano causado", (w, a, p, s, d) -> { p.curar(d * 0.5f); w.fx(Fxs.SANGUE, a.x, a.y + 1, a.z, 12, 0.4f, 0.05f, 0); });
        l("inverno", "Inverno Eterno", "espada", 10.9f, 2400, 0xB0E8FF, 0x6AA0D8, 0x2A4A7A, 0xFFFFFF, 0xFFFFFF, "Congela o alvo", (w, a, p, s, d) -> { a.efeito(Fx.GELO, 140, 1); a.efeito(Fx.LENTIDAO, 140, 3); w.fx(Fxs.NEVE, a.x, a.y + 1, a.z, 24, 0.7f, 0.04f, 0); });
        l("tupa", "Ira de Tupã", "jian", 11.6f, 2500, 0xFFF48A, 0x4A6AE0, 0x1E2A5A, 0xFFFFFF, 0xFFFFFF, "Chama relâmpagos sobre o alvo", (w, a, p, s, d) -> { if (w.rng.chance(0.35f)) w.relampago(a.x, a.y, a.z, false); else a.efeito(Fx.CHOQUE, 60, 1); });
        l("dragao_vazio", "Sopro do Vazio", "nodachi", 14.2f, 3400, 0x7A3AD0, 0x1A1024, 0x0E0A16, 0xFF60F0, 0xF0B0FF, "Abre um rasgo que atrai inimigos", (w, a, p, s, d) -> { for (Entity o : w.perto(a.x, a.y, a.z, 7, p)) if (o instanceof Living && o != a) { double q = Math.max(1, Math.sqrt(o.dist2(a))); o.vx += (a.x - o.x) / q * 0.6; o.vy += 0.15; o.vz += (a.z - o.z) / q * 0.6; } w.fx(Fxs.PORTAL, a.x, a.y + 1, a.z, 40, 1.2f, 0.1f, 0); });
        l("abismo", "Lâmina do Abismo", "montante", 13.8f, 3200, 0x3A1418, 0xFF6A1A, 0x1A0A0C, 0xFFC040, 0xFF8A2A, "Explosões de magma", (w, a, p, s, d) -> { w.danoArea(p, a.x, a.y, a.z, 3, 6, "fogo"); w.fx(Fxs.EXPLOSAO, a.x, a.y + 0.7, a.z, 2, 0.4f, 0, 0); a.fogo = 160; });
        l("prisma_rainha", "Refração Real", "florete", 11.9f, 2600, 0xFFFFFF, 0xF0A0F0, 0x6AC0E0, 0xFFF080, 0xFFC0FF, "Golpes se refratam para até 4 inimigos", (w, a, p, s, d) -> { int k = 0; for (Entity o : w.perto(a.x, a.y, a.z, 8, p)) if (o != a && o instanceof Living && k++ < 4) { o.ferir(d * 0.5f, p, "magia"); w.fx(Fxs.LASER, a.x, a.y + 1, a.z, 1, (float) (o.x - a.x), (float) (o.y - a.y), 0); } });
        l("relojoeiro", "Ponteiro do Relojoeiro", "estoque", 11.3f, 2700, 0xE8C060, 0x5ED2C2, 0x3A2A14, 0xFFFFFF, 0xC0FFF4, "Para o tempo do alvo; acelera você", (w, a, p, s, d) -> { if (w.rng.chance(0.3f)) a.efeito(Fx.ATORDOADO, 50, 0); p.efeito(Fx.VELOCIDADE, 80, 1); p.efeito(Fx.PRESSA, 80, 1); });
        l("mae_fungo", "Micorriza", "serrote", 10.7f, 2300, 0x7EFFB2, 0x6A2AA0, 0x2A1A3A, 0xFFF0C0, 0xD0FFE8, "Esporos contagiam quem está perto", (w, a, p, s, d) -> { for (Entity o : w.perto(a.x, a.y, a.z, 5, p)) if (o instanceof Living) ((Living) o).efeito(Fx.VENENO, 120, 2); w.fx(Fxs.ESPORO, a.x, a.y + 1, a.z, 40, 2, 0.03f, 0); });
        l("sonho_lucido", "Sonho Lúcido", "sai", 9.9f, 2100, 0xFFB0E8, 0xFFF4B0, 0xA08AE0, 0xFFFFFF, 0xFFFFFF, "O alvo adormece e flutua", (w, a, p, s, d) -> { a.efeito(Fx.LEVITAR, 40, 1); a.efeito(Fx.FRAQUEZA, 100, 2); });
        l("gravidade", "Peso do Mundo", "machado_duplo", 13, 2800, 0x5A5A6A, 0x8A7AE0, 0x2A2A34, 0xB0A0FF, -1, "Esmaga: dano extra por queda sua", (w, a, p, s, d) -> { if (p.queda > 1.5) { float q = (float) Math.min(30, p.queda * 3); a.ferir(q, null, "magia"); w.danoArea(p, a.x, a.y, a.z, 3 + q / 10, q / 2, "magia"); w.fx(Fxs.ONDA, a.x, a.y + 0.2, a.z, 1, 3, 0, 0xB0A0FF); p.queda = 0; } });
        l("sombra", "Fio da Sombra", "wakizashi", 10.4f, 2100, 0x2A2A34, 0x5A4A7A, 0x14141A, 0xA060F0, 0x8A6AD0, "Pelas costas: dano triplo", costas(3f));
        l("mestre_sol", "Aurora", "folha", 11.7f, 2600, 0xFFD870, 0xFF8A3A, 0x7A2A14, 0xFFFFFF, 0xFFFFFF, "Mais forte ao sol; ilumina o alvo", (w, a, p, s, d) -> { if (w.dia() && w.veCeu(a.bx(), a.by() + 1, a.bz())) { a.ferir(d * 0.5f, null, "magia"); a.fogo = 80; } a.efeito(Fx.BRILHO, 200, 0); });
        l("mare", "Maré Alta", "khopesh", 10.3f, 2200, 0x3A8AE0, 0xE8E0C0, 0x1A3A6A, 0xA0F0FF, 0xC0F0FF, "Uma onda empurra todos à frente", (w, a, p, s, d) -> { for (Entity o : w.perto(a.x, a.y, a.z, 4, p)) if (o instanceof Living) ((Living) o).empurrar(o.x - p.x, o.z - p.z, 1.1f); w.fx(Fxs.RESPINGO, a.x, a.y + 0.6, a.z, 40, 1.5f, 0.2f, 0); });
        l("ladra", "Mão Leve", "adaga", 11.8f, 1800, 0xE8D8A0, 0xC03A5A, 0x3A1A2A, 0xF0C040, -1, "Rouba moedas e itens dos inimigos", (w, a, p, s, d) -> { if (w.rng.chance(0.2f)) w.soltar(ItemStack.of("moeda", 1 + w.rng.nextInt(3)), a.x, a.y + 1, a.z); });
        l("sabia", "Biblioteca Viva", "espada", 9.6f, 2400, 0x9ADCE8, 0xB8860B, 0x4A3020, 0x7CFC00, 0xE8FFE0, "Cada golpe rende experiência", (w, a, p, s, d) -> w.xp(a.x, a.y + 1, a.z, 1 + w.rng.nextInt(3)));
        l("furacao", "Furacão", "cimitarra", 10.5f, 2300, 0xD8F0E8, 0x7AB0A0, 0x3A5A54, 0xFFFFFF, 0xF0FFFA, "Gira e corta todos em volta", (w, a, p, s, d) -> { w.danoArea(p, p.x, p.y, p.z, 4.2, d * 0.8f, "jogador"); w.fx(Fxs.ONDA, p.x, p.y + 0.9, p.z, 1, 4, 0, 0xE0FFF4); });
        l("tita", "Quebra-Titãs", "montante", 12.2f, 3600, 0xA8A8B4, 0xD04A2A, 0x3A2A2A, 0xFFB040, -1, "Causa 6% da vida máxima do alvo", (w, a, p, s, d) -> a.ferir(Math.min(60, a.vidaMax * 0.06f), null, "magia"));
        l("fenix", "Pena da Fênix", "sabre", 10.9f, 2400, 0xFFB03A, 0xE8402A, 0x8A2A14, 0xFFF4B0, 0xFFF4B0, "Com pouca vida, cura e incendeia", (w, a, p, s, d) -> { a.fogo = 100; if (p.vida < p.vidaMax * 0.35f) p.curar(3); });
        l("carrasco", "O Carrasco", "cutelo", 13.1f, 2500, 0x6A7078, 0x2A2A2A, 0x5A1A1A, 0xE03030, -1, "Executa alvos com menos de 20% de vida", (w, a, p, s, d) -> { if (a.vida > 0 && a.vida < a.vidaMax * 0.2f && a.vidaMax < 200) a.ferir(a.vidaMax, null, "magia"); });
        l("ancestral", "Voz dos Ancestrais", "serrote", 11.1f, 2600, 0x4A3A6A, 0xE8C060, 0x8A5A2A, 0x40E0C0, 0x90FFE8, "Espíritos atacam junto com você", (w, a, p, s, d) -> { a.ferir(4, null, "magia"); w.fx(Fxs.ALMA, a.x, a.y + 1, a.z, 14, 0.8f, 0.05f, 0); });
        l("cometa", "Cauda do Cometa", "katana", 12.6f, 2800, 0x8AB8FF, 0xFFFFFF, 0x2A2A5A, 0xFFF080, 0xFFFFFF, "Você avança atravessando o inimigo", (w, a, p, s, d) -> { p.vx += Mth.sin(p.yaw * Mth.RAD) * 0.9; p.vz -= Mth.cos(p.yaw * Mth.RAD) * 0.9; w.velocidadeMudou(p); w.fx(Fxs.BRILHO, p.x, p.y + 1, p.z, 24, 0.6f, 0.05f, 0xB0D0FF); });
        l("eletrica", "Lâmina de Plasma", "estoque", 12.8f, 3000, 0x40F0FF, 0x5A6470, 0x2A2E36, 0xFFFFFF, 0xF0FFFF, "Tecnologia: choque em cadeia", (w, a, p, s, d) -> { a.efeito(Fx.CHOQUE, 80, 1); int k = 0; for (Entity o : w.perto(a.x, a.y, a.z, 6, p)) if (o != a && o instanceof Living && k++ < 3) { ((Living) o).efeito(Fx.CHOQUE, 60, 0); w.fx(Fxs.RAIO, a.x, a.y + 1, a.z, 1, (float) (o.x - a.x), (float) (o.y - a.y), Float.floatToIntBits((float) (o.z - a.z))); } });
        l("capivara", "Paz da Capivara", "folha", 6.6f, 5000, 0x9A6A3E, 0x5AA048, 0x6A4426, 0xFFE8A0, -1, "Ninguém briga perto dela: acalma e cura a todos", (w, a, p, s, d) -> { for (Entity o : w.perto(a.x, a.y, a.z, 6, null)) if (o instanceof Living) { ((Living) o).curar(1); if (o instanceof com.triolevelup.sementerra.entity.Mob) ((com.triolevelup.sementerra.entity.Mob) o).acalmar(); } w.fx(Fxs.CORACAO, a.x, a.y + 1.4, a.z, 8, 1, 0.03f, 0); });

        Item se = Items.reg(new Semente()); se.aba = 8; se.pilha = 1; se.ferramenta = Tool.ESPADA; se.empunha = true; se.durabilidade = 1500; se.raridade = 4; se.dano = 9; se.cadencia = 1.6f; se.icone = Tiles.def("i_espada_semente", c -> Blade.espada(c, FF[0], 0x7CF0A0, 0xE8C84A, 0x4A3020, 0xFFFFFF, 0xFFFFFF)); TODAS.add(se);
    }

    // ------------------------------------------------------------------ efeitos comuns
    static Item.Efeito queima(final int seg) { return (w, a, p, s, d) -> a.fogo = Math.max(a.fogo, seg * 20); }
    static Item.Efeito costas(final float mult) { return (w, a, p, s, d) -> { float an = Math.abs(Mth.wrap(a.yaw - p.yaw)); if (an < 60) { a.ferir(d * (mult - 1), null, "magia"); w.fx(Fxs.CRITICO, a.x, a.y + 1, a.z, 14, 0.4f, 0.1f, 0); } }; }
    static boolean mortoVivo(Living a) { return a instanceof com.triolevelup.sementerra.entity.Mob && ((com.triolevelup.sementerra.entity.Mob) a).esp.mortoVivo; }
    public static void teleporta(World w, Living a, int r) {
        for (int i = 0; i < 24; i++) { double X = a.x + w.rng.range(-r, r) + 0.5, Z = a.z + w.rng.range(-r, r) + 0.5; int Y = a.by() + w.rng.range(-3, 3); if (!w.bloco(Mth.floor(X), Y - 1, Mth.floor(Z)).solido || !w.livre(X - a.larg / 2, Y, Z - a.larg / 2, X + a.larg / 2, Y + a.alt, Z + a.larg / 2)) continue; w.fx(Fxs.PORTAL, a.x, a.y + 1, a.z, 20, 0.5f, 0.05f, 0); w.teleportar(a, X, Y, Z); w.som(Som.TELEPORTE, X, Y, Z, 1, 1); return; }
    }

    // ------------------------------------------------------------------ Espadas-Semente
    private static final String[] PRE = {"Fúria", "Sussurro", "Presa", "Aurora", "Eco", "Trovão", "Lágrima", "Sina", "Brasa", "Névoa", "Raiz", "Coroa", "Fenda", "Lua", "Garra", "Véu", "Alma", "Chama", "Geada", "Voz"}, POS = {"do Vento", "da Seca", "do Norte", "das Marés", "do Caos", "Perdida", "do Rei Sem Nome", "da Mata", "do Sertão", "Eterna", "do Abismo", "das Estrelas", "do Trovador", "de Vidro", "da Meia-Noite", "do Gigante", "dos Sonhos", "da Serpente", "do Eclipse", "Faminta"};
    private static final String[] PODER = {"fogo", "gelo", "veneno", "vampirismo", "raio", "peso", "medo", "sorte", "vento", "definhar"};
    private static final String[] PDICA = {"Incendeia", "Congela", "Envenena", "Rouba vida", "Eletrocuta", "Arremessa longe", "Enfraquece", "Rende experiência", "Joga para o alto", "Faz definhar"};

    /** Espada única definida por uma semente. */
    public static final class Semente extends Item {
        Semente() { super("espada_semente", "Espada-Semente"); efeito = (w, a, p, s, d) -> poder(w, a, p, s, d); }
        static long sd(ItemStack s) { return s.tag == null ? 0 : s.tag.l("seed"); }
        private Rng r(ItemStack s) { return new Rng(Rng.hash(sd(s), 0xE59ADAL)); }
        private int forma(ItemStack s) { return (int) ((Rng.hash(sd(s), 77) >>> 1) % FF.length); }
        @Override public String nome(ItemStack s) { if (s.tag == null) return nome; if (s.tag.has("nome")) return s.tag.s("nome"); Rng r = r(s); return r.pick(PRE) + " " + r.pick(POS); }
        @Override public float dano(ItemStack s) { return s.tag == null ? dano : Math.round((7 + (Rng.hash(sd(s), 5) >>> 1) % 90 / 10f) * FS[forma(s)][0] * 10) / 10f; }
        @Override public int durabilidade(ItemStack s) { return s.tag == null ? durabilidade : 800 + (int) ((Rng.hash(sd(s), 6) >>> 1) % 3000); }
        static int poderDe(ItemStack s) { return (int) ((Rng.hash(sd(s), 9) >>> 1) % PODER.length); }
        @Override public void descrever(ItemStack s, List<String> o) { if (s.tag == null) { o.add("Cada semente gera uma espada diferente"); return; } o.add(PDICA[poderDe(s)] + " o alvo"); o.add("Semente " + sd(s)); }
        private void poder(World w, Living a, Living p, ItemStack s, float d) {
            if (s == null || s.tag == null) return;
            switch (poderDe(s)) {
                case 0: a.fogo = 120; break; case 1: a.efeito(Fx.GELO, 100, 0); a.efeito(Fx.LENTIDAO, 100, 2); break; case 2: a.efeito(Fx.VENENO, 120, 1); break; case 3: p.curar(d * 0.3f); break; case 4: a.efeito(Fx.CHOQUE, 60, 1); break;
                case 5: a.empurrar(a.x - p.x, a.z - p.z, 1.3f); break; case 6: a.efeito(Fx.FRAQUEZA, 140, 1); break; case 7: w.xp(a.x, a.y + 1, a.z, 1 + w.rng.nextInt(2)); break; case 8: a.vy = 0.8; break; default: a.efeito(Fx.DEFINHAR, 80, 1);
            }
        }
        @Override public int icone(ItemStack s) {
            if (s.tag == null) return icone;
            final long sd = sd(s); final Forma f = FF[forma(s)];
            return Dyn.tile("es" + sd, c -> { Rng r = new Rng(sd ^ 0xC0105L); float h = r.nextFloat(); int bri = r.chance(0.45f) ? Mth.hsv(h + 0.08f, 0.25f, 1) : -1; Blade.espada(c, f, Mth.hsv(h, 0.25f + r.nextFloat() * 0.6f, 0.95f), Mth.hsv(h + 0.35f + r.nextFloat() * 0.3f, 0.6f, 0.8f), Mth.hsv(h + 0.5f, 0.4f, 0.35f), Mth.hsv(r.nextFloat(), 0.7f, 1), bri); });
        }
    }
    public static ItemStack semente(long sd) { ItemStack s = ItemStack.of("espada_semente"); s.tag().put("seed", sd); return s; }
}
