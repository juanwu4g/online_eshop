@echo off
REM Start the entire e-commerce infrastructure

echo Starting e-commerce infrastructure...

REM Start all infrastructure services
docker compose up -d

REM Wait a bit for services to initialize
echo Waiting for services to initialize...
timeout /t 30 /nobreak >nul

REM Setup Kafka topics
echo Setting up Kafka topics...
call setup-kafka-topics.bat

REM Show service status
echo.
echo Infrastructure Status:
docker compose ps

echo.
echo Infrastructure started successfully!
echo.
echo Available services:
echo - PostgreSQL: localhost:5432 (user: eshop, password: eshop123)
echo - MongoDB: localhost:27017 (user: eshop, password: eshop123)
echo - Cassandra: localhost:9042
echo - Kafka: localhost:9092
echo - Kafka UI: http://localhost:8080 (run with --profile monitoring)
echo.
echo To stop infrastructure: docker compose down