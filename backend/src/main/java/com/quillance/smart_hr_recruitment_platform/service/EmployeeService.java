package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.EmployeeRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Department;
import com.quillance.smart_hr_recruitment_platform.entity.Employee;
import com.quillance.smart_hr_recruitment_platform.entity.Role;
import com.quillance.smart_hr_recruitment_platform.entity.RoleName;
import com.quillance.smart_hr_recruitment_platform.entity.User;
import com.quillance.smart_hr_recruitment_platform.repository.DepartmentRepository;
import com.quillance.smart_hr_recruitment_platform.repository.EmployeeRepository;
import com.quillance.smart_hr_recruitment_platform.repository.RoleRepository;
import com.quillance.smart_hr_recruitment_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<Employee> listEmployees(Long departmentId, Boolean active, String search, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return employeeRepository.searchEmployees(departmentId, active, search, pageable);
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
    }

    public Employee getEmployeeByEmail(String email) {
        return employeeRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee profile not found for current user"));
    }

    @Transactional
    public Employee createEmployee(EmployeeRequest request) {
        String normalizedEmail = request.email().toLowerCase().trim();
        String normalizedCode = request.employeeCode().trim().toUpperCase();

        if (employeeRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Employee with this email already exists");
        }
        if (employeeRepository.existsByEmployeeCode(normalizedCode)) {
            throw new IllegalArgumentException("Employee code already exists");
        }

        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        User linkedUser = userRepository.findByEmail(normalizedEmail).orElseGet(() -> {
            Role empRole = roleRepository.findByName(RoleName.ROLE_EMPLOYEE).orElseThrow();
            String initialPassword = (request.password() != null && !request.password().isBlank())
                    ? request.password()
                    : "Employee@123";
            return userRepository.save(User.builder()
                    .fullName(request.fullName().trim())
                    .email(normalizedEmail)
                    .passwordHash(passwordEncoder.encode(initialPassword))
                    .phone(request.phone())
                    .enabled(true)
                    .roles(Set.of(empRole))
                    .build());
        });

        Employee employee = Employee.builder()
                .employeeCode(normalizedCode)
                .user(linkedUser)
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .phone(request.phone())
                .department(department)
                .designation(request.designation())
                .joiningDate(request.joiningDate())
                .salary(request.salary())
                .address(request.address())
                .skills(request.skills())
                .experience(request.experience())
                .active(request.active() == null || request.active())
                .build();

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = getEmployeeById(id);

        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        employee.setEmployeeCode(request.employeeCode().trim().toUpperCase());
        employee.setFullName(request.fullName().trim());
        employee.setPhone(request.phone());
        employee.setDepartment(department);
        employee.setDesignation(request.designation());
        employee.setJoiningDate(request.joiningDate());
        employee.setSalary(request.salary());
        employee.setAddress(request.address());
        employee.setSkills(request.skills());
        employee.setExperience(request.experience());
        if (request.active() != null) {
            employee.setActive(request.active());
        }

        return employeeRepository.save(employee);
    }

    @Transactional
    public void deactivateEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employee.setActive(false);
        if (employee.getUser() != null) {
            employee.getUser().setEnabled(false);
            userRepository.save(employee.getUser());
        }
        employeeRepository.save(employee);
    }
}