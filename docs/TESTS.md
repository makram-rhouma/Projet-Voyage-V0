# Tests & Couverture

## Backend (JUnit + Testcontainers)
- Lancer les tests:

  docker run --rm -v %CD%/backend:/app -w /app maven:3.9-eclipse-temurin-17 mvn -B test

- Un test d’intégration couvre l’auth de base ([IntegrationAuthTest.java](../backend/src/test/java/com/voyagesaffaires/IntegrationAuthTest.java)). Ajoutez des tests services/repos pour augmenter la couverture.

## IA (pytest)
- Lancer les tests:

  docker run --rm -v %CD%/ai:/app -w /app python:3.11-slim bash -lc "pip install -r requirements.txt && pytest -q"

- Tests: [tests/](../ai/tests)

## Frontend (unitaires/e2e)
- Unitaires Angular (optionnels):

  docker run --rm -it -v %CD%/frontend:/app -w /app node:20-alpine sh -lc "npm i && npm run test"

- E2E + Screenshots (via Cypress): voir ci-dessous.

## Captures d’écran automatiques (Cypress)
Prépare les conteneurs en dev et lance le script dédié pour générer des captures des écrans clés.

1) Démarrer la stack dev

   docker compose -f ops/docker-compose.yml up --build -d

2) Générer les captures (depuis frontend/)

   docker run --rm -v %CD%/frontend:/e2e -w /e2e -e CYPRESS_baseUrl=http://localhost:4200 cypress/included:13.14.0

Les screenshots seront dans frontend/cypress/screenshots.
