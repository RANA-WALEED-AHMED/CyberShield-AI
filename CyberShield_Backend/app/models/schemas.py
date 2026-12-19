"""Pydantic request and response schemas for CyberShield AI API."""
from typing import List, Optional, Dict, Any
from pydantic import BaseModel, Field


class ChatHistoryItem(BaseModel):
    role: str = Field(..., description="user or model")
    content: str = Field(..., description="Message text")


class ChatRequest(BaseModel):
    message: str = Field(..., min_length=1, max_length=8000)
    history: List[ChatHistoryItem] = Field(default_factory=list)
    language: str = Field(default="en", description="Preferred language code: en or ur")


class ImageAnalysisRequest(BaseModel):
    image_base64: str = Field(..., description="Base64-encoded image bytes")
    mime_type: str = Field(default="image/jpeg")
    prompt: str = Field(default="Analyze this image or screenshot for phishing, scams, or cybersecurity risks.")
    language: str = Field(default="en")


class ChatResponse(BaseModel):
    reply: str
    source: str
    model: str
    is_demo: bool = False
    disclaimer: Optional[str] = None


class UrlScanRequest(BaseModel):
    url: str = Field(..., min_length=3, max_length=2048)


class PhishingAnalyzeRequest(BaseModel):
    text: str = Field(..., min_length=3, max_length=10000)
    language: str = Field(default="en")


class FileHashCheckRequest(BaseModel):
    sha256: str = Field(..., min_length=64, max_length=64)
    file_name: Optional[str] = None
    file_size_bytes: Optional[int] = None


class ThreatAssessmentResponse(BaseModel):
    target: str
    scan_type: str
    status: str  # SAFE_LOOKING, SUSPICIOUS, HIGH_RISK, UNKNOWN_UNVERIFIED
    risk_score: int
    indicators: List[str]
    explanation: str
    recommendations: List[str]
    api_source: str  # VIRUSTOTAL_API, GEMINI_AI, LOCAL_HEURISTICS, DEMO_MODE
    is_demo: bool = False
    metadata: Dict[str, Any] = Field(default_factory=dict)


class QuizGenerateRequest(BaseModel):
    category: str = Field(..., min_length=2, max_length=100)
    difficulty: str = Field(default="beginner")
    count: int = Field(default=3, ge=1, le=5)


class QuizItem(BaseModel):
    question: str
    options: List[str]
    correct_index: int
    explanation: str


class QuizGenerateResponse(BaseModel):
    category: str
    questions: List[QuizItem]
    source: str
    is_demo: bool = False
