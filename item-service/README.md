# Item Service

The Item Service is a microservice responsible for product catalog management, inventory tracking, and item search functionality in the e-commerce platform.

## Features

- Product catalog management with flexible specifications
- Inventory tracking and stock management
- Advanced search and filtering capabilities
- Service-specific DTOs for data contracts
- RESTful API with OpenAPI documentation
- Public browsing with authenticated management

## Architecture

- **Framework**: Spring Boot 3.5.5
- **Language**: Java 21
- **Database**: MongoDB
- **Security**: JWT tokens with shared security module
- **Documentation**: OpenAPI 3 / Swagger UI

## API Endpoints

### Public Endpoints (No Authentication Required)

#### Browse All Active Items
```http
GET /api/v1/items?page=0&size=10&sortBy=name&sortDirection=asc
```

**Response:**
```json
{
  "content": [
    {
      "id": "668f64ea3e661ee8a789b03d",
      "name": "Apple iPhone 15",
      "price": 999.00,
      "stockQuantity": 50,
      "inStock": true,
      "availability": "IN_STOCK",
      "active": true
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

#### Get Specific Item
```http
GET /api/v1/items/{itemId}
```

#### Search Items
```http
POST /api/v1/items/search
Content-Type: application/json

{
  "keyword": "phone",
  "category": "Electronics",
  "brand": "Apple",
  "minPrice": 100.00,
  "maxPrice": 1500.00,
  "inStock": true
}
```

### Protected Endpoints (JWT Token Required)

#### Create New Item
```http
POST /api/v1/items
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "name": "iPhone 15 Pro",
  "description": "Latest Apple smartphone with A17 Pro chip",
  "price": 999.99,
  "category": {
    "name": "Electronics",
    "description": "Electronic devices and gadgets"
  },
  "stockQuantity": 50,
  "sku": "IPHONE15-PRO-256",
  "brand": "Apple",
  "specifications": {
    "color": "Natural Titanium",
    "storage": "256GB",
    "screen": "6.1-inch Super Retina XDR"
  },
  "imageUrls": [
    "https://example.com/iphone15-1.jpg"
  ],
  "weight": 0.187,
  "active": true
}
```

#### Update Item
```http
PUT /api/v1/items/{itemId}
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "name": "iPhone 15 Pro Max",
  "price": 1199.99,
  "stockQuantity": 25
}
```

#### Delete Item
```http
DELETE /api/v1/items/{itemId}
Authorization: Bearer <your-jwt-token>
```

#### Update Stock
```http
PUT /api/v1/items/{itemId}/stock
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
  "quantity": 100,
  "operation": "SET"
}
```

## Data Model

### ItemRequest (Create/Update)
```json
{
  "name": "string (required, 2-100 chars)",
  "description": "string (optional, max 1000 chars)",
  "price": "decimal (required, > 0.01)",
  "category": {
    "name": "string (required, 2-50 chars)",
    "description": "string (optional, max 200 chars)",
    "parentCategory": "string (optional)"
  },
  "stockQuantity": "integer (required, >= 0)",
  "sku": "string (optional, unique)",
  "brand": "string (optional, max 100 chars)",
  "active": "boolean (default: true)",
  "specifications": "object (flexible key-value pairs)",
  "imageUrls": "array of strings",
  "weight": "decimal (optional, >= 0)",
  "weightUnit": "string (default: 'kg')"
}
```

### ItemResponse
```json
{
  "id": "string",
  "name": "string",
  "description": "string",
  "price": "decimal",
  "category": "CategoryDto",
  "stockQuantity": "integer",
  "sku": "string",
  "brand": "string",
  "active": "boolean",
  "inStock": "boolean (computed)",
  "availability": "string (IN_STOCK/LOW_STOCK/OUT_OF_STOCK)",
  "specifications": "object",
  "imageUrls": "array",
  "weight": "decimal",
  "weightUnit": "string",
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `MONGO_HOST` | MongoDB host | `localhost` |
| `MONGO_PORT` | MongoDB port | `27017` |
| `MONGO_DATABASE` | Database name | `eshop_items` |
| `MONGO_USERNAME` | Database username | (optional) |
| `MONGO_PASSWORD` | Database password | (optional) |
| `JWT_SECRET` | JWT signing secret (min 256-bit) | `this-is-a-very-long-secret-key...` |

### MongoDB Collections

The service uses the `items` collection with the following indexes:
- `name` (text index for search)
- `price` (for price range queries)
- `stockQuantity` (for stock filtering)
- `brand` (for brand filtering)
- `sku` (unique, sparse)
- `active` (for filtering active items)

## Running the Service

### Prerequisites
- Java 21
- MongoDB database running
- Maven 3.8+

### Local Development
```bash
# Start MongoDB (via Docker)
cd infra && docker compose up mongo -d

# Run the service
cd item-service
mvn spring-boot:run
```

### Docker Deployment
```bash
# Build the service
mvn clean package -DskipTests

# Run with Docker Compose
docker compose up item-service -d
```

## API Documentation

Once the service is running, access the interactive API documentation:

- **Swagger UI**: http://localhost:8082/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8082/v3/api-docs

## Security

- JWT tokens validated using shared security module
- Public endpoints: `GET /api/v1/items/**` and `POST /api/v1/items/search`
- Protected endpoints: All create, update, delete operations
- Requires valid JWT token from Account Service

## Health Check

```http
GET /actuator/health
```

Returns service health status and MongoDB connectivity.

## Search Capabilities

### Keyword Search
- Full-text search across item names
- Case-insensitive matching

### Filtering Options
- **Category**: Filter by product category
- **Brand**: Filter by brand name
- **Price Range**: Min/max price filtering
- **Stock Status**: In-stock only filtering
- **Active Status**: Active items only

### Sorting
- Sort by: `name`, `price`, `createdAt`
- Direction: `asc` or `desc`

## Stock Management

### Stock Operations
- **SET**: Set absolute stock quantity
- **ADD**: Increase stock by quantity
- **SUBTRACT**: Decrease stock by quantity

### Stock Status
- **IN_STOCK**: stockQuantity > 5
- **LOW_STOCK**: stockQuantity 1-5
- **OUT_OF_STOCK**: stockQuantity = 0

## Error Handling

The service provides consistent error responses:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Item name is required",
  "timestamp": "2025-08-27T13:30:45.123456"
}
```

Common HTTP status codes:
- `200` - Success
- `400` - Bad Request (validation errors)
- `401` - Unauthorized (invalid/missing JWT)
- `404` - Item not found
- `409` - Conflict (duplicate SKU)
- `500` - Internal Server Error

## Dependencies

Key dependencies include:
- Spring Boot Starter Web
- Spring Boot Starter Data MongoDB
- Spring Boot Starter Security
- Shared Security Module (JWT utilities)
- Springdoc OpenAPI (Swagger)
- Lombok
- Bean Validation

## Testing

```bash
# Run unit tests
mvn test

# Test browse items (public)
curl -X GET "http://localhost:8082/api/v1/items?page=0&size=5"

# Test search (public)
curl -X POST http://localhost:8082/api/v1/items/search \
  -H "Content-Type: application/json" \
  -d '{"keyword":"phone","inStock":true}'

# Test create item (requires JWT)
curl -X POST http://localhost:8082/api/v1/items \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Item","price":99.99,"stockQuantity":10,"category":{"name":"Test","description":"Test category"}}'
```

## Integration with Other Services

The Item Service integrates with:
- **Account Service**: Validates JWT tokens for authentication
- **Order Service**: Provides item details and stock checking
- **Payment Service**: Item pricing information

Stock updates are handled internally and can be extended with Kafka events for real-time inventory updates across services.