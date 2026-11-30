# Examen SD — Gestion distribuée des commandes

<p align="center"><img src="docs/images/enset.png" width="260" alt="ENSET Mohammedia — UH2C"></p>

**Wijdane AARROUB · Master Systèmes Distribués et Intelligence Artificielle · ENSET Mohammedia · 2026/2027**

Projet d'examen de systèmes distribués : gestion des clients, des catégories, des produits et des commandes dans une architecture événementielle fondée sur CQRS et Event Sourcing. Le déploiement final utilise Docker Compose, Keycloak et une interface React sécurisée.

Dépôt : [Examen-SD](https://github.com/wijdane-ARB/Examen-SD) · Version d'application validée : [`v1.1.0`](https://github.com/wijdane-ARB/Examen-SD/tree/v1.1.0) · commit `062f01c` (avant ajout de cette documentation).

## Résultat final

![Tableau de bord final sur localhost:3000](docs/images/dashboard-final.png)

| Indicateur observé | Résultat |
|---|---:|
| Clients | 1 |
| Produits | 1 |
| Commandes | 3 |
| Total des commandes | 28 500 MAD |
| Dernière fenêtre Kafka (5 secondes) | 1 commande, 7 500 MAD |
| Services Docker démarrés | 15 |
| Applications enregistrées dans Eureka | 9 |
| Applications métier connectées à Axon | 6 |

Les valeurs proviennent des tests du 30 novembre 2026, et non de données statiques de démonstration intégrées au frontend.

## 1. Architecture technique

![Architecture technique](docs/images/architecture.png)

Les requêtes REST passent par le Gateway. Les opérations d'écriture sont routées vers les services Command, et les lectures vers les services Query. Axon Server conserve les événements ; les projections JPA alimentent trois bases MySQL. `OrderKafkaPublisher` publie les créations de commandes dans Kafka. Le microservice Analytics agrège leur nombre et leur montant par fenêtres de cinq secondes.

| Composant | Port | Responsabilité |
|---|---:|---|
| Customer Command / Query | 8081 / 8082 | Clients |
| Inventory Command / Query | 8083 / 8084 | Catégories et produits |
| Order Command / Query | 8085 / 8086 | Commandes et statuts |
| Analytics | 8087 | Kafka Streams et REST |
| Discovery | 8761 | Registre Eureka |
| Config | 8889 | Configuration native centralisée |
| Gateway | 8888 | Routage, CORS et JWT |
| Axon Server | 8024 / 8124 | Interface et gRPC |
| MySQL | 3306 | Projections de lecture |
| Kafka | 9092 / 29092 | Broker hôte / réseau Docker |
| Keycloak | 8180 | OIDC, PKCE, JWT (8080 interne) |
| React / Nginx | 3000 | Interface conteneurisée (5173 en développement) |

Les ports métier 8081–8087 sont internes au réseau Docker dans le déploiement final. Le module `common-service` est une bibliothèque partagée, pas un conteneur.

## 2. Diagramme de classes

![Diagramme de classes du domaine](docs/images/classes.png)

Les liens entre services sont des identifiants, pas des relations JPA inter-bases. La composition Order–OrderItem correspond à une collection embarquée. Les cardinalités représentent le modèle métier souhaité ; l'existence d'un client ou d'un produit référencé n'est pas systématiquement contrôlée entre services.

## 3. Stack technique

Java 21 · Maven · Spring Boot 3.4.8 · Spring Cloud · Axon Framework 4.11.3 · Axon Server 2024.2.4 · MySQL 8.4 · Apache Kafka 3.9.1 et Kafka Streams · React/Vite 6.3.5 · Keycloak 26.8.2 · Nginx · Docker Compose.

## 4. Organisation du dépôt

```text
Examen-SD/
├── common-service/
├── customer-command-service/  customer-query-service/
├── inventory-command-service/ inventory-query-service/
├── order-command-service/     order-query-service/
├── discovery-service/         config-service/
├── gateway-service/           analytics-service/
├── frontend/                  # React, Vite, Nginx
├── keycloak/                  # Realm examen-sd
├── docs/images/               # Captures et diagrammes
├── docs/rapport.tex           # Rapport LaTeX
├── pom.xml
├── init.sql
├── docker-compose.yml         # Infrastructure initiale
├── docker-compose.keycloak.yml
├── docker-compose.full.yml    # Déploiement complet
└── .env.example
```

## 5. Installation et lancement

Prérequis : JDK 21, Maven 3.9+, Node.js/npm, Docker Desktop avec Docker Compose. Depuis PowerShell :

```powershell
git clone https://github.com/wijdane-ARB/Examen-SD.git
cd Examen-SD
Copy-Item .env.example .env
notepad .env
```

Renseigner `KEYCLOAK_ADMIN_PASSWORD` et `EXAM_USER_PASSWORD` avec des valeurs locales. Ne jamais versionner `.env`. Les identifiants MySQL de démonstration sont définis dans les configurations du projet ; ils doivent être remplacés pour un usage réel. Les variables Keycloak sont utilisées à l'import initial et ne changent pas les comptes existants.

```powershell
mvn package -DskipTests
cd frontend
npm ci
npm run build
cd ..
docker compose -p examen-sd -f docker-compose.full.yml config --quiet
docker compose -p examen-sd -f docker-compose.full.yml build
docker compose -p examen-sd -f docker-compose.full.yml up -d
docker compose -p examen-sd -f docker-compose.full.yml ps -a
```

Arrêter les applications locales IntelliJ/Vite avant `up -d` pour éviter les conflits de ports. Les Dockerfiles utilisent les JAR Maven et le dossier `frontend/dist` déjà construits. Selon la politique npm, vérifier et autoriser le script d'installation d'esbuild si nécessaire. Ne pas lancer `npm audit fix --force` sans examiner les mises à jour proposées.

| Interface | Adresse locale |
|---|---|
| Application | http://localhost:3000 |
| Eureka | http://localhost:8761 |
| Axon Server | http://localhost:8024 |
| Keycloak | http://localhost:8180 |
| Gateway | http://localhost:8888 |
| Config Server | http://localhost:8889 |

Connexion avec `exam-user` et le mot de passe défini lors de l'import du realm. Pour arrêter sans supprimer les volumes :

```powershell
docker compose -p examen-sd -f docker-compose.full.yml stop
```

Ne pas utiliser `down -v` si les données doivent être conservées. Les volumes Axon, MySQL, Keycloak et l'état Kafka Streams sont réutilisés avec le même nom de projet Compose. La procédure a été testée sur l'environnement existant ; un démarrage à froid sur un autre poste n'a pas été validé.

## 6. API et règles métier

Les API ci-dessous sont accessibles via `http://localhost:8888` avec un jeton Bearer valide. L'interface React gère l'authentification et le renouvellement du jeton.

| Méthode | Route | Action |
|---|---|---|
| POST / GET | `/api/customers` | Créer / lister les clients |
| POST / GET | `/api/categories` | Créer / lister les catégories |
| POST / GET | `/api/products` | Créer / lister les produits |
| POST / GET | `/api/orders` | Créer / lister les commandes |
| GET | `/api/orders/{id}` | Consulter une commande |
| PATCH | `/api/orders/{id}/status` | Modifier le statut |
| GET | `/api/analytics` | Fenêtres d'agrégation |

États produit : `DISPONIBLE`, `RUPTURE`, `PRODUCTION`, `ABANDON`.

Cycle commande : `CREE → ACTIVE → EN_PREPARATION → EXPEDIE → LIVRE`. Abandon autorisé depuis `CREE` ou `ACTIVE`.

Montant d'une commande : somme de `quantity × unitPrice × (1 − discount)`. Une remise de 10 % est transmise sous la forme `0.10`.

## 7. Validation fonctionnelle (questions 3 à 9)

### Infrastructure et services métier

![Infrastructure initiale](docs/images/infra.png)

![Création et lecture d'un client](docs/images/customer.png)

![Produit et catégorie](docs/images/produit.png)

![Liste des catégories](docs/images/categorie.png)

![Commande activée, montant 13 500 MAD](docs/images/commande-active.png)

### Gateway, Eureka et Axon

![Routage des API via le Gateway](docs/images/gateway.png)

![Eureka dans Docker](docs/images/eureka-docker.png)

![Six applications reliées à Axon Server](docs/images/axon-final.png)

### Kafka Streams

`OrderCreatedEvent` → `OrderKafkaPublisher` → `orders-created` → regroupement global et fenêtre fixe de 5 s sans délai de grâce → `orders-analytics` et `/api/analytics`.

![Topics Kafka](docs/images/kafka-topics.png)

![Réponse analytics via le Gateway](docs/images/analytics-api.png)

## 8. Sécurité (question 10)

Realm `examen-sd`, client public `react-client`, Authorization Code avec PKCE S256. Les origines locales 5173 et 3000 sont autorisées. Les services API valident les JWT et utilisent les clés publiques de Keycloak. Le Gateway transmet le jeton aux services métier.

![Client OIDC](docs/images/keycloak-client.png)

![PKCE S256 obligatoire](docs/images/keycloak-pkce.png)

![401 sans jeton sur Gateway et Customer Query en mode local](docs/images/jwt-401.png)

![Page de connexion applicative](docs/images/keycloak-login.png)

## 9. Déploiement Docker (question 11)

![Construction des 11 images](docs/images/docker-build.png)

![15 conteneurs actifs](docs/images/docker-ps.png)

![Consommation des ressources](docs/images/docker-stats.png)

Le relevé `docker stats` inclut aussi trois conteneurs d'un autre projet `taskmanager`, qui ne font pas partie de cette architecture.

### Validation de bout en bout

![Création de la troisième commande dans Docker](docs/images/commandes-final.png)

![Trois commandes et analytics temps réel](docs/images/dashboard-final.png)

### Incidents résolus

- Conflit Guava apporté par Eureka : gestion de version `33.3.1-jre` dans le POM parent, puis rechargement Maven.
- Axon Server `AXONIQ-0001` : identité persistante `localhost` restaurée (`AXONIQ_AXONSERVER_NAME` et `AXONIQ_AXONSERVER_INTERNAL_HOSTNAME`), hostname client `axonserver` conservé. Les volumes ont été préservés.
- HTTP 403 depuis React/Nginx : configuration CORS explicite pour `localhost:3000` et `localhost:5173`, reconstruction/recréation du Gateway et redémarrage Nginx. Le prévol retourne 200 et le POST suivant aboutit.

## 10. Limites et perspectives

- La vue REST des fenêtres analytics est en mémoire (100 fenêtres au maximum) ; après redémarrage, elle peut être vide jusqu'à la réception de nouveaux événements. La déduplication et la livraison exactement une fois ne sont pas garanties.
- Pas de réservation/décrément automatique du stock ni de validation systématique des références entre services.
- Keycloak en mode développement, HTTP local ; TLS et contrôle d'accès Axon désactivés. Pas d'autorisation métier fine par rôle ni de configuration de production. Les anciens identifiants de démonstration peuvent rester dans l'historique Git.
- Une vulnérabilité npm de sévérité élevée signalée à l'installation reste à analyser. Le build a été exécuté avec `-DskipTests` ; les preuves sont des tests manuels, pas une suite automatisée exhaustive.
- Déploiement observé sur un hôte unique ; aucune validation de haute disponibilité ou de charge soutenue.

## 11. Rapport

Le compte rendu suit les onze questions du sujet. Pour le compiler depuis le dépôt :

```powershell
cd docs
pdflatex -interaction=nonstopmode -halt-on-error rapport.tex
pdflatex -interaction=nonstopmode -halt-on-error rapport.tex
```

Les sources Graphviz (`docs/architecture.dot`, `docs/classes.dot`) et leurs rendus sont inclus. Toutes les captures de validation sont issues de l'exécution du projet, à l'exception des diagrammes reconstruits pour documenter l'architecture.
