package com.lab.inventory.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private static final Logger logger = LoggerFactory.getLogger(InventoryController.class);

    private final InventoryConsumer inventoryConsumer;

    public InventoryController(InventoryConsumer inventoryConsumer) {
        this.inventoryConsumer = inventoryConsumer;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "inventory-service");
        response.put("status", "UP");
        response.put("port", "8082");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stock")
    public ResponseEntity<Map<String, Object>> getStock() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "inventory-service");
        response.put("stock", inventoryConsumer.getCurrentStock());
        return ResponseEntity.ok(response);
    }
}
