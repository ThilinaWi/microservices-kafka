package com.lab.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.order.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class OrderProducerService {

    private static final Logger logger = LoggerFactory.getLogger(OrderProducerService.class);
    private static final String TOPIC = "order-topic";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrderProducerService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishOrderEvent(Order order) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);

            CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(TOPIC, order.getOrderId(), orderJson);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    logger.info("✅ OrderCreated event published | OrderId: {} | Partition: {} | Offset: {}",
                        order.getOrderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
                } else {
                    logger.error("❌ Failed to publish event for OrderId: {} | Error: {}",
                        order.getOrderId(), ex.getMessage());
                }
            });

        } catch (Exception e) {
            logger.error("❌ Error serializing order: {}", e.getMessage());
            throw new RuntimeException("Failed to publish order event", e);
        }
    }
}
