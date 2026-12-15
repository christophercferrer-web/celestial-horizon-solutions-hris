package com.sms.main.finance.repository;

import com.sms.main.finance.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long>, JpaSpecificationExecutor<Payment> {
    Page<Payment> findByPayeeNameContainingIgnoreCaseOrPaymentNumberContainingIgnoreCase(String payeeName, String paymentNumber, Pageable pageable);
    Page<Payment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);
    boolean existsByPaymentNumber(String paymentNumber);
    List<Payment> findByStatus(com.sms.main.finance.entity.Payment.PaymentStatus status);
}