package com.fitness.repository;

import com.fitness.model.FoodDiaryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface FoodDiaryItemRepository extends JpaRepository<FoodDiaryItem, Long> {

    List<FoodDiaryItem> findByUserIdAndDiaryDateOrderByCreatedAtDesc(Long userId, LocalDate diaryDate);

    boolean existsByFoodId(Long foodId);
}