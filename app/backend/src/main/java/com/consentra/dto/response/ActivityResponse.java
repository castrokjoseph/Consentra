package com.consentra.dto.response;

import com.consentra.entity.Activity;
import com.consentra.entity.SubActivity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityResponse {

    private UUID id;
    private String title;
    private String description;
    private String icon;
    private String color;
    private String category;
    private String goalType;
    private Integer targetDurationMinutes;
    private Integer targetFrequency;
    private String frequencyType;
    private String recurrenceRule;
    private Boolean isArchived;
    private Boolean isPublic;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer displayOrder;
    private List<SubActivityResponse> subActivities;
    private StreakInfo streak;
    private Instant createdAt;
    private Instant updatedAt;

    public static ActivityResponse from(Activity activity) {
        return from(activity, false);
    }

    public static ActivityResponse from(Activity activity, boolean includeSubActivities) {
        ActivityResponseBuilder builder = ActivityResponse.builder()
                .id(activity.getId())
                .title(activity.getTitle())
                .description(activity.getDescription())
                .icon(activity.getIcon())
                .color(activity.getColor())
                .category(activity.getCategory())
                .goalType(activity.getGoalType())
                .targetDurationMinutes(activity.getTargetDurationMinutes())
                .targetFrequency(activity.getTargetFrequency())
                .frequencyType(activity.getFrequencyType())
                .recurrenceRule(activity.getRecurrenceRule())
                .isArchived(activity.getIsArchived())
                .isPublic(activity.getIsPublic())
                .startDate(activity.getStartDate())
                .endDate(activity.getEndDate())
                .displayOrder(activity.getDisplayOrder())
                .createdAt(activity.getCreatedAt())
                .updatedAt(activity.getUpdatedAt());

        if (includeSubActivities && activity.getSubActivities() != null) {
            builder.subActivities(activity.getSubActivities().stream()
                    .filter(s -> s.getDeletedAt() == null)
                    .map(SubActivityResponse::from)
                    .collect(Collectors.toList()));
        }

        if (activity.getStreak() != null) {
            builder.streak(StreakInfo.builder()
                    .currentStreak(activity.getStreak().getCurrentStreak())
                    .longestStreak(activity.getStreak().getLongestStreak())
                    .streakStatus(activity.getStreak().getStreakStatus())
                    .build());
        }

        return builder.build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubActivityResponse {
        private UUID id;
        private String title;
        private String description;
        private String icon;
        private String color;
        private Integer targetDurationMinutes;
        private Integer targetFrequency;
        private Integer displayOrder;
        private Boolean isArchived;

        public static SubActivityResponse from(SubActivity subActivity) {
            return SubActivityResponse.builder()
                    .id(subActivity.getId())
                    .title(subActivity.getTitle())
                    .description(subActivity.getDescription())
                    .icon(subActivity.getIcon())
                    .color(subActivity.getColor())
                    .targetDurationMinutes(subActivity.getTargetDurationMinutes())
                    .targetFrequency(subActivity.getTargetFrequency())
                    .displayOrder(subActivity.getDisplayOrder())
                    .isArchived(subActivity.getIsArchived())
                    .build();
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StreakInfo {
        private Integer currentStreak;
        private Integer longestStreak;
        private String streakStatus;
    }
}
