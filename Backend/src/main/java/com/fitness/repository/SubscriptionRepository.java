package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.fitness.model.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findFirstByUserIdAndStatusOrderByStartedAtDesc(Long userId, String status);
    List<Subscription> findByUserIdOrderByStartedAtDesc(Long userId);
    List<Subscription> findAllByOrderByStartedAtDesc();
    boolean existsByUserIdAndPackageNameIgnoreCaseAndStatus(Long userId, String packageName, String status);
    int countByPackageNameIgnoreCaseAndStatus(String packageName, String status);
}
