package com.shmamsa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.shmamsa.model.WorkoutProgress;

public interface WorkoutProgressRepository extends JpaRepository<WorkoutProgress, Long> {
    Optional<WorkoutProgress> findByUserId(Long userId);
}
