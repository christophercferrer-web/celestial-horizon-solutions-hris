package com.hris.people.repository;

import com.hris.people.entity.LeaveType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, Long> {

    Page<LeaveType> findByIsActive(Boolean isActive, Pageable pageable);

}