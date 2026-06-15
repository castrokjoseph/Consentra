package com.consentra.dto.response;

import com.consentra.entity.User;
import com.consentra.entity.UserSettings;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String username;
    private String email;
    private String fullName;
    private String profileImageUrl;
    private String bio;
    private String timezone;
    private String language;
    private Boolean onboardingCompleted;
    private Boolean isPublicProfile;
    private Boolean isVerified;
    private String accountStatus;
    private SettingsResponse settings;
    private Instant createdAt;

    public static UserResponse from(User user) {
        UserResponseBuilder builder = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .profileImageUrl(user.getProfileImageUrl())
                .bio(user.getBio())
                .timezone(user.getTimezone())
                .language(user.getLanguage())
                .onboardingCompleted(user.getOnboardingCompleted())
                .isPublicProfile(user.getIsPublicProfile())
                .isVerified(user.getIsVerified())
                .accountStatus(user.getAccountStatus())
                .createdAt(user.getCreatedAt());

        if (user.getSettings() != null) {
            builder.settings(SettingsResponse.from(user.getSettings()));
        }

        return builder.build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SettingsResponse {
        private String theme;
        private Boolean notificationEnabled;
        private String reminderSound;
        private Boolean weeklyReportEnabled;
        private Boolean aiInsightsEnabled;
        private Boolean publicActivityDefault;
        private Integer hydrationGoalMl;
        private Integer dailyFocusGoalMinutes;

        public static SettingsResponse from(UserSettings settings) {
            return SettingsResponse.builder()
                    .theme(settings.getTheme())
                    .notificationEnabled(settings.getNotificationEnabled())
                    .reminderSound(settings.getReminderSound())
                    .weeklyReportEnabled(settings.getWeeklyReportEnabled())
                    .aiInsightsEnabled(settings.getAiInsightsEnabled())
                    .publicActivityDefault(settings.getPublicActivityDefault())
                    .hydrationGoalMl(settings.getHydrationGoalMl())
                    .dailyFocusGoalMinutes(settings.getDailyFocusGoalMinutes())
                    .build();
        }
    }
}
