package com.quillance.smart_hr_recruitment_platform.repository;

import com.quillance.smart_hr_recruitment_platform.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByEmployeeCode(String employeeCode);
    boolean existsByEmail(String email);
    boolean existsByEmployeeCode(String employeeCode);
    long countByActiveTrue();
    long countByDepartmentId(Long departmentId);

    @Query("""
            SELECT e FROM Employee e
            WHERE (:departmentId IS NULL OR e.department.id = :departmentId)
              AND (:active IS NULL OR e.active = :active)
              AND (
                  :search IS NULL OR :search = ''
                  OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(e.designation) LIKE LOWER(CONCAT('%', :search, '%'))
              )
            """)
    Page<Employee> searchEmployees(
            @Param("departmentId") Long departmentId,
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable
    );
}