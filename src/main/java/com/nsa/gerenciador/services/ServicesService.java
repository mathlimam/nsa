package com.nsa.gerenciador.services;

import com.nsa.gerenciador.entities.ServiceDB;
import com.nsa.gerenciador.entities.ServicePaymentDB;
import com.nsa.gerenciador.entities.enums.PaymentStatus;
import com.nsa.gerenciador.entities.enums.PaymentType;
import com.nsa.gerenciador.repositories.PaymentsRepository;
import com.nsa.gerenciador.repositories.ServiceRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServicesService {
    private final ServiceRepository repository;
    private final CustomerService customerService;
    private final ProductService productService;
    private final PaymentsRepository paymentsRepository;

    public ServiceDB create(Long customerId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date, Integer quantity) {
        var service = new ServiceDB();
        service.setPos(pos);
        service.setOs(os);
        service.setPaymentType(paymentType);
        service.setDate(date);
        service.setCustomer(customerService.findById(customerId));
        service.setProduct(productService.findById(productId));
        service.setQuantity(quantity);
        return repository.save(service);
    }

    public ServiceDB update(UUID serviceId, String pos, String os, Long productId, PaymentType paymentType, LocalDate date, Integer quantity) {
        var service = repository.findById(serviceId).orElseThrow(() -> new RuntimeException("Service not found"));
        if (productId != null && !productId.equals(service.getProduct().getId())) {
            service.setProduct(productService.findById(productId));
        }
        if (os != null && os != service.getOs()) service.setOs(os);
        if( pos != null && !pos.equals(service.getPos())) service.setPos(pos);
        if (paymentType != null && paymentType != service.getPaymentType()) service.setPaymentType(paymentType);
        if (date != null && !date.isEqual(service.getDate())) service.setDate(date);
        if( quantity != null && !quantity.equals(service.getQuantity())) service.setQuantity(quantity);
        return repository.save(service);
    }

    public void delete(UUID serviceId) {
        repository.deleteById(serviceId);
    }

    @Transactional
    public ServiceDB payService(UUID serviceId, BigDecimal amount, PaymentType method) {
        var s = repository.findById(serviceId).orElseThrow(() -> new RuntimeException("Serviço não encontrado"));
        if (s.getStatus() == PaymentStatus.QUITADO) throw new IllegalStateException("Serviço já quitado");
        if (amount.signum() <= 0) throw new IllegalArgumentException("Valor inválido");
        var balance = s.getTotalValue().subtract(s.getPaidValue());
        if (amount.compareTo(balance) > 0) amount = balance; // ou rejeita, se preferir

        var payment = new ServicePaymentDB();
        payment.setService(s);
        payment.setAmount(amount);
        payment.setMethod(method);
        paymentsRepository.save(payment);
        s.setPaidValue(s.getPaidValue().add(amount));
        s.setStatus(s.getPaidValue().compareTo(s.getTotalValue()) >= 0 ? PaymentStatus.QUITADO : PaymentStatus.PARCIAL);

        return repository.save(s);
    }

    public List<ServiceDB> listByCustomer(Long customerId) {
        return repository.findByCustomerId(customerId).orElseThrow();
    }


}
