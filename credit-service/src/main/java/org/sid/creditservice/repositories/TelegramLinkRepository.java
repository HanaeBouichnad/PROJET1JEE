package org.sid.creditservice.repositories;

import org.sid.creditservice.entities.TelegramLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TelegramLinkRepository extends JpaRepository<TelegramLink, Long> {
    Optional<TelegramLink> findByUsername(String username);
    void deleteByUsername(String username);
}