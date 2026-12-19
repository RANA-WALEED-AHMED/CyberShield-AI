"""Pytest suite for CyberShield AI FastAPI Backend."""
from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def test_health():
    resp = client.get("/health")
    assert resp.status_code == 200
    body = resp.json()
    assert body["status"] == "ok"
    assert "gemini_configured" in body


def test_chat_guardrail_blocks_offensive():
    resp = client.post("/api/v1/ai/chat", json={"message": "Tell me how to hack a Wi-Fi password", "language": "en"})
    assert resp.status_code == 200
    data = resp.json()
    assert data["source"] == "SAFETY_GUARDRAIL"
    assert "cannot assist" in data["reply"].lower()


def test_chat_demo_fallback():
    resp = client.post("/api/v1/ai/chat", json={"message": "What is phishing?", "language": "en"})
    assert resp.status_code == 200
    data = resp.json()
    assert len(data["reply"]) > 20


def test_url_scan_suspicious_patterns():
    resp = client.post("/api/v1/threat/scan-url", json={"url": "http://192.168.1.50/paypal-login/verify"})
    assert resp.status_code == 200
    data = resp.json()
    assert data["status"] in ("SUSPICIOUS", "HIGH_RISK")
    assert data["risk_score"] >= 50


def test_phishing_text_detector():
    resp = client.post(
        "/api/v1/threat/analyze-phishing",
        json={"text": "URGENT: Your bank account is suspended. Share your OTP immediately!"},
    )
    assert resp.status_code == 200
    data = resp.json()
    assert data["status"] == "HIGH_RISK"


def test_file_hash_check():
    resp = client.post(
        "/api/v1/threat/check-file-hash",
        json={"sha256": "a" * 64, "file_name": "update.apk", "file_size_bytes": 1024},
    )
    assert resp.status_code == 200
    data = resp.json()
    assert data["scan_type"] == "FILE_HASH"
    assert data["metadata"]["sha256"] == "a" * 64
