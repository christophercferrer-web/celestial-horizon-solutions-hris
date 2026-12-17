package com.hris.people.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeePayrollEntryRequestDTO {

    private String entryName;
    private String entryType;
    private Double amount;
    private String appliesToPeriod;

}