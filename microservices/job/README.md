# Service Job

Java 17, Maven et MySQL. Depuis la racine, démarrer MySQL avec docker compose -f infra/compose.yaml up -d --wait mysql. Depuis ce dossier, exécuter mvn test puis mvn spring-boot:run.

- API locale : http://localhost:8082/api/jobs
- Catégories : http://localhost:8082/api/categories
- Swagger : http://localhost:8082/swagger-ui.html
- Base de démonstration : localhost:3337, schéma job_db, initialisé par Compose.

Les tests utilisent une base H2 isolée. Suivre le README racine pour les ateliers suivants.
