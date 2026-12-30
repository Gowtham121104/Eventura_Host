from typing import Dict, Any, List, Optional, Tuple

from app import corpus
from app.query_understanding import detect_event, normalise_event_id, parse_budget
from app.retrieve.package_retriever import PackageRetriever
from app.retrieve.service_retriever import ServiceRetriever
from app.retrieve.vendor_retriever import VendorRetriever


class EventuraRAGService:
    """
    Central orchestration layer for Eventura RAG.

    Responsibilities:
    - Understand the query (budget / event type parsed from free text)
    - Retrieve packages, services and vendors
    - Apply rule-based filtering, relaxing filters rather than returning nothing
    - Return UI-ready structured output with relevance scores
    """

    def __init__(self):
        self.package_retriever = PackageRetriever()
        self.service_retriever = ServiceRetriever()

        # Optional: the vendor index is a separate artifact, so a missing one
        # degrades /rag/vendors instead of preventing startup.
        try:
            self.vendor_retriever: Optional[VendorRetriever] = VendorRetriever()
        except RuntimeError:
            self.vendor_retriever = None

    # -------------------------------------------------
    # PUBLIC API — recommendations
    # -------------------------------------------------
    def recommend(
        self,
        query: str,
        event_id: str,
        budget: Optional[float] = None,
        recommended_packages_only: bool = False,
        service_category: Optional[str] = None
    ) -> Dict[str, Any]:
        """
        Unified recommendation API.

        Extra keys beyond the original contract (notice / relaxed /
        appliedFilters / counts) are additive, so existing Android and web
        clients keep working unchanged.
        """
        event_id = normalise_event_id(event_id) or ""
        budget = self._effective_budget(budget, query)

        packages, pkg_notice = self._packages_with_fallback(
            query=query,
            event_id=event_id,
            budget=budget,
            recommended_only=recommended_packages_only,
        )
        services, svc_notice = self._services_with_fallback(
            query=query,
            event_id=event_id,
            budget=budget,
            category=service_category,
        )

        notice = pkg_notice or svc_notice

        return {
            "eventId": event_id,
            "query": query,
            "packages": packages,
            "services": services,
            "notice": notice,
            "relaxed": notice is not None,
            "appliedFilters": {
                "eventId": event_id or None,
                "budget": budget,
                "recommendedOnly": recommended_packages_only,
                "serviceCategory": service_category,
            },
            "counts": {"packages": len(packages), "services": len(services)},
        }

    # -------------------------------------------------
    # PUBLIC API — catalog / search / stats
    # -------------------------------------------------
    def list_events(self) -> List[Dict[str, Any]]:
        """Event categories with how many packages match each one."""
        counts = corpus.package_counts_by_event()
        return [
            {
                "id": e.get("id"),
                "name": e.get("name"),
                "description": e.get("description"),
                "packageCount": counts.get(e.get("id"), 0),
            }
            for e in corpus.events()
        ]

    def list_vendors(self) -> List[Dict[str, Any]]:
        """Full vendor directory (photography, catering, decoration, DJ)."""
        return corpus.vendors()

    def stats(self) -> Dict[str, Any]:
        return {
            "corpus": corpus.stats(),
            "indexes": {
                "packages": len(self.package_retriever.metadata),
                "services": len(self.service_retriever.metadata),
                "vendors": len(self.vendor_retriever.metadata) if self.vendor_retriever else 0,
            },
            "vendorSearchAvailable": self.vendor_retriever is not None,
        }

    def search(
        self,
        query: str,
        event_id: Optional[str] = None,
        budget: Optional[float] = None,
        limit: int = 8,
        include_vendors: bool = True,
    ) -> Dict[str, Any]:
        """
        Cross-collection semantic search. Used by the web app's single search
        box and by the assistant. Every hit carries a 0..1 relevance score.
        """
        event_id = normalise_event_id(event_id)
        budget = self._effective_budget(budget, query)
        limit = max(1, min(limit, 50))

        packages, pkg_notice = self._packages_with_fallback(
            query=query, event_id=event_id, budget=budget, recommended_only=False
        )
        services, svc_notice = self._services_with_fallback(
            query=query, event_id=event_id, budget=budget, category=None
        )

        vendors: List[Dict[str, Any]] = []
        if include_vendors and self.vendor_retriever is not None:
            for v in self.vendor_retriever.search(query, top_k=limit):
                vendors.append({
                    "id": v.get("vendor_id") or v.get("id"),
                    "name": v.get("vendor_name") or v.get("name"),
                    "category": v.get("category"),
                    "description": v.get("description"),
                    "rating": v.get("rating"),
                    "reviewCount": v.get("review_count", v.get("reviewCount")),
                    "price": v.get("price") or v.get("base_price"),
                    "location": v.get("location"),
                    "score": v.get("score"),
                })

        return {
            "query": query,
            "packages": packages[:limit],
            "services": services[:limit],
            "vendors": vendors[:limit],
            "notice": pkg_notice or svc_notice,
            "counts": {
                "packages": len(packages[:limit]),
                "services": len(services[:limit]),
                "vendors": len(vendors[:limit]),
            },
        }

    # -------------------------------------------------
    # Budget resolution
    # -------------------------------------------------
    @staticmethod
    def _effective_budget(budget: Optional[float], query: str) -> Optional[float]:
        """
        Clients historically sent 0 for an empty budget field, and 0 filtered
        out every package (price > 0). Treat <= 0 as "no budget" and fall back
        to a budget parsed out of the free-text query ("under 2 lakhs").
        """
        if budget is not None and budget > 0:
            return float(budget)
        return parse_budget(query or "")

    # -------------------------------------------------
    # PACKAGE RECOMMENDATION (with filter relaxation)
    # -------------------------------------------------
    def _packages_with_fallback(
        self,
        query: str,
        event_id: Optional[str],
        budget: Optional[float],
        recommended_only: bool,
    ) -> Tuple[List[Dict[str, Any]], Optional[str]]:
        candidates = self.package_retriever.search(query)
        known = self.package_retriever.known_event_ids
        use_event = event_id if (event_id and event_id in known) else None

        attempts: List[Tuple[Dict[str, Any], Optional[str]]] = [
            (dict(event_id=use_event, budget=budget, recommended_only=recommended_only), None)
        ]
        if budget is not None:
            attempts.append((
                dict(event_id=use_event, budget=None, recommended_only=recommended_only),
                "Nothing matched that budget exactly, so we relaxed it and ranked the closest options first.",
            ))
        if recommended_only:
            attempts.append((
                dict(event_id=use_event, budget=budget, recommended_only=False),
                "Only a handful of packages are flagged as top picks, so the complete range is shown.",
            ))
        if budget is not None and recommended_only:
            attempts.append((
                dict(event_id=use_event, budget=None, recommended_only=False),
                "No packages matched every filter — showing the closest matches instead.",
            ))
        if use_event is not None:
            attempts.append((
                dict(event_id=None, budget=None, recommended_only=False),
                "We don't have packages filed under that event type yet — here is everything available.",
            ))

        seen: set = set()
        for params, notice in attempts:
            key = tuple(sorted((k, v) for k, v in params.items()))
            if key in seen:
                continue
            seen.add(key)
            results = self._filter_packages(candidates, **params)
            if results:
                return [self._map_package(p) for p in results], notice

        return [], None

    @staticmethod
    def _filter_packages(
        candidates: List[Dict[str, Any]],
        event_id: Optional[str],
        budget: Optional[float],
        recommended_only: bool,
    ) -> List[Dict[str, Any]]:
        out = []
        for package in candidates:
            if event_id is not None and package.get("event_id") != event_id:
                continue
            if budget is not None:
                price = package.get("price")
                if price is not None and price > budget:
                    continue
            if recommended_only and not package.get("recommended", False):
                continue
            out.append(package)
        return out

    def _map_package(self, pkg: Dict[str, Any]) -> Dict[str, Any]:
        full = corpus.get_package(pkg.get("package_id"))
        if full is None:
            full = next(
                (p for p in corpus.packages() if p.get("name") == pkg.get("package_name")),
                {},
            )
        return {
            "packageId": pkg.get("package_id"),
            "name": pkg.get("package_name"),
            "price": pkg.get("price"),
            "rating": pkg.get("rating"),
            "reviewCount": pkg.get("review_count"),
            "recommended": bool(pkg.get("recommended")),
            "eventId": pkg.get("event_id"),
            # Fields the Android/web models already declared but the server
            # never sent — the results UI was silently rendering nothing.
            "description": full.get("description"),
            "imageUrl": full.get("imageUrl"),
            "inclusions": full.get("inclusions"),
            "score": pkg.get("score"),
            "distance": pkg.get("distance"),
        }

    # -------------------------------------------------
    # SERVICE RECOMMENDATION (with filter relaxation)
    # -------------------------------------------------
    def _services_with_fallback(
        self,
        query: str,
        event_id: Optional[str],
        budget: Optional[float],
        category: Optional[str],
    ) -> Tuple[List[Dict[str, Any]], Optional[str]]:
        candidates = self.service_retriever.search(query)
        known = self.service_retriever.known_event_ids
        use_event = event_id if (event_id and event_id in known) else None

        attempts: List[Tuple[Dict[str, Any], Optional[str]]] = [
            (dict(event_id=use_event, budget=budget, category=category), None)
        ]
        if budget is not None:
            attempts.append((
                dict(event_id=use_event, budget=None, category=category),
                "Some services sit above that budget — they have been moved to the end of the list.",
            ))
        if use_event is not None:
            attempts.append((
                dict(event_id=None, budget=None, category=None),
                "Showing every service we can provide for this event.",
            ))

        seen: set = set()
        for params, notice in attempts:
            key = tuple(sorted((k, v) for k, v in params.items()))
            if key in seen:
                continue
            seen.add(key)
            results = self._filter_services(candidates, **params)
            if results:
                return [self._map_service(s) for s in results], notice

        return [], None

    @staticmethod
    def _filter_services(
        candidates: List[Dict[str, Any]],
        event_id: Optional[str],
        budget: Optional[float],
        category: Optional[str],
    ) -> List[Dict[str, Any]]:
        out = []
        for service in candidates:
            if event_id is not None and event_id not in (service.get("supported_event_ids") or []):
                continue
            if budget is not None:
                price = service.get("base_price")
                if price is not None and price > budget:
                    continue
            if category is not None and service.get("category") != category:
                continue
            out.append(service)
        return out

    def _map_service(self, svc: Dict[str, Any]) -> Dict[str, Any]:
        full = corpus.get_service(svc.get("service_id"))
        if full is None:
            full = next(
                (s for s in corpus.services() if s.get("name") == svc.get("service_name")),
                {},
            )
        return {
            "serviceId": svc.get("service_id"),
            "name": svc.get("service_name"),
            "category": svc.get("category"),
            "basePrice": svc.get("base_price"),
            "rating": svc.get("rating"),
            "reviewCount": svc.get("review_count"),
            "vendorIds": svc.get("vendor_ids"),
            "description": full.get("description"),
            "imageUrl": full.get("imageUrl"),
            "duration": full.get("duration"),
            "features": full.get("features"),
            "score": svc.get("score"),
            "distance": svc.get("distance"),
        }

    # -------------------------------------------------
    # Price helpers used by the assistant
    # -------------------------------------------------
    def price_range(self, event_id: Optional[str] = None) -> Optional[Dict[str, Any]]:
        prices = [
            p.get("price")
            for p in corpus.packages()
            if (event_id is None or p.get("eventId") == event_id) and p.get("price")
        ]
        if not prices:
            return None
        prices.sort()
        return {
            "min": prices[0],
            "max": prices[-1],
            "median": prices[len(prices) // 2],
            "count": len(prices),
        }


# -------------------------------------------------
# MANUAL TEST
# -------------------------------------------------
if __name__ == "__main__":
    rag = EventuraRAGService()

    result = rag.recommend(
        query="recommended wedding package with decoration and DJ",
        event_id="event_wedding",
        budget=200000,
        recommended_packages_only=True,
        service_category=None
    )

    from pprint import pprint
    pprint(result)
