package com.nsa.gerenciador.controller;

import com.nsa.gerenciador.entities.ServiceDB;
import com.nsa.gerenciador.entities.enums.PaymentType;
import com.nsa.gerenciador.services.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Controller("serviceController")
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceController {
    private final ServicesService service;

    public ResponseEntity<ServiceDB> create(Long customerId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date){
        return ResponseEntity.ok(service.create(customerId, pos, os, productId, paymentType, date));
    }

    public ResponseEntity<ServiceDB> update(UUID serviceId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date){
        return ResponseEntity.ok(service.update(serviceId, pos, os, productId, paymentType, date));
    }

    public ResponseEntity<Void> delete(java.util.UUID serviceId){
        service.delete(serviceId);
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<ServiceDB> payService(UUID serviceId, BigDecimal value, PaymentType paymentType){
        return ResponseEntity.ok(service.payService(serviceId, value, paymentType));
    }
}
