package com.shmamsa.controller;

import com.shmamsa.exception.ApiException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import com.shmamsa.dto.CalorieResultResponse;
import com.shmamsa.dto.FoodResponse;
import com.shmamsa.dto.PlanResponse;

@RestController
@RequestMapping("/api")
public class PlanController {
    private static final List<PlanResponse> PLANS = List.of(
            new PlanResponse("gain-muscle", "Gain Muscle", "workout", "muscle-gain", "beginner", 60, "gainM.html", "photo/gain muscle.jpeg"),
            new PlanResponse("lose-fat-workout", "Lose Fats", "workout", "weight-loss", "intermediate", 30, "losefat.html", "photo/lose fats.jpeg"),
            new PlanResponse("gain-lose", "Gain Muscle & Lose Fats", "workout", "gain-lose", "advanced", 60, "gainlose.html", "photo/gl fats.jpeg"),
            new PlanResponse("stay-fit-meal", "STAY FIT", "meal", "stay-fit", "easy", 30, "mealfit.html", "photo/stay fit meal.jpeg"),
            new PlanResponse("lose-fat-meal", "Lose Fats Meal", "meal", "lose-fat", "easy", 60, "meallose.html", "photo/lose fats meal.jpeg")
    );

    private static final List<FoodResponse> FOODS = List.of(
            new FoodResponse("apple", "Apple", 52),
            new FoodResponse("banana", "Banana", 89),
            new FoodResponse("rice", "Cooked Rice", 130),
            new FoodResponse("chicken", "Chicken Breast", 165),
            new FoodResponse("egg", "Egg", 155),
            new FoodResponse("oats", "Oats", 389),
            new FoodResponse("salmon", "Salmon", 208),
            new FoodResponse("broccoli", "Broccoli", 34),
            new FoodResponse("beef", "Lean Beef", 250),
            new FoodResponse("pasta", "Cooked Pasta", 131)
    );

    @GetMapping("/plans")
    public List<PlanResponse> getPlans() {
        return PLANS;
    }

    @GetMapping("/foods")
    public List<FoodResponse> getFoods() {
        return FOODS;
    }

    @GetMapping("/calories/calculate")
    public CalorieResultResponse calculate(@RequestParam String food,
                                           @RequestParam double grams) {
        if (grams <= 0) {
            throw ApiException.badRequest("grams must be greater than zero");
        }
        FoodResponse selected = FOODS.stream()
                .filter(item -> item.key().equalsIgnoreCase(food) || item.name().equalsIgnoreCase(food))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Food item not found"));

        double total = selected.caloriesPer100g() * grams / 100.0;
        total = Math.round(total * 10.0) / 10.0;
        return new CalorieResultResponse(selected.name(), grams, selected.caloriesPer100g(), total);
    }
}
