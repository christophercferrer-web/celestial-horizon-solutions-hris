package com.sms.main.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequestDTO {
    private LocalDate paymentDate;
    private String paymentMethod;
    private String referenceCode;
    private String payeeName;
    private String payeeType;
    private Long payeeId;
    private BigDecimal amount;
    private Long bankAccountId;
    private String memo;
}