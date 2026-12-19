package com.cybershield.ai.models;

import java.util.List;

/**
 * Represents a Cyber Academy learning category with full lesson text and quiz bank.
 */
public class LessonModule {
    private final String id;
    private final String title;
    private final String subtitle;
    private final String badgeName;
    private final String lessonContent;
    private final List<QuizQuestion> questions;

    public LessonModule(String id, String title, String subtitle, String badgeName,
                        String lessonContent, List<QuizQuestion> questions) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.badgeName = badgeName;
        this.lessonContent = lessonContent;
        this.questions = questions;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public String getBadgeName() { return badgeName; }
    public String getLessonContent() { return lessonContent; }
    public List<QuizQuestion> getQuestions() { return questions; }
}
