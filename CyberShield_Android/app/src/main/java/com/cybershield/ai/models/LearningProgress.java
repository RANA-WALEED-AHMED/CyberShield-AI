package com.cybershield.ai.models;

/**
 * Tracks a user's completion, quiz score, and badge status per Cyber Academy category.
 */
public class LearningProgress {
    private String categoryId;
    private String categoryTitle;
    private boolean completed;
    private int bestScore;
    private int totalQuestions;
    private String badgeName;
    private long updatedAt;

    public LearningProgress() {}

    public LearningProgress(String categoryId, String categoryTitle, boolean completed,
                            int bestScore, int totalQuestions, String badgeName, long updatedAt) {
        this.categoryId = categoryId;
        this.categoryTitle = categoryTitle;
        this.completed = completed;
        this.bestScore = bestScore;
        this.totalQuestions = totalQuestions;
        this.badgeName = badgeName;
        this.updatedAt = updatedAt;
    }

    public String getCategoryId() { return categoryId; }
    public void setCategoryId(String categoryId) { this.categoryId = categoryId; }

    public String getCategoryTitle() { return categoryTitle; }
    public void setCategoryTitle(String categoryTitle) { this.categoryTitle = categoryTitle; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getBadgeName() { return badgeName; }
    public void setBadgeName(String badgeName) { this.badgeName = badgeName; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
