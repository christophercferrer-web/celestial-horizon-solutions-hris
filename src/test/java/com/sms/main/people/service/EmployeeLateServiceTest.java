package com.sms.main.people.service;

import com.sms.main.people.dto.DailyEmployeeMinutesUpdateRequest;
import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.entity.EmployeeLate;
import com.sms.main.people.repository.EmployeeLateRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeLateServiceTest {

    @Mock
    private EmployeeLateRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private EmployeeLateService service;

    @Test
    void updateMinutesUpdatesExistingMonthlyRecord() {
        EmployeeDetailsDTO employee = employee();
        when(employeeDetailsService.getAllEmployees(null)).thenReturn(List.of(employee));
        EmployeeLate existing = new EmployeeLate();
        existing.setUserId(12L);
        existing.setYear(2026);
        existing.setMonth(11);
        existing.setD1(10);
        when(repository.findByUserIdAndYearAndMonth(12L, 2026, 11)).thenReturn(Optional.of(existing));
        when(repository.save(any(EmployeeLate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeLate saved = service.updateMinutes(request());

        assertEquals(10, saved.getD1());
        assertEquals(30, saved.getD6());
        verify(repository).save(existing);
    }

    @Test
    void updateMinutesCreatesMissingMonthlyRecord() {
        when(employeeDetailsService.getAllEmployees(null)).thenReturn(List.of(employee()));
        when(repository.findByUserIdAndYearAndMonth(12L, 2026, 11)).thenReturn(Optional.empty());
        when(repository.save(any(EmployeeLate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeLate saved = service.updateMinutes(request());

        assertEquals(12L, saved.getUserId());
        assertEquals(2026, saved.getYear());
        assertEquals(11, saved.getMonth());
        assertEquals(30, saved.getD6());
        verify(repository).save(saved);
    }

    @Test
    void updateMinutesRejectsNegativeValues() {
        assertThrows(ResponseStatusException.class, () -> service.updateMinutes(
                new DailyEmployeeMinutesUpdateRequest(12L, LocalDate.of(2026, 11, 6), "d6", -1)));

        verifyNoInteractions(repository, employeeDetailsService);
    }

    private static EmployeeDetailsDTO employee() {
        EmployeeDetailsDTO employee = new EmployeeDetailsDTO();
        employee.setUserId(12L);
        employee.setEmployeeNumber("EMP-12");
        employee.setFullName("Jane Doe");
        employee.setIsEmployee(true);
        employee.setUserStatus("ACTIVE");
        return employee;
    }

    private static DailyEmployeeMinutesUpdateRequest request() {
        return new DailyEmployeeMinutesUpdateRequest(12L, LocalDate.of(2026, 11, 6), "d6", 30);
    }
}
