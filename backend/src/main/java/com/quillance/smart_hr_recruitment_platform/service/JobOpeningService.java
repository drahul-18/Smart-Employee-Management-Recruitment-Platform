package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.JobOpeningRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Department;
import com.quillance.smart_hr_recruitment_platform.entity.EmploymentType;
import com.quillance.smart_hr_recruitment_platform.entity.JobOpening;
import com.quillance.smart_hr_recruitment_platform.entity.JobStatus;
import com.quillance.smart_hr_recruitment_platform.repository.DepartmentRepository;
import com.quillance.smart_hr_recruitment_platform.repository.JobOpeningRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobOpeningService {

    private final JobOpeningRepository jobRepository;
    private final DepartmentRepository departmentRepository;

    public List<JobOpening> listJobs(Long departmentId, JobStatus status, String location, String search) {
        return jobRepository.searchJobs(departmentId, status, location, search);
    }

    public JobOpening getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job opening not found"));
    }

    @Transactional
    public JobOpening createJob(JobOpeningRequest request, String creatorEmail) {
        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        JobOpening job = JobOpening.builder()
                .title(request.title().trim())
                .department(department)
                .location(request.location().trim())
                .employmentType(request.employmentType() != null ? request.employmentType() : EmploymentType.FULL_TIME)
                .salaryRange(request.salaryRange())
                .experienceRequired(request.experienceRequired())
                .requiredSkills(request.requiredSkills())
                .responsibilities(request.responsibilities())
                .description(request.description())
                .applicationDeadline(request.applicationDeadline())
                .vacancyCount(request.vacancyCount() != null && request.vacancyCount() > 0 ? request.vacancyCount() : 1)
                .status(request.status() != null ? request.status() : JobStatus.OPEN)
                .createdBy(creatorEmail)
                .build();

        return jobRepository.save(job);
    }

    @Transactional
    public JobOpening updateJob(Long id, JobOpeningRequest request) {
        JobOpening job = getJobById(id);

        Department department = null;
        if (request.departmentId() != null) {
            department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found"));
        }

        job.setTitle(request.title().trim());
        job.setDepartment(department);
        job.setLocation(request.location().trim());
        if (request.employmentType() != null) {
            job.setEmploymentType(request.employmentType());
        }
        job.setSalaryRange(request.salaryRange());
        job.setExperienceRequired(request.experienceRequired());
        job.setRequiredSkills(request.requiredSkills());
        job.setResponsibilities(request.responsibilities());
        job.setDescription(request.description());
        job.setApplicationDeadline(request.applicationDeadline());
        if (request.vacancyCount() != null && request.vacancyCount() > 0) {
            job.setVacancyCount(request.vacancyCount());
        }
        if (request.status() != null) {
            job.setStatus(request.status());
        }

        return jobRepository.save(job);
    }

    @Transactional
    public JobOpening updateStatus(Long id, JobStatus status) {
        JobOpening job = getJobById(id);
        job.setStatus(status);
        return jobRepository.save(job);
    }
}