package com.lab.billing.consumer;

import com.lab.billing.model.Invoice;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/billing")
public class BillingController {

    private final BillingConsumer billingConsumer;

    public BillingController(BillingConsumer billingConsumer) {
        this.billingConsumer = billingConsumer;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("service", "billing-service");
        response.put("status", "UP");
        response.put("port", "8083");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/invoices")
    public ResponseEntity<Map<String, Object>> getInvoices() {
        List<Invoice> invoices = billingConsumer.getAllInvoices();
        Map<String, Object> response = new HashMap<>();
        response.put("service", "billing-service");
        response.put("totalInvoices", invoices.size());
        response.put("invoices", invoices);
        return ResponseEntity.ok(response);
    }
}
