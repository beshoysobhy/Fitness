package com.fitness.config;

import com.fitness.model.Role;
import com.fitness.model.UserAccount;
import com.fitness.repository.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${fittrack.admin.email}")
    private String adminEmail;

    @Value("${fittrack.admin.password}")
    private String adminPassword;

    @Value("${fittrack.admin.username}")
    private String adminUsername;

    public DataSeeder(UserAccountRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        userRepository.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
            UserAccount admin = new UserAccount();
            admin.setUsername(adminUsername);
            admin.setEmail(adminEmail.toLowerCase());
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            return userRepository.save(admin);
        });
    }
}
