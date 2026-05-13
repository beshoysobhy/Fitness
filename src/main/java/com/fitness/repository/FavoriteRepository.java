package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.fitness.model.Favorite;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Favorite> findByUserIdAndUrl(Long userId, String url);
    long countByUserId(Long userId);
    List<Favorite> findAllByOrderByCreatedAtDesc();
}
