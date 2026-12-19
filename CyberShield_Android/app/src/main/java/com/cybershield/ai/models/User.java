package com.cybershield.ai.models;

/**
 * Represents an authenticated or local demo CyberShield AI user.
 */
public class User {
    private String uid;
    private String fullName;
    private String email;
    private boolean isDemoAccount;
    private long createdAt;

    public User() {}

    public User(String uid, String fullName, String email, boolean isDemoAccount, long createdAt) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.isDemoAccount = isDemoAccount;
        this.createdAt = createdAt;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isDemoAccount() { return isDemoAccount; }
    public void setDemoAccount(boolean demoAccount) { isDemoAccount = demoAccount; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
