"""FastAPI application entry point for CyberShield AI Backend."""
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings
from app.routers import ai_router, threat_router, academy_router

app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="Defensive Cybersecurity Guardian Backend for Gemini AI and VirusTotal Integrations.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(ai_router.router)
app.include_router(threat_router.router)
app.include_router(academy_router.router)


@app.get("/health")
async def health_check():
    return {
        "status": "ok",
        "service": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "gemini_configured": settings.is_gemini_configured(),
        "virustotal_configured": settings.is_virustotal_configured(),
        "demo_fallback_enabled": settings.DEMO_FALLBACK,
    }
