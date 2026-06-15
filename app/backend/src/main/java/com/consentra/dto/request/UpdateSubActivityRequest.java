package com.consentra.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSubActivityRequest {

    private String title;
    private String description;
    private String icon;
    private String color;
    private Integer targetDurationMinutes;
    private Integer targetFrequency;
    private Integer displayOrder;
    private Boolean isArchived;
}
