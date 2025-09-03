from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, field_validator
from typing import List, Optional
import datetime as dt
import os

from matching import compute_matches
from chatbot import generate_answer, is_in_domain

app = FastAPI(title="IA Service - Voyages & Affaires", version="1.0.0", openapi_url="/openapi.json", docs_url="/docs")


class Trip(BaseModel):
    destination: str
    startDate: dt.date
    endDate: dt.date
    purpose: str
    companyDomain: Optional[str] = None

    @field_validator("purpose")
    @classmethod
    def validate_purpose(cls, v: str) -> str:
        allowed = {"SEMINAIRE", "VISITE", "REUNION", "AUTRE"}
        v2 = v.upper()
        if v2 not in allowed:
            raise ValueError(f"purpose must be one of {allowed}")
        return v2


class Candidate(BaseModel):
    id: int
    destination: str
    startDate: dt.date
    endDate: dt.date
    purpose: str
    companyDomain: Optional[str] = None

class MatchRequest(BaseModel):
    trip: Trip
    candidates: Optional[List[Candidate]] = None


class MatchResult(BaseModel):
    tripId: int
    score: float


class ChatRequest(BaseModel):
    message: str
    context: Optional[dict] = None


class ChatResponse(BaseModel):
    answer: str


@app.post("/ia/match", response_model=List[MatchResult], tags=["IA Service"])
async def ia_match(req: MatchRequest):
    # Use provided candidates when available; else fallback to dummy
    candidates = None
    if req.candidates:
        candidates = [c.model_dump() for c in req.candidates]
    else:
        candidates = [
            {"id": 42, "destination": "Paris", "startDate": "2025-10-10", "endDate": "2025-10-14", "purpose": "SEMINAIRE", "companyDomain": "IT Consulting"},
            {"id": 57, "destination": "Lyon", "startDate": "2025-10-11", "endDate": "2025-10-15", "purpose": "REUNION", "companyDomain": "Retail"},
        ]
    results = compute_matches(req.trip.model_dump(), candidates)
    # keep those >= 0.5
    filtered = [
        {"tripId": c["id"], "score": round(c["score"], 2)} for c in results if c["score"] >= 0.5
    ]
    # sort desc by score
    filtered.sort(key=lambda x: x["score"], reverse=True)
    return filtered


@app.post("/ia/chat", response_model=ChatResponse, tags=["IA Service"])
async def ia_chat(req: ChatRequest):
    domain = os.getenv("ALLOWED_DOMAIN", "voyages d'affaires")
    if not is_in_domain(req.message, domain):
        raise HTTPException(status_code=400, detail="Le chatbot ne répond que sur le thème 'voyages d'affaires'.")
    answer = generate_answer(req.message, req.context or {})
    return ChatResponse(answer=answer)
