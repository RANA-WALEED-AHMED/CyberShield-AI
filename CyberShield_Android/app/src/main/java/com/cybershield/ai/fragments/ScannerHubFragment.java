package com.cybershield.ai.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.cybershield.ai.R;
import com.cybershield.ai.activities.CameraScannerActivity;
import com.cybershield.ai.activities.SecurityReportsActivity;
import com.cybershield.ai.camera.QrAndOcrAnalyzer;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.repositories.ThreatRepository;
import com.cybershield.ai.security.FileHashUtils;
import com.cybershield.ai.security.UrlHeuristicAnalyzer;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Threat Scanner Hub integrating URL Scanner, Phishing Detector, Screenshot OCR,
 * SHA-256 File Reputation Checker, and Smart Camera Scanner launcher.
 */
public class ScannerHubFragment extends Fragment {

    private TextInputEditText etUrlInput;
    private TextInputEditText etPhishingInput;
    private ProgressBar progressScanner;
    private LinearLayout cardScanResult;
    private TextView tvResultBadge;
    private TextView tvResultSource;
    private TextView tvResultBody;

    private ThreatRepository threatRepository;
    private QrAndOcrAnalyzer ocrAnalyzer;

    private final ActivityResultLauncher<String> pickScreenshotLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::analyzeScreenshotViaOcr);

    private final ActivityResultLauncher<String[]> pickFileLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::confirmAndHashFile);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_scanner_hub, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        threatRepository = new ThreatRepository(requireContext());
        ocrAnalyzer = new QrAndOcrAnalyzer();

        etUrlInput = view.findViewById(R.id.etUrlInput);
        etPhishingInput = view.findViewById(R.id.etPhishingInput);
        progressScanner = view.findViewById(R.id.progressScanner);
        cardScanResult = view.findViewById(R.id.cardScanResult);
        tvResultBadge = view.findViewById(R.id.tvResultBadge);
        tvResultSource = view.findViewById(R.id.tvResultSource);
        tvResultBody = view.findViewById(R.id.tvResultBody);

        MaterialButton btnOpenCamera = view.findViewById(R.id.btnOpenCameraScanner);
        MaterialButton btnScanUrl = view.findViewById(R.id.btnScanUrl);
        MaterialButton btnAnalyzePhishing = view.findViewById(R.id.btnAnalyzePhishing);
        MaterialButton btnPickScreenshot = view.findViewById(R.id.btnPickScreenshotScan);
        MaterialButton btnSelectFile = view.findViewById(R.id.btnSelectFileHash);
        MaterialButton btnViewReports = view.findViewById(R.id.btnViewAllReports);

        btnOpenCamera.setOnClickListener(v -> startActivity(new Intent(requireContext(), CameraScannerActivity.class)));
        btnViewReports.setOnClickListener(v -> startActivity(new Intent(requireContext(), SecurityReportsActivity.class)));

        btnScanUrl.setOnClickListener(v -> {
            String rawUrl = etUrlInput.getText() != null ? etUrlInput.getText().toString().trim() : "";
            if (!UrlHeuristicAnalyzer.isValidUrlFormat(rawUrl)) {
                etUrlInput.setError("Enter a valid domain or URL (e.g. https://example.com)");
                return;
            }
            progressScanner.setVisibility(View.VISIBLE);
            threatRepository.scanUrl(rawUrl, "URL_SCAN", new ApiCallback<ScanResult>() {
                @Override
                public void onSuccess(ScanResult result) {
                    progressScanner.setVisibility(View.GONE);
                    renderResult(result);
                }

                @Override
                public void onError(String errorMessage) {
                    progressScanner.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnAnalyzePhishing.setOnClickListener(v -> {
            String msg = etPhishingInput.getText() != null ? etPhishingInput.getText().toString().trim() : "";
            if (msg.length() < 4) {
                etPhishingInput.setError("Paste suspicious message text first");
                return;
            }
            progressScanner.setVisibility(View.VISIBLE);
            threatRepository.analyzePhishing(msg, new ApiCallback<ScanResult>() {
                @Override
                public void onSuccess(ScanResult result) {
                    progressScanner.setVisibility(View.GONE);
                    renderResult(result);
                }

                @Override
                public void onError(String errorMessage) {
                    progressScanner.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnPickScreenshot.setOnClickListener(v -> pickScreenshotLauncher.launch("image/*"));
        btnSelectFile.setOnClickListener(v -> pickFileLauncher.launch(new String[]{"*/*"}));
    }

    private void analyzeScreenshotViaOcr(Uri uri) {
        if (uri == null) return;
        progressScanner.setVisibility(View.VISIBLE);
        ocrAnalyzer.extractTextFromUri(requireContext(), uri, new QrAndOcrAnalyzer.DetectionListener() {
            @Override
            public void onQrDetected(String rawValue) {}

            @Override
            public void onTextDetected(String extractedText) {
                if (extractedText == null || extractedText.trim().isEmpty()) {
                    progressScanner.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), "No readable text found in screenshot.", Toast.LENGTH_SHORT).show();
                    return;
                }
                etPhishingInput.setText(extractedText.trim());
                threatRepository.analyzePhishing(extractedText.trim(), new ApiCallback<ScanResult>() {
                    @Override
                    public void onSuccess(ScanResult result) {
                        progressScanner.setVisibility(View.GONE);
                        renderResult(result);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        progressScanner.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onError(String message) {
                progressScanner.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmAndHashFile(Uri uri) {
        if (uri == null) return;
        String fileName = FileHashUtils.getFileName(requireContext(), uri);
        long fileSize = FileHashUtils.getFileSize(requireContext(), uri);

        new AlertDialog.Builder(requireContext())
                .setTitle("Privacy-Safe File Check")
                .setMessage("CyberShield will compute the SHA-256 hash of '" + fileName
                        + "' locally on your phone and query only that hash. Your file itself is NEVER uploaded. Proceed?")
                .setPositiveButton("Check Hash", (d, w) -> {
                    progressScanner.setVisibility(View.VISIBLE);
                    try {
                        String sha256 = FileHashUtils.computeSha256(requireContext(), uri);
                        threatRepository.checkFileHash(sha256, fileName, fileSize, new ApiCallback<ScanResult>() {
                            @Override
                            public void onSuccess(ScanResult result) {
                                progressScanner.setVisibility(View.GONE);
                                renderResult(result);
                            }

                            @Override
                            public void onError(String errorMessage) {
                                progressScanner.setVisibility(View.GONE);
                                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        progressScanner.setVisibility(View.GONE);
                        Toast.makeText(requireContext(), "Hashing failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void renderResult(ScanResult r) {
        cardScanResult.setVisibility(View.VISIBLE);
        tvResultBadge.setText(r.getDisplayStatus() + " (" + r.getRiskScore() + "/100)");

        int colorRes = R.color.cs_unknown_slate;
        if (ScanResult.STATUS_HIGH_RISK.equals(r.getStatus())) colorRes = R.color.cs_danger_red;
        else if (ScanResult.STATUS_SUSPICIOUS.equals(r.getStatus())) colorRes = R.color.cs_warning_amber;
        else if (ScanResult.STATUS_SAFE_LOOKING.equals(r.getStatus())) colorRes = R.color.cs_safe_green;
        tvResultBadge.setTextColor(ContextCompat.getColor(requireContext(), colorRes));

        tvResultSource.setText("Source: " + r.getApiSource() + (r.isDemo() ? " (Demo / Local Mode)" : ""));

        StringBuilder sb = new StringBuilder();
        sb.append("Target: ").append(r.getTarget()).append("\n\nIndicators:\n");
        for (String ind : r.getIndicators()) {
            sb.append("• ").append(ind).append("\n");
        }
        sb.append("\nExplanation:\n").append(r.getExplanation()).append("\n\nRecommended Actions:\n");
        for (String rec : r.getRecommendations()) {
            sb.append("• ").append(rec).append("\n");
        }
        tvResultBody.setText(sb.toString().trim());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ocrAnalyzer != null) ocrAnalyzer.close();
    }
}
