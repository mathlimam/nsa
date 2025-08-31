package com.nsa.gerenciador.services;

import com.nsa.gerenciador.entities.ProductDB;
import com.nsa.gerenciador.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository repository;

    public ProductDB create(String name, BigDecimal price) {
        ProductDB product = new ProductDB();
        product.setName(name);
        product.setPrice(price);
        return repository.save(product);
    }

    public ProductDB update(Long id, String name, BigDecimal price) {
        ProductDB product = findById(id);
        if (name != null) product.setName(name);
        if (price != null) product.setPrice(price);
        return repository.save(product);
    }

    public  void delete(Long id) {
        repository.deleteById(id);
    }

    ProductDB findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public List<ProductDB> findAll() {
        return repository.findAll();
    }
}
