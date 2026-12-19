package com.cybershield.ai.security;

import android.util.Patterns;

import com.cybershield.ai.models.ScanResult;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Deterministic on-device URL heuristic inspector.
 * Used as immediate pre-check and offline fallback when backend/VirusTotal is unavailable.
 */
public final class UrlHeuristicAnalyzer {

    private static final List<String> SUSPICIOUS_TLDS = Arrays.asList(
            ".tk", ".ml", ".ga", ".cf", ".gq", ".xyz", ".top", ".click", ".buzz", ".work", ".zip"
    );
    private static final List<String> SHORTENERS = Arrays.asList(
            "bit.ly", "tinyurl.com", "t.co", "goo.gl", "rb.gy", "ow.ly", "is.gd", "cutt.ly"
    );
    private static final List<String> LURE_KEYWORDS = Arrays.asList(
            "login", "verify", "secure", "update", "banking", "wallet", "account",
            "confirm", "suspend", "unlock", "signin", "otp", "password", "prize"
    );
    private static final Pattern IPV4_PATTERN =
            Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");

    private UrlHeuristicAnalyzer() {}

    public static boolean isValidUrlFormat(String input) {
        if (input == null || input.trim().isEmpty()) return false;
        String candidate = normalizeUrl(input);
        return Patterns.WEB_URL.matcher(candidate).matches() || candidate.contains(".");
    }

    public static String normalizeUrl(String rawUrl) {
        String trimmed = rawUrl == null ? "" : rawUrl.trim();
        if (!trimmed.contains("://")) {
            return "https://" + trimmed;
        }
        return trimmed;
    }

    public static ScanResult analyze(String rawUrl, String scanType) {
        String trimmed = rawUrl == null ? "" : rawUrl.trim();
        String withScheme = trimmed.contains("://") ? trimmed : "http://" + trimmed;

        ScanResult result = new ScanResult();
        result.setScanType(scanType != null ? scanType : "URL_SCAN");
        result.setTarget(withScheme);
        result.setApiSource("LOCAL_HEURISTICS");
        result.setDemo(false);

        List<String> indicators = new ArrayList<>();
        int score = 0;

        try {
            URI uri = new URI(withScheme);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);

            if (host.isEmpty()) {
                score = 60;
                indicators.add("Malformed URL: missing valid hostname.");
            } else {
                if (!"https".equals(scheme)) {
                    score += 20;
                    indicators.add("Insecure scheme (" + scheme + "): traffic is not HTTPS encrypted.");
                }
                if (IPV4_PATTERN.matcher(host).matches()) {
                    score += 35;
                    indicators.add("Uses raw IPv4 host instead of a registered domain name.");
                }
                if (withScheme.contains("@")) {
                    score += 30;
                    indicators.add("Contains '@' symbol which can mask the real target domain.");
                }
                if (host.startsWith("xn--") || host.contains(".xn--")) {
                    score += 30;
                    indicators.add("Punycode (xn--) internationalized domain detected; check for homoglyph spoofing.");
                }
                for (String tld : SUSPICIOUS_TLDS) {
                    if (host.endsWith(tld)) {
                        score += 18;
                        indicators.add("Uses high-abuse TLD (" + tld + ") common in disposable scam links.");
                        break;
                    }
                }
                if (SHORTENERS.contains(host)) {
                    score += 20;
                    indicators.add("URL shortener conceals the final destination domain.");
                }
                int dots = host.length() - host.replace(".", "").length();
                if (dots >= 3) {
                    score += 15;
                    indicators.add("Excessive subdomains (" + dots + " dots) often used in brand impersonation.");
                }
                String fullLower = withScheme.toLowerCase(Locale.ROOT);
                List<String> matched = new ArrayList<>();
                for (String kw : LURE_KEYWORDS) {
                    if (fullLower.contains(kw)) matched.add(kw);
                }
                if (!matched.isEmpty()) {
                    score += Math.min(25, matched.size() * 8);
                    indicators.add("Sensitive lure keywords found: " + String.join(", ", matched));
                }
                if (withScheme.length() > 120) {
                    score += 10;
                    indicators.add("Unusually long URL string (>120 characters).");
                }
            }
        } catch (Exception e) {
            score = 55;
            indicators.add("URL parsing failed due to unusual characters or syntax.");
        }

        score = Math.min(100, score);
        result.setRiskScore(score);
        if (score >= 60) {
            result.setStatus(ScanResult.STATUS_HIGH_RISK);
        } else if (score >= 25) {
            result.setStatus(ScanResult.STATUS_SUSPICIOUS);
        } else if (indicators.isEmpty()) {
            result.setStatus(ScanResult.STATUS_SAFE_LOOKING);
            indicators.add("No structural URL red flags found locally. Connect backend for VirusTotal reputation lookup.");
        } else {
            result.setStatus(ScanResult.STATUS_SAFE_LOOKING);
        }

        result.setIndicators(indicators);
        result.setExplanation(score >= 25
                ? "Suspicious URL patterns were detected on-device. Do not open or enter credentials without verification."
                : "No obvious structural anomalies found locally. Note: local inspection never guarantees a link is 100% safe.");
        result.setRecommendations(Arrays.asList(
                "Verify exact domain spelling before signing in.",
                "Never automatically open unknown QR or SMS links.",
                "Connect CyberShield Backend with VirusTotal API for multi-engine reputation checks."
        ));
        return result;
    }
}
