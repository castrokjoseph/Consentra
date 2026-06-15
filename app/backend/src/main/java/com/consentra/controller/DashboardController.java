package com.consentra.controller;

import com.consentra.dto.response.ActivityLogResponse;
import com.consentra.dto.response.ApiResponse;
import com.consentra.dto.response.DashboardResponse;
import com.consentra.entity.User;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.ActivityLogService;
import com.consentra.service.DashboardService;
import com.consentra.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard APIs")
public class DashboardController {

    private final DashboardService dashboardService;
    private final ActivityLogService activityLogService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get dashboard overview")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        DashboardResponse dashboard = dashboardService.getDashboard(user.getId());
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }

    @GetMapping("/today")
    @Operation(summary = "Get today's activity logs")
    public ResponseEntity<ApiResponse<List<ActivityLogResponse>>> getTodayLogs(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        List<ActivityLogResponse> logs = activityLogService.getLogsForDate(user.getId(), LocalDate.now());
        return ResponseEntity.ok(ApiResponse.success(logs));
    }

    @GetMapping("/logs")
    @Operation(summary = "Get activity logs for date range")
    public ResponseEntity<ApiResponse<List<ActivityLogResponse>>> getLogsForDateRange(
            @CurrentUser ClerkUserPrincipal principal,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        User user = userService.getOrCreateUser(principal);
        List<ActivityLogResponse> logs = activityLogService.getLogsForDateRange(user.getId(), startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }
}
