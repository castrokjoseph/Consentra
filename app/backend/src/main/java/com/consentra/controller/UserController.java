package com.consentra.controller;

import com.consentra.dto.request.UpdateSettingsRequest;
import com.consentra.dto.request.UpdateUserRequest;
import com.consentra.dto.response.ApiResponse;
import com.consentra.dto.response.UserResponse;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management APIs")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(@CurrentUser ClerkUserPrincipal principal) {
        UserResponse user = userService.getCurrentUser(principal);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @CurrentUser ClerkUserPrincipal principal,
            @RequestBody UpdateUserRequest request
    ) {
        UserResponse user = userService.updateUser(principal, request);
        return ResponseEntity.ok(ApiResponse.success(user, "Profile updated successfully"));
    }

    @PutMapping("/me/settings")
    @Operation(summary = "Update current user settings")
    public ResponseEntity<ApiResponse<UserResponse>> updateSettings(
            @CurrentUser ClerkUserPrincipal principal,
            @RequestBody UpdateSettingsRequest request
    ) {
        UserResponse user = userService.updateSettings(principal, request);
        return ResponseEntity.ok(ApiResponse.success(user, "Settings updated successfully"));
    }

    @PostMapping("/me/complete-onboarding")
    @Operation(summary = "Mark onboarding as completed")
    public ResponseEntity<ApiResponse<UserResponse>> completeOnboarding(@CurrentUser ClerkUserPrincipal principal) {
        UserResponse user = userService.completeOnboarding(principal);
        return ResponseEntity.ok(ApiResponse.success(user, "Onboarding completed"));
    }
}
