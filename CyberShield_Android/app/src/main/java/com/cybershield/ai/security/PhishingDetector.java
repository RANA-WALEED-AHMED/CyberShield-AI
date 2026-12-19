package com.cybershield.ai.security;

import com.cybershield.ai.models.ScanResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic on-device phishing and social-engineering message detector.
 */
public final class PhishingDetector {

    private static final List<String> URGENCY_TERMS = Arrays.asList(
            "urgent", "immediately", "within 24 hours", "suspended", "locked", "final warning", "act now", "expire"
    );
    private static final List<String> IMPERSONATION_TERMS = Arrays.asList(
            "bank", "paypal", "google", "microsoft", "whatsapp", "easypaisa", "jazzcash", "support team", "tax", "fbr"
    );
    private static final List<String> CREDENTIAL_TERMS = Arrays.asList(
            "otp", "pin", "password", "cvv", "verify your account", "click below", "confirm identity", "gift card", "winner"
    );
    private static final Pattern URL_REGEX = Pattern.compile("https?://[^\\s]+");

    private PhishingDetector() {}

    public static ScanResult analyzeText(String text) {
        String safeText = text == null ? "" : text.trim();
        String lower = safeText.toLowerCase(Locale.ROOT);

        List<String> indicators = new ArrayList<>();
        int score = 0;

        List<String> foundUrgency = findMatches(lower, URGENCY_TERMS);
        if (!foundUrgency.isEmpty()) {
            score += Math.min(35, foundUrgency.size() * 15);
            indicators.add("Urgency / pressure tactics: " + String.join(", ", foundUrgency));
        }

        List<String> foundImpersonation = findMatches(lower, IMPERSONATION_TERMS);
        if (!foundImpersonation.isEmpty()) {
            score += Math.min(30, foundImpersonation.size() * 15);
            indicators.add("Brand or authority impersonation cues: " + String.join(", ", foundImpersonation));
        }

        List<String> foundCred = findMatches(lower, CREDENTIAL_TERMS);
        if (!foundCred.isEmpty()) {
            score += Math.min(40, foundCred.size() * 20);
            indicators.add("Credential, OTP, or payment request markers: " + String.join(", ", foundCred));
        }

        Matcher m = URL_REGEX.matcher(safeText);
        while (m.find()) {
            String embeddedUrl = m.group();
            ScanResult urlCheck = UrlHeuristicAnalyzer.analyze(embeddedUrl, "URL_SCAN");
            if (urlCheck.getRiskScore() >= 25) {
                score += 20;
                indicators.add("Embedded suspicious URL (" + embeddedUrl + ")");
            }
        }

        score = Math.min(100, score);
        ScanResult result = new ScanResult();
        result.setTarget(safeText.length() > 70 ? safeText.substring(0, 70) + "..." : safeText);
        result.setScanType("PHISHING_TEXT");
        result.setRiskScore(score);
        result.setApiSource("LOCAL_HEURISTICS");
        result.setDemo(false);

        if (score >= 60) {
            result.setStatus(ScanResult.STATUS_HIGH_RISK);
        } else if (score >= 25) {
            result.setStatus(ScanResult.STATUS_SUSPICIOUS);
        } else {
            result.setStatus(ScanResult.STATUS_SAFE_LOOKING);
        }

        if (indicators.isEmpty()) {
            indicators.add("No common phishing urgency, impersonation, or OTP-harvesting markers found.");
        }
        result.setIndicators(indicators);
        result.setExplanation(score >= 25
                ? "This message displays classic social-engineering warning signs. Do not reply with sensitive data or tap embedded links."
                : "No obvious phishing keywords found locally. Still verify unexpected senders through official channels.");
        result.setRecommendations(Arrays.asList(
                "Never share OTP codes, PINs, or passwords via SMS, WhatsApp, or email.",
                "Open your bank or service's official app directly instead of tapping message links.",
                "Use Cyber AI Assistant for deeper contextual explanation."
        ));
        return result;
    }

    private static List<String> findMatches(String lower, List<String> terms) {
        List<String> matches = new ArrayList<>();
        for (String term : terms) {
            if (lower.contains(term)) {
                matches.add(term);
            }
        }
        return matches;
    }
}
