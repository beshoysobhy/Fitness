package com.fitness.controller;

import com.fitness.service.AuthService;
import com.fitness.model.UserAccount;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import com.fitness.dto.PhotoRequest;
import com.fitness.dto.PhotoResponse;
import com.fitness.model.PhotoType;
import com.fitness.service.PhotoService;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {
    private final AuthService authService;
    private final PhotoService photoService;

    public PhotoController(AuthService authService, PhotoService photoService) {
        this.authService = authService;
        this.photoService = photoService;
    }

    @GetMapping
    public Map<PhotoType, PhotoResponse> getPhotos(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return photoService.getPhotos(user);
    }

    @PutMapping("/{type}")
    public PhotoResponse savePhoto(@RequestHeader("Authorization") String authorizationHeader,
                                   @PathVariable String type,
                                   @Valid @RequestBody PhotoRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return photoService.savePhoto(user, type, request);
    }
}
