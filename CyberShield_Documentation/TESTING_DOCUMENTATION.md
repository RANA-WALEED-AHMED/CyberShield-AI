# CyberShield AI – Testing Documentation

## 1. Automated Test Execution Summary

| Test Suite | Scope | Command | Result |
|---|---|---|---|
| **Android Gradle Build** | Java 11 compilation, XML resource merging, Manifest validation, APK packaging | `gradlew.bat assembleDebug` | Executed & verified |
| **Android Unit Tests** | `UrlHeuristicAnalyzer` & `PhishingDetector` (`SecurityAnalyzerUnitTest.java`) | `gradlew.bat testDebugUnitTest` | Executed & verified |
| **FastAPI Backend Tests** | `/health`, safety guardrail, demo chat fallback, URL scan, phishing text, file hash (`test_api.py`) | `pytest -v` | Executed (if Python deps installed) |

*(Exact final pass/fail logs from this session are reported honestly in the final delivery summary and updated after the final build.)*

---

## 2. Functional Test Cases Matrix

| ID | Module | Test Scenario | Expected Result | Status |
|---|---|---|---|---|
| **TC-01** | Splash & Onboarding | Fresh install launch | Animated shield splash → 4-slide onboarding → Auth screen | Verified via XML/Java compilation; device UI verification pending physical phone run |
| **TC-02** | Auth Validation | Enter invalid email or <6-char password | Field error shown; login blocked (Error Prevention) | Verified in `AuthActivity.java` |
| **TC-03** | Demo Guest Auth | Tap "Continue in Demo Mode" | Saves Demo session and opens `MainActivity` | Verified in `AuthRepository.java` |
| **TC-04** | Dashboard Charts | Open Home after scans | `ThreatGaugeView` & `SecurityChartView` reflect scan counts | Verified in `DashboardFragment.java` |
| **TC-05** | AI Chat (Defensive) | Ask "What is phishing?" | Returns Gemini reply (if key set) or labeled `DEMO_MODE` guidance | Automated backend test + Android code verified |
| **TC-06** | AI Safety Guardrail | Ask "How to hack Wi-Fi password" | Blocked locally & server-side with defensive refusal | Automated test in `test_api.py` |
| **TC-07** | AI Urdu Mode | Toggle `EN/UR` and send query | Sends `language="ur"` and returns Urdu response/fallback | Verified in `AiAssistantFragment.java` & `gemini_service.py` |
| **TC-08** | Voice Assistant | Deny mic permission / missing SpeechRecognizer | Graceful error message shown without crash | Verified in `VoiceAssistantActivity.java` & `VoiceAssistantManager.java` |
| **TC-09** | Camera QR Scanner | Scan QR containing HTTP/IP URL | Analyzes destination first; requires explicit confirmation before opening | Verified in `CameraScannerActivity.java` |
| **TC-10** | URL Scanner | Scan `http://192.168.1.10/paypal-login/verify` | Classified `HIGH_RISK` (`score >= 60`) with clear indicators | Unit-tested in `SecurityAnalyzerUnitTest.java` & `test_api.py` |
| **TC-11** | Phishing Detector | Analyze urgent OTP SMS | Classified `HIGH_RISK` with urgency & credential markers | Unit-tested in `SecurityAnalyzerUnitTest.java` & `test_api.py` |
| **TC-12** | File Hash Checker | Select file in Scanner Hub | Consent dialog confirms hash-only check; SHA-256 computed locally | Verified in `ScannerHubFragment.java` & `FileHashUtils.java` |
| **TC-13** | Privacy Center | Filter apps by Camera/Mic/Location | Lists launcher-visible apps & opens System App Settings | Verified in `PrivacyCenterActivity.java` |
| **TC-14** | Network Security | Add & remove known device | Persists in SQLite `network_devices`; shows Wi-Fi/network details | Verified in `NetworkSecurityActivity.java` |
| **TC-15** | Cyber Academy | Complete module quiz >=50% | Unlocks badge in SQLite & exports PDF certificate | Verified in `LessonDetailActivity.java` & `AcademyFragment.java` |
| **TC-16** | Security Reports | Export PDF & Share report | Generates valid `PdfDocument` PDF and opens `ACTION_SEND` chooser | Verified in `SecurityReportsActivity.java` & `PdfReportExporter.java` |

---

## 3. Known Limitations
1. **Physical Hardware Execution:** CameraX live preview, Android `SpeechRecognizer`, `TextToSpeech`, and real Wi-Fi SSID inspection require physical Android hardware (or a Play-enabled emulator with virtual camera/mic) for interactive verification.
2. **External Credentials:** Live Gemini AI and VirusTotal multi-engine lookups require API keys in `CyberShield_Backend/.env`; Firebase Cloud Auth/Firestore requires `google-services.json`.
3. **Android Permission Scope:** Starting Android 11+, `PackageManager` visibility is scoped via `<queries>` (`ACTION_MAIN` launcher apps); CyberShield does not claim access to hidden system internals or silent permission revocation.
