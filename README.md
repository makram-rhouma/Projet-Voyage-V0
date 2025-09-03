# Voyages & Affaires

Monorepo (Sprint 0 bootstraps) for a B2B business-travel matching platform.

- Frontend: Angular 17 (to be scaffolded in Sprint 3)
- Backend: Spring Boot 3 (Java 17)
- AI: FastAPI (Python) for matching + domain-limited chatbot
- DB: PostgreSQL, with pgAdmin
- DevOps: Docker Compose, init db seed

## Quick start (Microservices)

Prereqs: Docker + Docker Compose

1. Build and run microservices (Discovery + Gateway + Services + AI + Frontend):

   docker compose -f ops/docker-compose.micro.yml up --build

2. Open
- Frontend: http://localhost:4200 (dev server proxied to Gateway)
- Gateway: http://localhost:8080
- Discovery: http://localhost:8761
- AI docs: http://localhost:8000/docs

Docs
- Usage: [docs/USAGE.md](./docs/USAGE.md)
- Admin: [docs/ADMIN.md](./docs/ADMIN.md)
- Tests & screenshots: [docs/TESTS.md](./docs/TESTS.md)
- Microservices: [docs/MICROSERVICES.md](./docs/MICROSERVICES.md)

Production-like (microservices)

SECURITY_JWT_SECRET=change-this docker compose -f ops/docker-compose.micro.yml up --build

Legacy monolith (dev only)

docker compose -f ops/docker-compose.yml up --build
