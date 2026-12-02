package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.dto.CandidateProfileRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Candidate;
import com.quillance.smart_hr_recruitment_platform.service.CandidateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @GetMapping("/me")
    public ResponseEntity<Candidate> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(candidateService.getMyProfile(authentication.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<Candidate> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody CandidateProfileRequest request
    ) {
        return ResponseEntity.ok(candidateService.saveOrUpdateProfile(authentication.getName(), request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<List<Candidate>> searchCandidates(@RequestParam(required = false) String search) {
        return ResponseEntity.ok(candidateService.searchCandidates(search));
    }
}