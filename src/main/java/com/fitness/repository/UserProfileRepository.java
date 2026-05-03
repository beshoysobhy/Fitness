package com.shmamsa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.shmamsa.model.UserProfile;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUserId(Long userId);
}
