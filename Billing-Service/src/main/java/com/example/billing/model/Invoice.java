package com.example.billing.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long requestId;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String clientName;

    // Constructor without id (for Kafka deserialization)
    public Invoice(Long requestId, Double amount, String status, String clientName) {
        this.requestId = requestId;
        this.amount = amount;
        this.status = status;
        this.clientName = clientName;
    }
}
