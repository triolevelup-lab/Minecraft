package com.triolevelup.sementerra.model;

/** Descrição compacta do corpo de uma criatura (medidas em pixels: 16 = 1 bloco). Um Modelo 3D animado é montado a partir dela. */
public final class Corpo {
    /** Planos de corpo. */
    public static final int QUAD = 0, BIPE = 1, AVE = 2, PEIXE = 3, COBRA = 4, INSETO = 5, GOSMA = 6, FLUTUA = 7, POLVO = 8, DRAGAO = 9, HUMANO = 10, GOLEM = 11, MORCEGO = 12, RASTEIRO = 13, OLHO = 14, REDEMOINHO = 15;
    public static final String[] PLANO = {"quadrúpede", "bípede", "ave", "peixe", "serpente", "artrópode", "gosma", "espectro", "polvo", "dragão", "humanoide", "gigante", "morcego", "rastejante", "olho voador", "redemoinho"};
    // desenhos da pele (ver Peles)
    public static final int LISO = 0, PELO = 1, MANCHAS = 2, LISTRAS = 3, FAIXAS = 4, ESCAMAS = 5, ROSETAS = 6, BARRIGA = 7, DEGRADE = 8, PENAS = 9, PEDRA = 10, METAL = 11, MADEIRA = 12, CRISTAL = 13, LIMO = 14, OSSO = 15, TRAPOS = 16, CIRCUITO = 17,
            ESTRELAS = 18, VEIAS = 19, XADREZ = 20, MALHADO = 21, ZIGUEZAGUE = 22, ESPIRAL = 23, PINTAS = 24, CHAMAS = 25, BANDAS = 26, TECIDO = 27, CASCO = 28, FOLHAS = 29, LA = 30, SOLIDO = 31;
    // orelhas: 0 nada 1 redonda 2 pontuda 3 comprida 4 caída 5 grande (elefante) 6 penacho
    // chifres: 0 nada 1 dois retos 2 curvos 3 galhada 4 único 5 crista 6 coroa 7 juba 8 antenas 9 topete de chamas 10 chapéu 11 gorro
    // cauda: 0 nada 1 curta 2 longa fina 3 peluda 4 barbatana 5 ferrão 6 grossa segmentada 7 leque 8 chama 9 anelada (quati)
    // asas: 0 nada 1 pena 2 couro 3 inseto 4 folha/energia
    // dorso: 0 nada 1 espinhos 2 casco 3 corcova 4 barbatana 5 cogumelos 6 cristais 7 lã 8 velas/caldeira 9 placas 10 sela 11 abóbora/bloco
    // boca: 0 nada 1 bico 2 presas 3 focinho com nariz 4 dentes 5 bico longo 6 mandíbulas 7 barba 8 tromba
    public int plano = QUAD, pn = 4, orelha, chifre, cauda, asa, dorso, boca, olhos = 2, pad = PELO, padB = -1;
    /** Corpo: largura, altura, comprimento. */
    public float cl = 8, ca = 8, cc = 14;
    /** Pernas: largura e comprimento; pescoço: comprimento e inclinação (graus); cabeça; focinho. */
    public float pl = 4, pc = 6, nc, na = 45, kl = 6, ka = 6, kc = 6, fl, fa, fc;
    /** Comprimento da cauda, tamanho das asas, dos chifres e do dorso. */
    public float ct = 6, at = 8, ht = 4, dt = 4;
    public int corA = 0x9A6A3E, corB = 0xD8B88A, corC = 0x3A2A1E, corO = 0x14141A;
    public float escala = 1, brilho; public boolean olhoBrilha;
    /** Humanoides: braços erguidos (zumbi), magros (esqueleto), item na mão. */
    public int bracos; public String mao; public long visual;

    public Corpo copia() { Corpo c = new Corpo(); c.plano = plano; c.pn = pn; c.orelha = orelha; c.chifre = chifre; c.cauda = cauda; c.asa = asa; c.dorso = dorso; c.boca = boca; c.olhos = olhos; c.pad = pad; c.padB = padB; c.cl = cl; c.ca = ca; c.cc = cc; c.pl = pl; c.pc = pc; c.nc = nc; c.na = na; c.kl = kl; c.ka = ka; c.kc = kc; c.fl = fl; c.fa = fa; c.fc = fc; c.ct = ct; c.at = at; c.ht = ht; c.dt = dt; c.corA = corA; c.corB = corB; c.corC = corC; c.corO = corO; c.escala = escala; c.brilho = brilho; c.olhoBrilha = olhoBrilha; c.bracos = bracos; c.mao = mao; c.visual = visual; return c; }

    /** Largura e altura de colisão aproximadas, em blocos. */
    public float larg() { float l; switch (plano) { case INSETO: l = Math.max(cl, cc * 0.7f) + pc * 0.7f; break; case HUMANO: l = 9.6f; break; case AVE: case MORCEGO: l = Math.max(cl, cc * 0.7f); break; case COBRA: l = cl * 1.6f; break; case DRAGAO: l = cl * 1.6f; break; case GOSMA: case OLHO: case FLUTUA: case POLVO: l = Math.max(cl, cc); break; case GOLEM: l = cl * 1.05f; break; case PEIXE: l = Math.max(cl, cc * 0.5f); break; default: l = Math.max(cl, Math.min(cc * 0.75f, cl * 1.7f)); } return l / 16f * escala; }
    public float alt() {
        float a; switch (plano) { case HUMANO: a = 29; break; case BIPE: case GOLEM: a = pc + ca + ka * 0.9f; break; case AVE: a = pc + ca + nc * 0.8f + ka * 0.6f; break; case PEIXE: a = ca; break; case COBRA: a = cl * 1.1f + nc; break; case INSETO: a = ca + pc * 0.5f; break; case FLUTUA: a = ca + pc * 0.6f + ka * 0.7f; break; case POLVO: a = ca + pc * 0.5f; break; case MORCEGO: a = ca + ka * 0.6f; break; case GOSMA: case OLHO: a = ca; break; case RASTEIRO: a = pc + ca; break; case REDEMOINHO: a = 30; break; default: a = pc + ca + Math.max(0, nc * (float) Math.sin(Math.toRadians(na)) + ka * 0.5f); }
        return Math.max(3, a) / 16f * escala;
    }
}
