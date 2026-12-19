package com.cybershield.ai.repositories;

import android.content.Context;

import com.cybershield.ai.database.CyberShieldDbHelper;
import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.models.SecurityAlert;
import com.cybershield.ai.models.User;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.network.ApiClient;
import com.cybershield.ai.security.PhishingDetector;
import com.cybershield.ai.security.UrlHeuristicAnalyzer;
import com.cybershield.ai.services.FirebaseService;
import com.cybershield.ai.utils.PrefsManager;

import java.util.List;

/**
 * Coordinates Threat Scans (URL, Phishing, QR, File Hash) across remote backend + local heuristics + DB/Firestore.
 */
public class ThreatRepository {

    private final ApiClient apiClient;
    private final CyberShieldDbHelper dbHelper;
    private final FirebaseService firebaseService;
    private final PrefsManager prefsManager;

    public ThreatRepository(Context context) {
        this.apiClient = new ApiClient(context);
        this.dbHelper = CyberShieldDbHelper.getInstance(context);
        this.firebaseService = new FirebaseService(context);
        this.prefsManager = new PrefsManager(context);
    }

    public List<ScanResult> getScanHistory() {
        return dbHelper.getAllScanResults();
    }

    public List<SecurityAlert> getRecentAlerts() {
        return dbHelper.getRecentAlerts();
    }

    public void scanUrl(String url, String overrideType, ApiCallback<ScanResult> callback) {
        apiClient.scanUrl(url, new ApiCallback<ScanResult>() {
            @Override
            public void onSuccess(ScanResult result) {
                if (overrideType != null) result.setScanType(overrideType);
                persistScan(result);
                callback.onSuccess(result);
            }

            @Override
            public void onError(String errorMessage) {
                ScanResult local = UrlHeuristicAnalyzer.analyze(url, overrideType != null ? overrideType : "URL_SCAN");
                local.getIndicators().add("Backend offline (" + errorMessage + "); ran on-device URL heuristics.");
                persistScan(local);
                callback.onSuccess(local);
            }
        });
    }

    public void analyzePhishing(String text, ApiCallback<ScanResult> callback) {
        apiClient.analyzePhishing(text, prefsManager.getAiLanguage(), new ApiCallback<ScanResult>() {
            @Override
            public void onSuccess(ScanResult result) {
                persistScan(result);
                callback.onSuccess(result);
            }

            @Override
            public void onError(String errorMessage) {
                ScanResult local = PhishingDetector.analyzeText(text);
                local.getIndicators().add("Backend offline (" + errorMessage + "); ran on-device phishing detector.");
                persistScan(local);
                callback.onSuccess(local);
            }
        });
    }

    public void checkFileHash(String sha256, String fileName, long fileSize, ApiCallback<ScanResult> callback) {
        apiClient.checkFileHash(sha256, fileName, fileSize, new ApiCallback<ScanResult>() {
            @Override
            public void onSuccess(ScanResult result) {
                persistScan(result);
                callback.onSuccess(result);
            }

            @Override
            public void onError(String errorMessage) {
                ScanResult local = new ScanResult();
                local.setTarget(fileName + " (" + sha256.substring(0, 12) + "...)");
                local.setScanType("FILE_HASH");
                local.setStatus(ScanResult.STATUS_UNKNOWN);
                local.setRiskScore(fileName.toLowerCase().endsWith(".apk") ? 25 : 0);
                local.setApiSource("LOCAL_HEURISTICS");
                local.setDemo(true);
                local.getIndicators().add("SHA-256 computed on device: " + sha256);
                local.getIndicators().add("Backend offline (" + errorMessage + "); VirusTotal hash lookup unavailable.");
                local.setExplanation("Private file bytes were NOT uploaded. Connect backend with VIRUSTOTAL_API_KEY for reputation lookup.");
                local.getRecommendations().add("Only install APKs from trusted verified sources.");
                persistScan(local);
                callback.onSuccess(local);
            }
        });
    }

    private void persistScan(ScanResult result) {
        dbHelper.insertScanResult(result);
        if (ScanResult.STATUS_HIGH_RISK.equals(result.getStatus())
                || ScanResult.STATUS_SUSPICIOUS.equals(result.getStatus())) {
            dbHelper.addAlert(new SecurityAlert(
                    result.getScanType() + ": " + result.getDisplayStatus(),
                    "Target: " + result.getTarget(),
                    ScanResult.STATUS_HIGH_RISK.equals(result.getStatus()) ? "CRITICAL" : "WARNING",
                    result.isDemo(),
                    System.currentTimeMillis()
            ));
        }
        User user = prefsManager.getCurrentUser();
        if (user != null && !user.isDemoAccount()) {
            firebaseService.syncScanResult(user.getUid(), result);
        }
    }
}
