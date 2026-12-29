# API Gateway

Le catalogue recherche les offres ouvertes via la passerelle. Le sélecteur de Swagger réunit les cinq contrats OpenAPI. Les appels partent du port 8085.

| Route | Destination |
|---|---|
| /mic1/** ou /candidat/** | candidat (8081), avec réécriture de l’alias /candidat |
| /api/jobs/** et /api/categories/** | job (8082) |
| /api/meetings/** | meeting (8083) |
| /api/notifications/** | notification (8084) |
| /mic3/** | candidature (8086) |

ROUTING_MODE=static utilise les URL configurées et EUREKA_ENABLED=false permet de tester ce mode sans serveur Eureka. Le mode par défaut discovery utilise lb:// et choisit une instance du registre. Une route connue sans instance répond 503. Un chemin hors des routes répond 404. [Collection Postman](jobboard.postman_collection.json).

## Définition déclarative et équilibrage

Le profil Spring static-yaml active l’exemple déclaratif Candidat avec ses routes métier et Swagger. Le mode Java garde les cinq routes avec ROUTING_MODE=static ou ROUTING_MODE=discovery.

Avec deux processus Candidat sur 8081 et 8091, activer LOGGING_LEVEL_COM_AWD_GATEWAY_ROUTETRACE=DEBUG sur la passerelle et répéter GET /mic1/candidates. Round robin alterne les deux instances. JOBBOARD_CANDIDATE_BALANCER=random sélectionne aléatoirement l’instance du seul service Candidat. Plusieurs requêtes consécutives peuvent alors atteindre le même port. Les autres services conservent l’équilibrage par défaut.

[Capture du portail Swagger unifié, pile Docker du chapitre 09](swagger-05.png).
