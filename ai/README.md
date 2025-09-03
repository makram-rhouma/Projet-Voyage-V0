# AI Service (FastAPI)

Endpoints:
- POST /ia/match -> returns list of {tripId, score}
- POST /ia/chat -> returns {answer}, refuses non "voyages d'affaires" topics

Run locally:

pip install -r requirements.txt
uvicorn app:app --host 0.0.0.0 --port 8000 --reload

Docker:
Built via root docker-compose.
