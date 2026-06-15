package com.consentra.dto.request;

import jakarta.validation.constraints.NotBlank;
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
public class CreateActivityRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    private String description;

    @Size(max = 100, message = "Icon must be less than 100 characters")
    private String icon;

    @Size(max = 50, message = "Color must be less than 50 characters")
    private String color;

    @Size(max = 100, message = "Category must be less than 100 characters")
    private String category;

    private String goalType;
    private Integer targetDurationMinutes;
    private Integer targetFrequency;
    private String frequencyType;
    private String recurrenceRule;
    private Boolean isPublic;
    private LocalDate startDate;
    private LocalDate endDate;
}
