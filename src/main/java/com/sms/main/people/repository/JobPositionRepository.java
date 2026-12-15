package com.sms.main.people.repository;

import com.sms.main.people.entity.JobPosition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobPositionRepository extends JpaRepository<JobPosition, Long> {

    Page<JobPosition> findByIsActive(Boolean isActive, Pageable pageable);
}