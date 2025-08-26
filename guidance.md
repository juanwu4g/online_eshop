## Security & JWT (Clarified)

**Spring Security wiring**
- A shared module (e.g., `/shared/security`) provides JWT utilities and a `OncePerRequestFilter`-based `JwtAuthFilter`.
- Each service registers the filter to protect non-public routes; public paths include `/auth/**`, `/swagger-ui/**`, and `/v3/api-docs/**`.
- The filter extracts `Authorization: Bearer <token>`, validates using the shared secret `JWT_SECRET`, and populates the `SecurityContext` (e.g., `ROLE_USER`).

**JWT issuing & validation**
- **Issuer**: `account-service` on `POST /api/v1/auth/login` issues HS256 JWTs with standard claims: `sub` (userId), `email`, `roles`, `iat`, `exp`.
- **Consumers**: `item-service`, `order-service`, and `payment-service` validate the same token using the **same** `JWT_SECRET`.
- **Response model (login)**: `{ "accessToken": "...", "tokenType": "Bearer", "expiresIn": <seconds> }`.
- **Configuration**: Set `JWT_SECRET` as an environment variable **in all services** (not just `account-service`).

**Access policy**
- Public: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, and API docs (`/swagger-ui/**`, `/v3/api-docs/**`).
- Protected: All other endpoints across services require a valid `Bearer` token.

# Online E‑Shop — Minimal Microservices Design

> **Purpose**: Provide a compact, step‑by‑step build plan for an educational microservices project that showcases Spring Boot, Spring Security (JWT), Spring Cloud OpenFeign, Kafka, Swagger, JPA, MongoDB, Cassandra, and PostgreSQL. Complexity is intentionally reduced while keeping the architecture realistic.

---

## 0) High‑Level Architecture

**Services**

* **Account Service** — user registration/login, JWT issuance & validation helper endpoints. (RDBMS: **PostgreSQL**)
* **Item Service** — item catalog (flexible metadata) + inventory. (NoSQL: **MongoDB**)
* **Order Service** — order lifecycle + consuming payment events. (Wide‑column: **Cassandra**)
* **Payment Service** — idempotent payment submission/refund + publishing payment results. (RDBMS: **PostgreSQL**)

**Sync calls (OpenFeign)**

* Order → Item (price + availability check)
* Order → Payment (submit payment request, returns 202; final status via Kafka)

**Async events (Kafka: keep it simple)**

* Topic `payments.events` (produced by Payment; consumed by Order)
* Topic `orders.events` (produced by Order; consumed by Item)

**Security**

* JWT (HS256 for simplicity). Account issues tokens; other services verify via shared secret.

**Observability**

* Spring Boot Actuator, basic logs.

**Docs**

* Swagger/OpenAPI per service at `/swagger-ui.html`.

---

## 1) Repository & Folder Layout

Monorepo for easier demo and one‑click run:


<!-- docker compose snippet removed by guidance updater -->


---

## 2) Step‑by‑Step Build Plan

1. **Bootstrap projects** (Spring Initializr):

   * Dependencies per service (core set): Web, Validation, Lombok, Actuator, Swagger (springdoc), Security (only Account strictly needs it), OpenFeign (Order), JPA (Account/Payment), PostgreSQL Driver (Account/Payment), MongoDB (Item), Cassandra (Order), Kafka.
2. **Create shared security lib**

   * `shared/security`: JWT utility and `OncePerRequestFilter` for token parsing.
   * Each service defines its own DTOs for service autonomy and independent evolution.
3. **Infrastructure via Docker Compose**

   * Zookeeper + Kafka, PostgreSQL (x2 dbs or single with 2 schemas), MongoDB, Cassandra.
   * Expose service ports and healthchecks.
4. **Account Service**

   * Entities, repositories, controllers for register/login and user profile.
   * BCrypt password hashing; JWT issuance on login.
5. **Item Service**

   * MongoDB collections for items and inventory; CRUD for items; simple stock decrement.
6. **Order Service**

   * Cassandra schema; create/cancel/update; use Feign to check item availability; call Payment to submit payment; consume `payments.events` to update status; publish `orders.events` when PAID.
7. **Payment Service**

   * Idempotent `SubmitPayment`; simulate gateway; publish success/failure to `payments.events`; refund path publishes REFUNDED.
8. **Security integration**

   * Add JWT auth filter to each service except public auth endpoints; role `USER` is enough.
9. **Docs**

   * Swagger annotations and OpenAPI per service.
10. **One‑click run**

* `mvn -q -DskipTests package` then `docker compose up -d`.

---

## 3) Technology Choices

* **Relational**: PostgreSQL 16 (Account, Payment)
* **Document**: MongoDB 6 (Item)
* **Wide‑column**: Cassandra 4 (Order)
* **Messaging**: Kafka (1 broker, 1 partition per topic for simplicity)
* **Security**: JWT HS256, secret via env var
* **Sync client**: Spring Cloud OpenFeign (Order → Item, Order → Payment)

---

## 4) Data Models (Minimal)

### 4.1 Account (PostgreSQL)

**Table `users`**

* `id` UUID PK
* `email` VARCHAR(255) UNIQUE
* `password_hash` VARCHAR(60)
* `full_name` VARCHAR(255)
* `shipping_address` JSONB (simplify)
* `billing_address` JSONB
* `created_at` TIMESTAMP

### 4.2 Item (MongoDB)

**Collection `items`**

```json
{
  "_id": "<ObjectId>",
  "name": "Apple Watch SE",
  "upc": "123456789012",
  "price": 249.99,
  "images": ["https://..."],
  "specs": {"color": "Midnight", "size": "40mm"},
  "stock": 25,
  "version": 1
}
```

### 4.3 Order (Cassandra)

**Keyspace**: `orders_ks`

**Table `orders_by_id`** (single table for demo)

```
PRIMARY KEY (order_id)
- order_id UUID
- user_id  UUID
- item_id  STRING
- qty      INT
- unit_price DECIMAL
- status   TEXT   // CREATED, PAID, CANCELLED, PAYMENT_FAILED
- created_at TIMESTAMP
```

### 4.4 Payment (PostgreSQL)

**Table `payments`**

* `id` UUID PK
* `order_id` UUID UNIQUE
* `amount` DECIMAL
* `status` TEXT // PENDING, COMPLETED, FAILED, REFUNDED
* `idempotency_key` VARCHAR(64) UNIQUE NOT NULL
* `created_at` TIMESTAMP

---

## 5) API Designs (Service Contracts)

### 5.1 Account Service

**Public**

* `POST /api/v1/auth/register`

  * Req: `{ email, password, fullName }`
  * Res: `201 Created` `{ userId }`
* `POST /api/v1/auth/login`

  * Req: `{ email, password }`
  * Res: `200 OK` `{ accessToken, tokenType: "Bearer", expiresIn }`

**Secure (Authorization: Bearer <JWT>)**

* `GET /api/v1/users/me` → current profile
* `PUT /api/v1/users/me` → update profile

**JWT claims**: `{ sub: userId, email, roles: ["USER"], iat, exp }`

---

### 5.2 Item Service

**Public (read‑only)**

* `GET /api/v1/items` (query by name/upc, pagination)
* `GET /api/v1/items/{id}`

**Secure (admin/demo)**

* `POST /api/v1/items`
* `PUT /api/v1/items/{id}`

**Internal (Feign used by Order)**

* `GET /internal/v1/items/{id}/quote?qty=Q`

  * Res: `{ itemId, unitPrice, available: true|false, stock }`

**Kafka consumer** (from `orders.events`)

* On `ORDER_PAID` → decrement stock atomically if `stock >= qty` (for demo, assume true).

---

### 5.3 Order Service

**Secure**

* `POST /api/v1/orders`

  * Req: `{ itemId, qty, paymentMethod }`
  * Flow:

    1. Feign → Item `quote` (availability & price)
    2. Create order (status=CREATED)
    3. Feign → Payment `submit` (202 Accepted)
    4. Return `202 Accepted` with `{ orderId, status: "CREATED" }`
* `GET /api/v1/orders/{id}` → order details
* `PATCH /api/v1/orders/{id}` → update qty (if not PAID)
* `POST /api/v1/orders/{id}/cancel` → set CANCELLED (if not PAID); publish `ORDER_CANCELLED`

**Kafka consumer** (from `payments.events`)

* On `PAYMENT_COMPLETED` → set status=PAID; publish `ORDER_PAID`
* On `PAYMENT_FAILED` → set status=PAYMENT\_FAILED

**Kafka producer**

* Publish `ORDER_CREATED`, `ORDER_PAID`, `ORDER_CANCELLED` to `orders.events`

---

### 5.4 Payment Service (Idempotent)

**Secure**

* `POST /api/v1/payments`

  * Headers: `Idempotency-Key: <uuid>`
  * Req: `{ orderId, amount, method }`
  * Res: `202 Accepted` `{ paymentId, status: "PENDING" }`
  * Server behavior: upsert by `Idempotency-Key`; simulate gateway → emit `PAYMENT_COMPLETED` or `PAYMENT_FAILED` to Kafka.
* `GET /api/v1/payments/{id}` → current status
* `POST /api/v1/payments/{id}/refund` → emits `PAYMENT_REFUNDED`

**Kafka producer**

* Publish `PAYMENT_COMPLETED|FAILED|REFUNDED` to `payments.events`

---

## 6) Kafka (Simple Setup)

**Brokers/Partitions**: single broker, **1 partition** per topic, replication 1.

**Topics**

* `payments.events`

  * Payload examples:

```json
{
  "eventType": "PAYMENT_COMPLETED",
  "version": 1,
  "timestamp": "2025-01-01T12:00:00Z",
  "data": { "orderId": "...", "paymentId": "...", "amount": 249.99 }
}
```

* `orders.events`

```json
{
  "eventType": "ORDER_PAID",
  "version": 1,
  "timestamp": "2025-01-01T12:00:05Z",
  "data": { "orderId": "...", "userId": "...", "itemId": "...", "qty": 1 }
}
```

**Serialization**: JSON (StringSerializer/Deserializer) with service-specific event DTOs for schema evolution.

---

## 7) OpenFeign (Usage Examples)

**Order → Item**

```java
@FeignClient(name = "item-service", url = "${clients.item.base-url}")
public interface ItemClient {
  @GetMapping("/internal/v1/items/{id}/quote")
  QuoteResponse quote(@PathVariable String id, @RequestParam int qty);
}
```

**Order → Payment**

```java
@FeignClient(name = "payment-service", url = "${clients.payment.base-url}")
public interface PaymentClient {
  @PostMapping(value = "/api/v1/payments")
  ResponseEntity<PaymentCreated> submit(@RequestHeader("Idempotency-Key") String key,
                                        @RequestBody PaymentRequest req);
}
```

**Timeouts**: set connect/read timeouts to small (e.g., 2s/5s). For simplicity, no circuit breaker.

---

## 8) JWT Security (Minimal)

* **Issuer**: Account Service `POST /auth/login` creates HS256 JWT with `sub=userId` and `roles`.
* **Validation**: Each service registers a `JwtAuthFilter` that:

  * Extracts `Authorization: Bearer <token>`
  * Verifies signature with shared secret `JWT_SECRET`
  * Populates `SecurityContext` with role `ROLE_USER`.
* **Public paths**: `/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`.

---

## 9) Docker Compose (Infra)


<!-- docker compose snippet removed by guidance updater -->


> Seed scripts under `/infra/seed` can create databases, Cassandra keyspace, and demo items.

---

## 10) Typical User Flow (End‑to‑End)

1. **Register/Login** → get JWT.
2. **Browse items** (public) and pick one.
3. **Create order** (Order calls Item for quote) → status `CREATED`.
4. **Submit payment** (Order calls Payment) → returns `PENDING`.
5. **Payment emits** `PAYMENT_COMPLETED` → Order marks `PAID`, emits `ORDER_PAID`.
6. **Item consumes** `ORDER_PAID` → decrement inventory.

---

## 12) Error Handling & Idempotency

* **HTTP errors**: 400 (validation), 401 (auth), 403 (forbidden), 404 (not found), 409 (insufficient stock), 422 (business rule), 500 (generic).
* **Idempotency**: `POST /payments` requires `Idempotency-Key` so retries do not double‑charge.

## Deployment with Docker 

All services **must run in Docker**. Use a single Compose file (e.g., `infra/docker-compose.yml`) to orchestrate **Zookeeper + Kafka**, **PostgreSQL**, **MongoDB**, **Cassandra**, and the four **application services**: `account-service`, `item-service`, `order-service`, `payment-service`.

**What your Compose should include (no YAML pasted here):**
- **Networks & Names**: A default network so app services can reach infra by container name (e.g., `postgres:5432`, `kafka:9092`, `mongo:27017`, `cassandra:9042`).
- **Kafka**: One broker with internal and host listeners so apps use `kafka:9092`. Zookeeper for Kafka coordination.
- **Databases**:
  - PostgreSQL for `account-service` (and optionally `payment-service` if you pick Postgres there).
  - MongoDB for `item-service`.
  - Cassandra for `order-service`.
  Provide init/seed scripts for tables/collections/keyspaces.
- **Application Services** (either `image:` or `build:` for each):
  - `account-service` — needs: `SPRING_DATASOURCE_URL` (Postgres), `SPRING_DATASOURCE_USERNAME/PASSWORD`, `SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092`, `JWT_SECRET`.
  - `item-service` — needs: `SPRING_DATA_MONGODB_URI`, `SPRING_KAFKA_BOOTSTRAP_SERVERS`, `JWT_SECRET`.
  - `order-service` — needs: `SPRING_CASSANDRA_CONTACT_POINTS=cassandra`, `SPRING_CASSANDRA_PORT=9042`, `SPRING_KAFKA_BOOTSTRAP_SERVERS`, Feign base URLs for `item` & `payment` (`http://item-service:8080`, `http://payment-service:8080`), `JWT_SECRET`.
  - `payment-service` — needs: datasource env (Postgres or MySQL), `SPRING_KAFKA_BOOTSTRAP_SERVERS`, `JWT_SECRET`.
- **Ports (host)**: Expose each app for Swagger/UI: e.g., `8081..8084 -> 8080`. Databases may expose host ports for local debugging.
- **Healthchecks + Waits**: Add healthchecks for DBs and Kafka; use `depends_on` with health conditions so services start **after** infra is ready.
- **One-Click Run**: A root script/Make target that builds packages (`mvn -DskipTests package`) and then `docker compose up -d`.
- **Secrets**: Supply the **same** `JWT_SECRET` to **all** services so they can validate tokens issued by `account-service`.
- **Observability**: Enable Spring Boot Actuator; optional logs/volumes for DBs; topic auto-creation for Kafka in local dev.

> Note: If your grader expects **both** MySQL and PostgreSQL in the project (some specs say “MySQL/PostgreSQL”), run one service (e.g., `payment-service`) on **MySQL** and `account-service` on **PostgreSQL` to showcase both.
