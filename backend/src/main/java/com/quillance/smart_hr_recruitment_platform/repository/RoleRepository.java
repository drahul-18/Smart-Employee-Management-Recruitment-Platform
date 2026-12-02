package com.quillance.smart_hr_recruitment_platform.repository;


import com.quillance.smart_hr_recruitment_platform.entity.Role;
import com.quillance.smart_hr_recruitment_platform.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}