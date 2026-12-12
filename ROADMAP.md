# Roadmap

Chaque étape se termine par du code mergé sur `main`, une CI verte et une démo qui tourne.

## Semaine 1 : Fondations ✅ (ce squelette)
- [x] Monorepo Maven multi-modules, Java 25, Spring Boot 4
- [x] ingestion-service → Kafka → catalog-service → PostgreSQL
- [x] Flyway, cache Caffeine, Actuator / Prometheus / Grafana
- [x] Test d'intégration Testcontainers, CI GitHub Actions
- [ ] Premier dashboard Grafana (débit d'ingestion, latence API)

## Semaine 2 : Robustesse Kafka + vrai partenaire
- [ ] `AliExpressDealProvider` via l'API officielle AliExpress Portals (clé d'affiliation)
- [ ] Dead Letter Topic (`deals.detected.DLT`) + `DeadLetterPublishingRecoverer`
- [ ] Contrat Avro + Schema Registry
- [ ] Gestion d'erreurs API en `ProblemDetail` (RFC 9457)
- [ ] SonarCloud dans la CI, couverture JaCoCo

## Semaine 3 : API Gateway + sécurité
- [ ] Spring Cloud Gateway (routage, rate limiting)
- [ ] Spring Security OAuth2 Resource Server (Keycloak en local, Cognito sur AWS)
- [ ] `click-service` : redirection affiliée traquée (`/go/{dealId}`), publication de `deal.clicked`
  → c'est la métrique business clé du modèle affiliation

## Semaine 4 : Front SEO
- [ ] **Next.js** (React avec rendu serveur) : une page par offre et par catégorie, sitemap, données structurées `Product`/`Offer`
  → un React SPA classique est faible en SEO, le rendu serveur est indispensable ici
- [ ] Design soigné (Tailwind), Core Web Vitals au vert

## Semaine 5 : IA
- [ ] Spring AI : catégorisation automatique, titres et descriptions SEO réécrits, détection des fausses promos
- [ ] Recherche sémantique (pgvector)

## Semaine 6 : Déploiement AWS
- [ ] Images Docker (buildpacks ou Jib) → Amazon ECR
- [ ] Infra as Code avec Terraform : VPC, RDS PostgreSQL, cluster EKS (ou ECS Fargate au début)
- [ ] Kafka : Amazon MSK Serverless, ou Kafka dans le cluster pour limiter les coûts
- [ ] Manifests Kubernetes / Helm, HPA, sondes déjà en place
- [ ] Pipeline CD : CI → ECR → déploiement (Argo CD ou GitHub Actions)
- [ ] ⚠️ Budget : EKS et MSK coûtent cher même sans trafic. Configure une alerte AWS Budgets dès le jour 1.

## Plus tard
- Saga / Outbox quand la vente directe arrivera (commandes, paiements Stripe)
- Alertes prix par e-mail (notification-service)
- Tracing distribué OpenTelemetry → Grafana Tempo
