# Architecture Microservices (Spring Cloud)

Services:
- discovery (Eureka) : 8761
- gateway (Spring Cloud Gateway) : 8080
- auth-service : 8081 (DB: auth_db)
- trip-service : 8082 (DB: trip_db)
- forum-service : 8083 (DB: forum_db)
- dashboard-service : 8084
- ia (FastAPI) : 8000

Compose (micro): ops/docker-compose.micro.yml

## Routage (Gateway)
- /api/auth/** -> auth-service
- /api/trips/** -> trip-service
- /api/forum/** -> forum-service
- /api/metrics/** -> dashboard-service
- /api/ia/** -> ia

JWT: Vérification au gateway (header Authorization). Claims propagés en headers X-Auth-*.

## Démarrage

1) docker compose -f ops/docker-compose.micro.yml build
2) docker compose -f ops/docker-compose.micro.yml up
3) Ouvrir Gateway Swagger des services via /api/* routes

## Migration depuis le monolithe
- Auth: migrer entités users/companies/invitations + endpoints dans auth-service
- Trips: migrer entités trips/trip_matches + matching client vers ia dans trip-service
- Forum: migrer forum_posts/reactions + endpoints dans forum-service
- Dashboard: appeler auth/trip pour agrégations

Note: le code livré contient les squelettes et health endpoints; la migration fonctionnelle peut se faire incrémentalement en réutilisant les classes existantes du monolithe.
