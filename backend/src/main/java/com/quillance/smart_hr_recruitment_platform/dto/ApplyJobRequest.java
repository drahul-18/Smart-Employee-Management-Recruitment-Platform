package com.quillance.smart_hr_recruitment_platform.dto;

import jakarta.validation.constraints.NotNull;

public record ApplyJobRequest(
        @NotNull(message = "Job ID is required") Long jobId,
        Long candidateId,
        String coverLetter
) {
}