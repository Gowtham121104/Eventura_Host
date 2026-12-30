import pickle
from typing import List, Dict, Any, Optional

import faiss

from app.config import (
    VECTORSTORE_DIR,
    TOP_K_RESULTS
)
from app.embeddings import get_embedding_model
from app.scoring import annotate, attach

# -------------------------------------------------
# FAISS paths for services
# -------------------------------------------------
SERVICE_FAISS_INDEX_PATH = f"{VECTORSTORE_DIR}/services.index"
SERVICE_METADATA_PATH = f"{VECTORSTORE_DIR}/services_metadata.pkl"


class ServiceRetriever:
    """
    Handles semantic retrieval of services using FAISS.
    """

    def __init__(self):
        self.model = get_embedding_model()
        self.index = self._load_faiss_index()
        self.metadata = self._load_metadata()

        # Union of event ids supported by ANY service in this index. If the
        # requested event type is supported by nobody (e.g. corporate events,
        # or the app's "Other" chip) we skip the compatibility filter rather
        # than always returning an empty list.
        self.known_event_ids = {
            eid
            for m in self.metadata
            for eid in (m.get("supported_event_ids") or [])
        }

    # -------------------------------------------------
    # Load FAISS index
    # -------------------------------------------------
    def _load_faiss_index(self):
        try:
            return faiss.read_index(SERVICE_FAISS_INDEX_PATH)
        except Exception as e:
            raise RuntimeError(
                "Service FAISS index not found. "
                "Please run service_ingest.py first."
            ) from e

    # -------------------------------------------------
    # Load metadata
    # -------------------------------------------------
    def _load_metadata(self) -> List[Dict[str, Any]]:
        try:
            with open(SERVICE_METADATA_PATH, "rb") as f:
                return pickle.load(f)
        except Exception as e:
            raise RuntimeError(
                "Service metadata not found. "
                "Please run service_ingest.py first."
            ) from e

    # -------------------------------------------------
    # Raw semantic search (no filters)
    # -------------------------------------------------
    def search(self, query: str, top_k: int = TOP_K_RESULTS) -> List[Dict[str, Any]]:
        """
        Return every candidate annotated with `distance` and `score`,
        in relevance order, with no rule-based filtering applied.
        """
        query_embedding = self.model.encode([query], convert_to_numpy=True)
        distances, indices = self.index.search(query_embedding, top_k)

        return [
            attach(meta, dist, score)
            for meta, dist, score in annotate(self.metadata, distances[0], indices[0])
        ]

    # -------------------------------------------------
    # Public retrieval API (search + rule-based filters)
    # -------------------------------------------------
    def retrieve(
        self,
        query: str,
        event_id: Optional[str] = None,
        budget: Optional[float] = None,
        category: Optional[str] = None,
        top_k: int = TOP_K_RESULTS
    ) -> List[Dict[str, Any]]:
        """
        Retrieve relevant services using semantic similarity
        and rule-based filtering.
        """
        results: List[Dict[str, Any]] = []

        for service in self.search(query, top_k=top_k):
            # -------------------------------
            # Rule-based filters
            # -------------------------------

            # Event compatibility filter - only applied when at least one
            # service in the index actually supports this event type.
            if event_id is not None and event_id in self.known_event_ids:
                supported_events = service.get("supported_event_ids", [])
                if event_id not in supported_events:
                    continue

            # Budget filter
            if budget is not None:
                price = service.get("base_price")
                if price is not None and price > budget:
                    continue

            # Category filter
            if category is not None:
                if service.get("category") != category:
                    continue

            results.append(service)

        return results


# -------------------------------------------------
# Manual Test
# -------------------------------------------------
if __name__ == "__main__":
    retriever = ServiceRetriever()

    matches = retriever.retrieve(
        query="DJ service for birthday party",
        event_id="event_birthday",
        budget=20000,
        category="DJ"
    )

    for match in matches:
        print(match)
