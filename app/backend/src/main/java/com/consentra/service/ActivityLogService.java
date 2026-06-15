package com.consentra.service;

import com.consentra.dto.request.LogActivityRequest;
import com.consentra.dto.response.ActivityLogResponse;
import com.consentra.entity.*;
import com.consentra.exception.ApiException;
import com.consentra.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final ActivityRepository activityRepository;
    private final SubActivityRepository subActivityRepository;
    private final StreakRepository streakRepository;

    public List<ActivityLogResponse> getLogsForDate(UUID userId, LocalDate date) {
        return activityLogRepository.findByUserIdAndDate(userId, date).stream()
                .map(ActivityLogResponse::from)
                .collect(Collectors.toList());
    }

    public List<ActivityLogResponse> getLogsForDateRange(UUID userId, LocalDate startDate, LocalDate endDate) {
        return activityLogRepository.findByUserIdAndDateRange(userId, startDate, endDate).stream()
                .map(ActivityLogResponse::from)
                .collect(Collectors.toList());
    }

    public Page<ActivityLogResponse> getLogsForActivity(UUID activityId, Pageable pageable) {
        return activityLogRepository.findByActivityId(activityId, pageable)
                .map(ActivityLogResponse::from);
    }

    @Transactional
    public ActivityLogResponse logActivity(UUID activityId, LogActivityRequest request, User user) {
        Activity activity = activityRepository.findByIdAndUserId(activityId, user.getId())
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));

        LocalDate logDate = request.getLoggedDate() != null ? request.getLoggedDate() : LocalDate.now();

        ActivityLog existingLog = activityLogRepository.findByActivityIdAndDate(activityId, logDate)
                .orElse(null);

        ActivityLog activityLog;
        if (existingLog != null) {
            activityLog = updateExistingLog(existingLog, request);
        } else {
            activityLog = createNewLog(activity, request, user, logDate);
        }

        activityLog = activityLogRepository.save(activityLog);

        if (Boolean.TRUE.equals(request.getCompleted())) {
            updateStreak(activity, user, logDate);
        }

        log.info("Logged activity {} for user {} on {}", activityId, user.getId(), logDate);
        return ActivityLogResponse.from(activityLog);
    }

    private ActivityLog createNewLog(Activity activity, LogActivityRequest request, User user, LocalDate logDate) {
        ActivityLog.ActivityLogBuilder builder = ActivityLog.builder()
                .user(user)
                .activity(activity)
                .completed(request.getCompleted() != null ? request.getCompleted() : true)
                .durationMinutes(request.getDurationMinutes())
                .completionPercentage(request.getCompletionPercentage() != null ? 
                        request.getCompletionPercentage() : 
                        (Boolean.TRUE.equals(request.getCompleted()) ? BigDecimal.valueOf(100) : BigDecimal.ZERO))
                .notes(request.getNotes())
                .mood(request.getMood())
                .energyLevel(request.getEnergyLevel())
                .loggedDate(logDate);

        if (request.getSubActivityId() != null) {
            SubActivity subActivity = subActivityRepository.findById(request.getSubActivityId())
                    .orElseThrow(() -> ApiException.notFound("SubActivity", request.getSubActivityId().toString()));
            builder.subActivity(subActivity);
        }

        return builder.build();
    }

    private ActivityLog updateExistingLog(ActivityLog log, LogActivityRequest request) {
        if (request.getCompleted() != null) log.setCompleted(request.getCompleted());
        if (request.getDurationMinutes() != null) {
            log.setDurationMinutes((log.getDurationMinutes() != null ? log.getDurationMinutes() : 0) + request.getDurationMinutes());
        }
        if (request.getCompletionPercentage() != null) log.setCompletionPercentage(request.getCompletionPercentage());
        if (request.getNotes() != null) log.setNotes(request.getNotes());
        if (request.getMood() != null) log.setMood(request.getMood());
        if (request.getEnergyLevel() != null) log.setEnergyLevel(request.getEnergyLevel());
        return log;
    }

    private void updateStreak(Activity activity, User user, LocalDate logDate) {
        Streak streak = streakRepository.findByActivityId(activity.getId())
                .orElseGet(() -> Streak.builder()
                        .user(user)
                        .activity(activity)
                        .build());

        LocalDate yesterday = logDate.minusDays(1);
        
        if (streak.getStreakStartedAt() == null) {
            streak.startNewStreak();
        } else if (streak.getLastCompletedAt() != null) {
            LocalDate lastCompleted = streak.getLastCompletedAt().atZone(java.time.ZoneOffset.UTC).toLocalDate();
            if (lastCompleted.equals(yesterday)) {
                streak.incrementStreak();
            } else if (!lastCompleted.equals(logDate)) {
                streak.startNewStreak();
            }
        } else {
            streak.startNewStreak();
        }

        streakRepository.save(streak);
    }

    @Transactional
    public void deleteLog(UUID logId, UUID userId) {
        ActivityLog log = activityLogRepository.findById(logId)
                .filter(l -> l.getUser().getId().equals(userId))
                .orElseThrow(() -> ApiException.notFound("ActivityLog", logId.toString()));
        
        activityLogRepository.delete(log);
    }
}
