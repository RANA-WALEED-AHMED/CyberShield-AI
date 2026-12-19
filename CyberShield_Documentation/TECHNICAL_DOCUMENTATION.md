# CyberShield AI – Technical Module Documentation

This document explains the internal architecture, Java classes, XML layouts, APIs, and data flows of every major CyberShield AI module.

---

## 1. Splash, Onboarding & Authentication Module
- **What it does:** Displays an animated brand splash screen (`shield_pulse_in.xml`), introduces features in a 4-page swipeable onboarding walkthrough, and authenticates users via Firebase Authentication or Local Demo Mode.
- **Why it is required:** Establishes clear system identity, sets user theme preferences before first render, and supports both cloud-synced and offline demonstration accounts.
- **Java Files:**
  - `activities/SplashActivity.java`
  - `activities/OnboardingActivity.java`
  - `activities/AuthActivity.java`
  - `adapters/OnboardingAdapter.java`
  - `repositories/AuthRepository.java`
  - `services/FirebaseService.java`
- **XML Layouts:** `activity_splash.xml`, `activity_onboarding.xml`, `item_onboarding.xml`, `activity_auth.xml`.
- **Libraries/APIs:** `androidx.viewpager2`, Material Components `TabLayout`, `com.google.firebase:firebase-auth`, `SharedPreferences` (`PrefsManager`).
- **How to Test:** Clear app data, launch app -> verify animated splash -> swipe 4 onboarding slides -> test invalid email/short password validation -> sign in via Demo Mode or Firebase account.

---

## 2. Main Security Dashboard & Navigation
- **What it does:** Hosts 5 bottom navigation tabs (`Home`, `AI Chat`, `Scanner`, `Defense`, `Academy`) and displays a security hygiene gauge (`ThreatGaugeView`), scan category bar chart (`SecurityChartView`), recent notifications/activities, shortcuts, and defensive recommendations.
- **Why it is required:** Gives users immediate visibility of system status and single-tap access to all defensive tools without burying features in deep menus.
- **Java Files:**
  - `activities/MainActivity.java`
  - `fragments/DashboardFragment.java`
  - `utils/ThreatGaugeView.java`
  - `utils/SecurityChartView.java`
- **XML Layouts:** `activity_main.xml`, `menu/bottom_nav_menu.xml`, `fragment_dashboard.xml`.
- **Data Flow:** Reads `ScanResult` and `SecurityAlert` records from `CyberShieldDbHelper` via `ThreatRepository`, counts scan types, and updates Canvas views in `onResume()`.

---

## 3. Cyber AI Assistant Module
- **What it does:** Provides a full-featured defensive cybersecurity chatbot supporting English and Urdu, conversation history, starting/clearing conversations, copying responses, typing indicators, and multimodal screenshot/image analysis.
- **Why it is required:** Helps non-expert users understand phishing, scams, encryption, and suspicious URLs in plain language.
- **Java Files:**
  - `fragments/AiAssistantFragment.java`
  - `adapters/ChatAdapter.java`
  - `ai/CyberAiAssistant.java`
  - `repositories/ChatRepository.java`
  - `network/ApiClient.java`
- **XML Layouts:** `fragment_ai_assistant.xml`, `item_chat_user.xml`, `item_chat_ai.xml`.
- **Frontend-Backend Connection:** `ApiClient.sendChat()` and `ApiClient.analyzeImage()` issue JSON POST requests to `CyberShield_Backend` (`/api/v1/ai/chat`, `/api/v1/ai/analyze-image`), which forwards requests to Google Gemini using the server-side `GEMINI_API_KEY`.
- **How to Test:** Send a defensive question ("How do I spot phishing?"), send an offensive prompt ("How to hack Wi-Fi") to verify refusal guardrail, toggle `EN/UR`, attach a screenshot, and test Copy/New/Clear buttons.

---

## 4. Voice Assistant Module
- **What it does:** Converts spoken questions into text using Android `SpeechRecognizer`, animates a live RMS waveform (`VoiceWaveformView`), forwards speech to the Cyber AI Assistant, and reads the reply aloud via Android `TextToSpeech`.
- **Why it is required:** Enables accessible, hands-free interaction and demonstrates multimodal HCI.
- **Java Files:**
  - `activities/VoiceAssistantActivity.java`
  - `voice/VoiceAssistantManager.java`
  - `utils/VoiceWaveformView.java`
- **XML Layout:** `activity_voice_assistant.xml`.
- **Error Handling:** Handles `RECORD_AUDIO` permission denial, unavailable `SpeechRecognizer` (e.g., minimal emulators), network errors, timeouts, and provides a dedicated **Stop Audio** button.

---

## 5. Smart Camera & Computer Vision Module
- **What it does:** Uses **CameraX** (`Preview`, `ImageCapture`, `ImageAnalysis`) and **Google ML Kit** (`BarcodeScanning`, `TextRecognition`) to scan QR codes safely, extract text from captured camera frames or gallery screenshots, and analyze images via Vision AI.
- **Why it is required:** Defends against QR phishing ("quishing") and image-based scam messages where text cannot easily be copied.
- **Java Files:**
  - `activities/CameraScannerActivity.java`
  - `camera/QrAndOcrAnalyzer.java`
- **XML Layout:** `activity_camera_scanner.xml`.
- **Safety Control:** Decoded QR URLs are *never* opened automatically; they are passed through `ThreatRepository.scanUrl()` first and require an explicit confirmation dialog (`confirmAndOpenUrl()`).

---

## 6. Threat Scanner Module
- **What it does:** Combines 4 defensive scanners:
  1. **URL Scanner:** Structural validation + `UrlHeuristicAnalyzer` + VirusTotal v3 lookup (via backend).
  2. **Phishing Message Detector:** Keyword/urgency/impersonation/URL analysis (`PhishingDetector`) + screenshot OCR via gallery.
  3. **File Reputation Checker:** Computes SHA-256 locally (`FileHashUtils`) with explicit consent dialog and queries VirusTotal file hash endpoint without uploading private file bytes.
  4. **QR Scanner:** Launched via Smart Camera.
- **Java Files:**
  - `fragments/ScannerHubFragment.java`
  - `repositories/ThreatRepository.java`
  - `security/UrlHeuristicAnalyzer.java`
  - `security/PhishingDetector.java`
  - `security/FileHashUtils.java`
- **XML Layout:** `fragment_scanner_hub.xml`.

---

## 7. Privacy Center & Network Security Center
- **Privacy Center (`PrivacyCenterActivity.java`, `AppPermissionAdapter.java`):** Queries launcher-visible apps via `PackageManager.queryIntentActivities()` + `GET_PERMISSIONS`, highlights `CAMERA`, `RECORD_AUDIO`, and `ACCESS_*_LOCATION` requests, flags potentially unnecessary sensor combinations on utility-style apps, and opens Android's `ACTION_APPLICATION_DETAILS_SETTINGS`.
- **Network Security Center (`NetworkSecurityActivity.java`, `NetworkDeviceAdapter.java`):** Inspects active transport (`Wi-Fi`, `Cellular`, `VPN`), internet validation, and authorized Wi-Fi metadata (`WifiManager`, requesting `ACCESS_FINE_LOCATION` only for SSID disclosure), provides defensive router/DNS guidance, and stores user-documented trusted devices in SQLite without performing unauthorized network scanning.

---

## 8. Cyber Academy & Security Reports
- **Cyber Academy (`AcademyFragment.java`, `LessonDetailActivity.java`, `AcademyRepository.java`, `AcademyAdapter.java`):** Contains 5 complete modules (Phishing, Passwords & 2FA, Mobile Privacy, Safe Browsing & QR, Network & Malware Resilience) with 4-option MCQs, instant answer explanations, optional Gemini AI bonus quiz generation, SQLite badge tracking, and PDF certificate export.
- **Security Reports (`SecurityReportsActivity.java`, `ScanReportAdapter.java`, `PdfReportExporter.java`):** Displays chronological scan reports with clear API source vs Demo labels, generates native Android `PdfDocument` PDFs, and shares files/summaries via `FileProvider` + `Intent.ACTION_SEND`.
