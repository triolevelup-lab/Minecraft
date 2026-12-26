package com.triolevelup.sementerra.entity;

import com.triolevelup.sementerra.util.Buf;

/** Relâmpago (só o visual; o dano é aplicado na hora por World.relampago). */
public final class RaioEnt extends Entity {
    public int semente;
    public RaioEnt() { larg = 0.5f; alt = 40; semColisao = semGravidade = true; }
    @Override public int tipo() { return RAIO; }
    @Override public boolean clicavel() { return false; }
    @Override public boolean persiste() { return false; }
    @Override public void tick() { super.tick(); if (idade > 9) morta = true; }
    @Override public void escreverNasce(Buf b) { b.i(semente); }
    @Override public void lerNasce(Buf b) { semente = b.i(); }
}
