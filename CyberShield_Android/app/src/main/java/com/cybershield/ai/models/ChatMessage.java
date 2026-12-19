package com.cybershield.ai.models;

/**
 * Represents a single chat message inside the Cyber AI Assistant conversation.
 */
public class ChatMessage {
    public static final String ROLE_USER = "user";
    public static final String ROLE_AI = "model";

    private long id;
    private String conversationId;
    private String role;
    private String content;
    private String sourceLabel; // GEMINI_API, DEMO_MODE, LOCAL_OFFLINE, SAFETY_GUARDRAIL
    private String attachmentSummary;
    private long timestamp;
    private boolean isError;

    public ChatMessage() {}

    public ChatMessage(String conversationId, String role, String content, String sourceLabel, long timestamp) {
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.sourceLabel = sourceLabel;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getSourceLabel() { return sourceLabel; }
    public void setSourceLabel(String sourceLabel) { this.sourceLabel = sourceLabel; }

    public String getAttachmentSummary() { return attachmentSummary; }
    public void setAttachmentSummary(String attachmentSummary) { this.attachmentSummary = attachmentSummary; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public boolean isError() { return isError; }
    public void setError(boolean error) { isError = error; }
}
