package com.shmamsa.service;

import com.shmamsa.exception.ApiException;
import com.shmamsa.model.Role;
import com.shmamsa.model.UserAccount;
import com.shmamsa.security.AuthTokenGenerator;
import com.shmamsa.util.StringNormalizer;
import com.shmamsa.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import com.shmamsa.dto.AuthResponse;
import com.shmamsa.dto.LoginRequest;
import com.shmamsa.dto.RegisterRequest;
import com.shmamsa.dto.UserResponse;
import com.shmamsa.model.AuthSession;
import com.shmamsa.repository.AuthSessionRepository;

@Service
public class AuthService {
    private final UserAccountRepository userRepository;
    private final AuthSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthTokenGenerator tokenGenerator;

    public AuthService(UserAccountRepository userRepository,
                       AuthSessionRepository sessionRepository,
                       PasswordEncoder passwordEncoder,
                       AuthTokenGenerator tokenGenerator) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenGenerator = tokenGenerator;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = StringNormalizer.normalizeEmail(request.email());
        String username = StringNormalizer.cleanUsername(request.username());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.badRequest("This email is already registered");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw ApiException.badRequest("This username is already used");
        }

        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        UserAccount saved = userRepository.save(user);

        return createSession(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByEmailIgnoreCase(StringNormalizer.normalizeEmail(request.email()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid email or password");
        }

        return createSession(user);
    }

    @Transactional
    public void logout(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        sessionRepository.deleteByToken(token);
    }

    @Transactional(readOnly = true)
    public UserAccount requireUser(String authorizationHeader) {
        String token = extractToken(authorizationHeader);
        AuthSession session = sessionRepository.findByToken(token)
                .orElseThrow(() -> ApiException.unauthorized("You must sign in first"));

        if (session.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired. Please sign in again");
        }
        return session.getUser();
    }

    @Transactional(readOnly = true)
    public UserAccount requireAdmin(String authorizationHeader) {
        UserAccount user = requireUser(authorizationHeader);
        if (user.getRole() != Role.ADMIN) {
            throw ApiException.forbidden("Admin account required");
        }
        return user;
    }

    private AuthResponse createSession(UserAccount user) {
        AuthSession session = new AuthSession();
        session.setUser(user);
        session.setToken(tokenGenerator.generateToken());
        session.setExpiresAt(Instant.now().plusSeconds(60L * 60L * 24L * 7L));
        AuthSession saved = sessionRepository.save(session);
        return new AuthResponse(saved.getToken(), UserResponse.from(user));
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw ApiException.unauthorized("Missing Authorization header");
        }
        String prefix = "Bearer ";
        if (!authorizationHeader.startsWith(prefix)) {
            throw ApiException.unauthorized("Authorization header must start with Bearer");
        }
        String token = authorizationHeader.substring(prefix.length()).trim();
        if (token.isBlank()) {
            throw ApiException.unauthorized("Empty token");
        }
        return token;
    }
}
