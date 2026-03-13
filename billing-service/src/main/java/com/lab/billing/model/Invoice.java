package com.lab.billing.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Invoice {

    private String invoiceId;
    private String orderId;
    private String item;
    private int quantity;
    private double unitPrice;
    private double totalAmount;
    private LocalDateTime generatedAt;
    private String status;

    // Default price map simulation
    private static final java.util.Map<String, Double> PRICE_MAP = java.util.Map.of(
        "Laptop", 999.99,
        "Phone", 499.99,
        "Tablet", 349.99,
        "Monitor", 249.99,
        "Keyboard", 79.99
    );

    public Invoice() {}

    public Invoice(String orderId, String item, int quantity) {
        this.invoiceId = "INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.orderId = orderId;
        this.item = item;
        this.quantity = quantity;
        this.unitPrice = PRICE_MAP.getOrDefault(item, 100.00);
        this.totalAmount = this.unitPrice * quantity;
        this.generatedAt = LocalDateTime.now();
        this.status = "GENERATED";
    }

    // Getters and Setters
    public String getInvoiceId() { return invoiceId; }
    public void setInvoiceId(String invoiceId) { this.invoiceId = invoiceId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Invoice{invoiceId='" + invoiceId + "', orderId='" + orderId +
               "', item='" + item + "', total=$" + totalAmount + "}";
    }
}
