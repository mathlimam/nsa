package com.nsa.gerenciador.repositories;

import com.nsa.gerenciador.entities.ServicePaymentDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PaymentsRepository extends JpaRepository<ServicePaymentDB, UUID> {
}
