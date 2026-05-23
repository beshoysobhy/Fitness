package com.fitness.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.fitness.dto.ContactRequest;
import com.fitness.dto.ContactResponse;
import com.fitness.model.ContactMessage;
import com.fitness.repository.ContactMessageRepository;

@Service
public class ContactService {
    private final ContactMessageRepository contactRepository;

    public ContactService(ContactMessageRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    @Transactional
    public ContactResponse create(ContactRequest request) {
        ContactMessage message = new ContactMessage();
        message.setName(request.name().trim());
        message.setEmail(request.email().trim().toLowerCase());
        message.setSubject(request.subject().trim());
        message.setMessage(request.message().trim());
        return ContactResponse.from(contactRepository.save(message));
    }

    @Transactional(readOnly = true)
    public List<ContactResponse> getAll() {
        return contactRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(ContactResponse::from)
                .toList();
    }
}
