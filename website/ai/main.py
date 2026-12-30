from typing import List, Optional, Dict, Any

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from app.assistant import EventuraAssistant
from app.rag_service import EventuraRAGService
from app.query_understanding import (
    classify_intent,
    detect_event,
    normalise_event_id,
    parse_budget,
    parse_guest_count,
)

# -------------------------------------------------
# App Initialization
# -------------------------------------------------
app = FastAPI(
    title="Eventura RAG API",
    description="Eventura AI-powered recommendation engine (Events, Packages, Services, Vendors)",
    version="3.0.0",
)

# The web app runs on a different origin (Vite dev server) and posts JSON, which
# triggers a CORS preflight. Without this middleware every browser call was
# blocked — the Android emulator was unaffected, which is why only the website
# failed. The service is local/LAN-only, so origins are wide open.
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

rag_service = EventuraRAGService()
assistant = EventuraAssistant(rag_service)


# -------------------------------------------------
# Health Check
# -------------------------------------------------
@app.get("/health")
def health_check():
    return {
        "status": "OK",
        "service": "eventura-rag",
        "version": "3.0.0",
        "message": "RAG service is running successfully",
        **rag_service.stats(),
    }


@app.get("/")
def index():
    return {
        "service": "eventura-rag",
        "version": "3.0.0",
        "endpoints": [
            {"method": "GET", "path": "/health", "description": "Liveness + corpus stats"},
            {"method": "GET", "path": "/rag/events", "description": "Event categories with package counts"},
            {"method": "GET", "path": "/rag/vendors", "description": "Vendor directory"},
            {"method": "GET", "path": "/rag/stats", "description": "Corpus and index statistics"},
            {"method": "POST", "path": "/rag/recommend", "description": "Packages + services for an event"},
            {"method": "POST", "path": "/rag/search", "description": "Cross-collection semantic search"},
            {"method": "POST", "path": "/rag/chat", "description": "Conversational assistant"},
            {"method": "POST", "path": "/rag/suggest", "description": "Sample queries for the UI"},
        ],
        "docs": "/docs",
    }


# -------------------------------------------------
# Request / Response Models
# -------------------------------------------------
class RagRequest(BaseModel):
    query: str = Field(min_length=1, description="Free-text search query")
    eventId: str = ""
    budget: Optional[float] = None
    recommendedPackagesOnly: Optional[bool] = False
    serviceCategory: Optional[str] = None


class SearchRequest(BaseModel):
    query: str = Field(min_length=1)
    eventId: Optional[str] = None
    budget: Optional[float] = None
    limit: int = Field(default=8, ge=1, le=50)
    includeVendors: Optional[bool] = True


class ChatRequest(BaseModel):
    message: str = Field(default="")
    sessionId: Optional[str] = None
    eventId: Optional[str] = None


class SuggestRequest(BaseModel):
    input: str = ""
    eventId: Optional[str] = None


class PackageResponse(BaseModel):
    packageId: Optional[str] = None
    name: Optional[str] = None
    price: Optional[float] = None
    rating: Optional[float] = None
    reviewCount: Optional[int] = None
    recommended: Optional[bool] = False
    eventId: Optional[str] = None
    description: Optional[str] = None
    imageUrl: Optional[str] = None
    inclusions: Optional[List[Dict[str, Any]]] = None
    score: Optional[float] = None
    distance: Optional[float] = None


class ServiceResponse(BaseModel):
    serviceId: Optional[str] = None
    name: Optional[str] = None
    category: Optional[str] = None
    basePrice: Optional[float] = None
    rating: Optional[float] = None
    reviewCount: Optional[int] = None
    vendorIds: Optional[List[str]] = None
    description: Optional[str] = None
    imageUrl: Optional[str] = None
    duration: Optional[str] = None
    features: Optional[List[str]] = None
    score: Optional[float] = None
    distance: Optional[float] = None


class RagResponse(BaseModel):
    eventId: str = ""
    query: str = ""
    packages: List[PackageResponse] = []
    services: List[ServiceResponse] = []
    # v3 additions (ignored by older clients)
    notice: Optional[str] = None
    relaxed: Optional[bool] = False
    appliedFilters: Optional[Dict[str, Any]] = None
    counts: Optional[Dict[str, int]] = None


class SearchResponse(BaseModel):
    query: str
    packages: List[PackageResponse] = []
    services: List[ServiceResponse] = []
    vendors: List[Dict[str, Any]] = []
    notice: Optional[str] = None
    counts: Optional[Dict[str, int]] = None


class ChatResponse(BaseModel):
    sessionId: str
    intent: str
    reply: str
    packages: List[PackageResponse] = []
    services: List[ServiceResponse] = []
    vendors: List[Dict[str, Any]] = []
    notice: Optional[str] = None
    extracted: Dict[str, Any] = {}
    suggestions: List[str] = []


# -------------------------------------------------
# Helpers
# -------------------------------------------------
def _check_budget(budget: Optional[float]) -> Optional[float]:
    if budget is None:
        return None
    if budget < 0:
        raise HTTPException(status_code=400, detail="budget must not be negative")
    # Clients send 0 for an empty field; treat it as "no budget" rather than
    # filtering out every package whose price is greater than zero.
    return budget if budget > 0 else None


def _check_query(query: Optional[str]) -> str:
    q = (query or "").strip()
    if not q:
        raise HTTPException(status_code=400, detail="query must not be empty")
    return q


# -------------------------------------------------
# RAG Recommendation Endpoint (original contract)
# -------------------------------------------------
@app.post("/rag/recommend", response_model=RagResponse)
def recommend(request: RagRequest):
    """
    Unified RAG endpoint:
    - Uses event category
    - Recommends packages
    - Recommends services
    """
    query = _check_query(request.query)
    budget = _check_budget(request.budget)

    try:
        return rag_service.recommend(
            query=query,
            event_id=request.eventId or "",
            budget=budget,
            recommended_packages_only=bool(request.recommendedPackagesOnly),
            service_category=request.serviceCategory,
        )
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"RAG recommendation failed: {str(e)}")


# -------------------------------------------------
# Cross-collection search
# -------------------------------------------------
@app.post("/rag/search", response_model=SearchResponse)
def search(request: SearchRequest):
    """Semantic search across packages, services and vendors at once."""
    query = _check_query(request.query)
    budget = _check_budget(request.budget)

    try:
        return rag_service.search(
            query=query,
            event_id=request.eventId,
            budget=budget,
            limit=request.limit,
            include_vendors=bool(request.includeVendors),
        )
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Search failed: {str(e)}")


# -------------------------------------------------
# Conversational assistant
# -------------------------------------------------
@app.post("/rag/chat", response_model=ChatResponse)
def chat(request: ChatRequest):
    """
    Multi-turn assistant. State is kept server-side per sessionId for the last
    few turns, so the event type mentioned earlier carries into the next question.
    """
    message = (request.message or "").strip()
    if not message:
        raise HTTPException(status_code=400, detail="message must not be empty")

    try:
        return assistant.respond(
            message=message,
            session_id=request.sessionId,
            event_id=request.eventId,
        )
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Assistant failed: {str(e)}")


# -------------------------------------------------
# Query suggestions
# -------------------------------------------------
@app.post("/rag/suggest")
def suggest(request: SuggestRequest):
    """Ready-to-run example queries, tailored to the selected event type."""
    event_id = normalise_event_id(request.eventId) or detect_event(request.input) or ""
    event_label = (event_id.replace("event_", "").replace("_", " ").title()
                   if event_id else "event")

    rng = rag_service.price_range(event_id)
    budget_hint = ""
    if rng:
        budget_hint = f" under ₹{int(rng['min'] * 2):,}"

    base = [
        f"best {event_label.lower()} packages{budget_hint}",
        f"{event_label.lower()} packages within my budget",
        f"compare the top two {event_label.lower()} packages",
        "what does a wedding cost?",
        "which services do you provide?",
        "who does photography?",
        "how do I make a booking?",
        "what venues are available?",
    ]

    prefix = (request.input or "").strip()
    if prefix:
        base = [f"{prefix} {s}" if not s.lower().startswith(prefix.lower()) else s
                for s in base[:6]]

    seen, out = set(), []
    for s in base:
        key = s.lower()
        if key not in seen:
            seen.add(key)
            out.append(s)
    return {"suggestions": out[:8], "eventId": event_id or None}


# -------------------------------------------------
# Catalog
# -------------------------------------------------
@app.get("/rag/events")
def list_events():
    """Event categories with the number of packages filed under each."""
    return {"events": rag_service.list_events()}


@app.get("/rag/vendors")
def list_vendors():
    """Vendor directory (photography, catering, decoration, DJ)."""
    return {"vendors": rag_service.list_vendors()}


@app.get("/rag/stats")
def stats():
    """Corpus + index statistics, useful for diagnostics."""
    return rag_service.stats()


# -------------------------------------------------
# Query understanding (debug aid)
# -------------------------------------------------
@app.post("/rag/understand")
def understand(request: ChatRequest):
    """Show how a message is parsed: intent, budget, guests, event type."""
    message = (request.message or "").strip()
    return {
        "intent": classify_intent(message),
        "budget": parse_budget(message),
        "guests": parse_guest_count(message),
        "eventId": normalise_event_id(detect_event(message)),
    }
