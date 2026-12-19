# CyberShield AI – Installation & Setup Guide

Follow this step-by-step guide to open **CyberShield AI** in Android Studio, configure the FastAPI backend and optional Firebase/API credentials, and run or install the APK on a physical Android phone.

---

## 1. Installing Android Studio
1. Download and install the latest stable **Android Studio** from [developer.android.com/studio](https://developer.android.com/studio).
2. During setup, install **Android SDK Platform 36**, **Android SDK Build-Tools 36.0.0**, and **Android SDK Platform-Tools**.

## 2. Opening the Generated Project
1. Launch **Android Studio**.
2. Click **Open** and select the folder:
   `CyberShield_AI_Final_Project/CyberShield_Android`
3. Trust the project if prompted.

## 3. Gradle Synchronization
1. Android Studio automatically reads `settings.gradle`, `build.gradle`, `app/build.gradle`, and `gradle/wrapper/gradle-wrapper.properties` (Gradle 9.6.0, AGP 9.4.1).
2. Wait for Gradle Sync to finish downloading dependencies (`androidx.*`, `CameraX`, `ML Kit`, `OkHttp`, `Gson`, `Firebase BOM`).
3. If needed, click **File → Sync Project with Gradle Files**.

## 4. Configuring Firebase (Optional – Cloud Auth & Firestore)
The app works out-of-the-box in **Local Demo Mode** without Firebase. To enable live Firebase Authentication and Cloud Firestore sync:
1. Open [console.firebase.google.com](https://console.firebase.google.com) and create a project (e.g., `CyberShield-AI`).
2. Add an Android app with package name **`com.cybershield.ai`** (or `com.cybershield.ai.debug` for debug builds).
3. Enable **Authentication → Sign-in method → Email/Password**.
4. Create a **Cloud Firestore** database in test/production rules mode.
5. Download **`google-services.json`** and copy it into:
   `CyberShield_Android/app/google-services.json`
6. Re-sync Gradle (`app/build.gradle` automatically detects `google-services.json` and applies `com.google.gms.google-services`).

## 5. Configuring the Python FastAPI Backend & API Keys (Gemini + VirusTotal)
All private API keys stay safely on the backend—never inside the Android APK.
1. Open a terminal in `CyberShield_AI_Final_Project/CyberShield_Backend`:
   ```bash
   python -m venv venv
   venv\Scripts\activate
   pip install -r requirements.txt
   copy .env.example .env
   ```
2. Open `.env` and add your keys:
   - **`GEMINI_API_KEY`**: Obtain from Google AI Studio ([aistudio.google.com](https://aistudio.google.com)).
   - **`VIRUSTOTAL_API_KEY`**: Obtain from VirusTotal ([virustotal.com](https://www.virustotal.com)).
3. Start the server:
   ```bash
   uvicorn app.main:app --host 0.0.0.0 --port 8000
   ```
4. Verify in browser: `http://localhost:8000/health`.
5. In the Android app:
   - **Android Emulator:** Keep default Backend URL `http://10.0.2.2:8000`.
   - **Physical Phone on same Wi-Fi:** Open **Profile & Settings** inside CyberShield AI and set Backend URL to `http://<YOUR_PC_LAN_IP>:8000`, then tap **Test Health**.

## 6. Connecting a Physical Android Phone (USB Debugging)
1. On your Android phone, open **Settings → About phone**.
2. Tap **Build number** 7 times until *"You are now a developer!"* appears.
3. Open **Settings → System → Developer options** and enable **USB debugging**.
4. Connect the phone to your PC via USB cable and tap **Allow USB debugging** on the phone prompt.
5. In Android Studio, select your physical device in the top device dropdown and click **Run (▶)**.

## 7. Building & Installing the APK Manually
### Option A: Use the Prebuilt Debug APK
1. Locate `CyberShield_AI_Final_Project/APK/CyberShield_AI.apk`.
2. Transfer it to your Android phone or run:
   ```bash
   adb install -r APK/CyberShield_AI.apk
   ```
3. If installing directly on the phone file manager, allow **"Install unknown apps"** when prompted.

### Option B: Rebuild APK in Android Studio or Terminal
- In Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
- Or in terminal inside `CyberShield_Android/`:
  ```bash
  gradlew.bat assembleDebug
  ```
  Output APK: `app/build/outputs/apk/debug/app-debug.apk`.
