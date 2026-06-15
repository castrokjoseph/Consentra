package com.consentra.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "sessions")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id")
    private Activity activity;

    @Column(name = "session_type", length = 50)
    @Builder.Default
    private String sessionType = "focus";

    @Column(name = "status", length = 50)
    @Builder.Default
    private String status = "active";

    @Column(name = "started_at", nullable = false)
    @Builder.Default
    private Instant startedAt = Instant.now();

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "planned_duration_minutes")
    private Integer plannedDurationMinutes;

    @Column(name = "actual_duration_minutes")
    private Integer actualDurationMinutes;

    @Column(name = "session_quality")
    private Integer sessionQuality;

    @Column(name = "interruption_count")
    @Builder.Default
    private Integer interruptionCount = 0;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public void complete() {
        this.status = "completed";
        this.endedAt = Instant.now();
        if (this.startedAt != null) {
            long durationSeconds = java.time.Duration.between(this.startedAt, this.endedAt).getSeconds();
            this.actualDurationMinutes = (int) (durationSeconds / 60);
        }
    }

    public void cancel() {
        this.status = "cancelled";
        this.endedAt = Instant.now();
    }
}
