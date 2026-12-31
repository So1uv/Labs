package com.example.billing.controller;

import com.example.billing.model.Invoice;
import com.example.billing.producer.RepairServiceProducer;
import com.example.billing.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final RepairServiceProducer producer;

    // GET all invoices
    @GetMapping
    public ResponseEntity<List<Invoice>> getAllInvoices() {
        return ResponseEntity.ok(invoiceService.findAll());
    }

    // GET invoice by ID
    @GetMapping("/{id}")
    public ResponseEntity<Invoice> getInvoiceById(@PathVariable Long id) {
        return invoiceService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET invoices by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Invoice>> getByStatus(@PathVariable String status) {
        return ResponseEntity.ok(invoiceService.findByStatus(status));
    }

    // POST - send invoice via Kafka (simulates repair service finishing work)
    @PostMapping("/send")
    public ResponseEntity<String> sendInvoiceToKafka(@RequestBody Invoice invoice) {
        invoice.setStatus("PENDING");
        producer.sendInvoice(invoice);
        return ResponseEntity.ok("Invoice sent to Kafka topic 'billing-topic' for client: "
                + invoice.getClientName());
    }

    // POST - send a test invoice (quick demo without body)
    @PostMapping("/demo")
    public ResponseEntity<String> sendDemoInvoice() {
        Invoice demo = new Invoice(
                101L,
                1500.00,
                "PENDING",
                "Іван Петренко"
        );
        producer.sendInvoice(demo);
        return ResponseEntity.ok("Demo invoice sent for: " + demo.getClientName());
    }
}
