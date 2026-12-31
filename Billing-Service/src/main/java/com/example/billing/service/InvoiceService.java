package com.example.billing.service;

import com.example.billing.model.Invoice;
import com.example.billing.repository.InvoiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public Invoice save(Invoice invoice) {
        Invoice saved = invoiceRepository.save(invoice);
        log.info("Invoice saved to DB: id={}, client={}, amount={}",
                saved.getId(), saved.getClientName(), saved.getAmount());
        return saved;
    }

    public List<Invoice> findAll() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> findById(Long id) {
        return invoiceRepository.findById(id);
    }

    public List<Invoice> findByStatus(String status) {
        return invoiceRepository.findByStatus(status);
    }

    public List<Invoice> findByClientName(String clientName) {
        return invoiceRepository.findByClientName(clientName);
    }
}
