from fastapi import APIRouter
from services.ResponseService import response_service
router = APIRouter(prefix="/ai", tags=["ai"])


@router.post("/getAiResponse")
async def get_ai_response(message : str) -> str:
    return response_service.get_ai_response(message)
