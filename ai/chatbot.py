import re
from typing import Dict


_ALLOWED_TOPICS = [
    "voyage d'affaires",
    "voyages d'affaires",
    "business travel",
    "politique de voyage",
    "politique voyages",
    "hebergement",
    "transport",
    "visa",
    "assurance voyage",
    "per diem",
    "budget voyage",
    "sécurité voyage",
]


def is_in_domain(message: str, domain_hint: str = "voyages d'affaires") -> bool:
    msg = message.lower()
    # simple keyword gate
    if domain_hint.lower() not in msg and not any(k in msg for k in _ALLOWED_TOPICS):
        return False
    return True


def generate_answer(message: str, context: Dict) -> str:
    role = (context.get("role") if context else None) or "user"
    lang = (context.get("language") if context else None) or "fr"

    # Very simple templated suggestions
    tips = [
        "Vérifiez la politique voyages de votre entreprise (plafonds, prestataires agréés).",
        "Comparez tarifs flexibles vs. non-remboursables selon la probabilité de changement.",
        "Privilégiez des horaires permettant d'éviter les heures de pointe et d'optimiser la productivité.",
        "Assurez-vous que les documents (visa, assurances) sont à jour au moins 2 semaines avant le départ.",
    ]

    if lang.lower().startswith("fr"):
        preface = "Conseils voyages d'affaires:"
        disclaimer = "Note: ce chatbot ne couvre que le domaine des voyages d'affaires."
        return f"{preface} {' '.join(tips)} {disclaimer}"
    else:
        preface = "Business travel tips:"
        disclaimer = "Note: this chatbot answers only business-travel-related topics."
        tips_en = [
            "Check your company's travel policy (caps, approved vendors).",
            "Compare flexible vs non-refundable fares based on likelihood of change.",
            "Prefer schedules avoiding rush hours to optimize productivity.",
            "Ensure documents (visa, insurance) are up to date at least 2 weeks prior.",
        ]
        return f"{preface} {' '.join(tips_en)} {disclaimer}"
