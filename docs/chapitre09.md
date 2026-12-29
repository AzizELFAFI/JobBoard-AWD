# Dockerisation de JobBoard

Le Dockerfile Java installe un JAR Spring Boot construit par Maven et exécute le processus en UID 10001. Les images Node et Python installent leurs dépendances dans l’image. Le projet Compose utilise son propre réseau, MySQL, RabbitMQ, Keycloak avec import du realm, Config Server natif, Eureka et la Gateway.

## Image isolée

    mvn -pl microservices/eureka package
    docker build -f docker/Dockerfile.java --build-arg MODULE=eureka -t jobboard/eureka:chapter09 .
    docker run --rm -p 127.0.0.1:8769:8761 jobboard/eureka:chapter09

Inspecter le tableau sur localhost:8769, puis arrêter le conteneur de cette démonstration avec Ctrl+C.

## Pile complète

    mvn verify
    docker compose config --quiet
    docker compose up --build -d
    docker compose ps
    docker compose logs gateway candidat job

Vérifier GET /actuator/health sur la Gateway, le catalogue, les routes Swagger et les instances Eureka. Config Server publie sa configuration native sur http://localhost:8888/job/default. Les profils de test ne requièrent pas Config Server.

Pour tester les rôles, suivre le chapitre 08 et utiliser localhost:8185 pour la passerelle et localhost:8199 pour Keycloak. Créer une offre en tant qu’admin puis consulter le journal Candidat et RabbitMQ sur localhost:15687. Aucun port MySQL ni port métier interne n’est publié par Compose. docker compose down arrête la pile et conserve ses volumes.

La publication sur un registre Docker et le lancement dans un environnement de formation externe nécessitent les comptes et destinations de cet environnement.
