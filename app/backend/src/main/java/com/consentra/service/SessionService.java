package com.consentra.service;

import com.consentra.dto.request.CompleteSessionRequest;
import com.consentra.dto.request.StartSessionRequest;
import com.consentra.dto.response.SessionResponse;
import com.consentra.entity.Activity;
import com.consentra.entity.Session;
import com.consentra.entity.User;
import com.consentra.exception.ApiException;
import com.consentra.repository.ActivityRepository;
import com.consentra.repository.SessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionService {

    private final SessionRepository sessionRepository;
    private final ActivityRepository activityRepository;

    public SessionResponse getActiveSession(UUID userId) {
        return sessionRepository.findActiveByUserId(userId)
                .map(SessionResponse::from)
                .orElse(null);
    }

    public Page<SessionResponse> getSessions(UUID userId, Pageable pageable) {
        return sessionRepository.findByUserId(userId, pageable)
                .map(SessionResponse::from);
    }

    public List<SessionResponse> getSessionsForWeek(UUID userId) {
        LocalDate weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        Instant start = weekStart.atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant end = weekStart.plusDays(7).atStartOfDay().toInstant(ZoneOffset.UTC);
        return sessionRepository.findByUserIdAndDateRange(userId, start, end).stream()
                .map(SessionResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public SessionResponse startSession(StartSessionRequest request, User user) {
        sessionRepository.findActiveByUserId(user.getId()).ifPresent(active -> {
            throw ApiException.conflict("You already have an active session. Complete or cancel it first.");
        });

        Activity activity = null;
        if (request.getActivityId() != null) {
            activity = activityRepository.findByIdAndUserId(request.getActivityId(), user.getId())
                    .orElseThrow(() -> ApiException.notFound("Activity", request.getActivityId().toString()));
        }

        String sessionType = request.getSessionType() != null ? request.getSessionType() : "focus";
        Session session = Session.builder()
                .user(user)
                .activity(activity)
                .sessionType(sessionType)
                .status("active")
                .startedAt(Instant.now())
                .plannedDurationMinutes(request.getPlannedDurationMinutes())
                .build();

        session = sessionRepository.save(session);
        log.info("Started {} session {} for user {}", sessionType, session.getId(), user.getId());
        return SessionResponse.from(session);
    }

    @Transactional
    public SessionResponse completeSession(UUID sessionId, CompleteSessionRequest request, UUID userId) {
        Session session = getSessionForUser(sessionId, userId);
        if (!"active".equals(session.getStatus())) {
            throw ApiException.badRequest("Session is not active");
        }

        if (request != null) {
            if (request.getSessionQuality() != null) session.setSessionQuality(request.getSessionQuality());
            if (request.getInterruptionCount() != null) session.setInterruptionCount(request.getInterruptionCount());
            if (request.getNotes() != null) session.setNotes(request.getNotes());
        }

        session.complete();
        return SessionResponse.from(sessionRepository.save(session));
    }

    @Transactional
    public SessionResponse cancelSession(UUID sessionId, UUID userId) {
        Session session = getSessionForUser(sessionId, userId);
        if (!"active".equals(session.getStatus())) {
            throw ApiException.badRequest("Session is not active");
        }
        session.cancel();
        return SessionResponse.from(sessionRepository.save(session));
    }

    private Session getSessionForUser(UUID sessionId, UUID userId) {
        return sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> ApiException.notFound("Session", sessionId.toString()));
    }
}
