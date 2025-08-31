package com.nsa.gerenciador.entities;

import com.fasterxml.jackson.annotation.JsonIdentityReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.nsa.gerenciador.entities.enums.PaymentStatus;
import com.nsa.gerenciador.entities.enums.PaymentType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
public class ServiceDB {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NonNull
    private String pos;

    @NonNull
    private String os;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties({"customer"})
    @JsonIdentityReference(alwaysAsId = true)
    private ProductDB product;

    @NonNull
    private Integer quantity;

    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal totalValue;

    @Column(nullable=false, precision=10, scale=2)
    private BigDecimal paidValue = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=16)
    private PaymentStatus status = PaymentStatus.PENDENTE;

    @PrePersist @PreUpdate
    void calcTotal() {
        if (product != null && quantity != null)
            totalValue = product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    @NonNull
    private LocalDate date;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @NonNull
    private PaymentType paymentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @JsonIgnoreProperties({"services","products"})
    @JsonIdentityReference(alwaysAsId = true)
    private CustomerDB customer;

}
