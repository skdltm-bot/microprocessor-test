package com.example.famous_camera;

import android.content.Context;
import android.hardware.Camera;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class CameraPreview extends SurfaceView implements SurfaceHolder.Callback {
    private Camera camera;
    private boolean running;
    private final Camera.PreviewCallback callback;
    public CameraPreview(Context context, Camera camera, Camera.PreviewCallback callback) {
        super(context);
        this.camera = camera;
        this.callback = callback;
        getHolder().addCallback(this);
        getHolder().setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
    }
    public void setCamera(Camera camera) { this.camera = camera; }
    private void start(SurfaceHolder holder) {
        if (running || camera == null || !holder.getSurface().isValid()) return;
        try { camera.stopPreview(); } catch (Exception ignored) {}
        try {
            camera.setPreviewDisplay(holder);
            camera.startPreview();
            running=true;
            camera.setPreviewCallback(null);
            camera.setPreviewCallback(callback);
            Log.i("MonsterAR", "Preview callback registered after startPreview");
        } catch (Exception e) { Log.e("MonsterAR", "Preview failed", e); }
    }
    @Override public void surfaceCreated(SurfaceHolder holder) { start(holder); }
    @Override public void surfaceChanged(SurfaceHolder holder, int format, int w, int h) { start(holder); }
    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        running=false;
        if (camera != null) try { camera.setPreviewCallback(null); camera.stopPreview(); } catch (Exception ignored) {}
    }
}
