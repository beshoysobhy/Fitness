package com.fitness.service;

import com.fitness.dto.FoodRequest;
import com.fitness.dto.FoodResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.Food;
import com.fitness.repository.FoodDiaryItemRepository;
import com.fitness.repository.FoodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodService {

    private final FoodRepository foodRepository;
    private final FoodDiaryItemRepository foodDiaryItemRepository;
    private final AuthService authService;

    public FoodService(FoodRepository foodRepository,
                       FoodDiaryItemRepository foodDiaryItemRepository,
                       AuthService authService) {
        this.foodRepository = foodRepository;
        this.foodDiaryItemRepository = foodDiaryItemRepository;
        this.authService = authService;
    }

    public List<FoodResponse> getFoods(String search) {
        List<Food> foods = (search == null || search.isBlank())
                ? foodRepository.findAll()
                : foodRepository.findByNameContainingIgnoreCaseOrderByNameAsc(search);

        return foods.stream().map(FoodResponse::from).toList();
    }

    @Transactional
    public FoodResponse create(String authorizationHeader, FoodRequest request) {
        authService.requireAdmin(authorizationHeader);

        if (foodRepository.existsByNameIgnoreCase(request.name())) {
            throw ApiException.badRequest("Food already exists");
        }

        Food food = new Food();
        food.setName(request.name().trim());
        food.setCaloriesPer100g(request.caloriesPer100g());
        food.setProteinPer100g(request.proteinPer100g());
        food.setCarbsPer100g(request.carbsPer100g());
        food.setFatPer100g(request.fatPer100g());
        food.setCategory(request.category());

        return FoodResponse.from(foodRepository.save(food));
    }

    @Transactional
    public FoodResponse update(String authorizationHeader, Long id, FoodRequest request) {
        authService.requireAdmin(authorizationHeader);

        Food food = foodRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Food not found"));

        // MR-02: check duplicate name against a *different* food item
        String newName = request.name().trim();
        if (!newName.equalsIgnoreCase(food.getName()) && foodRepository.existsByNameIgnoreCase(newName)) {
            throw ApiException.badRequest("Another food with that name already exists");
        }

        food.setName(newName);
        food.setCaloriesPer100g(request.caloriesPer100g());
        food.setProteinPer100g(request.proteinPer100g());
        food.setCarbsPer100g(request.carbsPer100g());
        food.setFatPer100g(request.fatPer100g());
        food.setCategory(request.category());

        return FoodResponse.from(foodRepository.save(food));
    }

    @Transactional
    public void delete(String authorizationHeader, Long id) {
        authService.requireAdmin(authorizationHeader);

        if (!foodRepository.existsById(id)) {
            throw ApiException.notFound("Food not found");
        }

        // MR-01: prevent 500 when food is referenced in diary items
        if (foodDiaryItemRepository.existsByFoodId(id)) {
            throw ApiException.badRequest("Cannot delete food that is referenced in food diary entries");
        }

        foodRepository.deleteById(id);
    }
}