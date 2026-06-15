package com.consentra.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private LocalDate date;
    private OverviewStats overview;
    private List<TodayActivity> todayActivities;
    private List<StreakSummary> topStreaks;
    private List<UpcomingReminder> upcomingReminders;
    private WeeklyProgress weeklyProgress;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverviewStats {
        private Integer totalActivities;
        private Integer completedToday;
        private Integer pendingToday;
        private Integer currentStreaks;
        private Integer longestStreak;
        private Integer totalFocusMinutesToday;
        private Double weeklyConsistency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TodayActivity {
        private ActivityResponse activity;
        private Boolean completedToday;
        private Integer durationToday;
        private Integer currentStreak;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StreakSummary {
        private String activityId;
        private String activityTitle;
        private String activityIcon;
        private String activityColor;
        private Integer currentStreak;
        private Integer longestStreak;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpcomingReminder {
        private String reminderId;
        private String title;
        private String message;
        private String scheduledTime;
        private String activityTitle;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WeeklyProgress {
        private List<DayProgress> days;
        private Integer totalCompleted;
        private Integer totalExpected;
        private Double consistencyPercentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DayProgress {
        private LocalDate date;
        private String dayName;
        private Integer completed;
        private Integer expected;
        private Boolean isToday;
    }
}
