package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorBillDTO {
    private Long id;
    private String billNumber;
    private Long vendorId;
    private String vendorName;
    private LocalDate billDate;
    private LocalDate dueDate;
    private BigDecimal amount;
    private BigDecimal amountPaid;
    private String referenceCode;
    private String memo;
    private String status;
    private Long journalEntryId;
    private String createdBy;
    private java.time.LocalDateTime createdDate;
}