package com.fitness.service;

import com.fitness.dto.AdminFavoriteResponse;
import com.fitness.dto.AdminSummaryResponse;
import com.fitness.dto.AdminSubscriptionResponse;
import com.fitness.dto.AdminWeightEntryResponse;
import com.fitness.dto.ContactResponse;
import com.fitness.dto.UserResponse;
import com.fitness.exception.ApiException;
import com.fitness.model.ContactMessage;
import com.fitness.model.Role;
import com.fitness.model.UserAccount;
import com.fitness.repository.ContactMessageRepository;
import com.fitness.repository.FavoriteRepository;
import com.fitness.repository.SubscriptionRepository;
import com.fitness.repository.UserAccountRepository;
import com.fitness.repository.WeightEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final AuthService authService;
    private final UserAccountRepository userRepository;
    private final ContactMessageRepository contactMessageRepository;
    private final FavoriteRepository favoriteRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final WeightEntryRepository weightEntryRepository;

    public AdminService(
            AuthService authService,
            UserAccountRepository userRepository,
            ContactMessageRepository contactMessageRepository,
            FavoriteRepository favoriteRepository,
            SubscriptionRepository subscriptionRepository,
            WeightEntryRepository weightEntryRepository
    ) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.contactMessageRepository = contactMessageRepository;
        this.favoriteRepository = favoriteRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.weightEntryRepository = weightEntryRepository;
    }

    public AdminSummaryResponse getSummary(String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);

        long usersCount = userRepository.countByActiveTrue();
        long contactMessagesCount = contactMessageRepository.count();
        long newContactMessagesCount = contactMessageRepository.countByStatus("NEW");
        long favoritesCount = favoriteRepository.count();
        long subscriptionsCount = subscriptionRepository.count();
        long weightEntriesCount = weightEntryRepository.count();

        return new AdminSummaryResponse(
                usersCount,
                contactMessagesCount,
                newContactMessagesCount,
                favoritesCount,
                subscriptionsCount,
                weightEntriesCount
        );
    }

    public List<UserResponse> getUsers(String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);

        return userRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    public List<ContactResponse> getMessages(String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);

        return contactMessageRepository.findAll()
                .stream()
                .map(ContactResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminSubscriptionResponse> getSubscriptions(String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);

        return subscriptionRepository.findAllByOrderByStartedAtDesc()
                .stream()
                .map(AdminSubscriptionResponse::from)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<AdminFavoriteResponse> getFavorites(String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);

        return favoriteRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(AdminFavoriteResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminWeightEntryResponse> getWeightEntries(String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);

        return weightEntryRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(AdminWeightEntryResponse::from)
                .toList();
    }

    @Transactional
    public void disableUser(String authorizationHeader, Long userId) {
        UserAccount admin = authService.requireAdmin(authorizationHeader);

        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        if (admin.getId().equals(user.getId())) {
            throw ApiException.badRequest("Admin cannot disable his own account");
        }

        user.setActive(false);
        userRepository.save(user);
    }

    @Transactional
    public void enableUser(String authorizationHeader, Long userId) {
        authService.requireAdmin(authorizationHeader);

        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        user.setActive(true);
        userRepository.save(user);
    }

    @Transactional
    public void makeAdmin(String authorizationHeader, Long userId) {
        authService.requireAdmin(authorizationHeader);

        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        user.setRole(Role.ADMIN);
        userRepository.save(user);
    }

    @Transactional
    public void makeUser(String authorizationHeader, Long userId) {
        UserAccount admin = authService.requireAdmin(authorizationHeader);

        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        if (admin.getId().equals(user.getId())) {
            throw ApiException.badRequest("Admin cannot remove his own admin role");
        }

        user.setRole(Role.USER);
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(String authorizationHeader, Long userId) {
        UserAccount admin = authService.requireAdmin(authorizationHeader);

        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        if (admin.getId().equals(user.getId())) {
            throw ApiException.badRequest("Admin cannot delete his own account");
        }

        /*
         * Soft delete:
         * بدل ما نمسح المستخدم من الداتابيز نهائيًا ونكسر العلاقات مع الجداول التانية،
         * بنقفل الحساب فقط.
         */
        user.setActive(false);
        userRepository.save(user);
    }

    @Transactional
    public void updateMessageStatus(String authorizationHeader, Long messageId, String status) {
        authService.requireAdmin(authorizationHeader);

        ContactMessage message = contactMessageRepository.findById(messageId)
                .orElseThrow(() -> ApiException.notFound("Message not found"));

        String cleanedStatus = status.trim().toUpperCase();

        if (!cleanedStatus.equals("NEW")
                && !cleanedStatus.equals("READ")
                && !cleanedStatus.equals("CLOSED")) {
            throw ApiException.badRequest("Invalid message status. Allowed values: NEW, READ, CLOSED");
        }

        message.setStatus(cleanedStatus);
        contactMessageRepository.save(message);
    }
}