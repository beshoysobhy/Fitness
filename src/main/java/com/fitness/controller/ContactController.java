package com.shmamsa.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.shmamsa.dto.ContactRequest;
import com.shmamsa.dto.ContactResponse;
import com.shmamsa.service.ContactService;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ContactResponse create(@Valid @RequestBody ContactRequest request) {
        return contactService.create(request);
    }
}
