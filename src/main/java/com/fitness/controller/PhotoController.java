package com.shmamsa.controller;

import com.shmamsa.service.AuthService;
import com.shmamsa.model.UserAccount;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import com.shmamsa.dto.PhotoRequest;
import com.shmamsa.dto.PhotoResponse;
import com.shmamsa.model.PhotoType;
import com.shmamsa.service.PhotoService;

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
