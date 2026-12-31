package com.example.billing.consumer;

import com.example.billing.model.Invoice;
import com.example.billing.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingConsumer {

    private final InvoiceService invoiceService;

    @KafkaListener(topics = "billing-topic", groupId = "billing-group")
    public void createInvoice(Invoice invoice) {
        log.info("Received invoice from Kafka: requestId={}, client={}, amount={}",
                invoice.getRequestId(), invoice.getClientName(), invoice.getAmount());

        invoice.setStatus("CREATED");

        Invoice saved = invoiceService.save(invoice);

        System.out.println("Invoice created for " + invoice.getClientName()
                + " | Amount: " + invoice.getAmount()
                + " | Status: " + saved.getStatus()
                + " | DB id: " + saved.getId());
    }
}
