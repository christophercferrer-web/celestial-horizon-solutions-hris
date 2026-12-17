package com.hris.people.repository;

import com.hris.people.entity.TrainingRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingRecordRepository extends JpaRepository<TrainingRecord, Long> {

    Page<TrainingRecord> findByUserId(Long userId, Pageable pageable);

}