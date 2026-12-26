package com.triolevelup.sementerra.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.triolevelup.sementerra.Jogo;

public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration();
        c.setTitle("Sementerra");
        c.setWindowedMode(1280, 720);
        new Lwjgl3Application(new Jogo(), c);
    }
}
