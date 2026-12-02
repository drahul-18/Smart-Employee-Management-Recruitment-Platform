package com.quillance.smart_hr_recruitment_platform.dto;

import java.util.List;

public record AuthResponse(
        String token,
        String tokenType,
        Long userId,
        String fullName,
        String email,
        List<String> roles
) {}