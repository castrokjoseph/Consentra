package com.consentra.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSettingsRequest {

    private String theme;
    private Boolean notificationEnabled;
    private String reminderSound;
    private Boolean weeklyReportEnabled;
    private Boolean aiInsightsEnabled;
    private Boolean publicActivityDefault;
    private Integer hydrationGoalMl;
    private Integer dailyFocusGoalMinutes;
}
