"""Application configuration loaded from environment variables."""
import os
from dotenv import load_dotenv

load_dotenv()


class Settings:
    APP_NAME: str = "CyberShield AI Backend"
    APP_VERSION: str = "1.0.0"
    GEMINI_API_KEY: str = os.getenv("GEMINI_API_KEY", "").strip()
    GEMINI_MODEL: str = os.getenv("GEMINI_MODEL", "gemini-2.5-flash").strip() or "gemini-2.5-flash"
    VIRUSTOTAL_API_KEY: str = os.getenv("VIRUSTOTAL_API_KEY", "").strip()
    HOST: str = os.getenv("HOST", "0.0.0.0")
    PORT: int = int(os.getenv("PORT", "8000"))
    DEMO_FALLBACK: bool = os.getenv("CYBERSHIELD_DEMO_FALLBACK", "true").lower() == "true"

    @classmethod
    def is_gemini_configured(cls) -> bool:
        return bool(cls.GEMINI_API_KEY) and not cls.GEMINI_API_KEY.startswith("your_")

    @classmethod
    def is_virustotal_configured(cls) -> bool:
        return bool(cls.VIRUSTOTAL_API_KEY) and not cls.VIRUSTOTAL_API_KEY.startswith("your_")


settings = Settings()
