#!/bin/bash

# ============================================================
# Microservices Kafka Lab - Startup Script
# ============================================================

echo "=============================================="
echo "  Microservices Kafka Lab - Starting Up"
echo "=============================================="

# Step 1: Start Kafka
echo ""
echo "🐳 Step 1: Starting Kafka (KRaft Mode) via Docker..."
docker-compose up -d

echo "⏳ Waiting 15 seconds for Kafka to be ready..."
sleep 15

# Check Kafka health
if docker ps | grep -q kafka; then
    echo "✅ Kafka is running!"
else
    echo "❌ Kafka failed to start. Check 'docker logs kafka'"
    exit 1
fi

# Step 2: Build all services
echo ""
echo "🔨 Step 2: Building all microservices..."

for service in order-service inventory-service billing-service api-gateway; do
    echo "  Building $service..."
    cd $service && mvn clean package -DskipTests -q && cd ..
    echo "  ✅ $service built"
done

# Step 3: Start services in background
echo ""
echo "🚀 Step 3: Starting all microservices..."

cd order-service && mvn spring-boot:run &> ../logs/order-service.log &
echo "  ✅ Order Service started (port 8081) - logs: logs/order-service.log"

cd inventory-service && mvn spring-boot:run &> ../logs/inventory-service.log &
echo "  ✅ Inventory Service started (port 8082) - logs: logs/inventory-service.log"

cd billing-service && mvn spring-boot:run &> ../logs/billing-service.log &
echo "  ✅ Billing Service started (port 8083) - logs: logs/billing-service.log"

cd api-gateway && mvn spring-boot:run &> ../logs/api-gateway.log &
echo "  ✅ API Gateway started (port 8080) - logs: logs/api-gateway.log"

echo ""
echo "⏳ Waiting 20 seconds for all services to start..."
sleep 20

echo ""
echo "=============================================="
echo "  All services are ready!"
echo "=============================================="
echo ""
echo "  API Gateway:       http://localhost:8080"
echo "  Order Service:     http://localhost:8081"
echo "  Inventory Service: http://localhost:8082"
echo "  Billing Service:   http://localhost:8083"
echo ""
echo "  Test with Postman: Import postman-collection.json"
echo ""
echo "  POST http://localhost:8080/orders"
echo '  Body: {"orderId":"ORD-1001","item":"Laptop","quantity":1}'
echo ""
echo "  To stop: run ./stop.sh"
echo "=============================================="
