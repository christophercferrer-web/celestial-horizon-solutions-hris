package com.sms.main.people.service;

import com.sms.main.people.entity.TrainingRecord;
import com.sms.main.people.repository.TrainingRecordRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrainingRecordService {

    private final TrainingRecordRepository repository;
    private final EmployeeDetailsService employeeDetailsService;

    public TrainingRecordService(TrainingRecordRepository repository,
                                 EmployeeDetailsService employeeDetailsService) {
        this.repository = repository;
        this.employeeDetailsService = employeeDetailsService;
    }

    public Page<TrainingRecord> getAllTrainingRecords(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<TrainingRecord> getTrainingRecordsByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable);
    }

    public TrainingRecord getTrainingRecordById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Training record not found"));
    }

    @Transactional
    public TrainingRecord saveTrainingRecord(TrainingRecord record) {
        if (record.getUserId() != null) {
            employeeDetailsService.getEmployee(record.getUserId()).ifPresent(employee -> {
                record.setEmployeeNumber(employee.getEmployeeNumber());
                record.setEmployeeName(employee.getFullName());
            });
        }
        if (record.getCreatedDate() == null) {
            record.setCreatedDate(java.time.LocalDate.now());
        }
        return repository.save(record);
    }

    @Transactional
    public void deleteTrainingRecord(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Training record not found");
        }
        repository.deleteById(id);
    }
}