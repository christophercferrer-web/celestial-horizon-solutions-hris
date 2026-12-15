package com.sms.main.people.service;

import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.entity.EmployeeAttendance;
import com.sms.main.people.repository.EmployeeAttendanceRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeAttendanceService {

    private final EmployeeAttendanceRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public EmployeeAttendanceService(EmployeeAttendanceRepository repository,
                                     EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    // A month outside 1..12 means "no month filter" and falls back to every
    // stored sheet, so callers can still list history.
    public Page<EmployeeAttendance> getAttendance(int year, int month, Pageable pageable) {
        List<EmployeeAttendance> all;
        if (month < 1 || month > 12) {
            all = repository.findAll();
        } else {
            all = repository.findByYearAndMonth(year, month);
        }

        // Match the employee list: only flagged employee accounts are shown,
        // and system administrators are excluded.
        List<EmployeeDetailsDTO> allEmployees = employeeDetailsService.getAllEmployees(null);
        Set<Long> employeeIds = allEmployees.stream()
                .filter(e -> Boolean.TRUE.equals(e.getIsEmployee()))
                .filter(e -> !"ADMIN".equalsIgnoreCase(e.getRole()))
                .map(EmployeeDetailsDTO::getUserId)
                .collect(Collectors.toSet());

        List<EmployeeAttendance> filtered = all.stream()
                .filter(a -> a.getUserId() != null && employeeIds.contains(a.getUserId()))
                .toList();

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());
        if (start > filtered.size()) {
            start = Math.max(filtered.size() - pageable.getPageSize(), 0);
            end = filtered.size();
        }
        List<EmployeeAttendance> pageContent = filtered.subList(start, end);

        return new PageImpl<>(pageContent, pageable, filtered.size());
    }

    public Page<EmployeeAttendance> getAttendanceForEmployee(
            Long userId, int schoolYearStart, Pageable pageable) {
        List<EmployeeAttendance> attendance = repository
                .findByUserIdAndYearBetweenOrderByYearAscMonthAsc(userId, schoolYearStart, schoolYearStart + 1)
                .stream()
                .filter(sheet -> sheet.getYear() == schoolYearStart
                        ? sheet.getMonth() >= 8
                        : sheet.getMonth() >= 1 && sheet.getMonth() <= 7)
                .toList();

        int start = (int) Math.min(pageable.getOffset(), attendance.size());
        int end = Math.min(start + pageable.getPageSize(), attendance.size());
        return new PageImpl<>(attendance.subList(start, end), pageable, attendance.size());
    }

    /**
     * Makes sure every current staff member has a blank sheet for the given
     * month before the page reads it. The employee attendance grid is the only
     * place sheets are created (there is no separate "add attendance" page
     * like students have), so seeding on read keeps one editable row per
     * employee without the browser having to POST once per employee.
     */
    @Transactional
    public void ensureMonthlySheets(int year, int month) {
        if (month < 1 || month > 12) {
            return;
        }

        Set<Long> alreadyCovered = repository.findByYearAndMonth(year, month).stream()
                .map(EmployeeAttendance::getUserId)
                .collect(Collectors.toSet());

        List<EmployeeAttendance> missing = employeeDetailsService.getAllEmployees(null).stream()
                .filter(employee -> employee.getUserId() != null)
                .filter(employee -> Boolean.TRUE.equals(employee.getIsEmployee()))
                .filter(employee -> !"ADMIN".equalsIgnoreCase(employee.getRole()))
                .filter(employee -> !alreadyCovered.contains(employee.getUserId()))
                .map(employee -> newSheet(employee, year, month))
                .toList();

        if (!missing.isEmpty()) {
            repository.saveAll(missing);
        }
    }

    private static EmployeeAttendance newSheet(EmployeeDetailsDTO employee, int year, int month) {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setUserId(employee.getUserId());
        sheet.setEmployeeNumber(employee.getEmployeeNumber());
        sheet.setEmployeeName(employee.getFullName());
        sheet.setGender(employee.getGender());
        sheet.setYear(year);
        sheet.setMonth(month);
        return sheet;
    }

    public EmployeeAttendance getAttendanceById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));
    }

    public EmployeeAttendance saveAttendance(EmployeeAttendance attendance) {
        return repository.save(attendance);
    }

    public void deleteAttendance(Long id) {
        repository.deleteById(id);
    }
}