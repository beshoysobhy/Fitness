package com.shmamsa.service;

import com.shmamsa.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import com.shmamsa.dto.WorkoutProgressResponse;
import com.shmamsa.model.WorkoutProgress;
import com.shmamsa.repository.WorkoutProgressRepository;

@Service
public class WorkoutService {
    private final WorkoutProgressRepository progressRepository;

    public WorkoutService(WorkoutProgressRepository progressRepository) {
        this.progressRepository = progressRepository;
    }

    @Transactional(readOnly = true)
    public WorkoutProgressResponse getProgress(UserAccount user) {
        WorkoutProgress progress = progressRepository.findByUserId(user.getId()).orElseGet(() -> defaultProgress(user));
        refreshStreakIfBroken(progress);
        return WorkoutProgressResponse.from(progress, null);
    }

    @Transactional
    public WorkoutProgressResponse completeWorkout(UserAccount user) {
        WorkoutProgress progress = progressRepository.findByUserId(user.getId()).orElseGet(() -> defaultProgress(user));
        refreshStreakIfBroken(progress);

        LocalDate today = LocalDate.now();
        if (today.equals(progress.getLastWorkoutDate())) {
            return WorkoutProgressResponse.from(progress, "Workout already marked for today");
        }

        if (progress.getCompleted() >= progress.getTotal()) {
            progress.setCompleted(0);
        }

        progress.setCompleted(progress.getCompleted() + 1);
        progress.setCurrentStreak(progress.getCurrentStreak() + 1);
        progress.setLastWorkoutDate(today);
        WorkoutProgress saved = progressRepository.save(progress);
        return WorkoutProgressResponse.from(saved, "Workout marked as complete");
    }

    @Transactional
    public WorkoutProgressResponse resetWeek(UserAccount user) {
        WorkoutProgress progress = progressRepository.findByUserId(user.getId()).orElseGet(() -> defaultProgress(user));
        progress.setCompleted(0);
        WorkoutProgress saved = progressRepository.save(progress);
        return WorkoutProgressResponse.from(saved, "Weekly workouts reset");
    }

    private WorkoutProgress defaultProgress(UserAccount user) {
        WorkoutProgress progress = new WorkoutProgress();
        progress.setUser(user);
        progress.setCompleted(0);
        progress.setTotal(7);
        progress.setCurrentStreak(0);
        return progress;
    }

    private void refreshStreakIfBroken(WorkoutProgress progress) {
        LocalDate last = progress.getLastWorkoutDate();
        if (last == null) {
            return;
        }
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDate today = LocalDate.now();
        if (!last.equals(today) && !last.equals(yesterday)) {
            progress.setCurrentStreak(0);
        }
    }
}
