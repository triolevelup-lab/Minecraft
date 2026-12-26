package com.triolevelup.sementerra.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

/** Monte de quadriláteros refeito a cada quadro (criaturas, partículas, itens, contornos). Vértice: posição, uv, duas cores e luz. */
public final class Lote {
    /** floats por vértice: x y z u v corA corB luz (cores e luz empacotadas em um float cada). */
    public static final int F = 8, MAXQ = 8192;
    public final float[] v = new float[MAXQ * 4 * F]; public int n; private final int vbo; private final FloatBuffer fb; private final ByteBuffer bb;
    /** Texturas e modos do desenho atual (ligados por quem usa). */
    public ShaderProgram sp; public int tex; public Matrix4 vp; public Runnable antes;

    public Lote() { vbo = Gdx.gl20.glGenBuffer(); bb = BufferUtils.newByteBuffer(v.length * 4); fb = bb.asFloatBuffer(); }

    /** Começa um conjunto com este sombreador, textura e matriz. */
    public void comecar(ShaderProgram s, int textura, Matrix4 m) { if (n > 0) despejar(); sp = s; tex = textura; vp = m; }

    public static float cor(int rgb, int a) { return Float.intBitsToFloat((a & 0xFE) << 24 | (rgb & 255) << 16 | rgb & 0xFF00 | rgb >> 16 & 255); }
    public static float cor(int r, int g, int b, int a) { return Float.intBitsToFloat((a & 0xFE) << 24 | (b & 255) << 16 | (g & 255) << 8 | r & 255); }

    public void vert(float x, float y, float z, float u, float w, float a, float b, float l) { float[] v = this.v; int i = n; v[i] = x; v[i + 1] = y; v[i + 2] = z; v[i + 3] = u; v[i + 4] = w; v[i + 5] = a; v[i + 6] = b; v[i + 7] = l; n = i + F; }
    /** Reserva espaço para q quadriláteros (despeja se não couber). */
    public void reservar(int q) { if (n + q * 4 * F > v.length) despejar(); }

    public void despejar() {
        if (n == 0) return; GL20 gl = Gdx.gl20; fb.clear(); fb.put(v, 0, n); fb.flip(); bb.position(0); bb.limit(n * 4); gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, vbo); gl.glBufferData(GL20.GL_ARRAY_BUFFER, n * 4, bb, GL20.GL_STREAM_DRAW); int q = n / F / 4; n = 0;
        sp.bind(); sp.setUniformMatrix("u_vp", vp); if (antes != null) antes.run(); if (tex != 0) { gl.glActiveTexture(GL20.GL_TEXTURE0); gl.glBindTexture(GL20.GL_TEXTURE_2D, tex); sp.setUniformi("u_tex", 0); }
        int p = sp.getAttributeLocation("a_pos"), u = sp.getAttributeLocation("a_uv"), a = sp.getAttributeLocation("a_corA"), b = sp.getAttributeLocation("a_corB"), l = sp.getAttributeLocation("a_luz"), s = F * 4;
        gl.glEnableVertexAttribArray(p); gl.glVertexAttribPointer(p, 3, GL20.GL_FLOAT, false, s, 0); if (u >= 0) { gl.glEnableVertexAttribArray(u); gl.glVertexAttribPointer(u, 2, GL20.GL_FLOAT, false, s, 12); }
        if (a >= 0) { gl.glEnableVertexAttribArray(a); gl.glVertexAttribPointer(a, 4, GL20.GL_UNSIGNED_BYTE, true, s, 20); } if (b >= 0) { gl.glEnableVertexAttribArray(b); gl.glVertexAttribPointer(b, 4, GL20.GL_UNSIGNED_BYTE, true, s, 24); } if (l >= 0) { gl.glEnableVertexAttribArray(l); gl.glVertexAttribPointer(l, 4, GL20.GL_UNSIGNED_BYTE, true, s, 28); }
        Gfx.quads(q); gl.glDisableVertexAttribArray(p); if (u >= 0) gl.glDisableVertexAttribArray(u); if (a >= 0) gl.glDisableVertexAttribArray(a); if (b >= 0) gl.glDisableVertexAttribArray(b); if (l >= 0) gl.glDisableVertexAttribArray(l);
    }
    public void dispose() { Gdx.gl20.glDeleteBuffer(vbo); }
}
