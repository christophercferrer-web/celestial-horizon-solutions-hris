package com.sms.main.finance.repository;

import com.sms.main.finance.entity.TuitionFee;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TuitionFeeRepository extends JpaRepository<TuitionFee, Long> {

    Optional<TuitionFee> findByLevelAndFrequency(String level, String frequency);
    
}