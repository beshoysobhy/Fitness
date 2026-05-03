package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.fitness.model.PhotoType;
import com.fitness.model.ProgressPhoto;

public interface ProgressPhotoRepository extends JpaRepository<ProgressPhoto, Long> {
    List<ProgressPhoto> findByUserId(Long userId);
    Optional<ProgressPhoto> findByUserIdAndType(Long userId, PhotoType type);
}
