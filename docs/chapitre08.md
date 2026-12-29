# Sécurité avec Keycloak

Le realm de démonstration Job_Board_Realm est importé automatiquement. Son client jobboard-web utilise Authorization Code + PKCE dans Swagger. Le serveur d’identité est sur http://localhost:8099.

| Identifiant de démo | Mot de passe local | Rôle |
|---|---|---|
| demo-user | jobboard-user-local | user |
| demo-admin | jobboard-admin-local | admin |

Dans Swagger, choisir Candidats puis Authorize et sélectionner openid. Utiliser un compte de démonstration. Le client accepte aussi le flux mot de passe pour les exercices locaux en ligne de commande.

| Requête | Sans jeton | Avec user | Avec admin |
|---|---|---|---|
| GET /mic1/candidates | 401 | 200 | 200 |
| POST /mic1/candidates avec un corps valide | 401 | 403 | 201 |
| GET /api/jobs | 200 | 200 | 200 |
| POST /api/jobs avec un corps valide | 401 | 403 | 201 |

La passerelle et les services Java Candidat et Job vérifient la signature par JWKS, l’émetteur, la validité temporelle et l’audience jobboard-api. La lecture du catalogue reste publique. Les secrets de ce fichier et du realm sont des données de démonstration pour un environnement local.
