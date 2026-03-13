package com.lab.order.controller;

import com.lab.order.model.Order;
import com.lab.order.service.OrderProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderProducerService producerService;

    public OrderController(OrderProducerService producerService) {
        this.producerService = producerService;
    }

    /**
     * POST /orders
     * Creates an order and publishes an OrderCreated event to Kafka
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody Order order) {
        logger.info("📦 Received new order request: {}", order);

        // Publish event to Kafka
        producerService.publishOrderEvent(order);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Order Created & Event Published to Kafka");
        response.put("orderId", order.getOrderId());
        response.put("item", order.getItem());
        response.put("quantity", order.getQuantity());
        response.put("status", order.getStatus());
        response.put("topic", "order-topic");

        logger.info("✅ Order processed successfully: {}", order.getOrderId());
        return ResponseEntity.ok(response);
    }

    /**
     * GET /orders/health
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "order-service");
        response.put("status", "UP");
        response.put("port", "8081");
        return ResponseEntity.ok(response);
    }
}
