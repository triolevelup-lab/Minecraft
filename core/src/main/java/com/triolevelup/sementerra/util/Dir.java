package com.triolevelup.sementerra.util;

/** Seis direções: 0=baixo 1=cima 2=norte(-z) 3=sul(+z) 4=oeste(-x) 5=leste(+x). Oposto = d^1. */
public final class Dir {
    private Dir() {}
    public static final int DOWN = 0, UP = 1, NORTH = 2, SOUTH = 3, WEST = 4, EAST = 5;
    public static final int[] X = {0, 0, 0, 0, -1, 1}, Y = {-1, 1, 0, 0, 0, 0}, Z = {0, 0, -1, 1, 0, 0};
    /** Horizontais no sentido horário visto de cima, começando no norte. */
    public static final int[] H = {NORTH, EAST, SOUTH, WEST};
    private static final int[] HI = {0, 0, 0, 2, 3, 1};

    public static int opp(int d) { return d ^ 1; }
    /** Índice horizontal 0..3 de uma direção. */
    public static int h(int d) { return HI[d]; }
    /** Gira uma direção k quartos de volta no sentido horário (verticais não mudam). */
    public static int rot(int d, int k) { return d < 2 ? d : H[(HI[d] + k) & 3]; }
    /** Eixo: 0=y 1=z 2=x. */
    public static int axis(int d) { return d >> 1; }
    /** Direção horizontal para onde o jogador olha (yaw 0 = norte, cresce no sentido horário). */
    public static int fromYaw(float yaw) { return H[Math.round(Mth.wrap(yaw) / 90f + 4) & 3]; }

    public static int fromLook(float yaw, float pitch) { return pitch > 50 ? DOWN : pitch < -50 ? UP : fromYaw(yaw); }
    public static float yaw(int d) { return HI[d] * 90f; }
}
