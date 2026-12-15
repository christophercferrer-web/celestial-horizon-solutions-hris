package com.sms.main.people.dto;

import java.time.LocalDate;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayrollGenerationRequestDTO {

    private List<Long> employeeIds;
    private String salaryType;
    private LocalDate paymentDate;
    private String payPeriodLabel;
    private Integer weekNumber;
    private Boolean autoPayrollDeduction;
}
