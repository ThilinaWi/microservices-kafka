package com.lab.billing.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.billing.model.Invoice;
import com.lab.billing.model.Order;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class BillingConsumer {

    private static final Logger logger = LoggerFactory.getLogger(BillingConsumer.class);

    private final ObjectMapper objectMapper;

    // In-memory invoice store
    private final List<Invoice> invoices = new CopyOnWriteArrayList<>();

    public BillingConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "order-topic", groupId = "billing-group")
    public void consumeOrderEvent(ConsumerRecord<String, String> record) {
        logger.info("📥 [BILLING] Received event from Kafka | Partition: {} | Offset: {}",
            record.partition(), record.offset());

        try {
            Order order = objectMapper.readValue(record.value(), Order.class);
            logger.info("💰 [BILLING] Generating invoice for order: {}", order.getOrderId());

            Invoice invoice = generateInvoice(order);
            invoices.add(invoice);

            logger.info("✅ [BILLING] Invoice generated: {}", invoice);

        } catch (Exception e) {
            logger.error("❌ [BILLING] Error generating invoice: {}", e.getMessage());
        }
    }

    private Invoice generateInvoice(Order order) {
        Invoice invoice = new Invoice(order.getOrderId(), order.getItem(), order.getQuantity());
        logger.info("🧾 [BILLING] Invoice Details | ID: {} | Item: {} | Qty: {} | Total: ${}",
            invoice.getInvoiceId(),
            invoice.getItem(),
            invoice.getQuantity(),
            invoice.getTotalAmount());
        return invoice;
    }

    public List<Invoice> getAllInvoices() {
        return Collections.unmodifiableList(invoices);
    }
}
