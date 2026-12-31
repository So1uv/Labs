package com.example.billing.producer;

import com.example.billing.model.Invoice;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RepairServiceProducer {

    private final KafkaTemplate<String, Invoice> kafkaTemplate;

    private static final String TOPIC = "billing-topic";

    public void sendInvoice(Invoice invoice) {
        log.info("Sending invoice to Kafka topic '{}': client={}, amount={}",
                TOPIC, invoice.getClientName(), invoice.getAmount());
        kafkaTemplate.send(TOPIC, invoice);
    }
}
