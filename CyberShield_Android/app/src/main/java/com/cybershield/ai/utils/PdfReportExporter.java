package com.cybershield.ai.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;

import androidx.core.content.FileProvider;

import com.cybershield.ai.models.ScanResult;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates real PDF Security Reports using Android's native PdfDocument API.
 */
public final class PdfReportExporter {

    private PdfReportExporter() {}

    public static File exportScanReportPdf(Context context, ScanResult result) throws IOException {
        File dir = new File(context.getFilesDir(), "reports");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create reports directory");
        }

        File pdfFile = new File(dir, "CyberShield_Report_" + System.currentTimeMillis() + ".pdf");
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint headerBg = new Paint();
        headerBg.setColor(Color.parseColor("#0F172A"));
        canvas.drawRect(0, 0, 595, 96, headerBg);

        Paint titlePaint = new Paint();
        titlePaint.setColor(Color.parseColor("#00E5FF"));
        titlePaint.setTextSize(22f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("CyberShield AI — Security Report", 36, 44, titlePaint);

        Paint subPaint = new Paint();
        subPaint.setColor(Color.WHITE);
        subPaint.setTextSize(11f);
        canvas.drawText("Your Personal Cybersecurity Guardian | Generated: "
                + DateTimeUtils.formatDateTime(System.currentTimeMillis()), 36, 70, subPaint);

        Paint heading = new Paint();
        heading.setColor(Color.parseColor("#1E293B"));
        heading.setTextSize(14f);
        heading.setFakeBoldText(true);

        Paint body = new Paint();
        body.setColor(Color.parseColor("#334155"));
        body.setTextSize(11.5f);

        int y = 132;
        y = drawLine(canvas, heading, "Scan Summary", y, 22);
        y = drawWrapped(canvas, body, "Target: " + result.getTarget(), 36, y, 520, 16);
        y = drawLine(canvas, body, "Scan Type: " + result.getScanType(), y, 18);
        y = drawLine(canvas, body, "Assessment Status: " + result.getDisplayStatus()
                + " (Risk Score: " + result.getRiskScore() + "/100)", y, 18);
        y = drawLine(canvas, body, "Verification Source: " + result.getApiSource()
                + (result.isDemo() ? " [DEMO / LOCAL MODE]" : " [LIVE CHECK]"), y, 18);
        y = drawLine(canvas, body, "Scan Timestamp: " + DateTimeUtils.formatDateTime(result.getTimestamp()), y, 26);

        y = drawLine(canvas, heading, "Observed Indicators", y, 20);
        if (result.getIndicators() != null && !result.getIndicators().isEmpty()) {
            for (String indicator : result.getIndicators()) {
                y = drawWrapped(canvas, body, "• " + indicator, 42, y, 510, 16);
            }
        } else {
            y = drawLine(canvas, body, "• No indicators recorded.", y, 18);
        }

        y += 10;
        y = drawLine(canvas, heading, "Explanation", y, 20);
        y = drawWrapped(canvas, body, result.getExplanation() != null ? result.getExplanation() : "N/A",
                36, y, 520, 16);

        y += 10;
        y = drawLine(canvas, heading, "Recommended Defensive Actions", y, 20);
        if (result.getRecommendations() != null) {
            for (String rec : result.getRecommendations()) {
                y = drawWrapped(canvas, body, "• " + rec, 42, y, 510, 16);
            }
        }

        y += 16;
        Paint disclaimer = new Paint();
        disclaimer.setColor(Color.parseColor("#64748B"));
        disclaimer.setTextSize(10f);
        drawWrapped(canvas, disclaimer,
                "Disclaimer: CyberShield AI never guarantees that any URL, message, or file is 100% safe. "
                        + "Results distinguish live API checks, local heuristics, and Demo Mode assessments.",
                36, Math.min(y, 780), 520, 14);

        document.finishPage(page);
        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            document.writeTo(fos);
        } finally {
            document.close();
        }
        return pdfFile;
    }

    public static File exportAcademyCertificatePdf(Context context, String learnerName,
                                                   int completedCount, int totalCount) throws IOException {
        File dir = new File(context.getFilesDir(), "reports");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Unable to create reports directory");
        }
        File pdfFile = new File(dir, "CyberShield_Academy_Certificate_" + System.currentTimeMillis() + ".pdf");
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(842, 595, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint bg = new Paint();
        bg.setColor(Color.parseColor("#070D19"));
        canvas.drawRect(0, 0, 842, 595, bg);

        Paint border = new Paint();
        border.setColor(Color.parseColor("#00E5FF"));
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(6f);
        canvas.drawRect(24, 24, 818, 571, border);

        Paint title = new Paint();
        title.setColor(Color.parseColor("#00E5FF"));
        title.setTextSize(32f);
        title.setFakeBoldText(true);
        title.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("CYBERSHIELD AI ACADEMY", 421, 130, title);

        Paint sub = new Paint();
        sub.setColor(Color.WHITE);
        sub.setTextSize(20f);
        sub.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Certificate of Cybersecurity Awareness Progress", 421, 180, sub);

        Paint namePaint = new Paint();
        namePaint.setColor(Color.parseColor("#38BDF8"));
        namePaint.setTextSize(30f);
        namePaint.setFakeBoldText(true);
        namePaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(learnerName, 421, 270, namePaint);

        Paint info = new Paint();
        info.setColor(Color.parseColor("#CBD5E1"));
        info.setTextSize(16f);
        info.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Completed " + completedCount + " of " + totalCount
                + " Cyber Academy Defensive Security Modules", 421, 335, info);
        canvas.drawText("Issued on " + DateTimeUtils.formatDateTime(System.currentTimeMillis()), 421, 385, info);
        canvas.drawText("CyberShield AI — Your Personal Cybersecurity Guardian", 421, 480, info);

        document.finishPage(page);
        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            document.writeTo(fos);
        } finally {
            document.close();
        }
        return pdfFile;
    }

    public static Uri getShareableUri(Context context, File file) {
        return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
    }

    private static int drawLine(Canvas c, Paint p, String text, int y, int step) {
        c.drawText(text, 36, y, p);
        return y + step;
    }

    private static int drawWrapped(Canvas c, Paint p, String text, int x, int y, int maxWidth, int lineHeight) {
        List<String> lines = wrapText(p, text, maxWidth);
        for (String line : lines) {
            if (y > 790) break;
            c.drawText(line, x, y, p);
            y += lineHeight;
        }
        return y + 4;
    }

    private static List<String> wrapText(Paint p, String text, int maxWidth) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        String[] words = text.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String w : words) {
            String candidate = current.length() == 0 ? w : current + " " + w;
            if (p.measureText(candidate) <= maxWidth) {
                current = new StringBuilder(candidate);
            } else {
                if (current.length() > 0) out.add(current.toString());
                current = new StringBuilder(w);
            }
        }
        if (current.length() > 0) out.add(current.toString());
        return out;
    }
}
