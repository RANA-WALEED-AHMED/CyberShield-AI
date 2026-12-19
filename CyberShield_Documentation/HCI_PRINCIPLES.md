# Human-Computer Interaction (HCI) Principles in CyberShield AI

CyberShield AI was designed explicitly around **Jakob Nielsen's 10 Usability Heuristics** to transform complex cybersecurity workflows into clear, trustworthy mobile interactions.

| # | HCI Principle | Implementation in CyberShield AI |
|---|---|---|
| 1 | **Visibility of System Status** | Animated splash progress, `layoutTypingIndicator` ("CyberShield AI is analyzing...") in `AiAssistantFragment`, `progressScanner` during URL/file scans, live `VoiceWaveformView` RMS bars during speech capture, and clear badges (`GEMINI_API`, `VIRUSTOTAL_API`, `LOCAL_HEURISTICS`, `DEMO_MODE`). |
| 2 | **Match Between System & Real World** | Plain-English (and Urdu) explanations instead of raw HTTP/regex codes: e.g., *"Uses raw IPv4 host instead of a registered domain name"* and *"Urgency / pressure tactics"* rather than cryptic error flags. |
| 3 | **User Control and Freedom** | `Back` buttons on every secondary activity, `Stop Audio` button on `VoiceAssistantActivity`, `New` and `Clear` conversation controls in AI Chat, theme switcher (Dark/Light), and explicit confirmation before opening any QR URL. |
| 4 | **Consistency and Standards** | Uniform Material 3 dark navy & cyan design tokens (`colors.xml`), standardized 5-tab `BottomNavigationView`, consistent card geometry (`bg_card_cyber.xml`), and standard Android `Intent.ACTION_SEND` & `ACTION_APPLICATION_DETAILS_SETTINGS` patterns. |
| 5 | **Error Prevention** | Email format and 6-character password validation in `AuthActivity`; URL validation in `ScannerHubFragment`; offensive-query refusal guardrails; confirmation dialog before hashing a file or opening an external QR URL; never auto-opening scanned QR links. |
| 6 | **Recognition Rather Than Recall** | Quick shortcut grid on `DashboardFragment`, pre-populated language & filter chips (`All Sensitive`, `Camera`, `Microphone`, `Location`, `Review Suggested`) in `PrivacyCenterActivity`, and clickable Cyber Academy category cards showing earned badges. |
| 7 | **Flexibility and Efficiency of Use** | Dual text + voice + camera/gallery input paths into the AI Assistant; one-tap `Quick Hygiene Check`; bilingual English/Urdu toggle; direct jump from Dashboard shortcuts to any specialized tool. |
| 8 | **Aesthetic and Minimalist Design** | High-contrast dark navy (`#070D19`) and charcoal (`#0F172A`) cards with restrained electric blue/cyan accents, generous padding, and custom Canvas visualizations (`ThreatGaugeView`, `SecurityChartView`) keeping clutter low. |
| 9 | **Help Users Recognize, Diagnose, and Recover from Errors** | Descriptive error messages in `VoiceAssistantManager` (mic permission denied, recognizer unavailable, network timeout), actionable fallback messages when FastAPI/Gemini is offline, and local SQLite persistence when Firebase is unconfigured. |
| 10 | **Help and Documentation** | Built-in **Cyber Academy** with 5 interactive lessons and answer explanations, inline disclaimers (*"Zero detections never guarantee a URL, message, or file is 100% safe"*), permission explanations in `PrivacyCenterActivity`, and router hardening tips in `NetworkSecurityActivity`. |
