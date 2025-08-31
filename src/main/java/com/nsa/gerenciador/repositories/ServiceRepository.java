package com.nsa.gerenciador.repositories;

import com.nsa.gerenciador.entities.ServiceDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceDB, UUID> {
    Optional<ServiceDB> findByPos(String pos);
    Optional<List<ServiceDB>> findByCustomerId(Long customerId);
}
