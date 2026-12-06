package com.fitness.controller;

import com.fitness.dto.CalorieResultResponse;
import com.fitness.dto.FoodResponse;
import com.fitness.dto.PlanResponse;
import com.fitness.exception.ApiException;
import com.fitness.service.FoodService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// MR-11: food list now read from the database via FoodService instead of a hard-coded static list
@RestController
@RequestMapping("/api")
public class PlanController {

    private final FoodService foodService;

    public PlanController(FoodService foodService) {
        this.foodService = foodService;
    }

    private static final List<PlanResponse> PLANS = List.of(
            new PlanResponse("gain-muscle", "Gain Muscle", "workout", "muscle-gain", "beginner", 60, "gainM.html", "photo/gain muscle.jpeg"),
            new PlanResponse("lose-fat-workout", "Lose Fats", "workout", "weight-loss", "intermediate", 30, "losefat.html", "photo/lose fats.jpeg"),
            new PlanResponse("gain-lose", "Gain Muscle & Lose Fats", "workout", "gain-lose", "advanced", 60, "gainlose.html", "photo/gl fats.jpeg"),
            new PlanResponse("stay-fit-meal", "STAY FIT", "meal", "stay-fit", "easy", 30, "mealfit.html", "photo/stay fit meal.jpeg"),
            new PlanResponse("lose-fat-meal", "Lose Fats Meal", "meal", "lose-fat", "easy", 60, "meallose.html", "photo/lose fats meal.jpeg")
    );

    @GetMapping("/plans")
    public List<PlanResponse> getPlans() {
        return PLANS;
    }

    @GetMapping("/calories/calculate")
    public CalorieResultResponse calculate(@RequestParam String food,
                                           @RequestParam double grams) {
        if (grams <= 0) {
            throw ApiException.badRequest("grams must be greater than zero");
        }

        FoodResponse selected = foodService.getFoods(null).stream()
                .filter(item -> item.name().equalsIgnoreCase(food))
                .findFirst()
                .orElseThrow(() -> ApiException.notFound("Food item not found"));

        double caloriesPer100g = selected.caloriesPer100g().doubleValue();
        double total = caloriesPer100g * grams / 100.0;
        total = Math.round(total * 10.0) / 10.0;

        return new CalorieResultResponse(
                selected.name(),
                grams,
                caloriesPer100g,
                total
        );
    }
}
