package com.hris.people.repository;

import com.hris.people.entity.EmployeeSeparation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeSeparationRepository extends JpaRepository<EmployeeSeparation, Long> {

    Page<EmployeeSeparation> findByUserId(Long userId, Pageable pageable);

}