package com.hris.people.service;

import com.hris.people.entity.Department;
import com.hris.people.repository.DepartmentRepository;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    public Page<Department> getAllDepartments(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Department> getActiveDepartments(Pageable pageable) {
        return repository.findByIsActive(true, pageable);
    }

    public Department getDepartmentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
    }

    @Transactional
    public Department saveDepartment(Department department) {
        return repository.save(department);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Department not found");
        }
        repository.deleteById(id);
    }

}