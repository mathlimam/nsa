package com.nsa.gerenciador.repositories;

import com.nsa.gerenciador.entities.CustomerDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<CustomerDB, Long> {
}
