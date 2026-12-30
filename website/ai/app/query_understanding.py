"""
Rule-based query understanding.

The RAG service has no LLM behind it, so everything the assistant needs from a
free-text message — budget, guest count, event type and what the user is actually
asking for — is extracted here with deterministic parsers. That keeps the chat
endpoint fast, offline and testable.

Indian numbering is handled explicitly ("2 lakhs", "1.5 crore", "2,00,000").
"""
import re
from typing import Dict, List, Optional, Tuple

# -------------------------------------------------
# Budget
# -------------------------------------------------
# Currency cue — a number is only read as money when the sentence also talks
# about money, so "150 guests" is never mistaken for a ₹150 budget.
_BUDGET_CUE = re.compile(
    r"(?:under|below|within|budget|max(?:imum)?|less than|upto|up to|around|"
    r"about|not more than|ceiling|spend|afford|price|cost|₹|rs\.?|inr)",
    re.IGNORECASE,
)

# 2,00,000 / 200,000 / 50000 / 1,50,000.50
_NUMBER = r"(\d+(?:,\d{2,3})*(?:\.\d+)?)"

_UNITS: Dict[str, float] = {
    "crore": 10_000_000, "crores": 10_000_000, "cr": 10_000_000,
    "lakh": 100_000, "lakhs": 100_000, "lac": 100_000, "lacs": 100_000,
    "thousand": 1_000, "thousands": 1_000, "k": 1_000,
    "million": 1_000_000, "millions": 1_000_000, "m": 1_000_000,
}

_UNIT_RE = re.compile(_NUMBER + r"\s*(crores?|cr|lakhs?|lacs?|thousands?|k|millions?|m)?\b",
                      re.IGNORECASE)


def _to_float(raw: str) -> float:
    return float(raw.replace(",", "").replace(" ", ""))


def parse_budget(text: str) -> Optional[float]:
    """
    Extract a budget in rupees from free text.

    >>> parse_budget("wedding packages under 2 lakhs")
    200000.0
    >>> parse_budget("budget of ₹2,00,000")
    200000.0
    >>> parse_budget("150 guests") is None
    True
    """
    if not text or not _BUDGET_CUE.search(text):
        return None

    best: Optional[float] = None
    for match in _UNIT_RE.finditer(text):
        value = _to_float(match.group(1))
        unit = (match.group(2) or "").lower()
        if unit:
            value *= _UNITS[unit]
        if value <= 0:
            continue
        # Keep the largest amount mentioned — "under 2 lakhs but around 1.5"
        # is best served by the ceiling.
        best = value if best is None else max(best, value)
    return best


# -------------------------------------------------
# Guest count
# -------------------------------------------------
_GUEST_RE = re.compile(
    r"(\d+(?:,\d{3})*)\s*(?:\+)?\s*(?:guests?|people|pax|attendees?|persons?)",
    re.IGNORECASE,
)
_GUEST_LABEL_RE = re.compile(
    r"(?:guest(?:\s*count)?|headcount|attendance|people)\s*(?:count\s*)?[:=]?\s*(\d+)",
    re.IGNORECASE,
)


def parse_guest_count(text: str) -> Optional[int]:
    """Extract an expected guest count, e.g. 'party for 150 people' -> 150."""
    if not text:
        return None
    m = _GUEST_RE.search(text) or _GUEST_LABEL_RE.search(text)
    if not m:
        return None
    try:
        count = int(m.group(1).replace(",", ""))
    except ValueError:
        return None
    return count if 0 < count <= 1_000_000 else None


# -------------------------------------------------
# Event type
# -------------------------------------------------
_EVENT_KEYWORDS: Dict[str, List[str]] = {
    "event_wedding": ["wedding", "marriage", "shaadi", "reception", "sangeet",
                      "mehndi", "bridal", "groom"],
    "event_birthday": ["birthday", "bday", "cake", "candles"],
    "event_corporate": ["corporate", "office", "company", "business", "seminar",
                        "workshop", "team building", "teambuilding", "launch"],
    "event_party": ["party", "cocktail", "bash", "get together", "get-together",
                    "housewarming", "reunion"],
    "event_anniversary": ["anniversary", "wedding anniversary"],
    "event_engagement": ["engagement", "ring ceremony", "ring ceremony", "proposal"],
    "event_baby_shower": ["baby shower", "naming ceremony", "christening"],
    "event_graduation": ["graduation", "convocation", "commencement"],
    "event_conference": ["conference", "congress", "summit", "convention"],
    "event_celebration": ["celebration", "celebrate", "festival", "diwali",
                          "new year", "achievement"],
}


def detect_event(text: str) -> Optional[str]:
    """Map free text onto an event id from data/events.json (plus app aliases)."""
    if not text:
        return None
    lowered = text.lower()
    for event_id, keywords in _EVENT_KEYWORDS.items():
        for kw in keywords:
            if kw in lowered:
                return event_id
    return None


def normalise_event_id(event_id: Optional[str]) -> Optional[str]:
    """
    Accept both 'wedding' and 'event_wedding'. Unknown ids are returned
    unchanged so callers can decide whether to filter or fall back.
    """
    if not event_id:
        return event_id
    return event_id if event_id.startswith("event_") else f"event_{event_id}"


# -------------------------------------------------
# Intent
# -------------------------------------------------
_INTENTS: Tuple[Tuple[str, re.Pattern], ...] = (
    ("greeting", re.compile(r"^(?:hi|hello|hey|yo|hii|namaste|good (?:morning|evening|afternoon))\b",
                            re.IGNORECASE)),
    ("help", re.compile(r"\b(?:help|what can you do|how does this work|options|menu)\b",
                        re.IGNORECASE)),
    ("compare", re.compile(r"\b(?:compare|versus|vs\.?|difference between|better than|or )\b",
                           re.IGNORECASE)),
    ("availability", re.compile(r"\b(?:available|availability|when can|date|slot|calendar|book(?:ing)? date)\b",
                                re.IGNORECASE)),
    ("service_search", re.compile(r"\b(?:decoration|decor|dj|catering|caterer|photograph|"
                                  r"videograph|makeup|flowers|tent|lighting|music|band)\b",
                                  re.IGNORECASE)),
    ("price_question", re.compile(r"\b(?:how much|price|cost|charge|fee|rate|payment|installment|refund)\b",
                                  re.IGNORECASE)),
    ("recommendation", re.compile(r"\b(?:best|top|recommend|suggest|popular|nice|good|"
                                  r"premium|luxury|budget friendly|affordable)\b",
                                  re.IGNORECASE)),
    ("booking", re.compile(r"\b(?:book|reserve|confirm|enquiry|inquiry|quote|quotation)\b",
                           re.IGNORECASE)),
)


def classify_intent(text: str) -> str:
    """
    Return one of: greeting, help, compare, availability, service_search,
    price_question, recommendation, booking, budget_search, general.
    """
    if not text or not text.strip():
        return "general"

    for intent, pattern in _INTENTS:
        if pattern.search(text):
            return intent

    # Budget cues are checked after the more specific intents so
    # "what does a wedding under 2 lakhs cost" stays a price_question.
    if parse_budget(text):
        return "budget_search"

    return "general"


def suggested_followups(intent: str, has_results: bool) -> List[str]:
    """Short chips the UI can render under the assistant's reply."""
    if not has_results:
        return [
            "Show me the cheapest option",
            "What services do you include?",
            "How do I make a booking?",
        ]
    base = {
        "compare": ["Which one is the better value?", "Show me a cheaper alternative"],
        "price_question": ["What's included in that price?", "Can I pay in instalments?"],
        "availability": ["Check another date", "What venues are available?"],
        "booking": ["Start a booking", "Request a quotation"],
    }.get(intent, [
        "Show me something cheaper",
        "Which one do you recommend?",
        "What add-on services are available?",
    ])
    return base[:3]
