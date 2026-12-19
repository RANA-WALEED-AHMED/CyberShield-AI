"""Threat analysis service combining deterministic heuristics, VirusTotal v3 API, and Gemini."""
import base64
import ipaddress
import re
from urllib.parse import urlparse
from typing import List, Dict, Any
import httpx

from app.config import settings
from app.models.schemas import ThreatAssessmentResponse

SUSPICIOUS_TLDS = {
    ".tk", ".ml", ".ga", ".cf", ".gq", ".xyz", ".top", ".click", ".buzz", ".work", ".zip"
}
SHORTENERS = {"bit.ly", "tinyurl.com", "t.co", "goo.gl", "rb.gy", "ow.ly", "is.gd", "cutt.ly"}
PHISHING_URL_KEYWORDS = {
    "login", "verify", "secure", "update", "banking", "wallet", "account",
    "confirm", "suspend", "unlock", "signin", "otp", "password", "prize"
}


def analyze_url_heuristics(raw_url: str) -> Dict[str, Any]:
    """Perform deterministic defensive URL inspection."""
    normalized = raw_url.strip()
    if "://" not in normalized:
        normalized = "http://" + normalized

    parsed = urlparse(normalized)
    host = (parsed.hostname or "").lower()
    scheme = parsed.scheme.lower()
    indicators: List[str] = []
    score = 0

    if not host:
        return {
            "normalized": normalized,
            "host": "",
            "scheme": scheme,
            "score": 60,
            "indicators": ["Malformed URL: missing valid hostname."],
        }

    if scheme != "https":
        score += 20
        indicators.append(f"Non-HTTPS scheme ({scheme or 'none'}): traffic is not TLS-encrypted.")

    try:
        ipaddress.ip_address(host)
        score += 35
        indicators.append("Direct IP address used instead of a registered domain name.")
    except ValueError:
        pass

    if "@" in normalized:
        score += 30
        indicators.append("Contains '@' character which can obscure the real destination host.")

    if host.startswith("xn--") or ".xn--" in host:
        score += 30
        indicators.append("Punycode (xn--) internationalized domain detected; check for homoglyph spoofing.")

    if any(host.endswith(tld) for tld in SUSPICIOUS_TLDS):
        score += 18
        indicators.append("Uses a high-abuse top-level domain often seen in disposable campaigns.")

    if host in SHORTENERS:
        score += 20
        indicators.append("URL shortener hides the true final destination until expanded.")

    dot_count = host.count(".")
    if dot_count >= 3:
        score += 15
        indicators.append(f"Excessive subdomains ({dot_count} dots) often used to mimic trusted brands.")

    path_and_query = f"{parsed.path}?{parsed.query}".lower()
    matched_kw = [kw for kw in PHISHING_URL_KEYWORDS if kw in host or kw in path_and_query]
    if matched_kw:
        score += min(25, 8 * len(matched_kw))
        indicators.append(f"Sensitive/lure keywords detected in URL: {', '.join(matched_kw[:5])}.")

    if len(normalized) > 120:
        score += 10
        indicators.append("Unusually long URL string (>120 characters).")

    return {
        "normalized": normalized,
        "host": host,
        "scheme": scheme,
        "score": min(100, score),
        "indicators": indicators,
    }


async def scan_url(raw_url: str) -> ThreatAssessmentResponse:
    """Inspect a URL via heuristics and optional VirusTotal v3 API."""
    heur = analyze_url_heuristics(raw_url)
    indicators = list(heur["indicators"])
    score = heur["score"]
    api_source = "LOCAL_HEURISTICS"
    vt_meta: Dict[str, Any] = {
        "normalized_url": heur["normalized"],
        "domain": heur["host"],
        "https": heur["scheme"] == "https",
        "virustotal_configured": settings.is_virustotal_configured(),
    }

    if settings.is_virustotal_configured() and heur["host"]:
        try:
            url_id = base64.urlsafe_b64encode(heur["normalized"].encode()).decode().rstrip("=")
            headers = {"x-apikey": settings.VIRUSTOTAL_API_KEY}
            async with httpx.AsyncClient(timeout=15.0) as client:
                resp = await client.get(
                    f"https://www.virustotal.com/api/v3/urls/{url_id}",
                    headers=headers,
                )
                if resp.status_code == 404:
                    submit = await client.post(
                        "https://www.virustotal.com/api/v3/urls",
                        headers=headers,
                        data={"url": heur["normalized"]},
                    )
                    vt_meta["vt_submission_status"] = submit.status_code
                    indicators.append("Submitted URL to VirusTotal; reputation report pending.")
                elif resp.is_success:
                    stats = (
                        resp.json()
                        .get("data", {})
                        .get("attributes", {})
                        .get("last_analysis_stats", {})
                    )
                    malicious = int(stats.get("malicious", 0))
                    suspicious = int(stats.get("suspicious", 0))
                    harmless = int(stats.get("harmless", 0))
                    vt_meta["vt_stats"] = stats
                    api_source = "VIRUSTOTAL_API"
                    if malicious > 0 or suspicious > 0:
                        score = max(score, min(100, 50 + malicious * 10 + suspicious * 5))
                        indicators.insert(
                            0,
                            f"VirusTotal flagged {malicious} malicious and {suspicious} suspicious engines (harmless: {harmless}).",
                        )
                    else:
                        indicators.append(
                            f"VirusTotal returned 0 malicious detections ({harmless} harmless). "
                            "Note: zero detections do not guarantee absolute safety."
                        )
        except Exception as exc:
            indicators.append(f"VirusTotal lookup skipped due to error: {type(exc).__name__}.")
    else:
        indicators.append("VirusTotal API key not configured; showing deterministic local URL inspection.")

    if score >= 60:
        status = "HIGH_RISK"
    elif score >= 25:
        status = "SUSPICIOUS"
    elif heur["host"]:
        status = "SAFE_LOOKING"
    else:
        status = "UNKNOWN_UNVERIFIED"

    explanation = (
        f"Analyzed '{heur['normalized']}' using {api_source}. "
        + ("Warning signs were detected; exercise caution." if score >= 25
           else "No obvious structural red flags found, though CyberShield never guarantees absolute safety.")
    )

    recommendations = [
        "Verify the domain spelling manually before entering any credentials.",
        "Avoid downloading APK or executable files from unverified links.",
        "Use a password manager that auto-fills only on exact legitimate domains.",
    ]

    return ThreatAssessmentResponse(
        target=heur["normalized"],
        scan_type="URL_SCAN",
        status=status,
        risk_score=score,
        indicators=indicators if indicators else ["No structural anomalies detected."],
        explanation=explanation,
        recommendations=recommendations,
        api_source=api_source,
        is_demo=not settings.is_virustotal_configured(),
        metadata=vt_meta,
    )


def analyze_phishing_text(text: str) -> ThreatAssessmentResponse:
    """Analyze text/SMS/email for phishing, urgency, impersonation, and lure patterns."""
    lowered = text.lower()
    indicators: List[str] = []
    score = 0

    urgency_terms = ["urgent", "immediately", "within 24 hours", "suspended", "locked", "final warning", "act now"]
    impersonation_terms = ["bank", "irs", "fbr", "paypal", "google", "microsoft", "whatsapp", "easypaisa", "jazzcash", "support team"]
    credential_terms = ["otp", "pin", "password", "cvv", "verify your account", "click below", "confirm identity", "gift card"]

    found_urgency = [t for t in urgency_terms if t in lowered]
    found_impersonation = [t for t in impersonation_terms if t in lowered]
    found_cred = [t for t in credential_terms if t in lowered]

    if found_urgency:
        score += min(35, 15 * len(found_urgency))
        indicators.append(f"Urgency / fear tactics: {', '.join(found_urgency)}")
    if found_impersonation:
        score += min(30, 15 * len(found_impersonation))
        indicators.append(f"Possible brand/authority impersonation references: {', '.join(found_impersonation)}")
    if found_cred:
        score += min(40, 20 * len(found_cred))
        indicators.append(f"Credential or payment harvesting language: {', '.join(found_cred)}")

    urls = re.findall(r"https?://[^\s]+", text)
    for u in urls[:3]:
        u_heur = analyze_url_heuristics(u)
        if u_heur["score"] >= 25:
            score += 20
            indicators.append(f"Embedded suspicious URL ({u}): {'; '.join(u_heur['indicators'][:2])}")

    score = min(100, score)
    if score >= 60:
        status = "HIGH_RISK"
    elif score >= 25:
        status = "SUSPICIOUS"
    else:
        status = "SAFE_LOOKING"

    return ThreatAssessmentResponse(
        target=text[:80] + ("..." if len(text) > 80 else ""),
        scan_type="PHISHING_TEXT",
        status=status,
        risk_score=score,
        indicators=indicators if indicators else ["No common phishing urgency or credential lure markers found."],
        explanation=(
            "Message contains strong social-engineering markers."
            if score >= 25
            else "No obvious phishing markers found, but still verify unexpected senders via official channels."
        ),
        recommendations=[
            "Contact the organization directly through its official app or website—never via the message's link.",
            "Never share OTP codes, PINs, or passwords over SMS, WhatsApp, or email.",
        ],
        api_source="LOCAL_HEURISTICS",
        is_demo=False,
        metadata={"urls_extracted": urls},
    )


async def check_file_hash(sha256: str, file_name: str = None, file_size_bytes: int = None) -> ThreatAssessmentResponse:
    """Check a SHA-256 file hash via VirusTotal v3 API without uploading the private file."""
    clean_hash = sha256.strip().lower()
    indicators: List[str] = []
    score = 0
    api_source = "LOCAL_HEURISTICS"
    meta: Dict[str, Any] = {
        "sha256": clean_hash,
        "file_name": file_name or "unknown",
        "file_size_bytes": file_size_bytes,
        "privacy_note": "Only SHA-256 cryptographic hash is queried; file bytes are never uploaded.",
    }

    if file_name and file_name.lower().endswith((".apk", ".exe", ".bat", ".scr", ".js")):
        score += 20
        indicators.append(f"Executable or installer extension detected ({file_name}).")

    if settings.is_virustotal_configured():
        try:
            headers = {"x-apikey": settings.VIRUSTOTAL_API_KEY}
            async with httpx.AsyncClient(timeout=15.0) as client:
                resp = await client.get(
                    f"https://www.virustotal.com/api/v3/files/{clean_hash}",
                    headers=headers,
                )
                if resp.status_code == 404:
                    api_source = "VIRUSTOTAL_API"
                    indicators.append("Hash not found in VirusTotal database (UNKNOWN/UNVERIFIED). File was NOT uploaded.")
                    status = "UNKNOWN_UNVERIFIED"
                elif resp.is_success:
                    api_source = "VIRUSTOTAL_API"
                    stats = (
                        resp.json()
                        .get("data", {})
                        .get("attributes", {})
                        .get("last_analysis_stats", {})
                    )
                    malicious = int(stats.get("malicious", 0))
                    suspicious = int(stats.get("suspicious", 0))
                    undetected = int(stats.get("undetected", 0))
                    meta["vt_stats"] = stats
                    if malicious > 0 or suspicious > 0:
                        score = max(score, min(100, 60 + malicious * 5))
                        status = "HIGH_RISK"
                        indicators.insert(0, f"VirusTotal engines flagged {malicious} malicious, {suspicious} suspicious.")
                    else:
                        status = "SAFE_LOOKING"
                        indicators.append(
                            f"0 malicious detections across {undetected} VirusTotal engines. "
                            "Zero detections never guarantee a file is completely safe."
                        )
                else:
                    status = "UNKNOWN_UNVERIFIED"
                    indicators.append(f"VirusTotal API returned HTTP {resp.status_code}.")
        except Exception as exc:
            status = "UNKNOWN_UNVERIFIED"
            indicators.append(f"VirusTotal hash lookup error: {type(exc).__name__}.")
    else:
        status = "UNKNOWN_UNVERIFIED"
        indicators.append("VirusTotal API key not configured; hash computed locally only.")

    return ThreatAssessmentResponse(
        target=file_name or clean_hash,
        scan_type="FILE_HASH",
        status=status,
        risk_score=score,
        indicators=indicators,
        explanation="Hash-only reputation check preserves user privacy by never uploading private file contents.",
        recommendations=[
            "Install Android apps only from trusted stores (e.g., Google Play) with Play Protect enabled.",
            "Do not open unexpected archive or APK attachments from unknown senders.",
        ],
        api_source=api_source,
        is_demo=not settings.is_virustotal_configured(),
        metadata=meta,
    )
