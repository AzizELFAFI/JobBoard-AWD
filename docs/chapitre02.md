# Atelier 1 · Explorer l’API REST

La spécification de référence est /v3/api-docs/0-all. La version est le champ openapi du document JSON. Le profil MySQL enregistre les requêtes Hibernate dans la console.

| Étape | Requête | Résultat attendu |
|---|---|---|
| Lire les offres ouvertes | GET /api/jobs?available=true&categoryId=1 | 200 et liste |
| Créer un candidat | POST /api/candidates | 201, Location et représentation du candidat |
| Déposer une candidature | POST /api/applications | 201, Location et date du serveur si elle est omise |
| Lire les candidatures | GET /api/candidates/{id}/applications | 200 et liste filtrée |
| Modifier la motivation | PUT /api/applications/{id} | 200, représentation mise à jour |
| Retirer la candidature | DELETE /api/applications/{id} | 204, puis 404 au second appel |

Location identifie la nouvelle ressource et permet de la relire. DELETE est idempotent car plusieurs appels laissent la même ressource absente. La date facultative est documentée dans ApplicationRequest.

| Erreur | Vérification | Statut attendu |
|---|---|---|
| E1 | E-mail invalide | 400, validation avec erreurs par champ |
| E2 | JSON mal formé | 400, échec de lecture du corps |
| E3 | GET /api/jobs/abc | 400, conversion d’identifiant |
| E4 | Candidature datée dans le futur | 400, validation |
| E5 | Offre inexistante | 404 |
| E6 | Candidature à une offre fermée | 409 |
| E7 | Même candidat et même offre | 409 |
| E8 | E-mail déjà utilisé | 409 |
| E9 | Suppression d’une offre avec candidature | 409 |
| E10 | Suppression d’une catégorie avec offres | 409 |

Les erreurs emploient application/problem+json, avec un titre, un statut, un détail et l’instance de la requête. Le 409 signale une incompatibilité avec l’état métier. Masquer les traces et les instructions SQL évite de divulguer la structure interne. Le contrat OpenAPI décrit le schéma, les champs obligatoires et les réponses par opération.

## Résultats observés sur MySQL

Tomcat écoute sur le port 8080. La définition 0-all est un document JSON en OpenAPI 3.1.0. On relève 5 ressources et 31 opérations sur 16 chemins. Les groupes sont Addresses, Candidates, Candidatures, Categories et Jobs. POST /api/applications exige candidateId et jobId. Les réponses documentées 201, 400, 404 et 409 correspondent à la création, à la validation, à une référence absente et à un conflit.

Les sous-ressources se trouvent sous les adresses des candidats, la disponibilité des offres, les candidatures d’une offre ou d’un candidat et les offres d’une catégorie. GET /api/jobs combine les prédicats de disponibilité et de catégorie dans le SELECT Hibernate. Le dépôt d’une candidature contrôle l’existence du candidat et de l’offre ainsi que le doublon, puis ajoute la ligne dans application.

| Étape | Requête | Statut observé | Titre d’erreur |
|---|---|---:|---|
| 1. Offres ouvertes | GET /api/jobs?available=true&categoryId=1 | 200 |  |
| 2. Créer le candidat | POST /api/candidates | 201 |  |
| 3. Postuler | POST /api/applications | 201 |  |
| 4. Consulter les candidatures | GET /api/candidates/5/applications | 200 |  |
| 5. Modifier | PUT /api/applications/6 | 200 |  |
| 6. Retirer | DELETE /api/applications/6 | 204 |  |
| 7. Répéter le retrait | DELETE /api/applications/6 | 404 | Resource not found |
| E1. Validation | POST /api/candidates | 400 | Validation failed |
| E2. JSON invalide | POST /api/candidates | 400 | Malformed request |
| E3. Identifiant non numérique | GET /api/jobs/abc | 400 | Invalid parameter |
| E4. Date future | POST /api/applications | 400 | Validation failed |
| E5. Offre inconnue | GET /api/jobs/999999 | 404 | Resource not found |
| E6. Offre fermée | POST /api/applications | 409 | Conflict |
| E7. Doublon de candidature | POST /api/applications | 409 | Conflict |
| E8. Doublon d’e-mail | POST /api/candidates | 409 | Conflict |
| E9. Offre avec candidatures | DELETE /api/jobs/1 | 409 | Conflict |
| E10. Catégorie avec offres | DELETE /api/categories/1 | 409 | Conflict |

Les [réponses HTTP relevées](chapitre02-observations.json) contiennent Location, les corps JSON et les Content-Type. Les comptes et candidatures créés pendant le scénario ont été supprimés après l’essai.

[Fiche PDF avec captures](atelier-02.pdf).
