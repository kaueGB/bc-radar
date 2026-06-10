# BC Radar

Event-driven microservices backend that ingests official Brazilian Central Bank (BCB) economic
indicators — SELIC, IPCA, USD/BRL — exposes them through a secured REST API, and triggers
threshold-based alerts. Built with **Java 21 + Spring Boot 3**, secured by a dedicated
**JWT authorization server (RS256 + JWKS)**, and designed for **Azure Container Apps**.

```
                         ┌──────────────────────────────────────────────┐
   clients ──► gateway ──►  indicators-service ──► PostgreSQL + Redis   │
                :8080    │       (resource server, cache-aside)         │
                         │                                              │
   BCB SGS API ──────────►  ingestion-service ──► RabbitMQ / Service Bus│
                         │       (scheduled collectors)      │          │
                         │                                   ▼          │
                         │                            alerts-service    │
                         │                         (resource server)    │
                         │                                              │
                         │  auth-service :8081  ──  issues JWT, JWKS    │
                         └──────────────────────────────────────────────┘
```

## Services

| Service | Port | Role | Key patterns |
|---|---|---|---|
| `gateway` | 8080 | Single entry point, path routing | Spring Cloud Gateway |
| `auth-service` | 8081 | Authorization server: registration, login, JWT issuance | RS256 signing, JWKS discovery, BCrypt |
| `indicators-service` | 8082 | Read API for indicator series | OAuth2 resource server, Redis cache-aside |
| `alerts-service` | 8083 | Threshold alert rules + event consumer | OAuth2 resource server, AMQP listener |
| `ingestion-service` | 8084 | Scheduled BCB SGS collectors | RestClient, scheduled jobs, event publishing |

Each service follows MVC layering: `controller → service → repository → model/dto`,
with `config` and `exception` packages for cross-cutting concerns.

## How authentication works

1. `POST /api/auth/register` — create a user (BCrypt-hashed password).
2. `POST /api/auth/login` — returns an RS256-signed JWT (1h expiry).
3. The auth-service publishes its public key at `/.well-known/jwks.json`.
4. `indicators-service` and `alerts-service` are standard Spring OAuth2 *resource servers*:
   they fetch the JWKS once, cache it, and validate every token **offline** — no shared
   secrets and no network call per request.
5. Swapping this auth-service for Microsoft Entra ID or Keycloak later only requires
   changing the `jwk-set-uri` — by design (see [ADR 0001](docs/adr/0001-jwt-authorization-server.md)).

## Quickstart

Requirements: Docker + Docker Compose.

```bash
docker compose up --build
```

Then:

```bash
# 1. register
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"kaue@example.com","password":"supersecret"}'

# 2. login and capture the token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"kaue@example.com","password":"supersecret"}' | jq -r .accessToken)

# 3. call the secured API
curl -s http://localhost:8080/api/indicators/SELIC/latest \
  -H "Authorization: Bearer $TOKEN"

# 4. create an alert rule
curl -s -X POST http://localhost:8080/api/alerts \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"indicatorCode":"USD_BRL","operator":"GT","threshold":5.80}'
```

The ingestion service runs once on startup and then every 3 hours
(`bcradar.ingestion.cron`), pulling these SGS series:

| Code | SGS series | Description |
|---|---|---|
| `SELIC` | 11 | Daily SELIC rate |
| `IPCA` | 433 | Monthly IPCA inflation |
| `USD_BRL` | 1 | USD/BRL exchange rate |

Swagger UI per service: `http://localhost:8082/swagger-ui.html` (indicators),
`http://localhost:8083/swagger-ui.html` (alerts), `http://localhost:8081/swagger-ui.html` (auth).
RabbitMQ console: `http://localhost:15672` (guest/guest).

## Architecture decisions

Trade-offs are documented as ADRs — the reasoning matters as much as the code:

- [0001 — Dedicated JWT authorization server (RS256 + JWKS)](docs/adr/0001-jwt-authorization-server.md)
- [0002 — Async messaging between ingestion and alerts](docs/adr/0002-async-messaging-for-alerts.md)
- [0003 — Cache-aside with Redis for hot reads](docs/adr/0003-cache-aside-with-redis.md)
- [0004 — Single PostgreSQL instance, schema-per-concern](docs/adr/0004-shared-database-pragmatism.md)

## Roadmap

- [ ] Deploy to Azure Container Apps (Bicep/Terraform IaC)
- [ ] Azure Service Bus profile replacing RabbitMQ in cloud
- [ ] Persistent signing key from Azure Key Vault (currently generated per startup)
- [ ] Refresh tokens + token revocation
- [ ] Rate limiting at the gateway (Redis-backed)
- [ ] Integration tests with Testcontainers
- [ ] Grafana dashboard / Application Insights wiring

## Tech stack

Java 21 · Spring Boot 3.4 · Spring Security (OAuth2 resource server + Nimbus JOSE) ·
Spring Cloud Gateway · Spring Data JPA · PostgreSQL 16 · Redis 7 · RabbitMQ 3 ·
springdoc-openapi · Docker Compose · GitHub Actions
