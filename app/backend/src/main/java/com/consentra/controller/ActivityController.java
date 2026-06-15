package com.consentra.controller;

import com.consentra.dto.request.CreateActivityRequest;
import com.consentra.dto.request.LogActivityRequest;
import com.consentra.dto.request.UpdateActivityRequest;
import com.consentra.dto.response.ActivityLogResponse;
import com.consentra.dto.response.ActivityResponse;
import com.consentra.dto.response.ApiResponse;
import com.consentra.dto.response.PagedResponse;
import com.consentra.entity.User;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.ActivityLogService;
import com.consentra.service.ActivityService;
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
@RequestMapping("/v1/activities")
@RequiredArgsConstructor
@Tag(name = "Activities", description = "Activity management APIs")
public class ActivityController {

    private final ActivityService activityService;
    private final ActivityLogService activityLogService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all activities for current user")
    public ResponseEntity<ApiResponse<List<ActivityResponse>>> getActivities(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        List<ActivityResponse> activities = activityService.getActivities(user.getId());
        return ResponseEntity.ok(ApiResponse.success(activities));
    }

    @GetMapping("/paged")
    @Operation(summary = "Get paginated activities")
    public ResponseEntity<ApiResponse<PagedResponse<ActivityResponse>>> getActivitiesPaged(
            @CurrentUser ClerkUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        User user = userService.getOrCreateUser(principal);
        var pagedResult = activityService.getActivitiesPaged(
                user.getId(), 
                PageRequest.of(page, size, Sort.by("displayOrder").ascending())
        );
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(pagedResult)));
    }

    @GetMapping("/{activityId}")
    @Operation(summary = "Get activity by ID")
    public ResponseEntity<ApiResponse<ActivityResponse>> getActivity(
            @PathVariable UUID activityId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        ActivityResponse activity = activityService.getActivity(activityId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(activity));
    }

    @PostMapping
    @Operation(summary = "Create a new activity")
    public ResponseEntity<ApiResponse<ActivityResponse>> createActivity(
            @Valid @RequestBody CreateActivityRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        ActivityResponse activity = activityService.createActivity(request, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(activity, "Activity created successfully"));
    }

    @PutMapping("/{activityId}")
    @Operation(summary = "Update an activity")
    public ResponseEntity<ApiResponse<ActivityResponse>> updateActivity(
            @PathVariable UUID activityId,
            @Valid @RequestBody UpdateActivityRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        ActivityResponse activity = activityService.updateActivity(activityId, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success(activity, "Activity updated successfully"));
    }

    @DeleteMapping("/{activityId}")
    @Operation(summary = "Delete an activity")
    public ResponseEntity<ApiResponse<Void>> deleteActivity(
            @PathVariable UUID activityId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        activityService.deleteActivity(activityId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Activity deleted successfully"));
    }

    @PostMapping("/{activityId}/archive")
    @Operation(summary = "Archive an activity")
    public ResponseEntity<ApiResponse<ActivityResponse>> archiveActivity(
            @PathVariable UUID activityId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        ActivityResponse activity = activityService.archiveActivity(activityId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(activity, "Activity archived successfully"));
    }

    @PostMapping("/{activityId}/log")
    @Operation(summary = "Log activity completion")
    public ResponseEntity<ApiResponse<ActivityLogResponse>> logActivity(
            @PathVariable UUID activityId,
            @Valid @RequestBody LogActivityRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        ActivityLogResponse log = activityLogService.logActivity(activityId, request, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(log, "Activity logged successfully"));
    }

    @GetMapping("/{activityId}/logs")
    @Operation(summary = "Get logs for an activity")
    public ResponseEntity<ApiResponse<PagedResponse<ActivityLogResponse>>> getActivityLogs(
            @PathVariable UUID activityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pagedResult = activityLogService.getLogsForActivity(
                activityId, 
                PageRequest.of(page, size, Sort.by("loggedDate").descending())
        );
        return ResponseEntity.ok(ApiResponse.success(PagedResponse.from(pagedResult)));
    }

    @GetMapping("/categories")
    @Operation(summary = "Get distinct categories")
    public ResponseEntity<ApiResponse<List<String>>> getCategories(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        List<String> categories = activityService.getCategories(user.getId());
        return ResponseEntity.ok(ApiResponse.success(categories));
    }
}
