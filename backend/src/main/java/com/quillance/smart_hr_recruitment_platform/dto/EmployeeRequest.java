package com.quillance.smart_hr_recruitment_platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank(message = "Employee code is required") String employeeCode,
        @NotBlank(message = "Full name is required") String fullName,
        @NotBlank(message = "Email is required") @Email String email,
        String password,
        String phone,
        Long departmentId,
        String designation,
        LocalDate joiningDate,
        BigDecimal salary,
        String address,
        String skills,
        String experience,
        Boolean active
) {
}