package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.dto.JobOpeningRequest;
import com.quillance.smart_hr_recruitment_platform.entity.JobOpening;
import com.quillance.smart_hr_recruitment_platform.entity.JobStatus;
import com.quillance.smart_hr_recruitment_platform.service.JobOpeningService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobOpeningController {

    private final JobOpeningService jobService;

    @GetMapping
    public ResponseEntity<List<JobOpening>> listJobs(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(jobService.listJobs(departmentId, status, location, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobOpening> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<JobOpening> createJob(
            @Valid @RequestBody JobOpeningRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.createJob(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<JobOpening> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobOpeningRequest request
    ) {
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<JobOpening> updateStatus(
            @PathVariable Long id,
            @RequestParam JobStatus status
    ) {
        return ResponseEntity.ok(jobService.updateStatus(id, status));
    }
}