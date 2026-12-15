package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VendorBillRequestDTO {
    private String billNumber;
    private Long vendorId;
    private LocalDate billDate;
    private LocalDate dueDate;
    private BigDecimal amount;
    private String referenceCode;
    private String memo;
}