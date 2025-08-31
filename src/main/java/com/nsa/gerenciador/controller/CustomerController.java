package com.nsa.gerenciador.controller;

import com.nsa.gerenciador.config.SseBroker;
import com.nsa.gerenciador.entities.CustomerDB;
import com.nsa.gerenciador.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService service;
    private final SseBroker broker;

    @GetMapping
    public ResponseEntity<List<CustomerDB>> list(){
        return ResponseEntity.ok(service.findAll());
    }

    @PostMapping
    public ResponseEntity<CustomerDTO> create(@RequestBody CreateCustomer req){
        var s = service.create(req.name(), req.telephone());
        var dto = toDTO(s);
        broker.send("customer-created", dto);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerDTO> update(@PathVariable Long id, @RequestBody CreateCustomer req){
        var s = service.update(id, req.name(), req.telephone());
        var dto = toDTO(s);
        broker.send("customer-updated", dto);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        broker.send("customer-deleted", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private CustomerDTO toDTO(CustomerDB c) {
        return new CustomerDTO(c.getId(), c.getName(), c.getTelephone());
    }

    public record CustomerDTO(Long id, String name, String phone) {}
    record CreateCustomer(String name, String telephone){ }
}
