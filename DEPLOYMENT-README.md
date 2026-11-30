# Déploiement Docker complet (question 11)

Depuis la racine du projet, conserver `.env` (non versionné), `init.sql` et le realm Keycloak. Les identifiants MySQL sont ceux de la base de démonstration déjà initialisée. Ne pas utiliser en production.

1. `mvn package -DskipTests` (Java 21)
2. Dans `frontend`, `npm run build`, puis revenir à la racine.
3. `docker compose -p examen-sd -f docker-compose.full.yml config --quiet`
4. `docker compose -p examen-sd -f docker-compose.full.yml build`
5. Arrêter les dix applications IntelliJ et Vite, mais conserver Docker Desktop et les volumes.
6. `docker compose -p examen-sd -f docker-compose.full.yml up -d`
7. `docker compose -p examen-sd -f docker-compose.full.yml ps`
8. Ouvrir http://localhost:3000, se connecter à Keycloak (http://localhost:8180), vérifier les données et créer une commande. Eureka : http://localhost:8761.

Le navigateur utilise l'issuer public `http://localhost:8180/realms/examen-sd`; les services valident les clés via `http://keycloak:8080/.../certs`. Kafka interne : `kafka:29092`; Axon : `axonserver:8124`. Les services métier ne sont pas publiés sur l'hôte. Les volumes existants sont conservés avec le même nom de projet Compose. Ne jamais utiliser `down -v` pour conserver les données. La vue REST analytics reste en mémoire et peut être vide après redémarrage.

Déploiement proposé, non exécuté dans l'environnement de génération. Le changement du hostname Axon peut nécessiter une vérification du routage gRPC et de ses logs. Pour revenir au mode IntelliJ, arrêter uniquement les services applicatifs Docker puis relancer le Compose d'infrastructure d'origine et les applications locales.
