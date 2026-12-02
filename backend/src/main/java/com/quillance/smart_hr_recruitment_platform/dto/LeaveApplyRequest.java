package com.quillance.smart_hr_recruitment_platform.dto;

import com.quillance.smart_hr_recruitment_platform.entity.LeaveType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LeaveApplyRequest(
        Long employeeId,
        @NotNull(message = "Leave type is required") LeaveType leaveType,
        @NotNull(message = "Start date is required") LocalDate startDate,
        @NotNull(message = "End date is required") LocalDate endDate,
        @NotBlank(message = "Reason is required") String reason
) {
}