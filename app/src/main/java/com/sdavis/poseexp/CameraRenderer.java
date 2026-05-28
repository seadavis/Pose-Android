package com.sdavis.poseexp;

import android.graphics.SurfaceTexture;
import android.view.Surface;
import android.view.TextureView;

import androidx.camera.core.Preview;

public class CameraRenderer {

    private final TextureView textureView;

    public CameraRenderer(TextureView textureView) {
        this.textureView = textureView;
    }

    public void attachToCamera(Preview preview) {

        textureView.setSurfaceTextureListener(
                new TextureView.SurfaceTextureListener() {

                    @Override
                    public void onSurfaceTextureAvailable(
                            SurfaceTexture surface,
                            int width,
                            int height
                    ) {
                        Surface cameraSurface = new Surface(surface);

                        preview.setSurfaceProvider(request -> {
                            request.provideSurface(
                                    cameraSurface,
                                    Runnable::run,
                                    result -> {}
                            );
                        });
                    }

                    @Override public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) {}
                    @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture s) { return true; }
                    @Override public void onSurfaceTextureUpdated(SurfaceTexture s) {}
                });
    }
}
