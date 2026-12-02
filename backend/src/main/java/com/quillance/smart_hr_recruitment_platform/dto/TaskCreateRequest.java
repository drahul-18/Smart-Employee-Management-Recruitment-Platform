package com.quillance.smart_hr_recruitment_platform.dto;

import com.quillance.smart_hr_recruitment_platform.entity.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record TaskCreateRequest(
        @NotBlank(message = "Task title is required") String title,
        String description,
        @NotNull(message = "Assigned employee ID is required") Long assignedToEmployeeId,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate
) {
}