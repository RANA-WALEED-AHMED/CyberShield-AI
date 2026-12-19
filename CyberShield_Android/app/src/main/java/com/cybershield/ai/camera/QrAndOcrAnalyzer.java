package com.cybershield.ai.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageProxy;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * Google ML Kit computer vision helper for CameraX QR code scanning and OCR text extraction.
 */
public class QrAndOcrAnalyzer {

    public interface DetectionListener {
        void onQrDetected(String rawValue);
        void onTextDetected(String extractedText);
        void onError(String message);
    }

    private final BarcodeScanner barcodeScanner;
    private final TextRecognizer textRecognizer;

    public QrAndOcrAnalyzer() {
        BarcodeScannerOptions qrOptions = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_ALL_FORMATS)
                .build();
        this.barcodeScanner = BarcodeScanning.getClient(qrOptions);
        this.textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    public void analyzeFrameForQr(ImageProxy imageProxy, DetectionListener listener) {
        if (imageProxy.getImage() == null) {
            imageProxy.close();
            return;
        }
        InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
        );
        barcodeScanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    if (barcodes != null && !barcodes.isEmpty()) {
                        String raw = barcodes.get(0).getRawValue();
                        if (raw != null && !raw.trim().isEmpty()) {
                            listener.onQrDetected(raw.trim());
                        }
                    }
                })
                .addOnFailureListener(e -> listener.onError("QR scan error: " + e.getMessage()))
                .addOnCompleteListener(task -> imageProxy.close());
    }

    public void extractTextFromBitmap(Bitmap bitmap, DetectionListener listener) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        textRecognizer.process(image)
                .addOnSuccessListener(visionText -> listener.onTextDetected(visionText.getText()))
                .addOnFailureListener(e -> listener.onError("OCR error: " + e.getMessage()));
    }

    public void extractTextFromUri(Context context, Uri uri, DetectionListener listener) {
        try {
            InputImage image = InputImage.fromFilePath(context, uri);
            textRecognizer.process(image)
                    .addOnSuccessListener(visionText -> listener.onTextDetected(visionText.getText()))
                    .addOnFailureListener(e -> listener.onError("Gallery OCR error: " + e.getMessage()));
        } catch (Exception e) {
            listener.onError("Unable to load selected image: " + e.getMessage());
        }
    }

    public void scanQrFromUri(Context context, Uri uri, DetectionListener listener) {
        try {
            InputImage image = InputImage.fromFilePath(context, uri);
            barcodeScanner.process(image)
                    .addOnSuccessListener(barcodes -> {
                        if (barcodes != null && !barcodes.isEmpty() && barcodes.get(0).getRawValue() != null) {
                            listener.onQrDetected(barcodes.get(0).getRawValue());
                        } else {
                            listener.onError("No QR code found in the selected image.");
                        }
                    })
                    .addOnFailureListener(e -> listener.onError("QR scan failed: " + e.getMessage()));
        } catch (Exception e) {
            listener.onError("Unable to read image: " + e.getMessage());
        }
    }

    public void close() {
        barcodeScanner.close();
        textRecognizer.close();
    }
}
