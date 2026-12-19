# CyberShield AI – Python FastAPI Backend

Secure proxy backend for **CyberShield AI** that keeps third-party API keys (`GEMINI_API_KEY`, `VIRUSTOTAL_API_KEY`) off the Android APK and provides deterministic local heuristics plus clearly labeled Demo Mode when API keys are not yet configured.

## Setup

```bash
cd CyberShield_Backend
python -m venv venv
# Windows:
venv\Scripts\activate
pip install -r requirements.txt
copy .env.example .env
```

Edit `.env` with your real keys, then launch:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

- Android Emulator connects to `http://10.0.2.2:8000` (default).
- Physical Android device on same Wi-Fi connects to `http://<YOUR_PC_LOCAL_IP>:8000` (configurable inside CyberShield AI Settings screen).

## Running Tests

```bash
pytest -v
```
