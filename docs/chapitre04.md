# Eureka et observabilité

1. Démarrer MySQL, Eureka, Candidat, Job, Candidature, Meeting et Notification. Le tableau Eureka sur localhost:8761 et GET /eureka/apps doivent afficher les cinq services.
2. Lancer une seconde instance Meeting en positionnant PORT=8091 avant npm start. Les deux baux sont distincts grâce au port. L’arrêt normal désinscrit l’instance. Un arrêt brutal laisse un bail jusqu’au mécanisme d’expiration du registre.
3. Consulter /actuator/health et /actuator/info chez Candidat et Job. Le premier agrège la disponibilité de la base, le second expose le nom de l’application. L’arrêt temporaire de MySQL dans le projet jobboard-infra permet d’observer DOWN. Relancer le conteneur avant la suite.
4. Consulter /actuator/metrics/jvm.memory.used puis /actuator/metrics/http.server.requests?tag=status:200 après des requêtes.
5. POST /actuator/loggers/com.awd.candidat avec {"configuredLevel":"DEBUG"}, constater l’effet, puis POST avec {"configuredLevel":null} pour restaurer l’héritage.
6. Chez Meeting et Notification, GET /health et /info sont renseignés dans l’annonce Eureka. Ces adresses renseignent l’opérateur. Les baux sont renouvelés par les services.
