package com.shmamsa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.shmamsa.model.PhotoType;
import com.shmamsa.model.ProgressPhoto;

public interface ProgressPhotoRepository extends JpaRepository<ProgressPhoto, Long> {
    List<ProgressPhoto> findByUserId(Long userId);
    Optional<ProgressPhoto> findByUserIdAndType(Long userId, PhotoType type);
}
