package com.cybershield.ai.models;

/**
 * Exportable and persisted Security Report wrapper around a ScanResult.
 */
public class ThreatReport {
    private long reportId;
    private String title;
    private ScanResult scanResult;
    private String aiSummary;
    private long generatedAt;

    public ThreatReport() {
        this.generatedAt = System.currentTimeMillis();
    }

    public ThreatReport(long reportId, String title, ScanResult scanResult, String aiSummary, long generatedAt) {
        this.reportId = reportId;
        this.title = title;
        this.scanResult = scanResult;
        this.aiSummary = aiSummary;
        this.generatedAt = generatedAt;
    }

    public long getReportId() { return reportId; }
    public void setReportId(long reportId) { this.reportId = reportId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public ScanResult getScanResult() { return scanResult; }
    public void setScanResult(ScanResult scanResult) { this.scanResult = scanResult; }

    public String getAiSummary() { return aiSummary; }
    public void setAiSummary(String aiSummary) { this.aiSummary = aiSummary; }

    public long getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(long generatedAt) { this.generatedAt = generatedAt; }
}
