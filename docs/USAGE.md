# Guide d’utilisation

Ce guide décrit comment lancer l’application en local, se connecter, créer des voyages, voir les matchs, utiliser le forum et le chatbot.

## Démarrage (mode dev)

Prérequis: Docker Desktop

1. Démarrer la stack

   docker compose -f ops/docker-compose.yml up --build

2. URLs
- Frontend: http://localhost:4200
- Backend Swagger: http://localhost:8080/api/swagger-ui.html
- IA (docs): http://localhost:8000/docs
- pgAdmin: http://localhost:5050 (admin@admin.com / admin)

3. Comptes seeds (profil dev)
- ADMIN: mr.admin@exemple.com / Admin#2025
- ENTREPRISE: entreprise1 / Entreprise#2025
- EMPLOYE: employee1 / Employee#2025

## Connexion & Profil
- Ouvrez http://localhost:4200 -> Login
- Identifiant: email ou username, mot de passe
- Après connexion, consultez Dashboard; le menu permet d’aller vers Trips ou Forum

## Voyages
- Créez un voyage (destination, dates, purpose). La création déclenche le matching IA côté backend.
- Liste: “Mes voyages” (par défaut) ou “Entreprise” (à venir via filtre d’UI)
- Détails: cliquez “Voir détails” sur un voyage pour voir ses matches et les scores

## Forum
- Écrire un post dans l’entreprise
- Réagir: Like/Dislike idempotent (clic répété -> toggle)

## Chatbot
- Icône “IA” en bas à droite -> poser des questions sur les voyages d’affaires
- Toute question hors domaine est poliment refusée

## Swagger: appels utiles
- Bootstrap Admin (si pas de seed): POST /api/auth/bootstrap
- Login: POST /api/auth/login {identifier, password}
- Profil: GET /api/users/me (Bearer)
- Créer un voyage: POST /api/trips (Bearer)
- Matches: GET /api/trips/{id}/matches (Bearer)

## Production-like

SECURITY_JWT_SECRET=change-this docker compose -f ops/docker-compose.prod.yml up --build

Frontend sur http://localhost, backend/IA/DB en conteneurs.
