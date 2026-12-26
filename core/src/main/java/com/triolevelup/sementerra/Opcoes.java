package com.triolevelup.sementerra;

import com.badlogic.gdx.Input;
import com.triolevelup.sementerra.util.Buf;
import com.triolevelup.sementerra.util.Data;
import com.triolevelup.sementerra.util.Mth;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/** Preferências do jogador, guardadas em opcoes.dat. */
public final class Opcoes {
    public String nick = "", ultimoIp = ""; public long visual;
    public int dist = 8, horizonte = 2, sombras = 2, campo = 72, escala = 0, particulas = 2, fps = 0; public float brilho = 0.35f, sens = 1, sensCtl = 1, geral = 0.8f, musica = 0.5f, efeitos = 1, bichos = 0.9f, ambiente = 0.7f, botoes = 1, nublar = 1;
    public boolean nuvens = true, vento = true, balanco = true, inverter, autoPulo, telaCheia, toqueMira, canhoto, vibrar = true, minimapa = true, coordenadas, fundoVivo = true, dicas = true, automatico = true, visto;
    public static final int FRENTE = 0, TRAS = 1, ESQ = 2, DIR = 3, PULO = 4, AGACHA = 5, CORRE = 6, INVENTARIO = 7, SOLTA = 8, FALA = 9, COMANDO = 10, TROCA = 11, JOGADORES = 12, ATACA = 13, USA = 14, PEGA = 15, VISAO = 16, ZOOM = 17, MAPA = 18, CONQUISTAS = 19, BESTIARIO = 20, RECEITAS = 21, SEM_TELA = 22, FOTO = 23, NUMEROS = 24, N = 25;
    public static final String[] NOMES = {"Andar para a frente", "Andar para trás", "Andar para a esquerda", "Andar para a direita", "Pular / subir voando", "Agachar / descer", "Correr", "Inventário", "Soltar item", "Conversar", "Comando", "Trocar de mão", "Ver jogadores", "Quebrar / atacar", "Colocar / usar", "Pegar bloco igual", "Trocar câmera", "Aproximar", "Mapa", "Conquistas", "Bestiário", "Receitas do item", "Esconder interface", "Tirar foto", "Números técnicos"};
    /** Até onde vai o horizonte distante, em blocos, para cada escolha do menu. */
    public static final int[] ALCANCES = {0, 512, 1024, 2048}; public static final String[] HORIZONTES = {"desligado", "512 blocos", "1 km", "2 km"}, SOMBRAS = {"desligadas", "leves", "bonitas", "ultra"};
    /** Tecla de cada ação; negativo = botão do mouse (-1 esquerdo, -2 direito, -3 do meio). */
    public int[] tecla = padrao();
    public static int[] padrao() { return new int[]{Input.Keys.W, Input.Keys.S, Input.Keys.A, Input.Keys.D, Input.Keys.SPACE, Input.Keys.SHIFT_LEFT, Input.Keys.CONTROL_LEFT, Input.Keys.E, Input.Keys.Q, Input.Keys.T, Input.Keys.SLASH, Input.Keys.F, Input.Keys.TAB, -1, -2, -3, Input.Keys.F5, Input.Keys.C, Input.Keys.M, Input.Keys.L, Input.Keys.B, Input.Keys.R, Input.Keys.F1, Input.Keys.F2, Input.Keys.F3}; }
    public static String nomeTecla(int k) { return k == -1 ? "Mouse esq." : k == -2 ? "Mouse dir." : k == -3 ? "Mouse meio" : k < 0 ? "Mouse " + -k : k == Input.Keys.SPACE ? "Espaço" : k == Input.Keys.SHIFT_LEFT ? "Shift" : k == Input.Keys.CONTROL_LEFT ? "Ctrl" : k == 0 ? "—" : Input.Keys.toString(k); }

    private File arq;
    public static Opcoes abrir(File pasta, boolean celular) {
        Opcoes o = new Opcoes(); o.arq = new File(pasta, "opcoes.dat"); o.autoPulo = celular; if (celular) { o.dist = 6; o.particulas = 1; o.horizonte = 1; o.sombras = 0; }
        try { FileInputStream f = new FileInputStream(o.arq); byte[] a = new byte[(int) o.arq.length()]; int n = 0, k; while (n < a.length && (k = f.read(a, n, a.length - n)) > 0) n += k; f.close(); o.ler(Data.read(new Buf(a))); } catch (Exception e) { /* primeira vez */ } return o;
    }
    private void ler(Data d) {
        nick = d.s("nick", nick); ultimoIp = d.s("ip", ultimoIp); visual = d.l("visual", visual); dist = Mth.clamp(d.i("dist", dist), 2, 20); horizonte = Mth.clamp(d.i("horiz", horizonte), 0, 3); sombras = Mth.clamp(d.i("sombras", sombras), 0, 3); automatico = d.i("auto", 1) != 0; campo = Mth.clamp(d.i("campo", campo), 50, 110); escala = d.i("escala", escala); particulas = d.i("part", particulas); fps = d.i("fps", fps); brilho = d.f("brilho", brilho); sens = d.f("sens", sens); sensCtl = d.f("sensc", sensCtl); geral = d.f("vg", geral); musica = d.f("vm", musica); efeitos = d.f("ve", efeitos); bichos = d.f("vb", bichos); ambiente = d.f("va", ambiente); botoes = d.f("botoes", botoes);
        int b = d.i("chaves", chaves()); nuvens = (b & 1) != 0; vento = (b & 2) != 0; balanco = (b & 4) != 0; inverter = (b & 8) != 0; autoPulo = (b & 16) != 0; telaCheia = (b & 32) != 0; toqueMira = (b & 64) != 0; canhoto = (b & 128) != 0; vibrar = (b & 256) != 0; minimapa = (b & 512) != 0; coordenadas = (b & 1024) != 0; fundoVivo = (b & 2048) != 0; dicas = (b & 4096) != 0; visto = (b & 8192) != 0; int[] t = d.ints("teclas"); if (t != null) for (int i = 0; i < Math.min(t.length, N); i++) tecla[i] = t[i];
    }
    private int chaves() { return (nuvens ? 1 : 0) | (vento ? 2 : 0) | (balanco ? 4 : 0) | (inverter ? 8 : 0) | (autoPulo ? 16 : 0) | (telaCheia ? 32 : 0) | (toqueMira ? 64 : 0) | (canhoto ? 128 : 0) | (vibrar ? 256 : 0) | (minimapa ? 512 : 0) | (coordenadas ? 1024 : 0) | (fundoVivo ? 2048 : 0) | (dicas ? 4096 : 0) | (visto ? 8192 : 0); }
    public void gravar() {
        if (arq == null) return; Data d = new Data().put("nick", nick).put("ip", ultimoIp).put("visual", visual).put("dist", dist).put("horiz", horizonte).put("sombras", sombras).put("auto", automatico ? 1 : 0).put("campo", campo).put("escala", escala).put("part", particulas).put("fps", fps).put("brilho", brilho).put("sens", sens).put("sensc", sensCtl).put("vg", geral).put("vm", musica).put("ve", efeitos).put("vb", bichos).put("va", ambiente).put("botoes", botoes).put("chaves", chaves()).put("teclas", tecla.clone());
        try { Buf b = new Buf(512); d.write(b); FileOutputStream f = new FileOutputStream(arq); f.write(b.a, 0, b.len); f.close(); } catch (Exception e) { System.err.println("Não deu para gravar as opções: " + e); }
    }
}
