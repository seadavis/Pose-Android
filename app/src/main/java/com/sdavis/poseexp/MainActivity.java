package com.sdavis.poseexp;

import android.os.Bundle;
import android.view.TextureView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Preview;
import androidx.camera.core.CameraSelector;

import com.google.mlkit.vision.pose.Pose;
import com.sdavis.androidposengine.PoseCameraEngine;

public class MainActivity extends AppCompatActivity {

    private PoseCameraEngine engine;

    private TextureView textureView;
    private PoseOverlayView overlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textureView = findViewById(R.id.textureView);
        overlay = findViewById(R.id.overlay);

        engine = new PoseCameraEngine();

        engine.setCameraLens(CameraSelector.LENS_FACING_BACK);

        String version = engine.getVersion();
        engine.setPoseListener(this::onPose);

        Preview preview = new Preview.Builder().build();

        // Render camera into TextureView
        new CameraRenderer(textureView).attachToCamera(preview);

        engine.start(this, this, preview);
    }

    private void onPose(Pose pose) {
        runOnUiThread(() -> {
            overlay.setPose(pose);
            overlay.setTransformFromTexture(textureView);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        engine.stop();
    }
}