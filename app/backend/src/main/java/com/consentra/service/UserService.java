package com.consentra.service;

import com.consentra.dto.request.UpdateSettingsRequest;
import com.consentra.dto.request.UpdateUserRequest;
import com.consentra.dto.response.UserResponse;
import com.consentra.entity.User;
import com.consentra.entity.UserSettings;
import com.consentra.exception.ApiException;
import com.consentra.repository.UserRepository;
import com.consentra.security.ClerkApiClient;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ClerkApiClient clerkApiClient;

    @Transactional
    public User getOrCreateUser(ClerkUserPrincipal principal) {
        return userRepository.findByClerkUserIdWithSettings(principal.getClerkUserId())
                .orElseGet(() -> createUserFromClerk(principal));
    }

    @Transactional
    public User createUserFromClerk(ClerkUserPrincipal principal) {
        log.info("Creating new user from Clerk: {}", principal.getClerkUserId());

        String email = principal.getEmail();
        String firstName = principal.getFirstName();
        String lastName = principal.getLastName();
        String imageUrl = principal.getImageUrl();

        // Clerk session tokens don't include email/name by default, so fetch
        // them from the Clerk Backend API when missing.
        if (email == null) {
            ClerkApiClient.ClerkUserDetails details = clerkApiClient.fetchUser(principal.getClerkUserId());
            if (details != null) {
                email = details.getEmail();
                if (firstName == null) firstName = details.getFirstName();
                if (lastName == null) lastName = details.getLastName();
                if (imageUrl == null) imageUrl = details.getImageUrl();
            }
        }

        if (email == null) {
            // Fallback so the NOT NULL constraint is satisfied even if Clerk lookup fails.
            email = principal.getClerkUserId() + "@users.consentra.app";
        }

        String username = generateUsername(email, principal.getClerkUserId());

        User user = User.builder()
                .clerkUserId(principal.getClerkUserId())
                .email(email)
                .username(username)
                .fullName(buildFullName(firstName, lastName))
                .profileImageUrl(imageUrl)
                .build();

        UserSettings settings = UserSettings.builder()
                .user(user)
                .build();
        user.setSettings(settings);

        return userRepository.save(user);
    }

    public User getUserById(UUID userId) {
        return userRepository.findActiveById(userId)
                .orElseThrow(() -> ApiException.notFound("User", userId.toString()));
    }

    public User getUserByClerkId(String clerkUserId) {
        return userRepository.findByClerkUserId(clerkUserId)
                .orElseThrow(() -> ApiException.notFound("User"));
    }

    public UserResponse getCurrentUser(ClerkUserPrincipal principal) {
        User user = getOrCreateUser(principal);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateUser(ClerkUserPrincipal principal, UpdateUserRequest request) {
        User user = getOrCreateUser(principal);

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getTimezone() != null) user.setTimezone(request.getTimezone());
        if (request.getIsPublicProfile() != null) user.setIsPublicProfile(request.getIsPublicProfile());

        user = userRepository.save(user);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateSettings(ClerkUserPrincipal principal, UpdateSettingsRequest request) {
        User user = getOrCreateUser(principal);
        UserSettings settings = user.getSettings();
        if (settings == null) {
            settings = UserSettings.builder().user(user).build();
            user.setSettings(settings);
        }

        if (request.getTheme() != null) settings.setTheme(request.getTheme());
        if (request.getNotificationEnabled() != null) settings.setNotificationEnabled(request.getNotificationEnabled());
        if (request.getReminderSound() != null) settings.setReminderSound(request.getReminderSound());
        if (request.getWeeklyReportEnabled() != null) settings.setWeeklyReportEnabled(request.getWeeklyReportEnabled());
        if (request.getAiInsightsEnabled() != null) settings.setAiInsightsEnabled(request.getAiInsightsEnabled());
        if (request.getPublicActivityDefault() != null) settings.setPublicActivityDefault(request.getPublicActivityDefault());
        if (request.getHydrationGoalMl() != null) settings.setHydrationGoalMl(request.getHydrationGoalMl());
        if (request.getDailyFocusGoalMinutes() != null) settings.setDailyFocusGoalMinutes(request.getDailyFocusGoalMinutes());

        user = userRepository.save(user);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse completeOnboarding(ClerkUserPrincipal principal) {
        User user = getOrCreateUser(principal);
        user.setOnboardingCompleted(true);
        user = userRepository.save(user);
        return UserResponse.from(user);
    }

    private String generateUsername(String email, String clerkUserId) {
        String base = (email != null ? email.split("@")[0] : clerkUserId)
                .replaceAll("[^a-zA-Z0-9]", "")
                .toLowerCase();

        if (base.isBlank()) {
            base = "user";
        }
        if (base.length() > 40) {
            base = base.substring(0, 40);
        }

        String username = base;
        int counter = 1;
        while (userRepository.existsByUsername(username)) {
            username = base + counter++;
        }
        return username;
    }

    private String buildFullName(String firstName, String lastName) {
        StringBuilder name = new StringBuilder();
        if (firstName != null) {
            name.append(firstName);
        }
        if (lastName != null) {
            if (name.length() > 0) name.append(" ");
            name.append(lastName);
        }
        return name.length() > 0 ? name.toString() : null;
    }
}
