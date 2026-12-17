package com.hris.finance.repository;

import com.hris.finance.entity.TuitionFee;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TuitionFeeRepository extends JpaRepository<TuitionFee, Long> {

    Optional<TuitionFee> findByLevelAndFrequency(String level, String frequency);

}