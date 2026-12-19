package com.cybershield.ai.models;

/**
 * Security notification or recommendation shown on the CyberShield Dashboard.
 */
public class SecurityAlert {
    private long id;
    private String title;
    private String description;
    private String severity; // INFO, WARNING, CRITICAL
    private boolean isDemo;
    private long timestamp;

    public SecurityAlert() {}

    public SecurityAlert(String title, String description, String severity, boolean isDemo, long timestamp) {
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.isDemo = isDemo;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public boolean isDemo() { return isDemo; }
    public void setDemo(boolean demo) { isDemo = demo; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
