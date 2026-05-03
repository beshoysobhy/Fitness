package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.fitness.model.UserProfile;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    Optional<UserProfile> findByUserId(Long userId);
}
