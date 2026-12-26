package org.sid.creditservice.repositories;

import org.sid.creditservice.entities.LinkCode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LinkCodeRepository extends JpaRepository<LinkCode, String> {
    void deleteByUsername(String username);
}