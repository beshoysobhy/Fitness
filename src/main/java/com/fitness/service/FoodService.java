package com.fitness.service;

import com.fitness.dto.FoodRequest;
import com.fitness.dto.FoodResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.Food;
import com.fitness.repository.FoodRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodService {

    private final FoodRepository foodRepository;
    private final AuthService authService;

    public FoodService(FoodRepository foodRepository, AuthService authService) {
        this.foodRepository = foodRepository;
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

        food.setName(request.name().trim());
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
        foodRepository.deleteById(id);
    }
}