package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.LeaveApplyRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Employee;
import com.quillance.smart_hr_recruitment_platform.entity.LeaveRequest;
import com.quillance.smart_hr_recruitment_platform.entity.LeaveStatus;
import com.quillance.smart_hr_recruitment_platform.repository.EmployeeRepository;
import com.quillance.smart_hr_recruitment_platform.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    @Transactional
    public LeaveRequest applyLeave(String currentUserEmail, LeaveApplyRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        Employee employee = (request.employeeId() != null)
                ? employeeRepository.findById(request.employeeId())
                        .orElseThrow(() -> new IllegalArgumentException("Employee not found"))
                : employeeRepository.findByEmail(currentUserEmail.toLowerCase().trim())
                        .orElseThrow(() -> new IllegalArgumentException("Employee profile not found"));

        LeaveRequest leave = LeaveRequest.builder()
                .employee(employee)
                .leaveType(request.leaveType())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .reason(request.reason().trim())
                .status(LeaveStatus.PENDING)
                .build();

        return leaveRepository.save(leave);
    }

    public List<LeaveRequest> getMyLeaves(String currentUserEmail) {
        Employee employee = employeeRepository.findByEmail(currentUserEmail.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee profile not found"));
        return leaveRepository.findByEmployeeIdOrderByAppliedAtDesc(employee.getId());
    }

    public List<LeaveRequest> getAllLeaves() {
        return leaveRepository.findAllByOrderByAppliedAtDesc();
    }

    @Transactional
    public LeaveRequest decideLeave(Long id, boolean approve, String remarks, String reviewerEmail) {
        LeaveRequest leave = leaveRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Leave request not found"));

        leave.setStatus(approve ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        leave.setApproverRemarks(remarks);
        leave.setReviewedBy(reviewerEmail);
        leave.setReviewedAt(Instant.now());

        LeaveRequest saved = leaveRepository.save(leave);

        notificationService.notifyUser(
                leave.getEmployee().getEmail(),
                "Leave Request " + saved.getStatus().name(),
                "Your " + leave.getLeaveType().name() + " leave (" + leave.getStartDate() + " to " + leave.getEndDate()
                        + ") was " + saved.getStatus().name()
                        + (remarks != null && !remarks.isBlank() ? ". Remarks: " + remarks : "."),
                "LEAVE"
        );

        return saved;
    }
}