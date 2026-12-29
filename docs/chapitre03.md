# Prosit 2 · Du monolithe REST aux microservices

Le trafic de recherche, les changements de schéma et les nouveaux besoins d’entretien et de notification motivent des frontières qui suivent les responsabilités. Le système de recrutement doit continuer à accepter les candidatures si une brique de notification est indisponible.

| Contexte | Type | Vocabulaire et données possédées | Contrat |
|---|---|---|---|
| Candidat | Support métier | Profil, adresse, identifiant candidat | Candidats et adresses, H2 dédié |
| Job | Cœur | Offre, catégorie, disponibilité | Offres et catégories, MySQL job_db |
| Candidature | Cœur | Dépôt, motivation, état, date | Candidatures, références externes par identifiant |
| Entretien | Support métier | Créneau, confirmation, participants | Rendez-vous, Node.js |
| Notification | Générique | Canal, destination, livraison | Notifications, Python |

## Carte des contextes

    Web / mobile / desktop -> Gateway -> Candidat | Job | Candidature | Entretien
    Candidature -> Job        (REST : existence et disponibilité de l’offre)
    Candidature -> Candidat   (REST : existence du profil)
    Candidature -> courtier   (événement : candidature déposée / état modifié)
    courtier -> Notification  (consommateur pouvant reprendre ses messages)
    Entretien -> courtier     (événement : entretien confirmé)
    Services -> Eureka        (découverte) ; données possédées séparément

Les dépendances du monolithe sont vérifiables dans monolith/src/main/java/com/awd/monolith/candidature/service/ApplicationService.java et dans les clés étrangères de monolith/database/awd_db.sql. Le regroupement offre/catégorie et candidat/adresse maintient les invariants locaux. Les identifiants interservices évitent les jointures entre bases. Le futur dépôt devra contrôler les réessais et la concurrence sur le doublon candidat-offre. Un identifiant d’événement et une boîte d’envoi transactionnelle permettent de traiter les reprises de notification.

## Démonstration du code fourni

- Candidat : port 8081, GET /mic1/candidates.
- Job : port 8082, GET /api/jobs.
- Entretien : dans microservices/meeting, npm ci puis npm start. GET http://localhost:8083/api/meetings/hello.
- Notification : dans microservices/notification, python -m pip install -r requirements.txt puis python -m uvicorn app.main:app --port 8084. GET http://localhost:8084/api/notifications/hello.
- Candidature : port 8086, GET /mic3/candidature/hello. Le nom du dossier canditature vient de l’archive.

Le prosit porte sur la conception. Les trois points d’entrée de démonstration Candidature, Entretien et Notification matérialisent les frontières. Le workflow de candidature complet est testable dans le monolithe du chapitre 02.

[Support de présentation](presentation-03.html).
