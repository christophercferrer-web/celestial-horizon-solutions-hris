package com.sms.main.people.repository;

import java.time.LocalDate;

public interface PayrollSummaryProjection {

    LocalDate getPaymentDate();

    String getSalaryType();

    String getNotes();

    long getEmployeeCount();

    Double getTotalGrossPay();

    Double getTotalTaxAmount();

    Double getTotalNetPay();

    String getStatus();
}