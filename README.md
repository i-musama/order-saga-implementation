# Order SAGA Implementation

Orchestrated **purchase processing** platform built as a multi-module Spring Boot application.  
Three deployable services coordinate an order workflow through a **Kafka-based SAGA**, with JWT-secured REST APIs, optional GraphQL reads, Redis caching, OpenFeign sync calls, and Resilience4j fault tolerance.

---

## Assignment checklist

| Requirement | Status | Where / notes |
|---|---|---|
| Spring Boot services (order/purchase domain) | Done | `commerce-api`, `warehouse-service`, `payments-service` |
| Spring Boot 3.5+ and Java 21 features | Done | Boot **3.5.0**, Java **21** — records, virtual threads (`spring.threads.virtual.enabled=true`), `@ConfigurationProperties` records |
| Swagger / OpenAPI documentation | Done | http://localhost:8081/swagger-ui.html (`springdoc-openapi`) |
| JWT authentication and authorization | Done | `commerce-api` — `POST /api/v1/auth/login`, role-based access (`CUSTOMER`, `ADMIN`) |
| Request/response logging via AOP | Done | `RequestResponseLoggingAspect` + `SensitiveDataSanitizer` |
| Unit tests — 80% branch / 90% line coverage | **Pending** | JaCoCo plugin scaffolded in root `pom.xml`; tests not added yet |
| Kafka SAGA for order processing | Done | Orchestrated choreography — see [Kafka SAGA flow](#kafka-saga-flow) |
| GraphQL for front-end APIs (optional) | Done | `POST /graphql`, GraphiQL at http://localhost:8081/graphiql |
| gRPC / REST via Feign between services (optional) | Partial | **OpenFeign REST** for sync stock pre-check; gRPC not used |
| REST API design standards | Done | Versioned paths (`/api/v1/...`), validation, consistent `ApiResponse`, `202 Accepted` for async create |
| Concise, clean code | Done | Shared `saga-contracts` module, focused service boundaries |
| Caching (Redis) | Done | `@Cacheable` purchase reads in `commerce-api` |
| Resiliency via Resilience4j (R4J) | Done | Circuit breaker + retry on warehouse gateway and payment gateway simulations |
| Public GitHub repo | **Pending** | https://github.com/i-musama/order-saga-implementation |

---

## Architecture

| Module | Port | Responsibility |
|---|---|---|
| `saga-contracts` | — | Shared Kafka events, enums, DTOs, topic constants |
| `commerce-api` | **8081** | REST + GraphQL, JWT, Swagger, AOP logging, Redis cache, **SagaOrchestrator**, OpenFeign client |
| `warehouse-service` | **8082** | Stock reservation, internal availability API, Resilience4j |
| `payments-service` | **8083** | Payment capture simulation, Resilience4j |

**Sync vs async communication**

- **OpenFeign (REST):** `commerce-api` → `GET /internal/stock/{productId}/available` on `warehouse-service` before starting the saga
- **Kafka (SAGA):** all reserve / pay / confirm steps between services

---

## Kafka SAGA flow

Orchestration lives in `commerce-api` (`SagaOrchestrator`). Each step updates `PurchaseStatus` and `SagaStep` on the purchase record.

### Happy path

```mermaid
sequenceDiagram
    participant Client
    participant Commerce as commerce-api
    participant Warehouse as warehouse-service
    participant Payments as payments-service
    participant Kafka

    Client->>Commerce: POST /api/v1/purchases (JWT)
    Commerce->>Warehouse: Feign GET /internal/stock/{id}/available
    Commerce->>Commerce: Save purchase (PENDING)
    Commerce->>Kafka: stock.reserve.requested
    Kafka->>Warehouse: stock.reserve.requested
    Warehouse->>Warehouse: Reserve stock + R4J external check
    Warehouse->>Kafka: stock.reserved
    Kafka->>Commerce: stock.reserved
    Commerce->>Kafka: payment.process.requested
    Kafka->>Payments: payment.process.requested
    Payments->>Payments: Charge gateway + R4J
    Payments->>Kafka: payment.captured
    Kafka->>Commerce: payment.captured
    Commerce->>Commerce: Mark CONFIRMED
    Commerce->>Kafka: purchase.confirmed
```

### Failure paths

| Trigger | Event | Result |
|---|---|---|
| Insufficient stock or warehouse failure | `stock.rejected` | Purchase → `FAILED`, `purchase.failed` published |
| Payment gateway decline | `payment.declined` | Purchase → `FAILED`, `purchase.failed` published |

### Kafka topics

| Topic | Producer | Consumer(s) | Purpose |
|---|---|---|---|
| `stock.reserve.requested` | commerce-api | warehouse-service | Start stock reservation |
| `stock.reserved` | warehouse-service | commerce-api | Stock OK — trigger payment |
| `stock.rejected` | warehouse-service | commerce-api | Stock failed — fail saga |
| `payment.process.requested` | commerce-api | payments-service | Start payment |
| `payment.captured` | payments-service | commerce-api | Payment OK — confirm purchase |
| `payment.declined` | payments-service | commerce-api | Payment failed — fail saga |
| `purchase.confirmed` | commerce-api | — (audit log) | Terminal success |
| `purchase.failed` | commerce-api | — (audit log) | Terminal failure |

Event payloads are Java **records** in `saga-contracts` (e.g. `StockReserveRequestedEvent`, `PaymentCapturedEvent`).

---

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| **Java** | 21 | `java -version` — JDK 21 required |
| **Maven** | 3.9+ | Build and run Spring Boot apps |
| **Docker Desktop** | Latest | Runs Postgres, Redis, and Kafka locally |
| **curl** (optional) | any | Manual API testing |

Ensure Docker daemon is running before `docker compose up`.

---

## Docker infrastructure

Infrastructure only — Spring Boot apps are started with Maven on the host.

### Images

| Service | Image | Host port |
|---|---|---|
| PostgreSQL | `postgres:16-alpine` | `5432` |
| Redis | `redis:7-alpine` | `6379` |
| Kafka (KRaft) | `apache/kafka:3.9.0` | `9092` |

Start / stop:

```bash
cd ~/projects/order-saga-implementation
docker compose up -d      # start
docker compose down       # stop
docker compose down -v    # stop and wipe volumes (fresh DB/Kafka)
```

### Credentials and connection details

| Component | Host | Port | Database / details | Username | Password |
|---|---|---|---|---|---|
| PostgreSQL (commerce) | `localhost` | `5432` | `commerce_db` | `ordersaga` | `ordersaga` |
| PostgreSQL (warehouse) | `localhost` | `5432` | `warehouse_db` | `ordersaga` | `ordersaga` |
| Redis | `localhost` | `6379` | — | — | — |
| Kafka | `localhost` | `9092` | PLAINTEXT | — | — |

Databases `commerce_db` and `warehouse_db` are created automatically via `docker/init-db.sql` on first Postgres startup.

Application YAML files (`commerce-api`, `warehouse-service`) already point at these values — no extra env files required for local runs.

### Demo API credentials (JWT)

| Username | Password | Role |
|---|---|---|
| `customer` | `customer123` | `CUSTOMER` |
| `admin` | `admin123` | `ADMIN` |

JWT secret and TTL are in `commerce-api/src/main/resources/application.yaml` under `security.jwt` (demo/local use only).

### Seeded catalog (warehouse)

| Product ID | Initial stock |
|---|---|
| `11111111-1111-1111-1111-111111111111` | 100 |
| `22222222-2222-2222-2222-222222222222` | 50 |

---

## Local setup and run

### 1. Start infrastructure

```bash
docker compose up -d
```

Wait until Postgres, Redis, and Kafka are healthy (usually 10–30 seconds on first pull).

### 2. Build the project

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS
mvn -DskipTests install
```

### 3. Start services (three terminals, in order)

```bash
# Terminal 1
cd warehouse-service && mvn spring-boot:run

# Terminal 2
cd payments-service && mvn spring-boot:run

# Terminal 3 (after 8082 and 8083 are up)
cd commerce-api && mvn spring-boot:run
```

Or use the helper script (resets Docker volumes each run):

```bash
chmod +x run-local.sh
./run-local.sh
```

### 4. Verify health

| Check | URL |
|---|---|
| Commerce API | http://localhost:8081/actuator/health |
| Warehouse | http://localhost:8082/actuator/health |
| Swagger UI | http://localhost:8081/swagger-ui.html |
| GraphiQL | http://localhost:8081/graphiql |

---

## Demo API flow

```bash
# 1. Login
curl -s -X POST http://localhost:8081/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"customer","password":"customer123"}'

# 2. Create purchase (replace TOKEN from login response)
curl -s -X POST http://localhost:8081/api/v1/purchases \
  -H "Authorization: Bearer TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "customerId": "33333333-3333-3333-3333-333333333333",
    "items": [{
      "productId": "11111111-1111-1111-1111-111111111111",
      "quantity": 2,
      "unitPrice": 25.50
    }]
  }'

# 3. Poll until status is CONFIRMED or FAILED
curl -s http://localhost:8081/api/v1/purchases/{purchaseId} \
  -H "Authorization: Bearer TOKEN"

# 4. GraphQL read (optional)
curl -s -X POST http://localhost:8081/graphql \
  -H 'Content-Type: application/json' \
  -d '{"query":"{ purchase(id: \"PURCHASE_ID\") { id status currentStep totalAmount } }"}'
```

---

## Testing and coverage (planned)

```bash
mvn verify
```

Target gates (configured in root `pom.xml`): **90% line**, **80% branch** via JaCoCo. Unit tests are the remaining assignment item.

---

## Stop everything

```bash
# Stop Spring Boot apps (Ctrl+C in each terminal), then:
docker compose down
```

Or kill by port:

```bash
for p in 8081 8082 8083; do lsof -ti :$p | xargs kill 2>/dev/null; done
docker compose down
```
