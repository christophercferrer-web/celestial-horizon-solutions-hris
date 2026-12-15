package com.sms.main.people.repository;

import com.sms.main.people.entity.PayrollLineItem;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollLineItemRepository extends JpaRepository<PayrollLineItem, Long> {

    List<PayrollLineItem> findByPayrollIdOrderByIdAsc(Long payrollId);

    List<PayrollLineItem> findByPayrollIdInOrderByIdAsc(List<Long> payrollIds);

    void deleteByPayrollIdIn(List<Long> payrollIds);
}
