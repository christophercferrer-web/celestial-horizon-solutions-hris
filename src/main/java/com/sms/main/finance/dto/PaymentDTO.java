package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentDTO {
    private Long id;
    private String paymentNumber;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String referenceCode;
    private String payeeName;
    private String payeeType;
    private Long payeeId;
    private BigDecimal amount;
    private Long bankAccountId;
    private String bankAccountName;
    private String memo;
    private String status;
    private Long journalEntryId;
    private String createdBy;
    private java.time.LocalDateTime createdDate;
}