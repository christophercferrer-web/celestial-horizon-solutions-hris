package com.sms.main.people.service;

import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.dto.DailyEmployeeMinutesUpdateRequest;
import com.sms.main.people.entity.SubstitutionLate;
import com.sms.main.people.repository.SubstitutionLateRepository;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubstitutionLateService {

    private final SubstitutionLateRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public SubstitutionLateService(
            SubstitutionLateRepository repository,
            EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    @Transactional
    public List<SubstitutionLate> getMonthlyRecords(int year, int month) {
        validateMonth(year, month);
        ensureMonthlyRecords(year, month);
        return repository.findByYearAndMonth(year, month);
    }

    @Transactional(readOnly = true)
    public List<SubstitutionLate> getAllRecordsForUser(Long userId) {
        return repository.findByUserIdOrderByYearDescMonthDesc(userId);
    }

    @Transactional
    public SubstitutionLate updateMinutes(DailyEmployeeMinutesUpdateRequest request) {
        if (request == null || request.userId() == null || request.date() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee and date are required.");
        }
        if (request.minutes() != null && request.minutes() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minutes cannot be negative.");
        }

        YearMonth period = YearMonth.from(request.date());
        int day = parseDay(request.day(), period.lengthOfMonth());
        EmployeeDetailsDTO employee = findEmployee(request.userId());

        SubstitutionLate record = repository.findByUserIdAndYearAndMonth(
                        request.userId(), period.getYear(), period.getMonthValue())
                .orElseGet(() -> newRecord(employee, period));
        record.setMinutesForDay(day, request.minutes());
        return repository.save(record);
    }

    public void deleteRecord(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Substitution/late record not found.");
        }
        repository.deleteById(id);
    }

    private void ensureMonthlyRecords(int year, int month) {
        List<SubstitutionLate> existing = repository.findByYearAndMonth(year, month);
        Set<Long> existingUserIds = existing.stream()
                .map(SubstitutionLate::getUserId)
                .collect(Collectors.toSet());
        List<SubstitutionLate> missing = employeeDetailsService.getAllEmployees(null).stream()
                .filter(employee -> Boolean.TRUE.equals(employee.getIsEmployee()))
                .filter(employee -> employee.getUserId() != null)
                .filter(employee -> !"DELETED".equalsIgnoreCase(employee.getUserStatus()))
                .filter(employee -> !existingUserIds.contains(employee.getUserId()))
                .map(employee -> newRecord(employee, YearMonth.of(year, month)))
                .toList();
        if (!missing.isEmpty()) {
            repository.saveAll(missing);
        }
    }

    private EmployeeDetailsDTO findEmployee(Long userId) {
        return employeeDetailsService.getAllEmployees(null).stream()
                .filter(employee -> userId.equals(employee.getUserId()))
                .filter(employee -> Boolean.TRUE.equals(employee.getIsEmployee()))
                .filter(employee -> !"DELETED".equalsIgnoreCase(employee.getUserStatus()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Employee not found or not enabled for tracking."));
    }

    private static SubstitutionLate newRecord(EmployeeDetailsDTO employee, YearMonth period) {
        SubstitutionLate record = new SubstitutionLate();
        record.setUserId(employee.getUserId());
        record.setEmployeeNumber(employee.getEmployeeNumber());
        record.setEmployeeName(employee.getFullName());
        record.setYear(period.getYear());
        record.setMonth(period.getMonthValue());
        return record;
    }

    private static int parseDay(String field, int daysInMonth) {
        if (field == null || !field.matches("d([1-9]|[12][0-9]|3[01])")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid day field is required.");
        }
        int day = Integer.parseInt(field.substring(1));
        if (day > daysInMonth) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected month does not contain that day.");
        }
        return day;
    }

    private static void validateMonth(int year, int month) {
        if (year < 1 || month < 1 || month > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid year and month are required.");
        }
    }
}
