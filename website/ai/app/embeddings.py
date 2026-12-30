"""
Shared embedding model.

Both retrievers used to build their own SentenceTransformer, which doubled the
memory footprint and cold-start time. The model is now created once per process
and reused by every retriever.
"""
from typing import Dict

from sentence_transformers import SentenceTransformer

from app.config import EMBEDDING_MODEL_NAME

_cache: Dict[str, SentenceTransformer] = {}


def get_embedding_model(name: str = EMBEDDING_MODEL_NAME) -> SentenceTransformer:
    """Return a process-wide singleton for the given model name."""
    if name not in _cache:
        _cache[name] = SentenceTransformer(name)
    return _cache[name]
