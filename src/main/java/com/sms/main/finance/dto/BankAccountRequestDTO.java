package com.sms.main.finance.dto;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountRequestDTO {
    private String code;
    private String name;
    private String bankName;
    private String accountNumber;
    private java.math.BigDecimal currentBalance;
    private String currency;
    private Boolean isActive;
}