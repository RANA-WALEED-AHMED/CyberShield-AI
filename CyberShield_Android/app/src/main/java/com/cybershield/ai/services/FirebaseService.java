package com.cybershield.ai.services;

import android.content.Context;

import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.models.ScanResult;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Safe wrapper for Firebase Authentication and Cloud Firestore.
 * Checks whether Firebase is initialized (google-services.json present) and
 * cleanly degrades without crashing when running in Local Demo Mode.
 */
public class FirebaseService {

    private final boolean firebaseAvailable;

    public FirebaseService(Context context) {
        boolean ready = false;
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp app = FirebaseApp.initializeApp(context);
                ready = (app != null);
            } else {
                ready = true;
            }
        } catch (Exception ignored) {
            ready = false;
        }
        this.firebaseAvailable = ready;
    }

    public boolean isFirebaseAvailable() {
        return firebaseAvailable;
    }

    public FirebaseAuth getAuthOrNull() {
        if (!firebaseAvailable) return null;
        try {
            return FirebaseAuth.getInstance();
        } catch (Exception e) {
            return null;
        }
    }

    public void syncScanResult(String uid, ScanResult scanResult) {
        if (!firebaseAvailable || uid == null || uid.isEmpty()) return;
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> doc = new HashMap<>();
            doc.put("target", scanResult.getTarget());
            doc.put("scanType", scanResult.getScanType());
            doc.put("status", scanResult.getStatus());
            doc.put("riskScore", scanResult.getRiskScore());
            doc.put("apiSource", scanResult.getApiSource());
            doc.put("isDemo", scanResult.isDemo());
            doc.put("explanation", scanResult.getExplanation());
            doc.put("timestamp", scanResult.getTimestamp());
            db.collection("users").document(uid)
                    .collection("scan_history")
                    .add(doc);
        } catch (Exception ignored) {
            // Local SQLite already persisted the scan result.
        }
    }

    public void syncChatMessage(String uid, ChatMessage message) {
        if (!firebaseAvailable || uid == null || uid.isEmpty()) return;
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> doc = new HashMap<>();
            doc.put("conversationId", message.getConversationId());
            doc.put("role", message.getRole());
            doc.put("content", message.getContent());
            doc.put("sourceLabel", message.getSourceLabel());
            doc.put("timestamp", message.getTimestamp());
            db.collection("users").document(uid)
                    .collection("chat_history")
                    .add(doc);
        } catch (Exception ignored) {
            // Local SQLite already persisted the chat message.
        }
    }
}
