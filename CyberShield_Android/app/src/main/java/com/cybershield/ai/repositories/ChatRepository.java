package com.cybershield.ai.repositories;

import android.content.Context;

import com.cybershield.ai.ai.CyberAiAssistant;
import com.cybershield.ai.database.CyberShieldDbHelper;
import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.models.User;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.services.FirebaseService;
import com.cybershield.ai.utils.PrefsManager;

import java.util.List;

/**
 * Coordinates conversation persistence (SQLite + optional Firestore) and AI Assistant queries.
 */
public class ChatRepository {

    private final CyberShieldDbHelper dbHelper;
    private final FirebaseService firebaseService;
    private final PrefsManager prefsManager;
    private final CyberAiAssistant aiAssistant;

    public ChatRepository(Context context) {
        this.dbHelper = CyberShieldDbHelper.getInstance(context);
        this.firebaseService = new FirebaseService(context);
        this.prefsManager = new PrefsManager(context);
        this.aiAssistant = new CyberAiAssistant(context);
    }

    public String getActiveConversationId() {
        return prefsManager.getActiveConversationId();
    }

    public String startNewConversation() {
        String id = "conv_" + System.currentTimeMillis();
        prefsManager.setActiveConversationId(id);
        return id;
    }

    public List<ChatMessage> getActiveMessages() {
        return dbHelper.getMessagesForConversation(getActiveConversationId());
    }

    public void clearActiveConversation() {
        dbHelper.clearConversation(getActiveConversationId());
    }

    public ChatMessage addLocalMessage(ChatMessage msg) {
        String convoId = getActiveConversationId();
        msg.setConversationId(convoId);
        dbHelper.insertChatMessage(msg);
        User user = prefsManager.getCurrentUser();
        if (user != null && !user.isDemoAccount()) {
            firebaseService.syncChatMessage(user.getUid(), msg);
        }
        return msg;
    }

    public void sendMessageToAi(String text, ApiCallback<ChatMessage> callback) {
        List<ChatMessage> history = getActiveMessages();
        ChatMessage userMsg = new ChatMessage(
                getActiveConversationId(),
                ChatMessage.ROLE_USER,
                text,
                "USER",
                System.currentTimeMillis()
        );
        addLocalMessage(userMsg);

        aiAssistant.ask(text, history, prefsManager.getAiLanguage(), new ApiCallback<ChatMessage>() {
            @Override
            public void onSuccess(ChatMessage aiReply) {
                addLocalMessage(aiReply);
                callback.onSuccess(aiReply);
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }

    public void analyzeImageWithAi(String base64, String mimeType, String prompt, ApiCallback<ChatMessage> callback) {
        ChatMessage userMsg = new ChatMessage(
                getActiveConversationId(),
                ChatMessage.ROLE_USER,
                "[Attached Image/Screenshot] " + prompt,
                "USER",
                System.currentTimeMillis()
        );
        addLocalMessage(userMsg);

        aiAssistant.analyzeImage(base64, mimeType, prompt, prefsManager.getAiLanguage(), new ApiCallback<ChatMessage>() {
            @Override
            public void onSuccess(ChatMessage aiReply) {
                addLocalMessage(aiReply);
                callback.onSuccess(aiReply);
            }

            @Override
            public void onError(String errorMessage) {
                callback.onError(errorMessage);
            }
        });
    }
}
