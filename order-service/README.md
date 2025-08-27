# Order Service

The Order Service is a microservice responsible for order lifecycle management, service orchestration, and event-driven communication in the e-commerce platform.

## Features

- Order creation and lifecycle management
- Service orchestration with Item and Payment services
- Cassandra wide-column data storage for order history
- OpenFeign client integrations for synchronous communication
- Kafka event processing for asynchronous updates
- Service-specific DTOs for data contracts
- RESTful API with OpenAPI documentation
- JWT-based authentication and authorization

## Architecture

- **Framework**: Spring Boot 3.5.5
- **Language**: Java 21
- **Database**: Apache Cassandra 4.1
- **Service Communication**: Spring Cloud OpenFeign
- **Event Messaging**: Spring Kafka
- **Security**: JWT tokens with shared security module
- **Documentation**: OpenAPI 3 / Swagger UI

## API Endpoints

### Protected Endpoints (JWT Token Required)

#### Create New Order
```http
POST /api/v1/orders
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "itemId": "68af68c6735e2cc53f197422",
  "quantity": 2
}
```

**Response:**
```json
{
  "orderId": "af7c9382-3f84-44f0-9f64-f08beac51d84",
  "userId": "d7d5d6ae-ad89-4261-ac50-aebde83de817",
  "itemId": "68af68c6735e2cc53f197422",
  "quantity": 2,
  "unitPrice": 999.99,
  "totalAmount": 1999.98,
  "status": "CREATED",
  "createdAt": "2025-08-27T21:46:06.259Z"
}
```

#### Get User Orders
```http
GET /api/v1/orders
Authorization: Bearer <your-jwt-token>
```

**Response:**
```json
[
  {
    "orderId": "af7c9382-3f84-44f0-9f64-f08beac51d84",
    "userId": "d7d5d6ae-ad89-4261-ac50-aebde83de817",
    "itemId": "68af68c6735e2cc53f197422",
    "quantity": 2,
    "unitPrice": 999.99,
    "totalAmount": 1999.98,
    "status": "CREATED",
    "createdAt": "2025-08-27T21:46:06.259Z"
  }
]
```

#### Get Specific Order
```http
GET /api/v1/orders/{orderId}
Authorization: Bearer <your-jwt-token>
```

## Order Lifecycle

### Order States
- **CREATED**: Order placed, awaiting payment
- **PAID**: Payment completed successfully
- **PAYMENT_FAILED**: Payment processing failed
- **CANCELLED**: Order cancelled by user or system

### Order Flow
1. **User creates order** → Validates item availability via Item Service
2. **Order stored in Cassandra** with status "CREATED"
3. **Payment submitted** to Payment Service (async)
4. **Kafka event processing** updates order status based on payment results
5. **Order completion** triggers inventory updates via Kafka events

## Data Model

### OrderRequest (Create)
```json
{
  "itemId": "string (required, not blank)",
  "quantity": "integer (required, min: 1)"
}
```

### OrderResponse
```json
{
  "orderId": "UUID",
  "userId": "UUID", 
  "itemId": "string",
  "quantity": "integer",
  "unitPrice": "decimal",
  "totalAmount": "decimal (computed)",
  "status": "string (CREATED|PAID|PAYMENT_FAILED|CANCELLED)",
  "createdAt": "datetime"
}
```

### Cassandra Schema
```sql
-- Keyspace: orders_ks
CREATE TABLE orders_by_id (
    orderid UUID PRIMARY KEY,
    user_id UUID,
    item_id TEXT,
    qty INT,
    unit_price DECIMAL,
    status TEXT,
    created_at TIMESTAMP
);
```

## Service Integration

### OpenFeign Clients

#### Item Service Integration
- **Endpoint**: `GET /api/v1/items/{id}`
- **Purpose**: Price lookup and availability check
- **Timeout**: 2s connect, 5s read
- **Error Handling**: Graceful degradation on service unavailability

#### Payment Service Integration  
- **Endpoint**: `POST /api/v1/payments`
- **Purpose**: Asynchronous payment processing
- **Idempotency**: Uses order ID as idempotency key
- **Headers**: `Idempotency-Key` for duplicate prevention

### Kafka Integration

#### Consumer Topics
- **payments.events**: Listens for payment completion/failure events
- **Event Types**: `PAYMENT_COMPLETED`, `PAYMENT_FAILED`, `PAYMENT_REFUNDED`
- **Consumer Group**: `order-service-group`

#### Producer Topics  
- **orders.events**: Publishes order lifecycle events
- **Event Types**: `ORDER_PAID`, `ORDER_CANCELLED`
- **Serialization**: JSON with service-specific DTOs

### Event Processing
```json
{
  "eventType": "PAYMENT_COMPLETED",
  "version": 1,
  "timestamp": "2025-01-01T12:00:00Z",
  "data": {
    "orderId": "af7c9382-3f84-44f0-9f64-f08beac51d84",
    "paymentId": "uuid",
    "amount": 1999.98
  }
}
```

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `CASSANDRA_HOST` | Cassandra contact point | `localhost` |
| `CASSANDRA_PORT` | Cassandra port | `9042` |
| `CASSANDRA_KEYSPACE` | Keyspace name | `orders_ks` |
| `CASSANDRA_DC` | Local datacenter | `datacenter1` |
| `ITEM_SERVICE_URL` | Item Service base URL | `http://localhost:8082` |
| `PAYMENT_SERVICE_URL` | Payment Service base URL | `http://localhost:8084` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker endpoints | `localhost:9092` |
| `JWT_SECRET` | JWT signing secret (min 256-bit) | `this-is-a-very-long-secret-key...` |

### Cassandra Configuration
The service automatically creates the keyspace and table structure:
- **Keyspace**: `orders_ks` with SimpleStrategy replication
- **Consistency**: Uses default consistency levels
- **Schema**: Auto-creation enabled for development

## Running the Service

### Prerequisites
- Java 21
- Apache Cassandra running
- Maven 3.8+
- Item Service running (for order creation)
- Payment Service running (for payment processing)

### Local Development
```bash
# Start Cassandra (via Docker)
cd infra && docker compose up cassandra -d

# Run the service
cd order-service
mvn spring-boot:run
```

### Docker Deployment
```bash
# Build the service
mvn clean package -DskipTests

# Run with Docker Compose
docker compose up order-service -d
```

## API Documentation

Once the service is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8083/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8083/v3/api-docs

## Security

- JWT tokens validated using shared security module
- All endpoints require valid authentication
- User isolation: Users can only access their own orders
- Service-to-service calls use internal API contracts

## Health Check

```http
GET /actuator/health
```

Returns service health status and Cassandra connectivity.

## Error Handling

The service provides consistent error responses:

```json
{
  "status": 400,
  "error": "Bad Request", 
  "message": "Insufficient stock",
  "timestamp": "2025-08-27T21:46:06.123456"
}
```

Common HTTP status codes:
- `201` - Order created successfully
- `200` - Success (order retrieval)
- `400` - Bad Request (validation errors, insufficient stock)
- `401` - Unauthorized (invalid/missing JWT)
- `403` - Forbidden (accessing other user's orders)
- `404` - Order not found
- `500` - Internal Server Error

## Dependencies

Key dependencies include:
- Spring Boot Starter Web
- Spring Boot Starter Data Cassandra
- Spring Boot Starter Security
- Spring Cloud OpenFeign
- Spring Kafka
- Shared Security Module (JWT utilities)
- Springdoc OpenAPI (Swagger)
- Lombok
- Bean Validation

## Testing

```bash
# Run unit tests
mvn test

# Test order creation (requires JWT from Account Service)
curl -X POST http://localhost:8083/api/v1/orders \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{"itemId":"item-id","quantity":2}'

# Test order retrieval
curl -X GET http://localhost:8083/api/v1/orders \
  -H "Authorization: Bearer <your-jwt-token>"

# Test specific order
curl -X GET http://localhost:8083/api/v1/orders/{order-id} \
  -H "Authorization: Bearer <your-jwt-token>"
```

## Service Dependencies

The Order Service integrates with:
- **Account Service**: JWT token validation for user authentication
- **Item Service**: Item availability and pricing information
- **Payment Service**: Asynchronous payment processing
- **Kafka**: Event-driven communication for order status updates

## Monitoring

- **Actuator Health Checks**: Service and database connectivity
- **Cassandra Metrics**: Connection pool and query performance
- **Kafka Consumer Metrics**: Event processing statistics
- **OpenFeign Metrics**: Service call latencies and success rates

## Development Notes

### Service Orchestration
The Order Service acts as an orchestrator, coordinating between Item and Payment services while maintaining eventual consistency through Kafka events.

### Data Consistency
- **Immediate Consistency**: Within order lifecycle (Cassandra)
- **Eventual Consistency**: Cross-service updates via Kafka events
- **Compensating Actions**: Order cancellation on payment failure

### Scalability Considerations
- Cassandra provides horizontal scaling for order storage
- Kafka partitioning enables parallel event processing
- Stateless service design supports load balancing

The Order Service provides reliable order processing with robust error handling and event-driven architecture for scalable e-commerce operations.