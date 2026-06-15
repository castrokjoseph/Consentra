package com.consentra.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sub_activities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubActivity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "icon", length = 100)
    private String icon;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "target_duration_minutes")
    private Integer targetDurationMinutes;

    @Column(name = "target_frequency")
    private Integer targetFrequency;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "is_archived")
    @Builder.Default
    private Boolean isArchived = false;
}
