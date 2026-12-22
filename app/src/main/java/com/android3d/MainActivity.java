package com.android3d;

import android.app.Activity;
import android.os.Bundle;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class MainActivity extends Activity {
    private GLSurfaceView view;
    private GameRenderer renderer;
    private float lastX, lastY;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        view = new GLSurfaceView(this);
        view.setEGLContextClientVersion(2);

        renderer = new GameRenderer();
        view.setRenderer(renderer);
        view.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        view.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = event.getX() - lastX;
                float dy = event.getY() - lastY;

                view.queueEvent(() -> renderer.rotate(dx, dy));
            }

            lastX = event.getX();
            lastY = event.getY();
            return true;
        });

        setContentView(view);
    }

    @Override
    protected void onPause() {
        super.onPause();
        view.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        view.onResume();
    }
}
