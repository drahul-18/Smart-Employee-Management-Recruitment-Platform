package com.quillance.smart_hr_recruitment_platform.dto;

import jakarta.validation.constraints.NotBlank;

public record DepartmentRequest(
        @NotBlank(message = "Department name is required") String name,
        @NotBlank(message = "Department code is required") String code,
        String description,
        Boolean active
) {
}