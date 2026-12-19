# CyberShield AI – AI Models, Services & APIs Documentation

This document strictly records only the AI services, on-device ML libraries, speech APIs, and security APIs actually integrated into **CyberShield AI**.

---

## 1. Google Gemini API (Conversational, Vision & Quiz AI)
- **Provider:** Google AI (`generativelanguage.googleapis.com`)
- **Model Name:** `gemini-2.5-flash` (configurable via `GEMINI_MODEL` in `CyberShield_Backend/.env`)
- **Purpose:**
  1. Defensive cybersecurity chatbot answering questions in English and Urdu.
  2. Multimodal screenshot/image inspection for scam and phishing indicators.
  3. Dynamic MCQ quiz generation for Cyber Academy.
- **Input:**
  - Chat: System instruction (`DEFENSIVE_SYSTEM_PROMPT`), up to 10 recent history turns, user prompt, language code (`en`/`ur`).
  - Vision: Base64-encoded JPEG/PNG image (`inline_data`) + inspection prompt.
  - Quiz: Topic category, difficulty, question count.
- **Output:** Natural-language explanation or JSON MCQ array; wrapped in `ChatResponse` / `QuizGenerateResponse` with `source="GEMINI_API"` or `source="DEMO_MODE"`.
- **Integration Process:** Android `ApiClient` sends JSON over HTTP/HTTPS to `CyberShield_Backend` (`/api/v1/ai/chat`, `/api/v1/ai/analyze-image`, `/api/v1/academy/generate-quiz`). FastAPI attaches `GEMINI_API_KEY` server-side and forwards to Google's `generateContent` REST endpoint.
- **Configuration:** Set `GEMINI_API_KEY` inside `CyberShield_Backend/.env`.
- **Limitations & Free-Tier Considerations:** Requires active internet and API quota; rate limits apply on free-tier keys. When unconfigured or offline, CyberShield explicitly activates `DEMO_MODE` fallback rather than fabricating live AI status.

---

## 2. Google ML Kit – Barcode Scanning
- **Provider:** Google ML Kit (On-Device Vision SDK)
- **Library:** `com.google.mlkit:barcode-scanning:17.3.0`
- **Purpose:** Real-time QR code and barcode detection from CameraX video frames and gallery images.
- **Input:** `InputImage` constructed from CameraX `ImageProxy` or image file URI.
- **Output:** Decoded raw string payload (e.g., URL or plain text).
- **Integration Process:** Implemented in `QrAndOcrAnalyzer.java`, bound to CameraX `ImageAnalysis` inside `CameraScannerActivity.java`.
- **Configuration:** Bundled via Gradle; no API key required; runs completely offline on-device.
- **Limitations:** Requires adequate lighting and focus; small or damaged QR codes may need closer framing.

---

## 3. Google ML Kit – Text Recognition (OCR)
- **Provider:** Google ML Kit (On-Device Vision SDK)
- **Library:** `com.google.mlkit:text-recognition:16.0.1`
- **Purpose:** Extracts text from captured camera photos or gallery screenshots so users can analyze SMS/email screenshots for phishing indicators.
- **Input:** Bitmap or gallery URI wrapped as `InputImage`.
- **Output:** Extracted multi-line plain text (`visionText.getText()`).
- **Integration Process:** Implemented in `QrAndOcrAnalyzer.extractTextFromBitmap()` and `extractTextFromUri()`, feeding directly into `ThreatRepository.analyzePhishing()`.
- **Configuration:** Runs offline on-device; no API key needed.
- **Limitations:** Uses Latin script recognizer (`TextRecognizerOptions.DEFAULT_OPTIONS`); stylized fonts or low-resolution screenshots reduce OCR accuracy.

---

## 4. Android SpeechRecognizer (Speech-to-Text)
- **Provider:** Android Platform (`android.speech.SpeechRecognizer`)
- **Purpose:** Converts user voice queries into text for hands-free interaction in the Voice Assistant.
- **Input:** Live microphone audio stream (`RECORD_AUDIO` permission) with locale `en-US` or `ur-PK`.
- **Output:** Recognized transcript string (`RESULTS_RECOGNITION`) and RMS audio levels (`onRmsChanged`) driving `VoiceWaveformView`.
- **Integration Process:** Wrapped in `VoiceAssistantManager.java` and controlled by `VoiceAssistantActivity.java`.
- **Limitations:** Depends on an installed Android speech recognition service (e.g., Google app) and usually requires network connectivity on most devices; gracefully reports unavailability on minimal emulators.

---

## 5. Android TextToSpeech (TTS)
- **Provider:** Android Platform (`android.speech.tts.TextToSpeech`)
- **Purpose:** Reads Cyber AI Assistant replies aloud to the user with a Stop Audio interrupt control.
- **Input:** Sanitized AI text response and target locale (`Locale.US` or `ur-PK`).
- **Output:** Spoken device audio + utterance start/done callbacks.
- **Integration Process:** Initialized in `VoiceAssistantManager.initTts()` with `UtteranceProgressListener`.
- **Limitations:** If an Urdu voice pack is missing on the phone, `VoiceAssistantManager` automatically falls back to `Locale.US`.

---

## 6. VirusTotal API v3 (Threat Intelligence)
- **Provider:** VirusTotal (`www.virustotal.com/api/v3`)
- **Purpose:** Multi-engine reputation lookup for URLs and SHA-256 file hashes.
- **Input:** Base64-URL-encoded URL (`/urls/{id}`) or 64-char SHA-256 hex digest (`/files/{sha256}`).
- **Output:** `last_analysis_stats` (`malicious`, `suspicious`, `harmless`, `undetected`).
- **Integration Process:** Queried exclusively from `CyberShield_Backend/app/services/virustotal_service.py` using `VIRUSTOTAL_API_KEY`. Combined with local URL heuristics.
- **Configuration:** Set `VIRUSTOTAL_API_KEY` in `CyberShield_Backend/.env`.
- **Limitations & Ethical Note:** Public API free tier has request-rate limits (4 requests/minute). Zero detections never prove a target is 100% safe, and private files are never uploaded—only their SHA-256 hashes are checked.

---

## 7. Firebase Authentication & Cloud Firestore
- **Provider:** Google Firebase (`firebase-bom:33.7.0`)
- **Purpose:** User sign-in/registration (`firebase-auth`) and optional cloud synchronization of chat and scan history (`firebase-firestore`).
- **Configuration:** Place your Firebase Console `google-services.json` into `CyberShield_Android/app/`. When absent, `FirebaseService` safely disables cloud calls and runs on local SQLite (`CyberShieldDbHelper`).
