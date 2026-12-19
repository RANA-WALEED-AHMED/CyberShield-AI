"""Threat Scanner API endpoints (URL, Phishing Text, File Hash)."""
from fastapi import APIRouter
from app.models.schemas import (
    UrlScanRequest,
    PhishingAnalyzeRequest,
    FileHashCheckRequest,
    ThreatAssessmentResponse,
)
from app.services.virustotal_service import scan_url, analyze_phishing_text, check_file_hash

router = APIRouter(prefix="/api/v1/threat", tags=["Threat Scanner"])


@router.post("/scan-url", response_model=ThreatAssessmentResponse)
async def scan_url_endpoint(payload: UrlScanRequest) -> ThreatAssessmentResponse:
    return await scan_url(payload.url)


@router.post("/analyze-phishing", response_model=ThreatAssessmentResponse)
async def analyze_phishing_endpoint(payload: PhishingAnalyzeRequest) -> ThreatAssessmentResponse:
    return analyze_phishing_text(payload.text)


@router.post("/check-file-hash", response_model=ThreatAssessmentResponse)
async def check_file_hash_endpoint(payload: FileHashCheckRequest) -> ThreatAssessmentResponse:
    return await check_file_hash(payload.sha256, payload.file_name, payload.file_size_bytes)
