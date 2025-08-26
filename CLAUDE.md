# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an e-commerce microservices application built with Spring Boot 3.5.5 and Java 21. The project follows a minimal microservices architecture with four core services:

- **account-service**: User authentication/authorization with JWT token issuance (PostgreSQL)
- **item-service**: Product catalog and inventory management (MongoDB) 
- **order-service**: Order lifecycle and orchestration (Cassandra)
- **payment-service**: Payment processing with idempotency (PostgreSQL)

## Architecture Patterns

### Security Architecture
- **JWT Authentication**: HS256 tokens issued by account-service, validated by all services using shared `JWT_SECRET`
- **Shared Security Filter**: All services use `OncePerRequestFilter`-based JWT validation
- **Public Endpoints**: `/auth/**`, `/swagger-ui/**`, `/v3/api-docs/**`
- **Protected**: All other endpoints require valid Bearer token

### Communication Patterns
- **Synchronous**: Spring Cloud OpenFeign for service-to-service calls
  - Order → Item (price/availability checks)
  - Order → Payment (payment submission)
  - Each service defines its own client DTOs for type safety
- **Asynchronous**: Kafka messaging for event-driven updates
  - `payments.events` topic (Payment → Order)
  - `orders.events` topic (Order → Item)
  - JSON serialization with schema evolution support

### Data Strategy
- **PostgreSQL**: Relational data (users, payments)
- **MongoDB**: Document storage (product catalog with flexible specs)
- **Cassandra**: Wide-column (order history and lifecycle)

## Development Commands

### Building Services
```bash
# Build all services (skip tests for speed)
mvn -q -DskipTests package

# Build specific service
cd <service-name>
mvn clean package

# Run with tests
mvn clean test package
```

### Running Services
```bash
# Individual service (development)
cd <service-name>
mvn spring-boot:run

# With Docker (production-like)
docker compose up -d

# View logs
docker compose logs <service-name>
```

### Testing Services
```bash
# Unit tests for specific service
cd <service-name>
mvn test

# Integration test with Docker dependencies
docker compose up -d postgres mongo cassandra kafka
mvn test -Dspring.profiles.active=test
```

### API Documentation
- Each service exposes Swagger UI at `http://localhost:808X/swagger-ui.html`
- OpenAPI docs at `http://localhost:808X/v3/api-docs`
- Port mapping: account(8081), item(8082), order(8083), payment(8084)

## Key Dependencies

### Common Across Services
- **Spring Boot Actuator**: Health checks and metrics
- **Spring Security**: JWT validation and authorization  
- **Springdoc OpenAPI**: API documentation
- **Nimbus JOSE JWT**: JWT token handling
- **Lombok**: Boilerplate reduction
- **Spring Kafka**: Event messaging

### Service-Specific
- **account/payment-service**: Spring Data JPA + PostgreSQL driver
- **item-service**: Spring Data MongoDB + Spring Cloud OpenFeign
- **order-service**: Spring Data Cassandra + Spring Cloud OpenFeign

## Configuration Notes

### Environment Variables Required
- `JWT_SECRET`: Shared across ALL services for token validation
- `SPRING_DATASOURCE_*`: Database connection strings
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`: Kafka broker connection
- Service discovery URLs for OpenFeign clients

### Database Schemas
- **Account**: Users table with JSONB address fields
- **Item**: MongoDB collections with flexible product specs
- **Order**: Cassandra keyspace with order lifecycle tracking  
- **Payment**: Payments table with idempotency keys

### Kafka Topics
- `payments.events`: Payment status updates (COMPLETED/FAILED/REFUNDED)
- `orders.events`: Order lifecycle events (CREATED/PAID/CANCELLED)

## Implementation Guidelines

When implementing features:

1. **Service autonomy**: Each service defines its own DTOs, entities, and data contracts
2. **Security first**: Ensure JWT validation is properly configured for new endpoints  
3. **Database per service**: Each service owns its data store completely
4. **Event-driven updates**: Use Kafka for cross-service state synchronization
5. **Idempotency**: Payment operations must handle duplicate requests safely
6. **OpenFeign timeouts**: Configure reasonable connection/read timeouts (2s/5s)
7. **DTO independence**: No shared DTO libraries - each service owns its contracts
8. **Schema evolution**: Design Kafka events and API responses for backward compatibility

## Testing Strategy

- **Unit tests**: Service logic without external dependencies
- **Integration tests**: With embedded/test containers for databases
- **Contract tests**: OpenFeign client interfaces
- **End-to-end**: Full user journey through Docker Compose stack

The guidance.md file contains the complete architectural specification and implementation details.