# Customer-Service — CQRS et Event Sourcing
- 8081: commande POST /api/customers
- 8082: lecture GET /api/customers et GET /api/customers/{id}
- Axon Server localhost:8124, MySQL localhost:3306/customer_db
- Importer pom.xml dans IntelliJ. Compiler avec mvn -DskipTests package.
- Lancer CustomerQueryApplication puis CustomerCommandApplication.
- La projection est asynchrone : un court délai peut séparer POST et GET.
- Le dossier ne contient pas docker-compose.yml ni init.sql : conserver les fichiers existants.
