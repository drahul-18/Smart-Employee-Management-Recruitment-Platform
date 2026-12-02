package com.quillance.smart_hr_recruitment_platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CandidateProfileRequest(
        @NotBlank(message = "Full name is required") String fullName,
        @NotBlank(message = "Email is required") @Email String email,
        String phone,
        String education,
        String skills,
        String experience,
        BigDecimal expectedSalary,
        String preferredRole
) {
}