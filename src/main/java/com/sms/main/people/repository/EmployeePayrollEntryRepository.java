package com.sms.main.people.repository;

import com.sms.main.people.entity.EmployeePayrollEntry;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeePayrollEntryRepository extends JpaRepository<EmployeePayrollEntry, Long> {

    List<EmployeePayrollEntry> findByUserIdAndActiveTrueOrderByIdDesc(Long userId);

    Optional<EmployeePayrollEntry> findByIdAndUserIdAndActiveTrue(Long id, Long userId);
}
