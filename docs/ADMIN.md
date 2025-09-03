# Guide Administrateur

## Création du premier ADMIN
Deux options:
- Swagger: POST /api/auth/bootstrap
- Frontend: Auth > Register Company (si aucun ADMIN n’existe)

Body (exemple):
{
  "companyName":"BeeHive Entreprises",
  "domainActivity":"IT Consulting",
  "country":"FR",
  "username":"mradmin",
  "email":"mr.admin@exemple.com",
  "password":"Admin#2025"
}

## Gestion des utilisateurs/entreprises
- Endpoint: POST /api/admin/users (ROLE ADMIN)
- Créer un utilisateur (role=ADMIN|ENTREPRISE|EMPLOYE). On peut créer une entreprise au passage en fournissant companyName/domainActivity/country si companyId absent.

## Invitations employés
- ENTREPRISE/ADMIN : POST /api/companies/{id}/invite {email}
- Le token d’invitation est renvoyé (mock d’email). L’employé accepte via POST /api/auth/accept-invite {token, username, password}

## Sécurité / Rôles
- ADMIN: gère entreprises/utilisateurs
- ENTREPRISE: invite employés, gère voyages de son entreprise
- EMPLOYE: gère ses voyages perso, lit/prépare matching, forum

## Rate Limiting
- /api/auth: 10 req/min par IP
- /api/ia/chat: 20 req/min par IP

## CORS
- Définissable via env SPRING_CORS_ALLOWED_ORIGINS (ex: http://localhost:4200)

## Secrets
- JWT: SECURITY_JWT_SECRET (obligatoire en prod)
