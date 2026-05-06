package com.fitness.controller;

import com.fitness.dto.FoodRequest;
import com.fitness.dto.FoodResponse;
import com.fitness.service.FoodService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    @GetMapping
    public List<FoodResponse> getFoods(@RequestParam(required = false) String search) {
        return foodService.getFoods(search);
    }

    @PostMapping
    public FoodResponse create(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody FoodRequest request
    ) {
        return foodService.create(authorizationHeader, request);
    }

    @PutMapping("/{id}")
    public FoodResponse update(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id,
            @Valid @RequestBody FoodRequest request
    ) {
        return foodService.update(authorizationHeader, id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long id
    ) {
        foodService.delete(authorizationHeader, id);
    }
}