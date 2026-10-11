package com.fitness.service;

import com.fitness.dto.*;
import com.fitness.exception.ApiException;
import com.fitness.model.PasswordResetToken;
import com.fitness.model.Role;
import com.fitness.model.UserAccount;
import com.fitness.repository.PasswordResetTokenRepository;
import com.fitness.security.AuthTokenGenerator;
import com.fitness.util.StringNormalizer;
import com.fitness.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import com.fitness.model.AuthSession;
import com.fitness.repository.AuthSessionRepository;

@Service
public class AuthService {
    private final UserAccountRepository userRepository;
    private final AuthSessionRepository sessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthTokenGenerator tokenGenerator;
    private final PasswordResetTokenRepository resetTokenRepository;

    public AuthService(UserAccountRepository userRepository,
                       AuthSessionRepository sessionRepository,
                       PasswordEncoder passwordEncoder,
                       AuthTokenGenerator tokenGenerator,
                       PasswordResetTokenRepository resetTokenRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenGenerator = tokenGenerator;
        this.resetTokenRepository = resetTokenRepository;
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
        if (!user.isActive()) {
            throw ApiException.forbidden("This account is disabled");
        }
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

        if (!session.getUser().isActive()) {
            throw ApiException.forbidden("This account is disabled");
        }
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

    @Transactional
    public void changePassword(String authorizationHeader, ChangePasswordRequest request) {
        UserAccount user = requireUser(authorizationHeader);

        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("Old password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        String email = StringNormalizer.normalizeEmail(request.email());

        UserAccount user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No account found with this email"));

        String token = tokenGenerator.generateToken();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUser(user);
        resetToken.setToken(token);

        resetTokenRepository.save(resetToken);

        return new ForgotPasswordResponse(
                "Reset token created successfully. In real projects this token is sent by email.",
                token
        );
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = resetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> ApiException.badRequest("Invalid reset token"));

        if (resetToken.isUsed()) {
            throw ApiException.badRequest("Reset token already used");
        }

        if (resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw ApiException.badRequest("Reset token expired");
        }

        UserAccount user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);
    }
}
