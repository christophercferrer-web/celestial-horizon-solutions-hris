package com.hris.people.repository;

import com.hris.people.entity.PerformanceEvaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformanceEvaluationRepository extends JpaRepository<PerformanceEvaluation, Long> {

    Page<PerformanceEvaluation> findByUserId(Long userId, Pageable pageable);

}