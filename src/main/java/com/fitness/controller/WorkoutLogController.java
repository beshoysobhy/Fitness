package com.fitness.controller;

import com.fitness.dto.WorkoutLogRequest;
import com.fitness.dto.WorkoutLogResponse;
import com.fitness.service.WorkoutLogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workout-logs")
public class WorkoutLogController {

    private final WorkoutLogService workoutLogService;

    public WorkoutLogController(WorkoutLogService workoutLogService) {
        this.workoutLogService = workoutLogService;
    }

    @GetMapping
    public List<WorkoutLogResponse> getMyWorkoutLogs(
            @RequestHeader("Authorization") String authorizationHeader
    ) {
        return workoutLogService.getMyWorkoutLogs(authorizationHeader);
    }

    @PostMapping
    public WorkoutLogResponse addWorkoutLog(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody WorkoutLogRequest request
    ) {
        return workoutLogService.addWorkoutLog(authorizationHeader, request);
    }

    @DeleteMapping("/{id}")
    public void deleteWorkoutLog(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        workoutLogService.deleteWorkoutLog(authorizationHeader, id);
    }
}