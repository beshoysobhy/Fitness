package com.fitness.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.fitness.model.AuthSession;

public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {
    Optional<AuthSession> findByToken(String token);
    void deleteByToken(String token);
}
