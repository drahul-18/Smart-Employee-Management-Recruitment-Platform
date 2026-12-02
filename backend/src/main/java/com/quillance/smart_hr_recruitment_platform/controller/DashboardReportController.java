package com.quillance.smart_hr_recruitment_platform.controller;

import com.quillance.smart_hr_recruitment_platform.service.DashboardReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardReportController {

    private final DashboardReportService dashboardReportService;

    @GetMapping("/dashboard/summary")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<Object> getSummary() {
        return ResponseEntity.ok(dashboardReportService.getSummaryMetrics());
    }

    @GetMapping("/reports/employees/csv")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<byte[]> exportEmployeesCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=employees.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(dashboardReportService.exportEmployeesCsv());
    }

    @GetMapping("/reports/jobs/csv")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public ResponseEntity<byte[]> exportJobsCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=jobs.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(dashboardReportService.exportJobsCsv());
    }
}