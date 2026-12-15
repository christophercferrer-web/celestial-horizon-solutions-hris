package com.sms.main.people.repository;

import java.time.LocalDate;

/**
 * A drafted payroll run that has not yet been released to employees, summarised by
 * payment date and salary type.
 */
public interface PayrollDraftBatchProjection {

    LocalDate getPaymentDate();

    String getSalaryType();

    long getDraftCount();

    Double getTotalNetPay();

    Long getLatestPayrollId();
}