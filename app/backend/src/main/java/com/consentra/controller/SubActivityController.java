package com.consentra.controller;

import com.consentra.dto.request.CreateSubActivityRequest;
import com.consentra.dto.request.UpdateSubActivityRequest;
import com.consentra.dto.response.ActivityResponse.SubActivityResponse;
import com.consentra.dto.response.ApiResponse;
import com.consentra.entity.User;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.SubActivityService;
import com.consentra.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/activities/{activityId}/sub-activities")
@RequiredArgsConstructor
@Tag(name = "Sub-Activities", description = "Nested sub-activity management APIs")
public class SubActivityController {

    private final SubActivityService subActivityService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get sub-activities for an activity")
    public ResponseEntity<ApiResponse<List<SubActivityResponse>>> getSubActivities(
            @PathVariable UUID activityId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(subActivityService.getSubActivities(activityId, user.getId())));
    }

    @PostMapping
    @Operation(summary = "Create a sub-activity")
    public ResponseEntity<ApiResponse<SubActivityResponse>> createSubActivity(
            @PathVariable UUID activityId,
            @Valid @RequestBody CreateSubActivityRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        SubActivityResponse sub = subActivityService.createSubActivity(activityId, request, user.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(sub, "Sub-activity created successfully"));
    }

    @PutMapping("/{subActivityId}")
    @Operation(summary = "Update a sub-activity")
    public ResponseEntity<ApiResponse<SubActivityResponse>> updateSubActivity(
            @PathVariable UUID activityId,
            @PathVariable UUID subActivityId,
            @Valid @RequestBody UpdateSubActivityRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(
                subActivityService.updateSubActivity(activityId, subActivityId, request, user.getId()),
                "Sub-activity updated successfully"));
    }

    @DeleteMapping("/{subActivityId}")
    @Operation(summary = "Delete a sub-activity")
    public ResponseEntity<ApiResponse<Void>> deleteSubActivity(
            @PathVariable UUID activityId,
            @PathVariable UUID subActivityId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        subActivityService.deleteSubActivity(activityId, subActivityId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Sub-activity deleted successfully"));
    }
}
