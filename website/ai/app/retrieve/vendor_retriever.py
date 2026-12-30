import pickle
from typing import List, Dict, Any

import faiss

from app.config import (
    FAISS_INDEX_PATH,
    FAISS_METADATA_PATH,
    TOP_K_RESULTS
)
from app.embeddings import get_embedding_model
from app.scoring import annotate, attach


class VendorRetriever:
    """
    Semantic retrieval of vendors (photography, catering, decoration, DJ).

    This retriever shipped in the original project but was never wired to an
    endpoint; /rag/vendors and /rag/search now use it.
    """

    def __init__(self):
        self.model = get_embedding_model()
        self.index = self._load_faiss_index()
        self.metadata = self._load_metadata()

    def _load_faiss_index(self):
        try:
            return faiss.read_index(FAISS_INDEX_PATH)
        except Exception as e:
            raise RuntimeError(
                "FAISS index not found. Please run vendor ingestion first."
            ) from e

    def _load_metadata(self) -> List[Dict[str, Any]]:
        try:
            with open(FAISS_METADATA_PATH, "rb") as f:
                return pickle.load(f)
        except Exception as e:
            raise RuntimeError(
                "Metadata file not found. Please run vendor ingestion first."
            ) from e

    def search(self, query: str, top_k: int = TOP_K_RESULTS) -> List[Dict[str, Any]]:
        """Raw semantic search annotated with `distance` and `score`."""
        query_embedding = self.model.encode([query], convert_to_numpy=True)
        distances, indices = self.index.search(query_embedding, top_k)
        return [
            attach(meta, dist, score)
            for meta, dist, score in annotate(self.metadata, distances[0], indices[0])
        ]

    def retrieve(
        self,
        query: str,
        category: str = None,
        top_k: int = TOP_K_RESULTS
    ) -> List[Dict[str, Any]]:
        """Search vendors, optionally narrowed to one category (e.g. PHOTOGRAPHY)."""
        results: List[Dict[str, Any]] = []
        for vendor in self.search(query, top_k=top_k):
            if category and vendor.get("category") != category:
                continue
            results.append(vendor)
        return results


# -------------------------------------------------
# Simple Manual Test (Optional)
# -------------------------------------------------
if __name__ == "__main__":
    retriever = VendorRetriever()
    matches = retriever.retrieve("wedding photography with drone shots")

    for match in matches:
        print(match)
