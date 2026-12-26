package com.triolevelup.sementerra.desktop;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWGamepadState;

/** Controles que a GLFW reconhece (Xbox, PlayStation, Switch, 8BitDo e centenas de outros). */
final class ControlePc {
    private final GLFWGamepadState estado = GLFWGamepadState.create(); private int qual = -1; private long procura; private String nome;

    String ler(float[] eixos, boolean[] botoes) {
        if (qual < 0 || !GLFW.glfwGetGamepadState(qual, estado)) { qual = -1; long t = System.nanoTime(); if (t < procura) return null; procura = t + 1000000000L; for (int i = GLFW.GLFW_JOYSTICK_1; i <= GLFW.GLFW_JOYSTICK_LAST && qual < 0; i++) if (GLFW.glfwJoystickIsGamepad(i) && GLFW.glfwGetGamepadState(i, estado)) { qual = i; nome = GLFW.glfwGetGamepadName(i); } if (qual < 0) return null; }
        traduzir(estado, eixos, botoes); return nome == null ? "controle" : nome;
    }
    /** A GLFW tem o botão "guia" no meio da lista e gatilhos de -1 a 1. */
    static void traduzir(GLFWGamepadState e, float[] eixos, boolean[] botoes) { for (int i = 0; i < 14; i++) botoes[i] = e.buttons(i < 8 ? i : i + 1) == GLFW.GLFW_PRESS; for (int i = 0; i < 4; i++) eixos[i] = e.axes(i); eixos[4] = (e.axes(4) + 1) / 2; eixos[5] = (e.axes(5) + 1) / 2; }
}
