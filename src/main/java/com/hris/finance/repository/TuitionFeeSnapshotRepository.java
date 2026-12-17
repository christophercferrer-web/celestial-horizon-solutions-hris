package com.hris.finance.repository;

import com.hris.finance.entity.TuitionFeeSnapshot;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TuitionFeeSnapshotRepository extends JpaRepository<TuitionFeeSnapshot, Long> {

    List<TuitionFeeSnapshot> findByTuitionRequestIdOrderByIdAsc(Long tuitionRequestId);

}