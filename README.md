# 🚀 Microservices Lab – Event-Driven Architecture with Kafka (KRaft Mode)

## Architecture Overview

```
Client (Postman)
       ↓
API Gateway (Port 8080)  ← Spring Cloud Gateway
       ↓
Order Service (8081)     ← Publishes "OrderCreated" event
       ↓
Kafka (9092) - KRaft Mode (No ZooKeeper)
       ↓  ↓
Inventory Service (8082) ← Consumes event → Updates stock
Billing Service   (8083) ← Consumes event → Generates invoice
```

## Project Structure

```
microservices-kafka/
├── docker-compose.yml          # Kafka KRaft mode
├── postman-collection.json     # Import into Postman
├── README.md
├── api-gateway/                # Port 8080
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/lab/gateway/
│       │   └── ApiGatewayApplication.java
│       └── resources/
│           └── application.yml
├── order-service/              # Port 8081 (Kafka Producer)
│   ├── pom.xml
│   └── src/main/java/com/lab/order/
│       ├── OrderServiceApplication.java
│       ├── controller/OrderController.java
│       ├── model/Order.java
│       └── service/OrderProducerService.java
├── inventory-service/          # Port 8082 (Kafka Consumer)
│   ├── pom.xml
│   └── src/main/java/com/lab/inventory/
│       ├── InventoryServiceApplication.java
│       ├── consumer/InventoryConsumer.java
│       ├── consumer/InventoryController.java
│       └── model/Order.java
└── billing-service/            # Port 8083 (Kafka Consumer)
    ├── pom.xml
    └── src/main/java/com/lab/billing/
        ├── BillingServiceApplication.java
        ├── consumer/BillingConsumer.java
        ├── consumer/BillingController.java
        └── model/
            ├── Order.java
            └── Invoice.java
```

---

## Prerequisites

| Tool        | Version  |
|-------------|----------|
| Java        | 17+      |
| Maven       | 3.8+     |
| Docker      | 20+      |
| Docker Compose | v2+   |
| Postman     | Any      |

---

## Step 1 – Start Kafka (KRaft Mode) with Docker

```bash
# From the project root directory
docker-compose up -d

# Verify Kafka is running
docker ps
docker logs kafka
```

**Expected output in logs:**
```
INFO Kafka Server started (kafka.server.KafkaServer)
```

---

## Step 2 – Start All Microservices

Open **4 separate terminals** and run each service:

### Terminal 1 – API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```

### Terminal 2 – Order Service
```bash
cd order-service
mvn spring-boot:run
```

### Terminal 3 – Inventory Service
```bash
cd inventory-service
mvn spring-boot:run
```

### Terminal 4 – Billing Service
```bash
cd billing-service
mvn spring-boot:run
```

Wait for all services to show: `Started *Application in X seconds`

---

## Step 3 – Test with Postman

### Import Collection
1. Open Postman
2. Click **Import** → select `postman-collection.json`
3. The collection **"Microservices Kafka Lab"** will appear

### Test Flow

#### ① Create an Order (triggers the full event chain)
```
POST http://localhost:8080/orders
Content-Type: application/json

{
  "orderId": "ORD-1001",
  "item": "Laptop",
  "quantity": 1
}
```

**Expected Response:**
```json
{
  "message": "Order Created & Event Published to Kafka",
  "orderId": "ORD-1001",
  "item": "Laptop",
  "quantity": 1,
  "status": "PENDING",
  "topic": "order-topic"
}
```

#### ② Check Inventory Stock Updated
```
GET http://localhost:8080/inventory/stock
```

**Expected Response (Laptop stock reduced from 50 → 49):**
```json
{
  "service": "inventory-service",
  "stock": {
    "Laptop": 49,
    "Phone": 100,
    "Tablet": 75,
    "Monitor": 30,
    "Keyboard": 200
  }
}
```

#### ③ Check Invoice Generated
```
GET http://localhost:8080/billing/invoices
```

**Expected Response:**
```json
{
  "service": "billing-service",
  "totalInvoices": 1,
  "invoices": [
    {
      "invoiceId": "INV-XXXXXXXX",
      "orderId": "ORD-1001",
      "item": "Laptop",
      "quantity": 1,
      "unitPrice": 999.99,
      "totalAmount": 999.99,
      "status": "GENERATED"
    }
  ]
}
```

---

## Kafka Event Flow Explained

```
1. POST /orders (via Gateway port 8080)
        │
        ▼
2. Order Service (port 8081)
   - Receives request
   - Serializes Order to JSON
   - Publishes to Kafka topic: "order-topic"
        │
        ▼
3. Kafka Broker (port 9092) - KRaft Mode
   - No ZooKeeper required
   - Stores event in "order-topic"
        │
        ├──────────────────────┐
        ▼                      ▼
4. Inventory Service      Billing Service
   (group: inventory-group)  (group: billing-group)
   - Consumes event          - Consumes event
   - Deducts stock           - Generates invoice
   - Logs update             - Stores in memory
```

---

## Available Price List (for Billing)

| Item      | Unit Price |
|-----------|-----------|
| Laptop    | $999.99   |
| Phone     | $499.99   |
| Tablet    | $349.99   |
| Monitor   | $249.99   |
| Keyboard  | $79.99    |

---

## Service Ports Summary

| Service           | Port | Role           |
|-------------------|------|----------------|
| API Gateway       | 8080 | Entry Point    |
| Order Service     | 8081 | Kafka Producer |
| Inventory Service | 8082 | Kafka Consumer |
| Billing Service   | 8083 | Kafka Consumer |
| Kafka Broker      | 9092 | Message Broker |
| Kafka Controller  | 9093 | KRaft Controller |

---

## Stopping Services

```bash
# Stop Kafka
docker-compose down

# Stop all microservices
# Press Ctrl+C in each terminal
```

---

## Troubleshooting

### Kafka Connection Refused
```bash
# Check Kafka container is running
docker ps | grep kafka
docker logs kafka --tail 50
```

### Port Already in Use
```bash
# Find and kill process on port (e.g., 8081)
lsof -ti:8081 | xargs kill -9
```

### Consumer Not Receiving Events
- Ensure `auto-offset-reset: earliest` in consumer `application.yml`
- Check consumer group IDs are different (`inventory-group` vs `billing-group`)

---

## Reference
- GitHub: https://github.com/seshangamage/Microservices-Architectural-Patterns/tree/main/Kaffka-Example
- Spring Cloud Gateway: https://spring.io/projects/spring-cloud-gateway
- Apache Kafka KRaft: https://kafka.apache.org/documentation/#kraft
