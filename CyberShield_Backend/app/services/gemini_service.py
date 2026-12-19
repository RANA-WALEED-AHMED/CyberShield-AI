"""Google Gemini REST API service with strict defensive cybersecurity guardrails."""
import json
import re
from typing import List, Dict, Any, Optional
import httpx

from app.config import settings
from app.models.schemas import ChatHistoryItem, ChatResponse, QuizItem, QuizGenerateResponse

DEFENSIVE_SYSTEM_PROMPT = (
    "You are CyberShield AI, a defensive personal cybersecurity guardian and educator. "
    "Explain phishing, malware, ransomware, online scams, password hygiene, encryption, "
    "network defense, and mobile privacy in clear, practical language. "
    "STRICT POLICY: Never assist with unauthorized access, hacking targets, credential theft, "
    "exploit writing, malware deployment, or bypassing security controls. If asked for offensive "
    "assistance, politely refuse and offer defensive guidance instead. "
    "Never guarantee that any URL, message, or file is 100% safe. "
    "Respond in the requested language (English or Urdu when requested)."
)

OFFENSIVE_BLOCK_PATTERNS = [
    r"\bhow to hack\b",
    r"\bsteal password\b",
    r"\bphishing kit\b",
    r"\bcreate malware\b",
    r"\bwrite ransomware\b",
    r"\bbypass 2fa\b",
    r"\bcrack wi-?fi\b",
    r"\bsql injection payload\b",
    r"\bddos attack\b",
]


def _is_offensive_request(text: str) -> bool:
    lowered = text.lower()
    return any(re.search(pattern, lowered) for pattern in OFFENSIVE_BLOCK_PATTERNS)


def _language_instruction(language: str) -> str:
    if language.lower().startswith("ur"):
        return "Respond clearly in Urdu (اردو) using helpful cybersecurity terminology."
    return "Respond clearly in English."


async def generate_chat_reply(
    message: str,
    history: List[ChatHistoryItem],
    language: str = "en",
) -> ChatResponse:
    """Generate a defensive cybersecurity assistant reply via Gemini API or labeled demo mode."""
    if _is_offensive_request(message):
        refusal = (
            "I cannot assist with unauthorized access, credential theft, malware creation, or "
            "attacks against systems. CyberShield AI strictly follows defensive cybersecurity "
            "principles. I can, however, explain how these attacks work conceptually and how "
            "to defend your accounts and devices against them."
        )
        if language.lower().startswith("ur"):
            refusal = (
                "میں غیر مجاز رسائی، پاس ورڈ چوری، میلویئر بنانے یا کسی سسٹم پر حملے میں مدد نہیں کر سکتا۔ "
                "CyberShield AI صرف دفاعی سائبر سیکیورٹی اصولوں پر عمل کرتا ہے۔ میں آپ کو بتا سکتا ہوں کہ "
                "اپنے اکاؤنٹس اور ڈیوائسز کو ان خطرات سے کیسے محفوظ رکھا جائے۔"
            )
        return ChatResponse(
            reply=refusal,
            source="SAFETY_GUARDRAIL",
            model="defensive-policy-filter",
            is_demo=False,
        )

    if not settings.is_gemini_configured():
        return _demo_chat_reply(message, language)

    url = (
        f"https://generativelanguage.googleapis.com/v1beta/models/"
        f"{settings.GEMINI_MODEL}:generateContent?key={settings.GEMINI_API_KEY}"
    )

    contents: List[Dict[str, Any]] = []
    for item in history[-10:]:
        role = "model" if item.role == "model" else "user"
        contents.append({"role": role, "parts": [{"text": item.content}]})

    contents.append({
        "role": "user",
        "parts": [{"text": f"{_language_instruction(language)}\n\nUser query: {message}"}],
    })

    payload = {
        "system_instruction": {"parts": [{"text": DEFENSIVE_SYSTEM_PROMPT}]},
        "contents": contents,
        "generationConfig": {"temperature": 0.4, "maxOutputTokens": 1024},
    }

    try:
        async with httpx.AsyncClient(timeout=25.0) as client:
            resp = await client.post(url, json=payload)
            resp.raise_for_status()
            data = resp.json()
            text = (
                data.get("candidates", [{}])[0]
                .get("content", {})
                .get("parts", [{}])[0]
                .get("text", "")
                .strip()
            )
            if not text:
                raise ValueError("Empty response from Gemini API.")
            return ChatResponse(
                reply=text,
                source="GEMINI_API",
                model=settings.GEMINI_MODEL,
                is_demo=False,
            )
    except Exception as exc:
        if settings.DEMO_FALLBACK:
            demo = _demo_chat_reply(message, language)
            demo.disclaimer = f"Gemini API unavailable ({type(exc).__name__}); showing Demo Mode guidance."
            return demo
        raise


async def analyze_image_with_gemini(
    image_base64: str,
    mime_type: str,
    prompt: str,
    language: str = "en",
) -> ChatResponse:
    """Analyze a screenshot or image using Gemini multimodal vision."""
    if not settings.is_gemini_configured():
        return ChatResponse(
            reply=(
                "[DEMO MODE - Gemini API Key Not Configured]\n\n"
                "To run live AI screenshot/image vision analysis, add GEMINI_API_KEY in "
                "CyberShield_Backend/.env or configure an API key in Android Settings.\n\n"
                "Manual Screenshot Safety Checklist:\n"
                "1. Verify the sender's actual email/domain, not just the display name.\n"
                "2. Watch for artificial urgency ('Account suspended in 24h').\n"
                "3. Inspect URLs for misspelled brand names or extra subdomains.\n"
                "4. Never enter OTPs or passwords via links inside unexpected screenshots/messages."
            ),
            source="DEMO_MODE",
            model="demo-vision-fallback",
            is_demo=True,
            disclaimer="Demo Mode response because GEMINI_API_KEY is not configured.",
        )

    url = (
        f"https://generativelanguage.googleapis.com/v1beta/models/"
        f"{settings.GEMINI_MODEL}:generateContent?key={settings.GEMINI_API_KEY}"
    )

    clean_b64 = image_base64.split(",")[-1].strip()
    payload = {
        "system_instruction": {"parts": [{"text": DEFENSIVE_SYSTEM_PROMPT}]},
        "contents": [
            {
                "role": "user",
                "parts": [
                    {
                        "text": (
                            f"{_language_instruction(language)}\n"
                            "Inspect this screenshot or image for phishing indicators, fake login forms, "
                            "scam language, impersonation clues, or suspicious URLs. "
                            "Explain findings clearly and defensively.\n\n"
                            f"User prompt: {prompt}"
                        )
                    },
                    {"inline_data": {"mime_type": mime_type, "data": clean_b64}},
                ],
            }
        ],
        "generationConfig": {"temperature": 0.3, "maxOutputTokens": 1024},
    }

    async with httpx.AsyncClient(timeout=30.0) as client:
        resp = await client.post(url, json=payload)
        resp.raise_for_status()
        data = resp.json()
        text = (
            data.get("candidates", [{}])[0]
            .get("content", {})
            .get("parts", [{}])[0]
            .get("text", "")
            .strip()
        )
        return ChatResponse(
            reply=text or "No analysis text returned by Gemini.",
            source="GEMINI_API",
            model=settings.GEMINI_MODEL,
            is_demo=False,
        )


async def generate_quiz_with_gemini(category: str, difficulty: str, count: int) -> QuizGenerateResponse:
    """Generate MCQ cybersecurity quiz questions using Gemini or curated fallback."""
    if not settings.is_gemini_configured():
        return QuizGenerateResponse(
            category=category,
            questions=_fallback_quiz(category, count),
            source="DEMO_MODE",
            is_demo=True,
        )

    url = (
        f"https://generativelanguage.googleapis.com/v1beta/models/"
        f"{settings.GEMINI_MODEL}:generateContent?key={settings.GEMINI_API_KEY}"
    )
    prompt = (
        f"Generate {count} multiple-choice cybersecurity quiz questions on '{category}' "
        f"at '{difficulty}' level. Return ONLY valid JSON array of objects with keys: "
        "question (string), options (array of 4 strings), correct_index (int 0-3), explanation (string)."
    )
    payload = {
        "contents": [{"role": "user", "parts": [{"text": prompt}]}],
        "generationConfig": {"temperature": 0.4, "maxOutputTokens": 1200},
    }
    try:
        async with httpx.AsyncClient(timeout=25.0) as client:
            resp = await client.post(url, json=payload)
            resp.raise_for_status()
            raw = resp.json()["candidates"][0]["content"]["parts"][0]["text"]
            match = re.search(r"\[.*\]", raw, re.DOTALL)
            parsed = json.loads(match.group(0) if match else raw)
            items = [QuizItem(**q) for q in parsed[:count]]
            return QuizGenerateResponse(
                category=category,
                questions=items,
                source="GEMINI_API",
                is_demo=False,
            )
    except Exception:
        return QuizGenerateResponse(
            category=category,
            questions=_fallback_quiz(category, count),
            source="DEMO_MODE",
            is_demo=True,
        )


def _demo_chat_reply(message: str, language: str) -> ChatResponse:
    lower = message.lower()
    if language.lower().startswith("ur"):
        body = (
            "[DEMO MODE - Gemini API کلید ترتیب نہیں دی گئی]\n\n"
            "یہ ڈیمو جواب ہے۔ حقیقی Gemini AI فعال کرنے کے لیے Backend .env یا Android Settings میں "
            "GEMINI_API_KEY شامل کریں۔\n\n"
            "عمومی سائبر سیکیورٹی رہنمائی:\n"
            "• مشکوک لنکس پر کلک کرنے سے پہلے ڈومین کا بغور جائزہ لیں۔\n"
            "• اپنا OTP یا پاس ورڈ کبھی کسی کے ساتھ شیئر نہ کریں۔\n"
            "• تمام اہم اکاؤنٹس پر Two-Factor Authentication (2FA) فعال کریں۔"
        )
    elif "phish" in lower or "scam" in lower:
        body = (
            "[DEMO MODE - Gemini API Key Not Configured]\n\n"
            "Phishing Guidance:\n"
            "• Check the exact domain name (e.g., `paypa1-support.com` vs `paypal.com`).\n"
            "• Beware of urgent deadlines ('Act within 2 hours or account locked').\n"
            "• Never share one-time passcodes (OTPs) or passwords via links.\n"
            "• Configure GEMINI_API_KEY in CyberShield_Backend/.env for live AI answers."
        )
    elif "password" in lower:
        body = (
            "[DEMO MODE - Gemini API Key Not Configured]\n\n"
            "Password Safety Best Practices:\n"
            "• Use unique passphrases of 12+ characters per account.\n"
            "• Enable hardware or authenticator-app 2FA instead of SMS when possible.\n"
            "• Configure GEMINI_API_KEY in CyberShield_Backend/.env for live Gemini AI responses."
        )
    else:
        body = (
            "[DEMO MODE - Gemini API Key Not Configured]\n\n"
            f"Received question: \"{message[:140]}\"\n\n"
            "CyberShield AI is currently running in Demo Mode because GEMINI_API_KEY is not set. "
            "Defensive recommendation: verify sources independently, avoid unknown links/QR codes, "
            "keep Android security updates current, and review app permissions in the Privacy Center."
        )
    return ChatResponse(
        reply=body,
        source="DEMO_MODE",
        model="demo-fallback",
        is_demo=True,
        disclaimer="Demo Mode response — configure GEMINI_API_KEY for live Google Gemini AI.",
    )


def _fallback_quiz(category: str, count: int) -> List[QuizItem]:
    bank = [
        QuizItem(
            question=f"Which indicator most strongly suggests a phishing message in {category}?",
            options=[
                "Official domain matching the company's known website",
                "Urgent threat of immediate account suspension paired with a mismatched link",
                "Message visible inside the official authenticated mobile app",
                "A scheduled monthly account statement with no login link",
            ],
            correct_index=1,
            explanation="Urgency combined with a mismatched or lookalike URL is a classic social-engineering tactic.",
        ),
        QuizItem(
            question="What should you do before opening a URL decoded from an unknown QR code?",
            options=[
                "Open it immediately in your primary banking browser",
                "Disable HTTPS warnings to make it load faster",
                "Inspect the full domain, scheme, and reputation first",
                "Grant camera and storage permissions to the landing page",
            ],
            correct_index=2,
            explanation="Always preview and inspect QR destinations before visiting them.",
        ),
        QuizItem(
            question="If a file hash check returns 0 VirusTotal detections, what does that mean?",
            options=[
                "The file is mathematically guaranteed 100% safe",
                "No known engine flagged that hash, though brand-new threats may remain undetected",
                "The file is digitally signed by Android OS",
                "Permissions inside the file are automatically disabled",
            ],
            correct_index=1,
            explanation="Zero detections never guarantee absolute safety; zero-day or custom payloads may not yet be indexed.",
        ),
    ]
    return bank[:count]
