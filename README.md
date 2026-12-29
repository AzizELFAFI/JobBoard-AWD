# JobBoard AWD

## Chapitre 01 · Audit du monolithe Symfony 6.4

Lire [l’analyse et le scénario de démonstration](docs/chapitre01.md).

Depuis le dossier symfony, installer et lancer la démo locale (PHP 8.2+, Composer, PDO SQLite).

    composer install
    php bin/console doctrine:schema:create
    php bin/console doctrine:fixtures:load --append --no-interaction
    php -S 127.0.0.1:8000 -t public

Ouvrir <http://127.0.0.1:8000>. La création du schéma et le chargement des données sont à faire sur une base neuve. Le fichier symfony/README.md indique les comptes de démonstration.
