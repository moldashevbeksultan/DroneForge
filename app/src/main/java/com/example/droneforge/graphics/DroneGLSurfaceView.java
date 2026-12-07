package com.example.droneforge.graphics;

import android.annotation.SuppressLint;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

@SuppressLint("ViewConstructor")
public class DroneGLSurfaceView extends GLSurfaceView {

    private final DroneRenderer droneRenderer;
    private float previousTouchX;
    private float previousTouchY;
    private boolean touchMoved;

    public DroneGLSurfaceView(Context context, DroneRenderer renderer) {
        super(context);
        droneRenderer = renderer;
        setEGLContextClientVersion(2);
        setRenderer(droneRenderer);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }

    public DroneRenderer getDroneRenderer() {
        return droneRenderer;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            previousTouchX = event.getX();
            previousTouchY = event.getY();
            touchMoved = false;
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_MOVE) {
            float deltaX = event.getX() - previousTouchX;
            float deltaY = event.getY() - previousTouchY;
            previousTouchX = event.getX();
            previousTouchY = event.getY();
            touchMoved = true;
            droneRenderer.rotateBy(deltaX * 0.55f, deltaY * 0.55f);
            return true;
        }
        if (event.getAction() == MotionEvent.ACTION_UP) {
            if (!touchMoved) {
                performClick();
            }
            return true;
        }
        return event.getAction() == MotionEvent.ACTION_CANCEL;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
