import pickle
from typing import List, Dict, Any, Optional

import faiss

from app.config import (
    VECTORSTORE_DIR,
    TOP_K_RESULTS
)
from app.embeddings import get_embedding_model
from app.scoring import ScoredMeta, annotate, attach

# -------------------------------------------------
# FAISS paths for packages
# -------------------------------------------------
PACKAGE_FAISS_INDEX_PATH = f"{VECTORSTORE_DIR}/packages.index"
PACKAGE_METADATA_PATH = f"{VECTORSTORE_DIR}/packages_metadata.pkl"


class PackageRetriever:
    """
    Handles semantic retrieval of event packages using FAISS.
    """

    def __init__(self):
        self.model = get_embedding_model()
        self.index = self._load_faiss_index()
        self.metadata = self._load_metadata()

        # Event ids actually present in this index. Used to detect unknown
        # event types (e.g. the app's "Other" chip -> "event_other") so we can
        # fall back to unfiltered results instead of always returning nothing.
        self.known_event_ids = {
            m.get("event_id") for m in self.metadata if m.get("event_id")
        }

    # -------------------------------------------------
    # Load FAISS index
    # -------------------------------------------------
    def _load_faiss_index(self):
        try:
            return faiss.read_index(PACKAGE_FAISS_INDEX_PATH)
        except Exception as e:
            raise RuntimeError(
                "Package FAISS index not found. "
                "Please run package_ingest.py first."
            ) from e

    # -------------------------------------------------
    # Load metadata
    # -------------------------------------------------
    def _load_metadata(self) -> List[Dict[str, Any]]:
        try:
            with open(PACKAGE_METADATA_PATH, "rb") as f:
                return pickle.load(f)
        except Exception as e:
            raise RuntimeError(
                "Package metadata not found. "
                "Please run package_ingest.py first."
            ) from e

    # -------------------------------------------------
    # Raw semantic search (no filters) — used by the
    # service layer so it can apply and relax filters itself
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
        recommended_only: bool = False,
        top_k: int = TOP_K_RESULTS
    ) -> List[Dict[str, Any]]:
        """
        Retrieve relevant packages based on semantic similarity
        and rule-based filtering.
        """
        results: List[Dict[str, Any]] = []

        for package in self.search(query, top_k=top_k):
            # Step 3: Rule-based filtering

            # Event category filter.
            # If the requested event type is not in the dataset at all there is
            # nothing to filter on, so we keep the semantic matches as-is.
            if event_id is not None and event_id in self.known_event_ids:
                if package.get("event_id") != event_id:
                    continue

            # Budget filter
            if budget is not None:
                price = package.get("price")
                if price is not None and price > budget:
                    continue

            # Recommended filter
            if recommended_only:
                if not package.get("recommended", False):
                    continue

            results.append(package)

        return results


# -------------------------------------------------
# Manual Test
# -------------------------------------------------
if __name__ == "__main__":
    retriever = PackageRetriever()

    matches = retriever.retrieve(
        query="recommended wedding package under 2 lakhs",
        event_id="event_wedding",
        budget=200000,
        recommended_only=True
    )

    for match in matches:
        print(match)
