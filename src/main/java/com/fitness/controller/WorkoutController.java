package com.shmamsa.controller;

import com.shmamsa.service.AuthService;
import com.shmamsa.model.UserAccount;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.shmamsa.dto.WorkoutProgressResponse;
import com.shmamsa.service.WorkoutService;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {
    private final AuthService authService;
    private final WorkoutService workoutService;

    public WorkoutController(AuthService authService, WorkoutService workoutService) {
        this.authService = authService;
        this.workoutService = workoutService;
    }

    @GetMapping("/progress")
    public WorkoutProgressResponse getProgress(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return workoutService.getProgress(user);
    }

    @PostMapping("/complete")
    public WorkoutProgressResponse completeWorkout(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return workoutService.completeWorkout(user);
    }

    @PostMapping("/reset-week")
    public WorkoutProgressResponse resetWeek(@RequestHeader("Authorization") String authorizationHeader) {
        UserAccount user = authService.requireUser(authorizationHeader);
        return workoutService.resetWeek(user);
    }
}
