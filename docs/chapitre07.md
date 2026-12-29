# RabbitMQ · Nouvelle offre disponible

1. Démarrer RabbitMQ, Eureka, Candidat et Job.
2. POST /api/jobs via Swagger avec {"name":"Développeur Java","description":"Microservices Java","available":true,"date":"2026-09-28","categoryId":1}.
3. Vérifier le 201, la publication dans Job et la réception dans le journal Candidat. La file durable jobQueue utilise l’échange par défaut.
4. Arrêter Candidat et créer une autre offre disponible. Observer le compteur Ready dans RabbitMQ. Redémarrer Candidat et contrôler la réception puis le retour à zéro.
5. Arrêter RabbitMQ, créer une offre et constater que la création réussit. Au retour du courtier, Job retente la publication à partir de sa boîte d’envoi SQL.

Job enregistre l’offre et son message dans la même transaction. Le message reste dans job_outbox jusqu’à confirmation et routage par RabbitMQ. La livraison est au moins une fois. Une interruption entre confirmation et suppression SQL peut produire un doublon. Le consommateur de démonstration journalise les messages sans modifier les profils.
