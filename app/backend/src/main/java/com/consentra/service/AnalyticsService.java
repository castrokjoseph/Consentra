package com.consentra.service;

import com.consentra.dto.response.AnalyticsResponse;
import com.consentra.entity.Activity;
import com.consentra.entity.ActivityLog;
import com.consentra.entity.Reminder;
import com.consentra.entity.Session;
import com.consentra.entity.Streak;
import com.consentra.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final ActivityRepository activityRepository;
    private final ActivityLogRepository activityLogRepository;
    private final StreakRepository streakRepository;
    private final SessionRepository sessionRepository;
    private final ReminderRepository reminderRepository;

    @Transactional(readOnly = true)
    public AnalyticsResponse getAnalytics(UUID userId) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);

        List<Activity> activities = activityRepository.findActiveByUserId(userId);
        List<Streak> streaks = streakRepository.findActiveStreaksByUserId(userId);
        List<ActivityLog> weekLogs = activityLogRepository.findByUserIdAndDateRange(userId, weekStart, weekEnd);

        Instant weekStartInstant = weekStart.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant weekEndInstant = weekEnd.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<Session> weekSessions = sessionRepository.findByUserIdAndDateRange(userId, weekStartInstant, weekEndInstant);
        List<Reminder> reminders = reminderRepository.findActiveByUserId(userId);

        AnalyticsResponse.Overview overview = buildOverview(activities, streaks, weekLogs, weekSessions);
        List<AnalyticsResponse.DailyConsistency> weeklyConsistency = buildWeeklyConsistency(
                userId, activities, weekStart, weekEnd, weekSessions);
        List<AnalyticsResponse.ActivityInsight> topActivities = buildTopActivities(activities, weekLogs, streaks);
        AnalyticsResponse.FocusStats focusStats = buildFocusStats(weekSessions);
        AnalyticsResponse.WellnessStats wellnessStats = buildWellnessStats(reminders, weekLogs);

        return AnalyticsResponse.builder()
                .overview(overview)
                .weeklyConsistency(weeklyConsistency)
                .topActivities(topActivities)
                .focusStats(focusStats)
                .wellnessStats(wellnessStats)
                .build();
    }

    private AnalyticsResponse.Overview buildOverview(
            List<Activity> activities,
            List<Streak> streaks,
            List<ActivityLog> weekLogs,
            List<Session> weekSessions
    ) {
        int currentBest = streaks.stream().mapToInt(Streak::getCurrentStreak).max().orElse(0);
        int allTimeBest = streaks.stream().mapToInt(Streak::getLongestStreak).max().orElse(0);
        int completedThisWeek = (int) weekLogs.stream().filter(l -> Boolean.TRUE.equals(l.getCompleted())).count();
        int totalPossible = activities.size() * 7;
        double weeklyRate = totalPossible > 0 ? (completedThisWeek * 100.0 / totalPossible) : 0;

        int focusMinutes = weekSessions.stream()
                .filter(s -> "completed".equals(s.getStatus()))
                .mapToInt(s -> s.getActualDurationMinutes() != null ? s.getActualDurationMinutes() : 0)
                .sum();

        return AnalyticsResponse.Overview.builder()
                .totalActivities(activities.size())
                .activeStreaks((int) streaks.stream().filter(s -> s.getCurrentStreak() > 0).count())
                .currentBestStreak(currentBest)
                .allTimeBestStreak(allTimeBest)
                .weeklyCompletionRate(Math.round(weeklyRate * 10) / 10.0)
                .totalFocusMinutesThisWeek(focusMinutes)
                .completedLogsThisWeek(completedThisWeek)
                .build();
    }

    private List<AnalyticsResponse.DailyConsistency> buildWeeklyConsistency(
            UUID userId,
            List<Activity> activities,
            LocalDate weekStart,
            LocalDate weekEnd,
            List<Session> weekSessions
    ) {
        List<AnalyticsResponse.DailyConsistency> days = new ArrayList<>();
        int totalActivities = activities.size();

        for (LocalDate date = weekStart; !date.isAfter(weekEnd); date = date.plusDays(1)) {
            List<ActivityLog> dayLogs = activityLogRepository.findByUserIdAndDate(userId, date);
            int completed = (int) dayLogs.stream().filter(l -> Boolean.TRUE.equals(l.getCompleted())).count();

            Instant dayStart = date.atStartOfDay().toInstant(ZoneOffset.UTC);
            Instant dayEnd = date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
            int focusMinutes = weekSessions.stream()
                    .filter(s -> "completed".equals(s.getStatus()))
                    .filter(s -> s.getStartedAt().isAfter(dayStart) && s.getStartedAt().isBefore(dayEnd))
                    .mapToInt(s -> s.getActualDurationMinutes() != null ? s.getActualDurationMinutes() : 0)
                    .sum();

            double percentage = totalActivities > 0 ? (completed * 100.0 / totalActivities) : 0;
            days.add(AnalyticsResponse.DailyConsistency.builder()
                    .day(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .date(date.toString())
                    .completed(completed)
                    .total(totalActivities)
                    .percentage(Math.round(percentage * 10) / 10.0)
                    .focusMinutes(focusMinutes)
                    .build());
        }
        return days;
    }

    private List<AnalyticsResponse.ActivityInsight> buildTopActivities(
            List<Activity> activities,
            List<ActivityLog> weekLogs,
            List<Streak> streaks
    ) {
        Map<UUID, Streak> streakMap = streaks.stream()
                .collect(Collectors.toMap(s -> s.getActivity().getId(), s -> s, (a, b) -> a));

        return activities.stream()
                .map(activity -> {
                    UUID id = activity.getId();
                    List<ActivityLog> activityLogs = weekLogs.stream()
                            .filter(l -> l.getActivity().getId().equals(id))
                            .toList();
                    int completions = (int) activityLogs.stream()
                            .filter(l -> Boolean.TRUE.equals(l.getCompleted())).count();
                    int minutes = activityLogs.stream()
                            .mapToInt(l -> l.getDurationMinutes() != null ? l.getDurationMinutes() : 0)
                            .sum();
                    Streak streak = streakMap.get(id);

                    return AnalyticsResponse.ActivityInsight.builder()
                            .activityId(id.toString())
                            .title(activity.getTitle())
                            .color(activity.getColor())
                            .currentStreak(streak != null ? streak.getCurrentStreak() : 0)
                            .completionsThisWeek(completions)
                            .totalMinutesThisWeek(minutes)
                            .build();
                })
                .sorted(Comparator.comparingInt(AnalyticsResponse.ActivityInsight::getCompletionsThisWeek).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    private AnalyticsResponse.FocusStats buildFocusStats(List<Session> weekSessions) {
        List<Session> completed = weekSessions.stream()
                .filter(s -> "completed".equals(s.getStatus()))
                .toList();

        int totalMinutes = completed.stream()
                .mapToInt(s -> s.getActualDurationMinutes() != null ? s.getActualDurationMinutes() : 0)
                .sum();
        int avg = completed.isEmpty() ? 0 : totalMinutes / completed.size();
        int pomodoroCount = (int) completed.stream()
                .filter(s -> "pomodoro".equals(s.getSessionType()))
                .count();

        return AnalyticsResponse.FocusStats.builder()
                .sessionsThisWeek(completed.size())
                .totalFocusMinutes(totalMinutes)
                .averageSessionMinutes(avg)
                .pomodoroSessions(pomodoroCount)
                .build();
    }

    private AnalyticsResponse.WellnessStats buildWellnessStats(List<Reminder> reminders, List<ActivityLog> weekLogs) {
        int wellnessReminders = (int) reminders.stream()
                .filter(r -> isWellnessReminder(r.getReminderType()))
                .count();

        int hydrationLogs = (int) weekLogs.stream()
                .filter(l -> l.getActivity().getCategory() != null
                        && l.getActivity().getCategory().equalsIgnoreCase("wellness"))
                .count();

        return AnalyticsResponse.WellnessStats.builder()
                .activeReminders(reminders.size())
                .wellnessReminders(wellnessReminders)
                .hydrationLogsThisWeek(hydrationLogs)
                .build();
    }

    private boolean isWellnessReminder(String type) {
        if (type == null) return false;
        return type.equalsIgnoreCase("wellness")
                || type.equalsIgnoreCase("hydration")
                || type.equalsIgnoreCase("stretch")
                || type.equalsIgnoreCase("break");
    }
}
