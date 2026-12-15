package com.sms.main.finance.repository;

import com.sms.main.finance.entity.TuitionFeeSnapshot;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TuitionFeeSnapshotRepository extends JpaRepository<TuitionFeeSnapshot, Long> {

    List<TuitionFeeSnapshot> findByTuitionRequestIdOrderByIdAsc(Long tuitionRequestId);

}