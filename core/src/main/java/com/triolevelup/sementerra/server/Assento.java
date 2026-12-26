package com.triolevelup.sementerra.server;

import com.triolevelup.sementerra.entity.Entity;

/** Lugar invisível onde alguém senta (cadeiras, escadas): some quando fica vazio. */
final class Assento extends Entity {
    Assento() { larg = 0.2f; alt = 0.1f; semColisao = semGravidade = true; }
    @Override public int tipo() { return ASSENTO; }
    @Override public boolean clicavel() { return false; }
    @Override public boolean persiste() { return false; }
    @Override public double assento(int i) { return 0.32; }
    @Override public void tick() { super.tick(); if (passageiros.isEmpty() || w.id(bx(), by(), bz()) == 0) { morrer(); return; } posicionarPassageiros(); }
}
