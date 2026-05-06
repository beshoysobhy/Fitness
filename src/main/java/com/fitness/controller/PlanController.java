package com.fitness.controller;

import com.fitness.dto.CalorieResultResponse;
import com.fitness.dto.FoodResponse;
import com.fitness.dto.PlanResponse;
import com.fitness.exception.ApiException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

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
            new FoodResponse(1L, "Apple", BigDecimal.valueOf(52), BigDecimal.valueOf(0.3), BigDecimal.valueOf(14), BigDecimal.valueOf(0.2), "Fruit"),
            new FoodResponse(2L, "Banana", BigDecimal.valueOf(89), BigDecimal.valueOf(1.1), BigDecimal.valueOf(23), BigDecimal.valueOf(0.3), "Fruit"),
            new FoodResponse(3L, "Cooked Rice", BigDecimal.valueOf(130), BigDecimal.valueOf(2.7), BigDecimal.valueOf(28), BigDecimal.valueOf(0.3), "Carbs"),
            new FoodResponse(4L, "Chicken Breast", BigDecimal.valueOf(165), BigDecimal.valueOf(31), BigDecimal.valueOf(0), BigDecimal.valueOf(3.6), "Protein"),
            new FoodResponse(5L, "Egg", BigDecimal.valueOf(155), BigDecimal.valueOf(13), BigDecimal.valueOf(1.1), BigDecimal.valueOf(11), "Protein"),
            new FoodResponse(6L, "Oats", BigDecimal.valueOf(389), BigDecimal.valueOf(17), BigDecimal.valueOf(66), BigDecimal.valueOf(7), "Carbs"),
            new FoodResponse(7L, "Salmon", BigDecimal.valueOf(208), BigDecimal.valueOf(20), BigDecimal.valueOf(0), BigDecimal.valueOf(13), "Protein"),
            new FoodResponse(8L, "Broccoli", BigDecimal.valueOf(34), BigDecimal.valueOf(2.8), BigDecimal.valueOf(7), BigDecimal.valueOf(0.4), "Vegetable"),
            new FoodResponse(9L, "Lean Beef", BigDecimal.valueOf(250), BigDecimal.valueOf(26), BigDecimal.valueOf(0), BigDecimal.valueOf(15), "Protein"),
            new FoodResponse(10L, "Cooked Pasta", BigDecimal.valueOf(131), BigDecimal.valueOf(5), BigDecimal.valueOf(25), BigDecimal.valueOf(1.1), "Carbs")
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

        FoodResponse selected = FOODS.stream()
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