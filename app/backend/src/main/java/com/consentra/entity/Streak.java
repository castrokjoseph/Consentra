package com.consentra.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "streaks")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Streak {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false, unique = true)
    private Activity activity;

    @Column(name = "current_streak")
    @Builder.Default
    private Integer currentStreak = 0;

    @Column(name = "longest_streak")
    @Builder.Default
    private Integer longestStreak = 0;

    @Column(name = "last_completed_at")
    private Instant lastCompletedAt;

    @Column(name = "streak_started_at")
    private LocalDate streakStartedAt;

    @Column(name = "streak_status", length = 50)
    @Builder.Default
    private String streakStatus = "active";

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    public void incrementStreak() {
        this.currentStreak++;
        if (this.currentStreak > this.longestStreak) {
            this.longestStreak = this.currentStreak;
        }
        this.lastCompletedAt = Instant.now();
        this.streakStatus = "active";
    }

    public void resetStreak() {
        this.currentStreak = 0;
        this.streakStartedAt = null;
        this.streakStatus = "broken";
    }

    public void startNewStreak() {
        this.currentStreak = 1;
        this.streakStartedAt = LocalDate.now();
        this.lastCompletedAt = Instant.now();
        this.streakStatus = "active";
        if (this.longestStreak < 1) {
            this.longestStreak = 1;
        }
    }
}
