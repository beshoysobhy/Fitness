package com.shmamsa.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.shmamsa.model.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findFirstByUserIdAndStatusOrderByStartedAtDesc(Long userId, String status);
    List<Subscription> findByUserIdOrderByStartedAtDesc(Long userId);
}
