# CyberShield AI – Faculty Presentation & Demo Guide

## Suggested 8-Minute Viva & Faculty Demo Script

### Minute 1: Introduction & Architecture Overview
- Introduce **CyberShield AI – Your Personal Cybersecurity Guardian** built 100% in **native Java + XML** on Android Studio with a **Python FastAPI** security proxy backend.
- Highlight the key engineering security decision: **zero API keys embedded in the APK**—Gemini and VirusTotal keys remain safely in `CyberShield_Backend/.env`.

### Minute 2: Splash, Onboarding, Theme & Auth
- Launch the app to show the animated shield splash screen and dark navy/cyan cybersecurity UI.
- Explain **Local Demo Mode vs. Firebase Auth/Firestore** so evaluators understand how it works offline and online.

### Minute 3: Main Security Dashboard
- Point out the custom-drawn Canvas **Hygiene Gauge** (`ThreatGaugeView`) and **Threat Detection Bar Chart** (`SecurityChartView`).
- Emphasize ethical transparency: CyberShield clearly labels Demo data and never fabricates fake OS-level security scores.

### Minute 4: Threat Scanner & Smart Camera (CameraX + ML Kit)
- Open **Scanner** → test a suspicious URL (e.g., `http://192.168.1.50/paypal-login/verify`) and show the risk indicators, score, and non-guarantee disclaimer.
- Open **Smart Camera** → scan a QR code or select a screenshot from Gallery. Explain that **CyberShield never auto-opens QR links**; it inspects the destination first.
- Show **File Hash Checker** computing SHA-256 locally without uploading private files.

### Minute 5: Cyber AI Assistant & Voice Assistant
- Open **AI Chat** → ask a defensive question, toggle **English / Urdu**, attach a screenshot, and test an offensive query to show the **defensive safety guardrail**.
- Open **Voice AI** → tap **Start Listening**, speak a question, point out the live `VoiceWaveformView`, and show `TextToSpeech` reading the reply aloud.

### Minute 6: Privacy Center & Network Security Center
- Show **Privacy Center** auditing Camera, Microphone, and Location permissions on installed apps and opening Android System Settings.
- Show **Network Security** displaying authorized connection info and your personal **Known Devices Inventory** (explaining why unauthorized LAN scanning is avoided).

### Minute 7: Cyber Academy & PDF Security Reports
- Open **Cyber Academy** → show the 5 categories, answer a quiz question to show instant feedback & badge unlocking, and export a **Certificate PDF**.
- Open **Security Reports** → export a scan report as a real Android **PDF** and open the native Share sheet.

### Minute 8: HCI Principles & Conclusion
- Summarize how **visibility of system status**, **error prevention**, **user control**, and **plain-language explanations** make cybersecurity accessible to everyday mobile users.
