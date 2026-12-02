package com.quillance.smart_hr_recruitment_platform.dto;

import com.quillance.smart_hr_recruitment_platform.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusUpdateRequest(
        @NotNull(message = "Task status is required") TaskStatus status
) {
}