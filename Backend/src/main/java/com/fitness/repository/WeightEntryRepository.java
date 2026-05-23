package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.fitness.model.WeightEntry;

public interface WeightEntryRepository extends JpaRepository<WeightEntry, Long> {
    List<WeightEntry> findByUserIdOrderByEntryDateAsc(Long userId);
    Optional<WeightEntry> findByUserIdAndEntryDate(Long userId, LocalDate entryDate);
    List<WeightEntry> findAllByOrderByUpdatedAtDesc();
}
