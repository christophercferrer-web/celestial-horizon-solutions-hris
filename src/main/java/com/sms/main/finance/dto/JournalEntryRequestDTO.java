package com.sms.main.finance.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Request body for creating a journal entry. Mirrors the SCA payload shape:
 * <pre>{ "entry": { ... }, "lines": [ { ... }, { ... } ] }</pre>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class JournalEntryRequestDTO {

    private JournalEntryHeaderDTO entry;
    private List<JournalLineRequestDTO> lines;
}
