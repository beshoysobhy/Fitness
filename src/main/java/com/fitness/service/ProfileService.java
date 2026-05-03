package com.fitness.service;

import com.fitness.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fitness.dto.ProfileRequest;
import com.fitness.dto.ProfileResponse;
import com.fitness.model.UserProfile;
import com.fitness.repository.UserProfileRepository;

@Service
public class ProfileService {
    private final UserProfileRepository profileRepository;

    public ProfileService(UserProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UserAccount user) {
        return profileRepository.findByUserId(user.getId())
                .map(ProfileResponse::from)
                .orElse(ProfileResponse.empty());
    }

    @Transactional
    public ProfileResponse saveProfile(UserAccount user, ProfileRequest request) {
        UserProfile profile = profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            UserProfile created = new UserProfile();
            created.setUser(user);
            return created;
        });

        profile.setHeight(request.height());
        profile.setCurrentWeight(request.currentWeight());
        profile.setTargetWeight(request.targetWeight());
        profile.setActivityLevel(request.activityLevel());
        profile.setCalorieGoal(request.calorieGoal());
        return ProfileResponse.from(profileRepository.save(profile));
    }
}
