package com.consentra.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "user_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "theme", length = 50)
    @Builder.Default
    private String theme = "system";

    @Column(name = "notification_enabled")
    @Builder.Default
    private Boolean notificationEnabled = true;

    @Column(name = "reminder_sound", length = 100)
    @Builder.Default
    private String reminderSound = "default";

    @Column(name = "weekly_report_enabled")
    @Builder.Default
    private Boolean weeklyReportEnabled = true;

    @Column(name = "ai_insights_enabled")
    @Builder.Default
    private Boolean aiInsightsEnabled = true;

    @Column(name = "public_activity_default")
    @Builder.Default
    private Boolean publicActivityDefault = false;

    @Column(name = "hydration_goal_ml")
    @Builder.Default
    private Integer hydrationGoalMl = 3000;

    @Column(name = "daily_focus_goal_minutes")
    @Builder.Default
    private Integer dailyFocusGoalMinutes = 120;
}
