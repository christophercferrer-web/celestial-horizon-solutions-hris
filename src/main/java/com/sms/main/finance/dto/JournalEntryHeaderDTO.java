package com.sms.main.finance.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Header portion of a journal entry POST payload:
 * <pre>{ "entry": { "entryDate": "2026-01-15", "referenceType": "MANUAL", ... } }</pre>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class JournalEntryHeaderDTO {

    private LocalDate entryDate;
    private String referenceType;
    private Long referenceId;
    private String referenceCode;
    private String memo;
}
