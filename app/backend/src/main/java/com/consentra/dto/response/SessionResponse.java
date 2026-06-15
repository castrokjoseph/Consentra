package com.consentra.dto.response;

import com.consentra.entity.Session;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionResponse {

    private UUID id;
    private UUID activityId;
    private String activityTitle;
    private String sessionType;
    private String status;
    private Instant startedAt;
    private Instant endedAt;
    private Integer plannedDurationMinutes;
    private Integer actualDurationMinutes;
    private Integer sessionQuality;
    private Integer interruptionCount;
    private String notes;
    private Instant createdAt;

    public static SessionResponse from(Session session) {
        return SessionResponse.builder()
                .id(session.getId())
                .activityId(session.getActivity() != null ? session.getActivity().getId() : null)
                .activityTitle(session.getActivity() != null ? session.getActivity().getTitle() : null)
                .sessionType(session.getSessionType())
                .status(session.getStatus())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .plannedDurationMinutes(session.getPlannedDurationMinutes())
                .actualDurationMinutes(session.getActualDurationMinutes())
                .sessionQuality(session.getSessionQuality())
                .interruptionCount(session.getInterruptionCount())
                .notes(session.getNotes())
                .createdAt(session.getCreatedAt())
                .build();
    }
}
