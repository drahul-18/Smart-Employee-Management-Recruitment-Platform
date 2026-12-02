package com.quillance.smart_hr_recruitment_platform.repository;

import com.quillance.smart_hr_recruitment_platform.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationCandidateEmailIgnoreCaseOrderByInterviewDateAsc(String email);
    List<Interview> findAllByOrderByInterviewDateDesc();
}