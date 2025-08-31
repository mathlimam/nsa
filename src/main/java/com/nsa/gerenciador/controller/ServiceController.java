package com.nsa.gerenciador.controller;

import com.nsa.gerenciador.config.SseBroker;
import com.nsa.gerenciador.entities.ServiceDB;
import com.nsa.gerenciador.entities.enums.PaymentType;
import com.nsa.gerenciador.services.ServicesService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController("serviceController")
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class ServiceController {
    private final ServicesService service;
    private final SseBroker broker;

    @GetMapping
    public List<ServiceDTO> list(@RequestParam Long customerId) {
        return service.listByCustomer(customerId).stream().map(this::toDTO).toList();
    }

    @PostMapping
    public ResponseEntity<ServiceDTO> create(@RequestBody CreateService req){
        var s = service.create(req.customerId(), req.pos(), req.os(), req.productId(),
                req.paymentType(), req.date(), req.quantity());
        var dto = toDTO(s);
        broker.send("service-created", dto);
        return ResponseEntity.status(201).body(dto);
    }

    @PutMapping("/{id}")
    public ServiceDTO update(@PathVariable java.util.UUID id, @RequestBody CreateService req){
        var s = service.update(id, req.pos(), req.os(), req.productId(),
                req.paymentType(), req.date(), req.quantity());
        var dto = toDTO(s);
        broker.send("service-updated", dto);
        return dto;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id){
        broker.send("service-deleted", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/pay")
    public ServiceDTO pay(@PathVariable java.util.UUID id, @RequestBody PayRequest req){
        var s = service.payService(id, req.value(), req.paymentType());
        var dto = toDTO(s);
        broker.send("service-updated", dto);
        return dto;
    }

    private ServiceDTO toDTO(ServiceDB s){
        return new ServiceDTO(
                s.getId(), s.getPos(), s.getOs(),
                s.getProduct().getId(), s.getProduct().getName(),
                s.getQuantity(), s.getTotalValue(), s.getPaidValue(),
                s.getDate(), s.getPaymentType(), s.getCustomer().getId()
        );
    }

    record CreateService (Long customerId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date, Integer quantity) {}
    record PayRequest (BigDecimal value, PaymentType paymentType){ }
    public record ServiceDTO(java.util.UUID id, String pos, String os,
                             Long productId, String productName,
                             Integer quantity, java.math.BigDecimal totalValue,
                             java.math.BigDecimal paidValue, java.time.LocalDate date,
                             com.nsa.gerenciador.entities.enums.PaymentType paymentType,
                             Long customerId) {}
}
