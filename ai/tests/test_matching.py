from ai.matching import compute_matches


def test_compute_matches_destination_and_purpose():
    trip = {
        "destination": "Paris",
        "startDate": "2025-10-10",
        "endDate": "2025-10-14",
        "purpose": "SEMINAIRE",
        "companyDomain": "IT Consulting",
    }
    candidates = [
        {
            "id": 1,
            "destination": "Paris",
            "startDate": "2025-10-11",
            "endDate": "2025-10-13",
            "purpose": "SEMINAIRE",
            "companyDomain": "IT Consulting",
        },
        {
            "id": 2,
            "destination": "Lyon",
            "startDate": "2025-10-11",
            "endDate": "2025-10-13",
            "purpose": "REUNION",
            "companyDomain": "Retail",
        },
    ]
    res = compute_matches(trip, candidates)
    scores = {r["id"]: r["score"] for r in res}
    assert scores[1] > scores[2]
