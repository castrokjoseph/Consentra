package com.consentra.service;

import com.consentra.dto.request.CreateSubActivityRequest;
import com.consentra.dto.request.UpdateSubActivityRequest;
import com.consentra.dto.response.ActivityResponse.SubActivityResponse;
import com.consentra.entity.Activity;
import com.consentra.entity.SubActivity;
import com.consentra.exception.ApiException;
import com.consentra.repository.ActivityRepository;
import com.consentra.repository.SubActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubActivityService {

    private final SubActivityRepository subActivityRepository;
    private final ActivityRepository activityRepository;

    public List<SubActivityResponse> getSubActivities(UUID activityId, UUID userId) {
        verifyActivityOwnership(activityId, userId);
        return subActivityRepository.findByActivityId(activityId).stream()
                .map(SubActivityResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public SubActivityResponse createSubActivity(UUID activityId, CreateSubActivityRequest request, UUID userId) {
        Activity activity = verifyActivityOwnership(activityId, userId);

        SubActivity subActivity = SubActivity.builder()
                .activity(activity)
                .title(request.getTitle())
                .description(request.getDescription())
                .icon(request.getIcon())
                .color(request.getColor() != null ? request.getColor() : activity.getColor())
                .targetDurationMinutes(request.getTargetDurationMinutes())
                .targetFrequency(request.getTargetFrequency())
                .displayOrder((int) subActivityRepository.countByActivityId(activityId))
                .build();

        subActivity = subActivityRepository.save(subActivity);
        log.info("Created sub-activity {} for activity {}", subActivity.getId(), activityId);
        return SubActivityResponse.from(subActivity);
    }

    @Transactional
    public SubActivityResponse updateSubActivity(UUID activityId, UUID subActivityId, UpdateSubActivityRequest request, UUID userId) {
        verifyActivityOwnership(activityId, userId);
        SubActivity subActivity = subActivityRepository.findByIdAndActivityId(subActivityId, activityId)
                .orElseThrow(() -> ApiException.notFound("SubActivity", subActivityId.toString()));

        if (request.getTitle() != null) subActivity.setTitle(request.getTitle());
        if (request.getDescription() != null) subActivity.setDescription(request.getDescription());
        if (request.getIcon() != null) subActivity.setIcon(request.getIcon());
        if (request.getColor() != null) subActivity.setColor(request.getColor());
        if (request.getTargetDurationMinutes() != null) subActivity.setTargetDurationMinutes(request.getTargetDurationMinutes());
        if (request.getTargetFrequency() != null) subActivity.setTargetFrequency(request.getTargetFrequency());
        if (request.getDisplayOrder() != null) subActivity.setDisplayOrder(request.getDisplayOrder());
        if (request.getIsArchived() != null) subActivity.setIsArchived(request.getIsArchived());

        return SubActivityResponse.from(subActivityRepository.save(subActivity));
    }

    @Transactional
    public void deleteSubActivity(UUID activityId, UUID subActivityId, UUID userId) {
        verifyActivityOwnership(activityId, userId);
        SubActivity subActivity = subActivityRepository.findByIdAndActivityId(subActivityId, activityId)
                .orElseThrow(() -> ApiException.notFound("SubActivity", subActivityId.toString()));
        subActivity.softDelete();
        subActivityRepository.save(subActivity);
    }

    private Activity verifyActivityOwnership(UUID activityId, UUID userId) {
        return activityRepository.findByIdAndUserId(activityId, userId)
                .orElseThrow(() -> ApiException.notFound("Activity", activityId.toString()));
    }
}
