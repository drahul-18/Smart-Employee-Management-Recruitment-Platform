package com.quillance.smart_hr_recruitment_platform.dto;

import com.quillance.smart_hr_recruitment_platform.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record ApplicationStatusUpdateRequest(
        @NotNull(message = "Application status is required") ApplicationStatus status,
        String remarks
) {
}