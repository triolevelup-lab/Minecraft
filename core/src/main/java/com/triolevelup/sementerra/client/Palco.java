package com.triolevelup.sementerra.client;

/** O que o mundo do cliente pede para mostrar e tocar. A tela do jogo implementa; os testes usam um palco vazio. */
public interface Palco {
    void som(int n, double x, double y, double z, float vol, float tom);
    void fx(int tipo, double x, double y, double z, int n, float espalha, float veloc, int dado);
    /** Mensagem curta acima da barra. */
    void aviso(String t);
    void titulo(String grande, String pequeno);
    void conquista(String chave);
    void tremor(float forca);

    Palco VAZIO = new Palco() {
        @Override public void som(int n, double x, double y, double z, float vol, float tom) {}
        @Override public void fx(int tipo, double x, double y, double z, int n, float espalha, float veloc, int dado) {}
        @Override public void aviso(String t) {}
        @Override public void titulo(String a, String b) {}
        @Override public void conquista(String k) {}
        @Override public void tremor(float f) {}
    };
}
