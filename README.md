# CyberShield AI – Your Personal Cybersecurity Guardian

**An AI-Powered Cybersecurity Application | Android + Python FastAPI Backend**

CyberShield AI is a cybersecurity application designed to help users identify potential digital threats, analyze suspicious URLs, improve online safety, and learn essential cybersecurity concepts.

## Project Structure

- **CyberShield_Android/** – Native Android application built using Java and XML.
- **CyberShield_Backend/** – Python FastAPI backend for secure API communication and threat analysis.
- **CyberShield_Documentation/** – Academic and technical project documentation.
- **APK/** – Installable Android application.
- **screenshots/** – Application screenshots.

## Key Technologies

| Component | Technology |
|---|---|
| Android | Java, XML |
| Backend | Python, FastAPI |
| AI Integration | Google Gemini API |
| Threat Intelligence | VirusTotal API |
| Database | SQLite / Firebase |
| Development | Android Studio, Python |

## Main Modules

- AI Cybersecurity Assistant
- Threat Detection and URL Analysis
- Cybersecurity Learning Academy
- Security Reports
- Network Security
- Privacy and Security Center
- Voice Assistant

*Feature availability depends on API configuration and implementation.*

## Backend Setup

Navigate to the backend directory:

```bash
cd CyberShield_Backend
```

Create and activate a virtual environment, install dependencies, configure environment variables using `.env.example`, and start the server:

```bash
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

Never upload actual API keys or `.env` files to GitHub.

## Android Setup

1. Open `CyberShield_Android` in Android Studio.
2. Allow Gradle synchronization to complete.
3. Configure the backend URL in the application settings.
4. Run the application on an Android device or emulator.

## Documentation

Detailed documentation is available in `CyberShield_Documentation/`, including:

- Project Report
- Technical Documentation
- Database Documentation
- AI Models and APIs
- Installation Guide
- Testing Documentation
- HCI Principles
- Viva Preparation

## Project Information

**Project:** CyberShield AI  
**Platform:** Android  
**Backend:** Python FastAPI  
**Purpose:** AI-assisted cybersecurity and digital safety

---

Developed as an academic software engineering project.