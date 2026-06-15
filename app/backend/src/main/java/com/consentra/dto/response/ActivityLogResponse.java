package com.consentra.dto.response;

import com.consentra.entity.ActivityLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityLogResponse {

    private UUID id;
    private UUID activityId;
    private String activityTitle;
    private UUID subActivityId;
    private String subActivityTitle;
    private Boolean completed;
    private Integer durationMinutes;
    private BigDecimal completionPercentage;
    private String notes;
    private String mood;
    private Integer energyLevel;
    private LocalDate loggedDate;
    private Instant loggedAt;
    private Instant createdAt;

    public static ActivityLogResponse from(ActivityLog log) {
        ActivityLogResponseBuilder builder = ActivityLogResponse.builder()
                .id(log.getId())
                .activityId(log.getActivity().getId())
                .activityTitle(log.getActivity().getTitle())
                .completed(log.getCompleted())
                .durationMinutes(log.getDurationMinutes())
                .completionPercentage(log.getCompletionPercentage())
                .notes(log.getNotes())
                .mood(log.getMood())
                .energyLevel(log.getEnergyLevel())
                .loggedDate(log.getLoggedDate())
                .loggedAt(log.getLoggedAt())
                .createdAt(log.getCreatedAt());

        if (log.getSubActivity() != null) {
            builder.subActivityId(log.getSubActivity().getId())
                    .subActivityTitle(log.getSubActivity().getTitle());
        }

        return builder.build();
    }
}
