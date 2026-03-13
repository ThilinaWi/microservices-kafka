package com.lab.inventory.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.inventory.model.Order;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InventoryConsumer {

    private static final Logger logger = LoggerFactory.getLogger(InventoryConsumer.class);

    private final ObjectMapper objectMapper;

    // In-memory stock store (simulated inventory)
    private final Map<String, Integer> stockMap = new ConcurrentHashMap<>(Map.of(
        "Laptop", 50,
        "Phone", 100,
        "Tablet", 75,
        "Monitor", 30,
        "Keyboard", 200
    ));

    public InventoryConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-topic", groupId = "inventory-group")
    public void consumeOrderEvent(ConsumerRecord<String, String> record) {
        logger.info("📥 [INVENTORY] Received event from Kafka | Partition: {} | Offset: {}",
            record.partition(), record.offset());

        try {
            Order order = objectMapper.readValue(record.value(), Order.class);
            logger.info("📦 [INVENTORY] Processing order: {}", order);

            processInventoryUpdate(order);

        } catch (Exception e) {
            logger.error("❌ [INVENTORY] Error processing event: {}", e.getMessage());
        }
    }

    private void processInventoryUpdate(Order order) {
        String item = order.getItem();
        int requestedQty = order.getQuantity();

        int currentStock = stockMap.getOrDefault(item, 0);

        if (currentStock >= requestedQty) {
            int newStock = currentStock - requestedQty;
            stockMap.put(item, newStock);
            logger.info("✅ [INVENTORY] Stock updated | Item: {} | Deducted: {} | Remaining: {}",
                item, requestedQty, newStock);
        } else {
            logger.warn("⚠️  [INVENTORY] Insufficient stock | Item: {} | Requested: {} | Available: {}",
                item, requestedQty, currentStock);
            // In real system: publish StockInsufficient event back to Kafka
        }
    }

    public Map<String, Integer> getCurrentStock() {
        return new HashMap<>(stockMap);
    }
}
