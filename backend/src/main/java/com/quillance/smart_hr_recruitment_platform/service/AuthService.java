package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.config.CustomUserDetailsService;
import com.quillance.smart_hr_recruitment_platform.config.JwtService;
import com.quillance.smart_hr_recruitment_platform.dto.AuthResponse;
import com.quillance.smart_hr_recruitment_platform.dto.ChangePasswordRequest;
import com.quillance.smart_hr_recruitment_platform.dto.ForgotPasswordRequest;
import com.quillance.smart_hr_recruitment_platform.dto.LoginRequest;
import com.quillance.smart_hr_recruitment_platform.dto.RegisterRequest;
import com.quillance.smart_hr_recruitment_platform.dto.ResetPasswordRequest;
import com.quillance.smart_hr_recruitment_platform.entity.AuditLog;
import com.quillance.smart_hr_recruitment_platform.entity.Role;
import com.quillance.smart_hr_recruitment_platform.entity.RoleName;
import com.quillance.smart_hr_recruitment_platform.entity.User;
import com.quillance.smart_hr_recruitment_platform.repository.AuditLogRepository;
import com.quillance.smart_hr_recruitment_platform.repository.RoleRepository;
import com.quillance.smart_hr_recruitment_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        RoleName targetRoleName = RoleName.ROLE_CANDIDATE;
        if (request.role() != null && request.role().equalsIgnoreCase("EMPLOYEE")) {
            targetRoleName = RoleName.ROLE_EMPLOYEE;
        }

        Role role = roleRepository.findByName(targetRoleName)
                .orElseThrow(() -> new IllegalStateException("Default role missing"));

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .enabled(true)
                .roles(Set.of(role))
                .build();

        User saved = userRepository.save(user);
        auditLogRepository.save(AuditLog.builder()
                .actorEmail(saved.getEmail())
                .action("REGISTER")
                .entityType("USER")
                .entityId(String.valueOf(saved.getId()))
                .details("Registered with role " + targetRoleName.name())
                .build());

        UserDetails userDetails = userDetailsService.loadUserByUsername(saved.getEmail());
        String token = jwtService.generateToken(userDetails);
        List<String> roles = saved.getRoles().stream().map(r -> r.getName().name()).toList();

        return new AuthResponse(token, "Bearer", saved.getId(), saved.getFullName(), saved.getEmail(), roles);
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        List<String> roles = user.getRoles().stream().map(r -> r.getName().name()).toList();

        auditLogRepository.save(AuditLog.builder()
                .actorEmail(user.getEmail())
                .action("LOGIN")
                .entityType("USER")
                .entityId(String.valueOf(user.getId()))
                .details("JWT token issued")
                .build());

        return new AuthResponse(token, "Bearer", user.getId(), user.getFullName(), user.getEmail(), roles);
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(Instant.now().plus(30, ChronoUnit.MINUTES));
            userRepository.save(user);
        });
        return "If the email is registered, a password reset token has been generated.";
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.token())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        if (user.getResetTokenExpiry() == null || Instant.now().isAfter(user.getResetTokenExpiry())) {
            throw new IllegalArgumentException("Reset token has expired");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}