package com.shmamsa.dto;

import java.math.BigDecimal;
import java.time.Instant;
import com.shmamsa.model.UserProfile;

public record ProfileResponse(
        BigDecimal height,
        BigDecimal currentWeight,
        BigDecimal targetWeight,
        String activityLevel,
        Integer calorieGoal,
        Instant updatedAt
) {
    public static ProfileResponse empty() {
        return new ProfileResponse(null, null, null, null, null, null);
    }

    public static ProfileResponse from(UserProfile profile) {
        return new ProfileResponse(
                profile.getHeight(),
                profile.getCurrentWeight(),
                profile.getTargetWeight(),
                profile.getActivityLevel(),
                profile.getCalorieGoal(),
                profile.getUpdatedAt()
        );
    }
}
