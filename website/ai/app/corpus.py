"""
Read-only access to the source JSON corpus.

The FAISS indexes only carry the fields the retrievers need, so richer details
(descriptions, images, contact info, feature lists) are read straight from
data/*.json. Everything is loaded once and cached for the process lifetime.
"""
import json
import os
from typing import Any, Dict, List, Optional

from app.config import DATA_DIR

_cache: Dict[str, Any] = {}


def _load(filename: str, key: str) -> List[Dict[str, Any]]:
    if filename not in _cache:
        path = os.path.join(DATA_DIR, filename)
        try:
            with open(path, "r", encoding="utf-8") as f:
                payload = json.load(f)
        except (OSError, ValueError):
            payload = {}
        _cache[filename] = payload.get(key, []) if isinstance(payload, dict) else []
    return _cache[filename]


def events() -> List[Dict[str, Any]]:
    return _load("events.json", "events")


def packages() -> List[Dict[str, Any]]:
    return _load("packages.json", "packages")


def services() -> List[Dict[str, Any]]:
    return _load("services.json", "services")


def vendors() -> List[Dict[str, Any]]:
    return _load("vendors.json", "vendors")


def get_package(package_id: Any) -> Optional[Dict[str, Any]]:
    if package_id is None:
        return None
    return next((p for p in packages() if str(p.get("id")) == str(package_id)), None)


def get_service(service_id: Any) -> Optional[Dict[str, Any]]:
    if service_id is None:
        return None
    return next((s for s in services() if str(s.get("id")) == str(service_id)), None)


def get_vendor(vendor_id: Any) -> Optional[Dict[str, Any]]:
    if vendor_id is None:
        return None
    return next((v for v in vendors() if str(v.get("id")) == str(vendor_id)), None)


def package_counts_by_event() -> Dict[str, int]:
    counts: Dict[str, int] = {}
    for p in packages():
        eid = p.get("eventId")
        if eid:
            counts[eid] = counts.get(eid, 0) + 1
    return counts


def stats() -> Dict[str, int]:
    return {
        "events": len(events()),
        "packages": len(packages()),
        "services": len(services()),
        "vendors": len(vendors()),
    }


def refresh() -> None:
    """Drop the cache so a re-ingest is picked up without a restart."""
    _cache.clear()
