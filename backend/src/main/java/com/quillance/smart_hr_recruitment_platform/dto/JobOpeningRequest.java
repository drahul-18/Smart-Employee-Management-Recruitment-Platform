package com.quillance.smart_hr_recruitment_platform.dto;

import com.quillance.smart_hr_recruitment_platform.entity.EmploymentType;
import com.quillance.smart_hr_recruitment_platform.entity.JobStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record JobOpeningRequest(
        @NotBlank(message = "Job title is required") String title,
        Long departmentId,
        @NotBlank(message = "Location is required") String location,
        EmploymentType employmentType,
        String salaryRange,
        String experienceRequired,
        String requiredSkills,
        String responsibilities,
        String description,
        LocalDate applicationDeadline,
        Integer vacancyCount,
        JobStatus status
) {
}