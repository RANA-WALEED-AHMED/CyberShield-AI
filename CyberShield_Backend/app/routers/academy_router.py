"""Cyber Academy AI quiz generation endpoint."""
from fastapi import APIRouter
from app.models.schemas import QuizGenerateRequest, QuizGenerateResponse
from app.services.gemini_service import generate_quiz_with_gemini

router = APIRouter(prefix="/api/v1/academy", tags=["Cyber Academy"])


@router.post("/generate-quiz", response_model=QuizGenerateResponse)
async def generate_quiz_endpoint(payload: QuizGenerateRequest) -> QuizGenerateResponse:
    return await generate_quiz_with_gemini(payload.category, payload.difficulty, payload.count)
