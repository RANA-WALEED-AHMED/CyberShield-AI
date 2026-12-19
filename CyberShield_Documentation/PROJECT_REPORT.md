# CyberShield AI – Your Personal Cybersecurity Guardian
## University Semester Final Project Report

---

### 1. Project Title
**CyberShield AI – Your Personal Cybersecurity Guardian**  
*(Native Android Java Application with FastAPI Defensive AI & Threat Intelligence Backend)*

---

### 2. Abstract
Modern mobile users face a growing wave of social-engineering attacks, malicious QR codes ("quishing"), fraudulent SMS/WhatsApp phishing lures, deceptive links, over-privileged mobile apps, and unsecured public Wi-Fi networks. Existing consumer security tools are often fragmented, overly technical, or opaque in how they classify threats. **CyberShield AI** is a native Android application built exclusively in **Java** and **XML** that integrates conversational and vision-enabled AI (**Google Gemini** via a secure **Python FastAPI** proxy), on-device computer vision (**CameraX** + **Google ML Kit**), hands-free **Android SpeechRecognizer & TextToSpeech**, **VirusTotal API** reputation lookups, **Firebase Authentication & Cloud Firestore** (with local SQLite fallback), and an interactive **Cyber Academy**. Designed around **Jakob Nielsen's 10 Human-Computer Interaction (HCI) usability heuristics**, CyberShield AI prioritizes defensive cybersecurity education, privacy-preserving scanning, honest separation between live API checks and local/demo heuristics, and intuitive visual feedback.

---

### 3. Introduction
Smartphones hold users' primary banking apps, personal communications, two-factor authentication tokens, and identity documents. Yet most end users lack accessible, trustworthy tools to verify suspicious messages, inspect QR code destinations before visiting them, or understand which apps request sensitive sensors such as the Camera, Microphone, and Location. **CyberShield AI** unifies threat inspection, defensive AI guidance, mobile privacy review, network hygiene education, and structured cybersecurity literacy in one cohesive mobile product.

---

### 4. Problem Statement
1. **Rising Mobile Phishing & Quishing:** Attackers increasingly distribute malicious URLs via SMS, messaging apps, and physical QR codes where the target domain is concealed.
2. **Lack of Explainability:** Conventional security scanners often output binary "Safe/Unsafe" labels without educating users *why* a link or message is suspicious.
3. **API Key Exposure Risks:** Many student or prototype mobile apps embed third-party AI or threat-intelligence API keys directly inside the APK, exposing credentials to reverse engineering.
4. **Permission & Privacy Blindness:** Users rarely audit which installed apps request sensitive hardware permissions or understand Android's permission boundaries.
5. **Accessibility Barriers:** Non-technical users benefit from bilingual guidance (English and Urdu) and voice-driven interaction rather than dense security jargon.

---

### 5. Project Objectives
1. Build a complete, compilable native Android Studio application using **Java** and **XML** following clean modular architecture.
2. Implement a **Cyber AI Assistant** powered by Google Gemini (with defensive guardrails, English/Urdu support, and screenshot vision analysis) routed through a **Python FastAPI** backend so private keys never appear in the APK.
3. Integrate **CameraX** and **Google ML Kit** for live QR security scanning (never auto-opening unknown URLs) and OCR text extraction.
4. Provide **Android SpeechRecognizer** and **TextToSpeech** voice interaction with an animated waveform UI.
5. Deliver a **Threat Scanner** covering URL inspection, phishing detection, QR inspection, and privacy-preserving SHA-256 file hash checking via **VirusTotal API** + local heuristics.
6. Implement a **Privacy Center**, **Network Security Center**, **Cyber Academy** (5 modules + quizzes + PDF certificates), and **Security Reports** (PDF export + sharing).
7. Demonstrate and document all **10 HCI principles** directly in application workflows.

---

### 6. Scope
- **Included:** Defensive cybersecurity education, URL pattern & VirusTotal reputation checks, phishing text & screenshot OCR analysis, SHA-256 hash-only file lookup, launcher-visible app permission auditing within Android's `PackageManager` rules, authorized Wi-Fi/connectivity display and user-documented device inventory, AI chat & voice assistant, PDF reporting, and Firebase/SQLite dual-mode persistence.
- **Excluded (By Defensive Policy):** Offensive exploitation, credential harvesting, malware generation, unauthorized LAN port scanning, silent modification of other apps' permissions (blocked by Android sandboxing), and claiming absolute 100% safety guarantees.

---

### 7. Existing System
Traditional mobile security tools generally fall into two categories:
- **Heavy Antivirus Suites:** Focus on signature scanning, frequently show alarmist scores, lack conversational explanation, and rarely teach users how to recognize social engineering.
- **Single-Purpose Utilities:** Separate QR readers, standalone URL checkers, or static blogs that do not integrate OCR, AI explanation, reporting, and learning progress together.

---

### 8. Proposed System
CyberShield AI proposes a unified **defensive-by-design** companion:
- **Frontend (Android Native Java):** 11 Activities, 5 Bottom-Navigation Fragments, custom Canvas visualizations (`ThreatGaugeView`, `SecurityChartView`, `VoiceWaveformView`), local SQLite database, and safe Firebase integration.
- **Backend (Python FastAPI):** Holds `GEMINI_API_KEY` and `VIRUSTOTAL_API_KEY` server-side in `.env`, enforces offensive-request guardrails, and provides clearly labeled `DEMO_MODE` fallbacks when keys are absent.

---

### 9. Functional Requirements
- **FR1:** Animated splash screen, 4-slide onboarding, and Login/Registration (Firebase Auth + Local Demo fallback).
- **FR2:** Main Dashboard with welcome header, hygiene gauge, scan history chart, quick check, shortcuts, notifications, and recommendations.
- **FR3:** Cyber AI Chat supporting text, English/Urdu language switching, conversation history, New/Clear conversation, copy response, typing indicators, and image attachment analysis.
- **FR4:** Dedicated Voice Assistant supporting runtime mic permission, STT (`SpeechRecognizer`), TTS (`TextToSpeech`), stop audio control, and error recovery.
- **FR5:** Smart Camera Scanner supporting CameraX live QR scanning, OCR text capture, gallery screenshot analysis, and explicit confirmation before opening URLs.
- **FR6:** Threat Scanner supporting URL validation & heuristics/VirusTotal, phishing text & screenshot analysis, and SHA-256 file hash checking.
- **FR7:** Privacy Center auditing Camera, Microphone, and Location permissions on visible apps with links to Android App Settings.
- **FR8:** Network Security Center displaying active connection details, defensive router/DNS guidance, and user-documented trusted devices.
- **FR9:** Cyber Academy with 5 complete learning categories, 4-option MCQ quizzes, AI bonus quiz support, badges, and PDF progress certificates.
- **FR10:** Security Reports listing scan history with `PdfDocument` PDF export and Android `ACTION_SEND` sharing.

---

### 10. Non-Functional Requirements
- **Security:** Zero hardcoded API keys in APK; hash-only file lookup; strict defensive AI prompt & pattern filter; explicit user confirmation before opening external URLs.
- **Usability (HCI):** Consistent Material 3 dark/light themes, clear status indicators, non-blocking loading states, meaningful error messages.
- **Reliability:** Graceful offline degradation via SQLite and on-device deterministic heuristics when backend or Firebase credentials are unavailable.
- **Maintainability:** Clean separation across `activities`, `fragments`, `adapters`, `models`, `repositories`, `services`, `network`, `database`, `ai`, `camera`, `voice`, `security`, and `utils`.

---

### 11. Feasibility Analysis
- **Technical Feasibility:** Built on stable Android SDK 36, Java 11, Gradle 9.6.0 / AGP 9.4.1, CameraX 1.4.0, ML Kit, OkHttp 4.12, and Python FastAPI.
- **Operational Feasibility:** Works out-of-the-box in Local/Demo mode without external accounts, while supporting instant activation of Firebase, Gemini, and VirusTotal via configuration files.
- **Ethical & Legal Feasibility:** Strictly defensive scope respecting Android permission sandboxes and user privacy.

---

### 12. Software and Hardware Requirements
- **Development Software:** Android Studio, JDK 11/25 (JBR), Android SDK Platform 36, Build-Tools 36.0.0, Python 3.10+, FastAPI, Uvicorn.
- **Target Device:** Android smartphone running Android 7.0 (API 24) or higher (tested compile/target SDK 36), camera and microphone hardware for vision/voice modules.
- **Development Hardware:** PC with minimum 8 GB RAM (16 GB recommended) and USB cable for ADB physical device debugging.

---

### 13. System Architecture
```
+-------------------------------------------------------------------+
|               CyberShield Android App (Java + XML)                |
|  Activities / Fragments <--> Repositories <--> SQLite / Firebase  |
|         |                         |                               |
|   CameraX + ML Kit          OkHttp ApiClient                      |
|   SpeechRecognizer / TTS          |                               |
+-----------------------------------|-------------------------------+
                                    | HTTPS / HTTP JSON
                                    v
+-------------------------------------------------------------------+
|              CyberShield FastAPI Backend (Python)                 |
|  /api/v1/ai/*        /api/v1/threat/*       /api/v1/academy/*     |
|       |                     |                      |              |
|  Gemini REST API      VirusTotal v3 API     Gemini Quiz Gen       |
|  + Safety Filter      + URL/Text Heuristics + Curated Fallback    |
+-------------------------------------------------------------------+
```

---

### 14. Module Descriptions
*(Detailed file-by-file breakdown is provided in [TECHNICAL_DOCUMENTATION.md](TECHNICAL_DOCUMENTATION.md).)*
1. **Authentication & Onboarding Module:** Splash, Onboarding ViewPager2, AuthActivity, `AuthRepository`, `FirebaseService`.
2. **Main Dashboard Module:** `DashboardFragment`, `ThreatGaugeView`, `SecurityChartView`.
3. **Cyber AI Assistant & Voice Module:** `AiAssistantFragment`, `CyberAiAssistant`, `VoiceAssistantActivity`, `VoiceAssistantManager`, `VoiceWaveformView`.
4. **Camera & Vision Module:** `CameraScannerActivity`, `QrAndOcrAnalyzer` (CameraX + ML Kit).
5. **Threat Scanner & Reports Module:** `ScannerHubFragment`, `UrlHeuristicAnalyzer`, `PhishingDetector`, `FileHashUtils`, `SecurityReportsActivity`, `PdfReportExporter`.
6. **Privacy & Network Defense Modules:** `PrivacyCenterActivity`, `NetworkSecurityActivity`.
7. **Cyber Academy Module:** `AcademyFragment`, `LessonDetailActivity`, `AcademyRepository`.

---

### 15. AI Model Integrations
All pretrained models and services (`Google Gemini`, `ML Kit Barcode Scanning`, `ML Kit Text Recognition`, `Android SpeechRecognizer`, `Android TextToSpeech`, `VirusTotal v3`) are documented with exact inputs, outputs, and limits in [AI_MODELS_AND_APIS.md](AI_MODELS_AND_APIS.md).

---

### 16. Database Design
Hybrid persistence combining **SQLite** (`CyberShieldDbHelper`) with 5 normalized tables (`chat_messages`, `scan_results`, `security_alerts`, `learning_progress`, `network_devices`) and optional **Cloud Firestore** collections (`users/{uid}/scan_history`, `users/{uid}/chat_history`). Full schema in [DATABASE_DOCUMENTATION.md](DATABASE_DOCUMENTATION.md).

---

### 17. Security Design
- API secrets reside exclusively in `CyberShield_Backend/.env`.
- File reputation checks compute SHA-256 locally (`FileHashUtils`) and send only the hash digest—never raw user files.
- QR scanner enforces a mandatory inspection stage and confirmation dialog before launching any external `ACTION_VIEW` intent.
- Defensive system prompt and regex filter block offensive security queries.

---

### 18. HCI Implementation
All 10 Nielsen usability heuristics are systematically implemented across loading states, bilingual clarity, confirmation dialogs, consistent Material 3 iconography, error recovery, and in-app Cyber Academy guidance. Full mapping in [HCI_PRINCIPLES.md](HCI_PRINCIPLES.md).

---

### 19. Testing
Automated JUnit tests (`SecurityAnalyzerUnitTest.java`), FastAPI `pytest` endpoint tests (`test_api.py`), Gradle build verification, and manual test matrices are documented in [TESTING_DOCUMENTATION.md](TESTING_DOCUMENTATION.md).

---

### 20. Limitations
1. Physical Android hardware features (live camera feed, Google SpeechRecognizer service, real Wi-Fi hardware SSIDs) require physical Android device testing beyond offline JVM builds.
2. Live Google Gemini responses and VirusTotal multi-engine lookups require user-supplied API keys in `CyberShield_Backend/.env`; otherwise, the app transparently runs in Demo/Local Heuristic mode.
3. Cloud Firestore synchronization requires adding a Firebase project's `google-services.json` to `CyberShield_Android/app/`.

---

### 21. Future Enhancements
- Push-notification threat advisories via Firebase Cloud Messaging.
- Multi-page PDF report bundling for full monthly security summaries.
- Additional regional languages in Cyber Academy and Voice Assistant.
- Biometric app lock (`BiometricPrompt`) for protecting local scan reports.

---

### 22. Conclusion
CyberShield AI demonstrates how modern mobile engineering, defensive AI, computer vision, voice interfaces, and Human-Computer Interaction principles can be combined into a practical, ethical, and educational personal cybersecurity companion.

---

### 23. References
1. Android Developers Documentation — CameraX, SpeechRecognizer, TextToSpeech, PdfDocument, PackageManager.
2. Google ML Kit Documentation — Barcode Scanning & Text Recognition v2.
3. Google Gemini API Documentation (`generativelanguage.googleapis.com`).
4. VirusTotal API v3 Documentation (`developers.virustotal.com`).
5. Firebase Authentication & Cloud Firestore Android SDK Documentation.
6. Jakob Nielsen, *10 Usability Heuristics for User Interface Design*, Nielsen Norman Group.
7. FastAPI Official Documentation (`fastapi.tiangolo.com`).
