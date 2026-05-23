package com.fitness.config;

import com.fitness.model.Food;
import com.fitness.model.Role;
import com.fitness.model.UserAccount;
import com.fitness.repository.FoodRepository;
import com.fitness.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserAccountRepository userRepository;
    private final FoodRepository foodRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${fittrack.admin.email}")
    private String adminEmail;

    @Value("${fittrack.admin.password}")
    private String adminPassword;

    @Value("${fittrack.admin.username}")
    private String adminUsername;

    public DataSeeder(
            UserAccountRepository userRepository,
            FoodRepository foodRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.foodRepository = foodRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedFoods();
    }

    private void seedAdmin() {
        userRepository.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
            UserAccount admin = new UserAccount();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail.toLowerCase());
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            return userRepository.save(admin);
        });
    }

    private void seedFoods() {
        saveFoodIfMissing("Chicken Breast", "165", "31", "0", "3.6", "Protein");
        saveFoodIfMissing("Rice", "130", "2.7", "28", "0.3", "Carbs");
        saveFoodIfMissing("Egg", "155", "13", "1.1", "11", "Protein");
        saveFoodIfMissing("Banana", "89", "1.1", "23", "0.3", "Fruit");
        saveFoodIfMissing("Apple", "52", "0.3", "14", "0.2", "Fruit");
        saveFoodIfMissing("Oats", "389", "16.9", "66.3", "6.9", "Carbs");
        saveFoodIfMissing("Tuna", "132", "28", "0", "1.3", "Protein");
        saveFoodIfMissing("Greek Yogurt", "59", "10", "3.6", "0.4", "Dairy");
        saveFoodIfMissing("Potato", "77", "2", "17", "0.1", "Carbs");
        saveFoodIfMissing("Avocado", "160", "2", "9", "15", "Fats");
    }

    private void saveFoodIfMissing(
            String name,
            String calories,
            String protein,
            String carbs,
            String fat,
            String category
    ) {
        if (foodRepository.existsByNameIgnoreCase(name)) {
            return;
        }

        Food food = new Food();
        food.setName(name);
        food.setCaloriesPer100g(new BigDecimal(calories));
        food.setProteinPer100g(new BigDecimal(protein));
        food.setCarbsPer100g(new BigDecimal(carbs));
        food.setFatPer100g(new BigDecimal(fat));
        food.setCategory(category);

        foodRepository.save(food);
    }
}