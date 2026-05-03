package com.shmamsa.dto;

import java.time.Instant;
import com.shmamsa.model.ContactMessage;

public record ContactResponse(
        Long id,
        String name,
        String email,
        String subject,
        String message,
        String status,
        Instant createdAt
) {
    public static ContactResponse from(ContactMessage entity) {
        return new ContactResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getSubject(),
                entity.getMessage(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
