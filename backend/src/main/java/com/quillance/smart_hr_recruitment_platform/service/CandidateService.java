package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.CandidateProfileRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Candidate;
import com.quillance.smart_hr_recruitment_platform.entity.User;
import com.quillance.smart_hr_recruitment_platform.repository.CandidateRepository;
import com.quillance.smart_hr_recruitment_platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final UserRepository userRepository;

    public List<Candidate> searchCandidates(String search) {
        return candidateRepository.searchCandidates(search);
    }

    public Candidate getMyProfile(String currentUserEmail) {
        String normalized = currentUserEmail.toLowerCase().trim();
        return candidateRepository.findByEmail(normalized).orElseGet(() -> {
            User user = userRepository.findByEmail(normalized)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            return candidateRepository.save(Candidate.builder()
                    .user(user)
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .build());
        });
    }

    @Transactional
    public Candidate saveOrUpdateProfile(String currentUserEmail, CandidateProfileRequest request) {
        String targetEmail = (request.email() != null && !request.email().isBlank())
                ? request.email().toLowerCase().trim()
                : currentUserEmail.toLowerCase().trim();

        User user = userRepository.findByEmail(targetEmail).orElse(null);

        Candidate candidate = candidateRepository.findByEmail(targetEmail)
                .orElseGet(() -> Candidate.builder()
                        .email(targetEmail)
                        .user(user)
                        .build());

        candidate.setFullName(request.fullName().trim());
        candidate.setPhone(request.phone());
        candidate.setEducation(request.education());
        candidate.setSkills(request.skills());
        candidate.setExperience(request.experience());
        candidate.setExpectedSalary(request.expectedSalary());
        candidate.setPreferredRole(request.preferredRole());

        return candidateRepository.save(candidate);
    }
}