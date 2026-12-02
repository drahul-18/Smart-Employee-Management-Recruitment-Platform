package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.AttendanceRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Attendance;
import com.quillance.smart_hr_recruitment_platform.entity.AttendanceStatus;
import com.quillance.smart_hr_recruitment_platform.entity.Employee;
import com.quillance.smart_hr_recruitment_platform.repository.AttendanceRepository;
import com.quillance.smart_hr_recruitment_platform.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public Attendance markAttendance(String currentUserEmail, AttendanceRequest request) {
        Employee employee = (request != null && request.employeeId() != null)
                ? employeeRepository.findById(request.employeeId())
                        .orElseThrow(() -> new IllegalArgumentException("Employee not found"))
                : employeeRepository.findByEmail(currentUserEmail.toLowerCase().trim())
                        .orElseThrow(() -> new IllegalArgumentException("Employee profile not found"));

        LocalDate date = (request != null && request.attendanceDate() != null)
                ? request.attendanceDate()
                : LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employee.getId(), date)
                .orElseGet(() -> Attendance.builder()
                        .employee(employee)
                        .attendanceDate(date)
                        .checkInTime(LocalTime.now())
                        .build());

        if (request != null) {
            if (request.checkInTime() != null) {
                attendance.setCheckInTime(request.checkInTime());
            }
            if (request.checkOutTime() != null) {
                attendance.setCheckOutTime(request.checkOutTime());
            }
            if (request.status() != null) {
                attendance.setStatus(request.status());
            }
            if (request.remarks() != null) {
                attendance.setRemarks(request.remarks());
            }
        }

        if (attendance.getStatus() == null) {
            attendance.setStatus(AttendanceStatus.PRESENT);
        }

        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getMyAttendance(String currentUserEmail) {
        Employee employee = employeeRepository.findByEmail(currentUserEmail.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee profile not found"));
        return attendanceRepository.findByEmployeeIdOrderByAttendanceDateDesc(employee.getId());
    }

    public Map<String, Object> getMonthlySummary(Long employeeId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        List<Attendance> records = attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
                        employeeId, ym.atDay(1), ym.atEndOfMonth()
                );

        long present = records.stream().filter(a -> a.getStatus() == AttendanceStatus.PRESENT).count();
        long absent = records.stream().filter(a -> a.getStatus() == AttendanceStatus.ABSENT).count();
        long halfDay = records.stream().filter(a -> a.getStatus() == AttendanceStatus.HALF_DAY).count();
        long onLeave = records.stream().filter(a -> a.getStatus() == AttendanceStatus.ON_LEAVE).count();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("employeeId", employeeId);
        summary.put("year", year);
        summary.put("month", month);
        summary.put("totalMarkedDays", records.size());
        summary.put("presentDays", present);
        summary.put("absentDays", absent);
        summary.put("halfDays", halfDay);
        summary.put("leaveDays", onLeave);
        summary.put("records", records);
        return summary;
    }

    public List<Attendance> getAttendanceReport(LocalDate startDate, LocalDate endDate) {
        LocalDate start = (startDate != null) ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = (endDate != null) ? endDate : LocalDate.now();
        return attendanceRepository.findByAttendanceDateBetweenOrderByAttendanceDateDesc(start, end);
    }
}