package com.cybershield.ai.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Animated futuristic audio waveform visualizer for the Voice Assistant screen.
 */
public class VoiceWaveformView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float[] levels = new float[16];
    private boolean active = false;
    private float phase = 0f;

    public VoiceWaveformView(Context context) {
        super(context);
        init();
    }

    public VoiceWaveformView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint.setColor(Color.parseColor("#00E5FF"));
        for (int i = 0; i < levels.length; i++) {
            levels[i] = 0.15f;
        }
    }

    public void setActive(boolean active) {
        this.active = active;
        if (!active) {
            for (int i = 0; i < levels.length; i++) levels[i] = 0.15f;
        }
        invalidate();
    }

    public void updateRms(float rmsdB) {
        float norm = Math.max(0.15f, Math.min(1.0f, (rmsdB + 2f) / 12f));
        phase += 0.45f;
        for (int i = 0; i < levels.length; i++) {
            double wave = 0.5 + 0.5 * Math.sin(phase + i * 0.65);
            levels[i] = Math.max(0.15f, (float) (norm * wave));
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float slot = w / levels.length;
        float barW = slot * 0.55f;

        if (active) {
            phase += 0.15f;
        }

        for (int i = 0; i < levels.length; i++) {
            float lvl = active ? levels[i] : 0.14f;
            float barH = Math.max(14f, h * 0.8f * lvl);
            float cx = slot * i + slot / 2f;
            float top = (h - barH) / 2f;
            barPaint.setColor(active ? Color.parseColor("#00E5FF") : Color.parseColor("#38BDF8"));
            rect.set(cx - barW / 2f, top, cx + barW / 2f, top + barH);
            canvas.drawRoundRect(rect, 10f, 10f, barPaint);
        }

        if (active) {
            postInvalidateDelayed(60L);
        }
    }
}
