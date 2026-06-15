package com.consentra.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalTime;

@Entity
@Table(name = "reminders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reminder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id")
    private Activity activity;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "reminder_type", length = 50)
    @Builder.Default
    private String reminderType = "recurring";

    @Column(name = "recurrence_rule", columnDefinition = "TEXT")
    private String recurrenceRule;

    @Column(name = "scheduled_time")
    private LocalTime scheduledTime;

    @Column(name = "scheduled_days", columnDefinition = "VARCHAR(50)[]")
    private String[] scheduledDays;

    @Column(name = "timezone", length = 100)
    @Builder.Default
    private String timezone = "UTC";

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "snooze_until")
    private Instant snoozeUntil;

    @Column(name = "last_triggered_at")
    private Instant lastTriggeredAt;

    @Column(name = "next_trigger_at")
    private Instant nextTriggerAt;
}
