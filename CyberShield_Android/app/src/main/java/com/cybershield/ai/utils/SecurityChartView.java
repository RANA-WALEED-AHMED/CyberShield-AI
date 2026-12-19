package com.cybershield.ai.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Custom Canvas bar chart visualizing scan counts across URL, Phishing, QR, and File Hash modules.
 */
public class SecurityChartView extends View {

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    private int[] values = new int[]{2, 1, 1, 0};
    private String[] labels = new String[]{"URL", "Phish", "QR", "File"};
    private final int[] colors = new int[]{
            Color.parseColor("#00E5FF"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#38BDF8"),
            Color.parseColor("#10B981")
    };

    public SecurityChartView(Context context) {
        super(context);
        init();
    }

    public SecurityChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint.setColor(Color.parseColor("#26354D"));
        gridPaint.setStrokeWidth(2f);

        textPaint.setColor(Color.parseColor("#94A3B8"));
        textPaint.setTextSize(26f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(Color.parseColor("#38BDF8"));
        valuePaint.setTextSize(26f);
        valuePaint.setFakeBoldText(true);
        valuePaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(int urlCount, int phishingCount, int qrCount, int fileCount) {
        values = new int[]{urlCount, phishingCount, qrCount, fileCount};
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float bottomPad = 48f;
        float topPad = 36f;
        float chartHeight = h - bottomPad - topPad;

        canvas.drawLine(24f, h - bottomPad, w - 24f, h - bottomPad, gridPaint);

        int max = 1;
        for (int v : values) {
            if (v > max) max = v;
        }

        float slotW = (w - 48f) / values.length;
        float barW = Math.min(64f, slotW * 0.5f);

        for (int i = 0; i < values.length; i++) {
            float cx = 24f + slotW * i + slotW / 2f;
            float ratio = (float) values[i] / max;
            float barH = Math.max(10f, chartHeight * ratio);
            float top = (h - bottomPad) - barH;

            barPaint.setColor(colors[i % colors.length]);
            barRect.set(cx - barW / 2f, top, cx + barW / 2f, h - bottomPad);
            canvas.drawRoundRect(barRect, 14f, 14f, barPaint);

            canvas.drawText(String.valueOf(values[i]), cx, top - 10f, valuePaint);
            canvas.drawText(labels[i], cx, h - 14f, textPaint);
        }
    }
}
