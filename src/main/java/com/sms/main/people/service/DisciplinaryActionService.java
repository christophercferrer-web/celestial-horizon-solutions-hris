package com.sms.main.people.service;

import com.sms.main.people.entity.DisciplinaryAction;
import com.sms.main.people.repository.DisciplinaryActionRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DisciplinaryActionService {

    private final DisciplinaryActionRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public DisciplinaryActionService(DisciplinaryActionRepository repository,
                                     EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    public Page<DisciplinaryAction> getAllDisciplinaryActions(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<DisciplinaryAction> getDisciplinaryActionsByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable);
    }

    public DisciplinaryAction getDisciplinaryActionById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disciplinary action not found"));
    }

    @Transactional
    public DisciplinaryAction saveDisciplinaryAction(DisciplinaryAction action) {
        if (action.getUserId() != null) {
            employeeDetailsService.getEmployee(action.getUserId()).ifPresent(employee -> {
                action.setEmployeeNumber(employee.getEmployeeNumber());
                action.setEmployeeName(employee.getFullName());
            });
        }
        if (action.getCreatedDate() == null) {
            action.setCreatedDate(java.time.LocalDate.now());
        }
        return repository.save(action);
    }

    @Transactional
    public void deleteDisciplinaryAction(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Disciplinary action not found");
        }
        repository.deleteById(id);
    }
}