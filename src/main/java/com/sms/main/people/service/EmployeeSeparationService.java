package com.sms.main.people.service;

import com.sms.main.people.entity.EmployeeSeparation;
import com.sms.main.people.repository.EmployeeSeparationRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeSeparationService {

    private final EmployeeSeparationRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public EmployeeSeparationService(EmployeeSeparationRepository repository,
                                     EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    public Page<EmployeeSeparation> getAllSeparations(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<EmployeeSeparation> getSeparationsByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable);
    }

    public EmployeeSeparation getSeparationById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee separation not found"));
    }

    @Transactional
    public EmployeeSeparation saveSeparation(EmployeeSeparation separation) {
        if (separation.getUserId() != null) {
            employeeDetailsService.getEmployee(separation.getUserId()).ifPresent(employee -> {
                separation.setEmployeeNumber(employee.getEmployeeNumber());
                separation.setEmployeeName(employee.getFullName());
            });
        }
        if (separation.getCreatedDate() == null) {
            separation.setCreatedDate(java.time.LocalDate.now());
        }
        return repository.save(separation);
    }

    @Transactional
    public void deleteSeparation(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Employee separation not found");
        }
        repository.deleteById(id);
    }
}