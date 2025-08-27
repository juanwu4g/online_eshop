#!/bin/bash

# Script to create Kafka topics for the e-commerce microservices

echo "Creating Kafka topics..."

# Wait for Kafka to be ready
echo "Waiting for Kafka to be ready..."
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1
while [ $? -ne 0 ]; do
    sleep 5
    echo "Still waiting for Kafka..."
    docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1
done

echo "Kafka is ready. Creating topics..."

# Create payments.events topic
docker exec kafka kafka-topics --create \
    --bootstrap-server localhost:9092 \
    --topic payments.events \
    --partitions 1 \
    --replication-factor 1 \
    --if-not-exists

# Create orders.events topic  
docker exec kafka kafka-topics --create \
    --bootstrap-server localhost:9092 \
    --topic orders.events \
    --partitions 1 \
    --replication-factor 1 \
    --if-not-exists

# List created topics
echo "Created topics:"
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

echo "Kafka topics setup completed!"