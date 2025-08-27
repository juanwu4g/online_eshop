@echo off
REM Script to create Kafka topics for the e-commerce microservices

echo Creating Kafka topics...

REM Wait for Kafka to be ready
echo Waiting for Kafka to be ready...
:wait_loop
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list >nul 2>&1
if %errorlevel% neq 0 (
    timeout /t 5 /nobreak >nul
    echo Still waiting for Kafka...
    goto wait_loop
)

echo Kafka is ready. Creating topics...

REM Create payments.events topic
docker exec kafka kafka-topics --create --bootstrap-server localhost:9092 --topic payments.events --partitions 1 --replication-factor 1 --if-not-exists

REM Create orders.events topic  
docker exec kafka kafka-topics --create --bootstrap-server localhost:9092 --topic orders.events --partitions 1 --replication-factor 1 --if-not-exists

REM List created topics
echo Created topics:
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

echo Kafka topics setup completed!