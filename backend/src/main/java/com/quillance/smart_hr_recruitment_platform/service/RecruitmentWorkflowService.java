package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.ApplicationStatusUpdateRequest;
import com.quillance.smart_hr_recruitment_platform.dto.ApplyJobRequest;
import com.quillance.smart_hr_recruitment_platform.dto.InterviewScheduleRequest;
import com.quillance.smart_hr_recruitment_platform.entity.ApplicationStatus;
import com.quillance.smart_hr_recruitment_platform.entity.Candidate;
import com.quillance.smart_hr_recruitment_platform.entity.Interview;
import com.quillance.smart_hr_recruitment_platform.entity.InterviewMode;
import com.quillance.smart_hr_recruitment_platform.entity.InterviewType;
import com.quillance.smart_hr_recruitment_platform.entity.JobApplication;
import com.quillance.smart_hr_recruitment_platform.entity.JobOpening;
import com.quillance.smart_hr_recruitment_platform.repository.CandidateRepository;
import com.quillance.smart_hr_recruitment_platform.repository.InterviewRepository;
import com.quillance.smart_hr_recruitment_platform.repository.JobApplicationRepository;
import com.quillance.smart_hr_recruitment_platform.repository.JobOpeningRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecruitmentWorkflowService {

    private final JobOpeningRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final JobApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final CandidateService candidateService;
    private final NotificationService notificationService;

    @Transactional
    public JobApplication applyToJob(String currentUserEmail, ApplyJobRequest request) {
        JobOpening job = jobRepository.findById(request.jobId())
                .orElseThrow(() -> new IllegalArgumentException("Job opening not found"));

        Candidate candidate = (request.candidateId() != null)
                ? candidateRepository.findById(request.candidateId())
                        .orElseThrow(() -> new IllegalArgumentException("Candidate not found"))
                : candidateService.getMyProfile(currentUserEmail);

        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new IllegalArgumentException("You have already applied to this job opening");
        }

        String historyEntry = Instant.now() + " -> APPLIED";

        JobApplication app = JobApplication.builder()
                .job(job)
                .candidate(candidate)
                .status(ApplicationStatus.APPLIED)
                .coverLetter(request.coverLetter())
                .statusHistory(historyEntry)
                .build();

        JobApplication saved = applicationRepository.save(app);

        notificationService.notifyUser(
                candidate.getEmail(),
                "Application Submitted: " + job.getTitle(),
                "Your application for '" + job.getTitle() + "' has been received.",
                "APPLICATION"
        );

        return saved;
    }

    public List<JobApplication> getMyApplications(String currentUserEmail) {
        Candidate candidate = candidateService.getMyProfile(currentUserEmail);
        return applicationRepository.findByCandidateIdOrderByAppliedAtDesc(candidate.getId());
    }

    public List<JobApplication> getAllApplications(Long jobId) {
        if (jobId != null) {
            return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
        }
        return applicationRepository.findAllByOrderByAppliedAtDesc();
    }

    @Transactional
    public JobApplication updateApplicationStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
        JobApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        app.setStatus(request.status());
        if (request.remarks() != null) {
            app.setRecruiterRemarks(request.remarks());
        }

        String updatedHistory = (app.getStatusHistory() != null ? app.getStatusHistory() + " | " : "")
                + Instant.now() + " -> " + request.status().name()
                + (request.remarks() != null && !request.remarks().isBlank() ? " (" + request.remarks() + ")" : "");
        app.setStatusHistory(updatedHistory);

        JobApplication saved = applicationRepository.save(app);

        notificationService.notifyUser(
                app.getCandidate().getEmail(),
                "Application Update: " + app.getJob().getTitle(),
                "Your application status is now " + saved.getStatus().name()
                        + (request.remarks() != null && !request.remarks().isBlank() ? ". Note: " + request.remarks() : "."),
                "APPLICATION"
        );

        return saved;
    }

    @Transactional
    public Interview scheduleInterview(InterviewScheduleRequest request) {
        JobApplication app = applicationRepository.findById(request.applicationId())
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        app.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
        String updatedHistory = (app.getStatusHistory() != null ? app.getStatusHistory() + " | " : "")
                + Instant.now() + " -> INTERVIEW_SCHEDULED (" + request.interviewDate() + " " + request.interviewTime() + ")";
        app.setStatusHistory(updatedHistory);
        applicationRepository.save(app);

        Interview interview = Interview.builder()
                .application(app)
                .interviewType(request.interviewType() != null ? request.interviewType() : InterviewType.TECHNICAL)
                .mode(request.mode() != null ? request.mode() : InterviewMode.ONLINE)
                .interviewDate(request.interviewDate())
                .interviewTime(request.interviewTime())
                .interviewerName(request.interviewerName().trim())
                .meetingLinkOrVenue(request.meetingLinkOrVenue())
                .remarks(request.remarks())
                .status(request.status() != null && !request.status().isBlank() ? request.status().trim().toUpperCase() : "SCHEDULED")
                .build();

        Interview saved = interviewRepository.save(interview);

        notificationService.notifyUser(
                app.getCandidate().getEmail(),
                "Interview Scheduled: " + app.getJob().getTitle(),
                "Your " + saved.getInterviewType().name() + " interview (" + saved.getMode().name()
                        + ") is scheduled on " + saved.getInterviewDate() + " at " + saved.getInterviewTime()
                        + " with " + saved.getInterviewerName() + ".",
                "INTERVIEW"
        );

        return saved;
    }

    public List<Interview> getMyInterviews(String currentUserEmail) {
        return interviewRepository.findByApplicationCandidateEmailIgnoreCaseOrderByInterviewDateAsc(currentUserEmail);
    }

    public List<Interview> getAllInterviews() {
        return interviewRepository.findAllByOrderByInterviewDateDesc();
    }
}