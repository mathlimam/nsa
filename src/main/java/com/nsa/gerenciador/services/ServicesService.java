package com.nsa.gerenciador.services;

import com.nsa.gerenciador.entities.ServiceDB;
import com.nsa.gerenciador.entities.enums.PaymentType;
import com.nsa.gerenciador.repositories.ServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServicesService {
    private final ServiceRepository repository;
    private final CustomerService customerService;
    private final ProductService productService;

    public ServiceDB create(Long customerId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date) {
        var service = new ServiceDB();
        service.setPos(pos);
        service.setOs(os);
        service.setPaymentType(paymentType);
        service.setDate(date);
        service.setCustomer(customerService.findById(customerId));
        service.setProduct(productService.findById(productId));

        return repository.save(service);
    }

    public ServiceDB update(UUID serviceId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date) {
        var service = repository.findById(serviceId).orElseThrow(() -> new RuntimeException("Service not found"));
        if (productId != null && !productId.equals(service.getProduct().getId())) {
            service.setProduct(productService.findById(productId));
        }
        if (os != null && os != service.getOs()) service.setOs(os);
        if (paymentType != null && paymentType != service.getPaymentType()) service.setPaymentType(paymentType);
        if (date != null && !date.isEqual(service.getDate())) service.setDate(date);

        return repository.save(service);
    }

    private void update(UUID serviceId, BigDecimal value) {
        var service = repository.findById(serviceId).orElseThrow(() -> new RuntimeException("Service not found"));
        service.setValue(service.getValue().subtract(value));
        service.setPaymentType(PaymentType.PENDENTE);
        repository.save(service);
    }

    public void delete(UUID serviceId) {
        repository.deleteById(serviceId);
    }

    public ServiceDB payService(UUID serviceId, BigDecimal value, PaymentType paymentType) {
        var service = repository.findById(serviceId).orElseThrow(() -> new RuntimeException("Service not found"));
        if (service.getPaymentType() != PaymentType.PENDENTE) {
            throw new RuntimeException("Service already paid or not pending");
        }
        if (value.compareTo(service.getProduct().getPrice()) > 0) {
            throw new RuntimeException("Payment amount exceeds service price");
        }

        create(service.getCustomer().getId(), service.getPos(), service.getOs(), service.getProduct().getId(), paymentType, LocalDate.now());
        update(serviceId, value);
    }

}
