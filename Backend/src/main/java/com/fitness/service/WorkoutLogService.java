package com.fitness.service;

import com.fitness.dto.WorkoutLogRequest;
import com.fitness.dto.WorkoutLogResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.UserAccount;
import com.fitness.model.WorkoutLog;
import com.fitness.repository.WorkoutLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class WorkoutLogService {

    private final WorkoutLogRepository workoutLogRepository;
    private final AuthService authService;

    public WorkoutLogService(
            WorkoutLogRepository workoutLogRepository,
            AuthService authService
    ) {
        this.workoutLogRepository = workoutLogRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<WorkoutLogResponse> getMyWorkoutLogs(String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);

        return workoutLogRepository.findByUserIdOrderByWorkoutDateDescCreatedAtDesc(user.getId())
                .stream()
                .map(WorkoutLogResponse::from)
                .toList();
    }

    @Transactional
    public WorkoutLogResponse addWorkoutLog(String authorizationHeader, WorkoutLogRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);

        if (request.workoutDate().isAfter(LocalDate.now())) {
            throw ApiException.badRequest("Workout date cannot be in the future");
        }

        WorkoutLog log = new WorkoutLog();
        log.setUser(user);
        log.setWorkoutName(request.workoutName().trim());
        log.setWorkoutDate(request.workoutDate());
        log.setDurationMinutes(request.durationMinutes());
        log.setCaloriesBurned(request.caloriesBurned());
        log.setNotes(request.notes());

        WorkoutLog saved = workoutLogRepository.save(log);

        return WorkoutLogResponse.from(saved);
    }

    @Transactional
    public void deleteWorkoutLog(String authorizationHeader, Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);

        WorkoutLog log = workoutLogRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Workout log not found"));

        if (!log.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot delete another user's workout log");
        }

        workoutLogRepository.delete(log);
    }
}