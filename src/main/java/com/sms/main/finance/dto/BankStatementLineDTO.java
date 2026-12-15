package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankStatementLineDTO {
    private Long id;
    private Long bankAccountId;
    private String bankAccountName;
    private LocalDate statementDate;
    private String description;
    private String referenceCode;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private String matchStatus;
    private Long journalEntryId;
    private java.time.LocalDate matchedDate;
}