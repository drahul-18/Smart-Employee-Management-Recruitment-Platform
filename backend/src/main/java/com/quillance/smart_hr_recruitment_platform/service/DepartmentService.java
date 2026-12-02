package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.DepartmentRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Department;
import com.quillance.smart_hr_recruitment_platform.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department createDepartment(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalArgumentException("Department name already exists");
        }
        if (departmentRepository.existsByCodeIgnoreCase(request.code().trim())) {
            throw new IllegalArgumentException("Department code already exists");
        }
        Department dept = Department.builder()
                .name(request.name().trim())
                .code(request.code().trim().toUpperCase())
                .description(request.description())
                .active(request.active() == null || request.active())
                .build();
        return departmentRepository.save(dept);
    }

    @Transactional
    public Department updateDepartment(Long id, DepartmentRequest request) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        dept.setName(request.name().trim());
        dept.setCode(request.code().trim().toUpperCase());
        dept.setDescription(request.description());
        if (request.active() != null) {
            dept.setActive(request.active());
        }
        return departmentRepository.save(dept);
    }
}