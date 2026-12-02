package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.dto.ApplicationStatusUpdateRequest;
import com.quillance.smart_hr_recruitment_platform.dto.ApplyJobRequest;
import com.quillance.smart_hr_recruitment_platform.entity.JobApplication;
import com.quillance.smart_hr_recruitment_platform.service.RecruitmentWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final RecruitmentWorkflowService workflowService;

    @PostMapping
    public ResponseEntity<JobApplication> applyToJob(
            Authentication authentication,
            @Valid @RequestBody ApplyJobRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(workflowService.applyToJob(authentication.getName(), request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<JobApplication>> getMyApplications(Authentication authentication) {
        return ResponseEntity.ok(workflowService.getMyApplications(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<List<JobApplication>> getAllApplications(@RequestParam(required = false) Long jobId) {
        return ResponseEntity.ok(workflowService.getAllApplications(jobId));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<JobApplication> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(workflowService.updateApplicationStatus(id, request));
    }
}