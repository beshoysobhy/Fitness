package com.fitness.controller;

import com.fitness.service.AuthService;
import com.fitness.model.UserAccount;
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
import com.fitness.dto.WeightEntryRequest;
import com.fitness.dto.WeightEntryResponse;
import com.fitness.service.WeightService;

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
