package com.shmamsa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.shmamsa.model.ContactMessage;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
    long countByStatus(String status);
}
