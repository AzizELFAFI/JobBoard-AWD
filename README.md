# JobBoard AWD

## Chapitre 01 · Audit du monolithe Symfony 6.4

Lire [l’analyse et le scénario de démonstration](docs/chapitre01.md).

Depuis le dossier symfony, installer et lancer la démo locale (PHP 8.2+, Composer, PDO SQLite).

    composer install
    php bin/console doctrine:schema:create
    php bin/console doctrine:fixtures:load --append --no-interaction
    php -S 127.0.0.1:8000 -t public

Ouvrir <http://127.0.0.1:8000>. La création du schéma et le chargement des données sont à faire sur une base neuve. Le fichier symfony/README.md indique les comptes de démonstration.

## Chapitre 02 · API REST monolithique

Depuis monolith, démarrer MySQL et lancer Spring Boot avec le JDK 17 et Maven.

    docker compose up -d --wait
    mvn spring-boot:run

Swagger est disponible sur <http://localhost:8080/swagger-ui.html>. La suite automatisée s’exécute avec mvn test. Voir [la fiche d’atelier](docs/chapitre02.md).

## Chapitre 03 · Découpage du backend

Démarrer MySQL avec docker compose -f infra/compose.yaml up -d --wait mysql, puis construire avec mvn verify. Démarrer les modules candidat, job et canditature dans des terminaux distincts avec mvn spring-boot:run depuis chacun de leurs dossiers. Voir [la conception et les commandes Node/Python](docs/chapitre03.md).

## Chapitre 04 · Découverte et observabilité

Lancer d’abord le module microservices/eureka avec mvn spring-boot:run. Relancer les services du chapitre 03 en laissant Eureka activé. Consulter <http://localhost:8761> et [le protocole de vérification](docs/chapitre04.md).

## Chapitre 05 · API Gateway

Démarrer le module microservices/gateway avec mvn spring-boot:run. Le catalogue est disponible sur <http://localhost:8085> et Swagger sur <http://localhost:8085/swagger-ui.html>. Voir [les routes et les tests](docs/chapitre05.md).

## Chapitre 07 · RabbitMQ

Ajouter rabbitmq aux services de docker compose -f infra/compose.yaml up -d --wait, puis lancer Candidat et Job. La console est sur <http://localhost:15677> (jobboard / jobboard-local). Voir [le scénario de livraison et de reprise](docs/chapitre07.md).

## Chapitre 08 · Keycloak

Ajouter keycloak aux services de docker compose -f infra/compose.yaml up -d, puis démarrer la Gateway, Candidat et Job. Swagger prend en charge l’Authorization Code avec PKCE. Voir [les rôles et les scénarios HTTP](docs/chapitre08.md).

## Chapitre 09 · Exécution dans Docker

À la racine, avec JDK 17, Maven et Docker Compose.

    mvn verify
    docker compose up --build -d
    docker compose ps

Ouvrir le [catalogue](http://localhost:8185), [Swagger](http://localhost:8185/swagger-ui.html), [Eureka](http://localhost:8871) et [Keycloak](http://localhost:8199). Le registre et la passerelle peuvent prendre quelques dizaines de secondes pour voir toutes les instances. Voir [les conteneurs et les essais](docs/chapitre09.md).
