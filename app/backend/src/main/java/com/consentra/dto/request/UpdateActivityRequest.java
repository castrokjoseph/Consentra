package com.consentra.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateActivityRequest {

    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    private String description;
    private String icon;
    private String color;
    private String category;
    private String goalType;
    private Integer targetDurationMinutes;
    private Integer targetFrequency;
    private String frequencyType;
    private String recurrenceRule;
    private Boolean isArchived;
    private Boolean isPublic;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer displayOrder;
}
