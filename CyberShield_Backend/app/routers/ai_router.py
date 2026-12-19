"""AI Assistant and Vision Analysis API endpoints."""
from fastapi import APIRouter, HTTPException
from app.models.schemas import ChatRequest, ChatResponse, ImageAnalysisRequest
from app.services.gemini_service import generate_chat_reply, analyze_image_with_gemini

router = APIRouter(prefix="/api/v1/ai", tags=["Cyber AI Assistant"])


@router.post("/chat", response_model=ChatResponse)
async def chat_endpoint(payload: ChatRequest) -> ChatResponse:
    try:
        return await generate_chat_reply(payload.message, payload.history, payload.language)
    except Exception as exc:
        raise HTTPException(status_code=502, detail=f"AI service error: {exc}") from exc


@router.post("/analyze-image", response_model=ChatResponse)
async def analyze_image_endpoint(payload: ImageAnalysisRequest) -> ChatResponse:
    try:
        return await analyze_image_with_gemini(
            payload.image_base64, payload.mime_type, payload.prompt, payload.language
        )
    except Exception as exc:
        raise HTTPException(status_code=502, detail=f"Vision AI error: {exc}") from exc
