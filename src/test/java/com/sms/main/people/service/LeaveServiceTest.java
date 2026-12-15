package com.sms.main.people.service;

import com.sms.main.people.dto.EmployeeDetailsDTO;
import com.sms.main.people.entity.Leave;
import com.sms.main.people.repository.LeaveRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRepository repository;

    @Mock
    private EmployeeDetailsService employeeDetailsService;

    @InjectMocks
    private LeaveService service;

    private Leave sampleLeave;

    @BeforeEach
    void setUp() {
        sampleLeave = new Leave();
        sampleLeave.setId(1L);
        sampleLeave.setUserId(10L);
        sampleLeave.setEmployeeNumber("EMP-001");
        sampleLeave.setEmployeeName("Cruz, Maria");
        sampleLeave.setLeaveType("SICK");
        sampleLeave.setStartDate(LocalDate.of(2026, 1, 15));
        sampleLeave.setEndDate(LocalDate.of(2026, 1, 16));
        sampleLeave.setReason("Flu");
        sampleLeave.setStatus("PENDING");
    }

    @Test
    void testGetAllLeaves() {
        when(repository.findAll(any(PageRequest.class)))
            .thenReturn(new PageImpl<>(List.of(sampleLeave)));

        Page<Leave> result = service.getAllLeaves(PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        assertEquals("EMP-001", result.getContent().get(0).getEmployeeNumber());
    }

    @Test
    void testGetLeaveByIdFound() {
        when(repository.findById(1L)).thenReturn(java.util.Optional.of(sampleLeave));

        Leave result = service.getLeaveById(1L);

        assertEquals(1L, result.getId());
        assertEquals("EMP-001", result.getEmployeeNumber());
    }

    @Test
    void testGetLeaveByIdNotFound() {
        when(repository.findById(99L)).thenReturn(java.util.Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getLeaveById(99L));
        assertEquals("Leave record not found", ex.getMessage());
    }

    @Test
    void testCreateLeaveDenormalizesEmployee() {
        EmployeeDetailsDTO dto = new EmployeeDetailsDTO();
        dto.setUserId(10L);
        dto.setEmployeeNumber("EMP-001");
        dto.setFullName("Cruz, Maria");

        Leave input = new Leave();
        input.setUserId(10L);
        input.setLeaveType("VACATION");
        input.setStartDate(LocalDate.of(2026, 2, 1));
        input.setEndDate(LocalDate.of(2026, 2, 5));

        when(employeeDetailsService.getEmployee(10L)).thenReturn(Optional.of(dto));
        when(repository.save(any(Leave.class))).thenAnswer(inv -> inv.getArgument(0));

        Leave result = service.createLeave(input);

        assertEquals("EMP-001", result.getEmployeeNumber());
        assertEquals("Cruz, Maria", result.getEmployeeName());
        assertEquals("PENDING", result.getStatus());
        assertNotNull(result.getAppliedDate());
    }

    @Test
    void testCreateLeaveSetsDefaultStatus() {
        Leave input = new Leave();
        input.setUserId(10L);
        input.setLeaveType("SICK");

        when(repository.save(any(Leave.class))).thenAnswer(inv -> inv.getArgument(0));

        Leave result = service.createLeave(input);

        assertEquals("PENDING", result.getStatus());
    }

    @Test
    void testUpdateLeave() {
        Leave existing = new Leave();
        existing.setId(1L);
        existing.setEmployeeName("Old Name");
        existing.setStatus("PENDING");

        when(repository.findById(1L)).thenReturn(java.util.Optional.of(existing));
        when(repository.save(any(Leave.class))).thenAnswer(inv -> inv.getArgument(0));

        Leave updated = new Leave();
        updated.setLeaveType("VACATION");
        updated.setStatus("APPROVED");

        Leave result = service.updateLeave(1L, updated);

        assertEquals("VACATION", result.getLeaveType());
        assertEquals("APPROVED", result.getStatus());
        assertEquals("Old Name", result.getEmployeeName());
    }

    @Test
    void testUpdateLeaveNotFound() {
        when(repository.findById(99L)).thenReturn(java.util.Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.updateLeave(99L, new Leave()));
        assertEquals("Leave record not found", ex.getMessage());
    }

    @Test
    void testDeleteLeave() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteLeave(1L);

        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteLeaveNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.deleteLeave(99L));
        assertEquals("Leave record not found", ex.getMessage());
    }

    @Test
    void testGetLeavesByUserId() {
        when(repository.findByUserId(eq(10L), any(PageRequest.class)))
            .thenReturn(new PageImpl<>(List.of(sampleLeave)));

        Page<Leave> result = service.getLeavesByUserId(10L, PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testGetLeavesByStatus() {
        when(repository.findByStatus(eq("PENDING"), any(PageRequest.class)))
            .thenReturn(new PageImpl<>(List.of(sampleLeave)));

        Page<Leave> result = service.getLeavesByStatus("PENDING", PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
    }
}