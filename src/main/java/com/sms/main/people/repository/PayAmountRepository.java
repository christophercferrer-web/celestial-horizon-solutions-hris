package com.sms.main.people.repository;

import com.sms.main.people.entity.PayAmount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayAmountRepository extends JpaRepository<PayAmount, Long> {
	
}
