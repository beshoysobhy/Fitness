package com.shmamsa.controller;

import com.shmamsa.service.AuthService;
import com.shmamsa.model.UserAccount;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.shmamsa.dto.WeightEntryRequest;
import com.shmamsa.dto.WeightEntryResponse;
import com.shmamsa.service.WeightService;

@RestController
@RequestMapping("/api/weights")
public class WeightController {
    private final AuthService authService;
    private final WeightService weightService;

    public WeightController(AuthService authService, WeightService weightService) {
        this.authService = authService;
        this.weightService = weightService;
    }

    @GetMapping
    public List<WeightEntryResponse> getEntries(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return weightService.getEntries(user);
    }

    @PostMapping
    public WeightEntryResponse saveEntry(@RequestHeader("Authorization") String authorizationHeader,
                                         @Valid @RequestBody WeightEntryRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return weightService.saveEntry(user, request);
    }

    @DeleteMapping("/{id}")
    public void deleteEntry(@RequestHeader("Authorization") String authorizationHeader,
                            @PathVariable Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);
        weightService.deleteEntry(user, id);
    }
}
