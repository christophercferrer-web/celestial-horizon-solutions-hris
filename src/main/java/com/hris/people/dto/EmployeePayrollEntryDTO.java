package com.hris.people.dto;

import com.hris.people.entity.EmployeePayrollEntry;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeePayrollEntryDTO {

    private Long id;
    private Long userId;
    private String entryName;
    private String entryType;
    private Double amount;
    private String appliesToPeriod;

    public EmployeePayrollEntryDTO(EmployeePayrollEntry entry) {
        this.id = entry.getId();
        this.userId = entry.getUserId();
        this.entryName = entry.getEntryName();
        this.entryType = entry.getEntryType();
        this.amount = entry.getAmount();
        this.appliesToPeriod = entry.getAppliesToPeriod();
    }

}