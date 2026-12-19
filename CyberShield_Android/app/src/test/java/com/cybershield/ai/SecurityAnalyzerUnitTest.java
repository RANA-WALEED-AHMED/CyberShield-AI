package com.cybershield.ai;

import com.cybershield.ai.models.ScanResult;
import com.cybershield.ai.security.PhishingDetector;
import com.cybershield.ai.security.UrlHeuristicAnalyzer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for deterministic on-device URL and Phishing security heuristics.
 */
public class SecurityAnalyzerUnitTest {

    @Test
    public void urlAnalyzerFlagsSuspiciousIpAndKeywords() {
        ScanResult result = UrlHeuristicAnalyzer.analyze("http://192.168.1.10/paypal-login/verify", "URL_SCAN");
        assertTrue(result.getRiskScore() >= 60);
        assertEquals(ScanResult.STATUS_HIGH_RISK, result.getStatus());
    }

    @Test
    public void urlAnalyzerMarksCleanHttpsDomainAsSafeLooking() {
        ScanResult result = UrlHeuristicAnalyzer.analyze("https://developer.android.com/docs", "URL_SCAN");
        assertTrue(result.getRiskScore() < 25);
        assertEquals(ScanResult.STATUS_SAFE_LOOKING, result.getStatus());
    }

    @Test
    public void phishingDetectorFlagsUrgentOtpRequest() {
        ScanResult result = PhishingDetector.analyzeText(
                "URGENT: Your bank account will be suspended within 24 hours. Share your OTP immediately!"
        );
        assertTrue(result.getRiskScore() >= 60);
        assertEquals(ScanResult.STATUS_HIGH_RISK, result.getStatus());
    }

    @Test
    public void phishingDetectorHandlesBenignMessage() {
        ScanResult result = PhishingDetector.analyzeText("Hey, are we still meeting at the library at 3 PM?");
        assertTrue(result.getRiskScore() < 25);
        assertEquals(ScanResult.STATUS_SAFE_LOOKING, result.getStatus());
    }
}
