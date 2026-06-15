package com.consentra.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReminderRequest {

    private String title;
    private String message;
    private UUID activityId;
    private String reminderType;
    private String recurrenceRule;
    private LocalTime scheduledTime;
    private String[] scheduledDays;
    private String timezone;
    private Boolean isActive;
}
