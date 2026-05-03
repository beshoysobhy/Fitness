package com.shmamsa.service;

import com.shmamsa.exception.ApiException;
import com.shmamsa.service.ProfileService;
import com.shmamsa.dto.ProfileRequest;
import com.shmamsa.repository.UserProfileRepository;
import com.shmamsa.model.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.shmamsa.dto.WeightEntryRequest;
import com.shmamsa.dto.WeightEntryResponse;
import com.shmamsa.model.WeightEntry;
import com.shmamsa.repository.WeightEntryRepository;

@Service
public class WeightService {
    private final WeightEntryRepository weightRepository;
    private final UserProfileRepository profileRepository;

    public WeightService(WeightEntryRepository weightRepository, UserProfileRepository profileRepository) {
        this.weightRepository = weightRepository;
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public List<WeightEntryResponse> getEntries(UserAccount user) {
        return weightRepository.findByUserIdOrderByEntryDateAsc(user.getId()).stream()
                .map(WeightEntryResponse::from)
                .toList();
    }

    @Transactional
    public WeightEntryResponse saveEntry(UserAccount user, WeightEntryRequest request) {
        WeightEntry entry = weightRepository.findByUserIdAndEntryDate(user.getId(), request.date()).orElseGet(() -> {
            WeightEntry created = new WeightEntry();
            created.setUser(user);
            created.setEntryDate(request.date());
            return created;
        });
        entry.setWeight(request.weight());

        profileRepository.findByUserId(user.getId()).ifPresent(profile -> {
            profile.setCurrentWeight(request.weight());
            profileRepository.save(profile);
        });

        return WeightEntryResponse.from(weightRepository.save(entry));
    }

    @Transactional
    public void deleteEntry(UserAccount user, Long id) {
        WeightEntry entry = weightRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Weight entry not found"));
        if (!entry.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot delete this entry");
        }
        weightRepository.delete(entry);
    }
}
