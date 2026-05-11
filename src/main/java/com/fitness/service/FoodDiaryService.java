package com.fitness.service;

import com.fitness.dto.FoodDiaryItemRequest;
import com.fitness.dto.FoodDiaryItemResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.Food;
import com.fitness.model.FoodDiaryItem;
import com.fitness.model.UserAccount;
import com.fitness.repository.FoodDiaryItemRepository;
import com.fitness.repository.FoodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class FoodDiaryService {

    private final FoodDiaryItemRepository diaryRepository;
    private final FoodRepository foodRepository;
    private final AuthService authService;

    public FoodDiaryService(
            FoodDiaryItemRepository diaryRepository,
            FoodRepository foodRepository,
            AuthService authService
    ) {
        this.diaryRepository = diaryRepository;
        this.foodRepository = foodRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public List<FoodDiaryItemResponse> getByDate(String authorizationHeader, LocalDate date) {
        UserAccount user = authService.requireUser(authorizationHeader);

        return diaryRepository.findByUserIdAndDiaryDateOrderByCreatedAtDesc(user.getId(), date)
                .stream()
                .map(FoodDiaryItemResponse::from)
                .toList();
    }

    @Transactional
    public FoodDiaryItemResponse add(String authorizationHeader, FoodDiaryItemRequest request) {
        UserAccount user = authService.requireUser(authorizationHeader);

        if (request.diaryDate().isAfter(LocalDate.now())) {
            throw ApiException.badRequest("Diary date cannot be in the future");
        }

        Food food = foodRepository.findById(request.foodId())
                .orElseThrow(() -> ApiException.notFound("Food not found"));

        BigDecimal totalCalories = food.getCaloriesPer100g()
                .multiply(request.grams())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        FoodDiaryItem item = new FoodDiaryItem();
        item.setUser(user);
        item.setFood(food);
        item.setDiaryDate(request.diaryDate());
        item.setGrams(request.grams());
        item.setTotalCalories(totalCalories);

        return FoodDiaryItemResponse.from(diaryRepository.save(item));
    }

    @Transactional
    public void delete(String authorizationHeader, Long id) {
        UserAccount user = authService.requireUser(authorizationHeader);

        FoodDiaryItem item = diaryRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Diary item not found"));

        if (!item.getUser().getId().equals(user.getId())) {
            throw ApiException.forbidden("You cannot delete another user's diary item");
        }

        diaryRepository.delete(item);
    }
}