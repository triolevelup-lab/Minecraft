package com.triolevelup.sementerra.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.triolevelup.sementerra.Opcoes;
import com.triolevelup.sementerra.client.Eu;
import com.triolevelup.sementerra.item.Enc;
import com.triolevelup.sementerra.item.Item;
import com.triolevelup.sementerra.item.ItemStack;
import com.triolevelup.sementerra.menu.Menu;
import com.triolevelup.sementerra.menu.MenuInv;
import com.triolevelup.sementerra.menu.MenuTroca;
import com.triolevelup.sementerra.menu.Peca;
import com.triolevelup.sementerra.menu.Slot;
import com.triolevelup.sementerra.model.Anima;
import com.triolevelup.sementerra.util.Mth;
import java.util.List;

/** Inventário, baús, máquinas: desenha qualquer Menu e manda os cliques para o mundo. */
public class TelaMenu extends Tela {
    protected final Menu m; protected float ox, oy; private int sobre = -1, ult = -1, pintou = -1; private double ultT; private int aperto = -1; private double apertoT; private float apX, apY; private boolean longo, pegouAgora; private PainelReceitas rec; protected ItemStack dica; private final String[] campo = new String[8]; private boolean focou; private final Anima.Ficha ficha = new Anima.Ficha();
    public static TelaMenu para(Menu m, Eu eu) { if (m instanceof MenuTroca) return new TelaTroca((MenuTroca) m); if (m instanceof MenuInv && eu.criativo() && "mao".equals(m.estacao)) return new TelaCriativo(m); return new TelaMenu(m); }
    public TelaMenu(Menu m) { this.m = m; }
    @Override public float alturaMin() { return m.alt + 8; } @Override public float larguraMin() { return m.estacao != null && !(this instanceof TelaCriativo) ? Math.max(316, m.larg + 136) : Math.max(300, m.larg + 8); }
    @Override public void abriu() { if (m.estacao != null) { rec = new PainelReceitas(j, m.estacao, m instanceof MenuInv ? ((MenuInv) m).grade : null); if (rec.vazio()) rec = null; } }
    @Override public void voltar() { j.cli.fecharMenu(); j.fechar(this); }
    @Override public void tick() { if (j.cli.eu.menu != m) j.fechar(this); }

    private boolean shift() { return j.ui.rapido || Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT); }

    @Override public void desenhar(Ui u) {
        Pincel p = u.p; dica = null; float rw = 0; if (rec != null) rw = Math.min(156, p.W - m.larg - 16); float tot = m.larg + (rw > 0 ? rw + 6 : 0); ox = (int) ((p.W - tot) / 2 + (rw > 0 ? rw + 6 : 0)); oy = (int) ((p.H - m.alt) / 2);
        if (rec != null) { float h = Math.max(m.alt, Math.min(p.H - 10, 190)); rec.desenhar(u, ox - rw - 6, (int) ((p.H - h) / 2), rw, h, j.cli.eu); if (rec.sobre != null) dica = rec.sobre; }
        p.painel(ox, oy, m.larg, m.alt); fundo(u); boolean bolsa = m instanceof MenuInv && ((MenuInv) m).grade.size() == 4; if (!bolsa) p.texto(Fonte.corta(m.titulo, m.larg - 30), ox + 8, oy + 6, Pincel.TXT); if (m.iniJog >= 0 && m.alt > 120 && !bolsa && rotulo()) p.seco("Mochila", ox + m.slots.get(m.iniJog).x, oy + m.slots.get(m.iniJog).y - 11, Pincel.SUAVE);
        fechar(u); extra(u); for (Peca q : m.pecas) peca(u, q); trocarCampo(u); slots(u); fimSlots(u);
    }
    /** O "x" de fechar. No celular ele é grande e fica do lado de fora da janela, onde o polegar alcança sem esbarrar nos espaços. */
    protected void fechar(Ui u) {
        Pincel p = u.p; boolean fora = u.toque && p.W - ox - m.larg >= 28; if (!fora && this instanceof TelaCriativo && !u.toque) return; float t = fora ? 23 : 14, x = fora ? ox + m.larg + 4 : ox + m.larg - 17, y = fora ? oy : oy + 3; if (u.botao("fecha", "", x, y, t, t, fora ? 0x8A3A34 : 0x3A4660, true)) sair();
        float a = x + t * 0.3f, b = y + t * 0.3f, c = t * 0.4f, g = fora ? 2.2f : 1.4f; p.linha(a, b, a + c, b + c, g, 0xFFFFFF, 255); p.linha(a + c, b, a, b + c, g, 0xFFFFFF, 255);
    }
    /** Botões a mais ao redor da janela. */
    protected void extra(Ui u) {}
    private int rot;
    /** O rótulo da mochila só aparece quando nada da máquina ocupa o lugar dele. */
    private boolean rotulo() {
        if (rot != 0) return rot > 0; int y = m.slots.get(m.iniJog).y - 12, x = m.slots.get(m.iniJog).x + 42; rot = 1; for (Peca q : m.pecas) { int h = q.h; if (q.tipo == Peca.TEXTO) { h = 0; for (String t : q.opcoes != null ? q.opcoes : new String[]{q.texto}) h = Math.max(h, t.isEmpty() ? 0 : Fonte.quebra(t, Math.max(30, q.w)).size() * Fonte.ENTRE - 3); } if (q.x < x && q.y + h > y) rot = -1; }
        for (int i = 0; i < m.iniJog; i++) if (m.slots.get(i).x < x && m.slots.get(i).y + 17 > y) rot = -1; return rot > 0;
    }
    /** Enfeites atrás dos espaços (boneco no inventário). */
    protected void fundo(Ui u) {
        if (!(m instanceof MenuInv) || ((MenuInv) m).grade.size() != 4) { if (m instanceof MenuInv) u.p.tile(Icones.PROGRESSO_FUNDO, ox + 95, oy + 35); return; } Pincel p = u.p; p.slot(ox + 26, oy + 7, 49, 72); p.tile(Icones.PROGRESSO_FUNDO, ox + 135, oy + 28); boneco(u, ox + 50, oy + 74, 1.72f); if (u.icone("conq", Icones.TROFEU, ox + 98, oy + 60, 18, "Conquistas", false)) j.abrir(new Telas.Conquista()); if (u.icone("best", Icones.PATA, ox + 118, oy + 60, 18, "Bestiário", false)) j.abrir(new Telas.Bestiario()); if (u.icone("mapa", Icones.MUNDO, ox + 138, oy + 60, 18, "Mapa", false)) j.abrir(new Telas.Mapa());
    }
    protected void boneco(Ui u, float x, float y, float k) { Eu eu = j.cli.eu; ficha.limpar(); ficha.t = (float) (j.relogio % 1000); ficha.noChao = true; ficha.ind = 0.3f; float dx = u.x - x, dy = u.y - (y - 26 * k); ficha.cabYaw = Mth.clamp(-dx * 0.5f, -50, 50); ficha.cabPitch = Mth.clamp(dy * 0.4f, -30, 30); u.p.modelo(j.cena.criaturas.pessoa(eu.visual), ficha, x, y, k * 0.9375f, 180 + Mth.clamp(-dx * 0.25f, -28, 28), 4, eu, null); }

    protected void slots(Ui u) {
        Pincel p = u.p; Eu eu = j.cli.eu; sobre = -1; for (int i = 0; i < m.slots.size(); i++) { Slot s = m.slots.get(i); if (!mostra(i)) continue; float x = ox + sx(i), y = oy + sy(i); if (s.saida) p.slot(x - 3, y - 3, 22, 22); else p.slot(x, y); ItemStack t = s.get(); if (t == null && s.fundo >= 0) p.tile(s.fundo, x, y, 16, 16, 0xFFFFFF, 90); if (i >= m.iniJog + 27 && i < m.iniJog + 36 && m.iniJog >= 0 && i - m.iniJog - 27 == eu.mao) p.moldura(x - 1, y - 1, 18, 18, 0x7CC85A, 255); if (t != null) p.pilha(t, x, y, s.fantasma ? "" : null); u.anota("=" + i, x - 1, y - 1, 18, 18); u.alvo(x - 1, y - 1, 18, 18, 0); if (u.sobre(x - 1, y - 1, 18, 18)) { sobre = i; p.ret(x, y, 16, 16, 0xFFFFFF, 60); if (t != null && eu.cursor == null) dica = t; } }
    }
    protected boolean mostra(int i) { return true; } protected float sx(int i) { return m.slots.get(i).x; } protected float sy(int i) { return m.slots.get(i).y; }
    protected boolean fora(Ui u) { return !u.p.cena.equals(null) && (u.x < ox - (rec != null ? 170 : 4) || u.x > ox + m.larg + 4 || u.y < oy - 4 || u.y > oy + m.alt + 4); }

    /** Cliques, arrastos, toque longo e atalhos sobre os espaços. */
    protected void fimSlots(Ui u) {
        Eu eu = j.cli.eu; if (u.toque) dedos(u); else {
            if (u.desce && !u.consumiu()) { if (sobre >= 0) { boolean duplo = sobre == ult && u.agora - ultT < 0.28 && eu.cursor != null; if (duplo) j.cli.clique(sobre, 0, Menu.JUNTAR); else if (shift()) j.cli.clique(sobre, 0, Menu.RAPIDO); else { pegouAgora = eu.cursor == null; j.cli.clique(sobre, 0, Menu.NORMAL); } ult = sobre; ultT = u.agora; } else if (fora(u) && eu.cursor != null) j.cli.clique(-1, 0, Menu.NORMAL); else if (fora(u) && eu.cursor == null) sair(); }
            if (u.desceD) { pintou = sobre; if (sobre >= 0) { if (shift()) j.cli.clique(sobre, 0, Menu.RAPIDO); else j.cli.clique(sobre, 1, Menu.NORMAL); } else if (fora(u) && eu.cursor != null) j.cli.clique(-1, 1, Menu.NORMAL); } else if (u.seguraD) { if (sobre >= 0 && sobre != pintou && eu.cursor != null && pintou >= 0) { pintou = sobre; j.cli.clique(sobre, 1, Menu.NORMAL); } } else pintou = -1; if (u.desceM && sobre >= 0) j.cli.clique(sobre, 0, Menu.CLONAR);
            if (u.segura && shift() && sobre >= 0 && sobre != ult && eu.cursor == null) { ult = sobre; j.cli.clique(sobre, 0, Menu.RAPIDO); }
        }
        if (dica != null && eu.cursor == null) u.balao(Dicas.de(dica, j.op.coordenadas), u.x, u.y); if (eu.cursor != null) { float x = u.x - 8, y = u.y - 8 - (u.toque ? 14 : 0); u.p.pilha(eu.cursor, x, y); }
    }
    private void dedos(Ui u) {
        Eu eu = j.cli.eu; if (u.desce) { aperto = sobre; apertoT = u.agora; apX = u.x; apY = u.y; longo = false; if (sobre < 0 && fora(u) && !u.consumiu()) { if (eu.cursor != null) j.cli.clique(-1, 0, Menu.NORMAL); } } if (u.segura && aperto >= 0 && !longo && sobre == aperto && u.agora - apertoT > 0.42) { longo = true; j.cli.clique(aperto, 1, Menu.NORMAL); if (j.op.vibrar) j.plat.vibrar(14); apertoT = u.agora; } else if (longo && u.segura && sobre == aperto && eu.cursor != null && u.agora - apertoT > 0.22) { apertoT = u.agora; ItemStack t = m.slots.get(aperto).get(); if (t != null && t.igual(eu.cursor) && !m.slots.get(aperto).saida && pintou == aperto) j.cli.clique(aperto, 1, Menu.NORMAL); }
        if (u.solta) { if (aperto >= 0 && !longo) { int alvo = sobre; if (Math.abs(u.x - apX) < 10 && Math.abs(u.y - apY) < 10) alvo = aperto; /* o dedo só escorregou: continua sendo um toque, não um arrasto para o vizinho */ if (alvo == aperto) { boolean duplo = alvo == ult && u.agora - ultT < 0.32; if (duplo && eu.cursor != null) { j.cli.clique(alvo, 0, Menu.NORMAL); j.cli.clique(alvo, 0, Menu.RAPIDO); } else j.cli.clique(alvo, 0, Menu.NORMAL); ult = alvo; ultT = u.agora; } else if (alvo >= 0) { if (eu.cursor == null) j.cli.clique(aperto, 0, Menu.NORMAL); j.cli.clique(alvo, 0, Menu.NORMAL); } } aperto = -1; }
    }
    @Override public boolean tecla(int k) {
        if (!j.ui.foco().isEmpty()) return false; if (k == j.op.tecla[Opcoes.INVENTARIO]) { voltar(); return true; } if (sobre >= 0) { if (k >= Input.Keys.NUM_1 && k <= Input.Keys.NUM_9) { j.cli.clique(sobre, k - Input.Keys.NUM_1, Menu.BARRA); return true; } if (k == j.op.tecla[Opcoes.TROCA]) { j.cli.clique(sobre, 40, Menu.BARRA); return true; } if (k == j.op.tecla[Opcoes.SOLTA]) { j.cli.clique(sobre, Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) ? 1 : 0, Menu.JOGAR); return true; } } if (k == j.op.tecla[Opcoes.RECEITAS] && dica != null) { j.abrir(new Telas.Receitas(dica.item)); return true; } return false;
    }

    // ------------------------------------------------------------------ peças das máquinas
    private int val(int i) { return i >= 0 && i < m.val.length ? m.val[i] : 0; }
    private void peca(Ui u, Peca q) {
        Pincel p = u.p; float x = ox + q.x, y = oy + q.y, f = q.m >= 0 && val(q.m) > 0 ? Mth.clamp(val(q.v) / (float) val(q.m), 0, 1) : 0; switch (q.tipo) {
            case Peca.SETA: p.tile(Icones.PROGRESSO_FUNDO, x, y); if (f > 0) p.parte(Icones.PROGRESSO, 0, 0, 16 * f, 16, x, y, 16 * f, 16, 0xFFFFFF, 255); if (u.sobre(x, y, 16, 16) && f > 0) u.dica = Math.round(f * 100) + "%"; break;
            case Peca.FOGO: p.tile(Icones.FOGO_FUNDO, x, y); if (f > 0) { float h = 13 * f; p.parte(Icones.FOGO, 0, 13 - h, 16, 14, x, y + 13 - h, 16, h + 1, 0xFFFFFF, 255); } break;
            case Peca.BARRA: { p.ret(x, y, q.w, q.h, 0x0A0C12); boolean pe = q.h > q.w; if (pe) { float h = (q.h - 2) * f; p.grad(x + 1, y + q.h - 1 - h, q.w - 2, h, Mth.mix(q.cor, 0xFFFFFF, 0.25f), 255, Mth.shade(q.cor, 0.7f), 255); } else { float w = (q.w - 2) * f; p.grad(x + 1, y + 1, w, q.h - 2, Mth.mix(q.cor, 0xFFFFFF, 0.25f), 255, Mth.shade(q.cor, 0.7f), 255); } if (u.sobre(x, y, q.w, q.h)) u.dica = (q.texto.isEmpty() ? "" : q.texto + "\n") + milhar(val(q.v)) + (q.m >= 0 ? " / " + milhar(val(q.m)) : ""); break; }
            case Peca.TANQUE: { p.slot(x, y, q.w, q.h); int tipo = val(q.v + 1); float h = (q.h - 2) * f; if (h > 0) { int t = com.triolevelup.sementerra.auto.Fluidos.ladrilho(tipo), c = com.triolevelup.sementerra.auto.Fluidos.cor(tipo); p.recorte(x + 1, y + q.h - 1 - h, q.w - 2, h); for (float a = 0; a < h; a += 16) for (float b = 0; b < q.w; b += 16) p.tile(t, x + 1 + b, y + q.h - 17 - a, 16, 16, c, 255); p.semRecorte(); } for (int i = 1; i < 5; i++) p.ret(x + 1, y + q.h * i / 5, 4, 1, 0xFFFFFF, 90); if (u.sobre(x, y, q.w, q.h)) u.dica = (h > 0 ? com.triolevelup.sementerra.auto.Fluidos.nome(tipo) : "Vazio") + "\n" + milhar(val(q.v)) + (q.m >= 0 ? " / " + milhar(val(q.m)) : "") + " mB"; break; }
            case Peca.BOTAO: { String t = q.opcoes != null ? q.opcoes[Mth.clamp(val(q.v), 0, q.opcoes.length - 1)] : q.texto; if (u.botao("p" + q.x + "," + q.y, t, x, y, q.w, q.h, 0x3A4660, true)) j.cli.acao(q.acao, 1, ""); if (u.desceD && u.sobre(x, y, q.w, q.h)) j.cli.acao(q.acao, -1, ""); break; }
            case Peca.TEXTO: { String t = q.opcoes != null ? q.opcoes[Mth.clamp(val(q.v), 0, q.opcoes.length - 1)] : q.v >= 0 ? q.texto.replace("%d", milhar(val(q.v))).replace("%m", milhar(val(q.m))) : q.texto; if (q.v >= 0 && q.opcoes == null && val(q.v) == 0 && q.texto.startsWith("Custo")) break; List<String> l = Fonte.quebra(t, Math.max(30, q.w)); for (int i = 0; i < l.size(); i++) p.texto(l.get(i), x, y + i * Fonte.ENTRE, q.cor == 0xE04030 ? Pincel.TXT : q.cor); break; }
            case Peca.ENGRENAGEM: { float a = (float) j.relogio * 90 * (val(q.v) > 0 ? 1 : 0); int c = val(q.v) > 0 ? 0xC8A060 : 0x5A6272; for (int i = 0; i < 8; i++) { float g = (a + i * 45) * Mth.RAD; p.linha(x + 8, y + 8, x + 8 + Mth.cos(g) * 8, y + 8 + Mth.sin(g) * 8, 3, c, 255); } p.disco(x + 8, y + 8, 5.5f, Mth.shade(c, 1.1f), 255); p.disco(x + 8, y + 8, 2, 0x1A1E29, 255); if (u.sobre(x, y, 16, 16)) u.dica = val(q.v) == 0 ? "Parado" : val(q.v) + " rotações/min"; break; }
            case Peca.CAMPO: { int i = q.acao & 7; if (campo[i] == null) campo[i] = textoInicial(q.acao); String n = u.campo("menu" + i, campo[i], i == 0 ? "Escreva aqui" : "", x, y, q.w, q.h, q.m > 0 ? q.m : 40); if (!n.equals(campo[i])) { campo[i] = n; j.cli.acao(q.acao, 0, n); } break; }
            case Peca.ENCANTO: { int c = val(q.v), i = q.acao; boolean ok = c > 0 && (j.cli.eu.criativo() || j.cli.eu.xpNivel >= c), em = c > 0 && u.sobre(x, y, q.w, q.h); u.caixaBotao(x, y, q.w, q.h, c == 0 ? 0x252A36 : em && ok ? 0x6A4A9A : ok ? 0x4A3A70 : 0x3A3444, c == 0); if (c > 0) { Enc e = Enc.TODOS[Mth.clamp(val(q.v + 1), 0, Enc.TODOS.length - 1)]; p.texto(e.nome + " " + Enc.romano(val(q.v + 2)) + "…", x + 5, y + 5, ok ? 0xF0E0FF : 0x8A8098); p.direita("" + c, x + q.w - 5, y + 5, ok ? 0x9AF050 : 0xC05040); if (em) u.dica = "Custa " + (i + 1) + (i == 0 ? " nível e " : " níveis e ") + (i + 1) + " lazulita\nPrecisa do nível " + c; if (ok && u.clicou("enc" + i, x, y, q.w, q.h)) j.cli.acao(i, 0, ""); } break; }
            default: }
    }
    private String textoInicial(int a) { if (m.be != null) { String t = m.be.textoCampo(a); if (t != null) return t; } return ""; }
    /** Enter, Tab e setas passam de um campo para o outro; o primeiro já abre pronto para escrever. */
    private void trocarCampo(Ui u) {
        if (!focou) { focou = true; if (m.focar >= 0) u.foco("menu" + m.focar); } String f = u.foco(); if (!f.startsWith("menu")) return; int d = u.tecla(Input.Keys.ENTER) || u.tecla(Input.Keys.NUMPAD_ENTER) || u.tecla(Input.Keys.TAB) || u.tecla(Input.Keys.DOWN) ? 1 : u.tecla(Input.Keys.UP) ? -1 : 0; if (d == 0) return; int i = f.charAt(4) - '0' + d; boolean ha = false; for (Peca q : m.pecas) ha |= q.tipo == Peca.CAMPO && (q.acao & 7) == i; if (ha) u.foco("menu" + i); else if (d > 0) u.foco("");
    }
    static String milhar(int v) { return v >= 10000000 ? v / 1000000 + " M" : v >= 100000 ? v / 1000 + " mil" : "" + v; }

    // ------------------------------------------------------------------ troca com moradores
    static final class TelaTroca extends TelaMenu {
        private final MenuTroca t; private final Ui.Rolo rolo = new Ui.Rolo(); private int sel;
        TelaTroca(MenuTroca t) { super(t); this.t = t; }
        @Override protected void fundo(Ui u) {
            Pincel p = u.p; int n = t.ofertas.size(), nv = n < t.val.length ? Math.max(1, t.val[n]) : 1, xp = n + 1 < t.val.length ? t.val[n + 1] : 0; float lx = ox + 6, ly = oy + 18, h = m.alt - 24; String[] nivel = {"Aprendiz", "Ajudante", "Experiente", "Mestre", "Lendário"}; p.texto(nivel[Mth.clamp(nv - 1, 0, 4)], ox + 108, oy + 20, 0xFFE68A); float a = nv >= 5 ? 1 : Mth.clamp((xp - (nv - 1) * (nv - 1) * 10f) / (nv * nv * 10f - (nv - 1) * (nv - 1) * 10f), 0, 1); p.ret(ox + 108, oy + 31, 100, 4, 0x0A0C12); p.ret(ox + 109, oy + 32, 98 * a, 2, 0x7CC85A);
            float y0 = u.rolar(rolo, lx, ly, 96, h, n * 22); for (int i = 0; i < n; i++) { MenuTroca.Oferta o = t.ofertas.get(i); float y = y0 + i * 22; if (y > ly + h || y + 22 < ly) continue; int usos = i < t.val.length ? t.val[i] : 0; boolean fim = usos >= o.max, em = u.sobre(lx, y, 91, 20); u.caixaBotao(lx, y, 91, 20, i == sel ? 0x3F6A34 : em ? 0x4A5878 : 0x333C52, false); p.pilha(o.a, lx + 3, y + 2); if (o.b != null) p.pilha(o.b, lx + 23, y + 2); p.tile(Icones.PROGRESSO_FUNDO, lx + 45, y + 3, 16, 14, fim ? 0xFF7060 : 0xC8F0B0, 255); p.pilha(o.sai, lx + 68, y + 2); if (fim) p.linha(lx + 47, y + 4, lx + 59, y + 16, 1.5f, 0xE04030, 255); if (em) dica = u.x < lx + 21 ? o.a : u.x < lx + 42 && o.b != null ? o.b : u.x > lx + 64 ? o.sai : null; if (u.clicou("of" + i, lx, y, 91, 20)) { u.clique.run(); sel = i; if (!u.toque) j.cli.acao(i, super.shift() ? 64 : 1, ""); } } u.rolou(); u.fimRolagem();
            if (sel < n) { MenuTroca.Oferta o = t.ofertas.get(sel); int usos = sel < t.val.length ? t.val[sel] : 0; Eu eu = j.cli.eu; float x = ox + 108, y = oy + 42; p.slot(x, y); p.pilha(o.a, x, y); if (o.b != null) { p.slot(x + 22, y); p.pilha(o.b, x + 22, y); } p.tile(Icones.PROGRESSO_FUNDO, x + 46, y); p.slot(x + 67, y - 3, 22, 22); p.pilha(o.sai, x + 70, y); p.texto(Fonte.corta(o.sai.nome(), 66), x + 94, y + 4, Hud.raro(o.sai.item.raridade)); if (u.sobre(x + 67, y - 3, 22, 22)) dica = o.sai; boolean da = usos < o.max && conta(eu, o.a) && (o.b == null || conta(eu, o.b)); if (u.botao("tr1", "Trocar", x, y + 24, 76, 16, 0x3F8F34, da)) j.cli.acao(sel, 1, ""); if (u.botao("tr2", "Trocar tudo", x + 80, y + 24, 80, 16, 0x3F6F54, da)) j.cli.acao(sel, 64, ""); }
        }
        private boolean conta(Eu eu, ItemStack s) { return eu.inv.conta(new com.triolevelup.sementerra.item.Ingred(s.item.key, s.n)) >= s.n; }
    }

    // ------------------------------------------------------------------ criativo
    static final class TelaCriativo extends TelaMenu {
        private static int aba; private static String busca = ""; private final Ui.Rolo rolo = new Ui.Rolo(); private final java.util.ArrayList<ItemStack> lista = new java.util.ArrayList<ItemStack>(); private String chave; private boolean mochila; private int col, lin; private float gx, gy, gh;
        private static final int[] ICONE = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12}; private static final String[] AMOSTRA = {"carvalho_muda", "pedra_tijolos", "carvalho_tabuas", "la_vermelho", "lanterna", "rubrita", "sequenciador", "picareta_ferro", "espada_ferro", "peitoral_ferro", "maca", "ferro_lingote", "ovo_vaca"};
        TelaCriativo(Menu m) { super(m); }
        @Override public float larguraMin() { return 260; } @Override public float alturaMin() { return 176; }
        private void juntar() { String c = aba + "|" + busca; if (c.equals(chave)) return; chave = c; lista.clear(); rolo.topo(); String[] t = Dicas.simples(busca).trim().split("\\s+"); for (Item i : com.triolevelup.sementerra.item.Items.ALL) if (i.aba >= 0 && (busca.isEmpty() ? i.aba == aba : Dicas.acha(i, t))) lista.add(new ItemStack(i, 1)); }
        @Override public void desenhar(Ui u) {
            if (mochila) { super.desenhar(u); if (todos) todos = mochila = false; return; }
            Pincel p = u.p; Eu eu = j.cli.eu; dica = null; juntar(); int abas = com.triolevelup.sementerra.block.Blocks.ABAS.length; col = Mth.clamp((int) ((p.W - (u.toque ? 76 : 40)) / 18), 9, 16); float w = Math.max(col * 18 + 16, 178), h = Math.min(p.H - 8, 230); ox = (int) ((p.W - w) / 2); oy = (int) ((p.H - h) / 2); m.larg = (int) w; m.alt = (int) h; p.painel(ox, oy, w, h); fechar(u);
            float tw = (w - 10) / (abas + 1); for (int i = 0; i <= abas; i++) { float x = ox + 5 + i * tw, y = oy + 4; boolean at = i < abas && i == aba && busca.isEmpty(), em = u.sobre(x, y, tw - 1, 19); p.ret(x, y, tw - 1, 19, at ? 0x4A7A3A : em ? 0x46506A : 0x1C212D); if (at) p.ret(x, y + 18, tw - 1, 1, 0x9AE070); if (i < abas) { Item it = com.triolevelup.sementerra.item.Items.achar(AMOSTRA[i]); if (it != null) p.item(new ItemStack(it, 1), x + (tw - 1) / 2 - Math.min(8, tw / 2 - 1), y + 9.5f - Math.min(8, tw / 2 - 1), Math.min(16, tw - 2), 255); } else p.tile(Icones.PESSOA, x + (tw - 1) / 2 - 7, y + 2, 14, 14, 0xFFFFFF, 255); if (em) u.dica = i < abas ? com.triolevelup.sementerra.block.Blocks.ABAS[i] : "Mochila e armadura"; if (u.clicou("aba" + i, x, y, tw - 1, 19)) { u.clique.run(); if (i < abas) { aba = i; busca = ""; u.foco(""); } else { mochila = true; m.larg = 176; m.alt = 166; return; } } }
            p.texto(busca.isEmpty() ? com.triolevelup.sementerra.block.Blocks.ABAS[aba] : lista.size() + " achados", ox + 8, oy + 30, Pincel.TXT); busca = u.campo("cria", busca, "Buscar entre " + com.triolevelup.sementerra.item.Items.ALL.size() + " itens", ox + w - 128, oy + 26, 122, 14, 30);
            gx = ox + (w - 4 - col * 18) / 2; gy = oy + 44; gh = h - 44 - 28; int ls = (lista.size() + col - 1) / col; float y0 = u.rolar(rolo, ox + 4, gy, w - 7, gh, ls * 18 + 2); for (int i = 0; i < lista.size(); i++) { float x = gx + 1 + i % col * 18, y = y0 + 1 + i / col * 18; if (y + 18 < gy || y > gy + gh) continue; ItemStack s = lista.get(i); boolean em = u.sobre(x - 1, y - 1, 18, 18); p.ret(x - 1, y - 1, 17, 17, em ? 0x46506A : 0x1A1E29); p.pilha(s, x, y); if (em && eu.cursor == null) dica = s; if (em && u.desceD) j.cli.criar(-1, s.copy(1)); if (em && u.desceM) j.cli.criar(-1, s.copy(s.max())); if (u.clicou("c" + i, x - 1, y - 1, 18, 18)) pegar(eu, s, u); } u.rolou(); u.fimRolagem(); if (lista.isEmpty()) p.centro("Nada encontrado", ox + w / 2, gy + gh / 2, Pincel.SUAVE);
            if (u.icone("lixo", Icones.LIXO, ox + w - 26, oy + h - 23, 18, "Solte aqui para apagar\n(Shift: esvaziar a barra)", false)) { if (eu.cursor != null) j.cli.criar(-1, null); else if (super.shift()) for (int i = 0; i < 9; i++) j.cli.criar(i, null); } slots(u); fimSlots(u);
        }
        /** Volta da mochila para a lista de itens. Fica à direita, porque à esquerda está o painel de receitas. */
        private boolean todos; @Override protected void extra(Ui u) { boolean fora = u.p.W - ox - m.larg >= 28; if (u.icone("volta", Icones.LIVRO, ox + m.larg + (fora ? 4 : u.toque ? -34 : -17), oy + (fora ? u.toque ? 27 : 0 : 3), fora ? u.toque ? 23 : 18 : 14, "Todos os itens", false)) todos = true; }
        private void pegar(Eu eu, ItemStack s, Ui u) {
            if (eu.cursor != null && !eu.cursor.igual(s)) { j.cli.criar(-1, null); if (!u.toque) return; } if (u.toque || super.shift()) { int v = -1; for (int i = 0; i < 9 && v < 0; i++) if (eu.inv.get(i) != null && eu.inv.get(i).igual(s) && eu.inv.get(i).n < s.max()) v = i; for (int i = 0; i < 9 && v < 0; i++) if (eu.inv.get(i) == null) v = i; if (v < 0) v = eu.mao; j.cli.criar(v, s.copy(s.max())); u.clique.run(); return; } j.cli.criar(-1, s.copy(s.max()));
        }
        @Override public void lado(int d) { int n = com.triolevelup.sementerra.block.Blocks.ABAS.length + 1, v = Math.floorMod((mochila ? n - 1 : aba) + d, n); busca = ""; j.ui.foco(""); mochila = v == n - 1; if (mochila) { m.larg = 176; m.alt = 166; } else aba = v; }
        @Override protected boolean mostra(int i) { return mochila || i >= m.iniJog + 27 && i < m.iniJog + 36; }
        @Override protected float sx(int i) { return mochila ? super.sx(i) : (m.larg - 9 * 18) / 2 - 8 + (i - m.iniJog - 27) * 18; } @Override protected float sy(int i) { return mochila ? super.sy(i) : m.alt - 22; }
        @Override public void fechou() { m.larg = 176; m.alt = 166; }
    }
}
