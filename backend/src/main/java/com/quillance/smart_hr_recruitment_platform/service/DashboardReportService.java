package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.entity.ApplicationStatus;
import com.quillance.smart_hr_recruitment_platform.entity.Employee;
import com.quillance.smart_hr_recruitment_platform.entity.JobOpening;
import com.quillance.smart_hr_recruitment_platform.entity.JobStatus;
import com.quillance.smart_hr_recruitment_platform.entity.LeaveStatus;
import com.quillance.smart_hr_recruitment_platform.entity.TaskStatus;
import com.quillance.smart_hr_recruitment_platform.repository.DepartmentRepository;
import com.quillance.smart_hr_recruitment_platform.repository.EmployeeRepository;
import com.quillance.smart_hr_recruitment_platform.repository.JobApplicationRepository;
import com.quillance.smart_hr_recruitment_platform.repository.JobOpeningRepository;
import com.quillance.smart_hr_recruitment_platform.repository.LeaveRequestRepository;
import com.quillance.smart_hr_recruitment_platform.repository.TaskItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardReportService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRepository;
    private final TaskItemRepository taskRepository;
    private final JobOpeningRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    public Map<String, Object> getSummaryMetrics() {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("totalDepartments", departmentRepository.count());
        metrics.put("totalEmployees", employeeRepository.count());
        metrics.put("activeEmployees", employeeRepository.countByActiveTrue());
        metrics.put("pendingLeaves", leaveRepository.countByStatus(LeaveStatus.PENDING));
        metrics.put("approvedLeaves", leaveRepository.countByStatus(LeaveStatus.APPROVED));
        metrics.put("pendingTasks", taskRepository.countByStatus(TaskStatus.PENDING));
        metrics.put("completedTasks", taskRepository.countByStatus(TaskStatus.COMPLETED));
        metrics.put("openJobs", jobRepository.countByStatus(JobStatus.OPEN));
        metrics.put("totalApplications", applicationRepository.count());
        metrics.put("shortlistedApplications", applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED));
        metrics.put("selectedApplications", applicationRepository.countByStatus(ApplicationStatus.SELECTED));
        return metrics;
    }

    public byte[] exportEmployeesCsv() {
        List<Employee> employees = employeeRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,EmployeeCode,FullName,Email,Phone,Department,Designation,JoiningDate,Active\n");
        for (Employee e : employees) {
            sb.append(e.getId()).append(",")
                    .append(escapeCsv(e.getEmployeeCode())).append(",")
                    .append(escapeCsv(e.getFullName())).append(",")
                    .append(escapeCsv(e.getEmail())).append(",")
                    .append(escapeCsv(e.getPhone())).append(",")
                    .append(escapeCsv(e.getDepartment() != null ? e.getDepartment().getName() : "")).append(",")
                    .append(escapeCsv(e.getDesignation())).append(",")
                    .append(e.getJoiningDate() != null ? e.getJoiningDate() : "").append(",")
                    .append(e.isActive()).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportJobsCsv() {
        List<JobOpening> jobs = jobRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Title,Department,Location,EmploymentType,VacancyCount,Status,ApplicationDeadline\n");
        for (JobOpening j : jobs) {
            sb.append(j.getId()).append(",")
                    .append(escapeCsv(j.getTitle())).append(",")
                    .append(escapeCsv(j.getDepartment() != null ? j.getDepartment().getName() : "")).append(",")
                    .append(escapeCsv(j.getLocation())).append(",")
                    .append(j.getEmploymentType()).append(",")
                    .append(j.getVacancyCount()).append(",")
                    .append(j.getStatus()).append(",")
                    .append(j.getApplicationDeadline() != null ? j.getApplicationDeadline() : "").append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String val) {
        if (val == null) {
            return "";
        }
        String escaped = val.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}