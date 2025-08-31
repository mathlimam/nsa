package com.nsa.gerenciador.repositories;

import com.nsa.gerenciador.entities.ProductDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<ProductDB, Long> {}
