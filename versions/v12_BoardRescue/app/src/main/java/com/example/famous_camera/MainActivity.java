package com.example.famous_camera;

import androidx.appcompat.app.AppCompatActivity;
import android.hardware.Camera;
import android.os.Bundle;
import android.util.Log;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.view.WindowManager;

public class MainActivity extends AppCompatActivity {
    private Camera camera;
    private SceneTracker tracker;
    private MonsterView monster;
    private CameraPreview preview;
    private FrameLayout container;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        container = findViewById(R.id.camera_preview);
        monster = findViewById(R.id.monster_view);
    }
    @Override protected void onResume() {
        super.onResume();
        try {
            camera = Camera.open();
            camera.setDisplayOrientation(180);
            Camera.Parameters params = camera.getParameters();
            params.setPreviewFormat(android.graphics.ImageFormat.NV21);
            camera.setParameters(params);
            final Camera.Size size = camera.getParameters().getPreviewSize();
            monster.setDebug("Waiting for camera frames");
            tracker = new SceneTracker(monster);
            monster.setTracker(tracker);
            monster.setRunning(true);
            preview = new CameraPreview(this, camera, new Camera.PreviewCallback() {
                private int frames;
                @Override public void onPreviewFrame(byte[] data, Camera c) {
                    frames++;
                    if (frames == 1) {
                        Log.i("MonsterAR", "First frame: " + (data == null ? -1 : data.length));
                        monster.setDebug("Frame received: " + (data == null ? -1 : data.length));
                    }
                    if (tracker != null) tracker.offer(data, size.width, size.height);
                }
            });
            container.addView(preview, 0, new FrameLayout.LayoutParams(-1,-1));
        } catch (Exception e) {
            Log.e("MonsterAR", "Camera open failed", e);
            releaseCamera();
            Toast.makeText(this, "Camera not available", Toast.LENGTH_LONG).show();
        }
    }
    private void releaseCamera() {
        if(monster!=null) monster.setRunning(false);
        if (camera != null) try { camera.setPreviewCallback(null); } catch (Exception ignored) {}
        if (tracker != null) { tracker.close(); tracker = null; }
        if (monster != null) { monster.updateMarker(false,0,0,0,0); monster.setRegion(-1,0,0,0); }
        if (preview != null) {
            preview.setCamera(null);
            container.removeView(preview);
            preview = null;
        }
        if (camera != null) {
            try { camera.stopPreview(); } catch (Exception ignored) {}
            try { camera.release(); } catch (Exception ignored) {}
            camera = null;
        }
    }
    @Override protected void onPause() {
        releaseCamera();
        super.onPause();
    }
}
