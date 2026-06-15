package com.consentra.service;

import com.consentra.dto.request.CreateActivityRequest;
import com.consentra.dto.request.UpdateActivityRequest;
import com.consentra.dto.response.ActivityResponse;
import com.consentra.entity.Activity;
import com.consentra.entity.Streak;
import com.consentra.entity.User;
import com.consentra.exception.ApiException;
import com.consentra.repository.ActivityRepository;
import com.consentra.repository.StreakRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final StreakRepository streakRepository;

    @Transactional(readOnly = true)
    public List<ActivityResponse> getActivities(UUID userId) {
        return activityRepository.findActiveByUserId(userId).stream()
                .map(activity -> ActivityResponse.from(activity, true))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<ActivityResponse> getActivitiesPaged(UUID userId, Pageable pageable) {
        return activityRepository.findByUserId(userId, pageable)
                .map(activity -> ActivityResponse.from(activity, false));
    }

    @Transactional(readOnly = true)
    public ActivityResponse getActivity(UUID activityId, UUID userId) {
        Activity activity = activityRepository.findByIdAndUserIdWithSubActivities(activityId, userId)
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));
        return ActivityResponse.from(activity, true);
    }

    @Transactional
    public ActivityResponse createActivity(CreateActivityRequest request, User user) {
        Activity activity = Activity.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .icon(request.getIcon() != null ? request.getIcon() : "activity")
                .color(request.getColor() != null ? request.getColor() : "#6366F1")
                .category(request.getCategory())
                .goalType(request.getGoalType() != null ? request.getGoalType() : "completion")
                .targetDurationMinutes(request.getTargetDurationMinutes())
                .targetFrequency(request.getTargetFrequency() != null ? request.getTargetFrequency() : 1)
                .frequencyType(request.getFrequencyType() != null ? request.getFrequencyType() : "daily")
                .recurrenceRule(request.getRecurrenceRule())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : false)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .displayOrder((int) activityRepository.countActiveByUserId(user.getId()))
                .build();

        activity = activityRepository.save(activity);

        Streak streak = Streak.builder()
                .user(user)
                .activity(activity)
                .build();
        streakRepository.save(streak);
        activity.setStreak(streak);

        log.info("Created activity {} for user {}", activity.getId(), user.getId());
        return ActivityResponse.from(activity, false);
    }

    @Transactional
    public ActivityResponse updateActivity(UUID activityId, UpdateActivityRequest request, UUID userId) {
        Activity activity = activityRepository.findByIdAndUserId(activityId, userId)
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));

        if (request.getTitle() != null) activity.setTitle(request.getTitle());
        if (request.getDescription() != null) activity.setDescription(request.getDescription());
        if (request.getIcon() != null) activity.setIcon(request.getIcon());
        if (request.getColor() != null) activity.setColor(request.getColor());
        if (request.getCategory() != null) activity.setCategory(request.getCategory());
        if (request.getGoalType() != null) activity.setGoalType(request.getGoalType());
        if (request.getTargetDurationMinutes() != null) activity.setTargetDurationMinutes(request.getTargetDurationMinutes());
        if (request.getTargetFrequency() != null) activity.setTargetFrequency(request.getTargetFrequency());
        if (request.getFrequencyType() != null) activity.setFrequencyType(request.getFrequencyType());
        if (request.getRecurrenceRule() != null) activity.setRecurrenceRule(request.getRecurrenceRule());
        if (request.getIsArchived() != null) activity.setIsArchived(request.getIsArchived());
        if (request.getIsPublic() != null) activity.setIsPublic(request.getIsPublic());
        if (request.getStartDate() != null) activity.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) activity.setEndDate(request.getEndDate());
        if (request.getDisplayOrder() != null) activity.setDisplayOrder(request.getDisplayOrder());

        activity = activityRepository.save(activity);
        return ActivityResponse.from(activity, false);
    }

    @Transactional
    public void deleteActivity(UUID activityId, UUID userId) {
        Activity activity = activityRepository.findByIdAndUserId(activityId, userId)
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));
        
        activity.softDelete();
        activityRepository.save(activity);
        log.info("Soft deleted activity {} for user {}", activityId, userId);
    }

    @Transactional
    public ActivityResponse archiveActivity(UUID activityId, UUID userId) {
        Activity activity = activityRepository.findByIdAndUserId(activityId, userId)
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));
        
        activity.setIsArchived(true);
        activity = activityRepository.save(activity);
        return ActivityResponse.from(activity, false);
    }

    public List<String> getCategories(UUID userId) {
        return activityRepository.findDistinctCategoriesByUserId(userId);
    }
}
