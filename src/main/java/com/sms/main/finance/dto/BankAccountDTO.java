package com.sms.main.finance.dto;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountDTO {
    private Long id;
    private String code;
    private String name;
    private String bankName;
    private String accountNumber;
    private java.math.BigDecimal currentBalance;
    private String currency;
    private Boolean isActive;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}