"""
Conversational assistant over the Eventura corpus.

There is no LLM behind this service (and no API key configured), so answers are
composed from retrieved, real numbers rather than generated text. That keeps the
assistant fast, offline and impossible to "hallucinate" a price that does not
exist.

Flow: parse the message -> classify intent -> retrieve -> compose a reply that
quotes actual corpus values -> suggest follow-up chips.
"""
import uuid
from typing import Any, Dict, List, Optional

from app.query_understanding import (
    classify_intent,
    detect_event,
    normalise_event_id,
    parse_budget,
    parse_guest_count,
    suggested_followups,
)

# Short-lived conversational memory (dev/local scale). sessionId -> turns.
_MAX_TURNS = 12
_sessions: Dict[str, List[Dict[str, Any]]] = {}


def inr(amount: Optional[float]) -> str:
    """Format an amount in Indian numbering: 250000 -> '₹2,50,000'."""
    if amount is None:
        return "—"
    try:
        value = int(round(float(amount)))
    except (TypeError, ValueError):
        return "—"
    sign = "-" if value < 0 else ""
    digits = str(abs(value))
    if len(digits) > 3:
        last3 = digits[-3:]
        rest = digits[:-3]
        groups: List[str] = []
        while len(rest) > 2:
            groups.insert(0, rest[-2:])
            rest = rest[:-2]
        if rest:
            groups.insert(0, rest)
        digits = ",".join(groups) + "," + last3
    return f"{sign}₹{digits}"


def _remember(session_id: str, role: str, text: str) -> None:
    turns = _sessions.setdefault(session_id, [])
    turns.append({"role": role, "text": text})
    del turns[:-_MAX_TURNS]


def _previous_event(session_id: str) -> Optional[str]:
    """Event type mentioned in an earlier turn, used as carry-over context."""
    for turn in reversed(_sessions.get(session_id, [])):
        if turn["role"] != "user":
            continue
        # Keep scanning until a turn that actually names an event type —
        # returning on the first user turn would always yield None for the
        # current message, which never carries context forward.
        found = normalise_event_id(detect_event(turn["text"]))
        if found is not None:
            return found
    return None


# Words that only make sense relative to a previously stated budget.
_RELATIVE_BUDGET_CUES = (
    "cheaper", "cheapest", "less", "lower", "affordable", "budget",
    "save", "cut", "reduce", "under", "within", "max",
)


def _previous_budget(session_id: str, text: str, explicit: Optional[float]) -> Optional[float]:
    """
    "Show me something cheaper" has no number in it, but it only makes sense
    against a budget the user already gave — carry that forward.
    """
    if explicit is not None:
        return explicit
    if not any(cue in text.lower() for cue in _RELATIVE_BUDGET_CUES):
        return None
    for turn in reversed(_sessions.get(session_id, [])):
        if turn["role"] != "user":
            continue
        found = parse_budget(turn["text"])
        if found is not None:
            return found
    return None


class EventuraAssistant:
    """Stateless responder; all conversation state lives in `_sessions`."""

    def __init__(self, service):
        self.service = service

    # -------------------------------------------------
    # Entry point
    # -------------------------------------------------
    def respond(
        self,
        message: str,
        session_id: Optional[str] = None,
        event_id: Optional[str] = None,
    ) -> Dict[str, Any]:
        session_id = session_id or uuid.uuid4().hex
        text = (message or "").strip()

        if not text:
            return self._payload(
                session_id, "general", "Tell me what you're planning and I'll find options that fit.",
                [], [], [], None, {},
            )

        _remember(session_id, "user", text)

        intent = classify_intent(text)
        budget = _previous_budget(session_id, text, parse_budget(text))
        guests = parse_guest_count(text)
        detected = normalise_event_id(detect_event(text)) or normalise_event_id(event_id)
        if detected is None:
            detected = _previous_event(session_id)

        ctx = {"budget": budget, "guests": guests, "eventId": detected, "intent": intent}

        handler = {
            "greeting": self._greeting,
            "help": self._help,
            "compare": self._compare,
            "availability": self._availability,
            "booking": self._booking,
            "price_question": self._price_question,
            "service_search": self._service_search,
            "recommendation": self._recommendation,
            "budget_search": self._budget_search,
            "general": self._general,
        }.get(intent, self._general)

        reply, packages, services, vendors, raw_notice = handler(text, ctx)

        _remember(session_id, "assistant", reply)

        return self._payload(
            session_id, intent, reply, packages, services, vendors,
            raw_notice, ctx,
        )

    # -------------------------------------------------
    # Handlers
    # -------------------------------------------------
    def _greeting(self, text: str, ctx: Dict[str, Any]):
        reply = (
            "Hello! I'm the Eventura event assistant. Tell me what you're planning — "
            "the event type, your budget and roughly how many guests — and I'll pull "
            "together matching packages, services and vendors.\n\n"
            "Try: “birthday party for 80 guests under ₹1 lakh”."
        )
        return reply, [], [], [], None

    def _help(self, text: str, ctx: Dict[str, Any]):
        reply = (
            "I can help you with:\n"
            "• Finding packages — “best wedding packages under ₹2 lakhs”\n"
            "• Comparing options — “compare the top two birthday packages”\n"
            "• Services & vendors — “who does photography?”\n"
            "• Pricing — “what does a corporate event cost?”\n"
            "• Booking — “how do I make a booking?”\n"
            "• Availability — “what venues are available?”"
        )
        return reply, [], [], [], None

    def _recommendation(self, text: str, ctx: Dict[str, Any]):
        result = self._retrieve(text, ctx)
        packages = result["packages"]
        if not packages:
            return self._no_match(ctx), [], [], [], None

        top = packages[:3]
        suffix = f" for {self._event_name(ctx['eventId'])}" if ctx.get("eventId") else ""
        lines = [f"Here are my top {len(top)} picks{suffix}:"]
        for i, p in enumerate(top, 1):
            lines.append(
                f"{i}. **{p['name']}** — {inr(p['price'])}"
                f"{_rating(p)}{_top_pick(p)}"
            )
            if p.get("description"):
                lines.append(f"   {p['description']}")
        reply = "\n".join(lines) + "\n\n" + self._budget_hint(ctx)
        return reply.strip(), packages, result["services"], result["vendors"], result["notice"]

    def _budget_search(self, text: str, ctx: Dict[str, Any]):
        result = self._retrieve(text, ctx)
        packages = result["packages"]
        budget = ctx.get("budget")

        if not packages:
            return self._no_match(ctx), [], [], [], None

        head = f"I found {len(packages)} package(s)"
        if ctx.get("eventId"):
            head += f" for {self._event_name(ctx['eventId'])}"
        if budget:
            head += f" within {inr(budget)}"
        lines = [head + ":"]

        for p in packages[:5]:
            lines.append(f"• **{p['name']}** — {inr(p['price'])}{_rating(p)}")
            if p.get("description"):
                lines.append(f"   {p['description']}")

        cheapest = min((p for p in packages if p.get("price") is not None),
                       key=lambda p: p["price"], default=None)
        if cheapest:
            lines.append(f"\nLowest option: **{cheapest['name']}** at {inr(cheapest['price'])}.")

        if budget and cheapest and cheapest["price"] > budget:
            lines.append(f"The cheapest package is above your budget of {inr(budget)} — "
                         "try raising it slightly for more choice.")

        reply = "\n".join(lines)
        if result["notice"]:
            reply += f"\n\n_{result['notice']}_"
        return reply, packages, result["services"], result["vendors"], result["notice"]

    def _compare(self, text: str, ctx: Dict[str, Any]):
        result = self._retrieve(text, ctx)
        packages = result["packages"]
        if len(packages) < 2:
            reply = ("I need at least two packages to compare. Tell me the event type "
                     "or a budget and I'll line up the options.")
            return reply, packages, result["services"], result["vendors"], None

        a, b = packages[0], packages[1]
        diff = abs((a.get("price") or 0) - (b.get("price") or 0))
        lines = [
            f"**{a['name']}** vs **{b['name']}**",
            "",
            f"| | {a['name']} | {b['name']} |",
            "|---|---|---|",
            f"| Price | {inr(a['price'])} | {inr(b['price'])} |",
            f"| Rating | {_rating_text(a)} | {_rating_text(b)} |",
            f"| Reviews | {a.get('reviewCount') or 0} | {b.get('reviewCount') or 0} |",
            "",
        ]
        if diff:
            cheaper, pricier = (a, b) if (a.get("price") or 0) < (b.get("price") or 0) else (b, a)
            lines.append(
                f"**{cheaper['name']}** is {inr(diff)} cheaper"
                f" ({inr(cheaper['price'])} vs {inr(pricier['price'])})."
            )
        ra, rb = a.get("rating") or 0, b.get("rating") or 0
        if abs(ra - rb) >= 0.2:
            better = a if ra > rb else b
            lines.append(f"**{better['name']}** rates higher ({max(ra, rb)} vs {min(ra, rb)}).")
        lines.append("\nOpen either card to see what's included before deciding.")

        return "\n".join(lines), packages, result["services"], result["vendors"], result["notice"]

    def _price_question(self, text: str, ctx: Dict[str, Any]):
        event_id = ctx.get("eventId")
        rng = self.service.price_range(event_id)
        event_label = self._event_name(event_id) if event_id else "any event"

        if rng is None:
            reply = "I don't have pricing for that event type yet. Try another event category."
            return reply, [], [], [], None

        lines = [
            f"Across our {rng['count']} {event_label} packages:",
            f"• Starting from **{inr(rng['min'])}**",
            f"• Top tier up to **{inr(rng['max'])}**",
            f"• Typical spend around **{inr(rng['median'])}**",
            "",
            "Payment terms are 50% on booking, 25% after the event and 25% on the event day.",
        ]
        if ctx.get("budget"):
            fits = [p for p in self.service.recommend(
                query=text, event_id=event_id or "", budget=ctx["budget"]
            )["packages"] if (p.get("price") or 0) <= ctx["budget"]]
            if fits:
                lines.append(f"\n{len(fits)} of them fit within your budget of {inr(ctx['budget'])}.")
            else:
                lines.append(f"\nNothing reaches that standard for {inr(ctx['budget'])} — "
                             "the entry point is " + inr(rng["min"]) + ".")

        result = self._retrieve(text, ctx)
        return "\n".join(lines), result["packages"], result["services"], result["vendors"], None

    def _service_search(self, text: str, ctx: Dict[str, Any]):
        result = self._retrieve(text, ctx)
        services = result["services"]
        vendors = result["vendors"]

        if not services:
            return ("I couldn't find a matching service. We currently cover decoration "
                    "and DJ/music — ask me about those, or about packages instead."), [], [], [], None

        lines = ["Here's what's available:"]
        for s in services[:4]:
            lines.append(f"• **{s['name']}** ({s.get('category') or 'service'}) — "
                         f"from {inr(s['basePrice'])}{_rating(s)}")
            if s.get("description"):
                lines.append(f"   {s['description']}")
        if vendors:
            names = ", ".join(v["name"] for v in vendors[:3] if v.get("name"))
            if names:
                lines.append(f"\nSuppliers you could reach: {names}.")
        return "\n".join(lines), result["packages"], services, vendors, result["notice"]

    def _availability(self, text: str, ctx: Dict[str, Any]):
        lines = [
            "Venues and dates are confirmed once an organizer approves your request.",
            "",
            "How it works:",
            "1. Pick a package and choose a venue from our list.",
            "2. Set your date, time and guest count.",
            "3. Submit — the organizer reviews and confirms (usually within a day).",
            "4. You'll see the status change to Confirmed in **My Bookings**.",
        ]
        if ctx.get("budget"):
            lines.append(f"\nI've noted your budget of {inr(ctx['budget'])} for future searches.")
        result = self._retrieve(text, ctx)
        return "\n".join(lines), result["packages"], result["services"], result["vendors"], None

    def _booking(self, text: str, ctx: Dict[str, Any]):
        lines = [
            "To place a booking:",
            "1. Open a package and tap **Customise** to pick your inclusions.",
            "2. On the review screen choose the venue, date, time and guest count.",
            "3. Confirm — your request goes to the organizer as *Pending*.",
            "4. Track progress under **My Bookings**, and cancel from there if plans change.",
            "",
            "Payment is 50% on confirmation, 25% after the event and 25% on the day.",
        ]
        result = self._retrieve(text, ctx)
        return "\n".join(lines), result["packages"], result["services"], result["vendors"], None

    def _general(self, text: str, ctx: Dict[str, Any]):
        result = self._retrieve(text, ctx)
        packages, services = result["packages"], result["services"]

        if not packages and not services:
            return self._no_match(ctx), [], [], [], None

        head_bits = []
        if ctx.get("eventId"):
            head_bits.append(self._event_name(ctx["eventId"]))
        if ctx.get("budget"):
            head_bits.append(f"under {inr(ctx['budget'])}")
        head = "Here's what I found" + (f" for {' '.join(head_bits)}" if head_bits else "") + ":"
        lines = [head]

        for p in packages[:3]:
            lines.append(f"• **{p['name']}** — {inr(p['price'])}{_rating(p)}")
        if services:
            lines.append("")
            lines.append("Services:")
            for s in services[:2]:
                lines.append(f"• **{s['name']}** from {inr(s['basePrice'])}")

        if result["notice"]:
            lines.append(f"\n_{result['notice']}_")

        return "\n".join(lines), packages, services, result["vendors"], result["notice"]

    # -------------------------------------------------
    # Shared helpers
    # -------------------------------------------------
    def _retrieve(self, text: str, ctx: Dict[str, Any]) -> Dict[str, Any]:
        """Run a recommendation pass using the parsed budget/event context."""
        return self.service.search(
            query=text,
            event_id=ctx.get("eventId"),
            budget=ctx.get("budget"),
            limit=6,
        )

    @staticmethod
    def _event_name(event_id: Optional[str]) -> str:
        if not event_id:
            return "your event"
        from app import corpus
        for e in corpus.events():
            if e.get("id") == event_id:
                return (e.get("name") or "your event").lower()
        return event_id.replace("event_", "").replace("_", " ")

    @staticmethod
    def _budget_hint(ctx: Dict[str, Any]) -> str:
        if ctx.get("budget"):
            return f"Budget noted: {inr(ctx['budget'])}."
        return "Add a budget — such as “under ₹2 lakhs” — and I'll narrow this down."

    @staticmethod
    def _no_match(ctx: Dict[str, Any]) -> str:
        bits = ["I couldn't find anything matching that"]
        if ctx.get("eventId"):
            bits.append(f"for {EventuraAssistant._event_name(ctx['eventId'])}")
        if ctx.get("budget"):
            bits.append(f"within {inr(ctx['budget'])}")
        msg = " ".join(bits) + "."
        if ctx.get("budget"):
            msg += "\n\nYour budget may be below our entry price — try raising it, or say “what does it cost?” for the range."
        else:
            msg += "\n\nTry naming the event type, or ask “what packages do you have?”"
        return msg

    @staticmethod
    def _payload(session_id, intent, reply, packages, services, vendors, notice, ctx):
        return {
            "sessionId": session_id,
            "intent": intent,
            "reply": reply,
            "packages": packages,
            "services": services,
            "vendors": vendors,
            "notice": notice,
            "extracted": {
                "budget": ctx.get("budget"),
                "guests": ctx.get("guests"),
                "eventId": ctx.get("eventId"),
            },
            "suggestions": suggested_followups(intent, bool(packages or services)),
        }


# -------------------------------------------------
# Small formatting helpers
# -------------------------------------------------
def _rating_text(item: Dict[str, Any]) -> str:
    try:
        return f"{float(item.get('rating') or 0):.1f}/5"
    except (TypeError, ValueError):
        return "—"


def _rating(item: Dict[str, Any]) -> str:
    try:
        r = float(item.get("rating") or 0)
    except (TypeError, ValueError):
        return ""
    if r <= 0:
        return ""
    reviews = item.get("reviewCount") or 0
    return f" · {r:.1f}★ ({reviews} reviews)"


def _top_pick(item: Dict[str, Any]) -> str:
    return " ⭐ top pick" if item.get("recommended") else ""


def reset_sessions() -> None:
    _sessions.clear()
