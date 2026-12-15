package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankStatementLineRequestDTO {
    private Long bankAccountId;
    private LocalDate statementDate;
    private String description;
    private String referenceCode;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
}