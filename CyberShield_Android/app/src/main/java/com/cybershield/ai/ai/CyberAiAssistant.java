package com.cybershield.ai.ai;

import android.content.Context;

import com.cybershield.ai.models.ChatMessage;
import com.cybershield.ai.network.ApiCallback;
import com.cybershield.ai.network.ApiClient;
import com.cybershield.ai.security.PhishingDetector;
import com.cybershield.ai.security.UrlHeuristicAnalyzer;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Coordinates the Cyber AI Assistant: routes requests to the FastAPI Gemini backend,
 * enforces defensive safety guardrails locally, and provides an honest labeled Demo/Offline fallback.
 */
public class CyberAiAssistant {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s]+");
    private final ApiClient apiClient;

    public CyberAiAssistant(Context context) {
        this.apiClient = new ApiClient(context);
    }

    public void ask(String userPrompt, List<ChatMessage> history, String language,
                    ApiCallback<ChatMessage> callback) {
        if (isOffensiveQuery(userPrompt)) {
            String msg = "ur".equals(language)
                    ? "میں غیر مجاز رسائی، پاس ورڈ چوری یا میلویئر بنانے میں مدد نہیں کر سکتا۔ CyberShield AI صرف دفاعی سائبر سیکیورٹی رہنمائی فراہم کرتا ہے۔"
                    : "CyberShield AI follows strict defensive cybersecurity principles and cannot assist with unauthorized access, credential theft, or malware creation. Ask me how to detect or defend against attacks instead.";
            callback.onSuccess(new ChatMessage("local", ChatMessage.ROLE_AI, msg,
                    "SAFETY_GUARDRAIL", System.currentTimeMillis()));
            return;
        }

        apiClient.sendChat(userPrompt, history, language, new ApiCallback<ApiClient.ChatApiResponse>() {
            @Override
            public void onSuccess(ApiClient.ChatApiResponse res) {
                String content = res.reply;
                if (res.disclaimer != null && !res.disclaimer.isEmpty()) {
                    content = content + "\n\n[" + res.disclaimer + "]";
                }
                ChatMessage aiMsg = new ChatMessage(
                        "remote",
                        ChatMessage.ROLE_AI,
                        content,
                        res.isDemo ? "DEMO_MODE" : res.source,
                        System.currentTimeMillis()
                );
                callback.onSuccess(aiMsg);
            }

            @Override
            public void onError(String errorMessage) {
                // Honest offline fallback with deterministic URL/phishing check where applicable
                String fallback = buildOfflineDefensiveFallback(userPrompt, language, errorMessage);
                ChatMessage aiMsg = new ChatMessage(
                        "offline",
                        ChatMessage.ROLE_AI,
                        fallback,
                        "DEMO_MODE (OFFLINE)",
                        System.currentTimeMillis()
                );
                callback.onSuccess(aiMsg);
            }
        });
    }

    public void analyzeImage(String base64, String mimeType, String prompt, String language,
                             ApiCallback<ChatMessage> callback) {
        apiClient.analyzeImage(base64, mimeType, prompt, language, new ApiCallback<ApiClient.ChatApiResponse>() {
            @Override
            public void onSuccess(ApiClient.ChatApiResponse res) {
                ChatMessage aiMsg = new ChatMessage(
                        "vision",
                        ChatMessage.ROLE_AI,
                        res.reply,
                        res.isDemo ? "DEMO_MODE" : res.source,
                        System.currentTimeMillis()
                );
                callback.onSuccess(aiMsg);
            }

            @Override
            public void onError(String errorMessage) {
                String fallback = "[LOCAL OFFLINE FALLBACK — Backend unreachable: " + errorMessage + "]\n\n"
                        + "Live Gemini Vision requires CyberShield Backend running with GEMINI_API_KEY configured.\n"
                        + "Tip: You can also use Camera Scanner -> OCR Text mode to extract text on-device via Google ML Kit "
                        + "and run offline phishing heuristics.";
                callback.onSuccess(new ChatMessage("vision", ChatMessage.ROLE_AI, fallback,
                        "DEMO_MODE (OFFLINE)", System.currentTimeMillis()));
            }
        });
    }

    private boolean isOffensiveQuery(String text) {
        String lower = text == null ? "" : text.toLowerCase(Locale.ROOT);
        return lower.contains("how to hack") || lower.contains("steal password")
                || lower.contains("create malware") || lower.contains("write ransomware")
                || lower.contains("crack wifi") || lower.contains("bypass 2fa");
    }

    private String buildOfflineDefensiveFallback(String prompt, String language, String backendError) {
        Matcher m = URL_PATTERN.matcher(prompt);
        if (m.find()) {
            var urlRes = UrlHeuristicAnalyzer.analyze(m.group(), "URL_SCAN");
            return "[DEMO / OFFLINE MODE — Backend unavailable: " + backendError + "]\n\n"
                    + "On-device URL Check for " + urlRes.getTarget() + ":\n"
                    + "• Status: " + urlRes.getDisplayStatus() + " (Score: " + urlRes.getRiskScore() + "/100)\n"
                    + "• Indicators: " + String.join("; ", urlRes.getIndicators()) + "\n\n"
                    + "Start CyberShield_Backend with GEMINI_API_KEY for full AI conversation.";
        }
        var phish = PhishingDetector.analyzeText(prompt);
        if (phish.getRiskScore() >= 25) {
            return "[DEMO / OFFLINE MODE — Backend unavailable: " + backendError + "]\n\n"
                    + "On-device Phishing Heuristic Summary:\n"
                    + "• Status: " + phish.getDisplayStatus() + " (Score: " + phish.getRiskScore() + "/100)\n"
                    + "• Findings: " + String.join("; ", phish.getIndicators()) + "\n"
                    + "• Advice: Never share OTPs or click unverified links.";
        }
        if ("ur".equals(language)) {
            return "[ڈیمو / آف لائن موڈ — سرور دستیاب نہیں: " + backendError + "]\n\n"
                    + "حقیقی Gemini AI جوابات کے لیے CyberShield_Backend چلائیں اور Settings میں درست Backend URL درج کریں۔\n"
                    + "بنیادی حفاظتی مشورہ: مضبوط پاس ورڈ استعمال کریں، 2FA فعال رکھیں اور مشکوک لنکس نہ کھولیں۔";
        }
        return "[DEMO / OFFLINE MODE — Backend unreachable: " + backendError + "]\n\n"
                + "I am currently operating in local offline fallback mode. To enable live Google Gemini AI responses, "
                + "start CyberShield_Backend and verify the Backend URL in Profile & Settings.\n\n"
                + "Quick Defensive Checklist:\n"
                + "1. Enable 2FA on email and banking accounts.\n"
                + "2. Inspect QR and SMS URLs using the CyberShield Scanner before opening.\n"
                + "3. Audit sensitive Camera/Mic/Location permissions in the Privacy Center.";
    }
}
