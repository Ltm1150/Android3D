package com.android3d;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GameRenderer implements GLSurfaceView.Renderer {

    private final float[] vertices = {
        -1,-1,-1,  1,-1,-1,  1, 1,-1,
        -1,-1,-1,  1, 1,-1, -1, 1,-1,
        -1,-1, 1,  1,-1, 1,  1, 1, 1,
        -1,-1, 1,  1, 1, 1, -1, 1, 1,
        -1,-1,-1, -1, 1,-1, -1, 1, 1,
        -1,-1,-1, -1, 1, 1, -1,-1, 1,
         1,-1,-1,  1, 1,-1,  1, 1, 1,
         1,-1,-1,  1, 1, 1,  1,-1, 1,
        -1,-1,-1, -1,-1, 1,  1,-1, 1,
        -1,-1,-1,  1,-1, 1,  1,-1,-1,
        -1, 1,-1, -1, 1, 1,  1, 1, 1,
        -1, 1,-1,  1, 1, 1,  1, 1,-1
    };

    private FloatBuffer buffer;
    private int program;
    private int positionHandle, matrixHandle;
    private final float[] projection = new float[16];
    private final float[] view = new float[16];
    private final float[] model = new float[16];
    private final float[] mvp = new float[16];

    private volatile float rotationX = 25;
    private volatile float rotationY = 35;

    public void rotate(float dx, float dy) {
        rotationY += dx * 0.5f;
        rotationX += dy * 0.5f;
        rotationX = Math.max(-85, Math.min(85, rotationX));
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.04f, 0.06f, 0.10f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);

        String vertexShader =
            "uniform mat4 uMVP;" +
            "attribute vec4 aPosition;" +
            "void main(){ gl_Position = uMVP * aPosition; }";

        String fragmentShader =
            "precision mediump float;" +
            "void main(){ gl_FragColor = vec4(0.15,0.75,1.0,1.0); }";

        int vs = compile(GLES20.GL_VERTEX_SHADER, vertexShader);
        int fs = compile(GLES20.GL_FRAGMENT_SHADER, fragmentShader);

        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vs);
        GLES20.glAttachShader(program, fs);
        GLES20.glLinkProgram(program);

        positionHandle = GLES20.glGetAttribLocation(program, "aPosition");
        matrixHandle = GLES20.glGetUniformLocation(program, "uMVP");

        buffer = ByteBuffer.allocateDirect(vertices.length * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer();
        buffer.put(vertices).position(0);
    }

    private int compile(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        return shader;
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        float ratio = (float) width / height;
        Matrix.perspectiveM(projection, 0, 60, ratio, 0.1f, 100f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT |
                       GLES20.GL_DEPTH_BUFFER_BIT);

        Matrix.setLookAtM(view, 0,
            0, 0, 5,
            0, 0, 0,
            0, 1, 0);

        Matrix.setIdentityM(model, 0);
        Matrix.rotateM(model, 0, rotationX, 1, 0, 0);
        Matrix.rotateM(model, 0, rotationY, 0, 1, 0);

        float[] temp = new float[16];
        Matrix.multiplyMM(temp, 0, view, 0, model, 0);
        Matrix.multiplyMM(mvp, 0, projection, 0, temp, 0);

        GLES20.glUseProgram(program);
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvp, 0);

        buffer.position(0);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(
            positionHandle, 3, GLES20.GL_FLOAT,
            false, 12, buffer);

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36);
        GLES20.glDisableVertexAttribArray(positionHandle);
    }
}
