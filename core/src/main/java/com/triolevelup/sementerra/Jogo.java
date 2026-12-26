package com.triolevelup.sementerra;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.Gdx;

public class Jogo extends ApplicationAdapter {
    @Override public void render() {
        Gdx.gl.glClearColor(0.3f, 0.6f, 1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }
}
