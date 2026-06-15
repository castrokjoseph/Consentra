package com.consentra.dto.response;

import com.consentra.entity.Reminder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderResponse {

    private UUID id;
    private String title;
    private String message;
    private UUID activityId;
    private String activityTitle;
    private String reminderType;
    private String recurrenceRule;
    private LocalTime scheduledTime;
    private String[] scheduledDays;
    private String timezone;
    private Boolean isActive;
    private Instant snoozeUntil;
    private Instant nextTriggerAt;
    private Instant createdAt;

    public static ReminderResponse from(Reminder reminder) {
        return ReminderResponse.builder()
                .id(reminder.getId())
                .title(reminder.getTitle())
                .message(reminder.getMessage())
                .activityId(reminder.getActivity() != null ? reminder.getActivity().getId() : null)
                .activityTitle(reminder.getActivity() != null ? reminder.getActivity().getTitle() : null)
                .reminderType(reminder.getReminderType())
                .recurrenceRule(reminder.getRecurrenceRule())
                .scheduledTime(reminder.getScheduledTime())
                .scheduledDays(reminder.getScheduledDays())
                .timezone(reminder.getTimezone())
                .isActive(reminder.getIsActive())
                .snoozeUntil(reminder.getSnoozeUntil())
                .nextTriggerAt(reminder.getNextTriggerAt())
                .createdAt(reminder.getCreatedAt())
                .build();
    }
}
