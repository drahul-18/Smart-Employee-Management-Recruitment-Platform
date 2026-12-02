package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.dto.LeaveApplyRequest;
import com.quillance.smart_hr_recruitment_platform.dto.LeaveDecisionRequest;
import com.quillance.smart_hr_recruitment_platform.entity.LeaveRequest;
import com.quillance.smart_hr_recruitment_platform.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'HR', 'ADMIN')")
    public ResponseEntity<LeaveRequest> applyLeave(
            Authentication authentication,
            @Valid @RequestBody LeaveApplyRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(leaveService.applyLeave(authentication.getName(), request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'HR', 'ADMIN')")
    public ResponseEntity<List<LeaveRequest>> getMyLeaves(Authentication authentication) {
        return ResponseEntity.ok(leaveService.getMyLeaves(authentication.getName()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<List<LeaveRequest>> getAllLeaves() {
        return ResponseEntity.ok(leaveService.getAllLeaves());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<LeaveRequest> approveLeave(
            @PathVariable Long id,
            @RequestBody(required = false) LeaveDecisionRequest request,
            Authentication authentication
    ) {
        String remarks = (request != null) ? request.remarks() : null;
        return ResponseEntity.ok(leaveService.decideLeave(id, true, remarks, authentication.getName()));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<LeaveRequest> rejectLeave(
            @PathVariable Long id,
            @RequestBody(required = false) LeaveDecisionRequest request,
            Authentication authentication
    ) {
        String remarks = (request != null) ? request.remarks() : null;
        return ResponseEntity.ok(leaveService.decideLeave(id, false, remarks, authentication.getName()));
    }
}