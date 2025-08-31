package com.nsa.gerenciador.entities;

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

    @ManyToOne
    private ProductDB product;

    @NonNull
    private Integer quantity;

    private BigDecimal value = BigDecimal.valueOf(product.getPrice().doubleValue() * quantity);

    @NonNull
    private LocalDate date;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @NonNull
    private PaymentType paymentType;

    @ManyToOne
    private CustomerDB customer;

}
