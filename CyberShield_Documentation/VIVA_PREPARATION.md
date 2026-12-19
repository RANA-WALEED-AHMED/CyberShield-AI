# CyberShield AI – Viva Preparation Guide (65 Questions & Answers)

---

### Section A: Java & Android Architecture (Q1–Q15)

**Q1. Why was Java chosen exclusively instead of Kotlin for CyberShield AI?**  
Java provides strong object-oriented modularity, mature Android SDK tooling, seamless compatibility with AndroidX, CameraX, ML Kit, and Firebase Java APIs, and aligns with university Java curriculum standards.

**Q2. Explain the modular package structure of `com.cybershield.ai`.**  
The project separates concerns into `activities`, `fragments`, `adapters`, `models`, `repositories`, `services`, `network`, `database`, `ai`, `camera`, `voice`, `security`, and `utils`. UI classes never embed raw SQL or HTTP logic directly—they communicate through Repository classes.

**Q3. What is the difference between an Activity and a Fragment in your app?**  
An `Activity` is a top-level entry point with its own window (e.g., `SplashActivity`, `MainActivity`, `CameraScannerActivity`). A `Fragment` is a reusable modular UI controller hosted inside `MainActivity` (`DashboardFragment`, `AiAssistantFragment`, `ScannerHubFragment`, `DefenseHubFragment`, `AcademyFragment`) switched via `BottomNavigationView`.

**Q4. How does `MainActivity` manage fragment navigation?**  
`MainActivity` attaches a `BottomNavigationView.OnItemSelectedListener` to replace `R.id.fragmentContainer` using `getSupportFragmentManager().beginTransaction().replace(...).commit()`. It also exposes `switchToTab(int)` so Dashboard shortcuts switch tabs cleanly.

**Q5. What is ViewBinding or `findViewById`, and how are views bound?**  
`buildFeatures { viewBinding true }` is enabled in `app/build.gradle`, and activities/fragments bind layout elements reliably by view IDs matching the XML layouts.

**Q6. How does CyberShield AI support both Dark and Light themes?**  
Semantic color tokens (`cs_bg_primary`, `cs_bg_card`, `cs_text_primary`) are defined in `res/values/colors.xml` (Light) and overridden in `res/values-night/colors.xml` (Dark navy/charcoal). `ThemeHelper.applyTheme()` toggles `AppCompatDelegate.setDefaultNightMode(...)`.

**Q7. What are `compileSdk`, `minSdk`, and `targetSdk` in this project?**  
`minSdk = 24` (Android 7.0, covering broad physical devices), `compileSdk = 36`, and `targetSdk = 36`, compiled with `JavaVersion.VERSION_11`.

**Q8. Why does `SplashActivity` apply the theme before `setContentView()`?**  
Calling `ThemeHelper.applyTheme()` before `super.onCreate()` and `setContentView()` prevents a white/dark flash during app startup.

**Q9. How does CyberShield AI handle background networking without freezing the UI?**  
`ApiClient` runs OkHttp requests on a background `ExecutorService` (`Executors.newCachedThreadPool()`) and posts results back to the UI thread using `new Handler(Looper.getMainLooper())`.

**Q10. How are `RecyclerView` adapters used in the project?**  
We implement 6 specialized adapters: `ChatAdapter` (multi-view-type user/AI bubbles), `AcademyAdapter`, `AppPermissionAdapter`, `NetworkDeviceAdapter`, `ScanReportAdapter`, and `OnboardingAdapter` (ViewPager2).

**Q11. How do you pass data safely between `AcademyFragment` and `LessonDetailActivity`?**  
Through an `Intent` extra (`LessonDetailActivity.EXTRA_MODULE_ID`), keeping `Intent` payloads lightweight and fetching the full `LessonModule` from `AcademyRepository`.

**Q12. What is the role of `FileProvider` in `AndroidManifest.xml`?**  
Modern Android forbids sharing `file://` URIs across apps (`FileUriExposedException`). `FileProvider` exposes generated PDFs inside `files/reports/` as secure `content://` URIs with temporary read grants (`FLAG_GRANT_READ_URI_PERMISSION`).

**Q13. Why do you use `ActivityResultLauncher` instead of deprecated `startActivityForResult()`?**  
`registerForActivityResult(ActivityResultContracts.*)` is lifecycle-aware, type-safe, and AndroidX-recommended for runtime permissions, gallery image picking, and document selection.

**Q14. How do custom Views like `ThreatGaugeView` and `SecurityChartView` work?**  
They extend `android.view.View`, override `onDraw(Canvas)`, and render arcs, rounded bars, and labels using `Paint` and `RectF` without relying on fragile external charting repositories.

**Q15. What is `SharedPreferences` used for in `PrefsManager`?**  
It stores lightweight key-value state: onboarding completion, active user session metadata, dark mode preference, preferred AI language (`en`/`ur`), backend URL, and active conversation ID.

---

### Section B: XML Layouts & Android Studio (Q16–Q23)

**Q16. Why use `ConstraintLayout`, `LinearLayout`, and `ScrollView` appropriately across XML files?**  
`ConstraintLayout` keeps flat hierarchies for `activity_splash.xml`, `activity_onboarding.xml`, and `activity_main.xml`, while `ScrollView` + `LinearLayout` prevents content clipping on smaller phone screens in forms and dashboards.

**Q17. How do drawable XML files enhance the UI without heavy PNG assets?**  
Vector drawables (`ic_cybershield_logo.xml`, `ic_shield_check.xml`) scale crisply at any screen DPI, and shape drawables (`bg_card_cyber.xml`, `bg_pill_cyan.xml`, `bg_bubble_ai.xml`) define rounded borders and gradients declaratively.

**Q18. What is `gradle-wrapper` and why is it included?**  
`gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.properties` ensure every evaluator or CI environment builds with the exact Gradle 9.6.0 distribution automatically.

**Q19. How does `app/build.gradle` avoid build failure if `google-services.json` is not yet added?**  
It checks `if (file('google-services.json').exists()) { apply plugin: 'com.google.gms.google-services' }`, allowing immediate compilation while activating full Firebase when the file is dropped in.

**Q20. What does `android:windowSoftInputMode="adjustResize"` do in `AndroidManifest.xml`?**  
On `AuthActivity` and `MainActivity`, it resizes the layout when the soft keyboard opens so the AI chat input bar and login submit buttons remain visible.

**Q21. Why does `AndroidManifest.xml` include a `<queries>` block?**  
Starting Android 11 (API 30), package visibility is restricted. Adding `<queries>` for `Intent.ACTION_MAIN` + `CATEGORY_LAUNCHER` allows `PrivacyCenterActivity` to audit user-installed launcher apps transparently without broad `QUERY_ALL_PACKAGES`.

**Q22. What is the purpose of `network_security_config.xml`?**  
It allows local HTTP development traffic to the Python FastAPI backend (`10.0.2.2` for emulator or LAN IP for physical phone testing) while keeping TLS trust anchors configured.

**Q23. How do `android:uses-feature` with `required="false"` help?**  
Marking camera and microphone hardware `required="false"` ensures the APK installs on devices/emulators even if a physical camera sensor is absent, while runtime checks handle availability gracefully.

---

### Section C: AI Models, Gemini, ML Kit & Voice (Q24–Q40)

**Q24. Which pretrained AI model powers the Cyber AI Assistant?**  
Google Gemini (`gemini-2.5-flash` by default via Google's `generativelanguage.googleapis.com` REST API), orchestrated through `CyberShield_Backend`.

**Q25. How does the AI Assistant support both English and Urdu?**  
`PrefsManager` stores `en` or `ur`, toggled from Chat, Voice Assistant, or Settings. Both the FastAPI Gemini prompt (`_language_instruction`) and `VoiceAssistantManager` (`en-US` / `ur-PK`) adapt accordingly.

**Q26. How does screenshot/image analysis work in Cyber AI Assistant?**  
The user attaches an image from Gallery; `AiAssistantFragment` compresses it to JPEG Base64 and sends it to `/api/v1/ai/analyze-image`, where `gemini_service.py` attaches `inline_data` to Gemini's multimodal endpoint.

**Q27. How are defensive cybersecurity principles enforced in the AI?**  
Two layers: (1) client-side check in `CyberAiAssistant.isOffensiveQuery()`, and (2) server-side regex filter + `DEFENSIVE_SYSTEM_PROMPT` in `gemini_service.py` refusing hacking, credential theft, or malware requests.

**Q28. What happens if `GEMINI_API_KEY` is missing or the backend is offline?**  
CyberShield never fakes live AI status. It returns a clearly labeled `DEMO_MODE` or `DEMO_MODE (OFFLINE)` response with on-device URL/phishing heuristic results when applicable.

**Q29. What is CameraX and why use it instead of legacy Camera1/Camera2?**  
CameraX is a Jetpack library offering lifecycle-aware camera binding (`ProcessCameraProvider`), consistent behavior across Android OEMs, and clean `Preview`, `ImageCapture`, and `ImageAnalysis` use cases in Java.

**Q30. Which Google ML Kit APIs are used in `QrAndOcrAnalyzer.java`?**  
`BarcodeScanning` (for real-time QR code decoding) and `TextRecognition` (for on-device Latin OCR from captured photos and gallery screenshots).

**Q31. Do ML Kit QR scanning and OCR require internet or API keys?**  
No. Both ML Kit models run locally on the Android device.

**Q32. Why does `CameraScannerActivity` close `ImageProxy` inside `addOnCompleteListener`?**  
In CameraX `ImageAnalysis`, failing to call `imageProxy.close()` stalls the frame pipeline and freezes camera analysis.

**Q33. How does `CameraScannerActivity` prevent "Quishing" (QR phishing)?**  
It never automatically triggers `Intent.ACTION_VIEW` when a QR code is detected. It runs `ThreatRepository.scanUrl()` first, displays risk indicators, and requires explicit confirmation in an `AlertDialog`.

**Q34. How does Android `SpeechRecognizer` work in `VoiceAssistantManager`?**  
It creates a recognizer via `SpeechRecognizer.createSpeechRecognizer(context)`, attaches a `RecognitionListener` receiving `onRmsChanged` (waveform animation), `onResults` (transcript), and `onError` (mapped to friendly messages), and starts `RecognizerIntent.ACTION_RECOGNIZE_SPEECH`.

**Q35. How does `TextToSpeech` integrate with the UI?**  
`VoiceAssistantManager` initializes `TextToSpeech`, sets `en-US` or `ur-PK`, listens via `UtteranceProgressListener`, speaks cleaned AI replies, and provides `stopSpeaking()` linked to the **Stop Audio** button.

**Q36. What happens if a phone lacks SpeechRecognizer or microphone permission is denied?**  
`ActivityResultContracts.RequestPermission` handles mic denial politely, and `SpeechRecognizer.isRecognitionAvailable(context)` prevents crashes on emulators/devices without Google Speech Services.

**Q37. How does `VoiceWaveformView` animate?**  
`onRmsChanged(float rmsdB)` normalizes microphone decibels into 16 vertical bar heights and invalidates the Canvas at ~60 ms intervals while active.

**Q38. How does Cyber Academy use AI?**  
Each of the 5 modules includes a curated 4-question bank plus an **AI Quiz** button calling `/api/v1/academy/generate-quiz` to dynamically generate fresh MCQs via Gemini when configured.

**Q39. Why does `CyberShield` never claim 100% safety when VirusTotal shows 0 detections?**  
Newly registered phishing sites or zero-day payloads may not yet be indexed by security vendors. Transparency avoids false confidence.

**Q40. Can VirusTotal be queried directly from Android? Why put it in FastAPI?**  
Putting VirusTotal keys inside the Android APK would allow anyone to decompile the APK and steal the quota. Routing through `CyberShield_Backend` protects the key.

---

### Section D: Cybersecurity, Privacy, Network & Database (Q41–Q55)

**Q41. What checks does `UrlHeuristicAnalyzer` perform?**  
It inspects non-HTTPS schemes, raw IPv4 hostnames, `@` credential/redirect syntax, Punycode (`xn--`) homoglyph domains, high-abuse TLDs (`.tk`, `.xyz`, `.zip`), URL shorteners, excessive subdomains, sensitive lure keywords, and abnormal URL length.

**Q42. How does `PhishingDetector` evaluate suspicious messages?**  
It scans text for urgency/pressure phrases, brand/bank impersonation cues, OTP/PIN/password harvesting terms, and extracts embedded HTTP/HTTPS URLs to score them recursively.

**Q43. How does File Reputation Checking protect user privacy?**  
`FileHashUtils.computeSha256()` computes the SHA-256 hash locally on the phone using `MessageDigest`. Only the 64-character hex digest is sent to VirusTotal after an explicit consent dialog—never the private file contents.

**Q44. How does `PrivacyCenterActivity` audit installed apps?**  
It queries launcher-visible apps via `PackageManager`, reads `requestedPermissions`, filters by `CAMERA`, `RECORD_AUDIO`, and `ACCESS_FINE/COARSE_LOCATION`, flags unexpected sensor requests on utility-style apps, and links directly to `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`.

**Q45. Why can't CyberShield automatically revoke another app's permissions?**  
Android's security sandbox prevents non-system apps from modifying permissions of third-party apps. Directing the user to System App Settings is the secure, sanctioned Android pattern.

**Q46. What does `NetworkSecurityActivity` inspect and why does it avoid LAN port scanning?**  
It reads active transport (`Wi-Fi`, `Cellular`, `VPN`) via `ConnectivityManager` and authorized Wi-Fi metadata via `WifiManager` (requiring `ACCESS_FINE_LOCATION` for SSID). Unauthorized network/port scanning is avoided to respect ethical and legal boundaries.

**Q47. Why does `NetworkSecurityActivity` include a Known Devices Inventory?**  
Users can manually document their trusted routers, laptops, and phones with security notes (e.g., WPA3 verified) in local SQLite without performing invasive ARP/port sweeps.

**Q48. How does Firebase Authentication & Firestore work with Demo fallback?**  
`FirebaseService` checks `FirebaseApp.getApps(context)`. If `google-services.json` is configured, real Firebase Auth and Firestore run; otherwise, `AuthRepository` and `CyberShieldDbHelper` handle sessions and storage locally without crashing.

**Q49. Explain the SQLite tables in `CyberShieldDbHelper`.**  
Five tables: `chat_messages`, `scan_results`, `security_alerts`, `learning_progress`, and `network_devices`.

**Q50. How are PDF Security Reports and Academy Certificates generated?**  
`PdfReportExporter` uses Android's native `android.graphics.pdf.PdfDocument` API to draw formatted headers, scan summaries, indicators, and disclaimers onto A4 pages and saves them in `files/reports/`.

**Q51. How are reports shared in Android?**  
`SecurityReportsActivity` supports both sharing the exported PDF (`application/pdf` via `FileProvider` URI) and sharing plain-text summaries via `Intent.ACTION_SEND`.

**Q52. How does FastAPI validate incoming JSON payloads?**  
Using Pydantic v2 models (`ChatRequest`, `UrlScanRequest`, `FileHashCheckRequest`, etc.) in `app/models/schemas.py`, returning automatic HTTP 422 validation errors on malformed payloads.

**Q53. What is `10.0.2.2` in `DEFAULT_BACKEND_URL`?**  
In Android Emulator networking, `10.0.2.2` maps to `127.0.0.1` (localhost) on the host development PC running FastAPI.

**Q54. How do you test CyberShield AI on a physical Android phone with the local FastAPI backend?**  
Connect both PC and phone to the same Wi-Fi, run `uvicorn app.main:app --host 0.0.0.0 --port 8000`, and enter `http://<PC_LAN_IP>:8000` in **Profile & Settings**.

**Q55. How do JUnit and Pytest verify the project?**  
`SecurityAnalyzerUnitTest.java` tests URL and phishing heuristics on JVM; `tests/test_api.py` tests FastAPI `/health`, safety guardrails, demo fallback, URL scan, phishing analysis, and file hash endpoints.

---

### Section E: HCI Principles & Engineering Best Practices (Q56–Q65)

**Q56. How is "Visibility of System Status" demonstrated?**  
Via typing indicators in AI Chat, progress spinners during scans, live RMS waveform bars in Voice Assistant, and status badges (`GEMINI_API`, `DEMO_MODE`, `VIRUSTOTAL_API`).

**Q57. Give an example of "Error Prevention" in CyberShield AI.**  
Preventing empty/invalid emails or short passwords in `AuthActivity`, validating URLs before scanning, confirming before hashing a file, and never auto-opening scanned QR URLs.

**Q58. Give an example of "User Control and Freedom".**  
Users can start a new chat, clear history, stop spoken TTS audio mid-sentence, switch themes/languages anytime, and cancel external QR link navigation.

**Q59. Give an example of "Recognition Rather Than Recall".**  
Dashboard shortcut buttons, filter chips in Privacy Center (`Camera`, `Microphone`, `Location`), and visual category cards in Cyber Academy.

**Q60. Give an example of "Help Users Recognize, Diagnose, and Recover from Errors".**  
Friendly mapped speech error messages (`SpeechRecognizer.ERROR_*`), offline fallback explanations showing the exact backend URL issue, and actionable steps to fix missing permissions.

**Q61. Why is distinguishing Demo Data from Real Assessments important ethically?**  
Presenting hardcoded or heuristic scores as genuine OS-wide security audits misleads users into false security. CyberShield labels `DEMO_MODE`, `LOCAL_HEURISTICS`, and live API results explicitly.

**Q62. How does CyberShield AI demonstrate "Flexibility and Efficiency of Use"?**  
Users can analyze a suspicious SMS by pasting text, capturing a photo with CameraX OCR, uploading a gallery screenshot, or asking via voice—whichever is fastest for them.

**Q63. What design choices support "Aesthetic and Minimalist Design"?**  
Consistent dark navy/charcoal cards with 1dp subtle borders, high-contrast cyan accents for key actions, and concise progressive disclosure.

**Q64. What makes CyberShield AI a complete semester final project rather than a static prototype?**  
It has real compiled Java activities/fragments, SQLite persistence, CameraX + ML Kit integration, SpeechRecognizer + TTS, PdfDocument export, a working Python FastAPI server, automated tests, and a signed/debug installable APK.

**Q65. If you had 3 more months, what would you add next?**  
Biometric authentication lock for reports, SMS/notification phishing alert listener (opt-in), multi-language Urdu OCR model download, and Play Integrity / SafetyNet posture checks.
