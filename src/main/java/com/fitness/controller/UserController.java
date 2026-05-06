package com.fitness.controller;

import com.fitness.dto.UpdateAccountRequest;
import com.fitness.dto.UserResponse;
import com.fitness.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/me")
    public UserResponse updateMe(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody UpdateAccountRequest request
    ) {
        return userService.updateMe(authorizationHeader, request);
    }

    @DeleteMapping("/me")
    public void deleteMe(@RequestHeader("Authorization") String authorizationHeader) {
        userService.deleteMe(authorizationHeader);
    }
}