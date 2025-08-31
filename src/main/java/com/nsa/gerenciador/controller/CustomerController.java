package com.nsa.gerenciador.controller;

import com.nsa.gerenciador.entities.CustomerDB;
import com.nsa.gerenciador.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService service;

    public ResponseEntity<CustomerDB> create(String name, String telephone){
        return ResponseEntity.ok(service.create(name, telephone));
    }

    public ResponseEntity<CustomerDB> update(Long customerId, String name, String telephone){
        return ResponseEntity.ok(service.update(customerId, name, telephone));
    }

    public ResponseEntity<Void> delete(Long customerId){
        service.delete(customerId);
        return ResponseEntity.noContent().build();
    }
}
