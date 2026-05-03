package com.fitness.service;

import com.fitness.exception.ApiException;
import com.fitness.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import com.fitness.dto.PhotoRequest;
import com.fitness.dto.PhotoResponse;
import com.fitness.model.PhotoType;
import com.fitness.model.ProgressPhoto;
import com.fitness.repository.ProgressPhotoRepository;

@Service
public class PhotoService {
    private final ProgressPhotoRepository photoRepository;

    public PhotoService(ProgressPhotoRepository photoRepository) {
        this.photoRepository = photoRepository;
    }

    @Transactional(readOnly = true)
    public Map<PhotoType, PhotoResponse> getPhotos(UserAccount user) {
        List<ProgressPhoto> photos = photoRepository.findByUserId(user.getId());
        Map<PhotoType, PhotoResponse> result = new EnumMap<>(PhotoType.class);
        photos.forEach(photo -> result.put(photo.getType(), PhotoResponse.from(photo)));
        return result;
    }

    @Transactional
    public PhotoResponse savePhoto(UserAccount user, String type, PhotoRequest request) {
        PhotoType photoType;
        try {
            photoType = PhotoType.valueOf(type.trim().toUpperCase());
        } catch (Exception ex) {
            throw ApiException.badRequest("Photo type must be BEFORE or AFTER");
        }

        if (!request.dataUrl().startsWith("data:image/")) {
            throw ApiException.badRequest("Photo must be sent as image Data URL");
        }

        ProgressPhoto photo = photoRepository.findByUserIdAndType(user.getId(), photoType).orElseGet(() -> {
            ProgressPhoto created = new ProgressPhoto();
            created.setUser(user);
            created.setType(photoType);
            return created;
        });
        photo.setDataUrl(request.dataUrl());
        return PhotoResponse.from(photoRepository.save(photo));
    }
}
