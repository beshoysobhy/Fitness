package com.fitness.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "food_diary_items")
public class FoodDiaryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private UserAccount user;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Food food;

    @Column(nullable = false)
    private LocalDate diaryDate;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal grams;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCalories;

    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }

    public Long getId() { return id; }

    public UserAccount getUser() { return user; }

    public void setUser(UserAccount user) { this.user = user; }

    public Food getFood() { return food; }

    public void setFood(Food food) { this.food = food; }

    public LocalDate getDiaryDate() { return diaryDate; }

    public void setDiaryDate(LocalDate diaryDate) { this.diaryDate = diaryDate; }

    public BigDecimal getGrams() { return grams; }

    public void setGrams(BigDecimal grams) { this.grams = grams; }

    public BigDecimal getTotalCalories() { return totalCalories; }

    public void setTotalCalories(BigDecimal totalCalories) { this.totalCalories = totalCalories; }

    public Instant getCreatedAt() { return createdAt; }
}