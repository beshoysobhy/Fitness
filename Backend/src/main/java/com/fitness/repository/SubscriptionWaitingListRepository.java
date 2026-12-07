package com.fitness.repository;

import com.fitness.model.SubscriptionWaitingList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubscriptionWaitingListRepository extends JpaRepository<SubscriptionWaitingList, Long> {

    List<SubscriptionWaitingList> findByUserIdOrderByJoinedAtDesc(Long userId);

    boolean existsByUserIdAndPackageNameAndStatus(Long userId, String packageName, String status);

    int countByPackageNameAndStatus(String packageName, String status);

    // first person on the waiting list for a given package
    Optional<SubscriptionWaitingList> findFirstByPackageNameAndStatusOrderByPositionAsc(
            String packageName, String status);

    @Query("SELECT MAX(w.position) FROM SubscriptionWaitingList w WHERE w.packageName = :pkg AND w.status = 'WAITING'")
    Optional<Integer> findMaxPositionByPackageName(@Param("pkg") String packageName);

    List<SubscriptionWaitingList> findAllByOrderByPackageNameAscPositionAsc();
}
