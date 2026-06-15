package com.consentra.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    private Overview overview;
    private List<DailyConsistency> weeklyConsistency;
    private List<ActivityInsight> topActivities;
    private FocusStats focusStats;
    private WellnessStats wellnessStats;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Overview {
        private int totalActivities;
        private int activeStreaks;
        private int currentBestStreak;
        private int allTimeBestStreak;
        private double weeklyCompletionRate;
        private int totalFocusMinutesThisWeek;
        private int completedLogsThisWeek;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DailyConsistency {
        private String day;
        private String date;
        private int completed;
        private int total;
        private double percentage;
        private int focusMinutes;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActivityInsight {
        private String activityId;
        private String title;
        private String color;
        private int currentStreak;
        private int completionsThisWeek;
        private int totalMinutesThisWeek;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FocusStats {
        private int sessionsThisWeek;
        private int totalFocusMinutes;
        private int averageSessionMinutes;
        private int pomodoroSessions;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WellnessStats {
        private int activeReminders;
        private int wellnessReminders;
        private int hydrationLogsThisWeek;
    }
}
