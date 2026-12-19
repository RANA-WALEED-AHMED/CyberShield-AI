package com.cybershield.ai.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Custom Canvas arc gauge displaying scan/hygiene check summary clearly without fabricated device claims.
 */
public class ThreatGaugeView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();

    private int percentage = 85;
    private String label = "Check Activity";
    private int accentColor = Color.parseColor("#00E5FF");

    public ThreatGaugeView(Context context) {
        super(context);
        init();
    }

    public ThreatGaugeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(22f);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(Color.parseColor("#26354D"));

        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeWidth(22f);
        arcPaint.setStrokeCap(Paint.Cap.ROUND);
        arcPaint.setColor(accentColor);

        scorePaint.setColor(Color.parseColor("#38BDF8"));
        scorePaint.setTextAlign(Paint.Align.CENTER);
        scorePaint.setTextSize(54f);
        scorePaint.setFakeBoldText(true);

        labelPaint.setColor(Color.parseColor("#94A3B8"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(24f);
    }

    public void setStatus(int percent, String label, int color) {
        this.percentage = Math.max(0, Math.min(100, percent));
        this.label = label != null ? label : "Hygiene";
        this.accentColor = color;
        arcPaint.setColor(color);
        scorePaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float pad = 28f;
        float size = Math.min(w, h) - pad * 2;
        float left = (w - size) / 2f;
        float top = (h - size) / 2f;
        arcBounds.set(left, top, left + size, top + size);

        canvas.drawArc(arcBounds, 135f, 270f, false, trackPaint);
        float sweep = 270f * (percentage / 100f);
        canvas.drawArc(arcBounds, 135f, sweep, false, arcPaint);

        canvas.drawText(percentage + "%", w / 2f, h / 2f + 12f, scorePaint);
        canvas.drawText(label, w / 2f, h / 2f + 46f, labelPaint);
    }
}
