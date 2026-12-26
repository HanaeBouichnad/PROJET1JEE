package org.sid.creditservice.repositories;

import org.sid.creditservice.entities.Credit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditRepository extends JpaRepository<Credit, String> {
    List<Credit> findByClientIdOrderByCreatedAtDesc(String clientId);
    List<Credit> findAllByOrderByCreatedAtDesc();
}