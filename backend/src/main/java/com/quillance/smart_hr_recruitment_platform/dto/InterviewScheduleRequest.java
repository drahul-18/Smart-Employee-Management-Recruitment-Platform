package com.quillance.smart_hr_recruitment_platform.dto;

import com.quillance.smart_hr_recruitment_platform.entity.InterviewMode;
import com.quillance.smart_hr_recruitment_platform.entity.InterviewType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record InterviewScheduleRequest(
        @NotNull(message = "Application ID is required") Long applicationId,
        InterviewType interviewType,
        InterviewMode mode,
        @NotNull(message = "Interview date is required") LocalDate interviewDate,
        @NotNull(message = "Interview time is required") LocalTime interviewTime,
        @NotBlank(message = "Interviewer name is required") String interviewerName,
        String meetingLinkOrVenue,
        String remarks,
        String status
) {
}