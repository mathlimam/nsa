package com.nsa.gerenciador.entities;

import com.nsa.gerenciador.entities.enums.PaymentType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@RequiredArgsConstructor
@Data
public class ServicePaymentDB {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(optional=false)
    private ServiceDB service;

    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=16)
    private PaymentType method;

    @Column(nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
