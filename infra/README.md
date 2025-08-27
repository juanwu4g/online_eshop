# E-Commerce Infrastructure

This directory contains Docker Compose configuration and scripts to run the complete infrastructure for the e-commerce microservices project.

## Services

- **PostgreSQL**: Databases for account-service and payment-service
- **MongoDB**: Document store for item-service  
- **Cassandra**: Wide-column store for order-service
- **Kafka + Zookeeper**: Event messaging between services
- **Kafka UI**: Optional monitoring interface

## Quick Start

### Windows
```bash
# Start all infrastructure
cd infra
start-infra.bat

# Stop infrastructure  
docker compose down
```

### Linux/Mac
```bash
# Start infrastructure
cd infra
docker compose up -d

# Setup Kafka topics
chmod +x setup-kafka-topics.sh
./setup-kafka-topics.sh

# Stop infrastructure
docker compose down
```

## Database Connections

### PostgreSQL
- **Host**: localhost:5432
- **Username**: eshop
- **Password**: eshop123
- **Databases**: 
  - `eshop_accounts` (account-service)
  - `eshop_payments` (payment-service)

### MongoDB  
- **Host**: localhost:27017
- **Username**: eshop
- **Password**: eshop123
- **Database**: eshop_items

### Cassandra
- **Host**: localhost:9042
- **Keyspace**: eshop_orders

### Kafka
- **Bootstrap Servers**: localhost:9092
- **Topics**: payments.events, orders.events

## Monitoring

To start Kafka UI for monitoring:
```bash
docker compose --profile monitoring up -d kafka-ui
```

Access Kafka UI at: http://localhost:8080

## Health Checks

All services include health checks. Check status with:
```bash
docker compose ps
```

## Data Persistence

Data is persisted in Docker volumes:
- `postgres_data`
- `mongo_data`  
- `cassandra_data`

## Troubleshooting

### Services not starting
- Ensure Docker has enough memory (at least 4GB recommended)
- Wait for health checks to pass before connecting services

### Connection issues
- Verify all health checks are passing: `docker compose ps`
- Check logs: `docker compose logs <service-name>`

### Reset data
```bash
docker compose down -v  # Removes volumes
docker compose up -d
```