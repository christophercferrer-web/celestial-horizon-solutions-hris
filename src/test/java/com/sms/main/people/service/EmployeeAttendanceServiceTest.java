package com.sms.main.people.service;

import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.entity.EmployeeAttendance;
import com.sms.main.people.repository.EmployeeAttendanceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeAttendanceServiceTest {

    @Mock
    private EmployeeAttendanceRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private EmployeeAttendanceService service;

    @Test
    void getAttendance_withValidMonth_showsOnlyFlaggedNonAdminEmployees() {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setId(1L);
        sheet.setUserId(7L);
        sheet.setEmployeeNumber("EMP-001");
        EmployeeAttendance unflaggedSheet = new EmployeeAttendance();
        unflaggedSheet.setUserId(8L);
        EmployeeAttendance adminSheet = new EmployeeAttendance();
        adminSheet.setUserId(9L);
        PageRequest pageable = PageRequest.of(0, 50);
        EmployeeDetailsDTO employee = new EmployeeDetailsDTO();
        employee.setUserId(7L);
        employee.setIsEmployee(true);
        EmployeeDetailsDTO unflagged = new EmployeeDetailsDTO();
        unflagged.setUserId(8L);
        unflagged.setIsEmployee(false);
        EmployeeDetailsDTO admin = new EmployeeDetailsDTO();
        admin.setUserId(9L);
        admin.setIsEmployee(true);
        admin.setRole("ADMIN");

        when(repository.findByYearAndMonth(2026, 3))
                .thenReturn(List.of(sheet, unflaggedSheet, adminSheet));
        when(employeeDetailsService.getAllEmployees(null))
                .thenReturn(List.of(employee, unflagged, admin));

        Page<EmployeeAttendance> page = service.getAttendance(2026, 3, pageable);

        assertEquals(1, page.getTotalElements());
        assertEquals("EMP-001", page.getContent().get(0).getEmployeeNumber());
        verify(repository).findByYearAndMonth(2026, 3);
    }

    @Test
    void getAttendance_withInvalidMonth_fallsBackToFindAll() {
        EmployeeAttendance sheet = new EmployeeAttendance();
        sheet.setUserId(7L);
        PageRequest pageable = PageRequest.of(0, 50);
        EmployeeDetailsDTO employee = new EmployeeDetailsDTO();
        employee.setUserId(7L);
        employee.setIsEmployee(true);

        when(repository.findAll()).thenReturn(List.of(sheet));
        when(employeeDetailsService.getAllEmployees(null))
                .thenReturn(List.of(employee));

        Page<EmployeeAttendance> page = service.getAttendance(2026, 0, pageable);

        assertEquals(1, page.getTotalElements());
        verify(repository).findAll();
        verify(repository, never()).findByYearAndMonth(anyInt(), anyInt(), any(PageRequest.class));
    }

    @Test
    void getAttendanceForEmployee_returnsOnlyOwnSheetsWithinAugustToJulySchoolYear() {
        EmployeeAttendance august = new EmployeeAttendance();
        august.setUserId(7L);
        august.setYear(2026);
        august.setMonth(8);
        EmployeeAttendance july = new EmployeeAttendance();
        july.setUserId(7L);
        july.setYear(2027);
        july.setMonth(7);
        EmployeeAttendance outsideSchoolYear = new EmployeeAttendance();
        outsideSchoolYear.setUserId(7L);
        outsideSchoolYear.setYear(2027);
        outsideSchoolYear.setMonth(8);

        when(repository.findByUserIdAndYearBetweenOrderByYearAscMonthAsc(7L, 2026, 2027))
                .thenReturn(List.of(august, july, outsideSchoolYear));

        Page<EmployeeAttendance> page = service.getAttendanceForEmployee(7L, 2026, PageRequest.of(0, 30));

        assertEquals(2, page.getTotalElements());
        assertEquals(List.of(august, july), page.getContent());
    }

    @Test
    void ensureMonthlySheets_createsSheetsOnlyForMissingEmployees() {
        EmployeeDetailsDTO covered = new EmployeeDetailsDTO();
        covered.setUserId(1L);
        covered.setEmployeeNumber("EMP-001");
        covered.setIsEmployee(true);
        EmployeeDetailsDTO missing = new EmployeeDetailsDTO();
        missing.setUserId(2L);
        missing.setEmployeeNumber("EMP-002");
        missing.setIsEmployee(true);
        EmployeeDetailsDTO notFlaggedEmployee = new EmployeeDetailsDTO();
        notFlaggedEmployee.setUserId(3L);
        EmployeeDetailsDTO unflaggedAccount = new EmployeeDetailsDTO();
        unflaggedAccount.setUserId(4L);
        unflaggedAccount.setIsEmployee(false);
        EmployeeDetailsDTO admin = new EmployeeDetailsDTO();
        admin.setUserId(5L);
        admin.setIsEmployee(true);
        admin.setRole("ADMIN");
        when(employeeDetailsService.getAllEmployees(null)).thenReturn(
                List.of(covered, missing, notFlaggedEmployee, unflaggedAccount, admin));

        EmployeeAttendance existing = new EmployeeAttendance();
        existing.setUserId(1L);
        when(repository.findByYearAndMonth(2026, 5)).thenReturn(List.of(existing));
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        service.ensureMonthlySheets(2026, 5);

        org.mockito.ArgumentCaptor<List<EmployeeAttendance>> captor = org.mockito.ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        List<EmployeeAttendance> saved = captor.getValue();
        assertEquals(1, saved.size());
        assertEquals(Long.valueOf(2L), saved.get(0).getUserId());
        assertEquals("EMP-002", saved.get(0).getEmployeeNumber());
        assertEquals(2026, saved.get(0).getYear());
        assertEquals(5, saved.get(0).getMonth());
    }

    @Test
    void ensureMonthlySheets_withInvalidMonth_doesNothing() {
        service.ensureMonthlySheets(2026, 0);

        verifyNoInteractions(employeeDetailsService);
        verifyNoInteractions(repository);
    }

    @Test
    void getAttendanceById_missing_throws() {
        when(repository.findById(404L)).thenReturn(java.util.Optional.empty());

        assertThrows(RuntimeException.class, () -> service.getAttendanceById(404L));
    }

    @Test
    void saveAttendance_delegatesToRepository() {
        EmployeeAttendance sheet = new EmployeeAttendance();
        when(repository.save(sheet)).thenReturn(sheet);

        assertSame(sheet, service.saveAttendance(sheet));
        verify(repository).save(sheet);
    }

    @Test
    void deleteAttendance_delegatesToRepository() {
        service.deleteAttendance(7L);

        verify(repository).deleteById(7L);
    }
}