package com.sms.main.people.dto;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

/**
 * A drafted payroll run awaiting release, summarised so it can be published later
 * without needing the session that created it.
 */
@Getter
@Setter
public class PayrollDraftBatchDTO {

    private LocalDate paymentDate;

    private String salaryType;

    private long draftCount;

    private Double totalNetPay;

    public PayrollDraftBatchDTO(
            LocalDate paymentDate,
            String salaryType,
            long draftCount,
            Double totalNetPay) {
        this.paymentDate = paymentDate;
        this.salaryType = salaryType;
        this.draftCount = draftCount;
        this.totalNetPay = totalNetPay;
    }
}