# Account Service

The Account Service is a microservice responsible for user authentication, authorization, and profile management in the e-commerce platform.

## Features

- User registration with email validation
- JWT-based authentication (HS256)
- User profile management
- Secure password hashing with BCrypt
- Service-specific DTOs for data contracts
- RESTful API with OpenAPI documentation

## Architecture

- **Framework**: Spring Boot 3.5.5
- **Language**: Java 21
- **Database**: PostgreSQL
- **Security**: JWT tokens with shared security module
- **Documentation**: OpenAPI 3 / Swagger UI

## API Endpoints

### Public Endpoints (No Authentication Required)

#### User Registration
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "shippingAddress": {
    "street": "123 Main St",
    "city": "Anytown",
    "state": "CA",
    "zip": "12345",
    "country": "USA"
  }
}
```

**Response:**
```json
{
  "userId": "af0f2be4-d355-4917-a73c-97f32b810688",
  "message": "User registered successfully"
}
```

#### User Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

### Protected Endpoints (JWT Token Required)

#### Get User Profile
```http
GET /api/v1/users/me
Authorization: Bearer <your-jwt-token>
```

**Response:**
```json
{
  "id": "5f447454-eb43-49ef-84db-5c549b77294c",
  "email": "user@example.com",
  "fullName": "John Doe",
  "shippingAddress": {
    "street": "123 Main St",
    "city": "Anytown",
    "state": "CA",
    "zip": "12345",
    "country": "USA"
  },
  "billingAddress": null,
  "createdAt": "2025-08-26T18:47:40.434647"
}
```

#### Update User Profile
```http
PUT /api/v1/users/me
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "fullName": "Updated Name",
  "shippingAddress": {
    "street": "456 New St",
    "city": "New City",
    "state": "NY",
    "zip": "54321",
    "country": "USA"
  }
}
```

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | `localhost` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `eshop_accounts` |
| `DB_USERNAME` | Database username | `eshop` |
| `DB_PASSWORD` | Database password | `eshop123` |
| `JWT_SECRET` | JWT signing secret (min 256-bit) | `this-is-a-very-long-secret-key...` |

### Database Schema

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    shipping_address TEXT,
    billing_address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
```

## Running the Service

### Prerequisites
- Java 21
- PostgreSQL database running
- Maven 3.8+

### Local Development
```bash
# Start PostgreSQL (via Docker)
cd infra && docker compose up postgres -d

# Run the service
cd account-service
mvn spring-boot:run
```

### Docker Deployment
```bash
# Build the service
mvn clean package -DskipTests

# Run with Docker Compose
docker compose up account-service -d
```

## API Documentation

Once the service is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8081/v3/api-docs

## Security

- Passwords are hashed using BCrypt with strength 12
- JWT tokens expire after 24 hours (86400 seconds)
- JWT secret must be at least 256 bits (32 characters)
- All endpoints except `/auth/**` and health checks require authentication

## Health Check

```http
GET /actuator/health
```

Returns service health status and database connectivity.

## Error Handling

The service provides consistent error responses:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid email or password",
  "timestamp": "2025-08-26T18:50:23.8158475"
}
```

Common HTTP status codes:
- `200` - Success
- `400` - Bad Request (validation errors)
- `401` - Unauthorized (invalid/missing JWT)
- `404` - User not found
- `409` - Conflict (email already exists)
- `500` - Internal Server Error

## Dependencies

Key dependencies include:
- Spring Boot Starter Web
- Spring Boot Starter Security
- Spring Boot Starter Data JPA
- PostgreSQL Driver
- Shared Security Module (JWT utilities)
- Springdoc OpenAPI (Swagger)
- Lombok

## Testing

```bash
# Run unit tests
mvn test

# Test registration
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123","fullName":"Test User","shippingAddress":{"street":"123 Test St","city":"Test City","state":"TS","zip":"12345","country":"USA"}}'

# Test login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123"}'
```

## Integration with Other Services

The Account Service provides JWT tokens that are validated by:
- Item Service (product access)
- Order Service (order creation)
- Payment Service (payment processing)

All services share the same `JWT_SECRET` for token validation using the shared security module.