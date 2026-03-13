#!/bin/bash

echo "🛑 Stopping all microservices..."

# Kill Spring Boot processes
pkill -f "spring-boot:run" 2>/dev/null && echo "✅ Microservices stopped" || echo "⚠️  No running microservices found"

# Stop Kafka
echo "🐳 Stopping Kafka..."
docker-compose down && echo "✅ Kafka stopped"

echo "✅ All services stopped."
