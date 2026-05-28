package com.sdavis.androidposengine;

import android.content.Context;
import android.media.Image;

import androidx.annotation.OptIn;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseDetection;
import com.google.mlkit.vision.pose.PoseDetector;
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PoseCameraEngine {

    public interface PoseListener {
        void onPose(Pose pose);
    }

    private PoseListener poseListener;

    private int lensFacing = CameraSelector.LENS_FACING_BACK;

    private final PoseDetector detector;
    private ProcessCameraProvider cameraProvider;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public PoseCameraEngine() {

        PoseDetectorOptions options =
                new PoseDetectorOptions.Builder()
                        .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                        .build();

        detector = PoseDetection.getClient(options);
    }

    public void setPoseListener(PoseListener l) {
        this.poseListener = l;
    }

    public void setCameraLens(int lens) {
        this.lensFacing = lens;
    }

    public String getVersion() { return "0.0.1"; }

    public void start(Context context, LifecycleOwner owner, Preview preview) {

        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(context);

        future.addListener(() -> {
            try {
                cameraProvider = future.get();

                ImageAnalysis analysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                                )
                                .build();

                // ✅ analysis stays on background thread
                analysis.setAnalyzer(executor, this::analyze);

                CameraSelector selector =
                        new CameraSelector.Builder()
                                .requireLensFacing(lensFacing)
                                .build();

                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        owner,
                        selector,
                        preview,
                        analysis
                );

            } catch (Exception e) {
                e.printStackTrace();
            }

// ✅ THIS is the important fix
        }, androidx.core.content.ContextCompat.getMainExecutor(context));
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void analyze(ImageProxy imageProxy) {

        Image mediaImage = imageProxy.getImage();

        if (mediaImage == null) {
            imageProxy.close();
            return;
        }

        InputImage image =
                InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.getImageInfo().getRotationDegrees()
                );

        detector.process(image)
                .addOnSuccessListener(executor, pose -> {
                    if (poseListener != null) {
                        poseListener.onPose(pose);
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
    }

    public void stop() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }

        executor.shutdown();
    }
}