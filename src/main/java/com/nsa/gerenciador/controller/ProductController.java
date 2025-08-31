package com.nsa.gerenciador.controller;

import com.nsa.gerenciador.entities.ProductDB;
import com.nsa.gerenciador.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;

@Controller("productController")
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService service;

    public ResponseEntity<ProductDB> create(String name, Double price) {
        return ResponseEntity.ok(service.create(name, BigDecimal.valueOf(price)));
    }

    public ResponseEntity<ProductDB> update(Long id, String name, Double price) {
        return ResponseEntity.ok(service.update(id, name, BigDecimal.valueOf(price)));
    }

    public ResponseEntity<Void> delete(Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
