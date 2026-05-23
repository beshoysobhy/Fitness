package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fitness.model.ContactMessage;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
    long countByStatus(String status);
}
