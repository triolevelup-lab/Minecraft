package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.GdxRuntimeException;
import java.nio.ByteBuffer;
import java.nio.ShortBuffer;

/** Miudezas de placa de vídeo compartilhadas: índices de quadriláteros e compilação de sombreadores. */
public final class Gfx {
    private Gfx() {}
    /** Quadriláteros por desenho (limite dos índices de 16 bits). */
    public static final int QMAX = 16384;
    private static int ibo;
    public static int desenhos, triangulos;

    public static void iniciar() {
        ShaderProgram.pedantic = false; ByteBuffer b = BufferUtils.newByteBuffer(QMAX * 12); ShortBuffer s = b.asShortBuffer(); for (int i = 0; i < QMAX; i++) { int v = i * 4; s.put((short) v).put((short) (v + 1)).put((short) (v + 2)).put((short) (v + 2)).put((short) (v + 3)).put((short) v); }
        b.position(0); b.limit(QMAX * 12); ibo = Gdx.gl20.glGenBuffer(); Gdx.gl20.glBindBuffer(GL20.GL_ELEMENT_ARRAY_BUFFER, ibo); Gdx.gl20.glBufferData(GL20.GL_ELEMENT_ARRAY_BUFFER, QMAX * 12, b, GL20.GL_STATIC_DRAW); Gdx.gl20.glBindBuffer(GL20.GL_ELEMENT_ARRAY_BUFFER, 0);
    }
    /** O contexto de vídeo foi perdido (celular)? */
    public static boolean perdido() { return ibo != 0 && !Gdx.gl20.glIsBuffer(ibo); }
    public static void ligarIndices() { Gdx.gl20.glBindBuffer(GL20.GL_ELEMENT_ARRAY_BUFFER, ibo); }
    public static void quads(int q) { ligarIndices(); Gdx.gl20.glDrawElements(GL20.GL_TRIANGLES, q * 6, GL20.GL_UNSIGNED_SHORT, 0); desenhos++; triangulos += q * 2; }

    public static final String PRE = "#ifdef GL_ES\n#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n#endif\n#endif\n";
    private static final String DERIVA = "#ifdef GL_OES_standard_derivatives\n#extension GL_OES_standard_derivatives : enable\n#endif\n";
    public static ShaderProgram sombreador(String nome, String vert, String frag, String defs) { ShaderProgram s = new ShaderProgram(PRE + defs + vert, DERIVA + PRE + defs + frag); if (!s.isCompiled()) throw new GdxRuntimeException("sombreador " + nome + ": " + s.getLog()); return s; }

    /** Névoa e clarão do horizonte: o mesmo cálculo no céu, no terreno e nas criaturas, para tudo se fundir na distância. */
    public static final String NEVOA = "uniform vec3 u_nevoa, u_clarao, u_solDir; uniform vec2 u_dist;\nvec3 corNevoa(vec3 d) { float k = max(dot(normalize(vec3(d.x, d.y * 0.5, d.z)), u_solDir), 0.0); k = k * k * k; return mix(u_nevoa, u_clarao, k * 0.85); }\n";
}
