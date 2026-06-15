package com.consentra.controller;

import com.consentra.dto.request.CompleteSessionRequest;
import com.consentra.dto.request.StartSessionRequest;
import com.consentra.dto.response.ApiResponse;
import com.consentra.dto.response.PagedResponse;
import com.consentra.dto.response.SessionResponse;
import com.consentra.entity.User;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.SessionService;
import com.consentra.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/sessions")
@RequiredArgsConstructor
@Tag(name = "Sessions", description = "Focus session and Pomodoro APIs")
public class SessionController {

    private final SessionService sessionService;
    private final UserService userService;

    @GetMapping("/active")
    @Operation(summary = "Get active session")
    public ResponseEntity<ApiResponse<SessionResponse>> getActiveSession(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(sessionService.getActiveSession(user.getId())));
    }

    @GetMapping
    @Operation(summary = "Get session history")
    public ResponseEntity<ApiResponse<PagedResponse<SessionResponse>>> getSessions(
            @CurrentUser ClerkUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        User user = userService.getOrCreateUser(principal);
        var result = sessionService.getSessions(user.getId(), PageRequest.of(page, size, Sort.by("startedAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(result)));
    }

    @GetMapping("/week")
    @Operation(summary = "Get sessions for current week")
    public ResponseEntity<ApiResponse<List<SessionResponse>>> getWeekSessions(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(sessionService.getSessionsForWeek(user.getId())));
    }

    @PostMapping("/start")
    @Operation(summary = "Start a focus or Pomodoro session")
    public ResponseEntity<ApiResponse<SessionResponse>> startSession(
            @Valid @RequestBody StartSessionRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        SessionResponse session = sessionService.startSession(request, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(session, "Session started"));
    }

    @PostMapping("/{sessionId}/complete")
    @Operation(summary = "Complete a session")
    public ResponseEntity<ApiResponse<SessionResponse>> completeSession(
            @PathVariable UUID sessionId,
            @RequestBody(required = false) CompleteSessionRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(
                sessionService.completeSession(sessionId, request, user.getId()),
                "Session completed"));
    }

    @PostMapping("/{sessionId}/cancel")
    @Operation(summary = "Cancel a session")
    public ResponseEntity<ApiResponse<SessionResponse>> cancelSession(
            @PathVariable UUID sessionId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(
                sessionService.cancelSession(sessionId, user.getId()),
                "Session cancelled"));
    }
}
