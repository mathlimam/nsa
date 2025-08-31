package com.nsa.gerenciador.services;

import com.nsa.gerenciador.entities.CustomerDB;
import com.nsa.gerenciador.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository repository;

    //TODO: Change to use DTOs instead of entity directly
    public CustomerDB create(String name, String telephone){
        var customer = new CustomerDB();
        customer.setName(name);
        customer.setTelephone(telephone);
        return repository.save(customer);
    }

    public CustomerDB update(Long id, String name, String telephone){
        var customer = findById(id);
        if(name != null) customer.setName(name);
        if(telephone != null) customer.setTelephone(telephone);

        return repository.save(customer);
    }

    CustomerDB findById(Long id){
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    public List<CustomerDB> findAll(){
        return repository.findAll();
    }

    public void delete(Long id){
        repository.deleteById(id);
    }
}
