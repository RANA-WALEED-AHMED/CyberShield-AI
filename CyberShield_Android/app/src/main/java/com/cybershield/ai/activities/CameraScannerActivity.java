package com.cybershield.ai.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.cybershield.ai.R;
import com.cybershield.ai.ai.CyberAiAssistant;
import com.cybershield.ai.camera.QrAndOcrAnalyzer;
import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.repositories.ThreatRepository;
import com.cybershield.ai.security.UrlHeuristicAnalyzer;
import com.google.android.material.button.MaterialButton;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Smart Camera Scanner built with CameraX + Google ML Kit (QR & OCR) + Gemini Vision fallback.
 * Never opens decoded QR URLs automatically; analyzes destination first.
 */
public class CameraScannerActivity extends AppCompatActivity {

    private PreviewView previewView;
    private TextView tvStatusOverlay;
    private TextView tvResultTitle;
    private TextView tvResultBody;
    private ImageView imgPreview;
    private ProgressBar progressBar;
    private LinearLayout layoutActions;
    private MaterialButton btnOpenUrlSafely;
    private MaterialButton btnSendToAi;

    private QrAndOcrAnalyzer analyzer;
    private ThreatRepository threatRepository;
    private CyberAiAssistant aiAssistant;
    private ImageCapture imageCapture;
    private ExecutorService cameraExecutor;

    private String lastDetectedQr = null;
    private String lastExtractedPayload = null;
    private boolean qrAnalysisInFlight = false;

    private final ActivityResultLauncher<String> cameraPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) startCamera();
                else Toast.makeText(this, "Camera permission denied. You can still select Gallery Images.", Toast.LENGTH_LONG).show();
            });

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::handleGalleryImage);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera_scanner);

        previewView = findViewById(R.id.previewView);
        tvStatusOverlay = findViewById(R.id.tvCameraStatusOverlay);
        tvResultTitle = findViewById(R.id.tvCameraResultTitle);
        tvResultBody = findViewById(R.id.tvCameraResultBody);
        imgPreview = findViewById(R.id.imgSelectedPreview);
        progressBar = findViewById(R.id.progressCameraAnalysis);
        layoutActions = findViewById(R.id.layoutCameraResultActions);
        btnOpenUrlSafely = findViewById(R.id.btnOpenUrlSafely);
        btnSendToAi = findViewById(R.id.btnSendToAi);

        analyzer = new QrAndOcrAnalyzer();
        threatRepository = new ThreatRepository(this);
        aiAssistant = new CyberAiAssistant(this);
        cameraExecutor = Executors.newSingleThreadExecutor();

        findViewById(R.id.btnBackCamera).setOnClickListener(v -> finish());
        findViewById(R.id.btnCaptureOcr).setOnClickListener(v -> captureForOcr());
        findViewById(R.id.btnPickGalleryImage).setOnClickListener(v -> galleryLauncher.launch("image/*"));

        btnSendToAi.setOnClickListener(v -> {
            if (lastExtractedPayload == null || lastExtractedPayload.isEmpty()) return;
            progressBar.setVisibility(View.VISIBLE);
            aiAssistant.ask("Explain potential phishing or security risks in this scanned content:\n" + lastExtractedPayload,
                    null, "en", new ApiCallback<ChatMessage>() {
                        @Override
                        public void onSuccess(ChatMessage result) {
                            progressBar.setVisibility(View.GONE);
                            new AlertDialog.Builder(CameraScannerActivity.this)
                                    .setTitle("Cyber AI Explanation (" + result.getSourceLabel() + ")")
                                    .setMessage(result.getContent())
                                    .setPositiveButton("Close", null)
                                    .show();
                        }

                        @Override
                        public void onError(String errorMessage) {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(CameraScannerActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        btnOpenUrlSafely.setOnClickListener(v -> confirmAndOpenUrl());

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            cameraPermLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder().build();
                ImageAnalysis analysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();

                analysis.setAnalyzer(cameraExecutor, imageProxy -> {
                    if (qrAnalysisInFlight) {
                        imageProxy.close();
                        return;
                    }
                    analyzer.analyzeFrameForQr(imageProxy, new QrAndOcrAnalyzer.DetectionListener() {
                        @Override
                        public void onQrDetected(String rawValue) {
                            if (rawValue.equals(lastDetectedQr)) return;
                            lastDetectedQr = rawValue;
                            qrAnalysisInFlight = true;
                            runOnUiThread(() -> inspectQrDestination(rawValue));
                        }

                        @Override
                        public void onTextDetected(String extractedText) {}

                        @Override
                        public void onError(String message) {}
                    });
                });

                provider.unbindAll();
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture, analysis);
            } catch (Exception e) {
                tvStatusOverlay.setText("Camera unavailable — use Gallery Image");
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void inspectQrDestination(String rawValue) {
        lastExtractedPayload = rawValue;
        layoutActions.setVisibility(View.VISIBLE);
        boolean looksLikeUrl = UrlHeuristicAnalyzer.isValidUrlFormat(rawValue);
        btnOpenUrlSafely.setVisibility(looksLikeUrl ? View.VISIBLE : View.GONE);

        if (!looksLikeUrl) {
            qrAnalysisInFlight = false;
            tvResultTitle.setText("QR Decoded (Non-URL Text)");
            tvResultBody.setText(rawValue);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        tvResultTitle.setText("Analyzing QR Destination Before Opening...");
        threatRepository.scanUrl(rawValue, "QR_SCAN", new ApiCallback<ScanResult>() {
            @Override
            public void onSuccess(ScanResult r) {
                progressBar.setVisibility(View.GONE);
                qrAnalysisInFlight = false;
                tvResultTitle.setText("QR Security Result: " + r.getDisplayStatus());
                tvResultBody.setText("Destination: " + r.getTarget()
                        + "\nRisk Score: " + r.getRiskScore() + "/100 (" + r.getApiSource() + ")"
                        + "\nIndicators:\n• " + String.join("\n• ", r.getIndicators())
                        + "\n\nCyberShield never opens QR URLs automatically.");
            }

            @Override
            public void onError(String errorMessage) {
                progressBar.setVisibility(View.GONE);
                qrAnalysisInFlight = false;
            }
        });
    }

    private void captureForOcr() {
        if (imageCapture == null) {
            Toast.makeText(this, "Camera not initialized; use Gallery Image instead.", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        imageCapture.takePicture(ContextCompat.getMainExecutor(this), new ImageCapture.OnImageCapturedCallback() {
            @Override
            public void onCaptureSuccess(@NonNull ImageProxy image) {
                Bitmap bmp = imageProxyToBitmap(image);
                image.close();
                if (bmp == null) {
                    progressBar.setVisibility(View.GONE);
                    return;
                }
                imgPreview.setVisibility(View.VISIBLE);
                imgPreview.setImageBitmap(bmp);
                analyzer.extractTextFromBitmap(bmp, new QrAndOcrAnalyzer.DetectionListener() {
                    @Override
                    public void onQrDetected(String rawValue) {}

                    @Override
                    public void onTextDetected(String extractedText) {
                        analyzeOcrText(extractedText);
                    }

                    @Override
                    public void onError(String message) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(CameraScannerActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(CameraScannerActivity.this, "Capture error: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleGalleryImage(Uri uri) {
        if (uri == null) return;
        progressBar.setVisibility(View.VISIBLE);
        imgPreview.setVisibility(View.VISIBLE);
        imgPreview.setImageURI(uri);

        analyzer.extractTextFromUri(this, uri, new QrAndOcrAnalyzer.DetectionListener() {
            @Override
            public void onQrDetected(String rawValue) {}

            @Override
            public void onTextDetected(String extractedText) {
                if (extractedText != null && !extractedText.trim().isEmpty()) {
                    analyzeOcrText(extractedText);
                } else {
                    // Run Gemini Vision analysis on image when OCR has little text
                    runVisionOnUri(uri);
                }
            }

            @Override
            public void onError(String message) {
                runVisionOnUri(uri);
            }
        });
    }

    private void analyzeOcrText(String extractedText) {
        if (extractedText == null || extractedText.trim().isEmpty()) {
            progressBar.setVisibility(View.GONE);
            tvResultTitle.setText("No text recognized");
            tvResultBody.setText("Try capturing closer or picking a clearer screenshot.");
            return;
        }
        lastExtractedPayload = extractedText.trim();
        layoutActions.setVisibility(View.VISIBLE);
        btnOpenUrlSafely.setVisibility(View.GONE);

        threatRepository.analyzePhishing(lastExtractedPayload, new ApiCallback<ScanResult>() {
            @Override
            public void onSuccess(ScanResult r) {
                progressBar.setVisibility(View.GONE);
                tvResultTitle.setText("OCR Phishing Analysis: " + r.getDisplayStatus());
                tvResultBody.setText("Extracted Text:\n" + lastExtractedPayload
                        + "\n\nRisk Score: " + r.getRiskScore() + "/100"
                        + "\nIndicators:\n• " + String.join("\n• ", r.getIndicators()));
            }

            @Override
            public void onError(String errorMessage) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void runVisionOnUri(Uri uri) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            Bitmap bmp = BitmapFactory.decodeStream(is);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            if (bmp != null) bmp.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            String b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
            aiAssistant.analyzeImage(b64, "image/jpeg",
                    "Inspect this screenshot or image for scam, phishing, or fake login indicators.", "en",
                    new ApiCallback<ChatMessage>() {
                        @Override
                        public void onSuccess(ChatMessage result) {
                            progressBar.setVisibility(View.GONE);
                            tvResultTitle.setText("Vision AI Analysis (" + result.getSourceLabel() + ")");
                            tvResultBody.setText(result.getContent());
                        }

                        @Override
                        public void onError(String errorMessage) {
                            progressBar.setVisibility(View.GONE);
                            tvResultBody.setText("Vision error: " + errorMessage);
                        }
                    });
        } catch (Exception e) {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void confirmAndOpenUrl() {
        if (lastExtractedPayload == null) return;
        String safeUrl = UrlHeuristicAnalyzer.normalizeUrl(lastExtractedPayload);
        new AlertDialog.Builder(this)
                .setTitle("Confirm Opening External URL")
                .setMessage("Are you sure you trust this QR destination?\n\n" + safeUrl)
                .setPositiveButton("Open in Browser", (d, w) ->
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private Bitmap imageProxyToBitmap(ImageProxy image) {
        ByteBuffer buffer = image.getPlanes()[0].getBuffer();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (analyzer != null) analyzer.close();
        if (cameraExecutor != null) cameraExecutor.shutdown();
    }
}
