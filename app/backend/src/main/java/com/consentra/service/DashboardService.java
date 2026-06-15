package com.consentra.service;

import com.consentra.dto.response.ActivityResponse;
import com.consentra.dto.response.DashboardResponse;
import com.consentra.entity.*;
import com.consentra.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ActivityRepository activityRepository;
    private final ActivityLogRepository activityLogRepository;
    private final StreakRepository streakRepository;
    private final ReminderRepository reminderRepository;
    private final SessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(UUID userId) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = today.with(DayOfWeek.SUNDAY);

        List<Activity> activities = activityRepository.findActiveByUserId(userId);
        List<ActivityLog> todayLogs = activityLogRepository.findByUserIdAndDate(userId, today);
        List<Streak> streaks = streakRepository.findActiveStreaksByUserId(userId);
        List<Reminder> reminders = reminderRepository.findActiveByUserId(userId);

        Map<UUID, ActivityLog> todayLogMap = todayLogs.stream()
                .collect(Collectors.toMap(log -> log.getActivity().getId(), log -> log, (a, b) -> a));

        List<DashboardResponse.TodayActivity> todayActivities = activities.stream()
                .map(activity -> {
                    ActivityLog log = todayLogMap.get(activity.getId());
                    Streak streak = activity.getStreak();
                    return DashboardResponse.TodayActivity.builder()
                            .activity(ActivityResponse.from(activity, false))
                            .completedToday(log != null && Boolean.TRUE.equals(log.getCompleted()))
                            .durationToday(log != null ? log.getDurationMinutes() : null)
                            .currentStreak(streak != null ? streak.getCurrentStreak() : 0)
                            .build();
                })
                .collect(Collectors.toList());

        int completedToday = (int) todayActivities.stream()
                .filter(DashboardResponse.TodayActivity::getCompletedToday)
                .count();

        List<DashboardResponse.StreakSummary> topStreaks = streaks.stream()
                .sorted((a, b) -> b.getCurrentStreak().compareTo(a.getCurrentStreak()))
                .limit(5)
                .map(streak -> DashboardResponse.StreakSummary.builder()
                        .activityId(streak.getActivity().getId().toString())
                        .activityTitle(streak.getActivity().getTitle())
                        .activityIcon(streak.getActivity().getIcon())
                        .activityColor(streak.getActivity().getColor())
                        .currentStreak(streak.getCurrentStreak())
                        .longestStreak(streak.getLongestStreak())
                        .build())
                .collect(Collectors.toList());

        List<DashboardResponse.UpcomingReminder> upcomingReminders = reminders.stream()
                .limit(5)
                .map(reminder -> DashboardResponse.UpcomingReminder.builder()
                        .reminderId(reminder.getId().toString())
                        .title(reminder.getTitle())
                        .message(reminder.getMessage())
                        .scheduledTime(reminder.getScheduledTime() != null ? reminder.getScheduledTime().toString() : null)
                        .activityTitle(reminder.getActivity() != null ? reminder.getActivity().getTitle() : null)
                        .build())
                .collect(Collectors.toList());

        DashboardResponse.WeeklyProgress weeklyProgress = calculateWeeklyProgress(userId, activities, weekStart, weekEnd, today);

        Integer maxCurrentStreak = streakRepository.findMaxCurrentStreakByUserId(userId);
        Integer maxLongestStreak = streakRepository.findMaxLongestStreakByUserId(userId);

        Long focusMinutesToday = sessionRepository.sumDurationByUserIdAndDateRange(
                userId,
                today.atStartOfDay().toInstant(java.time.ZoneOffset.UTC),
                today.plusDays(1).atStartOfDay().toInstant(java.time.ZoneOffset.UTC)
        );

        DashboardResponse.OverviewStats overview = DashboardResponse.OverviewStats.builder()
                .totalActivities(activities.size())
                .completedToday(completedToday)
                .pendingToday(activities.size() - completedToday)
                .currentStreaks(streaks.size())
                .longestStreak(maxLongestStreak != null ? maxLongestStreak : 0)
                .totalFocusMinutesToday(focusMinutesToday != null ? focusMinutesToday.intValue() : 0)
                .weeklyConsistency(weeklyProgress.getConsistencyPercentage())
                .build();

        return DashboardResponse.builder()
                .date(today)
                .overview(overview)
                .todayActivities(todayActivities)
                .topStreaks(topStreaks)
                .upcomingReminders(upcomingReminders)
                .weeklyProgress(weeklyProgress)
                .build();
    }

    private DashboardResponse.WeeklyProgress calculateWeeklyProgress(
            UUID userId, 
            List<Activity> activities, 
            LocalDate weekStart, 
            LocalDate weekEnd,
            LocalDate today
    ) {
        List<DashboardResponse.DayProgress> days = new ArrayList<>();
        int totalCompleted = 0;
        int totalExpected = 0;

        for (LocalDate date = weekStart; !date.isAfter(weekEnd); date = date.plusDays(1)) {
            List<ActivityLog> dayLogs = activityLogRepository.findByUserIdAndDate(userId, date);
            int completed = (int) dayLogs.stream()
                    .filter(log -> Boolean.TRUE.equals(log.getCompleted()))
                    .count();
            int expected = activities.size();

            days.add(DashboardResponse.DayProgress.builder()
                    .date(date)
                    .dayName(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                    .completed(completed)
                    .expected(expected)
                    .isToday(date.equals(today))
                    .build());

            if (!date.isAfter(today)) {
                totalCompleted += completed;
                totalExpected += expected;
            }
        }

        double consistency = totalExpected > 0 ? (double) totalCompleted / totalExpected * 100 : 0;

        return DashboardResponse.WeeklyProgress.builder()
                .days(days)
                .totalCompleted(totalCompleted)
                .totalExpected(totalExpected)
                .consistencyPercentage(Math.round(consistency * 100.0) / 100.0)
                .build();
    }
}
