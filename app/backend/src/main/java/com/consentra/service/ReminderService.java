package com.consentra.service;

import com.consentra.dto.request.CreateReminderRequest;
import com.consentra.dto.request.UpdateReminderRequest;
import com.consentra.dto.response.ReminderResponse;
import com.consentra.entity.Activity;
import com.consentra.entity.Reminder;
import com.consentra.entity.User;
import com.consentra.exception.ApiException;
import com.consentra.repository.ActivityRepository;
import com.consentra.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final ActivityRepository activityRepository;

    public List<ReminderResponse> getReminders(UUID userId) {
        return reminderRepository.findByUserId(userId).stream()
                .map(ReminderResponse::from)
                .collect(Collectors.toList());
    }

    public List<ReminderResponse> getActiveReminders(UUID userId) {
        return reminderRepository.findActiveByUserId(userId).stream()
                .map(ReminderResponse::from)
                .collect(Collectors.toList());
    }

    public ReminderResponse getReminder(UUID reminderId, UUID userId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> ApiException.notFound("Reminder", reminderId.toString()));
        return ReminderResponse.from(reminder);
    }

    @Transactional
    public ReminderResponse createReminder(CreateReminderRequest request, User user) {
        Activity activity = resolveActivity(request.getActivityId(), user.getId());

        Reminder reminder = Reminder.builder()
                .user(user)
                .activity(activity)
                .title(request.getTitle())
                .message(request.getMessage())
                .reminderType(request.getReminderType() != null ? request.getReminderType() : "recurring")
                .recurrenceRule(request.getRecurrenceRule())
                .scheduledTime(request.getScheduledTime())
                .scheduledDays(request.getScheduledDays())
                .timezone(request.getTimezone() != null ? request.getTimezone() : "UTC")
                .isActive(true)
                .build();

        reminder.setNextTriggerAt(calculateNextTrigger(reminder));
        reminder = reminderRepository.save(reminder);

        log.info("Created reminder {} for user {}", reminder.getId(), user.getId());
        return ReminderResponse.from(reminder);
    }

    @Transactional
    public ReminderResponse updateReminder(UUID reminderId, UpdateReminderRequest request, UUID userId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> ApiException.notFound("Reminder", reminderId.toString()));

        if (request.getTitle() != null) reminder.setTitle(request.getTitle());
        if (request.getMessage() != null) reminder.setMessage(request.getMessage());
        if (request.getActivityId() != null) {
            reminder.setActivity(resolveActivity(request.getActivityId(), userId));
        }
        if (request.getReminderType() != null) reminder.setReminderType(request.getReminderType());
        if (request.getRecurrenceRule() != null) reminder.setRecurrenceRule(request.getRecurrenceRule());
        if (request.getScheduledTime() != null) reminder.setScheduledTime(request.getScheduledTime());
        if (request.getScheduledDays() != null) reminder.setScheduledDays(request.getScheduledDays());
        if (request.getTimezone() != null) reminder.setTimezone(request.getTimezone());
        if (request.getIsActive() != null) reminder.setIsActive(request.getIsActive());

        reminder.setNextTriggerAt(calculateNextTrigger(reminder));
        return ReminderResponse.from(reminderRepository.save(reminder));
    }

    @Transactional
    public void deleteReminder(UUID reminderId, UUID userId) {
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> ApiException.notFound("Reminder", reminderId.toString()));
        reminder.softDelete();
        reminderRepository.save(reminder);
    }

    @Transactional
    public ReminderResponse snoozeReminder(UUID reminderId, UUID userId, int minutes) {
        Reminder reminder = reminderRepository.findByIdAndUserId(reminderId, userId)
                .orElseThrow(() -> ApiException.notFound("Reminder", reminderId.toString()));
        reminder.setSnoozeUntil(Instant.now().plusSeconds(minutes * 60L));
        reminder.setNextTriggerAt(reminder.getSnoozeUntil());
        return ReminderResponse.from(reminderRepository.save(reminder));
    }

    private Activity resolveActivity(UUID activityId, UUID userId) {
        if (activityId == null) return null;
        return activityRepository.findByIdAndUserId(activityId, userId)
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));
    }

    private Instant calculateNextTrigger(Reminder reminder) {
        if (reminder.getScheduledTime() == null) {
            return Instant.now().plusSeconds(3600);
        }
        LocalDate today = LocalDate.now();
        return reminder.getScheduledTime()
                .atDate(today)
                .toInstant(ZoneOffset.UTC);
    }
}
