package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.dto.InterviewScheduleRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Interview;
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
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final RecruitmentWorkflowService workflowService;

    @PostMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<Interview> scheduleInterview(@Valid @RequestBody InterviewScheduleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workflowService.scheduleInterview(request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<Interview>> getMyInterviews(Authentication authentication) {
        return ResponseEntity.ok(workflowService.getMyInterviews(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<List<Interview>> getAllInterviews() {
        return ResponseEntity.ok(workflowService.getAllInterviews());
    }
}