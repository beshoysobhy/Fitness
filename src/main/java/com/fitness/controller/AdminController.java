package com.fitness.controller;

import com.fitness.dto.AdminSummaryResponse;
import com.fitness.dto.ContactResponse;
import com.fitness.dto.UserResponse;
import com.fitness.service.AdminService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/summary")
    public AdminSummaryResponse getSummary(
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return adminService.getSummary(authorizationHeader);
    }

    @GetMapping("/users")
    public List<UserResponse> getUsers(
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return adminService.getUsers(authorizationHeader);
    }

    @GetMapping("/messages")
    public List<ContactResponse> getMessages(
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return adminService.getMessages(authorizationHeader);
    }

    @PutMapping("/users/{id}/disable")
    public void disableUser(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        adminService.disableUser(authorizationHeader, id);
    }

    @PutMapping("/users/{id}/enable")
    public void enableUser(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        adminService.enableUser(authorizationHeader, id);
    }

    @PutMapping("/users/{id}/make-admin")
    public void makeAdmin(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        adminService.makeAdmin(authorizationHeader, id);
    }

    @PutMapping("/users/{id}/make-user")
    public void makeUser(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        adminService.makeUser(authorizationHeader, id);
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        adminService.deleteUser(authorizationHeader, id);
    }

    @PutMapping("/messages/{id}/status")
    public void updateMessageStatus(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id,
            @RequestParam String status
    ) {
        adminService.updateMessageStatus(authorizationHeader, id, status);
    }
}