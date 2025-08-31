package com.nsa.gerenciador.controller;

import com.nsa.gerenciador.config.SseBroker;
import com.nsa.gerenciador.entities.ProductDB;
import com.nsa.gerenciador.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Controller("productController")
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService service;
    private final SseBroker broker;

    @GetMapping
    public ResponseEntity<List<ProductDB>> list(){
        return ResponseEntity.ok(service.findAll());
    }

    @PostMapping
    public ResponseEntity<ProductDTO> create(@RequestBody createProduct req){
        var s = service.create(req.name(), BigDecimal.valueOf(req.price()));
        var dto = toDTO(s);
        broker.send("product-created", dto);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> update(@PathVariable Long id, @RequestBody createProduct req){
        var s = service.update(id, req.name(), BigDecimal.valueOf(req.price()));
        var dto = toDTO(s);
        broker.send("product-updated", dto);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        broker.send("product-deleted", id);
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ProductDTO toDTO(ProductDB p) {
        return new ProductDTO(p.getId(), p.getName(), p.getPrice());
    }

    record createProduct(String name, Double price){ }
    public record ProductDTO(Long id, String name, java.math.BigDecimal price) {}
}
