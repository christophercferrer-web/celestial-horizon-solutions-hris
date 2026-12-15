package com.sms.main.people.service;

import com.sms.main.people.entity.PerformanceEvaluation;
import com.sms.main.people.repository.PerformanceEvaluationRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerformanceEvaluationService {

    private final PerformanceEvaluationRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public PerformanceEvaluationService(PerformanceEvaluationRepository repository,
                                        EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    public Page<PerformanceEvaluation> getAllEvaluations(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<PerformanceEvaluation> getEvaluationsByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable);
    }

    public PerformanceEvaluation getEvaluationById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Performance evaluation not found"));
    }

    @Transactional
    public PerformanceEvaluation saveEvaluation(PerformanceEvaluation evaluation) {
        if (evaluation.getUserId() != null) {
            employeeDetailsService.getEmployee(evaluation.getUserId()).ifPresent(employee -> {
                evaluation.setEmployeeNumber(employee.getEmployeeNumber());
                evaluation.setEmployeeName(employee.getFullName());
            });
        }
        if (evaluation.getCreatedDate() == null) {
            evaluation.setCreatedDate(java.time.LocalDate.now());
        }
        return repository.save(evaluation);
    }

    @Transactional
    public void deleteEvaluation(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Performance evaluation not found");
        }
        repository.deleteById(id);
    }
}