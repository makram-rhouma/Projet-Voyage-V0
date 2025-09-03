from ai.chatbot import is_in_domain, generate_answer


def test_is_in_domain_positive():
    assert is_in_domain("Conseils voyages d'affaires pour budget")


def test_is_in_domain_negative():
    assert not is_in_domain("Recettes de cuisine italienne")


def test_generate_answer_fr():
    ans = generate_answer("voyages d'affaires", {"language": "fr"})
    assert "Conseils" in ans
    assert "voyages d'affaires" in ans
