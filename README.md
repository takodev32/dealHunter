# DealHunter

Boutique de bons plans en modèle affiliation. Les promos sont détectées chez les partenaires,
diffusées via Kafka puis exposées par une API qui alimente le front.

## Architecture (v0.1)

```
                 ┌────────────────────┐   deals.detected   ┌────────────────────┐
 Partenaires ──▶ │ ingestion-service  │ ─────── Kafka ───▶ │  catalog-service   │ ──▶ PostgreSQL
 (API affil.)    │ :8082  @Scheduled  │   clé source:id    │ :8081  REST + cache│
                 └────────────────────┘                    └────────────────────┘
                          │                                          │
                          └──────── /actuator/prometheus ────────────┘──▶ Prometheus ──▶ Grafana
```

Principes appliqués dès le départ :
- **Une base par service** : seul `catalog-service` touche à PostgreSQL.
- **Événements idempotents** : upsert sur la clé métier `(source, externalId)`, protégé par une contrainte unique.
- **Ordre garanti par produit** : la clé Kafka `source:externalId` envoie toutes les mises à jour d'un produit dans la même partition.
- **Contrat découplé** : pas d'en-têtes de type Java dans les messages, chaque service a sa copie du contrat.
- **Schéma géré par Flyway**, Hibernate se contente de `validate`.
- **Prêt pour Kubernetes** : sondes liveness et readiness, métriques Prometheus, virtual threads activés.

## Démarrer en local

Prérequis : JDK 25, Maven 3.9+, Docker.

```bash
# 1. Infra
docker compose up -d

# 2. Wrapper Maven (une seule fois)
mvn -N wrapper:wrapper

# 3. Services (deux terminaux)
./mvnw -pl services/catalog-service spring-boot:run
./mvnw -pl services/ingestion-service spring-boot:run

# 4. Vérifier (après environ 10 s)
curl localhost:8081/api/deals/top
curl "localhost:8081/api/deals?category=audio&page=0&size=10"
```

| Outil | URL |
|---|---|
| Kafka UI | http://localhost:8090 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin / admin), datasource `http://prometheus:9090` |

## Tests

```bash
./mvnw verify   # lance le test d'intégration Testcontainers (Kafka + PostgreSQL réels)
```

Voir [ROADMAP.md](ROADMAP.md) pour les étapes suivantes.
