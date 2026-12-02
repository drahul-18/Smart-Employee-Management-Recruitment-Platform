package com.quillance.smart_hr_recruitment_platform.repository;

import com.quillance.smart_hr_recruitment_platform.entity.JobOpening;
import com.quillance.smart_hr_recruitment_platform.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobOpeningRepository extends JpaRepository<JobOpening, Long> {
    long countByStatus(JobStatus status);

    @Query("""
            SELECT j FROM JobOpening j
            WHERE (:departmentId IS NULL OR j.department.id = :departmentId)
              AND (:status IS NULL OR j.status = :status)
              AND (:location IS NULL OR :location = '' OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (
                  :search IS NULL OR :search = ''
                  OR LOWER(j.title) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(j.requiredSkills) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(j.description) LIKE LOWER(CONCAT('%', :search, '%'))
              )
            ORDER BY j.createdAt DESC
            """)
    List<JobOpening> searchJobs(
            @Param("departmentId") Long departmentId,
            @Param("status") JobStatus status,
            @Param("location") String location,
            @Param("search") String search
    );
}