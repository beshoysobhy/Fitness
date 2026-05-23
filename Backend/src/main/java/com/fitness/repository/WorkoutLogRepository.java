package com.fitness.repository;

import com.fitness.model.WorkoutLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {

    List<WorkoutLog> findByUserIdOrderByWorkoutDateDescCreatedAtDesc(Long userId);

    long countByUserId(Long userId);
}