package com.sms.main.people.service;

import com.sms.main.people.entity.JobPosition;
import com.sms.main.people.repository.JobPositionRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobPositionService {

    private final JobPositionRepository repository;

    public JobPositionService(JobPositionRepository repository) {
        this.repository = repository;
    }

    public Page<JobPosition> getAllJobPositions(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<JobPosition> getActiveJobPositions(Pageable pageable) {
        return repository.findByIsActive(true, pageable);
    }

    public JobPosition getJobPositionById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job position not found"));
    }

    @Transactional
    public JobPosition saveJobPosition(JobPosition position) {
        return repository.save(position);
    }

    @Transactional
    public void deleteJobPosition(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Job position not found");
        }
        repository.deleteById(id);
    }
}