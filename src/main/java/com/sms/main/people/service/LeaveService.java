package com.sms.main.people.service;

import com.sms.main.people.entity.Leave;
import com.sms.main.people.repository.LeaveRepository;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaveService {

    private final LeaveRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public LeaveService(LeaveRepository repository,
                        EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    public Page<Leave> getAllLeaves(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Leave> getLeavesByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable);
    }

    public Page<Leave> getLeavesByStatus(String status, Pageable pageable) {
        return repository.findByStatus(status, pageable);
    }

    public Leave getLeaveById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave record not found"));
    }

    /**
     * Creates a new leave application. Denormalises the employee number/name
     * from the HR record so the leave row stays self-describing over time.
     */
    @Transactional
    public Leave createLeave(Leave leave) {
        if (leave.getUserId() != null) {
            employeeDetailsService.getEmployee(leave.getUserId()).ifPresent(employee -> {
                leave.setEmployeeNumber(employee.getEmployeeNumber());
                leave.setEmployeeName(employee.getFullName());
            });
        }
        if (leave.getAppliedDate() == null) {
            leave.setAppliedDate(LocalDate.now());
        }
        if (leave.getStatus() == null || leave.getStatus().isBlank()) {
            leave.setStatus("PENDING");
        }
        return repository.save(leave);
    }

    @Transactional
    public Leave updateLeave(Long id, Leave updated) {
        Leave existing = getLeaveById(id);

        existing.setLeaveType(updated.getLeaveType());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setReason(updated.getReason());
        existing.setStatus(updated.getStatus());
        existing.setApprovedBy(updated.getApprovedBy());
        existing.setApprovedDate(updated.getApprovedDate());

        return repository.save(existing);
    }

    public void deleteLeave(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Leave record not found");
        }
        repository.deleteById(id);
    }
}