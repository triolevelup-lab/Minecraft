package com.triolevelup.sementerra.android;

import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;

/** Escolhe a melhor combinação de cor e profundidade que o aparelho tem de verdade: o libGDX só aceita a pedida, e pedir uma que não existe derruba o app. */
public final class Video {
    private Video() {}
    /** Vermelho, verde, azul, transparência e profundidade, da melhor para a mais simples. */
    private static final int[][] ORDEM = {{8, 8, 8, 0, 24}, {8, 8, 8, 8, 24}, {8, 8, 8, 0, 16}, {8, 8, 8, 8, 16}, {5, 6, 5, 0, 24}, {5, 6, 5, 0, 16}};
    private static final int TIPO = 0x3040, ES2 = 4;

    public static void escolher(AndroidApplicationConfiguration c) {
        int[] p = ORDEM[0]; try { int[] q = procurar(); if (q != null) p = q; } catch (RuntimeException e) { android.util.Log.w("sementerra", "não consegui listar os modos de vídeo", e); }
        c.r = p[0]; c.g = p[1]; c.b = p[2]; c.a = p[3]; c.depth = p[4]; c.stencil = 0;
    }
    /** A primeira combinação da lista que existe no aparelho; null se nenhuma. */
    public static int[] procurar() {
        EGL10 e = (EGL10) EGLContext.getEGL(); EGLDisplay d = e.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY); if (!e.eglInitialize(d, new int[2])) return null;
        int[] n = new int[1], pede = {TIPO, ES2, EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT, EGL10.EGL_NONE}; if (!e.eglChooseConfig(d, pede, null, 0, n) || n[0] <= 0) return null;
        EGLConfig[] l = new EGLConfig[n[0]]; if (!e.eglChooseConfig(d, pede, l, l.length, n)) return null;
        for (int[] p : ORDEM) for (int i = 0; i < n[0]; i++) if (vale(e, d, l[i], EGL10.EGL_RED_SIZE) == p[0] && vale(e, d, l[i], EGL10.EGL_GREEN_SIZE) == p[1] && vale(e, d, l[i], EGL10.EGL_BLUE_SIZE) == p[2] && vale(e, d, l[i], EGL10.EGL_ALPHA_SIZE) == p[3] && vale(e, d, l[i], EGL10.EGL_DEPTH_SIZE) >= p[4]) return p;
        return null;
    }
    private static int vale(EGL10 e, EGLDisplay d, EGLConfig c, int o) { int[] v = new int[1]; return e.eglGetConfigAttrib(d, c, o, v) ? v[0] : 0; }
}
