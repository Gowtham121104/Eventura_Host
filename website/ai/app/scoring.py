"""
Similarity helpers shared by every retriever.

FAISS IndexFlatL2 returns raw L2 distances, which are not meaningful to a UI.
We map them onto a 0..1 "relevance" score with exp(-d):
    d = 0.0  -> 1.00  (identical)
    d = 0.5  -> 0.61  (closely related)
    d = 1.0  -> 0.37  (loosely related)
    d = 2.0  -> 0.14  (unrelated)
"""
import math
from typing import Any, Dict, List, Sequence, Tuple

ScoredMeta = Tuple[Dict[str, Any], float, float]  # (metadata, distance, score)


def distance_to_score(distance: float) -> float:
    try:
        return round(math.exp(-float(distance)), 4)
    except (ValueError, TypeError, OverflowError):
        return 0.0


def annotate(metadata: Sequence[Dict[str, Any]],
             distances: Sequence[float],
             indices: Sequence[int]) -> List[ScoredMeta]:
    """
    Pair each hit index with its distance, converting FAISS' -1 sentinel
    (returned when k exceeds the number of vectors) into a skipped entry.
    """
    scored: List[ScoredMeta] = []
    for idx, dist in zip(indices, distances):
        if idx < 0 or idx >= len(metadata):
            continue
        dist = float(dist)
        scored.append((metadata[idx], dist, distance_to_score(dist)))
    return scored


def attach(meta: Dict[str, Any], distance: float, score: float) -> Dict[str, Any]:
    """
    Copy a metadata record and add the ranking fields. Always copies so the
    pickled source records are never mutated across requests.
    """
    out = dict(meta)
    out["distance"] = round(distance, 4)
    out["score"] = score
    return out
