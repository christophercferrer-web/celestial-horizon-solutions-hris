package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerInvoiceRequestDTO {
    private String invoiceNumber;
    private Long customerId;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private BigDecimal amount;
    private String referenceCode;
    private String memo;
}