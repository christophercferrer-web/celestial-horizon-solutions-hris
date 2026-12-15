package com.sms.main.people.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PayrollCompensationUpdateDTO {

    private Double basicSalary;
    private Double allowance;
    private Double sss;
    private Double philhealth;
    private Double pagibig;
}
