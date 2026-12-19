# CyberShield AI – Project Folder & File Structure

```text
CyberShield_AI_Final_Project/
├── APK/
│   └── CyberShield_AI.apk                # Installable debug APK build
├── CyberShield_Android/                  # Complete Android Studio Java project
│   ├── build.gradle                      # Top-level Gradle plugins (AGP 9.4.1)
│   ├── settings.gradle                   # Repositories & module inclusion
│   ├── gradle.properties                 # AndroidX & JVM build properties
│   ├── gradlew / gradlew.bat             # Gradle 9.6.0 wrapper scripts
│   └── app/
│       ├── build.gradle                  # Dependencies (CameraX, ML Kit, Firebase, OkHttp, Gson)
│       └── src/
│           ├── main/
│           │   ├── AndroidManifest.xml   # Permissions, Activities, FileProvider
│           │   ├── java/com/cybershield/ai/
│           │   │   ├── activities/       # 11 native Java Activities
│           │   │   ├── fragments/        # 5 Bottom-Nav Fragments
│           │   │   ├── adapters/         # 6 RecyclerView / ViewPager2 Adapters
│           │   │   ├── models/           # 10 POJO data models
│           │   │   ├── repositories/     # Auth, Chat, Threat, Academy repositories
│           │   │   ├── services/         # FirebaseService (safe optional sync)
│           │   │   ├── network/          # ApiClient (OkHttp) & ApiCallback
│           │   │   ├── database/         # CyberShieldDbHelper (SQLite)
│           │   │   ├── ai/               # CyberAiAssistant (Gemini + guardrails + fallback)
│           │   │   ├── camera/           # QrAndOcrAnalyzer (CameraX + ML Kit)
│           │   │   ├── voice/            # VoiceAssistantManager (SpeechRecognizer + TTS)
│           │   │   ├── security/         # UrlHeuristicAnalyzer, PhishingDetector, FileHashUtils
│           │   │   └── utils/            # PrefsManager, ThemeHelper, PdfReportExporter, Custom Views
│           │   └── res/
│           │       ├── layout/           # 22 XML screen & item layouts
│           │       ├── drawable/         # Vector icons, cards, gradients, bubbles
│           │       ├── values/ & values-night/ # Light & Dark cybersecurity themes
│           │       ├── menu/             # Bottom navigation menu
│           │       ├── anim/             # Splash shield pulse animation
│           │       └── xml/              # FileProvider paths & network security config
│           └── test/java/com/cybershield/ai/
│               └── SecurityAnalyzerUnitTest.java # JUnit tests for URL & phishing detection
├── CyberShield_Backend/                  # Python FastAPI security proxy server
│   ├── .env.example                      # Placeholder env vars for Gemini & VirusTotal
│   ├── requirements.txt                  # FastAPI, Uvicorn, HTTPX, Pydantic, Pytest
│   ├── app/
│   │   ├── main.py                       # FastAPI app & /health endpoint
│   │   ├── config.py                     # Env settings loader
│   │   ├── models/schemas.py             # Pydantic request/response schemas
│   │   ├── routers/                      # ai_router, threat_router, academy_router
│   │   └── services/                     # gemini_service, virustotal_service
│   └── tests/test_api.py                 # Pytest automated API & guardrail tests
├── CyberShield_Documentation/            # Complete 10-document university documentation suite
└── screenshots/                          # Place app screenshots here for report/presentation
```
