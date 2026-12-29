# Prosit 1 · JobBoard face au multi-terminal

**Problématique.** Comment ouvrir JobBoard au mobile et au poste de travail sans dupliquer les règles d’une candidature ni imposer une réécriture complète ?

| Acteur | Processus | Preuve |
|---|---|---|
| Visiteur | Rechercher les offres publiées et consulter le détail | HomeController et JobRepository::findPublished |
| Candidat | Se connecter, déposer une candidature puis consulter son suivi | CandidateController::apply et ::applications |
| Recruteur | Publier une offre ou la conserver en brouillon | CompanyController::new |
| Administrateur | Consulter les indicateurs globaux | AdminController::index |

## Diagnostic et hypothèses

- **Le rendu et les entrées Web sont liés, validée.** HomeController::index lit les paramètres Symfony et renvoie du Twig. CandidateController::apply lit le formulaire, valide son jeton CSRF puis redirige vers une page. Un client natif aurait besoin d’un contrat JSON stable.
- **Les règles de candidature doivent être entièrement réécrites, réfutée.** ApplicationManager concentre la vérification de publication et du doublon ainsi que la persistance. Ces règles sont réutilisables derrière un nouveau contrôleur, même si leurs relations Doctrine lient les domaines.
- **Les domaines sont déployables indépendamment, réfutée.** Une seule application Symfony, un seul EntityManager, une seule base. Application relie Candidate et Job directement. La modification d’une relation ou d’un schéma partagé peut donc toucher plusieurs parcours.
- **L’identité est liée à la session Web, validée.** config/packages/security.yaml centralise form_login, les rôles et les chemins protégés. Un client natif demande un mode d’authentification explicite et des autorisations testables.
- **La recherche peut être mise à l’échelle indépendamment aujourd’hui, réfutée.** Le déploiement courant réplique aussi les espaces recruteur et candidat. Les incidents sur la base et les versions de code partagent le même périmètre. Les affirmations de saturation et d’incident du scénario supposent des mesures complémentaires.

## Architecture et trajectoire

    État actuel
    Navigateur -> contrôleurs Symfony -> services et entités Doctrine -> SQLite
                       |-> Twig et session

    Cible progressive
    Web / mobile / desktop -> API de recrutement -> règles métier -> base partagée
                              |-> identité OIDC
    Puis extraction mesurée du catalogue d’offres et de sa base si la charge le justifie.

1. Cartographier les routes, autorisations et données. Une personne trace les parcours, l’autre les dépendances et le déploiement. Croiser les preuves.
2. Définir des DTO et un contrat OpenAPI pour la lecture des offres puis les candidatures. Ajouter des essais de contrat et préserver l’interface existante.
3. Mesurer la latence de recherche, les taux d’erreur et la fréquence des changements avant de décider d’une extraction. Migrer par fonctionnalité et contrôler les résultats de part et d’autre.
4. Protéger l’accès multi-terminal avec une identité commune et une autorisation au niveau métier. Prévoir une pagination et des déploiements progressifs.

Le monolithe simplifie le déploiement initial et les transactions ACID. Un contrat REST découple les clients. Des services et des données autonomes permettent ensuite une exploitation indépendante quand les bénéfices couvrent le coût réseau et opérationnel.

[Support de présentation](presentation-01.html).
