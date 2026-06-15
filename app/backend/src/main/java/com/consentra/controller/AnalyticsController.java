package com.consentra.controller;

import com.consentra.dto.response.AnalyticsResponse;
import com.consentra.dto.response.ApiResponse;
import com.consentra.entity.User;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.AnalyticsService;
import com.consentra.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "Productivity and consistency analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get analytics overview")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getAnalytics(user.getId())));
    }
}
