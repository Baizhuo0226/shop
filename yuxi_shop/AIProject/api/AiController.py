from fastapi import APIRouter
from core.AgentConfig import agent
router = APIRouter(prefix="/ai", tags=["ai"])


@router.post("/getAiResponse")
async def get_ai_response(message : str) -> str:
    return agent.run(message)
