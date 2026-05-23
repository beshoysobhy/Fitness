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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.fitness.dto.FavoriteRequest;
import com.fitness.dto.FavoriteResponse;
import com.fitness.dto.FavoriteToggleResponse;
import com.fitness.service.FavoriteService;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final AuthService authService;
    private final FavoriteService favoriteService;

    public FavoriteController(AuthService authService, FavoriteService favoriteService) {
        this.authService = authService;
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public List<FavoriteResponse> getFavorites(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return favoriteService.getFavorites(user);
    }

    @PostMapping("/toggle")
    public FavoriteToggleResponse toggleFavorite(@RequestHeader("Authorization") String authorizationHeader,
                                                 @Valid @RequestBody FavoriteRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return favoriteService.toggleFavorite(user, request);
    }

    @DeleteMapping("/{id}")
    public void removeFavorite(@RequestHeader("Authorization") String authorizationHeader,
                               @PathVariable Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);
        favoriteService.removeFavorite(user, id);
    }

    @DeleteMapping("/by-url")
    public void removeByUrl(@RequestHeader("Authorization") String authorizationHeader,
                            @RequestParam String url) {
        UserAccount user = authService.requireUser(authorizationHeader);
        favoriteService.removeByUrl(user, url);
    }
}
