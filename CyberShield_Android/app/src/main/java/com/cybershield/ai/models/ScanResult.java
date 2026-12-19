package com.cybershield.ai.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the structured outcome of any URL, Phishing, QR, or File Hash security scan.
 */
public class ScanResult {
    public static final String STATUS_SAFE_LOOKING = "SAFE_LOOKING";
    public static final String STATUS_SUSPICIOUS = "SUSPICIOUS";
    public static final String STATUS_HIGH_RISK = "HIGH_RISK";
    public static final String STATUS_UNKNOWN = "UNKNOWN_UNVERIFIED";

    private long id;
    private String target;
    private String scanType; // URL_SCAN, PHISHING_TEXT, QR_SCAN, FILE_HASH, OCR_SCAN
    private String status;
    private int riskScore;
    private List<String> indicators = new ArrayList<>();
    private String explanation;
    private List<String> recommendations = new ArrayList<>();
    private String apiSource; // VIRUSTOTAL_API, GEMINI_AI, LOCAL_HEURISTICS, DEMO_MODE
    private boolean isDemo;
    private long timestamp;

    public ScanResult() {
        this.timestamp = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }

    public String getScanType() { return scanType; }
    public void setScanType(String scanType) { this.scanType = scanType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public List<String> getIndicators() { return indicators; }
    public void setIndicators(List<String> indicators) { this.indicators = indicators; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }

    public String getApiSource() { return apiSource; }
    public void setApiSource(String apiSource) { this.apiSource = apiSource; }

    public boolean isDemo() { return isDemo; }
    public void setDemo(boolean demo) { isDemo = demo; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getDisplayStatus() {
        if (STATUS_HIGH_RISK.equals(status)) return "High Risk Indicators";
        if (STATUS_SUSPICIOUS.equals(status)) return "Suspicious Indicators";
        if (STATUS_SAFE_LOOKING.equals(status)) return "Safe-Looking (Not Guaranteed)";
        return "Unknown / Unverified";
    }
}
