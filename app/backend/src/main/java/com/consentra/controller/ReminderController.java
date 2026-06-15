package com.consentra.controller;

import com.consentra.dto.request.CreateReminderRequest;
import com.consentra.dto.request.UpdateReminderRequest;
import com.consentra.dto.response.ApiResponse;
import com.consentra.dto.response.ReminderResponse;
import com.consentra.entity.User;
import com.consentra.security.ClerkJwtValidator.ClerkUserPrincipal;
import com.consentra.security.CurrentUser;
import com.consentra.service.ReminderService;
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
@RequestMapping("/v1/reminders")
@RequiredArgsConstructor
@Tag(name = "Reminders", description = "Reminder management APIs")
public class ReminderController {

    private final ReminderService reminderService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all reminders")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> getReminders(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(reminderService.getReminders(user.getId())));
    }

    @GetMapping("/active")
    @Operation(summary = "Get active reminders")
    public ResponseEntity<ApiResponse<List<ReminderResponse>>> getActiveReminders(@CurrentUser ClerkUserPrincipal principal) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(reminderService.getActiveReminders(user.getId())));
    }

    @GetMapping("/{reminderId}")
    @Operation(summary = "Get reminder by ID")
    public ResponseEntity<ApiResponse<ReminderResponse>> getReminder(
            @PathVariable UUID reminderId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(reminderService.getReminder(reminderId, user.getId())));
    }

    @PostMapping
    @Operation(summary = "Create a reminder")
    public ResponseEntity<ApiResponse<ReminderResponse>> createReminder(
            @Valid @RequestBody CreateReminderRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        ReminderResponse reminder = reminderService.createReminder(request, user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(reminder, "Reminder created successfully"));
    }

    @PutMapping("/{reminderId}")
    @Operation(summary = "Update a reminder")
    public ResponseEntity<ApiResponse<ReminderResponse>> updateReminder(
            @PathVariable UUID reminderId,
            @Valid @RequestBody UpdateReminderRequest request,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(
                reminderService.updateReminder(reminderId, request, user.getId()),
                "Reminder updated successfully"));
    }

    @DeleteMapping("/{reminderId}")
    @Operation(summary = "Delete a reminder")
    public ResponseEntity<ApiResponse<Void>> deleteReminder(
            @PathVariable UUID reminderId,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        reminderService.deleteReminder(reminderId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(null, "Reminder deleted successfully"));
    }

    @PostMapping("/{reminderId}/snooze")
    @Operation(summary = "Snooze a reminder")
    public ResponseEntity<ApiResponse<ReminderResponse>> snoozeReminder(
            @PathVariable UUID reminderId,
            @RequestParam(defaultValue = "15") int minutes,
            @CurrentUser ClerkUserPrincipal principal
    ) {
        User user = userService.getOrCreateUser(principal);
        return ResponseEntity.ok(ApiResponse.success(
                reminderService.snoozeReminder(reminderId, user.getId(), minutes),
                "Reminder snoozed"));
    }
}
