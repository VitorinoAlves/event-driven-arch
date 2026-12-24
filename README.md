# arq-eventos

An educational repository built to study **Hexagonal Architecture (Ports & Adapters)**, **Event-Driven Architecture (EDA)** with Apache Kafka, and **how to measure performance** in asynchronous, distributed systems.

The project implements a simplified order processing workflow split into two Spring Boot microservices communicating asynchronously through Kafka, using polyglot persistence (PostgreSQL and MongoDB), along with a k6 + SQL harness to measure both **synchronous API latency** and **end-to-end event processing latency**.

---

## Learning Goals

1. **Hexagonal Architecture**: Keep domain models and business rules independent from frameworks (Spring, JPA, MongoDB, Kafka) by organizing code around `domain`, `application`, and `infrastructure` layers with explicit input/output ports.
2. **Event-Driven Architecture**: Coordinate cross-service workflows asynchronously via Kafka topics, post-commit domain event publishing, idempotent consumers, atomic state transitions, and dead-letter queues (DLT).
3. **Performance Measurement for EDA**: Distinguish between synchronous request latency (measured by k6) and asynchronous end-to-end workflow latency (measured via database timestamps correlated by a run prefix), while inspecting bottlenecks such as stock contention and consumer lag.

---

## System Architecture

```mermaid
flowchart LR
    Client["Client / k6"] -->|"HTTP REST (8081)"| Pedido["pedido-service"]
    Pedido -->|"JPA"| PG[("PostgreSQL (5432)")]
    Pedido -->|"Publish: created.order.topic.v1"| Kafka[["Apache Kafka (9092)"]]
    Kafka -->|"Consume"| Credit["credit-service (8082)"]
    Credit -->|"MongoDB"| Mongo[("MongoDB (27017)")]
    Credit -->|"Publish: credit.order.result.topic.v1"| Kafka
    Kafka -->|"Consume (DLT on failure)"| Pedido
    KafkaUI["Kafka UI (8080)"] -.->|"Monitor"| Kafka
```

### Services

| Service | Port | Responsibility | Persistence |
| --- | --- | --- | --- |
| `pedido-service` | `8081` | Manages products, orders, stock reservations, and final order status transitions. | PostgreSQL (`app_db`) via Spring Data JPA |
| `credit-service` | `8082` | Evaluates order credit (`totalPrice <= 1000.00` approved, otherwise rejected) and publishes the decision. | MongoDB (`app_db`, collection `credit_results`) |

### Local Infrastructure (`docker-compose.yml`)

| Container | Image | Port | Notes |
| --- | --- | --- | --- |
| `postgres` | `postgres:16-alpine` | `5432` | DB `app_db`, user `admin`, password `adminpassword` |
| `mongodb` | `mongo:7.0` | `27017` | DB `app_db`, root user `admin`, password `adminpassword` |
| `kafka` | `apache/kafka:3.7.0` | `9092` | Single-node KRaft broker (`29092` internal, `9092` external) |
| `kafka-ui` | `provectuslabs/kafka-ui:latest` | `8080` | Web UI for inspecting topics, messages, and consumer groups |

---

## Event-Driven Flow

```mermaid
sequenceDiagram
    participant C as Client / k6
    participant P as pedido-service
    participant PG as PostgreSQL
    participant K as Kafka
    participant CR as credit-service
    participant M as MongoDB

    C->>P: POST /orders
    P->>PG: Atomically decrement stock & save order (WAITING_FOR_PAYMENT)
    P-->>C: 201 Created (Location + OrderResponse)
    Note over P,K: Published AFTER_COMMIT via @TransactionalEventListener
    P->>K: created.order.topic.v1
    K->>CR: OrderCreatedEventDto (id, client, totalPrice)
    CR->>M: Check idempotency & save CreditResult
    CR->>K: credit.order.result.topic.v1
    K->>P: CreditResultEventDto (orderId, creditApproved)
    alt Credit Approved (<= 1000.00)
        P->>PG: Conditional update: WAITING_FOR_PAYMENT -> PAID
    else Credit Rejected (> 1000.00)
        P->>PG: Conditional update: WAITING_FOR_PAYMENT -> CANCELLED
        P->>PG: Replenish product stock
    end
```

### Kafka Topics

| Topic | Producer | Consumer Group | Payload |
| --- | --- | --- | --- |
| `created.order.topic.v1` | `pedido-service` | `credit-service-group` | `{ "id": "<uuid>", "client": "...", "totalPrice": 123.45 }` |
| `credit.order.result.topic.v1` | `credit-service` | `order-service-group` | `{ "orderId": "<uuid>", "client": "...", "totalPrice": 123.45, "creditApproved": true }` |
| `credit.order.result.topic.v1.DLT` | `pedido-service` (error handler) | — | Dead-letter topic after retry exhaustion or non-retryable exceptions |

> **Retry & DLT policy (`pedido-service`)**: Uses `ExponentialBackOff` (`1000ms` initial, `2.0x` multiplier, max `3` attempts). `OrderNotFoundException`, `InvalidOrderStateException`, and `IllegalArgumentException` bypass retries and go straight to `credit.order.result.topic.v1.DLT`.

---

## Hexagonal Architecture Structure

Both services follow the same ports-and-adapters package layout:

```text
<service>/src/main/java/com/example/<service>/
├── domain/
│   ├── model/                 # Pure domain entities and value objects (Order, Product, CreditResult)
│   ├── exceptions/            # Domain-specific exceptions (pedido-service)
│   └── ports/
│       ├── in/                # Use case interfaces & command records (driving ports)
│       └── out/               # Repository & event publisher interfaces (driven ports)
├── application/               # Use case implementations (no Spring annotations)
└── infrastructure/
    ├── adapters/
    │   ├── in/                # REST controllers, Kafka consumers, DTOs, mappers
    │   └── out/               # JPA/MongoDB adapters & entities, Kafka publishers
    └── configuration/         # Bean wiring, Kafka configs, transactional decorator
```

### Notable Design Patterns

- **Framework-free core**: `OrderServiceImpl`, `ProductServiceImpl`, and `OrderEventListenerImpl` have no Spring annotations; they are wired explicitly in `BeanConfiguration`.
- **Transactional decorator**: `TransactionalOrderService` wraps `OrderServiceImpl` in `infrastructure/configuration` so `@Transactional` stays outside the application and domain layers.
- **Post-commit event publishing**: `OrderRequestProvider` publishes an internal Spring event that `OrderCreatedKafkaListener` forwards to Kafka only during `TransactionPhase.AFTER_COMMIT`, avoiding phantom events if the DB transaction rolls back.
- **Race-condition safety**:
  - Atomic stock updates (`WHERE id = :id AND amount >= :amount`) prevent overselling under concurrent requests.
  - Conditional status updates (`WHERE id = :id AND order_status = :expectedStatus`) prevent invalid concurrent transitions.
  - Optimistic locking `@Version` columns are present on both `orders` and `product`.
- **Idempotent consumers**: `credit-service` skips orders already persisted in MongoDB; `pedido-service` treats repeated transitions to `PAID` or `CANCELLED` as no-ops.

---

## Tech Stack

- **Java 17** & **Gradle** (wrapper included in each service)
- **Spring Boot 4.2.0** (WebMVC, Data JPA, Data MongoDB, Kafka, Validation)
- **PostgreSQL 16**, **MongoDB 7.0**, **Apache Kafka 3.7.0 (KRaft)**
- **Lombok**
- **k6** (via Docker) for HTTP load/smoke testing

---

## Repository Layout

```text
arq-eventos/
├── docker-compose.yml         # PostgreSQL, MongoDB, Kafka (KRaft), Kafka UI
├── data-base.sql              # Reference DDL for orders and order_item tables
├── testRequests.txt           # Sample curl requests for happy path and error cases
├── pedido-service/            # Order & product microservice (port 8081)
├── credit-service/            # Credit analysis microservice (port 8082)
└── performance-testing/
    ├── seed-products.sql      # Seeds/replenishes 50 deterministic test products
    ├── script.js              # k6 smoke test script for POST /orders
    ├── run-smoke-test.ps1     # PowerShell runner (seeds DB + runs k6 in Docker)
    └── extract_e2e_latency.sql # Computes end-to-end latency percentiles from PostgreSQL
```

---

## Getting Started

### Prerequisites

- Docker & Docker Compose
- Java 17 (if running services locally via Gradle)

### 1. Start the Infrastructure

```bash
docker compose up -d
```

You can inspect Kafka topics and consumer groups at `http://localhost:8080`.

### 2. Run the Microservices

Start each service in its own terminal:

```bash
# Terminal 1 - pedido-service (port 8081)
cd pedido-service
./gradlew bootRun   # On Windows PowerShell: .\gradlew.bat bootRun
```

```bash
# Terminal 2 - credit-service (port 8082)
cd credit-service
./gradlew bootRun   # On Windows PowerShell: .\gradlew.bat bootRun
```

`pedido-service` uses `spring.jpa.hibernate.ddl-auto=update`, so Hibernate will automatically create/update the PostgreSQL tables on startup. `data-base.sql` is also kept in the root as a reference DDL for `orders` and `order_item`.

### 3. Run the Tests

```bash
cd pedido-service && ./gradlew test
cd credit-service && ./gradlew test
```

> On Windows PowerShell, run `.\gradlew.bat test` inside each service directory.

---

## HTTP API (`pedido-service`)

Base URL: `http://localhost:8081`

| Method & Path | Success Status | Description |
| --- | --- | --- |
| `POST /products` | `201 Created` | Creates a product (`Location` header + `ProductResponse`). |
| `GET /products/{id}` | `200 OK` | Fetches a product by UUID. |
| `POST /orders` | `201 Created` | Creates an order in `WAITING_FOR_PAYMENT`, decrements stock, and triggers async credit analysis. |
| `GET /orders/{id}` | `200 OK` | Fetches an order by UUID (check `orderStatus` for async outcome: `PAID` or `CANCELLED`). |
| `POST /orders/{id}/cancel` | `204 No Content` | Cancels a `WAITING_FOR_PAYMENT` order and replenishes product stock. |

Errors are returned as RFC 9457 `ProblemDetail` responses via `GlobalExceptionHandler`:
- `400 Bad Request` — Validation errors, invalid product data, or malformed UUID path parameters.
- `404 Not Found` — Product or order not found.
- `409 Conflict` — Invalid order state transition.
- `422 Unprocessable Content` — Insufficient stock.

See [testRequests.txt](testRequests.txt) for ready-to-use `curl` examples covering happy paths and error cases.

---

## Measuring Performance

In an **event-driven architecture**, HTTP response time only tells half the story:

1. **Synchronous ingestion latency** (`k6`): Time for `POST /orders` to validate input, atomically update stock, persist the order, commit the transaction, and return `201 Created`.
2. **Asynchronous end-to-end (E2E) latency** (SQL): Time from when the order is created in PostgreSQL (`created_at`) until the credit evaluation round-trip finishes and updates the order to `PAID` or `CANCELLED` (`updated_at`).

### Step 1: Run the Smoke Test

Using PowerShell (requires Docker and running services):

```powershell
.\performance-testing\run-smoke-test.ps1
```

This script:
1. Executes [performance-testing/seed-products.sql](performance-testing/seed-products.sql) against PostgreSQL to create/replenish 50 deterministic products (`00000000-0000-4000-8000-000000000001` through `00000000-0000-4000-8000-000000000050`, each with stock `100000`).
2. Runs [performance-testing/script.js](performance-testing/script.js) in `grafana/k6` with `2` virtual users and `10` total iterations, asserting:
   - `http_req_failed`: `rate==0`
   - `http_req_duration`: `p(95)<1000`
3. Tags every request's `client` field with a unique `RUN_PREFIX` (e.g. `smoke-20261224-160000-vu1-iter0`) so you can isolate the run in PostgreSQL.

Optional parameters for `run-smoke-test.ps1`:

```powershell
.\performance-testing\run-smoke-test.ps1 `
  -BaseUrl "http://localhost:8081" `
  -RunPrefix "smoke-custom" `
  -PostgresContainer "postgres" `
  -PostgresUser "admin" `
  -PostgresDb "app_db"
```

### Step 2: Extract End-to-End Latency Metrics

Update the `WHERE client LIKE '...'` filter in [performance-testing/extract_e2e_latency.sql](performance-testing/extract_e2e_latency.sql) with the `RUN_PREFIX` printed by the script, then run it against PostgreSQL:

```bash
docker exec -i postgres psql -U admin -d app_db < performance-testing/extract_e2e_latency.sql
```

The query returns:
- `total_orders`, `paid_orders`, `cancelled_orders`, and `still_pending` (useful to confirm all events drained)
- `p50_ms`, `p95_ms`, `p99_ms`, and `max_ms` computed from `updated_at - created_at`

### Measurement Caveats & Next Experiments

- **`updated_at - created_at` is an approximation**: It works when an order transitions once from `WAITING_FOR_PAYMENT` to `PAID`/`CANCELLED`, but any manual update (e.g. cancelling via HTTP) will overwrite `updated_at`. For more accurate metrics, store dedicated lifecycle timestamps or propagate distributed tracing headers (e.g., OpenTelemetry).
- **Single-partition topics & consumer concurrency**: Both Kafka topics default to `1` partition, which caps consumer parallelism to 1 thread per consumer group. Increasing partitions and concurrency is a great experiment to compare throughput and tail latency.
- **SQL logging overhead**: `pedido-service` currently has `spring.jpa.show-sql=true` and `hibernate.format_sql=true`, which is helpful for learning but significantly impacts throughput during real load tests.
- **Outbox vs. `AFTER_COMMIT`**: `OrderCreatedKafkaListener` avoids publishing rolled-back transactions, but a crash between DB commit and Kafka send can still lose an event. Implementing the Transactional Outbox pattern is a natural follow-up study.

