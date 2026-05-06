package com.fitness.controller;

import com.fitness.dto.FoodDiaryItemRequest;
import com.fitness.dto.FoodDiaryItemResponse;
import com.fitness.service.FoodDiaryService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/food-diary")
public class FoodDiaryController {

    private final FoodDiaryService foodDiaryService;

    public FoodDiaryController(FoodDiaryService foodDiaryService) {
        this.foodDiaryService = foodDiaryService;
    }

    @GetMapping
    public List<FoodDiaryItemResponse> getByDate(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam LocalDate date
    ) {
        return foodDiaryService.getByDate(authorizationHeader, date);
    }

    @PostMapping
    public FoodDiaryItemResponse add(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody FoodDiaryItemRequest request
    ) {
        return foodDiaryService.add(authorizationHeader, request);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        foodDiaryService.delete(authorizationHeader, id);
    }
}