package com.sms.main.finance.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * A single debit/credit line of a journal entry POST payload:
 * <pre>{ "accountCode": "1000", "debit": 500.00, "credit": null, "description": "Cash" }</pre>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class JournalLineRequestDTO {

    private String accountCode;
    private BigDecimal debit;
    private BigDecimal credit;
    private String description;
}
