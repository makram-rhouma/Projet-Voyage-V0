from datetime import date, datetime
from typing import List, Dict


def overlap_ratio(a_start: date, a_end: date, b_start: date, b_end: date) -> float:
    a1, a2 = a_start, a_end
    b1, b2 = b_start, b_end
    latest_start = max(a1, b1)
    earliest_end = min(a2, b2)
    delta = (earliest_end - latest_start).days + 1
    if delta <= 0:
        return 0.0
    total = (max(a2, b2) - min(a1, b1)).days + 1
    return max(0.0, min(1.0, delta / total))


def normalize_date(d: str | date) -> date:
    if isinstance(d, date):
        return d
    return datetime.fromisoformat(d).date()


def company_domain_close(a: str | None, b: str | None) -> bool:
    if not a or not b:
        return False
    a = a.lower().strip()
    b = b.lower().strip()
    return a == b or any(w in b for w in a.split())


def compute_matches(trip: Dict, candidates: List[Dict]) -> List[Dict]:
    # scoring per spec
    results = []
    t_dest = trip["destination"].strip().lower()
    t_sd = normalize_date(trip["startDate"])  # type: ignore
    t_ed = normalize_date(trip["endDate"])  # type: ignore
    t_purpose = trip["purpose"].strip().upper()
    t_domain = (trip.get("companyDomain") or "").strip()

    for c in candidates:
        score = 0.0
        # destination
        if c["destination"].strip().lower() == t_dest:
            score += 0.4
        # dates overlap
        ratio = overlap_ratio(t_sd, t_ed, normalize_date(c["startDate"]), normalize_date(c["endDate"]))
        score += 0.3 * ratio
        # domain
        if company_domain_close(t_domain, c.get("companyDomain")):
            score += 0.2
        # purpose
        if (c.get("purpose") or "").strip().upper() == t_purpose:
            score += 0.1
        results.append({**c, "score": score})

    return results
