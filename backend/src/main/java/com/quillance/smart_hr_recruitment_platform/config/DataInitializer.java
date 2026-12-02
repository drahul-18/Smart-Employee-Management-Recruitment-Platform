package com.quillance.smart_hr_recruitment_platform.config;

import com.quillance.smart_hr_recruitment_platform.entity.Role;
import com.quillance.smart_hr_recruitment_platform.entity.RoleName;
import com.quillance.smart_hr_recruitment_platform.entity.User;
import com.quillance.smart_hr_recruitment_platform.repository.RoleRepository;
import com.quillance.smart_hr_recruitment_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedDefaultRolesAndAdmin() {
        return args -> {
            for (RoleName roleName : RoleName.values()) {
                roleRepository.findByName(roleName).orElseGet(() ->
                        roleRepository.save(Role.builder()
                                .name(roleName)
                                .description(roleName.name().replace("ROLE_", "") + " role")
                                .build())
                );
            }

            String adminEmail = "admin@quillance-hr.local";
            if (!userRepository.existsByEmail(adminEmail)) {
                Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN).orElseThrow();
                User admin = User.builder()
                        .fullName("System Administrator")
                        .email(adminEmail)
                        .passwordHash(passwordEncoder.encode("Admin@123"))
                        .phone("9000000000")
                        .enabled(true)
                        .roles(Set.of(adminRole))
                        .build();
                userRepository.save(admin);
            }
        };
    }
}