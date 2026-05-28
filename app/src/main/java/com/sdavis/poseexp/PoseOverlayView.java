package com.sdavis.poseexp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.TextureView;
import android.view.View;

import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseLandmark;

public class PoseOverlayView extends View {

    private Pose pose;
    private Matrix transform;

    private final float[] tmp = new float[2];

    private final Paint pointPaint = new Paint();
    private final Paint linePaint = new Paint();
    private final Paint textPaint = new Paint();

    public PoseOverlayView(Context c, AttributeSet a) {
        super(c, a);

        pointPaint.setStyle(Paint.Style.FILL);
        linePaint.setColor(Color.RED);
        linePaint.setStrokeWidth(5f);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(28f);
    }

    public void setPose(Pose p) {
        this.pose = p;
        invalidate();
    }

    public void setTransform(Matrix m) {
        this.transform = m;
        invalidate();
    }

    // TextureView-based transform approximation (UNO-friendly baseline)
    public void setTransformFromTexture(TextureView view) {

        Matrix m = new Matrix();

        float w = view.getWidth();
        float h = view.getHeight();

        m.setScale(1f, 1f); // placeholder: raw CV space assumption

        setTransform(m);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (pose == null) return;

        drawBone(canvas, PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER);
        drawBone(canvas, PoseLandmark.LEFT_SHOULDER, PoseLandmark.LEFT_ELBOW);
        drawBone(canvas, PoseLandmark.RIGHT_SHOULDER, PoseLandmark.RIGHT_ELBOW);

        for (PoseLandmark lm : pose.getAllPoseLandmarks()) {
            drawPoint(canvas, lm);
        }
    }

    private void drawPoint(Canvas canvas, PoseLandmark lm) {

        float x = lm.getPosition3D().getX();
        float y = lm.getPosition3D().getY();
        float z = lm.getPosition3D().getZ();

        float norm = (z + 150f) / 300f;
        int gray = (int)(Math.max(0, Math.min(1, norm)) * 255);

        pointPaint.setColor(Color.rgb(gray, gray, gray));

        canvas.drawCircle(x, y, 10f, pointPaint);

        canvas.drawText(
                String.format("%.1f", z),
                x + 10f,
                y - 10f,
                textPaint
        );
    }

    private void drawBone(Canvas canvas, int a, int b) {

        PoseLandmark l1 = pose.getPoseLandmark(a);
        PoseLandmark l2 = pose.getPoseLandmark(b);

        if (l1 == null || l2 == null) return;

        canvas.drawLine(
                l1.getPosition().x,
                l1.getPosition().y,
                l2.getPosition().x,
                l2.getPosition().y,
                linePaint
        );
    }
}